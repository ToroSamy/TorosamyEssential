package net.torosamy.torosamyEssential.bridge;

import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.utils.ConfigUtil;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public final class BridgeClient {
    private static final BridgeClient INSTANCE = new BridgeClient();

    private final List<Consumer<String>> listeners = new CopyOnWriteArrayList<>();
    private final BlockingQueue<String> sendQueue = new LinkedBlockingQueue<>();
    private final AtomicBoolean reconnectScheduled = new AtomicBoolean(false);

    private volatile boolean running;
    private volatile WebSocket webSocket;
    private volatile boolean warnedConnectFailure;

    private HttpClient httpClient;
    private ScheduledExecutorService scheduler;
    private ExecutorService sender;

    private BridgeClient() {
    }

    public static BridgeClient getInstance() {
        return INSTANCE;
    }

    public void addListener(Consumer<String> listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(Consumer<String> listener) {
        listeners.remove(listener);
    }

    public boolean isConnected() {
        return webSocket != null;
    }

    public boolean send(String json) {
        if (json == null || json.isBlank() || !running) {
            return false;
        }
        return sendQueue.offer(json);
    }

    public synchronized void start() {
        if (running) {
            return;
        }

        this.running = true;
        this.warnedConnectFailure = false;

        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        scheduler = Executors.newSingleThreadScheduledExecutor(
                task -> daemonThread(task, "TorosamyEssential-Bridge-Scheduler")
        );
        sender = Executors.newSingleThreadExecutor(
                task -> daemonThread(task, "TorosamyEssential-Bridge-Sender")
        );

        scheduler.execute(this::connect);
        sender.execute(this::sendLoop);
    }

    public synchronized void stop() {
        if (!running) {
            return;
        }

        running = false;

        WebSocket current = webSocket;
        webSocket = null;
        if (current != null) {
            try {
                current.sendClose(WebSocket.NORMAL_CLOSURE, "plugin stopping");
            } catch (Exception ignored) {
            }
        }

        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
        if (sender != null) {
            sender.shutdownNow();
            sender = null;
        }
        sendQueue.clear();
    }

    private void connect() {
        if (!running || webSocket != null) {
            return;
        }

        URI uri;
        try {
            uri = URI.create("ws://" + ConfigUtil.mainConfig.bungee.host + ":" + ConfigUtil.mainConfig.bungee.port);
        } catch (Exception exception) {
            logWarning("桥接地址不合法: " + exception.getMessage());
            return;
        }

        try {
            httpClient.newWebSocketBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .header("Authorization", "Bearer " + ConfigUtil.mainConfig.bungee.token)
                    .header("X-Bridge-Role", "backend")
                    .buildAsync(uri, new SocketListener())
                    .whenComplete((socket, error) -> {
                        if (!running) {
                            if (socket != null) {
                                socket.abort();
                            }
                            return;
                        }
                        if (error != null) {
                            if (!warnedConnectFailure) {
                                warnedConnectFailure = true;
                                logWarning("连接 BungeeTool 桥接失败: " + rootMessage(error));
                            }
                            scheduleReconnect();
                            return;
                        }
                        webSocket = socket;
                        warnedConnectFailure = false;
                        logInfo("已连接到 BungeeTool 桥接: " + uri);
                    });
        } catch (Exception exception) {
            logWarning("创建桥接连接失败: " + exception.getMessage());
            scheduleReconnect();
        }
    }

    private void scheduleReconnect() {
        if (!running || !reconnectScheduled.compareAndSet(false, true)) {
            return;
        }

        ScheduledExecutorService currentScheduler = scheduler;
        if (currentScheduler == null || currentScheduler.isShutdown()) {
            reconnectScheduled.set(false);
            return;
        }

        try {
            currentScheduler.schedule(() -> {
                reconnectScheduled.set(false);
                connect();
            }, ConfigUtil.mainConfig.bungee.reconnectInterval, TimeUnit.MILLISECONDS);
        } catch (RejectedExecutionException ignored) {
            reconnectScheduled.set(false);
        }
    }

    private void sendLoop() {
        while (running) {
            String message;
            try {
                message = sendQueue.poll(500L, TimeUnit.MILLISECONDS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            }

            if (message == null) {
                continue;
            }

            WebSocket socket = webSocket;
            if (socket == null) {
                continue;
            }

            try {
                socket.sendText(message, true).get(5L, TimeUnit.SECONDS);
            } catch (Exception ignored) {
            }
        }
    }

    private void handleDisconnect(WebSocket socket, String reason) {
        if (webSocket != socket) {
            return;
        }
        webSocket = null;
        if (running) {
            logWarning(reason);
            scheduleReconnect();
        }
    }

    private void dispatch(String message) {
        for (Consumer<String> listener : listeners) {
            try {
                listener.accept(message);
            } catch (Exception exception) {
                logWarning("处理桥接消息失败: " + exception.getMessage());
            }
        }
    }

    private final class SocketListener implements WebSocket.Listener {
        private final StringBuilder buffer = new StringBuilder();

        @Override
        public void onOpen(WebSocket socket) {
            socket.request(1);
        }

        @Override
        public CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                String message = buffer.toString();
                buffer.setLength(0);
                dispatch(message);
            }
            socket.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket socket, int statusCode, String reason) {
            handleDisconnect(socket, "桥接连接关闭: " + statusCode + " " + reason);
            return null;
        }

        @Override
        public void onError(WebSocket socket, Throwable error) {
            handleDisconnect(socket, "桥接连接错误: " + rootMessage(error));
        }
    }

    private static Thread daemonThread(Runnable task, String name) {
        Thread thread = new Thread(task, name);
        thread.setDaemon(true);
        return thread;
    }

    private static String rootMessage(Throwable error) {
        Throwable current = error;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        String message = current.getMessage();
        return message == null || message.isBlank() ? current.getClass().getSimpleName() : message;
    }

    private static void logInfo(String message) {
        try {
            TorosamyEssential.getInstance().getLogger().info(message);
        } catch (Exception ignored) {
        }
    }

    private static void logWarning(String message) {
        try {
            TorosamyEssential.getInstance().getLogger().warning(message);
        } catch (Exception ignored) {
        }
    }
}

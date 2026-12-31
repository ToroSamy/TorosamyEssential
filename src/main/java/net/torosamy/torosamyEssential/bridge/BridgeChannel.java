package net.torosamy.torosamyEssential.bridge;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.torosamy.torosamyCore.utils.JsonUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.function.Consumer;

public final class BridgeChannel implements Consumer<String> {
    public static final BridgeChannel instance = new BridgeChannel();

    private BridgeChannel() {
    }

    @Override
    public void accept(String json) {
        if (!ConfigUtil.mainConfig.bungee.enabled) {
            return;
        }

        JsonObject root = JsonUtil.getRoot(json);
        if (root == null) {
            return;
        }

        String pluginAction = JsonUtil.readString(root, "plugin");
        if (pluginAction == null || !pluginAction.startsWith(TorosamyEssential.getInstance().getName())) {
            return;
        }

        Bukkit.getScheduler().runTask(TorosamyEssential.getInstance(), () -> {
            JsonObject response = new JsonObject();
            response.addProperty("plugin", TorosamyEssential.getInstance().getName() + ":" + ConfigUtil.mainConfig.bungee.eventName);

            JsonArray players = new JsonArray();
            for (Player it : Bukkit.getOnlinePlayers()) {
                players.add(it.getName());
            }

            JsonObject params = new JsonObject();
            params.add("players", players);

            response.add("params", params);

            BridgeClient.getInstance().send(response.toString());
        });
    }
}
package net.torosamy.torosamyEssential.game;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.api.EssentialAPI;
import net.torosamy.torosamyEssential.data.Userdata;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

public class RockPaperScissors extends BukkitRunnable {
    private final static List<String> names = new ArrayList<>();
    
    private final Player playerA;
    
    private final Player playerB;
    
    private Integer count = 0;
    
    public RockPaperScissors(Player playerA, Player playerB) {
        this.playerA = playerA;
        
        this.playerB = playerB;

        names.add(this.playerA.getName());
        names.add(this.playerB.getName());
    }
    
    public static boolean isInGame(String playerName) {
        return names.contains(playerName);
    }
    
    @Override
    public void run() {
        Userdata userdataA = EssentialAPI.getUserdata(playerA);

        Userdata userdataB = EssentialAPI.getUserdata(playerB);

        if (!playerA.isOnline() || !playerB.isOnline()) {
            this.cancel();
            names.remove(playerA.getName());
            names.remove(playerB.getName());

            userdataA.setRockPaperScissorsConfirm(false);
            userdataB.setRockPaperScissorsConfirm(false);
        }
        
        if (userdataA.isRockPaperScissorsConfirm() && userdataB.isRockPaperScissorsConfirm()) {
            this.cancel();
            
            names.remove(playerA.getName());
            
            names.remove(playerB.getName());
            
            RockPaperScissorsOption optionA = userdataA.getRockPaperScissorsOption();

            RockPaperScissorsOption optionB = userdataB.getRockPaperScissorsOption();

            RockPaperScissorsOption.Result result = optionA.result(optionB);

            String win = ConfigUtil.langConfig.rockPaperScissorsWin;
            String lose = ConfigUtil.langConfig.rockPaperScissorsLose;
            String tie = ConfigUtil.langConfig.rockPaperScissorsTie;

            userdataA.setRockPaperScissorsConfirm(false);
            userdataB.setRockPaperScissorsConfirm(false);
            
            if (result == RockPaperScissorsOption.Result.WIN) {
                playerA.sendMessage(MessageUtil.format(win.replaceAll("%my%", optionA.getDisplayName()).replaceAll("%other%", optionB.getDisplayName())));
                playerB.sendMessage(MessageUtil.format(lose.replaceAll("%my%", optionB.getDisplayName()).replaceAll("%other%", optionA.getDisplayName())));
                return;
            }

            if (result == RockPaperScissorsOption.Result.LOSE) {
                playerA.sendMessage(MessageUtil.format(lose.replaceAll("%my%", optionA.getDisplayName()).replaceAll("%other%", optionB.getDisplayName())));
                playerB.sendMessage(MessageUtil.format(win.replaceAll("%my%", optionB.getDisplayName()).replaceAll("%other%", optionA.getDisplayName())));
                return;
            }

            playerA.sendMessage(tie);
            playerB.sendMessage(tie);
            return;
        }
        
        count ++;
        
        Integer cancelSeconds = ConfigUtil.mainConfig.rockPaperScissorsCancelSeconds;

        if (count.equals(cancelSeconds)) {
            this.cancel();
            names.remove(playerB.getName());
            names.remove(playerA.getName());

            userdataA.setRockPaperScissorsConfirm(false);
            userdataB.setRockPaperScissorsConfirm(false);

            String cancel = MessageUtil.format(ConfigUtil.langConfig.rockPaperScissorsCancel);

            playerA.sendMessage(cancel);
            playerB.sendMessage(cancel);
            
            count = 0;
        }
    }
}


package net.torosamy.torosamyEssential.api;

import net.milkbowl.vault.economy.AbstractEconomy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import org.bukkit.entity.Player;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;

public class TorosamyEconomy extends AbstractEconomy {
    private final TorosamyEssential plugin;

    private static final DecimalFormat FORMATTER = new DecimalFormat("#,##0.00", new DecimalFormatSymbols(Locale.ENGLISH));
    
    private BigDecimal maxAmount = BigDecimal.valueOf(ConfigUtil.mainConfig.economy.maxAmount);
    
    private BigDecimal minAmount = BigDecimal.valueOf(ConfigUtil.mainConfig.economy.minAmount);
    
    
    public TorosamyEconomy(TorosamyEssential plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean isEnabled() {
        return plugin.isEnabled();
    }

    @Override
    public String getName() {
        return "TorosamyEconomy";
    }

    @Override
    public boolean hasBankSupport() {
        return false;
    }

    @Override
    public int fractionalDigits() {
        return -1;
    }

    @Override
    public String format(double amount) {
        return FORMATTER.format(amount);
    }

    @Override
    public String currencyNamePlural() {
        return currencyNameSingular();
    }

    @Override
    public String currencyNameSingular() {
        return ConfigUtil.mainConfig.economy.currencySymbol;
    }
    
    @SuppressWarnings("deprecation")
    @Override
    public boolean hasAccount(String playerName) {
        if (playerName == null) {
            return false;
        }
        
        return EssentialAPI.hasUserdata(playerName);
        
        // TODO check NPC?
//        if (EssentialAPI.hasUserdata(playerName)) {
//            return true;
//        }
//        String safeString = Pattern.compile("[^a-z0-9]").matcher(playerName.toLowerCase(Locale.ENGLISH)).replaceAll("_");
//        
//        return EssentialAPI.hasUserdata("NPC: " + safeString);
    }

    @Override
    public boolean hasAccount(String playerName, String worldName) {
        return hasAccount(playerName);
    }

    @Override
    public double getBalance(String playerName) {
        if (!hasAccount(playerName)) {
            return minAmount.doubleValue();
        }
        
        return getDoubleValue(EssentialAPI.getUserdata(playerName).getMoney());
    }

    @Override
    public double getBalance(String playerName, String world) {
        return getBalance(playerName);
    }

    @Override
    public boolean has(String playerName, double amount) {
        if (!hasAccount(playerName)) {
            return false;
        }
        
        BigDecimal money = EssentialAPI.getUserdata(playerName).getMoney();
        return BigDecimal.valueOf(amount).compareTo(money) <= 0;
    }

    @Override
    public boolean has(String playerName, String worldName, double amount) {
        return has(playerName, amount);
    }

    @Override
    public EconomyResponse withdrawPlayer(String playerName, double amount) {
        if (playerName == null) {
            return new EconomyResponse(0, 0, EconomyResponse.ResponseType.FAILURE, ConfigUtil.langConfig.playerNotFound);
        }
        if (amount < 0) {
            return new EconomyResponse(0, 0, EconomyResponse.ResponseType.FAILURE, ConfigUtil.langConfig.amountError);
        }

        if (!EssentialAPI.hasUserdata(playerName)) {
            return new EconomyResponse(0, 0, EconomyResponse.ResponseType.FAILURE, ConfigUtil.langConfig.playerNotFound);
        }
        if (!has(playerName, amount)) {
            return new EconomyResponse(0, getBalance(playerName), EconomyResponse.ResponseType.FAILURE, ConfigUtil.langConfig.economyMinLimit);
        }
        
        if (!EssentialAPI.getUserdata(playerName).subtractMoney(BigDecimal.valueOf(amount))) {
            return new EconomyResponse(0, getBalance(playerName), EconomyResponse.ResponseType.FAILURE, ConfigUtil.langConfig.economyMinLimit);
        }

        return new EconomyResponse(amount, getBalance(playerName), EconomyResponse.ResponseType.SUCCESS, ConfigUtil.langConfig.economyTake);
    }

    @Override
    public EconomyResponse withdrawPlayer(String playerName, String worldName, double amount) {
        return withdrawPlayer(playerName, amount);
    }

    @Override
    public EconomyResponse depositPlayer(String playerName, double amount) {
        if (playerName == null) {
            return new EconomyResponse(0, 0, EconomyResponse.ResponseType.FAILURE, ConfigUtil.langConfig.playerNotFound);
        }
        if (amount < 0) {
            return new EconomyResponse(0, 0, EconomyResponse.ResponseType.FAILURE, ConfigUtil.langConfig.amountError);
        }
        if (!EssentialAPI.hasUserdata(playerName)) {
            return new EconomyResponse(0, 0, EconomyResponse.ResponseType.FAILURE, ConfigUtil.langConfig.playerNotFound);
        }
        if (!EssentialAPI.getUserdata(playerName).addMoney(BigDecimal.valueOf(amount))) {
            return new EconomyResponse(0, getBalance(playerName), EconomyResponse.ResponseType.FAILURE, ConfigUtil.langConfig.economyMaxLimit);
        }
        return new EconomyResponse(amount, getBalance(playerName), EconomyResponse.ResponseType.SUCCESS, ConfigUtil.langConfig.economyGive);
    }

    @Override
    public EconomyResponse depositPlayer(String playerName, String worldName, double amount) {
        return depositPlayer(playerName, amount);
    }

    @Override
    public EconomyResponse createBank(String name, String player) {
        return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ConfigUtil.langConfig.economyBankNotSupport);
    }

    @Override
    public EconomyResponse deleteBank(String name) {
        return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ConfigUtil.langConfig.economyBankNotSupport);
    }

    @Override
    public EconomyResponse bankBalance(String name) {
        return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ConfigUtil.langConfig.economyBankNotSupport);
    }

    @Override
    public EconomyResponse bankHas(String name, double amount) {
        return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ConfigUtil.langConfig.economyBankNotSupport);
    }

    @Override
    public EconomyResponse bankWithdraw(String name, double amount) {
        return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ConfigUtil.langConfig.economyBankNotSupport);
    }

    @Override
    public EconomyResponse bankDeposit(String name, double amount) {
        return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ConfigUtil.langConfig.economyBankNotSupport);
    }

    @Override
    public EconomyResponse isBankOwner(String name, String playerName) {
        return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ConfigUtil.langConfig.economyBankNotSupport);
    }

    @Override
    public EconomyResponse isBankMember(String name, String playerName) {
        return new EconomyResponse(0, 0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, ConfigUtil.langConfig.economyBankNotSupport);
    }

    @Override
    public List<String> getBanks() {
        return Collections.emptyList();
    }

    @Override
    public boolean createPlayerAccount(String playerName) {
        if (hasAccount(playerName)) {
            return false;
        }
        EssentialAPI.load(playerName);
        return true;
    }

    @Override
    public boolean createPlayerAccount(String playerName, String worldName) {
        return createPlayerAccount(playerName);
    }


    private double getDoubleValue(final BigDecimal value) {
        double amount = value.doubleValue();
        if (new BigDecimal(amount).compareTo(value) > 0) {
            // closest double is bigger than the exact amount
            // -> get the previous double value to not return more money than the user has
            amount = Math.nextAfter(amount, Double.NEGATIVE_INFINITY);
        }
        return amount;
    }
    public void reloadConfig() {
        maxAmount = BigDecimal.valueOf(ConfigUtil.mainConfig.economy.maxAmount);
        minAmount = BigDecimal.valueOf(ConfigUtil.mainConfig.economy.minAmount);
    }
    
    public BigDecimal getMaxAmount() {
        return maxAmount;
    }
    
    public BigDecimal getMinAmount() {
        return minAmount;
    }
    public static String getMessage(String text, double nowAmount, double amount) {
        TorosamyEconomy economy = TorosamyEssential.economy;

        return MessageUtil.format(text
                .replaceAll("%player_name%",ConfigUtil.langConfig.economySystemName)
                .replaceAll("%min%",economy.format(ConfigUtil.mainConfig.economy.minAmount))
                .replaceAll("%max%",economy.format(ConfigUtil.mainConfig.economy.maxAmount))
                .replaceAll("%amount%",economy.format(amount))
                .replaceAll("%now_amount%",economy.format(nowAmount))
        );
    }
    public static String getMessage(String text, String playerName, double amount) {
        if (playerName == null) {
            return MessageUtil.format(ConfigUtil.langConfig.playerNotFound);
        }
        TorosamyEconomy economy = TorosamyEssential.economy;

        return MessageUtil.format(text
                .replaceAll("%player_name%",playerName)
                .replaceAll("%min%",economy.format(ConfigUtil.mainConfig.economy.minAmount))
                .replaceAll("%max%",economy.format(ConfigUtil.mainConfig.economy.maxAmount))
                .replaceAll("%amount%",economy.format(amount))
                .replaceAll("%now_amount%",economy.format(economy.getBalance(playerName)))
        );
    }

    public static String getMessage(String text, Player player, double amount) {
        TorosamyEconomy economy = TorosamyEssential.economy;

        return MessageUtil.format(text
                .replaceAll("%player_name%",player.getName())
                .replaceAll("%min%",economy.format(ConfigUtil.mainConfig.economy.minAmount))
                .replaceAll("%max%",economy.format(ConfigUtil.mainConfig.economy.maxAmount))
                .replaceAll("%amount%",economy.format(amount))
                .replaceAll("%now_amount%",economy.format(economy.getBalance(player.getName())))
        );
    }
}

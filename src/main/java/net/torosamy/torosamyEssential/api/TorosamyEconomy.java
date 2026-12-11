package net.torosamy.torosamyEssential.api;

import net.milkbowl.vault.economy.AbstractEconomy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyEssential.TorosamyEssential;
import net.torosamy.torosamyEssential.utils.ConfigUtil;
import net.torosamy.torosamyEssential.utils.InfoUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;

public class TorosamyEconomy extends AbstractEconomy {
    private static final ThreadLocal<DecimalFormat> FORMATTER = ThreadLocal.withInitial(
            () -> new DecimalFormat("#,##0.00", new DecimalFormatSymbols(Locale.ENGLISH)));

    @Override
    public String format(double amount) {
        String symbol = ConfigUtil.mainConfig.economy.currencySymbol;
        return (symbol == null ? "" : symbol) + FORMATTER.get().format(amount);
    }

    private BigDecimal maxAmount = BigDecimal.valueOf(ConfigUtil.mainConfig.economy.maxAmount);
    
    private BigDecimal minAmount = BigDecimal.valueOf(ConfigUtil.mainConfig.economy.minAmount);
    
    
    public TorosamyEconomy() {
    }
    
    @Override
    public boolean isEnabled() {
        return TorosamyEssential.getInstance().isEnabled();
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
    }

    @Override
    public boolean hasAccount(String playerName, String worldName) {
        return hasAccount(playerName);
    }

    @Override
    public double getBalance(String playerName) {
        if (!hasAccount(playerName)) {
            return 0;
        }
        
        return getDoubleValue(EssentialAPI.getUserdata(playerName).getMoney());
    }

    @Override
    public double getBalance(String playerName, String world) {
        return getBalance(playerName);
    }

    @Override
    public boolean has(String playerName, double amount) {
        if (!hasAccount(playerName) || !Double.isFinite(amount)) {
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
        if (!Double.isFinite(amount) || amount <= 0) {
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
        if (!Double.isFinite(amount) || amount <= 0) {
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

    // 返回: 是否执行接下来的操作
    public boolean cost(@NonNull CommandSender sender, @NonNull String bypassPermission, boolean enable, double costAmount) {
        if (sender instanceof ConsoleCommandSender) {
            return true;
        }

        if (!(sender instanceof Player player)) {
            return false;
        }

        if(!enable || player.hasPermission(bypassPermission)) {
            return true;
        }

        if (!has(player.getName(), costAmount)) {
            player.sendMessage(MessageUtil.component(ConfigUtil.langConfig.economyDeficiency));
            return false;
        }

        EconomyResponse response = withdrawPlayer(player.getName(), costAmount);
        if (response.type == EconomyResponse.ResponseType.FAILURE) {
            player.sendMessage(InfoUtil.economyMessage(response.errorMessage, player, costAmount));
            return false;
        }
        player.sendMessage(InfoUtil.economyMessage(ConfigUtil.langConfig.economyCost, player.getName(), costAmount));
        return true;
    }
}

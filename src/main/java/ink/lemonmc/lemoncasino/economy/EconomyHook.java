package ink.lemonmc.lemoncasino.economy;

import ink.lemonmc.lemoncasino.LemonCasino;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;

public class EconomyHook {

    private final LemonCasino plugin;
    private Economy economy;

    public EconomyHook(LemonCasino plugin) {
        this.plugin = plugin;
        setupEconomy();
    }

    public boolean setupEconomy() {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return economy != null;
    }

    public boolean isReady() {
        return economy != null;
    }

    public double getBalance(OfflinePlayer player) {
        return isReady() ? economy.getBalance(player) : 0.0;
    }

    public boolean has(OfflinePlayer player, double amount) {
        return isReady() && economy.has(player, amount);
    }

    public boolean withdraw(OfflinePlayer player, double amount) {
        return isReady() && economy.withdrawPlayer(player, amount).transactionSuccess();
    }

    public boolean deposit(OfflinePlayer player, double amount) {
        return isReady() && economy.depositPlayer(player, amount).transactionSuccess();
    }
}

package ink.lemonmc.lemoncasino;

import ink.lemonmc.lemoncasino.command.CasinoCommand;
import ink.lemonmc.lemoncasino.config.ConfigManager;
import ink.lemonmc.lemoncasino.economy.EconomyHook;
import ink.lemonmc.lemoncasino.listener.MenuListener;
import ink.lemonmc.lemoncasino.menu.CasinoMenuManager;
import ink.lemonmc.lemoncasino.storage.UserStorage;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class LemonCasino extends JavaPlugin {

    private ConfigManager configManager;
    private EconomyHook economyHook;
    private UserStorage userStorage;
    private CasinoMenuManager menuManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.economyHook = new EconomyHook(this);
        this.userStorage = new UserStorage(this);
        this.menuManager = new CasinoMenuManager(this);

        if (!economyHook.isReady()) {
            getLogger().warning("Vault economy provider not found! Bets will require Vault + an economy plugin (e.g. EssentialsX).");
        }

        CasinoCommand casinoCommand = new CasinoCommand(this);
        PluginCommand cmd = getCommand("casino");
        if (cmd != null) {
            cmd.setExecutor(casinoCommand);
            cmd.setTabCompleter(casinoCommand);
        }

        getServer().getPluginManager().registerEvents(new MenuListener(this), this);
        getLogger().info("LemonCasino enabled successfully on Paper/Leaf 1.21.11+!");
    }

    @Override
    public void onDisable() {
        getLogger().info("LemonCasino disabled.");
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public EconomyHook getEconomyHook() {
        return economyHook;
    }

    public UserStorage getUserStorage() {
        return userStorage;
    }

    public CasinoMenuManager getMenuManager() {
        return menuManager;
    }
}

package com.lemon.casino;

import com.lemon.casino.command.CasinoCommand;
import com.lemon.casino.listener.WheelInteractListener;
import com.lemon.casino.util.TextUtil;
import com.lemon.casino.wheel.RouletteWheelManager;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class LemonCasinoPlugin extends JavaPlugin {

    private FileConfiguration messagesConfig;
    private RouletteWheelManager wheelManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadMessagesConfig();

        this.wheelManager = new RouletteWheelManager(this);
        this.wheelManager.loadFromConfig();

        CasinoCommand cmd = new CasinoCommand(this);
        if (getCommand("lemoncasino") != null) {
            getCommand("lemoncasino").setExecutor(cmd);
            getCommand("lemoncasino").setTabCompleter(cmd);
        }

        getServer().getPluginManager().registerEvents(new WheelInteractListener(this), this);
        getLogger().info(TextUtil.colorize("&#FFB703LemonCasino enabled!"));
    }

    @Override
    public void onDisable() {
        if (wheelManager != null) {
            wheelManager.removeWheel();
        }
    }

    public RouletteWheelManager getWheelManager() {
        return wheelManager;
    }

    public void reloadAll() {
        reloadConfig();
        loadMessagesConfig();
    }

    private void loadMessagesConfig() {
        File file = new File(getDataFolder(), "messages.yml");
        if (!file.exists()) {
            saveResource("messages.yml", false);
        }
        messagesConfig = YamlConfiguration.loadConfiguration(file);
    }

    public String getPrefix() {
        return TextUtil.colorize(messagesConfig.getString("prefix", ""));
    }

    public String getMessage(String path) {
        String raw = messagesConfig.getString(path, "");
        raw = raw.replace("{prefix}", messagesConfig.getString("prefix", ""));
        return TextUtil.colorize(raw);
    }
}

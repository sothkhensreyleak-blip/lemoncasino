package ink.lemonmc.lemoncasino.config;

import ink.lemonmc.lemoncasino.LemonCasino;
import ink.lemonmc.lemoncasino.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.Map;

public class ConfigManager {

    private final LemonCasino plugin;
    private FileConfiguration messagesConfig;
    private File messagesFile;

    public ConfigManager(LemonCasino plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();

        messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
    }

    public boolean isAutoSmallCaps() {
        return plugin.getConfig().getBoolean("settings.auto-small-caps", true);
    }

    public boolean isRequireAgeConfirmation() {
        return plugin.getConfig().getBoolean("settings.require-age-confirmation", true);
    }

    public double getMinBet() {
        return plugin.getConfig().getDouble("settings.min-bet", 100.0);
    }

    public double getMaxBet() {
        return plugin.getConfig().getDouble("settings.max-bet", 100000.0);
    }

    public double getDefaultBet() {
        return plugin.getConfig().getDouble("settings.default-bet", 500.0);
    }

    public double getBetStep() {
        return plugin.getConfig().getDouble("settings.bet-step", 100.0);
    }

    public String getCurrencySymbol() {
        return plugin.getConfig().getString("settings.currency-symbol", "$");
    }

    public double getMultiplier(String key, double def) {
        return plugin.getConfig().getDouble("multipliers." + key, def);
    }

    public Sound getSound(String key, Sound fallback) {
        String name = plugin.getConfig().getString("sounds." + key, "");
        if (name == null || name.isEmpty()) return fallback;
        try {
            return Sound.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return fallback;
        }
    }

    public String getRawMessage(String path) {
        String prefix = messagesConfig.getString("prefix", "<gradient:#FFF200:#FF9900>ʟᴇᴍᴏɴ ᴄᴀꜱɪɴᴏ</gradient> &8» ");
        String msg = messagesConfig.getString(path, "&cMissing message: " + path);
        return msg.replace("%prefix%", prefix).replace("%currency%", getCurrencySymbol());
    }

    public Component getMessage(String path) {
        return TextUtil.format(getRawMessage(path), isAutoSmallCaps());
    }

    public Component getMessage(String path, Map<String, String> placeholders) {
        String raw = getRawMessage(path);
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            raw = raw.replace(entry.getKey(), entry.getValue());
        }
        return TextUtil.format(raw, isAutoSmallCaps());
    }

    public Component formatText(String raw) {
        return TextUtil.format(raw, isAutoSmallCaps());
    }
}

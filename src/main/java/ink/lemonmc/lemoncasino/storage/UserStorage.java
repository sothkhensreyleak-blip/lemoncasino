package ink.lemonmc.lemoncasino.storage;

import ink.lemonmc.lemoncasino.LemonCasino;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class UserStorage {

    private final LemonCasino plugin;
    private final File file;
    private FileConfiguration data;

    public UserStorage(LemonCasino plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "users.yml");
        reload();
    }

    public void reload() {
        if (!file.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("Could not create users.yml: " + e.getMessage());
            }
        }
        data = YamlConfiguration.loadConfiguration(file);
    }

    public boolean isAgeVerified(UUID uuid) {
        return data.getBoolean(uuid.toString() + ".age-verified", false);
    }

    public void setAgeVerified(UUID uuid, boolean verified) {
        data.set(uuid.toString() + ".age-verified", verified);
        save();
    }

    public double getSelectedBet(UUID uuid, double defaultBet) {
        return data.getDouble(uuid.toString() + ".selected-bet", defaultBet);
    }

    public void setSelectedBet(UUID uuid, double bet) {
        data.set(uuid.toString() + ".selected-bet", bet);
        save();
    }

    public void addStats(UUID uuid, double wagered, double won) {
        String base = uuid.toString();
        data.set(base + ".total-wagered", data.getDouble(base + ".total-wagered", 0.0) + wagered);
        data.set(base + ".total-won", data.getDouble(base + ".total-won", 0.0) + won);
        save();
    }

    private void save() {
        try {
            data.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save users.yml: " + e.getMessage());
        }
    }
}

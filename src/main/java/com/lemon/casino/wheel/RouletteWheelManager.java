package com.lemon.casino.wheel;

import com.lemon.casino.LemonCasinoPlugin;
import com.lemon.casino.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class RouletteWheelManager {

    private final LemonCasinoPlugin plugin;
    private final List<UUID> spawnedArmorStands = new ArrayList<>();
    private final List<Location> wheelBlocks = new ArrayList<>();
    private final List<ArmorStand> hologramLines = new ArrayList<>();
    private final Map<UUID, BetEntry> activeBets = new HashMap<>();

    private BukkitTask loopTask;
    private int currentCooldown;
    private boolean spinning = false;
    private int highlightIndex = 0;

    public record BetEntry(String choice, double amount) {}

    public RouletteWheelManager(LemonCasinoPlugin plugin) {
        this.plugin = plugin;
    }

    public void createWheel(Location center) {
        removeWheel();
        if (center.getWorld() == null) return;

        plugin.getConfig().set("wheel.center.world", center.getWorld().getName());
        plugin.getConfig().set("wheel.center.x", center.getX());
        plugin.getConfig().set("wheel.center.y", center.getY());
        plugin.getConfig().set("wheel.center.z", center.getZ());
        plugin.saveConfig();

        buildWheelEntities(center);
        startLoop(center);
    }

    public void loadFromConfig() {
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("wheel.center");
        if (sec == null) return;
        String worldName = sec.getString("world");
        if (worldName == null) return;
        World world = Bukkit.getWorld(worldName);
        if (world == null) return;
        Location center = new Location(world, sec.getDouble("x"), sec.getDouble("y"), sec.getDouble("z"));
        buildWheelEntities(center);
        startLoop(center);
    }

    private void buildWheelEntities(Location center) {
        World world = center.getWorld();
        if (world == null) return;

        double radius = plugin.getConfig().getDouble("wheel.radius", 5.5);
        Material zeroMat = Material.matchMaterial(plugin.getConfig().getString("wheel.blocks.zero", "LIME_WOOL"));
        Material blackMat = Material.matchMaterial(plugin.getConfig().getString("wheel.blocks.black", "BLACK_WOOL"));
        Material redMat = Material.matchMaterial(plugin.getConfig().getString("wheel.blocks.red", "RED_WOOL"));

        if (zeroMat == null) zeroMat = Material.LIME_WOOL;
        if (blackMat == null) blackMat = Material.BLACK_WOOL;
        if (redMat == null) redMat = Material.RED_WOOL;

        int totalSlots = 37;
        for (int i = 0; i < totalSlots; i++) {
            double angle = (2 * Math.PI * i) / totalSlots;
            double x = center.getX() + radius * Math.cos(angle);
            double z = center.getZ() + radius * Math.sin(angle);
            Location blockLoc = new Location(world, Math.floor(x) + 0.5, Math.floor(center.getY()), Math.floor(z) + 0.5);

            Material mat;
            String colorPrefix;
            if (i == 0) {
                mat = zeroMat;
                colorPrefix = "&a";
            } else if (i % 2 == 1) {
                mat = blackMat;
                colorPrefix = "&f";
            } else {
                mat = redMat;
                colorPrefix = "&c";
            }

            Block block = blockLoc.getBlock();
            block.setType(mat);
            wheelBlocks.add(blockLoc);

            ArmorStand numStand = (ArmorStand) world.spawnEntity(blockLoc.clone().add(0, 0.35, 0), EntityType.ARMOR_STAND);
            numStand.setVisible(false);
            numStand.setGravity(false);
            numStand.setMarker(true);
            numStand.setCustomName(TextUtil.colorize(colorPrefix + "&l" + i));
            numStand.setCustomNameVisible(true);
            spawnedArmorStands.add(numStand.getUniqueId());
        }

        double offsetY = plugin.getConfig().getDouble("wheel.hologram.offset-y", 3.5);
        List<String> lines = plugin.getConfig().getStringList("wheel.hologram.lines");
        for (int idx = 0; idx < lines.size(); idx++) {
            Location lineLoc = center.clone().add(0, offsetY - (idx * 0.32), 0);
            ArmorStand holo = (ArmorStand) world.spawnEntity(lineLoc, EntityType.ARMOR_STAND);
            holo.setVisible(false);
            holo.setGravity(false);
            holo.setMarker(true);
            holo.setCustomNameVisible(true);
            hologramLines.add(holo);
            spawnedArmorStands.add(holo.getUniqueId());
        }
        updateHologram(plugin.getConfig().getInt("settings.cooldown-seconds", 50));
    }

    private void updateHologram(int cooldown) {
        List<String> lines = plugin.getConfig().getStringList("wheel.hologram.lines");
        for (int i = 0; i < hologramLines.size() && i < lines.size(); i++) {
            String text = lines.get(i).replace("{cooldown}", String.valueOf(cooldown));
            hologramLines.get(i).setCustomName(TextUtil.colorize(text));
        }
    }

    private void startLoop(Location center) {
        if (loopTask != null) loopTask.cancel();
        currentCooldown = plugin.getConfig().getInt("settings.cooldown-seconds", 50);

        loopTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (spinning) return;

                updateHologram(currentCooldown);
                if (currentCooldown <= 0) {
                    spinWheel(center);
                    currentCooldown = plugin.getConfig().getInt("settings.cooldown-seconds", 50);
                } else {
                    currentCooldown--;
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    private void spinWheel(Location center) {
        if (wheelBlocks.isEmpty()) return;
        spinning = true;
        int totalTicks = plugin.getConfig().getInt("settings.spin-duration-ticks", 100);
        int winningNumber = new Random().nextInt(37);

        new BukkitRunnable() {
            int elapsed = 0;
            Material previousOriginal = null;
            int previousIdx = -1;

            @Override
            public void run() {
                if (previousIdx >= 0 && previousOriginal != null && previousIdx < wheelBlocks.size()) {
                    wheelBlocks.get(previousIdx).getBlock().setType(previousOriginal);
                }

                if (elapsed >= totalTicks) {
                    finishSpin(winningNumber);
                    spinning = false;
                    cancel();
                    return;
                }

                highlightIndex = (highlightIndex + 1) % wheelBlocks.size();
                Block currentBlock = wheelBlocks.get(highlightIndex).getBlock();
                previousOriginal = currentBlock.getType();
                previousIdx = highlightIndex;
                currentBlock.setType(Material.GOLD_BLOCK);

                elapsed += 4;
            }
        }.runTaskTimer(plugin, 0L, 4L);
    }

    private void finishSpin(int number) {
        String colorKey;
        String colorLabel;
        if (number == 0) {
            colorKey = "zero";
            colorLabel = "Green (0)";
        } else if (number % 2 == 1) {
            colorKey = "black";
            colorLabel = "Black";
        } else {
            colorKey = "red";
            colorLabel = "Red";
        }

        double mult = plugin.getConfig().getDouble("wheel.multipliers." + colorKey, 1.7);
        Bukkit.broadcastMessage(plugin.getMessage("wheel-result")
                .replace("{number}", String.valueOf(number))
                .replace("{color}", colorLabel));

        for (Map.Entry<UUID, BetEntry> entry : activeBets.entrySet()) {
            Player p = Bukkit.getPlayer(entry.getKey());
            if (p == null) continue;
            BetEntry bet = entry.getValue();
            boolean won = bet.choice().equalsIgnoreCase(colorKey) || bet.choice().equals(String.valueOf(number));
            if (won) {
                double payout = bet.amount() * mult;
                p.sendMessage(plugin.getMessage("wheel-win")
                        .replace("{payout}", String.format("%.2f", payout))
                        .replace("{mult}", String.valueOf(mult)));
            }
        }
        activeBets.clear();
    }

    public void placeBet(Player player, String choice, double amount) {
        activeBets.put(player.getUniqueId(), new BetEntry(choice, amount));
        player.sendMessage(plugin.getMessage("bet-placed")
                .replace("{amount}", String.format("%.2f", amount))
                .replace("{choice}", choice));
    }

    public boolean isWheelBlock(Location loc) {
        for (Location bLoc : wheelBlocks) {
            if (bLoc.getWorld() != null && bLoc.getWorld().equals(loc.getWorld())
                    && bLoc.getBlockX() == loc.getBlockX()
                    && bLoc.getBlockY() == loc.getBlockY()
                    && bLoc.getBlockZ() == loc.getBlockZ()) {
                return true;
            }
        }
        return false;
    }

    public void removeWheel() {
        if (loopTask != null) {
            loopTask.cancel();
            loopTask = null;
        }
        for (UUID uuid : spawnedArmorStands) {
            Entity e = Bukkit.getEntity(uuid);
            if (e != null) e.remove();
        }
        spawnedArmorStands.clear();
        hologramLines.clear();

        for (Location loc : wheelBlocks) {
            loc.getBlock().setType(Material.AIR);
        }
        wheelBlocks.clear();
    }
}

package com.lemon.casino.command;

import com.lemon.casino.LemonCasinoPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CasinoCommand implements CommandExecutor, TabCompleter {

    private final LemonCasinoPlugin plugin;

    public CasinoCommand(LemonCasinoPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Player only command.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(plugin.getPrefix() + "§fប្រើ: /" + label + " <create|remove|bet|reload>");
            return true;
        }

        String sub = args[0].toLowerCase();

        if (sub.equals("bet") && args.length >= 3) {
            String choice = args[1].toLowerCase();
            try {
                double amount = Double.parseDouble(args[2]);
                if (amount <= 0) return true;
                plugin.getWheelManager().placeBet(player, choice, amount);
            } catch (NumberFormatException ignored) {
                player.sendMessage(plugin.getPrefix() + "§cចំនួនទឹកប្រាក់មិនត្រឹមត្រូវ។");
            }
            return true;
        }

        if (!player.hasPermission("lemoncasino.admin")) {
            player.sendMessage(plugin.getMessage("no-permission"));
            return true;
        }

        switch (sub) {
            case "create" -> {
                plugin.getWheelManager().createWheel(player.getLocation());
                player.sendMessage(plugin.getMessage("wheel-created"));
            }
            case "remove" -> {
                plugin.getWheelManager().removeWheel();
                player.sendMessage(plugin.getMessage("wheel-removed"));
            }
            case "reload" -> {
                plugin.reloadAll();
                player.sendMessage(plugin.getMessage("reloaded"));
            }
            default -> player.sendMessage(plugin.getPrefix() + "§cពាក្យបញ្ជាមិនត្រឹមត្រូវ។");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("create", "remove", "bet", "reload");
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("bet")) {
            return Arrays.asList("red", "black", "zero", "0", "7", "14");
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("bet")) {
            return Arrays.asList("100", "500", "1000");
        }
        return Collections.emptyList();
    }
}

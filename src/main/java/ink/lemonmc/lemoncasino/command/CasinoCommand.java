package ink.lemonmc.lemoncasino.command;

import ink.lemonmc.lemoncasino.LemonCasino;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class CasinoCommand implements CommandExecutor, TabCompleter {

    private final LemonCasino plugin;

    public CasinoCommand(LemonCasino plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("lemoncasino.admin")) {
                sender.sendMessage(plugin.getConfigManager().getMessage("general.no-permission"));
                return true;
            }
            plugin.getConfigManager().reload();
            plugin.getUserStorage().reload();
            sender.sendMessage(plugin.getConfigManager().getMessage("general.reloaded"));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getConfigManager().getMessage("general.player-only"));
            return true;
        }

        if (!player.hasPermission("lemoncasino.use")) {
            player.sendMessage(plugin.getConfigManager().getMessage("general.no-permission"));
            return true;
        }

        plugin.getMenuManager().openMainMenu(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            if ("play".startsWith(args[0].toLowerCase())) completions.add("play");
            if (sender.hasPermission("lemoncasino.admin") && "reload".startsWith(args[0].toLowerCase())) {
                completions.add("reload");
            }
        }
        return completions;
    }
}

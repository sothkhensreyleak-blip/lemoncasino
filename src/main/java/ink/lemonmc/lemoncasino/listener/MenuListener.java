package ink.lemonmc.lemoncasino.listener;

import ink.lemonmc.lemoncasino.LemonCasino;
import ink.lemonmc.lemoncasino.game.RouletteColor;
import ink.lemonmc.lemoncasino.menu.MenuHolder;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class MenuListener implements Listener {

    private final LemonCasino plugin;

    public MenuListener(LemonCasino plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!(event.getInventory().getHolder() instanceof MenuHolder holder)) {
            return;
        }

        event.setCancelled(true);
        if (event.getClickedInventory() == null || event.getClickedInventory() != event.getInventory()) {
            return;
        }

        int slot = event.getSlot();
        Sound clickSound = plugin.getConfigManager().getSound("click", Sound.UI_BUTTON_CLICK);

        if (holder.getType() == MenuHolder.MenuType.AGE_CONFIRM) {
            if (slot == 11) {
                plugin.getUserStorage().setAgeVerified(player.getUniqueId(), true);
                player.playSound(player.getLocation(), clickSound, 1f, 1.2f);
                player.sendMessage(plugin.getConfigManager().getMessage("casino.age-confirmed"));
                plugin.getMenuManager().openRouletteMenu(player);
            } else if (slot == 15) {
                player.playSound(player.getLocation(), clickSound, 1f, 0.8f);
                player.closeInventory();
                player.sendMessage(plugin.getConfigManager().getMessage("casino.age-denied"));
            }
            return;
        }

        if (holder.getType() == MenuHolder.MenuType.ROULETTE) {
            if (plugin.getMenuManager().isSpinning(player.getUniqueId())) {
                return;
            }

            double step = plugin.getConfigManager().getBetStep() * (event.isShiftClick() ? 5.0 : 1.0);
            double current = plugin.getUserStorage().getSelectedBet(
                    player.getUniqueId(),
                    plugin.getConfigManager().getDefaultBet()
            );
            double min = plugin.getConfigManager().getMinBet();
            double max = plugin.getConfigManager().getMaxBet();

            if (slot == 28) {
                double updated = Math.max(min, current - step);
                plugin.getUserStorage().setSelectedBet(player.getUniqueId(), updated);
                player.playSound(player.getLocation(), clickSound, 1f, 0.9f);
                plugin.getMenuManager().refreshRouletteInventory(player, event.getInventory(), 0);
            } else if (slot == 34) {
                double updated = Math.min(max, current + step);
                plugin.getUserStorage().setSelectedBet(player.getUniqueId(), updated);
                player.playSound(player.getLocation(), clickSound, 1f, 1.2f);
                plugin.getMenuManager().refreshRouletteInventory(player, event.getInventory(), 0);
            } else if (slot == 38) {
                plugin.getMenuManager().startSpin(player, RouletteColor.RED);
            } else if (slot == 40) {
                plugin.getMenuManager().startSpin(player, RouletteColor.GREEN);
            } else if (slot == 42) {
                plugin.getMenuManager().startSpin(player, RouletteColor.BLACK);
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof MenuHolder) {
            event.setCancelled(true);
        }
    }
}

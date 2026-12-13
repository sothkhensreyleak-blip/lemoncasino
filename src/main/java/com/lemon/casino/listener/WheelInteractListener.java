package com.lemon.casino.listener;

import com.lemon.casino.LemonCasinoPlugin;
import com.lemon.casino.util.TextUtil;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public class WheelInteractListener implements Listener {

    private final LemonCasinoPlugin plugin;

    public WheelInteractListener(LemonCasinoPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onWheelClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block clicked = event.getClickedBlock();
        if (clicked == null) return;

        if (plugin.getWheelManager().isWheelBlock(clicked.getLocation())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(TextUtil.colorize(
                    "&#00E5FFប្រើ &#FFD700/lemoncasino bet <red|black|zero|0-36> <ចំនួន> &#00E5FFដើម្បីចាក់!"
            ));
        }
    }
}

package ink.lemonmc.lemoncasino.menu;

import ink.lemonmc.lemoncasino.LemonCasino;
import ink.lemonmc.lemoncasino.game.RouletteColor;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitTask;

import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class CasinoMenuManager {

    private final LemonCasino plugin;
    private final Set<UUID> spinningPlayers = new HashSet<>();
    private final DecimalFormat df = new DecimalFormat("#,##0.##");

    // 15-slot roulette wheel pattern: 7 Red, 7 Black, 1 Green
    private static final RouletteColor[] WHEEL_SEQUENCE = {
            RouletteColor.GREEN,
            RouletteColor.RED, RouletteColor.BLACK,
            RouletteColor.RED, RouletteColor.BLACK,
            RouletteColor.RED, RouletteColor.BLACK,
            RouletteColor.RED, RouletteColor.BLACK,
            RouletteColor.RED, RouletteColor.BLACK,
            RouletteColor.RED, RouletteColor.BLACK,
            RouletteColor.RED, RouletteColor.BLACK
    };

    public CasinoMenuManager(LemonCasino plugin) {
        this.plugin = plugin;
    }

    public boolean isSpinning(UUID uuid) {
        return spinningPlayers.contains(uuid);
    }

    public void openMainMenu(Player player) {
        if (plugin.getConfigManager().isRequireAgeConfirmation()
                && !plugin.getUserStorage().isAgeVerified(player.getUniqueId())) {
            openAgeConfirmationMenu(player);
            return;
        }
        openRouletteMenu(player);
    }

    public void openAgeConfirmationMenu(Player player) {
        MenuHolder holder = new MenuHolder(MenuHolder.MenuType.AGE_CONFIRM);
        Component title = plugin.getConfigManager().getMessage("menus.age-title");
        Inventory inv = Bukkit.createInventory(holder, 27, title);
        holder.setInventory(inv);

        ItemStack filler = createItem(Material.GRAY_STAINED_GLASS_PANE, "&8 ", List.of());
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, filler);
        }

        inv.setItem(11, createItem(
                Material.LIME_WOOL,
                "<gradient:#55FF55:#00CC66>ᴄᴏɴꜰɪʀᴍ (18+)</gradient>",
                List.of(
                        "&7ᴄʟɪᴄᴋ ᴛᴏ ᴄᴏɴꜰɪʀᴍ ʏᴏᴜ ᴀʀᴇ 18+",
                        "&7ᴀɴᴅ ᴇɴᴛᴇʀ &#FFD700ʟᴇᴍᴏɴ ᴄᴀꜱɪɴᴏ&7."
                )
        ));

        inv.setItem(13, createItem(
                Material.GOLD_INGOT,
                "<gradient:#FFF200:#FF9900>ʟᴇᴍᴏɴ ᴄᴀꜱɪɴᴏ</gradient>",
                List.of(
                        "&7ᴘʟᴇᴀꜱᴇ ᴘʟᴀʏ ʀᴇꜱᴘᴏɴꜱɪʙʟʏ.",
                        "&7ᴄᴏɴꜰɪʀᴍ ᴛᴏ ᴜɴʟᴏᴄᴋ ʀᴏᴜʟᴇᴛᴛᴇ."
                )
        ));

        inv.setItem(15, createItem(
                Material.RED_WOOL,
                "&#FF5555ᴅᴇᴄʟɪɴᴇ & ᴇxɪᴛ",
                List.of(
                        "&7ᴄʟɪᴄᴋ ᴛᴏ ᴄʟᴏꜱᴇ ᴛʜᴇ ᴄᴀꜱɪɴᴏ ᴍᴇɴᴜ."
                )
        ));

        player.playSound(player.getLocation(), plugin.getConfigManager().getSound("open-menu", Sound.BLOCK_NOTE_BLOCK_PLING), 1f, 1.2f);
        player.openInventory(inv);
    }

    public void openRouletteMenu(Player player) {
        MenuHolder holder = new MenuHolder(MenuHolder.MenuType.ROULETTE);
        Component title = plugin.getConfigManager().getMessage("menus.roulette-title");
        Inventory inv = Bukkit.createInventory(holder, 45, title);
        holder.setInventory(inv);

        refreshRouletteInventory(player, inv, 0);
        player.playSound(player.getLocation(), plugin.getConfigManager().getSound("open-menu", Sound.BLOCK_NOTE_BLOCK_PLING), 1f, 1.2f);
        player.openInventory(inv);
    }

    public void refreshRouletteInventory(Player player, Inventory inv, int wheelOffset) {
        ItemStack darkFiller = createItem(Material.BLACK_STAINED_GLASS_PANE, "&8 ", List.of());
        ItemStack yellowBorder = createItem(Material.YELLOW_STAINED_GLASS_PANE, "&8 ", List.of());

        for (int i = 0; i < 45; i++) {
            inv.setItem(i, darkFiller);
        }

        // Top & bottom indicator pointers at column 4 (slots 4 and 22)
        inv.setItem(4, createItem(Material.HOPPER, "<gradient:#FFF200:#FF9900>▼ ᴡɪɴɴɪɴɢ ꜱʟᴏᴛ ▼</gradient>", List.of()));
        inv.setItem(22, createItem(Material.NETHER_STAR, "<gradient:#FFF200:#FF9900>▲ ᴡɪɴɴɪɴɢ ꜱʟᴏᴛ ▲</gradient>", List.of()));

        // Roulette strip across row 2 (slots 9..17)
        for (int col = 0; col < 9; col++) {
            int seqIdx = Math.floorMod(wheelOffset + col, WHEEL_SEQUENCE.length);
            RouletteColor color = WHEEL_SEQUENCE[seqIdx];
            inv.setItem(9 + col, createItem(
                    color.getGlassMaterial(),
                    color.getDisplayName(),
                    List.of("&7ʀᴏᴜʟᴇᴛᴛᴇ ᴡʜᴇᴇʟ ꜱʟᴏᴛ")
            ));
        }

        // Side accents
        inv.setItem(0, yellowBorder);
        inv.setItem(8, yellowBorder);
        inv.setItem(36, yellowBorder);
        inv.setItem(44, yellowBorder);

        double currentBet = plugin.getUserStorage().getSelectedBet(
                player.getUniqueId(),
                plugin.getConfigManager().getDefaultBet()
        );
        double balance = plugin.getEconomyHook().getBalance(player);
        String sym = plugin.getConfigManager().getCurrencySymbol();

        // Bet adjustment buttons (Row 4: slots 28, 31, 34)
        inv.setItem(28, createItem(
                Material.RED_DYE,
                "&#FF5555- ᴅᴇᴄʀᴇᴀꜱᴇ ʙᴇᴛ",
                List.of(
                        "&7ᴄᴜʀʀᴇɴᴛ ʙᴇᴛ: &#FFD700" + sym + df.format(currentBet),
                        "&7ʟᴇꜰᴛ-ᴄʟɪᴄᴋ: &#FF5555-" + sym + df.format(plugin.getConfigManager().getBetStep()),
                        "&7ꜱʜɪꜰᴛ-ᴄʟɪᴄᴋ: &#FF5555-" + sym + df.format(plugin.getConfigManager().getBetStep() * 5)
                )
        ));

        inv.setItem(31, createItem(
                Material.SUNFLOWER,
                "<gradient:#FFF200:#FF9900>ʏᴏᴜʀ ʙᴇᴛ & ʙᴀʟᴀɴᴄᴇ</gradient>",
                List.of(
                        "&7ᴄᴜʀʀᴇɴᴛ ʙᴇᴛ: &#FFD700" + sym + df.format(currentBet),
                        "&7ʏᴏᴜʀ ʙᴀʟᴀɴᴄᴇ: &#55FF55" + sym + df.format(balance),
                        "&7ᴍɪɴ / ᴍᴀx: &f" + sym + df.format(plugin.getConfigManager().getMinBet())
                                + " &8/ &f" + sym + df.format(plugin.getConfigManager().getMaxBet())
                )
        ));

        inv.setItem(34, createItem(
                Material.LIME_DYE,
                "&#55FF55+ ɪɴᴄʀᴇᴀꜱᴇ ʙᴇᴛ",
                List.of(
                        "&7ᴄᴜʀʀᴇɴᴛ ʙᴇᴛ: &#FFD700" + sym + df.format(currentBet),
                        "&7ʟᴇꜰᴛ-ᴄʟɪᴄᴋ: &#55FF55+" + sym + df.format(plugin.getConfigManager().getBetStep()),
                        "&7ꜱʜɪꜰᴛ-ᴄʟɪᴄᴋ: &#55FF55+" + sym + df.format(plugin.getConfigManager().getBetStep() * 5)
                )
        ));

        // Bet placement buttons (Row 5: slots 38=RED, 40=GREEN, 42=BLACK)
        double redMult = plugin.getConfigManager().getMultiplier("red", 2.0);
        double greenMult = plugin.getConfigManager().getMultiplier("green", 14.0);
        double blackMult = plugin.getConfigManager().getMultiplier("black", 2.0);

        inv.setItem(38, createItem(
                Material.RED_WOOL,
                "&#FF4D4Dʙᴇᴛ ᴏɴ ʀᴇᴅ &7(" + redMult + "x)",
                List.of(
                        "&7ᴡᴀɢᴇʀ: &#FFD700" + sym + df.format(currentBet),
                        "&7ᴘᴏᴛᴇɴᴛɪᴀʟ ᴡɪɴ: &#55FF55" + sym + df.format(currentBet * redMult),
                        "",
                        "&#FFF066ᴄʟɪᴄᴋ ᴛᴏ ꜱᴘɪɴ!"
                )
        ));

        inv.setItem(40, createItem(
                Material.LIME_WOOL,
                "&#55FF55ʙᴇᴛ ᴏɴ ɢʀᴇᴇɴ &7(" + greenMult + "x)",
                List.of(
                        "&7ᴡᴀɢᴇʀ: &#FFD700" + sym + df.format(currentBet),
                        "&7ᴘᴏᴛᴇɴᴛɪᴀʟ ᴡɪɴ: &#55FF55" + sym + df.format(currentBet * greenMult),
                        "",
                        "&#FFF066ᴄʟɪᴄᴋ ᴛᴏ ꜱᴘɪɴ!"
                )
        ));

        inv.setItem(42, createItem(
                Material.BLACK_WOOL,
                "&#AAAAAAʙᴇᴛ ᴏɴ ʙʟᴀᴄᴋ &7(" + blackMult + "x)",
                List.of(
                        "&7ᴡᴀɢᴇʀ: &#FFD700" + sym + df.format(currentBet),
                        "&7ᴘᴏᴛᴇɴᴛɪᴀʟ ᴡɪɴ: &#55FF55" + sym + df.format(currentBet * blackMult),
                        "",
                        "&#FFF066ᴄʟɪᴄᴋ ᴛᴏ ꜱᴘɪɴ!"
                )
        ));
    }

    public void startSpin(Player player, RouletteColor chosenColor) {
        UUID uuid = player.getUniqueId();
        if (spinningPlayers.contains(uuid)) {
            player.sendMessage(plugin.getConfigManager().getMessage("casino.already-spinning"));
            return;
        }

        if (!plugin.getEconomyHook().isReady()) {
            player.sendMessage(plugin.getConfigManager().getMessage("general.economy-missing"));
            return;
        }

        double bet = plugin.getUserStorage().getSelectedBet(uuid, plugin.getConfigManager().getDefaultBet());
        double min = plugin.getConfigManager().getMinBet();
        double max = plugin.getConfigManager().getMaxBet();

        if (bet < min || bet > max) {
            player.sendMessage(plugin.getConfigManager().getMessage("casino.invalid-bet", Map.of(
                    "%min%", df.format(min),
                    "%max%", df.format(max)
            )));
            return;
        }

        if (!plugin.getEconomyHook().has(player, bet)) {
            player.sendMessage(plugin.getConfigManager().getMessage("casino.insufficient-funds", Map.of(
                    "%amount%", df.format(bet)
            )));
            return;
        }

        if (!plugin.getEconomyHook().withdraw(player, bet)) {
            return;
        }

        spinningPlayers.add(uuid);
        player.sendMessage(plugin.getConfigManager().getMessage("casino.spin-started", Map.of(
                "%amount%", df.format(bet),
                "%choice%", chosenColor.getDisplayName()
        )));

        final int totalSteps = ThreadLocalRandom.current().nextInt(26, 38);
        final int[] step = {0};
        final int[] offset = {ThreadLocalRandom.current().nextInt(WHEEL_SEQUENCE.length)};

        final BukkitTask[] taskHolder = new BukkitTask[1];
        taskHolder[0] = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline()) {
                spinningPlayers.remove(uuid);
                if (taskHolder[0] != null) taskHolder[0].cancel();
                return;
            }

            // Decelerate near the end of the spin
            int remaining = totalSteps - step[0];
            if (remaining < 6 && step[0] % 2 != 0) {
                step[0]++;
                return;
            }

            offset[0] = (offset[0] + 1) % WHEEL_SEQUENCE.length;
            step[0]++;

            if (player.getOpenInventory().getTopInventory().getHolder() instanceof MenuHolder holder
                    && holder.getType() == MenuHolder.MenuType.ROULETTE) {
                refreshRouletteInventory(player, player.getOpenInventory().getTopInventory(), offset[0]);
            }

            player.playSound(player.getLocation(), plugin.getConfigManager().getSound("spin-tick", Sound.BLOCK_NOTE_BLOCK_HAT), 0.8f, 1.3f);

            if (step[0] >= totalSteps) {
                if (taskHolder[0] != null) taskHolder[0].cancel();
                spinningPlayers.remove(uuid);

                // Winning slot is center slot (col = 4)
                int winningIndex = Math.floorMod(offset[0] + 4, WHEEL_SEQUENCE.length);
                RouletteColor result = WHEEL_SEQUENCE[winningIndex];

                if (result == chosenColor) {
                    double mult = plugin.getConfigManager().getMultiplier(chosenColor.name().toLowerCase(), 2.0);
                    double payout = bet * mult;
                    plugin.getEconomyHook().deposit(player, payout);
                    plugin.getUserStorage().addStats(uuid, bet, payout);

                    player.playSound(player.getLocation(), plugin.getConfigManager().getSound("win", Sound.ENTITY_PLAYER_LEVELUP), 1f, 1.1f);
                    player.sendMessage(plugin.getConfigManager().getMessage("casino.win", Map.of(
                            "%result%", result.getDisplayName(),
                            "%payout%", df.format(payout)
                    )));
                } else {
                    plugin.getUserStorage().addStats(uuid, bet, 0.0);
                    player.playSound(player.getLocation(), plugin.getConfigManager().getSound("lose", Sound.ENTITY_VILLAGER_NO), 1f, 0.9f);
                    player.sendMessage(plugin.getConfigManager().getMessage("casino.lose", Map.of(
                            "%result%", result.getDisplayName(),
                            "%amount%", df.format(bet)
                    )));
                }

                if (player.getOpenInventory().getTopInventory().getHolder() instanceof MenuHolder holder
                        && holder.getType() == MenuHolder.MenuType.ROULETTE) {
                    refreshRouletteInventory(player, player.getOpenInventory().getTopInventory(), offset[0]);
                }
            }
        }, 0L, 2L);
    }

    private ItemStack createItem(Material material, String name, List<String> loreLines) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(plugin.getConfigManager().formatText(name));
            if (loreLines != null && !loreLines.isEmpty()) {
                List<Component> lore = new ArrayList<>();
                for (String line : loreLines) {
                    lore.add(plugin.getConfigManager().formatText(line));
                }
                meta.lore(lore);
            }
            item.setItemMeta(meta);
        }
        return item;
    }
}

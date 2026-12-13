package ink.lemonmc.lemoncasino.game;

import org.bukkit.Material;

public enum RouletteColor {
    RED("&#FF4D4Dʀᴇᴅ", Material.RED_STAINED_GLASS_PANE, Material.RED_WOOL),
    BLACK("&#555555ʙʟᴀᴄᴋ", Material.BLACK_STAINED_GLASS_PANE, Material.BLACK_WOOL),
    GREEN("&#55FF55ɢʀᴇᴇɴ", Material.LIME_STAINED_GLASS_PANE, Material.LIME_WOOL);

    private final String displayName;
    private final Material glassMaterial;
    private final Material woolMaterial;

    RouletteColor(String displayName, Material glassMaterial, Material woolMaterial) {
        this.displayName = displayName;
        this.glassMaterial = glassMaterial;
        this.woolMaterial = woolMaterial;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getGlassMaterial() {
        return glassMaterial;
    }

    public Material getWoolMaterial() {
        return woolMaterial;
    }
}

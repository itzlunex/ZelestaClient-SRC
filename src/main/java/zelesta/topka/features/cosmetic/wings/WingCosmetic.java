package zelesta.topka.features.cosmetic.wings;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.cosmetic.CosmeticItem;
import zelesta.topka.features.cosmetic.CosmeticModel;
import zelesta.topka.features.cosmetic.CosmeticResources;
import zelesta.topka.features.cosmetic.CosmeticSlot;
import zelesta.topka.features.cosmetic.TextureStrip;

@Environment(EnvType.CLIENT)
public final class WingCosmetic implements CosmeticItem {
    public static final List<WingCosmetic> ALL = List.of(
        new WingCosmetic("baby_dragon_white", "Baby Dragon (White)", WingStyle.DRACONIC),
        new WingCosmetic("angel_white", "Angel (White)", WingStyle.ANGELIC),
        new WingCosmetic("demon_red", "Demon (Red)", WingStyle.DEMONIC),
        new WingCosmetic("demon_black", "Demon (Black)", WingStyle.DEMONIC),
        new WingCosmetic("pulse", "Pulse Wings", WingStyle.PULSE),
        new WingCosmetic("dark", "Dark Wings", WingStyle.DARK),
        new WingCosmetic("ghoul", "Ghoul Wings", WingStyle.GHOUL),
        new WingCosmetic("rocker", "Rocker Wings", WingStyle.ROCKER),
        new WingCosmetic("wota", "Wota Wings", WingStyle.WOTA),
        new WingCosmetic("trident", "Trident Wings", WingStyle.TRIDENT),
        new WingCosmetic("easter", "Easter Wings", WingStyle.EASTER),
        new WingCosmetic("blue_dragon", "Dragon Wings (Blue)", WingStyle.BLUE_DRAGON),
        new WingCosmetic("spider", "Spider Wings", WingStyle.SPIDER),
        new WingCosmetic("vulcano", "Vulcano Wings", WingStyle.VULCANO)
    );
    private static final TextureStrip TEXTURE_STRIP = new TextureStrip(10, 150L);
    private final String key;
    private final String displayName;
    public final CosmeticModel model;

    @Override
    public CosmeticSlot slot() {
        return CosmeticSlot.WINGS;
    }

    private WingCosmetic(String var1, String var2, WingStyle var3) {
        this.key = var1;
        this.displayName = var2;
        String s = "cosmetic/wings/" + var3.geometry;
        this.model = new CosmeticModel(
            s + ".geo.json",
            var3.procedural == null ? () -> CosmeticResources.read(s + ".animation.json") : null,
            var3.procedural,
            CosmeticResources.id("textures/cosmetic/wings/" + var1 + ".png"),
            var3 == WingStyle.WOTA ? TEXTURE_STRIP : TextureStrip.STATIC,
            var3.scale,
            0.0F,
            var3.offsetY,
            var3.offsetZ,
            0.0F
        );
    }

    @Override
    public String key() {
        return this.key;
    }

    @Override
    public String displayName() {
        return this.displayName;
    }
}

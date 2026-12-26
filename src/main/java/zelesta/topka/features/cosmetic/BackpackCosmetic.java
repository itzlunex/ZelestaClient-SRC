package zelesta.topka.features.cosmetic;

import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class BackpackCosmetic implements CosmeticItem {
    private static final String TEXT = "{\"animation\":{\"loop\":true,\"animation_length\":2.0,\"bones\":{\"MagicCube\":{\"rotation\":{\"0.0\":[0,0,0],\"1.0\":[0,180,0],\"2.0\":[0,360,0]},\"position\":{\"0.0\":[0,0,0],\"1.0\":[0,0.425,0],\"2.0\":[0,0,0]}}}}}";
    public static final List<BackpackCosmetic> ALL = List.of(
        new BackpackCosmetic("hermes", "Hermes", 0.0F, null),
        new BackpackCosmetic("lui_vuitton", "Lui Vuitton", 0.0F, null),
        new BackpackCosmetic("gucci", "Gucci", 0.0F, null),
        new BackpackCosmetic("nike", "Nike", 0.0F, null),
        new BackpackCosmetic("adidas", "Adidas", 0.0F, null),
        new BackpackCosmetic("labubu", "Labubu", 0.0F, null),
        new BackpackCosmetic("snoopy", "Snoopy", 0.0F, null),
        new BackpackCosmetic(
            "mage_staff",
            "Mage Staff",
            180.0F,
            () -> "{\"animation\":{\"loop\":true,\"animation_length\":2.0,\"bones\":{\"MagicCube\":{\"rotation\":{\"0.0\":[0,0,0],\"1.0\":[0,180,0],\"2.0\":[0,360,0]},\"position\":{\"0.0\":[0,0,0],\"1.0\":[0,0.425,0],\"2.0\":[0,0,0]}}}}}"
        )
    );
    private final String key;
    private final String displayName;
    public final CosmeticModel model;

    @Override
    public CosmeticSlot slot() {
        return CosmeticSlot.BACKPACKS;
    }

    private BackpackCosmetic(String text, String displayName, float rotationY, Supplier<String> supplier) {
        this.key = text;
        this.displayName = displayName;
        this.model = new CosmeticModel(
            "cosmetic/backpacks/" + text + ".geo.json",
            supplier,
            null,
            CosmeticResources.id("textures/cosmetic/backpacks/" + text + ".png"),
            TextureStrip.STATIC,
            1.0F,
            0.0F,
            -0.15F,
            0.0F,
            rotationY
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

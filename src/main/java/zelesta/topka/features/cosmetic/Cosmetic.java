package zelesta.topka.features.cosmetic;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Cosmetic implements CosmeticItem {
    private static final float FLOAT_VALUE = 0.53125F;
    private static final float FLOAT_VALUE_2 = 0.0F;
    public static final List<Cosmetic> ALL = List.of(
        new Cosmetic("black_cat", "Black Cat", "black_cat", 0.53125F),
        new Cosmetic("santa_hat", "Santa Hat", "santa_hat", 0.53125F),
        new Cosmetic("arcteryx_black", "Arc'teryx Black", "arcteryx", 0.0F),
        new Cosmetic("arcteryx_white", "Arc'teryx White", "arcteryx", 0.0F),
        new Cosmetic("corteiz_black", "Corteiz Black", "corteiz", 0.0F),
        new Cosmetic("corteiz_white", "Corteiz White", "corteiz", 0.0F),
        new Cosmetic("cp_company_black", "CP Company Black", "cp_company", 0.0F),
        new Cosmetic("cp_company_white", "CP Company White", "cp_company", 0.0F)
    );
    private final String key;
    private final String displayName;
    public final CosmeticModel model;

    @Override
    public CosmeticSlot slot() {
        return CosmeticSlot.HATS;
    }

    private Cosmetic(String text, String displayName, String text2, float offsetY) {
        this.key = text;
        this.displayName = displayName;
        this.model = new CosmeticModel(
            "cosmetic/hats/" + text2 + ".geo.json",
            null,
            null,
            CosmeticResources.id("textures/cosmetic/hats/" + text + ".png"),
            TextureStrip.STATIC,
            1.0F,
            0.0F,
            offsetY,
            0.0F,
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

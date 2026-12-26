package zelesta.topka.features.module.impl.render.pet;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum CatColor {
    GINGER("Ginger", -2061778, -4693990, -876380, -9816),
    BLACK("Black", -13948111, -15592938, -3569005, -11184802),
    WHITE("White", -790294, -2961722, -543810, -1);

    public final String label;
    public final int fur;
    public final int furDark;
    public final int pink;
    public final int tuft;

    private CatColor(String label, int fur, int furDark, int pink, int tuft) {
        this.label = label;
        this.fur = fur;
        this.furDark = furDark;
        this.pink = pink;
        this.tuft = tuft;
    }

    public static CatColor byLabel(String catColor) {
        for (CatColor catColor2 : values()) {
            if (catColor2.label.equals(catColor)) {
                return catColor2;
            }
        }

        return GINGER;
    }
}

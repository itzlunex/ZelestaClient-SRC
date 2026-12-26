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

    private CatColor(String var3, int var4, int var5, int var6, int var7) {
        this.label = var3;
        this.fur = var4;
        this.furDark = var5;
        this.pink = var6;
        this.tuft = var7;
    }

    public static CatColor byLabel(String var0) {
        for (CatColor catcolor : values()) {
            if (catcolor.label.equals(var0)) {
                return catcolor;
            }
        }

        return GINGER;
    }
}

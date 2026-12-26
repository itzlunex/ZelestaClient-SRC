package zelesta.hud.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class RowLayout {
    public final float totalW;
    public final float totalH;
    public final float rowsH;
    public final float rowGap;
    public final float join;
    public final float headerGap;
    public final float headerY;
    public final float rowsY;
    public final float iconX;
    public final float titleX;
    public final float titleW;

    private RowLayout(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11) {
        this.totalW = var1;
        this.totalH = var2;
        this.rowsH = var3;
        this.rowGap = var4;
        this.join = var5;
        this.headerGap = var6;
        this.headerY = var7;
        this.rowsY = var8;
        this.iconX = var9;
        this.titleX = var10;
        this.titleW = var11;
    }

    public static RowLayout of(
        RowLayout.Data_ag var0,
        float var1,
        float var2,
        float[] var3,
        float var4,
        float var5,
        boolean var6,
        boolean var7,
        boolean var8,
        boolean var9,
        boolean var10,
        boolean var11,
        float var12
    ) {
        float f = var6 ? (var12 > 0.0F ? var12 + var0.spacing() : var0.spacing()) : var0.split();
        float f1 = var7 ? 0.0F : var0.split();
        float f2 = var8 ? 0.0F : var0.split();
        float f3 = var7 ? 0.0F : var0.split();
        float f4 = 0.0F;

        for (float f5 : var3) {
            f4 = Math.max(f4, f5);
        }

        float f12 = var9 ? 0.0F : var0.row() + f2 + var4 + var0.pad() * 2.0F;
        float f13 = Math.max(Math.max(var5, f12), f4);
        int i = var3.length;
        float f14 = i > 0 ? (float)i * var0.row() + (float)(i - 1) * f1 : 0.0F;
        float f6 = var9 ? f14 : f14 + (i > 0 ? f3 : 0.0F) + var0.row();
        float f7 = var10 ? var2 + f14 + (i > 0 ? f3 : 0.0F) : var2;
        float f8 = !var9 && !var10 ? var2 + var0.row() + f3 : var2;
        float f9 = var11 ? var1 + f13 - var0.row() : var1;
        float f10 = var11 ? var1 : var1 + var0.row() + f2;
        float f11 = f13 - var0.row() - f2;
        return new RowLayout(f13, f6, f14, f1, f, f2, f7, f8, f9, f10, f11);
    }

    public static float rowWidth(float[] var0, float var1) {
        float f = var0.length > 1 ? (float)(var0.length - 1) * var1 : 0.0F;

        for (float f1 : var0) {
            f += f1;
        }

        return f;
    }

    @Environment(EnvType.CLIENT)
    public static record Data_ag(float row, float pad, float spacing, float split) {
    }
}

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

    private RowLayout(float totalW, float totalH, float rowsH, float rowGap, float join, float headerGap, float headerY, float rowsY, float iconX, float titleX, float titleW) {
        this.totalW = totalW;
        this.totalH = totalH;
        this.rowsH = rowsH;
        this.rowGap = rowGap;
        this.join = join;
        this.headerGap = headerGap;
        this.headerY = headerY;
        this.rowsY = rowsY;
        this.iconX = iconX;
        this.titleX = titleX;
        this.titleW = titleW;
    }

    public static RowLayout of(
        RowLayout.Data_ag data,
        float x,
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
        float join = var6 ? (var12 > 0.0F ? var12 + data.spacing() : data.spacing()) : data.split();
        float rowGap = var7 ? 0.0F : data.split();
        float headerGap = var8 ? 0.0F : data.split();
        float f3 = var7 ? 0.0F : data.split();
        float f4 = 0.0F;

        for (float f5 : var3) {
            f4 = Math.max(f4, f5);
        }

        float f12 = var9 ? 0.0F : data.row() + headerGap + var4 + data.pad() * 2.0F;
        float totalW = Math.max(Math.max(var5, f12), f4);
        int i = var3.length;
        float rowsH = i > 0 ? (float)i * data.row() + (float)(i - 1) * rowGap : 0.0F;
        float totalH = var9 ? rowsH : rowsH + (i > 0 ? f3 : 0.0F) + data.row();
        float headerY = var10 ? var2 + rowsH + (i > 0 ? f3 : 0.0F) : var2;
        float rowsY = !var9 && !var10 ? var2 + data.row() + f3 : var2;
        float iconX = var11 ? x + totalW - data.row() : x;
        float titleX = var11 ? x : x + data.row() + headerGap;
        float titleW = totalW - data.row() - headerGap;
        return new RowLayout(totalW, totalH, rowsH, rowGap, join, headerGap, headerY, rowsY, iconX, titleX, titleW);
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

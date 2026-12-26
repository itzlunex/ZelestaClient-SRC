package zelesta.hud.module.impl.hud;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.hud.SnapEdges;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.HudModules;
import zelesta.topka.features.module.impl.render.RealisticCars;
import zelesta.topka.features.module.impl.render.cars.CarController;

@Environment(EnvType.CLIENT)
public final class CarDashModule extends HudElement {
    private static final float FLOAT_VALUE = 116.0F;
    private static final float FLOAT_VALUE_2 = 38.0F;
    private static final RealisticCars.Dash N3 = new RealisticCars.Dash(96.0F, 0.62F, "3", null);
    private RealisticCars.Dash dash;
    private float floatValue;
    private float floatValue2;
    private long longValue;
    private String text;
    private String text2;
    private float floatValue3;

    public CarDashModule() {
        super("car_dash", false, HudAnchor.BOTTOM_RIGHT, -8.0F, -8.0F);
    }

    public static void sync(boolean var0) {
        HudModule hudmodule = HudModules.byId("car_dash");
        if (hudmodule != null) {
            hudmodule.setState(var0);
        }
    }

    @Override
    public int icon() {
        return 57791;
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        if (this.dash != null) {
            DrawContext drawcontext = var1.penalizedPathLength;
            float f = Math.min(var3, 38.0F);
            PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
            piecestyle$cell.w = var2;
            piecestyle$cell.h = f;
            piecestyle$cell.fill = -16777216;
            PieceStyle.el(drawcontext, var1, piecestyle$cell);
            float f1 = (f - 10.0F) / 2.0F;
            int i = Math.round(this.floatValue * 10.0F);
            String s = i < 1000 ? i / 10 + "." + i % 10 : Integer.toString(Math.round(this.floatValue));
            PieceStyle.txt(drawcontext, var1, s, 8.0F, f1, 21.0F, -1250062, true, 0);
            PieceStyle.txt(drawcontext, var1, "km/h", var2 - 39.0F, f1 + 1.0F, 11.0F, -7631975, false, 1);
            int j = var1.accent();
            var1.fill(var2 - 29.0F, f1 - 9.0F, 22.0F, 18.0F, 6.0F, 805306368 | j & 16777215);
            PieceStyle.txt(drawcontext, var1, this.dash.gear(), var2 - 18.0F, f1, 15.0F, j, true, 2);
            float f2 = (var2 - 14.0F) / 18.0F;

            for (int k = 0; k < 18; k++) {
                float f3 = 8.0F + (float)k * f2;
                float f4 = Math.clamp(18.0F * this.floatValue2 - (float)k, 0.0F, 1.0F);
                int l = k >= 16 ? -36760 : j;
                var1.fill(f3, f - 10.0F, f2 - 2.0F, 4.0F, 1.2F, l & 16777215 | 905969664);
                var1.fill(f3, f - 10.0F, (f2 - 2.0F) * f4, 4.0F, 1.2F, l);
            }

            float f5 = var3 - 38.0F - 4.0F;
            if (this.dash.track() != null && f5 > 1.0F) {
                float f6 = var1.getAlpha;

                try {
                    var1.getAlpha = var1.getAlpha * Math.clamp(f5 / 20.0F, 0.0F, 1.0F);
                    PieceStyle.Cell piecestyle$cell1 = new PieceStyle.Cell();
                    piecestyle$cell1.y = 42.0F;
                    piecestyle$cell1.w = var2;
                    piecestyle$cell1.h = f5;
                    piecestyle$cell1.fill = -16777216;
                    piecestyle$cell1.fontSize = 12.0F;
                    piecestyle$cell1.color = -7631975;
                    if (!this.dash.track().equals(this.text) || this.floatValue3 != var2) {
                        this.text = this.dash.track();
                        this.floatValue3 = var2;
                        int i1 = Math.min(30, this.text.length());

                        do {
                            this.text2 = PieceStyle.clip(this.text, i1--);
                        } while (i1 > 1 && PieceStyle.measureText(var1, this.text2, 12.0F, false) > var2 - 16.0F);
                    }

                    piecestyle$cell1.text = this.text2;
                    PieceStyle.el(drawcontext, var1, piecestyle$cell1);
                } finally {
                    var1.getAlpha = f6;
                }
            }
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        RealisticCars.Dash realisticcars$dash = var1.preview ? N3 : (this.hasEnoughInfo(var1) ? RealisticCars.dash(var1.partialTick) : null);
        if (realisticcars$dash != null) {
            this.dash = realisticcars$dash;
            long i = System.nanoTime();
            float f = (float)(i - this.longValue) * 1.0E-9F;
            this.longValue = i;
            boolean flag = var1.preview || f > 0.25F || this.presence.getFloat() < 0.01F || !HudModules.hud().animations();
            this.floatValue = this.floatValue + (realisticcars$dash.kmh() - this.floatValue) * (flag ? 1.0F : 1.0F - (float)Math.exp((double)(-f * 15.0F)));
            this.floatValue2 = this.floatValue2 + (realisticcars$dash.rpm() - this.floatValue2) * (flag ? 1.0F : 1.0F - (float)Math.exp((double)(-f * 22.0F)));
        }

        return new Measure(116.0F, 38.0F + (float)(this.dash != null && this.dash.track() != null ? 24 : 0));
    }

    public static float[] freeCorner(float var0, float var1, List<float[]> var2, float var3, float var4) {
        float f = Math.max(0.0F, var3 - var0 - 8.0F);
        float f1 = Math.max(0.0F, var4 - var1 - 8.0F);
        float f2 = Math.min(f, 8.0F);
        float f3 = Math.min(f1, 8.0F);
        float f4 = 6.0F;
        if (SnapEdges.free(f - f4, f1 - f4, var0 + f4 * 2.0F, var1 + f4 * 2.0F, var2)) {
            return new float[]{f, f1};
        } else if (SnapEdges.free(f - f4, f3 - f4, var0 + f4 * 2.0F, var1 + f4 * 2.0F, var2)) {
            return new float[]{f, f3};
        } else {
            return SnapEdges.free(f2 - f4, f3 - f4, var0 + f4 * 2.0F, var1 + f4 * 2.0F, var2)
                ? new float[]{f2, f3}
                : SnapEdges.nearestFree(f, f1, var0, var1, var2, f4, var3, var4, SnapEdges.Data_w.UPWARD, 0);
        }
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext var1) {
        return CarController.driving() && !CarController.entering();
    }

    @Override
    public float popScale(float var1) {
        return 0.92F + 0.08F * var1;
    }
}

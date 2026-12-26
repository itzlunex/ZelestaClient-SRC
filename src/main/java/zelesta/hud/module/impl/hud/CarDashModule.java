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
    private static final float FLOAT_VALUE_13 = 116.0F;
    private static final float FLOAT_VALUE_14 = 38.0F;
    private static final RealisticCars.Dash N3 = new RealisticCars.Dash(96.0F, 0.62F, "3", null);
    private RealisticCars.Dash dash;
    private float floatValue;
    private float floatValue2;
    private long lastTime;
    private String text;
    private String text2;
    private float floatValue3;

    public CarDashModule() {
        super("car_dash", false, HudAnchor.BOTTOM_RIGHT, -8.0F, -8.0F);
    }

    public static void sync(boolean state) {
        HudModule hudModule = HudModules.byId("car_dash");
        if (hudModule != null) {
            hudModule.setState(state);
        }
    }

    @Override
    public int icon() {
        return 57791;
    }

    @Override
    public void render(HudContext hud, float w, float contentHeight) {
        if (this.dash != null) {
            DrawContext penalizedPathLength = hud.penalizedPathLength;
            float contentHeight2 = Math.min(contentHeight, 38.0F);
            PieceStyle.Cell cell = new PieceStyle.Cell();
            cell.w = w;
            cell.h = contentHeight2;
            cell.fill = -16777216;
            PieceStyle.el(penalizedPathLength, hud, cell);
            float centerY = (contentHeight2 - 10.0F) / 2.0F;
            int i = Math.round(this.floatValue * 10.0F);
            String text = i < 1000 ? i / 10 + "." + i % 10 : Integer.toString(Math.round(this.floatValue));
            PieceStyle.txt(penalizedPathLength, hud, text, 8.0F, centerY, 21.0F, -1250062, true, 0);
            PieceStyle.txt(penalizedPathLength, hud, "km/h", w - 39.0F, centerY + 1.0F, 11.0F, -7631975, false, 1);
            int accent = hud.accent();
            hud.fill(w - 29.0F, centerY - 9.0F, 22.0F, 18.0F, 6.0F, 805306368 | accent & 16777215);
            PieceStyle.txt(penalizedPathLength, hud, this.dash.gear(), w - 18.0F, centerY, 15.0F, accent, true, 2);
            float f2 = (w - 14.0F) / 18.0F;

            for (int k = 0; k < 18; k++) {
                float x = 8.0F + (float)k * f2;
                float clamped = Math.clamp(18.0F * this.floatValue2 - (float)k, 0.0F, 1.0F);
                int accent2 = k >= 16 ? -36760 : accent;
                hud.fill(x, contentHeight2 - 10.0F, f2 - 2.0F, 4.0F, 1.2F, accent2 & 16777215 | 905969664);
                hud.fill(x, contentHeight2 - 10.0F, (f2 - 2.0F) * clamped, 4.0F, 1.2F, accent2);
            }

            float h = contentHeight - 38.0F - 4.0F;
            if (this.dash.track() != null && h > 1.0F) {
                float getAlpha = hud.getAlpha;

                try {
                    hud.getAlpha = hud.getAlpha * Math.clamp(h / 20.0F, 0.0F, 1.0F);
                    PieceStyle.Cell cell2 = new PieceStyle.Cell();
                    cell2.y = 42.0F;
                    cell2.w = w;
                    cell2.h = h;
                    cell2.fill = -16777216;
                    cell2.fontSize = 12.0F;
                    cell2.color = -7631975;
                    if (!this.dash.track().equals(this.text) || this.floatValue3 != w) {
                        this.text = this.dash.track();
                        this.floatValue3 = w;
                        int textLength = Math.min(30, this.text.length());

                        do {
                            this.text2 = PieceStyle.clip(this.text, textLength--);
                        } while (textLength > 1 && PieceStyle.measureText(hud, this.text2, 12.0F, false) > w - 16.0F);
                    }

                    cell2.text = this.text2;
                    PieceStyle.el(penalizedPathLength, hud, cell2);
                } finally {
                    hud.getAlpha = getAlpha;
                }
            }
        }
    }

    @Override
    public Measure measure(HudContext context) {
        RealisticCars.Dash dash = context.preview ? N3 : (this.hasEnoughInfo(context) ? RealisticCars.dash(context.partialTick) : null);
        if (dash != null) {
            this.dash = dash;
            long now = System.nanoTime();
            float f = (float)(now - this.lastTime) * 1.0E-9F;
            this.lastTime = now;
            boolean flag = context.preview || f > 0.25F || this.presence.getFloat() < 0.01F || !HudModules.hud().animations();
            this.floatValue = this.floatValue + (dash.kmh() - this.floatValue) * (flag ? 1.0F : 1.0F - (float)Math.exp((double)(-f * 15.0F)));
            this.floatValue2 = this.floatValue2 + (dash.rpm() - this.floatValue2) * (flag ? 1.0F : 1.0F - (float)Math.exp((double)(-f * 22.0F)));
        }

        return new Measure(116.0F, 38.0F + (float)(this.dash != null && this.dash.track() != null ? 24 : 0));
    }

    public static float[] freeCorner(float bound, float bound2, List<float[]> list, float width, float height) {
        float bound3 = Math.max(0.0F, width - bound - 8.0F);
        float homeY = Math.max(0.0F, height - bound2 - 8.0F);
        float bound4 = Math.min(bound3, 8.0F);
        float bound5 = Math.min(homeY, 8.0F);
        float f4 = 6.0F;
        if (SnapEdges.free(bound3 - f4, homeY - f4, bound + f4 * 2.0F, bound2 + f4 * 2.0F, list)) {
            return new float[]{bound3, homeY};
        } else if (SnapEdges.free(bound3 - f4, bound5 - f4, bound + f4 * 2.0F, bound2 + f4 * 2.0F, list)) {
            return new float[]{bound3, bound5};
        } else {
            return SnapEdges.free(bound4 - f4, bound5 - f4, bound + f4 * 2.0F, bound2 + f4 * 2.0F, list)
                ? new float[]{bound4, bound5}
                : SnapEdges.nearestFree(bound3, homeY, bound, bound2, list, f4, width, height, SnapEdges.Data_w.UPWARD, 0);
        }
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext context) {
        return CarController.driving() && !CarController.entering();
    }

    @Override
    public float popScale(float alpha) {
        return 0.92F + 0.08F * alpha;
    }
}

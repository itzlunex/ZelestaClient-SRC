package zelesta.hud.module.impl.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.hud.Dockable;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.render.HudColors;

@Environment(EnvType.CLIENT)
public abstract class InfoHudElement extends HudElement implements Dockable {
    private static final float FLOAT_VALUE_36 = 16.0F;
    private static final float FLOAT_VALUE_37 = 7.0F;
    private static final float FLOAT_VALUE_38 = 7.4F;
    private static final float FLOAT_VALUE_39 = 6.2F;
    private static final float FLOAT_VALUE_40 = 30.0F;
    private static final int INT_VALUE_4 = 30;
    private final HudBooleanSetting showIcon = this.add(new HudBooleanSetting("show_icon", true)).translatedAs("zelesta.hud.info");
    private final HudBooleanSetting graph;
    private final float[] floatValues = new float[30];
    private int intValue;
    private int intValue2;
    private final PieceLayout pieceLayout5;

    public int tint(HudContext hud) {
        return hud.accent();
    }

    public InfoHudElement(String text, HudAnchor bottomRight, float defaultValue, float defaultValue2, boolean var5) {
        super(text, false, bottomRight, defaultValue, defaultValue2);
        this.graph = var5 ? this.add(new HudBooleanSetting("graph", true)).translatedAs("zelesta.hud.info") : null;
        this.pieceLayout5 = this.pieces().icon(PieceLayout.IconSide.LEFT).build();
    }

    public abstract String value(HudContext hud);

    public final void values(float var1) {
        this.floatValues[this.intValue] = var1;
        this.intValue = (this.intValue + 1) % 30;
        this.intValue2 = Math.min(30, this.intValue2 + 1);
    }

    public String unit(HudContext hud) {
        return "";
    }

    @Override
    public void render(HudContext hud, float innerWidth, float contentHeight) {
        int color = this.tint(hud);
        boolean flag = this.showIcon.isOn() && this.pieceLayout5.iconRight();
        float x = hud.animate("info:iconX", flag ? innerWidth - 19.0F : 7.0F, 0.34, 0.9);
        float x2 = this.showIcon.isOn() && !flag ? 19.0F : 7.0F;
        if (this.showIcon.isOn()) {
            hud.icon(this.valueIcon(), x + 6.0F, contentHeight / 2.0F, 8.5F, color);
            this.pieceLayout5.piece(hud, "icon", x, contentHeight / 2.0F - 6.0F, 12.0F, 12.0F);
        }

        String text = this.value(hud);
        String text2 = this.unit(hud);
        float f2 = hud.semibold.centeredBaseline(contentHeight / 2.0F, 6.993F);
        x2 += hud.textAtBaseline(hud.semibold, text, x2, f2, 7.4F, hud.getName);
        if (!text2.isEmpty()) {
            x2 += 3.0F;
            x2 += hud.textAtBaseline(hud.regular, text2, x2, f2, 6.2F, hud.secondary);
        }

        this.pieceLayout5.piece(hud, "col0", x2, 2.0F, Math.max(1.0F, x2 - x2), contentHeight - 4.0F);
        if (this.isGraphVisible()) {
            this.drawGraphLine(hud, x2 + 6.0F, 4.0F, 30.0F, contentHeight - 8.0F, color);
        }
    }

    @Override
    public Measure measure(HudContext context) {
        String text = this.value(context);
        String text2 = this.unit(context);
        float f = 7.0F + (float)(this.showIcon.isOn() ? 12 : 0) + context.textWidth(context.semibold, text, 7.4F);
        if (!text2.isEmpty()) {
            f += 3.0F + context.textWidth(context.regular, text2, 6.2F);
        }

        if (this.isGraphVisible()) {
            f += 36.0F;
        }

        return new Measure(f + 7.0F, 16.0F);
    }

    @Override
    public int dockIcon() {
        return this.valueIcon();
    }

    @Override
    public String dockText(HudContext hud) {
        String s = this.unit(hud);
        return s.isEmpty() ? this.value(hud) : this.value(hud) + " " + s;
    }

    public abstract int valueIcon();

    private void drawGraphLine(HudContext hud, float var2, float var3, float var4, float var5, int color) {
        int i = hud.preview && this.intValue2 == 0 ? 30 : this.intValue2;
        if (i >= 2) {
            float maxValue = Float.MAX_VALUE;
            float f1 = -Float.MAX_VALUE;

            for (int j = 0; j < i; j++) {
                float f2 = this.graphSample(hud, j, i);
                maxValue = Math.min(maxValue, f2);
                f1 = Math.max(f1, f2);
            }

            boolean flag = f1 - maxValue <= Math.max(0.001F, Math.abs(f1) * 0.04F);
            float f9 = var4 / 29.0F;
            float y0 = 0.0F;

            for (int k = 0; k < i; k++) {
                float f4 = this.graphSample(hud, k, i);
                float f5 = flag ? (f1 > 0.0F ? 0.5F : 0.0F) : (f4 - maxValue) / (f1 - maxValue);
                float y2 = var3 + var5 - (0.1F + 0.8F * f5) * var5;
                float x1 = var2 + var4 - (float)(i - 1 - k) * f9;
                float alpha = 0.3F + 0.7F * (float)(k + 1) / (float)i;
                hud.quad(x1 - f9 / 2.0F, y2, x1 + f9 / 2.0F, var3 + var5, HudColors.fade(color, 0.16F * alpha));
                if (k > 0) {
                    hud.quad(x1 - f9, Math.min(y0, y2) - 0.45F, x1, Math.max(y0, y2) + 0.45F, HudColors.fade(color, alpha));
                }

                y0 = y2;
            }
        }
    }

    private float graphSample(HudContext hud, int var2, int var3) {
        if (hud.preview && this.intValue2 == 0) {
            return 0.55F + 0.3F * (float)Math.sin((double)((float)var2 * 0.5F)) + 0.15F * (float)Math.sin((double)((float)var2 * 1.7F));
        } else {
            int i = Math.floorMod(this.intValue - var3 + var2, 30);
            return this.floatValues[i];
        }
    }

    private boolean isGraphVisible() {
        return this.graph != null && this.graph.isOn();
    }
}

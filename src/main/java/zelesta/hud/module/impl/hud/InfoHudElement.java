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
    private static final float FLOAT_VALUE = 16.0F;
    private static final float FLOAT_VALUE_2 = 7.0F;
    private static final float FLOAT_VALUE_3 = 7.4F;
    private static final float FLOAT_VALUE_4 = 6.2F;
    private static final float FLOAT_VALUE_5 = 30.0F;
    private static final int INT_VALUE = 30;
    private final HudBooleanSetting showIcon = this.add(new HudBooleanSetting("show_icon", true)).translatedAs("zelesta.hud.info");
    private final HudBooleanSetting graph;
    private final float[] floatValues = new float[30];
    private int intValue;
    private int intValue2;
    private final PieceLayout pieceLayout;

    public int tint(HudContext var1) {
        return var1.accent();
    }

    public InfoHudElement(String var1, HudAnchor var2, float var3, float var4, boolean var5) {
        super(var1, false, var2, var3, var4);
        this.graph = var5 ? this.add(new HudBooleanSetting("graph", true)).translatedAs("zelesta.hud.info") : null;
        this.pieceLayout = this.pieces().icon(PieceLayout.IconSide.LEFT).build();
    }

    public abstract String value(HudContext var1);

    public final void values(float var1) {
        this.floatValues[this.intValue] = var1;
        this.intValue = (this.intValue + 1) % 30;
        this.intValue2 = Math.min(30, this.intValue2 + 1);
    }

    public String unit(HudContext var1) {
        return "";
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        int i = this.tint(var1);
        boolean flag = this.showIcon.isOn() && this.pieceLayout.iconRight();
        float f = var1.animate("info:iconX", flag ? var2 - 19.0F : 7.0F, 0.34, 0.9);
        float f1 = this.showIcon.isOn() && !flag ? 19.0F : 7.0F;
        if (this.showIcon.isOn()) {
            var1.icon(this.valueIcon(), f + 6.0F, var3 / 2.0F, 8.5F, i);
            this.pieceLayout.piece(var1, "icon", f, var3 / 2.0F - 6.0F, 12.0F, 12.0F);
        }

        String s = this.value(var1);
        String s1 = this.unit(var1);
        float f2 = var1.semibold.centeredBaseline(var3 / 2.0F, 6.993F);
        f1 += var1.textAtBaseline(var1.semibold, s, f1, f2, 7.4F, var1.getName);
        if (!s1.isEmpty()) {
            f1 += 3.0F;
            f1 += var1.textAtBaseline(var1.regular, s1, f1, f2, 6.2F, var1.secondary);
        }

        this.pieceLayout.piece(var1, "col0", f1, 2.0F, Math.max(1.0F, f1 - f1), var3 - 4.0F);
        if (this.priv_taa()) {
            this.priv_caa(var1, f1 + 6.0F, 4.0F, 30.0F, var3 - 8.0F, i);
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        String s = this.value(var1);
        String s1 = this.unit(var1);
        float f = 7.0F + (float)(this.showIcon.isOn() ? 12 : 0) + var1.textWidth(var1.semibold, s, 7.4F);
        if (!s1.isEmpty()) {
            f += 3.0F + var1.textWidth(var1.regular, s1, 6.2F);
        }

        if (this.priv_taa()) {
            f += 36.0F;
        }

        return new Measure(f + 7.0F, 16.0F);
    }

    @Override
    public int dockIcon() {
        return this.valueIcon();
    }

    @Override
    public String dockText(HudContext var1) {
        String s = this.unit(var1);
        return s.isEmpty() ? this.value(var1) : this.value(var1) + " " + s;
    }

    public abstract int valueIcon();

    private void priv_caa(HudContext var1, float var2, float var3, float var4, float var5, int var6) {
        int i = var1.preview && this.intValue2 == 0 ? 30 : this.intValue2;
        if (i >= 2) {
            float f = Float.MAX_VALUE;
            float f1 = -Float.MAX_VALUE;

            for (int j = 0; j < i; j++) {
                float f2 = this.priv_jaa(var1, j, i);
                f = Math.min(f, f2);
                f1 = Math.max(f1, f2);
            }

            boolean flag = f1 - f <= Math.max(0.001F, Math.abs(f1) * 0.04F);
            float f9 = var4 / 29.0F;
            float f3 = 0.0F;

            for (int k = 0; k < i; k++) {
                float f4 = this.priv_jaa(var1, k, i);
                float f5 = flag ? (f1 > 0.0F ? 0.5F : 0.0F) : (f4 - f) / (f1 - f);
                float f6 = var3 + var5 - (0.1F + 0.8F * f5) * var5;
                float f7 = var2 + var4 - (float)(i - 1 - k) * f9;
                float f8 = 0.3F + 0.7F * (float)(k + 1) / (float)i;
                var1.quad(f7 - f9 / 2.0F, f6, f7 + f9 / 2.0F, var3 + var5, HudColors.fade(var6, 0.16F * f8));
                if (k > 0) {
                    var1.quad(f7 - f9, Math.min(f3, f6) - 0.45F, f7, Math.max(f3, f6) + 0.45F, HudColors.fade(var6, f8));
                }

                f3 = f6;
            }
        }
    }

    private float priv_jaa(HudContext var1, int var2, int var3) {
        if (var1.preview && this.intValue2 == 0) {
            return 0.55F + 0.3F * (float)Math.sin((double)((float)var2 * 0.5F)) + 0.15F * (float)Math.sin((double)((float)var2 * 1.7F));
        } else {
            int i = Math.floorMod(this.intValue - var3 + var2, 30);
            return this.floatValues[i];
        }
    }

    private boolean priv_taa() {
        return this.graph != null && this.graph.isOn();
    }
}

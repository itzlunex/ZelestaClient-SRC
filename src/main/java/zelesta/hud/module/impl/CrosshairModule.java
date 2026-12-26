package zelesta.hud.module.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.hud.anim.Spring;
import zelesta.hud.hud.TargetTracker;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.module.setting.HudColorSetting;
import zelesta.hud.module.setting.HudModeSetting;
import zelesta.hud.module.setting.HudNumberSetting;
import zelesta.hud.render.Corners;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.HudDraw;

@Environment(EnvType.CLIENT)
public final class CrosshairModule extends HudModule {
    private static final long LONG_VALUE = 320L;
    private final HudModeSetting<CrosshairModule.Mode_ff> style = this.add(new HudModeSetting<>("style", CrosshairModule.Mode_ff.CROSS_DOT));
    private final HudColorSetting color = this.add(new HudColorSetting("color", -1, true));
    private final HudBooleanSetting outline = this.add(new HudBooleanSetting("outline", true));
    private final HudNumberSetting length = this.add(new HudNumberSetting("length", 4.0, 1.0, 12.0, 0.5, "zelesta.unit.pixels"));
    private final HudNumberSetting gap = this.add(new HudNumberSetting("gap", 2.5, 0.0, 10.0, 0.5, "zelesta.unit.pixels"));
    private final HudNumberSetting thickness = this.add(new HudNumberSetting("thickness", 1.0, 0.5, 3.0, 0.25, "zelesta.unit.pixels"));
    private final HudBooleanSetting dynamic = this.add(new HudBooleanSetting("dynamic", true));
    private final HudBooleanSetting hitMarker = this.add(new HudBooleanSetting("hit_marker", true));
    private final HudColorSetting hitColor = this.add(new HudColorSetting("hit_color", -47814, false));
    private final Spring spring = new Spring(0.0, 0.18, 0.8);

    public CrosshairModule() {
        super("crosshair", Category.VISUALS, false);
        this.hitColor.visibleWhen(this.hitMarker::isOn);
    }

    @Override
    public int icon() {
        return 57516;
    }

    public void render(DrawContext var1) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.currentScreen == null) {
            ClientPlayerEntity clientplayerentity = minecraftclient.player;
            float f = (float)var1.getScaledWindowWidth() / 2.0F;
            float f1 = (float)var1.getScaledWindowHeight() / 2.0F;
            float f2 = 0.0F;
            if (this.dynamic.isOn() && clientplayerentity != null) {
                double d0 = clientplayerentity.getVelocity().horizontalLength();
                f2 = (float)Math.min(4.0, d0 * 12.0) + (clientplayerentity.isOnGround() ? 0.0F : 1.5F) + (1.0F - clientplayerentity.getAttackCooldownProgress(0.0F)) * 2.5F;
            }

            float f10 = this.gap.floatValue() + Math.max(0.0F, this.spring.setOwner((double)f2).getFloat());
            int i = this.color.getColor();
            float f3 = this.thickness.floatValue();
            float f4 = this.length.floatValue();
            switch ((CrosshairModule.Mode_ff)this.style.get()) {
                case CROSS:
                case CROSS_DOT:
                case T_SHAPE:
                    if (this.style.get() != CrosshairModule.Mode_ff.T_SHAPE) {
                        this.priv_lao(var1, f - f3 / 2.0F, f1 - f10 - f4, f3, f4, i);
                    }

                    this.priv_lao(var1, f - f3 / 2.0F, f1 + f10, f3, f4, i);
                    this.priv_lao(var1, f - f10 - f4, f1 - f3 / 2.0F, f4, f3, i);
                    this.priv_lao(var1, f + f10, f1 - f3 / 2.0F, f4, f3, i);
                    if (this.style.get() == CrosshairModule.Mode_ff.CROSS_DOT) {
                        this.priv_mao(var1, f, f1, f3 * 0.9F + 0.4F, i);
                    }
                    break;
                case DOT:
                    this.priv_mao(var1, f, f1, Math.max(1.2F, f3 * 1.4F), i);
                    break;
                case CIRCLE:
                    float f5 = f10 + f4 * 0.6F;
                    if (this.outline.isOn()) {
                        HudDraw.border(
                            var1, f - f5 - 0.5F, f1 - f5 - 0.5F, f5 * 2.0F + 1.0F, f5 * 2.0F + 1.0F, Corners.round(f5 + 0.5F), f3 + 1.0F, -1879048192, 1.0F
                        );
                    }

                    HudDraw.border(var1, f - f5, f1 - f5, f5 * 2.0F, f5 * 2.0F, Corners.round(f5), f3, i, 1.0F);
                    this.priv_mao(var1, f, f1, f3 * 0.8F, i);
            }

            long l = System.currentTimeMillis() - TargetTracker.lastAttackMillis();
            if (this.hitMarker.isOn() && l < 320L) {
                float f6 = (float)l / 320.0F;
                float f7 = 1.0F - f6 * f6;
                float f8 = f10 + 2.0F + f6 * 3.0F;
                float f9 = 3.2F;
                int j = HudColors.fade(this.hitColor.getColor(), f7);
                var1.getMatrices().pushMatrix();
                var1.getMatrices().translate(f, f1);

                for (int k = 0; k < 4; k++) {
                    var1.getMatrices().pushMatrix();
                    var1.getMatrices().rotate((float)Math.toRadians((double)(45 + 90 * k)));
                    this.priv_lao(var1, f8, -0.6F, f9, 1.2F, j);
                    var1.getMatrices().popMatrix();
                }

                var1.getMatrices().popMatrix();
            }
        }
    }

    private void priv_mao(DrawContext var1, float var2, float var3, float var4, int var5) {
        float f = var4 / 2.0F;
        if (this.outline.isOn()) {
            HudDraw.fill(
                var1,
                var2 - f - 0.5F,
                var3 - f - 0.5F,
                var4 + 1.0F,
                var4 + 1.0F,
                Corners.round(f + 0.5F),
                -1879048192,
                -1879048192,
                -1879048192,
                -1879048192,
                (float)HudColors.getAlpha(var5) / 255.0F
            );
        }

        HudDraw.fill(var1, var2 - f, var3 - f, var4, var4, Corners.round(f), var5, var5, var5, var5, 1.0F);
    }

    private void priv_lao(DrawContext var1, float var2, float var3, float var4, float var5, int var6) {
        if (this.outline.isOn()) {
            HudDraw.fill(
                var1,
                var2 - 0.5F,
                var3 - 0.5F,
                var4 + 1.0F,
                var5 + 1.0F,
                Corners.round(0.5F),
                -1879048192,
                -1879048192,
                -1879048192,
                -1879048192,
                (float)HudColors.getAlpha(var6) / 255.0F
            );
        }

        HudDraw.fill(var1, var2, var3, var4, var5, Corners.NONE, var6, var6, var6, var6, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_ff {
        CROSS,
        CROSS_DOT,
        DOT,
        CIRCLE,
        T_SHAPE;
    }
}

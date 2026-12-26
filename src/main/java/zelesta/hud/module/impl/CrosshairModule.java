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
    private final Spring spring2 = new Spring(0.0, 0.18, 0.8);

    public CrosshairModule() {
        super("crosshair", Category.VISUALS, false);
        this.hitColor.visibleWhen(this.hitMarker::isOn);
    }

    @Override
    public int icon() {
        return 57516;
    }

    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen == null) {
            ClientPlayerEntity player = client.player;
            float halfScaledWindowWidth = (float)context.getScaledWindowWidth() / 2.0F;
            float halfScaledWindowHeight = (float)context.getScaledWindowHeight() / 2.0F;
            float owner = 0.0F;
            if (this.dynamic.isOn() && player != null) {
                double d0 = player.getVelocity().horizontalLength();
                owner = (float)Math.min(4.0, d0 * 12.0) + (player.isOnGround() ? 0.0F : 1.5F) + (1.0F - player.getAttackCooldownProgress(0.0F)) * 2.5F;
            }

            float f10 = this.gap.floatValue() + Math.max(0.0F, this.spring2.setOwner((double)owner).getFloat());
            int color = this.color.getColor();
            float thickness = this.thickness.floatValue();
            float thickness2 = this.length.floatValue();
            switch ((CrosshairModule.Mode_ff)this.style.get()) {
                case CROSS:
                case CROSS_DOT:
                case T_SHAPE:
                    if (this.style.get() != CrosshairModule.Mode_ff.T_SHAPE) {
                        this.drawLine(context, halfScaledWindowWidth - thickness / 2.0F, halfScaledWindowHeight - f10 - thickness2, thickness, thickness2, color);
                    }

                    this.drawLine(context, halfScaledWindowWidth - thickness / 2.0F, halfScaledWindowHeight + f10, thickness, thickness2, color);
                    this.drawLine(context, halfScaledWindowWidth - f10 - thickness2, halfScaledWindowHeight - thickness / 2.0F, thickness2, thickness, color);
                    this.drawLine(context, halfScaledWindowWidth + f10, halfScaledWindowHeight - thickness / 2.0F, thickness2, thickness, color);
                    if (this.style.get() == CrosshairModule.Mode_ff.CROSS_DOT) {
                        this.drawDot(context, halfScaledWindowWidth, halfScaledWindowHeight, thickness * 0.9F + 0.4F, color);
                    }
                    break;
                case DOT:
                    this.drawDot(context, halfScaledWindowWidth, halfScaledWindowHeight, Math.max(1.2F, thickness * 1.4F), color);
                    break;
                case CIRCLE:
                    float radius = f10 + thickness2 * 0.6F;
                    if (this.outline.isOn()) {
                        HudDraw.border(
                            context, halfScaledWindowWidth - radius - 0.5F, halfScaledWindowHeight - radius - 0.5F, radius * 2.0F + 1.0F, radius * 2.0F + 1.0F, Corners.round(radius + 0.5F), thickness + 1.0F, -1879048192, 1.0F
                        );
                    }

                    HudDraw.border(context, halfScaledWindowWidth - radius, halfScaledWindowHeight - radius, radius * 2.0F, radius * 2.0F, Corners.round(radius), thickness, color, 1.0F);
                    this.drawDot(context, halfScaledWindowWidth, halfScaledWindowHeight, thickness * 0.8F, color);
            }

            long elapsed = System.currentTimeMillis() - TargetTracker.lastAttackMillis();
            if (this.hitMarker.isOn() && elapsed < 320L) {
                float f6 = (float)elapsed / 320.0F;
                float alpha = 1.0F - f6 * f6;
                float x = f10 + 2.0F + f6 * 3.0F;
                float thickness3 = 3.2F;
                int color2 = HudColors.fade(this.hitColor.getColor(), alpha);
                context.getMatrices().pushMatrix();
                context.getMatrices().translate(halfScaledWindowWidth, halfScaledWindowHeight);

                for (int k = 0; k < 4; k++) {
                    context.getMatrices().pushMatrix();
                    context.getMatrices().rotate((float)Math.toRadians((double)(45 + 90 * k)));
                    this.drawLine(context, x, -0.6F, thickness3, 1.2F, color2);
                    context.getMatrices().popMatrix();
                }

                context.getMatrices().popMatrix();
            }
        }
    }

    private void drawDot(DrawContext context, float halfScaledWindowWidth, float halfScaledWindowHeight, float width, int color) {
        float halfWidth = width / 2.0F;
        if (this.outline.isOn()) {
            HudDraw.fill(
                context,
                halfScaledWindowWidth - halfWidth - 0.5F,
                halfScaledWindowHeight - halfWidth - 0.5F,
                width + 1.0F,
                width + 1.0F,
                Corners.round(halfWidth + 0.5F),
                -1879048192,
                -1879048192,
                -1879048192,
                -1879048192,
                (float)HudColors.getAlpha(color) / 255.0F
            );
        }

        HudDraw.fill(context, halfScaledWindowWidth - halfWidth, halfScaledWindowHeight - halfWidth, width, width, Corners.round(halfWidth), color, color, color, color, 1.0F);
    }

    private void drawLine(DrawContext context, float x, float y, float thickness, float thickness2, int color) {
        if (this.outline.isOn()) {
            HudDraw.fill(
                context,
                x - 0.5F,
                y - 0.5F,
                thickness + 1.0F,
                thickness2 + 1.0F,
                Corners.round(0.5F),
                -1879048192,
                -1879048192,
                -1879048192,
                -1879048192,
                (float)HudColors.getAlpha(color) / 255.0F
            );
        }

        HudDraw.fill(context, x, y, thickness, thickness2, Corners.NONE, color, color, color, color, 1.0F);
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

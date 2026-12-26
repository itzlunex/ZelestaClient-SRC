package zelesta.hud.module.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Arm;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import zelesta.hud.anim.Spring;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.render.Backdrop;
import zelesta.hud.render.Corners;
import zelesta.hud.render.GlassMaterial;
import zelesta.hud.render.Gradient;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.HudDraw;
import zelesta.hud.render.Paint;
import zelesta.hud.render.Shadow;
import zelesta.hud.render.gpu.GaussianBlur;
import zelesta.hud.render.gpu.ShapeBatch;
import zelesta.topka.features.module.impl.render.Removals;

@Environment(EnvType.CLIENT)
public final class GlassHotbarModule extends HudModule {
    private static final float FLOAT_VALUE_3 = 20.0F;
    private static final float FLOAT_VALUE_4 = 2.5F;
    private static final float FLOAT_VALUE_5 = 2.0F;
    private static final int INT_VALUE = 1711276032;
    private static final int INT_VALUE_2 = -12394377;
    private final HudBooleanSetting stretch = this.add(new HudBooleanSetting("stretch", true));
    private final HudBooleanSetting accent = this.add(new HudBooleanSetting("accent", true));
    private final Spring spring3 = new Spring(0.0, 0.26, 0.74);
    private boolean flag3;

    public GlassHotbarModule() {
        super("glass_hotbar", Category.HUD, false);
    }

    @Override
    public int icon() {
        return 58412;
    }

    public void renderBackground(DrawContext context, PlayerEntity player) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!client.options.hudHidden) {
            boolean isLiquidGlass = PieceStyle.isLiquidGlass();
            float halfScaledWindowWidth = (float)context.getScaledWindowWidth() / 2.0F;
            float y = (float)(context.getScaledWindowHeight() - 22);
            float x = halfScaledWindowWidth - 91.0F;
            float width = 182.0F;
            float height = 22.0F;
            ItemStack offHandStack = player.getOffHandStack();
            float x2 = player.getMainArm().getOpposite() == Arm.LEFT ? x - 29.0F : x + width + 7.0F;
            Corners corners = Corners.themed(10.0F);
            if (isLiquidGlass) {
                Corners corners2 = Corners.round(8.0F);
                GaussianBlur.request(context, x, y, width, height, corners2);
                if (!offHandStack.isEmpty()) {
                    GaussianBlur.request(context, x2, y, 22.0F, height, corners2);
                }
            } else {
                Backdrop.handleEvents();
                GlassMaterial glass = Paint.glass().copy();
                glass.bevel = 7.0F;
                Shadow shadow = new Shadow(1342177280, 7.0F, 0.0F, 0.0F, 2.0F);
                HudDraw.shadow(context, x, y + 1.5F, width, height, corners, shadow, 1.0F);
                ShapeBatch.renderPreparedDraws(context, x, y, width, height, corners, glass, 1.0F);
                if (!offHandStack.isEmpty()) {
                    HudDraw.shadow(context, x2, y + 1.5F, 22.0F, height, corners, shadow, 1.0F);
                    ShapeBatch.renderPreparedDraws(context, x2, y, 22.0F, height, corners, glass, 1.0F);
                }
            }

            if (!Removals.hides("Experience bar") && client.interactionManager != null && client.interactionManager.hasExperienceBar()) {
                float y2 = y - 2.0F - 2.5F;
                float width2 = width - 4.0F;
                HudDraw.fill(context, x + 2.0F, y2, width2, 2.5F, Corners.round(1.25F), Gradient.solid(1711276032), 1.0F);
                float width3 = width2 * Math.clamp(player.experienceProgress, 0.0F, 1.0F);
                if (width3 > 0.0F) {
                    HudDraw.fill(context, x + 2.0F, y2, width3, 2.5F, Corners.round(1.25F), Gradient.solid(-12394377), 1.0F);
                }
            }

            int selectedSlot = player.getInventory().getSelectedSlot();
            if (!this.flag3) {
                this.spring3.snap((double)selectedSlot);
                this.flag3 = true;
            }

            float f13 = this.spring3.setOwner((double)selectedSlot).getFloat();
            float f14 = this.stretch.isOn() ? Math.min(8.0F, (float)Math.abs(this.spring3.velocity()) * 0.9F) : 0.0F;
            float width2 = 20.0F + f14;
            float height2 = 20.0F - f14 * 0.25F;
            float x3 = x + 1.0F + f13 * 20.0F + (20.0F - width2) / 2.0F;
            float y2 = y + 1.0F + (20.0F - height2) / 2.0F;
            int accent = Paint.accent();
            Gradient tint = Gradient.solid(this.accent.isOn() ? HudColors.withAlpha(accent, 80) : 822083583);
            if (isLiquidGlass) {
                HudDraw.fill(context, x3, y2, width2, height2, Corners.themed(8.0F), tint, 1.0F);
            } else {
                GlassMaterial lens = GlassMaterial.lens();
                lens.refraction = 5.0F;
                lens.magnify = 1.12F;
                lens.tint = tint;
                ShapeBatch.shapes().add(x3, y2, width2, height2, Corners.themed(8.0F)).refreshBackdrop().renderPreparedDraws(context, lens, 0.0F, 1.0F);
            }

            HudDraw.border(context, x3, y2, width2, height2, Corners.themed(8.0F), 1.0F, this.accent.isOn() ? HudColors.lerp(accent, -1, 0.3F) : -1325400065, 1.0F);
        }
    }
}

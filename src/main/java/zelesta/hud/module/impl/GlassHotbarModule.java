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
    private static final float FLOAT_VALUE = 20.0F;
    private static final float FLOAT_VALUE_2 = 2.5F;
    private static final float FLOAT_VALUE_3 = 2.0F;
    private static final int INT_VALUE = 1711276032;
    private static final int INT_VALUE_2 = -12394377;
    private final HudBooleanSetting stretch = this.add(new HudBooleanSetting("stretch", true));
    private final HudBooleanSetting accent = this.add(new HudBooleanSetting("accent", true));
    private final Spring spring = new Spring(0.0, 0.26, 0.74);
    private boolean flag;

    public GlassHotbarModule() {
        super("glass_hotbar", Category.HUD, false);
    }

    @Override
    public int icon() {
        return 58412;
    }

    public void renderBackground(DrawContext var1, PlayerEntity var2) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (!minecraftclient.options.hudHidden) {
            boolean flagx = PieceStyle.isLiquidGlass();
            float f = (float)var1.getScaledWindowWidth() / 2.0F;
            float f1 = (float)(var1.getScaledWindowHeight() - 22);
            float f2 = f - 91.0F;
            float f3 = 182.0F;
            float f4 = 22.0F;
            ItemStack itemstack = var2.getOffHandStack();
            float f5 = var2.getMainArm().getOpposite() == Arm.LEFT ? f2 - 29.0F : f2 + f3 + 7.0F;
            Corners corners = Corners.themed(10.0F);
            if (flagx) {
                Corners corners1 = Corners.round(8.0F);
                GaussianBlur.request(var1, f2, f1, f3, f4, corners1);
                if (!itemstack.isEmpty()) {
                    GaussianBlur.request(var1, f5, f1, 22.0F, f4, corners1);
                }
            } else {
                Backdrop.handleEvents();
                GlassMaterial glassmaterial1 = Paint.glass().copy();
                glassmaterial1.bevel = 7.0F;
                Shadow shadow = new Shadow(1342177280, 7.0F, 0.0F, 0.0F, 2.0F);
                HudDraw.shadow(var1, f2, f1 + 1.5F, f3, f4, corners, shadow, 1.0F);
                ShapeBatch.renderPreparedDraws(var1, f2, f1, f3, f4, corners, glassmaterial1, 1.0F);
                if (!itemstack.isEmpty()) {
                    HudDraw.shadow(var1, f5, f1 + 1.5F, 22.0F, f4, corners, shadow, 1.0F);
                    ShapeBatch.renderPreparedDraws(var1, f5, f1, 22.0F, f4, corners, glassmaterial1, 1.0F);
                }
            }

            if (!Removals.hides("Experience bar") && minecraftclient.interactionManager != null && minecraftclient.interactionManager.hasExperienceBar()) {
                float f11 = f1 - 2.0F - 2.5F;
                float f12 = f3 - 4.0F;
                HudDraw.fill(var1, f2 + 2.0F, f11, f12, 2.5F, Corners.round(1.25F), Gradient.solid(1711276032), 1.0F);
                float f6 = f12 * Math.clamp(var2.experienceProgress, 0.0F, 1.0F);
                if (f6 > 0.0F) {
                    HudDraw.fill(var1, f2 + 2.0F, f11, f6, 2.5F, Corners.round(1.25F), Gradient.solid(-12394377), 1.0F);
                }
            }

            int j = var2.getInventory().getSelectedSlot();
            if (!this.flag) {
                this.spring.snap((double)j);
                this.flag = true;
            }

            float f13 = this.spring.setOwner((double)j).getFloat();
            float f14 = this.stretch.isOn() ? Math.min(8.0F, (float)Math.abs(this.spring.velocity()) * 0.9F) : 0.0F;
            float f7 = 20.0F + f14;
            float f8 = 20.0F - f14 * 0.25F;
            float f9 = f2 + 1.0F + f13 * 20.0F + (20.0F - f7) / 2.0F;
            float f10 = f1 + 1.0F + (20.0F - f8) / 2.0F;
            int i = Paint.accent();
            Gradient gradient = Gradient.solid(this.accent.isOn() ? HudColors.withAlpha(i, 80) : 822083583);
            if (flagx) {
                HudDraw.fill(var1, f9, f10, f7, f8, Corners.themed(8.0F), gradient, 1.0F);
            } else {
                GlassMaterial glassmaterial = GlassMaterial.lens();
                glassmaterial.refraction = 5.0F;
                glassmaterial.magnify = 1.12F;
                glassmaterial.tint = gradient;
                ShapeBatch.shapes().add(f9, f10, f7, f8, Corners.themed(8.0F)).refreshBackdrop().renderPreparedDraws(var1, glassmaterial, 0.0F, 1.0F);
            }

            HudDraw.border(var1, f9, f10, f7, f8, Corners.themed(8.0F), 1.0F, this.accent.isOn() ? HudColors.lerp(i, -1, 0.3F) : -1325400065, 1.0F);
        }
    }
}

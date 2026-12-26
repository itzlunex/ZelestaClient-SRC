package zelesta.topka.features.module.impl.render.emotes;

import java.util.Arrays;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import zelesta.topka.features.module.impl.render.Emotes;
import zelesta.topka.other.utils.render.Batch2D;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public class EmoteWheelScreen extends Screen {
    private static final float FLOAT_VALUE_23 = 0.34F;
    private static final float FLOAT_VALUE_24 = 0.18F;
    private static final float FLOAT_VALUE_25 = 0.045F;
    private static final float FLOAT_VALUE_26 = 52.0F;
    private static final float FLOAT_VALUE_27 = 58.0F;
    private static final float FLOAT_VALUE_28 = 16.0F;
    private static final float FLOAT_VALUE_29 = 14.0F;
    private static final float FLOAT_VALUE_30 = 105.0F;
    private static final float FLOAT_VALUE_31 = 1.05F;
    private static final float FLOAT_VALUE_32 = 12.0F;
    private static final float FLOAT_VALUE_33 = 1.55F;
    private static final float FLOAT_VALUE_34 = 0.45F;
    private static final float FLOAT_VALUE_35 = 64.0F;
    private static final float FLOAT_VALUE_36 = 96.0F;
    private static final float FLOAT_VALUE_37 = 40.0F;
    private static final float FLOAT_VALUE_38 = 60.0F;
    private static final int INT_VALUE_2 = 64;
    private static final int INT_VALUE_3 = 10;
    private static final int INT_VALUE_4 = 3;
    private static final int INT_VALUE_5 = 3;
    private static final int INT_VALUE_6 = 40;
    private static final int INT_VALUE_7 = 9;
    private static final int INT_VALUE_8 = -9745877;
    private static final int INT_VALUE_9 = -2509750;
    private static final int INT_VALUE_10 = -5878273;
    private static final int INT_VALUE_11 = -1183755;
    private static final int INT_VALUE_12 = -28728;
    private static final int INT_VALUE_13 = -874572;
    private static final int INT_VALUE_14 = -2607829;
    private static final int INT_VALUE_15 = -4046890;
    private final Emotes emotes;
    private final Emote[] emotes2 = Emote.values();
    private final float[] floatValues4 = new float[this.emotes2.length];
    private final float[] floatValues5 = new float[this.emotes2.length];
    private final float[][] floatValues6 = new float[40][4];
    private final EmotePose emotePose = new EmotePose();
    private int intValue2 = -1;
    private float floatValue9;
    private boolean flag9;
    private float progress3;
    private int intValue3 = -1;
    private float floatValue10;
    private float floatValue11 = -90.0F;
    private float floatValue12;
    private float floatValue15;
    private long lastTime4 = System.nanoTime();

    public EmoteWheelScreen(Emotes emotes) {
        super(Text.literal("Emotes Wheel"));
        this.emotes = emotes;
        Arrays.fill(this.floatValues5, 1.0F);
        Random random = new Random(7L);

        for (float[] afloat : this.floatValues6) {
            for (int i = 0; i < afloat.length; i++) {
                afloat[i] = random.nextFloat();
            }
        }
    }

    private float fitScale(int emotes2Length) {
        float f = (float)this.height * 0.5F - 12.0F;
        return Math.min(this.emotes.panelScale.getValue(), f / (wheelRadius(emotes2Length) + 29.0F));
    }

    private void renderWheel(DrawContext context, int var2, int var3, float var4) {
        float halfWidth = (float)this.width * 0.5F;
        float halfHeight = (float)this.height * 0.5F;
        int emotes2Length = this.emotes2.length;
        float f2 = this.fitScale(emotes2Length);
        float f3 = wheelRadius(emotes2Length) * f2;
        float f4 = this.flag9 ? this.floatValue9 : easeOutCubic(this.floatValue9);
        context.fill(0, 0, this.width, this.height, ColorUtil.replAlpha(-16777216, 0.36F * f4));
        this.renderAccentStrip(f4);
        int j = this.intValue2;
        this.updateHover(var2, var3, halfWidth, halfHeight, f2, f3, emotes2Length);
        if (this.intValue2 >= 0 && this.intValue2 != j) {
            this.floatValues5[this.intValue2] = 0.0F;
        }

        float f5 = 1.0F - (float)Math.exp((double)(-var4 * 16.0F));
        this.updatePointerAngle(halfWidth, halfHeight, var2, var3, var4);
        this.renderOrbitDots(halfWidth, halfHeight, f3 * 0.7F, f2, f4);
        float f6 = Math.min(0.045F, 0.5F / (float)emotes2Length);

        for (int k = 0; k < emotes2Length; k++) {
            this.floatValues4[k] = this.floatValues4[k] + ((k == this.intValue2 ? 1.0F : 0.0F) - this.floatValues4[k]) * f5;
            this.floatValues5[k] = Math.min(1.0F, this.floatValues5[k] + var4 / 0.45F);
            float f7 = this.flag9 ? this.floatValue9 : easeOutBack(MathHelper.clamp((this.floatValue9 - (float)k * f6) / (1.0F - f6 * (float)emotes2Length), 0.0F, 1.0F));
            this.renderSlot(k, emotes2Length, halfWidth, halfHeight, f3, f2, f7, f4);
        }

        this.updateSelection(context, halfWidth, halfHeight, var2, var3, f2, var4, f4);
    }

    private static float easeOutBack(float var0) {
        float f = 1.70158F;
        float f1 = f + 1.0F;
        float f2 = var0 - 1.0F;
        return 1.0F + f1 * f2 * f2 * f2 + f * f2 * f2;
    }

    private void renderAccentStrip(float var1) {
        float f = (float)this.height + 20.0F;

        for (int colorIndex = 0; colorIndex < 40; colorIndex++) {
            float[] afloat = this.floatValues6[colorIndex];
            float f1 = 8.0F + 16.0F * afloat[1];
            float f2 = (float)this.height + 10.0F - (this.floatValue15 * f1 + afloat[2] * f) % f;
            float f3 = afloat[0] * (float)this.width + MathHelper.sin((double)(this.floatValue15 * 0.8F + (float)colorIndex)) * 6.0F;
            float w = 1.0F + 2.0F * afloat[3];
            float f5 = 0.5F + 0.5F * MathHelper.sin((double)(this.floatValue15 * (1.5F + afloat[3] * 2.0F) + (float)colorIndex));
            Unnamed_Ddm.Inner_fn.rect(
                f3 - w * 0.5F, f2 - w * 0.5F, w, w, ColorUtil.replAlpha(ColorUtil.getClientColor1(colorIndex), (0.1F + 0.3F * f5) * var1), w * 0.5F
            );
        }
    }

    private static float easeOutCubic(float var0) {
        float f = 1.0F - var0;
        return 1.0F - f * f * f;
    }

    private static float slotAngle(int var0, int emotes2Length) {
        return -90.0F + (float)var0 * (360.0F / (float)emotes2Length);
    }

    private void renderSlotPreview(int var1, float centerX, float var3, float var4, float progress, int to, float alpha) {
        EmotePose emotePose = this.emotePose;
        emotePose.reset();
        float stampedTime = this.floatValue15 * this.emotes.speed.getValue() + (float)var1 * 0.37F;
        this.emotes2[var1].apply(emotePose, stampedTime);
        float radius = 0.62F * var4;
        float f2 = centerX + MathHelper.clamp(emotePose.rootX, -4.0F, 4.0F) * radius;
        EmoteProp prop = this.emotes2[var1].getProp();
        float f3 = var3 - MathHelper.clamp(emotePose.rootUp - prop.getSeat(), -4.0F, 6.0F) * radius;
        float y = f3 - 12.0F * radius;
        float cos = Math.abs(MathHelper.cos((double)(emotePose.bodyYaw + emotePose.rootYaw)));
        int color = ColorUtil.replAlpha(ColorUtil.interpolateColor(-6380619, to, progress), (0.7F + 0.3F * progress) * alpha);
        int color2 = ColorUtil.replAlpha(ColorUtil.interpolateColor(-2433560, -1, progress), alpha);
        float w = (prop == EmoteProp.BEAR ? 26.0F : (prop != EmoteProp.PIG && prop != EmoteProp.CARPET ? 14.0F : 20.0F)) * radius;
        Unnamed_Ddm.Inner_fn.rect(centerX - w * 0.5F, var3 + 11.0F * radius, w, 2.5F * radius, ColorUtil.replAlpha(-16777216, 0.35F * alpha), 1.25F * radius);
        if (prop == EmoteProp.BEAR) {
            this.renderCursorMarker(centerX, var3, radius, alpha, -1183755, 22.0F, 7.0F, 6.0F);
        } else if (prop == EmoteProp.PIG) {
            this.renderCursorMarker(centerX, var3, radius, alpha, -874572, 16.0F, 6.0F, 5.0F);
        } else if (prop == EmoteProp.TNT && EmoteTiming.tntVisible(stampedTime)) {
            float w2 = 10.0F * radius;
            Unnamed_Ddm.Inner_fn.rect(f2 - w2 * 0.5F, f3 + 0.5F * radius, w2, w2, ColorUtil.replAlpha(-2607829, alpha), radius);
            Unnamed_Ddm.Inner_fn.rect(f2 - w2 * 0.5F, f3 + 4.0F * radius, w2, 3.0F * radius, ColorUtil.replAlpha(-1183755, alpha), 0.0F);
        }

        drawRotatedLine(f2 - 1.9F * radius, f3, emotePose.rightLegPitch, emotePose.rightLegYaw, emotePose.rightLegRoll, 12.0F * radius, 3.6F * radius, color);
        drawRotatedLine(f2 + 1.9F * radius, f3, emotePose.leftLegPitch, emotePose.leftLegYaw, emotePose.leftLegRoll, 12.0F * radius, 3.6F * radius, color);
        if (prop == EmoteProp.BROOM) {
            drawLine(f2 - 12.0F * radius, f3 + 1.5F * radius, f2 + 9.0F * radius, f3 - 0.5F * radius, 1.6F * radius, ColorUtil.replAlpha(-9745877, alpha));
            drawLine(f2 + 9.0F * radius, f3 - 0.5F * radius, f2 + 14.0F * radius, f3 - 1.0F * radius, 4.0F * radius, ColorUtil.replAlpha(-2509750, alpha));
            float f18 = (2.2F + MathHelper.sin((double)(this.floatValue15 * 6.0F)) * 0.5F) * radius;
            Unnamed_Ddm.Inner_fn.rect(f2 - 13.0F * radius - f18, f3 + 1.6F * radius - f18, f18 * 2.0F, f18 * 2.0F, ColorUtil.replAlpha(-5878273, alpha), f18);
        } else if (prop == EmoteProp.HOBBY_HORSE) {
            drawLine(f2 + 5.0F * radius, f3 + 11.0F * radius, f2 - 7.0F * radius, f3 - 7.0F * radius, 1.4F * radius, ColorUtil.replAlpha(-9745877, alpha));
            Unnamed_Ddm.Inner_fn.rect(f2 - 11.0F * radius, f3 - 11.0F * radius, 6.0F * radius, 4.5F * radius, ColorUtil.replAlpha(-1183755, alpha), 1.5F * radius);
            Unnamed_Ddm.Inner_fn.rect(f2 - 7.5F * radius, f3 - 8.0F * radius, 2.0F * radius, 2.0F * radius, ColorUtil.replAlpha(-28728, alpha), radius);
        } else if (prop == EmoteProp.CARPET) {
            int color3 = ColorUtil.replAlpha(-4046890, alpha);

            for (int k = 0; k <= 10; k++) {
                float f8 = MathHelper.sin((double)(stampedTime * 5.0F - (float)k * 0.9F)) * 0.8F * radius;
                Unnamed_Ddm.Inner_fn.rect(f2 + ((float)k * 2.0F - 11.0F) * radius, f3 + 1.5F * radius + f8, 2.4F * radius, 1.6F * radius, color3, 0.5F * radius);
            }
        }

        float w2 = Math.max(4.0F, 8.0F * cos) * radius;
        float f20 = MathHelper.sin((double)emotePose.bodyRoll) * 6.0F * radius;
        Unnamed_Ddm.Inner_fn.rect(f2 + f20 - w2 * 0.5F, y, w2, 12.0F * radius, color, 1.5F * radius);
        if (prop == EmoteProp.GUITAR) {
            float f21 = EmoteTiming.guitarLift(stampedTime) * 10.0F * radius;
            drawLine(f2, y + 9.0F * radius, f2 + 10.0F * radius, y + 2.0F * radius - f21, 1.4F * radius, ColorUtil.replAlpha(-9745877, alpha));
            Unnamed_Ddm.Inner_fn.rect(f2 - 5.0F * radius, y + 6.0F * radius, 8.0F * radius, 6.5F * radius, ColorUtil.replAlpha(-2509750, alpha), 2.5F * radius);
            Unnamed_Ddm.Inner_fn.rect(f2 - 1.8F * radius, y + 8.2F * radius, 2.0F * radius, 2.0F * radius, ColorUtil.replAlpha(-15461092, alpha), radius);
        }

        float f22 = Math.max(2.5F, 5.0F * cos) * radius;
        float f9 = y + 2.0F * radius;
        drawRotatedLine(f2 - f22, f9, emotePose.rightArmPitch, emotePose.rightArmYaw, emotePose.rightArmRoll, 10.0F * radius, 3.2F * radius, color);
        drawRotatedLine(f2 + f22, f9, emotePose.leftArmPitch, emotePose.leftArmYaw, emotePose.leftArmRoll, 10.0F * radius, 3.2F * radius, color);
        float w3 = 8.0F * radius;
        float f11 = f2 + MathHelper.sin((double)emotePose.headRoll) * 4.0F * radius;
        float f12 = y - MathHelper.cos((double)emotePose.headRoll) * 4.0F * radius;
        Unnamed_Ddm.Inner_fn.rect(f11 - w3 * 0.5F, f12 - w3 * 0.5F, w3, w3, color2, 2.0F * radius);
        float f13 = emotePose.headYaw + emotePose.rootYaw;
        if (Math.abs(f13) < 1.3F) {
            float w4 = 1.4F * radius;
            float f15 = f11 + MathHelper.sin((double)f13) * 2.2F * radius;
            float f16 = f12 + (MathHelper.sin((double)emotePose.headPitch) * 2.0F - 0.2F) * radius;
            int color3 = ColorUtil.replAlpha(-15461092, alpha);
            float f17 = 1.7F * MathHelper.cos((double)f13) * radius;
            Unnamed_Ddm.Inner_fn.rect(f15 - f17 - w4 * 0.5F, f16 - w4 * 0.5F, w4, w4, color3, w4 * 0.5F);
            Unnamed_Ddm.Inner_fn.rect(f15 + f17 - w4 * 0.5F, f16 - w4 * 0.5F, w4, w4, color3, w4 * 0.5F);
        }
    }

    private void renderSlotFrame(int var1, float var2, float var3, float var4, float progress, int to, float alpha) {
        float w = 1.5F * var4;
        float f1 = 1.0F * var4;
        float f2 = (4.0F + 3.0F * progress) * var4;
        float f3 = var2 - 3.0F * w - 2.0F * f1;
        float f4 = 4.0F + 6.0F * progress;
        int color = ColorUtil.replAlpha(ColorUtil.interpolateColor(-10591629, to, progress), (0.55F + 0.45F * progress) * alpha);

        for (int j = 0; j < 3; j++) {
            float f5 = 0.3F + 0.7F * Math.abs(MathHelper.sin((double)(this.floatValue15 * (f4 + (float)j * 1.7F) + (float)var1 * 1.3F + (float)j)));
            float height = Math.max(w, f2 * f5);
            Unnamed_Ddm.Inner_fn.rect(f3 + (float)j * (w + f1), var3 - height, w, height, color, w * 0.5F);
        }
    }

    private void renderCursorMarker(float centerX, float var2, float radius, float alpha, int color, float var6, float var7, float var8) {
        int color2 = ColorUtil.replAlpha(color, alpha);
        float f = MathHelper.sin((double)(this.floatValue15 * 7.0F)) * 1.2F * radius;
        float w = var6 * radius;
        float f2 = var2 + (var7 - 1.0F) * radius;
        float f3 = (var6 - 4.0F) / 3.0F;
        Unnamed_Ddm.Inner_fn.rect(centerX - w * 0.5F, var2 + 0.5F * radius, w, var7 * radius, color2, 3.0F * radius);

        for (int j = 0; j < 4; j++) {
            float x = centerX + (-var6 * 0.5F + 0.5F + (float)j * f3) * radius;
            float f5 = Math.max(0.0F, j % 2 == 0 ? f : -f);
            Unnamed_Ddm.Inner_fn.rect(x, f2 - f5, 3.0F * radius, var2 + 11.0F * radius - f2, color2, radius);
        }

        float w2 = var8 * radius;
        Unnamed_Ddm.Inner_fn.rect(centerX - w * 0.5F - w2 * 0.6F, var2 - 1.0F * radius + f * 0.5F, w2, w2, color2, 2.0F * radius);
    }

    private void renderPlayerPreview(DrawContext context, float halfWidth, float halfHeight, int var4, int var5, float var6, float var7) {
        int i = (int)(40.0F * var6 * var7);
        if (i > 0) {
            int j = (int)(32.0F * var6);
            int k = (int)(48.0F * var6);
            int centerX = (int)halfWidth;
            int halfHeight2 = (int)halfHeight;
            float f = this.emotes.previewRotation.getValue() ? halfWidth + MathHelper.sin((double)(this.floatValue15 * 1.3F)) * 60.0F * var6 : (float)var4;
            float f1 = this.emotes.previewRotation.getValue() ? halfHeight - 10.0F * var6 : (float)var5;
            Emotes.previewEmote = this.intValue3 >= 0 ? this.emotes2[this.intValue3] : null;
            Emotes.previewTime = (this.floatValue15 - this.floatValue10) * this.emotes.speed.getValue();
            InventoryScreen.drawEntity(context, centerX - j, halfHeight2 - k, centerX + j, halfHeight2 + k, i, 0.0625F, f, f1, this.client.player);
            Emotes.previewEmote = null;
        }
    }

    private void renderCenterText(float centerX, float var2, float var3, float var4, int to, float var6) {
        String title = this.intValue3 >= 0 ? this.emotes2[this.intValue3].getTitle() : "EMOTES";
        String text = this.intValue3 < 0 ? "Pick an emote" : (this.intValue3 < 9 ? "Click or press " + (this.intValue3 + 1) : "Click to play");
        float size = 7.0F * var3 * var4;
        float w = Math.max(64.0F * var3, FontRegistry.sf_bold.getWidth(title, size) + 20.0F * var3) * var4;
        float height = 26.0F * var3 * var4;
        Unnamed_Ddm.Inner_fn.rect(centerX - w * 0.5F, var2 - height * 0.5F, w, height, ColorUtil.replAlpha(-15461092, 0.87F * var6), height * 0.5F);
        Unnamed_Ddm.Inner_fn.outline(
            centerX - w * 0.5F,
            var2 - height * 0.5F,
            w,
            height,
            1.0F,
            ColorUtil.replAlpha(ColorUtil.interpolateColor(-1, to, this.progress3), (0.2F + 0.4F * this.progress3) * var6),
            height * 0.5F
        );
        float f3 = (1.0F - this.progress3) * 3.0F;
        FontRegistry.sf_bold.drawCentered(title, centerX, var2 - 7.5F * var3 * var4 + f3, size, ColorUtil.replAlpha(-1, this.progress3 * var6));
        FontRegistry.sf_medium
            .drawCentered(text, centerX, var2 + 1.5F * var3 * var4 + f3, 4.5F * var3 * var4, ColorUtil.replAlpha(-4670261, this.progress3 * var6));
    }

    private void updatePointerAngle(float halfWidth, float halfHeight, int var3, int var4, float var5) {
        float f = this.intValue2 >= 0
            ? slotAngle(this.intValue2, this.emotes2.length)
            : (float)Math.toDegrees(Math.atan2((double)((float)var4 - halfHeight), (double)((float)var3 - halfWidth)));
        float f1 = 1.0F - (float)Math.exp((double)(-var5 * 14.0F));
        this.floatValue11 = this.floatValue11 + MathHelper.wrapDegrees(f - this.floatValue11) * f1;
        this.floatValue12 = this.floatValue12 + ((this.intValue2 >= 0 ? 1.0F : 0.0F) - this.floatValue12) * f1;
    }

    private void renderSlot(int var1, int emotes2Length, float halfWidth, float halfHeight, float var5, float var6, float var7, float var8) {
        float progress = this.floatValues4[var1];
        float f1 = Math.max(var7, 0.0F);
        float alpha = MathHelper.clamp(f1, 0.0F, 1.0F) * var8;
        if (!(alpha <= 0.01F)) {
            float f3 = slotAngle(var1, emotes2Length) * (float) (Math.PI / 180.0);
            float f4 = MathHelper.sin((double)(this.floatValue15 * 2.4F - (float)var1 * ((float) (Math.PI * 2) / (float)emotes2Length) * 2.0F)) * 1.5F * var6;
            float f5 = var5 * (0.35F + 0.65F * f1) + 6.0F * progress * var6 + f4 * (1.0F - progress);
            float centerX = halfWidth + MathHelper.cos((double)f3) * f5;
            float f7 = halfHeight + MathHelper.sin((double)f3) * f5;
            float f8 = f1 * (1.0F + 0.14F * progress) * var6;
            float width = 52.0F * f8;
            float height = 58.0F * f8;
            float x = centerX - width * 0.5F;
            float y = f7 - height * 0.5F;
            int to = ColorUtil.getClientColor1(var1 + 1);
            if (this.floatValues5[var1] < 1.0F) {
                float f13 = easeOutCubic(this.floatValues5[var1]);
                float w = width + 22.0F * f13 * var6;
                float height2 = height + 22.0F * f13 * var6;
                Unnamed_Ddm.Inner_fn.outline(
                    centerX - w * 0.5F,
                    f7 - height2 * 0.5F,
                    w,
                    height2,
                    1.0F,
                    ColorUtil.replAlpha(to, (1.0F - this.floatValues5[var1]) * 0.8F * alpha),
                    10.0F * f8 + 8.0F * f13 * var6
                );
            }

            float radius = 8.0F * f8;
            float alpha2 = (0.75F + 0.15F * progress) * alpha;
            int k = ColorUtil.replAlpha(ColorUtil.interpolateColor(-15000281, to, 0.12F + 0.25F * progress), alpha2);
            int j = ColorUtil.replAlpha(-15790058, alpha2);
            Unnamed_Ddm.Inner_fn.gradientRect(x, y, width, height, new int[]{k, k, j, j}, radius);
            Unnamed_Ddm.Inner_fn.outline(
                x, y, width, height, 1.0F + 0.5F * progress, ColorUtil.replAlpha(ColorUtil.interpolateColor(-1, to, progress), (0.07F + 0.93F * progress) * alpha), radius
            );
            if (progress > 0.02F) {
                float w = width * 0.5F * progress;
                Unnamed_Ddm.Inner_fn.rect(centerX - w * 0.5F, y + 2.0F * f8, w, 1.5F * f8, ColorUtil.replAlpha(to, progress * alpha), 0.75F * f8);
            }

            this.renderSlotPreview(var1, centerX, f7 + 1.0F * f8, f8, progress, to, alpha);
            this.renderSlotFrame(var1, x + width - 5.0F * f8, y + 11.0F * f8, f8, progress, to, alpha);
            if (var1 < 9) {
                float w = 9.0F * f8;
                float x2 = x + 4.0F * f8;
                float y2 = y + 4.0F * f8;
                Unnamed_Ddm.Inner_fn.rect(
                    x2, y2, w, w, ColorUtil.replAlpha(ColorUtil.interpolateColor(-14013122, to, progress), (0.8F + 0.2F * progress) * alpha), 2.5F * f8
                );
                FontRegistry.sf_bold
                    .drawCentered(String.valueOf(var1 + 1), x2 + w * 0.5F, y2 + 1.5F * f8, 5.0F * f8, ColorUtil.replAlpha(-1, (0.6F + 0.4F * progress) * alpha));
            }

            int color = ColorUtil.interpolateColor(-3351075, -1, progress);
            FontRegistry.sf_medium.drawCentered(this.emotes2[var1].getTitle(), centerX, f7 + 16.0F * f8, 5.5F * f8, ColorUtil.replAlpha(color, alpha));
        }
    }

    private static float wheelRadius(int emotes2Length) {
        float f = 54.6F / (2.0F * MathHelper.sin((double)((float) Math.PI / (float)emotes2Length)));
        return Math.max(105.0F, f);
    }

    private void renderOrbitDots(float halfWidth, float halfHeight, float var3, float var4, float var5) {
        float radius = var3 + MathHelper.sin((double)(this.floatValue15 * 1.8F)) * 2.0F * var4;
        float f1 = this.floatValue15 * 9.0F;

        for (int colorIndex = 0; colorIndex < 64; colorIndex++) {
            float f2 = f1 + (float)colorIndex * 5.625F;
            float f3 = Math.max(0.0F, 1.0F - Math.abs(MathHelper.wrapDegrees(f2 - this.floatValue11)) / 40.0F);
            float progress = f3 * f3 * (0.25F + 0.75F * this.floatValue12);
            float w = (1.2F + 2.0F * progress) * var4;
            int color = ColorUtil.interpolateColor(-1, ColorUtil.getClientColor1(colorIndex), progress);
            drawRadialMark(halfWidth, halfHeight, radius, f2, w, ColorUtil.replAlpha(color, (0.1F + 0.75F * progress) * var5));
        }

        for (int k = 0; k < 10; k++) {
            float f6 = (float)k / 10.0F;
            float w = (5.0F + 3.0F * this.floatValue12) * (1.0F - f6 * 0.8F) * var4;
            float alpha = (0.35F + 0.65F * this.floatValue12) * (1.0F - f6) * var5;
            drawRadialMark(halfWidth, halfHeight, radius, this.floatValue11 - (float)k * 3.2F, w, ColorUtil.replAlpha(ColorUtil.getClientColor1(k + 1), alpha));
        }
    }

    private void updateSelection(DrawContext context, float centerX, float halfHeight, int var4, int var5, float var6, float var7, float var8) {
        float f = 1.0F - (float)Math.exp((double)(-var7 * 18.0F));
        if (this.intValue2 != this.intValue3) {
            this.progress3 = this.progress3 + (0.0F - this.progress3) * f;
            if (this.progress3 < 0.05F) {
                this.intValue3 = this.intValue2;
                this.floatValue10 = this.floatValue15;
            }
        } else {
            this.progress3 = this.progress3 + (1.0F - this.progress3) * f;
        }

        float f1 = easeOutBack(MathHelper.clamp(this.floatValue9 * 1.4F, 0.0F, 1.0F));
        float halfHeight2 = halfHeight - 14.0F * var6;
        int clientColor1 = this.intValue3 >= 0 ? ColorUtil.getClientColor1(this.intValue3 + 1) : -1;
        this.renderCenterDisc(centerX, halfHeight2, var6 * f1, clientColor1, var8);
        this.renderPlayerPreview(context, centerX, halfHeight2, var4, var5, var6, f1);
        this.renderCenterText(centerX, halfHeight + 44.0F * var6, var6, f1, clientColor1, var8);
    }

    private static void drawLine(float var0, float var1, float var2, float var3, float w, int color) {
        float f = var2 - var0;
        float f1 = var3 - var1;
        int i = Math.max(1, (int)Math.ceil(Math.sqrt((double)(f * f + f1 * f1)) / (double)(w * 0.5F)));

        for (int j = 0; j <= i; j++) {
            float f2 = var0 + f * (float)j / (float)i;
            float f3 = var1 + f1 * (float)j / (float)i;
            Unnamed_Ddm.Inner_fn.rect(f2 - w * 0.5F, f3 - w * 0.5F, w, w, color, w * 0.5F);
        }
    }

    private static void drawRotatedLine(float var0, float var1, float var2, float var3, float var4, float var5, float w, int color) {
        float cos = MathHelper.cos((double)var2);
        float f1 = MathHelper.sin((double)var2) * MathHelper.sin((double)var3);
        float f2 = f1 * MathHelper.cos((double)var4) - cos * MathHelper.sin((double)var4);
        float f3 = f1 * MathHelper.sin((double)var4) + cos * MathHelper.cos((double)var4);
        drawLine(var0, var1, var0 + f2 * var5, var1 + f3 * var5, w, color);
    }

    private void updateHover(int var1, int var2, float halfWidth, float halfHeight, float var5, float var6, int emotes2Length) {
        this.intValue2 = -1;
        if (!(this.floatValue9 < 0.55F) && !this.flag9) {
            float f = (float)var1 - halfWidth;
            float f1 = (float)var2 - halfHeight;
            double length = Math.sqrt((double)(f * f + f1 * f1));
            if (!(length < (double)(30.0F * var5)) && !(length > (double)(var6 * 1.55F))) {
                float angle = (float)Math.toDegrees(Math.atan2((double)f1, (double)f));

                for (int i = 0; i < emotes2Length; i++) {
                    if (Math.abs(MathHelper.wrapDegrees(angle - slotAngle(i, emotes2Length))) <= 180.0F / (float)emotes2Length) {
                        this.intValue2 = i;
                        return;
                    }
                }
            }
        }
    }

    private static void drawRadialMark(float halfWidth, float halfHeight, float radius, float var3, float w, int color) {
        float f = var3 * (float) (Math.PI / 180.0);
        float f1 = halfWidth + MathHelper.cos((double)f) * radius;
        float f2 = halfHeight + MathHelper.sin((double)f) * radius;
        Unnamed_Ddm.Inner_fn.rect(f1 - w * 0.5F, f2 - w * 0.5F, w, w, color, w * 0.5F);
    }

    private void renderCenterDisc(float halfWidth, float halfHeight, float var3, int color, float var5) {
        float radius = (60.0F + MathHelper.sin((double)(this.floatValue15 * 2.6F)) * 2.5F) * var3;
        float w = radius * 2.0F;
        Unnamed_Ddm.Inner_fn.rect(halfWidth - radius, halfHeight - radius, w, w, ColorUtil.replAlpha(-15461092, 0.55F * var5), radius);
        Unnamed_Ddm.Inner_fn.outline(halfWidth - radius, halfHeight - radius, w, w, 1.0F, ColorUtil.replAlpha(color, (0.15F + 0.35F * this.progress3) * var5), radius);

        for (int i = 0; i < 3; i++) {
            drawRadialMark(
                halfWidth,
                halfHeight,
                radius,
                -this.floatValue15 * 70.0F + (float)i * 120.0F,
                3.0F * var3,
                ColorUtil.replAlpha(ColorUtil.getClientColor1(i * 4), (0.4F + 0.5F * this.progress3) * var5)
            );
        }
    }

    public void render(DrawContext context, int var2, int var3, float var4) {
        if (this.client != null && this.client.player != null) {
            long now = System.nanoTime();
            float clamped = MathHelper.clamp((float)(now - this.lastTime4) / 1.0E9F, 0.0F, 0.1F);
            this.lastTime4 = now;
            this.floatValue15 += clamped;
            this.floatValue9 = MathHelper.clamp(this.floatValue9 + (this.flag9 ? -clamped / 0.18F : clamped / 0.34F), 0.0F, 1.0F);
            if (this.flag9 && this.floatValue9 <= 0.0F) {
                super.close();
            } else {
                Batch2D.setEnabled(true);

                try {
                    this.renderWheel(context, var2, var3, clamped);
                } finally {
                    Batch2D.setEnabled(false);
                }
            }
        } else {
            super.close();
        }
    }

    public boolean keyPressed(KeyInput keyInput) {
        if (this.flag9) {
            return true;
        } else {
            int i = keyInput.key();
            if (i == 256) {
                this.close();
                return true;
            } else {
                int j = i - 49;
                if (j >= 0 && j < Math.min(9, this.emotes2.length)) {
                    this.emotes.playEmote(this.emotes2[j]);
                    this.close();
                    return true;
                } else {
                    return super.keyPressed(keyInput);
                }
            }
        }
    }

    public void renderBackground(DrawContext context, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click click, boolean var2) {
        if (this.flag9) {
            return true;
        } else {
            int i = click.button();
            if (i == 1) {
                this.close();
                return true;
            } else if (i == 0 && this.intValue2 >= 0) {
                this.emotes.playEmote(this.emotes2[this.intValue2]);
                this.close();
                return true;
            } else {
                return super.mouseClicked(click, var2);
            }
        }
    }

    public void close() {
        this.flag9 = true;
    }

    public void applyBlur(DrawContext context) {
    }

    public boolean shouldPause() {
        return false;
    }
}

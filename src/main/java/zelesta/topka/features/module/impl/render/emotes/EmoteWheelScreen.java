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
    private static final float FLOAT_VALUE = 0.34F;
    private static final float FLOAT_VALUE_2 = 0.18F;
    private static final float FLOAT_VALUE_3 = 0.045F;
    private static final float FLOAT_VALUE_4 = 52.0F;
    private static final float FLOAT_VALUE_5 = 58.0F;
    private static final float FLOAT_VALUE_6 = 16.0F;
    private static final float FLOAT_VALUE_7 = 14.0F;
    private static final float FLOAT_VALUE_8 = 105.0F;
    private static final float FLOAT_VALUE_9 = 1.05F;
    private static final float FLOAT_VALUE_10 = 12.0F;
    private static final float FLOAT_VALUE_11 = 1.55F;
    private static final float FLOAT_VALUE_12 = 0.45F;
    private static final float FLOAT_VALUE_13 = 64.0F;
    private static final float FLOAT_VALUE_14 = 96.0F;
    private static final float FLOAT_VALUE_15 = 40.0F;
    private static final float FLOAT_VALUE_16 = 60.0F;
    private static final int INT_VALUE = 64;
    private static final int INT_VALUE_2 = 10;
    private static final int INT_VALUE_3 = 3;
    private static final int INT_VALUE_4 = 3;
    private static final int INT_VALUE_5 = 40;
    private static final int INT_VALUE_6 = 9;
    private static final int INT_VALUE_7 = -9745877;
    private static final int INT_VALUE_8 = -2509750;
    private static final int INT_VALUE_9 = -5878273;
    private static final int INT_VALUE_10 = -1183755;
    private static final int INT_VALUE_11 = -28728;
    private static final int INT_VALUE_12 = -874572;
    private static final int INT_VALUE_13 = -2607829;
    private static final int INT_VALUE_14 = -4046890;
    private final Emotes emotes;
    private final Emote[] emotes2 = Emote.values();
    private final float[] floatValues = new float[this.emotes2.length];
    private final float[] floatValues2 = new float[this.emotes2.length];
    private final float[][] floatValues3 = new float[40][4];
    private final EmotePose emotePose = new EmotePose();
    private int intValue = -1;
    private float floatValue;
    private boolean flag;
    private float floatValue2;
    private int intValue2 = -1;
    private float floatValue3;
    private float floatValue4 = -90.0F;
    private float floatValue5;
    private float floatValue6;
    private long longValue = System.nanoTime();

    public EmoteWheelScreen(Emotes var1) {
        super(Text.literal("Emotes Wheel"));
        this.emotes = var1;
        Arrays.fill(this.floatValues2, 1.0F);
        Random random = new Random(7L);

        for (float[] afloat : this.floatValues3) {
            for (int i = 0; i < afloat.length; i++) {
                afloat[i] = random.nextFloat();
            }
        }
    }

    private float priv_plk(int var1) {
        float f = (float)this.height * 0.5F - 12.0F;
        return Math.min(this.emotes.panelScale.getValue(), f / (priv_flk(var1) + 29.0F));
    }

    private void priv_glk(DrawContext var1, int var2, int var3, float var4) {
        float f = (float)this.width * 0.5F;
        float f1 = (float)this.height * 0.5F;
        int i = this.emotes2.length;
        float f2 = this.priv_plk(i);
        float f3 = priv_flk(i) * f2;
        float f4 = this.flag ? this.floatValue : priv_rll(this.floatValue);
        var1.fill(0, 0, this.width, this.height, ColorUtil.replAlpha(-16777216, 0.36F * f4));
        this.priv_nlk(f4);
        int j = this.intValue;
        this.priv_llk(var2, var3, f, f1, f2, f3, i);
        if (this.intValue >= 0 && this.intValue != j) {
            this.floatValues2[this.intValue] = 0.0F;
        }

        float f5 = 1.0F - (float)Math.exp((double)(-var4 * 16.0F));
        this.priv_mlk(f, f1, var2, var3, var4);
        this.priv_ylk(f, f1, f3 * 0.7F, f2, f4);
        float f6 = Math.min(0.045F, 0.5F / (float)i);

        for (int k = 0; k < i; k++) {
            this.floatValues[k] = this.floatValues[k] + ((k == this.intValue ? 1.0F : 0.0F) - this.floatValues[k]) * f5;
            this.floatValues2[k] = Math.min(1.0F, this.floatValues2[k] + var4 / 0.45F);
            float f7 = this.flag ? this.floatValue : priv_zll(MathHelper.clamp((this.floatValue - (float)k * f6) / (1.0F - f6 * (float)i), 0.0F, 1.0F));
            this.priv_bblk(k, i, f, f1, f3, f2, f7, f4);
        }

        this.priv_hll(var1, f, f1, var2, var3, f2, var4, f4);
    }

    private static float priv_zll(float var0) {
        float f = 1.70158F;
        float f1 = f + 1.0F;
        float f2 = var0 - 1.0F;
        return 1.0F + f1 * f2 * f2 * f2 + f * f2 * f2;
    }

    private void priv_nlk(float var1) {
        float f = (float)this.height + 20.0F;

        for (int i = 0; i < 40; i++) {
            float[] afloat = this.floatValues3[i];
            float f1 = 8.0F + 16.0F * afloat[1];
            float f2 = (float)this.height + 10.0F - (this.floatValue6 * f1 + afloat[2] * f) % f;
            float f3 = afloat[0] * (float)this.width + MathHelper.sin((double)(this.floatValue6 * 0.8F + (float)i)) * 6.0F;
            float f4 = 1.0F + 2.0F * afloat[3];
            float f5 = 0.5F + 0.5F * MathHelper.sin((double)(this.floatValue6 * (1.5F + afloat[3] * 2.0F) + (float)i));
            Unnamed_Ddm.Inner_fn.rect(
                f3 - f4 * 0.5F, f2 - f4 * 0.5F, f4, f4, ColorUtil.replAlpha(ColorUtil.getClientColor1(i), (0.1F + 0.3F * f5) * var1), f4 * 0.5F
            );
        }
    }

    private static float priv_rll(float var0) {
        float f = 1.0F - var0;
        return 1.0F - f * f * f;
    }

    private static float priv_wlk(int var0, int var1) {
        return -90.0F + (float)var0 * (360.0F / (float)var1);
    }

    private void priv_all(int var1, float var2, float var3, float var4, float var5, int var6, float var7) {
        EmotePose emotepose = this.emotePose;
        emotepose.reset();
        float f = this.floatValue6 * this.emotes.speed.getValue() + (float)var1 * 0.37F;
        this.emotes2[var1].apply(emotepose, f);
        float f1 = 0.62F * var4;
        float f2 = var2 + MathHelper.clamp(emotepose.rootX, -4.0F, 4.0F) * f1;
        EmoteProp emoteprop = this.emotes2[var1].getProp();
        float f3 = var3 - MathHelper.clamp(emotepose.rootUp - emoteprop.getSeat(), -4.0F, 6.0F) * f1;
        float f4 = f3 - 12.0F * f1;
        float f5 = Math.abs(MathHelper.cos((double)(emotepose.bodyYaw + emotepose.rootYaw)));
        int i = ColorUtil.replAlpha(ColorUtil.interpolateColor(-6380619, var6, var5), (0.7F + 0.3F * var5) * var7);
        int j = ColorUtil.replAlpha(ColorUtil.interpolateColor(-2433560, -1, var5), var7);
        float f6 = (emoteprop == EmoteProp.BEAR ? 26.0F : (emoteprop != EmoteProp.PIG && emoteprop != EmoteProp.CARPET ? 14.0F : 20.0F)) * f1;
        Unnamed_Ddm.Inner_fn.rect(var2 - f6 * 0.5F, var3 + 11.0F * f1, f6, 2.5F * f1, ColorUtil.replAlpha(-16777216, 0.35F * var7), 1.25F * f1);
        if (emoteprop == EmoteProp.BEAR) {
            this.priv_cll(var2, var3, f1, var7, -1183755, 22.0F, 7.0F, 6.0F);
        } else if (emoteprop == EmoteProp.PIG) {
            this.priv_cll(var2, var3, f1, var7, -874572, 16.0F, 6.0F, 5.0F);
        } else if (emoteprop == EmoteProp.TNT && EmoteTiming.tntVisible(f)) {
            float f7 = 10.0F * f1;
            Unnamed_Ddm.Inner_fn.rect(f2 - f7 * 0.5F, f3 + 0.5F * f1, f7, f7, ColorUtil.replAlpha(-2607829, var7), f1);
            Unnamed_Ddm.Inner_fn.rect(f2 - f7 * 0.5F, f3 + 4.0F * f1, f7, 3.0F * f1, ColorUtil.replAlpha(-1183755, var7), 0.0F);
        }

        priv_bll(f2 - 1.9F * f1, f3, emotepose.rightLegPitch, emotepose.rightLegYaw, emotepose.rightLegRoll, 12.0F * f1, 3.6F * f1, i);
        priv_bll(f2 + 1.9F * f1, f3, emotepose.leftLegPitch, emotepose.leftLegYaw, emotepose.leftLegRoll, 12.0F * f1, 3.6F * f1, i);
        if (emoteprop == EmoteProp.BROOM) {
            priv_tll(f2 - 12.0F * f1, f3 + 1.5F * f1, f2 + 9.0F * f1, f3 - 0.5F * f1, 1.6F * f1, ColorUtil.replAlpha(-9745877, var7));
            priv_tll(f2 + 9.0F * f1, f3 - 0.5F * f1, f2 + 14.0F * f1, f3 - 1.0F * f1, 4.0F * f1, ColorUtil.replAlpha(-2509750, var7));
            float f18 = (2.2F + MathHelper.sin((double)(this.floatValue6 * 6.0F)) * 0.5F) * f1;
            Unnamed_Ddm.Inner_fn.rect(f2 - 13.0F * f1 - f18, f3 + 1.6F * f1 - f18, f18 * 2.0F, f18 * 2.0F, ColorUtil.replAlpha(-5878273, var7), f18);
        } else if (emoteprop == EmoteProp.HOBBY_HORSE) {
            priv_tll(f2 + 5.0F * f1, f3 + 11.0F * f1, f2 - 7.0F * f1, f3 - 7.0F * f1, 1.4F * f1, ColorUtil.replAlpha(-9745877, var7));
            Unnamed_Ddm.Inner_fn.rect(f2 - 11.0F * f1, f3 - 11.0F * f1, 6.0F * f1, 4.5F * f1, ColorUtil.replAlpha(-1183755, var7), 1.5F * f1);
            Unnamed_Ddm.Inner_fn.rect(f2 - 7.5F * f1, f3 - 8.0F * f1, 2.0F * f1, 2.0F * f1, ColorUtil.replAlpha(-28728, var7), f1);
        } else if (emoteprop == EmoteProp.CARPET) {
            int i1 = ColorUtil.replAlpha(-4046890, var7);

            for (int k = 0; k <= 10; k++) {
                float f8 = MathHelper.sin((double)(f * 5.0F - (float)k * 0.9F)) * 0.8F * f1;
                Unnamed_Ddm.Inner_fn.rect(f2 + ((float)k * 2.0F - 11.0F) * f1, f3 + 1.5F * f1 + f8, 2.4F * f1, 1.6F * f1, i1, 0.5F * f1);
            }
        }

        float f19 = Math.max(4.0F, 8.0F * f5) * f1;
        float f20 = MathHelper.sin((double)emotepose.bodyRoll) * 6.0F * f1;
        Unnamed_Ddm.Inner_fn.rect(f2 + f20 - f19 * 0.5F, f4, f19, 12.0F * f1, i, 1.5F * f1);
        if (emoteprop == EmoteProp.GUITAR) {
            float f21 = EmoteTiming.guitarLift(f) * 10.0F * f1;
            priv_tll(f2, f4 + 9.0F * f1, f2 + 10.0F * f1, f4 + 2.0F * f1 - f21, 1.4F * f1, ColorUtil.replAlpha(-9745877, var7));
            Unnamed_Ddm.Inner_fn.rect(f2 - 5.0F * f1, f4 + 6.0F * f1, 8.0F * f1, 6.5F * f1, ColorUtil.replAlpha(-2509750, var7), 2.5F * f1);
            Unnamed_Ddm.Inner_fn.rect(f2 - 1.8F * f1, f4 + 8.2F * f1, 2.0F * f1, 2.0F * f1, ColorUtil.replAlpha(-15461092, var7), f1);
        }

        float f22 = Math.max(2.5F, 5.0F * f5) * f1;
        float f9 = f4 + 2.0F * f1;
        priv_bll(f2 - f22, f9, emotepose.rightArmPitch, emotepose.rightArmYaw, emotepose.rightArmRoll, 10.0F * f1, 3.2F * f1, i);
        priv_bll(f2 + f22, f9, emotepose.leftArmPitch, emotepose.leftArmYaw, emotepose.leftArmRoll, 10.0F * f1, 3.2F * f1, i);
        float f10 = 8.0F * f1;
        float f11 = f2 + MathHelper.sin((double)emotepose.headRoll) * 4.0F * f1;
        float f12 = f4 - MathHelper.cos((double)emotepose.headRoll) * 4.0F * f1;
        Unnamed_Ddm.Inner_fn.rect(f11 - f10 * 0.5F, f12 - f10 * 0.5F, f10, f10, j, 2.0F * f1);
        float f13 = emotepose.headYaw + emotepose.rootYaw;
        if (Math.abs(f13) < 1.3F) {
            float f14 = 1.4F * f1;
            float f15 = f11 + MathHelper.sin((double)f13) * 2.2F * f1;
            float f16 = f12 + (MathHelper.sin((double)emotepose.headPitch) * 2.0F - 0.2F) * f1;
            int l = ColorUtil.replAlpha(-15461092, var7);
            float f17 = 1.7F * MathHelper.cos((double)f13) * f1;
            Unnamed_Ddm.Inner_fn.rect(f15 - f17 - f14 * 0.5F, f16 - f14 * 0.5F, f14, f14, l, f14 * 0.5F);
            Unnamed_Ddm.Inner_fn.rect(f15 + f17 - f14 * 0.5F, f16 - f14 * 0.5F, f14, f14, l, f14 * 0.5F);
        }
    }

    private void priv_jll(int var1, float var2, float var3, float var4, float var5, int var6, float var7) {
        float f = 1.5F * var4;
        float f1 = 1.0F * var4;
        float f2 = (4.0F + 3.0F * var5) * var4;
        float f3 = var2 - 3.0F * f - 2.0F * f1;
        float f4 = 4.0F + 6.0F * var5;
        int i = ColorUtil.replAlpha(ColorUtil.interpolateColor(-10591629, var6, var5), (0.55F + 0.45F * var5) * var7);

        for (int j = 0; j < 3; j++) {
            float f5 = 0.3F + 0.7F * Math.abs(MathHelper.sin((double)(this.floatValue6 * (f4 + (float)j * 1.7F) + (float)var1 * 1.3F + (float)j)));
            float f6 = Math.max(f, f2 * f5);
            Unnamed_Ddm.Inner_fn.rect(f3 + (float)j * (f + f1), var3 - f6, f, f6, i, f * 0.5F);
        }
    }

    private void priv_cll(float var1, float var2, float var3, float var4, int var5, float var6, float var7, float var8) {
        int i = ColorUtil.replAlpha(var5, var4);
        float f = MathHelper.sin((double)(this.floatValue6 * 7.0F)) * 1.2F * var3;
        float f1 = var6 * var3;
        float f2 = var2 + (var7 - 1.0F) * var3;
        float f3 = (var6 - 4.0F) / 3.0F;
        Unnamed_Ddm.Inner_fn.rect(var1 - f1 * 0.5F, var2 + 0.5F * var3, f1, var7 * var3, i, 3.0F * var3);

        for (int j = 0; j < 4; j++) {
            float f4 = var1 + (-var6 * 0.5F + 0.5F + (float)j * f3) * var3;
            float f5 = Math.max(0.0F, j % 2 == 0 ? f : -f);
            Unnamed_Ddm.Inner_fn.rect(f4, f2 - f5, 3.0F * var3, var2 + 11.0F * var3 - f2, i, var3);
        }

        float f6 = var8 * var3;
        Unnamed_Ddm.Inner_fn.rect(var1 - f1 * 0.5F - f6 * 0.6F, var2 - 1.0F * var3 + f * 0.5F, f6, f6, i, 2.0F * var3);
    }

    private void priv_dll(DrawContext var1, float var2, float var3, int var4, int var5, float var6, float var7) {
        int i = (int)(40.0F * var6 * var7);
        if (i > 0) {
            int j = (int)(32.0F * var6);
            int k = (int)(48.0F * var6);
            int l = (int)var2;
            int i1 = (int)var3;
            float f = this.emotes.previewRotation.getValue() ? var2 + MathHelper.sin((double)(this.floatValue6 * 1.3F)) * 60.0F * var6 : (float)var4;
            float f1 = this.emotes.previewRotation.getValue() ? var3 - 10.0F * var6 : (float)var5;
            Emotes.previewEmote = this.intValue2 >= 0 ? this.emotes2[this.intValue2] : null;
            Emotes.previewTime = (this.floatValue6 - this.floatValue3) * this.emotes.speed.getValue();
            InventoryScreen.drawEntity(var1, l - j, i1 - k, l + j, i1 + k, i, 0.0625F, f, f1, this.client.player);
            Emotes.previewEmote = null;
        }
    }

    private void priv_qll(float var1, float var2, float var3, float var4, int var5, float var6) {
        String s = this.intValue2 >= 0 ? this.emotes2[this.intValue2].getTitle() : "EMOTES";
        String s1 = this.intValue2 < 0 ? "Pick an emote" : (this.intValue2 < 9 ? "Click or press " + (this.intValue2 + 1) : "Click to play");
        float f = 7.0F * var3 * var4;
        float f1 = Math.max(64.0F * var3, FontRegistry.sf_bold.getWidth(s, f) + 20.0F * var3) * var4;
        float f2 = 26.0F * var3 * var4;
        Unnamed_Ddm.Inner_fn.rect(var1 - f1 * 0.5F, var2 - f2 * 0.5F, f1, f2, ColorUtil.replAlpha(-15461092, 0.87F * var6), f2 * 0.5F);
        Unnamed_Ddm.Inner_fn.outline(
            var1 - f1 * 0.5F,
            var2 - f2 * 0.5F,
            f1,
            f2,
            1.0F,
            ColorUtil.replAlpha(ColorUtil.interpolateColor(-1, var5, this.floatValue2), (0.2F + 0.4F * this.floatValue2) * var6),
            f2 * 0.5F
        );
        float f3 = (1.0F - this.floatValue2) * 3.0F;
        FontRegistry.sf_bold.drawCentered(s, var1, var2 - 7.5F * var3 * var4 + f3, f, ColorUtil.replAlpha(-1, this.floatValue2 * var6));
        FontRegistry.sf_medium
            .drawCentered(s1, var1, var2 + 1.5F * var3 * var4 + f3, 4.5F * var3 * var4, ColorUtil.replAlpha(-4670261, this.floatValue2 * var6));
    }

    private void priv_mlk(float var1, float var2, int var3, int var4, float var5) {
        float f = this.intValue >= 0
            ? priv_wlk(this.intValue, this.emotes2.length)
            : (float)Math.toDegrees(Math.atan2((double)((float)var4 - var2), (double)((float)var3 - var1)));
        float f1 = 1.0F - (float)Math.exp((double)(-var5 * 14.0F));
        this.floatValue4 = this.floatValue4 + MathHelper.wrapDegrees(f - this.floatValue4) * f1;
        this.floatValue5 = this.floatValue5 + ((this.intValue >= 0 ? 1.0F : 0.0F) - this.floatValue5) * f1;
    }

    private void priv_bblk(int var1, int var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float f = this.floatValues[var1];
        float f1 = Math.max(var7, 0.0F);
        float f2 = MathHelper.clamp(f1, 0.0F, 1.0F) * var8;
        if (!(f2 <= 0.01F)) {
            float f3 = priv_wlk(var1, var2) * (float) (Math.PI / 180.0);
            float f4 = MathHelper.sin((double)(this.floatValue6 * 2.4F - (float)var1 * ((float) (Math.PI * 2) / (float)var2) * 2.0F)) * 1.5F * var6;
            float f5 = var5 * (0.35F + 0.65F * f1) + 6.0F * f * var6 + f4 * (1.0F - f);
            float f6 = var3 + MathHelper.cos((double)f3) * f5;
            float f7 = var4 + MathHelper.sin((double)f3) * f5;
            float f8 = f1 * (1.0F + 0.14F * f) * var6;
            float f9 = 52.0F * f8;
            float f10 = 58.0F * f8;
            float f11 = f6 - f9 * 0.5F;
            float f12 = f7 - f10 * 0.5F;
            int i = ColorUtil.getClientColor1(var1 + 1);
            if (this.floatValues2[var1] < 1.0F) {
                float f13 = priv_rll(this.floatValues2[var1]);
                float f14 = f9 + 22.0F * f13 * var6;
                float f15 = f10 + 22.0F * f13 * var6;
                Unnamed_Ddm.Inner_fn.outline(
                    f6 - f14 * 0.5F,
                    f7 - f15 * 0.5F,
                    f14,
                    f15,
                    1.0F,
                    ColorUtil.replAlpha(i, (1.0F - this.floatValues2[var1]) * 0.8F * f2),
                    10.0F * f8 + 8.0F * f13 * var6
                );
            }

            float f19 = 8.0F * f8;
            float f20 = (0.75F + 0.15F * f) * f2;
            int k = ColorUtil.replAlpha(ColorUtil.interpolateColor(-15000281, i, 0.12F + 0.25F * f), f20);
            int j = ColorUtil.replAlpha(-15790058, f20);
            Unnamed_Ddm.Inner_fn.gradientRect(f11, f12, f9, f10, new int[]{k, k, j, j}, f19);
            Unnamed_Ddm.Inner_fn.outline(
                f11, f12, f9, f10, 1.0F + 0.5F * f, ColorUtil.replAlpha(ColorUtil.interpolateColor(-1, i, f), (0.07F + 0.93F * f) * f2), f19
            );
            if (f > 0.02F) {
                float f16 = f9 * 0.5F * f;
                Unnamed_Ddm.Inner_fn.rect(f6 - f16 * 0.5F, f12 + 2.0F * f8, f16, 1.5F * f8, ColorUtil.replAlpha(i, f * f2), 0.75F * f8);
            }

            this.priv_all(var1, f6, f7 + 1.0F * f8, f8, f, i, f2);
            this.priv_jll(var1, f11 + f9 - 5.0F * f8, f12 + 11.0F * f8, f8, f, i, f2);
            if (var1 < 9) {
                float f21 = 9.0F * f8;
                float f17 = f11 + 4.0F * f8;
                float f18 = f12 + 4.0F * f8;
                Unnamed_Ddm.Inner_fn.rect(
                    f17, f18, f21, f21, ColorUtil.replAlpha(ColorUtil.interpolateColor(-14013122, i, f), (0.8F + 0.2F * f) * f2), 2.5F * f8
                );
                FontRegistry.sf_bold
                    .drawCentered(String.valueOf(var1 + 1), f17 + f21 * 0.5F, f18 + 1.5F * f8, 5.0F * f8, ColorUtil.replAlpha(-1, (0.6F + 0.4F * f) * f2));
            }

            int l = ColorUtil.interpolateColor(-3351075, -1, f);
            FontRegistry.sf_medium.drawCentered(this.emotes2[var1].getTitle(), f6, f7 + 16.0F * f8, 5.5F * f8, ColorUtil.replAlpha(l, f2));
        }
    }

    private static float priv_flk(int var0) {
        float f = 54.6F / (2.0F * MathHelper.sin((double)((float) Math.PI / (float)var0)));
        return Math.max(105.0F, f);
    }

    private void priv_ylk(float var1, float var2, float var3, float var4, float var5) {
        float f = var3 + MathHelper.sin((double)(this.floatValue6 * 1.8F)) * 2.0F * var4;
        float f1 = this.floatValue6 * 9.0F;

        for (int i = 0; i < 64; i++) {
            float f2 = f1 + (float)i * 5.625F;
            float f3 = Math.max(0.0F, 1.0F - Math.abs(MathHelper.wrapDegrees(f2 - this.floatValue4)) / 40.0F);
            float f4 = f3 * f3 * (0.25F + 0.75F * this.floatValue5);
            float f5 = (1.2F + 2.0F * f4) * var4;
            int j = ColorUtil.interpolateColor(-1, ColorUtil.getClientColor1(i), f4);
            priv_aalk(var1, var2, f, f2, f5, ColorUtil.replAlpha(j, (0.1F + 0.75F * f4) * var5));
        }

        for (int k = 0; k < 10; k++) {
            float f6 = (float)k / 10.0F;
            float f7 = (5.0F + 3.0F * this.floatValue5) * (1.0F - f6 * 0.8F) * var4;
            float f8 = (0.35F + 0.65F * this.floatValue5) * (1.0F - f6) * var5;
            priv_aalk(var1, var2, f, this.floatValue4 - (float)k * 3.2F, f7, ColorUtil.replAlpha(ColorUtil.getClientColor1(k + 1), f8));
        }
    }

    private void priv_hll(DrawContext var1, float var2, float var3, int var4, int var5, float var6, float var7, float var8) {
        float f = 1.0F - (float)Math.exp((double)(-var7 * 18.0F));
        if (this.intValue != this.intValue2) {
            this.floatValue2 = this.floatValue2 + (0.0F - this.floatValue2) * f;
            if (this.floatValue2 < 0.05F) {
                this.intValue2 = this.intValue;
                this.floatValue3 = this.floatValue6;
            }
        } else {
            this.floatValue2 = this.floatValue2 + (1.0F - this.floatValue2) * f;
        }

        float f1 = priv_zll(MathHelper.clamp(this.floatValue * 1.4F, 0.0F, 1.0F));
        float f2 = var3 - 14.0F * var6;
        int i = this.intValue2 >= 0 ? ColorUtil.getClientColor1(this.intValue2 + 1) : -1;
        this.priv_kll(var2, f2, var6 * f1, i, var8);
        this.priv_dll(var1, var2, f2, var4, var5, var6, f1);
        this.priv_qll(var2, var3 + 44.0F * var6, var6, f1, i, var8);
    }

    private static void priv_tll(float var0, float var1, float var2, float var3, float var4, int var5) {
        float f = var2 - var0;
        float f1 = var3 - var1;
        int i = Math.max(1, (int)Math.ceil(Math.sqrt((double)(f * f + f1 * f1)) / (double)(var4 * 0.5F)));

        for (int j = 0; j <= i; j++) {
            float f2 = var0 + f * (float)j / (float)i;
            float f3 = var1 + f1 * (float)j / (float)i;
            Unnamed_Ddm.Inner_fn.rect(f2 - var4 * 0.5F, f3 - var4 * 0.5F, var4, var4, var5, var4 * 0.5F);
        }
    }

    private static void priv_bll(float var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
        float f = MathHelper.cos((double)var2);
        float f1 = MathHelper.sin((double)var2) * MathHelper.sin((double)var3);
        float f2 = f1 * MathHelper.cos((double)var4) - f * MathHelper.sin((double)var4);
        float f3 = f1 * MathHelper.sin((double)var4) + f * MathHelper.cos((double)var4);
        priv_tll(var0, var1, var0 + f2 * var5, var1 + f3 * var5, var6, var7);
    }

    private void priv_llk(int var1, int var2, float var3, float var4, float var5, float var6, int var7) {
        this.intValue = -1;
        if (!(this.floatValue < 0.55F) && !this.flag) {
            float f = (float)var1 - var3;
            float f1 = (float)var2 - var4;
            double d0 = Math.sqrt((double)(f * f + f1 * f1));
            if (!(d0 < (double)(30.0F * var5)) && !(d0 > (double)(var6 * 1.55F))) {
                float f2 = (float)Math.toDegrees(Math.atan2((double)f1, (double)f));

                for (int i = 0; i < var7; i++) {
                    if (Math.abs(MathHelper.wrapDegrees(f2 - priv_wlk(i, var7))) <= 180.0F / (float)var7) {
                        this.intValue = i;
                        return;
                    }
                }
            }
        }
    }

    private static void priv_aalk(float var0, float var1, float var2, float var3, float var4, int var5) {
        float f = var3 * (float) (Math.PI / 180.0);
        float f1 = var0 + MathHelper.cos((double)f) * var2;
        float f2 = var1 + MathHelper.sin((double)f) * var2;
        Unnamed_Ddm.Inner_fn.rect(f1 - var4 * 0.5F, f2 - var4 * 0.5F, var4, var4, var5, var4 * 0.5F);
    }

    private void priv_kll(float var1, float var2, float var3, int var4, float var5) {
        float f = (60.0F + MathHelper.sin((double)(this.floatValue6 * 2.6F)) * 2.5F) * var3;
        float f1 = f * 2.0F;
        Unnamed_Ddm.Inner_fn.rect(var1 - f, var2 - f, f1, f1, ColorUtil.replAlpha(-15461092, 0.55F * var5), f);
        Unnamed_Ddm.Inner_fn.outline(var1 - f, var2 - f, f1, f1, 1.0F, ColorUtil.replAlpha(var4, (0.15F + 0.35F * this.floatValue2) * var5), f);

        for (int i = 0; i < 3; i++) {
            priv_aalk(
                var1,
                var2,
                f,
                -this.floatValue6 * 70.0F + (float)i * 120.0F,
                3.0F * var3,
                ColorUtil.replAlpha(ColorUtil.getClientColor1(i * 4), (0.4F + 0.5F * this.floatValue2) * var5)
            );
        }
    }

    public void render(DrawContext var1, int var2, int var3, float var4) {
        if (this.client != null && this.client.player != null) {
            long i = System.nanoTime();
            float f = MathHelper.clamp((float)(i - this.longValue) / 1.0E9F, 0.0F, 0.1F);
            this.longValue = i;
            this.floatValue6 += f;
            this.floatValue = MathHelper.clamp(this.floatValue + (this.flag ? -f / 0.18F : f / 0.34F), 0.0F, 1.0F);
            if (this.flag && this.floatValue <= 0.0F) {
                super.close();
            } else {
                Batch2D.setEnabled(true);

                try {
                    this.priv_glk(var1, var2, var3, f);
                } finally {
                    Batch2D.setEnabled(false);
                }
            }
        } else {
            super.close();
        }
    }

    public boolean keyPressed(KeyInput var1) {
        if (this.flag) {
            return true;
        } else {
            int i = var1.key();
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
                    return super.keyPressed(var1);
                }
            }
        }
    }

    public void renderBackground(DrawContext var1, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click var1, boolean var2) {
        if (this.flag) {
            return true;
        } else {
            int i = var1.button();
            if (i == 1) {
                this.close();
                return true;
            } else if (i == 0 && this.intValue >= 0) {
                this.emotes.playEmote(this.emotes2[this.intValue]);
                this.close();
                return true;
            } else {
                return super.mouseClicked(var1, var2);
            }
        }
    }

    public void close() {
        this.flag = true;
    }

    public void applyBlur(DrawContext var1) {
    }

    public boolean shouldPause() {
        return false;
    }
}

package zelesta.topka.features.cosmetic.pet;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Quaternionf;
import zelesta.topka.other.utils.render.CubeBuilder;

@Environment(EnvType.CLIENT)
public class CatModel {
    private static final float FLOAT_VALUE = 0.0625F;
    private static final float FLOAT_VALUE_2 = 1.0F;
    private static final float FLOAT_VALUE_3 = (float) (Math.PI / 2);
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/pet/cat.png");
    private static final float[] FLOAT_VALUES = new float[]{-1.85F, -0.3F, -0.25F, 0.5F};
    private static final float[] FLOAT_VALUES_2 = new float[]{-1.0F, 0.4F, 0.35F, 0.35F};
    private static final float FLOAT_VALUE_4 = 0.35F;
    private static final float FLOAT_VALUE_5 = 0.1F;
    private static final float FLOAT_VALUE_6 = 0.16F;
    private static final float[] FLOAT_VALUES_3 = new float[]{-2.0F, 0.45F, 0.0F, 0.0F};
    private static final float[] FLOAT_VALUES_4 = new float[]{-1.55F, 0.0F, 0.0F, 0.0F};
    private static final float[] FLOAT_VALUES_5 = new float[]{0.0F, 0.62F, 0.62F, 0.62F};
    private static final float[] FLOAT_VALUES_6 = new float[]{-1.45F, 0.1F, 0.1F, 0.1F};
    private static final float FLOAT_VALUE_7 = -9.0F;
    private static final float FLOAT_VALUE_8 = -7.0F;
    private static final float FLOAT_VALUE_9 = 0.55F;
    private final CubeBuilder cubeBuilder = new CubeBuilder(64.0F, 64.0F);

    public void render(MatrixStack var1, Immediate var2, CatBehavior var3, float var4, float var5, float var6, int var7) {
        this.cubeBuilder.begin(var2.getBuffer(RenderLayers.entityTranslucent(IDENTIFIER, false)), var7);
        CatModel.Inner_jr catmodel$inner_jr = new CatModel.Inner_jr(var3, var4, var5);
        var1.push();
        if (var6 != 1.0F) {
            var1.scale(var6, var6, var6);
        }

        var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
        var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var3.getBodyYaw(var5)));
        if (catmodel$inner_jr.latch > 0.01F) {
            priv_xls(var1, -9.0F, -7.0F, RotationAxis.POSITIVE_X.rotation(-catmodel$inner_jr.latchPitch));
            priv_xls(
                var1,
                -9.0F,
                -7.0F,
                RotationAxis.POSITIVE_Z.rotation(MathHelper.sin((double)(catmodel$inner_jr.age * 1.2F)) * 0.12F * catmodel$inner_jr.latch)
            );
        }

        float f = -Math.abs(MathHelper.sin((double)catmodel$inner_jr.cycle)) * 0.35F * catmodel$inner_jr.amount;
        var1.translate(0.0F, (catmodel$inner_jr.lower() + f) * 0.0625F, 0.0F);
        var1.multiply(RotationAxis.POSITIVE_Z.rotation(MathHelper.sin((double)catmodel$inner_jr.cycle) * 0.035F * catmodel$inner_jr.amount));
        priv_xls(var1, -8.5F, 3.5F, RotationAxis.POSITIVE_X.rotation(catmodel$inner_jr.pitch()));
        this.priv_jls(var1, catmodel$inner_jr);
        this.priv_kls(var1, var3, catmodel$inner_jr);
        var1.pop();
    }

    private void priv_dls(MatrixStack var1, CatBehavior var2, CatModel.Inner_jr var3, float var4) {
        float f = MathHelper.sin((double)(var3.age * 0.1F)) * 0.16F * var3.bliss * (1.0F - var3.loaf);
        float f1 = -var2.getHeadYaw(var3.tickDelta) * (float) (Math.PI / 180.0) + f + var3.loaf * 0.6F + var3.groom * 0.35F;
        float f2 = MathHelper.sin((double)(var3.age * 0.9F)) * 0.12F * var3.groom * (1.0F - var3.wipe());
        float f3 = var2.getHeadPitch(var3.tickDelta) * (float) (Math.PI / 180.0)
            + f2
            + MathHelper.sin((double)(var3.cycle * 2.0F)) * 0.04F * var3.amount;
        float f4 = var3.groom * var3.wipe() * 0.3F;
        float f5 = Math.max(var3.bliss * 0.65F, Math.max(var3.blink(), var3.loaf));
        float f6 = Math.max(var3.mouth, var3.groom * (1.0F - var3.wipe()) * 0.35F);
        var1.push();
        var1.translate(
            0.0F, (-9.0F - 3.0F * MathHelper.cos((double)var4)) * 0.0625F, (-5.0F - 3.0F * MathHelper.sin((double)var4)) * 0.0625F
        );
        var1.multiply(RotationAxis.POSITIVE_Y.rotation(f1));
        var1.multiply(RotationAxis.POSITIVE_X.rotation(f3));
        var1.multiply(RotationAxis.POSITIVE_Z.rotation(f4));
        this.cubeBuilder.cube(var1, -2.75F, -2.25F, -3.3F, 5.5F, 4.5F, 4.5F, 0, 32, false);
        this.cubeBuilder.cube(var1, -1.1F, 0.35F, -3.95F, 2.2F, 1.3F, 0.75F, 34, 32, false);
        this.cubeBuilder.cube(var1, -0.45F, 0.25F, -4.05F, 0.9F, 0.45F, 0.25F, 44, 32, false);
        this.priv_qls(var1, f6);
        this.priv_rls(var1, var3, f5);
        this.priv_zls(var1, var3);
        this.priv_sls(var1, var3, 1.0F);
        this.priv_sls(var1, var3, -1.0F);
        var1.pop();
    }

    private void priv_hls(MatrixStack var1, CatModel.Inner_jr var2) {
        float f = 1.0F - var2.amount * 0.4F;
        float f1 = var2.wrap;
        float f2 = var2.loaf;
        var1.push();
        var1.translate(0.0F, -0.625F, 0.3F);
        float f3 = 1.0F + var2.puff * 0.45F;
        float f4 = Math.max(var2.puff, var2.amount * 0.35F);

        for (int i = 0; i < 4; i++) {
            float f5 = MathHelper.lerp(f4, FLOAT_VALUES[i], FLOAT_VALUES_2[i]);
            float f6 = MathHelper.lerp(f1, f5, FLOAT_VALUES_4[i]);
            f6 = MathHelper.lerp(f2, f6, FLOAT_VALUES_3[i]);
            f6 = MathHelper.lerp(var2.leap, f6, FLOAT_VALUES_6[i]);
            float f7 = MathHelper.sin((double)(var2.age * 0.09F - (float)i * 0.8F)) * (0.1F + (float)i * 0.05F) * f;
            float f8 = MathHelper.sin((double)(var2.age * 0.32F - (float)i * 0.9F)) * (0.1F + (float)i * 0.1F) * var2.tailWag;
            float f9 = FLOAT_VALUES_5[i] * f1 + f7 + f8 + MathHelper.sin((double)(var2.age * 0.6F - (float)i)) * 0.1F * var2.puff;
            f9 += f2 * 0.3F * (i == 0 ? 0.0F : 1.0F);
            if (i == 0) {
                f6 += var2.arch * -0.2F;
            }

            var1.multiply(RotationAxis.POSITIVE_X.rotation(f6));
            var1.multiply(RotationAxis.POSITIVE_Z.rotation(f9));
            var1.push();
            var1.scale(f3, 1.0F, f3);
            this.cubeBuilder.cube(var1, -1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, 28, 19, false);
            var1.pop();
            var1.translate(0.0F, -0.25F, 0.0F);
        }

        var1.pop();
    }

    private void priv_jls(MatrixStack var1, CatModel.Inner_jr var2) {
        var1.push();
        priv_xls(var1, -8.5F, -1.0F, RotationAxis.POSITIVE_X.rotation(-var2.arch * 0.3F));
        priv_xls(
            var1, -8.5F, -1.0F, RotationAxis.POSITIVE_Y.rotation(MathHelper.sin((double)(var2.age * 1.4F)) * 0.2F * var2.wiggle - var2.loaf * 0.55F)
        );
        this.cubeBuilder.cube(var1, -3.0F, -11.0F, -1.0F, 6.0F, 5.0F, 6.0F, 22, 0, false);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            boolean flag = b0 > 0;
            float f = MathHelper.sin((double)(var2.cycle + (flag ? 0.0F : (float) Math.PI)));
            float f1 = MathHelper.sin((double)(var2.age * 1.1F + (float)b0)) * 0.5F;
            float f2 = -0.45F + f * 0.5F * var2.amount;
            float f3 = 0.7F + Math.max(0.0F, -f) * 0.8F * var2.amount;
            f2 = MathHelper.lerp(var2.sit, f2, -0.2F);
            f3 = MathHelper.lerp(var2.sit, f3, -0.57F);
            f2 = MathHelper.lerp(var2.loaf, f2, -0.3F);
            f3 = MathHelper.lerp(var2.loaf, f3, -1.27F);
            f2 = MathHelper.lerp(var2.stretch, f2, -0.65F);
            f3 = MathHelper.lerp(var2.stretch, f3, 0.2F);
            f2 = MathHelper.lerp(var2.crouch, f2, -0.9F);
            f3 = MathHelper.lerp(var2.crouch, f3, 1.8F);
            f2 = MathHelper.lerp(var2.leap, f2, 0.9F);
            f3 = MathHelper.lerp(var2.leap, f3, 0.2F);
            f2 = MathHelper.lerp(var2.latch, f2, -0.9F + f1 * 0.3F);
            f3 = MathHelper.lerp(var2.latch, f3, 1.2F + f1);
            f2 += var2.arch * 0.3F;
            var1.push();
            var1.translate((float)b0 * 2.0F * 0.0625F, -0.53125F, 0.21875F);
            var1.multiply(RotationAxis.POSITIVE_X.rotation(f2));
            this.cubeBuilder.cube(var1, -1.5F, -2.0F, -1.5F, 3.0F, 5.0F, 3.0F, 8, 19, !flag);
            var1.translate(0.0F, 0.1875F, 0.0F);
            var1.multiply(RotationAxis.POSITIVE_X.rotation(f3));
            this.cubeBuilder.cube(var1, -1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, 20, 19, !flag);
            var1.pop();
        }

        this.priv_hls(var1, var2);
        var1.pop();
    }

    private void priv_sls(MatrixStack var1, CatModel.Inner_jr var2, float var3) {
        float f = Math.max(0.0F, MathHelper.sin((double)(var2.age * 0.043F + var3 * 1.7F)) - 0.9F) * 10.0F;
        float f1 = f * MathHelper.sin((double)(var2.age * 2.3F)) * 0.4F;
        float f2 = 0.1F + var2.puff * 0.55F + var2.crouch * 0.25F + var2.bliss * 0.15F + var2.latch * 0.3F;
        var1.push();
        var1.translate(var3 * 1.55F * 0.0625F, -0.140625F, -0.08125F);
        var1.multiply(RotationAxis.POSITIVE_X.rotation(f2));
        var1.multiply(RotationAxis.POSITIVE_Z.rotation(var3 * (0.15F + var2.puff * 0.45F) + f1));
        this.cubeBuilder.triangle(var1, 3.0F, 3.4F, 0.6F, 16, 44);
        var1.pop();
    }

    private static void priv_xls(MatrixStack var0, float var1, float var2, Quaternionf var3) {
        var0.translate(0.0F, var1 * 0.0625F, var2 * 0.0625F);
        var0.multiply(var3);
        var0.translate(0.0F, -var1 * 0.0625F, -var2 * 0.0625F);
    }

    private void priv_rls(MatrixStack var1, CatModel.Inner_jr var2, float var3) {
        float f = 0.2F + 0.75F * var2.dilate();

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            float f1 = (float)b0 * 1.3F;
            this.cubeBuilder.cube(var1, f1 - 0.8F, -1.05F, -3.36F, 1.6F, 1.3F, 0.05F, 0, 44, b0 < 0);
            this.cubeBuilder.cube(var1, f1 - f * 0.5F, -0.95F, -3.4F, f, 1.1F, 0.03F, 6, 44, false);
            this.cubeBuilder.cube(var1, f1 + 0.12F, -0.85F, -3.42F, 0.35F, 0.35F, 0.02F, 8, 44, false);
            this.cubeBuilder.cube(var1, f1 - 0.4F, -0.1F, -3.42F, 0.15F, 0.15F, 0.02F, 8, 44, false);
            if (var3 > 0.02F) {
                this.cubeBuilder.cube(var1, f1 - 0.85F, -1.1F, -3.47F, 1.7F, 1.4F * var3, 0.05F, 10, 44, false);
            }
        }
    }

    private void priv_zls(MatrixStack var1, CatModel.Inner_jr var2) {
        float f = MathHelper.sin((double)(var2.age * 0.3F)) * 0.02F * (1.0F + var2.bliss);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            for (int i = 0; i < 3; i++) {
                var1.push();
                var1.translate((float)b0 * 1.0F * 0.0625F, (0.85F + (float)i * 0.3F) * 0.0625F, -0.2375F);
                var1.multiply(RotationAxis.POSITIVE_Y.rotation((float)b0 * (0.25F + (float)i * 0.2F) + f));
                var1.multiply(RotationAxis.POSITIVE_Z.rotation((float)(b0 * (i - 1)) * 0.12F));
                this.cubeBuilder.cube(var1, b0 > 0 ? 0.0F : -2.8F, -0.025F, -0.025F, 2.8F, 0.05F, 0.05F, 52, 19, false);
                var1.pop();
            }
        }
    }

    private void priv_kls(MatrixStack var1, CatBehavior var2, CatModel.Inner_jr var3) {
        var1.push();
        priv_xls(var1, -8.5F, -1.0F, RotationAxis.POSITIVE_X.rotation(var3.arch * 0.3F));
        priv_xls(var1, -8.5F, -1.0F, RotationAxis.POSITIVE_Y.rotation(var3.loaf * 0.55F));
        float f = 1.0F + MathHelper.sin((double)(var3.age * 0.1F)) * 0.035F * (1.0F - var3.amount);
        var1.push();
        var1.translate(0.0F, -0.53125F, -0.21875F);
        var1.scale(f, f, 1.0F);
        var1.translate(0.0F, 0.53125F, 0.21875F);
        this.cubeBuilder.cube(var1, -3.0F, -11.0F, -6.0F, 6.0F, 5.0F, 5.0F, 0, 0, false);
        var1.pop();
        float f1 = var3.pitch();

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            boolean flag = b0 > 0;
            float f2 = var3.cycle + (flag ? (float) (Math.PI / 2) : (float) (Math.PI * 3.0 / 2.0));
            float f3 = MathHelper.sin((double)f2);
            float f4 = Math.max(0.0F, -MathHelper.cos((double)f2)) * var3.amount;
            float f5 = f3 * 0.55F * var3.amount;
            f5 = MathHelper.lerp(var3.sit, f5, -f1);
            f5 = MathHelper.lerp(var3.loaf, f5, 1.5F);
            f5 = MathHelper.lerp(var3.stretch, f5, -1.45F - f1);
            f5 = MathHelper.lerp(var3.crouch, f5, -1.1F);
            f5 = MathHelper.lerp(var3.leap, f5, -1.4F);
            f5 = MathHelper.lerp(var3.latch, f5, -2.3F + MathHelper.sin((double)(var3.age * 1.6F + (flag ? 0.0F : (float) Math.PI))) * 0.8F);
            f5 -= var3.arch * 0.3F;
            if (flag) {
                f5 = MathHelper.lerp(var3.groom, f5, -2.35F - var3.wipe() * 0.5F);
            }

            var1.push();
            var1.translate((float)b0 * 2.0F * 0.0625F, (-8.0F - f4) * 0.0625F, -0.21875F);
            var1.multiply(RotationAxis.POSITIVE_X.rotation(f5));
            if (flag) {
                var1.multiply(RotationAxis.POSITIVE_Z.rotation(-var3.groom * 0.35F));
            }

            this.cubeBuilder.cube(var1, -1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, 0, 19, !flag);
            var1.pop();
        }

        float f6 = 0.5F - var3.sit * 0.5F + var3.stretch * 0.5F + var3.loaf * 1.1F;
        var1.push();
        var1.translate(0.0F, -0.5625F, -0.3125F);
        var1.multiply(RotationAxis.POSITIVE_X.rotation(f6));
        this.cubeBuilder.cube(var1, -1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F, 46, 0, false);
        this.cubeBuilder.cube(var1, -1.7F, -1.0F, -1.7F, 3.4F, 0.7F, 3.4F, 24, 44, false);
        this.cubeBuilder.cube(var1, -0.35F, -0.75F, -2.35F, 0.7F, 0.7F, 0.7F, 40, 44, false);
        var1.pop();
        this.priv_dls(var1, var2, var3, f6);
        var1.pop();
    }

    private void priv_qls(MatrixStack var1, float var2) {
        var1.push();
        var1.translate(0.0F, 0.103125F, -0.20625F);
        var1.multiply(RotationAxis.POSITIVE_X.rotation(var2 * 0.8F));
        this.cubeBuilder.cube(var1, -0.8F, 0.0F, -0.7F, 1.6F, 0.5F, 0.7F, 48, 32, false);
        if (var2 > 0.25F) {
            this.cubeBuilder.cube(var1, -0.45F, -0.12F, -0.85F, 0.9F, 0.25F, 1.0F, 56, 32, false);
        }

        var1.pop();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_jr {
        public final float age;
        public final float tickDelta;
        public final float amount;
        public final float cycle;
        public final float sit;
        public final float loaf;
        public final float stretch;
        public final float arch;
        public final float crouch;
        public final float groom;
        public final float bliss;
        public final float mouth;
        public final float wrap;
        public final float puff;
        public final float wiggle;
        public final float tailWag;
        public final float leap;
        public final float latch;
        public final float latchPitch;

        public Inner_jr(CatBehavior var1, float var2, float var3) {
            this.age = var2;
            this.tickDelta = var3;
            this.leap = var1.getLeap(var3);
            this.latch = var1.getLatch(var3);
            this.latchPitch = var1.getLatchPitch(var3);
            this.amount = var1.getLimbSwingAmount(var3) * (1.0F - Math.max(this.leap, this.latch));
            this.cycle = var1.getLimbSwing(var3) * 1.0F;
            this.sit = var1.getSit(var3);
            this.loaf = var1.getLoaf(var3);
            this.stretch = var1.getStretch(var3);
            this.arch = var1.getArch(var3);
            this.crouch = var1.getCrouch(var3);
            this.groom = var1.getGroom(var3);
            this.bliss = var1.getBliss(var3);
            this.mouth = var1.getMouth(var3);
            this.wrap = var1.getWrap(var3);
            this.puff = var1.getPuff(var3);
            this.wiggle = var1.getWiggle(var3);
            this.tailWag = var1.getTailWag(var3);
        }

        public float lower() {
            return this.sit * 5.2F + this.loaf * 5.6F + this.crouch * 3.2F;
        }

        public float wipe() {
            return Math.max(0.0F, MathHelper.sin((double)(this.age * 0.12F)));
        }

        public float dilate() {
            return Math.max(Math.max(this.puff, this.crouch), Math.max(this.leap, this.latch));
        }

        public float blink() {
            float f = this.age % 110.0F;
            float f1 = this.age % 260.0F;
            float f2 = f < 6.0F ? MathHelper.sin((double)(f / 6.0F * (float) Math.PI)) : 0.0F;
            float f3 = f1 < 30.0F ? MathHelper.sin((double)(f1 / 30.0F * (float) Math.PI)) * 0.85F : 0.0F;
            return Math.max(f2, f3);
        }

        public float pitch() {
            return this.stretch * 0.65F - this.sit * 0.8F + this.crouch * 0.12F - this.leap * 0.2F;
        }
    }
}

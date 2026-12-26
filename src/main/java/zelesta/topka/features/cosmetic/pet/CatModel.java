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
    private static final float HALF_PI = (float) (Math.PI / 2);
    private static final Identifier CAT = Identifier.of("client", "textures/pet/cat.png");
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

    public void render(MatrixStack matrices, Immediate entityVertexConsumers, CatBehavior catBehavior, float age, float tickDelta, float scale, int var7) {
        this.cubeBuilder.begin(entityVertexConsumers.getBuffer(RenderLayers.entityTranslucent(CAT, false)), var7);
        CatModel.Inner_jr inner = new CatModel.Inner_jr(catBehavior, age, tickDelta);
        matrices.push();
        if (scale != 1.0F) {
            matrices.scale(scale, scale, scale);
        }

        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(catBehavior.getBodyYaw(tickDelta)));
        if (inner.latch > 0.01F) {
            pivotRotate(matrices, -9.0F, -7.0F, RotationAxis.POSITIVE_X.rotation(-inner.latchPitch));
            pivotRotate(
                matrices,
                -9.0F,
                -7.0F,
                RotationAxis.POSITIVE_Z.rotation(MathHelper.sin((double)(inner.age * 1.2F)) * 0.12F * inner.latch)
            );
        }

        float f = -Math.abs(MathHelper.sin((double)inner.cycle)) * 0.35F * inner.amount;
        matrices.translate(0.0F, (inner.lower() + f) * 0.0625F, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(MathHelper.sin((double)inner.cycle) * 0.035F * inner.amount));
        pivotRotate(matrices, -8.5F, 3.5F, RotationAxis.POSITIVE_X.rotation(inner.pitch()));
        this.drawBody(matrices, inner);
        this.drawLegs(matrices, catBehavior, inner);
        matrices.pop();
    }

    private void drawHead(MatrixStack matrices, CatBehavior catBehavior, CatModel.Inner_jr inner, float var4) {
        float f = MathHelper.sin((double)(inner.age * 0.1F)) * 0.16F * inner.bliss * (1.0F - inner.loaf);
        float f1 = -catBehavior.getHeadYaw(inner.tickDelta) * (float) (Math.PI / 180.0) + f + inner.loaf * 0.6F + inner.groom * 0.35F;
        float f2 = MathHelper.sin((double)(inner.age * 0.9F)) * 0.12F * inner.groom * (1.0F - inner.wipe());
        float f3 = catBehavior.getHeadPitch(inner.tickDelta) * (float) (Math.PI / 180.0)
            + f2
            + MathHelper.sin((double)(inner.cycle * 2.0F)) * 0.04F * inner.amount;
        float f4 = inner.groom * inner.wipe() * 0.3F;
        float f5 = Math.max(inner.bliss * 0.65F, Math.max(inner.blink(), inner.loaf));
        float f6 = Math.max(inner.mouth, inner.groom * (1.0F - inner.wipe()) * 0.35F);
        matrices.push();
        matrices.translate(
            0.0F, (-9.0F - 3.0F * MathHelper.cos((double)var4)) * 0.0625F, (-5.0F - 3.0F * MathHelper.sin((double)var4)) * 0.0625F
        );
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(f1));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(f3));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(f4));
        this.cubeBuilder.cube(matrices, -2.75F, -2.25F, -3.3F, 5.5F, 4.5F, 4.5F, 0, 32, false);
        this.cubeBuilder.cube(matrices, -1.1F, 0.35F, -3.95F, 2.2F, 1.3F, 0.75F, 34, 32, false);
        this.cubeBuilder.cube(matrices, -0.45F, 0.25F, -4.05F, 0.9F, 0.45F, 0.25F, 44, 32, false);
        this.drawMouth(matrices, f6);
        this.drawEyes(matrices, inner, f5);
        this.drawWhiskers(matrices, inner);
        this.drawEar(matrices, inner, 1.0F);
        this.drawEar(matrices, inner, -1.0F);
        matrices.pop();
    }

    private void drawTail(MatrixStack matrices, CatModel.Inner_jr inner) {
        float f = 1.0F - inner.amount * 0.4F;
        float wrap = inner.wrap;
        float loaf = inner.loaf;
        matrices.push();
        matrices.translate(0.0F, -0.625F, 0.3F);
        float f3 = 1.0F + inner.puff * 0.45F;
        float f4 = Math.max(inner.puff, inner.amount * 0.35F);

        for (int i = 0; i < 4; i++) {
            float f5 = MathHelper.lerp(f4, FLOAT_VALUES[i], FLOAT_VALUES_2[i]);
            float f6 = MathHelper.lerp(wrap, f5, FLOAT_VALUES_4[i]);
            f6 = MathHelper.lerp(loaf, f6, FLOAT_VALUES_3[i]);
            f6 = MathHelper.lerp(inner.leap, f6, FLOAT_VALUES_6[i]);
            float f7 = MathHelper.sin((double)(inner.age * 0.09F - (float)i * 0.8F)) * (0.1F + (float)i * 0.05F) * f;
            float f8 = MathHelper.sin((double)(inner.age * 0.32F - (float)i * 0.9F)) * (0.1F + (float)i * 0.1F) * inner.tailWag;
            float f9 = FLOAT_VALUES_5[i] * wrap + f7 + f8 + MathHelper.sin((double)(inner.age * 0.6F - (float)i)) * 0.1F * inner.puff;
            f9 += loaf * 0.3F * (i == 0 ? 0.0F : 1.0F);
            if (i == 0) {
                f6 += inner.arch * -0.2F;
            }

            matrices.multiply(RotationAxis.POSITIVE_X.rotation(f6));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation(f9));
            matrices.push();
            matrices.scale(f3, 1.0F, f3);
            this.cubeBuilder.cube(matrices, -1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, 28, 19, false);
            matrices.pop();
            matrices.translate(0.0F, -0.25F, 0.0F);
        }

        matrices.pop();
    }

    private void drawBody(MatrixStack matrices, CatModel.Inner_jr inner) {
        matrices.push();
        pivotRotate(matrices, -8.5F, -1.0F, RotationAxis.POSITIVE_X.rotation(-inner.arch * 0.3F));
        pivotRotate(
            matrices, -8.5F, -1.0F, RotationAxis.POSITIVE_Y.rotation(MathHelper.sin((double)(inner.age * 1.4F)) * 0.2F * inner.wiggle - inner.loaf * 0.55F)
        );
        this.cubeBuilder.cube(matrices, -3.0F, -11.0F, -1.0F, 6.0F, 5.0F, 6.0F, 22, 0, false);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            boolean flag = b0 > 0;
            float sin = MathHelper.sin((double)(inner.cycle + (flag ? 0.0F : (float) Math.PI)));
            float halfSin = MathHelper.sin((double)(inner.age * 1.1F + (float)b0)) * 0.5F;
            float f2 = -0.45F + sin * 0.5F * inner.amount;
            float f3 = 0.7F + Math.max(0.0F, -sin) * 0.8F * inner.amount;
            f2 = MathHelper.lerp(inner.sit, f2, -0.2F);
            f3 = MathHelper.lerp(inner.sit, f3, -0.57F);
            f2 = MathHelper.lerp(inner.loaf, f2, -0.3F);
            f3 = MathHelper.lerp(inner.loaf, f3, -1.27F);
            f2 = MathHelper.lerp(inner.stretch, f2, -0.65F);
            f3 = MathHelper.lerp(inner.stretch, f3, 0.2F);
            f2 = MathHelper.lerp(inner.crouch, f2, -0.9F);
            f3 = MathHelper.lerp(inner.crouch, f3, 1.8F);
            f2 = MathHelper.lerp(inner.leap, f2, 0.9F);
            f3 = MathHelper.lerp(inner.leap, f3, 0.2F);
            f2 = MathHelper.lerp(inner.latch, f2, -0.9F + halfSin * 0.3F);
            f3 = MathHelper.lerp(inner.latch, f3, 1.2F + halfSin);
            f2 += inner.arch * 0.3F;
            matrices.push();
            matrices.translate((float)b0 * 2.0F * 0.0625F, -0.53125F, 0.21875F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(f2));
            this.cubeBuilder.cube(matrices, -1.5F, -2.0F, -1.5F, 3.0F, 5.0F, 3.0F, 8, 19, !flag);
            matrices.translate(0.0F, 0.1875F, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(f3));
            this.cubeBuilder.cube(matrices, -1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, 20, 19, !flag);
            matrices.pop();
        }

        this.drawTail(matrices, inner);
        matrices.pop();
    }

    private void drawEar(MatrixStack matrices, CatModel.Inner_jr inner, float var3) {
        float f = Math.max(0.0F, MathHelper.sin((double)(inner.age * 0.043F + var3 * 1.7F)) - 0.9F) * 10.0F;
        float f1 = f * MathHelper.sin((double)(inner.age * 2.3F)) * 0.4F;
        float f2 = 0.1F + inner.puff * 0.55F + inner.crouch * 0.25F + inner.bliss * 0.15F + inner.latch * 0.3F;
        matrices.push();
        matrices.translate(var3 * 1.55F * 0.0625F, -0.140625F, -0.08125F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(f2));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(var3 * (0.15F + inner.puff * 0.45F) + f1));
        this.cubeBuilder.triangle(matrices, 3.0F, 3.4F, 0.6F, 16, 44);
        matrices.pop();
    }

    private static void pivotRotate(MatrixStack matrices, float var1, float var2, Quaternionf quaternionf) {
        matrices.translate(0.0F, var1 * 0.0625F, var2 * 0.0625F);
        matrices.multiply(quaternionf);
        matrices.translate(0.0F, -var1 * 0.0625F, -var2 * 0.0625F);
    }

    private void drawEyes(MatrixStack matrices, CatModel.Inner_jr inner, float var3) {
        float sizeX = 0.2F + 0.75F * inner.dilate();

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            float f1 = (float)b0 * 1.3F;
            this.cubeBuilder.cube(matrices, f1 - 0.8F, -1.05F, -3.36F, 1.6F, 1.3F, 0.05F, 0, 44, b0 < 0);
            this.cubeBuilder.cube(matrices, f1 - sizeX * 0.5F, -0.95F, -3.4F, sizeX, 1.1F, 0.03F, 6, 44, false);
            this.cubeBuilder.cube(matrices, f1 + 0.12F, -0.85F, -3.42F, 0.35F, 0.35F, 0.02F, 8, 44, false);
            this.cubeBuilder.cube(matrices, f1 - 0.4F, -0.1F, -3.42F, 0.15F, 0.15F, 0.02F, 8, 44, false);
            if (var3 > 0.02F) {
                this.cubeBuilder.cube(matrices, f1 - 0.85F, -1.1F, -3.47F, 1.7F, 1.4F * var3, 0.05F, 10, 44, false);
            }
        }
    }

    private void drawWhiskers(MatrixStack matrices, CatModel.Inner_jr inner) {
        float f = MathHelper.sin((double)(inner.age * 0.3F)) * 0.02F * (1.0F + inner.bliss);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            for (int i = 0; i < 3; i++) {
                matrices.push();
                matrices.translate((float)b0 * 1.0F * 0.0625F, (0.85F + (float)i * 0.3F) * 0.0625F, -0.2375F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotation((float)b0 * (0.25F + (float)i * 0.2F) + f));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotation((float)(b0 * (i - 1)) * 0.12F));
                this.cubeBuilder.cube(matrices, b0 > 0 ? 0.0F : -2.8F, -0.025F, -0.025F, 2.8F, 0.05F, 0.05F, 52, 19, false);
                matrices.pop();
            }
        }
    }

    private void drawLegs(MatrixStack matrices, CatBehavior catBehavior, CatModel.Inner_jr inner) {
        matrices.push();
        pivotRotate(matrices, -8.5F, -1.0F, RotationAxis.POSITIVE_X.rotation(inner.arch * 0.3F));
        pivotRotate(matrices, -8.5F, -1.0F, RotationAxis.POSITIVE_Y.rotation(inner.loaf * 0.55F));
        float f = 1.0F + MathHelper.sin((double)(inner.age * 0.1F)) * 0.035F * (1.0F - inner.amount);
        matrices.push();
        matrices.translate(0.0F, -0.53125F, -0.21875F);
        matrices.scale(f, f, 1.0F);
        matrices.translate(0.0F, 0.53125F, 0.21875F);
        this.cubeBuilder.cube(matrices, -3.0F, -11.0F, -6.0F, 6.0F, 5.0F, 5.0F, 0, 0, false);
        matrices.pop();
        float pitch = inner.pitch();

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            boolean flag = b0 > 0;
            float f2 = inner.cycle + (flag ? (float) (Math.PI / 2) : (float) (Math.PI * 3.0 / 2.0));
            float sin = MathHelper.sin((double)f2);
            float f4 = Math.max(0.0F, -MathHelper.cos((double)f2)) * inner.amount;
            float f5 = sin * 0.55F * inner.amount;
            f5 = MathHelper.lerp(inner.sit, f5, -pitch);
            f5 = MathHelper.lerp(inner.loaf, f5, 1.5F);
            f5 = MathHelper.lerp(inner.stretch, f5, -1.45F - pitch);
            f5 = MathHelper.lerp(inner.crouch, f5, -1.1F);
            f5 = MathHelper.lerp(inner.leap, f5, -1.4F);
            f5 = MathHelper.lerp(inner.latch, f5, -2.3F + MathHelper.sin((double)(inner.age * 1.6F + (flag ? 0.0F : (float) Math.PI))) * 0.8F);
            f5 -= inner.arch * 0.3F;
            if (flag) {
                f5 = MathHelper.lerp(inner.groom, f5, -2.35F - inner.wipe() * 0.5F);
            }

            matrices.push();
            matrices.translate((float)b0 * 2.0F * 0.0625F, (-8.0F - f4) * 0.0625F, -0.21875F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(f5));
            if (flag) {
                matrices.multiply(RotationAxis.POSITIVE_Z.rotation(-inner.groom * 0.35F));
            }

            this.cubeBuilder.cube(matrices, -1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, 0, 19, !flag);
            matrices.pop();
        }

        float f6 = 0.5F - inner.sit * 0.5F + inner.stretch * 0.5F + inner.loaf * 1.1F;
        matrices.push();
        matrices.translate(0.0F, -0.5625F, -0.3125F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(f6));
        this.cubeBuilder.cube(matrices, -1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F, 46, 0, false);
        this.cubeBuilder.cube(matrices, -1.7F, -1.0F, -1.7F, 3.4F, 0.7F, 3.4F, 24, 44, false);
        this.cubeBuilder.cube(matrices, -0.35F, -0.75F, -2.35F, 0.7F, 0.7F, 0.7F, 40, 44, false);
        matrices.pop();
        this.drawHead(matrices, catBehavior, inner, f6);
        matrices.pop();
    }

    private void drawMouth(MatrixStack matrices, float var2) {
        matrices.push();
        matrices.translate(0.0F, 0.103125F, -0.20625F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(var2 * 0.8F));
        this.cubeBuilder.cube(matrices, -0.8F, 0.0F, -0.7F, 1.6F, 0.5F, 0.7F, 48, 32, false);
        if (var2 > 0.25F) {
            this.cubeBuilder.cube(matrices, -0.45F, -0.12F, -0.85F, 0.9F, 0.25F, 1.0F, 56, 32, false);
        }

        matrices.pop();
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

        public Inner_jr(CatBehavior catBehavior, float age, float tickDelta) {
            this.age = age;
            this.tickDelta = tickDelta;
            this.leap = catBehavior.getLeap(tickDelta);
            this.latch = catBehavior.getLatch(tickDelta);
            this.latchPitch = catBehavior.getLatchPitch(tickDelta);
            this.amount = catBehavior.getLimbSwingAmount(tickDelta) * (1.0F - Math.max(this.leap, this.latch));
            this.cycle = catBehavior.getLimbSwing(tickDelta) * 1.0F;
            this.sit = catBehavior.getSit(tickDelta);
            this.loaf = catBehavior.getLoaf(tickDelta);
            this.stretch = catBehavior.getStretch(tickDelta);
            this.arch = catBehavior.getArch(tickDelta);
            this.crouch = catBehavior.getCrouch(tickDelta);
            this.groom = catBehavior.getGroom(tickDelta);
            this.bliss = catBehavior.getBliss(tickDelta);
            this.mouth = catBehavior.getMouth(tickDelta);
            this.wrap = catBehavior.getWrap(tickDelta);
            this.puff = catBehavior.getPuff(tickDelta);
            this.wiggle = catBehavior.getWiggle(tickDelta);
            this.tailWag = catBehavior.getTailWag(tickDelta);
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
            float sin = f < 6.0F ? MathHelper.sin((double)(f / 6.0F * (float) Math.PI)) : 0.0F;
            float f3 = f1 < 30.0F ? MathHelper.sin((double)(f1 / 30.0F * (float) Math.PI)) * 0.85F : 0.0F;
            return Math.max(sin, f3);
        }

        public float pitch() {
            return this.stretch * 0.65F - this.sit * 0.8F + this.crouch * 0.12F - this.leap * 0.2F;
        }
    }
}

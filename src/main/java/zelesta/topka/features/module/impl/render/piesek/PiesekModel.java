package zelesta.topka.features.module.impl.render.piesek;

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
public class PiesekModel {
    private static final float FLOAT_VALUE = 0.0625F;
    private static final float FLOAT_VALUE_2 = 1.0F;
    private static final float FLOAT_VALUE_3 = -2.1F;
    private static final float FLOAT_VALUE_4 = -0.8F;
    private static final float FLOAT_VALUE_5 = -1.9F;
    private static final float FLOAT_VALUE_6 = -1.57F;
    private static final float FLOAT_VALUE_7 = 0.08F;
    private static final float FLOAT_VALUE_8 = 0.35F;
    private static final float FLOAT_VALUE_9 = 0.3F;
    private static final float FLOAT_VALUE_10 = -12.3F;
    private static final float FLOAT_VALUE_11 = -16.5F;
    private static final float FLOAT_VALUE_12 = -7.5F;
    private static final float FLOAT_VALUE_13 = 2.7915928F;
    private static final float FLOAT_VALUE_14 = 0.36F;
    private static final float FLOAT_VALUE_15 = 0.14F;
    private static final Identifier DACHSHUND = Identifier.of("client", "textures/pet/dachshund.png");
    private final CubeBuilder cubeBuilder = new CubeBuilder(64.0F, 64.0F);

    public void render(MatrixStack matrices, Immediate entityVertexConsumers, PiesekBrain piesekBrain, float age, float tickDelta, float scale, int var7) {
        this.cubeBuilder.begin(entityVertexConsumers.getBuffer(RenderLayers.entityTranslucent(DACHSHUND, false)), var7);
        PiesekModel.Inner_pf inner = new PiesekModel.Inner_pf(piesekBrain, age, tickDelta);
        matrices.push();
        if (scale != 1.0F) {
            matrices.scale(scale, scale, scale);
        }

        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(piesekBrain.getBodyYaw(tickDelta)));
        if (inner.latch > 0.01F) {
            applyJoint(matrices, -12.3F, -16.5F, RotationAxis.POSITIVE_X.rotation(-inner.latchPitch));
            applyJoint(matrices, -12.3F, -16.5F, RotationAxis.POSITIVE_Y.rotation(MathHelper.sin((double)(age * 1.7F)) * 0.3F * inner.latch));
        }

        applyJoint(matrices, -7.5F, 0.0F, RotationAxis.POSITIVE_Z.rotation(MathHelper.sin((double)(age * 2.3F)) * 0.38F * inner.shake));
        float f = -Math.abs(MathHelper.sin((double)inner.cycle))
            * 0.5F
            * inner.amount
            * (1.0F - inner.gallop);
        float f1 = -Math.abs(MathHelper.sin((double)inner.cycle)) * 1.2F * inner.gallop;
        float f2 = inner.lay * 3.4F - inner.belly * 0.6F + inner.sit * 4.5F + inner.bow * 0.2F;
        matrices.translate(0.0F, (f2 + f + f1) * 0.0625F, 0.0F);
        if (inner.belly > 0.01F) {
            applyJoint(matrices, -7.5F, 0.0F, RotationAxis.POSITIVE_Z.rotation(inner.belly * 2.7915928F));
        }

        float f3 = inner.bow * 0.36F
            - inner.sit * 0.45F
            - inner.leap * 0.3F
            + MathHelper.sin((double)inner.cycle) * 0.12F * inner.gallop;
        float f4 = inner.bow > inner.sit ? -7.5F : -4.5F;
        applyJoint(matrices, f4, 5.5F, RotationAxis.POSITIVE_X.rotation(f3));
        this.renderBody(matrices, piesekBrain, inner, f3);
        this.renderLegs(matrices, piesekBrain, inner);
        matrices.pop();
    }

    private static void applyJoint(MatrixStack matrixStack, float var1, float var2, Quaternionf quaternionf) {
        matrixStack.translate(0.0F, var1 * 0.0625F, var2 * 0.0625F);
        matrixStack.multiply(quaternionf);
        matrixStack.translate(0.0F, -var1 * 0.0625F, -var2 * 0.0625F);
    }

    private void renderBody(MatrixStack matrices, PiesekBrain piesekBrain, PiesekModel.Inner_pf inner, float var4) {
        float f = 1.0F + MathHelper.sin((double)(inner.age * 0.12F)) * 0.03F * (1.0F - inner.amount);
        matrices.push();
        matrices.translate(0.0F, -0.46875F, -0.375F);
        matrices.scale(f, f, 1.0F);
        matrices.translate(0.0F, 0.46875F, 0.375F);
        this.cubeBuilder.cube(matrices, -3.0F, -11.0F, -9.0F, 6.0F, 7.0F, 6.0F, 0, 0, false);
        matrices.pop();
        float sin = inner.state == PiesekBrain.PiesekState.DIG ? MathHelper.sin((double)(inner.age * 0.55F)) : 0.0F;
        float f2 = inner.belly > 0.05F ? MathHelper.sin((double)(inner.age * 0.45F)) * 0.6F : 0.0F;
        float f3 = -(inner.lay + inner.bow) * 1.1F;

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            boolean flag = b0 > 0;
            float f4 = inner.cycle + MathHelper.lerp(inner.gallop, flag ? 0.0F : (float) Math.PI, flag ? 0.0F : 0.35F);
            float f5 = MathHelper.cos((double)f4) * (0.85F + inner.gallop * 0.3F) * inner.amount;
            float f6 = Math.max(0.0F, MathHelper.sin((double)f4)) * 1.3F * inner.amount;
            float sin2 = flag ? sin : -sin;
            float f8 = f5 + sin2 * 0.9F;
            f8 = MathHelper.lerp(inner.rest(), f8, -1.45F);
            f8 = MathHelper.lerp(inner.belly, f8, -0.5F + (flag ? f2 : -f2));
            f8 = MathHelper.lerp(inner.bow, f8, -1.56F + sin2 * 0.9F);
            f8 = MathHelper.lerp(inner.sit, f8, -var4);
            f8 = MathHelper.lerp(inner.leap, f8, -1.3F);
            f8 = MathHelper.lerp(inner.latch, f8, -1.6F + MathHelper.sin((double)(inner.age * 0.9F + (float)b0)) * 0.35F);
            matrices.push();
            matrices.translate((float)b0 * 2.0F * 0.0625F, (-4.0F + f3 - f6) * 0.0625F, -0.40625F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(f8));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation((float)(-b0) * (inner.lay * 0.18F + inner.belly * 0.25F)));
            this.cubeBuilder.cube(matrices, -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, 34, 24, !flag);
            matrices.pop();
        }

        float barkKick = piesekBrain.getBarkKick(inner.tickDelta);
        float f10 = 0.52F - barkKick * 0.25F + inner.sit * 0.2F + inner.rest() * 1.05F + inner.belly * 1.0F;
        matrices.push();
        matrices.translate(0.0F, -0.5625F, -0.46875F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(f10));
        this.cubeBuilder.cube(matrices, -2.0F, -5.0F, -2.0F, 4.0F, 5.0F, 4.0F, 22, 13, false);
        matrices.pop();
        this.renderHead(matrices, piesekBrain, inner, barkKick, f10);
    }

    private void renderLegs(MatrixStack matrices, PiesekBrain piesekBrain, PiesekModel.Inner_pf inner) {
        matrices.push();
        matrices.translate(0.0F, -0.46875F, -0.1875F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(MathHelper.sin((double)inner.cycle) * 0.1F * inner.amount));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(MathHelper.sin((double)(inner.cycle + 0.6F)) * 0.18F * inner.gallop));
        matrices.translate(0.0F, 0.46875F, 0.1875F);
        this.cubeBuilder.cube(matrices, -2.5F, -10.5F, -3.0F, 5.0F, 6.0F, 6.0F, 24, 0, false);
        this.cubeBuilder.cube(matrices, -3.0F, -10.5F, 3.0F, 6.0F, 6.0F, 5.0F, 0, 13, false);
        float f = inner.belly > 0.05F ? MathHelper.sin((double)(inner.age * 0.45F + 1.2F)) * 0.6F : 0.0F;
        float f1 = -(inner.lay + inner.sit) * 1.5F;

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            boolean flag = b0 > 0;
            float f2 = inner.cycle + MathHelper.lerp(inner.gallop, flag ? (float) Math.PI : 0.0F, 2.670354F + (flag ? 0.35F : 0.0F));
            float f3 = MathHelper.cos((double)f2) * (0.85F + inner.gallop * 0.3F) * inner.amount;
            float f4 = Math.max(0.0F, MathHelper.sin((double)f2)) * 1.3F * inner.amount;
            float f5 = MathHelper.sin((double)(inner.age * 1.4F + (float)b0 * 1.3F)) * 0.55F;
            float f6 = MathHelper.lerp(inner.lay, f3, 1.2F);
            f6 = MathHelper.lerp(inner.belly, f6, -0.3F + (flag ? f : -f));
            f6 = MathHelper.lerp(inner.sit, f6, -1.45F);
            f6 = MathHelper.lerp(inner.leap, f6, 1.1F);
            f6 = MathHelper.lerp(inner.latch, f6, inner.latchPitch * 0.6F + f5);
            matrices.push();
            matrices.translate((float)b0 * 2.2F * 0.0625F, (-4.0F + f1 - f4) * 0.0625F, 0.3125F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(f6));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation((float)(-b0) * (inner.lay * 0.3F + inner.sit * 0.12F)));
            this.cubeBuilder.cube(matrices, -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, 34, 24, !flag);
            matrices.pop();
        }

        this.renderTail(matrices, piesekBrain, inner);
        matrices.pop();
    }

    private void renderHead(MatrixStack matrices, PiesekBrain piesekBrain, PiesekModel.Inner_pf inner, float barkKick, float var5) {
        float f = -piesekBrain.getHeadYaw(inner.tickDelta) * (float) (Math.PI / 180.0);
        float f1 = inner.state == PiesekBrain.PiesekState.SNIFF ? MathHelper.sin((double)(inner.age * 1.2F)) * 0.09F : 0.0F;
        float f2 = piesekBrain.getHeadPitch(inner.tickDelta) * (float) (Math.PI / 180.0)
            - barkKick * 0.45F
            + f1
            + MathHelper.sin((double)(inner.cycle * 2.0F)) * 0.05F * inner.amount
            - inner.sit * 0.15F;
        float earLoose = piesekBrain.getEarLoose(inner.tickDelta);
        float tongue = piesekBrain.getTongue(inner.tickDelta);
        float f5 = Math.max(piesekBrain.getMouthOpen(inner.tickDelta), tongue * 0.3F);
        float f6 = Math.max(inner.blink(), Math.max(inner.rest(), inner.belly * 0.5F));
        matrices.push();
        matrices.translate(
            0.0F, (-9.0F - 5.0F * MathHelper.cos((double)var5)) * 0.0625F, (-7.5F - 5.0F * MathHelper.sin((double)var5)) * 0.0625F
        );
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(f2));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(-inner.belly * 1.1F));
        this.cubeBuilder.cube(matrices, -2.5F, -2.5F, -3.0F, 5.0F, 5.0F, 5.0F, 38, 13, false);
        this.cubeBuilder.cube(matrices, -1.5F, 0.0F, -6.0F, 3.0F, 2.0F, 3.0F, 0, 24, false);
        this.cubeBuilder.cube(matrices, -1.0F, 0.0F, -7.0F, 2.0F, 1.0F, 1.0F, 14, 24, false);
        if (f6 > 0.02F) {
            for (int b0 = -1; b0 <= 1; b0 += 2) {
                this.cubeBuilder.cube(matrices, (float)b0 * 1.45F - 0.85F, -1.45F, -3.08F, 1.7F, 1.7F * f6, 0.1F, 40, 19, false);
            }
        }

        if (f5 > 0.02F) {
            matrices.push();
            matrices.translate(0.0F, 0.13125F, -0.1875F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(f5 * 0.7F));
            this.cubeBuilder.cube(matrices, -1.5F, 0.0F, -3.0F, 3.0F, 1.0F, 3.0F, 20, 24, false);
            if (tongue > 0.02F) {
                matrices.translate(0.0F, 0.04375F, -0.0375F);
                matrices.multiply(RotationAxis.POSITIVE_X.rotation(tongue * (0.3F + MathHelper.sin((double)(inner.age * 0.55F)) * 0.12F)));
                matrices.scale(1.0F, 1.0F, tongue);
                this.cubeBuilder.cube(matrices, -1.0F, 0.0F, -3.0F, 2.0F, 1.0F, 3.0F, 54, 24, false);
            }

            matrices.pop();
        }

        this.renderEar(matrices, inner, earLoose, 1.0F);
        this.renderEar(matrices, inner, earLoose, -1.0F);
        matrices.pop();
    }

    private void renderTail(MatrixStack matrices, PiesekBrain piesekBrain, PiesekModel.Inner_pf inner) {
        float wagPhase = piesekBrain.getWagPhase(inner.tickDelta);
        float wagAmp = piesekBrain.getWagAmp(inner.tickDelta);
        float clamped = MathHelper.clamp((wagAmp - 0.08F) / 0.35F, 0.0F, 1.0F);
        float f3 = MathHelper.lerp(inner.lay, MathHelper.lerp(clamped, -2.1F, -0.8F), -1.9F);
        f3 = MathHelper.lerp(Math.max(inner.belly, inner.leap), f3, -1.57F);
        matrices.push();
        matrices.translate(0.0F, -0.59375F, 0.46875F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(f3));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(MathHelper.sin((double)wagPhase) * wagAmp));
        this.cubeBuilder.cube(matrices, -1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0, 32, false);
        matrices.translate(0.0F, -0.4375F, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(0.35F * (1.0F - inner.belly)));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(MathHelper.sin((double)(wagPhase - 0.7F)) * wagAmp * 0.9F));
        this.cubeBuilder.cube(matrices, -1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, 8, 32, false);
        matrices.pop();
    }

    private void renderEar(MatrixStack matrices, PiesekModel.Inner_pf inner, float earLoose, float var4) {
        float f = Math.abs(MathHelper.sin((double)(inner.cycle + var4))) * 0.35F * inner.amount
            + Math.abs(MathHelper.sin((double)(inner.age * 2.3F + var4))) * 0.6F * inner.shake
            + Math.abs(MathHelper.sin((double)(inner.age * 1.7F + var4))) * 0.4F * inner.latch;
        float f1 = MathHelper.sin((double)(inner.age * 0.07F + var4 * 2.1F)) * 0.05F;
        float f2 = 0.12F + inner.amount * 0.45F + earLoose * 0.25F + f + f1 + inner.leap * 0.6F;
        float f3 = 0.22F + earLoose * 0.2F + f * 0.5F;
        matrices.push();
        matrices.translate(var4 * 2.7F * 0.0625F, -0.1125F, -0.03125F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(f2));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(-var4 * f3));
        this.cubeBuilder.cube(matrices, -0.5F, 0.0F, -1.5F, 1.0F, 5.0F, 3.0F, 46, 24, var4 < 0.0F);
        matrices.pop();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_pf {
        public final PiesekBrain.PiesekState state;
        public final float age;
        public final float tickDelta;
        public final float amount;
        public final float cycle;
        public final float gallop;
        public final float lay;
        public final float sit;
        public final float belly;
        public final float bow;
        public final float shake;
        public final float leap;
        public final float latch;
        public final float latchPitch;

        public Inner_pf(PiesekBrain piesekBrain, float age, float tickDelta) {
            this.state = piesekBrain.getState();
            this.age = age;
            this.tickDelta = tickDelta;
            this.leap = piesekBrain.getLeap(tickDelta);
            this.latch = piesekBrain.getLatch(tickDelta);
            this.latchPitch = piesekBrain.getLatchPitch(tickDelta);
            float f = 1.0F - Math.max(this.leap, this.latch);
            this.amount = piesekBrain.getLimbSwingAmount(tickDelta) * f;
            this.cycle = piesekBrain.getLimbSwing(tickDelta) * 1.0F;
            float f1 = (float)piesekBrain.getSmoothVel().horizontalLength();
            this.gallop = MathHelper.clamp((f1 - 0.36F) / 0.14F, 0.0F, 1.0F) * this.amount;
            this.lay = piesekBrain.getLay(tickDelta);
            this.sit = piesekBrain.getSit(tickDelta);
            this.belly = piesekBrain.getBelly(tickDelta);
            this.bow = piesekBrain.getBow(tickDelta);
            this.shake = piesekBrain.getShake(tickDelta);
        }

        public float rest() {
            return Math.max(0.0F, this.lay - this.belly);
        }

        public float blink() {
            float f = this.age % 95.0F;
            return f < 5.0F ? MathHelper.sin((double)(f / 5.0F * (float) Math.PI)) : 0.0F;
        }
    }
}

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
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/pet/dachshund.png");
    private final CubeBuilder cubeBuilder = new CubeBuilder(64.0F, 64.0F);

    public void render(MatrixStack var1, Immediate var2, PiesekBrain var3, float var4, float var5, float var6, int var7) {
        this.cubeBuilder.begin(var2.getBuffer(RenderLayers.entityTranslucent(IDENTIFIER, false)), var7);
        PiesekModel.Inner_pf piesekmodel$inner_pf = new PiesekModel.Inner_pf(var3, var4, var5);
        var1.push();
        if (var6 != 1.0F) {
            var1.scale(var6, var6, var6);
        }

        var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
        var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var3.getBodyYaw(var5)));
        if (piesekmodel$inner_pf.latch > 0.01F) {
            priv_hlz(var1, -12.3F, -16.5F, RotationAxis.POSITIVE_X.rotation(-piesekmodel$inner_pf.latchPitch));
            priv_hlz(var1, -12.3F, -16.5F, RotationAxis.POSITIVE_Y.rotation(MathHelper.sin((double)(var4 * 1.7F)) * 0.3F * piesekmodel$inner_pf.latch));
        }

        priv_hlz(var1, -7.5F, 0.0F, RotationAxis.POSITIVE_Z.rotation(MathHelper.sin((double)(var4 * 2.3F)) * 0.38F * piesekmodel$inner_pf.shake));
        float f = -Math.abs(MathHelper.sin((double)piesekmodel$inner_pf.cycle))
            * 0.5F
            * piesekmodel$inner_pf.amount
            * (1.0F - piesekmodel$inner_pf.gallop);
        float f1 = -Math.abs(MathHelper.sin((double)piesekmodel$inner_pf.cycle)) * 1.2F * piesekmodel$inner_pf.gallop;
        float f2 = piesekmodel$inner_pf.lay * 3.4F - piesekmodel$inner_pf.belly * 0.6F + piesekmodel$inner_pf.sit * 4.5F + piesekmodel$inner_pf.bow * 0.2F;
        var1.translate(0.0F, (f2 + f + f1) * 0.0625F, 0.0F);
        if (piesekmodel$inner_pf.belly > 0.01F) {
            priv_hlz(var1, -7.5F, 0.0F, RotationAxis.POSITIVE_Z.rotation(piesekmodel$inner_pf.belly * 2.7915928F));
        }

        float f3 = piesekmodel$inner_pf.bow * 0.36F
            - piesekmodel$inner_pf.sit * 0.45F
            - piesekmodel$inner_pf.leap * 0.3F
            + MathHelper.sin((double)piesekmodel$inner_pf.cycle) * 0.12F * piesekmodel$inner_pf.gallop;
        float f4 = piesekmodel$inner_pf.bow > piesekmodel$inner_pf.sit ? -7.5F : -4.5F;
        priv_hlz(var1, f4, 5.5F, RotationAxis.POSITIVE_X.rotation(f3));
        this.priv_alz(var1, var3, piesekmodel$inner_pf, f3);
        this.priv_clz(var1, var3, piesekmodel$inner_pf);
        var1.pop();
    }

    private static void priv_hlz(MatrixStack var0, float var1, float var2, Quaternionf var3) {
        var0.translate(0.0F, var1 * 0.0625F, var2 * 0.0625F);
        var0.multiply(var3);
        var0.translate(0.0F, -var1 * 0.0625F, -var2 * 0.0625F);
    }

    private void priv_alz(MatrixStack var1, PiesekBrain var2, PiesekModel.Inner_pf var3, float var4) {
        float f = 1.0F + MathHelper.sin((double)(var3.age * 0.12F)) * 0.03F * (1.0F - var3.amount);
        var1.push();
        var1.translate(0.0F, -0.46875F, -0.375F);
        var1.scale(f, f, 1.0F);
        var1.translate(0.0F, 0.46875F, 0.375F);
        this.cubeBuilder.cube(var1, -3.0F, -11.0F, -9.0F, 6.0F, 7.0F, 6.0F, 0, 0, false);
        var1.pop();
        float f1 = var3.state == PiesekBrain.PiesekState.DIG ? MathHelper.sin((double)(var3.age * 0.55F)) : 0.0F;
        float f2 = var3.belly > 0.05F ? MathHelper.sin((double)(var3.age * 0.45F)) * 0.6F : 0.0F;
        float f3 = -(var3.lay + var3.bow) * 1.1F;

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            boolean flag = b0 > 0;
            float f4 = var3.cycle + MathHelper.lerp(var3.gallop, flag ? 0.0F : (float) Math.PI, flag ? 0.0F : 0.35F);
            float f5 = MathHelper.cos((double)f4) * (0.85F + var3.gallop * 0.3F) * var3.amount;
            float f6 = Math.max(0.0F, MathHelper.sin((double)f4)) * 1.3F * var3.amount;
            float f7 = flag ? f1 : -f1;
            float f8 = f5 + f7 * 0.9F;
            f8 = MathHelper.lerp(var3.rest(), f8, -1.45F);
            f8 = MathHelper.lerp(var3.belly, f8, -0.5F + (flag ? f2 : -f2));
            f8 = MathHelper.lerp(var3.bow, f8, -1.56F + f7 * 0.9F);
            f8 = MathHelper.lerp(var3.sit, f8, -var4);
            f8 = MathHelper.lerp(var3.leap, f8, -1.3F);
            f8 = MathHelper.lerp(var3.latch, f8, -1.6F + MathHelper.sin((double)(var3.age * 0.9F + (float)b0)) * 0.35F);
            var1.push();
            var1.translate((float)b0 * 2.0F * 0.0625F, (-4.0F + f3 - f6) * 0.0625F, -0.40625F);
            var1.multiply(RotationAxis.POSITIVE_X.rotation(f8));
            var1.multiply(RotationAxis.POSITIVE_Z.rotation((float)(-b0) * (var3.lay * 0.18F + var3.belly * 0.25F)));
            this.cubeBuilder.cube(var1, -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, 34, 24, !flag);
            var1.pop();
        }

        float f9 = var2.getBarkKick(var3.tickDelta);
        float f10 = 0.52F - f9 * 0.25F + var3.sit * 0.2F + var3.rest() * 1.05F + var3.belly * 1.0F;
        var1.push();
        var1.translate(0.0F, -0.5625F, -0.46875F);
        var1.multiply(RotationAxis.POSITIVE_X.rotation(f10));
        this.cubeBuilder.cube(var1, -2.0F, -5.0F, -2.0F, 4.0F, 5.0F, 4.0F, 22, 13, false);
        var1.pop();
        this.priv_blz(var1, var2, var3, f9, f10);
    }

    private void priv_clz(MatrixStack var1, PiesekBrain var2, PiesekModel.Inner_pf var3) {
        var1.push();
        var1.translate(0.0F, -0.46875F, -0.1875F);
        var1.multiply(RotationAxis.POSITIVE_Y.rotation(MathHelper.sin((double)var3.cycle) * 0.1F * var3.amount));
        var1.multiply(RotationAxis.POSITIVE_X.rotation(MathHelper.sin((double)(var3.cycle + 0.6F)) * 0.18F * var3.gallop));
        var1.translate(0.0F, 0.46875F, 0.1875F);
        this.cubeBuilder.cube(var1, -2.5F, -10.5F, -3.0F, 5.0F, 6.0F, 6.0F, 24, 0, false);
        this.cubeBuilder.cube(var1, -3.0F, -10.5F, 3.0F, 6.0F, 6.0F, 5.0F, 0, 13, false);
        float f = var3.belly > 0.05F ? MathHelper.sin((double)(var3.age * 0.45F + 1.2F)) * 0.6F : 0.0F;
        float f1 = -(var3.lay + var3.sit) * 1.5F;

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            boolean flag = b0 > 0;
            float f2 = var3.cycle + MathHelper.lerp(var3.gallop, flag ? (float) Math.PI : 0.0F, 2.670354F + (flag ? 0.35F : 0.0F));
            float f3 = MathHelper.cos((double)f2) * (0.85F + var3.gallop * 0.3F) * var3.amount;
            float f4 = Math.max(0.0F, MathHelper.sin((double)f2)) * 1.3F * var3.amount;
            float f5 = MathHelper.sin((double)(var3.age * 1.4F + (float)b0 * 1.3F)) * 0.55F;
            float f6 = MathHelper.lerp(var3.lay, f3, 1.2F);
            f6 = MathHelper.lerp(var3.belly, f6, -0.3F + (flag ? f : -f));
            f6 = MathHelper.lerp(var3.sit, f6, -1.45F);
            f6 = MathHelper.lerp(var3.leap, f6, 1.1F);
            f6 = MathHelper.lerp(var3.latch, f6, var3.latchPitch * 0.6F + f5);
            var1.push();
            var1.translate((float)b0 * 2.2F * 0.0625F, (-4.0F + f1 - f4) * 0.0625F, 0.3125F);
            var1.multiply(RotationAxis.POSITIVE_X.rotation(f6));
            var1.multiply(RotationAxis.POSITIVE_Z.rotation((float)(-b0) * (var3.lay * 0.3F + var3.sit * 0.12F)));
            this.cubeBuilder.cube(var1, -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, 34, 24, !flag);
            var1.pop();
        }

        this.priv_jlz(var1, var2, var3);
        var1.pop();
    }

    private void priv_blz(MatrixStack var1, PiesekBrain var2, PiesekModel.Inner_pf var3, float var4, float var5) {
        float f = -var2.getHeadYaw(var3.tickDelta) * (float) (Math.PI / 180.0);
        float f1 = var3.state == PiesekBrain.PiesekState.SNIFF ? MathHelper.sin((double)(var3.age * 1.2F)) * 0.09F : 0.0F;
        float f2 = var2.getHeadPitch(var3.tickDelta) * (float) (Math.PI / 180.0)
            - var4 * 0.45F
            + f1
            + MathHelper.sin((double)(var3.cycle * 2.0F)) * 0.05F * var3.amount
            - var3.sit * 0.15F;
        float f3 = var2.getEarLoose(var3.tickDelta);
        float f4 = var2.getTongue(var3.tickDelta);
        float f5 = Math.max(var2.getMouthOpen(var3.tickDelta), f4 * 0.3F);
        float f6 = Math.max(var3.blink(), Math.max(var3.rest(), var3.belly * 0.5F));
        var1.push();
        var1.translate(
            0.0F, (-9.0F - 5.0F * MathHelper.cos((double)var5)) * 0.0625F, (-7.5F - 5.0F * MathHelper.sin((double)var5)) * 0.0625F
        );
        var1.multiply(RotationAxis.POSITIVE_Y.rotation(f));
        var1.multiply(RotationAxis.POSITIVE_X.rotation(f2));
        var1.multiply(RotationAxis.POSITIVE_Z.rotation(-var3.belly * 1.1F));
        this.cubeBuilder.cube(var1, -2.5F, -2.5F, -3.0F, 5.0F, 5.0F, 5.0F, 38, 13, false);
        this.cubeBuilder.cube(var1, -1.5F, 0.0F, -6.0F, 3.0F, 2.0F, 3.0F, 0, 24, false);
        this.cubeBuilder.cube(var1, -1.0F, 0.0F, -7.0F, 2.0F, 1.0F, 1.0F, 14, 24, false);
        if (f6 > 0.02F) {
            for (int b0 = -1; b0 <= 1; b0 += 2) {
                this.cubeBuilder.cube(var1, (float)b0 * 1.45F - 0.85F, -1.45F, -3.08F, 1.7F, 1.7F * f6, 0.1F, 40, 19, false);
            }
        }

        if (f5 > 0.02F) {
            var1.push();
            var1.translate(0.0F, 0.13125F, -0.1875F);
            var1.multiply(RotationAxis.POSITIVE_X.rotation(f5 * 0.7F));
            this.cubeBuilder.cube(var1, -1.5F, 0.0F, -3.0F, 3.0F, 1.0F, 3.0F, 20, 24, false);
            if (f4 > 0.02F) {
                var1.translate(0.0F, 0.04375F, -0.0375F);
                var1.multiply(RotationAxis.POSITIVE_X.rotation(f4 * (0.3F + MathHelper.sin((double)(var3.age * 0.55F)) * 0.12F)));
                var1.scale(1.0F, 1.0F, f4);
                this.cubeBuilder.cube(var1, -1.0F, 0.0F, -3.0F, 2.0F, 1.0F, 3.0F, 54, 24, false);
            }

            var1.pop();
        }

        this.priv_tlz(var1, var3, f3, 1.0F);
        this.priv_tlz(var1, var3, f3, -1.0F);
        var1.pop();
    }

    private void priv_jlz(MatrixStack var1, PiesekBrain var2, PiesekModel.Inner_pf var3) {
        float f = var2.getWagPhase(var3.tickDelta);
        float f1 = var2.getWagAmp(var3.tickDelta);
        float f2 = MathHelper.clamp((f1 - 0.08F) / 0.35F, 0.0F, 1.0F);
        float f3 = MathHelper.lerp(var3.lay, MathHelper.lerp(f2, -2.1F, -0.8F), -1.9F);
        f3 = MathHelper.lerp(Math.max(var3.belly, var3.leap), f3, -1.57F);
        var1.push();
        var1.translate(0.0F, -0.59375F, 0.46875F);
        var1.multiply(RotationAxis.POSITIVE_X.rotation(f3));
        var1.multiply(RotationAxis.POSITIVE_Z.rotation(MathHelper.sin((double)f) * f1));
        this.cubeBuilder.cube(var1, -1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0, 32, false);
        var1.translate(0.0F, -0.4375F, 0.0F);
        var1.multiply(RotationAxis.POSITIVE_X.rotation(0.35F * (1.0F - var3.belly)));
        var1.multiply(RotationAxis.POSITIVE_Z.rotation(MathHelper.sin((double)(f - 0.7F)) * f1 * 0.9F));
        this.cubeBuilder.cube(var1, -1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, 8, 32, false);
        var1.pop();
    }

    private void priv_tlz(MatrixStack var1, PiesekModel.Inner_pf var2, float var3, float var4) {
        float f = Math.abs(MathHelper.sin((double)(var2.cycle + var4))) * 0.35F * var2.amount
            + Math.abs(MathHelper.sin((double)(var2.age * 2.3F + var4))) * 0.6F * var2.shake
            + Math.abs(MathHelper.sin((double)(var2.age * 1.7F + var4))) * 0.4F * var2.latch;
        float f1 = MathHelper.sin((double)(var2.age * 0.07F + var4 * 2.1F)) * 0.05F;
        float f2 = 0.12F + var2.amount * 0.45F + var3 * 0.25F + f + f1 + var2.leap * 0.6F;
        float f3 = 0.22F + var3 * 0.2F + f * 0.5F;
        var1.push();
        var1.translate(var4 * 2.7F * 0.0625F, -0.1125F, -0.03125F);
        var1.multiply(RotationAxis.POSITIVE_X.rotation(f2));
        var1.multiply(RotationAxis.POSITIVE_Z.rotation(-var4 * f3));
        this.cubeBuilder.cube(var1, -0.5F, 0.0F, -1.5F, 1.0F, 5.0F, 3.0F, 46, 24, var4 < 0.0F);
        var1.pop();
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

        public Inner_pf(PiesekBrain var1, float var2, float var3) {
            this.state = var1.getState();
            this.age = var2;
            this.tickDelta = var3;
            this.leap = var1.getLeap(var3);
            this.latch = var1.getLatch(var3);
            this.latchPitch = var1.getLatchPitch(var3);
            float f = 1.0F - Math.max(this.leap, this.latch);
            this.amount = var1.getLimbSwingAmount(var3) * f;
            this.cycle = var1.getLimbSwing(var3) * 1.0F;
            float f1 = (float)var1.getSmoothVel().horizontalLength();
            this.gallop = MathHelper.clamp((f1 - 0.36F) / 0.14F, 0.0F, 1.0F) * this.amount;
            this.lay = var1.getLay(var3);
            this.sit = var1.getSit(var3);
            this.belly = var1.getBelly(var3);
            this.bow = var1.getBow(var3);
            this.shake = var1.getShake(var3);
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

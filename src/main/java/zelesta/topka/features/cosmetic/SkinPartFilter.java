package zelesta.topka.features.cosmetic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import zelesta.topka.features.cosmetic.geo.GeoBone;
import zelesta.topka.features.cosmetic.geo.GeoModel;

@Environment(EnvType.CLIENT)
public final class SkinPartFilter {
    private static final String[] TEXTS = new String[]{"Tail", "tailseg1"};
    private final SkinPartFilter.Inner_gy[][] innerGys = new SkinPartFilter.Inner_gy[TEXTS.length][];
    private final SkinPartFilter.Inner_gy innerGy = new SkinPartFilter.Inner_gy(0.1F, 0.8F);
    private final SkinPartFilter.Inner_gy innerGy2 = new SkinPartFilter.Inner_gy(0.1F, 0.8F);
    private final SkinPartFilter.Inner_gy innerGy3 = new SkinPartFilter.Inner_gy(0.1F, 0.8F);
    private float bodyYaw;
    private boolean isSneaking;
    private long lastTime;

    public SkinPartFilter() {
        for (int i = 0; i < this.innerGys.length; i++) {
            this.innerGys[i] = new SkinPartFilter.Inner_gy[]{new SkinPartFilter.Inner_gy(0.005F, 0.9F), new SkinPartFilter.Inner_gy(0.005F, 0.9F)};
        }
    }

    public void apply(GeoModel model, AbstractClientPlayerEntity player) {
        float frameDelta = this.frameDelta();
        Vec3d velocity = player.getVelocity();
        double d0 = forwardSpeed(player, velocity);
        double y = velocity.y;
        double d2 = sidewaysSpeed(player, velocity);
        float bodyYaw = player.getBodyYaw();
        float deltaBodyYaw = MathHelper.clamp(MathHelper.wrapDegrees(bodyYaw - this.bodyYaw), -20.0F, 20.0F);
        this.bodyYaw = bodyYaw;
        MinecraftClient client = MinecraftClient.getInstance();
        long i = client.world != null ? client.world.getTime() : (long)player.age;
        boolean flagx = player.isGliding() || player.isInSwimmingPose();
        this.swayTail(model, frameDelta, i, d0, y, d2, deltaBodyYaw, flagx);
        this.animateBody(model, frameDelta, player, d0, y, d2);
    }

    private void swayTail(GeoModel model, float frameDelta, long var3, double var5, double y, double var9, float deltaBodyYaw, boolean var12) {
        float f = (float)(2.0 / (Math.abs(y * 30.0) + var5 * 30.0 + 1.0));

        for (int i = 1; i <= TEXTS.length; i++) {
            float sin = (float)Math.sin((double)((float)var3 * 1.2F) / 10.0 - (double)i);
            float sin2 = (float)(Math.sin((double)((float)var3) / 10.0 - (double)i) * 8.0);
            sin += deltaBodyYaw * f + (float)(var9 * (double)f * 40.0);
            sin2 += (float)(y * 15.0 * (double)f);
            if (i == 1 && var12) {
                sin2 = 90.0F;
            }

            SkinPartFilter.Inner_gy[] innerGy = this.innerGys[i - 1];
            float f3 = innerGy[1].step(sin2, frameDelta);
            float f4 = innerGy[0].step(sin, frameDelta);
            rotateBone(model, TEXTS[i - 1], f3, f4, 0.0F);
        }
    }

    private float frameDelta() {
        long lastTime = System.nanoTime();
        if (this.lastTime == 0L) {
            this.lastTime = lastTime;
            return 1.0F;
        } else {
            float clamped = MathHelper.clamp((float)(lastTime - this.lastTime) / 5.0E7F, 0.05F, 2.0F);
            this.lastTime = lastTime;
            return clamped;
        }
    }

    private static double sidewaysSpeed(AbstractClientPlayerEntity player, Vec3d velocity) {
        double yaw = Math.toRadians((double)player.getYaw());
        return velocity.x * Math.cos(yaw) - velocity.z * Math.sin(yaw);
    }

    private static void rotateBone(GeoModel model, String text, float var2, float var3, float var4) {
        GeoBone root = model.bone(text);
        if (root != null) {
            float[] afloat = model.basePose(root);
            root.rotX = afloat[0] + (float)Math.toRadians((double)(-var2));
            root.rotY = afloat[1] + (float)Math.toRadians((double)(-var3));
            root.rotZ = afloat[2] + (float)Math.toRadians((double)var4);
        }
    }

    private static double forwardSpeed(AbstractClientPlayerEntity player, Vec3d velocity) {
        Vec3d rotationVector = player.getRotationVector();
        double length = Math.sqrt(rotationVector.x * rotationVector.x + rotationVector.z * rotationVector.z);
        return length < 1.0E-6 ? 0.0 : (velocity.x * rotationVector.x + velocity.z * rotationVector.z) / length;
    }

    public static boolean applies(GeoModel geoModel) {
        return geoModel.bone("Tail") != null || geoModel.bone("LeftEar") != null;
    }

    private void animateBody(GeoModel model, float frameDelta, AbstractClientPlayerEntity player, double var4, double y, double var8) {
        float clamped = (float)MathHelper.clamp(var4, -0.75, 0.75);
        float f1 = (float)(MathHelper.clamp(y, -1.5, 1.5) * 5.0);
        float clamped2 = (float)MathHelper.clamp(var8, -0.5, 0.5);
        float pitch = MathHelper.wrapDegrees(player.getPitch());
        float f4 = MathHelper.wrapDegrees(player.getHeadYaw() - player.getBodyYaw());
        boolean isSneaking = player.isSneaking();
        if (isSneaking && !this.isSneaking) {
            this.innerGy.floatValue4 += 20.0F;
        } else if (!isSneaking && this.isSneaking) {
            this.innerGy.floatValue4 -= 20.0F;
        }

        this.isSneaking = isSneaking;
        float f5 = pitch < -22.5F ? -4.0F : 4.0F;
        float sin = pitch + 2.0F * f5 * (f1 + clamped * 15.0F);
        float sin2 = f4 - clamped2 * 400.0F;
        float f8 = this.innerGy.step(sin, frameDelta);
        float f9 = this.innerGy2.step(sin2, frameDelta);
        float f10 = this.innerGy3.step(sin2, frameDelta);
        rotateBone(model, "LeftEar", f8, f9 / 4.0F, f9 / 4.0F);
        rotateBone(model, "RightEar", f8, f10 / 4.0F, f10 / 4.0F);
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_gy {
        private final float floatValue;
        private final float floatValue2;
        private float floatValue3;
        private float floatValue4;

        public Inner_gy(float var1, float var2) {
            this.floatValue = var1;
            this.floatValue2 = var2;
        }

        public float step(float sin, float frameDelta) {
            float f = sin - this.floatValue3;
            this.floatValue4 = this.floatValue4 + f * Math.min(this.floatValue, 1.0F) * frameDelta;
            this.floatValue3 = this.floatValue3 + (f * (1.0F - Math.min(this.floatValue2, 1.0F)) + this.floatValue4) * frameDelta;
            return this.floatValue3;
        }
    }
}

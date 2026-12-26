package zelesta.topka.features.cosmetic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerLikeState;
import net.minecraft.client.network.AbstractClientPlayerEntity;

@Environment(EnvType.CLIENT)
public final class CapePhysics {
    private static final float FLOAT_VALUE = 25.0F;
    private static final int INT_VALUE = 8;
    private CapeSimulation simulation = new CapeSimulation();
    private boolean flag;
    private double doubleValue;
    private double doubleValue2;
    private double doubleValue3;

    public void reset() {
        this.simulation = new CapeSimulation();
        this.flag = false;
    }

    public void tick(AbstractClientPlayerEntity player, float weight) {
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        if (!this.simulation.init() && this.flag) {
            ClientPlayerLikeState state = player.getState();
            double d3 = state.lerpX(1.0F);
            double d4 = state.lerpZ(1.0F);
            float bodyYaw = player.getBodyYaw();
            double sin = Math.sin(Math.toRadians((double)bodyYaw));
            double d6 = -Math.cos(Math.toRadians((double)bodyYaw));
            boolean isSubmergedInWater = player.isSubmergedInWater();
            float f1 = isSubmergedInWater ? 12.0F : 6.0F;
            double clamped = Math.clamp((this.doubleValue2 - y) * 10.0, 0.0, 1.0);
            this.simulation.setGravity(isSubmergedInWater ? 2.5F : 25.0F);
            double d8 = Math.toRadians((double)(-player.getYaw()));
            double deltaX = x - this.doubleValue;
            double deltaZ = z - this.doubleValue3;
            double d11 = Math.cos(d8) * deltaX - Math.sin(d8) * deltaZ;
            boolean isInSneakingPose = player.isInSneakingPose();
            boolean flag2 = isInSneakingPose && !this.simulation.isSneaking();
            float f2 = (float)((d3 - x) * sin + (d4 - z) * d6 + clamped + (flag2 ? 3.0 : 0.0));
            float f3 = (float)((y - this.doubleValue2) * (double)f1 + (flag2 ? 1.0 : 0.0));
            float f4 = (float)(-d11 * 2.0);
            f2 /= weight;
            f3 /= weight;
            f4 /= weight;
            this.simulation.setSneaking(isInSneakingPose);
            float f5 = 0.0F;
            float f6 = -1.0F;
            if (player.isInSwimmingPose()) {
                float f7 = (float)Math.toRadians((double)(player.getPitch() + 90.0F));
                float cos = (float)Math.cos((double)f7);
                float sin2 = (float)Math.sin((double)f7);
                f5 = -sin2 * f6;
                f6 = cos * f6;
                float f10 = cos * f2 - sin2 * f3;
                f3 = sin2 * f2 + cos * f3;
                f2 = f10;
            }

            this.simulation.setGravityDirection(f5, f6, 0.0F);
            this.simulation.applyMovement(f2, f3, f4);
            this.simulation.simulate();
            this.doubleValue = x;
            this.doubleValue2 = y;
            this.doubleValue3 = z;
        } else {
            this.doubleValue = x;
            this.doubleValue2 = y;
            this.doubleValue3 = z;
            this.flag = true;

            for (int i = 0; i < 8; i++) {
                this.simulation.setGravity(25.0F);
                this.simulation.setGravityDirection(0.0F, -1.0F, 0.0F);
                this.simulation.simulate();
            }
        }
    }

    public CapeSimulation simulation() {
        return this.simulation;
    }
}

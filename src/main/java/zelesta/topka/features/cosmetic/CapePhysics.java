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

    public void tick(AbstractClientPlayerEntity var1, float var2) {
        double d0 = var1.getX();
        double d1 = var1.getY();
        double d2 = var1.getZ();
        if (!this.simulation.init() && this.flag) {
            ClientPlayerLikeState clientplayerlikestate = var1.getState();
            double d3 = clientplayerlikestate.lerpX(1.0F);
            double d4 = clientplayerlikestate.lerpZ(1.0F);
            float f = var1.getBodyYaw();
            double d5 = Math.sin(Math.toRadians((double)f));
            double d6 = -Math.cos(Math.toRadians((double)f));
            boolean flagx = var1.isSubmergedInWater();
            float f1 = flagx ? 12.0F : 6.0F;
            double d7 = Math.clamp((this.doubleValue2 - d1) * 10.0, 0.0, 1.0);
            this.simulation.setGravity(flagx ? 2.5F : 25.0F);
            double d8 = Math.toRadians((double)(-var1.getYaw()));
            double d9 = d0 - this.doubleValue;
            double d10 = d2 - this.doubleValue3;
            double d11 = Math.cos(d8) * d9 - Math.sin(d8) * d10;
            boolean flag1 = var1.isInSneakingPose();
            boolean flag2 = flag1 && !this.simulation.isSneaking();
            float f2 = (float)((d3 - d0) * d5 + (d4 - d2) * d6 + d7 + (flag2 ? 3.0 : 0.0));
            float f3 = (float)((d1 - this.doubleValue2) * (double)f1 + (flag2 ? 1.0 : 0.0));
            float f4 = (float)(-d11 * 2.0);
            f2 /= var2;
            f3 /= var2;
            f4 /= var2;
            this.simulation.setSneaking(flag1);
            float f5 = 0.0F;
            float f6 = -1.0F;
            if (var1.isInSwimmingPose()) {
                float f7 = (float)Math.toRadians((double)(var1.getPitch() + 90.0F));
                float f8 = (float)Math.cos((double)f7);
                float f9 = (float)Math.sin((double)f7);
                f5 = -f9 * f6;
                f6 = f8 * f6;
                float f10 = f8 * f2 - f9 * f3;
                f3 = f9 * f2 + f8 * f3;
                f2 = f10;
            }

            this.simulation.setGravityDirection(f5, f6, 0.0F);
            this.simulation.applyMovement(f2, f3, f4);
            this.simulation.simulate();
            this.doubleValue = d0;
            this.doubleValue2 = d1;
            this.doubleValue3 = d2;
        } else {
            this.doubleValue = d0;
            this.doubleValue2 = d1;
            this.doubleValue3 = d2;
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

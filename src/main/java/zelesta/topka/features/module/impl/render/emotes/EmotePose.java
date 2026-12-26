package zelesta.topka.features.module.impl.render.emotes;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.model.ModelPart;

@Environment(EnvType.CLIENT)
public class EmotePose {
    public float headPitch;
    public float headYaw;
    public float headRoll;
    public float bodyPitch;
    public float bodyYaw;
    public float bodyRoll;
    public float leftArmPitch;
    public float leftArmYaw;
    public float leftArmRoll;
    public float rightArmPitch;
    public float rightArmYaw;
    public float rightArmRoll;
    public float leftLegPitch;
    public float leftLegYaw;
    public float leftLegRoll;
    public float rightLegPitch;
    public float rightLegYaw;
    public float rightLegRoll;
    public float rootX;
    public float rootUp;
    public float rootYaw;
    public float rootZ;
    public float rootPitch;

    public void reset() {
        this.headPitch = 0.0F;
        this.headYaw = 0.0F;
        this.headRoll = 0.0F;
        this.bodyPitch = 0.0F;
        this.bodyYaw = 0.0F;
        this.bodyRoll = 0.0F;
        this.leftArmPitch = 0.0F;
        this.leftArmYaw = 0.0F;
        this.leftArmRoll = 0.0F;
        this.rightArmPitch = 0.0F;
        this.rightArmYaw = 0.0F;
        this.rightArmRoll = 0.0F;
        this.leftLegPitch = 0.0F;
        this.leftLegYaw = 0.0F;
        this.leftLegRoll = 0.0F;
        this.rightLegPitch = 0.0F;
        this.rightLegYaw = 0.0F;
        this.rightLegRoll = 0.0F;
        this.rootX = 0.0F;
        this.rootUp = 0.0F;
        this.rootYaw = 0.0F;
        this.rootZ = 0.0F;
        this.rootPitch = 0.0F;
    }

    public void set(EmotePose var1) {
        this.blendToward(var1, 1.0F);
    }

    public EmotePose root(float var1, float var2, float var3) {
        this.rootX = var1;
        this.rootUp = var2;
        this.rootYaw = var3;
        return this;
    }

    public EmotePose head(float var1, float var2, float var3) {
        this.headPitch = var1;
        this.headYaw = var2;
        this.headRoll = var3;
        return this;
    }

    public void blendToward(EmotePose var1, float var2) {
        this.headPitch = MathHelper.lerp(var2, this.headPitch, var1.headPitch);
        this.headYaw = MathHelper.lerp(var2, this.headYaw, var1.headYaw);
        this.headRoll = MathHelper.lerp(var2, this.headRoll, var1.headRoll);
        this.bodyPitch = MathHelper.lerp(var2, this.bodyPitch, var1.bodyPitch);
        this.bodyYaw = MathHelper.lerp(var2, this.bodyYaw, var1.bodyYaw);
        this.bodyRoll = MathHelper.lerp(var2, this.bodyRoll, var1.bodyRoll);
        this.leftArmPitch = MathHelper.lerp(var2, this.leftArmPitch, var1.leftArmPitch);
        this.leftArmYaw = MathHelper.lerp(var2, this.leftArmYaw, var1.leftArmYaw);
        this.leftArmRoll = MathHelper.lerp(var2, this.leftArmRoll, var1.leftArmRoll);
        this.rightArmPitch = MathHelper.lerp(var2, this.rightArmPitch, var1.rightArmPitch);
        this.rightArmYaw = MathHelper.lerp(var2, this.rightArmYaw, var1.rightArmYaw);
        this.rightArmRoll = MathHelper.lerp(var2, this.rightArmRoll, var1.rightArmRoll);
        this.leftLegPitch = MathHelper.lerp(var2, this.leftLegPitch, var1.leftLegPitch);
        this.leftLegYaw = MathHelper.lerp(var2, this.leftLegYaw, var1.leftLegYaw);
        this.leftLegRoll = MathHelper.lerp(var2, this.leftLegRoll, var1.leftLegRoll);
        this.rightLegPitch = MathHelper.lerp(var2, this.rightLegPitch, var1.rightLegPitch);
        this.rightLegYaw = MathHelper.lerp(var2, this.rightLegYaw, var1.rightLegYaw);
        this.rightLegRoll = MathHelper.lerp(var2, this.rightLegRoll, var1.rightLegRoll);
        this.rootX = MathHelper.lerp(var2, this.rootX, var1.rootX);
        this.rootUp = MathHelper.lerp(var2, this.rootUp, var1.rootUp);
        this.rootYaw = MathHelper.lerp(var2, this.rootYaw, var1.rootYaw);
        this.rootZ = MathHelper.lerp(var2, this.rootZ, var1.rootZ);
        this.rootPitch = MathHelper.lerp(var2, this.rootPitch, var1.rootPitch);
    }

    public EmotePose torso(float var1, float var2, float var3) {
        this.bodyPitch = var1;
        this.bodyYaw = var2;
        this.bodyRoll = var3;
        return this;
    }

    public EmotePose arms(float var1, float var2, float var3, float var4, float var5, float var6) {
        this.rightArmPitch = var1;
        this.rightArmYaw = var2;
        this.rightArmRoll = var3;
        this.leftArmPitch = var4;
        this.leftArmYaw = var5;
        this.leftArmRoll = var6;
        return this;
    }

    public EmotePose legs(float var1, float var2, float var3, float var4) {
        this.rightLegPitch = var1;
        this.rightLegRoll = var2;
        this.leftLegPitch = var3;
        this.leftLegRoll = var4;
        return this;
    }

    public void mirror() {
        float f = this.leftArmPitch;
        float f1 = this.leftArmYaw;
        float f2 = this.leftArmRoll;
        this.leftArmPitch = this.rightArmPitch;
        this.leftArmYaw = -this.rightArmYaw;
        this.leftArmRoll = -this.rightArmRoll;
        this.rightArmPitch = f;
        this.rightArmYaw = -f1;
        this.rightArmRoll = -f2;
        f = this.leftLegPitch;
        f1 = this.leftLegYaw;
        f2 = this.leftLegRoll;
        this.leftLegPitch = this.rightLegPitch;
        this.leftLegYaw = -this.rightLegYaw;
        this.leftLegRoll = -this.rightLegRoll;
        this.rightLegPitch = f;
        this.rightLegYaw = -f1;
        this.rightLegRoll = -f2;
        this.headYaw = -this.headYaw;
        this.headRoll = -this.headRoll;
        this.bodyYaw = -this.bodyYaw;
        this.bodyRoll = -this.bodyRoll;
        this.rootX = -this.rootX;
        this.rootYaw = -this.rootYaw;
    }

    public void applyTo(BipedEntityModel<?> var1, float var2) {
        if (!(var2 <= 0.001F)) {
            var1.head.pitch = MathHelper.lerp(var2, var1.head.pitch, this.headPitch);
            var1.head.yaw = MathHelper.lerp(var2, var1.head.yaw, this.headYaw);
            var1.head.roll = MathHelper.lerp(var2, var1.head.roll, this.headRoll);
            var1.body.pitch = MathHelper.lerp(var2, var1.body.pitch, this.bodyPitch);
            var1.body.yaw = MathHelper.lerp(var2, var1.body.yaw, this.bodyYaw);
            var1.body.roll = MathHelper.lerp(var2, var1.body.roll, this.bodyRoll);
            var1.leftArm.pitch = MathHelper.lerp(var2, var1.leftArm.pitch, this.leftArmPitch);
            var1.leftArm.yaw = MathHelper.lerp(var2, var1.leftArm.yaw, this.leftArmYaw);
            var1.leftArm.roll = MathHelper.lerp(var2, var1.leftArm.roll, this.leftArmRoll);
            var1.rightArm.pitch = MathHelper.lerp(var2, var1.rightArm.pitch, this.rightArmPitch);
            var1.rightArm.yaw = MathHelper.lerp(var2, var1.rightArm.yaw, this.rightArmYaw);
            var1.rightArm.roll = MathHelper.lerp(var2, var1.rightArm.roll, this.rightArmRoll);
            var1.leftLeg.pitch = MathHelper.lerp(var2, var1.leftLeg.pitch, this.leftLegPitch);
            var1.leftLeg.yaw = MathHelper.lerp(var2, var1.leftLeg.yaw, this.leftLegYaw);
            var1.leftLeg.roll = MathHelper.lerp(var2, var1.leftLeg.roll, this.leftLegRoll);
            var1.rightLeg.pitch = MathHelper.lerp(var2, var1.rightLeg.pitch, this.rightLegPitch);
            var1.rightLeg.yaw = MathHelper.lerp(var2, var1.rightLeg.yaw, this.rightLegYaw);
            var1.rightLeg.roll = MathHelper.lerp(var2, var1.rightLeg.roll, this.rightLegRoll);
            ModelPart modelpart = var1.getRootPart();
            modelpart.yaw = MathHelper.lerp(var2, modelpart.yaw, this.rootYaw);
            modelpart.pitch = MathHelper.lerp(var2, modelpart.pitch, this.rootPitch);
            modelpart.originX = modelpart.originX + this.rootX * var2;
            modelpart.originY = modelpart.originY - this.rootUp * var2;
            modelpart.originZ = modelpart.originZ + this.rootZ * var2;
        }
    }
}

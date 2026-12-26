package zelesta.topka.features.module.impl.combat.aura.neuro;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record NeuroFrame(
    int tick,
    int targetId,
    double playerX,
    double playerY,
    double playerZ,
    float eyeHeight,
    float yaw,
    float pitch,
    float velocityX,
    float velocityY,
    float velocityZ,
    float fallDistance,
    float cooldown,
    int hurt,
    int flags,
    double targetX,
    double targetY,
    double targetZ,
    float targetWidth,
    float targetHeight,
    int targetHurt,
    float targetYaw
) {
    public static final int ON_GROUND = 1;
    public static final int SPRINTING = 2;
    public static final int FORWARD = 4;
    public static final int BACK = 8;
    public static final int LEFT = 16;
    public static final int RIGHT = 32;
    public static final int JUMP = 64;
    public static final int SNEAK = 128;
    public static final int ATTACKED = 256;
    public static final int TARGET_ON_GROUND = 512;
    public static final int TARGET_BLOCKING = 1024;
    public static final int HOLDING_MACE = 2048;
    public static final int HOLDING_AXE = 4096;
    public static final int TARGET_SNEAKING = 8192;
    public static final int USING_ITEM = 16384;
    public static final int TARGET_GLIDING = 32768;
    public static final int TARGET_YAW_KNOWN = 65536;

    public void write(DataOutputStream var1) throws IOException {
        var1.writeInt(this.tick);
        var1.writeInt(this.targetId);
        var1.writeDouble(this.playerX);
        var1.writeDouble(this.playerY);
        var1.writeDouble(this.playerZ);
        var1.writeFloat(this.eyeHeight);
        var1.writeFloat(this.yaw);
        var1.writeFloat(this.pitch);
        var1.writeFloat(this.velocityX);
        var1.writeFloat(this.velocityY);
        var1.writeFloat(this.velocityZ);
        var1.writeFloat(this.fallDistance);
        var1.writeFloat(this.cooldown);
        var1.writeInt(this.hurt);
        var1.writeInt(this.flags);
        var1.writeDouble(this.targetX);
        var1.writeDouble(this.targetY);
        var1.writeDouble(this.targetZ);
        var1.writeFloat(this.targetWidth);
        var1.writeFloat(this.targetHeight);
        var1.writeInt(this.targetHurt);
        var1.writeFloat(this.targetYaw);
    }

    public static NeuroFrame read(DataInputStream var0, boolean var1) throws IOException {
        return new NeuroFrame(
            var0.readInt(),
            var0.readInt(),
            var0.readDouble(),
            var0.readDouble(),
            var0.readDouble(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readInt(),
            var0.readInt(),
            var0.readDouble(),
            var0.readDouble(),
            var0.readDouble(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readInt(),
            var1 ? var0.readFloat() : 0.0F
        );
    }

    public NeuroFrame mirrored() {
        int i = this.flags & -49 | (this.has(16) ? 32 : 0) | (this.has(32) ? 16 : 0);
        return new NeuroFrame(
            this.tick,
            this.targetId,
            -this.playerX,
            this.playerY,
            this.playerZ,
            this.eyeHeight,
            -this.yaw,
            this.pitch,
            -this.velocityX,
            this.velocityY,
            this.velocityZ,
            this.fallDistance,
            this.cooldown,
            this.hurt,
            i,
            -this.targetX,
            this.targetY,
            this.targetZ,
            this.targetWidth,
            this.targetHeight,
            this.targetHurt,
            -this.targetYaw
        );
    }

    public boolean has(int var1) {
        return (this.flags & var1) != 0;
    }

    public NeuroFrame withRotation(float var1, float var2) {
        return new NeuroFrame(
            this.tick,
            this.targetId,
            this.playerX,
            this.playerY,
            this.playerZ,
            this.eyeHeight,
            var1,
            var2,
            this.velocityX,
            this.velocityY,
            this.velocityZ,
            this.fallDistance,
            this.cooldown,
            this.hurt,
            this.flags,
            this.targetX,
            this.targetY,
            this.targetZ,
            this.targetWidth,
            this.targetHeight,
            this.targetHurt,
            this.targetYaw
        );
    }
}

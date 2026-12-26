package zelesta.topka.features.module.impl.combat.aura.neuro;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class NeuroCalibration implements IMinecraft {
    private NeuroCalibration() {
    }

    public static NeuroFrame frame(LivingEntity partner, boolean var1) {
        ClientPlayerEntity player = mc.player;
        PlayerInput playerInput = player.input.playerInput;
        Vec3d velocity = player.getVelocity();
        Vec3d eyePos = player.getEyePos();
        Box box = partner.getBoundingBox();
        ItemStack mainHandStack = player.getMainHandStack();
        byte b0;
        if (!player.isOnGround()) {
            b0 = 0;
        } else {
            b0 = 1;
        }

        byte b1;
        if (!player.isSprinting()) {
            b1 = 0;
        } else {
            b1 = 2;
        }

        byte b2;
        if (!playerInput.forward()) {
            b2 = 0;
        } else {
            b2 = 4;
        }

        byte b3;
        if (playerInput.backward()) {
            b3 = 8;
        } else {
            b3 = 0;
        }

        byte b4;
        if (playerInput.left()) {
            b4 = 16;
        } else {
            b4 = 0;
        }

        byte b5;
        if (!playerInput.right()) {
            b5 = 0;
        } else {
            b5 = 32;
        }

        byte b6;
        if (!playerInput.jump()) {
            b6 = 0;
        } else {
            b6 = 64;
        }

        short short1;
        if (!playerInput.sneak()) {
            short1 = 0;
        } else {
            short1 = 128;
        }

        short short2;
        if (!var1) {
            short2 = 0;
        } else {
            short2 = 256;
        }

        short short3;
        if (!partner.isOnGround()) {
            short3 = 0;
        } else {
            short3 = 512;
        }

        short short4;
        if (!partner.isBlocking()) {
            short4 = 0;
        } else {
            short4 = 1024;
        }

        short short5;
        if (!mainHandStack.isOf(Items.MACE)) {
            short5 = 0;
        } else {
            short5 = 2048;
        }

        short short6;
        if (mainHandStack.getItem() instanceof AxeItem) {
            short6 = 4096;
        } else {
            short6 = 0;
        }

        short short7;
        if (!partner.isSneaking()) {
            short7 = 0;
        } else {
            short7 = 8192;
        }

        short short8;
        if (!player.isUsingItem()) {
            short8 = 0;
        } else {
            short8 = 16384;
        }

        char c0;
        if (!partner.isGliding()) {
            c0 = 0;
        } else {
            c0 = '耀';
        }

        int age = player.age;
        int id = partner.getId();
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        double y2 = eyePos.y;
        double y3 = player.getY();
        float yaw = player.getYaw();
        float pitch = player.getPitch();
        double x2 = velocity.x;
        double y4 = velocity.y;
        double z2 = velocity.z;
        double fallDistance = player.fallDistance;
        float attackCooldownProgress = player.getAttackCooldownProgress(0.0F);
        int hurtTime = player.hurtTime;
        double minX = box.minX;
        double maxX = box.maxX;
        double minY = box.minY;
        double minZ = box.minZ;
        double maxZ = box.maxZ;
        double lengthX = box.getLengthX();
        double lengthY = box.getLengthY();
        int hurtTime2 = partner.hurtTime;
        float headYaw = partner.getHeadYaw();
        return new NeuroFrame(
            age,
            id,
            x,
            y,
            z,
            (float)(y2 - y3),
            yaw,
            pitch,
            (float)x2,
            (float)y4,
            (float)z2,
            (float)fallDistance,
            attackCooldownProgress,
            hurtTime,
            c0 | short1 | b0 | b1 | b2 | b3 | b4 | b5 | b6 | short2 | short3 | short4 | short5 | short6 | short7 | short8 | 65536,
            (maxX + minX) * 0.5,
            minY,
            (maxZ + minZ) * 0.5,
            (float)lengthX,
            (float)lengthY,
            hurtTime2,
            headYaw
        );
    }

    public static float sensitivity() {
        return ((Double)mc.options.getMouseSensitivity().getValue()).floatValue();
    }
}

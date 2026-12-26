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

    public static NeuroFrame frame(LivingEntity var0, boolean var1) {
        ClientPlayerEntity clientplayerentity = mc.player;
        PlayerInput playerinput = clientplayerentity.input.playerInput;
        Vec3d vec3d = clientplayerentity.getVelocity();
        Vec3d vec3d1 = clientplayerentity.getEyePos();
        Box box = var0.getBoundingBox();
        ItemStack itemstack = clientplayerentity.getMainHandStack();
        byte b0;
        if (!clientplayerentity.isOnGround()) {
            b0 = 0;
        } else {
            b0 = 1;
        }

        byte b1;
        if (!clientplayerentity.isSprinting()) {
            b1 = 0;
        } else {
            b1 = 2;
        }

        byte b2;
        if (!playerinput.forward()) {
            b2 = 0;
        } else {
            b2 = 4;
        }

        byte b3;
        if (playerinput.backward()) {
            b3 = 8;
        } else {
            b3 = 0;
        }

        byte b4;
        if (playerinput.left()) {
            b4 = 16;
        } else {
            b4 = 0;
        }

        byte b5;
        if (!playerinput.right()) {
            b5 = 0;
        } else {
            b5 = 32;
        }

        byte b6;
        if (!playerinput.jump()) {
            b6 = 0;
        } else {
            b6 = 64;
        }

        short short1;
        if (!playerinput.sneak()) {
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
        if (!var0.isOnGround()) {
            short3 = 0;
        } else {
            short3 = 512;
        }

        short short4;
        if (!var0.isBlocking()) {
            short4 = 0;
        } else {
            short4 = 1024;
        }

        short short5;
        if (!itemstack.isOf(Items.MACE)) {
            short5 = 0;
        } else {
            short5 = 2048;
        }

        short short6;
        if (itemstack.getItem() instanceof AxeItem) {
            short6 = 4096;
        } else {
            short6 = 0;
        }

        short short7;
        if (!var0.isSneaking()) {
            short7 = 0;
        } else {
            short7 = 8192;
        }

        short short8;
        if (!clientplayerentity.isUsingItem()) {
            short8 = 0;
        } else {
            short8 = 16384;
        }

        char c0;
        if (!var0.isGliding()) {
            c0 = 0;
        } else {
            c0 = '耀';
        }

        int i = clientplayerentity.age;
        int j = var0.getId();
        double d0 = clientplayerentity.getX();
        double d1 = clientplayerentity.getY();
        double d2 = clientplayerentity.getZ();
        double d3 = vec3d1.y;
        double d4 = clientplayerentity.getY();
        float f = clientplayerentity.getYaw();
        float f1 = clientplayerentity.getPitch();
        double d5 = vec3d.x;
        double d6 = vec3d.y;
        double d7 = vec3d.z;
        double d8 = clientplayerentity.fallDistance;
        float f2 = clientplayerentity.getAttackCooldownProgress(0.0F);
        int k = clientplayerentity.hurtTime;
        double d9 = box.minX;
        double d10 = box.maxX;
        double d11 = box.minY;
        double d12 = box.minZ;
        double d13 = box.maxZ;
        double d14 = box.getLengthX();
        double d15 = box.getLengthY();
        int l = var0.hurtTime;
        float f3 = var0.getHeadYaw();
        return new NeuroFrame(
            i,
            j,
            d0,
            d1,
            d2,
            (float)(d3 - d4),
            f,
            f1,
            (float)d5,
            (float)d6,
            (float)d7,
            (float)d8,
            f2,
            k,
            c0 | short1 | b0 | b1 | b2 | b3 | b4 | b5 | b6 | short2 | short3 | short4 | short5 | short6 | short7 | short8 | 65536,
            (d10 + d9) * 0.5,
            d11,
            (d13 + d12) * 0.5,
            (float)d14,
            (float)d15,
            l,
            f3
        );
    }

    public static float sensitivity() {
        return ((Double)mc.options.getMouseSensitivity().getValue()).floatValue();
    }
}

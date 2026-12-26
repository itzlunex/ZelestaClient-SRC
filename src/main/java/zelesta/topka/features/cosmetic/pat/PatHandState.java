package zelesta.topka.features.cosmetic.pat;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EntityAttachmentType;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.lwjgl.glfw.GLFW;
import zelesta.topka.features.cosmetic.CosmeticSounds;
import zelesta.topka.features.cosmetic.CosmeticsManager;

@Environment(EnvType.CLIENT)
public final class PatHandState {
    public static final long DURATION_MILLIS = 240L;
    public static final float PAT_WEIGHT = 0.425F;
    public static final float HAND_SCALE = 0.85F;
    public static final float HEIGHT_OFFSET = 0.11F;
    private static final double DOUBLE_VALUE = 3.5;
    private static final double DOUBLE_VALUE_2 = 0.5;
    private static final double DOUBLE_VALUE_3 = 0.25;
    private static final long LONG_VALUE = 200L;
    private static final float FLOAT_VALUE = 0.5F;
    private static long longValue;

    private PatHandState() {
    }

    public static void reset() {
        PatManager.INSTANCE.clear();
        longValue = 0L;
    }

    public static boolean isEnabled() {
        return CosmeticsManager.patPatEnabled();
    }

    public static void tick() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        ClientPlayerEntity clientplayerentity = minecraftclient.player;
        if (isEnabled() && minecraftclient.currentScreen == null && clientplayerentity != null && minecraftclient.world != null) {
            int i = CosmeticsManager.patPatKey();
            if (i != -1 && priv_nbu(minecraftclient, i)) {
                LivingEntity livingentity = priv_aabu(minecraftclient, clientplayerentity);
                long j = System.currentTimeMillis();
                if (livingentity != null && j - longValue >= 200L) {
                    longValue = j;
                    priv_ybu(clientplayerentity, livingentity);
                }
            }
        }
    }

    private static boolean priv_nbu(MinecraftClient var0, int var1) {
        return var1 >= 0 && var1 <= 7
            ? GLFW.glfwGetMouseButton(var0.getWindow().getHandle(), var1) == 1
            : InputUtil.isKeyPressed(var0.getWindow(), var1);
    }

    private static LivingEntity priv_aabu(MinecraftClient var0, ClientPlayerEntity var1) {
        if (!var1.isDead() && var1.getMainHandStack().isEmpty()) {
            double d0 = Math.max(Math.min(3.5, var1.getEntityInteractionRange()), 0.5);
            Vec3d vec3d = var1.getEyePos();
            Vec3d vec3d1 = var1.getRotationVec(1.0F);
            Vec3d vec3d2 = vec3d.add(vec3d1.multiply(d0));
            BlockHitResult blockhitresult = var0.world.raycast(new RaycastContext(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.NONE, var1));
            if (blockhitresult.getType() != Type.MISS) {
                vec3d2 = blockhitresult.getPos();
            }

            Box box = var1.getBoundingBox().stretch(vec3d1.multiply(d0)).expand(0.25);
            EntityHitResult entityhitresult = ProjectileUtil.raycast(var1, vec3d, vec3d2, box, var1xx -> priv_bbbu(var1, var1xx), vec3d.squaredDistanceTo(vec3d2));
            return entityhitresult != null && entityhitresult.getEntity() instanceof LivingEntity livingentity ? livingentity : null;
        } else {
            return null;
        }
    }

    private static void priv_ybu(ClientPlayerEntity var0, LivingEntity var1) {
        if (!var0.isSpectator()) {
            PatManager.INSTANCE.pat(var1);
            Vec3d vec3d = var1.getEntityPos();
            CosmeticSounds.play(
                "pat.pat",
                1.0F,
                ThreadLocalRandom.current().nextFloat(0.92F, 1.12F),
                vec3d.x,
                vec3d.y + (double)var1.getHeight(),
                vec3d.z
            );
            var0.swingHand(Hand.MAIN_HAND);
        }
    }

    private static boolean priv_bbbu(ClientPlayerEntity var0, Entity var1) {
        if (var1 != var0
            && var1 instanceof LivingEntity livingentity
            && livingentity.isAlive()
            && livingentity.canHit()
            && !livingentity.isInvisible()
            && !livingentity.isSpectator()) {
            return true;
        }

        return false;
    }

    public static boolean hidesNameTag(int var0) {
        return PatManager.INSTANCE.isPatted(var0);
    }

    public static float nameTagHeight(LivingEntity var0, float var1) {
        Vec3d vec3d = var0.getAttachments().getPointNullable(EntityAttachmentType.NAME_TAG, 0, var0.getYaw(var1));
        return vec3d != null ? (float)vec3d.y : var0.getHeight() + 0.5F;
    }
}

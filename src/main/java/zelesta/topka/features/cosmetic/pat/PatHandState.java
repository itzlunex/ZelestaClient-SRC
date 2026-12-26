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
    private static long lastTime;

    private PatHandState() {
    }

    public static void reset() {
        PatManager.INSTANCE.clear();
        lastTime = 0L;
    }

    public static boolean isEnabled() {
        return CosmeticsManager.patPatEnabled();
    }

    public static void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (isEnabled() && client.currentScreen == null && player != null && client.world != null) {
            int patPatKey = CosmeticsManager.patPatKey();
            if (patPatKey != -1 && isPatKeyPressed(client, patPatKey)) {
                LivingEntity patTarget = findPatTarget(client, player);
                long now = System.currentTimeMillis();
                if (patTarget != null && now - lastTime >= 200L) {
                    lastTime = now;
                    pat(player, patTarget);
                }
            }
        }
    }

    private static boolean isPatKeyPressed(MinecraftClient client, int patPatKey) {
        return patPatKey >= 0 && patPatKey <= 7
            ? GLFW.glfwGetMouseButton(client.getWindow().getHandle(), patPatKey) == 1
            : InputUtil.isKeyPressed(client.getWindow(), patPatKey);
    }

    private static LivingEntity findPatTarget(MinecraftClient client, ClientPlayerEntity player) {
        if (!player.isDead() && player.getMainHandStack().isEmpty()) {
            double entityInteractionRange = Math.max(Math.min(3.5, player.getEntityInteractionRange()), 0.5);
            Vec3d eyePos = player.getEyePos();
            Vec3d rotationVec = player.getRotationVec(1.0F);
            Vec3d pos = eyePos.add(rotationVec.multiply(entityInteractionRange));
            BlockHitResult hit = client.world.raycast(new RaycastContext(eyePos, pos, ShapeType.COLLIDER, FluidHandling.NONE, player));
            if (hit.getType() != Type.MISS) {
                pos = hit.getPos();
            }

            Box box = player.getBoundingBox().stretch(rotationVec.multiply(entityInteractionRange)).expand(0.25);
            EntityHitResult entityHit = ProjectileUtil.raycast(player, eyePos, pos, box, entity -> canPat(player, entity), eyePos.squaredDistanceTo(pos));
            return entityHit != null && entityHit.getEntity() instanceof LivingEntity living ? living : null;
        } else {
            return null;
        }
    }

    private static void pat(ClientPlayerEntity player, LivingEntity entity) {
        if (!player.isSpectator()) {
            PatManager.INSTANCE.pat(entity);
            Vec3d entityPos = entity.getEntityPos();
            CosmeticSounds.play(
                "pat.pat",
                1.0F,
                ThreadLocalRandom.current().nextFloat(0.92F, 1.12F),
                entityPos.x,
                entityPos.y + (double)entity.getHeight(),
                entityPos.z
            );
            player.swingHand(Hand.MAIN_HAND);
        }
    }

    private static boolean canPat(ClientPlayerEntity player, Entity entity) {
        if (entity != player
            && entity instanceof LivingEntity living
            && living.isAlive()
            && living.canHit()
            && !living.isInvisible()
            && !living.isSpectator()) {
            return true;
        }

        return false;
    }

    public static boolean hidesNameTag(int var0) {
        return PatManager.INSTANCE.isPatted(var0);
    }

    public static float nameTagHeight(LivingEntity entity, float tickDelta) {
        Vec3d pointNullable = entity.getAttachments().getPointNullable(EntityAttachmentType.NAME_TAG, 0, entity.getYaw(tickDelta));
        return pointNullable != null ? (float)pointNullable.y : entity.getHeight() + 0.5F;
    }
}

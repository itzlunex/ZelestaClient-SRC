package zelesta.topka.other.utils.aura;

import java.util.Optional;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.world.World;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class RayTraceUtil implements IMinecraft {
    private RayTraceUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Vec3d getVectorForRotation(float pitch, float yaw) {
        float f = -yaw * (float) (Math.PI / 180.0) - (float) Math.PI;
        float f1 = -pitch * (float) (Math.PI / 180.0);
        float cos = MathHelper.cos((double)f);
        float sin = MathHelper.sin((double)f);
        float f4 = -MathHelper.cos((double)f1);
        float sin2 = MathHelper.sin((double)f1);
        return new Vec3d((double)(sin * f4), (double)sin2, (double)(cos * f4));
    }

    public static Vec3d calculateViewVector(float var0, float var1) {
        float f = (float)((double)var1 * (Math.PI / 180.0));
        float f1 = (float)((double)(-var0) * (Math.PI / 180.0));
        float cos = MathHelper.cos((double)f1);
        float sin = MathHelper.sin((double)f1);
        float cos2 = MathHelper.cos((double)f);
        float sin2 = MathHelper.sin((double)f);
        return new Vec3d((double)(sin * cos2), (double)(-sin2), (double)(cos * cos2));
    }

    public static HitResult calculateRayTrace(double var0, float yaw, float pitch, Entity player, boolean var5) {
        float tickProgress = mc.getRenderTickCounter().getTickProgress(true);
        Vec3d cameraPosVec = mc.player.getCameraPosVec(tickProgress);
        Vec3d vectorForRotation = getVectorForRotation(pitch, yaw);
        Vec3d vec = cameraPosVec.add(vectorForRotation.multiply(var0));
        HitResult hitResult = traceBlock(cameraPosVec, vec, ShapeType.COLLIDER, FluidHandling.NONE);
        double squaredDistance = hitResult.getPos().squaredDistanceTo(cameraPosVec);
        Box box = player.getBoundingBox().stretch(vectorForRotation.multiply(var0)).expand(1.0);
        EntityHitResult entityHit = ProjectileUtil.raycast(
            player, cameraPosVec, vec, box, entity -> !entity.isSpectator() && entity.isAlive() && entity.canHit(), var0 * var0
        );
        return (HitResult)(entityHit != null && (var5 || entityHit.getPos().squaredDistanceTo(cameraPosVec) < squaredDistance) ? entityHit : hitResult);
    }

    public static EntityHitResult traceEntities(Entity entity, Vec3d vec, Vec3d vec2, Box box2, Predicate<Entity> predicate, double length) {
        World entityWorld = entity.getEntityWorld();
        double length2 = length;
        Entity otherEntity = null;
        Vec3d vec3 = null;

        for (Entity otherEntity2 : entityWorld.getOtherEntities(entity, box2, predicate)) {
            Box box = otherEntity2.getBoundingBox().expand((double)otherEntity2.getTargetingMargin());
            Optional<Vec3d> optional = box.raycast(vec, vec2);
            if (box.contains(vec) || optional.isPresent()) {
                double length3 = optional.<Double>map(vec::squaredDistanceTo).orElse(0.0);
                length3 = Math.sqrt(length3);
                if ((length3 < length2 || length2 == 0.0) && otherEntity2.getRootVehicle() != entity.getRootVehicle()) {
                    otherEntity = otherEntity2;
                    vec3 = optional.orElse(vec);
                    length2 = length3;
                }
            }
        }

        return otherEntity == null ? null : new EntityHitResult(otherEntity, vec3);
    }

    public static boolean rayTraceEntity(float yaw, float pitch, double var2, Entity target) {
        float tickProgress = mc.getRenderTickCounter().getTickProgress(true);
        Vec3d cameraPosVec = mc.player.getCameraPosVec(tickProgress);
        Vec3d vectorForRotation = getVectorForRotation(pitch, yaw);
        Vec3d vec = cameraPosVec.add(vectorForRotation.multiply(var2));
        if (mc.player != null && mc.player.isGliding() && (double)target.distanceTo(target) > var2 * 3.0) {
            return true;
        } else {
            Box box = target.getBoundingBox();
            return box.contains(cameraPosVec) || box.raycast(cameraPosVec, vec).isPresent();
        }
    }

    public static HitResult traceBlock(Vec3d cameraPosVec, Vec3d vec, ShapeType collider, FluidHandling none) {
        return mc.world.raycast(new RaycastContext(cameraPosVec, vec, collider, none, mc.player));
    }
}

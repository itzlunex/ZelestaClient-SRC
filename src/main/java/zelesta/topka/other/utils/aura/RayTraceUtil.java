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

    public static Vec3d getVectorForRotation(float var0, float var1) {
        float f = -var1 * (float) (Math.PI / 180.0) - (float) Math.PI;
        float f1 = -var0 * (float) (Math.PI / 180.0);
        float f2 = MathHelper.cos((double)f);
        float f3 = MathHelper.sin((double)f);
        float f4 = -MathHelper.cos((double)f1);
        float f5 = MathHelper.sin((double)f1);
        return new Vec3d((double)(f3 * f4), (double)f5, (double)(f2 * f4));
    }

    public static Vec3d calculateViewVector(float var0, float var1) {
        float f = (float)((double)var1 * (Math.PI / 180.0));
        float f1 = (float)((double)(-var0) * (Math.PI / 180.0));
        float f2 = MathHelper.cos((double)f1);
        float f3 = MathHelper.sin((double)f1);
        float f4 = MathHelper.cos((double)f);
        float f5 = MathHelper.sin((double)f);
        return new Vec3d((double)(f3 * f4), (double)(-f5), (double)(f2 * f4));
    }

    public static HitResult calculateRayTrace(double var0, float var2, float var3, Entity var4, boolean var5) {
        float f = mc.getRenderTickCounter().getTickProgress(true);
        Vec3d vec3d = mc.player.getCameraPosVec(f);
        Vec3d vec3d1 = getVectorForRotation(var3, var2);
        Vec3d vec3d2 = vec3d.add(vec3d1.multiply(var0));
        HitResult hitresult = traceBlock(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.NONE);
        double d0 = hitresult.getPos().squaredDistanceTo(vec3d);
        Box box = var4.getBoundingBox().stretch(vec3d1.multiply(var0)).expand(1.0);
        EntityHitResult entityhitresult = ProjectileUtil.raycast(
            var4, vec3d, vec3d2, box, var0x -> !var0x.isSpectator() && var0x.isAlive() && var0x.canHit(), var0 * var0
        );
        return (HitResult)(entityhitresult != null && (var5 || entityhitresult.getPos().squaredDistanceTo(vec3d) < d0) ? entityhitresult : hitresult);
    }

    public static EntityHitResult traceEntities(Entity var0, Vec3d var1, Vec3d var2, Box var3, Predicate<Entity> var4, double var5) {
        World world = var0.getEntityWorld();
        double d0 = var5;
        Entity entity = null;
        Vec3d vec3d = null;

        for (Entity entity1 : world.getOtherEntities(var0, var3, var4)) {
            Box box = entity1.getBoundingBox().expand((double)entity1.getTargetingMargin());
            Optional<Vec3d> optional = box.raycast(var1, var2);
            if (box.contains(var1) || optional.isPresent()) {
                double d1 = optional.<Double>map(var1::squaredDistanceTo).orElse(0.0);
                d1 = Math.sqrt(d1);
                if ((d1 < d0 || d0 == 0.0) && entity1.getRootVehicle() != var0.getRootVehicle()) {
                    entity = entity1;
                    vec3d = optional.orElse(var1);
                    d0 = d1;
                }
            }
        }

        return entity == null ? null : new EntityHitResult(entity, vec3d);
    }

    public static boolean rayTraceEntity(float var0, float var1, double var2, Entity var4) {
        float f = mc.getRenderTickCounter().getTickProgress(true);
        Vec3d vec3d = mc.player.getCameraPosVec(f);
        Vec3d vec3d1 = getVectorForRotation(var1, var0);
        Vec3d vec3d2 = vec3d.add(vec3d1.multiply(var2));
        if (mc.player != null && mc.player.isGliding() && (double)var4.distanceTo(var4) > var2 * 3.0) {
            return true;
        } else {
            Box box = var4.getBoundingBox();
            return box.contains(vec3d) || box.raycast(vec3d, vec3d2).isPresent();
        }
    }

    public static HitResult traceBlock(Vec3d var0, Vec3d var1, ShapeType var2, FluidHandling var3) {
        return mc.world.raycast(new RaycastContext(var0, var1, var2, var3, mc.player));
    }
}

package zelesta.topka.other.utils.aura;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.math.RotationMathUtil;

@Environment(EnvType.CLIENT)
public final class AuraRaycast implements IMinecraft {
    private static final double DOUBLE_VALUE = 1.0E-7;
    private static final int INT_VALUE = 5;
    private static final int INT_VALUE_2 = 7;

    private AuraRaycast() {
    }

    public static boolean isReachable(Vec3d eyePos, Vec3d eyePos2, double range, boolean throughWalls) {
        return eyePos.distanceTo(eyePos2) <= range && (throughWalls || RotationMathUtil.visibleFrom(eyePos, eyePos2));
    }

    public static boolean rotationIntersectsTarget(LivingEntity target, float yaw, float pitch, double range, double var5, double var7, boolean throughWalls) {
        return rotationIntersectsTarget(mc.player.getEyePos(), target, yaw, pitch, range, var5, var7, throughWalls);
    }

    public static boolean rotationIntersectsTarget(
        Vec3d eyePos, LivingEntity target, float yaw, float pitch, double range, double var6, double var8, boolean throughWalls
    ) {
        double d0 = range + var8;
        Vec3d vec = eyePos.add(Vec3d.fromPolar(pitch, yaw).multiply(d0));
        Box box = target.getBoundingBox().expand((double)target.getTargetingMargin());
        if (box.squaredMagnitude(eyePos) <= 1.0E-7) {
            return var6 - var8 <= 1.0E-7;
        } else {
            Optional optional = box.raycast(eyePos, vec);
            if (optional.isEmpty()) {
                return false;
            } else {
                Vec3d vec2 = (Vec3d)optional.get();
                double distance = vec2.distanceTo(eyePos);
                return !(distance > d0 + 1.0E-7) && !(distance < var6 - var8 - 1.0E-7) ? throughWalls || isBlockPathClear(eyePos, vec2) : false;
            }
        }
    }

    private static boolean isPointReachable(Vec3d eyePos, Vec3d vec, double var2, boolean throughWalls) {
        return vec.squaredDistanceTo(eyePos) <= var2 + 1.0E-7 && (throughWalls || isBlockPathClear(eyePos, vec));
    }

    private static float yawTo(Vec3d eyePos, double minX, double minZ) {
        return MathHelper.wrapDegrees((float)Math.toDegrees(Math.atan2(minZ - eyePos.z, minX - eyePos.x)) - 90.0F);
    }

    private static float normalizeDegrees(float var0) {
        float f = var0 % 360.0F;
        return f < 0.0F ? f + 360.0F : f;
    }

    private static double[] slabRange(double z, double z2, double minZ, double maxZ) {
        if (!(Math.abs(z2) < 1.0E-7)) {
            double d0 = (minZ - z) / z2;
            double d1 = (maxZ - z) / z2;
            return new double[]{Math.min(d0, d1), Math.max(d0, d1)};
        } else {
            return z >= minZ && z <= maxZ ? new double[]{0.0, Double.MAX_VALUE} : null;
        }
    }

    private static double angleDistance(Vec3d eyePos, Vec3d eyePos2, float yaw, float pitch) {
        Vec3d vec = eyePos2.subtract(eyePos);
        double length = Math.hypot(vec.x, vec.z);
        if (length < 1.0E-5) {
            return Double.MAX_VALUE;
        } else {
            float f = (float)Math.toDegrees(Math.atan2(vec.z, vec.x)) - 90.0F;
            float clamped = MathHelper.clamp((float)(-Math.toDegrees(Math.atan2(vec.y, length))), -90.0F, 90.0F);
            return Math.hypot((double)MathHelper.wrapDegrees(f - yaw), (double)(clamped - pitch));
        }
    }

    private static List<Vec3d> samplePoints(Box box, Vec3d eyePos, double var2) {
        double d0 = (box.minX + box.maxX) * 0.5;
        double d1 = (box.minY + box.maxY) * 0.5;
        double d2 = (box.minZ + box.maxZ) * 0.5;
        ArrayList list = new ArrayList(7);
        list.add(box.getCenter());
        list.add(new Vec3d(d0, MathHelper.clamp(var2, box.minY, box.maxY), d2));
        list.add(new Vec3d(eyePos.x, box.minY + (box.maxY - box.minY) * 0.75, eyePos.z));
        list.add(new Vec3d(box.minX, d1, box.minZ));
        list.add(new Vec3d(box.maxX, d1, box.maxZ));
        list.add(new Vec3d(box.minX, d1, box.maxZ));
        list.add(new Vec3d(box.maxX, d1, box.minZ));
        return list;
    }

    private static float closestYaw(Vec3d eyePos, Box box1, float yaw) {
        if (eyePos.x >= box1.minX
            && eyePos.x <= box1.maxX
            && eyePos.z >= box1.minZ
            && eyePos.z <= box1.maxZ) {
            return yaw;
        } else {
            float[] afloat = new float[]{
                yawTo(eyePos, box1.minX, box1.minZ),
                yawTo(eyePos, box1.minX, box1.maxZ),
                yawTo(eyePos, box1.maxX, box1.minZ),
                yawTo(eyePos, box1.maxX, box1.maxZ)
            };
            Arrays.sort(afloat);
            int i = 0;
            float f = afloat[0] + 360.0F - afloat[3];

            for (int j = 1; j < afloat.length; j++) {
                float f1 = afloat[j] - afloat[j - 1];
                if (f1 > f) {
                    f = f1;
                    i = j;
                }
            }

            float f4 = afloat[i];
            float f5 = afloat[(i + afloat.length - 1) % afloat.length];
            float f2 = normalizeDegrees(f5 - f4);
            float f3 = normalizeDegrees(yaw - f4);
            if (f3 <= f2) {
                return yaw;
            } else {
                return f3 - f2 <= 360.0F - f3 ? f5 : f4;
            }
        }
    }

    private static float closestPitch(Vec3d eyePos, Box box1, float var2, float pitch) {
        Vec3d vec = Vec3d.fromPolar(0.0F, var2);
        double[] adouble = slabRange(eyePos.x, vec.x, box1.minX, box1.maxX);
        double[] adouble1 = slabRange(eyePos.z, vec.z, box1.minZ, box1.maxZ);
        if (adouble != null && adouble1 != null) {
            double d0 = Math.max(0.0, Math.max(adouble[0], adouble1[0]));
            double d1 = Math.min(adouble[1], adouble1[1]);
            if (d1 < d0) {
                return pitch;
            } else {
                float maxValue = Float.MAX_VALUE;
                float f1 = -Float.MAX_VALUE;

                for (double d2 : new double[]{Math.max(d0, 1.0E-7), Math.max(d1, 1.0E-7)}) {
                    for (double d3 : new double[]{box1.minY - eyePos.y, box1.maxY - eyePos.y}) {
                        float f2 = (float)(-Math.toDegrees(Math.atan2(d3, d2)));
                        maxValue = Math.min(maxValue, f2);
                        f1 = Math.max(f1, f2);
                    }
                }

                return MathHelper.clamp(pitch, maxValue, f1);
            }
        } else {
            return pitch;
        }
    }

    private static Vec3d closestPoint(Box box1, Vec3d eyePos, double range, boolean throughWalls) {
        ArrayList<Vec3d> list = new ArrayList<>(175);
        Vec3d zero = Vec3d.ZERO;

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 7; j++) {
                for (int k = 0; k < 5; k++) {
                    Vec3d eyePos2 = new Vec3d(
                        MathHelper.lerp((double)i / 4.0, box1.minX, box1.maxX),
                        MathHelper.lerp((double)j / 6.0, box1.minY, box1.maxY),
                        MathHelper.lerp((double)k / 4.0, box1.minZ, box1.maxZ)
                    );
                    if (isReachable(eyePos, eyePos2, range, throughWalls)) {
                        list.add(eyePos2);
                        zero = zero.add(eyePos2);
                    }
                }
            }
        }

        if (list.isEmpty()) {
            return null;
        } else {
            Vec3d vec = zero.multiply(1.0 / (double)list.size());
            return list.stream().min(Comparator.comparingDouble(vec::squaredDistanceTo)).orElse(null);
        }
    }

    public static boolean isBlockPathClear(Vec3d eyePos, Vec3d vec) {
        BlockHitResult hit = mc.world.raycast(new RaycastContext(eyePos, vec, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
        return hit.getType() == Type.MISS || hit.getPos().squaredDistanceTo(eyePos) + 1.0E-7 >= vec.squaredDistanceTo(eyePos);
    }

    public static Rotation nearestHitRotation(LivingEntity target, Vec3d eyePos, float yaw, float pitch, double range, boolean throughWalls, double var7) {
        Box box = target.getBoundingBox();
        Box box1 = box.expand(
            -Math.min(var7, box.getLengthX() * 0.25), -Math.min(var7, box.getLengthY() * 0.25), -Math.min(var7, box.getLengthZ() * 0.25)
        );
        if (box1.contains(eyePos)) {
            return new Rotation(yaw, pitch);
        } else {
            float f = closestYaw(eyePos, box1, yaw);
            float pitch2 = closestPitch(eyePos, box1, f, pitch);
            Optional optional = box1.raycast(eyePos, eyePos.add(Vec3d.fromPolar(pitch2, f).multiply(range + 1.0)));
            if (optional.isPresent() && isReachable(eyePos, (Vec3d)optional.get(), range, throughWalls)) {
                return new Rotation(yaw + MathHelper.wrapDegrees(f - yaw), pitch2);
            } else {
                Vec3d vec = closestPoint(box1, eyePos, range, throughWalls);
                if (vec == null) {
                    return null;
                } else {
                    Rotation rotation = Rotation.between(eyePos, vec);
                    return new Rotation(yaw + MathHelper.wrapDegrees(rotation.yaw - yaw), rotation.pitch);
                }
            }
        }
    }

    public static Vec3d findAimPoint(LivingEntity target, Vec3d entityPos, double aimDistance, boolean throughWalls, Vec3d zero) {
        Vec3d eyePos = mc.player.getEyePos();
        Box box = target.getBoundingBox().offset(entityPos.subtract(target.getEntityPos())).expand((double)target.getTargetingMargin());
        double d0 = aimDistance * aimDistance;
        if (box.squaredMagnitude(eyePos) <= 1.0E-7) {
            Vec3d center = box.getCenter();
            return center.squaredDistanceTo(eyePos) <= 1.0E-7
                ? eyePos.add(Vec3d.fromPolar(mc.player.getPitch(), mc.player.getYaw()).multiply(0.01))
                : center;
        } else {
            double d1 = entityPos.y + (double)target.getStandingEyeHeight();
            double clamped = MathHelper.clamp(d1 - 0.15, box.minY + 0.1, box.maxY - 0.1);
            Vec3d vec = new Vec3d(
                MathHelper.clamp((box.minX + box.maxX) * 0.5 + zero.x * 0.25, box.minX, box.maxX),
                MathHelper.clamp(clamped + zero.y * 0.25, box.minY, box.maxY),
                MathHelper.clamp((box.minZ + box.maxZ) * 0.5 + zero.z * 0.25, box.minZ, box.maxZ)
            );
            if (isPointReachable(eyePos, vec, d0, throughWalls)) {
                return vec;
            } else {
                List<Vec3d> list = samplePoints(box, eyePos, d1);
                list.sort(Comparator.comparingDouble(vec::squaredDistanceTo));

                for (Vec3d vec2 : list) {
                    if (isPointReachable(eyePos, vec2, d0, throughWalls)) {
                        return vec2;
                    }
                }

                return closestPoint(box, eyePos, aimDistance, throughWalls);
            }
        }
    }

    public static Vec3d bestColumnPoint(Box boundingBox, double range, boolean throughWalls, float yaw, float pitch) {
        Vec3d eyePos = mc.player.getEyePos();
        double d0 = boundingBox.getLengthY() / 10.0;
        if (d0 <= 1.0E-6) {
            return null;
        } else {
            Vec3d center = boundingBox.getCenter();
            Vec3d eyePos2 = null;
            double maxValue = Double.MAX_VALUE;

            for (double minY = boundingBox.minY; minY <= boundingBox.maxY; minY += d0) {
                Vec3d eyePos3 = new Vec3d(center.x, minY, center.z);
                if (isReachable(eyePos, eyePos3, range, throughWalls)) {
                    double maxValue2 = angleDistance(eyePos, eyePos3, yaw, pitch);
                    if (maxValue2 < maxValue) {
                        maxValue = maxValue2;
                        eyePos2 = eyePos3;
                    }
                }
            }

            return eyePos2;
        }
    }

    public static Vec3d findAimPointOr(LivingEntity target, double aimDistance, boolean throughWalls, Vec3d eyePos) {
        Vec3d aimPoint = findAimPoint(target, target.getEntityPos(), aimDistance, throughWalls, Vec3d.ZERO);
        return aimPoint != null ? aimPoint : eyePos;
    }

    public static boolean hits(LivingEntity target, float yaw, float pitch, double range, boolean throughWalls) {
        return rotationIntersectsTarget(target, yaw, pitch, range, 0.0, 0.0, throughWalls);
    }

    public static boolean hits(Vec3d eyePos, LivingEntity target, float yaw, float pitch, double range, boolean throughWalls) {
        return rotationIntersectsTarget(eyePos, target, yaw, pitch, range, 0.0, 0.0, throughWalls);
    }
}

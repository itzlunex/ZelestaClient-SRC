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

    public static boolean isReachable(Vec3d var0, Vec3d var1, double var2, boolean var4) {
        return var0.distanceTo(var1) <= var2 && (var4 || RotationMathUtil.visibleFrom(var0, var1));
    }

    public static boolean rotationIntersectsTarget(LivingEntity var0, float var1, float var2, double var3, double var5, double var7, boolean var9) {
        return rotationIntersectsTarget(mc.player.getEyePos(), var0, var1, var2, var3, var5, var7, var9);
    }

    public static boolean rotationIntersectsTarget(
        Vec3d var0, LivingEntity var1, float var2, float var3, double var4, double var6, double var8, boolean var10
    ) {
        double d0 = var4 + var8;
        Vec3d vec3d = var0.add(Vec3d.fromPolar(var3, var2).multiply(d0));
        Box box = var1.getBoundingBox().expand((double)var1.getTargetingMargin());
        if (box.squaredMagnitude(var0) <= 1.0E-7) {
            return var6 - var8 <= 1.0E-7;
        } else {
            Optional optional = box.raycast(var0, vec3d);
            if (optional.isEmpty()) {
                return false;
            } else {
                Vec3d vec3d1 = (Vec3d)optional.get();
                double d1 = vec3d1.distanceTo(var0);
                return !(d1 > d0 + 1.0E-7) && !(d1 < var6 - var8 - 1.0E-7) ? var10 || isBlockPathClear(var0, vec3d1) : false;
            }
        }
    }

    private static boolean priv_lqy(Vec3d var0, Vec3d var1, double var2, boolean var4) {
        return var1.squaredDistanceTo(var0) <= var2 + 1.0E-7 && (var4 || isBlockPathClear(var0, var1));
    }

    private static float priv_fqy(Vec3d var0, double var1, double var3) {
        return MathHelper.wrapDegrees((float)Math.toDegrees(Math.atan2(var3 - var0.z, var1 - var0.x)) - 90.0F);
    }

    private static float priv_pqy(float var0) {
        float f = var0 % 360.0F;
        return f < 0.0F ? f + 360.0F : f;
    }

    private static double[] priv_gqy(double var0, double var2, double var4, double var6) {
        if (!(Math.abs(var2) < 1.0E-7)) {
            double d0 = (var4 - var0) / var2;
            double d1 = (var6 - var0) / var2;
            return new double[]{Math.min(d0, d1), Math.max(d0, d1)};
        } else {
            return var0 >= var4 && var0 <= var6 ? new double[]{0.0, Double.MAX_VALUE} : null;
        }
    }

    private static double priv_wqy(Vec3d var0, Vec3d var1, float var2, float var3) {
        Vec3d vec3d = var1.subtract(var0);
        double d0 = Math.hypot(vec3d.x, vec3d.z);
        if (d0 < 1.0E-5) {
            return Double.MAX_VALUE;
        } else {
            float f = (float)Math.toDegrees(Math.atan2(vec3d.z, vec3d.x)) - 90.0F;
            float f1 = MathHelper.clamp((float)(-Math.toDegrees(Math.atan2(vec3d.y, d0))), -90.0F, 90.0F);
            return Math.hypot((double)MathHelper.wrapDegrees(f - var2), (double)(f1 - var3));
        }
    }

    private static List<Vec3d> priv_mqy(Box var0, Vec3d var1, double var2) {
        double d0 = (var0.minX + var0.maxX) * 0.5;
        double d1 = (var0.minY + var0.maxY) * 0.5;
        double d2 = (var0.minZ + var0.maxZ) * 0.5;
        ArrayList arraylist = new ArrayList(7);
        arraylist.add(var0.getCenter());
        arraylist.add(new Vec3d(d0, MathHelper.clamp(var2, var0.minY, var0.maxY), d2));
        arraylist.add(new Vec3d(var1.x, var0.minY + (var0.maxY - var0.minY) * 0.75, var1.z));
        arraylist.add(new Vec3d(var0.minX, d1, var0.minZ));
        arraylist.add(new Vec3d(var0.maxX, d1, var0.maxZ));
        arraylist.add(new Vec3d(var0.minX, d1, var0.maxZ));
        arraylist.add(new Vec3d(var0.maxX, d1, var0.minZ));
        return arraylist;
    }

    private static float priv_vqy(Vec3d var0, Box var1, float var2) {
        if (var0.x >= var1.minX
            && var0.x <= var1.maxX
            && var0.z >= var1.minZ
            && var0.z <= var1.maxZ) {
            return var2;
        } else {
            float[] afloat = new float[]{
                priv_fqy(var0, var1.minX, var1.minZ),
                priv_fqy(var0, var1.minX, var1.maxZ),
                priv_fqy(var0, var1.maxX, var1.minZ),
                priv_fqy(var0, var1.maxX, var1.maxZ)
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
            float f2 = priv_pqy(f5 - f4);
            float f3 = priv_pqy(var2 - f4);
            if (f3 <= f2) {
                return var2;
            } else {
                return f3 - f2 <= 360.0F - f3 ? f5 : f4;
            }
        }
    }

    private static float priv_oqy(Vec3d var0, Box var1, float var2, float var3) {
        Vec3d vec3d = Vec3d.fromPolar(0.0F, var2);
        double[] adouble = priv_gqy(var0.x, vec3d.x, var1.minX, var1.maxX);
        double[] adouble1 = priv_gqy(var0.z, vec3d.z, var1.minZ, var1.maxZ);
        if (adouble != null && adouble1 != null) {
            double d0 = Math.max(0.0, Math.max(adouble[0], adouble1[0]));
            double d1 = Math.min(adouble[1], adouble1[1]);
            if (d1 < d0) {
                return var3;
            } else {
                float f = Float.MAX_VALUE;
                float f1 = -Float.MAX_VALUE;

                for (double d2 : new double[]{Math.max(d0, 1.0E-7), Math.max(d1, 1.0E-7)}) {
                    for (double d3 : new double[]{var1.minY - var0.y, var1.maxY - var0.y}) {
                        float f2 = (float)(-Math.toDegrees(Math.atan2(d3, d2)));
                        f = Math.min(f, f2);
                        f1 = Math.max(f1, f2);
                    }
                }

                return MathHelper.clamp(var3, f, f1);
            }
        } else {
            return var3;
        }
    }

    private static Vec3d priv_uqy(Box var0, Vec3d var1, double var2, boolean var4) {
        ArrayList<Vec3d> arraylist = new ArrayList<>(175);
        Vec3d vec3d = Vec3d.ZERO;

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 7; j++) {
                for (int k = 0; k < 5; k++) {
                    Vec3d vec3d1 = new Vec3d(
                        MathHelper.lerp((double)i / 4.0, var0.minX, var0.maxX),
                        MathHelper.lerp((double)j / 6.0, var0.minY, var0.maxY),
                        MathHelper.lerp((double)k / 4.0, var0.minZ, var0.maxZ)
                    );
                    if (isReachable(var1, vec3d1, var2, var4)) {
                        arraylist.add(vec3d1);
                        vec3d = vec3d.add(vec3d1);
                    }
                }
            }
        }

        if (arraylist.isEmpty()) {
            return null;
        } else {
            Vec3d vec3d2 = vec3d.multiply(1.0 / (double)arraylist.size());
            return arraylist.stream().min(Comparator.comparingDouble(vec3d2::squaredDistanceTo)).orElse(null);
        }
    }

    public static boolean isBlockPathClear(Vec3d var0, Vec3d var1) {
        BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(var0, var1, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
        return blockhitresult.getType() == Type.MISS || blockhitresult.getPos().squaredDistanceTo(var0) + 1.0E-7 >= var1.squaredDistanceTo(var0);
    }

    public static Rotation nearestHitRotation(LivingEntity var0, Vec3d var1, float var2, float var3, double var4, boolean var6, double var7) {
        Box box = var0.getBoundingBox();
        Box box1 = box.expand(
            -Math.min(var7, box.getLengthX() * 0.25), -Math.min(var7, box.getLengthY() * 0.25), -Math.min(var7, box.getLengthZ() * 0.25)
        );
        if (box1.contains(var1)) {
            return new Rotation(var2, var3);
        } else {
            float f = priv_vqy(var1, box1, var2);
            float f1 = priv_oqy(var1, box1, f, var3);
            Optional optional = box1.raycast(var1, var1.add(Vec3d.fromPolar(f1, f).multiply(var4 + 1.0)));
            if (optional.isPresent() && isReachable(var1, (Vec3d)optional.get(), var4, var6)) {
                return new Rotation(var2 + MathHelper.wrapDegrees(f - var2), f1);
            } else {
                Vec3d vec3d = priv_uqy(box1, var1, var4, var6);
                if (vec3d == null) {
                    return null;
                } else {
                    Rotation rotation = Rotation.between(var1, vec3d);
                    return new Rotation(var2 + MathHelper.wrapDegrees(rotation.yaw - var2), rotation.pitch);
                }
            }
        }
    }

    public static Vec3d findAimPoint(LivingEntity var0, Vec3d var1, double var2, boolean var4, Vec3d var5) {
        Vec3d vec3d = mc.player.getEyePos();
        Box box = var0.getBoundingBox().offset(var1.subtract(var0.getEntityPos())).expand((double)var0.getTargetingMargin());
        double d0 = var2 * var2;
        if (box.squaredMagnitude(vec3d) <= 1.0E-7) {
            Vec3d vec3d3 = box.getCenter();
            return vec3d3.squaredDistanceTo(vec3d) <= 1.0E-7
                ? vec3d.add(Vec3d.fromPolar(mc.player.getPitch(), mc.player.getYaw()).multiply(0.01))
                : vec3d3;
        } else {
            double d1 = var1.y + (double)var0.getStandingEyeHeight();
            double d2 = MathHelper.clamp(d1 - 0.15, box.minY + 0.1, box.maxY - 0.1);
            Vec3d vec3d1 = new Vec3d(
                MathHelper.clamp((box.minX + box.maxX) * 0.5 + var5.x * 0.25, box.minX, box.maxX),
                MathHelper.clamp(d2 + var5.y * 0.25, box.minY, box.maxY),
                MathHelper.clamp((box.minZ + box.maxZ) * 0.5 + var5.z * 0.25, box.minZ, box.maxZ)
            );
            if (priv_lqy(vec3d, vec3d1, d0, var4)) {
                return vec3d1;
            } else {
                List<Vec3d> list = priv_mqy(box, vec3d, d1);
                list.sort(Comparator.comparingDouble(vec3d1::squaredDistanceTo));

                for (Vec3d vec3d2 : list) {
                    if (priv_lqy(vec3d, vec3d2, d0, var4)) {
                        return vec3d2;
                    }
                }

                return priv_uqy(box, vec3d, var2, var4);
            }
        }
    }

    public static Vec3d bestColumnPoint(Box var0, double var1, boolean var3, float var4, float var5) {
        Vec3d vec3d = mc.player.getEyePos();
        double d0 = var0.getLengthY() / 10.0;
        if (d0 <= 1.0E-6) {
            return null;
        } else {
            Vec3d vec3d1 = var0.getCenter();
            Vec3d vec3d2 = null;
            double d1 = Double.MAX_VALUE;

            for (double d2 = var0.minY; d2 <= var0.maxY; d2 += d0) {
                Vec3d vec3d3 = new Vec3d(vec3d1.x, d2, vec3d1.z);
                if (isReachable(vec3d, vec3d3, var1, var3)) {
                    double d3 = priv_wqy(vec3d, vec3d3, var4, var5);
                    if (d3 < d1) {
                        d1 = d3;
                        vec3d2 = vec3d3;
                    }
                }
            }

            return vec3d2;
        }
    }

    public static Vec3d findAimPointOr(LivingEntity var0, double var1, boolean var3, Vec3d var4) {
        Vec3d vec3d = findAimPoint(var0, var0.getEntityPos(), var1, var3, Vec3d.ZERO);
        return vec3d != null ? vec3d : var4;
    }

    public static boolean hits(LivingEntity var0, float var1, float var2, double var3, boolean var5) {
        return rotationIntersectsTarget(var0, var1, var2, var3, 0.0, 0.0, var5);
    }

    public static boolean hits(Vec3d var0, LivingEntity var1, float var2, float var3, double var4, boolean var6) {
        return rotationIntersectsTarget(var0, var1, var2, var3, var4, 0.0, 0.0, var6);
    }
}

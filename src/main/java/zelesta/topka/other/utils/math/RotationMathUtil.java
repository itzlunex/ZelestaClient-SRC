package zelesta.topka.other.utils.math;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Window;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.InputUtil;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Vector2f;
import org.joml.Vector4f;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.aura.RayTraceUtil;
import zelesta.topka.other.utils.player.LandingPredictor;

@Environment(EnvType.CLIENT)
public final class RotationMathUtil implements IMinecraft {
    private RotationMathUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static boolean nullCheck() {
        return mc.player == null || mc.world == null;
    }

    public static Rotation getOffset(Rotation var0, float var1) {
        float f = 3.0F;
        float f1 = 1.0F - (float)Math.cos((double)var1 * Math.PI);
        float f2 = Math.signum(var0.getYaw());
        float f3 = Math.signum(var0.getPitch());
        float f4 = 0.0F;
        float f5 = 0.0F;
        boolean flag = Math.abs(var0.getYaw()) < 1.5F && Math.abs(var0.getYaw()) > 10.0F;
        if (flag) {
            f4 = f3 * f * (1.0F - var1);
            f5 = 0.0F;
        } else if (f3 > 0.0F && f2 >= 0.0F) {
            f4 = -f * (1.0F - var1);
            f5 = -f * f1;
        } else if (f3 > 0.0F && f2 < 0.0F) {
            f4 = f * (1.0F - var1);
            f5 = -f * f1;
        } else if (f3 < 0.0F && f2 >= 0.0F) {
            f4 = -f * (1.0F - var1);
            f5 = f * f1;
        } else if (f3 < 0.0F && f2 < 0.0F) {
            f4 = f * (1.0F - var1);
            f5 = f * f1;
        }

        return new Rotation(f4, f5);
    }

    public static double direction(float var0, float var1, float var2) {
        if (var1 < 0.0F) {
            var0 += 180.0F;
        }

        float f = 1.0F;
        if (var1 < 0.0F) {
            f = -0.5F;
        }

        if (var1 > 0.0F) {
            f = 0.5F;
        }

        if (var2 > 0.0F) {
            var0 -= 90.0F * f;
        }

        if (var2 < 0.0F) {
            var0 += 90.0F * f;
        }

        return Math.toRadians((double)var0);
    }

    public static double calculateFOVFromCamera(LivingEntity var0) {
        Vector4f vector4f = calculateRotationFromCamera(var0);
        float f = vector4f.z;
        float f1 = vector4f.w;
        return Math.sqrt((double)(f * f + f1 * f1));
    }

    public static float calculateCorrectYawOffset(float var0) {
        double d0 = mc.player.getX() - mc.player.lastX;
        double d1 = mc.player.getZ() - mc.player.lastZ;
        float f = (float)(d0 * d0 + d1 * d1);
        float f1 = mc.player.lastBodyYaw;
        float f2 = f1;
        if (f > 0.0025000002F) {
            f2 = (float)MathHelper.atan2(d1, d0) * 180.0F / (float) Math.PI - 90.0F;
        }

        if (mc.player != null && mc.player.handSwingProgress > 0.0F) {
            f2 = var0;
        }

        float f3 = MathHelper.wrapDegrees(var0 - (f1 + MathHelper.wrapDegrees(f2 - f1) * 0.3F));
        f3 = MathHelper.clamp(f3, -15.0F, 15.0F);
        f1 = var0 - f3;
        if (f3 * f3 > 2500.0F) {
            f1 += f3 * 0.2F;
        }

        return f1;
    }

    public static float[] getMovementFromKeys() {
        float f = 0.0F;
        float f1 = 0.0F;
        Window window = mc.getWindow();
        if (InputUtil.isKeyPressed(window, mc.options.forwardKey.getDefaultKey().getCode())) {
            f++;
        }

        if (InputUtil.isKeyPressed(window, mc.options.backKey.getDefaultKey().getCode())) {
            f--;
        }

        if (InputUtil.isKeyPressed(window, mc.options.leftKey.getDefaultKey().getCode())) {
            f1++;
        }

        if (InputUtil.isKeyPressed(window, mc.options.rightKey.getDefaultKey().getCode())) {
            f1--;
        }

        return new float[]{f, f1};
    }

    public static Vec3d getClosestTargetPoint(Entity var0) {
        float f = mc.getRenderTickCounter().getTickProgress(false);
        return getClosestTargetPoint(mc.player.getCameraPosVec(f), var0, Math.min(var0.getWidth(), var0.getHeight()) / 4.0F);
    }

    public static Vec3d getClosestTargetPoint(Vec3d var0, Entity var1, float var2) {
        if (var1 == null) {
            return Vec3d.ZERO;
        } else {
            Box box = var1.getBoundingBox().expand((double)(-var2));
            Vec3d vec3d = box.getCenter();
            Vec3d vec3d1 = null;
            double d0 = Double.MAX_VALUE;

            for (double d1 = 0.0; d1 <= (box.maxX - box.minX) / 2.0; d1 += 0.1) {
                for (double d2 = 0.0; d2 <= (box.maxY - box.minY) / 2.0; d2 += 0.1) {
                    for (double d3 = 0.0; d3 <= (box.maxZ - box.minZ) / 2.0; d3 += 0.1) {
                        for (int i : new int[]{-1, 1}) {
                            for (int j : new int[]{-1, 1}) {
                                for (int k : new int[]{-1, 1}) {
                                    double d4 = vec3d.x + (double)i * d1;
                                    double d5 = vec3d.y + (double)j * d2;
                                    double d6 = vec3d.z + (double)k * d3;
                                    Vec3d vec3d2 = new Vec3d(d4, d5, d6);
                                    Vector2f vector2f = calculate(vec3d2);
                                    HitResult d7 = RayTraceUtil.calculateRayTrace(6.0, vector2f.x, vector2f.y, mc.player, false);
                                    if (d7 instanceof EntityHitResult) {
                                        EntityHitResult entityhitresult = (EntityHitResult)d7;
                                        if (entityhitresult.getEntity().equals(var1)) {
                                            double d7x = var0.distanceTo(vec3d2);
                                            if (d7x < d0) {
                                                d0 = d7x;
                                                vec3d1 = vec3d2;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (vec3d1 != null) {
                return vec3d1;
            } else {
                double d8 = MathHelper2.clamp(var0.x, box.minX, box.maxX);
                double d9 = MathHelper2.clamp(var0.y, box.minY, box.maxY);
                double d10 = MathHelper2.clamp(var0.z, box.minZ, box.maxZ);
                return new Vec3d(d8, d9, d10);
            }
        }
    }

    public static float interpolate(double var0, double var2, double var4) {
        return (float)(var0 + (var2 - var0) * var4);
    }

    public static Vector4f calculateRotationFromCamera(LivingEntity var0) {
        float f = mc.getRenderTickCounter().getTickProgress(false);
        Vec3d vec3d = mc.player.getCameraPosVec(f);
        Vec3d vec3d1 = getClosestTargetPoint(var0).subtract(vec3d);
        float f1 = MathHelper.wrapDegrees((float)(Math.toDegrees(Math.atan2(vec3d1.z, vec3d1.x)) - 90.0));
        float f2 = (float)(
            -Math.toDegrees(Math.atan2(vec3d1.y, Math.sqrt(vec3d1.x * vec3d1.x + vec3d1.z * vec3d1.z)))
        );
        float f3 = MathHelper.wrapDegrees(f1 - mc.player.getYaw());
        float f4 = f2 - mc.player.getPitch();
        return new Vector4f(f1, f2, f3, f4);
    }

    private static List<BlockPos> priv_yqy(BlockPos var0) {
        ArrayList arraylist = new ArrayList();

        for (int i = var0.getX() - 2; i <= var0.getX() + 2; i++) {
            for (int j = var0.getY() - 1; j <= var0.getY() + 4; j++) {
                for (int k = var0.getZ() - 2; k <= var0.getZ() + 2; k++) {
                    arraylist.add(new BlockPos(i, j, k));
                }
            }
        }

        return arraylist;
    }

    private static boolean priv_nqy(Box var0, BlockPos var1) {
        if (!mc.world.getBlockState(var1).isOf(Blocks.COBWEB)) {
            return false;
        } else {
            Box box = new Box(var1);
            return var0.intersects(box);
        }
    }

    public static boolean visibleFrom(Vec3d var0, Vec3d var1) {
        BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(var0, var1, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
        return blockhitresult.getType() == Type.MISS;
    }

    public static Vec3d findAimPoint(LivingEntity var0, double var1, boolean var3) {
        if (mc.player != null && var0 != null) {
            Vec3d vec3d = mc.player.getEyePos();
            Box box = var0.getBoundingBox();
            boolean flag = LandingPredictor.isHoldingMace();
            Vec3d vec3d1 = flag ? vec3d.add(mc.player.getVelocity()) : vec3d;
            Vec3d vec3d2 = var0.getEyePos();
            double d0 = vec3d1.distanceTo(vec3d2);
            double d1 = flag && d0 > 3.0 ? vec3d2.y : vec3d1.y;
            double d2 = flag ? Math.min(d0, 3.0) : d0;
            double d3 = MathHelper.lerp(
                MathHelper.clamp(d2 / 3.0, 0.0, 1.0), box.minY, MathHelper.clamp(d1, box.minY, box.maxY)
            );
            Vec3d vec3d3 = new Vec3d((box.minX + box.maxX) * 0.5, d3, (box.minZ + box.maxZ) * 0.5);
            ArrayList<Vec3d> arraylist = new ArrayList<>();
            arraylist.add(vec3d3);
            double[] adouble = new double[]{0.0, 0.125, 0.25, 0.375, 0.5, 0.625, 0.75, 0.875, 1.0};

            for (double d4 : adouble) {
                for (double d5 : adouble) {
                    for (double d6 : adouble) {
                        boolean flag1 = d4 == 0.0 || d4 == 1.0 || d5 == 0.0 || d5 == 1.0 || d6 == 0.0 || d6 == 1.0;
                        if (flag1) {
                            arraylist.add(
                                new Vec3d(
                                    MathHelper.lerp(d4, box.minX, box.maxX),
                                    MathHelper.lerp(d5, box.minY, box.maxY),
                                    MathHelper.lerp(d6, box.minZ, box.maxZ)
                                )
                            );
                        }
                    }
                }
            }

            for (double d7 : new double[]{0.0, 0.2}) {
                ArrayList<Vec3d> arraylist1 = new ArrayList<>();

                for (Vec3d vec3d6 : arraylist) {
                    if ((flag || !(vec3d1.distanceTo(vec3d6) > var1 + d7)) && visibleFrom(vec3d1, vec3d6)) {
                        arraylist1.add(vec3d6);
                    }
                }

                if (!arraylist1.isEmpty()) {
                    Vec3d vec3d5 = Vec3d.ZERO;

                    for (Vec3d vec3d8 : arraylist1) {
                        vec3d5 = vec3d5.add(vec3d8);
                    }

                    vec3d5 = vec3d5.multiply(1.0 / (double)arraylist1.size());
                    Vec3d vec3d7 = arraylist1.get(0);
                    double d9 = Double.MAX_VALUE;

                    for (Vec3d vec3d10 : arraylist1) {
                        double d11 = vec3d10.distanceTo(vec3d5);
                        if (d11 < d9) {
                            d9 = d11;
                            vec3d7 = vec3d10;
                        }
                    }

                    return vec3d7.subtract(vec3d1);
                }

                if (var3) {
                    Vec3d vec3d4 = null;
                    double d8 = Double.MAX_VALUE;

                    for (Vec3d vec3d9 : arraylist) {
                        if (flag || !(vec3d1.distanceTo(vec3d9) > var1 + d7)) {
                            double d10 = vec3d1.distanceTo(vec3d9);
                            if (d10 < d8) {
                                d8 = d10;
                                vec3d4 = vec3d9;
                            }
                        }
                    }

                    if (vec3d4 != null) {
                        return vec3d4.subtract(vec3d1);
                    }
                }
            }

            return Vec3d.ZERO;
        } else {
            return Vec3d.ZERO;
        }
    }

    public static boolean collideWith(LivingEntity var0, float var1) {
        Box box = mc.player.getBoundingBox();
        Box box1 = var0.getBoundingBox().expand((double)var1, 0.0, (double)var1);
        return box.maxX > box1.minX
            && box.maxY > box1.minY
            && box.maxZ > box1.minZ
            && box.minX < box1.maxX
            && box.minY < box1.maxY
            && box.minZ < box1.maxZ;
    }

    public static Vec3d getClosestVec(Vec3d var0, Entity var1) {
        return getClosestVec(var0, var1.getBoundingBox());
    }

    public static Vec3d getClosestVec(Entity var0) {
        Vec3d vec3d = mc.player.getEyePos();
        return getClosestVec(vec3d, var0).subtract(vec3d);
    }

    public static Vec3d getClosestVec(Vec3d var0, Box var1) {
        return new Vec3d(
            MathHelper2.clamp(var0.x, var1.minX, var1.maxX),
            MathHelper2.clamp(var0.y, var1.minY, var1.maxY),
            MathHelper2.clamp(var0.z, var1.minZ, var1.maxZ)
        );
    }

    public static boolean canCritEnvironment() {
        return mc.player != null && mc.world != null
            ? !mc.player.hasStatusEffect(StatusEffects.LEVITATION)
                && !mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
                && !mc.player.isTouchingWater()
                && !mc.player.isInLava()
                && !mc.player.getAbilities().flying
                && !mc.player.isGliding()
                && !mc.player.isClimbing()
                && !mc.player.hasVehicle()
                && !mc.world.getStatesInBoxIfLoaded(mc.player.getBoundingBox()).anyMatch(var0 -> var0.isOf(Blocks.COBWEB))
            : false;
    }

    public static float smoothRotation(float var0, float var1, float var2) {
        float f = MathHelper.clamp(var2, 0.0F, 1.0F);
        float f1 = MathHelper.wrapDegrees(var1 - var0);
        if (Math.abs(f1) < 0.5F) {
            return var1;
        } else {
            float f2 = MathHelper.wrapDegrees(var0 + f1 * f);
            float f3 = GcdUtil.applyGCD(f2, var0);
            float f4 = MathHelper.wrapDegrees(var1 - f3);
            return Math.abs(f4) < 0.5F ? var1 : f3;
        }
    }

    public static boolean isPlayerInWeb() {
        Box box = mc.player.getBoundingBox();
        BlockPos blockpos = mc.player.getBlockPos();
        return priv_yqy(blockpos).stream().anyMatch(var1x -> priv_nqy(box, var1x));
    }

    public static Vec3d getNearestPoint(LivingEntity var0) {
        Vec3d vec3d = mc.player.getEyePos();
        return new Vec3d(
            MathHelper.clamp(vec3d.x, var0.getBoundingBox().minX, var0.getBoundingBox().maxX),
            MathHelper.clamp(vec3d.y, var0.getBoundingBox().minY, var0.getBoundingBox().maxY),
            MathHelper.clamp(vec3d.z, var0.getBoundingBox().minZ, var0.getBoundingBox().maxZ)
        );
    }

    public static Vec2f getVecTAKSA1(Vec3d var0) {
        double d0 = var0.getX();
        double d1 = var0.getY();
        double d2 = var0.getZ();
        double d3 = d0 - mc.player.getX();
        double d4 = d1 - (mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose()));
        double d5 = d2 - mc.player.getZ();
        double d6 = Math.sqrt(d3 * d3 + d5 * d5);
        float f = (float)Math.toDegrees(Math.atan2(d5, d3)) - 90.0F;
        float f1 = (float)(-Math.toDegrees(Math.atan2(d4, d6)));
        return new Vec2f(f, f1);
    }

    public static float wrapAngleTo180(float var0) {
        var0 %= 360.0F;
        if (var0 >= 180.0F) {
            var0 -= 360.0F;
        }

        if (var0 < -180.0F) {
            var0 += 360.0F;
        }

        return var0;
    }

    public static double getStrictDistance(Entity var0) {
        return getClosestVec(var0).length();
    }

    public static double getStrictDistance(Box var0) {
        Vec3d vec3d = mc.player.getEyePos();
        return getClosestVec(vec3d, var0).subtract(vec3d).length();
    }

    public static boolean validDistance(Entity var0, float var1, boolean var2) {
        return getStrictDistance(var0) < (double)var1;
    }

    public static Rotation cameraAngle() {
        return new Rotation(mc.player.getYaw(), mc.player.getPitch());
    }

    public static float getAngleDiff(float var0, float var1) {
        float f = var0 - var1;

        while (f <= -180.0F) {
            f += 360.0F;
        }

        while (f > 180.0F) {
            f -= 360.0F;
        }

        return Math.abs(f);
    }

    public static double[] calculateDirection(float var0, float var1, double var2) {
        float f = mc.player.getYaw();
        if (var0 != 0.0F) {
            if (var1 > 0.0F) {
                f += var0 > 0.0F ? -45.0F : 45.0F;
            } else if (var1 < 0.0F) {
                f += var0 > 0.0F ? 45.0F : -45.0F;
            }

            var1 = 0.0F;
            var0 = var0 > 0.0F ? 1.0F : -1.0F;
        }

        double d0 = Math.sin(Math.toRadians((double)(f + 90.0F)));
        double d1 = Math.cos(Math.toRadians((double)(f + 90.0F)));
        double d2 = (double)var0 * var2 * d1 + (double)var1 * var2 * d0;
        double d3 = (double)var0 * var2 * d0 - (double)var1 * var2 * d1;
        return new double[]{d2, d3};
    }

    public static double[] calculateDirection(double var0) {
        float[] afloat = getMovementFromKeys();
        return calculateDirection(afloat[0], afloat[1], var0);
    }

    public static BlockHitResult raycast(Vec3d var0, Vec3d var1, ShapeType var2, Entity var3) {
        return mc.world.raycast(new RaycastContext(var0, var1, var2, FluidHandling.NONE, var3));
    }

    public static Vec3d getVector(LivingEntity var0) {
        double d0 = (double)(var0.getWidth() / 2.0F);
        double d1 = MathHelper.clamp(var0.getEyeY() - var0.getY(), 0.0, (double)var0.getHeight());
        double d2 = MathHelper.clamp(mc.player.getX() - var0.getX(), -d0, d0);
        double d3 = MathHelper.clamp(mc.player.getZ() - var0.getZ(), -d0, d0);
        return new Vec3d(
            var0.getX() - mc.player.getX() + d2,
            var0.getY() - mc.player.getEyeY() + d1,
            var0.getZ() - mc.player.getZ() + d3
        );
    }

    public static Vector2f calculate(Vec3d var0) {
        return calculate(mc.player.getEntityPos().add(0.0, mc.player.getEyeY(), 0.0), var0);
    }

    public static Vector2f calculate(Vec3d var0, Vec3d var1) {
        double d0 = 180.0 / Math.PI;
        Vec3d vec3d = var1.subtract(var0);
        double d1 = Math.hypot(vec3d.x, vec3d.z);
        float f = (float)(MathHelper.atan2(vec3d.z, vec3d.x) * (180.0 / Math.PI)) - 90.0F;
        float f1 = (float)(-(MathHelper.atan2(vec3d.y, d1) * (180.0 / Math.PI)));
        return new Vector2f(f, f1);
    }

    public static Vec3d getVector4(LivingEntity var0) {
        double d0 = (double)(var0.getWidth() / 2.0F);
        double d1 = MathHelper.clamp(var0.getY() - 6.0, 0.0, (double)var0.getHeight());
        double d2 = MathHelper.clamp(mc.player.getX() - var0.getX(), -d0, d0);
        double d3 = MathHelper.clamp(mc.player.getZ() - var0.getZ(), -d0, d0);
        return new Vec3d(
            var0.getX() - mc.player.getX() + d2,
            var0.getY() - mc.player.getY() - 0.8F,
            var0.getZ() - mc.player.getZ() + d3
        );
    }

    public static Vec3d getVector3(LivingEntity var0) {
        double d0 = MathHelper.clamp(var0.getY() - var0.getY(), 0.0, (double)var0.getHeight());
        double d1 = MathHelper.clamp(mc.player.getX() - var0.getX(), 0.0, 0.0);
        double d2 = MathHelper.clamp(mc.player.getZ() - var0.getZ(), 0.0, 0.0);
        return new Vec3d(
            var0.getX() - mc.player.getX() + d1,
            var0.getY() - mc.player.getY() - 0.8F,
            var0.getZ() - mc.player.getZ() + d2
        );
    }

    public static Vec3d getVector2(LivingEntity var0) {
        double d0 = MathHelper.clamp(var0.getEyeY() - var0.getY(), 0.0, (double)var0.getHeight());
        double d1 = MathHelper.clamp(mc.player.getX() - var0.getX(), 0.0, 0.0);
        double d2 = MathHelper.clamp(mc.player.getZ() - var0.getZ(), 0.0, 0.0);
        return new Vec3d(
            var0.getX() - mc.player.getX() + d1,
            var0.getY() - mc.player.getEyeY() + d0,
            var0.getZ() - mc.player.getZ() + d2
        );
    }

    public static boolean canCrit() {
        return mc.player != null && canCritEnvironment() && mc.player.fallDistance > 0.0 && !mc.player.isOnGround();
    }
}

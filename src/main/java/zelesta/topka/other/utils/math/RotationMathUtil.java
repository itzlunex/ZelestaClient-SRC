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

    public static Rotation getOffset(Rotation rotation, float var1) {
        float f = 3.0F;
        float inverseCos = 1.0F - (float)Math.cos((double)var1 * Math.PI);
        float yaw = Math.signum(rotation.getYaw());
        float pitch = Math.signum(rotation.getPitch());
        float yaw2 = 0.0F;
        float pitch2 = 0.0F;
        boolean flag = Math.abs(rotation.getYaw()) < 1.5F && Math.abs(rotation.getYaw()) > 10.0F;
        if (flag) {
            yaw2 = pitch * f * (1.0F - var1);
            pitch2 = 0.0F;
        } else if (pitch > 0.0F && yaw >= 0.0F) {
            yaw2 = -f * (1.0F - var1);
            pitch2 = -f * inverseCos;
        } else if (pitch > 0.0F && yaw < 0.0F) {
            yaw2 = f * (1.0F - var1);
            pitch2 = -f * inverseCos;
        } else if (pitch < 0.0F && yaw >= 0.0F) {
            yaw2 = -f * (1.0F - var1);
            pitch2 = f * inverseCos;
        } else if (pitch < 0.0F && yaw < 0.0F) {
            yaw2 = f * (1.0F - var1);
            pitch2 = f * inverseCos;
        }

        return new Rotation(yaw2, pitch2);
    }

    public static double direction(float yaw, float forward, float strafe) {
        if (forward < 0.0F) {
            yaw += 180.0F;
        }

        float f = 1.0F;
        if (forward < 0.0F) {
            f = -0.5F;
        }

        if (forward > 0.0F) {
            f = 0.5F;
        }

        if (strafe > 0.0F) {
            yaw -= 90.0F * f;
        }

        if (strafe < 0.0F) {
            yaw += 90.0F * f;
        }

        return Math.toRadians((double)yaw);
    }

    public static double calculateFOVFromCamera(LivingEntity living) {
        Vector4f rotationFromCamera = calculateRotationFromCamera(living);
        float z = rotationFromCamera.z;
        float w = rotationFromCamera.w;
        return Math.sqrt((double)(z * z + w * w));
    }

    public static float calculateCorrectYawOffset(float lastBodyYaw) {
        double d0 = mc.player.getX() - mc.player.lastX;
        double d1 = mc.player.getZ() - mc.player.lastZ;
        float f = (float)(d0 * d0 + d1 * d1);
        float lastBodyYaw2 = mc.player.lastBodyYaw;
        float lastBodyYaw3 = lastBodyYaw2;
        if (f > 0.0025000002F) {
            lastBodyYaw3 = (float)MathHelper.atan2(d1, d0) * 180.0F / (float) Math.PI - 90.0F;
        }

        if (mc.player != null && mc.player.handSwingProgress > 0.0F) {
            lastBodyYaw3 = lastBodyYaw;
        }

        float clamped = MathHelper.wrapDegrees(lastBodyYaw - (lastBodyYaw2 + MathHelper.wrapDegrees(lastBodyYaw3 - lastBodyYaw2) * 0.3F));
        clamped = MathHelper.clamp(clamped, -15.0F, 15.0F);
        lastBodyYaw2 = lastBodyYaw - clamped;
        if (clamped * clamped > 2500.0F) {
            lastBodyYaw2 += clamped * 0.2F;
        }

        return lastBodyYaw2;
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

    public static Vec3d getClosestTargetPoint(Entity entity) {
        float tickProgress = mc.getRenderTickCounter().getTickProgress(false);
        return getClosestTargetPoint(mc.player.getCameraPosVec(tickProgress), entity, Math.min(entity.getWidth(), entity.getHeight()) / 4.0F);
    }

    public static Vec3d getClosestTargetPoint(Vec3d cameraPosVec, Entity entity, float var2) {
        if (entity == null) {
            return Vec3d.ZERO;
        } else {
            Box box = entity.getBoundingBox().expand((double)(-var2));
            Vec3d center = box.getCenter();
            Vec3d vec = null;
            double maxValue = Double.MAX_VALUE;

            for (double d1 = 0.0; d1 <= (box.maxX - box.minX) / 2.0; d1 += 0.1) {
                for (double d2 = 0.0; d2 <= (box.maxY - box.minY) / 2.0; d2 += 0.1) {
                    for (double d3 = 0.0; d3 <= (box.maxZ - box.minZ) / 2.0; d3 += 0.1) {
                        for (int i : new int[]{-1, 1}) {
                            for (int j : new int[]{-1, 1}) {
                                for (int k : new int[]{-1, 1}) {
                                    double d4 = center.x + (double)i * d1;
                                    double d5 = center.y + (double)j * d2;
                                    double d6 = center.z + (double)k * d3;
                                    Vec3d vec2 = new Vec3d(d4, d5, d6);
                                    Vector2f vector2f = calculate(vec2);
                                    HitResult rayTrace = RayTraceUtil.calculateRayTrace(6.0, vector2f.x, vector2f.y, mc.player, false);
                                    if (rayTrace instanceof EntityHitResult) {
                                        EntityHitResult rayTrace2 = (EntityHitResult)rayTrace;
                                        if (rayTrace2.getEntity().equals(entity)) {
                                            double distance = cameraPosVec.distanceTo(vec2);
                                            if (distance < maxValue) {
                                                maxValue = distance;
                                                vec = vec2;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (vec != null) {
                return vec;
            } else {
                double x = MathHelper2.clamp(cameraPosVec.x, box.minX, box.maxX);
                double y = MathHelper2.clamp(cameraPosVec.y, box.minY, box.maxY);
                double z = MathHelper2.clamp(cameraPosVec.z, box.minZ, box.maxZ);
                return new Vec3d(x, y, z);
            }
        }
    }

    public static float interpolate(double var0, double var2, double var4) {
        return (float)(var0 + (var2 - var0) * var4);
    }

    public static Vector4f calculateRotationFromCamera(LivingEntity living) {
        float tickProgress = mc.getRenderTickCounter().getTickProgress(false);
        Vec3d cameraPosVec = mc.player.getCameraPosVec(tickProgress);
        Vec3d vec = getClosestTargetPoint(living).subtract(cameraPosVec);
        float f1 = MathHelper.wrapDegrees((float)(Math.toDegrees(Math.atan2(vec.z, vec.x)) - 90.0));
        float f2 = (float)(
            -Math.toDegrees(Math.atan2(vec.y, Math.sqrt(vec.x * vec.x + vec.z * vec.z)))
        );
        float f3 = MathHelper.wrapDegrees(f1 - mc.player.getYaw());
        float f4 = f2 - mc.player.getPitch();
        return new Vector4f(f1, f2, f3, f4);
    }

    private static List<BlockPos> nearbyBlocks(BlockPos blockPos) {
        ArrayList list = new ArrayList();

        for (int i = blockPos.getX() - 2; i <= blockPos.getX() + 2; i++) {
            for (int j = blockPos.getY() - 1; j <= blockPos.getY() + 4; j++) {
                for (int k = blockPos.getZ() - 2; k <= blockPos.getZ() + 2; k++) {
                    list.add(new BlockPos(i, j, k));
                }
            }
        }

        return list;
    }

    private static boolean isCobwebTouching(Box box2, BlockPos pos) {
        if (!mc.world.getBlockState(pos).isOf(Blocks.COBWEB)) {
            return false;
        } else {
            Box box = new Box(pos);
            return box2.intersects(box);
        }
    }

    public static boolean visibleFrom(Vec3d eyePos, Vec3d eyePos2) {
        BlockHitResult hit = mc.world.raycast(new RaycastContext(eyePos, eyePos2, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
        return hit.getType() == Type.MISS;
    }

    public static Vec3d findAimPoint(LivingEntity target, double range, boolean var3) {
        if (mc.player != null && target != null) {
            Vec3d eyePos = mc.player.getEyePos();
            Box box = target.getBoundingBox();
            boolean isHoldingMace = LandingPredictor.isHoldingMace();
            Vec3d eyePos2 = isHoldingMace ? eyePos.add(mc.player.getVelocity()) : eyePos;
            Vec3d eyePos3 = target.getEyePos();
            double distance = eyePos2.distanceTo(eyePos3);
            double y = isHoldingMace && distance > 3.0 ? eyePos3.y : eyePos2.y;
            double distance2 = isHoldingMace ? Math.min(distance, 3.0) : distance;
            double y2 = MathHelper.lerp(
                MathHelper.clamp(distance2 / 3.0, 0.0, 1.0), box.minY, MathHelper.clamp(y, box.minY, box.maxY)
            );
            Vec3d vec = new Vec3d((box.minX + box.maxX) * 0.5, y2, (box.minZ + box.maxZ) * 0.5);
            ArrayList<Vec3d> list = new ArrayList<>();
            list.add(vec);
            double[] adouble = new double[]{0.0, 0.125, 0.25, 0.375, 0.5, 0.625, 0.75, 0.875, 1.0};

            for (double d4 : adouble) {
                for (double d5 : adouble) {
                    for (double d6 : adouble) {
                        boolean flag1 = d4 == 0.0 || d4 == 1.0 || d5 == 0.0 || d5 == 1.0 || d6 == 0.0 || d6 == 1.0;
                        if (flag1) {
                            list.add(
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
                ArrayList<Vec3d> list2 = new ArrayList<>();

                for (Vec3d eyePos4 : list) {
                    if ((isHoldingMace || !(eyePos2.distanceTo(eyePos4) > range + d7)) && visibleFrom(eyePos2, eyePos4)) {
                        list2.add(eyePos4);
                    }
                }

                if (!list2.isEmpty()) {
                    Vec3d zero = Vec3d.ZERO;

                    for (Vec3d vec2 : list2) {
                        zero = zero.add(vec2);
                    }

                    zero = zero.multiply(1.0 / (double)list2.size());
                    Vec3d vec2 = list2.get(0);
                    double maxValue = Double.MAX_VALUE;

                    for (Vec3d vec3 : list2) {
                        double distance3 = vec3.distanceTo(zero);
                        if (distance3 < maxValue) {
                            maxValue = distance3;
                            vec2 = vec3;
                        }
                    }

                    return vec2.subtract(eyePos2);
                }

                if (var3) {
                    Vec3d vec2 = null;
                    double maxValue = Double.MAX_VALUE;

                    for (Vec3d vec3 : list) {
                        if (isHoldingMace || !(eyePos2.distanceTo(vec3) > range + d7)) {
                            double distance3 = eyePos2.distanceTo(vec3);
                            if (distance3 < maxValue) {
                                maxValue = distance3;
                                vec2 = vec3;
                            }
                        }
                    }

                    if (vec2 != null) {
                        return vec2.subtract(eyePos2);
                    }
                }
            }

            return Vec3d.ZERO;
        } else {
            return Vec3d.ZERO;
        }
    }

    public static boolean collideWith(LivingEntity living, float var1) {
        Box box = mc.player.getBoundingBox();
        Box box1 = living.getBoundingBox().expand((double)var1, 0.0, (double)var1);
        return box.maxX > box1.minX
            && box.maxY > box1.minY
            && box.maxZ > box1.minZ
            && box.minX < box1.maxX
            && box.minY < box1.maxY
            && box.minZ < box1.maxZ;
    }

    public static Vec3d getClosestVec(Vec3d serverEye, Entity target) {
        return getClosestVec(serverEye, target.getBoundingBox());
    }

    public static Vec3d getClosestVec(Entity target) {
        Vec3d eyePos = mc.player.getEyePos();
        return getClosestVec(eyePos, target).subtract(eyePos);
    }

    public static Vec3d getClosestVec(Vec3d eyePos, Box boundingBox) {
        return new Vec3d(
            MathHelper2.clamp(eyePos.x, boundingBox.minX, boundingBox.maxX),
            MathHelper2.clamp(eyePos.y, boundingBox.minY, boundingBox.maxY),
            MathHelper2.clamp(eyePos.z, boundingBox.minZ, boundingBox.maxZ)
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
                && !mc.world.getStatesInBoxIfLoaded(mc.player.getBoundingBox()).anyMatch(state -> state.isOf(Blocks.COBWEB))
            : false;
    }

    public static float smoothRotation(float yaw, float var1, float var2) {
        float clamped = MathHelper.clamp(var2, 0.0F, 1.0F);
        float f1 = MathHelper.wrapDegrees(var1 - yaw);
        if (Math.abs(f1) < 0.5F) {
            return var1;
        } else {
            float f2 = MathHelper.wrapDegrees(yaw + f1 * clamped);
            float f3 = GcdUtil.applyGCD(f2, yaw);
            float f4 = MathHelper.wrapDegrees(var1 - f3);
            return Math.abs(f4) < 0.5F ? var1 : f3;
        }
    }

    public static boolean isPlayerInWeb() {
        Box box = mc.player.getBoundingBox();
        BlockPos blockPos = mc.player.getBlockPos();
        return nearbyBlocks(blockPos).stream().anyMatch(pos -> isCobwebTouching(box, pos));
    }

    public static Vec3d getNearestPoint(LivingEntity living) {
        Vec3d eyePos = mc.player.getEyePos();
        return new Vec3d(
            MathHelper.clamp(eyePos.x, living.getBoundingBox().minX, living.getBoundingBox().maxX),
            MathHelper.clamp(eyePos.y, living.getBoundingBox().minY, living.getBoundingBox().maxY),
            MathHelper.clamp(eyePos.z, living.getBoundingBox().minZ, living.getBoundingBox().maxZ)
        );
    }

    public static Vec2f getVecTAKSA1(Vec3d aimPoint) {
        double x = aimPoint.getX();
        double y = aimPoint.getY();
        double z = aimPoint.getZ();
        double deltaX = x - mc.player.getX();
        double d4 = y - (mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose()));
        double deltaZ = z - mc.player.getZ();
        double length = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        float f = (float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F;
        float f1 = (float)(-Math.toDegrees(Math.atan2(d4, length)));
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

    public static double getStrictDistance(Entity target) {
        return getClosestVec(target).length();
    }

    public static double getStrictDistance(Box boundingBox) {
        Vec3d eyePos = mc.player.getEyePos();
        return getClosestVec(eyePos, boundingBox).subtract(eyePos).length();
    }

    public static boolean validDistance(Entity target, float var1, boolean var2) {
        return getStrictDistance(target) < (double)var1;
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

    public static double[] calculateDirection(float movementFromKey, float movementFromKey2, double var2) {
        float yaw = mc.player.getYaw();
        if (movementFromKey != 0.0F) {
            if (movementFromKey2 > 0.0F) {
                yaw += movementFromKey > 0.0F ? -45.0F : 45.0F;
            } else if (movementFromKey2 < 0.0F) {
                yaw += movementFromKey > 0.0F ? 45.0F : -45.0F;
            }

            movementFromKey2 = 0.0F;
            movementFromKey = movementFromKey > 0.0F ? 1.0F : -1.0F;
        }

        double sin = Math.sin(Math.toRadians((double)(yaw + 90.0F)));
        double cos = Math.cos(Math.toRadians((double)(yaw + 90.0F)));
        double d2 = (double)movementFromKey * var2 * cos + (double)movementFromKey2 * var2 * sin;
        double d3 = (double)movementFromKey * var2 * sin - (double)movementFromKey2 * var2 * cos;
        return new double[]{d2, d3};
    }

    public static double[] calculateDirection(double var0) {
        float[] movementFromKeys = getMovementFromKeys();
        return calculateDirection(movementFromKeys[0], movementFromKeys[1], var0);
    }

    public static BlockHitResult raycast(Vec3d vec, Vec3d vec2, ShapeType shapeType, Entity entity) {
        return mc.world.raycast(new RaycastContext(vec, vec2, shapeType, FluidHandling.NONE, entity));
    }

    public static Vec3d getVector(LivingEntity living) {
        double halfWidth = (double)(living.getWidth() / 2.0F);
        double clamped = MathHelper.clamp(living.getEyeY() - living.getY(), 0.0, (double)living.getHeight());
        double deltaX = MathHelper.clamp(mc.player.getX() - living.getX(), -halfWidth, halfWidth);
        double deltaZ = MathHelper.clamp(mc.player.getZ() - living.getZ(), -halfWidth, halfWidth);
        return new Vec3d(
            living.getX() - mc.player.getX() + deltaX,
            living.getY() - mc.player.getEyeY() + clamped,
            living.getZ() - mc.player.getZ() + deltaZ
        );
    }

    public static Vector2f calculate(Vec3d vec) {
        return calculate(mc.player.getEntityPos().add(0.0, mc.player.getEyeY(), 0.0), vec);
    }

    public static Vector2f calculate(Vec3d vec, Vec3d vec2) {
        double d0 = 180.0 / Math.PI;
        Vec3d vec3 = vec2.subtract(vec);
        double length = Math.hypot(vec3.x, vec3.z);
        float f = (float)(MathHelper.atan2(vec3.z, vec3.x) * (180.0 / Math.PI)) - 90.0F;
        float f1 = (float)(-(MathHelper.atan2(vec3.y, length) * (180.0 / Math.PI)));
        return new Vector2f(f, f1);
    }

    public static Vec3d getVector4(LivingEntity living) {
        double halfWidth = (double)(living.getWidth() / 2.0F);
        double clamped = MathHelper.clamp(living.getY() - 6.0, 0.0, (double)living.getHeight());
        double deltaX = MathHelper.clamp(mc.player.getX() - living.getX(), -halfWidth, halfWidth);
        double deltaZ = MathHelper.clamp(mc.player.getZ() - living.getZ(), -halfWidth, halfWidth);
        return new Vec3d(
            living.getX() - mc.player.getX() + deltaX,
            living.getY() - mc.player.getY() - 0.8F,
            living.getZ() - mc.player.getZ() + deltaZ
        );
    }

    public static Vec3d getVector3(LivingEntity target) {
        double deltaY = MathHelper.clamp(target.getY() - target.getY(), 0.0, (double)target.getHeight());
        double deltaX = MathHelper.clamp(mc.player.getX() - target.getX(), 0.0, 0.0);
        double deltaZ = MathHelper.clamp(mc.player.getZ() - target.getZ(), 0.0, 0.0);
        return new Vec3d(
            target.getX() - mc.player.getX() + deltaX,
            target.getY() - mc.player.getY() - 0.8F,
            target.getZ() - mc.player.getZ() + deltaZ
        );
    }

    public static Vec3d getVector2(LivingEntity living) {
        double clamped = MathHelper.clamp(living.getEyeY() - living.getY(), 0.0, (double)living.getHeight());
        double deltaX = MathHelper.clamp(mc.player.getX() - living.getX(), 0.0, 0.0);
        double deltaZ = MathHelper.clamp(mc.player.getZ() - living.getZ(), 0.0, 0.0);
        return new Vec3d(
            living.getX() - mc.player.getX() + deltaX,
            living.getY() - mc.player.getEyeY() + clamped,
            living.getZ() - mc.player.getZ() + deltaZ
        );
    }

    public static boolean canCrit() {
        return mc.player != null && canCritEnvironment() && mc.player.fallDistance > 0.0 && !mc.player.isOnGround();
    }
}

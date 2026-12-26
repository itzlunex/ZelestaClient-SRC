package zelesta.topka.other.utils.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import org.joml.Matrix4d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4d;
import org.joml.Vector4f;
import zelesta.topka.features.module.impl.movement.Speed;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.render.Unnamed_Ddm;

@Environment(EnvType.CLIENT)
public final class MathUtil implements IMinecraft {
    private static final double DOUBLE_VALUE = 0.05;
    private static final Matrix4d MATRIX4D = new Matrix4d();
    private static final Matrix4d MATRIX4D_2 = new Matrix4d();
    private static final Matrix4d MATRIX4D_3 = new Matrix4d();
    private static final double[] DOUBLE_VALUES = new double[8];
    private static final double[] DOUBLE_VALUES_2 = new double[8];
    private static final double[] DOUBLE_VALUES_3 = new double[8];
    private static final double[] DOUBLE_VALUES_4 = new double[8];
    private static final int[] INT_VALUES = new int[]{0, 1, 0, 2, 1, 3, 2, 3, 4, 5, 4, 6, 5, 7, 6, 7, 0, 4, 1, 5, 2, 6, 3, 7};

    public static double centerX(Vector4d vector4D) {
        return vector4D.x + (vector4D.z - vector4D.x) / 2.0;
    }

    private MathUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static double getDistanceToGround() {
        if (mc.player != null && mc.world != null) {
            for (double y = mc.player.getY(); y > 0.0; y -= 0.1) {
                if (!mc.world.getBlockState(mc.player.getBlockPos().down((int)(mc.player.getY() - y + 1.0))).isAir()) {
                    return mc.player.getY() - y;
                }
            }

            return 256.0;
        } else {
            return 256.0;
        }
    }

    public static Vec3d interpolate(Entity entity, float var1) {
        return entity.getLerpedPos(var1);
    }

    public static Vec3d interpolate(Entity entity) {
        float tickProgress = mc.getRenderTickCounter().getTickProgress(true);
        return entity.getLerpedPos(tickProgress);
    }

    public static Vector4d getVector4D(Entity player) {
        return getVector4D(player, mc.getRenderTickCounter().getTickProgress(true));
    }

    public static Vector4d getVector4D(Entity player, float partialTicks) {
        if (player == null) {
            return null;
        } else {
            Camera camera = mc.getEntityRenderDispatcher().camera;
            if (camera == null) {
                return null;
            } else {
                Vec3d cameraPos = camera.getCameraPos();
                Vec3d lerpedPos = player.getLerpedPos(partialTicks);
                Vec3d entityPos = player.getEntityPos();
                Box box = player.getBoundingBox()
                    .offset(
                        lerpedPos.x - entityPos.x,
                        Speed.tpAuraRenderY(player, lerpedPos.y) - entityPos.y,
                        lerpedPos.z - entityPos.z
                    );
                MATRIX4D.set(Unnamed_Ddm.Inner_fo.lastWorldSpaceMatrix);
                double d0 = clipW(
                    (box.minX + box.maxX) * 0.5 - cameraPos.x,
                    (box.minY + box.maxY) * 0.5 - cameraPos.y,
                    (box.minZ + box.maxZ) * 0.5 - cameraPos.z
                );
                if (d0 < -5.0) {
                    return null;
                } else {
                    MATRIX4D_2.set(Unnamed_Ddm.Inner_fo.lastProjMat).mul(MATRIX4D_3.set(Unnamed_Ddm.Inner_fo.lastModMat)).mul(MATRIX4D);
                    double halfFramebufferWidth = (double)mc.getWindow().getFramebufferWidth() / 2.0;
                    double halfFramebufferHeight = (double)mc.getWindow().getFramebufferHeight() / 2.0;
                    double maxValue = Double.MAX_VALUE;
                    double maxValue2 = Double.MAX_VALUE;
                    double d5 = -Double.MAX_VALUE;
                    double d6 = -Double.MAX_VALUE;
                    int i = 0;

                    for (int j = 0; j < 8; j++) {
                        double d7 = ((j & 2) == 0 ? box.minX : box.maxX) - cameraPos.x;
                        double d8 = ((j & 4) == 0 ? box.minY : box.maxY) - cameraPos.y;
                        double d9 = ((j & 1) == 0 ? box.minZ : box.maxZ) - cameraPos.z;
                        DOUBLE_VALUES[j] = MATRIX4D_2.m00() * d7 + MATRIX4D_2.m10() * d8 + MATRIX4D_2.m20() * d9 + MATRIX4D_2.m30();
                        DOUBLE_VALUES_2[j] = MATRIX4D_2.m01() * d7 + MATRIX4D_2.m11() * d8 + MATRIX4D_2.m21() * d9 + MATRIX4D_2.m31();
                        DOUBLE_VALUES_3[j] = MATRIX4D_2.m03() * d7 + MATRIX4D_2.m13() * d8 + MATRIX4D_2.m23() * d9 + MATRIX4D_2.m33();
                        DOUBLE_VALUES_4[j] = clipW(d7, d8, d9);
                        if (DOUBLE_VALUES_4[j] > 0.05) {
                            i++;
                            double d10 = toScreenX(DOUBLE_VALUES[j], DOUBLE_VALUES_3[j], halfFramebufferWidth);
                            double d11 = toScreenY(DOUBLE_VALUES_2[j], DOUBLE_VALUES_3[j], halfFramebufferHeight);
                            maxValue = Math.min(maxValue, d10);
                            maxValue2 = Math.min(maxValue2, d11);
                            d5 = Math.max(d5, d10);
                            d6 = Math.max(d6, d11);
                        }
                    }

                    if (i > 0 && i < 8) {
                        for (int b0 = 0; b0 < INT_VALUES.length; b0 += 2) {
                            int l = INT_VALUES[b0];
                            int k = INT_VALUES[b0 + 1];
                            if (DOUBLE_VALUES_4[l] > 0.05 != DOUBLE_VALUES_4[k] > 0.05) {
                                double d13 = DOUBLE_VALUES_4[k] - DOUBLE_VALUES_4[l];
                                if (!(Math.abs(d13) < 1.0E-14)) {
                                    double d14 = Math.max(0.0, Math.min(1.0, (0.05 - DOUBLE_VALUES_4[l]) / d13));
                                    double d15 = DOUBLE_VALUES_3[l] + d14 * (DOUBLE_VALUES_3[k] - DOUBLE_VALUES_3[l]);
                                    double d16 = toScreenX(DOUBLE_VALUES[l] + d14 * (DOUBLE_VALUES[k] - DOUBLE_VALUES[l]), d15, halfFramebufferWidth);
                                    double d12 = toScreenY(DOUBLE_VALUES_2[l] + d14 * (DOUBLE_VALUES_2[k] - DOUBLE_VALUES_2[l]), d15, halfFramebufferHeight);
                                    maxValue = Math.min(maxValue, d16);
                                    maxValue2 = Math.min(maxValue2, d12);
                                    d5 = Math.max(d5, d16);
                                    d6 = Math.max(d6, d12);
                                }
                            }
                        }
                    }

                    if (i == 0 && maxValue == Double.MAX_VALUE) {
                        return null;
                    } else if (!(d5 <= maxValue) && !(d6 <= maxValue2)) {
                        maxValue = Math.max(-halfFramebufferWidth, maxValue);
                        maxValue2 = Math.max(-halfFramebufferHeight, maxValue2);
                        d5 = Math.min(halfFramebufferWidth * 2.0, d5);
                        d6 = Math.min(halfFramebufferHeight * 2.0, d6);
                        return new Vector4d(maxValue, maxValue2, d5, d6);
                    } else {
                        return null;
                    }
                }
            }
        }
    }

    public static boolean isInFrontOfCamera(Vec3d center) {
        Camera camera = mc.gameRenderer.getCamera();
        return camera != null && camera.isReady() ? isInFront(center, camera.getCameraPos(), camera) : false;
    }

    public static Vec3d worldSpaceToScreenSpace(Vec3d pos) {
        Camera camera = mc.getEntityRenderDispatcher().camera;
        if (camera == null) {
            return Vec3d.ZERO;
        } else {
            int framebufferHeight = mc.getWindow().getFramebufferHeight();
            int[] aint = new int[]{0, 0, mc.getWindow().getFramebufferWidth(), framebufferHeight};
            Vector3f vector3f = new Vector3f();
            double deltaX = pos.x - camera.getCameraPos().x;
            double deltaY = pos.y - camera.getCameraPos().y;
            double deltaZ = pos.z - camera.getCameraPos().z;
            Vector4f vector4f = new Vector4f((float)deltaX, (float)deltaY, (float)deltaZ, 1.0F);
            vector4f.mul(Unnamed_Ddm.Inner_fo.lastWorldSpaceMatrix);
            Matrix4f matrix = new Matrix4f(Unnamed_Ddm.Inner_fo.lastProjMat);
            Matrix4f matrix2 = new Matrix4f(Unnamed_Ddm.Inner_fo.lastModMat);
            matrix.mul(matrix2).project(vector4f.x(), vector4f.y(), vector4f.z(), aint, vector3f);
            return new Vec3d((double)vector3f.x / 2.0, (double)((float)framebufferHeight - vector3f.y) / 2.0, (double)vector3f.z);
        }
    }

    public static boolean cantSee(Vector4d vector4D) {
        if (vector4D == null) {
            return true;
        } else {
            double halfFramebufferWidth = (double)mc.getWindow().getFramebufferWidth() / 2.0;
            double halfFramebufferHeight = (double)mc.getWindow().getFramebufferHeight() / 2.0;
            if (Double.isNaN(vector4D.x) || Double.isNaN(vector4D.y) || Double.isNaN(vector4D.z) || Double.isNaN(vector4D.w)) {
                return true;
            } else if (!Double.isInfinite(vector4D.x) && !Double.isInfinite(vector4D.y) && !Double.isInfinite(vector4D.z) && !Double.isInfinite(vector4D.w)) {
                return !(vector4D.z < -halfFramebufferWidth) && !(vector4D.x > halfFramebufferWidth * 2.0) ? vector4D.w < -halfFramebufferHeight || vector4D.y > halfFramebufferHeight * 2.0 : true;
            } else {
                return true;
            }
        }
    }

    private static double toScreenY(double var0, double var2, double halfFramebufferHeight) {
        double d0 = Math.abs(var2) < 1.0E-14 ? halfFramebufferHeight * 0.5 : (0.5 - var0 / var2 * 0.5) * halfFramebufferHeight;
        return Math.max(-halfFramebufferHeight * 2.0, Math.min(halfFramebufferHeight * 3.0, d0));
    }

    private static double toScreenX(double var0, double var2, double halfFramebufferWidth) {
        double d0 = Math.abs(var2) < 1.0E-14 ? halfFramebufferWidth * 0.5 : (var0 / var2 * 0.5 + 0.5) * halfFramebufferWidth;
        return Math.max(-halfFramebufferWidth * 2.0, Math.min(halfFramebufferWidth * 3.0, d0));
    }

    private static boolean isInFront(Vec3d center, Vec3d cameraPos, Camera camera) {
        double deltaX = center.x - cameraPos.x;
        double deltaY = center.y - cameraPos.y;
        double deltaZ = center.z - cameraPos.z;
        double yaw = (double)camera.getYaw();
        double pitch = (double)camera.getPitch();
        double yaw2 = Math.toRadians(yaw);
        double pitch2 = Math.toRadians(pitch);
        double cos = Math.cos(pitch2);
        double d8 = -Math.sin(yaw2) * cos;
        double d9 = -Math.sin(pitch2);
        double d10 = Math.cos(yaw2) * cos;
        double d11 = d8 * deltaX + d9 * deltaY + d10 * deltaZ;
        return d11 > -10.0;
    }

    public static Vec2f fromVec3d(Vec3d vec) {
        return new Vec2f(
            (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(vec.z, vec.x)) - 90.0),
            (float)MathHelper.wrapDegrees(Math.toDegrees(-Math.atan2(vec.y, Math.hypot(vec.x, vec.z))))
        );
    }

    public static boolean canSee(Box box) {
        if (box != null && mc.gameRenderer != null) {
            Camera camera = mc.gameRenderer.getCamera();
            if (camera != null && camera.isReady()) {
                Vec3d cameraPos = camera.getCameraPos();
                Matrix4f matrix = new Matrix4f().rotation(camera.getRotation().conjugate(new Quaternionf()));
                Matrix4f matrix2 = new Matrix4f(Unnamed_Ddm.Inner_fo.lastProjMat);
                Frustum frustum = new Frustum(matrix, matrix2);
                frustum.setPosition(cameraPos.x, cameraPos.y, cameraPos.z);
                return frustum.isVisible(box);
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public static boolean canSee(Vec3d vec) {
        Camera camera = mc.gameRenderer.getCamera();
        if (camera == null) {
            return false;
        } else {
            Vec2f vec2f = fromVec3d(vec.subtract(camera.getCameraPos()));
            return Math.abs(MathHelper.wrapDegrees(vec2f.x - camera.getYaw())) < 90.0F
                    && Math.abs(MathHelper.wrapDegrees(vec2f.y - camera.getPitch())) < 60.0F
                || canSee(new Box(BlockPos.ofFloored(vec)));
        }
    }

    private static double clipW(double var0, double var2, double var4) {
        return -(MATRIX4D.m02() * var0 + MATRIX4D.m12() * var2 + MATRIX4D.m22() * var4 + MATRIX4D.m32());
    }
}

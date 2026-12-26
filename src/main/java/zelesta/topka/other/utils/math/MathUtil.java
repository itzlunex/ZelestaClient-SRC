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

    public static double centerX(Vector4d var0) {
        return var0.x + (var0.z - var0.x) / 2.0;
    }

    private MathUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static double getDistanceToGround() {
        if (mc.player != null && mc.world != null) {
            for (double d0 = mc.player.getY(); d0 > 0.0; d0 -= 0.1) {
                if (!mc.world.getBlockState(mc.player.getBlockPos().down((int)(mc.player.getY() - d0 + 1.0))).isAir()) {
                    return mc.player.getY() - d0;
                }
            }

            return 256.0;
        } else {
            return 256.0;
        }
    }

    public static Vec3d interpolate(Entity var0, float var1) {
        return var0.getLerpedPos(var1);
    }

    public static Vec3d interpolate(Entity var0) {
        float f = mc.getRenderTickCounter().getTickProgress(true);
        return var0.getLerpedPos(f);
    }

    public static Vector4d getVector4D(Entity var0) {
        return getVector4D(var0, mc.getRenderTickCounter().getTickProgress(true));
    }

    public static Vector4d getVector4D(Entity var0, float var1) {
        if (var0 == null) {
            return null;
        } else {
            Camera camera = mc.getEntityRenderDispatcher().camera;
            if (camera == null) {
                return null;
            } else {
                Vec3d vec3d = camera.getCameraPos();
                Vec3d vec3d1 = var0.getLerpedPos(var1);
                Vec3d vec3d2 = var0.getEntityPos();
                Box box = var0.getBoundingBox()
                    .offset(
                        vec3d1.x - vec3d2.x,
                        Speed.tpAuraRenderY(var0, vec3d1.y) - vec3d2.y,
                        vec3d1.z - vec3d2.z
                    );
                MATRIX4D.set(Unnamed_Ddm.Inner_fo.lastWorldSpaceMatrix);
                double d0 = priv_rrd(
                    (box.minX + box.maxX) * 0.5 - vec3d.x,
                    (box.minY + box.maxY) * 0.5 - vec3d.y,
                    (box.minZ + box.maxZ) * 0.5 - vec3d.z
                );
                if (d0 < -5.0) {
                    return null;
                } else {
                    MATRIX4D_2.set(Unnamed_Ddm.Inner_fo.lastProjMat).mul(MATRIX4D_3.set(Unnamed_Ddm.Inner_fo.lastModMat)).mul(MATRIX4D);
                    double d1 = (double)mc.getWindow().getFramebufferWidth() / 2.0;
                    double d2 = (double)mc.getWindow().getFramebufferHeight() / 2.0;
                    double d3 = Double.MAX_VALUE;
                    double d4 = Double.MAX_VALUE;
                    double d5 = -Double.MAX_VALUE;
                    double d6 = -Double.MAX_VALUE;
                    int i = 0;

                    for (int j = 0; j < 8; j++) {
                        double d7 = ((j & 2) == 0 ? box.minX : box.maxX) - vec3d.x;
                        double d8 = ((j & 4) == 0 ? box.minY : box.maxY) - vec3d.y;
                        double d9 = ((j & 1) == 0 ? box.minZ : box.maxZ) - vec3d.z;
                        DOUBLE_VALUES[j] = MATRIX4D_2.m00() * d7 + MATRIX4D_2.m10() * d8 + MATRIX4D_2.m20() * d9 + MATRIX4D_2.m30();
                        DOUBLE_VALUES_2[j] = MATRIX4D_2.m01() * d7 + MATRIX4D_2.m11() * d8 + MATRIX4D_2.m21() * d9 + MATRIX4D_2.m31();
                        DOUBLE_VALUES_3[j] = MATRIX4D_2.m03() * d7 + MATRIX4D_2.m13() * d8 + MATRIX4D_2.m23() * d9 + MATRIX4D_2.m33();
                        DOUBLE_VALUES_4[j] = priv_rrd(d7, d8, d9);
                        if (DOUBLE_VALUES_4[j] > 0.05) {
                            i++;
                            double d10 = priv_zrd(DOUBLE_VALUES[j], DOUBLE_VALUES_3[j], d1);
                            double d11 = priv_srd(DOUBLE_VALUES_2[j], DOUBLE_VALUES_3[j], d2);
                            d3 = Math.min(d3, d10);
                            d4 = Math.min(d4, d11);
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
                                    double d16 = priv_zrd(DOUBLE_VALUES[l] + d14 * (DOUBLE_VALUES[k] - DOUBLE_VALUES[l]), d15, d1);
                                    double d12 = priv_srd(DOUBLE_VALUES_2[l] + d14 * (DOUBLE_VALUES_2[k] - DOUBLE_VALUES_2[l]), d15, d2);
                                    d3 = Math.min(d3, d16);
                                    d4 = Math.min(d4, d12);
                                    d5 = Math.max(d5, d16);
                                    d6 = Math.max(d6, d12);
                                }
                            }
                        }
                    }

                    if (i == 0 && d3 == Double.MAX_VALUE) {
                        return null;
                    } else if (!(d5 <= d3) && !(d6 <= d4)) {
                        d3 = Math.max(-d1, d3);
                        d4 = Math.max(-d2, d4);
                        d5 = Math.min(d1 * 2.0, d5);
                        d6 = Math.min(d2 * 2.0, d6);
                        return new Vector4d(d3, d4, d5, d6);
                    } else {
                        return null;
                    }
                }
            }
        }
    }

    public static boolean isInFrontOfCamera(Vec3d var0) {
        Camera camera = mc.gameRenderer.getCamera();
        return camera != null && camera.isReady() ? priv_xrd(var0, camera.getCameraPos(), camera) : false;
    }

    public static Vec3d worldSpaceToScreenSpace(Vec3d var0) {
        Camera camera = mc.getEntityRenderDispatcher().camera;
        if (camera == null) {
            return Vec3d.ZERO;
        } else {
            int i = mc.getWindow().getFramebufferHeight();
            int[] aint = new int[]{0, 0, mc.getWindow().getFramebufferWidth(), i};
            Vector3f vector3f = new Vector3f();
            double d0 = var0.x - camera.getCameraPos().x;
            double d1 = var0.y - camera.getCameraPos().y;
            double d2 = var0.z - camera.getCameraPos().z;
            Vector4f vector4f = new Vector4f((float)d0, (float)d1, (float)d2, 1.0F);
            vector4f.mul(Unnamed_Ddm.Inner_fo.lastWorldSpaceMatrix);
            Matrix4f matrix4f = new Matrix4f(Unnamed_Ddm.Inner_fo.lastProjMat);
            Matrix4f matrix4f1 = new Matrix4f(Unnamed_Ddm.Inner_fo.lastModMat);
            matrix4f.mul(matrix4f1).project(vector4f.x(), vector4f.y(), vector4f.z(), aint, vector3f);
            return new Vec3d((double)vector3f.x / 2.0, (double)((float)i - vector3f.y) / 2.0, (double)vector3f.z);
        }
    }

    public static boolean cantSee(Vector4d var0) {
        if (var0 == null) {
            return true;
        } else {
            double d0 = (double)mc.getWindow().getFramebufferWidth() / 2.0;
            double d1 = (double)mc.getWindow().getFramebufferHeight() / 2.0;
            if (Double.isNaN(var0.x) || Double.isNaN(var0.y) || Double.isNaN(var0.z) || Double.isNaN(var0.w)) {
                return true;
            } else if (!Double.isInfinite(var0.x) && !Double.isInfinite(var0.y) && !Double.isInfinite(var0.z) && !Double.isInfinite(var0.w)) {
                return !(var0.z < -d0) && !(var0.x > d0 * 2.0) ? var0.w < -d1 || var0.y > d1 * 2.0 : true;
            } else {
                return true;
            }
        }
    }

    private static double priv_srd(double var0, double var2, double var4) {
        double d0 = Math.abs(var2) < 1.0E-14 ? var4 * 0.5 : (0.5 - var0 / var2 * 0.5) * var4;
        return Math.max(-var4 * 2.0, Math.min(var4 * 3.0, d0));
    }

    private static double priv_zrd(double var0, double var2, double var4) {
        double d0 = Math.abs(var2) < 1.0E-14 ? var4 * 0.5 : (var0 / var2 * 0.5 + 0.5) * var4;
        return Math.max(-var4 * 2.0, Math.min(var4 * 3.0, d0));
    }

    private static boolean priv_xrd(Vec3d var0, Vec3d var1, Camera var2) {
        double d0 = var0.x - var1.x;
        double d1 = var0.y - var1.y;
        double d2 = var0.z - var1.z;
        double d3 = (double)var2.getYaw();
        double d4 = (double)var2.getPitch();
        double d5 = Math.toRadians(d3);
        double d6 = Math.toRadians(d4);
        double d7 = Math.cos(d6);
        double d8 = -Math.sin(d5) * d7;
        double d9 = -Math.sin(d6);
        double d10 = Math.cos(d5) * d7;
        double d11 = d8 * d0 + d9 * d1 + d10 * d2;
        return d11 > -10.0;
    }

    public static Vec2f fromVec3d(Vec3d var0) {
        return new Vec2f(
            (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(var0.z, var0.x)) - 90.0),
            (float)MathHelper.wrapDegrees(Math.toDegrees(-Math.atan2(var0.y, Math.hypot(var0.x, var0.z))))
        );
    }

    public static boolean canSee(Box var0) {
        if (var0 != null && mc.gameRenderer != null) {
            Camera camera = mc.gameRenderer.getCamera();
            if (camera != null && camera.isReady()) {
                Vec3d vec3d = camera.getCameraPos();
                Matrix4f matrix4f = new Matrix4f().rotation(camera.getRotation().conjugate(new Quaternionf()));
                Matrix4f matrix4f1 = new Matrix4f(Unnamed_Ddm.Inner_fo.lastProjMat);
                Frustum frustum = new Frustum(matrix4f, matrix4f1);
                frustum.setPosition(vec3d.x, vec3d.y, vec3d.z);
                return frustum.isVisible(var0);
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public static boolean canSee(Vec3d var0) {
        Camera camera = mc.gameRenderer.getCamera();
        if (camera == null) {
            return false;
        } else {
            Vec2f vec2f = fromVec3d(var0.subtract(camera.getCameraPos()));
            return Math.abs(MathHelper.wrapDegrees(vec2f.x - camera.getYaw())) < 90.0F
                    && Math.abs(MathHelper.wrapDegrees(vec2f.y - camera.getPitch())) < 60.0F
                || canSee(new Box(BlockPos.ofFloored(var0)));
        }
    }

    private static double priv_rrd(double var0, double var2, double var4) {
        return -(MATRIX4D.m02() * var0 + MATRIX4D.m12() * var2 + MATRIX4D.m22() * var4 + MATRIX4D.m32());
    }
}

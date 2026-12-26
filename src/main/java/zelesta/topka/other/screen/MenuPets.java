package zelesta.topka.other.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.topka.other.utils.render.MainMenuShaderRenderer;

@Environment(EnvType.CLIENT)
public final class MenuPets {
    public static final int COUNT = 14;
    private static final float FLOAT_VALUE = 14.0F;
    private static final float FLOAT_VALUE_2 = 0.6F;
    private static final float FLOAT_VALUE_3 = 6.5F;
    private static final float FLOAT_VALUE_4 = 1.6F;
    private static final float FLOAT_VALUE_5 = 0.55F;
    private static final float[] FLOAT_VALUES = new float[]{
        0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
        0.0F, 0.0F, 0.0F, 0.0F, 0.0F
    };
    private static final float[] FLOAT_VALUES_2 = new float[]{
        0.82F, 0.82F, 0.82F, 0.82F, 0.82F, 0.82F, 0.82F, 0.82F, 0.82F,
        0.82F, 0.82F, 0.82F, 0.82F, 0.82F
    };
    private static final float FLOAT_VALUE_6 = 2.0F;
    private static final float FLOAT_VALUE_7 = 0.08F;
    private static final float FLOAT_VALUE_8 = 0.9F;
    private static final float FLOAT_VALUE_9 = 1.15F;
    private static final float FLOAT_VALUE_10 = 1.7F;
    private static final float FLOAT_VALUE_11 = 20.0F;
    private static final float FLOAT_VALUE_12 = 30.0F;
    private static final float FLOAT_VALUE_13 = 0.35F;
    private static final float FLOAT_VALUE_14 = 0.6F;
    private static final float FLOAT_VALUE_15 = 45.0F;
    private static final float FLOAT_VALUE_16 = 0.3F;
    private static final float FLOAT_VALUE_17 = 10.0F;
    private static final float FLOAT_VALUE_18 = 12.0F;
    private static final float FLOAT_VALUE_19 = 0.15F;
    private static final float[] FLOAT_VALUES_3 = new float[]{
        0.48F, 0.48F, 0.48F, 0.48F, 0.48F, 0.48F, 0.48F, 0.48F, 0.48F,
        0.48F, 0.48F, 0.48F, 0.48F, 0.48F
    };
    private static final float FLOAT_VALUE_20 = 0.82F;
    private static final float FLOAT_VALUE_21 = 0.2F;
    private static final float FLOAT_VALUE_22 = 0.08F;
    private static final float FLOAT_VALUE_23 = 2.5F;
    private static final float FLOAT_VALUE_24 = 1.8F;
    private static final float FLOAT_VALUE_25 = 0.45F;
    private static final float FLOAT_VALUE_26 = 0.3F;
    private static final float FLOAT_VALUE_27 = 2.5F;
    private static final float FLOAT_VALUE_28 = 0.08F;
    private final MenuPets.Inner_cv[] innerCvs = new MenuPets.Inner_cv[COUNT];
    private final MenuPets.Callback_dm callbackDm;
    private final Vector3f vector3f = new Vector3f();
    private final Vector3f vector3f2 = new Vector3f();
    private final Matrix3f matrix3f = new Matrix3f();
    private final Vector3f vector3f3 = new Vector3f();
    private MainMenuShaderRenderer.Biome plains = MainMenuShaderRenderer.Biome.PLAINS;
    private int intValue = -1;
    private float floatValue;
    private float floatValue2 = 0.7F;
    private float floatValue3 = 1.7777778F;
    private float floatValue4;
    private MainMenuShaderRenderer.Stage stage = new MainMenuShaderRenderer.Stage(0.0F, 0.0F, 0.0F, 0.0F);
    private float floatValue5;

    public MenuPets(MenuPets.Callback_dm callback) {
        this.callbackDm = callback;

        for (int i = 0; i < this.innerCvs.length; i++) {
            this.innerCvs[i] = new MenuPets.Inner_cv(new Vector3f(FLOAT_VALUES_3[i], 0.82F, 0.2F));
        }
    }

    public void update(float frameDt, float var2, float var3) {
        if (!(frameDt <= 0.0F)) {
            Vector3f vector3f = this.rayDirection(var2, var3);
            int i = this.intValue < 0 ? this.petAt(vector3f) : this.intValue;
            int j = Math.max(1, (int)Math.ceil((double)(frameDt * 240.0F)));
            float frameDt2 = frameDt / (float)j;

            for (int k = 0; k < COUNT; k++) {
                MenuPets.Inner_cv innerCv = this.innerCvs[k];
                innerCv.hover = approach(innerCv.hover, k == i ? 1.0F : 0.0F, frameDt, 12.0F);
                switch (innerCv.state) {
                    case HOME:
                        this.tickHome(innerCv, frameDt, vector3f);
                        break;
                    case DROP:
                        this.tickDrop(innerCv, frameDt);
                        break;
                    case HELD:
                        this.tickHeld(innerCv, frameDt, vector3f);
                    case FREE:
                    default:
                        break;
                    case RETURNING:
                        this.tickReturning(innerCv, frameDt);
                }
            }

            for (int l = 0; l < j; l++) {
                for (MenuPets.Inner_cv innerCv : this.innerCvs) {
                    if (innerCv.state == MenuPets.Mode_ch.FREE) {
                        this.tickFree(innerCv, frameDt2);
                    }
                }

                this.updateOcclusion();
            }
        }
    }

    public void release() {
        if (this.intValue >= 0) {
            MenuPets.Inner_cv innerCv = this.innerCvs[this.intValue];
            this.intValue = -1;
            float velLength = innerCv.vel.length();
            if (velLength > 45.0F) {
                innerCv.vel.mul(45.0F / velLength);
            }

            innerCv.state = MenuPets.Mode_ch.FREE;
            innerCv.freeTime = 0.0F;
        }
    }

    public void layout(MainMenuShaderRenderer.Biome plains, float x, float var3, float z, float var5, float x2, float var7, float var8, boolean var9) {
        this.plains = plains;
        this.vector3f.set(x, var3, z);
        this.floatValue4 = var5;
        this.floatValue2 = x2;
        this.floatValue3 = var7;
        float f = 14.0F * x2 * var7;
        float f1 = 15.95F;
        float scale = Math.min(1.7F, f * (1.0F - Math.abs(var8)) * 2.0F * 0.6F / f1);
        float x3 = x + var8 * f;
        float z2 = z - 14.0F;
        this.floatValue5 = f1 * scale * 0.5F;
        float f5 = plains.stageHeight(x, z);
        float clamped = MathHelper.clamp(plains.stageHeight(x3, z2), f5 - 2.0F, f5 + 2.0F);
        this.stage = new MainMenuShaderRenderer.Stage(x3, this.floatValue5 + 6.5F, z2, clamped);
        float f7 = this.surfaceHeight(x3, z2);

        for (int i = 0; i < this.innerCvs.length; i++) {
            MenuPets.Inner_cv innerCv = this.innerCvs[i];
            innerCv.scale = scale;
            innerCv.home.set(x3 + ((float)i - 6.5F) * 1.15F * scale, f7 + 0.82F * scale, z2);
            if (var9) {
                innerCv.pos.set(innerCv.home).add(0.0F, 9.0F + (float)i * 0.6F, 0.0F);
                innerCv.vel.zero();
                innerCv.spin.zero();
                innerCv.rot.identity();
                innerCv.state = MenuPets.Mode_ch.DROP;
                innerCv.returnTime = (float)(-i) * 0.08F;
            } else if (innerCv.state == MenuPets.Mode_ch.HOME) {
                innerCv.pos.set(innerCv.home);
            }
        }
    }

    public MainMenuShaderRenderer.Stage stage() {
        return this.stage;
    }

    public Vector3f[] perches() {
        Vector3f[] vector3fs = new Vector3f[COUNT];

        for (int i = 0; i < this.innerCvs.length; i++) {
            MenuPets.Inner_cv innerCv = this.innerCvs[i];
            vector3fs[i] = new Vector3f(innerCv.home)
                .add(FLOAT_VALUES[i] * innerCv.scale, FLOAT_VALUES_2[i] * innerCv.scale, 0.0F);
        }

        return vector3fs;
    }

    public float clearX() {
        MenuPets.Inner_cv innerCv = this.innerCvs[6];
        return innerCv.home.x + FLOAT_VALUES_3[6] * innerCv.scale + 0.55F;
    }

    public Vector3f pointAt(float var1, float var2, float planeZ) {
        Vector3f vector3f = this.rayDirection(var1, var2);
        return vector3f.mul((planeZ - this.vector3f.z) / vector3f.z).add(this.vector3f);
    }

    public Vector3f playerSpot() {
        float x = Math.max(Math.min(this.stage.x() + this.floatValue5 + 2.2F, this.screenLimitX()), this.clearX() + 0.4F);
        float frontZ = this.frontZ();
        return new Vector3f(x, this.surfaceHeight(x, frontZ), frontZ);
    }

    public float frontZ() {
        return this.stage.z() + 0.2F * this.innerCvs[0].scale + 0.55F + 0.3F;
    }

    public boolean anyAway() {
        for (MenuPets.Inner_cv innerCv : this.innerCvs) {
            if (innerCv.state == MenuPets.Mode_ch.FREE || innerCv.state == MenuPets.Mode_ch.HELD) {
                return true;
            }
        }

        return false;
    }

    public void recallAll() {
        for (MenuPets.Inner_cv innerCv : this.innerCvs) {
            if (innerCv.state != MenuPets.Mode_ch.HOME && innerCv.state != MenuPets.Mode_ch.DROP) {
                innerCv.startReturn(1.2F, 9.0F);
            }
        }

        this.intValue = -1;
    }

    private void separate(MenuPets.Inner_cv innerCv, float var2, MenuPets.Inner_cv innerCv2, float var4, Vector3f vector3f, float var6) {
        float f = var2 + var4;
        innerCv.pos.fma(-var6 * var2 / f, vector3f);
        innerCv2.pos.fma(var6 * var4 / f, vector3f);
        Vector3f vector3f2 = new Vector3f(innerCv2.vel).sub(innerCv.vel);
        float f1 = vector3f2.dot(vector3f);
        if (!(f1 >= 0.0F)) {
            if (f1 < -3.0F) {
                this.callbackDm.landed(-f1 * 0.6F);
            }

            float f2 = -1.08F * f1 / f;
            if (innerCv.state == MenuPets.Mode_ch.FREE) {
                innerCv.vel.fma(-f2 * var2, vector3f);
                innerCv.spin.mul(0.9F);
            }

            if (innerCv2.state == MenuPets.Mode_ch.FREE) {
                innerCv2.vel.fma(f2 * var4, vector3f);
                innerCv2.spin.mul(0.9F);
            }
        }
    }

    private static void cornerOffset(MenuPets.Inner_cv innerCv, int var1, Vector3f vector3f) {
        vector3f.set(
                (var1 & 1) == 0 ? -innerCv.extents.x : innerCv.extents.x,
                (var1 & 2) == 0 ? -innerCv.extents.y : innerCv.extents.y,
                (var1 & 4) == 0 ? -innerCv.extents.z : innerCv.extents.z
            )
            .mul(innerCv.scale);
        innerCv.rot.transform(vector3f);
    }

    private float lowestCorner(MenuPets.Inner_cv innerCv) {
        float f = 0.0F;
        Vector3f vector3f = new Vector3f();

        for (int i = 0; i < 8; i++) {
            cornerOffset(innerCv, i, vector3f);
            f = Math.max(f, this.groundHeight(innerCv.pos.x + vector3f.x, innerCv.pos.z + vector3f.z) - (innerCv.pos.y + vector3f.y));
        }

        return f;
    }

    private float groundHeight(float x, float z) {
        return this.plains.ground(x, z, this.stage);
    }

    private static Vector3f[] rotationAxes(Quaternionf rot) {
        return new Vector3f[]{
            rot.transform(new Vector3f(1.0F, 0.0F, 0.0F)), rot.transform(new Vector3f(0.0F, 1.0F, 0.0F)), rot.transform(new Vector3f(0.0F, 0.0F, 1.0F))
        };
    }

    private static float projectedRadius(Vector3f[] vector3fs, Vector3f vector3f, Vector3f vector3f2) {
        return Math.abs(vector3fs[0].dot(vector3f2)) * vector3f.x + Math.abs(vector3fs[1].dot(vector3f2)) * vector3f.y + Math.abs(vector3fs[2].dot(vector3f2)) * vector3f.z;
    }

    private static float boundingRadius(MenuPets.Inner_cv innerCv) {
        return Math.max(innerCv.extents.x, innerCv.extents.y) * innerCv.scale + 0.15F;
    }

    private float halfViewWidth(float z) {
        return (this.vector3f.z - z) * this.floatValue2 * this.floatValue3;
    }

    private static void applySpin(MenuPets.Inner_cv innerCv, float frameDt) {
        float spinLength = innerCv.spin.length();
        if (!(spinLength < 1.0E-5F)) {
            Quaternionf quaternionf = new Quaternionf().rotationAxis(spinLength * frameDt, innerCv.spin.x / spinLength, innerCv.spin.y / spinLength, innerCv.spin.z / spinLength);
            innerCv.rot.premul(quaternionf).normalize();
        }
    }

    private float topAt(float z) {
        return this.vector3f.y + (this.vector3f.z - z) * (float)Math.tan(Math.atan((double)this.floatValue2) + (double)this.floatValue4);
    }

    public float screenLeft(float z) {
        return this.vector3f.x - this.halfViewWidth(z);
    }

    private boolean resolveContact(MenuPets.Inner_cv innerCv, Vector3f vector3f, boolean var3) {
        Vector3f vector3f2 = new Vector3f(innerCv.spin).cross(vector3f).add(innerCv.vel);
        float y = vector3f2.y;
        if (y >= 0.0F) {
            return false;
        } else {
            boolean flag = var3 && y < -2.5F;
            if (flag) {
                this.callbackDm.landed(-y);
            }

            Vector3f vector3f3 = new Vector3f(0.0F, 1.0F, 0.0F);
            float f1 = -1.35F * y / this.angularFactor(innerCv, vector3f, vector3f3);
            this.applyImpulse(innerCv, vector3f, vector3f3.mul(f1));
            Vector3f vector3f4 = new Vector3f(innerCv.spin).cross(vector3f).add(innerCv.vel);
            vector3f4.y = 0.0F;
            float length = vector3f4.length();
            if (length > 1.0E-4F) {
                Vector3f vector3f5 = vector3f4.div(length);
                float clamped = MathHelper.clamp(length / this.angularFactor(innerCv, vector3f, vector3f5), 0.0F, 0.6F * f1);
                this.applyImpulse(innerCv, vector3f, vector3f5.mul(-clamped));
            }

            return flag;
        }
    }

    private void resolveGroundContact(MenuPets.Inner_cv innerCv, float frameDt) {
        float f = 0.0F;
        Vector3f vector3f = new Vector3f();
        boolean flag = innerCv.airTime >= 0.08F;

        for (int i = 0; i < 8; i++) {
            cornerOffset(innerCv, i, vector3f);
            float f1 = this.groundHeight(innerCv.pos.x + vector3f.x, innerCv.pos.z + vector3f.z) - (innerCv.pos.y + vector3f.y);
            if (f1 > 0.0F) {
                f = Math.max(f, f1);
                if (this.resolveContact(innerCv, vector3f, flag)) {
                    flag = false;
                }
            }
        }

        innerCv.airTime = f > 0.0F ? 0.0F : innerCv.airTime + frameDt;
        if (f > 0.0F) {
            innerCv.pos.y += f;
            if (innerCv.vel.lengthSquared() < 0.05F && innerCv.spin.lengthSquared() < 0.05F) {
                innerCv.vel.mul(1.0F - Math.min(1.0F, 6.0F * frameDt));
                innerCv.spin.mul(1.0F - Math.min(1.0F, 6.0F * frameDt));
            }
        }
    }

    private void settleUpright(MenuPets.Inner_cv innerCv, float frameDt) {
        float f = 1.0F - (float)Math.exp((double)(-10.0F * frameDt));
        innerCv.vel.z *= 1.0F - f;
        innerCv.pos.z = MathHelper.clamp(MathHelper.lerp(f, innerCv.pos.z, innerCv.home.z), innerCv.home.z - 0.3F, innerCv.home.z + 0.3F);
        float f1 = (float)Math.exp((double)(-12.0F * frameDt));
        innerCv.spin.x *= f1;
        innerCv.spin.y *= f1;
        float length = (float)Math.sqrt((double)(innerCv.rot.z * innerCv.rot.z + innerCv.rot.w * innerCv.rot.w));
        Quaternionf quaternionf = length > 1.0E-4F ? new Quaternionf(0.0F, 0.0F, innerCv.rot.z / length, innerCv.rot.w / length) : new Quaternionf();
        innerCv.rot.slerp(quaternionf, 1.0F - f1).normalize();
    }

    private float angularFactor(MenuPets.Inner_cv innerCv, Vector3f vector3f, Vector3f vector3f2) {
        Vector3f vector3f3 = this.applyInverseInertia(innerCv, new Vector3f(vector3f).cross(vector3f2)).cross(vector3f);
        return 1.0F + vector3f2.dot(vector3f3);
    }

    private void applyImpulse(MenuPets.Inner_cv innerCv, Vector3f vector3f, Vector3f vector3f2) {
        innerCv.vel.add(vector3f2);
        innerCv.spin.add(this.applyInverseInertia(innerCv, new Vector3f(vector3f).cross(vector3f2)));
    }

    public float screenTop(float z) {
        return this.topAt(z);
    }

    private Vector3f applyInverseInertia(MenuPets.Inner_cv innerCv, Vector3f vector3f) {
        Vector3f vector3f2 = new Quaternionf(innerCv.rot).conjugate().transform(new Vector3f(vector3f));
        float f = innerCv.scale * innerCv.scale;
        float f1 = innerCv.extents.x * 2.0F;
        float f2 = innerCv.extents.y * 2.0F;
        float f3 = innerCv.extents.z * 2.0F;
        vector3f2.x /= (f2 * f2 + f3 * f3) * f / 12.0F;
        vector3f2.y /= (f1 * f1 + f3 * f3) * f / 12.0F;
        vector3f2.z /= (f1 * f1 + f2 * f2) * f / 12.0F;
        return innerCv.rot.transform(vector3f2);
    }

    public boolean settled() {
        for (MenuPets.Inner_cv innerCv : this.innerCvs) {
            if (innerCv.state != MenuPets.Mode_ch.HOME) {
                return false;
            }
        }

        return true;
    }

    public boolean threat(Vector3f vector3f, float var2, Vector3f vector3f2, Vector3f vector3f3) {
        float f = var2;
        boolean flag = false;

        for (MenuPets.Inner_cv innerCv : this.innerCvs) {
            if (innerCv.state == MenuPets.Mode_ch.FREE || innerCv.state == MenuPets.Mode_ch.HELD) {
                float f1 = innerCv.pos.distance(vector3f);
                if (f1 < f) {
                    f = f1;
                    vector3f2.set(innerCv.pos);
                    vector3f3.set(innerCv.vel);
                    flag = true;
                }
            }
        }

        return flag;
    }

    private int petAt(Vector3f vector3f) {
        int i = -1;
        float maxValue = Float.MAX_VALUE;

        for (int j = 0; j < COUNT; j++) {
            float maxValue2 = this.rayDistance(this.innerCvs[j], vector3f);
            if (maxValue2 > 0.0F && maxValue2 < maxValue) {
                maxValue = maxValue2;
                i = j;
            }
        }

        return i;
    }

    private float rayDistance(MenuPets.Inner_cv innerCv, Vector3f vector3f) {
        Quaternionf quaternionf = new Quaternionf(innerCv.rot).conjugate();
        Vector3f vector3f2 = quaternionf.transform(new Vector3f(this.vector3f).sub(innerCv.pos));
        Vector3f vector3f3 = quaternionf.transform(new Vector3f(vector3f));
        float f = -Float.MAX_VALUE;
        float maxValue = Float.MAX_VALUE;

        for (int i = 0; i < 3; i++) {
            float f2 = vector3f2.get(i);
            float f3 = vector3f3.get(i);
            float f4 = innerCv.extents.get(i) * innerCv.scale * (i == 2 ? 1.6F : 1.0F);
            if (Math.abs(f3) < 1.0E-6F) {
                if (Math.abs(f2) > f4) {
                    return -1.0F;
                }
            } else {
                float f5 = (-f4 - f2) / f3;
                float f6 = (f4 - f2) / f3;
                f = Math.max(f, Math.min(f5, f6));
                maxValue = Math.min(maxValue, Math.max(f5, f6));
            }
        }

        return f <= maxValue && maxValue > 0.0F ? Math.max(f, 0.0F) : -1.0F;
    }

    public float surfaceAt(float x, float z) {
        return this.surfaceHeight(x, z);
    }

    private void tickDrop(MenuPets.Inner_cv innerCv, float frameDt) {
        innerCv.returnTime += frameDt;
        if (!(innerCv.returnTime < 0.0F)) {
            innerCv.vel.y -= 20.0F * frameDt;
            innerCv.pos.y = innerCv.pos.y + innerCv.vel.y * frameDt;
            if (!(innerCv.pos.y > innerCv.home.y)) {
                innerCv.pos.y = innerCv.home.y;
                if (innerCv.vel.y < -2.0F) {
                    this.callbackDm.landed(-innerCv.vel.y);
                    innerCv.vel.y = -innerCv.vel.y * 0.35F;
                } else {
                    innerCv.vel.zero();
                    innerCv.state = MenuPets.Mode_ch.HOME;
                }
            }
        }
    }

    private void tickHeld(MenuPets.Inner_cv innerCv, float frameDt, Vector3f vector3f) {
        float f = (this.floatValue - this.vector3f.z) / vector3f.z;
        Vector3f vector3f2 = new Vector3f(vector3f).mul(f).add(this.vector3f).add(this.vector3f2);
        float f1 = boundingRadius(innerCv);
        float f2 = this.halfViewWidth(vector3f2.z) - f1;
        vector3f2.x = MathHelper.clamp(vector3f2.x, this.vector3f.x - f2, this.vector3f.x + f2);
        vector3f2.y = Math.min(vector3f2.y, this.topAt(vector3f2.z) - f1);
        vector3f2.y = Math.max(vector3f2.y, this.surfaceHeight(vector3f2.x, vector3f2.z) + 0.82F * innerCv.scale);
        Vector3f vector3f3 = new Vector3f(innerCv.pos);
        innerCv.pos.lerp(vector3f2, 1.0F - (float)Math.exp((double)(-24.0F * frameDt)));
        Vector3f vector3f4 = new Vector3f(innerCv.pos).sub(vector3f3).div(frameDt);
        innerCv.vel.lerp(vector3f4, 1.0F - (float)Math.exp((double)(-18.0F * frameDt)));
        Vector3f vector3f5 = new Vector3f(0.0F, 0.0F, -innerCv.vel.x * 0.22F);
        innerCv.spin.lerp(vector3f5, 1.0F - (float)Math.exp((double)(-8.0F * frameDt)));
        applySpin(innerCv, frameDt);
        innerCv.rot.slerp(new Quaternionf(), 1.0F - (float)Math.exp((double)(-2.5F * frameDt))).normalize();
    }

    private static float approach(float hover, float var1, float frameDt, float var3) {
        return hover + (var1 - hover) * (1.0F - (float)Math.exp((double)(-var3 * frameDt)));
    }

    private void tickHome(MenuPets.Inner_cv innerCv, float frameDt, Vector3f vector3f) {
        innerCv.pos.lerp(innerCv.home, 1.0F - (float)Math.exp((double)(-12.0F * frameDt)));
        float f = (innerCv.home.z - this.vector3f.z) / vector3f.z;
        float f1 = this.vector3f.x + vector3f.x * f;
        float clamped = MathHelper.clamp((f1 - innerCv.home.x) * 0.035F, -0.3F, 0.3F);
        Quaternionf quaternionf = new Quaternionf().rotationY(clamped);
        innerCv.rot.slerp(quaternionf, 1.0F - (float)Math.exp((double)(-5.0F * frameDt))).normalize();
        innerCv.spin.zero();
        innerCv.vel.zero();
    }

    private static float overlapDepth(Vector3f pos, Quaternionf rot, Vector3f vector3f, Vector3f pos2, Quaternionf rot2, Vector3f vector3f2, Vector3f vector3f3) {
        Vector3f[] vector3fs = rotationAxes(rot);
        Vector3f[] vector3fs2 = rotationAxes(rot2);
        Vector3f vector3f4 = new Vector3f(pos2).sub(pos);
        float maxValue = Float.MAX_VALUE;
        Vector3f vector3f5 = new Vector3f();

        for (int i = 0; i < 15; i++) {
            if (i < 3) {
                vector3f5.set(vector3fs[i]);
            } else if (i < 6) {
                vector3f5.set(vector3fs2[i - 3]);
            } else {
                vector3fs[(i - 6) / 3].cross(vector3fs2[(i - 6) % 3], vector3f5);
                if (vector3f5.lengthSquared() < 1.0E-6F) {
                    continue;
                }

                vector3f5.normalize();
            }

            float f1 = vector3f4.dot(vector3f5);
            float f2 = projectedRadius(vector3fs, vector3f, vector3f5) + projectedRadius(vector3fs2, vector3f2, vector3f5);
            float maxValue2 = f2 - Math.abs(f1);
            if (maxValue2 <= 0.0F) {
                return 0.0F;
            }

            if (maxValue2 < maxValue) {
                maxValue = maxValue2;
                vector3f3.set(vector3f5).mul(f1 < 0.0F ? -1.0F : 1.0F);
            }
        }

        return maxValue;
    }

    private void keepInsideWalls(MenuPets.Inner_cv innerCv) {
        float f = boundingRadius(innerCv);
        float f1 = this.halfViewWidth(innerCv.pos.z) - f;
        if (innerCv.pos.x > this.vector3f.x + f1) {
            innerCv.pos.x = this.vector3f.x + f1;
            innerCv.vel.x = -Math.abs(innerCv.vel.x) * 0.5F;
            innerCv.spin.z *= -0.5F;
        } else if (innerCv.pos.x < this.vector3f.x - f1) {
            innerCv.pos.x = this.vector3f.x - f1;
            innerCv.vel.x = Math.abs(innerCv.vel.x) * 0.5F;
            innerCv.spin.z *= -0.5F;
        }

        float y = this.topAt(innerCv.pos.z) - f;
        if (innerCv.pos.y > y) {
            innerCv.pos.y = y;
            innerCv.vel.y = Math.min(innerCv.vel.y, 0.0F);
        }
    }

    private static float smoothStep(float var0) {
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private void tickFree(MenuPets.Inner_cv innerCv, float frameDt) {
        innerCv.freeTime += frameDt;
        boolean inWater = innerCv.pos.y < this.plains.waterTop() && this.groundHeight(innerCv.pos.x, innerCv.pos.z) < this.plains.waterTop();
        if (inWater && !innerCv.inWater) {
            this.callbackDm.splashed(innerCv.vel.length());
            innerCv.vel.mul(0.45F);
            innerCv.spin.mul(0.45F);
        }

        innerCv.inWater = inWater;
        if (inWater) {
            innerCv.vel.y -= 1.5999999F * frameDt;
            innerCv.vel.mul((float)Math.exp((double)(-2.5F * frameDt)));
            innerCv.spin.mul((float)Math.exp((double)(-1.8F * frameDt)));
            float f = innerCv.freeTime + innerCv.home.x;
            innerCv.spin.add(MathHelper.sin((double)(f * 1.3F)) * 0.4F * frameDt, 0.0F, MathHelper.cos((double)(f * 1.1F)) * 0.4F * frameDt);
        } else {
            innerCv.vel.y -= 20.0F * frameDt;
            innerCv.vel.mul(1.0F - 0.08F * frameDt);
            innerCv.spin.mul(1.0F - 0.25F * frameDt);
        }

        innerCv.pos.fma(frameDt, innerCv.vel);
        applySpin(innerCv, frameDt);
        this.settleUpright(innerCv, frameDt);
        this.resolveGroundContact(innerCv, frameDt);
        this.keepInsideWalls(innerCv);
        if (innerCv.freeTime >= 30.0F) {
            innerCv.startReturn(3.0F, 6.0F);
        }
    }

    private static float inverseMass(MenuPets.Inner_cv innerCv) {
        return switch (innerCv.state) {
            case HOME -> 0.3F;
            case DROP, HELD -> 0.0F;
            case FREE -> 1.0F;
            case RETURNING -> 0.5F;
        };
    }

    private static Vector3f scaledExtents(MenuPets.Inner_cv innerCv) {
        return new Vector3f(innerCv.extents).mul(innerCv.scale);
    }

    private void tickReturning(MenuPets.Inner_cv innerCv, float frameDt) {
        innerCv.returnTime += frameDt;
        float f = smoothStep(Math.min(1.0F, innerCv.returnTime / innerCv.returnRamp));
        float f1 = 2.0F * (float)Math.sqrt((double)innerCv.stiffness) * Math.max(f, 0.35F);
        float f2 = Math.min(2.5F, Math.abs(innerCv.home.x - innerCv.pos.x) + Math.abs(innerCv.home.z - innerCv.pos.z)) * 0.3F;
        Vector3f vector3f = new Vector3f(innerCv.home).add(0.0F, f2, 0.0F);
        Vector3f vector3f2 = vector3f.sub(innerCv.pos).mul(innerCv.stiffness * f).fma(-f1, innerCv.vel);
        innerCv.vel.fma(frameDt, vector3f2);
        innerCv.pos.fma(frameDt, innerCv.vel);
        float f3 = this.lowestCorner(innerCv);
        if (f3 > 0.0F) {
            innerCv.pos.y += f3;
            innerCv.vel.y = Math.max(innerCv.vel.y, 0.0F);
        }

        innerCv.spin.mul((float)Math.exp((double)(-3.0F * frameDt)));
        applySpin(innerCv, frameDt);
        innerCv.rot.slerp(new Quaternionf(), (1.0F - (float)Math.exp((double)(-3.5F * frameDt))) * f).normalize();
        boolean flag = innerCv.pos.distance(innerCv.home) < 0.02F && innerCv.vel.length() < 0.15F && Math.abs(innerCv.rot.w) > 0.9995F;
        if (flag) {
            innerCv.state = MenuPets.Mode_ch.HOME;
            this.callbackDm.returned();
        }
    }

    private void updateOcclusion() {
        Vector3f vector3f = new Vector3f();

        for (int i = 0; i < this.innerCvs.length; i++) {
            MenuPets.Inner_cv innerCv = this.innerCvs[i];

            for (int j = i + 1; j < COUNT; j++) {
                MenuPets.Inner_cv innerCv2 = this.innerCvs[j];
                float f = inverseMass(innerCv);
                float f1 = inverseMass(innerCv2);
                if (!(f + f1 <= 0.0F) && (innerCv.state == MenuPets.Mode_ch.FREE || innerCv2.state == MenuPets.Mode_ch.FREE)) {
                    float f2 = overlapDepth(
                        innerCv.pos,
                        innerCv.rot,
                        scaledExtents(innerCv),
                        innerCv2.pos,
                        innerCv2.rot,
                        scaledExtents(innerCv2),
                        vector3f
                    );
                    if (f2 > 0.0F) {
                        this.separate(innerCv, f, innerCv2, f1, vector3f, f2);
                    }
                }
            }
        }
    }

    public float screenRight(float z) {
        return this.vector3f.x + this.halfViewWidth(z);
    }

    public float screenLimitX() {
        return this.vector3f.x + (this.vector3f.z - this.frontZ()) * this.floatValue2 * this.floatValue3 - 1.6F;
    }

    public void uploadStage(MainMenuShaderRenderer mainMenuShaderRenderer) {
        mainMenuShaderRenderer.set(81, this.stage.x(), this.stage.halfSpan(), this.stage.z(), this.stage.height());
    }

    public boolean press(float var1, float var2) {
        Vector3f vector3f = this.rayDirection(var1, var2);
        int i = this.petAt(vector3f);
        if (i < 0) {
            return false;
        } else {
            MenuPets.Inner_cv innerCv = this.innerCvs[i];
            float f = this.rayDistance(innerCv, vector3f);
            Vector3f vector3f2 = new Vector3f(vector3f).mul(f).add(this.vector3f);
            this.intValue = i;
            this.floatValue = vector3f2.z;
            this.vector3f2.set(innerCv.pos).sub(vector3f2);
            innerCv.state = MenuPets.Mode_ch.HELD;
            innerCv.vel.zero();
            this.callbackDm.grabbed();
            return true;
        }
    }

    public void upload(MainMenuShaderRenderer mainMenuShaderRenderer) {
        for (int i = 0; i < this.innerCvs.length; i++) {
            MenuPets.Inner_cv innerCv = this.innerCvs[i];
            mainMenuShaderRenderer.set(MainMenuShaderRenderer.SLOT_LETTER_POS + i, innerCv.pos.x, innerCv.pos.y, innerCv.pos.z, innerCv.scale);
            innerCv.rot.get(this.matrix3f);

            for (int j = 0; j < 3; j++) {
                this.matrix3f.getColumn(j, this.vector3f3);
                mainMenuShaderRenderer.set(MainMenuShaderRenderer.SLOT_LETTER_ROT + i * 3 + j, this.vector3f3.x, this.vector3f3.y, this.vector3f3.z, j == 0 ? innerCv.hover : 0.0F);
            }
        }
    }

    private float surfaceHeight(float x, float z) {
        return this.plains.surface(x, z, this.stage);
    }

    private Vector3f rayDirection(float var1, float var2) {
        Vector3f vector3f = new Vector3f(var1 * this.floatValue2 * this.floatValue3, var2 * this.floatValue2, -1.0F).normalize();
        float cos = MathHelper.cos((double)this.floatValue4);
        float sin = MathHelper.sin((double)this.floatValue4);
        return vector3f.set(vector3f.x, vector3f.y * cos - vector3f.z * sin, vector3f.y * sin + vector3f.z * cos);
    }

    @Environment(EnvType.CLIENT)
    public interface Callback_dm {
        void splashed(float velLength);

        void returned();

        void landed(float var1);

        void grabbed();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_cv {
        public final Vector3f home = new Vector3f();
        public final Vector3f pos = new Vector3f();
        public final Vector3f vel = new Vector3f();
        public final Vector3f spin = new Vector3f();
        public final Quaternionf rot = new Quaternionf();
        public final Vector3f extents;
        public MenuPets.Mode_ch state = MenuPets.Mode_ch.HOME;
        public float scale = 1.0F;
        public float hover;
        public float freeTime;
        public boolean inWater;
        public float airTime = 0.08F;
        public float returnTime;
        public float returnRamp;
        public float stiffness;

        public Inner_cv(Vector3f extents) {
            this.extents = extents;
        }

        public void startReturn(float returnRamp, float stiffness) {
            this.state = MenuPets.Mode_ch.RETURNING;
            this.returnTime = 0.0F;
            this.returnRamp = returnRamp;
            this.stiffness = stiffness;
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_ch {
        HOME,
        DROP,
        HELD,
        FREE,
        RETURNING;
    }
}

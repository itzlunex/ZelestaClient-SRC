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
    private MainMenuShaderRenderer.Biome biome = MainMenuShaderRenderer.Biome.PLAINS;
    private int intValue = -1;
    private float floatValue;
    private float floatValue2 = 0.7F;
    private float floatValue3 = 1.7777778F;
    private float floatValue4;
    private MainMenuShaderRenderer.Stage stage = new MainMenuShaderRenderer.Stage(0.0F, 0.0F, 0.0F, 0.0F);
    private float floatValue5;

    public MenuPets(MenuPets.Callback_dm var1) {
        this.callbackDm = var1;

        for (int i = 0; i < this.innerCvs.length; i++) {
            this.innerCvs[i] = new MenuPets.Inner_cv(new Vector3f(FLOAT_VALUES_3[i], 0.82F, 0.2F));
        }
    }

    public void update(float var1, float var2, float var3) {
        if (!(var1 <= 0.0F)) {
            Vector3f vector3fx = this.priv_hpc(var2, var3);
            int i = this.intValue < 0 ? this.priv_cpc(vector3fx) : this.intValue;
            int j = Math.max(1, (int)Math.ceil((double)(var1 * 240.0F)));
            float f = var1 / (float)j;

            for (int k = 0; k < COUNT; k++) {
                MenuPets.Inner_cv menupets$inner_cv = this.innerCvs[k];
                menupets$inner_cv.hover = priv_kpc(menupets$inner_cv.hover, k == i ? 1.0F : 0.0F, var1, 12.0F);
                switch (menupets$inner_cv.state) {
                    case HOME:
                        this.priv_upb(menupets$inner_cv, var1, vector3fx);
                        break;
                    case DROP:
                        this.priv_vpb(menupets$inner_cv, var1);
                        break;
                    case HELD:
                        this.priv_opb(menupets$inner_cv, var1, vector3fx);
                    case FREE:
                    default:
                        break;
                    case RETURNING:
                        this.priv_fpb(menupets$inner_cv, var1);
                }
            }

            for (int l = 0; l < j; l++) {
                for (MenuPets.Inner_cv menupets$inner_cv1 : this.innerCvs) {
                    if (menupets$inner_cv1.state == MenuPets.Mode_ch.FREE) {
                        this.priv_gpb(menupets$inner_cv1, f);
                    }
                }

                this.priv_jpb();
            }
        }
    }

    public void release() {
        if (this.intValue >= 0) {
            MenuPets.Inner_cv menupets$inner_cv = this.innerCvs[this.intValue];
            this.intValue = -1;
            float f = menupets$inner_cv.vel.length();
            if (f > 45.0F) {
                menupets$inner_cv.vel.mul(45.0F / f);
            }

            menupets$inner_cv.state = MenuPets.Mode_ch.FREE;
            menupets$inner_cv.freeTime = 0.0F;
        }
    }

    public void layout(MainMenuShaderRenderer.Biome var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, boolean var9) {
        this.biome = var1;
        this.vector3f.set(var2, var3, var4);
        this.floatValue4 = var5;
        this.floatValue2 = var6;
        this.floatValue3 = var7;
        float f = 14.0F * var6 * var7;
        float f1 = 15.95F;
        float f2 = Math.min(1.7F, f * (1.0F - Math.abs(var8)) * 2.0F * 0.6F / f1);
        float f3 = var2 + var8 * f;
        float f4 = var4 - 14.0F;
        this.floatValue5 = f1 * f2 * 0.5F;
        float f5 = var1.stageHeight(var2, var4);
        float f6 = MathHelper.clamp(var1.stageHeight(f3, f4), f5 - 2.0F, f5 + 2.0F);
        this.stage = new MainMenuShaderRenderer.Stage(f3, this.floatValue5 + 6.5F, f4, f6);
        float f7 = this.priv_spb(f3, f4);

        for (int i = 0; i < this.innerCvs.length; i++) {
            MenuPets.Inner_cv menupets$inner_cv = this.innerCvs[i];
            menupets$inner_cv.scale = f2;
            menupets$inner_cv.home.set(f3 + ((float)i - 6.5F) * 1.15F * f2, f7 + 0.82F * f2, f4);
            if (var9) {
                menupets$inner_cv.pos.set(menupets$inner_cv.home).add(0.0F, 9.0F + (float)i * 0.6F, 0.0F);
                menupets$inner_cv.vel.zero();
                menupets$inner_cv.spin.zero();
                menupets$inner_cv.rot.identity();
                menupets$inner_cv.state = MenuPets.Mode_ch.DROP;
                menupets$inner_cv.returnTime = (float)(-i) * 0.08F;
            } else if (menupets$inner_cv.state == MenuPets.Mode_ch.HOME) {
                menupets$inner_cv.pos.set(menupets$inner_cv.home);
            }
        }
    }

    public MainMenuShaderRenderer.Stage stage() {
        return this.stage;
    }

    public Vector3f[] perches() {
        Vector3f[] avector3f = new Vector3f[COUNT];

        for (int i = 0; i < this.innerCvs.length; i++) {
            MenuPets.Inner_cv menupets$inner_cv = this.innerCvs[i];
            avector3f[i] = new Vector3f(menupets$inner_cv.home)
                .add(FLOAT_VALUES[i] * menupets$inner_cv.scale, FLOAT_VALUES_2[i] * menupets$inner_cv.scale, 0.0F);
        }

        return avector3f;
    }

    public float clearX() {
        MenuPets.Inner_cv menupets$inner_cv = this.innerCvs[6];
        return menupets$inner_cv.home.x + FLOAT_VALUES_3[6] * menupets$inner_cv.scale + 0.55F;
    }

    public Vector3f pointAt(float var1, float var2, float var3) {
        Vector3f vector3fx = this.priv_hpc(var1, var2);
        return vector3fx.mul((var3 - this.vector3f.z) / vector3fx.z).add(this.vector3f);
    }

    public Vector3f playerSpot() {
        float f = Math.max(Math.min(this.stage.x() + this.floatValue5 + 2.2F, this.screenLimitX()), this.clearX() + 0.4F);
        float f1 = this.frontZ();
        return new Vector3f(f, this.priv_spb(f, f1), f1);
    }

    public float frontZ() {
        return this.stage.z() + 0.2F * this.innerCvs[0].scale + 0.55F + 0.3F;
    }

    public boolean anyAway() {
        for (MenuPets.Inner_cv menupets$inner_cv : this.innerCvs) {
            if (menupets$inner_cv.state == MenuPets.Mode_ch.FREE || menupets$inner_cv.state == MenuPets.Mode_ch.HELD) {
                return true;
            }
        }

        return false;
    }

    public void recallAll() {
        for (MenuPets.Inner_cv menupets$inner_cv : this.innerCvs) {
            if (menupets$inner_cv.state != MenuPets.Mode_ch.HOME && menupets$inner_cv.state != MenuPets.Mode_ch.DROP) {
                menupets$inner_cv.startReturn(1.2F, 9.0F);
            }
        }

        this.intValue = -1;
    }

    private void priv_dpb(MenuPets.Inner_cv var1, float var2, MenuPets.Inner_cv var3, float var4, Vector3f var5, float var6) {
        float f = var2 + var4;
        var1.pos.fma(-var6 * var2 / f, var5);
        var3.pos.fma(var6 * var4 / f, var5);
        Vector3f vector3fx = new Vector3f(var3.vel).sub(var1.vel);
        float f1 = vector3fx.dot(var5);
        if (!(f1 >= 0.0F)) {
            if (f1 < -3.0F) {
                this.callbackDm.landed(-f1 * 0.6F);
            }

            float f2 = -1.08F * f1 / f;
            if (var1.state == MenuPets.Mode_ch.FREE) {
                var1.vel.fma(-f2 * var2, var5);
                var1.spin.mul(0.9F);
            }

            if (var3.state == MenuPets.Mode_ch.FREE) {
                var3.vel.fma(f2 * var4, var5);
                var3.spin.mul(0.9F);
            }
        }
    }

    private static void priv_ipb(MenuPets.Inner_cv var0, int var1, Vector3f var2) {
        var2.set(
                (var1 & 1) == 0 ? -var0.extents.x : var0.extents.x,
                (var1 & 2) == 0 ? -var0.extents.y : var0.extents.y,
                (var1 & 4) == 0 ? -var0.extents.z : var0.extents.z
            )
            .mul(var0.scale);
        var0.rot.transform(var2);
    }

    private float priv_epb(MenuPets.Inner_cv var1) {
        float f = 0.0F;
        Vector3f vector3fx = new Vector3f();

        for (int i = 0; i < 8; i++) {
            priv_ipb(var1, i, vector3fx);
            f = Math.max(f, this.priv_xpb(var1.pos.x + vector3fx.x, var1.pos.z + vector3fx.z) - (var1.pos.y + vector3fx.y));
        }

        return f;
    }

    private float priv_xpb(float var1, float var2) {
        return this.biome.ground(var1, var2, this.stage);
    }

    private static Vector3f[] priv_zpb(Quaternionf var0) {
        return new Vector3f[]{
            var0.transform(new Vector3f(1.0F, 0.0F, 0.0F)), var0.transform(new Vector3f(0.0F, 1.0F, 0.0F)), var0.transform(new Vector3f(0.0F, 0.0F, 1.0F))
        };
    }

    private static float priv_rpb(Vector3f[] var0, Vector3f var1, Vector3f var2) {
        return Math.abs(var0[0].dot(var2)) * var1.x + Math.abs(var0[1].dot(var2)) * var1.y + Math.abs(var0[2].dot(var2)) * var1.z;
    }

    private static float priv_bbpb(MenuPets.Inner_cv var0) {
        return Math.max(var0.extents.x, var0.extents.y) * var0.scale + 0.15F;
    }

    private float priv_apc(float var1) {
        return (this.vector3f.z - var1) * this.floatValue2 * this.floatValue3;
    }

    private static void priv_tpc(MenuPets.Inner_cv var0, float var1) {
        float f = var0.spin.length();
        if (!(f < 1.0E-5F)) {
            Quaternionf quaternionf = new Quaternionf().rotationAxis(f * var1, var0.spin.x / f, var0.spin.y / f, var0.spin.z / f);
            var0.rot.premul(quaternionf).normalize();
        }
    }

    private float priv_bpc(float var1) {
        return this.vector3f.y + (this.vector3f.z - var1) * (float)Math.tan(Math.atan((double)this.floatValue2) + (double)this.floatValue4);
    }

    public float screenLeft(float var1) {
        return this.vector3f.x - this.priv_apc(var1);
    }

    private boolean priv_wpb(MenuPets.Inner_cv var1, Vector3f var2, boolean var3) {
        Vector3f vector3fx = new Vector3f(var1.spin).cross(var2).add(var1.vel);
        float f = vector3fx.y;
        if (f >= 0.0F) {
            return false;
        } else {
            boolean flag = var3 && f < -2.5F;
            if (flag) {
                this.callbackDm.landed(-f);
            }

            Vector3f vector3f1 = new Vector3f(0.0F, 1.0F, 0.0F);
            float f1 = -1.35F * f / this.priv_mpb(var1, var2, vector3f1);
            this.priv_lpb(var1, var2, vector3f1.mul(f1));
            Vector3f vector3f2x = new Vector3f(var1.spin).cross(var2).add(var1.vel);
            vector3f2x.y = 0.0F;
            float f2 = vector3f2x.length();
            if (f2 > 1.0E-4F) {
                Vector3f vector3f3x = vector3f2x.div(f2);
                float f3 = MathHelper.clamp(f2 / this.priv_mpb(var1, var2, vector3f3x), 0.0F, 0.6F * f1);
                this.priv_lpb(var1, var2, vector3f3x.mul(-f3));
            }

            return flag;
        }
    }

    private void priv_ppb(MenuPets.Inner_cv var1, float var2) {
        float f = 0.0F;
        Vector3f vector3fx = new Vector3f();
        boolean flag = var1.airTime >= 0.08F;

        for (int i = 0; i < 8; i++) {
            priv_ipb(var1, i, vector3fx);
            float f1 = this.priv_xpb(var1.pos.x + vector3fx.x, var1.pos.z + vector3fx.z) - (var1.pos.y + vector3fx.y);
            if (f1 > 0.0F) {
                f = Math.max(f, f1);
                if (this.priv_wpb(var1, vector3fx, flag)) {
                    flag = false;
                }
            }
        }

        var1.airTime = f > 0.0F ? 0.0F : var1.airTime + var2;
        if (f > 0.0F) {
            var1.pos.y += f;
            if (var1.vel.lengthSquared() < 0.05F && var1.spin.lengthSquared() < 0.05F) {
                var1.vel.mul(1.0F - Math.min(1.0F, 6.0F * var2));
                var1.spin.mul(1.0F - Math.min(1.0F, 6.0F * var2));
            }
        }
    }

    private void priv_ypb(MenuPets.Inner_cv var1, float var2) {
        float f = 1.0F - (float)Math.exp((double)(-10.0F * var2));
        var1.vel.z *= 1.0F - f;
        var1.pos.z = MathHelper.clamp(MathHelper.lerp(f, var1.pos.z, var1.home.z), var1.home.z - 0.3F, var1.home.z + 0.3F);
        float f1 = (float)Math.exp((double)(-12.0F * var2));
        var1.spin.x *= f1;
        var1.spin.y *= f1;
        float f2 = (float)Math.sqrt((double)(var1.rot.z * var1.rot.z + var1.rot.w * var1.rot.w));
        Quaternionf quaternionf = f2 > 1.0E-4F ? new Quaternionf(0.0F, 0.0F, var1.rot.z / f2, var1.rot.w / f2) : new Quaternionf();
        var1.rot.slerp(quaternionf, 1.0F - f1).normalize();
    }

    private float priv_mpb(MenuPets.Inner_cv var1, Vector3f var2, Vector3f var3) {
        Vector3f vector3fx = this.priv_npb(var1, new Vector3f(var2).cross(var3)).cross(var2);
        return 1.0F + var3.dot(vector3fx);
    }

    private void priv_lpb(MenuPets.Inner_cv var1, Vector3f var2, Vector3f var3) {
        var1.vel.add(var3);
        var1.spin.add(this.priv_npb(var1, new Vector3f(var2).cross(var3)));
    }

    public float screenTop(float var1) {
        return this.priv_bpc(var1);
    }

    private Vector3f priv_npb(MenuPets.Inner_cv var1, Vector3f var2) {
        Vector3f vector3fx = new Quaternionf(var1.rot).conjugate().transform(new Vector3f(var2));
        float f = var1.scale * var1.scale;
        float f1 = var1.extents.x * 2.0F;
        float f2 = var1.extents.y * 2.0F;
        float f3 = var1.extents.z * 2.0F;
        vector3fx.x /= (f2 * f2 + f3 * f3) * f / 12.0F;
        vector3fx.y /= (f1 * f1 + f3 * f3) * f / 12.0F;
        vector3fx.z /= (f1 * f1 + f2 * f2) * f / 12.0F;
        return var1.rot.transform(vector3fx);
    }

    public boolean settled() {
        for (MenuPets.Inner_cv menupets$inner_cv : this.innerCvs) {
            if (menupets$inner_cv.state != MenuPets.Mode_ch.HOME) {
                return false;
            }
        }

        return true;
    }

    public boolean threat(Vector3f var1, float var2, Vector3f var3, Vector3f var4) {
        float f = var2;
        boolean flag = false;

        for (MenuPets.Inner_cv menupets$inner_cv : this.innerCvs) {
            if (menupets$inner_cv.state == MenuPets.Mode_ch.FREE || menupets$inner_cv.state == MenuPets.Mode_ch.HELD) {
                float f1 = menupets$inner_cv.pos.distance(var1);
                if (f1 < f) {
                    f = f1;
                    var3.set(menupets$inner_cv.pos);
                    var4.set(menupets$inner_cv.vel);
                    flag = true;
                }
            }
        }

        return flag;
    }

    private int priv_cpc(Vector3f var1) {
        int i = -1;
        float f = Float.MAX_VALUE;

        for (int j = 0; j < COUNT; j++) {
            float f1 = this.priv_jpc(this.innerCvs[j], var1);
            if (f1 > 0.0F && f1 < f) {
                f = f1;
                i = j;
            }
        }

        return i;
    }

    private float priv_jpc(MenuPets.Inner_cv var1, Vector3f var2) {
        Quaternionf quaternionf = new Quaternionf(var1.rot).conjugate();
        Vector3f vector3fx = quaternionf.transform(new Vector3f(this.vector3f).sub(var1.pos));
        Vector3f vector3f1 = quaternionf.transform(new Vector3f(var2));
        float f = -Float.MAX_VALUE;
        float f1 = Float.MAX_VALUE;

        for (int i = 0; i < 3; i++) {
            float f2 = vector3fx.get(i);
            float f3 = vector3f1.get(i);
            float f4 = var1.extents.get(i) * var1.scale * (i == 2 ? 1.6F : 1.0F);
            if (Math.abs(f3) < 1.0E-6F) {
                if (Math.abs(f2) > f4) {
                    return -1.0F;
                }
            } else {
                float f5 = (-f4 - f2) / f3;
                float f6 = (f4 - f2) / f3;
                f = Math.max(f, Math.min(f5, f6));
                f1 = Math.min(f1, Math.max(f5, f6));
            }
        }

        return f <= f1 && f1 > 0.0F ? Math.max(f, 0.0F) : -1.0F;
    }

    public float surfaceAt(float var1, float var2) {
        return this.priv_spb(var1, var2);
    }

    private void priv_vpb(MenuPets.Inner_cv var1, float var2) {
        var1.returnTime += var2;
        if (!(var1.returnTime < 0.0F)) {
            var1.vel.y -= 20.0F * var2;
            var1.pos.y = var1.pos.y + var1.vel.y * var2;
            if (!(var1.pos.y > var1.home.y)) {
                var1.pos.y = var1.home.y;
                if (var1.vel.y < -2.0F) {
                    this.callbackDm.landed(-var1.vel.y);
                    var1.vel.y = -var1.vel.y * 0.35F;
                } else {
                    var1.vel.zero();
                    var1.state = MenuPets.Mode_ch.HOME;
                }
            }
        }
    }

    private void priv_opb(MenuPets.Inner_cv var1, float var2, Vector3f var3) {
        float f = (this.floatValue - this.vector3f.z) / var3.z;
        Vector3f vector3fx = new Vector3f(var3).mul(f).add(this.vector3f).add(this.vector3f2);
        float f1 = priv_bbpb(var1);
        float f2 = this.priv_apc(vector3fx.z) - f1;
        vector3fx.x = MathHelper.clamp(vector3fx.x, this.vector3f.x - f2, this.vector3f.x + f2);
        vector3fx.y = Math.min(vector3fx.y, this.priv_bpc(vector3fx.z) - f1);
        vector3fx.y = Math.max(vector3fx.y, this.priv_spb(vector3fx.x, vector3fx.z) + 0.82F * var1.scale);
        Vector3f vector3f1 = new Vector3f(var1.pos);
        var1.pos.lerp(vector3fx, 1.0F - (float)Math.exp((double)(-24.0F * var2)));
        Vector3f vector3f2x = new Vector3f(var1.pos).sub(vector3f1).div(var2);
        var1.vel.lerp(vector3f2x, 1.0F - (float)Math.exp((double)(-18.0F * var2)));
        Vector3f vector3f3x = new Vector3f(0.0F, 0.0F, -var1.vel.x * 0.22F);
        var1.spin.lerp(vector3f3x, 1.0F - (float)Math.exp((double)(-8.0F * var2)));
        priv_tpc(var1, var2);
        var1.rot.slerp(new Quaternionf(), 1.0F - (float)Math.exp((double)(-2.5F * var2))).normalize();
    }

    private static float priv_kpc(float var0, float var1, float var2, float var3) {
        return var0 + (var1 - var0) * (1.0F - (float)Math.exp((double)(-var3 * var2)));
    }

    private void priv_upb(MenuPets.Inner_cv var1, float var2, Vector3f var3) {
        var1.pos.lerp(var1.home, 1.0F - (float)Math.exp((double)(-12.0F * var2)));
        float f = (var1.home.z - this.vector3f.z) / var3.z;
        float f1 = this.vector3f.x + var3.x * f;
        float f2 = MathHelper.clamp((f1 - var1.home.x) * 0.035F, -0.3F, 0.3F);
        Quaternionf quaternionf = new Quaternionf().rotationY(f2);
        var1.rot.slerp(quaternionf, 1.0F - (float)Math.exp((double)(-5.0F * var2))).normalize();
        var1.spin.zero();
        var1.vel.zero();
    }

    private static float priv_qpb(Vector3f var0, Quaternionf var1, Vector3f var2, Vector3f var3, Quaternionf var4, Vector3f var5, Vector3f var6) {
        Vector3f[] avector3f = priv_zpb(var1);
        Vector3f[] avector3f1 = priv_zpb(var4);
        Vector3f vector3fx = new Vector3f(var3).sub(var0);
        float f = Float.MAX_VALUE;
        Vector3f vector3f1 = new Vector3f();

        for (int i = 0; i < 15; i++) {
            if (i < 3) {
                vector3f1.set(avector3f[i]);
            } else if (i < 6) {
                vector3f1.set(avector3f1[i - 3]);
            } else {
                avector3f[(i - 6) / 3].cross(avector3f1[(i - 6) % 3], vector3f1);
                if (vector3f1.lengthSquared() < 1.0E-6F) {
                    continue;
                }

                vector3f1.normalize();
            }

            float f1 = vector3fx.dot(vector3f1);
            float f2 = priv_rpb(avector3f, var2, vector3f1) + priv_rpb(avector3f1, var5, vector3f1);
            float f3 = f2 - Math.abs(f1);
            if (f3 <= 0.0F) {
                return 0.0F;
            }

            if (f3 < f) {
                f = f3;
                var6.set(vector3f1).mul(f1 < 0.0F ? -1.0F : 1.0F);
            }
        }

        return f;
    }

    private void priv_aapb(MenuPets.Inner_cv var1) {
        float f = priv_bbpb(var1);
        float f1 = this.priv_apc(var1.pos.z) - f;
        if (var1.pos.x > this.vector3f.x + f1) {
            var1.pos.x = this.vector3f.x + f1;
            var1.vel.x = -Math.abs(var1.vel.x) * 0.5F;
            var1.spin.z *= -0.5F;
        } else if (var1.pos.x < this.vector3f.x - f1) {
            var1.pos.x = this.vector3f.x - f1;
            var1.vel.x = Math.abs(var1.vel.x) * 0.5F;
            var1.spin.z *= -0.5F;
        }

        float f2 = this.priv_bpc(var1.pos.z) - f;
        if (var1.pos.y > f2) {
            var1.pos.y = f2;
            var1.vel.y = Math.min(var1.vel.y, 0.0F);
        }
    }

    private static float priv_dpc(float var0) {
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private void priv_gpb(MenuPets.Inner_cv var1, float var2) {
        var1.freeTime += var2;
        boolean flag = var1.pos.y < this.biome.waterTop() && this.priv_xpb(var1.pos.x, var1.pos.z) < this.biome.waterTop();
        if (flag && !var1.inWater) {
            this.callbackDm.splashed(var1.vel.length());
            var1.vel.mul(0.45F);
            var1.spin.mul(0.45F);
        }

        var1.inWater = flag;
        if (flag) {
            var1.vel.y -= 1.5999999F * var2;
            var1.vel.mul((float)Math.exp((double)(-2.5F * var2)));
            var1.spin.mul((float)Math.exp((double)(-1.8F * var2)));
            float f = var1.freeTime + var1.home.x;
            var1.spin.add(MathHelper.sin((double)(f * 1.3F)) * 0.4F * var2, 0.0F, MathHelper.cos((double)(f * 1.1F)) * 0.4F * var2);
        } else {
            var1.vel.y -= 20.0F * var2;
            var1.vel.mul(1.0F - 0.08F * var2);
            var1.spin.mul(1.0F - 0.25F * var2);
        }

        var1.pos.fma(var2, var1.vel);
        priv_tpc(var1, var2);
        this.priv_ypb(var1, var2);
        this.priv_ppb(var1, var2);
        this.priv_aapb(var1);
        if (var1.freeTime >= 30.0F) {
            var1.startReturn(3.0F, 6.0F);
        }
    }

    private static float priv_hpb(MenuPets.Inner_cv var0) {
        return switch (var0.state) {
            case HOME -> 0.3F;
            case DROP, HELD -> 0.0F;
            case FREE -> 1.0F;
            case RETURNING -> 0.5F;
        };
    }

    private static Vector3f priv_kpb(MenuPets.Inner_cv var0) {
        return new Vector3f(var0.extents).mul(var0.scale);
    }

    private void priv_fpb(MenuPets.Inner_cv var1, float var2) {
        var1.returnTime += var2;
        float f = priv_dpc(Math.min(1.0F, var1.returnTime / var1.returnRamp));
        float f1 = 2.0F * (float)Math.sqrt((double)var1.stiffness) * Math.max(f, 0.35F);
        float f2 = Math.min(2.5F, Math.abs(var1.home.x - var1.pos.x) + Math.abs(var1.home.z - var1.pos.z)) * 0.3F;
        Vector3f vector3fx = new Vector3f(var1.home).add(0.0F, f2, 0.0F);
        Vector3f vector3f1 = vector3fx.sub(var1.pos).mul(var1.stiffness * f).fma(-f1, var1.vel);
        var1.vel.fma(var2, vector3f1);
        var1.pos.fma(var2, var1.vel);
        float f3 = this.priv_epb(var1);
        if (f3 > 0.0F) {
            var1.pos.y += f3;
            var1.vel.y = Math.max(var1.vel.y, 0.0F);
        }

        var1.spin.mul((float)Math.exp((double)(-3.0F * var2)));
        priv_tpc(var1, var2);
        var1.rot.slerp(new Quaternionf(), (1.0F - (float)Math.exp((double)(-3.5F * var2))) * f).normalize();
        boolean flag = var1.pos.distance(var1.home) < 0.02F && var1.vel.length() < 0.15F && Math.abs(var1.rot.w) > 0.9995F;
        if (flag) {
            var1.state = MenuPets.Mode_ch.HOME;
            this.callbackDm.returned();
        }
    }

    private void priv_jpb() {
        Vector3f vector3fx = new Vector3f();

        for (int i = 0; i < this.innerCvs.length; i++) {
            MenuPets.Inner_cv menupets$inner_cv = this.innerCvs[i];

            for (int j = i + 1; j < COUNT; j++) {
                MenuPets.Inner_cv menupets$inner_cv1 = this.innerCvs[j];
                float f = priv_hpb(menupets$inner_cv);
                float f1 = priv_hpb(menupets$inner_cv1);
                if (!(f + f1 <= 0.0F) && (menupets$inner_cv.state == MenuPets.Mode_ch.FREE || menupets$inner_cv1.state == MenuPets.Mode_ch.FREE)) {
                    float f2 = priv_qpb(
                        menupets$inner_cv.pos,
                        menupets$inner_cv.rot,
                        priv_kpb(menupets$inner_cv),
                        menupets$inner_cv1.pos,
                        menupets$inner_cv1.rot,
                        priv_kpb(menupets$inner_cv1),
                        vector3fx
                    );
                    if (f2 > 0.0F) {
                        this.priv_dpb(menupets$inner_cv, f, menupets$inner_cv1, f1, vector3fx, f2);
                    }
                }
            }
        }
    }

    public float screenRight(float var1) {
        return this.vector3f.x + this.priv_apc(var1);
    }

    public float screenLimitX() {
        return this.vector3f.x + (this.vector3f.z - this.frontZ()) * this.floatValue2 * this.floatValue3 - 1.6F;
    }

    public void uploadStage(MainMenuShaderRenderer var1) {
        var1.set(81, this.stage.x(), this.stage.halfSpan(), this.stage.z(), this.stage.height());
    }

    public boolean press(float var1, float var2) {
        Vector3f vector3fx = this.priv_hpc(var1, var2);
        int i = this.priv_cpc(vector3fx);
        if (i < 0) {
            return false;
        } else {
            MenuPets.Inner_cv menupets$inner_cv = this.innerCvs[i];
            float f = this.priv_jpc(menupets$inner_cv, vector3fx);
            Vector3f vector3f1 = new Vector3f(vector3fx).mul(f).add(this.vector3f);
            this.intValue = i;
            this.floatValue = vector3f1.z;
            this.vector3f2.set(menupets$inner_cv.pos).sub(vector3f1);
            menupets$inner_cv.state = MenuPets.Mode_ch.HELD;
            menupets$inner_cv.vel.zero();
            this.callbackDm.grabbed();
            return true;
        }
    }

    public void upload(MainMenuShaderRenderer var1) {
        for (int i = 0; i < this.innerCvs.length; i++) {
            MenuPets.Inner_cv menupets$inner_cv = this.innerCvs[i];
            var1.set(MainMenuShaderRenderer.SLOT_LETTER_POS + i, menupets$inner_cv.pos.x, menupets$inner_cv.pos.y, menupets$inner_cv.pos.z, menupets$inner_cv.scale);
            menupets$inner_cv.rot.get(this.matrix3f);

            for (int j = 0; j < 3; j++) {
                this.matrix3f.getColumn(j, this.vector3f3);
                var1.set(MainMenuShaderRenderer.SLOT_LETTER_ROT + i * 3 + j, this.vector3f3.x, this.vector3f3.y, this.vector3f3.z, j == 0 ? menupets$inner_cv.hover : 0.0F);
            }
        }
    }

    private float priv_spb(float var1, float var2) {
        return this.biome.surface(var1, var2, this.stage);
    }

    private Vector3f priv_hpc(float var1, float var2) {
        Vector3f vector3fx = new Vector3f(var1 * this.floatValue2 * this.floatValue3, var2 * this.floatValue2, -1.0F).normalize();
        float f = MathHelper.cos((double)this.floatValue4);
        float f1 = MathHelper.sin((double)this.floatValue4);
        return vector3fx.set(vector3fx.x, vector3fx.y * f - vector3fx.z * f1, vector3fx.y * f1 + vector3fx.z * f);
    }

    @Environment(EnvType.CLIENT)
    public interface Callback_dm {
        void splashed(float var1);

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

        public Inner_cv(Vector3f var1) {
            this.extents = var1;
        }

        public void startReturn(float var1, float var2) {
            this.state = MenuPets.Mode_ch.RETURNING;
            this.returnTime = 0.0F;
            this.returnRamp = var1;
            this.stiffness = var2;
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

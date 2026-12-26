package zelesta.topka.other.screen;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.topka.other.utils.render.MainMenuShaderRenderer;

@Environment(EnvType.CLIENT)
public final class MenuPetPhysics {
    private static final float FLOAT_VALUE = 0.07F;
    private static final float FLOAT_VALUE_2 = (float) (Math.PI * 2);
    private static final float FLOAT_VALUE_3 = 30.0F;
    private static final float FLOAT_VALUE_4 = 3.5F;
    private static final float FLOAT_VALUE_5 = 2.0F;
    private static final float FLOAT_VALUE_6 = 3.2F;
    private static final float FLOAT_VALUE_7 = 5.5F;
    private static final float FLOAT_VALUE_8 = 0.2F;
    private static final float FLOAT_VALUE_9 = 1.9F;
    private static final float FLOAT_VALUE_10 = 0.008333334F;
    private static final float FLOAT_VALUE_11 = 420.0F;
    private static final float FLOAT_VALUE_12 = 0.42F;
    private static final float FLOAT_VALUE_13 = 380.0F;
    private static final float FLOAT_VALUE_14 = 0.3F;
    private static final float FLOAT_VALUE_15 = 120.0F;
    private static final float FLOAT_VALUE_16 = 0.55F;
    private static final float FLOAT_VALUE_17 = 90.0F;
    private static final float FLOAT_VALUE_18 = 0.45F;
    private static final float FLOAT_VALUE_19 = 160.0F;
    private static final float FLOAT_VALUE_20 = 0.22F;
    private static final float FLOAT_VALUE_21 = 40.0F;
    private static final float FLOAT_VALUE_22 = 0.9F;
    private static final float FLOAT_VALUE_23 = 12.0F;
    private static final float FLOAT_VALUE_24 = 0.5F;
    private static final float FLOAT_VALUE_25 = 6.5F;
    private static final float FLOAT_VALUE_26 = 1.5F;
    private static final float FLOAT_VALUE_27 = 0.22F;
    private static final float FLOAT_VALUE_28 = 24.0F;
    private static final float FLOAT_VALUE_29 = 1.2F;
    private static final float FLOAT_VALUE_30 = 1.5F;
    private static final float FLOAT_VALUE_31 = 0.18F;
    private static final float FLOAT_VALUE_32 = 5.0F;
    private static final float FLOAT_VALUE_33 = 1.5F;
    private static final float FLOAT_VALUE_34 = 2.35F;
    private static final float FLOAT_VALUE_35 = 20.0F;
    private static final float FLOAT_VALUE_36 = 1.2F;
    private static final float FLOAT_VALUE_37 = 2.2F;
    private static final float FLOAT_VALUE_38 = (float)Math.toRadians(40.0);
    private static final float FLOAT_VALUE_39 = 60.0F;
    private static final float FLOAT_VALUE_40 = 2.0F;
    private static final float FLOAT_VALUE_41 = 3.5F;
    private static final float FLOAT_VALUE_42 = 2.5F;
    private static final float FLOAT_VALUE_43 = 2.0F;
    private static final float FLOAT_VALUE_44 = 0.3F;
    private static final float FLOAT_VALUE_45 = 0.35F;
    private static final float FLOAT_VALUE_46 = 0.25F;
    private static final float FLOAT_VALUE_47 = 0.84000003F;
    private static final float FLOAT_VALUE_48 = 1.4F;
    private static final float FLOAT_VALUE_49 = 1.2F;
    private static final float FLOAT_VALUE_50 = 0.6F;
    private static final float FLOAT_VALUE_51 = 10.0F;
    private static final float FLOAT_VALUE_52 = 8.0F;
    private static final float FLOAT_VALUE_53 = 0.25F;
    private static final float FLOAT_VALUE_54 = 0.25F;
    private static final float FLOAT_VALUE_55 = 14.0F;
    private static final int INT_VALUE = 0;
    private static final int INT_VALUE_2 = 1;
    private static final int INT_VALUE_3 = 2;
    private static final int INT_VALUE_4 = 3;
    private static final int INT_VALUE_5 = 4;
    private static final int INT_VALUE_6 = 5;
    private static final int INT_VALUE_7 = 6;
    private static final int INT_VALUE_8 = 7;
    private static final int INT_VALUE_9 = 8;
    private static final int INT_VALUE_10 = 9;
    private static final int INT_VALUE_11 = 10;
    private static final int INT_VALUE_12 = 11;
    private static final int INT_VALUE_13 = 12;
    private static final int INT_VALUE_14 = 13;
    private static final int INT_VALUE_15 = 14;
    private static final int INT_VALUE_16 = 15;
    private static final int INT_VALUE_17 = 16;
    private static final int INT_VALUE_18 = 12;
    private static final float FLOAT_VALUE_56 = 6.0F;
    private static final float FLOAT_VALUE_57 = 5.5F;
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.84000003F, 0.0F);
    private static final Vector3f[] VECTOR3FS = priv_upn();
    private static final float[][] FLOAT_VALUES = new float[][]{
        {4.0F, 0.0F, 8.0F, 4.0F},
        new float[0],
        {4.0F, -0.5F, 6.0F, 2.0F},
        {2.0F, -4.5F, 2.0F, 2.0F},
        {2.0F, -4.5F, 2.0F, 2.0F},
        {2.0F, -6.5F, 0.0F, 2.0F},
        {2.0F, -6.5F, 0.0F, 2.0F},
        {4.0F, 0.0F, 6.5F, 2.0F},
        {2.0F, -6.0F, 0.5F, 2.0F},
        {2.0F, -6.0F, 0.5F, 2.0F},
        {2.0F, -6.0F, 0.5F, 2.0F},
        {2.0F, -6.0F, 0.5F, 2.0F}
    };
    private final Random random = new Random();
    private final MenuPets menuPets;
    private final Quaternionf quaternionf = new Quaternionf();
    private final Quaternionf quaternionf2 = new Quaternionf();
    private final Quaternionf quaternionf3 = new Quaternionf();
    private final Quaternionf quaternionf4 = new Quaternionf();
    private final float[] floatValues = new float[16];
    private final boolean[] flags = new boolean[16];
    private final Vector3f vector3f = new Vector3f();
    private final Vector3f feet = new Vector3f();
    private final Vector3f vector3f2 = new Vector3f();
    private final Vector3f vector3f3 = new Vector3f();
    private final Vector3f vector3f4 = new Vector3f();
    private final Vector3f vector3f5 = new Vector3f();
    private final Vector3f vector3f6 = new Vector3f();
    private final Vector3f vector3f7 = new Vector3f();
    private final Vector3f vector3f8 = new Vector3f();
    private final Vector3f vector3f9 = new Vector3f();
    private final Vector3f vector3f10 = new Vector3f();
    private final Quaternionf[] quaternionfs = new Quaternionf[12];
    private final Quaternionf[] quaternionfs2 = new Quaternionf[12];
    private final Vector3f[] vector3fs = new Vector3f[12];
    private final Matrix3f matrix3f = new Matrix3f();
    private final Vector3f vector3f11 = new Vector3f();
    private final float[] floatValues2 = new float[16];
    private final float[] floatValues3 = new float[16];
    private final Deque<MenuPetPhysics.Data_bv> deque = new ArrayDeque<>();
    private MenuPetPhysics.Mode_bu modeBu = MenuPetPhysics.Mode_bu.NORMAL;
    private MenuPetPhysics.Data_bv dataBv;
    private boolean flag;
    private boolean flag2 = true;
    private MenuPetPhysics.Mode_cb modeCb;
    private float floatValue;
    private float floatValue2;
    private float floatValue3 = 3.0F;
    private float floatValue4;
    private float floatValue5;
    private float floatValue6;
    private float floatValue7;
    private float floatValue8;
    private float floatValue9;
    private float floatValue10;
    private float floatValue11;
    private float floatValue12;
    private float floatValue13;
    private float floatValue14;
    private float floatValue15;
    private float floatValue16;
    private float floatValue17;
    private float floatValue18;
    private float floatValue19;
    private boolean flag3;
    private float floatValue20;
    private float floatValue21;
    private float floatValue22;
    private float floatValue23;
    private float floatValue24;
    private boolean flag4;
    private float floatValue25;
    private final Vector3f vector3f12 = new Vector3f();
    private final float[] floatValues4 = new float[16];
    private final Vector3f vector3f13 = new Vector3f();
    private final Vector3f vector3f14 = new Vector3f();
    private final Vector3f vector3f15 = new Vector3f();
    private float floatValue26;
    private float floatValue27;
    private float floatValue28;
    private float floatValue29;
    private float floatValue30;
    private float floatValue31;
    private float floatValue32;
    private float floatValue33;
    private float floatValue34 = 3.0F;
    private float floatValue35;
    private float floatValue36;
    private float floatValue37;
    private boolean flag5;
    private float floatValue38;
    private float floatValue39;
    private float floatValue40;
    private float floatValue41;
    private float floatValue42;
    private float floatValue43;
    private MenuPetPhysics.Mode_cx modeCx = MenuPetPhysics.Mode_cx.BACK;
    private float floatValue44;
    private float floatValue45;
    private float floatValue46;
    private boolean flag6;
    private float floatValue47;
    private float floatValue48;
    private float floatValue49;
    private float floatValue50;
    private float floatValue51;
    private float floatValue52 = -1.0F;
    private boolean flag7;
    private float floatValue53 = 24.0F;
    private float floatValue54;
    private float floatValue55;
    private float floatValue56;
    private boolean flag8;
    private float floatValue57;
    private float floatValue58;
    private float floatValue59;
    private float floatValue60;
    private boolean flag9;
    private float floatValue61;
    private final Vector3f vector3f16 = new Vector3f();
    private final Vector3f vector3f17 = new Vector3f();

    public void place(Vector3f var1, float var2, float var3, float var4) {
        this.vector3f.set(var1);
        this.feet.set(var1);
        this.floatValue5 = var2;
        this.floatValue6 = var3;
        this.floatValue7 = var4;
        this.modeBu = MenuPetPhysics.Mode_bu.NORMAL;
        this.deque.clear();
        this.dataBv = null;
        this.flag = false;
        this.flag5 = false;
        this.floatValue38 = 0.0F;
        this.floatValue22 = 0.0F;
        this.floatValue8 = 0.0F;
        this.floatValue9 = 0.0F;
        this.floatValue10 = 0.0F;
        this.floatValue2 = 0.0F;
        this.floatValue3 = Math.min(this.floatValue3, 3.0F);
    }

    public MenuPetPhysics(MenuPets var1) {
        this.menuPets = var1;

        for (int i = 0; i < 12; i++) {
            this.quaternionfs[i] = new Quaternionf();
            this.quaternionfs2[i] = new Quaternionf();
            this.vector3fs[i] = new Vector3f();
        }
    }

    public void update(float var1, Vector3f var2, Vector3f[] var3) {
        this.floatValue4 += var1;
        if (this.flag4) {
            this.floatValue25 += var1;
            if (this.floatValue25 >= 0.25F) {
                Vector3f vector3fx = new Vector3f(this.vector3f7);
                this.priv_qpm(this.vector3f12);
                this.vector3f7.set(vector3fx);
            }
        }

        this.floatValue22 = this.floatValue22 < 0.001F ? 0.0F : this.floatValue22 * (float)Math.exp((double)(-10.0F * var1));
        this.floatValue59 = Math.max(0.0F, this.floatValue59 - var1 / 0.5F);
        this.vector3f2.set(var2);
        this.floatValue15 = 0.0F;
        this.floatValue16 = 0.0F;
        this.floatValue17 = 0.0F;
        this.floatValue18 = 0.0F;
        this.floatValue19 = 0.0F;
        this.flag3 = this.modeBu == MenuPetPhysics.Mode_bu.NORMAL;
        this.priv_ipm();
        switch (this.modeBu) {
            case NORMAL:
                this.priv_opm(var1, var3);
                break;
            case HELD:
                this.priv_gpm(var1);
                break;
            case FALL:
                this.priv_npm(var1);
                break;
            case KNOCKED:
                this.priv_aapm(var1);
        }

        this.priv_epm(var1);
        this.priv_epn(var1);
        if (this.modeBu == MenuPetPhysics.Mode_bu.HELD) {
            this.priv_lpm();
        }

        if (this.modeBu == MenuPetPhysics.Mode_bu.KNOCKED) {
            this.vector3f4.y = this.vector3f4.y + this.priv_vpn();
        }

        if (this.modeBu != MenuPetPhysics.Mode_bu.NORMAL) {
            this.floatValue14 = 0.0F;
            this.floatValue26 = 0.0F;
            this.feet.set(this.vector3f4).sub(VECTOR3F);
            if (var1 > 0.0F) {
                this.vector3f5
                    .lerp(
                        new Vector3f(this.vector3f4).sub(this.vector3f6).div(var1),
                        this.modeBu == MenuPetPhysics.Mode_bu.HELD ? 1.0F - (float)Math.exp((double)(-20.0F * var1)) : 1.0F
                    );
            }

            this.vector3f6.set(this.vector3f4);
        }
    }

    public void release() {
        if (this.flag4) {
            this.flag4 = false;
            this.priv_zpm();
        } else if (this.modeBu == MenuPetPhysics.Mode_bu.HELD) {
            float f = this.vector3f5.length();
            if (f > 14.0F) {
                this.vector3f5.mul(14.0F / f);
            }

            this.vector3f5.z = 0.0F;
            float f1 = this.vector3f4.y - 0.84000003F - this.priv_fpm(this.vector3f4.x, this.vector3f4.z);
            if (this.floatValue38 < 0.5F && f1 < 0.9F && this.vector3f5.length() < 4.0F) {
                this.priv_rpm(f1);
            } else {
                this.modeBu = MenuPetPhysics.Mode_bu.FALL;
                this.floatValue60 = 0.0F;
                this.floatValue43 = MathHelper.clamp(this.floatValue40 * 0.4F * this.floatValue38, -2.0F, 2.0F);
            }
        }
    }

    private void priv_zpm() {
        if (this.modeBu == MenuPetPhysics.Mode_bu.NORMAL && !this.flag) {
            if (this.dataBv != null && this.dataBv.kind() == MenuPetPhysics.Kind.WALK) {
                this.priv_spm();
            } else if (this.dataBv == null || this.dataBv.kind() != MenuPetPhysics.Kind.JUMP) {
                ArrayList arraylist = new ArrayList<>(List.of(MenuPetPhysics.Mode_cb.BACKFLIP, MenuPetPhysics.Mode_cb.FRONTFLIP, MenuPetPhysics.Mode_cb.TWIST));
                if (this.feet.distance(this.vector3f) < 0.05F && this.priv_tpo() >= 2.2F) {
                    arraylist.add(MenuPetPhysics.Mode_cb.CARTWHEEL);
                }

                this.priv_ppn((MenuPetPhysics.Mode_cb)arraylist.get(this.random.nextInt(arraylist.size())), new Vector3f[0]);
            }
        }
    }

    private float priv_fpm(float var1, float var2) {
        return this.menuPets.surfaceAt(var1, var2);
    }

    private float priv_tpo() {
        return this.floatValue5 - this.vector3f.x;
    }

    private void priv_ppn(MenuPetPhysics.Mode_cb var1, Vector3f[] var2) {
        this.modeCb = var1;
        this.priv_npn(var1 == MenuPetPhysics.Mode_cb.HOP);
        Vector3f vector3fx = new Vector3f(this.feet);
        switch (var1) {
            case WAVE:
                this.priv_aapn(MenuPetPhysics.Pose.WAVE, 2.6F, 0.0F);
                break;
            case DANCE:
                this.priv_aapn(MenuPetPhysics.Pose.DANCE, 4.2F, 0.0F);
                break;
            case RUN:
                float f2 = Math.min(3.5F, this.priv_tpo());
                float f1 = Math.min(2.0F, this.priv_cpo());
                this.priv_bbpn(f2 >= 1.2F ? new Vector3f(this.vector3f).add(f2, 0.0F, 0.0F) : new Vector3f(this.vector3f).sub(f1, 0.0F, 0.0F), 3.2F);
                this.priv_aapn(MenuPetPhysics.Pose.LOOK, 1.4F, 0.0F);
                break;
            case HOP:
                this.priv_wpn(var2);
                break;
            case BACKFLIP:
            case FRONTFLIP:
                float f = this.random.nextInt(3) == 0 ? 0.0F : (this.random.nextBoolean() ? (float) (Math.PI / 2) : (float) (-Math.PI / 2));
                if (f != 0.0F) {
                    this.priv_aapn(MenuPetPhysics.Pose.TURN, 0.35F, f);
                }

                this.priv_aapn(MenuPetPhysics.Pose.CROUCH, 0.18F, f);
                this.priv_apo(vector3fx, 0.85F, 1.55F, var1 == MenuPetPhysics.Mode_cb.BACKFLIP ? -1.0F : 1.0F, 0.0F, 0.0F, f, false);
                this.priv_aapn(MenuPetPhysics.Pose.LAND, 0.3F, f);
                break;
            case TWIST:
                this.priv_aapn(MenuPetPhysics.Pose.CROUCH, 0.18F, 0.0F);
                this.priv_apo(vector3fx, 0.7F, 1.2F, 0.0F, this.random.nextBoolean() ? 1.0F : -1.0F, 0.0F, 0.0F, false);
                this.priv_aapn(MenuPetPhysics.Pose.LAND, 0.28F, 0.0F);
                break;
            case CARTWHEEL:
                this.priv_aapn(MenuPetPhysics.Pose.CROUCH, 0.15F, 0.0F);
                this.priv_apo(new Vector3f(this.vector3f).add(1.9F, 0.0F, 0.0F), 0.9F, 0.6F, 0.0F, 0.0F, -1.0F, 0.0F, false);
                this.priv_aapn(MenuPetPhysics.Pose.LAND, 0.25F, 0.0F);
                this.priv_apo(new Vector3f(this.vector3f), 0.9F, 0.6F, 0.0F, 0.0F, 1.0F, 0.0F, false);
                this.priv_aapn(MenuPetPhysics.Pose.LAND, 0.3F, 0.0F);
                break;
            case SIT:
                this.priv_aapn(MenuPetPhysics.Pose.SIT, 5.0F + this.random.nextFloat() * 3.0F, 0.0F);
                break;
            case STRETCH:
                this.priv_aapn(MenuPetPhysics.Pose.STRETCH, 2.8F, 0.0F);
                break;
            case KARATE:
                this.priv_aapn(MenuPetPhysics.Pose.KARATE, 3.6F, 0.0F);
        }

        this.priv_bbpn(this.vector3f, 3.2F);
        this.priv_ypn();
    }

    private void priv_gpm(float var1) {
        this.floatValue20 += var1;
        if (this.floatValue20 >= 0.25F || this.vector3f7.distance(this.vector3f8) >= 0.25F) {
            this.floatValue21 = MainMenuScreen.approach(this.floatValue21, this.vector3f.z, var1, 10.0F);
        }

        this.vector3f7.z = this.floatValue21;
        this.vector3f10.mul((float)Math.exp((double)(-8.0F * var1)));
        if (!this.flag5 && this.vector3f7.y - this.vector3f8.y > 1.2F) {
            this.flag5 = true;
            this.floatValue39 = 0.0F;
            this.floatValue40 = 0.0F;
        }

        this.floatValue38 = MainMenuScreen.approach(this.floatValue38, this.flag5 ? 1.0F : 0.0F, var1, 9.0F);
        Vector3f vector3fx = this.priv_ppm();
        if (var1 > 0.0F) {
            float f = (vector3fx.x - this.floatValue41) / var1;
            float f1 = this.floatValue42 + (f - this.floatValue42) * (1.0F - (float)Math.exp((double)(-25.0F * var1)));
            float f2 = MathHelper.clamp((f1 - this.floatValue42) / var1, -60.0F, 60.0F);
            this.floatValue42 = f1;
            if (this.flag5) {
                this.floatValue40 = this.floatValue40
                    + (
                            -16.666666F * MathHelper.sin((double)this.floatValue39)
                                - 2.2F * this.floatValue40
                                - f2 / 1.2F * MathHelper.cos((double)this.floatValue39)
                        )
                        * var1;
                this.floatValue39 = this.floatValue39 + this.floatValue40 * var1;
                if (Math.abs(this.floatValue39) > FLOAT_VALUE_38) {
                    float f3 = Math.signum(this.floatValue39);
                    this.floatValue39 = f3 * FLOAT_VALUE_38;
                    if (this.floatValue40 * f3 > 0.0F) {
                        this.floatValue40 = -this.floatValue40 * 0.3F;
                    }
                }
            }
        }

        this.floatValue41 = vector3fx.x;
        this.floatValue10 = priv_kpo(this.floatValue10, this.floatValue38 * ((float) Math.PI + this.floatValue39), var1, 14.0F);
        float f4 = 1.0F - this.floatValue38;
        float f5 = this.floatValue4 * 14.0F;
        float f6 = Math.min(Math.abs(this.floatValue40) * 0.15F, 0.5F);
        this.floatValues3[2] = MathHelper.sin((double)f5) * 1.1F * f4
            + MathHelper.sin((double)(this.floatValue4 * 6.0F)) * f6 * this.floatValue38;
        this.floatValues3[3] = -MathHelper.sin((double)f5) * 1.1F * f4
            - MathHelper.sin((double)(this.floatValue4 * 6.0F)) * f6 * this.floatValue38;
        this.floatValues3[4] = -MathHelper.sin((double)f5) * 0.8F * f4;
        this.floatValues3[5] = MathHelper.sin((double)f5) * 0.8F * f4 - 0.4F * this.floatValue38;
        this.floatValues3[0] = MathHelper.lerp(this.floatValue38, -0.45F, -2.9415927F - this.floatValue39);
        this.floatValues3[1] = MathHelper.lerp(this.floatValue38, 0.45F, 2.9415927F - this.floatValue39);
        this.floatValues3[8] = 0.3F * this.floatValue38;
        this.floatValues3[11] = 0.0F;
        this.floatValues3[12] = 0.0F;
        this.floatValues3[9] = 0.0F;
        this.floatValues3[10] = 0.0F;
        this.floatValue18 = MathHelper.sin((double)(this.floatValue4 * 2.5F)) * 0.3F;
    }

    private void priv_npn(boolean var1) {
        this.deque.clear();
        this.dataBv = null;
        this.floatValue = 0.0F;
        this.flag = var1;
        this.vector3f3.set(this.feet);
    }

    private void priv_rpm(float var1) {
        this.quaternionf.set(this.priv_ipn());
        this.floatValue22 = 1.0F;
        this.modeBu = MenuPetPhysics.Mode_bu.NORMAL;
        this.floatValue10 = 0.0F;
        this.feet.set(this.vector3f4).sub(VECTOR3F);
        this.priv_npn(false);
        Vector3f vector3fx = new Vector3f(this.feet.x, this.priv_fpm(this.feet.x, this.feet.z), this.feet.z);
        float f = Math.max((float)Math.sqrt((double)(2.0F * Math.max(var1, 0.0F) / 30.0F)), 0.1F);
        this.priv_apo(vector3fx, f, 0.0F, 0.0F, 0.0F, 0.0F, this.floatValue11, false);
        this.priv_aapn(MenuPetPhysics.Pose.LAND, 0.3F, this.floatValue11);
        this.priv_bbpn(this.vector3f, 3.2F);
        this.priv_ypn();
    }

    private void priv_epn(float var1) {
        this.priv_zpn(var1);
        float f = this.floatValue18;
        float f1 = this.floatValue19;
        if (this.flag3 && (this.dataBv == null || !this.dataBv.spinning())) {
            Vector3f vector3fx = new Vector3f(this.feet).add(0.0F, 1.6800001F + this.floatValue14, 0.0F);
            Vector3f vector3f1 = new Vector3f(this.vector3f2).sub(vector3fx);
            float f2 = priv_hpo((float)MathHelper.atan2((double)vector3f1.x, (double)vector3f1.z) - this.floatValue11);
            float f3 = (float)(-Math.atan2((double)vector3f1.y, Math.hypot((double)vector3f1.x, (double)vector3f1.z)));
            f += MathHelper.clamp(f2 * 0.3F, -0.35F, 0.35F);
            f1 += MathHelper.clamp(f3 * 0.3F, -0.25F, 0.25F);
        }

        this.priv_spn(var1, this.floatValue15 + this.floatValue17, f, f1);
        float f4 = this.floatValues2[13];
        float f5 = this.floatValues2[14];
        float f6 = this.floatValues2[15];
        this.quaternionfs[0].rotationY(this.floatValue12).rotateX(this.floatValue13);
        this.quaternionfs[1].set(this.quaternionfs[0]);
        this.quaternionfs[7].rotationY(f6 * 0.4F).rotateX(f4 * 0.4F).rotateZ(f5 * 0.4F);
        this.quaternionfs[2].rotationY(f6 * 0.6F).rotateX(f4 * 0.6F).rotateZ(f5 * 0.6F);
        this.quaternionfs[3].rotationZ(this.floatValues2[0]).rotateX(this.floatValues2[2]);
        this.quaternionfs[4].rotationZ(this.floatValues2[1]).rotateX(this.floatValues2[3]);
        this.quaternionfs[8].rotationX(-this.floatValues2[9]);
        this.quaternionfs[9].rotationX(-this.floatValues2[10]);
        this.quaternionfs[5].rotationX(this.floatValues2[4]).rotateZ(-this.floatValues2[6]);
        this.quaternionfs[6].rotationX(this.floatValues2[5]).rotateZ(this.floatValues2[6] + this.floatValues2[8]);
        this.quaternionfs[10].rotationX(this.floatValues2[11]);
        this.quaternionfs[11].rotationX(this.floatValues2[12]);
    }

    private void priv_spm() {
        MenuPetPhysics.Data_bv menupetphysics$data_bv = this.dataBv;
        Vector3f vector3fx = new Vector3f(menupetphysics$data_bv.to());
        Vector3f vector3f1 = new Vector3f(vector3fx).sub(this.feet);
        vector3f1.y = 0.0F;
        float f = vector3f1.length();
        ArrayList arraylist = new ArrayList<>(this.deque);
        this.priv_npn(false);
        Vector3f vector3f2x;
        float f1;
        if (f < 0.6F) {
            vector3f2x = new Vector3f(this.feet);
            f1 = this.floatValue11;
        } else {
            vector3f1.div(f);
            vector3f2x = new Vector3f(this.feet).fma(Math.min(2.0F, f), vector3f1);
            vector3f2x.y = this.priv_fpm(vector3f2x.x, vector3f2x.z);
            f1 = (float)MathHelper.atan2((double)vector3f1.x, (double)vector3f1.z);
        }

        this.priv_apo(vector3f2x, 0.75F, 1.4F, 1.0F, 0.0F, 0.0F, f1, false);
        this.priv_aapn(MenuPetPhysics.Pose.LAND, 0.18F, f1);
        this.priv_bbpn(vector3fx, menupetphysics$data_bv.speed());
        this.deque.addAll(arraylist);
        this.priv_ypn();
    }

    private Quaternionf priv_ipn() {
        Quaternionf quaternionfx = this.modeBu == MenuPetPhysics.Mode_bu.KNOCKED
            ? new Quaternionf(this.quaternionf2)
            : new Quaternionf()
                .rotationZ(this.floatValue10)
                .rotateY(this.floatValue11 + this.floatValue9)
                .rotateX(this.floatValue8 + this.floatValues2[7] + this.floatValue32)
                .rotateZ(this.floatValue30);
        return this.floatValue22 > 0.0F ? quaternionfx.slerp(this.quaternionf, this.floatValue22) : quaternionfx;
    }

    private void priv_lpm() {
        Vector3f vector3fx = new Vector3f(this.vector3f7).add(this.vector3f9);
        vector3fx.y = MathHelper.clamp(
            vector3fx.y, this.priv_fpm(vector3fx.x, this.floatValue21) + 0.84000003F, this.menuPets.screenTop(this.floatValue21) - 1.4F - 0.6F
        );
        vector3fx.z = this.floatValue21;
        if (this.floatValue38 < 0.01F) {
            this.vector3f4.set(vector3fx);
        } else {
            Vector3f vector3f1 = this.priv_ppm().sub(this.priv_ipn().transform(this.priv_wpm()));
            this.vector3f4.set(vector3fx).lerp(vector3f1, this.floatValue38);
        }
    }

    private void priv_ipm() {
        float f = MathHelper.sin((double)(this.floatValue4 * 1.6F));
        this.floatValues3[0] = -0.07F - f * 0.025F;
        this.floatValues3[1] = -this.floatValues3[0];

        for (int i = 2; i < this.floatValues3.length; i++) {
            this.floatValues3[i] = 0.0F;
        }

        this.floatValues3[9] = 0.15F;
        this.floatValues3[10] = 0.15F;
        this.floatValues3[11] = 0.05F;
        this.floatValues3[12] = 0.05F;
        this.floatValues3[13] = f * 0.02F;
    }

    private float priv_vpn() {
        this.priv_opn(this.vector3f4);
        float f = this.priv_fpm(this.vector3f4.x, this.vector3f4.z);
        float f1 = 0.0F;
        Vector3f vector3fx = new Vector3f();

        for (int i = 0; i < 12; i++) {
            if (i != 1) {
                float[] afloat = FLOAT_VALUES[i];
                float f2 = (i == 3 || i == 4 || i == 8 || i == 9) && this.flag9 ? 1.5F : afloat[0];

                for (int j = 0; j < 8; j++) {
                    vector3fx.set((j & 1) == 0 ? -f2 : f2, (j & 2) == 0 ? afloat[1] : afloat[2], (j & 4) == 0 ? -afloat[3] : afloat[3]);
                    this.quaternionfs2[i].transform(vector3fx.mul(0.07F)).add(this.vector3fs[i]);
                    f1 = Math.max(f1, f - vector3fx.y);
                }
            }
        }

        return f1;
    }

    private Vector3f priv_wpm() {
        Vector3f vector3fx = this.quaternionfs[5].transform(new Vector3f(0.0F, -6.0F, 0.0F));
        Vector3f vector3f1 = new Quaternionf(this.quaternionfs[5]).mul(this.quaternionfs[10]).transform(new Vector3f(0.0F, -4.0F, 0.0F));
        return new Vector3f(-2.0F, 0.0F, 0.0F).add(vector3fx).add(vector3f1).mul(0.07F);
    }

    private void priv_apo(Vector3f var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
        this.deque
            .add(
                new MenuPetPhysics.Data_bv(
                    MenuPetPhysics.Kind.JUMP,
                    MenuPetPhysics.Pose.STAND,
                    new Vector3f(this.vector3f3),
                    new Vector3f(var1),
                    var2,
                    var3,
                    0.0F,
                    var4,
                    var5,
                    var6,
                    var7,
                    var8
                )
            );
        this.vector3f3.set(var1);
    }

    private void priv_ypn() {
        this.dataBv = this.deque.poll();
        this.floatValue = 0.0F;
        if (this.dataBv == null) {
            this.priv_mpn();
        }
    }

    private boolean priv_xpm(Vector3f var1) {
        if (this.modeBu == MenuPetPhysics.Mode_bu.KNOCKED) {
            return Math.abs(var1.x - this.vector3f4.x) < 1.3F && Math.abs(var1.y - this.vector3f4.y) < 0.8F;
        } else {
            Vector3f vector3fx = this.modeBu == MenuPetPhysics.Mode_bu.NORMAL
                ? new Vector3f(this.feet).add(0.0F, 1.0F + this.floatValue14, 0.0F)
                : this.vector3f4;
            return Math.abs(var1.x - vector3fx.x) < 0.6F && Math.abs(var1.y - vector3fx.y) < 1.25F;
        }
    }

    private void priv_opm(float var1, Vector3f[] var2) {
        boolean flagx = var2.length > 0;
        if (this.flag && !flagx) {
            this.priv_lpn();
        }

        if (flagx && !this.flag2 && this.dataBv == null && var1 > 0.0F) {
            this.priv_npn(false);
            this.priv_aapn(MenuPetPhysics.Pose.CHEER, 1.8F, 0.0F);
            this.priv_ypn();
        }

        this.flag2 = flagx;
        if (this.dataBv == null) {
            this.floatValue2 += var1;
            if (this.floatValue2 >= this.floatValue3) {
                this.priv_fpn(var2);
            }
        } else {
            this.floatValue += var1;

            while (this.dataBv != null && this.floatValue >= this.dataBv.duration()) {
                this.floatValue = this.floatValue - this.dataBv.duration();
                this.feet.set(this.dataBv.to());
                if (this.dataBv.kind() == MenuPetPhysics.Kind.JUMP) {
                    this.priv_qpn(MathHelper.clamp(0.35F + this.dataBv.height() * 0.25F, 0.35F, 0.8F));
                }

                this.dataBv = this.deque.poll();
                if (this.dataBv == null) {
                    this.priv_mpn();
                }
            }
        }

        this.priv_tpn();
    }

    private void priv_npm(float var1) {
        this.vector3f5.y -= 30.0F * var1;
        this.vector3f4.fma(var1, this.vector3f5);
        this.floatValue21 = MainMenuScreen.approach(this.floatValue21, this.vector3f.z, var1, 10.0F);
        this.vector3f4.z = this.floatValue21;
        float f = this.menuPets.screenLeft(this.floatValue21) + 0.6F;
        float f1 = this.menuPets.screenRight(this.floatValue21) - 0.6F;
        if (this.vector3f4.x < f || this.vector3f4.x > f1) {
            this.vector3f4.x = MathHelper.clamp(this.vector3f4.x, f, f1);
            this.vector3f5.x = -this.vector3f5.x * 0.3F;
        }

        this.floatValue43 = this.floatValue43 * (float)Math.exp((double)(-1.5F * var1));
        this.floatValue10 = this.floatValue10 + this.floatValue43 * var1;
        this.floatValue60 += var1;
        float f2 = priv_hpo(this.floatValue10);
        float f3 = this.priv_fpm(this.vector3f4.x, this.vector3f4.z) + priv_mpm(this.priv_ipn());
        float f4 = Math.max(this.vector3f4.y - f3, 0.0F) / Math.max(-this.vector3f5.y, 0.5F);
        float f5 = priv_dpo(1.0F - f4 / 0.22F);
        float f6 = Math.min(this.floatValue60 * 4.0F, 1.0F);
        float f7 = this.floatValue38 > 0.5F ? Math.max(0.0F, 1.0F - this.floatValue60 * 5.0F) : 0.0F;
        float f8 = this.floatValue4 * 13.0F;
        float f9 = MathHelper.lerp(
            f7, -2.0F + MathHelper.sin((double)f8) * 0.9F * f6, -2.7415926F - priv_hpo(this.floatValue10 - (float) Math.PI)
        );
        float f10 = MathHelper.lerp(
            f7, 2.0F + MathHelper.sin((double)(f8 + (float) Math.PI)) * 0.9F * f6, 2.7415926F - priv_hpo(this.floatValue10 - (float) Math.PI)
        );
        this.floatValues3[0] = MathHelper.lerp(f5, f9, -f2 - 0.35F);
        this.floatValues3[1] = MathHelper.lerp(f5, f10, -f2 + 0.35F);
        this.floatValues3[2] = MathHelper.lerp(f5, MathHelper.cos((double)f8) * 1.1F * f6, -0.4F);
        this.floatValues3[3] = MathHelper.lerp(f5, MathHelper.cos((double)(f8 + (float) Math.PI)) * 1.1F * f6, -0.4F);
        float f11 = MathHelper.sin((double)(f8 * 0.9F)) * 0.8F * f6 * (1.0F - f7);
        this.floatValues3[4] = MathHelper.lerp(f5, f11, -0.3F);
        this.floatValues3[5] = MathHelper.lerp(f5, -f11, -0.2F);
        this.floatValues3[8] = 0.35F * this.floatValue38 * f7;
        this.floatValues3[6] = 0.15F * f6;
        this.floatValues3[9] = MathHelper.lerp(f5, 0.5F + MathHelper.cos((double)f8) * 0.45F * f6, 0.35F);
        this.floatValues3[10] = MathHelper.lerp(f5, 0.5F - MathHelper.cos((double)f8) * 0.45F * f6, 0.35F);
        this.floatValues3[11] = MathHelper.lerp(f5, Math.max(0.0F, MathHelper.sin((double)(f8 * 0.9F + 1.4F))) * 1.4F * f6, 0.7F);
        this.floatValues3[12] = MathHelper.lerp(f5, Math.max(0.0F, -MathHelper.sin((double)(f8 * 0.9F + 1.4F))) * 1.4F * f6, 0.5F);
        this.floatValues3[13] = MathHelper.lerp(f5, MathHelper.sin((double)(f8 * 0.37F)) * 0.35F * f6, 0.35F);
        this.floatValues3[14] = MathHelper.clamp(this.floatValue43 * 0.12F, -0.35F, 0.35F) + MathHelper.sin((double)(f8 * 0.29F)) * 0.15F * f6;
        this.floatValues3[15] = MathHelper.sin((double)(f8 * 0.23F)) * 0.25F * f6;
        this.floatValue18 = MathHelper.sin((double)(this.floatValue4 * 7.0F)) * 0.3F * f6 * (1.0F - f5);
        this.floatValue19 = 0.45F * f5;
        if (!(this.vector3f4.y > f3)) {
            this.vector3f4.y = f3;
            this.priv_ypm();
        }
    }

    private void priv_epm(float var1) {
        Vector3f vector3fx = this.modeBu == MenuPetPhysics.Mode_bu.NORMAL
            ? new Vector3f(this.feet).add(0.0F, 1.0F + this.floatValue14, 0.0F)
            : new Vector3f(this.vector3f4);
        float f = 0.0F;
        if (this.menuPets.threat(vector3fx, 6.5F, this.vector3f16, this.vector3f17)) {
            Vector3f vector3f1 = new Vector3f(vector3fx).sub(this.vector3f16);
            float f1 = vector3f1.length();
            float f2 = f1 > 0.01F ? this.vector3f17.dot(vector3f1) / f1 : 0.0F;
            if (f1 < 3.5F && f2 > 2.5F) {
                f = 1.0F;
            }

            if (this.modeBu == MenuPetPhysics.Mode_bu.NORMAL) {
                this.vector3f2.set(this.vector3f16);
            }
        }

        this.floatValue61 = MainMenuScreen.approach(this.floatValue61, f, var1, f > this.floatValue61 ? 14.0F : 2.5F);
        if (this.modeBu == MenuPetPhysics.Mode_bu.NORMAL && !(this.floatValue61 < 0.01F)) {
            boolean flagx = this.dataBv == null || this.dataBv.kind() == MenuPetPhysics.Kind.POSE;
            float f3 = this.floatValue61;
            this.floatValues3[0] = MathHelper.lerp(f3, this.floatValues3[0], -0.35F);
            this.floatValues3[1] = MathHelper.lerp(f3, this.floatValues3[1], 0.35F);
            this.floatValues3[2] = MathHelper.lerp(f3, this.floatValues3[2], -2.3F);
            this.floatValues3[3] = MathHelper.lerp(f3, this.floatValues3[3], -2.1F);
            this.floatValues3[9] = MathHelper.lerp(f3, this.floatValues3[9], 1.9F);
            this.floatValues3[10] = MathHelper.lerp(f3, this.floatValues3[10], 2.0F);
            this.floatValues3[13] = MathHelper.lerp(f3, this.floatValues3[13], 0.35F);
            this.floatValue19 += 0.3F * f3;
            if (flagx) {
                this.floatValues3[11] = MathHelper.lerp(f3, this.floatValues3[11], 0.8F);
                this.floatValues3[12] = MathHelper.lerp(f3, this.floatValues3[12], 0.7F);
                this.floatValues3[4] = MathHelper.lerp(f3, this.floatValues3[4], -0.4F);
                this.floatValues3[5] = MathHelper.lerp(f3, this.floatValues3[5], -0.35F);
                this.floatValue16 = MathHelper.lerp(f3, this.floatValue16, -0.14F);
            }
        }
    }

    private void priv_aapm(float var1) {
        this.floatValue60 += var1;
        float f = this.priv_fpm(this.vector3f4.x, this.vector3f4.z);
        if (this.flag7) {
            float f6 = priv_dpo(this.floatValue60 / 0.18F);
            this.quaternionf2.set(this.quaternionf3).slerp(this.quaternionf4, f6);
            this.vector3f4.y = f + MathHelper.lerp(f6, priv_mpm(this.quaternionf3), 0.72F);
            this.floatValues3[0] = -0.8F;
            this.floatValues3[1] = 0.8F;
            this.floatValues3[7] = 0.2F;
            this.floatValues3[11] = 1.0F;
            this.floatValues3[12] = 0.8F;
            this.floatValues3[4] = -0.5F;
            this.floatValues3[5] = -0.4F;
            this.floatValues3[13] = 0.35F;
            this.floatValues3[9] = 0.6F;
            this.floatValues3[10] = 0.6F;
            if (this.floatValue60 >= 0.18F) {
                this.priv_bpn(MenuPetPhysics.Pose.LAND, 0.22F);
            }
        } else if (this.floatValue52 >= 0.0F) {
            this.floatValue52 += var1;
            float f5 = Math.min(this.floatValue52 / this.floatValue56, 1.0F);
            float f2 = priv_dpo(f5);
            this.quaternionf2.set(this.quaternionf4).slerp(new Quaternionf().rotationY(this.floatValue23), f2);
            float f3 = MathHelper.sin((double)((float) Math.PI * f5));
            this.vector3f4.y = f + MathHelper.lerp(f2, priv_mpm(this.quaternionf4), 0.84000003F) + (this.flag8 ? f3 * 0.45F : 0.0F);
            switch (this.modeCx) {
                case BACK:
                    this.floatValues3[0] = this.flag8 ? -2.6F * f3 : -0.8F * f3;
                    this.floatValues3[1] = this.flag8 ? 2.6F * f3 : 0.8F * f3;
                    this.floatValues3[4] = -1.4F * f3;
                    this.floatValues3[5] = -1.1F * f3;
                    this.floatValues3[11] = 1.6F * f3;
                    this.floatValues3[12] = 1.4F * f3;
                    this.floatValues3[13] = 0.9F * f3;
                    break;
                case BELLY:
                    this.floatValues3[2] = -1.4F * f3;
                    this.floatValues3[3] = -1.4F * f3;
                    this.floatValues3[9] = 1.5F * (1.0F - f5);
                    this.floatValues3[10] = 1.5F * (1.0F - f5);
                    this.floatValues3[11] = 1.4F * f3;
                    this.floatValues3[12] = 1.2F * f3;
                    this.floatValues3[13] = -0.45F * (1.0F - f5) + 0.4F * f3;
            }

            float f4 = 1.0F - priv_dpo(f5 * 2.5F);

            for (int i = 0; i < 16; i++) {
                if (this.flags[i]) {
                    this.floatValues3[i] = MathHelper.lerp(f4, this.floatValues3[i], this.floatValues[i]);
                }
            }

            this.floatValue18 = this.floatValue57 * f4;
            this.floatValue19 = this.floatValue58 * f4;
            if (f5 >= 1.0F) {
                this.priv_qpn(0.3F);
                this.priv_bpn(MenuPetPhysics.Pose.DIZZY, 0.8F);
            }
        } else {
            if (!this.flag6) {
                this.floatValue45 = this.floatValue45 + this.floatValue53 / this.floatValue46 * var1;
                this.floatValue44 = this.floatValue44 + this.floatValue45 * var1;
                if (this.floatValue44 >= 1.0F) {
                    this.floatValue44 = 1.0F;
                    float f1 = this.floatValue45 * this.floatValue46;
                    if (f1 > 1.2F) {
                        this.floatValue24 = Math.max(this.floatValue24, f1 * 1.2F);
                        this.priv_qpn(Math.min(f1 / 6.0F, 0.8F));
                        this.floatValue45 = -this.floatValue45 * 0.25F;
                    } else {
                        this.floatValue45 = 0.0F;
                        this.flag6 = true;
                    }
                }
            }

            this.quaternionf2.set(this.quaternionf3).slerp(this.quaternionf4, this.floatValue44);
            this.floatValue48 -= 30.0F * var1;
            this.floatValue47 = this.floatValue47 + this.floatValue48 * var1;
            if (this.floatValue47 <= 0.0F) {
                this.floatValue47 = 0.0F;
                if (this.floatValue48 < -1.5F) {
                    this.floatValue24 = Math.max(this.floatValue24, -this.floatValue48);
                    this.priv_qpn(Math.min(-this.floatValue48 / 6.0F, 0.5F));
                    this.floatValue48 = -this.floatValue48 * this.floatValue54;
                } else {
                    this.floatValue48 = 0.0F;
                }
            }

            this.vector3f4.x = MathHelper.clamp(
                this.vector3f4.x + this.floatValue49 * var1,
                this.menuPets.screenLeft(this.vector3f4.z) + 1.5F,
                this.menuPets.screenRight(this.vector3f4.z) - 1.5F
            );
            this.floatValue49 = this.floatValue49 * (float)Math.exp((double)(-6.0F * var1));
            this.vector3f4.y = this.priv_fpm(this.vector3f4.x, this.vector3f4.z) + (this.flag6 ? 0.0F : priv_mpm(this.quaternionf2)) + this.floatValue47;
            if (this.flag6 && this.floatValue47 == 0.0F) {
                this.floatValue50 += var1;
                if (this.floatValue50 >= this.floatValue55) {
                    this.floatValue52 = 0.0F;
                }
            }

            this.floatValue51 = MainMenuScreen.approach(this.floatValue51, this.flag6 ? 1.0F : 0.0F, var1, 5.0F);
            this.priv_apn(this.floatValue51);
        }
    }

    private void priv_bbpn(Vector3f var1, float var2) {
        float f = this.vector3f3.distance(var1);
        if (!(f < 0.05F)) {
            float f1 = Math.min(var2, f / 0.2F);
            this.deque
                .add(
                    new MenuPetPhysics.Data_bv(
                        MenuPetPhysics.Kind.WALK,
                        MenuPetPhysics.Pose.STAND,
                        new Vector3f(this.vector3f3),
                        new Vector3f(var1),
                        f / f1 + 0.2F,
                        0.0F,
                        var2,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        false
                    )
                );
            this.vector3f3.set(var1);
        }
    }

    private float priv_upm(float var1, float var2) {
        return var1 + this.random.nextFloat() * (var2 - var1);
    }

    private float priv_vpm(float var1, float var2) {
        return this.priv_upm(var1, var2) * (this.random.nextBoolean() ? 1.0F : -1.0F);
    }

    private void priv_lpn() {
        boolean flagx = this.feet.y > this.vector3f.y + 0.25F || this.dataBv != null && this.dataBv.kind() == MenuPetPhysics.Kind.JUMP;
        this.priv_npn(false);
        if (flagx) {
            this.priv_apo(new Vector3f(this.feet.x, this.vector3f.y, this.floatValue7), 0.55F, 0.35F, 0.0F, 0.0F, 0.0F, 0.0F, true);
            this.priv_aapn(MenuPetPhysics.Pose.LAND, 0.3F, 0.0F);
            this.priv_bbpn(new Vector3f(this.vector3f.x, this.vector3f.y, this.floatValue7), 5.5F);
        }

        this.priv_bbpn(this.vector3f, 5.5F);
        this.priv_ypn();
    }

    private void priv_fpn(Vector3f[] var1) {
        ArrayList arraylist = new ArrayList();

        for (MenuPetPhysics.Mode_cb menupetphysics$mode_cb : MenuPetPhysics.Mode_cb.values()) {
            if (menupetphysics$mode_cb != this.modeCb
                && (menupetphysics$mode_cb != MenuPetPhysics.Mode_cb.HOP || var1.length != 0)
                && (menupetphysics$mode_cb != MenuPetPhysics.Mode_cb.CARTWHEEL || !(this.priv_tpo() < 2.2F))
                && (menupetphysics$mode_cb != MenuPetPhysics.Mode_cb.RUN || !(this.priv_tpo() < 1.2F) || !(this.priv_cpo() < 0.8F))) {
                arraylist.add(menupetphysics$mode_cb);
                if (menupetphysics$mode_cb == MenuPetPhysics.Mode_cb.HOP) {
                    arraylist.add(menupetphysics$mode_cb);
                }
            }
        }

        this.priv_ppn((MenuPetPhysics.Mode_cb)arraylist.get(this.random.nextInt(arraylist.size())), var1);
    }

    private void priv_qpn(float var1) {
        this.floatValue26 -= 2.4F * var1;
        this.floatValue33 = this.floatValue33 + (this.random.nextFloat() - 0.3F) * 5.0F * var1;
        this.floatValue31 = this.floatValue31 + (this.random.nextFloat() * 2.0F - 1.0F) * 6.0F * var1;
        this.floatValue29 += 6.0F * var1;
        this.floatValues4[0] = this.floatValues4[0] - 7.0F * var1;
        this.floatValues4[1] = this.floatValues4[1] + 7.0F * var1;
        this.floatValues4[2] = this.floatValues4[2] + (this.random.nextFloat() * 2.0F - 1.0F) * 5.0F * var1;
        this.floatValues4[3] = this.floatValues4[3] + (this.random.nextFloat() * 2.0F - 1.0F) * 5.0F * var1;
        this.floatValues4[13] = this.floatValues4[13] + this.priv_upm(-0.4F, 1.0F) * 12.0F * var1;
        this.floatValues4[14] = this.floatValues4[14] + this.priv_vpm(0.3F, 1.0F) * 9.0F * var1;
        this.floatValues4[15] = this.floatValues4[15] + this.priv_vpm(0.0F, 1.0F) * 6.0F * var1;
        this.floatValues4[11] = this.floatValues4[11] + this.priv_upm(0.3F, 1.0F) * 10.0F * var1;
        this.floatValues4[12] = this.floatValues4[12] + this.priv_upm(0.3F, 1.0F) * 10.0F * var1;
        this.floatValues4[9] = this.floatValues4[9] + this.priv_vpm(0.2F, 1.0F) * 8.0F * var1;
        this.floatValues4[10] = this.floatValues4[10] + this.priv_vpm(0.2F, 1.0F) * 8.0F * var1;
    }

    private void priv_aapn(MenuPetPhysics.Pose var1, float var2, float var3) {
        this.deque
            .add(
                new MenuPetPhysics.Data_bv(
                    MenuPetPhysics.Kind.POSE, var1, new Vector3f(this.vector3f3), new Vector3f(this.vector3f3), var2, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, var3, false
                )
            );
    }

    private void priv_dpn() {
        float f = MathHelper.sin((double)(this.floatValue4 * 0.55F));
        this.floatValue17 = f * 0.06F;
        this.floatValues3[4] = Math.max(f, 0.0F) * 0.08F;
        this.floatValues3[5] = Math.max(-f, 0.0F) * 0.08F;
        this.floatValues3[6] = 0.04F;
        this.floatValues3[11] = 0.05F + Math.max(f, 0.0F) * 0.25F;
        this.floatValues3[12] = 0.05F + Math.max(-f, 0.0F) * 0.25F;
        this.floatValues3[14] = -f * 0.06F;
        this.floatValues3[15] = MathHelper.sin((double)(this.floatValue4 * 0.37F)) * 0.06F;
        this.floatValues3[7] = MathHelper.sin((double)(this.floatValue4 * 0.9F)) * 0.025F;
        this.floatValue16 = -Math.abs(f) * 0.015F;
        if (this.floatValue4 >= this.floatValue34) {
            this.floatValue35 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.7F;
            this.floatValue36 = (this.random.nextFloat() - 0.6F) * 0.35F;
            this.floatValue37 = this.floatValue4 + 0.6F + this.random.nextFloat() * 0.8F;
            this.floatValue34 = this.floatValue37 + 2.5F + this.random.nextFloat() * 4.0F;
        }

        if (this.floatValue4 < this.floatValue37) {
            this.floatValue18 = this.floatValue35;
            this.floatValue19 = this.floatValue36;
        }
    }

    private void priv_jpn(MenuPetPhysics.Pose var1, float var2, float var3, float var4) {
        float f = priv_jpo(var2, var3, 0.3F);
        switch (var1) {
            case STAND:
            case TURN:
            default:
                break;
            case CROUCH:
                this.priv_hpn(1.0F);
                break;
            case LAND:
                float f9 = 1.0F - var4;
                this.priv_hpn(f9);
                this.floatValues3[0] = -0.07F - 0.6F * f9;
                this.floatValues3[1] = -this.floatValues3[0];
                break;
            case BALANCE:
                float f8 = MathHelper.sin((double)(this.floatValue4 * 8.0F)) * 0.22F;
                this.floatValues3[0] = -1.4F + f8;
                this.floatValues3[1] = 1.4F + f8;
                this.floatValues3[9] = 0.25F - f8 * 0.5F;
                this.floatValues3[10] = 0.25F + f8 * 0.5F;
                this.floatValues3[11] = 0.3F;
                this.floatValues3[12] = 0.3F;
                this.floatValues3[4] = -0.15F;
                this.floatValues3[5] = -0.15F;
                this.floatValues3[14] = -f8 * 0.6F;
                this.floatValue17 = MathHelper.sin((double)(this.floatValue4 * 4.0F)) * 0.08F;
                this.floatValue16 = -0.05F;
                break;
            case WAVE:
                float f7 = priv_jpo(var2, var3, 0.35F);
                this.floatValues3[0] = MathHelper.lerp(f7, this.floatValues3[0], -2.5F + MathHelper.sin((double)(var2 * 10.0F)) * 0.15F);
                this.floatValues3[9] = (0.5F + MathHelper.sin((double)(var2 * 10.0F + 0.8F)) * 0.45F) * f7;
                this.floatValues3[14] = 0.08F * f7;
                this.floatValues3[12] = 0.15F * f7;
                break;
            case DANCE:
                float f6 = var2 * 7.5F;
                this.floatValues3[0] = -1.3F - MathHelper.sin((double)f6);
                this.floatValues3[1] = 1.3F - MathHelper.sin((double)f6);
                this.floatValues3[9] = 1.0F + MathHelper.sin((double)f6) * 0.5F;
                this.floatValues3[10] = 1.0F - MathHelper.sin((double)f6) * 0.5F;
                this.floatValues3[4] = MathHelper.sin((double)f6) * 0.35F;
                this.floatValues3[5] = -this.floatValues3[4];
                this.floatValues3[11] = Math.abs(MathHelper.sin((double)f6)) * 0.7F;
                this.floatValues3[12] = Math.abs(MathHelper.cos((double)f6)) * 0.7F;
                this.floatValues3[14] = MathHelper.sin((double)(f6 * 0.5F)) * 0.3F;
                this.floatValues3[13] = Math.abs(MathHelper.sin((double)f6)) * 0.12F;
                this.floatValue17 = MathHelper.sin((double)(f6 * 0.5F)) * 0.35F;
                this.floatValue16 = Math.abs(MathHelper.sin((double)f6)) * 0.08F - 0.04F;
                break;
            case SIT:
                float f5 = priv_jpo(var2, var3, 0.45F);
                float f10 = MathHelper.sin((double)(var2 * 2.2F)) * 0.08F * f5;
                this.floatValue16 = -0.66F * f5;
                this.floatValues3[4] = -1.25F * f5 + f10;
                this.floatValues3[5] = -1.15F * f5 - f10;
                this.floatValues3[11] = 1.5F * f5;
                this.floatValues3[12] = 1.2F * f5 + f10;
                this.floatValues3[2] = -0.7F * f5;
                this.floatValues3[3] = -0.6F * f5;
                this.floatValues3[9] = 0.6F * f5;
                this.floatValues3[10] = 0.5F * f5;
                this.floatValues3[0] = this.floatValues3[0] - 0.1F * f5;
                this.floatValues3[1] = this.floatValues3[1] + 0.1F * f5;
                this.floatValues3[7] = -0.08F * f5;
                this.floatValues3[13] = (0.25F + MathHelper.sin((double)(var2 * 1.3F)) * 0.05F) * f5;
                this.floatValue18 = MathHelper.sin((double)(var2 * 0.7F)) * 0.2F * f5;
                break;
            case STRETCH:
                float f4 = priv_jpo(var2, var3, 0.6F);
                this.floatValues3[0] = MathHelper.lerp(f4, this.floatValues3[0], -2.95F);
                this.floatValues3[1] = MathHelper.lerp(f4, this.floatValues3[1], 2.95F);
                this.floatValues3[9] = 0.0F;
                this.floatValues3[10] = 0.0F;
                this.floatValues3[13] = -0.35F * f4;
                this.floatValues3[14] = MathHelper.sin((double)(var2 * 1.6F)) * 0.2F * f4;
                this.floatValues3[7] = -0.06F * f4;
                this.floatValue16 = 0.03F * f4;
                this.floatValue19 = -0.25F * f4;
                break;
            case KARATE:
                this.priv_kpn(var2, f);
                break;
            case CHEER:
                float f3 = MathHelper.sin((double)(var2 * 14.0F)) * 0.25F;
                float f2 = Math.abs(MathHelper.sin((double)(var2 * 8.0F)));
                this.floatValues3[0] = MathHelper.lerp(f, this.floatValues3[0], -2.6F + f3);
                this.floatValues3[1] = MathHelper.lerp(f, this.floatValues3[1], 2.6F + f3);
                this.floatValues3[9] = 0.4F + f3;
                this.floatValues3[10] = 0.4F - f3;
                this.floatValues3[11] = (1.0F - f2) * 0.6F * f;
                this.floatValues3[12] = (1.0F - f2) * 0.6F * f;
                this.floatValues3[4] = -(1.0F - f2) * 0.3F * f;
                this.floatValues3[5] = -(1.0F - f2) * 0.3F * f;
                this.floatValues3[13] = -0.15F * f;
                this.floatValue16 = f2 * 0.14F * f;
                break;
            case LOOK:
                this.floatValue18 = MathHelper.sin((double)(var2 * 2.2F)) * 0.7F * f;
                this.floatValues3[15] = MathHelper.sin((double)(var2 * 2.2F - 0.4F)) * 0.35F * f;
                this.floatValues3[11] = 0.1F;
                break;
            case DIZZY:
                float f1 = 1.0F - var4;
                this.floatValue18 = MathHelper.sin((double)(var2 * 16.0F)) * 0.45F * f1;
                this.floatValue19 = MathHelper.sin((double)(var2 * 9.0F)) * 0.12F * f1;
                this.floatValue17 = MathHelper.sin((double)(var2 * 5.0F)) * 0.18F * f1;
                this.floatValues3[0] = -0.07F - 0.5F * f1;
                this.floatValues3[1] = 0.07F + 0.5F * f1;
                this.floatValues3[9] = 0.6F * f1;
                this.floatValues3[10] = 0.6F * f1;
                this.floatValues3[11] = (0.35F + MathHelper.sin((double)(var2 * 5.0F)) * 0.25F) * f1;
                this.floatValues3[12] = (0.35F - MathHelper.sin((double)(var2 * 5.0F)) * 0.25F) * f1;
                this.floatValues3[14] = MathHelper.sin((double)(var2 * 5.0F + 1.0F)) * 0.3F * f1;
                this.floatValues3[13] = 0.2F * f1;
                this.floatValues3[7] = MathHelper.sin((double)(var2 * 4.0F)) * 0.08F * f1;
        }
    }

    private void priv_gpn(int var1, Quaternionf var2, Vector3f var3, Quaternionf var4, float var5, float var6) {
        this.quaternionfs2[var1].set(var2).mul(this.quaternionfs[var1]);
        var4.transform(this.vector3fs[var1].set(var5, var6, 0.0F).mul(0.07F)).add(var3);
    }

    private void priv_xpn(int var1, float var2, float var3) {
        float f = this.floatValues2[var1];
        if (f < var2 || f > var3) {
            this.floatValues2[var1] = MathHelper.clamp(f, var2, var3);
            if ((f - this.floatValues2[var1]) * this.floatValues4[var1] > 0.0F) {
                this.floatValues4[var1] = 0.0F;
            }
        }
    }

    private void priv_tpn() {
        if (this.dataBv == null) {
            this.feet.set(this.vector3f);
            this.floatValue8 = 0.0F;
            this.floatValue9 = 0.0F;
            this.floatValue10 = 0.0F;
            this.priv_dpn();
        } else {
            MenuPetPhysics.Data_bv menupetphysics$data_bv = this.dataBv;
            float f = menupetphysics$data_bv.duration();
            float f1 = Math.min(this.floatValue, f);
            float f2 = f > 0.0F ? f1 / f : 1.0F;
            this.floatValue15 = menupetphysics$data_bv.facing();
            this.floatValue8 = 0.0F;
            this.floatValue9 = 0.0F;
            this.floatValue10 = 0.0F;
            switch (menupetphysics$data_bv.kind()) {
                case POSE:
                    this.feet.set(menupetphysics$data_bv.from());
                    this.priv_jpn(menupetphysics$data_bv.pose(), f1, f, f2);
                    break;
                case WALK:
                    this.priv_cpn(menupetphysics$data_bv, f1);
                    break;
                case JUMP:
                    float f3 = menupetphysics$data_bv.dive() ? 1.0F - (1.0F - f2) * (1.0F - f2) : f2;
                    this.feet
                        .set(
                            MathHelper.lerp(f3, menupetphysics$data_bv.from().x, menupetphysics$data_bv.to().x),
                            MathHelper.lerp(f2, menupetphysics$data_bv.from().y, menupetphysics$data_bv.to().y)
                                + 4.0F * menupetphysics$data_bv.height() * f2 * (1.0F - f2),
                            MathHelper.lerp(f3, menupetphysics$data_bv.from().z, menupetphysics$data_bv.to().z)
                        );
                    float f4 = MathHelper.sin((double)((float) Math.PI * f2));
                    float f5 = priv_dpo(f2);
                    this.floatValue8 = menupetphysics$data_bv.flip() * (float) (Math.PI * 2) * f5;
                    this.floatValue9 = menupetphysics$data_bv.twist() * (float) (Math.PI * 2) * f5;
                    this.floatValue10 = menupetphysics$data_bv.roll() * (float) (Math.PI * 2) * f5;
                    if (menupetphysics$data_bv.flip() != 0.0F) {
                        this.floatValues3[4] = -1.75F * f4;
                        this.floatValues3[5] = -1.7F * f4;
                        this.floatValues3[11] = 2.2F * f4;
                        this.floatValues3[12] = 2.1F * f4;
                        this.floatValues3[2] = -1.2F * f4;
                        this.floatValues3[3] = -1.2F * f4;
                        this.floatValues3[9] = 1.3F * f4;
                        this.floatValues3[10] = 1.3F * f4;
                        this.floatValues3[0] = -0.07F - 0.2F * f4;
                        this.floatValues3[1] = 0.07F + 0.2F * f4;
                        this.floatValues3[13] = 0.55F * f4;
                    } else if (menupetphysics$data_bv.roll() != 0.0F) {
                        this.floatValues3[0] = -2.75F;
                        this.floatValues3[1] = 2.75F;
                        this.floatValues3[6] = 0.1F + 0.5F * f4;
                        this.floatValues3[14] = -Math.signum(menupetphysics$data_bv.roll()) * 0.25F * f4;
                    } else if (menupetphysics$data_bv.twist() != 0.0F) {
                        this.floatValues3[0] = -0.03F;
                        this.floatValues3[1] = 0.03F;
                        this.floatValues3[2] = -0.35F * f4;
                        this.floatValues3[3] = -0.35F * f4;
                        this.floatValues3[9] = 1.7F * f4;
                        this.floatValues3[10] = 1.7F * f4;
                        this.floatValues3[11] = 0.3F * f4;
                        this.floatValues3[12] = 0.3F * f4;
                        this.floatValues3[15] = -Math.signum(menupetphysics$data_bv.twist())
                            * 0.35F
                            * MathHelper.sin((double)((float) (Math.PI * 2) * f2));
                    } else {
                        this.floatValues3[0] = -0.07F - 2.4F * f4;
                        this.floatValues3[1] = -this.floatValues3[0];
                        this.floatValues3[9] = 0.3F + 0.4F * f4;
                        this.floatValues3[10] = 0.3F + 0.4F * f4;
                        this.floatValues3[4] = 0.55F * f4 - 0.5F * f4 * f4;
                        this.floatValues3[5] = -0.4F * f4 - 0.4F * f4 * f4;
                        this.floatValues3[11] = 1.2F * f4;
                        this.floatValues3[12] = 0.9F * f4;
                        this.floatValues3[13] = -0.15F * f4 + 0.2F * (1.0F - f2) * (1.0F - f2);
                    }
            }
        }
    }

    private static float priv_bpo(Vector3f var0, Vector3f var1) {
        return 0.5F + Math.max(var1.y - var0.y, 0.0F) * 0.5F;
    }

    private float priv_cpo() {
        return this.vector3f.x - this.floatValue6;
    }

    private static float priv_kpo(float var0, float var1, float var2, float var3) {
        return var0 + priv_hpo(var1 - var0) * (1.0F - (float)Math.exp((double)(-var3 * var2)));
    }

    private static Vector3f[] priv_upn() {
        ArrayList<Vector3f> arraylist = new ArrayList<>();

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            for (int b1 = -1; b1 <= 1; b1 += 2) {
                arraylist.add(new Vector3f((float)(4 * b0), 20.0F, (float)(4 * b1)));
                arraylist.add(new Vector3f((float)(4 * b0), 12.0F, (float)(4 * b1)));
                arraylist.add(new Vector3f((float)(4 * b0), 0.0F, (float)(2 * b1)));
                arraylist.add(new Vector3f((float)(4 * b0), -12.0F, (float)(2 * b1)));
                arraylist.add(new Vector3f((float)(8 * b0), 10.0F, (float)(2 * b1)));
                arraylist.add(new Vector3f((float)(8 * b0), -2.0F, (float)(2 * b1)));
            }
        }

        return arraylist.toArray(new Vector3f[0]);
    }

    private Vector3f priv_ppm() {
        float f = this.vector3f7.x + this.vector3f10.x;
        return new Vector3f(f, Math.max(this.vector3f7.y + this.vector3f10.y, this.priv_fpm(f, this.floatValue21) + 2.35F), this.floatValue21);
    }

    private void priv_bbpm() {
        Arrays.fill(this.floatValues, 0.0F);
        Arrays.fill(this.flags, true);
        this.flags[7] = false;
        this.flags[8] = false;
        switch (this.modeCx) {
            case BACK:
                this.floatValues[0] = -this.priv_upm(0.3F, 2.4F);
                this.floatValues[1] = this.priv_upm(0.3F, 2.4F);
                this.floatValues[2] = -this.priv_upm(0.0F, 0.3F);
                this.floatValues[3] = -this.priv_upm(0.0F, 0.3F);
                this.floatValues[9] = this.priv_upm(0.0F, 0.5F);
                this.floatValues[10] = this.priv_upm(0.0F, 0.5F);
                this.floatValues[4] = -this.priv_upm(0.0F, 0.7F);
                this.floatValues[5] = -this.priv_upm(0.0F, 0.4F);
                this.floatValues[11] = -this.floatValues[4] * this.priv_upm(0.0F, 1.8F);
                this.floatValues[12] = -this.floatValues[5] * this.priv_upm(0.0F, 1.8F);
                this.floatValues[13] = this.priv_upm(0.0F, 0.15F);
                break;
            case BELLY:
                this.floatValues[0] = -this.priv_upm(0.2F, 2.8F);
                this.floatValues[1] = this.priv_upm(0.2F, 2.8F);
                this.floatValues[2] = this.priv_upm(0.0F, 0.3F);
                this.floatValues[3] = this.priv_upm(0.0F, 0.3F);
                this.floatValues[9] = this.priv_upm(0.0F, 0.15F);
                this.floatValues[10] = this.priv_upm(0.0F, 0.15F);
                this.floatValues[4] = this.priv_upm(0.0F, 0.3F);
                this.floatValues[5] = this.priv_upm(0.0F, 0.3F);
                this.floatValues[11] = this.priv_upm(0.0F, 1.4F);
                this.floatValues[12] = this.priv_upm(0.0F, 1.4F);
                this.floatValues[13] = -this.priv_upm(0.0F, 0.3F);
        }

        this.floatValues[6] = this.priv_upm(0.05F, 0.45F);
        this.floatValues[14] = this.priv_vpm(0.0F, 0.3F);
        this.floatValues[15] = this.priv_vpm(0.0F, 0.1F);
        this.floatValue57 = this.priv_vpm(0.1F, 0.5F);
        this.floatValue58 = this.modeCx == MenuPetPhysics.Mode_cx.BACK ? this.priv_upm(0.0F, 0.35F) : -this.priv_upm(0.0F, 0.35F);
    }

    private void priv_wpn(Vector3f[] var1) {
        int i = var1.length - 1;
        int j = 1 + this.random.nextInt(Math.min(var1.length, 6));
        this.priv_aapn(MenuPetPhysics.Pose.CROUCH, 0.18F, 0.0F);
        this.priv_apo(var1[i], 0.62F, priv_bpo(this.vector3f3, var1[i]), 0.0F, 0.0F, 0.0F, 0.0F, false);
        this.priv_aapn(MenuPetPhysics.Pose.LAND, 0.2F, 0.0F);

        for (int k = 1; k < j; k++) {
            this.priv_apo(var1[i - k], 0.45F, 0.6F, 0.0F, 0.0F, 0.0F, 0.0F, false);
            this.priv_aapn(MenuPetPhysics.Pose.BALANCE, 0.22F + this.random.nextFloat() * 0.2F, 0.0F);
        }

        Vector3f vector3fx = new Vector3f(this.vector3f3);
        switch (this.random.nextInt(4)) {
            case 0:
                this.priv_aapn(MenuPetPhysics.Pose.CROUCH, 0.15F, 0.0F);
                this.priv_apo(vector3fx, 0.8F, 1.35F, -1.0F, 0.0F, 0.0F, 0.0F, false);
                this.priv_aapn(MenuPetPhysics.Pose.LAND, 0.28F, 0.0F);
                break;
            case 1:
                this.priv_aapn(MenuPetPhysics.Pose.CROUCH, 0.15F, 0.0F);
                this.priv_apo(vector3fx, 0.65F, 1.0F, 0.0F, this.random.nextBoolean() ? 1.0F : -1.0F, 0.0F, 0.0F, false);
                this.priv_aapn(MenuPetPhysics.Pose.LAND, 0.25F, 0.0F);
                break;
            case 2:
                this.priv_aapn(MenuPetPhysics.Pose.CHEER, 1.4F, 0.0F);
                break;
            default:
                this.priv_aapn(MenuPetPhysics.Pose.BALANCE, 0.5F, 0.0F);
        }

        for (int l = j - 2; l >= 0; l--) {
            this.priv_apo(var1[i - l], 0.45F, 0.6F, 0.0F, 0.0F, 0.0F, 0.0F, false);
            this.priv_aapn(MenuPetPhysics.Pose.BALANCE, 0.18F + this.random.nextFloat() * 0.15F, 0.0F);
        }

        this.priv_aapn(MenuPetPhysics.Pose.CROUCH, 0.12F, 0.0F);
        if (this.random.nextInt(3) == 0) {
            this.priv_apo(this.vector3f, 0.8F, 1.3F, -1.0F, 0.0F, 0.0F, 0.0F, false);
        } else {
            this.priv_apo(this.vector3f, 0.58F, 0.8F, 0.0F, 0.0F, 0.0F, 0.0F, false);
        }

        this.priv_aapn(MenuPetPhysics.Pose.LAND, 0.3F, 0.0F);
    }

    private static float priv_mpm(Quaternionf var0) {
        float f = 0.0F;
        Vector3f vector3fx = new Vector3f();

        for (Vector3f vector3f1 : VECTOR3FS) {
            f = Math.min(f, var0.transform(vector3fx.set(vector3f1)).y);
        }

        return -f * 0.07F;
    }

    private void priv_opn(Vector3f var1) {
        Quaternionf quaternionfx = this.priv_ipn();
        float f = this.flag9 ? 5.5F : 6.0F;
        this.priv_gpn(7, quaternionfx, var1, quaternionfx, 0.0F, 0.0F);
        this.priv_gpn(2, this.quaternionfs2[7], this.vector3fs[7], this.quaternionfs2[7], 0.0F, 6.0F);
        this.priv_gpn(0, this.quaternionfs2[2], this.vector3fs[2], this.quaternionfs2[2], 0.0F, 6.0F);
        this.priv_gpn(1, this.quaternionfs2[2], this.vector3fs[2], this.quaternionfs2[2], 0.0F, 6.0F);
        this.priv_gpn(3, this.quaternionfs2[2], this.vector3fs[2], this.quaternionfs2[2], -f, 4.0F);
        this.priv_gpn(4, this.quaternionfs2[2], this.vector3fs[2], this.quaternionfs2[2], f, 4.0F);
        this.priv_gpn(8, this.quaternionfs2[3], this.vector3fs[3], this.quaternionfs2[3], 0.0F, -4.0F);
        this.priv_gpn(9, this.quaternionfs2[4], this.vector3fs[4], this.quaternionfs2[4], 0.0F, -4.0F);
        this.priv_gpn(5, quaternionfx, var1, quaternionfx, -2.0F, 0.0F);
        this.priv_gpn(6, quaternionfx, var1, quaternionfx, 2.0F, 0.0F);
        this.priv_gpn(10, this.quaternionfs2[5], this.vector3fs[5], this.quaternionfs2[5], 0.0F, -6.0F);
        this.priv_gpn(11, this.quaternionfs2[6], this.vector3fs[6], this.quaternionfs2[6], 0.0F, -6.0F);
    }

    private void priv_ypm() {
        float f = Math.max(-this.vector3f5.y, 0.0F);
        this.floatValue24 = f;
        this.priv_qpn(Math.min(f / 12.0F, 1.0F));
        this.quaternionf3.set(this.priv_ipn());
        Vector3f vector3fx = this.quaternionf3.transform(new Vector3f(0.0F, 1.0F, 0.0F));
        float f1 = Math.abs(this.vector3f5.x) > 0.3F ? Math.signum(this.vector3f5.x) : (this.random.nextBoolean() ? 1.0F : -1.0F);
        this.flag7 = vector3fx.y > 0.8F && f < 12.0F && Math.abs(this.vector3f5.x) < 5.0F;
        this.floatValue59 = this.flag7 && !(f > 6.5F) ? 0.0F : 1.0F;
        if (this.flag7) {
            this.floatValue23 = 0.0F;
            this.quaternionf4.identity();
        } else {
            this.modeCx = MenuPetPhysics.Mode_cx.values()[this.random.nextInt(MenuPetPhysics.Mode_cx.values().length)];
            float f2 = this.priv_vpm(0.0F, 0.4F);
            switch (this.modeCx) {
                case BACK:
                    this.floatValue23 = -f1 * (float) (Math.PI / 2) + f2;
                    this.quaternionf4.rotationY(this.floatValue23).rotateX((float) (-Math.PI / 2));
                    break;
                case BELLY:
                    this.floatValue23 = f1 * (float) (Math.PI / 2) + f2;
                    this.quaternionf4.rotationY(this.floatValue23).rotateX((float) (Math.PI / 2));
            }

            this.priv_bbpm();
        }

        this.floatValue53 = 24.0F * this.priv_upm(0.7F, 1.35F);
        this.floatValue54 = this.priv_upm(0.18F, 0.42F);
        this.floatValue55 = this.priv_upm(0.7F, 1.9F);
        this.flag8 = this.modeCx == MenuPetPhysics.Mode_cx.BACK && this.random.nextInt(3) == 0;
        this.floatValue56 = this.flag8 ? 0.35F : this.priv_upm(0.4F, 0.75F);
        float f3 = Math.min(Math.abs(this.quaternionf3.dot(this.quaternionf4)), 1.0F);
        this.floatValue46 = Math.max(2.0F * (float)Math.acos((double)f3), 0.05F);
        this.floatValue44 = 0.0F;
        this.floatValue45 = Math.abs(this.floatValue43) * 0.3F / this.floatValue46;
        this.flag6 = false;
        this.quaternionf2.set(this.quaternionf3);
        this.floatValue22 = 0.0F;
        this.floatValue47 = 0.0F;
        this.floatValue48 = this.flag7 ? 0.0F : Math.min(f * this.priv_upm(0.14F, 0.26F), 3.5F);
        this.floatValue49 = this.vector3f5.x * this.priv_upm(0.25F, 0.55F);
        this.floatValue50 = 0.0F;
        this.floatValue51 = 0.0F;
        this.floatValue52 = -1.0F;
        this.vector3f5.zero();
        this.floatValue43 = 0.0F;
        this.floatValue38 = 0.0F;
        this.flag5 = false;
        this.modeBu = MenuPetPhysics.Mode_bu.KNOCKED;
        this.floatValue60 = 0.0F;
    }

    private void priv_cpn(MenuPetPhysics.Data_bv var1, float var2) {
        float f = var1.from().distance(var1.to());
        float f1 = Math.min(var1.speed(), f / 0.2F);
        float f2 = f1 / 0.2F;
        float f3 = var1.duration();
        float f4;
        if (var2 < 0.2F) {
            f4 = 0.5F * f2 * var2 * var2;
        } else if (var2 > f3 - 0.2F) {
            float f5 = f3 - var2;
            f4 = f - 0.5F * f2 * f5 * f5;
        } else {
            f4 = f1 * (var2 - 0.1F);
        }

        float f11 = f > 0.0F ? MathHelper.clamp(f4 / f, 0.0F, 1.0F) : 1.0F;
        this.feet.set(var1.from()).lerp(var1.to(), f11);
        this.feet.y = this.priv_fpm(this.feet.x, this.feet.z);
        float f6 = MathHelper.clamp(Math.min(var2, f3 - var2) / 0.2F, 0.0F, 1.0F);
        float f7 = MathHelper.clamp((var1.speed() - 3.2F) / 2.3F, 0.0F, 1.0F);
        float f8 = f4 * MathHelper.lerp(f7, 3.3F, 2.8F);
        float f9 = MathHelper.sin((double)f8) * MathHelper.lerp(f7, 0.9F, 1.15F) * f6;
        this.floatValues3[4] = f9;
        this.floatValues3[5] = -f9;
        this.floatValues3[2] = -f9 * MathHelper.lerp(f7, 0.8F, 1.2F);
        this.floatValues3[3] = f9 * MathHelper.lerp(f7, 0.8F, 1.2F);
        this.floatValues3[0] = -0.07F - 0.12F * f7 * f6;
        this.floatValues3[1] = -this.floatValues3[0];
        this.floatValues3[7] = MathHelper.lerp(f7, 0.16F, 0.32F) * f6;
        float f10 = MathHelper.lerp(f7, 1.0F, 1.6F);
        this.floatValues3[11] = f6 * (0.15F + Math.max(0.0F, MathHelper.sin((double)(f8 + 2.0F))) * f10);
        this.floatValues3[12] = f6 * (0.15F + Math.max(0.0F, MathHelper.sin((double)(f8 + 2.0F + (float) Math.PI))) * f10);
        this.floatValues3[9] = 0.15F + MathHelper.lerp(f7, 0.45F, 1.5F) * f6;
        this.floatValues3[10] = this.floatValues3[9];
        this.floatValues3[13] = MathHelper.lerp(f7, 0.04F, 0.14F) * f6;
        this.floatValues3[15] = MathHelper.sin((double)f8) * MathHelper.lerp(f7, 0.18F, 0.3F) * f6;
        this.floatValues3[14] = MathHelper.cos((double)f8) * 0.05F * f6;
        this.floatValue16 = Math.abs(MathHelper.sin((double)f8)) * MathHelper.lerp(f7, 0.05F, 0.1F) * f6;
        this.floatValue15 = (float)MathHelper.atan2((double)(var1.to().x - var1.from().x), (double)(var1.to().z - var1.from().z));
    }

    private static float priv_jpo(float var0, float var1, float var2) {
        return priv_dpo(Math.min(var0 / var2, 1.0F)) * priv_dpo(Math.min((var1 - var0) / var2, 1.0F));
    }

    private void priv_apn(float var1) {
        float f = 1.0F - var1;
        float f1 = this.floatValue4 * 11.0F;

        for (int i = 0; i < 16; i++) {
            if (this.flags[i]) {
                this.floatValues3[i] = this.floatValues[i] * var1;
            }
        }

        this.floatValues3[0] = this.floatValues3[0] + -2.2F * f;
        this.floatValues3[1] = this.floatValues3[1] + 2.2F * f;
        this.floatValues3[9] = this.floatValues3[9] + (0.6F + MathHelper.sin((double)f1) * 0.5F) * f;
        this.floatValues3[10] = this.floatValues3[10] + (0.6F - MathHelper.sin((double)f1) * 0.5F) * f;
        this.floatValues3[11] = this.floatValues3[11] + Math.max(0.0F, MathHelper.sin((double)(f1 * 0.8F))) * 1.2F * f;
        this.floatValues3[12] = this.floatValues3[12] + Math.max(0.0F, -MathHelper.sin((double)(f1 * 0.8F))) * 1.2F * f;
        this.floatValues3[13] = this.floatValues3[13] + MathHelper.sin((double)(this.floatValue4 * 2.2F)) * 0.035F * var1 + 0.3F * f;
        float f2 = MathHelper.clamp(1.0F - this.floatValue50 / 0.5F, 0.0F, 1.0F) * var1;
        this.floatValues3[4] = this.floatValues3[4] + MathHelper.sin((double)(this.floatValue4 * 14.0F)) * 0.12F * f2;
        this.floatValues3[5] = this.floatValues3[5] - MathHelper.sin((double)(this.floatValue4 * 14.0F)) * 0.12F * f2;
        this.floatValues3[11] = this.floatValues3[11] + Math.max(0.0F, MathHelper.sin((double)(this.floatValue4 * 9.0F))) * 0.3F * f2;
        this.floatValue18 = this.floatValue57 * var1 + MathHelper.sin((double)(this.floatValue4 * 5.0F)) * 0.2F * f;
        this.floatValue19 = this.floatValue58 * var1;
    }

    private void priv_zpn(float var1) {
        if (!(var1 <= 0.0F)) {
            if (this.modeBu != MenuPetPhysics.Mode_bu.NORMAL) {
                this.vector3f13.set(this.feet);
                this.vector3f14.zero();
                this.vector3f15.zero();
            } else {
                Vector3f vector3fx = new Vector3f(this.feet).sub(this.vector3f13).div(var1);
                this.vector3f13.set(this.feet);
                if (vector3fx.lengthSquared() > 400.0F) {
                    vector3fx.zero();
                }

                Vector3f vector3f1 = new Vector3f(this.vector3f14).lerp(vector3fx, 1.0F - (float)Math.exp((double)(-18.0F * var1)));
                this.vector3f15.set(vector3f1).sub(this.vector3f14).div(var1);
                float f = this.vector3f15.length();
                if (f > 40.0F) {
                    this.vector3f15.mul(40.0F / f);
                }

                this.vector3f14.set(vector3f1);
                boolean flagx = this.dataBv != null && this.dataBv.kind() == MenuPetPhysics.Kind.JUMP;
                if (!flagx) {
                    float f1 = this.vector3f15.x * MathHelper.sin((double)this.floatValue11)
                        + this.vector3f15.z * MathHelper.cos((double)this.floatValue11);
                    float f2 = this.vector3f15.x * MathHelper.cos((double)this.floatValue11)
                        - this.vector3f15.z * MathHelper.sin((double)this.floatValue11);
                    this.floatValues3[7] = this.floatValues3[7] + MathHelper.clamp(-f1 * 0.012F, -0.2F, 0.2F);
                    this.floatValues3[0] = this.floatValues3[0] + MathHelper.clamp(f2 * 0.02F, -0.4F, 0.4F);
                    this.floatValues3[1] = this.floatValues3[1] + MathHelper.clamp(f2 * 0.02F, -0.4F, 0.4F);
                    this.floatValue31 = this.floatValue31 + MathHelper.clamp(f2 * 0.05F, -2.0F, 2.0F) * var1 * 10.0F;
                    this.floatValue33 = this.floatValue33 - MathHelper.clamp(f1 * 0.04F, -2.0F, 2.0F) * var1 * 10.0F;
                }
            }
        }
    }

    private void priv_hpn(float var1) {
        this.floatValue16 = -0.13F * var1;
        this.floatValues3[4] = -0.6F * var1;
        this.floatValues3[5] = -0.55F * var1;
        this.floatValues3[11] = 1.2F * var1;
        this.floatValues3[12] = 1.1F * var1;
        this.floatValues3[2] = 0.75F * var1;
        this.floatValues3[3] = 0.75F * var1;
        this.floatValues3[9] = 0.2F;
        this.floatValues3[10] = 0.2F;
        this.floatValues3[7] = 0.12F * var1;
        this.floatValues3[13] = 0.3F * var1;
    }

    private void priv_spn(float var1, float var2, float var3, float var4) {
        int i = Math.max(1, (int)Math.ceil((double)(var1 / 0.008333334F)));
        float f = var1 / (float)i;

        for (int j = 0; j < i; j++) {
            for (int k = 0; k < this.floatValues2.length; k++) {
                this.floatValues4[k] = this.floatValues4[k] + priv_rpn(this.floatValues3[k] - this.floatValues2[k], this.floatValues4[k], 420.0F, 0.42F) * f;
                this.floatValues2[k] = this.floatValues2[k] + this.floatValues4[k] * f;
            }

            this.floatValue26 = this.floatValue26 + priv_rpn(this.floatValue16 - this.floatValue14, this.floatValue26, 380.0F, 0.3F) * f;
            this.floatValue14 = this.floatValue14 + this.floatValue26 * f;
            this.floatValue27 = this.floatValue27 + priv_rpn(priv_hpo(var2 - this.floatValue11), this.floatValue27, 120.0F, 0.55F) * f;
            this.floatValue11 = this.floatValue11 + this.floatValue27 * f;
            this.floatValue28 = this.floatValue28 + priv_rpn(var3 - this.floatValue12, this.floatValue28, 90.0F, 0.45F) * f;
            this.floatValue12 = this.floatValue12 + this.floatValue28 * f;
            this.floatValue29 = this.floatValue29 + priv_rpn(var4 - this.floatValue13, this.floatValue29, 90.0F, 0.45F) * f;
            this.floatValue13 = this.floatValue13 + this.floatValue29 * f;
            this.floatValue31 = this.floatValue31 + priv_rpn(-this.floatValue30, this.floatValue31, 160.0F, 0.22F) * f;
            this.floatValue30 = this.floatValue30 + this.floatValue31 * f;
            this.floatValue33 = this.floatValue33 + priv_rpn(-this.floatValue32, this.floatValue33, 160.0F, 0.22F) * f;
            this.floatValue32 = this.floatValue32 + this.floatValue33 * f;
        }

        this.priv_xpn(13, -0.7F, 1.2F);
        this.priv_xpn(14, -0.6F, 0.6F);
        this.priv_xpn(15, -0.7F, 0.7F);
        this.priv_xpn(11, -0.1F, 2.5F);
        this.priv_xpn(12, -0.1F, 2.5F);
        this.priv_xpn(9, -0.3F, 2.6F);
        this.priv_xpn(10, -0.3F, 2.6F);
        this.priv_xpn(4, -2.6F, 1.6F);
        this.priv_xpn(5, -2.6F, 1.6F);
        this.priv_xpn(6, -0.3F, 1.2F);
        this.priv_xpn(8, -0.8F, 1.4F);
        this.floatValue30 = MathHelper.clamp(this.floatValue30, -0.25F, 0.25F);
        this.floatValue32 = MathHelper.clamp(this.floatValue32, -0.25F, 0.25F);
    }

    private static float priv_dpo(float var0) {
        float f = MathHelper.clamp(var0, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private void priv_mpn() {
        this.flag = false;
        this.floatValue2 = 0.0F;
        this.floatValue3 = 3.5F + this.random.nextFloat() * 4.0F;
        this.floatValue = 0.0F;
    }

    private static float priv_hpo(float var0) {
        return MathHelper.wrapDegrees((float)Math.toDegrees((double)var0)) * (float) (Math.PI / 180.0);
    }

    private void priv_bpn(MenuPetPhysics.Pose var1, float var2) {
        this.quaternionf.set(this.priv_ipn());
        this.floatValue22 = 1.0F;
        this.modeBu = MenuPetPhysics.Mode_bu.NORMAL;
        this.floatValue11 = this.floatValue23;
        this.floatValue27 = 0.0F;
        this.floatValue10 = 0.0F;
        float f = this.priv_fpm(this.vector3f4.x, this.vector3f4.z);
        this.feet.set(this.vector3f4.x, f, this.vector3f4.z);
        this.floatValue14 = this.vector3f4.y - 0.84000003F - f;
        this.priv_npn(false);
        if (var2 > 0.0F) {
            this.priv_aapn(var1, var2, 0.0F);
        }

        this.priv_bbpn(new Vector3f(this.vector3f.x, this.vector3f.y, this.feet.z), 5.5F);
        this.priv_bbpn(this.vector3f, 5.5F);
        this.priv_ypn();
    }

    private void priv_kpn(float var1, float var2) {
        float f = 0.45F;
        int i = (int)(var1 / f) % 4;
        float f1 = var1 % f / f;
        float f2 = priv_dpo(Math.min(f1 * 3.5F, 1.0F)) * priv_dpo(Math.min((1.0F - f1) * 2.2F, 1.0F)) * var2;
        this.floatValues3[2] = -1.0F * var2;
        this.floatValues3[3] = -1.0F * var2;
        this.floatValues3[0] = MathHelper.lerp(var2, this.floatValues3[0], -0.25F);
        this.floatValues3[1] = MathHelper.lerp(var2, this.floatValues3[1], 0.25F);
        this.floatValues3[4] = 0.15F * var2;
        this.floatValues3[5] = -0.25F * var2;
        this.floatValues3[11] = 0.35F * var2;
        this.floatValues3[12] = 0.35F * var2;
        this.floatValues3[9] = 1.7F * var2;
        this.floatValues3[10] = 1.7F * var2;
        float f3 = MathHelper.sin((double)((float) Math.PI * Math.min(f1 * 2.0F, 1.0F))) * var2;
        switch (i) {
            case 0:
                this.floatValues3[2] = MathHelper.lerp(f2, this.floatValues3[2], -1.6F);
                this.floatValues3[9] = MathHelper.lerp(f2, this.floatValues3[9], 0.0F);
                this.floatValues3[15] = 0.35F * f2;
                break;
            case 1:
                this.floatValues3[3] = MathHelper.lerp(f2, this.floatValues3[3], -1.6F);
                this.floatValues3[10] = MathHelper.lerp(f2, this.floatValues3[10], 0.0F);
                this.floatValues3[15] = -0.35F * f2;
                break;
            case 2:
                this.floatValues3[4] = MathHelper.lerp(Math.max(f2, f3), this.floatValues3[4], -1.45F);
                this.floatValues3[11] = 1.6F * f3 * (1.0F - f2) + 0.1F;
                this.floatValues3[13] = -0.2F * f2;
                this.floatValues3[7] = -0.1F * f2;
                break;
            default:
                this.floatValues3[5] = MathHelper.lerp(Math.max(f2, f3), this.floatValues3[5], -1.45F);
                this.floatValues3[12] = 1.6F * f3 * (1.0F - f2) + 0.1F;
                this.floatValues3[13] = -0.2F * f2;
                this.floatValues3[7] = -0.1F * f2;
        }
    }

    public boolean held() {
        return this.modeBu == MenuPetPhysics.Mode_bu.HELD || this.flag4;
    }

    public float planeZ() {
        return this.modeBu == MenuPetPhysics.Mode_bu.NORMAL ? this.feet.z : this.vector3f4.z;
    }

    public Vector3f feet() {
        return this.feet;
    }

    public float takeImpact() {
        float f = this.floatValue24;
        this.floatValue24 = 0.0F;
        return f;
    }

    public void drag(Vector3f var1) {
        if (this.flag4) {
            this.vector3f7.set(var1);
            if (var1.distance(this.vector3f12) >= 0.25F) {
                this.priv_qpm(this.vector3f12);
                this.vector3f7.set(var1);
            }
        } else if (this.modeBu == MenuPetPhysics.Mode_bu.HELD) {
            this.vector3f7
                .set(
                    MathHelper.clamp(var1.x, this.menuPets.screenLeft(this.floatValue21) + 0.6F, this.menuPets.screenRight(this.floatValue21) - 0.6F),
                    Math.min(var1.y, this.menuPets.screenTop(this.floatValue21) - 0.6F),
                    this.floatValue21
                );
        }
    }

    public boolean grab(Vector3f var1) {
        if (!this.priv_xpm(var1)) {
            return false;
        } else if (this.modeBu == MenuPetPhysics.Mode_bu.NORMAL) {
            this.flag4 = true;
            this.floatValue25 = 0.0F;
            this.vector3f12.set(var1);
            this.vector3f7.set(var1);
            return true;
        } else {
            this.priv_qpm(var1);
            return true;
        }
    }

    public void upload(MainMenuShaderRenderer var1, boolean var2) {
        this.flag9 = var2;
        Vector3f vector3fx = new Vector3f(this.feet).add(0.0F, this.floatValue14, 0.0F).add(VECTOR3F);
        this.priv_opn(vector3fx);

        for (int i = 0; i < 12; i++) {
            int j = 89 + i * 4;
            this.quaternionfs2[i].get(this.matrix3f);

            for (int k = 0; k < 3; k++) {
                this.matrix3f.getColumn(k, this.vector3f11);
                var1.set(j + k, this.vector3f11.x, this.vector3f11.y, this.vector3f11.z, 0.0F);
            }

            var1.set(j + 3, this.vector3fs[i].x, this.vector3fs[i].y, this.vector3fs[i].z, 0.07F);
        }

        var1.set(137, 1.0F, var2 ? 1.0F : 0.0F, this.floatValue59, 0.0F);
        var1.set(138, vector3fx.x, vector3fx.y, vector3fx.z, 2.6F);
    }

    private void priv_qpm(Vector3f var1) {
        this.flag4 = false;
        Quaternionf quaternionfx = this.priv_ipn();
        Vector3f vector3fx = quaternionfx.transform(new Vector3f(0.0F, 1.0F, 0.0F));
        boolean flagx = this.modeBu != MenuPetPhysics.Mode_bu.NORMAL && vector3fx.y < -0.2F;
        if (this.modeBu == MenuPetPhysics.Mode_bu.NORMAL) {
            this.vector3f4.set(this.feet).add(0.0F, this.floatValue14, 0.0F).add(VECTOR3F);
            this.floatValue21 = this.feet.z;
        } else {
            this.floatValue21 = this.vector3f4.z;
        }

        Vector3f vector3f1 = quaternionfx.transform(this.priv_wpm()).add(this.vector3f4);
        this.quaternionf.set(quaternionfx);
        this.floatValue22 = 1.0F;
        this.modeBu = MenuPetPhysics.Mode_bu.HELD;
        this.deque.clear();
        this.dataBv = null;
        this.flag = false;
        this.floatValue8 = 0.0F;
        this.floatValue9 = 0.0F;
        this.floatValue11 = 0.0F;
        this.floatValue27 = 0.0F;
        this.flag5 = flagx;
        this.floatValue38 = flagx ? 1.0F : 0.0F;
        this.floatValue39 = flagx
            ? MathHelper.clamp((float)MathHelper.atan2((double)vector3fx.x, (double)(-vector3fx.y)), -FLOAT_VALUE_38, FLOAT_VALUE_38)
            : 0.0F;
        this.floatValue40 = 0.0F;
        this.floatValue10 = flagx ? (float) Math.PI + this.floatValue39 : 0.0F;
        this.floatValue20 = 0.0F;
        this.vector3f7.set(var1);
        this.vector3f8.set(var1);
        this.vector3f9.set(this.vector3f4).sub(var1);
        if (flagx) {
            this.vector3f10.set(vector3f1).sub(var1);
        } else {
            this.vector3f10.zero();
        }

        this.floatValue41 = var1.x + this.vector3f10.x;
        this.floatValue42 = 0.0F;
        this.vector3f6.set(this.vector3f4);
        this.vector3f5.zero();
    }

    private static float priv_rpn(float var0, float var1, float var2, float var3) {
        return var2 * var0 - 2.0F * var3 * (float)Math.sqrt((double)var2) * var1;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_bv(
        MenuPetPhysics.Kind kind,
        MenuPetPhysics.Pose pose,
        Vector3f from,
        Vector3f to,
        float duration,
        float height,
        float speed,
        float flip,
        float twist,
        float roll,
        float facing,
        boolean dive
    ) {
        public boolean spinning() {
            return this.kind == MenuPetPhysics.Kind.JUMP && (this.flip != 0.0F || this.twist != 0.0F || this.roll != 0.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Kind {
        POSE,
        WALK,
        JUMP;
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_bu {
        NORMAL,
        HELD,
        FALL,
        KNOCKED;
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_cb {
        WAVE,
        DANCE,
        RUN,
        HOP,
        BACKFLIP,
        FRONTFLIP,
        TWIST,
        CARTWHEEL,
        SIT,
        STRETCH,
        KARATE;
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_cx {
        BACK,
        BELLY;
    }

    @Environment(EnvType.CLIENT)
    private static enum Pose {
        STAND,
        TURN,
        CROUCH,
        LAND,
        BALANCE,
        WAVE,
        DANCE,
        SIT,
        STRETCH,
        KARATE,
        CHEER,
        LOOK,
        DIZZY;
    }
}

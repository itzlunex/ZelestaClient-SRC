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
    private static final Vector3f[] VECTOR3FS = createBodyCorners();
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
    private final Quaternionf bodyRotation = new Quaternionf();
    private final Quaternionf bodyRotation2 = new Quaternionf();
    private final Quaternionf bodyRotation3 = new Quaternionf();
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
    private MenuPetPhysics.Mode_bu normal = MenuPetPhysics.Mode_bu.NORMAL;
    private MenuPetPhysics.Data_bv dataBv;
    private boolean flag;
    private boolean flag2 = true;
    private MenuPetPhysics.Mode_cb modeCb;
    private float floatValue;
    private float floatValue2;
    private float floatValue3 = 3.0F;
    private float floatValue4;
    private float screenLimitX;
    private float clearX;
    private float frontZ;
    private float floatValue8;
    private float floatValue9;
    private float floatValue10;
    private float facing2;
    private float floatValue12;
    private float floatValue13;
    private float floatValue14;
    private float angle;
    private float floatValue16;
    private float floatValue17;
    private float floatValue18;
    private float floatValue19;
    private boolean flag3;
    private float floatValue20;
    private float floatValue21;
    private float floatValue22;
    private float facing3;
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
    private float current;
    private float angle2;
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
    private float current2;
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
    private float current3;
    private final Vector3f vector3f16 = new Vector3f();
    private final Vector3f vector3f17 = new Vector3f();

    public void place(Vector3f playerSpot, float screenLimitX, float clearX, float frontZ) {
        this.vector3f.set(playerSpot);
        this.feet.set(playerSpot);
        this.screenLimitX = screenLimitX;
        this.clearX = clearX;
        this.frontZ = frontZ;
        this.normal = MenuPetPhysics.Mode_bu.NORMAL;
        this.deque.clear();
        this.dataBv = null;
        this.flag = false;
        this.flag5 = false;
        this.current = 0.0F;
        this.floatValue22 = 0.0F;
        this.floatValue8 = 0.0F;
        this.floatValue9 = 0.0F;
        this.floatValue10 = 0.0F;
        this.floatValue2 = 0.0F;
        this.floatValue3 = Math.min(this.floatValue3, 3.0F);
    }

    public MenuPetPhysics(MenuPets menuPets) {
        this.menuPets = menuPets;

        for (int i = 0; i < 12; i++) {
            this.quaternionfs[i] = new Quaternionf();
            this.quaternionfs2[i] = new Quaternionf();
            this.vector3fs[i] = new Vector3f();
        }
    }

    public void update(float delta, Vector3f vector3f, Vector3f[] vector3fs) {
        this.floatValue4 += delta;
        if (this.flag4) {
            this.floatValue25 += delta;
            if (this.floatValue25 >= 0.25F) {
                Vector3f vector3f2 = new Vector3f(this.vector3f7);
                this.release(this.vector3f12);
                this.vector3f7.set(vector3f2);
            }
        }

        this.floatValue22 = this.floatValue22 < 0.001F ? 0.0F : this.floatValue22 * (float)Math.exp((double)(-10.0F * delta));
        this.floatValue59 = Math.max(0.0F, this.floatValue59 - delta / 0.5F);
        this.vector3f2.set(vector3f);
        this.angle = 0.0F;
        this.floatValue16 = 0.0F;
        this.floatValue17 = 0.0F;
        this.floatValue18 = 0.0F;
        this.floatValue19 = 0.0F;
        this.flag3 = this.normal == MenuPetPhysics.Mode_bu.NORMAL;
        this.applyBreathing();
        switch (this.normal) {
            case NORMAL:
                this.updateNormal(delta, vector3fs);
                break;
            case HELD:
                this.updateHeld(delta);
                break;
            case FALL:
                this.updateFall(delta);
                break;
            case KNOCKED:
                this.updateKnocked(delta);
        }

        this.updateLook(delta);
        this.updateAnimation(delta);
        if (this.normal == MenuPetPhysics.Mode_bu.HELD) {
            this.clampHeldPosition();
        }

        if (this.normal == MenuPetPhysics.Mode_bu.KNOCKED) {
            this.vector3f4.y = this.vector3f4.y + this.resolveGroundPenetration();
        }

        if (this.normal != MenuPetPhysics.Mode_bu.NORMAL) {
            this.floatValue14 = 0.0F;
            this.floatValue26 = 0.0F;
            this.feet.set(this.vector3f4).sub(VECTOR3F);
            if (delta > 0.0F) {
                this.vector3f5
                    .lerp(
                        new Vector3f(this.vector3f4).sub(this.vector3f6).div(delta),
                        this.normal == MenuPetPhysics.Mode_bu.HELD ? 1.0F - (float)Math.exp((double)(-20.0F * delta)) : 1.0F
                    );
            }

            this.vector3f6.set(this.vector3f4);
        }
    }

    public void release() {
        if (this.flag4) {
            this.flag4 = false;
            this.chooseIdleAction();
        } else if (this.normal == MenuPetPhysics.Mode_bu.HELD) {
            float length = this.vector3f5.length();
            if (length > 14.0F) {
                this.vector3f5.mul(14.0F / length);
            }

            this.vector3f5.z = 0.0F;
            float f1 = this.vector3f4.y - 0.84000003F - this.surfaceAt(this.vector3f4.x, this.vector3f4.z);
            if (this.current < 0.5F && f1 < 0.9F && this.vector3f5.length() < 4.0F) {
                this.standUp(f1);
            } else {
                this.normal = MenuPetPhysics.Mode_bu.FALL;
                this.floatValue60 = 0.0F;
                this.floatValue43 = MathHelper.clamp(this.floatValue40 * 0.4F * this.current, -2.0F, 2.0F);
            }
        }
    }

    private void chooseIdleAction() {
        if (this.normal == MenuPetPhysics.Mode_bu.NORMAL && !this.flag) {
            if (this.dataBv != null && this.dataBv.kind() == MenuPetPhysics.Kind.WALK) {
                this.planDetour();
            } else if (this.dataBv == null || this.dataBv.kind() != MenuPetPhysics.Kind.JUMP) {
                ArrayList list = new ArrayList<>(List.of(MenuPetPhysics.Mode_cb.BACKFLIP, MenuPetPhysics.Mode_cb.FRONTFLIP, MenuPetPhysics.Mode_cb.TWIST));
                if (this.feet.distance(this.vector3f) < 0.05F && this.roomRight() >= 2.2F) {
                    list.add(MenuPetPhysics.Mode_cb.CARTWHEEL);
                }

                this.startAction((MenuPetPhysics.Mode_cb)list.get(this.random.nextInt(list.size())), new Vector3f[0]);
            }
        }
    }

    private float surfaceAt(float x, float z) {
        return this.menuPets.surfaceAt(x, z);
    }

    private float roomRight() {
        return this.screenLimitX - this.vector3f.x;
    }

    private void startAction(MenuPetPhysics.Mode_cb mode, Vector3f[] vector3fs) {
        this.modeCb = mode;
        this.clearPlan(mode == MenuPetPhysics.Mode_cb.HOP);
        Vector3f vector3f = new Vector3f(this.feet);
        switch (mode) {
            case WAVE:
                this.queuePose(MenuPetPhysics.Pose.WAVE, 2.6F, 0.0F);
                break;
            case DANCE:
                this.queuePose(MenuPetPhysics.Pose.DANCE, 4.2F, 0.0F);
                break;
            case RUN:
                float roomRight = Math.min(3.5F, this.roomRight());
                float roomLeft = Math.min(2.0F, this.roomLeft());
                this.queueWalk(roomRight >= 1.2F ? new Vector3f(this.vector3f).add(roomRight, 0.0F, 0.0F) : new Vector3f(this.vector3f).sub(roomLeft, 0.0F, 0.0F), 3.2F);
                this.queuePose(MenuPetPhysics.Pose.LOOK, 1.4F, 0.0F);
                break;
            case HOP:
                this.planHops(vector3fs);
                break;
            case BACKFLIP:
            case FRONTFLIP:
                float facing = this.random.nextInt(3) == 0 ? 0.0F : (this.random.nextBoolean() ? (float) (Math.PI / 2) : (float) (-Math.PI / 2));
                if (facing != 0.0F) {
                    this.queuePose(MenuPetPhysics.Pose.TURN, 0.35F, facing);
                }

                this.queuePose(MenuPetPhysics.Pose.CROUCH, 0.18F, facing);
                this.queueJump(vector3f, 0.85F, 1.55F, mode == MenuPetPhysics.Mode_cb.BACKFLIP ? -1.0F : 1.0F, 0.0F, 0.0F, facing, false);
                this.queuePose(MenuPetPhysics.Pose.LAND, 0.3F, facing);
                break;
            case TWIST:
                this.queuePose(MenuPetPhysics.Pose.CROUCH, 0.18F, 0.0F);
                this.queueJump(vector3f, 0.7F, 1.2F, 0.0F, this.random.nextBoolean() ? 1.0F : -1.0F, 0.0F, 0.0F, false);
                this.queuePose(MenuPetPhysics.Pose.LAND, 0.28F, 0.0F);
                break;
            case CARTWHEEL:
                this.queuePose(MenuPetPhysics.Pose.CROUCH, 0.15F, 0.0F);
                this.queueJump(new Vector3f(this.vector3f).add(1.9F, 0.0F, 0.0F), 0.9F, 0.6F, 0.0F, 0.0F, -1.0F, 0.0F, false);
                this.queuePose(MenuPetPhysics.Pose.LAND, 0.25F, 0.0F);
                this.queueJump(new Vector3f(this.vector3f), 0.9F, 0.6F, 0.0F, 0.0F, 1.0F, 0.0F, false);
                this.queuePose(MenuPetPhysics.Pose.LAND, 0.3F, 0.0F);
                break;
            case SIT:
                this.queuePose(MenuPetPhysics.Pose.SIT, 5.0F + this.random.nextFloat() * 3.0F, 0.0F);
                break;
            case STRETCH:
                this.queuePose(MenuPetPhysics.Pose.STRETCH, 2.8F, 0.0F);
                break;
            case KARATE:
                this.queuePose(MenuPetPhysics.Pose.KARATE, 3.6F, 0.0F);
        }

        this.queueWalk(this.vector3f, 3.2F);
        this.nextStep();
    }

    private void updateHeld(float delta) {
        this.floatValue20 += delta;
        if (this.floatValue20 >= 0.25F || this.vector3f7.distance(this.vector3f8) >= 0.25F) {
            this.floatValue21 = MainMenuScreen.approach(this.floatValue21, this.vector3f.z, delta, 10.0F);
        }

        this.vector3f7.z = this.floatValue21;
        this.vector3f10.mul((float)Math.exp((double)(-8.0F * delta)));
        if (!this.flag5 && this.vector3f7.y - this.vector3f8.y > 1.2F) {
            this.flag5 = true;
            this.angle2 = 0.0F;
            this.floatValue40 = 0.0F;
        }

        this.current = MainMenuScreen.approach(this.current, this.flag5 ? 1.0F : 0.0F, delta, 9.0F);
        Vector3f heldPosition = this.heldPosition();
        if (delta > 0.0F) {
            float f = (heldPosition.x - this.floatValue41) / delta;
            float f1 = this.floatValue42 + (f - this.floatValue42) * (1.0F - (float)Math.exp((double)(-25.0F * delta)));
            float clamped = MathHelper.clamp((f1 - this.floatValue42) / delta, -60.0F, 60.0F);
            this.floatValue42 = f1;
            if (this.flag5) {
                this.floatValue40 = this.floatValue40
                    + (
                            -16.666666F * MathHelper.sin((double)this.angle2)
                                - 2.2F * this.floatValue40
                                - clamped / 1.2F * MathHelper.cos((double)this.angle2)
                        )
                        * delta;
                this.angle2 = this.angle2 + this.floatValue40 * delta;
                if (Math.abs(this.angle2) > FLOAT_VALUE_38) {
                    float angle = Math.signum(this.angle2);
                    this.angle2 = angle * FLOAT_VALUE_38;
                    if (this.floatValue40 * angle > 0.0F) {
                        this.floatValue40 = -this.floatValue40 * 0.3F;
                    }
                }
            }
        }

        this.floatValue41 = heldPosition.x;
        this.floatValue10 = approachAngle(this.floatValue10, this.current * ((float) Math.PI + this.angle2), delta, 14.0F);
        float inverseCurrent = 1.0F - this.current;
        float f5 = this.floatValue4 * 14.0F;
        float f6 = Math.min(Math.abs(this.floatValue40) * 0.15F, 0.5F);
        this.floatValues3[2] = MathHelper.sin((double)f5) * 1.1F * inverseCurrent
            + MathHelper.sin((double)(this.floatValue4 * 6.0F)) * f6 * this.current;
        this.floatValues3[3] = -MathHelper.sin((double)f5) * 1.1F * inverseCurrent
            - MathHelper.sin((double)(this.floatValue4 * 6.0F)) * f6 * this.current;
        this.floatValues3[4] = -MathHelper.sin((double)f5) * 0.8F * inverseCurrent;
        this.floatValues3[5] = MathHelper.sin((double)f5) * 0.8F * inverseCurrent - 0.4F * this.current;
        this.floatValues3[0] = MathHelper.lerp(this.current, -0.45F, -2.9415927F - this.angle2);
        this.floatValues3[1] = MathHelper.lerp(this.current, 0.45F, 2.9415927F - this.angle2);
        this.floatValues3[8] = 0.3F * this.current;
        this.floatValues3[11] = 0.0F;
        this.floatValues3[12] = 0.0F;
        this.floatValues3[9] = 0.0F;
        this.floatValues3[10] = 0.0F;
        this.floatValue18 = MathHelper.sin((double)(this.floatValue4 * 2.5F)) * 0.3F;
    }

    private void clearPlan(boolean var1) {
        this.deque.clear();
        this.dataBv = null;
        this.floatValue = 0.0F;
        this.flag = var1;
        this.vector3f3.set(this.feet);
    }

    private void standUp(float var1) {
        this.quaternionf.set(this.bodyRotation());
        this.floatValue22 = 1.0F;
        this.normal = MenuPetPhysics.Mode_bu.NORMAL;
        this.floatValue10 = 0.0F;
        this.feet.set(this.vector3f4).sub(VECTOR3F);
        this.clearPlan(false);
        Vector3f vector3f = new Vector3f(this.feet.x, this.surfaceAt(this.feet.x, this.feet.z), this.feet.z);
        float length = Math.max((float)Math.sqrt((double)(2.0F * Math.max(var1, 0.0F) / 30.0F)), 0.1F);
        this.queueJump(vector3f, length, 0.0F, 0.0F, 0.0F, 0.0F, this.facing2, false);
        this.queuePose(MenuPetPhysics.Pose.LAND, 0.3F, this.facing2);
        this.queueWalk(this.vector3f, 3.2F);
        this.nextStep();
    }

    private void updateAnimation(float frameDt) {
        this.updateMotion(frameDt);
        float f = this.floatValue18;
        float f1 = this.floatValue19;
        if (this.flag3 && (this.dataBv == null || !this.dataBv.spinning())) {
            Vector3f vector3f = new Vector3f(this.feet).add(0.0F, 1.6800001F + this.floatValue14, 0.0F);
            Vector3f vector3f2 = new Vector3f(this.vector3f2).sub(vector3f);
            float f2 = wrapRadians((float)MathHelper.atan2((double)vector3f2.x, (double)vector3f2.z) - this.facing2);
            float f3 = (float)(-Math.atan2((double)vector3f2.y, Math.hypot((double)vector3f2.x, (double)vector3f2.z)));
            f += MathHelper.clamp(f2 * 0.3F, -0.35F, 0.35F);
            f1 += MathHelper.clamp(f3 * 0.3F, -0.25F, 0.25F);
        }

        this.stepSprings(frameDt, this.angle + this.floatValue17, f, f1);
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

    private void planDetour() {
        MenuPetPhysics.Data_bv data = this.dataBv;
        Vector3f vector3f = new Vector3f(data.to());
        Vector3f vector3f2 = new Vector3f(vector3f).sub(this.feet);
        vector3f2.y = 0.0F;
        float length = vector3f2.length();
        ArrayList list = new ArrayList<>(this.deque);
        this.clearPlan(false);
        Vector3f vector3f3;
        float facing;
        if (length < 0.6F) {
            vector3f3 = new Vector3f(this.feet);
            facing = this.facing2;
        } else {
            vector3f2.div(length);
            vector3f3 = new Vector3f(this.feet).fma(Math.min(2.0F, length), vector3f2);
            vector3f3.y = this.surfaceAt(vector3f3.x, vector3f3.z);
            facing = (float)MathHelper.atan2((double)vector3f2.x, (double)vector3f2.z);
        }

        this.queueJump(vector3f3, 0.75F, 1.4F, 1.0F, 0.0F, 0.0F, facing, false);
        this.queuePose(MenuPetPhysics.Pose.LAND, 0.18F, facing);
        this.queueWalk(vector3f, data.speed());
        this.deque.addAll(list);
        this.nextStep();
    }

    private Quaternionf bodyRotation() {
        Quaternionf quaternionf = this.normal == MenuPetPhysics.Mode_bu.KNOCKED
            ? new Quaternionf(this.bodyRotation)
            : new Quaternionf()
                .rotationZ(this.floatValue10)
                .rotateY(this.facing2 + this.floatValue9)
                .rotateX(this.floatValue8 + this.floatValues2[7] + this.floatValue32)
                .rotateZ(this.floatValue30);
        return this.floatValue22 > 0.0F ? quaternionf.slerp(this.quaternionf, this.floatValue22) : quaternionf;
    }

    private void clampHeldPosition() {
        Vector3f vector3f = new Vector3f(this.vector3f7).add(this.vector3f9);
        vector3f.y = MathHelper.clamp(
            vector3f.y, this.surfaceAt(vector3f.x, this.floatValue21) + 0.84000003F, this.menuPets.screenTop(this.floatValue21) - 1.4F - 0.6F
        );
        vector3f.z = this.floatValue21;
        if (this.current < 0.01F) {
            this.vector3f4.set(vector3f);
        } else {
            Vector3f vector3f2 = this.heldPosition().sub(this.bodyRotation().transform(this.grabOffset()));
            this.vector3f4.set(vector3f).lerp(vector3f2, this.current);
        }
    }

    private void applyBreathing() {
        float sin = MathHelper.sin((double)(this.floatValue4 * 1.6F));
        this.floatValues3[0] = -0.07F - sin * 0.025F;
        this.floatValues3[1] = -this.floatValues3[0];

        for (int i = 2; i < this.floatValues3.length; i++) {
            this.floatValues3[i] = 0.0F;
        }

        this.floatValues3[9] = 0.15F;
        this.floatValues3[10] = 0.15F;
        this.floatValues3[11] = 0.05F;
        this.floatValues3[12] = 0.05F;
        this.floatValues3[13] = sin * 0.02F;
    }

    private float resolveGroundPenetration() {
        this.updateLimbs(this.vector3f4);
        float f = this.surfaceAt(this.vector3f4.x, this.vector3f4.z);
        float f1 = 0.0F;
        Vector3f vector3f = new Vector3f();

        for (int i = 0; i < 12; i++) {
            if (i != 1) {
                float[] afloat = FLOAT_VALUES[i];
                float f2 = (i == 3 || i == 4 || i == 8 || i == 9) && this.flag9 ? 1.5F : afloat[0];

                for (int j = 0; j < 8; j++) {
                    vector3f.set((j & 1) == 0 ? -f2 : f2, (j & 2) == 0 ? afloat[1] : afloat[2], (j & 4) == 0 ? -afloat[3] : afloat[3]);
                    this.quaternionfs2[i].transform(vector3f.mul(0.07F)).add(this.vector3fs[i]);
                    f1 = Math.max(f1, f - vector3f.y);
                }
            }
        }

        return f1;
    }

    private Vector3f grabOffset() {
        Vector3f vector3f = this.quaternionfs[5].transform(new Vector3f(0.0F, -6.0F, 0.0F));
        Vector3f vector3f2 = new Quaternionf(this.quaternionfs[5]).mul(this.quaternionfs[10]).transform(new Vector3f(0.0F, -4.0F, 0.0F));
        return new Vector3f(-2.0F, 0.0F, 0.0F).add(vector3f).add(vector3f2).mul(0.07F);
    }

    private void queueJump(Vector3f vector3f, float duration, float height, float flip, float twist, float roll, float facing, boolean dive) {
        this.deque
            .add(
                new MenuPetPhysics.Data_bv(
                    MenuPetPhysics.Kind.JUMP,
                    MenuPetPhysics.Pose.STAND,
                    new Vector3f(this.vector3f3),
                    new Vector3f(vector3f),
                    duration,
                    height,
                    0.0F,
                    flip,
                    twist,
                    roll,
                    facing,
                    dive
                )
            );
        this.vector3f3.set(vector3f);
    }

    private void nextStep() {
        this.dataBv = this.deque.poll();
        this.floatValue = 0.0F;
        if (this.dataBv == null) {
            this.finishPlan();
        }
    }

    private boolean contains(Vector3f vector3f) {
        if (this.normal == MenuPetPhysics.Mode_bu.KNOCKED) {
            return Math.abs(vector3f.x - this.vector3f4.x) < 1.3F && Math.abs(vector3f.y - this.vector3f4.y) < 0.8F;
        } else {
            Vector3f vector3f2 = this.normal == MenuPetPhysics.Mode_bu.NORMAL
                ? new Vector3f(this.feet).add(0.0F, 1.0F + this.floatValue14, 0.0F)
                : this.vector3f4;
            return Math.abs(vector3f.x - vector3f2.x) < 0.6F && Math.abs(vector3f.y - vector3f2.y) < 1.25F;
        }
    }

    private void updateNormal(float delta, Vector3f[] vector3fs) {
        boolean flagx = vector3fs.length > 0;
        if (this.flag && !flagx) {
            this.interruptPlan();
        }

        if (flagx && !this.flag2 && this.dataBv == null && delta > 0.0F) {
            this.clearPlan(false);
            this.queuePose(MenuPetPhysics.Pose.CHEER, 1.8F, 0.0F);
            this.nextStep();
        }

        this.flag2 = flagx;
        if (this.dataBv == null) {
            this.floatValue2 += delta;
            if (this.floatValue2 >= this.floatValue3) {
                this.chooseReaction(vector3fs);
            }
        } else {
            this.floatValue += delta;

            while (this.dataBv != null && this.floatValue >= this.dataBv.duration()) {
                this.floatValue = this.floatValue - this.dataBv.duration();
                this.feet.set(this.dataBv.to());
                if (this.dataBv.kind() == MenuPetPhysics.Kind.JUMP) {
                    this.applyLandingImpulse(MathHelper.clamp(0.35F + this.dataBv.height() * 0.25F, 0.35F, 0.8F));
                }

                this.dataBv = this.deque.poll();
                if (this.dataBv == null) {
                    this.finishPlan();
                }
            }
        }

        this.applyCurrentStep();
    }

    private void updateFall(float delta) {
        this.vector3f5.y -= 30.0F * delta;
        this.vector3f4.fma(delta, this.vector3f5);
        this.floatValue21 = MainMenuScreen.approach(this.floatValue21, this.vector3f.z, delta, 10.0F);
        this.vector3f4.z = this.floatValue21;
        float f = this.menuPets.screenLeft(this.floatValue21) + 0.6F;
        float f1 = this.menuPets.screenRight(this.floatValue21) - 0.6F;
        if (this.vector3f4.x < f || this.vector3f4.x > f1) {
            this.vector3f4.x = MathHelper.clamp(this.vector3f4.x, f, f1);
            this.vector3f5.x = -this.vector3f5.x * 0.3F;
        }

        this.floatValue43 = this.floatValue43 * (float)Math.exp((double)(-1.5F * delta));
        this.floatValue10 = this.floatValue10 + this.floatValue43 * delta;
        this.floatValue60 += delta;
        float f2 = wrapRadians(this.floatValue10);
        float y = this.surfaceAt(this.vector3f4.x, this.vector3f4.z) + lowestPoint(this.bodyRotation());
        float f4 = Math.max(this.vector3f4.y - y, 0.0F) / Math.max(-this.vector3f5.y, 0.5F);
        float f5 = smoothStep(1.0F - f4 / 0.22F);
        float f6 = Math.min(this.floatValue60 * 4.0F, 1.0F);
        float f7 = this.current > 0.5F ? Math.max(0.0F, 1.0F - this.floatValue60 * 5.0F) : 0.0F;
        float f8 = this.floatValue4 * 13.0F;
        float f9 = MathHelper.lerp(
            f7, -2.0F + MathHelper.sin((double)f8) * 0.9F * f6, -2.7415926F - wrapRadians(this.floatValue10 - (float) Math.PI)
        );
        float f10 = MathHelper.lerp(
            f7, 2.0F + MathHelper.sin((double)(f8 + (float) Math.PI)) * 0.9F * f6, 2.7415926F - wrapRadians(this.floatValue10 - (float) Math.PI)
        );
        this.floatValues3[0] = MathHelper.lerp(f5, f9, -f2 - 0.35F);
        this.floatValues3[1] = MathHelper.lerp(f5, f10, -f2 + 0.35F);
        this.floatValues3[2] = MathHelper.lerp(f5, MathHelper.cos((double)f8) * 1.1F * f6, -0.4F);
        this.floatValues3[3] = MathHelper.lerp(f5, MathHelper.cos((double)(f8 + (float) Math.PI)) * 1.1F * f6, -0.4F);
        float f11 = MathHelper.sin((double)(f8 * 0.9F)) * 0.8F * f6 * (1.0F - f7);
        this.floatValues3[4] = MathHelper.lerp(f5, f11, -0.3F);
        this.floatValues3[5] = MathHelper.lerp(f5, -f11, -0.2F);
        this.floatValues3[8] = 0.35F * this.current * f7;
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
        if (!(this.vector3f4.y > y)) {
            this.vector3f4.y = y;
            this.land();
        }
    }

    private void updateLook(float delta) {
        Vector3f vector3f = this.normal == MenuPetPhysics.Mode_bu.NORMAL
            ? new Vector3f(this.feet).add(0.0F, 1.0F + this.floatValue14, 0.0F)
            : new Vector3f(this.vector3f4);
        float target = 0.0F;
        if (this.menuPets.threat(vector3f, 6.5F, this.vector3f16, this.vector3f17)) {
            Vector3f vector3f2 = new Vector3f(vector3f).sub(this.vector3f16);
            float length = vector3f2.length();
            float f2 = length > 0.01F ? this.vector3f17.dot(vector3f2) / length : 0.0F;
            if (length < 3.5F && f2 > 2.5F) {
                target = 1.0F;
            }

            if (this.normal == MenuPetPhysics.Mode_bu.NORMAL) {
                this.vector3f2.set(this.vector3f16);
            }
        }

        this.current3 = MainMenuScreen.approach(this.current3, target, delta, target > this.current3 ? 14.0F : 2.5F);
        if (this.normal == MenuPetPhysics.Mode_bu.NORMAL && !(this.current3 < 0.01F)) {
            boolean flagx = this.dataBv == null || this.dataBv.kind() == MenuPetPhysics.Kind.POSE;
            float current = this.current3;
            this.floatValues3[0] = MathHelper.lerp(current, this.floatValues3[0], -0.35F);
            this.floatValues3[1] = MathHelper.lerp(current, this.floatValues3[1], 0.35F);
            this.floatValues3[2] = MathHelper.lerp(current, this.floatValues3[2], -2.3F);
            this.floatValues3[3] = MathHelper.lerp(current, this.floatValues3[3], -2.1F);
            this.floatValues3[9] = MathHelper.lerp(current, this.floatValues3[9], 1.9F);
            this.floatValues3[10] = MathHelper.lerp(current, this.floatValues3[10], 2.0F);
            this.floatValues3[13] = MathHelper.lerp(current, this.floatValues3[13], 0.35F);
            this.floatValue19 += 0.3F * current;
            if (flagx) {
                this.floatValues3[11] = MathHelper.lerp(current, this.floatValues3[11], 0.8F);
                this.floatValues3[12] = MathHelper.lerp(current, this.floatValues3[12], 0.7F);
                this.floatValues3[4] = MathHelper.lerp(current, this.floatValues3[4], -0.4F);
                this.floatValues3[5] = MathHelper.lerp(current, this.floatValues3[5], -0.35F);
                this.floatValue16 = MathHelper.lerp(current, this.floatValue16, -0.14F);
            }
        }
    }

    private void updateKnocked(float delta) {
        this.floatValue60 += delta;
        float f = this.surfaceAt(this.vector3f4.x, this.vector3f4.z);
        if (this.flag7) {
            float f6 = smoothStep(this.floatValue60 / 0.18F);
            this.bodyRotation.set(this.bodyRotation2).slerp(this.bodyRotation3, f6);
            this.vector3f4.y = f + MathHelper.lerp(f6, lowestPoint(this.bodyRotation2), 0.72F);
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
                this.startPose(MenuPetPhysics.Pose.LAND, 0.22F);
            }
        } else if (this.floatValue52 >= 0.0F) {
            this.floatValue52 += delta;
            float f5 = Math.min(this.floatValue52 / this.floatValue56, 1.0F);
            float f2 = smoothStep(f5);
            this.bodyRotation.set(this.bodyRotation3).slerp(new Quaternionf().rotationY(this.facing3), f2);
            float sin = MathHelper.sin((double)((float) Math.PI * f5));
            this.vector3f4.y = f + MathHelper.lerp(f2, lowestPoint(this.bodyRotation3), 0.84000003F) + (this.flag8 ? sin * 0.45F : 0.0F);
            switch (this.modeCx) {
                case BACK:
                    this.floatValues3[0] = this.flag8 ? -2.6F * sin : -0.8F * sin;
                    this.floatValues3[1] = this.flag8 ? 2.6F * sin : 0.8F * sin;
                    this.floatValues3[4] = -1.4F * sin;
                    this.floatValues3[5] = -1.1F * sin;
                    this.floatValues3[11] = 1.6F * sin;
                    this.floatValues3[12] = 1.4F * sin;
                    this.floatValues3[13] = 0.9F * sin;
                    break;
                case BELLY:
                    this.floatValues3[2] = -1.4F * sin;
                    this.floatValues3[3] = -1.4F * sin;
                    this.floatValues3[9] = 1.5F * (1.0F - f5);
                    this.floatValues3[10] = 1.5F * (1.0F - f5);
                    this.floatValues3[11] = 1.4F * sin;
                    this.floatValues3[12] = 1.2F * sin;
                    this.floatValues3[13] = -0.45F * (1.0F - f5) + 0.4F * sin;
            }

            float f4 = 1.0F - smoothStep(f5 * 2.5F);

            for (int i = 0; i < 16; i++) {
                if (this.flags[i]) {
                    this.floatValues3[i] = MathHelper.lerp(f4, this.floatValues3[i], this.floatValues[i]);
                }
            }

            this.floatValue18 = this.floatValue57 * f4;
            this.floatValue19 = this.floatValue58 * f4;
            if (f5 >= 1.0F) {
                this.applyLandingImpulse(0.3F);
                this.startPose(MenuPetPhysics.Pose.DIZZY, 0.8F);
            }
        } else {
            if (!this.flag6) {
                this.floatValue45 = this.floatValue45 + this.floatValue53 / this.floatValue46 * delta;
                this.floatValue44 = this.floatValue44 + this.floatValue45 * delta;
                if (this.floatValue44 >= 1.0F) {
                    this.floatValue44 = 1.0F;
                    float f1 = this.floatValue45 * this.floatValue46;
                    if (f1 > 1.2F) {
                        this.floatValue24 = Math.max(this.floatValue24, f1 * 1.2F);
                        this.applyLandingImpulse(Math.min(f1 / 6.0F, 0.8F));
                        this.floatValue45 = -this.floatValue45 * 0.25F;
                    } else {
                        this.floatValue45 = 0.0F;
                        this.flag6 = true;
                    }
                }
            }

            this.bodyRotation.set(this.bodyRotation2).slerp(this.bodyRotation3, this.floatValue44);
            this.floatValue48 -= 30.0F * delta;
            this.floatValue47 = this.floatValue47 + this.floatValue48 * delta;
            if (this.floatValue47 <= 0.0F) {
                this.floatValue47 = 0.0F;
                if (this.floatValue48 < -1.5F) {
                    this.floatValue24 = Math.max(this.floatValue24, -this.floatValue48);
                    this.applyLandingImpulse(Math.min(-this.floatValue48 / 6.0F, 0.5F));
                    this.floatValue48 = -this.floatValue48 * this.floatValue54;
                } else {
                    this.floatValue48 = 0.0F;
                }
            }

            this.vector3f4.x = MathHelper.clamp(
                this.vector3f4.x + this.floatValue49 * delta,
                this.menuPets.screenLeft(this.vector3f4.z) + 1.5F,
                this.menuPets.screenRight(this.vector3f4.z) - 1.5F
            );
            this.floatValue49 = this.floatValue49 * (float)Math.exp((double)(-6.0F * delta));
            this.vector3f4.y = this.surfaceAt(this.vector3f4.x, this.vector3f4.z) + (this.flag6 ? 0.0F : lowestPoint(this.bodyRotation)) + this.floatValue47;
            if (this.flag6 && this.floatValue47 == 0.0F) {
                this.floatValue50 += delta;
                if (this.floatValue50 >= this.floatValue55) {
                    this.floatValue52 = 0.0F;
                }
            }

            this.current2 = MainMenuScreen.approach(this.current2, this.flag6 ? 1.0F : 0.0F, delta, 5.0F);
            this.applyFlailPose(this.current2);
        }
    }

    private void queueWalk(Vector3f vector3f, float speed) {
        float f = this.vector3f3.distance(vector3f);
        if (!(f < 0.05F)) {
            float f1 = Math.min(speed, f / 0.2F);
            this.deque
                .add(
                    new MenuPetPhysics.Data_bv(
                        MenuPetPhysics.Kind.WALK,
                        MenuPetPhysics.Pose.STAND,
                        new Vector3f(this.vector3f3),
                        new Vector3f(vector3f),
                        f / f1 + 0.2F,
                        0.0F,
                        speed,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        false
                    )
                );
            this.vector3f3.set(vector3f);
        }
    }

    private float randomRange(float var1, float var2) {
        return var1 + this.random.nextFloat() * (var2 - var1);
    }

    private float randomSigned(float var1, float var2) {
        return this.randomRange(var1, var2) * (this.random.nextBoolean() ? 1.0F : -1.0F);
    }

    private void interruptPlan() {
        boolean flagx = this.feet.y > this.vector3f.y + 0.25F || this.dataBv != null && this.dataBv.kind() == MenuPetPhysics.Kind.JUMP;
        this.clearPlan(false);
        if (flagx) {
            this.queueJump(new Vector3f(this.feet.x, this.vector3f.y, this.frontZ), 0.55F, 0.35F, 0.0F, 0.0F, 0.0F, 0.0F, true);
            this.queuePose(MenuPetPhysics.Pose.LAND, 0.3F, 0.0F);
            this.queueWalk(new Vector3f(this.vector3f.x, this.vector3f.y, this.frontZ), 5.5F);
        }

        this.queueWalk(this.vector3f, 5.5F);
        this.nextStep();
    }

    private void chooseReaction(Vector3f[] vector3fs) {
        ArrayList list = new ArrayList();

        for (MenuPetPhysics.Mode_cb mode : MenuPetPhysics.Mode_cb.values()) {
            if (mode != this.modeCb
                && (mode != MenuPetPhysics.Mode_cb.HOP || vector3fs.length != 0)
                && (mode != MenuPetPhysics.Mode_cb.CARTWHEEL || !(this.roomRight() < 2.2F))
                && (mode != MenuPetPhysics.Mode_cb.RUN || !(this.roomRight() < 1.2F) || !(this.roomLeft() < 0.8F))) {
                list.add(mode);
                if (mode == MenuPetPhysics.Mode_cb.HOP) {
                    list.add(mode);
                }
            }
        }

        this.startAction((MenuPetPhysics.Mode_cb)list.get(this.random.nextInt(list.size())), vector3fs);
    }

    private void applyLandingImpulse(float var1) {
        this.floatValue26 -= 2.4F * var1;
        this.floatValue33 = this.floatValue33 + (this.random.nextFloat() - 0.3F) * 5.0F * var1;
        this.floatValue31 = this.floatValue31 + (this.random.nextFloat() * 2.0F - 1.0F) * 6.0F * var1;
        this.floatValue29 += 6.0F * var1;
        this.floatValues4[0] = this.floatValues4[0] - 7.0F * var1;
        this.floatValues4[1] = this.floatValues4[1] + 7.0F * var1;
        this.floatValues4[2] = this.floatValues4[2] + (this.random.nextFloat() * 2.0F - 1.0F) * 5.0F * var1;
        this.floatValues4[3] = this.floatValues4[3] + (this.random.nextFloat() * 2.0F - 1.0F) * 5.0F * var1;
        this.floatValues4[13] = this.floatValues4[13] + this.randomRange(-0.4F, 1.0F) * 12.0F * var1;
        this.floatValues4[14] = this.floatValues4[14] + this.randomSigned(0.3F, 1.0F) * 9.0F * var1;
        this.floatValues4[15] = this.floatValues4[15] + this.randomSigned(0.0F, 1.0F) * 6.0F * var1;
        this.floatValues4[11] = this.floatValues4[11] + this.randomRange(0.3F, 1.0F) * 10.0F * var1;
        this.floatValues4[12] = this.floatValues4[12] + this.randomRange(0.3F, 1.0F) * 10.0F * var1;
        this.floatValues4[9] = this.floatValues4[9] + this.randomSigned(0.2F, 1.0F) * 8.0F * var1;
        this.floatValues4[10] = this.floatValues4[10] + this.randomSigned(0.2F, 1.0F) * 8.0F * var1;
    }

    private void queuePose(MenuPetPhysics.Pose pose, float duration, float facing) {
        this.deque
            .add(
                new MenuPetPhysics.Data_bv(
                    MenuPetPhysics.Kind.POSE, pose, new Vector3f(this.vector3f3), new Vector3f(this.vector3f3), duration, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, facing, false
                )
            );
    }

    private void applyIdlePose() {
        float sin = MathHelper.sin((double)(this.floatValue4 * 0.55F));
        this.floatValue17 = sin * 0.06F;
        this.floatValues3[4] = Math.max(sin, 0.0F) * 0.08F;
        this.floatValues3[5] = Math.max(-sin, 0.0F) * 0.08F;
        this.floatValues3[6] = 0.04F;
        this.floatValues3[11] = 0.05F + Math.max(sin, 0.0F) * 0.25F;
        this.floatValues3[12] = 0.05F + Math.max(-sin, 0.0F) * 0.25F;
        this.floatValues3[14] = -sin * 0.06F;
        this.floatValues3[15] = MathHelper.sin((double)(this.floatValue4 * 0.37F)) * 0.06F;
        this.floatValues3[7] = MathHelper.sin((double)(this.floatValue4 * 0.9F)) * 0.025F;
        this.floatValue16 = -Math.abs(sin) * 0.015F;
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

    private void applyPose(MenuPetPhysics.Pose pose, float var2, float var3, float var4) {
        float f = fadeWindow(var2, var3, 0.3F);
        switch (pose) {
            case STAND:
            case TURN:
            default:
                break;
            case CROUCH:
                this.applyCrouchPose(1.0F);
                break;
            case LAND:
                float f9 = 1.0F - var4;
                this.applyCrouchPose(f9);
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
                float f7 = fadeWindow(var2, var3, 0.35F);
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
                float f5 = fadeWindow(var2, var3, 0.45F);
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
                float f4 = fadeWindow(var2, var3, 0.6F);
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
                this.applyKaratePose(var2, f);
                break;
            case CHEER:
                float f3 = MathHelper.sin((double)(var2 * 14.0F)) * 0.25F;
                float sin = Math.abs(MathHelper.sin((double)(var2 * 8.0F)));
                this.floatValues3[0] = MathHelper.lerp(f, this.floatValues3[0], -2.6F + f3);
                this.floatValues3[1] = MathHelper.lerp(f, this.floatValues3[1], 2.6F + f3);
                this.floatValues3[9] = 0.4F + f3;
                this.floatValues3[10] = 0.4F - f3;
                this.floatValues3[11] = (1.0F - sin) * 0.6F * f;
                this.floatValues3[12] = (1.0F - sin) * 0.6F * f;
                this.floatValues3[4] = -(1.0F - sin) * 0.3F * f;
                this.floatValues3[5] = -(1.0F - sin) * 0.3F * f;
                this.floatValues3[13] = -0.15F * f;
                this.floatValue16 = sin * 0.14F * f;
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

    private void placeLimb(int var1, Quaternionf bodyRotation, Vector3f vector3f, Quaternionf bodyRotation2, float var5, float var6) {
        this.quaternionfs2[var1].set(bodyRotation).mul(this.quaternionfs[var1]);
        bodyRotation2.transform(this.vector3fs[var1].set(var5, var6, 0.0F).mul(0.07F)).add(vector3f);
    }

    private void clampJoint(int var1, float var2, float var3) {
        float f = this.floatValues2[var1];
        if (f < var2 || f > var3) {
            this.floatValues2[var1] = MathHelper.clamp(f, var2, var3);
            if ((f - this.floatValues2[var1]) * this.floatValues4[var1] > 0.0F) {
                this.floatValues4[var1] = 0.0F;
            }
        }
    }

    private void applyCurrentStep() {
        if (this.dataBv == null) {
            this.feet.set(this.vector3f);
            this.floatValue8 = 0.0F;
            this.floatValue9 = 0.0F;
            this.floatValue10 = 0.0F;
            this.applyIdlePose();
        } else {
            MenuPetPhysics.Data_bv data = this.dataBv;
            float f = data.duration();
            float f1 = Math.min(this.floatValue, f);
            float f2 = f > 0.0F ? f1 / f : 1.0F;
            this.angle = data.facing();
            this.floatValue8 = 0.0F;
            this.floatValue9 = 0.0F;
            this.floatValue10 = 0.0F;
            switch (data.kind()) {
                case POSE:
                    this.feet.set(data.from());
                    this.applyPose(data.pose(), f1, f, f2);
                    break;
                case WALK:
                    this.applyWalkPose(data, f1);
                    break;
                case JUMP:
                    float f3 = data.dive() ? 1.0F - (1.0F - f2) * (1.0F - f2) : f2;
                    this.feet
                        .set(
                            MathHelper.lerp(f3, data.from().x, data.to().x),
                            MathHelper.lerp(f2, data.from().y, data.to().y)
                                + 4.0F * data.height() * f2 * (1.0F - f2),
                            MathHelper.lerp(f3, data.from().z, data.to().z)
                        );
                    float sin = MathHelper.sin((double)((float) Math.PI * f2));
                    float f5 = smoothStep(f2);
                    this.floatValue8 = data.flip() * (float) (Math.PI * 2) * f5;
                    this.floatValue9 = data.twist() * (float) (Math.PI * 2) * f5;
                    this.floatValue10 = data.roll() * (float) (Math.PI * 2) * f5;
                    if (data.flip() != 0.0F) {
                        this.floatValues3[4] = -1.75F * sin;
                        this.floatValues3[5] = -1.7F * sin;
                        this.floatValues3[11] = 2.2F * sin;
                        this.floatValues3[12] = 2.1F * sin;
                        this.floatValues3[2] = -1.2F * sin;
                        this.floatValues3[3] = -1.2F * sin;
                        this.floatValues3[9] = 1.3F * sin;
                        this.floatValues3[10] = 1.3F * sin;
                        this.floatValues3[0] = -0.07F - 0.2F * sin;
                        this.floatValues3[1] = 0.07F + 0.2F * sin;
                        this.floatValues3[13] = 0.55F * sin;
                    } else if (data.roll() != 0.0F) {
                        this.floatValues3[0] = -2.75F;
                        this.floatValues3[1] = 2.75F;
                        this.floatValues3[6] = 0.1F + 0.5F * sin;
                        this.floatValues3[14] = -Math.signum(data.roll()) * 0.25F * sin;
                    } else if (data.twist() != 0.0F) {
                        this.floatValues3[0] = -0.03F;
                        this.floatValues3[1] = 0.03F;
                        this.floatValues3[2] = -0.35F * sin;
                        this.floatValues3[3] = -0.35F * sin;
                        this.floatValues3[9] = 1.7F * sin;
                        this.floatValues3[10] = 1.7F * sin;
                        this.floatValues3[11] = 0.3F * sin;
                        this.floatValues3[12] = 0.3F * sin;
                        this.floatValues3[15] = -Math.signum(data.twist())
                            * 0.35F
                            * MathHelper.sin((double)((float) (Math.PI * 2) * f2));
                    } else {
                        this.floatValues3[0] = -0.07F - 2.4F * sin;
                        this.floatValues3[1] = -this.floatValues3[0];
                        this.floatValues3[9] = 0.3F + 0.4F * sin;
                        this.floatValues3[10] = 0.3F + 0.4F * sin;
                        this.floatValues3[4] = 0.55F * sin - 0.5F * sin * sin;
                        this.floatValues3[5] = -0.4F * sin - 0.4F * sin * sin;
                        this.floatValues3[11] = 1.2F * sin;
                        this.floatValues3[12] = 0.9F * sin;
                        this.floatValues3[13] = -0.15F * sin + 0.2F * (1.0F - f2) * (1.0F - f2);
                    }
            }
        }
    }

    private static float jumpDuration(Vector3f vector3f, Vector3f vector3f2) {
        return 0.5F + Math.max(vector3f2.y - vector3f.y, 0.0F) * 0.5F;
    }

    private float roomLeft() {
        return this.vector3f.x - this.clearX;
    }

    private static float approachAngle(float var0, float var1, float delta, float var3) {
        return var0 + wrapRadians(var1 - var0) * (1.0F - (float)Math.exp((double)(-var3 * delta)));
    }

    private static Vector3f[] createBodyCorners() {
        ArrayList<Vector3f> list = new ArrayList<>();

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            for (int b1 = -1; b1 <= 1; b1 += 2) {
                list.add(new Vector3f((float)(4 * b0), 20.0F, (float)(4 * b1)));
                list.add(new Vector3f((float)(4 * b0), 12.0F, (float)(4 * b1)));
                list.add(new Vector3f((float)(4 * b0), 0.0F, (float)(2 * b1)));
                list.add(new Vector3f((float)(4 * b0), -12.0F, (float)(2 * b1)));
                list.add(new Vector3f((float)(8 * b0), 10.0F, (float)(2 * b1)));
                list.add(new Vector3f((float)(8 * b0), -2.0F, (float)(2 * b1)));
            }
        }

        return list.toArray(new Vector3f[0]);
    }

    private Vector3f heldPosition() {
        float x = this.vector3f7.x + this.vector3f10.x;
        return new Vector3f(x, Math.max(this.vector3f7.y + this.vector3f10.y, this.surfaceAt(x, this.floatValue21) + 2.35F), this.floatValue21);
    }

    private void resetPoseTargets() {
        Arrays.fill(this.floatValues, 0.0F);
        Arrays.fill(this.flags, true);
        this.flags[7] = false;
        this.flags[8] = false;
        switch (this.modeCx) {
            case BACK:
                this.floatValues[0] = -this.randomRange(0.3F, 2.4F);
                this.floatValues[1] = this.randomRange(0.3F, 2.4F);
                this.floatValues[2] = -this.randomRange(0.0F, 0.3F);
                this.floatValues[3] = -this.randomRange(0.0F, 0.3F);
                this.floatValues[9] = this.randomRange(0.0F, 0.5F);
                this.floatValues[10] = this.randomRange(0.0F, 0.5F);
                this.floatValues[4] = -this.randomRange(0.0F, 0.7F);
                this.floatValues[5] = -this.randomRange(0.0F, 0.4F);
                this.floatValues[11] = -this.floatValues[4] * this.randomRange(0.0F, 1.8F);
                this.floatValues[12] = -this.floatValues[5] * this.randomRange(0.0F, 1.8F);
                this.floatValues[13] = this.randomRange(0.0F, 0.15F);
                break;
            case BELLY:
                this.floatValues[0] = -this.randomRange(0.2F, 2.8F);
                this.floatValues[1] = this.randomRange(0.2F, 2.8F);
                this.floatValues[2] = this.randomRange(0.0F, 0.3F);
                this.floatValues[3] = this.randomRange(0.0F, 0.3F);
                this.floatValues[9] = this.randomRange(0.0F, 0.15F);
                this.floatValues[10] = this.randomRange(0.0F, 0.15F);
                this.floatValues[4] = this.randomRange(0.0F, 0.3F);
                this.floatValues[5] = this.randomRange(0.0F, 0.3F);
                this.floatValues[11] = this.randomRange(0.0F, 1.4F);
                this.floatValues[12] = this.randomRange(0.0F, 1.4F);
                this.floatValues[13] = -this.randomRange(0.0F, 0.3F);
        }

        this.floatValues[6] = this.randomRange(0.05F, 0.45F);
        this.floatValues[14] = this.randomSigned(0.0F, 0.3F);
        this.floatValues[15] = this.randomSigned(0.0F, 0.1F);
        this.floatValue57 = this.randomSigned(0.1F, 0.5F);
        this.floatValue58 = this.modeCx == MenuPetPhysics.Mode_cx.BACK ? this.randomRange(0.0F, 0.35F) : -this.randomRange(0.0F, 0.35F);
    }

    private void planHops(Vector3f[] vector3fs) {
        int i = vector3fs.length - 1;
        int j = 1 + this.random.nextInt(Math.min(vector3fs.length, 6));
        this.queuePose(MenuPetPhysics.Pose.CROUCH, 0.18F, 0.0F);
        this.queueJump(vector3fs[i], 0.62F, jumpDuration(this.vector3f3, vector3fs[i]), 0.0F, 0.0F, 0.0F, 0.0F, false);
        this.queuePose(MenuPetPhysics.Pose.LAND, 0.2F, 0.0F);

        for (int k = 1; k < j; k++) {
            this.queueJump(vector3fs[i - k], 0.45F, 0.6F, 0.0F, 0.0F, 0.0F, 0.0F, false);
            this.queuePose(MenuPetPhysics.Pose.BALANCE, 0.22F + this.random.nextFloat() * 0.2F, 0.0F);
        }

        Vector3f vector3f = new Vector3f(this.vector3f3);
        switch (this.random.nextInt(4)) {
            case 0:
                this.queuePose(MenuPetPhysics.Pose.CROUCH, 0.15F, 0.0F);
                this.queueJump(vector3f, 0.8F, 1.35F, -1.0F, 0.0F, 0.0F, 0.0F, false);
                this.queuePose(MenuPetPhysics.Pose.LAND, 0.28F, 0.0F);
                break;
            case 1:
                this.queuePose(MenuPetPhysics.Pose.CROUCH, 0.15F, 0.0F);
                this.queueJump(vector3f, 0.65F, 1.0F, 0.0F, this.random.nextBoolean() ? 1.0F : -1.0F, 0.0F, 0.0F, false);
                this.queuePose(MenuPetPhysics.Pose.LAND, 0.25F, 0.0F);
                break;
            case 2:
                this.queuePose(MenuPetPhysics.Pose.CHEER, 1.4F, 0.0F);
                break;
            default:
                this.queuePose(MenuPetPhysics.Pose.BALANCE, 0.5F, 0.0F);
        }

        for (int l = j - 2; l >= 0; l--) {
            this.queueJump(vector3fs[i - l], 0.45F, 0.6F, 0.0F, 0.0F, 0.0F, 0.0F, false);
            this.queuePose(MenuPetPhysics.Pose.BALANCE, 0.18F + this.random.nextFloat() * 0.15F, 0.0F);
        }

        this.queuePose(MenuPetPhysics.Pose.CROUCH, 0.12F, 0.0F);
        if (this.random.nextInt(3) == 0) {
            this.queueJump(this.vector3f, 0.8F, 1.3F, -1.0F, 0.0F, 0.0F, 0.0F, false);
        } else {
            this.queueJump(this.vector3f, 0.58F, 0.8F, 0.0F, 0.0F, 0.0F, 0.0F, false);
        }

        this.queuePose(MenuPetPhysics.Pose.LAND, 0.3F, 0.0F);
    }

    private static float lowestPoint(Quaternionf bodyRotation) {
        float f = 0.0F;
        Vector3f vector3f = new Vector3f();

        for (Vector3f vector3f2 : VECTOR3FS) {
            f = Math.min(f, bodyRotation.transform(vector3f.set(vector3f2)).y);
        }

        return -f * 0.07F;
    }

    private void updateLimbs(Vector3f vector3f) {
        Quaternionf bodyRotation = this.bodyRotation();
        float f = this.flag9 ? 5.5F : 6.0F;
        this.placeLimb(7, bodyRotation, vector3f, bodyRotation, 0.0F, 0.0F);
        this.placeLimb(2, this.quaternionfs2[7], this.vector3fs[7], this.quaternionfs2[7], 0.0F, 6.0F);
        this.placeLimb(0, this.quaternionfs2[2], this.vector3fs[2], this.quaternionfs2[2], 0.0F, 6.0F);
        this.placeLimb(1, this.quaternionfs2[2], this.vector3fs[2], this.quaternionfs2[2], 0.0F, 6.0F);
        this.placeLimb(3, this.quaternionfs2[2], this.vector3fs[2], this.quaternionfs2[2], -f, 4.0F);
        this.placeLimb(4, this.quaternionfs2[2], this.vector3fs[2], this.quaternionfs2[2], f, 4.0F);
        this.placeLimb(8, this.quaternionfs2[3], this.vector3fs[3], this.quaternionfs2[3], 0.0F, -4.0F);
        this.placeLimb(9, this.quaternionfs2[4], this.vector3fs[4], this.quaternionfs2[4], 0.0F, -4.0F);
        this.placeLimb(5, bodyRotation, vector3f, bodyRotation, -2.0F, 0.0F);
        this.placeLimb(6, bodyRotation, vector3f, bodyRotation, 2.0F, 0.0F);
        this.placeLimb(10, this.quaternionfs2[5], this.vector3fs[5], this.quaternionfs2[5], 0.0F, -6.0F);
        this.placeLimb(11, this.quaternionfs2[6], this.vector3fs[6], this.quaternionfs2[6], 0.0F, -6.0F);
    }

    private void land() {
        float f = Math.max(-this.vector3f5.y, 0.0F);
        this.floatValue24 = f;
        this.applyLandingImpulse(Math.min(f / 12.0F, 1.0F));
        this.bodyRotation2.set(this.bodyRotation());
        Vector3f vector3f = this.bodyRotation2.transform(new Vector3f(0.0F, 1.0F, 0.0F));
        float f1 = Math.abs(this.vector3f5.x) > 0.3F ? Math.signum(this.vector3f5.x) : (this.random.nextBoolean() ? 1.0F : -1.0F);
        this.flag7 = vector3f.y > 0.8F && f < 12.0F && Math.abs(this.vector3f5.x) < 5.0F;
        this.floatValue59 = this.flag7 && !(f > 6.5F) ? 0.0F : 1.0F;
        if (this.flag7) {
            this.facing3 = 0.0F;
            this.bodyRotation3.identity();
        } else {
            this.modeCx = MenuPetPhysics.Mode_cx.values()[this.random.nextInt(MenuPetPhysics.Mode_cx.values().length)];
            float f2 = this.randomSigned(0.0F, 0.4F);
            switch (this.modeCx) {
                case BACK:
                    this.facing3 = -f1 * (float) (Math.PI / 2) + f2;
                    this.bodyRotation3.rotationY(this.facing3).rotateX((float) (-Math.PI / 2));
                    break;
                case BELLY:
                    this.facing3 = f1 * (float) (Math.PI / 2) + f2;
                    this.bodyRotation3.rotationY(this.facing3).rotateX((float) (Math.PI / 2));
            }

            this.resetPoseTargets();
        }

        this.floatValue53 = 24.0F * this.randomRange(0.7F, 1.35F);
        this.floatValue54 = this.randomRange(0.18F, 0.42F);
        this.floatValue55 = this.randomRange(0.7F, 1.9F);
        this.flag8 = this.modeCx == MenuPetPhysics.Mode_cx.BACK && this.random.nextInt(3) == 0;
        this.floatValue56 = this.flag8 ? 0.35F : this.randomRange(0.4F, 0.75F);
        float f3 = Math.min(Math.abs(this.bodyRotation2.dot(this.bodyRotation3)), 1.0F);
        this.floatValue46 = Math.max(2.0F * (float)Math.acos((double)f3), 0.05F);
        this.floatValue44 = 0.0F;
        this.floatValue45 = Math.abs(this.floatValue43) * 0.3F / this.floatValue46;
        this.flag6 = false;
        this.bodyRotation.set(this.bodyRotation2);
        this.floatValue22 = 0.0F;
        this.floatValue47 = 0.0F;
        this.floatValue48 = this.flag7 ? 0.0F : Math.min(f * this.randomRange(0.14F, 0.26F), 3.5F);
        this.floatValue49 = this.vector3f5.x * this.randomRange(0.25F, 0.55F);
        this.floatValue50 = 0.0F;
        this.current2 = 0.0F;
        this.floatValue52 = -1.0F;
        this.vector3f5.zero();
        this.floatValue43 = 0.0F;
        this.current = 0.0F;
        this.flag5 = false;
        this.normal = MenuPetPhysics.Mode_bu.KNOCKED;
        this.floatValue60 = 0.0F;
    }

    private void applyWalkPose(MenuPetPhysics.Data_bv data, float var2) {
        float f = data.from().distance(data.to());
        float f1 = Math.min(data.speed(), f / 0.2F);
        float f2 = f1 / 0.2F;
        float f3 = data.duration();
        float f4;
        if (var2 < 0.2F) {
            f4 = 0.5F * f2 * var2 * var2;
        } else if (var2 > f3 - 0.2F) {
            float f5 = f3 - var2;
            f4 = f - 0.5F * f2 * f5 * f5;
        } else {
            f4 = f1 * (var2 - 0.1F);
        }

        float clamped = f > 0.0F ? MathHelper.clamp(f4 / f, 0.0F, 1.0F) : 1.0F;
        this.feet.set(data.from()).lerp(data.to(), clamped);
        this.feet.y = this.surfaceAt(this.feet.x, this.feet.z);
        float clamped2 = MathHelper.clamp(Math.min(var2, f3 - var2) / 0.2F, 0.0F, 1.0F);
        float clamped3 = MathHelper.clamp((data.speed() - 3.2F) / 2.3F, 0.0F, 1.0F);
        float f8 = f4 * MathHelper.lerp(clamped3, 3.3F, 2.8F);
        float f9 = MathHelper.sin((double)f8) * MathHelper.lerp(clamped3, 0.9F, 1.15F) * clamped2;
        this.floatValues3[4] = f9;
        this.floatValues3[5] = -f9;
        this.floatValues3[2] = -f9 * MathHelper.lerp(clamped3, 0.8F, 1.2F);
        this.floatValues3[3] = f9 * MathHelper.lerp(clamped3, 0.8F, 1.2F);
        this.floatValues3[0] = -0.07F - 0.12F * clamped3 * clamped2;
        this.floatValues3[1] = -this.floatValues3[0];
        this.floatValues3[7] = MathHelper.lerp(clamped3, 0.16F, 0.32F) * clamped2;
        float f10 = MathHelper.lerp(clamped3, 1.0F, 1.6F);
        this.floatValues3[11] = clamped2 * (0.15F + Math.max(0.0F, MathHelper.sin((double)(f8 + 2.0F))) * f10);
        this.floatValues3[12] = clamped2 * (0.15F + Math.max(0.0F, MathHelper.sin((double)(f8 + 2.0F + (float) Math.PI))) * f10);
        this.floatValues3[9] = 0.15F + MathHelper.lerp(clamped3, 0.45F, 1.5F) * clamped2;
        this.floatValues3[10] = this.floatValues3[9];
        this.floatValues3[13] = MathHelper.lerp(clamped3, 0.04F, 0.14F) * clamped2;
        this.floatValues3[15] = MathHelper.sin((double)f8) * MathHelper.lerp(clamped3, 0.18F, 0.3F) * clamped2;
        this.floatValues3[14] = MathHelper.cos((double)f8) * 0.05F * clamped2;
        this.floatValue16 = Math.abs(MathHelper.sin((double)f8)) * MathHelper.lerp(clamped3, 0.05F, 0.1F) * clamped2;
        this.angle = (float)MathHelper.atan2((double)(data.to().x - data.from().x), (double)(data.to().z - data.from().z));
    }

    private static float fadeWindow(float var0, float var1, float var2) {
        return smoothStep(Math.min(var0 / var2, 1.0F)) * smoothStep(Math.min((var1 - var0) / var2, 1.0F));
    }

    private void applyFlailPose(float current) {
        float inverseCurrent = 1.0F - current;
        float f1 = this.floatValue4 * 11.0F;

        for (int i = 0; i < 16; i++) {
            if (this.flags[i]) {
                this.floatValues3[i] = this.floatValues[i] * current;
            }
        }

        this.floatValues3[0] = this.floatValues3[0] + -2.2F * inverseCurrent;
        this.floatValues3[1] = this.floatValues3[1] + 2.2F * inverseCurrent;
        this.floatValues3[9] = this.floatValues3[9] + (0.6F + MathHelper.sin((double)f1) * 0.5F) * inverseCurrent;
        this.floatValues3[10] = this.floatValues3[10] + (0.6F - MathHelper.sin((double)f1) * 0.5F) * inverseCurrent;
        this.floatValues3[11] = this.floatValues3[11] + Math.max(0.0F, MathHelper.sin((double)(f1 * 0.8F))) * 1.2F * inverseCurrent;
        this.floatValues3[12] = this.floatValues3[12] + Math.max(0.0F, -MathHelper.sin((double)(f1 * 0.8F))) * 1.2F * inverseCurrent;
        this.floatValues3[13] = this.floatValues3[13] + MathHelper.sin((double)(this.floatValue4 * 2.2F)) * 0.035F * current + 0.3F * inverseCurrent;
        float f2 = MathHelper.clamp(1.0F - this.floatValue50 / 0.5F, 0.0F, 1.0F) * current;
        this.floatValues3[4] = this.floatValues3[4] + MathHelper.sin((double)(this.floatValue4 * 14.0F)) * 0.12F * f2;
        this.floatValues3[5] = this.floatValues3[5] - MathHelper.sin((double)(this.floatValue4 * 14.0F)) * 0.12F * f2;
        this.floatValues3[11] = this.floatValues3[11] + Math.max(0.0F, MathHelper.sin((double)(this.floatValue4 * 9.0F))) * 0.3F * f2;
        this.floatValue18 = this.floatValue57 * current + MathHelper.sin((double)(this.floatValue4 * 5.0F)) * 0.2F * inverseCurrent;
        this.floatValue19 = this.floatValue58 * current;
    }

    private void updateMotion(float delta) {
        if (!(delta <= 0.0F)) {
            if (this.normal != MenuPetPhysics.Mode_bu.NORMAL) {
                this.vector3f13.set(this.feet);
                this.vector3f14.zero();
                this.vector3f15.zero();
            } else {
                Vector3f vector3f = new Vector3f(this.feet).sub(this.vector3f13).div(delta);
                this.vector3f13.set(this.feet);
                if (vector3f.lengthSquared() > 400.0F) {
                    vector3f.zero();
                }

                Vector3f vector3f2 = new Vector3f(this.vector3f14).lerp(vector3f, 1.0F - (float)Math.exp((double)(-18.0F * delta)));
                this.vector3f15.set(vector3f2).sub(this.vector3f14).div(delta);
                float length = this.vector3f15.length();
                if (length > 40.0F) {
                    this.vector3f15.mul(40.0F / length);
                }

                this.vector3f14.set(vector3f2);
                boolean flagx = this.dataBv != null && this.dataBv.kind() == MenuPetPhysics.Kind.JUMP;
                if (!flagx) {
                    float f1 = this.vector3f15.x * MathHelper.sin((double)this.facing2)
                        + this.vector3f15.z * MathHelper.cos((double)this.facing2);
                    float f2 = this.vector3f15.x * MathHelper.cos((double)this.facing2)
                        - this.vector3f15.z * MathHelper.sin((double)this.facing2);
                    this.floatValues3[7] = this.floatValues3[7] + MathHelper.clamp(-f1 * 0.012F, -0.2F, 0.2F);
                    this.floatValues3[0] = this.floatValues3[0] + MathHelper.clamp(f2 * 0.02F, -0.4F, 0.4F);
                    this.floatValues3[1] = this.floatValues3[1] + MathHelper.clamp(f2 * 0.02F, -0.4F, 0.4F);
                    this.floatValue31 = this.floatValue31 + MathHelper.clamp(f2 * 0.05F, -2.0F, 2.0F) * delta * 10.0F;
                    this.floatValue33 = this.floatValue33 - MathHelper.clamp(f1 * 0.04F, -2.0F, 2.0F) * delta * 10.0F;
                }
            }
        }
    }

    private void applyCrouchPose(float var1) {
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

    private void stepSprings(float delta, float var2, float var3, float var4) {
        int i = Math.max(1, (int)Math.ceil((double)(delta / 0.008333334F)));
        float f = delta / (float)i;

        for (int j = 0; j < i; j++) {
            for (int k = 0; k < this.floatValues2.length; k++) {
                this.floatValues4[k] = this.floatValues4[k] + springForce(this.floatValues3[k] - this.floatValues2[k], this.floatValues4[k], 420.0F, 0.42F) * f;
                this.floatValues2[k] = this.floatValues2[k] + this.floatValues4[k] * f;
            }

            this.floatValue26 = this.floatValue26 + springForce(this.floatValue16 - this.floatValue14, this.floatValue26, 380.0F, 0.3F) * f;
            this.floatValue14 = this.floatValue14 + this.floatValue26 * f;
            this.floatValue27 = this.floatValue27 + springForce(wrapRadians(var2 - this.facing2), this.floatValue27, 120.0F, 0.55F) * f;
            this.facing2 = this.facing2 + this.floatValue27 * f;
            this.floatValue28 = this.floatValue28 + springForce(var3 - this.floatValue12, this.floatValue28, 90.0F, 0.45F) * f;
            this.floatValue12 = this.floatValue12 + this.floatValue28 * f;
            this.floatValue29 = this.floatValue29 + springForce(var4 - this.floatValue13, this.floatValue29, 90.0F, 0.45F) * f;
            this.floatValue13 = this.floatValue13 + this.floatValue29 * f;
            this.floatValue31 = this.floatValue31 + springForce(-this.floatValue30, this.floatValue31, 160.0F, 0.22F) * f;
            this.floatValue30 = this.floatValue30 + this.floatValue31 * f;
            this.floatValue33 = this.floatValue33 + springForce(-this.floatValue32, this.floatValue33, 160.0F, 0.22F) * f;
            this.floatValue32 = this.floatValue32 + this.floatValue33 * f;
        }

        this.clampJoint(13, -0.7F, 1.2F);
        this.clampJoint(14, -0.6F, 0.6F);
        this.clampJoint(15, -0.7F, 0.7F);
        this.clampJoint(11, -0.1F, 2.5F);
        this.clampJoint(12, -0.1F, 2.5F);
        this.clampJoint(9, -0.3F, 2.6F);
        this.clampJoint(10, -0.3F, 2.6F);
        this.clampJoint(4, -2.6F, 1.6F);
        this.clampJoint(5, -2.6F, 1.6F);
        this.clampJoint(6, -0.3F, 1.2F);
        this.clampJoint(8, -0.8F, 1.4F);
        this.floatValue30 = MathHelper.clamp(this.floatValue30, -0.25F, 0.25F);
        this.floatValue32 = MathHelper.clamp(this.floatValue32, -0.25F, 0.25F);
    }

    private static float smoothStep(float var0) {
        float clamped = MathHelper.clamp(var0, 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private void finishPlan() {
        this.flag = false;
        this.floatValue2 = 0.0F;
        this.floatValue3 = 3.5F + this.random.nextFloat() * 4.0F;
        this.floatValue = 0.0F;
    }

    private static float wrapRadians(float var0) {
        return MathHelper.wrapDegrees((float)Math.toDegrees((double)var0)) * (float) (Math.PI / 180.0);
    }

    private void startPose(MenuPetPhysics.Pose land, float duration) {
        this.quaternionf.set(this.bodyRotation());
        this.floatValue22 = 1.0F;
        this.normal = MenuPetPhysics.Mode_bu.NORMAL;
        this.facing2 = this.facing3;
        this.floatValue27 = 0.0F;
        this.floatValue10 = 0.0F;
        float f = this.surfaceAt(this.vector3f4.x, this.vector3f4.z);
        this.feet.set(this.vector3f4.x, f, this.vector3f4.z);
        this.floatValue14 = this.vector3f4.y - 0.84000003F - f;
        this.clearPlan(false);
        if (duration > 0.0F) {
            this.queuePose(land, duration, 0.0F);
        }

        this.queueWalk(new Vector3f(this.vector3f.x, this.vector3f.y, this.feet.z), 5.5F);
        this.queueWalk(this.vector3f, 5.5F);
        this.nextStep();
    }

    private void applyKaratePose(float var1, float var2) {
        float f = 0.45F;
        int i = (int)(var1 / f) % 4;
        float f1 = var1 % f / f;
        float f2 = smoothStep(Math.min(f1 * 3.5F, 1.0F)) * smoothStep(Math.min((1.0F - f1) * 2.2F, 1.0F)) * var2;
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
        return this.normal == MenuPetPhysics.Mode_bu.HELD || this.flag4;
    }

    public float planeZ() {
        return this.normal == MenuPetPhysics.Mode_bu.NORMAL ? this.feet.z : this.vector3f4.z;
    }

    public Vector3f feet() {
        return this.feet;
    }

    public float takeImpact() {
        float f = this.floatValue24;
        this.floatValue24 = 0.0F;
        return f;
    }

    public void drag(Vector3f vector3f) {
        if (this.flag4) {
            this.vector3f7.set(vector3f);
            if (vector3f.distance(this.vector3f12) >= 0.25F) {
                this.release(this.vector3f12);
                this.vector3f7.set(vector3f);
            }
        } else if (this.normal == MenuPetPhysics.Mode_bu.HELD) {
            this.vector3f7
                .set(
                    MathHelper.clamp(vector3f.x, this.menuPets.screenLeft(this.floatValue21) + 0.6F, this.menuPets.screenRight(this.floatValue21) - 0.6F),
                    Math.min(vector3f.y, this.menuPets.screenTop(this.floatValue21) - 0.6F),
                    this.floatValue21
                );
        }
    }

    public boolean grab(Vector3f vector3f) {
        if (!this.contains(vector3f)) {
            return false;
        } else if (this.normal == MenuPetPhysics.Mode_bu.NORMAL) {
            this.flag4 = true;
            this.floatValue25 = 0.0F;
            this.vector3f12.set(vector3f);
            this.vector3f7.set(vector3f);
            return true;
        } else {
            this.release(vector3f);
            return true;
        }
    }

    public void upload(MainMenuShaderRenderer mainMenuShaderRenderer, boolean var2) {
        this.flag9 = var2;
        Vector3f vector3f = new Vector3f(this.feet).add(0.0F, this.floatValue14, 0.0F).add(VECTOR3F);
        this.updateLimbs(vector3f);

        for (int i = 0; i < 12; i++) {
            int j = 89 + i * 4;
            this.quaternionfs2[i].get(this.matrix3f);

            for (int k = 0; k < 3; k++) {
                this.matrix3f.getColumn(k, this.vector3f11);
                mainMenuShaderRenderer.set(j + k, this.vector3f11.x, this.vector3f11.y, this.vector3f11.z, 0.0F);
            }

            mainMenuShaderRenderer.set(j + 3, this.vector3fs[i].x, this.vector3fs[i].y, this.vector3fs[i].z, 0.07F);
        }

        mainMenuShaderRenderer.set(137, 1.0F, var2 ? 1.0F : 0.0F, this.floatValue59, 0.0F);
        mainMenuShaderRenderer.set(138, vector3f.x, vector3f.y, vector3f.z, 2.6F);
    }

    private void release(Vector3f vector3f) {
        this.flag4 = false;
        Quaternionf bodyRotation = this.bodyRotation();
        Vector3f vector3f2 = bodyRotation.transform(new Vector3f(0.0F, 1.0F, 0.0F));
        boolean flagx = this.normal != MenuPetPhysics.Mode_bu.NORMAL && vector3f2.y < -0.2F;
        if (this.normal == MenuPetPhysics.Mode_bu.NORMAL) {
            this.vector3f4.set(this.feet).add(0.0F, this.floatValue14, 0.0F).add(VECTOR3F);
            this.floatValue21 = this.feet.z;
        } else {
            this.floatValue21 = this.vector3f4.z;
        }

        Vector3f vector3f3 = bodyRotation.transform(this.grabOffset()).add(this.vector3f4);
        this.quaternionf.set(bodyRotation);
        this.floatValue22 = 1.0F;
        this.normal = MenuPetPhysics.Mode_bu.HELD;
        this.deque.clear();
        this.dataBv = null;
        this.flag = false;
        this.floatValue8 = 0.0F;
        this.floatValue9 = 0.0F;
        this.facing2 = 0.0F;
        this.floatValue27 = 0.0F;
        this.flag5 = flagx;
        this.current = flagx ? 1.0F : 0.0F;
        this.angle2 = flagx
            ? MathHelper.clamp((float)MathHelper.atan2((double)vector3f2.x, (double)(-vector3f2.y)), -FLOAT_VALUE_38, FLOAT_VALUE_38)
            : 0.0F;
        this.floatValue40 = 0.0F;
        this.floatValue10 = flagx ? (float) Math.PI + this.angle2 : 0.0F;
        this.floatValue20 = 0.0F;
        this.vector3f7.set(vector3f);
        this.vector3f8.set(vector3f);
        this.vector3f9.set(this.vector3f4).sub(vector3f);
        if (flagx) {
            this.vector3f10.set(vector3f3).sub(vector3f);
        } else {
            this.vector3f10.zero();
        }

        this.floatValue41 = vector3f.x + this.vector3f10.x;
        this.floatValue42 = 0.0F;
        this.vector3f6.set(this.vector3f4);
        this.vector3f5.zero();
    }

    private static float springForce(float var0, float var1, float var2, float var3) {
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

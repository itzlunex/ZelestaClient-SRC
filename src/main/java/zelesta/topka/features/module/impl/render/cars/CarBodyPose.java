package zelesta.topka.features.module.impl.render.cars;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class CarBodyPose {
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.3798F, -0.9251F);
    private static final NamesHelper.Crank CRANK = new NamesHelper.Crank(new Vector3f(0.4843F, 1.1083F, 0.6564F), VECTOR3F, -3.274F);
    private static final NamesHelper.Crank CRANK_2 = new NamesHelper.Crank(new Vector3f(0.3052F, 1.1083F, 0.6564F), VECTOR3F, 3.274F);
    private static final float FLOAT_VALUE = 60.0F;
    public float yaw;
    public float groundPitch;
    public float groundRoll;
    public float bodyPitch;
    public float bodyRoll;
    public float heave;
    public float lean;
    public float wheelie;
    public float door;
    public float steer;
    public float wheelAngle;
    public float crank;
    public float swing;
    public float trainer;
    public final float[] spin = new float[4];
    public final float[] travel = new float[4];
    public float needleSpeed;
    public float needleRpm;
    public final Matrix4f[] parts = CarPipelines.newParts();
    public final Matrix4f chassis = new Matrix4f();
    public final Matrix4f body = new Matrix4f();
    private final Matrix4f matrix4f = new Matrix4f();
    private final Vector3f vector3f = new Vector3f();

    private void priv_rkz(Matrix4f var1, Matrix4f var2) {
        this.parts[5].set(var1);
        this.parts[7].set(var2);
    }

    private void priv_zkz(int var1, NamesHelper.Crank var2, NamesHelper.Spec var3, float var4) {
        Matrix4f matrix4fx = this.parts[var1].set(this.body);
        Vector3f vector3fx = var3.grip() != null ? var3.grip() : new Vector3f(0.0F, 0.0F, 0.0F);
        float f = this.crank;
        float f1 = var1 == 13 ? vector3fx.y : -vector3fx.y;
        float f2 = var1 == 13 ? vector3fx.z : -vector3fx.z;
        float f3 = (float)Math.cos((double)f);
        float f4 = (float)Math.sin((double)f);
        float f5 = f1 * f3 - f2 * f4 - f1;
        float f6 = f1 * f4 + f2 * f3 - f2;
        matrix4fx.translate(0.0F, f5, f6);
    }

    private Matrix4f priv_xkz(Matrix4f var1, NamesHelper.Crank var2, float var3) {
        Vector3f vector3fx = var2.pivot();
        Vector3f vector3f1 = var2.axis();
        return var1.translate(vector3fx.x, vector3fx.y, vector3fx.z)
            .rotate(var3, vector3f1.x, vector3f1.y, vector3f1.z)
            .translate(-vector3fx.x, -vector3fx.y, -vector3fx.z);
    }

    private void priv_skz(Matrix4f var1, NamesHelper.Spec var2, int var3, float var4, boolean var5, NamesHelper.Crank var6) {
        NamesHelper.Wheel nameshelper$wheel = var2.wheels()[var3];
        if (nameshelper$wheel != null) {
            Vector3f vector3fx = nameshelper$wheel.center();
            Matrix4f matrix4fx = this.parts[1 + var3];
            Matrix4f matrix4f1 = this.parts[5 + var3];
            if (var6 != null) {
                matrix4fx.set(var1)
                    .translate(var6.axis().x * -this.travel[var3], var6.axis().y * -this.travel[var3], var6.axis().z * -this.travel[var3])
                    .translate(vector3fx.x, vector3fx.y, vector3fx.z)
                    .rotate(this.spin[var3], nameshelper$wheel.axle().x, nameshelper$wheel.axle().y, nameshelper$wheel.axle().z)
                    .translate(-vector3fx.x, -vector3fx.y, -vector3fx.z);
                matrix4f1.set(var1).translate(var6.axis().x * -this.travel[var3], var6.axis().y * -this.travel[var3], var6.axis().z * -this.travel[var3]);
            } else {
                matrix4fx.set(var1).translate(vector3fx.x, vector3fx.y + this.travel[var3], vector3fx.z);
                if (var4 != 0.0F) {
                    matrix4fx.rotateY(var4);
                }

                matrix4f1.set(matrix4fx);
                matrix4fx.rotate(this.spin[var3], nameshelper$wheel.axle().x, nameshelper$wheel.axle().y, nameshelper$wheel.axle().z);
                matrix4fx.translate(-vector3fx.x, -vector3fx.y, -vector3fx.z);
                matrix4f1.translate(-vector3fx.x, -vector3fx.y, -vector3fx.z);
            }
        }
    }

    public void compute(Matrix4fc var1, NamesHelper.Spec var2) {
        this.chassis.set(var1).scale(CarController.scale(var2)).rotateY((float)Math.toRadians((double)(-this.yaw)));
        this.chassis.rotateX(-this.groundPitch).rotateZ(this.groundRoll);
        if (var2.bike() && this.lean != 0.0F) {
            this.chassis.rotateZ(-this.lean);
        }

        if (this.wheelie != 0.0F) {
            float f = var2.wheels()[2].center().z;
            float f1 = 0.0F;
            this.chassis.translate(0.0F, f1, f).rotateX(-this.wheelie).translate(0.0F, -f1, -f);
        }

        this.body
            .set(this.chassis)
            .translate(0.0F, this.heave, 0.0F)
            .translate(0.0F, 0.45F, 0.0F)
            .rotateX(this.bodyPitch)
            .rotateZ(this.bodyRoll)
            .translate(0.0F, -0.45F, 0.0F);

        for (Matrix4f matrix4fx : this.parts) {
            matrix4fx.set(this.body);
        }

        NamesHelper.Crank nameshelper$crank = var2.steer();
        NamesHelper.Crank nameshelper$crank1 = var2.fork();
        NamesHelper.Crank nameshelper$crank2 = var2.swing();
        if (var2.bike()) {
            Matrix4f matrix4f2 = this.priv_xkz(
                new Matrix4f(this.body),
                nameshelper$crank1 != null ? nameshelper$crank1 : nameshelper$crank,
                this.wheelAngle * (nameshelper$crank1 != null ? nameshelper$crank1.ratio() : 1.0F)
            );
            if (nameshelper$crank1 != null) {
                this.parts[10]
                    .set(matrix4f2)
                    .translate(
                        nameshelper$crank1.axis().x * -this.travel[0],
                        nameshelper$crank1.axis().y * -this.travel[0],
                        nameshelper$crank1.axis().z * -this.travel[0]
                    );
            }

            if (nameshelper$crank != null) {
                this.priv_xkz(this.parts[9].set(this.body), nameshelper$crank, this.wheelAngle * nameshelper$crank.ratio());
            }

            this.priv_skz(matrix4f2, var2, 0, 0.0F, true, nameshelper$crank1);
            Matrix4f matrix4f1 = new Matrix4f(this.body);
            if (nameshelper$crank2 != null) {
                this.priv_xkz(matrix4f1, nameshelper$crank2, this.swing);
                this.parts[11].set(matrix4f1);
            }

            this.priv_skz(matrix4f1, var2, 2, 0.0F, false, null);
            this.priv_rkz(matrix4f2, matrix4f1);
        } else {
            if (nameshelper$crank != null) {
                this.priv_xkz(this.parts[9].set(this.body), nameshelper$crank, this.steer * nameshelper$crank.ratio());
            }

            for (int i = 0; i < 4; i++) {
                float f4 = i < 2 ? this.wheelAngle : 0.0F;
                if (f4 != 0.0F && var2.car()) {
                    float f2 = (float)Math.tan((double)f4) / var2.wheelbase();
                    f4 = (float)Math.atan2((double)(f2 * var2.wheelbase()), (double)(1.0F - var2.wheels()[i].center().x * f2));
                }

                this.priv_skz(this.chassis, var2, i, f4, false, null);
            }
        }

        if (var2.x5()) {
            float f3 = Math.copySign(0.949F, this.door);
            this.parts[this.door > 0.0F ? 18 : 19].translate(f3, 0.0F, 0.907F).rotateY(-this.door * 0.98F).translate(-f3, 0.0F, -0.907F);
            this.priv_xkz(this.parts[16], CRANK, Math.clamp(this.needleSpeed / 60.0F, 0.0F, 1.0F) * CRANK.ratio());
            this.priv_xkz(this.parts[17], CRANK_2, Math.clamp(this.needleRpm, 0.0F, 1.0F) * CRANK_2.ratio());
        }

        if (var2.kind() == NamesHelper.CarKind.BICYCLE && var2.swing() != null) {
            this.priv_xkz(this.parts[15].set(this.body), var2.swing(), this.spin[2] * var2.swing().ratio());
        }

        NamesHelper.Crank nameshelper$crank3 = var2.crank();
        if (nameshelper$crank3 != null) {
            this.priv_xkz(this.parts[12].set(this.body), nameshelper$crank3, this.crank);
            this.priv_zkz(13, nameshelper$crank3, var2, 0.0F);
            this.priv_zkz(14, nameshelper$crank3, var2, (float) Math.PI);
        }
    }

    public Vector3f bodyPoint(float var1, float var2, float var3, Vector3f var4) {
        return this.body.transformPosition(var1, var2, var3, var4);
    }
}

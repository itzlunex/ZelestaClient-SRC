package zelesta.topka.features.module.impl.render.cars;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class CarBodyPose {
    private static final Vector3f AXIS = new Vector3f(0.0F, 0.3798F, -0.9251F);
    private static final NamesHelper.Crank CRANK = new NamesHelper.Crank(new Vector3f(0.4843F, 1.1083F, 0.6564F), AXIS, -3.274F);
    private static final NamesHelper.Crank CRANK_2 = new NamesHelper.Crank(new Vector3f(0.3052F, 1.1083F, 0.6564F), AXIS, 3.274F);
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

    private void attachSwingArms(Matrix4f chassis, Matrix4f part) {
        this.parts[5].set(chassis);
        this.parts[7].set(part);
    }

    private void updateCrankPart(int var1, NamesHelper.Crank crank, NamesHelper.Spec spec, float pi) {
        Matrix4f matrix = this.parts[var1].set(this.body);
        Vector3f vector3f = spec.grip() != null ? spec.grip() : new Vector3f(0.0F, 0.0F, 0.0F);
        float crank2 = this.crank;
        float y = var1 == 13 ? vector3f.y : -vector3f.y;
        float z = var1 == 13 ? vector3f.z : -vector3f.z;
        float cos = (float)Math.cos((double)crank2);
        float sin = (float)Math.sin((double)crank2);
        float f5 = y * cos - z * sin - y;
        float f6 = y * sin + z * cos - z;
        matrix.translate(0.0F, f5, f6);
    }

    private Matrix4f rotateAround(Matrix4f part, NamesHelper.Crank crank, float swing) {
        Vector3f vector3f = crank.pivot();
        Vector3f vector3f2 = crank.axis();
        return part.translate(vector3f.x, vector3f.y, vector3f.z)
            .rotate(swing, vector3f2.x, vector3f2.y, vector3f2.z)
            .translate(-vector3f.x, -vector3f.y, -vector3f.z);
    }

    private void updateWheel(Matrix4f chassis, NamesHelper.Spec spec, int var3, float wheelAngle, boolean var5, NamesHelper.Crank crank) {
        NamesHelper.Wheel wheel = spec.wheels()[var3];
        if (wheel != null) {
            Vector3f vector3f = wheel.center();
            Matrix4f part = this.parts[1 + var3];
            Matrix4f part2 = this.parts[5 + var3];
            if (crank != null) {
                part.set(chassis)
                    .translate(crank.axis().x * -this.travel[var3], crank.axis().y * -this.travel[var3], crank.axis().z * -this.travel[var3])
                    .translate(vector3f.x, vector3f.y, vector3f.z)
                    .rotate(this.spin[var3], wheel.axle().x, wheel.axle().y, wheel.axle().z)
                    .translate(-vector3f.x, -vector3f.y, -vector3f.z);
                part2.set(chassis).translate(crank.axis().x * -this.travel[var3], crank.axis().y * -this.travel[var3], crank.axis().z * -this.travel[var3]);
            } else {
                part.set(chassis).translate(vector3f.x, vector3f.y + this.travel[var3], vector3f.z);
                if (wheelAngle != 0.0F) {
                    part.rotateY(wheelAngle);
                }

                part2.set(part);
                part.rotate(this.spin[var3], wheel.axle().x, wheel.axle().y, wheel.axle().z);
                part.translate(-vector3f.x, -vector3f.y, -vector3f.z);
                part2.translate(-vector3f.x, -vector3f.y, -vector3f.z);
            }
        }
    }

    public void compute(Matrix4fc matrix4fc, NamesHelper.Spec spec) {
        this.chassis.set(matrix4fc).scale(CarController.scale(spec)).rotateY((float)Math.toRadians((double)(-this.yaw)));
        this.chassis.rotateX(-this.groundPitch).rotateZ(this.groundRoll);
        if (spec.bike() && this.lean != 0.0F) {
            this.chassis.rotateZ(-this.lean);
        }

        if (this.wheelie != 0.0F) {
            float z = spec.wheels()[2].center().z;
            float f1 = 0.0F;
            this.chassis.translate(0.0F, f1, z).rotateX(-this.wheelie).translate(0.0F, -f1, -z);
        }

        this.body
            .set(this.chassis)
            .translate(0.0F, this.heave, 0.0F)
            .translate(0.0F, 0.45F, 0.0F)
            .rotateX(this.bodyPitch)
            .rotateZ(this.bodyRoll)
            .translate(0.0F, -0.45F, 0.0F);

        for (Matrix4f part : this.parts) {
            part.set(this.body);
        }

        NamesHelper.Crank crank = spec.steer();
        NamesHelper.Crank crank2 = spec.fork();
        NamesHelper.Crank crank3 = spec.swing();
        if (spec.bike()) {
            Matrix4f chassis = this.rotateAround(
                new Matrix4f(this.body),
                crank2 != null ? crank2 : crank,
                this.wheelAngle * (crank2 != null ? crank2.ratio() : 1.0F)
            );
            if (crank2 != null) {
                this.parts[10]
                    .set(chassis)
                    .translate(
                        crank2.axis().x * -this.travel[0],
                        crank2.axis().y * -this.travel[0],
                        crank2.axis().z * -this.travel[0]
                    );
            }

            if (crank != null) {
                this.rotateAround(this.parts[9].set(this.body), crank, this.wheelAngle * crank.ratio());
            }

            this.updateWheel(chassis, spec, 0, 0.0F, true, crank2);
            Matrix4f part = new Matrix4f(this.body);
            if (crank3 != null) {
                this.rotateAround(part, crank3, this.swing);
                this.parts[11].set(part);
            }

            this.updateWheel(part, spec, 2, 0.0F, false, null);
            this.attachSwingArms(chassis, part);
        } else {
            if (crank != null) {
                this.rotateAround(this.parts[9].set(this.body), crank, this.steer * crank.ratio());
            }

            for (int i = 0; i < 4; i++) {
                float wheelAngle = i < 2 ? this.wheelAngle : 0.0F;
                if (wheelAngle != 0.0F && spec.car()) {
                    float f2 = (float)Math.tan((double)wheelAngle) / spec.wheelbase();
                    wheelAngle = (float)Math.atan2((double)(f2 * spec.wheelbase()), (double)(1.0F - spec.wheels()[i].center().x * f2));
                }

                this.updateWheel(this.chassis, spec, i, wheelAngle, false, null);
            }
        }

        if (spec.x5()) {
            float f3 = Math.copySign(0.949F, this.door);
            this.parts[this.door > 0.0F ? 18 : 19].translate(f3, 0.0F, 0.907F).rotateY(-this.door * 0.98F).translate(-f3, 0.0F, -0.907F);
            this.rotateAround(this.parts[16], CRANK, Math.clamp(this.needleSpeed / 60.0F, 0.0F, 1.0F) * CRANK.ratio());
            this.rotateAround(this.parts[17], CRANK_2, Math.clamp(this.needleRpm, 0.0F, 1.0F) * CRANK_2.ratio());
        }

        if (spec.kind() == NamesHelper.CarKind.BICYCLE && spec.swing() != null) {
            this.rotateAround(this.parts[15].set(this.body), spec.swing(), this.spin[2] * spec.swing().ratio());
        }

        NamesHelper.Crank crank4 = spec.crank();
        if (crank4 != null) {
            this.rotateAround(this.parts[12].set(this.body), crank4, this.crank);
            this.updateCrankPart(13, crank4, spec, 0.0F);
            this.updateCrankPart(14, crank4, spec, (float) Math.PI);
        }
    }

    public Vector3f bodyPoint(float x, float y, float z, Vector3f vector3f) {
        return this.body.transformPosition(x, y, z, vector3f);
    }
}

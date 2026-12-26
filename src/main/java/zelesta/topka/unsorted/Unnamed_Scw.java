package zelesta.topka.unsorted;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.other.utils.render.LightPipeline;

@Environment(EnvType.CLIENT)
public final class Unnamed_Scw {
    private static final double DOUBLE_VALUE = 0.14;
    private static final double DOUBLE_VALUE_2 = 6.0;
    private static final int INT_VALUE = 512;
    private static final int INT_VALUE_2 = 3;
    private static final int INT_VALUE_3 = 4;
    private static final double DOUBLE_VALUE_3 = 0.16;
    private static final double DOUBLE_VALUE_4 = 0.9;
    private final List<Unnamed_Scw.Data_hp> list = new ArrayList<>();
    public int count;
    public float presence;
    public float[] x = new float[0];
    public float[] y = new float[0];
    public float[] z = new float[0];
    public float[] sideX = new float[0];
    public float[] sideZ = new float[0];
    public float[] height = new float[0];
    public float[] life = new float[0];
    public double[] born = new double[0];
    public double[] travelled = new double[0];
    private double doubleValue;

    public boolean update(Unnamed_Scw.Data_hp data, Vec3d cameraPos, double lifetimeSeconds) {
        if (!this.list.isEmpty() && this.list.getLast().distance(data) > 6.0) {
            this.clear();
        }

        if (this.list.isEmpty() || this.list.getLast().distance(data) >= 0.14) {
            this.list.add(data);
        }

        while (this.list.size() > 1 && (this.list.size() > 512 || data.born() - this.list.get(1).born() > lifetimeSeconds)) {
            this.doubleValue = this.doubleValue + this.list.get(0).distance(this.list.get(1));
            this.list.removeFirst();
        }

        Unnamed_Scw.Data_hp[] data_hps = this.withLeadingPoint(data);
        this.count = 0;
        if (data_hps.length < 2) {
            return false;
        } else {
            this.ensureCapacity((data_hps.length - 1) * 4 + 1);

            for (int i = 0; i < data_hps.length - 1; i++) {
                Unnamed_Scw.Data_hp data2 = data_hps[Math.max(0, i - 1)];
                Unnamed_Scw.Data_hp data3 = data_hps[i];
                Unnamed_Scw.Data_hp data4 = data_hps[i + 1];
                Unnamed_Scw.Data_hp data5 = data_hps[Math.min(data_hps.length - 1, i + 2)];

                for (int j = i == 0 ? 0 : 1; j <= 4; j++) {
                    double d0 = (double)j / 4.0;
                    Unnamed_Scw.Data_hp data6 = data3.mix(data4, d0);
                    this.addPoint(
                        data6,
                        catmullRom(data2.x, data3.x, data4.x, data5.x, d0) - cameraPos.x,
                        catmullRom(data2.y, data3.y, data4.y, data5.y, d0) - cameraPos.y,
                        catmullRom(data2.z, data3.z, data4.z, data5.z, d0) - cameraPos.z,
                        data.born(),
                        lifetimeSeconds
                    );
                }
            }

            double d1 = this.travelled[this.count - 1] - this.doubleValue;
            this.presence = LightPipeline.smoothstep((float)((d1 - 0.16) / 0.74));
            return this.presence > 0.0F;
        }
    }

    public void clear() {
        this.list.clear();
        this.count = 0;
        this.doubleValue = 0.0;
    }

    private void addPoint(Unnamed_Scw.Data_hp data, double var2, double var4, double var6, double var8, double lifetimeSeconds) {
        int i = this.count++;
        this.x[i] = (float)var2;
        this.y[i] = (float)var4;
        this.z[i] = (float)var6;
        float length = (float)Math.max(1.0E-4, Math.hypot(data.sideX, data.sideZ));
        this.sideX[i] = (float)data.sideX / length;
        this.sideZ[i] = (float)data.sideZ / length;
        this.height[i] = (float)data.height;
        this.life[i] = MathHelper.clamp((float)(1.0 - (var8 - data.born) / lifetimeSeconds), 0.0F, 1.0F);
        this.born[i] = data.born;
        this.travelled[i] = i == 0
            ? this.doubleValue
            : this.travelled[i - 1]
                + Math.sqrt(
                    (double)(
                        MathHelper.square(this.x[i] - this.x[i - 1])
                            + MathHelper.square(this.y[i] - this.y[i - 1])
                            + MathHelper.square(this.z[i] - this.z[i - 1])
                    )
                );
    }

    private Unnamed_Scw.Data_hp[] withLeadingPoint(Unnamed_Scw.Data_hp data) {
        Unnamed_Scw.Data_hp[] data_hps = new Unnamed_Scw.Data_hp[this.list.size() + 1];

        for (int i = 0; i < this.list.size(); i++) {
            data_hps[i] = this.list.get(i);
        }

        data_hps[data_hps.length - 1] = data;

        for (int k = 0; k < 3; k++) {
            Unnamed_Scw.Data_hp data2 = data_hps[0];

            for (int j = 1; j < data_hps.length - 1; j++) {
                Unnamed_Scw.Data_hp data3 = data_hps[j];
                Unnamed_Scw.Data_hp data4 = data2.mix(data_hps[j + 1], 0.5).mix(data3, 0.5);
                data_hps[j] = new Unnamed_Scw.Data_hp(
                    data4.x,
                    data4.y,
                    data4.z,
                    data4.sideX,
                    data4.sideZ,
                    data4.height,
                    data3.born
                );
                data2 = data3;
            }
        }

        return data_hps;
    }

    private static double catmullRom(double var0, double var2, double var4, double var6, double var8) {
        double d0 = var8 * var8;
        return 0.5
            * (2.0 * var2 + (var4 - var0) * var8 + (2.0 * var0 - 5.0 * var2 + 4.0 * var4 - var6) * d0 + (3.0 * var2 - var0 - 3.0 * var4 + var6) * d0 * var8);
    }

    private void ensureCapacity(int var1) {
        if (this.x.length < var1) {
            int i = var1 + 128;
            this.x = new float[i];
            this.y = new float[i];
            this.z = new float[i];
            this.sideX = new float[i];
            this.sideZ = new float[i];
            this.height = new float[i];
            this.life = new float[i];
            this.born = new double[i];
            this.travelled = new double[i];
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Data_hp(double x, double y, double z, double sideX, double sideZ, double height, double born) {
        public Unnamed_Scw.Data_hp mix(Unnamed_Scw.Data_hp data, double var2) {
            return new Unnamed_Scw.Data_hp(
                MathHelper.lerp(var2, this.x, data.x),
                MathHelper.lerp(var2, this.y, data.y),
                MathHelper.lerp(var2, this.z, data.z),
                MathHelper.lerp(var2, this.sideX, data.sideX),
                MathHelper.lerp(var2, this.sideZ, data.sideZ),
                MathHelper.lerp(var2, this.height, data.height),
                MathHelper.lerp(var2, this.born, data.born)
            );
        }

        public double distance(Unnamed_Scw.Data_hp data) {
            return Math.sqrt(MathHelper.square(this.x - data.x) + MathHelper.square(this.y - data.y) + MathHelper.square(this.z - data.z));
        }
    }
}

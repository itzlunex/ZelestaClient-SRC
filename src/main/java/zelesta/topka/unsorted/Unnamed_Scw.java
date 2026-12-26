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

    public boolean update(Unnamed_Scw.Data_hp var1, Vec3d var2, double var3) {
        if (!this.list.isEmpty() && this.list.getLast().distance(var1) > 6.0) {
            this.clear();
        }

        if (this.list.isEmpty() || this.list.getLast().distance(var1) >= 0.14) {
            this.list.add(var1);
        }

        while (this.list.size() > 1 && (this.list.size() > 512 || var1.born() - this.list.get(1).born() > var3)) {
            this.doubleValue = this.doubleValue + this.list.get(0).distance(this.list.get(1));
            this.list.removeFirst();
        }

        Unnamed_Scw.Data_hp[] aunnamed_scw$data_hp = this.priv_tkf(var1);
        this.count = 0;
        if (aunnamed_scw$data_hp.length < 2) {
            return false;
        } else {
            this.priv_jkf((aunnamed_scw$data_hp.length - 1) * 4 + 1);

            for (int i = 0; i < aunnamed_scw$data_hp.length - 1; i++) {
                Unnamed_Scw.Data_hp unnamed_scw$data_hp = aunnamed_scw$data_hp[Math.max(0, i - 1)];
                Unnamed_Scw.Data_hp unnamed_scw$data_hp1 = aunnamed_scw$data_hp[i];
                Unnamed_Scw.Data_hp unnamed_scw$data_hp2 = aunnamed_scw$data_hp[i + 1];
                Unnamed_Scw.Data_hp unnamed_scw$data_hp3 = aunnamed_scw$data_hp[Math.min(aunnamed_scw$data_hp.length - 1, i + 2)];

                for (int j = i == 0 ? 0 : 1; j <= 4; j++) {
                    double d0 = (double)j / 4.0;
                    Unnamed_Scw.Data_hp unnamed_scw$data_hp4 = unnamed_scw$data_hp1.mix(unnamed_scw$data_hp2, d0);
                    this.priv_ckf(
                        unnamed_scw$data_hp4,
                        priv_hkf(unnamed_scw$data_hp.x, unnamed_scw$data_hp1.x, unnamed_scw$data_hp2.x, unnamed_scw$data_hp3.x, d0) - var2.x,
                        priv_hkf(unnamed_scw$data_hp.y, unnamed_scw$data_hp1.y, unnamed_scw$data_hp2.y, unnamed_scw$data_hp3.y, d0) - var2.y,
                        priv_hkf(unnamed_scw$data_hp.z, unnamed_scw$data_hp1.z, unnamed_scw$data_hp2.z, unnamed_scw$data_hp3.z, d0) - var2.z,
                        var1.born(),
                        var3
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

    private void priv_ckf(Unnamed_Scw.Data_hp var1, double var2, double var4, double var6, double var8, double var10) {
        int i = this.count++;
        this.x[i] = (float)var2;
        this.y[i] = (float)var4;
        this.z[i] = (float)var6;
        float f = (float)Math.max(1.0E-4, Math.hypot(var1.sideX, var1.sideZ));
        this.sideX[i] = (float)var1.sideX / f;
        this.sideZ[i] = (float)var1.sideZ / f;
        this.height[i] = (float)var1.height;
        this.life[i] = MathHelper.clamp((float)(1.0 - (var8 - var1.born) / var10), 0.0F, 1.0F);
        this.born[i] = var1.born;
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

    private Unnamed_Scw.Data_hp[] priv_tkf(Unnamed_Scw.Data_hp var1) {
        Unnamed_Scw.Data_hp[] aunnamed_scw$data_hp = new Unnamed_Scw.Data_hp[this.list.size() + 1];

        for (int i = 0; i < this.list.size(); i++) {
            aunnamed_scw$data_hp[i] = this.list.get(i);
        }

        aunnamed_scw$data_hp[aunnamed_scw$data_hp.length - 1] = var1;

        for (int k = 0; k < 3; k++) {
            Unnamed_Scw.Data_hp unnamed_scw$data_hp = aunnamed_scw$data_hp[0];

            for (int j = 1; j < aunnamed_scw$data_hp.length - 1; j++) {
                Unnamed_Scw.Data_hp unnamed_scw$data_hp1 = aunnamed_scw$data_hp[j];
                Unnamed_Scw.Data_hp unnamed_scw$data_hp2 = unnamed_scw$data_hp.mix(aunnamed_scw$data_hp[j + 1], 0.5).mix(unnamed_scw$data_hp1, 0.5);
                aunnamed_scw$data_hp[j] = new Unnamed_Scw.Data_hp(
                    unnamed_scw$data_hp2.x,
                    unnamed_scw$data_hp2.y,
                    unnamed_scw$data_hp2.z,
                    unnamed_scw$data_hp2.sideX,
                    unnamed_scw$data_hp2.sideZ,
                    unnamed_scw$data_hp2.height,
                    unnamed_scw$data_hp1.born
                );
                unnamed_scw$data_hp = unnamed_scw$data_hp1;
            }
        }

        return aunnamed_scw$data_hp;
    }

    private static double priv_hkf(double var0, double var2, double var4, double var6, double var8) {
        double d0 = var8 * var8;
        return 0.5
            * (2.0 * var2 + (var4 - var0) * var8 + (2.0 * var0 - 5.0 * var2 + 4.0 * var4 - var6) * d0 + (3.0 * var2 - var0 - 3.0 * var4 + var6) * d0 * var8);
    }

    private void priv_jkf(int var1) {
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
        public Unnamed_Scw.Data_hp mix(Unnamed_Scw.Data_hp var1, double var2) {
            return new Unnamed_Scw.Data_hp(
                MathHelper.lerp(var2, this.x, var1.x),
                MathHelper.lerp(var2, this.y, var1.y),
                MathHelper.lerp(var2, this.z, var1.z),
                MathHelper.lerp(var2, this.sideX, var1.sideX),
                MathHelper.lerp(var2, this.sideZ, var1.sideZ),
                MathHelper.lerp(var2, this.height, var1.height),
                MathHelper.lerp(var2, this.born, var1.born)
            );
        }

        public double distance(Unnamed_Scw.Data_hp var1) {
            return Math.sqrt(MathHelper.square(this.x - var1.x) + MathHelper.square(this.y - var1.y) + MathHelper.square(this.z - var1.z));
        }
    }
}

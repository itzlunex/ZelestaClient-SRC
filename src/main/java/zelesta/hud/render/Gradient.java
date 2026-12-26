package zelesta.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Gradient {
    public static final int MAX_STOPS = 4;
    private final Gradient.Mode_v type;
    private final int[] intValues;
    private final float[] floatValues;
    private final float angle;
    private final float startServer;
    private final float minX;
    private final float centerY;
    private final float radius;
    private final float[] lab = new float[16];

    public float radius() {
        return this.radius;
    }

    public float centerY() {
        return this.centerY;
    }

    private Gradient(Gradient.Mode_v var1, int[] var2, float[] var3, float var4, float var5, float var6, float var7, float var8) {
        if (var2.length != 0 && var2.length <= 4) {
            this.type = var1;
            this.intValues = (int[])var2.clone();
            this.floatValues = (float[])var3.clone();
            this.angle = var4;
            this.startServer = var5;
            this.minX = var6;
            this.centerY = var7;
            this.radius = var8;

            for (int i = 0; i < var2.length; i++) {
                float[] afloat = HudColors.toOklab(var2[i]);
                this.lab[i * 4] = afloat[0];
                this.lab[i * 4 + 1] = afloat[1];
                this.lab[i * 4 + 2] = afloat[2];
                this.lab[i * 4 + 3] = (float)HudColors.getAlpha(var2[i]) / 255.0F;
            }
        } else {
            throw new IllegalArgumentException("Paint needs 1..4 colors");
        }
    }

    public float done(int var1) {
        return this.floatValues[var1];
    }

    public Gradient.Mode_v type() {
        return this.type;
    }

    public float startServer() {
        return this.startServer;
    }

    public static Gradient linear(float var0, int... var1) {
        return new Gradient(Gradient.Mode_v.LINEAR, var1, priv_zbc(var1.length), var0, 0.0F, 0.5F, 0.5F, 1.0F);
    }

    public float minX() {
        return this.minX;
    }

    public float angle() {
        return this.angle;
    }

    private static float[] priv_zbc(int var0) {
        float[] afloat = new float[var0];

        for (int i = 0; i < var0; i++) {
            afloat[i] = var0 == 1 ? 0.0F : (float)i / (float)(var0 - 1);
        }

        return afloat;
    }

    public Gradient spinning(float var1) {
        return new Gradient(this.type, this.intValues, this.floatValues, this.angle, var1, this.minX, this.centerY, this.radius);
    }

    public Gradient faded(float var1) {
        if (var1 >= 1.0F) {
            return this;
        } else {
            int[] aint = new int[this.intValues.length];

            for (int i = 0; i < this.intValues.length; i++) {
                aint[i] = HudColors.fade(this.intValues[i], var1);
            }

            return new Gradient(this.type, aint, this.floatValues, this.angle, this.startServer, this.minX, this.centerY, this.radius);
        }
    }

    public static Gradient radial(float var0, float var1, float var2, int... var3) {
        return new Gradient(Gradient.Mode_v.RADIAL, var3, priv_zbc(var3.length), 0.0F, 0.0F, var0, var1, var2);
    }

    public int getColor(int var1) {
        return this.intValues[var1];
    }

    public static Gradient solid(int var0) {
        return new Gradient(Gradient.Mode_v.SOLID, new int[]{var0}, new float[]{0.0F}, 0.0F, 0.0F, 0.5F, 0.5F, 1.0F);
    }

    public static Gradient conic(float var0, int... var1) {
        return new Gradient(Gradient.Mode_v.CONIC, var1, priv_zbc(var1.length), var0, 0.0F, 0.5F, 0.5F, 1.0F);
    }

    public Gradient withStops(float... var1) {
        if (var1.length != this.intValues.length) {
            throw new IllegalArgumentException("stops count must match colors");
        } else {
            return new Gradient(this.type, this.intValues, var1, this.angle, this.startServer, this.minX, this.centerY, this.radius);
        }
    }

    public float[] lab() {
        return this.lab;
    }

    public int stopCount() {
        return this.intValues.length;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_v {
        SOLID,
        LINEAR,
        RADIAL,
        CONIC;
    }
}

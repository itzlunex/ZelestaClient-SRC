package zelesta.topka.other.utils.math;

import java.security.SecureRandom;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class MathHelper2 implements IMinecraft {
    private static final double[] DOUBLE_VALUES = new double[65536];
    private static float[] floatValues;
    private static float[] floatValues2;
    private static long lastTime = 0L;
    public static double PI2 = Math.PI * 2;
    private static final Random RANDOM = new Random();
    public static final Matrix4f lastProjMat = new Matrix4f();
    public static final Matrix4f lastModMat = new Matrix4f();
    public static final Matrix4f lastWorldSpaceMatrix = new Matrix4f();

    private MathHelper2() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static double sin(double var0) {
        int i = (int)(var0 * 10430.378350470453) & 65535;
        return DOUBLE_VALUES[i];
    }

    public static double cos(double var0) {
        int i = (int)(var0 * 10430.378350470453 + 16384.0) & 65535;
        return DOUBLE_VALUES[i];
    }

    public static double round(double var0, int var2) {
        double d0 = Math.pow(10.0, (double)var2);
        return (double)Math.round(var0 * d0) / d0;
    }

    public static float round(float var0, int var1) {
        float f = (float)Math.pow(10.0, (double)var1);
        return (float)Math.round(var0 * f) / f;
    }

    public static float round(float var0, float increment) {
        return (float)Math.round(var0 / increment) * increment;
    }

    public static double clamp(double var0, double min, double max) {
        return Math.max(min, Math.min(max, var0));
    }

    public static float clamp(float ifAbsent, float min, float max) {
        if (ifAbsent < min) {
            return min;
        } else {
            return ifAbsent > max ? max : ifAbsent;
        }
    }

    public static float step(float var0, float var1) {
        return (float)Math.round(var0 / var1) * var1;
    }

    public static float random(double var0, double var2) {
        return (float)(var0 + (var2 - var0) * Math.random());
    }

    public static float randomSin(double var0, double var2, double var4) {
        return (float)(Math.sin((double)System.currentTimeMillis() / var4) * (double)randomLerp((float)var0, (float)var2));
    }

    public static boolean isInRegion(int var0, int var1, float var2, float var3, float var4, float var5) {
        return (float)var0 >= var2 && (float)var1 >= var3 && (float)var0 <= var2 + var4 && (float)var1 <= var3 + var5;
    }

    public static float fast(float var0, float var1, float var2) {
        return (1.0F - MathHelper.clamp((float)(deltaTime() * (double)var2), 0.0F, 1.0F)) * var0
            + MathHelper.clamp((float)(deltaTime() * (double)var2), 0.0F, 1.0F) * var1;
    }

    public static float distanceSq(float var0, float var1, float var2, float var3) {
        float f = var2 - var0;
        float f1 = var3 - var1;
        return f * f + f1 * f1;
    }

    public static float random1(float var0, float var1) {
        return (float)(Math.random() * (double)(var1 - var0) + (double)var0);
    }

    public static float distance3d(float var0, float var1, float var2, float var3, float var4, float var5) {
        float f = var3 - var0;
        float f1 = var4 - var1;
        float f2 = var5 - var2;
        return (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2));
    }

    public static float randomCos(double var0, double var2, double var4) {
        return (float)(Math.cos((double)System.currentTimeMillis() / var4) * (double)randomLerp((float)var0, (float)var2));
    }

    public static double deltaTime() {
        return mc.getCurrentFps() > 0 ? 1.0 / (double)mc.getCurrentFps() : 1.0;
    }

    public static float clampMin(float var0, float var1) {
        return var0 < var1 ? var1 : var0;
    }

    public static double clampMin(double var0, double var2) {
        return var0 < var2 ? var2 : var0;
    }

    public static int clampMin(int var0, int var1) {
        return var0 < var1 ? var1 : var0;
    }

    public static float calcHypot(float var0, float var1) {
        return (float)Math.sqrt((double)(var0 * var0 + var1 * var1));
    }

    public static Vec3d cosSin(int var0, int var1, double var2) {
        int i = Math.min(var0, var1);
        float f = (float)(Math.cos((double)i * PI2 / (double)var1) * var2);
        float f1 = (float)(-Math.sin((double)i * PI2 / (double)var1) * var2);
        return new Vec3d((double)f, 0.0, (double)f1);
    }

    public static double clamps(double var0, double var2, double var4) {
        return Math.max(var0, Math.min(var2, var4));
    }

    public static float expDecay(float var0, float var1, float var2) {
        return var1 + (var0 - var1) * (float)Math.exp((double)(-var2));
    }

    private static void checkRange(double min, double max) {
        if (max < min) {
            throw new IllegalArgumentException("max cannot be less than min.");
        }
    }

    public static float wrapLerp(float var0, float var1, float var2) {
        return var1 + var0 * MathHelper.wrapDegrees(var2 - var1);
    }

    public static double interpolate(double var0, double var2) {
        return lerp((double)mc.getRenderTickCounter().getTickProgress(false), var0, var2);
    }

    public static float interpolate(double var0, double var2, double var4) {
        return (float)(var0 + (var2 - var0) * var4);
    }

    public static Vec3d interpolate(Vec3d vec, Vec3d vec2) {
        return new Vec3d(
            interpolate(vec.x, vec2.x), interpolate(vec.y, vec2.y), interpolate(vec.z, vec2.z)
        );
    }

    public static int randomInt(int var0, int var1) {
        return var0 + (int)(Math.random() * (double)(var1 - var0 + 1));
    }

    public static double getRandomNumberBetween(double var0, double var2) {
        return Math.random() * (var2 - var0) + var0;
    }

    public static float wrapAngleTo180_float(float var0) {
        if ((var0 = var0 % 360.0F) >= 180.0F) {
            var0 -= 360.0F;
        }

        if (var0 < -180.0F) {
            var0 += 360.0F;
        }

        return var0;
    }

    public static float randomGaussianSmooth(double var0, double var2, double var4) {
        double d0 = (var0 + var2) * 0.5;
        double d1 = (var2 - var0) / 6.0;
        double d2 = RANDOM.nextGaussian() * d1;
        double sin = Math.sin((double)System.currentTimeMillis() / var4);
        double d4 = d0 + d2 * sin;
        return (float)Math.max(var0, Math.min(var2, d4));
    }

    public static float invertScaleValue(float var0, float var1, float var2, float var3, float var4) {
        if (var2 - var1 == 0.0F) {
            throw new IllegalArgumentException("Диапазон входных значений не может быть равен нулю.");
        } else {
            float f = (var2 - var0) / (var2 - var1) * (var4 - var3) + var3;
            return Math.max(var3, Math.min(var4, f));
        }
    }

    public static double easeInOutQuadWave(double var0) {
        var0 = (var0 > 0.5 ? 1.0 - var0 : var0) * 2.0;
        var0 = var0 < 0.5 ? 2.0 * var0 * var0 : 1.0 - Math.pow(-2.0 * var0 + 2.0, 2.0) / 2.0;
        return var0 > 1.0 ? 1.0 : (var0 < 0.0 ? 0.0 : var0);
    }

    public static Float parseFloatOrNull(String text) {
        try {
            return Float.parseFloat(text.replace(',', '.'));
        } catch (NumberFormatException numberFormatException) {
            return null;
        }
    }

    public static double getScaleFactor() {
        return (double)mc.getWindow().getScaleFactor();
    }

    public static float randomGaussian(double legitDelayMin, double var2) {
        double d0 = (legitDelayMin + var2) * 0.5;
        double d1 = (var2 - legitDelayMin) / 6.0;
        double d2 = d0 + RANDOM.nextGaussian() * d1;
        return (float)Math.max(legitDelayMin, Math.min(var2, d2));
    }

    public static float normalizeAngle(float var0) {
        return wrapAngleTo180_float(var0);
    }

    public static float degreeToRad(float var0) {
        return var0 * (float) (Math.PI / 180.0);
    }

    public static float smoothRandom(float var0, float var1, float var2) {
        if (floatValues == null) {
            floatValues = new float[]{(var0 + var1) / 2.0F};
            floatValues2 = new float[]{randomValue(var0, var1)};
        }

        long now = System.currentTimeMillis();
        if ((double)(now - lastTime) > 250.0 + Math.random() * 300.0) {
            floatValues2[0] = randomValue(var0, var1);
            lastTime = now;
        }

        floatValues[0] = floatValues[0] + (floatValues2[0] - floatValues[0]) * var2;
        return floatValues[0];
    }

    public static float springInterp(float var0, float var1, float var2, float var3) {
        float f = (var1 - var0) * var2;
        return var0 + f * (1.0F - var3);
    }

    public static int floorNearestMulN(int var0, int var1) {
        return var1 * (int)Math.floor((double)var0 / (double)var1);
    }

    public static float textScrolling(float var0) {
        short short1 = 6000;
        return (float)MathHelper.clamp((double)(System.currentTimeMillis() % (long)short1) * Math.PI / (double)short1, 0.0, 1.0) * var0;
    }

    public static float radToDegree(float var0) {
        return var0 * (float) (180.0 / Math.PI);
    }

    public static float lerp(float var0, float var1, float var2) {
        return var1 + var0 * (var2 - var1);
    }

    public static double lerp(double tickProgress, double var2, double var4) {
        return var2 + tickProgress * (var4 - var2);
    }

    public static float randomLerp(float var0, float var1) {
        return Interpolator.lerp(var1, var0, (double)new SecureRandom().nextFloat());
    }

    public static boolean isHovered(float mouseX, float mouseY, float x, float y, float width, float height) {
        return mouseX > x && mouseX < x + width && mouseY > y && mouseY < y + height;
    }

    public static float randomValue(float min, float max) {
        checkRange((double)min, (double)max);
        return min + ThreadLocalRandom.current().nextFloat() * (max - min);
    }

    public static double randomValue(double min, double max) {
        checkRange(min, max);
        return min + ThreadLocalRandom.current().nextDouble() * (max - min);
    }

    static {
        for (int i = 0; i < 65536; i++) {
            DOUBLE_VALUES[i] = Math.sin((double)i * (Math.PI * 2) / 65536.0);
        }
    }
}

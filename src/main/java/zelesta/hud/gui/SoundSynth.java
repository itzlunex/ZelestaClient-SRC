package zelesta.hud.gui;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.BufferUtils;

@Environment(EnvType.CLIENT)
public final class SoundSynth {
    public static final int RATE = 44100;

    private SoundSynth() {
    }

    public static float[] buffer(float var0) {
        return new float[Math.max(1, Math.round(var0 * 44100.0F))];
    }

    public static float[] finish(float[] var0, float var1) {
        float f = 0.0F;

        for (float f1 : var0) {
            f = Math.max(f, Math.abs(f1));
        }

        float f2 = f <= 0.0F ? 1.0F : var1 / f;
        int i = Math.min(var0.length / 4, 220);

        for (int j = 0; j < var0.length; j++) {
            float f3 = 1.0F;
            if (j < 40) {
                f3 = (float)j / 40.0F;
            }

            if (j > var0.length - i) {
                f3 = Math.min(f3, (float)(var0.length - j) / (float)i);
            }

            var0[j] *= f2 * f3;
        }

        return var0;
    }

    public static void soften(float[] var0, float var1) {
        float f = 0.0F;

        for (int i = 0; i < var0.length; i++) {
            f += (var0[i] - f) * (1.0F - var1);
            var0[i] = f;
        }
    }

    public static void tone(float[] var0, float var1, float var2, float var3, float var4, SoundSynth.Mode_a var5, float var6, float var7, float var8) {
        int i = Math.round(var1 * 44100.0F);
        int j = Math.round(var2 * 44100.0F);
        double d0 = 0.0;

        for (int k = 0; k < j && i + k < var0.length; k++) {
            float f = (float)k / 44100.0F;
            float f1 = j <= 1 ? 0.0F : (float)k / (float)(j - 1);
            double d1 = (double)var3 * Math.pow((double)(var4 / var3), (double)f1);
            d0 += d1 / 44100.0;
            double d2 = d0 - Math.floor(d0);

            float f2 = switch (var5) {
                case SINE -> (float)Math.sin(d2 * Math.PI * 2.0);
                case SQUARE -> d2 < 0.5 ? 1.0F : -1.0F;
                case SAW -> (float)(d2 * 2.0 - 1.0);
                case TRIANGLE -> (float)(d2 < 0.5 ? d2 * 4.0 - 1.0 : 3.0 - d2 * 4.0);
            };
            var0[i + k] = var0[i + k] + f2 * priv_abe(f, var7, var8) * var6;
        }
    }

    public static void noise(float[] var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, long var8) {
        Random random = new Random(var8);
        int i = Math.round(var1 * 44100.0F);
        int j = Math.round(var2 * 44100.0F);
        float f = 0.0F;
        float f1 = 0.0F;

        for (int k = 0; k < j && i + k < var0.length; k++) {
            float f2 = (float)k / 44100.0F;
            float f3 = random.nextFloat() * 2.0F - 1.0F;
            if (var6 > 0.0F) {
                f += (f3 - f) * (1.0F - var6);
                f3 = f;
            }

            if (var7 > 0.0F) {
                f1 += (f3 - f1) * (1.0F - var7);
                f3 -= f1;
            }

            var0[i + k] = var0[i + k] + f3 * priv_abe(f2, var4, var5) * var3;
        }
    }

    public static ByteBuffer toPcm(float[] var0) {
        ByteBuffer bytebuffer = BufferUtils.createByteBuffer(var0.length * 2).order(ByteOrder.LITTLE_ENDIAN);

        for (float f : var0) {
            bytebuffer.putShort((short)Math.round(Math.clamp(f, -1.0F, 1.0F) * 32767.0F));
        }

        bytebuffer.flip();
        return bytebuffer;
    }

    private static float priv_abe(float var0, float var1, float var2) {
        float f = var1 <= 0.0F ? 1.0F : Math.min(1.0F, var0 / var1);
        return f * (float)Math.exp((double)(-var0 / Math.max(5.0E-4F, var2)));
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_a {
        SINE,
        SQUARE,
        SAW,
        TRIANGLE;
    }
}

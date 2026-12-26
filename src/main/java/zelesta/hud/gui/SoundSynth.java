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

    public static float[] finish(float[] samples, float var1) {
        float f = 0.0F;

        for (float sample : samples) {
            f = Math.max(f, Math.abs(sample));
        }

        float f2 = f <= 0.0F ? 1.0F : var1 / f;
        int i = Math.min(samples.length / 4, 220);

        for (int j = 0; j < samples.length; j++) {
            float f3 = 1.0F;
            if (j < 40) {
                f3 = (float)j / 40.0F;
            }

            if (j > samples.length - i) {
                f3 = Math.min(f3, (float)(samples.length - j) / (float)i);
            }

            samples[j] *= f2 * f3;
        }

        return samples;
    }

    public static void soften(float[] samples, float var1) {
        float f = 0.0F;

        for (int i = 0; i < samples.length; i++) {
            f += (samples[i] - f) * (1.0F - var1);
            samples[i] = f;
        }
    }

    public static void tone(float[] samples, float startSeconds, float durationSeconds, float startFrequency, float endFrequency, SoundSynth.Mode_a sine, float volume, float var7, float var8) {
        int i = Math.round(startSeconds * 44100.0F);
        int j = Math.round(durationSeconds * 44100.0F);
        double d0 = 0.0;

        for (int k = 0; k < j && i + k < samples.length; k++) {
            float f = (float)k / 44100.0F;
            float f1 = j <= 1 ? 0.0F : (float)k / (float)(j - 1);
            double d1 = (double)startFrequency * Math.pow((double)(endFrequency / startFrequency), (double)f1);
            d0 += d1 / 44100.0;
            double d2 = d0 - Math.floor(d0);

            float f2 = switch (sine) {
                case SINE -> (float)Math.sin(d2 * Math.PI * 2.0);
                case SQUARE -> d2 < 0.5 ? 1.0F : -1.0F;
                case SAW -> (float)(d2 * 2.0 - 1.0);
                case TRIANGLE -> (float)(d2 < 0.5 ? d2 * 4.0 - 1.0 : 3.0 - d2 * 4.0);
            };
            samples[i + k] = samples[i + k] + f2 * envelope(f, var7, var8) * volume;
        }
    }

    public static void noise(float[] samples, float startSeconds, float durationSeconds, float var3, float var4, float var5, float var6, float var7, long seed) {
        Random random = new Random(seed);
        int i = Math.round(startSeconds * 44100.0F);
        int j = Math.round(durationSeconds * 44100.0F);
        float f = 0.0F;
        float f1 = 0.0F;

        for (int k = 0; k < j && i + k < samples.length; k++) {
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

            samples[i + k] = samples[i + k] + f3 * envelope(f2, var4, var5) * var3;
        }
    }

    public static ByteBuffer toPcm(float[] render) {
        ByteBuffer buffer = BufferUtils.createByteBuffer(render.length * 2).order(ByteOrder.LITTLE_ENDIAN);

        for (float f : render) {
            buffer.putShort((short)Math.round(Math.clamp(f, -1.0F, 1.0F) * 32767.0F));
        }

        buffer.flip();
        return buffer;
    }

    private static float envelope(float var0, float var1, float var2) {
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

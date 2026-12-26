package zelesta.hud.gui;

import java.util.Locale;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum UiSound {
    TICK,
    CLICK,
    SNAP,
    WOOD,
    BLIP,
    POP,
    BUBBLE,
    WATER,
    BELL,
    CHIME,
    CRYSTAL,
    GLASS,
    METAL,
    COIN,
    PUNCH,
    THUD,
    DRUM,
    LASER,
    ZAP,
    BOING,
    WHOOSH,
    HEARTBEAT,
    FANFARE,
    POWER_UP,
    POWER_DOWN,
    ORB,
    CREAM_PRESS,
    CREAM_LAND,
    CREAM_RETURN,
    CREAM_OPEN,
    CREAM_BUBBLE,
    CREAM_TICK,
    CREAM_ON,
    CREAM_OFF,
    CREAM_KEY,
    CREAM_ERASE,
    CREAM_NOTIFY;

    public static UiSound get(String var0) {
        for (UiSound uisound : values()) {
            if (uisound.id().equals(var0)) {
                return uisound;
            }
        }

        return null;
    }

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public float[] render() {
        float[] afloat;
        switch (this) {
            case TICK:
                afloat = SoundSynth.buffer(0.06F);
                SoundSynth.tone(afloat, 0.0F, 0.05F, 3600.0F, 3300.0F, SoundSynth.Mode_a.SINE, 1.0F, 6.0E-4F, 0.007F);
                SoundSynth.tone(afloat, 0.0F, 0.05F, 7100.0F, 6800.0F, SoundSynth.Mode_a.SINE, 0.25F, 4.0E-4F, 0.004F);
                SoundSynth.noise(afloat, 0.0F, 0.006F, 0.35F, 0.0F, 0.0015F, 0.0F, 0.6F, 11L);
                break;
            case CLICK:
                afloat = SoundSynth.buffer(0.05F);
                SoundSynth.tone(afloat, 0.0F, 0.03F, 1900.0F, 1200.0F, SoundSynth.Mode_a.SQUARE, 0.35F, 4.0E-4F, 0.004F);
                SoundSynth.tone(afloat, 0.0F, 0.04F, 620.0F, 520.0F, SoundSynth.Mode_a.SINE, 0.8F, 6.0E-4F, 0.01F);
                break;
            case SNAP:
                afloat = SoundSynth.buffer(0.04F);
                SoundSynth.noise(afloat, 0.0F, 0.03F, 1.0F, 0.0F, 0.004F, 0.0F, 0.82F, 21L);
                SoundSynth.tone(afloat, 0.0F, 0.02F, 2400.0F, 1800.0F, SoundSynth.Mode_a.SINE, 0.3F, 3.0E-4F, 0.004F);
                break;
            case WOOD:
                afloat = SoundSynth.buffer(0.1F);
                SoundSynth.tone(afloat, 0.0F, 0.09F, 880.0F, 840.0F, SoundSynth.Mode_a.SINE, 1.0F, 8.0E-4F, 0.025F);
                SoundSynth.tone(afloat, 0.0F, 0.05F, 1760.0F, 1700.0F, SoundSynth.Mode_a.SINE, 0.4F, 5.0E-4F, 0.012F);
                SoundSynth.noise(afloat, 0.0F, 0.005F, 0.3F, 0.0F, 0.002F, 0.3F, 0.0F, 31L);
                break;
            case BLIP:
                afloat = SoundSynth.buffer(0.08F);
                SoundSynth.tone(afloat, 0.0F, 0.07F, 1320.0F, 1320.0F, SoundSynth.Mode_a.SINE, 1.0F, 0.001F, 0.022F);
                SoundSynth.tone(afloat, 0.0F, 0.07F, 2640.0F, 2640.0F, SoundSynth.Mode_a.TRIANGLE, 0.15F, 0.001F, 0.015F);
                break;
            case POP:
                afloat = SoundSynth.buffer(0.12F);
                SoundSynth.tone(afloat, 0.0F, 0.1F, 950.0F, 170.0F, SoundSynth.Mode_a.SINE, 1.0F, 8.0E-4F, 0.035F);
                SoundSynth.noise(afloat, 0.0F, 0.012F, 0.25F, 0.0F, 0.004F, 0.2F, 0.0F, 41L);
                break;
            case BUBBLE:
                afloat = SoundSynth.buffer(0.2F);
                SoundSynth.tone(afloat, 0.0F, 0.1F, 320.0F, 1500.0F, SoundSynth.Mode_a.SINE, 1.0F, 0.004F, 0.06F);
                SoundSynth.tone(afloat, 0.07F, 0.1F, 500.0F, 1900.0F, SoundSynth.Mode_a.SINE, 0.5F, 0.004F, 0.045F);
                break;
            case WATER:
                afloat = SoundSynth.buffer(0.35F);
                Random random1 = new Random(51L);

                for (int k1 = 0; k1 < 5; k1++) {
                    float f5 = random1.nextFloat() * 0.24F;
                    float f6 = 500.0F + random1.nextFloat() * 500.0F;
                    SoundSynth.tone(afloat, f5, 0.08F, f6, f6 * 2.6F, SoundSynth.Mode_a.SINE, 0.5F + random1.nextFloat() * 0.5F, 0.003F, 0.03F);
                }
                break;
            case BELL:
                afloat = SoundSynth.buffer(1.2F);
                float[] afloat5 = new float[]{1046.5F, 2093.0F, 3139.5F, 4186.0F, 5232.0F};
                float[] afloat6 = new float[]{1.0F, 0.5F, 0.28F, 0.14F, 0.07F};

                for (int l1 = 0; l1 < afloat5.length; l1++) {
                    SoundSynth.tone(
                        afloat, 0.0F, 1.2F, afloat5[l1], afloat5[l1] * 0.998F, SoundSynth.Mode_a.SINE, afloat6[l1], 0.002F, 0.9F / (1.0F + (float)l1 * 0.6F)
                    );
                }
                break;
            case CHIME:
                afloat = SoundSynth.buffer(0.7F);
                float[] afloat4 = new float[]{1568.0F, 1975.5F, 2349.3F};

                for (int j1 = 0; j1 < afloat4.length; j1++) {
                    SoundSynth.tone(afloat, (float)j1 * 0.075F, 0.5F, afloat4[j1], afloat4[j1], SoundSynth.Mode_a.SINE, 1.0F, 0.002F, 0.28F);
                    SoundSynth.tone(afloat, (float)j1 * 0.075F, 0.3F, afloat4[j1] * 2.0F, afloat4[j1] * 2.0F, SoundSynth.Mode_a.SINE, 0.25F, 0.002F, 0.12F);
                }
                break;
            case CRYSTAL:
                afloat = SoundSynth.buffer(0.8F);
                SoundSynth.tone(afloat, 0.0F, 0.8F, 4186.0F, 4180.0F, SoundSynth.Mode_a.SINE, 1.0F, 0.001F, 0.3F);
                SoundSynth.tone(afloat, 0.01F, 0.6F, 6272.0F, 6260.0F, SoundSynth.Mode_a.SINE, 0.55F, 0.001F, 0.2F);
                SoundSynth.tone(afloat, 0.03F, 0.5F, 8372.0F, 8360.0F, SoundSynth.Mode_a.SINE, 0.25F, 0.001F, 0.12F);
                SoundSynth.tone(afloat, 0.06F, 0.6F, 5274.0F, 5270.0F, SoundSynth.Mode_a.SINE, 0.35F, 0.002F, 0.22F);
                break;
            case GLASS:
                afloat = SoundSynth.buffer(0.45F);
                float[] afloat3 = new float[]{2637.0F, 3951.0F, 5274.0F, 6592.0F};

                for (int i1 = 0; i1 < afloat3.length; i1++) {
                    SoundSynth.tone(
                        afloat,
                        0.0F,
                        0.45F,
                        afloat3[i1] * 1.004F,
                        afloat3[i1],
                        SoundSynth.Mode_a.SINE,
                        1.0F / (float)(1 + i1),
                        8.0E-4F,
                        0.16F / (1.0F + (float)i1 * 0.4F)
                    );
                }

                SoundSynth.noise(afloat, 0.0F, 0.01F, 0.3F, 0.0F, 0.003F, 0.0F, 0.7F, 61L);
                break;
            case METAL:
                afloat = SoundSynth.buffer(0.9F);
                float[] afloat2 = new float[]{523.0F, 1307.0F, 1989.0F, 2903.0F, 3721.0F};

                for (int l = 0; l < afloat2.length; l++) {
                    SoundSynth.tone(
                        afloat,
                        0.0F,
                        0.9F,
                        afloat2[l],
                        afloat2[l],
                        SoundSynth.Mode_a.SINE,
                        1.0F / (1.0F + (float)l * 0.7F),
                        0.001F,
                        0.5F / (1.0F + (float)l * 0.5F)
                    );
                }

                SoundSynth.noise(afloat, 0.0F, 0.015F, 0.4F, 0.0F, 0.005F, 0.0F, 0.5F, 71L);
                break;
            case COIN:
                afloat = SoundSynth.buffer(0.42F);
                SoundSynth.tone(afloat, 0.0F, 0.07F, 988.0F, 988.0F, SoundSynth.Mode_a.SQUARE, 0.5F, 0.001F, 0.2F);
                SoundSynth.tone(afloat, 0.07F, 0.35F, 1319.0F, 1319.0F, SoundSynth.Mode_a.SQUARE, 0.5F, 0.001F, 0.12F);
                SoundSynth.soften(afloat, 0.55F);
                break;
            case PUNCH:
                afloat = SoundSynth.buffer(0.3F);
                SoundSynth.tone(afloat, 0.0F, 0.26F, 130.0F, 44.0F, SoundSynth.Mode_a.SINE, 1.0F, 0.001F, 0.09F);
                SoundSynth.noise(afloat, 0.0F, 0.06F, 0.55F, 0.0F, 0.018F, 0.75F, 0.0F, 81L);
                break;
            case THUD:
                afloat = SoundSynth.buffer(0.3F);
                SoundSynth.tone(afloat, 0.0F, 0.3F, 90.0F, 60.0F, SoundSynth.Mode_a.SINE, 1.0F, 0.002F, 0.12F);
                SoundSynth.noise(afloat, 0.0F, 0.05F, 0.3F, 0.0F, 0.02F, 0.9F, 0.0F, 91L);
                break;
            case DRUM:
                afloat = SoundSynth.buffer(0.25F);
                SoundSynth.noise(afloat, 0.0F, 0.2F, 0.7F, 0.0F, 0.05F, 0.35F, 0.25F, 101L);
                SoundSynth.tone(afloat, 0.0F, 0.2F, 200.0F, 140.0F, SoundSynth.Mode_a.SINE, 0.8F, 0.001F, 0.08F);
                break;
            case LASER:
                afloat = SoundSynth.buffer(0.2F);
                SoundSynth.tone(afloat, 0.0F, 0.18F, 1900.0F, 240.0F, SoundSynth.Mode_a.SAW, 0.8F, 0.001F, 0.07F);
                SoundSynth.soften(afloat, 0.4F);
                break;
            case ZAP:
                afloat = SoundSynth.buffer(0.18F);
                SoundSynth.tone(afloat, 0.0F, 0.16F, 2400.0F, 520.0F, SoundSynth.Mode_a.SAW, 0.6F, 5.0E-4F, 0.05F);
                SoundSynth.noise(afloat, 0.0F, 0.14F, 0.45F, 0.0F, 0.05F, 0.2F, 0.3F, 111L);
                SoundSynth.soften(afloat, 0.3F);
                break;
            case BOING:
                afloat = SoundSynth.buffer(0.45F);
                int k = afloat.length;
                double d0 = 0.0;

                for (int i2 = 0; i2 < k; i2++) {
                    float f7 = (float)i2 / 44100.0F;
                    double d1 = 380.0
                        * Math.pow(0.45, (double)f7 / 0.45)
                        * (1.0 + 0.08 * Math.sin((double)(f7 * 2.0F) * Math.PI * 17.0) * Math.exp((double)(-f7) / 0.2));
                    d0 += d1 / 44100.0;
                    afloat[i2] = (float)(Math.sin(d0 * Math.PI * 2.0) * Math.exp((double)(-f7) / 0.22));
                }
                break;
            case WHOOSH:
                afloat = SoundSynth.buffer(0.4F);
                Random random = new Random(121L);
                float f3 = 0.0F;
                float f4 = 0.0F;

                for (int j = 0; j < afloat.length; j++) {
                    float f = (float)j / (float)afloat.length;
                    float f1 = 0.93F - 0.35F * f;
                    f3 += (random.nextFloat() * 2.0F - 1.0F - f3) * (1.0F - f1);
                    f4 += (f3 - f4) * 0.08F;
                    float f2 = (float)Math.sin(Math.PI * (double)f);
                    afloat[j] = (f3 - f4) * f2 * f2;
                }
                break;
            case HEARTBEAT:
                afloat = SoundSynth.buffer(0.5F);
                SoundSynth.tone(afloat, 0.0F, 0.18F, 70.0F, 50.0F, SoundSynth.Mode_a.SINE, 1.0F, 0.004F, 0.06F);
                SoundSynth.tone(afloat, 0.19F, 0.18F, 64.0F, 46.0F, SoundSynth.Mode_a.SINE, 0.75F, 0.004F, 0.05F);
                break;
            case FANFARE:
                afloat = SoundSynth.buffer(0.7F);
                float[] afloat1 = new float[]{523.25F, 659.25F, 783.99F, 1046.5F};

                for (int i = 0; i < afloat1.length; i++) {
                    boolean flag = i == afloat1.length - 1;
                    SoundSynth.tone(
                        afloat, (float)i * 0.08F, flag ? 0.45F : 0.1F, afloat1[i], afloat1[i], SoundSynth.Mode_a.SQUARE, 0.4F, 0.002F, flag ? 0.22F : 0.05F
                    );
                    SoundSynth.tone(
                        afloat,
                        (float)i * 0.08F,
                        flag ? 0.45F : 0.1F,
                        afloat1[i] * 2.0F,
                        afloat1[i] * 2.0F,
                        SoundSynth.Mode_a.SINE,
                        0.3F,
                        0.002F,
                        flag ? 0.18F : 0.04F
                    );
                }

                SoundSynth.soften(afloat, 0.5F);
                break;
            case POWER_UP:
                afloat = SoundSynth.buffer(0.35F);
                SoundSynth.tone(afloat, 0.0F, 0.32F, 300.0F, 1500.0F, SoundSynth.Mode_a.TRIANGLE, 0.8F, 0.01F, 0.2F);
                SoundSynth.tone(afloat, 0.05F, 0.28F, 600.0F, 3000.0F, SoundSynth.Mode_a.SINE, 0.3F, 0.01F, 0.12F);
                break;
            case POWER_DOWN:
                afloat = SoundSynth.buffer(0.35F);
                SoundSynth.tone(afloat, 0.0F, 0.32F, 1500.0F, 260.0F, SoundSynth.Mode_a.TRIANGLE, 0.8F, 0.004F, 0.18F);
                break;
            case ORB:
                afloat = SoundSynth.buffer(0.35F);
                SoundSynth.tone(afloat, 0.0F, 0.3F, 1760.0F, 1760.0F, SoundSynth.Mode_a.SINE, 1.0F, 0.002F, 0.12F);
                SoundSynth.tone(afloat, 0.04F, 0.3F, 2217.5F, 2217.5F, SoundSynth.Mode_a.SINE, 0.7F, 0.002F, 0.1F);
                break;
            case CREAM_PRESS:
                afloat = SoundSynth.buffer(0.06F);
                SoundSynth.tone(afloat, 0.0F, 0.056F, 250.0F, 165.0F, SoundSynth.Mode_a.SINE, 1.0F, 0.0018F, 0.013F);
                SoundSynth.tone(afloat, 0.0F, 0.03F, 1050.0F, 780.0F, SoundSynth.Mode_a.SINE, 0.42F, 0.0015F, 0.0042F);
                SoundSynth.noise(afloat, 0.0F, 0.01F, 0.1F, 0.001F, 0.0025F, 0.9F, 0.0F, 131L);
                SoundSynth.soften(afloat, 0.62F);
                break;
            case CREAM_LAND:
                afloat = SoundSynth.buffer(0.066F);
                SoundSynth.tone(afloat, 0.0F, 0.06F, 300.0F, 190.0F, SoundSynth.Mode_a.SINE, 0.9F, 0.002F, 0.014F);
                SoundSynth.tone(afloat, 0.0F, 0.04F, 820.0F, 620.0F, SoundSynth.Mode_a.SINE, 0.5F, 0.002F, 0.007F);
                SoundSynth.soften(afloat, 0.66F);
                break;
            case CREAM_RETURN:
                afloat = SoundSynth.buffer(0.11F);
                SoundSynth.tone(afloat, 0.0F, 0.06F, 587.33F, 523.25F, SoundSynth.Mode_a.SINE, 0.72F, 0.004F, 0.018F);
                SoundSynth.tone(afloat, 0.03F, 0.07F, 440.0F, 392.0F, SoundSynth.Mode_a.SINE, 0.82F, 0.004F, 0.022F);
                SoundSynth.tone(afloat, 0.03F, 0.05F, 220.0F, 180.0F, SoundSynth.Mode_a.SINE, 0.4F, 0.003F, 0.012F);
                SoundSynth.soften(afloat, 0.64F);
                break;
            case CREAM_OPEN:
                afloat = SoundSynth.buffer(0.118F);
                SoundSynth.tone(afloat, 0.0F, 0.06F, 392.0F, 440.0F, SoundSynth.Mode_a.SINE, 0.7F, 0.004F, 0.018F);
                SoundSynth.tone(afloat, 0.034F, 0.08F, 587.33F, 659.25F, SoundSynth.Mode_a.SINE, 0.86F, 0.004F, 0.024F);
                SoundSynth.tone(afloat, 0.0F, 0.04F, 196.0F, 180.0F, SoundSynth.Mode_a.SINE, 0.35F, 0.003F, 0.01F);
                SoundSynth.soften(afloat, 0.62F);
                break;
            case CREAM_BUBBLE:
                afloat = SoundSynth.buffer(0.07F);
                SoundSynth.tone(afloat, 0.0F, 0.05F, 260.0F, 200.0F, SoundSynth.Mode_a.SINE, 0.6F, 0.002F, 0.011F);
                SoundSynth.tone(afloat, 0.012F, 0.056F, 620.0F, 880.0F, SoundSynth.Mode_a.SINE, 0.85F, 0.003F, 0.013F);
                SoundSynth.soften(afloat, 0.62F);
                break;
            case CREAM_TICK:
                afloat = SoundSynth.buffer(0.03F);
                SoundSynth.tone(afloat, 0.0F, 0.028F, 420.0F, 330.0F, SoundSynth.Mode_a.SINE, 0.55F, 0.0015F, 0.006F);
                SoundSynth.tone(afloat, 0.0F, 0.02F, 1240.0F, 1040.0F, SoundSynth.Mode_a.SINE, 0.5F, 0.0015F, 0.0035F);
                SoundSynth.soften(afloat, 0.68F);
                break;
            case CREAM_ON:
                afloat = SoundSynth.buffer(0.09F);
                SoundSynth.tone(afloat, 0.0F, 0.05F, 250.0F, 170.0F, SoundSynth.Mode_a.SINE, 0.95F, 0.0018F, 0.012F);
                SoundSynth.tone(afloat, 0.0F, 0.026F, 1000.0F, 760.0F, SoundSynth.Mode_a.SINE, 0.35F, 0.0015F, 0.004F);
                SoundSynth.tone(afloat, 0.02F, 0.064F, 660.0F, 990.0F, SoundSynth.Mode_a.SINE, 0.75F, 0.003F, 0.016F);
                SoundSynth.noise(afloat, 0.0F, 0.01F, 0.08F, 0.001F, 0.0025F, 0.9F, 0.0F, 211L);
                SoundSynth.soften(afloat, 0.62F);
                break;
            case CREAM_OFF:
                afloat = SoundSynth.buffer(0.086F);
                SoundSynth.tone(afloat, 0.0F, 0.05F, 250.0F, 170.0F, SoundSynth.Mode_a.SINE, 0.95F, 0.0018F, 0.012F);
                SoundSynth.tone(afloat, 0.0F, 0.026F, 1000.0F, 760.0F, SoundSynth.Mode_a.SINE, 0.35F, 0.0015F, 0.004F);
                SoundSynth.tone(afloat, 0.02F, 0.06F, 760.0F, 470.0F, SoundSynth.Mode_a.SINE, 0.62F, 0.003F, 0.014F);
                SoundSynth.noise(afloat, 0.0F, 0.01F, 0.08F, 0.001F, 0.0025F, 0.9F, 0.0F, 307L);
                SoundSynth.soften(afloat, 0.64F);
                break;
            case CREAM_KEY:
                afloat = SoundSynth.buffer(0.044F);
                SoundSynth.tone(afloat, 0.0F, 0.04F, 330.0F, 230.0F, SoundSynth.Mode_a.SINE, 0.8F, 0.0015F, 0.009F);
                SoundSynth.tone(afloat, 0.0F, 0.024F, 1320.0F, 1080.0F, SoundSynth.Mode_a.SINE, 0.45F, 0.0015F, 0.0035F);
                SoundSynth.noise(afloat, 0.0F, 0.008F, 0.07F, 0.001F, 0.002F, 0.88F, 0.0F, 401L);
                SoundSynth.soften(afloat, 0.62F);
                break;
            case CREAM_ERASE:
                afloat = SoundSynth.buffer(0.048F);
                SoundSynth.tone(afloat, 0.0F, 0.044F, 280.0F, 190.0F, SoundSynth.Mode_a.SINE, 0.8F, 0.0015F, 0.01F);
                SoundSynth.tone(afloat, 0.0F, 0.026F, 1080.0F, 820.0F, SoundSynth.Mode_a.SINE, 0.42F, 0.0015F, 0.004F);
                SoundSynth.noise(afloat, 0.0F, 0.008F, 0.06F, 0.001F, 0.002F, 0.9F, 0.0F, 503L);
                SoundSynth.soften(afloat, 0.64F);
                break;
            case CREAM_NOTIFY:
                afloat = SoundSynth.buffer(0.12F);
                SoundSynth.tone(afloat, 0.0F, 0.06F, 659.25F, 659.25F, SoundSynth.Mode_a.SINE, 0.7F, 0.003F, 0.016F);
                SoundSynth.tone(afloat, 0.034F, 0.08F, 987.77F, 987.77F, SoundSynth.Mode_a.SINE, 0.86F, 0.003F, 0.022F);
                SoundSynth.tone(afloat, 0.0F, 0.04F, 220.0F, 200.0F, SoundSynth.Mode_a.SINE, 0.3F, 0.003F, 0.01F);
                SoundSynth.soften(afloat, 0.6F);
                break;
            default:
                afloat = SoundSynth.buffer(0.05F);
        }

        return SoundSynth.finish(afloat, 0.9F);
    }
}

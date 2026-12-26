package zelesta.topka.other.utils.other;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.AudioFormat.Encoding;
import javax.sound.sampled.FloatControl.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundCategory;

@Environment(EnvType.CLIENT)
public class HitSoundPlayer {
    private static final CopyOnWriteArrayList<Clip> COPY_ON_WRITE_ARRAY_LIST = new CopyOnWriteArrayList<>();

    public static void playHitSound(String var0, float var1, float var2) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.player != null && minecraftclient.world != null) {
            minecraftclient.world
                .playSound(
                    minecraftclient.player,
                    minecraftclient.player.getBlockPos(),
                    SoundEvent.of(Identifier.of("client", "hits/" + var0)),
                    SoundCategory.MASTER,
                    var1,
                    var2
                );
        }
    }

    public static void playSound_wav(String var0, float var1, float var2) {
        CompletableFuture.runAsync(() -> {
            try {
                priv_urd();
                String s = "/assets/client/sound/" + var0 + ".wav";
                InputStream inputstream = HitSoundPlayer.class.getResourceAsStream(s);
                if (inputstream == null) {
                    return;
                }

                try (AudioInputStream audioinputstream = AudioSystem.getAudioInputStream(new BufferedInputStream(inputstream))) {
                    Clip clip = AudioSystem.getClip();
                    if (Math.abs(var2 - 1.0F) < 0.001F) {
                        clip.open(audioinputstream);
                    } else {
                        priv_ird(clip, audioinputstream, var2);
                    }

                    if (clip.isControlSupported(Type.MASTER_GAIN)) {
                        FloatControl floatcontrol = (FloatControl)clip.getControl(Type.MASTER_GAIN);
                        float f = Math.max(0.0F, Math.min(1.0F, var1));
                        float f1 = (float)(Math.log10(f <= 0.0F ? 1.0E-4 : (double)f) * 20.0);
                        floatcontrol.setValue(f1);
                    }

                    clip.addLineListener(var1xx -> {
                        if (var1xx.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
                            clip.close();
                            COPY_ON_WRITE_ARRAY_LIST.remove(clip);
                        }
                    });
                    COPY_ON_WRITE_ARRAY_LIST.add(clip);
                    clip.start();
                }
            } catch (Exception var12) {
                var12.printStackTrace();
            }
        });
    }

    public static void playSound_wav(String var0, float var1) {
        playSound_wav(var0, var1, 1.0F);
    }

    public static String hitFile(String var0) {
        return switch (var0) {
            case "Bonk" -> "bonk";
            case "Bonk 2" -> "bonk2";
            case "Oplata" -> "oplata";
            case "Screenshot" -> "screenshot";
            case "Screenshot 2" -> "screenshot2";
            case "Signal" -> "signal";
            case "Uwu" -> "uwu";
            default -> "aura";
        };
    }

    public static long durationMs(String var0) {
        try {
            long var6;
            try (InputStream inputstream = HitSoundPlayer.class.getResourceAsStream("/assets/client/sound/" + var0 + ".wav")) {
                if (inputstream == null) {
                    return 0L;
                }

                try (AudioInputStream audioinputstream = AudioSystem.getAudioInputStream(new BufferedInputStream(inputstream))) {
                    AudioFormat audioformat = audioinputstream.getFormat();
                    long i = audioinputstream.getFrameLength();
                    var6 = i > 0L && !(audioformat.getFrameRate() <= 0.0F) ? (long)((double)i * 1000.0 / (double)audioformat.getFrameRate()) : 0L;
                }
            }

            return var6;
        } catch (Exception var12) {
            return 0L;
        }
    }

    private static void priv_ird(Clip var0, AudioInputStream var1, float var2) throws Exception {
        float f = Math.max(0.5F, Math.min(2.0F, var2));
        AudioInputStream audioinputstream = var1;
        AudioFormat audioformat = var1.getFormat();
        if (audioformat.getEncoding() != Encoding.PCM_SIGNED) {
            audioinputstream = AudioSystem.getAudioInputStream(Encoding.PCM_SIGNED, var1);
            audioformat = audioinputstream.getFormat();
        }

        byte[] abyte = audioinputstream.readAllBytes();
        if (audioinputstream != var1) {
            audioinputstream.close();
        }

        int i = audioformat.getFrameSize();
        if (i <= 0) {
            var0.open(audioformat, abyte, 0, abyte.length);
        } else {
            int j = abyte.length / i;
            int k = (int)((float)j / f);
            if (k <= 0) {
                var0.open(audioformat, abyte, 0, abyte.length);
            } else {
                byte[] abyte1 = new byte[k * i];

                for (int l = 0; l < k; l++) {
                    int i1 = Math.min(j - 1, (int)((float)l * f));
                    System.arraycopy(abyte, i1 * i, abyte1, l * i, i);
                }

                var0.open(audioformat, abyte1, 0, abyte1.length);
            }
        }
    }

    private static void priv_urd() {
        COPY_ON_WRITE_ARRAY_LIST.removeIf(var0 -> !var0.isOpen());
    }
}

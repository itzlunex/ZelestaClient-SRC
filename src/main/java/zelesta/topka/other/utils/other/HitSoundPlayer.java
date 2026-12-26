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

    public static void playHitSound(String text, float var1, float pitch) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.world != null) {
            client.world
                .playSound(
                    client.player,
                    client.player.getBlockPos(),
                    SoundEvent.of(Identifier.of("client", "hits/" + text)),
                    SoundCategory.MASTER,
                    var1,
                    pitch
                );
        }
    }

    public static void playSound_wav(String file, float soundVolume, float pitch) {
        CompletableFuture.runAsync(() -> {
            try {
                removeClosedClips();
                String s = "/assets/client/sound/" + file + ".wav";
                InputStream resourceAsStream = HitSoundPlayer.class.getResourceAsStream(s);
                if (resourceAsStream == null) {
                    return;
                }

                try (AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new BufferedInputStream(resourceAsStream))) {
                    Clip clip = AudioSystem.getClip();
                    if (Math.abs(pitch - 1.0F) < 0.001F) {
                        clip.open(audioInputStream);
                    } else {
                        openClip(clip, audioInputStream, pitch);
                    }

                    if (clip.isControlSupported(Type.MASTER_GAIN)) {
                        FloatControl control = (FloatControl)clip.getControl(Type.MASTER_GAIN);
                        float soundVolume2 = Math.max(0.0F, Math.min(1.0F, soundVolume));
                        float f1 = (float)(Math.log10(soundVolume2 <= 0.0F ? 1.0E-4 : (double)soundVolume2) * 20.0);
                        control.setValue(f1);
                    }

                    clip.addLineListener(lineEvent -> {
                        if (lineEvent.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
                            clip.close();
                            COPY_ON_WRITE_ARRAY_LIST.remove(clip);
                        }
                    });
                    COPY_ON_WRITE_ARRAY_LIST.add(clip);
                    clip.start();
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });
    }

    public static void playSound_wav(String file, float volume) {
        playSound_wav(file, volume, 1.0F);
    }

    public static String hitFile(String sound) {
        return switch (sound) {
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

    public static long durationMs(String text) {
        try {
            long var6;
            try (InputStream resourceAsStream = HitSoundPlayer.class.getResourceAsStream("/assets/client/sound/" + text + ".wav")) {
                if (resourceAsStream == null) {
                    return 0L;
                }

                try (AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new BufferedInputStream(resourceAsStream))) {
                    AudioFormat format = audioInputStream.getFormat();
                    long frameLength = audioInputStream.getFrameLength();
                    var6 = frameLength > 0L && !(format.getFrameRate() <= 0.0F) ? (long)((double)frameLength * 1000.0 / (double)format.getFrameRate()) : 0L;
                }
            }

            return var6;
        } catch (Exception exception) {
            return 0L;
        }
    }

    private static void openClip(Clip clip, AudioInputStream audioInputStream, float pitch) throws Exception {
        float pitch2 = Math.max(0.5F, Math.min(2.0F, pitch));
        AudioInputStream audioInputStream2 = audioInputStream;
        AudioFormat format = audioInputStream.getFormat();
        if (format.getEncoding() != Encoding.PCM_SIGNED) {
            audioInputStream2 = AudioSystem.getAudioInputStream(Encoding.PCM_SIGNED, audioInputStream);
            format = audioInputStream2.getFormat();
        }

        byte[] allBytes = audioInputStream2.readAllBytes();
        if (audioInputStream2 != audioInputStream) {
            audioInputStream2.close();
        }

        int frameSize = format.getFrameSize();
        if (frameSize <= 0) {
            clip.open(format, allBytes, 0, allBytes.length);
        } else {
            int j = allBytes.length / frameSize;
            int k = (int)((float)j / pitch2);
            if (k <= 0) {
                clip.open(format, allBytes, 0, allBytes.length);
            } else {
                byte[] abyte1 = new byte[k * frameSize];

                for (int l = 0; l < k; l++) {
                    int i1 = Math.min(j - 1, (int)((float)l * pitch2));
                    System.arraycopy(allBytes, i1 * frameSize, abyte1, l * frameSize, frameSize);
                }

                clip.open(format, abyte1, 0, abyte1.length);
            }
        }
    }

    private static void removeClosedClips() {
        COPY_ON_WRITE_ARRAY_LIST.removeIf(clip -> !clip.isOpen());
    }
}

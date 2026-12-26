package zelesta.topka.other.screen.clickgui;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.concurrent.CompletableFuture;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.FloatControl.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class GuiMusic {
    private static final int INT_VALUE = 500;
    private static final int INT_VALUE_2 = 60;
    private static volatile Clip clip = null;
    private static volatile float volume = 0.0F;
    private static volatile int intValue = 0;

    private GuiMusic() {
    }

    public static void start(float volume2) {
        synchronized (GuiMusic.class) {
            if (clip != null && clip.isRunning()) {
                return;
            }

            intValue++;
        }

        int i = intValue;
        volume = volume2;
        CompletableFuture.runAsync(() -> {
            Clip clip2 = null;
            AudioInputStream audioInputStream = null;

            try {
                try {
                    InputStream resourceAsStream = GuiMusic.class.getResourceAsStream("/assets/client/sound/gui/gui_bg.wav");
                    if (resourceAsStream == null) {
                        return;
                    }

                    audioInputStream = AudioSystem.getAudioInputStream(new BufferedInputStream(resourceAsStream));
                    clip2 = AudioSystem.getClip();
                    clip2.open(audioInputStream);
                    synchronized (GuiMusic.class) {
                        if (i != intValue) {
                            clip2.close();
                            return;
                        }

                        clip = clip2;
                    }

                    setVolume(clip2, 0.0F);
                    clip2.loop(-1);
                    clip2.start();
                    fadeIn(clip2, volume2);
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            } finally {
                try {
                    if (audioInputStream != null) {
                        audioInputStream.close();
                    }
                } catch (Exception exception) {
                }
            }
        });
    }

    public static void stop() {
        synchronized (GuiMusic.class) {
            intValue++;
            Clip clip2 = clip;
            if (clip2 != null) {
                clip2.stop();
                clip2.close();
                clip = null;
            }
        }
    }

    public static void setVolume(float volume2) {
        volume = volume2;
        Clip clip2 = clip;
        if (clip2 != null && clip2.isOpen()) {
            setVolume(clip2, volume2);
        }
    }

    private static void fadeIn(Clip clip, float volume) throws InterruptedException {
        long i = 8L;

        for (int j = 1; j <= 60 && clip.isOpen(); j++) {
            float f = (float)j / 60.0F;
            float f1 = 1.0F - (1.0F - f) * (1.0F - f);
            setVolume(clip, f1 * volume);
            Thread.sleep(i);
        }

        if (clip.isOpen()) {
            setVolume(clip, volume);
        }
    }

    private static void setVolume(Clip clip, float volume) {
        if (clip.isControlSupported(Type.MASTER_GAIN)) {
            FloatControl control = (FloatControl)clip.getControl(Type.MASTER_GAIN);
            float f = (float)(Math.log10(volume <= 1.0E-4F ? 1.0E-4F : (double)volume) * 20.0);
            control.setValue(Math.max(control.getMinimum(), Math.min(control.getMaximum(), f)));
        }
    }
}

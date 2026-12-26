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
    private static volatile float floatValue = 0.0F;
    private static volatile int intValue = 0;

    private GuiMusic() {
    }

    public static void start(float var0) {
        synchronized (GuiMusic.class) {
            if (clip != null && clip.isRunning()) {
                return;
            }

            intValue++;
        }

        int i = intValue;
        floatValue = var0;
        CompletableFuture.runAsync(() -> {
            Clip clipx = null;
            AudioInputStream audioinputstream = null;

            try {
                try {
                    InputStream inputstream = GuiMusic.class.getResourceAsStream("/assets/client/sound/gui/gui_bg.wav");
                    if (inputstream == null) {
                        return;
                    }

                    audioinputstream = AudioSystem.getAudioInputStream(new BufferedInputStream(inputstream));
                    clipx = AudioSystem.getClip();
                    clipx.open(audioinputstream);
                    synchronized (GuiMusic.class) {
                        if (i != intValue) {
                            clipx.close();
                            return;
                        }

                        clip = clipx;
                    }

                    priv_frc(clipx, 0.0F);
                    clipx.loop(-1);
                    clipx.start();
                    priv_grc(clipx, var0);
                } catch (Exception var19) {
                    var19.printStackTrace();
                }
            } finally {
                try {
                    if (audioinputstream != null) {
                        audioinputstream.close();
                    }
                } catch (Exception var17) {
                }
            }
        });
    }

    public static void stop() {
        synchronized (GuiMusic.class) {
            intValue++;
            Clip clipx = clip;
            if (clipx != null) {
                clipx.stop();
                clipx.close();
                clip = null;
            }
        }
    }

    public static void setVolume(float var0) {
        floatValue = var0;
        Clip clipx = clip;
        if (clipx != null && clipx.isOpen()) {
            priv_frc(clipx, var0);
        }
    }

    private static void priv_grc(Clip var0, float var1) throws InterruptedException {
        long i = 8L;

        for (int j = 1; j <= 60 && var0.isOpen(); j++) {
            float f = (float)j / 60.0F;
            float f1 = 1.0F - (1.0F - f) * (1.0F - f);
            priv_frc(var0, f1 * var1);
            Thread.sleep(i);
        }

        if (var0.isOpen()) {
            priv_frc(var0, var1);
        }
    }

    private static void priv_frc(Clip var0, float var1) {
        if (var0.isControlSupported(Type.MASTER_GAIN)) {
            FloatControl floatcontrol = (FloatControl)var0.getControl(Type.MASTER_GAIN);
            float f = (float)(Math.log10(var1 <= 1.0E-4F ? 1.0E-4F : (double)var1) * 20.0);
            floatcontrol.setValue(Math.max(floatcontrol.getMinimum(), Math.min(floatcontrol.getMaximum(), f)));
        }
    }
}

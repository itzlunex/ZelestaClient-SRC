package zelesta.hud.gui;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.module.HudModules;
import zelesta.hud.module.impl.SoundsModule;
import zelesta.topka.features.module.impl.utils.Panic;

@Environment(EnvType.CLIENT)
public final class UiSounds {
    private static final Random RANDOM = new Random();
    private static long longValue;
    private static long longValue2;
    private static long longValue3;
    private static long longValue4;

    private UiSounds() {
    }

    public static void play(UiSounds.Mode_b var0) {
        play(var0, 1.0F);
    }

    public static void play(UiSounds.Mode_b var0, float var1) {
        float f = priv_kj(var0.category);
        if (!(f <= 0.001F)) {
            long i = System.currentTimeMillis();
            if (var0 == UiSounds.Mode_b.HOVER) {
                if (i - longValue < 70L) {
                    return;
                }

                longValue = i;
            } else if (var0 == UiSounds.Mode_b.SLIDER || var0 == UiSounds.Mode_b.CREAM_SLIDER) {
                if (i - longValue2 < 18L) {
                    return;
                }

                longValue2 = i;
            } else if (var0 == UiSounds.Mode_b.SCROLL || var0 == UiSounds.Mode_b.CREAM_SCROLL) {
                if (i - longValue3 < 55L) {
                    return;
                }

                longValue3 = i;
            } else if (var0.category == UiSounds.Category.CHARACTER) {
                if (i - longValue4 < 12L) {
                    return;
                }

                longValue4 = i;
            }

            float f1 = Math.min(1.0F, var0.gain * f);
            float f2 = var0.basePitch * var1 * var0.pitchVariance(RANDOM);
            SoundPlayer.play(var0.id, f1, f2);
        }
    }

    public static boolean muted(UiSounds.Category var0) {
        return priv_kj(var0) <= 0.001F;
    }

    private static float priv_kj(UiSounds.Category var0) {
        if (Panic.isPanicActive()) {
            return 0.0F;
        } else {
            SoundsModule soundsmodule = HudModules.sounds();
            return soundsmodule == null ? 0.6F : soundsmodule.volume(var0);
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Category {
        MENU,
        HOVER,
        TOGGLES,
        NOTIFICATIONS,
        CHARACTER;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_b {
        OPEN(UiSounds.Category.MENU, HitSounds.UI_OPEN, 0.72F, 1.0F, 0.02F),
        CLOSE(UiSounds.Category.MENU, HitSounds.UI_CLOSE, 0.7F, 1.0F, 0.02F),
        HUD_OPEN(UiSounds.Category.MENU, HitSounds.UI_OPEN, 0.72F, 1.05F, 0.02F),
        HUD_CLOSE(UiSounds.Category.MENU, HitSounds.UI_CLOSE, 0.7F, 0.96F, 0.02F),
        TAB(UiSounds.Category.MENU, HitSounds.UI_TAB, 0.66F, 1.0F, 0.03F),
        HOVER(UiSounds.Category.HOVER, HitSounds.UI_HOVER, 0.5F, 1.0F, 0.04F),
        CLICK(UiSounds.Category.MENU, HitSounds.UI_CLICK, 0.7F, 1.0F, 0.025F),
        PRESS(UiSounds.Category.MENU, HitSounds.UI_CLICK, 0.64F, 0.95F, 0.025F),
        TOGGLE_ON(UiSounds.Category.TOGGLES, HitSounds.UI_TOGGLE_ON, 0.72F, 1.0F, 0.02F),
        TOGGLE_OFF(UiSounds.Category.TOGGLES, HitSounds.UI_TOGGLE_OFF, 0.72F, 1.0F, 0.02F),
        SLIDER(UiSounds.Category.TOGGLES, HitSounds.UI_SLIDER, 0.52F, 1.0F, 0.015F),
        SEARCH(UiSounds.Category.MENU, HitSounds.UI_SELECT, 0.62F, 1.0F, 0.02F),
        CHARACTER(UiSounds.Category.CHARACTER, HitSounds.UI_TYPE, 0.5F, 1.0F, 0.04F),
        CHARACTER_SPACE(UiSounds.Category.CHARACTER, HitSounds.UI_TYPE, 0.54F, 0.9F, 0.03F),
        CHARACTER_ERASE(UiSounds.Category.CHARACTER, HitSounds.UI_TYPE, 0.48F, 0.86F, 0.03F),
        NOTIFY(UiSounds.Category.NOTIFICATIONS, HitSounds.UI_NOTIFY, 0.7F, 1.0F, 0.0F),
        SCROLL(UiSounds.Category.HOVER, HitSounds.UI_SCROLL, 0.48F, 0.96F, 0.03F),
        EXPAND(UiSounds.Category.MENU, HitSounds.UI_OPEN, 0.56F, 1.12F, 0.02F),
        COLLAPSE(UiSounds.Category.MENU, HitSounds.UI_CLOSE, 0.56F, 0.94F, 0.02F),
        CONFIRM(UiSounds.Category.MENU, HitSounds.UI_SELECT, 0.66F, 1.04F, 0.02F),
        CANCEL(UiSounds.Category.MENU, HitSounds.UI_TOGGLE_OFF, 0.56F, 0.94F, 0.02F),
        CREAM_OPEN(UiSounds.Category.MENU, UiSound.CREAM_OPEN, 0.62F, 1.0F, 0.01F),
        CREAM_CLOSE(UiSounds.Category.MENU, UiSound.CREAM_RETURN, 0.58F, 1.0F, 0.01F),
        CREAM_TAB(UiSounds.Category.MENU, UiSound.CREAM_LAND, 0.62F, 1.0F, 0.02F),
        CREAM_CLICK(UiSounds.Category.MENU, UiSound.CREAM_PRESS, 0.66F, 1.0F, 0.025F),
        CREAM_PRESS(UiSounds.Category.MENU, UiSound.CREAM_PRESS, 0.56F, 0.92F, 0.02F),
        CREAM_ON(UiSounds.Category.TOGGLES, UiSound.CREAM_ON, 0.66F, 1.0F, 0.02F),
        CREAM_OFF(UiSounds.Category.TOGGLES, UiSound.CREAM_OFF, 0.62F, 1.0F, 0.02F),
        CREAM_SLIDER(UiSounds.Category.TOGGLES, UiSound.CREAM_TICK, 0.36F, 1.0F, 0.01F),
        CREAM_EXPAND(UiSounds.Category.MENU, UiSound.CREAM_BUBBLE, 0.52F, 1.0F, 0.02F),
        CREAM_COLLAPSE(UiSounds.Category.MENU, UiSound.CREAM_LAND, 0.5F, 0.9F, 0.02F),
        CREAM_CONFIRM(UiSounds.Category.MENU, UiSound.CREAM_NOTIFY, 0.52F, 1.0F, 0.0F),
        CREAM_CANCEL(UiSounds.Category.MENU, UiSound.CREAM_ERASE, 0.56F, 0.9F, 0.02F),
        CREAM_KEY(UiSounds.Category.CHARACTER, UiSound.CREAM_KEY, 0.44F, 1.0F, 0.05F),
        CREAM_ERASE(UiSounds.Category.CHARACTER, UiSound.CREAM_ERASE, 0.42F, 1.0F, 0.04F),
        CREAM_SCROLL(UiSounds.Category.HOVER, UiSound.CREAM_TICK, 0.22F, 0.94F, 0.03F);

        public final UiSounds.Category category;
        public final String id;
        public final float gain;
        public final float basePitch;
        private final float floatValue;

        private Mode_b(UiSounds.Category var3, UiSound var4, float var5, float var6, float var7) {
            this(var3, var4.id(), var5, var6, var7);
        }

        private Mode_b(UiSounds.Category var3, HitSounds var4, float var5, float var6, float var7) {
            this(var3, var4.id(), var5, var6, var7);
        }

        private Mode_b(UiSounds.Category var3, String var4, float var5, float var6, float var7) {
            this.category = var3;
            this.id = var4;
            this.gain = var5;
            this.basePitch = var6;
            this.floatValue = var7;
        }

        public float pitchVariance(Random var1) {
            return 1.0F + (var1.nextFloat() * 2.0F - 1.0F) * Math.max(this.floatValue, 0.03F);
        }
    }
}

package zelesta.topka.other.screen.clickgui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.gui.SoundPlayer;
import zelesta.hud.gui.UiSound;
import zelesta.hud.gui.UiSounds;

@Environment(EnvType.CLIENT)
public class UiSoundPlayer {
    private static final UiSound[] UI_SOUNDS = new UiSound[]{
        UiSound.CREAM_PRESS,
        UiSound.CREAM_LAND,
        UiSound.CREAM_RETURN,
        UiSound.CREAM_BUBBLE,
        UiSound.CREAM_TICK,
        UiSound.CREAM_ON,
        UiSound.CREAM_OFF,
        UiSound.CREAM_KEY,
        UiSound.CREAM_ERASE,
        UiSound.CREAM_NOTIFY
    };
    private static long longValue = 0L;
    private static UiSounds.Mode_b modeB;

    public static void type() {
        UiSounds.play(UiSounds.Mode_b.CREAM_KEY);
    }

    public static void expand(boolean var0) {
        priv_nrc(var0 ? UiSounds.Mode_b.CREAM_EXPAND : UiSounds.Mode_b.CREAM_COLLAPSE);
    }

    public static void close() {
        UiSounds.play(UiSounds.Mode_b.CREAM_CLOSE);
    }

    public static void open() {
        SoundPlayer.prerender(UI_SOUNDS);
        UiSounds.play(UiSounds.Mode_b.CREAM_OPEN);
    }

    public static void editor() {
        UiSounds.play(UiSounds.Mode_b.HUD_OPEN);
    }

    public static void erase() {
        UiSounds.play(UiSounds.Mode_b.CREAM_ERASE);
    }

    public static void category(int var0, int var1) {
        UiSounds.play(UiSounds.Mode_b.CREAM_TAB, 0.92F + 0.16F * priv_aarc(var0, var1));
    }

    public static void sliderRelease() {
        UiSounds.play(UiSounds.Mode_b.CREAM_COLLAPSE, 1.1F);
    }

    public static void searchClear() {
        priv_nrc(UiSounds.Mode_b.CREAM_CANCEL);
    }

    public static void toggle(boolean var0) {
        priv_nrc(var0 ? UiSounds.Mode_b.CREAM_ON : UiSounds.Mode_b.CREAM_OFF);
    }

    public static void button() {
        priv_nrc(UiSounds.Mode_b.CREAM_CLICK);
    }

    public static void bindStart() {
        priv_nrc(UiSounds.Mode_b.CREAM_PRESS);
    }

    public static void sliderTick(float var0) {
        UiSounds.play(UiSounds.Mode_b.CREAM_SLIDER, 0.84F + 0.32F * Math.max(0.0F, Math.min(1.0F, var0)));
    }

    public static void sliderGrab() {
        UiSounds.play(UiSounds.Mode_b.CREAM_PRESS, 1.06F);
    }

    public static void chipMulti(boolean var0) {
        priv_nrc(var0 ? UiSounds.Mode_b.CREAM_ON : UiSounds.Mode_b.CREAM_OFF);
    }

    public static void editCancel() {
        priv_nrc(UiSounds.Mode_b.CREAM_CANCEL);
    }

    public static void colorTick(float var0) {
        UiSounds.play(UiSounds.Mode_b.CREAM_SLIDER, 0.84F + 0.32F * Math.max(0.0F, Math.min(1.0F, var0)));
    }

    public static void picker(boolean var0) {
        priv_nrc(var0 ? UiSounds.Mode_b.CREAM_EXPAND : UiSounds.Mode_b.CREAM_COLLAPSE);
    }

    public static void editCommit() {
        priv_nrc(UiSounds.Mode_b.CREAM_CONFIRM);
    }

    public static void theme(int var0, int var1) {
        priv_yrc(UiSounds.Mode_b.CREAM_TAB, 0.94F + 0.16F * priv_aarc(var0, var1));
    }

    public static void bindSet() {
        priv_nrc(UiSounds.Mode_b.CREAM_CONFIRM);
    }

    public static void bindReset() {
        priv_nrc(UiSounds.Mode_b.CREAM_CANCEL);
    }

    public static void scroll() {
        UiSounds.play(UiSounds.Mode_b.CREAM_SCROLL);
    }

    public static void editStart() {
        priv_nrc(UiSounds.Mode_b.CREAM_CLICK);
    }

    public static void chip(int var0, int var1) {
        priv_yrc(UiSounds.Mode_b.CREAM_TAB, 0.95F + 0.15F * priv_aarc(var0, var1));
    }

    private static void priv_yrc(UiSounds.Mode_b var0, float var1) {
        if (priv_mrc(var0, 55L)) {
            UiSounds.play(var0, var1);
        }
    }

    private static float priv_aarc(int var0, int var1) {
        return var1 <= 1 ? 0.0F : (float)var0 / (float)(var1 - 1);
    }

    private static void priv_nrc(UiSounds.Mode_b var0) {
        priv_yrc(var0, 1.0F);
    }

    private static synchronized boolean priv_mrc(UiSounds.Mode_b var0, long var1) {
        long i = System.currentTimeMillis();
        if (var0 == modeB && i - longValue < var1) {
            return false;
        } else if (i - longValue < 32L) {
            return false;
        } else {
            longValue = i;
            modeB = var0;
            return true;
        }
    }
}

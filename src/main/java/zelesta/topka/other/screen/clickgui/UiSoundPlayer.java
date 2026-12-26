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
    private static long lastTime = 0L;
    private static UiSounds.Mode_b creamTab;

    public static void type() {
        UiSounds.play(UiSounds.Mode_b.CREAM_KEY);
    }

    public static void expand(boolean expanded) {
        play(expanded ? UiSounds.Mode_b.CREAM_EXPAND : UiSounds.Mode_b.CREAM_COLLAPSE);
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

    public static void category(int var0, int categoryCount) {
        UiSounds.play(UiSounds.Mode_b.CREAM_TAB, 0.92F + 0.16F * indexPitch(var0, categoryCount));
    }

    public static void sliderRelease() {
        UiSounds.play(UiSounds.Mode_b.CREAM_COLLAPSE, 1.1F);
    }

    public static void searchClear() {
        play(UiSounds.Mode_b.CREAM_CANCEL);
    }

    public static void toggle(boolean isToggled) {
        play(isToggled ? UiSounds.Mode_b.CREAM_ON : UiSounds.Mode_b.CREAM_OFF);
    }

    public static void button() {
        play(UiSounds.Mode_b.CREAM_CLICK);
    }

    public static void bindStart() {
        play(UiSounds.Mode_b.CREAM_PRESS);
    }

    public static void sliderTick(float var0) {
        UiSounds.play(UiSounds.Mode_b.CREAM_SLIDER, 0.84F + 0.32F * Math.max(0.0F, Math.min(1.0F, var0)));
    }

    public static void sliderGrab() {
        UiSounds.play(UiSounds.Mode_b.CREAM_PRESS, 1.06F);
    }

    public static void chipMulti(boolean option) {
        play(option ? UiSounds.Mode_b.CREAM_ON : UiSounds.Mode_b.CREAM_OFF);
    }

    public static void editCancel() {
        play(UiSounds.Mode_b.CREAM_CANCEL);
    }

    public static void colorTick(float var0) {
        UiSounds.play(UiSounds.Mode_b.CREAM_SLIDER, 0.84F + 0.32F * Math.max(0.0F, Math.min(1.0F, var0)));
    }

    public static void picker(boolean var0) {
        play(var0 ? UiSounds.Mode_b.CREAM_EXPAND : UiSounds.Mode_b.CREAM_COLLAPSE);
    }

    public static void editCommit() {
        play(UiSounds.Mode_b.CREAM_CONFIRM);
    }

    public static void theme(int var0, int categoryCount) {
        playThrottled(UiSounds.Mode_b.CREAM_TAB, 0.94F + 0.16F * indexPitch(var0, categoryCount));
    }

    public static void bindSet() {
        play(UiSounds.Mode_b.CREAM_CONFIRM);
    }

    public static void bindReset() {
        play(UiSounds.Mode_b.CREAM_CANCEL);
    }

    public static void scroll() {
        UiSounds.play(UiSounds.Mode_b.CREAM_SCROLL);
    }

    public static void editStart() {
        play(UiSounds.Mode_b.CREAM_CLICK);
    }

    public static void chip(int var0, int tabLabelCount) {
        playThrottled(UiSounds.Mode_b.CREAM_TAB, 0.95F + 0.15F * indexPitch(var0, tabLabelCount));
    }

    private static void playThrottled(UiSounds.Mode_b creamTab, float var1) {
        if (canPlay(creamTab, 55L)) {
            UiSounds.play(creamTab, var1);
        }
    }

    private static float indexPitch(int var0, int tabLabelCount) {
        return tabLabelCount <= 1 ? 0.0F : (float)var0 / (float)(tabLabelCount - 1);
    }

    private static void play(UiSounds.Mode_b mode) {
        playThrottled(mode, 1.0F);
    }

    private static synchronized boolean canPlay(UiSounds.Mode_b creamTab2, long var1) {
        long now = System.currentTimeMillis();
        if (creamTab2 == creamTab && now - lastTime < var1) {
            return false;
        } else if (now - lastTime < 32L) {
            return false;
        } else {
            lastTime = now;
            creamTab = creamTab2;
            return true;
        }
    }
}

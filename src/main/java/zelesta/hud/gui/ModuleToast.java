package zelesta.hud.gui;

import java.util.ArrayDeque;
import java.util.Deque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import zelesta.hud.anim.Spring;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.impl.hud.NotificationsHudModule;
import zelesta.hud.render.Paint;

@Environment(EnvType.CLIENT)
public final class ModuleToast {
    private static final int INT_VALUE = 6;
    private static final long LONG_VALUE = 150L;
    private static final long LONG_VALUE_2 = 330L;
    private static final long LONG_VALUE_3 = 380L;
    private static final Deque<ModuleToast.Data_ar> DEQUE = new ArrayDeque<>();
    private static final Spring SPRING = new Spring(0.0, 0.42, 0.78);
    private static final Spring SPRING_2 = new Spring(0.0, 0.5, 0.66);
    private static ModuleToast.Data_ar dataAr;
    private static ModuleToast.Mode_as modeAs = ModuleToast.Mode_as.IDLE;
    private static long longValue;

    private ModuleToast() {
    }

    public static void render(DrawContext var0) {
    }

    public static void moduleToggled(HudModule var0) {
        NotificationsHudModule.push(var0.name(), var0.isEnabled());
    }

    public static ModuleToast.Shown shown() {
        return null;
    }

    public static void show(ModuleToast.Kind var0, String var1, String var2) {
        String s = var1 + (var2 != null && !var2.isEmpty() ? " - " + var2 : "");
        boolean flag = var0 != ModuleToast.Kind.ERROR && var0 != ModuleToast.Kind.WARNING;
        NotificationsHudModule.push(s, flag);
        UiSounds.play(UiSounds.Mode_b.NOTIFY);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ar(ModuleToast.Kind kind, String message, String subtitle, long durationMs) {
    }

    @Environment(EnvType.CLIENT)
    public static enum Kind {
        INFO,
        SUCCESS,
        NEUTRAL,
        WARNING,
        ERROR;

        public boolean important() {
            return this == WARNING || this == ERROR;
        }

        public int getColor() {
            return switch (this) {
                case INFO -> Paint.accent();
                case SUCCESS -> Paint.positive;
                case NEUTRAL -> Paint.neutral;
                case WARNING -> Paint.warning;
                case ERROR -> Paint.danger;
            };
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_as {
        IDLE,
        APPEAR,
        OPEN,
        CLOSE,
        HIDE;
    }

    @Environment(EnvType.CLIENT)
    public static record Shown(String message, String subtitle, int kind, float remaining) {
    }
}

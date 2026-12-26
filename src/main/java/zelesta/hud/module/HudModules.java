package zelesta.hud.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import zelesta.hud.ZelestaHud;
import zelesta.hud.gui.ModuleToast;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.HudLayout;
import zelesta.hud.module.impl.BloomModule;
import zelesta.hud.module.impl.CrosshairModule;
import zelesta.hud.module.impl.GlassBossbarModule;
import zelesta.hud.module.impl.GlassHotbarModule;
import zelesta.hud.module.impl.GlassScoreboardModule;
import zelesta.hud.module.impl.GlassTabModule;
import zelesta.hud.module.impl.GlassTooltipsModule;
import zelesta.hud.module.impl.HudSettingsModule;
import zelesta.hud.module.impl.NotificationSettingsModule;
import zelesta.hud.module.impl.PerformanceModule;
import zelesta.hud.module.impl.SoundsModule;
import zelesta.hud.module.impl.ThemeModule;
import zelesta.hud.module.impl.TitlesModule;
import zelesta.hud.module.impl.hud.ArmorModule;
import zelesta.hud.module.impl.hud.CarDashModule;
import zelesta.hud.module.impl.hud.CooldownsModule;
import zelesta.hud.module.impl.hud.CoordinatesModule;
import zelesta.hud.module.impl.hud.HotbarModule;
import zelesta.hud.module.impl.hud.InventoryModule;
import zelesta.hud.module.impl.hud.IslandModule;
import zelesta.hud.module.impl.hud.ItemsHudModule;
import zelesta.hud.module.impl.hud.KeybindsModule;
import zelesta.hud.module.impl.hud.LyricsModule;
import zelesta.hud.module.impl.hud.MusicModule;
import zelesta.hud.module.impl.hud.NotificationsHudModule;
import zelesta.hud.module.impl.hud.PotionsModule;
import zelesta.hud.module.impl.hud.ScoreboardModule;
import zelesta.hud.module.impl.hud.SpeedModule;
import zelesta.hud.module.impl.hud.StaffModule;
import zelesta.hud.module.impl.hud.StopwatchModule;
import zelesta.hud.module.impl.hud.TargetHudModule;
import zelesta.hud.module.impl.hud.WatermarkModule;
import zelesta.hud.render.Backdrop;

@Environment(EnvType.CLIENT)
public final class HudModules {
    private static final List<HudModule> ALL = new ArrayList<>();
    private static final Map<String, HudModule> MAP = new HashMap<>();
    private static ThemeModule theme;
    private static NotificationSettingsModule notifications;
    private static SoundsModule sounds;
    private static PerformanceModule performance;
    private static HudSettingsModule hud;
    private static PotionsModule potions;
    private static GlassHotbarModule glassHotbar;
    private static GlassTabModule glassTab;
    private static GlassScoreboardModule glassScoreboard;
    private static GlassBossbarModule glassBossbar;
    private static TitlesModule titles;
    private static IslandModule island;
    private static StopwatchModule stopwatch;
    private static MusicModule music;
    private static CrosshairModule crosshair;
    private static BloomModule bloom;
    private static GlassTooltipsModule glassTooltips;
    private static StaffModule staff;
    private static HotbarModule hotbar;
    private static NotificationsHudModule notificationsHud;

    private HudModules() {
    }

    public static void init() {
        theme = priv_at(new ThemeModule());
        notifications = priv_at(new NotificationSettingsModule());
        sounds = priv_at(new SoundsModule());
        performance = priv_at(new PerformanceModule());
        hud = priv_at(new HudSettingsModule());
        WatermarkModule watermarkmodule = priv_at(new WatermarkModule());

        for (String s : WatermarkModule.BUILT_IN_KEYS) {
            priv_at(new ItemsHudModule(watermarkmodule, s));
        }

        island = new IslandModule();
        priv_at(new KeybindsModule());
        priv_at(new TargetHudModule());
        potions = priv_at(new PotionsModule());
        priv_at(new CooldownsModule());
        priv_at(new ArmorModule());
        priv_at(new InventoryModule());
        priv_at(new CoordinatesModule());
        priv_at(new SpeedModule());
        priv_at(new CarDashModule());
        stopwatch = new StopwatchModule();
        music = priv_at(new MusicModule());
        priv_at(new LyricsModule());
        glassHotbar = priv_at(new GlassHotbarModule());
        glassTab = priv_at(new GlassTabModule());
        glassScoreboard = priv_at(new GlassScoreboardModule());
        glassBossbar = priv_at(new GlassBossbarModule());
        titles = priv_at(new TitlesModule());
        priv_at(new BloomModule());
        crosshair = priv_at(new CrosshairModule());
        glassTooltips = priv_at(new GlassTooltipsModule());
        staff = priv_at(new StaffModule());
        hotbar = priv_at(new HotbarModule());
        notificationsHud = priv_at(new NotificationsHudModule());
        priv_at(new ScoreboardModule());
    }

    public static List<HudModule> in(Category var0) {
        return ALL.stream().filter(var1 -> var1.category() == var0).toList();
    }

    public static void fail(HudModule var0, RuntimeException var1) {
        ZelestaHud.LOGGER.error("[zelesta] module {} crashed and was disabled", var0.id(), var1);
        var0.setState(false);
        ModuleToast.show(ModuleToast.Kind.ERROR, var0.name(), I18n.translate("zelesta.notify.error", new Object[0]));
    }

    public static List<HudModule> search(String var0) {
        String s = var0.trim().toLowerCase(Locale.ROOT);
        return s.isEmpty()
            ? List.of()
            : ALL.stream()
                .filter(var1x -> var1x.name().toLowerCase(Locale.ROOT).contains(s) || var1x.description().toLowerCase(Locale.ROOT).contains(s))
                .toList();
    }

    public static void guard(HudModule var0, Runnable var1) {
        try {
            var1.run();
        } catch (RuntimeException var3) {
            fail(var0, var3);
        }
    }

    public static List<HudModule> all() {
        return Collections.unmodifiableList(ALL);
    }

    public static GlassTooltipsModule glassTooltips() {
        return glassTooltips;
    }

    public static NotificationsHudModule notificationsHud() {
        return notificationsHud;
    }

    public static GlassScoreboardModule glassScoreboard() {
        return glassScoreboard;
    }

    public static void onKeyPressed(int var0) {
        for (HudModule hudmodule : ALL) {
            if (hudmodule.hasKeybind() && hudmodule.key().get() == var0) {
                hudmodule.onKeyBind();
            }

            if (hudmodule.isEnabled()) {
                hudmodule.onRawKey(var0);
            }
        }
    }

    public static GlassBossbarModule glassBossbar() {
        return glassBossbar;
    }

    public static GlassHotbarModule glassHotbar() {
        return glassHotbar;
    }

    private static <T extends HudModule> T priv_at(T var0) {
        if (MAP.putIfAbsent(var0.id(), var0) != null) {
            String s = var0.id();
            throw new IllegalStateException("Duplicate module id: " + s);
        } else {
            ALL.add(var0);
            var0.registered();
            return var0;
        }
    }

    public static StopwatchModule stopwatch() {
        return stopwatch;
    }

    public static GlassTabModule glassTab() {
        return glassTab;
    }

    public static TitlesModule titles() {
        return titles;
    }

    public static void onHud(DrawContext var0, RenderTickCounter var1) {
        Backdrop.capture();

        for (HudModule hudmodule : ALL) {
            if (hudmodule.isEnabled() && !(hudmodule instanceof HudElement)) {
                try {
                    hudmodule.onHud(var0, var1);
                } catch (RuntimeException var5) {
                    fail(hudmodule, var5);
                }
            }
        }

        HudLayout.renderInGame(var0, var1);
    }

    public static BloomModule bloom() {
        return bloom;
    }

    public static IslandModule island() {
        return island;
    }

    public static void onTick() {
        for (HudModule hudmodule : ALL) {
            if (hudmodule.isEnabled()) {
                try {
                    hudmodule.onTick();
                } catch (RuntimeException var3) {
                    fail(hudmodule, var3);
                }
            }
        }
    }

    public static HudSettingsModule hud() {
        return hud;
    }

    public static SoundsModule sounds() {
        return sounds;
    }

    public static StaffModule staff() {
        return staff;
    }

    public static CrosshairModule crosshair() {
        return crosshair;
    }

    public static void onConfigLoaded() {
        for (HudModule hudmodule : ALL) {
            hudmodule.onConfigLoaded();
        }
    }

    public static HudModule byId(String var0) {
        return MAP.get(var0);
    }

    public static PotionsModule potions() {
        return potions;
    }

    public static HotbarModule hotbar() {
        return hotbar;
    }

    public static MusicModule music() {
        return music;
    }

    public static PerformanceModule performance() {
        return performance;
    }

    public static NotificationSettingsModule notifications() {
        return notifications;
    }

    public static ThemeModule theme() {
        return theme;
    }
}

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
        theme = registerModule(new ThemeModule());
        notifications = registerModule(new NotificationSettingsModule());
        sounds = registerModule(new SoundsModule());
        performance = registerModule(new PerformanceModule());
        hud = registerModule(new HudSettingsModule());
        WatermarkModule watermarkModule = registerModule(new WatermarkModule());

        for (String builtInKey : WatermarkModule.BUILT_IN_KEYS) {
            registerModule(new ItemsHudModule(watermarkModule, builtInKey));
        }

        island = new IslandModule();
        registerModule(new KeybindsModule());
        registerModule(new TargetHudModule());
        potions = registerModule(new PotionsModule());
        registerModule(new CooldownsModule());
        registerModule(new ArmorModule());
        registerModule(new InventoryModule());
        registerModule(new CoordinatesModule());
        registerModule(new SpeedModule());
        registerModule(new CarDashModule());
        stopwatch = new StopwatchModule();
        music = registerModule(new MusicModule());
        registerModule(new LyricsModule());
        glassHotbar = registerModule(new GlassHotbarModule());
        glassTab = registerModule(new GlassTabModule());
        glassScoreboard = registerModule(new GlassScoreboardModule());
        glassBossbar = registerModule(new GlassBossbarModule());
        titles = registerModule(new TitlesModule());
        registerModule(new BloomModule());
        crosshair = registerModule(new CrosshairModule());
        glassTooltips = registerModule(new GlassTooltipsModule());
        staff = registerModule(new StaffModule());
        hotbar = registerModule(new HotbarModule());
        notificationsHud = registerModule(new NotificationsHudModule());
        registerModule(new ScoreboardModule());
    }

    public static List<HudModule> in(Category category) {
        return ALL.stream().filter(hudModule -> hudModule.category() == category).toList();
    }

    public static void fail(HudModule watermark, RuntimeException runtimeException) {
        ZelestaHud.LOGGER.error("[zelesta] module {} crashed and was disabled", watermark.id(), runtimeException);
        watermark.setState(false);
        ModuleToast.show(ModuleToast.Kind.ERROR, watermark.name(), I18n.translate("zelesta.notify.error", new Object[0]));
    }

    public static List<HudModule> search(String text) {
        String s = text.trim().toLowerCase(Locale.ROOT);
        return s.isEmpty()
            ? List.of()
            : ALL.stream()
                .filter(hudModule -> hudModule.name().toLowerCase(Locale.ROOT).contains(s) || hudModule.description().toLowerCase(Locale.ROOT).contains(s))
                .toList();
    }

    public static void guard(HudModule hudModule, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException runtimeException) {
            fail(hudModule, runtimeException);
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
        for (HudModule hudModule : ALL) {
            if (hudModule.hasKeybind() && hudModule.key().get() == var0) {
                hudModule.onKeyBind();
            }

            if (hudModule.isEnabled()) {
                hudModule.onRawKey(var0);
            }
        }
    }

    public static GlassBossbarModule glassBossbar() {
        return glassBossbar;
    }

    public static GlassHotbarModule glassHotbar() {
        return glassHotbar;
    }

    private static <T extends HudModule> T registerModule(T var0) {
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

    public static void onHud(DrawContext penalizedPathLength, RenderTickCounter renderTickCounter) {
        Backdrop.capture();

        for (HudModule hudModule : ALL) {
            if (hudModule.isEnabled() && !(hudModule instanceof HudElement)) {
                try {
                    hudModule.onHud(penalizedPathLength, renderTickCounter);
                } catch (RuntimeException runtimeException) {
                    fail(hudModule, runtimeException);
                }
            }
        }

        HudLayout.renderInGame(penalizedPathLength, renderTickCounter);
    }

    public static BloomModule bloom() {
        return bloom;
    }

    public static IslandModule island() {
        return island;
    }

    public static void onTick() {
        for (HudModule hudModule : ALL) {
            if (hudModule.isEnabled()) {
                try {
                    hudModule.onTick();
                } catch (RuntimeException runtimeException) {
                    fail(hudModule, runtimeException);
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
        for (HudModule hudModule : ALL) {
            hudModule.onConfigLoaded();
        }
    }

    public static HudModule byId(String text) {
        return MAP.get(text);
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

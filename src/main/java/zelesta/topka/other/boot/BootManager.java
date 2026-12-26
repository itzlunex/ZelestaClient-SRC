package zelesta.topka.other.boot;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.SharedConstants;
import net.minecraft.util.Util;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.gui.screen.AccessibilityOnboardingScreen;
import net.minecraft.client.sound.SoundInstance.AttenuationType;
import net.minecraft.client.sound.SoundSystem.PlayResult;
import zelesta.hud.ZelestaHud;
import zelesta.hud.gui.SoundPlayer;
import zelesta.topka.features.module.impl.render.cars.CarEngineSound;
import zelesta.topka.features.module.impl.utils.Panic;
import zelesta.topka.features.module.impl.utils.VoiceAssistant;
import zelesta.topka.other.config.ConfigPaths;

@Environment(EnvType.CLIENT)
public final class BootManager {
    private static final Path PATH = ConfigPaths.ROOT.resolve("intro.properties");
    private static final Identifier IDENTIFIER = Identifier.of("zelesta", "boot.welcome");
    private static final long LONG_VALUE = 100L;
    private static Boolean booleanValue;
    private static volatile boolean greeted;
    private static volatile boolean flag;
    private static volatile boolean shouldSkipFarewell;
    private static boolean flag2;
    private static boolean flag3;
    private static long longValue;

    private BootManager() {
    }

    public static boolean introOn() {
        if (booleanValue == null) {
            booleanValue = priv_knw();
        }

        return booleanValue;
    }

    public static void setIntroOn(boolean var0) {
        booleanValue = var0;
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(var0));

        try (OutputStream outputstream = Files.newOutputStream(PATH)) {
            properties.store(outputstream, null);
        } catch (IOException var7) {
            ZelestaHud.LOGGER.warn("[zelesta] intro.properties not saved: {}", var7.toString());
        }
    }

    private static boolean priv_knw() {
        if (!Files.isRegularFile(PATH)) {
            return true;
        } else {
            Properties properties = new Properties();

            try (InputStream inputstream = Files.newInputStream(PATH)) {
                properties.load(inputstream);
            } catch (IOException var6) {
                ZelestaHud.LOGGER.warn("[zelesta] intro.properties unreadable: {}", var6.toString());
                return true;
            }

            return !"false".equals(properties.getProperty("enabled"));
        }
    }

    public static boolean greeted() {
        return greeted;
    }

    public static boolean waitingForOnboarding(MinecraftClient var0) {
        return !flag2 && (var0.options.onboardAccessibility || SharedConstants.FORCE_ONBOARDING_SCREEN || var0.currentScreen instanceof AccessibilityOnboardingScreen);
    }

    public static boolean canBeginIntro(MinecraftClient var0) {
        return !greeted && var0.currentScreen != null && !waitingForOnboarding(var0);
    }

    public static void finishOnboarding(MinecraftClient var0) {
        flag2 = true;
        if (var0.getOverlay() == null && canBeginIntro(var0)) {
            var0.setOverlay(beginIntro(var0));
        }
    }

    public static Overlay beginIntro(MinecraftClient var0) {
        greeted = true;
        return introOn() ? new BootIntroOverlay(var0) : null;
    }

    public static void playWelcome(MinecraftClient var0) {
        if (!flag3 && introOn() && !((Double)var0.options.getSoundVolumeOption(SoundCategory.MASTER).getValue() <= 0.0)) {
            long i = Util.getMeasuringTimeMs();
            if (i >= longValue && var0.getSoundManager().get(IDENTIFIER) != null) {
                longValue = i + 100L;
                PositionedSoundInstance positionedsoundinstance = new PositionedSoundInstance(
                    IDENTIFIER, SoundCategory.MASTER, 1.0F, 1.0F, SoundInstance.createRandom(), false, 0, AttenuationType.NONE, 0.0, 0.0, 0.0, true
                );
                if (var0.getSoundManager().play(positionedsoundinstance) != PlayResult.NOT_STARTED) {
                    CarEngineSound.start(positionedsoundinstance);
                    flag3 = true;
                    ZelestaHud.LOGGER.debug("[zelesta] startup welcome queued");
                }
            }
        }
    }

    public static void finishWelcome(MinecraftClient var0) {
        if (!flag3 && (Double)var0.options.getSoundVolumeOption(SoundCategory.MASTER).getValue() > 0.0) {
            ZelestaHud.LOGGER.warn("[zelesta] startup welcome sound did not start");
        }

        ZelestaHud.LOGGER.debug("[zelesta] startup intro finished");
    }

    public static SoundInstance play(String var0) {
        SoundInstance soundinstance = SoundPlayer.playResource(Identifier.of("zelesta", "sounds/voice/" + var0 + ".ogg"), VoiceAssistant.volume());
        CarEngineSound.start(soundinstance);
        return soundinstance;
    }

    public static SoundInstance playIntro(String var0) {
        SoundInstance soundinstance = SoundPlayer.playResource(Identifier.of("zelesta", "sounds/voice/" + var0 + ".ogg"), 1.0F);
        CarEngineSound.start(soundinstance);
        return soundinstance;
    }

    public static void skipFarewell() {
        shouldSkipFarewell = true;
    }

    public static boolean shouldSkipFarewell() {
        return shouldSkipFarewell;
    }

    public static void finishFarewell() {
        flag = true;
    }

    public static boolean holdsMusic(MinecraftClient var0) {
        return !greeted || var0.getOverlay() instanceof BootIntroOverlay || var0.getOverlay() instanceof BootFarewellOverlay;
    }

    public static boolean holdStop(MinecraftClient var0) {
        if (!flag && !shouldSkipFarewell && greeted && !Panic.isPanicActive() && introOn()) {
            if (!(var0.getOverlay() instanceof BootFarewellOverlay)) {
                var0.setOverlay(new BootFarewellOverlay(var0));
            }

            return true;
        } else {
            return false;
        }
    }
}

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
    private static Boolean introOn;
    private static volatile boolean greeted;
    private static volatile boolean flag;
    private static volatile boolean shouldSkipFarewell;
    private static boolean flag2;
    private static boolean flag3;
    private static long longValue;

    private BootManager() {
    }

    public static boolean introOn() {
        if (introOn == null) {
            introOn = isIntroEnabled();
        }

        return introOn;
    }

    public static void setIntroOn(boolean introOn2) {
        introOn = introOn2;
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(introOn2));

        try (OutputStream outputStream = Files.newOutputStream(PATH)) {
            properties.store(outputStream, null);
        } catch (IOException ioException) {
            ZelestaHud.LOGGER.warn("[zelesta] intro.properties not saved: {}", ioException.toString());
        }
    }

    private static boolean isIntroEnabled() {
        if (!Files.isRegularFile(PATH)) {
            return true;
        } else {
            Properties properties = new Properties();

            try (InputStream input = Files.newInputStream(PATH)) {
                properties.load(input);
            } catch (IOException ioException) {
                ZelestaHud.LOGGER.warn("[zelesta] intro.properties unreadable: {}", ioException.toString());
                return true;
            }

            return !"false".equals(properties.getProperty("enabled"));
        }
    }

    public static boolean greeted() {
        return greeted;
    }

    public static boolean waitingForOnboarding(MinecraftClient client) {
        return !flag2 && (client.options.onboardAccessibility || SharedConstants.FORCE_ONBOARDING_SCREEN || client.currentScreen instanceof AccessibilityOnboardingScreen);
    }

    public static boolean canBeginIntro(MinecraftClient client) {
        return !greeted && client.currentScreen != null && !waitingForOnboarding(client);
    }

    public static void finishOnboarding(MinecraftClient client) {
        flag2 = true;
        if (client.getOverlay() == null && canBeginIntro(client)) {
            client.setOverlay(beginIntro(client));
        }
    }

    public static Overlay beginIntro(MinecraftClient client) {
        greeted = true;
        return introOn() ? new BootIntroOverlay(client) : null;
    }

    public static void playWelcome(MinecraftClient client) {
        if (!flag3 && introOn() && !((Double)client.options.getSoundVolumeOption(SoundCategory.MASTER).getValue() <= 0.0)) {
            long now = Util.getMeasuringTimeMs();
            if (now >= longValue && client.getSoundManager().get(IDENTIFIER) != null) {
                longValue = now + 100L;
                PositionedSoundInstance positionedSoundInstance = new PositionedSoundInstance(
                    IDENTIFIER, SoundCategory.MASTER, 1.0F, 1.0F, SoundInstance.createRandom(), false, 0, AttenuationType.NONE, 0.0, 0.0, 0.0, true
                );
                if (client.getSoundManager().play(positionedSoundInstance) != PlayResult.NOT_STARTED) {
                    CarEngineSound.start(positionedSoundInstance);
                    flag3 = true;
                    ZelestaHud.LOGGER.debug("[zelesta] startup welcome queued");
                }
            }
        }
    }

    public static void finishWelcome(MinecraftClient client) {
        if (!flag3 && (Double)client.options.getSoundVolumeOption(SoundCategory.MASTER).getValue() > 0.0) {
            ZelestaHud.LOGGER.warn("[zelesta] startup welcome sound did not start");
        }

        ZelestaHud.LOGGER.debug("[zelesta] startup intro finished");
    }

    public static SoundInstance play(String text) {
        SoundInstance soundInstance = SoundPlayer.playResource(Identifier.of("zelesta", "sounds/voice/" + text + ".ogg"), VoiceAssistant.volume());
        CarEngineSound.start(soundInstance);
        return soundInstance;
    }

    public static SoundInstance playIntro(String text) {
        SoundInstance soundInstance = SoundPlayer.playResource(Identifier.of("zelesta", "sounds/voice/" + text + ".ogg"), 1.0F);
        CarEngineSound.start(soundInstance);
        return soundInstance;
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

    public static boolean holdsMusic(MinecraftClient client) {
        return !greeted || client.getOverlay() instanceof BootIntroOverlay || client.getOverlay() instanceof BootFarewellOverlay;
    }

    public static boolean holdStop(MinecraftClient client) {
        if (!flag && !shouldSkipFarewell && greeted && !Panic.isPanicActive() && introOn()) {
            if (!(client.getOverlay() instanceof BootFarewellOverlay)) {
                client.setOverlay(new BootFarewellOverlay(client));
            }

            return true;
        } else {
            return false;
        }
    }
}

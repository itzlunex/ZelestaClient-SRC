package zelesta.topka.features.module.impl.render.cars;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.random.Random;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.sound.SoundInstance.AttenuationType;
import zelesta.topka.features.module.impl.render.RealisticCars;

@Environment(EnvType.CLIENT)
public final class CarStunts {
    private static final List<CarStunts.Inner_sl> LIST = new ArrayList<>();
    private static CarStunts.Inner_sl innerSl;
    private static CarStunts.Inner_sl innerSl2;
    private static CarStunts.Inner_sl innerSl3;
    private static ClientWorld world;
    private static String text = "";
    private static NamesHelper.Spec spec;
    private static float floatValue;
    private static float floatValue2;
    private static float floatValue3;
    private static int intValue;
    private static int intValue2;
    private static int intValue3;
    private static int intValue4;
    private static int intValue5;
    private static int intValue6;
    private static boolean flag;
    private static boolean flag2;

    private CarStunts() {
    }

    public static void start(NamesHelper.Spec spec2) {
        stop();
        MinecraftClient client = MinecraftClient.getInstance();
        spec = spec2;
        if (canPlaySounds(client)) {
            world = client.world;
            flag = true;
            text = spec2.id();
            playSound(soundEvent(engineSoundName("start")), spec2.x5() ? 0.89F : 1.0F, 0.95F);
        }
    }

    public static void stop() {
        MinecraftClient client = MinecraftClient.getInstance();
        flag = false;
        intValue4++;
        if (innerSl != null) {
            innerSl.finish(client);
        }

        if (innerSl2 != null) {
            innerSl2.finish(client);
        }

        if (innerSl3 != null) {
            innerSl3.finish(client);
        }

        for (CarStunts.Inner_sl inner : LIST) {
            inner.finish(client);
        }

        LIST.clear();
        innerSl3 = null;
        innerSl2 = null;
        innerSl = null;
        world = null;
        text = "";
        floatValue3 = 0.0F;
        floatValue2 = 0.0F;
        floatValue = 0.0F;
        intValue6 = 0;
        intValue5 = 0;
        intValue3 = 0;
        intValue2 = 0;
        intValue = 0;
        flag2 = false;
    }

    public static void shift() {
        if (flag && intValue2 <= 0 && spec != null && spec.hasEngine()) {
            intValue2 = 8;
            playSound(soundEvent(engineSoundName("shift")), 0.98F + floatValue * 0.06F, spec.x5() ? 0.42F : 0.85F);
        }
    }

    public static void tick(
        MinecraftClient client, boolean var1, NamesHelper.Spec spec2, float var3, float var4, float var5, int gear, float speed, float var8, float var9
    ) {
        if (var1 && canPlaySounds(client)) {
            if (world != client.world || !text.equals(spec2.id())) {
                stop();
                world = client.world;
                text = spec2.id();
            }

            spec = spec2;
            flag = true;
            intValue3++;
            if (intValue > 0) {
                intValue--;
            }

            if (intValue2 > 0) {
                intValue2--;
            }

            floatValue = floatValue + (clamp01(var3) - floatValue) * 0.27F;
            floatValue2 = floatValue2 + (clamp01(var4) - floatValue2) * 0.34F;
            float volume = RealisticCars.get().volume();
            float f1 = spec2.hasEngine() ? smoothStep((var5 - 0.38F) / 0.62F) : clamp01(var5 * 1.35F);
            LIST.removeIf(inner -> {
                if (inner.isDone() || intValue3 - inner.intValue7 > 10 && !client.getSoundManager().isPlaying(inner)) {
                    inner.finish(client);
                    return true;
                } else {
                    return false;
                }
            });
            if (!spec2.hasEngine()) {
                innerSl = keepLoopPlaying(client, innerSl, soundEvent(engineSoundName("roll")));
                innerSl2 = keepLoopPlaying(client, innerSl2, soundEvent(engineSoundName("pedal")));
                float f2 = clamp01(speed / 5.6F);
                innerSl.target(f2 * 0.75F * volume * f1, 0.85F + f2 * 0.3F);
                innerSl2.target((var4 > 0.1F ? f2 : 0.0F) * 0.65F * volume * f1, 0.8F + f2 * 0.5F);
            } else {
                innerSl = keepLoopPlaying(client, innerSl, soundEvent(engineSoundName("idle")));
                innerSl2 = keepLoopPlaying(client, innerSl2, soundEvent(engineSoundName("low")));
                innerSl3 = keepLoopPlaying(client, innerSl3, soundEvent(engineSoundName("high")));
                float f10 = 0.42F + 0.58F * floatValue2;
                float f3 = 1.0F - smoothStep(floatValue / 0.34F);
                float f4 = smoothStep(floatValue / 0.28F) * (1.0F - smoothStep((floatValue - 0.52F) / 0.34F));
                float f5 = smoothStep((floatValue - 0.46F) / 0.42F);
                float f6 = 0.82F + floatValue * 1.1F;
                float f7 = 0.72F + floatValue * 1.0F;
                float f8 = 0.68F + floatValue * 0.62F;
                if (spec2.x5()) {
                    boolean cockpitActive = CarRenderer.cockpitActive();
                    float f9 = Math.max(floatValue2, var8);
                    f3 = 1.0F - smoothStep((floatValue - 0.1F) / 0.29F);
                    f4 = smoothStep((floatValue - 0.08F) / 0.27F) * (1.0F - smoothStep((floatValue - 0.58F) / 0.4F));
                    f5 = smoothStep((floatValue - 0.48F) / 0.45F) * (cockpitActive ? 0.46F : 0.86F);
                    f6 = 0.78F + floatValue * 0.98F;
                    f7 = 0.56F + floatValue * 1.06F;
                    f8 = 0.54F + floatValue * 0.69F;
                    f10 = (0.32F + f9 * 0.68F) * (cockpitActive ? 0.76F : 1.0F);
                    if (cockpitActive) {
                        f3 *= 0.72F;
                    }
                }

                innerSl.target(0.85F * f3 * volume * f1, f6);
                float f11 = intValue2 > 4 ? 0.55F : 1.0F;
                innerSl2.target(0.92F * f4 * f10 * volume * f1 * f11, f7);
                innerSl3.target(1.0F * f5 * f10 * volume * f1 * f11, f8);
                if ((var4 > 0.65F || var8 > 0.6F) && floatValue > 0.35F) {
                    flag2 = true;
                }

                if (flag2 && var4 < 0.28F && var8 < 0.25F) {
                    if (floatValue > 0.25F && intValue == 0) {
                        playSound(soundEvent(engineSoundName("pop")), 0.93F + floatValue * 0.13F, spec.x5() ? 0.16F : 0.46F + floatValue * 0.16F);
                        intValue = 18;
                    }

                    flag2 = false;
                }

                floatValue3 = var8;
            }
        } else {
            stop();
        }
    }

    public static void stunt(NamesHelper.Spec spec) {
    }

    private static boolean canPlaySounds(MinecraftClient client) {
        return RealisticCars.get().isEnabled()
            && RealisticCars.get().sounds()
            && (double)RealisticCars.get().volume() > 0.0
            && client.player != null
            && client.world != null
            && client.player.isAlive()
            && !client.isPaused()
            && client.currentScreen == null
            && client.getOverlay() == null
            && client.isWindowFocused()
            && client.options.getSoundVolume(SoundCategory.PLAYERS) > 0.0F;
    }

    private static void playSound(SoundEvent soundEvent, float var1, float var2) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (canPlaySounds(client) && flag && world == client.world) {
            CarStunts.Inner_sl inner = new CarStunts.Inner_sl(soundEvent, false, var2 * RealisticCars.get().volume(), var1);
            LIST.add(inner);
            client.getSoundManager().play(inner);
        }
    }

    private static float clamp01(float var0) {
        return Math.clamp(var0, 0.0F, 1.0F);
    }

    private static float smoothStep(float var0) {
        var0 = clamp01(var0);
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private static CarStunts.Inner_sl keepLoopPlaying(MinecraftClient client, CarStunts.Inner_sl inner, SoundEvent soundEvent) {
        if (inner == null || inner.isDone() || intValue3 - inner.intValue7 >= 25 && !client.getSoundManager().isPlaying(inner)) {
            if (inner != null) {
                inner.finish(client);
            }

            CarStunts.Inner_sl inner2 = new CarStunts.Inner_sl(soundEvent, true, 0.0F, 1.0F);
            client.getSoundManager().play(inner2);
            return inner2;
        } else {
            return inner;
        }
    }

    public static void horn() {
        if (spec == null) {
            spec = CarController.spec();
        }

        if (flag) {
            playSound(soundEvent(engineSoundName("horn")), 1.0F, 0.9F);
        }
    }

    private static SoundEvent soundEvent(String text) {
        return SoundEvent.of(CarModels.id("mounts." + text));
    }

    private static String engineSoundName(String text) {
        return spec.engine() + "_" + text;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_sl extends MovingSoundInstance {
        private final ClientWorld world2;
        private final boolean method4785;
        private final int intValue7;
        private final int intValue8;
        private final float floatValue4;
        private float floatValue5;
        private float floatValue6;
        private int intValue9;
        private int intValue10 = 160;

        public Inner_sl(SoundEvent soundEvent, boolean repeat, float var3, float var4) {
            super(soundEvent, SoundCategory.PLAYERS, Random.create());
            this.world2 = CarStunts.world;
            this.method4785 = repeat;
            this.intValue7 = CarStunts.intValue3;
            this.intValue8 = CarStunts.intValue4;
            float volume = RealisticCars.get().volume();
            this.floatValue4 = volume > 0.0F ? var3 / volume : 0.0F;
            this.repeat = repeat;
            this.repeatDelay = 0;
            this.relative = false;
            this.attenuationType = AttenuationType.LINEAR;
            this.volume = this.floatValue5 = var3;
            this.pitch = this.floatValue6 = var4;
            this.updatePosition(MinecraftClient.getInstance());
        }

        public void target(float var1, float var2) {
            this.floatValue5 = Math.max(0.0F, var1);
            this.floatValue6 = Math.clamp(var2, 0.5F, 2.0F);
        }

        public void finish(MinecraftClient client) {
            this.setDone();
            client.getSoundManager().stop(this);
        }

        private void updatePosition(MinecraftClient client) {
            if (client.player != null) {
                Vec3d vec = CarController.renderPosition(1.0F);
                double d0 = Math.toRadians((double)CarController.yaw(1.0F));
                double d1 = 0.9;
                this.x = vec.x + Math.sin(d0) * d1;
                this.y = vec.y + 0.55;
                this.z = vec.z - Math.cos(d0) * d1;
            }
        }

        public boolean shouldAlwaysPlay() {
            return this.method4785;
        }

        public boolean canPlay() {
            MinecraftClient client = MinecraftClient.getInstance();
            return !this.isDone()
                && CarStunts.flag
                && this.intValue8 == CarStunts.intValue4
                && this.world2 == client.world
                && CarStunts.canPlaySounds(client);
        }

        public void tick() {
            MinecraftClient client = MinecraftClient.getInstance();
            this.intValue9++;
            if (this.canPlay() && (this.method4785 || this.intValue9 <= this.intValue10)) {
                if (!this.method4785) {
                    this.floatValue5 = this.floatValue4 * RealisticCars.get().volume();
                }

                this.volume = this.volume + (this.floatValue5 - this.volume) * 0.28F;
                this.pitch = this.pitch + (this.floatValue6 - this.pitch) * 0.34F;
                this.updatePosition(client);
            } else {
                this.finish(client);
            }
        }
    }
}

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
    private static ClientWorld clientWorld;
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

    public static void start(NamesHelper.Spec var0) {
        stop();
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        spec = var0;
        if (priv_kkw(minecraftclient)) {
            clientWorld = minecraftclient.world;
            flag = true;
            text = var0.id();
            priv_qkw(priv_jkw(priv_hkw("start")), var0.x5() ? 0.89F : 1.0F, 0.95F);
        }
    }

    public static void stop() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        flag = false;
        intValue4++;
        if (innerSl != null) {
            innerSl.finish(minecraftclient);
        }

        if (innerSl2 != null) {
            innerSl2.finish(minecraftclient);
        }

        if (innerSl3 != null) {
            innerSl3.finish(minecraftclient);
        }

        for (CarStunts.Inner_sl carstunts$inner_sl : LIST) {
            carstunts$inner_sl.finish(minecraftclient);
        }

        LIST.clear();
        innerSl3 = null;
        innerSl2 = null;
        innerSl = null;
        clientWorld = null;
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
            priv_qkw(priv_jkw(priv_hkw("shift")), 0.98F + floatValue * 0.06F, spec.x5() ? 0.42F : 0.85F);
        }
    }

    public static void tick(
        MinecraftClient var0, boolean var1, NamesHelper.Spec var2, float var3, float var4, float var5, int var6, float var7, float var8, float var9
    ) {
        if (var1 && priv_kkw(var0)) {
            if (clientWorld != var0.world || !text.equals(var2.id())) {
                stop();
                clientWorld = var0.world;
                text = var2.id();
            }

            spec = var2;
            flag = true;
            intValue3++;
            if (intValue > 0) {
                intValue--;
            }

            if (intValue2 > 0) {
                intValue2--;
            }

            floatValue = floatValue + (priv_rkw(var3) - floatValue) * 0.27F;
            floatValue2 = floatValue2 + (priv_rkw(var4) - floatValue2) * 0.34F;
            float f = RealisticCars.get().volume();
            float f1 = var2.hasEngine() ? priv_zkw((var5 - 0.38F) / 0.62F) : priv_rkw(var5 * 1.35F);
            LIST.removeIf(var1x -> {
                if (var1x.isDone() || intValue3 - var1x.intValue > 10 && !var0.getSoundManager().isPlaying(var1x)) {
                    var1x.finish(var0);
                    return true;
                } else {
                    return false;
                }
            });
            if (!var2.hasEngine()) {
                innerSl = priv_dkw(var0, innerSl, priv_jkw(priv_hkw("roll")));
                innerSl2 = priv_dkw(var0, innerSl2, priv_jkw(priv_hkw("pedal")));
                float f2 = priv_rkw(var7 / 5.6F);
                innerSl.target(f2 * 0.75F * f * f1, 0.85F + f2 * 0.3F);
                innerSl2.target((var4 > 0.1F ? f2 : 0.0F) * 0.65F * f * f1, 0.8F + f2 * 0.5F);
            } else {
                innerSl = priv_dkw(var0, innerSl, priv_jkw(priv_hkw("idle")));
                innerSl2 = priv_dkw(var0, innerSl2, priv_jkw(priv_hkw("low")));
                innerSl3 = priv_dkw(var0, innerSl3, priv_jkw(priv_hkw("high")));
                float f10 = 0.42F + 0.58F * floatValue2;
                float f3 = 1.0F - priv_zkw(floatValue / 0.34F);
                float f4 = priv_zkw(floatValue / 0.28F) * (1.0F - priv_zkw((floatValue - 0.52F) / 0.34F));
                float f5 = priv_zkw((floatValue - 0.46F) / 0.42F);
                float f6 = 0.82F + floatValue * 1.1F;
                float f7 = 0.72F + floatValue * 1.0F;
                float f8 = 0.68F + floatValue * 0.62F;
                if (var2.x5()) {
                    boolean flagx = CarRenderer.cockpitActive();
                    float f9 = Math.max(floatValue2, var8);
                    f3 = 1.0F - priv_zkw((floatValue - 0.1F) / 0.29F);
                    f4 = priv_zkw((floatValue - 0.08F) / 0.27F) * (1.0F - priv_zkw((floatValue - 0.58F) / 0.4F));
                    f5 = priv_zkw((floatValue - 0.48F) / 0.45F) * (flagx ? 0.46F : 0.86F);
                    f6 = 0.78F + floatValue * 0.98F;
                    f7 = 0.56F + floatValue * 1.06F;
                    f8 = 0.54F + floatValue * 0.69F;
                    f10 = (0.32F + f9 * 0.68F) * (flagx ? 0.76F : 1.0F);
                    if (flagx) {
                        f3 *= 0.72F;
                    }
                }

                innerSl.target(0.85F * f3 * f * f1, f6);
                float f11 = intValue2 > 4 ? 0.55F : 1.0F;
                innerSl2.target(0.92F * f4 * f10 * f * f1 * f11, f7);
                innerSl3.target(1.0F * f5 * f10 * f * f1 * f11, f8);
                if ((var4 > 0.65F || var8 > 0.6F) && floatValue > 0.35F) {
                    flag2 = true;
                }

                if (flag2 && var4 < 0.28F && var8 < 0.25F) {
                    if (floatValue > 0.25F && intValue == 0) {
                        priv_qkw(priv_jkw(priv_hkw("pop")), 0.93F + floatValue * 0.13F, spec.x5() ? 0.16F : 0.46F + floatValue * 0.16F);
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

    public static void stunt(NamesHelper.Spec var0) {
    }

    private static boolean priv_kkw(MinecraftClient var0) {
        return RealisticCars.get().isEnabled()
            && RealisticCars.get().sounds()
            && (double)RealisticCars.get().volume() > 0.0
            && var0.player != null
            && var0.world != null
            && var0.player.isAlive()
            && !var0.isPaused()
            && var0.currentScreen == null
            && var0.getOverlay() == null
            && var0.isWindowFocused()
            && var0.options.getSoundVolume(SoundCategory.PLAYERS) > 0.0F;
    }

    private static void priv_qkw(SoundEvent var0, float var1, float var2) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (priv_kkw(minecraftclient) && flag && clientWorld == minecraftclient.world) {
            CarStunts.Inner_sl carstunts$inner_sl = new CarStunts.Inner_sl(var0, false, var2 * RealisticCars.get().volume(), var1);
            LIST.add(carstunts$inner_sl);
            minecraftclient.getSoundManager().play(carstunts$inner_sl);
        }
    }

    private static float priv_rkw(float var0) {
        return Math.clamp(var0, 0.0F, 1.0F);
    }

    private static float priv_zkw(float var0) {
        var0 = priv_rkw(var0);
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private static CarStunts.Inner_sl priv_dkw(MinecraftClient var0, CarStunts.Inner_sl var1, SoundEvent var2) {
        if (var1 == null || var1.isDone() || intValue3 - var1.intValue >= 25 && !var0.getSoundManager().isPlaying(var1)) {
            if (var1 != null) {
                var1.finish(var0);
            }

            CarStunts.Inner_sl carstunts$inner_sl = new CarStunts.Inner_sl(var2, true, 0.0F, 1.0F);
            var0.getSoundManager().play(carstunts$inner_sl);
            return carstunts$inner_sl;
        } else {
            return var1;
        }
    }

    public static void horn() {
        if (spec == null) {
            spec = CarController.spec();
        }

        if (flag) {
            priv_qkw(priv_jkw(priv_hkw("horn")), 1.0F, 0.9F);
        }
    }

    private static SoundEvent priv_jkw(String var0) {
        return SoundEvent.of(CarModels.id("mounts." + var0));
    }

    private static String priv_hkw(String var0) {
        return spec.engine() + "_" + var0;
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_sl extends MovingSoundInstance {
        private final ClientWorld clientWorld;
        private final boolean method4785;
        private final int intValue;
        private final int intValue2;
        private final float floatValue;
        private float floatValue2;
        private float floatValue3;
        private int intValue3;
        private int intValue4 = 160;

        public Inner_sl(SoundEvent var1, boolean var2, float var3, float var4) {
            super(var1, SoundCategory.PLAYERS, Random.create());
            this.clientWorld = CarStunts.clientWorld;
            this.method4785 = var2;
            this.intValue = CarStunts.intValue3;
            this.intValue2 = CarStunts.intValue4;
            float f = RealisticCars.get().volume();
            this.floatValue = f > 0.0F ? var3 / f : 0.0F;
            this.repeat = var2;
            this.repeatDelay = 0;
            this.relative = false;
            this.attenuationType = AttenuationType.LINEAR;
            this.volume = this.floatValue2 = var3;
            this.pitch = this.floatValue3 = var4;
            this.priv_ekv(MinecraftClient.getInstance());
        }

        public void target(float var1, float var2) {
            this.floatValue2 = Math.max(0.0F, var1);
            this.floatValue3 = Math.clamp(var2, 0.5F, 2.0F);
        }

        public void finish(MinecraftClient var1) {
            this.setDone();
            var1.getSoundManager().stop(this);
        }

        private void priv_ekv(MinecraftClient var1) {
            if (var1.player != null) {
                Vec3d vec3d = CarController.renderPosition(1.0F);
                double d0 = Math.toRadians((double)CarController.yaw(1.0F));
                double d1 = 0.9;
                this.x = vec3d.x + Math.sin(d0) * d1;
                this.y = vec3d.y + 0.55;
                this.z = vec3d.z - Math.cos(d0) * d1;
            }
        }

        public boolean shouldAlwaysPlay() {
            return this.method4785;
        }

        public boolean canPlay() {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            return !this.isDone()
                && CarStunts.flag
                && this.intValue2 == CarStunts.intValue4
                && this.clientWorld == minecraftclient.world
                && CarStunts.priv_kkw(minecraftclient);
        }

        public void tick() {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            this.intValue3++;
            if (this.canPlay() && (this.method4785 || this.intValue3 <= this.intValue4)) {
                if (!this.method4785) {
                    this.floatValue2 = this.floatValue * RealisticCars.get().volume();
                }

                this.volume = this.volume + (this.floatValue2 - this.volume) * 0.28F;
                this.pitch = this.pitch + (this.floatValue3 - this.pitch) * 0.34F;
                this.priv_ekv(minecraftclient);
            } else {
                this.finish(minecraftclient);
            }
        }
    }
}

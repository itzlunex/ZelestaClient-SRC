package zelesta.topka.features.module.impl.render.cars;

import java.util.IdentityHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;
import zelesta.mixins.SoundManagerAccessor;
import zelesta.topka.features.module.impl.utils.VoiceAssistant;

@Environment(EnvType.CLIENT)
public final class CarEngineSound {
    private static final float FLOAT_VALUE = 0.3F;
    private static final float FLOAT_VALUE_2 = 0.5F;
    private static final float FLOAT_VALUE_3 = 0.35F;
    private static final float FLOAT_VALUE_4 = 0.08F;
    private static final int INT_VALUE = 10;
    private static final Map<SoundInstance, Integer> MAP = new IdentityHashMap<>();
    private static float floatValue = 1.0F;
    private static boolean flag;

    private CarEngineSound() {
    }

    public static void exit() {
        flag = false;
    }

    public static void enter() {
        flag = true;
    }

    public static float scale(float var0) {
        return flag ? var0 : var0 * floatValue;
    }

    public static float scale(SoundInstance var0, float var1) {
        if (MAP.containsKey(var0)) {
            return var1;
        } else {
            float f = var1 * floatValue;
            if (VoiceAssistant.isOn() && var0.getId().getPath().endsWith(".death")) {
                f *= 0.5F;
            }

            return f;
        }
    }

    public static void start(SoundInstance var0) {
        if (var0 != null) {
            MAP.put(var0, 10);
        }
    }

    public static void tick(MinecraftClient var0) {
        MAP.replaceAll((var0x, var1x) -> var1x - 1);
        MAP.entrySet().removeIf(var1x -> var1x.getValue() <= 0 && !var0.getSoundManager().isPlaying(var1x.getKey()));
        float f = MAP.isEmpty() ? 1.0F : 0.3F;
        if (floatValue != f) {
            floatValue = f < floatValue ? Math.max(f, floatValue - 0.35F) : Math.min(f, floatValue + 0.08F);
            ((SoundManagerAccessor)var0.getSoundManager()).getSoundSystem().refreshSoundVolumes(SoundCategory.MASTER);
        }
    }

    public static boolean speaking() {
        return !MAP.isEmpty();
    }
}

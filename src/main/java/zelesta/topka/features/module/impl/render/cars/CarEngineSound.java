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

    public static float scale(float returnValueF) {
        return flag ? returnValueF : returnValueF * floatValue;
    }

    public static float scale(SoundInstance soundInstance, float returnValueF) {
        if (MAP.containsKey(soundInstance)) {
            return returnValueF;
        } else {
            float f = returnValueF * floatValue;
            if (VoiceAssistant.isOn() && soundInstance.getId().getPath().endsWith(".death")) {
                f *= 0.5F;
            }

            return f;
        }
    }

    public static void start(SoundInstance soundInstance) {
        if (soundInstance != null) {
            MAP.put(soundInstance, 10);
        }
    }

    public static void tick(MinecraftClient client) {
        MAP.replaceAll((soundInstance, var1x) -> var1x - 1);
        MAP.entrySet().removeIf(entry -> entry.getValue() <= 0 && !client.getSoundManager().isPlaying(entry.getKey()));
        float f = MAP.isEmpty() ? 1.0F : 0.3F;
        if (floatValue != f) {
            floatValue = f < floatValue ? Math.max(f, floatValue - 0.35F) : Math.min(f, floatValue + 0.08F);
            ((SoundManagerAccessor)client.getSoundManager()).getSoundSystem().refreshSoundVolumes(SoundCategory.MASTER);
        }
    }

    public static boolean speaking() {
        return !MAP.isEmpty();
    }
}

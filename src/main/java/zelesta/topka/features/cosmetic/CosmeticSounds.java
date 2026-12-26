package zelesta.topka.features.cosmetic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundCategory;

@Environment(EnvType.CLIENT)
public final class CosmeticSounds {
    private CosmeticSounds() {
    }

    public static void stop(SoundInstance soundInstance) {
        if (soundInstance != null) {
            MinecraftClient.getInstance().getSoundManager().stop(soundInstance);
        }
    }

    public static SoundInstance play(String text, float var1, float var2, double x, double y, double z) {
        MinecraftClient client = MinecraftClient.getInstance();
        Identifier id = CosmeticResources.id(text);
        if (client.player != null && client.getSoundManager().get(id) != null) {
            PositionedSoundInstance positionedSoundInstance = new PositionedSoundInstance(
                SoundEvent.of(id), SoundCategory.PLAYERS, var1, var2, client.player.getRandom(), x, y, z
            );
            client.getSoundManager().play(positionedSoundInstance);
            return positionedSoundInstance;
        } else {
            return null;
        }
    }

    public static SoundInstance play(String text, float var1, float var2) {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player == null
            ? null
            : play(
                text,
                var1,
                var2,
                client.player.getX(),
                client.player.getY(),
                client.player.getZ()
            );
    }

    public static boolean isPlaying(SoundInstance soundInstance) {
        return MinecraftClient.getInstance().getSoundManager().isPlaying(soundInstance);
    }
}

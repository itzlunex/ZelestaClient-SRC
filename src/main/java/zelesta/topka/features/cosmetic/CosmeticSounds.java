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

    public static void stop(SoundInstance var0) {
        if (var0 != null) {
            MinecraftClient.getInstance().getSoundManager().stop(var0);
        }
    }

    public static SoundInstance play(String var0, float var1, float var2, double var3, double var5, double var7) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        Identifier identifier = CosmeticResources.id(var0);
        if (minecraftclient.player != null && minecraftclient.getSoundManager().get(identifier) != null) {
            PositionedSoundInstance positionedsoundinstance = new PositionedSoundInstance(
                SoundEvent.of(identifier), SoundCategory.PLAYERS, var1, var2, minecraftclient.player.getRandom(), var3, var5, var7
            );
            minecraftclient.getSoundManager().play(positionedsoundinstance);
            return positionedsoundinstance;
        } else {
            return null;
        }
    }

    public static SoundInstance play(String var0, float var1, float var2) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        return minecraftclient.player == null
            ? null
            : play(
                var0,
                var1,
                var2,
                minecraftclient.player.getX(),
                minecraftclient.player.getY(),
                minecraftclient.player.getZ()
            );
    }

    public static boolean isPlaying(SoundInstance var0) {
        return MinecraftClient.getInstance().getSoundManager().isPlaying(var0);
    }
}

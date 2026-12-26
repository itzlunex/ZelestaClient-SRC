package zelesta.topka.features.module.impl.player.basefinder;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public record ChunkRect(int minX, int minZ, int maxX, int maxZ) {
    public static final double NEAR = 64.0;
    private static final double DOUBLE_VALUE = 2.0;
    private static final double DOUBLE_VALUE_2 = 2.9E7;

    public static ChunkRect here(MinecraftClient client) {
        if (client.world == null) {
            return null;
        } else {
            WorldBorder worldBorder = client.world.getWorldBorder();
            double size = worldBorder.getSize();
            return size >= 2.9E7
                ? null
                : new ChunkRect(
                    (int)Math.floor(worldBorder.getBoundWest()),
                    (int)Math.floor(worldBorder.getBoundNorth()),
                    (int)Math.ceil(worldBorder.getBoundEast()),
                    (int)Math.ceil(worldBorder.getBoundSouth())
                );
        }
    }

    public SearchedArea.Clip clip(SearchedArea.Clip clip) {
        byte b0 = 2;
        int minX = Math.max(clip.minX(), this.minX + b0);
        int minZ = Math.max(clip.minZ(), this.minZ + b0);
        int maxX = Math.min(clip.maxX(), this.maxX - 1 - b0);
        int maxZ = Math.min(clip.maxZ(), this.maxZ - 1 - b0);
        return minX <= maxX && minZ <= maxZ ? new SearchedArea.Clip(minX, minZ, maxX, maxZ) : null;
    }

    public boolean shut(int var1, int var2) {
        return this.away((double)var1 + 0.5, (double)var2 + 0.5) < 2.0;
    }

    public double away(double var1, double var3) {
        return Math.min(Math.min(var1 - (double)this.minX, (double)this.maxX - var1), Math.min(var3 - (double)this.minZ, (double)this.maxZ - var3));
    }

    public boolean near(double var1, double var3) {
        return this.away(var1, var3) < 64.0;
    }
}

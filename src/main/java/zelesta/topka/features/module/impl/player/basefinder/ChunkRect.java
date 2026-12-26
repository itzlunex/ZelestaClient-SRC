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

    public static ChunkRect here(MinecraftClient var0) {
        if (var0.world == null) {
            return null;
        } else {
            WorldBorder worldborder = var0.world.getWorldBorder();
            double d0 = worldborder.getSize();
            return d0 >= 2.9E7
                ? null
                : new ChunkRect(
                    (int)Math.floor(worldborder.getBoundWest()),
                    (int)Math.floor(worldborder.getBoundNorth()),
                    (int)Math.ceil(worldborder.getBoundEast()),
                    (int)Math.ceil(worldborder.getBoundSouth())
                );
        }
    }

    public SearchedArea.Clip clip(SearchedArea.Clip var1) {
        byte b0 = 2;
        int i = Math.max(var1.minX(), this.minX + b0);
        int j = Math.max(var1.minZ(), this.minZ + b0);
        int k = Math.min(var1.maxX(), this.maxX - 1 - b0);
        int l = Math.min(var1.maxZ(), this.maxZ - 1 - b0);
        return i <= k && j <= l ? new SearchedArea.Clip(i, j, k, l) : null;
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

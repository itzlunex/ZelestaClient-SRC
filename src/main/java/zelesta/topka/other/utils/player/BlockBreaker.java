package zelesta.topka.other.utils.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public final class BlockBreaker {
    private static Entity target;

    private BlockBreaker() {
    }

    public static void reset() {
        target = null;
    }

    public static boolean validate() {
        if (target == null) {
            return false;
        } else {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            label30:
            if (minecraftclient.player != null
                && minecraftclient.world != null
                && !target.isRemoved()
                && target.getEntityWorld() == minecraftclient.world) {
                if (target instanceof LivingEntity livingentity && !livingentity.isAlive()) {
                    break label30;
                }

                if (minecraftclient.getCameraEntity() != target) {
                    minecraftclient.setCameraEntity(target);
                }

                return false;
            }

            stop();
            return true;
        }
    }

    public static boolean start(Entity var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (var0 == null || minecraftclient.player == null || minecraftclient.world == null) {
            return false;
        } else if (var0 != minecraftclient.player && !var0.isRemoved()) {
            target = var0;
            minecraftclient.setCameraEntity(var0);
            if (minecraftclient.worldRenderer != null) {
                minecraftclient.worldRenderer.scheduleTerrainUpdate();
            }

            return true;
        } else {
            return false;
        }
    }

    public static void stop() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        target = null;
        if (minecraftclient.player != null) {
            minecraftclient.setCameraEntity(minecraftclient.player);
        }
    }

    public static Entity getTarget() {
        return target;
    }

    public static boolean isActive() {
        return target != null;
    }

    public static int loadedChunksAround(Entity var0, int var1) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (var0 != null && minecraftclient.world != null) {
            ChunkPos chunkpos = var0.getChunkPos();
            int i = 0;

            for (int j = -var1; j <= var1; j++) {
                for (int k = -var1; k <= var1; k++) {
                    if (minecraftclient.world.getChunkManager().getChunk(chunkpos.x + j, chunkpos.z + k, ChunkStatus.FULL, false)
                        != null) {
                        i++;
                    }
                }
            }

            return i;
        } else {
            return 0;
        }
    }

    public static int chunksInSquare(int var0) {
        int i = var0 * 2 + 1;
        return i * i;
    }

    public static boolean isTerrainLoaded(Entity var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (var0 != null && minecraftclient.world != null) {
            ChunkPos chunkpos = var0.getChunkPos();
            return minecraftclient.world.getChunkManager().getChunk(chunkpos.x, chunkpos.z, ChunkStatus.FULL, false) != null;
        } else {
            return false;
        }
    }
}

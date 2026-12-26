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
            MinecraftClient client = MinecraftClient.getInstance();
            label30:
            if (client.player != null
                && client.world != null
                && !target.isRemoved()
                && target.getEntityWorld() == client.world) {
                if (target instanceof LivingEntity living && !living.isAlive()) {
                    break label30;
                }

                if (client.getCameraEntity() != target) {
                    client.setCameraEntity(target);
                }

                return false;
            }

            stop();
            return true;
        }
    }

    public static boolean start(Entity target2) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (target2 == null || client.player == null || client.world == null) {
            return false;
        } else if (target2 != client.player && !target2.isRemoved()) {
            target = target2;
            client.setCameraEntity(target2);
            if (client.worldRenderer != null) {
                client.worldRenderer.scheduleTerrainUpdate();
            }

            return true;
        } else {
            return false;
        }
    }

    public static void stop() {
        MinecraftClient client = MinecraftClient.getInstance();
        target = null;
        if (client.player != null) {
            client.setCameraEntity(client.player);
        }
    }

    public static Entity getTarget() {
        return target;
    }

    public static boolean isActive() {
        return target != null;
    }

    public static int loadedChunksAround(Entity target, int var1) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (target != null && client.world != null) {
            ChunkPos chunkPos = target.getChunkPos();
            int i = 0;

            for (int j = -var1; j <= var1; j++) {
                for (int k = -var1; k <= var1; k++) {
                    if (client.world.getChunkManager().getChunk(chunkPos.x + j, chunkPos.z + k, ChunkStatus.FULL, false)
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

    public static boolean isTerrainLoaded(Entity target) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (target != null && client.world != null) {
            ChunkPos chunkPos = target.getChunkPos();
            return client.world.getChunkManager().getChunk(chunkPos.x, chunkPos.z, ChunkStatus.FULL, false) != null;
        } else {
            return false;
        }
    }
}

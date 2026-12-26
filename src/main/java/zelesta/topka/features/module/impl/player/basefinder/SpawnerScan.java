package zelesta.topka.features.module.impl.player.basefinder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;

@Environment(EnvType.CLIENT)
public final class SpawnerScan {
    private static final int INT_VALUE = 12;
    private static final int INT_VALUE_2 = 7;
    public static final int PATIENT = 60;
    private final Map<Long, SpawnerScan.All> map = new ConcurrentHashMap<>();
    private final Map<Long, Boolean> map2 = new ConcurrentHashMap<>();
    private int since2;
    private volatile int intValue2 = 60;
    private volatile int since3;

    public boolean isEmpty() {
        return this.map.isEmpty();
    }

    public List<SpawnerScan.All> of(BaseSites.Site site, SpawnerScan.Kind own) {
        List<SpawnerScan.All> list = this.all(own);
        list.removeIf(all -> !site.around((double)all.x + 0.5, (double)all.y + 0.5, (double)all.z + 0.5));
        return list;
    }

    public static SpawnerScan.Kind kind(SpawnerScan.All all, Boolean obool) {
        if (obool != null && !obool) {
            return SpawnerScan.Kind.GHOST;
        } else if (all.wild) {
            return SpawnerScan.Kind.WILD;
        } else {
            return !all.judged ? SpawnerScan.Kind.FAR : (obool == null && (all.mob.isEmpty() || all.edge) ? SpawnerScan.Kind.DOUBT : SpawnerScan.Kind.OWN);
        }
    }

    public SpawnerScan.Kind kind(SpawnerScan.All all) {
        Boolean obool = this.map2.get(all.key());
        SpawnerScan.Kind kind = kind(all, obool);
        return kind == SpawnerScan.Kind.FAR && this.since3 - all.since >= this.intValue2
            ? kind(new SpawnerScan.All(all.x, all.y, all.z, all.mob, false, all.edge, true, all.since), obool)
            : kind;
    }

    public Map<Long, BaseSites.With> with(Map<Long, BaseSites.With> map) {
        HashMap map2 = new HashMap<>(map);
        HashMap<Long, BaseSites.With> map3 = new HashMap<>();

        for (SpawnerScan.All all : this.map.values()) {
            SpawnerScan.Kind kind = this.kind(all);
            if (kind == SpawnerScan.Kind.OWN || kind == SpawnerScan.Kind.DOUBT) {
                long i = BaseSites.key(all.x >> 4, all.y >> 4, all.z >> 4);
                map3.computeIfAbsent(i, var2x -> {
                    BaseSites.With with = new BaseSites.With(map.get(var2x));
                    map2.put(var2x, with);
                    return with;
                }).add(kind == SpawnerScan.Kind.OWN ? BaseKind.SPAWNER : BaseKind.DOUBT, all.x, all.y, all.z);
            }
        }

        return map2;
    }

    public List<SpawnerScan.All> all(SpawnerScan.Kind own) {
        ArrayList list = new ArrayList();

        for (SpawnerScan.All all : this.map.values()) {
            if (this.kind(all) == own) {
                list.add(all);
            }
        }

        return list;
    }

    private static boolean isAreaLoaded(ClientWorld world, int x, int z) {
        return world.isChunkLoaded(x - 7 >> 4, z - 7 >> 4)
            && world.isChunkLoaded(x + 7 >> 4, z - 7 >> 4)
            && world.isChunkLoaded(x - 7 >> 4, z + 7 >> 4)
            && world.isChunkLoaded(x + 7 >> 4, z + 7 >> 4);
    }

    private static String spawnerEntity(MobSpawnerBlockEntity mobSpawnerBlockEntity, ClientWorld world) {
        return mobSpawnerBlockEntity.toInitialChunkDataNbt(world.getRegistryManager()).getCompoundOrEmpty("SpawnData").getCompoundOrEmpty("entity").getString("id", "").replace("minecraft:", "");
    }

    public static boolean wild(String mob, SpawnerScan.Callback_ry callback, int x, int y, int z) {
        return switch (mob) {
            case "zombie", "skeleton" -> isDungeon(callback, x, y, z);
            case "spider" -> isDungeon(callback, x, y, z) || y > 50 && countMineshaftBlocks(callback, x, y, z, false) >= 5;
            case "cave_spider" -> countMineshaftBlocks(callback, x, y, z, true) >= 5;
            case "silverfish" -> isStronghold(callback, x, y, z);
            case "" -> isDungeon(callback, x, y, z) || countMineshaftBlocks(callback, x, y, z, false) >= 5 || isStronghold(callback, x, y, z);
            default -> false;
        };
    }

    public void bare(int x, int y, int z, ChunkRect chunkRect) {
        this.map
            .computeIfAbsent(
                BlockPos.asLong(x, y, z),
                var5 -> new SpawnerScan.All(
                        x, y, z, "", false, chunkRect != null && chunkRect.near((double)x + 0.5, (double)z + 0.5), false, this.since3
                    )
            );
    }

    private static int countMineshaftBlocks(SpawnerScan.Callback_ry callback, int x, int y, int z, boolean var4) {
        int i = 0;

        for (int j = -1; j <= 2; j++) {
            for (int k = -5; k <= 5; k++) {
                for (int l = -5; l <= 5; l++) {
                    String s = callback.at(x + l, y + j, z + k);
                    i += !s.equals("cobweb") && (!var4 || !s.equals("rail") && !s.endsWith("_planks") && !s.endsWith("_fence")) ? 0 : 1;
                }
            }
        }

        return i;
    }

    private static boolean isStronghold(SpawnerScan.Callback_ry callback, int x, int y, int z) {
        int i = 0;
        int j = 0;
        int k = 0;

        for (int l = -3; l <= 3; l++) {
            for (int i1 = -7; i1 <= 7; i1++) {
                for (int j1 = -7; j1 <= 7; j1++) {
                    String s = callback.at(x + j1, y + l, z + i1);
                    i += s.equals("end_portal_frame") ? 1 : 0;
                    if (s.contains("stone_brick") && !s.contains("blackstone")) {
                        j++;
                        k += !s.startsWith("mossy") && !s.startsWith("cracked") && !s.startsWith("infested") ? 0 : 1;
                    }
                }
            }
        }

        return i >= 3 || j >= 24 && k * 6 > j;
    }

    private static boolean isDungeon(SpawnerScan.Callback_ry callback, int x, int y, int z) {
        int i = 0;
        int j = 0;

        for (int k = -2; k <= 2; k++) {
            for (int l = -2; l <= 2; l++) {
                String s = callback.at(x + l, y - 1, z + k);
                i += s.equals("mossy_cobblestone") ? 1 : 0;
                j += s.equals("cobblestone") ? 1 : 0;
            }
        }

        if (i >= 5 && i + j >= 11) {
            return true;
        } else {
            int j2 = 0;

            for (int k2 = 0; k2 < 4; k2++) {
                boolean flag = false;

                for (int i1 = 3; i1 <= 4; i1++) {
                    int j1 = 0;

                    for (int k1 = 0; k1 < 15; k1++) {
                        int l1 = k1 % 5 - 2;
                        int i2 = k2 % 2 == 0 ? i1 : -i1;
                        String s1 = callback.at(k2 < 2 ? x + i2 : x + l1, y + k1 / 5, k2 < 2 ? z + l1 : z + i2);
                        j1 += !s1.equals("cobblestone") && !s1.equals("mossy_cobblestone") ? 0 : 1;
                    }

                    flag |= j1 >= 9;
                }

                j2 += flag ? 1 : 0;
            }

            if (j2 < 3 && j2 != 0) {
                int l2 = 0;

                for (int i3 = 0; i3 < 75; i3++) {
                    l2 += callback.at(x + i3 % 5 - 2, y + i3 / 25, z + i3 / 5 % 5 - 2).equals("cave_air") ? 1 : 0;
                }

                return i >= 3 && i >= j || j2 == 2 && l2 >= 45;
            } else {
                return j2 > 0;
            }
        }
    }

    public void touched(SpawnerScan.All all, boolean isOf) {
        this.map2.put(all.key(), isOf);
    }

    public void patience(int var1) {
        this.intValue2 = var1;
    }

    public static boolean worldly(String mob) {
        return switch (mob) {
            case "zombie", "skeleton", "spider", "cave_spider", "silverfish", "" -> true;
            default -> false;
        };
    }

    public void look(ClientWorld world, Vec3d entityPos, double sure, ChunkRect chunkRect) {
        boolean flag = this.since2++ % 4 == 0;
        this.since3 = this.since2;
        int i = (int)Math.floor(entityPos.x) >> 4;
        int j = (int)Math.floor(entityPos.z) >> 4;
        int k = flag ? 12 : 3;
        SpawnerScan.Callback_ry callback = (var1xx, var2x, var3x) -> Registries.BLOCK
                .getId(world.getBlockState(new BlockPos(var1xx, var2x, var3x)).getBlock())
                .getPath();

        for (int l = -k; l <= k; l++) {
            for (int i1 = -k; i1 <= k; i1++) {
                WorldChunk worldChunk = world.getChunkManager().getWorldChunk(i + l, j + i1, false);
                if (worldChunk != null && !worldChunk.isEmpty()) {
                    for (BlockEntity blockEntity : worldChunk.getBlockEntities().values()) {
                        BlockPos pos = blockEntity.getPos();
                        if (blockEntity instanceof MobSpawnerBlockEntity) {
                            MobSpawnerBlockEntity mobSpawnerBlockEntity = (MobSpawnerBlockEntity)blockEntity;
                            if (world.getBlockState(pos).isOf(Blocks.SPAWNER)
                                && (pos.getY() <= 0 || isAreaLoaded(world, pos.getX(), pos.getZ()))) {
                                String mob = spawnerEntity(mobSpawnerBlockEntity, world);
                                SpawnerScan.All all = this.map.get(pos.asLong());
                                if (all == null || !all.mob.equals(mob)) {
                                    this.map
                                        .put(
                                            pos.asLong(),
                                            new SpawnerScan.All(
                                                pos.getX(),
                                                pos.getY(),
                                                pos.getZ(),
                                                mob,
                                                wild(mob, callback, pos.getX(), pos.getY(), pos.getZ()),
                                                chunkRect != null && chunkRect.near((double)pos.getX() + 0.5, (double)pos.getZ() + 0.5),
                                                pos.getY() > 0 || !worldly(mob),
                                                all == null ? this.since3 : all.since
                                            )
                                        );
                                }
                            }
                        }
                    }
                }
            }
        }

        for (SpawnerScan.All all : List.copyOf(this.map.values())) {
            double d0 = all.away(entityPos);
            boolean flag1 = (all.y > 0 || d0 <= sure) && isAreaLoaded(world, all.x, all.z);
            if (flag1 && !world.getBlockState(new BlockPos(all.x, all.y, all.z)).isOf(Blocks.SPAWNER)) {
                this.map.remove(all.key());
            } else {
                boolean wild = all.wild
                    || (flag || d0 < 48.0) && wild(all.mob, callback, all.x, all.y, all.z);
                boolean edge = chunkRect != null && chunkRect.near((double)all.x + 0.5, (double)all.z + 0.5);
                boolean judged = all.judged || flag1;
                if (wild != all.wild || edge != all.edge || judged != all.judged) {
                    this.map
                        .put(
                            all.key(),
                            new SpawnerScan.All(
                                all.x, all.y, all.z, all.mob, wild, edge, judged, all.since
                            )
                        );
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static record All(int x, int y, int z, String mob, boolean wild, boolean edge, boolean judged, int since) {
        public long key() {
            return BlockPos.asLong(this.x, this.y, this.z);
        }

        public double away(Vec3d entityPos) {
            return Math.sqrt(entityPos.squaredDistanceTo((double)this.x + 0.5, (double)this.y + 0.5, (double)this.z + 0.5));
        }
    }

    @Environment(EnvType.CLIENT)
    public interface Callback_ry {
        String at(int var1, int var2, int var3);
    }

    @Environment(EnvType.CLIENT)
    public static enum Kind {
        OWN,
        WILD,
        DOUBT,
        FAR,
        GHOST;
    }
}

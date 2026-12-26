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
    private int intValue;
    private volatile int intValue2 = 60;
    private volatile int intValue3;

    public boolean isEmpty() {
        return this.map.isEmpty();
    }

    public List<SpawnerScan.All> of(BaseSites.Site var1, SpawnerScan.Kind var2) {
        List<SpawnerScan.All> list = this.all(var2);
        list.removeIf(var1xx -> !var1.around((double)var1xx.x + 0.5, (double)var1xx.y + 0.5, (double)var1xx.z + 0.5));
        return list;
    }

    public static SpawnerScan.Kind kind(SpawnerScan.All var0, Boolean var1) {
        if (var1 != null && !var1) {
            return SpawnerScan.Kind.GHOST;
        } else if (var0.wild) {
            return SpawnerScan.Kind.WILD;
        } else {
            return !var0.judged ? SpawnerScan.Kind.FAR : (var1 == null && (var0.mob.isEmpty() || var0.edge) ? SpawnerScan.Kind.DOUBT : SpawnerScan.Kind.OWN);
        }
    }

    public SpawnerScan.Kind kind(SpawnerScan.All var1) {
        Boolean obool = this.map2.get(var1.key());
        SpawnerScan.Kind spawnerscan$kind = kind(var1, obool);
        return spawnerscan$kind == SpawnerScan.Kind.FAR && this.intValue3 - var1.since >= this.intValue2
            ? kind(new SpawnerScan.All(var1.x, var1.y, var1.z, var1.mob, false, var1.edge, true, var1.since), obool)
            : spawnerscan$kind;
    }

    public Map<Long, BaseSites.With> with(Map<Long, BaseSites.With> var1) {
        HashMap hashmap = new HashMap<>(var1);
        HashMap<Long, BaseSites.With> hashmap1 = new HashMap<>();

        for (SpawnerScan.All spawnerscan$all : this.map.values()) {
            SpawnerScan.Kind spawnerscan$kind = this.kind(spawnerscan$all);
            if (spawnerscan$kind == SpawnerScan.Kind.OWN || spawnerscan$kind == SpawnerScan.Kind.DOUBT) {
                long i = BaseSites.key(spawnerscan$all.x >> 4, spawnerscan$all.y >> 4, spawnerscan$all.z >> 4);
                hashmap1.computeIfAbsent(i, var2x -> {
                    BaseSites.With basesites$with = new BaseSites.With(var1.get(var2x));
                    hashmap.put(var2x, basesites$with);
                    return basesites$with;
                }).add(spawnerscan$kind == SpawnerScan.Kind.OWN ? BaseKind.SPAWNER : BaseKind.DOUBT, spawnerscan$all.x, spawnerscan$all.y, spawnerscan$all.z);
            }
        }

        return hashmap;
    }

    public List<SpawnerScan.All> all(SpawnerScan.Kind var1) {
        ArrayList arraylist = new ArrayList();

        for (SpawnerScan.All spawnerscan$all : this.map.values()) {
            if (this.kind(spawnerscan$all) == var1) {
                arraylist.add(spawnerscan$all);
            }
        }

        return arraylist;
    }

    private static boolean priv_ahe(ClientWorld var0, int var1, int var2) {
        return var0.isChunkLoaded(var1 - 7 >> 4, var2 - 7 >> 4)
            && var0.isChunkLoaded(var1 + 7 >> 4, var2 - 7 >> 4)
            && var0.isChunkLoaded(var1 - 7 >> 4, var2 + 7 >> 4)
            && var0.isChunkLoaded(var1 + 7 >> 4, var2 + 7 >> 4);
    }

    private static String priv_bhe(MobSpawnerBlockEntity var0, ClientWorld var1) {
        return var0.toInitialChunkDataNbt(var1.getRegistryManager()).getCompoundOrEmpty("SpawnData").getCompoundOrEmpty("entity").getString("id", "").replace("minecraft:", "");
    }

    public static boolean wild(String var0, SpawnerScan.Callback_ry var1, int var2, int var3, int var4) {
        return switch (var0) {
            case "zombie", "skeleton" -> priv_the(var1, var2, var3, var4);
            case "spider" -> priv_the(var1, var2, var3, var4) || var3 > 50 && priv_che(var1, var2, var3, var4, false) >= 5;
            case "cave_spider" -> priv_che(var1, var2, var3, var4, true) >= 5;
            case "silverfish" -> priv_jhe(var1, var2, var3, var4);
            case "" -> priv_the(var1, var2, var3, var4) || priv_che(var1, var2, var3, var4, false) >= 5 || priv_jhe(var1, var2, var3, var4);
            default -> false;
        };
    }

    public void bare(int var1, int var2, int var3, ChunkRect var4) {
        this.map
            .computeIfAbsent(
                BlockPos.asLong(var1, var2, var3),
                var5 -> new SpawnerScan.All(
                        var1, var2, var3, "", false, var4 != null && var4.near((double)var1 + 0.5, (double)var3 + 0.5), false, this.intValue3
                    )
            );
    }

    private static int priv_che(SpawnerScan.Callback_ry var0, int var1, int var2, int var3, boolean var4) {
        int i = 0;

        for (int j = -1; j <= 2; j++) {
            for (int k = -5; k <= 5; k++) {
                for (int l = -5; l <= 5; l++) {
                    String s = var0.at(var1 + l, var2 + j, var3 + k);
                    i += !s.equals("cobweb") && (!var4 || !s.equals("rail") && !s.endsWith("_planks") && !s.endsWith("_fence")) ? 0 : 1;
                }
            }
        }

        return i;
    }

    private static boolean priv_jhe(SpawnerScan.Callback_ry var0, int var1, int var2, int var3) {
        int i = 0;
        int j = 0;
        int k = 0;

        for (int l = -3; l <= 3; l++) {
            for (int i1 = -7; i1 <= 7; i1++) {
                for (int j1 = -7; j1 <= 7; j1++) {
                    String s = var0.at(var1 + j1, var2 + l, var3 + i1);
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

    private static boolean priv_the(SpawnerScan.Callback_ry var0, int var1, int var2, int var3) {
        int i = 0;
        int j = 0;

        for (int k = -2; k <= 2; k++) {
            for (int l = -2; l <= 2; l++) {
                String s = var0.at(var1 + l, var2 - 1, var3 + k);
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
                        String s1 = var0.at(k2 < 2 ? var1 + i2 : var1 + l1, var2 + k1 / 5, k2 < 2 ? var3 + l1 : var3 + i2);
                        j1 += !s1.equals("cobblestone") && !s1.equals("mossy_cobblestone") ? 0 : 1;
                    }

                    flag |= j1 >= 9;
                }

                j2 += flag ? 1 : 0;
            }

            if (j2 < 3 && j2 != 0) {
                int l2 = 0;

                for (int i3 = 0; i3 < 75; i3++) {
                    l2 += var0.at(var1 + i3 % 5 - 2, var2 + i3 / 25, var3 + i3 / 5 % 5 - 2).equals("cave_air") ? 1 : 0;
                }

                return i >= 3 && i >= j || j2 == 2 && l2 >= 45;
            } else {
                return j2 > 0;
            }
        }
    }

    public void touched(SpawnerScan.All var1, boolean var2) {
        this.map2.put(var1.key(), var2);
    }

    public void patience(int var1) {
        this.intValue2 = var1;
    }

    public static boolean worldly(String var0) {
        return switch (var0) {
            case "zombie", "skeleton", "spider", "cave_spider", "silverfish", "" -> true;
            default -> false;
        };
    }

    public void look(ClientWorld var1, Vec3d var2, double var3, ChunkRect var5) {
        boolean flag = this.intValue++ % 4 == 0;
        this.intValue3 = this.intValue;
        int i = (int)Math.floor(var2.x) >> 4;
        int j = (int)Math.floor(var2.z) >> 4;
        int k = flag ? 12 : 3;
        SpawnerScan.Callback_ry spawnerscan$callback_ry = (var1xx, var2x, var3x) -> Registries.BLOCK
                .getId(var1.getBlockState(new BlockPos(var1xx, var2x, var3x)).getBlock())
                .getPath();

        for (int l = -k; l <= k; l++) {
            for (int i1 = -k; i1 <= k; i1++) {
                WorldChunk worldchunk = var1.getChunkManager().getWorldChunk(i + l, j + i1, false);
                if (worldchunk != null && !worldchunk.isEmpty()) {
                    for (BlockEntity blockentity : worldchunk.getBlockEntities().values()) {
                        BlockPos blockpos = blockentity.getPos();
                        if (blockentity instanceof MobSpawnerBlockEntity) {
                            MobSpawnerBlockEntity mobspawnerblockentity = (MobSpawnerBlockEntity)blockentity;
                            if (var1.getBlockState(blockpos).isOf(Blocks.SPAWNER)
                                && (blockpos.getY() <= 0 || priv_ahe(var1, blockpos.getX(), blockpos.getZ()))) {
                                String s = priv_bhe(mobspawnerblockentity, var1);
                                SpawnerScan.All spawnerscan$all = this.map.get(blockpos.asLong());
                                if (spawnerscan$all == null || !spawnerscan$all.mob.equals(s)) {
                                    this.map
                                        .put(
                                            blockpos.asLong(),
                                            new SpawnerScan.All(
                                                blockpos.getX(),
                                                blockpos.getY(),
                                                blockpos.getZ(),
                                                s,
                                                wild(s, spawnerscan$callback_ry, blockpos.getX(), blockpos.getY(), blockpos.getZ()),
                                                var5 != null && var5.near((double)blockpos.getX() + 0.5, (double)blockpos.getZ() + 0.5),
                                                blockpos.getY() > 0 || !worldly(s),
                                                spawnerscan$all == null ? this.intValue3 : spawnerscan$all.since
                                            )
                                        );
                                }
                            }
                        }
                    }
                }
            }
        }

        for (SpawnerScan.All spawnerscan$all1 : List.copyOf(this.map.values())) {
            double d0 = spawnerscan$all1.away(var2);
            boolean flag1 = (spawnerscan$all1.y > 0 || d0 <= var3) && priv_ahe(var1, spawnerscan$all1.x, spawnerscan$all1.z);
            if (flag1 && !var1.getBlockState(new BlockPos(spawnerscan$all1.x, spawnerscan$all1.y, spawnerscan$all1.z)).isOf(Blocks.SPAWNER)) {
                this.map.remove(spawnerscan$all1.key());
            } else {
                boolean flag2 = spawnerscan$all1.wild
                    || (flag || d0 < 48.0) && wild(spawnerscan$all1.mob, spawnerscan$callback_ry, spawnerscan$all1.x, spawnerscan$all1.y, spawnerscan$all1.z);
                boolean flag3 = var5 != null && var5.near((double)spawnerscan$all1.x + 0.5, (double)spawnerscan$all1.z + 0.5);
                boolean flag4 = spawnerscan$all1.judged || flag1;
                if (flag2 != spawnerscan$all1.wild || flag3 != spawnerscan$all1.edge || flag4 != spawnerscan$all1.judged) {
                    this.map
                        .put(
                            spawnerscan$all1.key(),
                            new SpawnerScan.All(
                                spawnerscan$all1.x, spawnerscan$all1.y, spawnerscan$all1.z, spawnerscan$all1.mob, flag2, flag3, flag4, spawnerscan$all1.since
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

        public double away(Vec3d var1) {
            return Math.sqrt(var1.squaredDistanceTo((double)this.x + 0.5, (double)this.y + 0.5, (double)this.z + 0.5));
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

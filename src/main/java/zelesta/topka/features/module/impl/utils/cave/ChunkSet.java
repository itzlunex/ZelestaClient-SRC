package zelesta.topka.features.module.impl.utils.cave;

import it.unimi.dsi.fastutil.longs.Long2LongLinkedOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.impl.player.basefinder.BaseSites;

@Environment(EnvType.CLIENT)
public final class ChunkSet {
    private static final int INT_VALUE = 120000;
    private final Long2LongLinkedOpenHashMap long2LongLinkedOpenHashMap = new Long2LongLinkedOpenHashMap();
    private String text = "";

    public void add(ChunkSet.Data_ri var1) {
        if (var1.cubes != 0L) {
            long i = BaseSites.key(var1.x, var1.layer, var1.z);
            this.long2LongLinkedOpenHashMap.putAndMoveToLast(i, this.long2LongLinkedOpenHashMap.get(i) | var1.cubes);
            if (this.long2LongLinkedOpenHashMap.size() > 120000) {
                this.long2LongLinkedOpenHashMap.removeFirstLong();
            }
        }
    }

    public static long bit(int var0, int var1, int var2) {
        return 1L << var1 * 16 + var2 * 4 + var0;
    }

    public boolean complete(int var1, int var2, int var3) {
        return this.long2LongLinkedOpenHashMap.get(BaseSites.key(var1, var2, var3)) == -1L;
    }

    public boolean has(int var1, int var2, int var3) {
        long i = this.long2LongLinkedOpenHashMap.get(BaseSites.key(var1 >> 2, var2, var3 >> 2));
        long j = 281479271743489L * bit(var1 & 3, 0, var3 & 3);
        return (i & j) == j;
    }

    public void world(String var1) {
        if (!var1.equals(this.text)) {
            this.text = var1;
            this.long2LongLinkedOpenHashMap.clear();
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Data_ri(int x, int layer, int z, long cubes) {
    }
}

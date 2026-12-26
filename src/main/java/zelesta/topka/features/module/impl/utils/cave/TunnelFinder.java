package zelesta.topka.features.module.impl.utils.cave;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class TunnelFinder {
    private static final int INT_VALUE = 40;
    private static final int INT_VALUE_2 = 400000;
    private static final int INT_VALUE_3 = 16;
    private int[] intValues = new int[16384];

    public List<TunnelFinder.Room> find(OpenSpace openSpace, List<TunnelStretches.Tunnel> list) {
        ArrayList list2 = new ArrayList();
        if (openSpace.compared && openSpace.dugBlocks >= 40 && openSpace.dugBlocks <= 400000) {
            long[] along = openSpace.closedIn(openSpace.dug);
            int wide = openSpace.wide;

            for (TunnelStretches.Tunnel tunnel : list) {
                for (int j : tunnel.light()) {
                    int k = j & 511;
                    int l = j >> 9 & 511;
                    int i1 = j >> 18;

                    for (int j1 = -1; j1 <= 2; j1++) {
                        for (int k1 = -1; k1 <= 2; k1++) {
                            if (k + k1 >= 0 && l + j1 >= 0 && k + k1 < wide && l + j1 < wide) {
                                for (int l1 = 0; l1 <= 1; l1++) {
                                    if (i1 + l1 < 128) {
                                        along[openSpace.index(k + k1, l + j1) + (i1 + l1 >> 6)] &= ~(1L << i1 + l1);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            for (int i2 = 0; i2 < along.length; i2++) {
                while (along[i2] != 0L) {
                    int j2 = Long.numberOfTrailingZeros(along[i2]) + ((i2 & 1) << 6);
                    int k2 = i2 >> 1;
                    TunnelFinder.Room room = this.measureRoom(openSpace, along, k2 % wide, j2, k2 / wide);
                    if (room != null) {
                        list2.add(room);
                    }
                }
            }

            return list2;
        } else {
            return list2;
        }
    }

    private TunnelFinder.Room measureRoom(OpenSpace openSpace, long[] var2, int var3, int var4, int var5) {
        int wide = openSpace.wide;
        int blocks = 0;
        this.intValues[blocks++] = var5 * wide + var3 << 7 | var4;
        var2[openSpace.index(var3, var5) + (var4 >> 6)] &= ~(1L << var4);
        int k = 0;
        int l = 0;
        int i1 = 0;
        int j1 = 0;
        int k1 = 0;
        int l1 = var3;
        int i2 = var3;
        int j2 = var4;
        int k2 = var4;
        int l2 = var5;
        int i3 = var5;
        long j3 = 0L;
        long k3 = 0L;
        long l3 = 0L;

        for (int i4 = 0; i4 < blocks; i4++) {
            int j4 = this.intValues[i4];
            int k4 = j4 & 127;
            int l4 = j4 >> 7;
            int i5 = l4 % wide;
            int j5 = l4 / wide;
            l1 = Math.min(l1, i5);
            i2 = Math.max(i2, i5);
            j2 = Math.min(j2, k4);
            k2 = Math.max(k2, k4);
            l2 = Math.min(l2, j5);
            i3 = Math.max(i3, j5);
            j3 += (long)i5;
            k3 += (long)k4;
            l3 += (long)j5;
            if (OpenSpace.bit(openSpace.shaft, l4 * 2, k4)) {
                l++;
            }

            if (openSpace.veiled && openSpace.bare(i5, k4, j5)) {
                k1++;
            }

            for (int k5 = 0; k5 < 6; k5++) {
                int l5 = i5 + (k5 == 0 ? -1 : (k5 == 1 ? 1 : 0));
                int i6 = k4 + (k5 == 2 ? -1 : (k5 == 3 ? 1 : 0));
                int j6 = j5 + (k5 == 4 ? -1 : (k5 == 5 ? 1 : 0));
                if (l5 >= 0 && j6 >= 0 && i6 >= 0 && l5 < wide && j6 < wide && i6 < 128) {
                    int k6 = openSpace.index(l5, j6) + (i6 >> 6);
                    long l6 = 1L << i6;
                    if ((var2[k6] & l6) != 0L) {
                        var2[k6] &= ~l6;
                        if (blocks == this.intValues.length) {
                            this.intValues = Arrays.copyOf(this.intValues, blocks * 2);
                        }

                        this.intValues[blocks++] = j6 * wide + l5 << 7 | i6;
                    } else if ((openSpace.solid[k6] & l6) != 0L) {
                        k++;
                        l += (openSpace.shaft[k6] & l6) != 0L ? 1 : 0;
                        i1 += (openSpace.hall[k6] & l6) != 0L ? 1 : 0;
                    } else if ((openSpace.lava[k6] & l6) != 0L) {
                        k++;
                        j1++;
                    }
                }
            }
        }

        if (blocks >= 40 && k2 != j2 && (!openSpace.veiled || blocks - k1 >= 16) && !natural(blocks, k, l, i1, j1)) {
            Arrays.sort(this.intValues, 0, blocks);
            return new TunnelFinder.Room(
                (double)openSpace.originX + (double)j3 / (double)blocks + 0.5,
                (double)openSpace.base + (double)k3 / (double)blocks + 0.5,
                (double)openSpace.originZ + (double)l3 / (double)blocks + 0.5,
                blocks,
                i2 - l1 + 1,
                i3 - l2 + 1,
                k2 - j2 + 1,
                openSpace.base + j2,
                this.toPackedArray(wide, blocks)
            );
        } else {
            return null;
        }
    }

    public static boolean natural(int blocks, int var1, int var2, int var3, int var4) {
        if (var1 == 0) {
            return true;
        } else {
            double d0 = (double)var1;
            return (double)var2 / d0 > 0.02 && (double)var2 / d0 < 0.45 || (double)var3 / d0 > 0.05 || (double)var4 / d0 > 0.06 && blocks < 900;
        }
    }

    private int[] toPackedArray(int wide, int blocks) {
        IntOpenHashSet intOpenHashSet = new IntOpenHashSet();

        for (int i = 0; i < blocks; i++) {
            int j = this.intValues[i];
            int k = j & 127;
            int l = j >> 7;
            intOpenHashSet.add(l % wide & -2 | (l / wide & -2) << 9 | (k & -2) << 18);
        }

        return intOpenHashSet.toIntArray();
    }

    @Environment(EnvType.CLIENT)
    public static record Room(double x, double y, double z, int blocks, int width, int depth, int height, int floorY, int[] light) {
    }
}

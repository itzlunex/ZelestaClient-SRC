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

    public List<TunnelFinder.Room> find(OpenSpace var1, List<TunnelStretches.Tunnel> var2) {
        ArrayList arraylist = new ArrayList();
        if (var1.compared && var1.dugBlocks >= 40 && var1.dugBlocks <= 400000) {
            long[] along = var1.closedIn(var1.dug);
            int i = var1.wide;

            for (TunnelStretches.Tunnel tunnelstretches$tunnel : var2) {
                for (int j : tunnelstretches$tunnel.light()) {
                    int k = j & 511;
                    int l = j >> 9 & 511;
                    int i1 = j >> 18;

                    for (int j1 = -1; j1 <= 2; j1++) {
                        for (int k1 = -1; k1 <= 2; k1++) {
                            if (k + k1 >= 0 && l + j1 >= 0 && k + k1 < i && l + j1 < i) {
                                for (int l1 = 0; l1 <= 1; l1++) {
                                    if (i1 + l1 < 128) {
                                        along[var1.index(k + k1, l + j1) + (i1 + l1 >> 6)] &= ~(1L << i1 + l1);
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
                    TunnelFinder.Room tunnelfinder$room = this.priv_bbnl(var1, along, k2 % i, j2, k2 / i);
                    if (tunnelfinder$room != null) {
                        arraylist.add(tunnelfinder$room);
                    }
                }
            }

            return arraylist;
        } else {
            return arraylist;
        }
    }

    private TunnelFinder.Room priv_bbnl(OpenSpace var1, long[] var2, int var3, int var4, int var5) {
        int i = var1.wide;
        int j = 0;
        this.intValues[j++] = var5 * i + var3 << 7 | var4;
        var2[var1.index(var3, var5) + (var4 >> 6)] &= ~(1L << var4);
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

        for (int i4 = 0; i4 < j; i4++) {
            int j4 = this.intValues[i4];
            int k4 = j4 & 127;
            int l4 = j4 >> 7;
            int i5 = l4 % i;
            int j5 = l4 / i;
            l1 = Math.min(l1, i5);
            i2 = Math.max(i2, i5);
            j2 = Math.min(j2, k4);
            k2 = Math.max(k2, k4);
            l2 = Math.min(l2, j5);
            i3 = Math.max(i3, j5);
            j3 += (long)i5;
            k3 += (long)k4;
            l3 += (long)j5;
            if (OpenSpace.bit(var1.shaft, l4 * 2, k4)) {
                l++;
            }

            if (var1.veiled && var1.bare(i5, k4, j5)) {
                k1++;
            }

            for (int k5 = 0; k5 < 6; k5++) {
                int l5 = i5 + (k5 == 0 ? -1 : (k5 == 1 ? 1 : 0));
                int i6 = k4 + (k5 == 2 ? -1 : (k5 == 3 ? 1 : 0));
                int j6 = j5 + (k5 == 4 ? -1 : (k5 == 5 ? 1 : 0));
                if (l5 >= 0 && j6 >= 0 && i6 >= 0 && l5 < i && j6 < i && i6 < 128) {
                    int k6 = var1.index(l5, j6) + (i6 >> 6);
                    long l6 = 1L << i6;
                    if ((var2[k6] & l6) != 0L) {
                        var2[k6] &= ~l6;
                        if (j == this.intValues.length) {
                            this.intValues = Arrays.copyOf(this.intValues, j * 2);
                        }

                        this.intValues[j++] = j6 * i + l5 << 7 | i6;
                    } else if ((var1.solid[k6] & l6) != 0L) {
                        k++;
                        l += (var1.shaft[k6] & l6) != 0L ? 1 : 0;
                        i1 += (var1.hall[k6] & l6) != 0L ? 1 : 0;
                    } else if ((var1.lava[k6] & l6) != 0L) {
                        k++;
                        j1++;
                    }
                }
            }
        }

        if (j >= 40 && k2 != j2 && (!var1.veiled || j - k1 >= 16) && !natural(j, k, l, i1, j1)) {
            Arrays.sort(this.intValues, 0, j);
            return new TunnelFinder.Room(
                (double)var1.originX + (double)j3 / (double)j + 0.5,
                (double)var1.base + (double)k3 / (double)j + 0.5,
                (double)var1.originZ + (double)l3 / (double)j + 0.5,
                j,
                i2 - l1 + 1,
                i3 - l2 + 1,
                k2 - j2 + 1,
                var1.base + j2,
                this.priv_anm(i, j)
            );
        } else {
            return null;
        }
    }

    public static boolean natural(int var0, int var1, int var2, int var3, int var4) {
        if (var1 == 0) {
            return true;
        } else {
            double d0 = (double)var1;
            return (double)var2 / d0 > 0.02 && (double)var2 / d0 < 0.45 || (double)var3 / d0 > 0.05 || (double)var4 / d0 > 0.06 && var0 < 900;
        }
    }

    private int[] priv_anm(int var1, int var2) {
        IntOpenHashSet intopenhashset = new IntOpenHashSet();

        for (int i = 0; i < var2; i++) {
            int j = this.intValues[i];
            int k = j & 127;
            int l = j >> 7;
            intopenhashset.add(l % var1 & -2 | (l / var1 & -2) << 9 | (k & -2) << 18);
        }

        return intopenhashset.toIntArray();
    }

    @Environment(EnvType.CLIENT)
    public static record Room(double x, double y, double z, int blocks, int width, int depth, int height, int floorY, int[] light) {
    }
}

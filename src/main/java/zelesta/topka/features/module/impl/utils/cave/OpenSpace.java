package zelesta.topka.features.module.impl.utils.cave;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class OpenSpace {
    public final int radius;
    public final int wide;
    public final long[] open;
    public final long[] solid;
    public final long[] dug;
    public final long[] lava;
    public final long[] shaft;
    public final long[] hall;
    public int originX;
    public int originZ;
    public int base;
    public boolean compared;
    public int dugBlocks;
    private final int[] intValues;
    private final int[] intValues2;
    private final int intValue;
    public boolean veiled;
    private static final int INT_VALUE = 16;

    public int index(int var1, int var2) {
        return (var2 * this.wide + var1) * 2;
    }

    public OpenSpace(int radius) {
        this.radius = radius;
        this.wide = 2 * radius + 1 << 4;
        int i = this.wide * this.wide * 2;
        this.open = new long[i];
        this.solid = new long[i];
        this.dug = new long[i];
        this.lava = new long[i];
        this.shaft = new long[i];
        this.hall = new long[i];
        this.intValue = this.wide >> 2;
        this.intValues = new int[this.intValue * this.intValue];
        this.intValues2 = new int[this.intValue * this.intValue];
    }

    public void load(OpenSpace.Callback_rl callback, int cx, int cz, boolean compared) {
        this.originX = cx - this.radius << 4;
        this.originZ = cz - this.radius << 4;
        this.compared = compared;
        this.dugBlocks = 0;
        boolean veiled = false;

        for (int i = 0; i <= 2 * this.radius; i++) {
            for (int j = 0; j <= 2 * this.radius; j++) {
                CaveLabels caveLabels = callback.server(cx - this.radius + j, cz - this.radius + i);
                CaveLabels caveLabels2 = compared && caveLabels != null ? callback.seed(caveLabels.cx, caveLabels.cz) : null;
                if (caveLabels != null) {
                    this.base = caveLabels.base;
                }

                veiled |= this.matchesSky(caveLabels, caveLabels2, j << 2, i << 2);

                for (int k = 0; k < 256; k++) {
                    int l = caveLabels == null ? 0 : (caveLabels2 == null ? caveLabels.cover[k] : Math.min(caveLabels.cover[k], caveLabels2.cover[k]));
                    int i1 = (((i << 4) + (k >> 4)) * this.wide + (j << 4) + (k & 15)) * 2;

                    for (int j1 = 0; j1 < 2; i1++) {
                        if (caveLabels != null && (!compared || caveLabels2 != null)) {
                            int k1 = (k << 1) + j1;
                            long l1 = ~caveLabels.hiddenMask(j1);
                            long i2 = CaveLabels.under(l, j1) & l1;
                            this.open[i1] = (caveLabels.air[k1] | caveLabels.water[k1]) & i2;
                            this.solid[i1] = ~caveLabels.any(k, j1) & l1;
                            this.lava[i1] = caveLabels.lava[k1];
                            this.shaft[i1] = caveLabels.shaft[k1];
                            this.hall[i1] = caveLabels.hall[k1];
                            long j2 = caveLabels2 == null ? 0L : caveLabels.air[k1] & i2 & ~caveLabels2.any(k, j1) & ~caveLabels.hall[k1];
                            this.dug[i1] = j2;
                            this.dugBlocks = this.dugBlocks + Long.bitCount(j2);
                        } else {
                            this.open[i1] = this.solid[i1] = this.dug[i1] = this.lava[i1] = this.shaft[i1] = this.hall[i1] = 0L;
                        }

                        j1++;
                    }
                }
            }
        }

        this.veiled = veiled;
        if (veiled) {
            this.propagateReachable();
        }
    }

    public boolean is(long[] solid, int var2, int var3, int var4) {
        return var2 >= 0 && var4 >= 0 && var2 < this.wide && var4 < this.wide && bit(solid, this.index(var2, var4), var3);
    }

    public static boolean bit(long[] solid, int var1, int var2) {
        return var2 >= 0 && var2 < 128 && (solid[var1 + (var2 >> 6)] >>> var2 & 1L) != 0L;
    }

    private static boolean isMostlyOpen(CaveLabels caveLabels, int var1) {
        long i = 65535L << ((var1 & 3) << 4);
        int j = 0;

        for (int b0 = 0; b0 < 256; b0 = (byte)(b0 + 5)) {
            j += 16 - Long.bitCount(caveLabels.any(b0, var1 >> 2) & i);
        }

        return j > 80;
    }

    private void propagateReachable() {
        boolean flag = true;

        while (flag) {
            flag = false;

            for (int i = 0; i < this.intValues2.length; i++) {
                flag |= this.spreadCell(i);
            }

            for (int i1 = this.intValues2.length - 1; i1 >= 0; i1--) {
                flag |= this.spreadCell(i1);
            }
        }

        this.dugBlocks = 0;

        for (int j1 = 0; j1 < this.wide * this.wide; j1++) {
            int j = this.intValues2[(j1 / this.wide >> 2) * this.intValue + (j1 % this.wide >> 2)];
            long k = ~expandMask(j & 65535);
            long l = ~expandMask(j >>> 16);
            this.open[j1 * 2] = this.open[j1 * 2] & k;
            this.open[j1 * 2 + 1] = this.open[j1 * 2 + 1] & l;
            this.dug[j1 * 2] = this.dug[j1 * 2] & k;
            this.dug[j1 * 2 + 1] = this.dug[j1 * 2 + 1] & l;
            this.dugBlocks = this.dugBlocks + Long.bitCount(this.dug[j1 * 2]) + Long.bitCount(this.dug[j1 * 2 + 1]);
        }
    }

    private boolean matchesSky(CaveLabels caveLabels, CaveLabels caveLabels2, int var3, int var4) {
        int i = 0;

        for (int j = 0; caveLabels != null && j < 8; j++) {
            if ((caveLabels.hidden >> j & 1) != 0 && (caveLabels2 == null || isMostlyOpen(caveLabels2, j))) {
                i |= 15 << (j << 2);
            }
        }

        for (int l1 = 0; l1 < 4; l1++) {
            for (int k = 0; k < 4; k++) {
                long l = 0L;
                long i1 = 0L;

                for (int j1 = 0; caveLabels != null && j1 < 16; j1++) {
                    int k1 = ((l1 << 2) + (j1 >> 2) << 4 | (k << 2) + (j1 & 3)) << 1;
                    l |= ~caveLabels.air[k1] | caveLabels.hall[k1] | caveLabels.shaft[k1];
                    i1 |= ~caveLabels.air[k1 + 1] | caveLabels.hall[k1 + 1] | caveLabels.shaft[k1 + 1];
                }

                int i2 = (var4 + l1) * this.intValue + var3 + k;
                this.intValues[i2] = caveLabels == null ? 0 : compressMask(l) | compressMask(i1) << 16;
                this.intValues2[i2] = i;
            }
        }

        return i != 0;
    }

    private static long expandMask(int var0) {
        long i = 0L;

        for (int j = 0; j < 16; j++) {
            i |= (var0 >> j & 1) == 0 ? 0L : 15L << (j << 2);
        }

        return i;
    }

    private static int compressMask(long var0) {
        int i = 0;

        for (int j = 0; j < 16; j++) {
            if ((var0 >>> (j << 2) & 15L) == 0L) {
                i |= 1 << j;
            }
        }

        return i;
    }

    private void copySolid(long[] var1, int var2, boolean var3) {
        int i = var1.length;
        if (var3) {
            System.arraycopy(this.solid, var2, var1, 0, i - var2);

            for (int j = var2; j < 16 * var2; j <<= 1) {
                for (int k = 0; k + j < i; k++) {
                    var1[k] |= var1[k + j];
                }
            }
        } else {
            Arrays.fill(var1, 0, var2, 0L);
            System.arraycopy(this.solid, 0, var1, var2, i - var2);

            for (int l = var2; l < 16 * var2; l <<= 1) {
                for (int i1 = i - 1; i1 - l >= 0; i1--) {
                    var1[i1] |= var1[i1 - l];
                }
            }
        }
    }

    private boolean spreadCell(int var1) {
        int i = this.intValues2[var1];
        int j = var1 % this.intValue;
        int k = this.intValues[var1];
        int l = i;
        if (j > 0) {
            l = i | this.intValues2[var1 - 1];
        }

        if (j < this.intValue - 1) {
            l |= this.intValues2[var1 + 1];
        }

        if (var1 >= this.intValue) {
            l |= this.intValues2[var1 - this.intValue];
        }

        if (var1 < this.intValues2.length - this.intValue) {
            l |= this.intValues2[var1 + this.intValue];
        }

        l = l & k | i;

        for (int i1 = 0; i1 != l; l |= (l << 1 | l >>> 1) & k) {
            i1 = l;
        }

        this.intValues2[var1] = l;
        return l != i;
    }

    public long[] closedIn(long[] dug) {
        int openLength = this.open.length;
        long[][] along = new long[6][openLength];

        for (int b0 = 0; b0 < openLength; b0 = (byte)(b0 + 2)) {
            long j = this.solid[b0];
            long l = this.solid[b0 + 1];
            long j1 = j >>> 1 | l << 63;
            long l1 = l >>> 1;
            long j2 = j << 1;
            long l2 = l << 1 | j >>> 63;

            for (int b1 = 1; b1 < 16; b1 = (byte)(b1 << 1)) {
                j1 |= j1 >>> b1 | l1 << 64 - b1;
                l1 |= l1 >>> b1;
                l2 |= l2 << b1 | j2 >>> 64 - b1;
                j2 |= j2 << b1;
            }

            along[0][b0] = j1;
            along[0][b0 + 1] = l1;
            along[1][b0] = j2;
            along[1][b0 + 1] = l2;
        }

        this.copySolid(along[2], 2, true);
        this.copySolid(along[3], 2, false);
        this.copySolid(along[4], 2 * this.wide, true);
        this.copySolid(along[5], 2 * this.wide, false);
        long[] along1 = new long[openLength];

        for (int k4 = 0; k4 < openLength; k4++) {
            if (dug[k4] != 0L) {
                long k = along[0][k4];
                long i1 = along[1][k4];
                long k1 = along[2][k4];
                long i2 = along[3][k4];
                long k2 = along[4][k4];
                long i3 = along[5][k4];
                long j3 = k ^ i1 ^ k1;
                long k3 = k & i1 | k1 & (k ^ i1);
                long l3 = i2 ^ k2 ^ i3;
                long i4 = i2 & k2 | i3 & (i2 ^ k2);
                long j4 = j3 & l3;
                along1[k4] = dug[k4] & (k3 & i4 | j4 & (k3 ^ i4));
            }
        }

        return along1;
    }

    public double bare(int[] var1) {
        int i = 0;

        for (int j : var1) {
            i += this.bare(j & 511, j >> 18, j >> 9 & 511) ? 1 : 0;
        }

        return var1.length == 0 ? 0.0 : (double)i / (double)var1.length;
    }

    public boolean bare(int var1, int var2, int var3) {
        return (this.intValues[(var3 >> 2) * this.intValue + (var1 >> 2)] >>> (var2 >> 2) & 1) != 0;
    }

    @Environment(EnvType.CLIENT)
    public interface Callback_rl {
        CaveLabels seed(int cx, int cz);

        CaveLabels server(int var1, int var2);
    }
}

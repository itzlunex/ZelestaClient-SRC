package zelesta.topka.features.module.impl.utils.cave;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class CaveLabels {
    public static final int HEIGHT = 128;
    public static final int WORDS = 2;
    public static final int SIZE = 512;
    public static final int SECTIONS = 8;
    public final int cx;
    public final int cz;
    public final int base;
    public final long[] air = new long[512];
    public final long[] water = new long[512];
    public final long[] lava = new long[512];
    public final long[] shaft;
    public final long[] hall;
    private static final long[] LONG_VALUES = new long[512];
    public int hidden;
    public final byte[] cover = new byte[256];

    public static int index(int var0, int var1, int var2) {
        return ((var2 << 4 | var0) << 1) + (var1 >> 6);
    }

    public CaveLabels(int var1, int var2, int var3, boolean var4) {
        this.shaft = var4 ? new long[512] : LONG_VALUES;
        this.hall = var4 ? new long[512] : LONG_VALUES;
        this.cx = var1;
        this.cz = var2;
        this.base = var3;
    }

    public static void clear(long[] var0, int var1, int var2, int var3) {
        var0[index(var1, var2, var3)] &= ~(1L << var2);
    }

    public static boolean get(long[] var0, int var1, int var2, int var3) {
        return (var0[index(var1, var2, var3)] >>> var2 & 1L) != 0L;
    }

    public static void set(long[] var0, int var1, int var2, int var3) {
        var0[index(var1, var2, var3)] |= 1L << var2;
    }

    public long any(int var1, int var2) {
        int i = (var1 << 1) + var2;
        return this.air[i] | this.water[i] | this.lava[i];
    }

    public long hiddenMask(int var1) {
        if (this.hidden == 0) {
            return 0L;
        } else {
            int i = this.hidden >> (var1 << 2) & 15;
            long j = 0L;

            for (int k = 0; k < 4; k++) {
                if ((i >> k & 1) != 0) {
                    j |= 65535L << (k << 4);
                }
            }

            return j;
        }
    }

    public static long under(int var0, int var1) {
        int i = var0 - (var1 << 6);
        return i <= 0 ? 0L : (i >= 64 ? -1L : (1L << i) - 1L);
    }

    public long dry(int var1, int var2) {
        return this.air[(var1 << 1) + var2] & under(this.cover[var1], var2) & ~this.hiddenMask(var2);
    }

    public long caves(int var1, int var2) {
        int i = (var1 << 1) + var2;
        return (this.air[i] | this.water[i] | this.lava[i]) & under(this.cover[var1], var2) & ~this.hiddenMask(var2);
    }
}

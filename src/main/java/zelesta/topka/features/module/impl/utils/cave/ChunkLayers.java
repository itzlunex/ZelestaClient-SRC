package zelesta.topka.features.module.impl.utils.cave;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ChunkLayers {
    public static final int SIDE = 4;
    public static final int LAYERS = 32;
    public static final int COUNT = 512;
    public static final int ROOMIEST = 8;
    public static final byte DRY = 0;
    public static final byte WATER = 2;
    public static final byte LAVA = 3;
    public final int cx;
    public final int cz;
    public final int base;
    public final byte[] open = new byte[512];
    public final byte[] room = new byte[512];
    public final byte[] kind = new byte[512];
    public final byte[] flight = new byte[512];
    public final byte[] spots = new byte[512];
    public final short[] spot = new short[512];
    public int born;

    public static int index(int var0, int var1, int var2) {
        return var1 << 4 | var2 << 2 | var0;
    }

    private ChunkLayers(int var1, int var2, int var3) {
        this.cx = var1;
        this.cz = var2;
        this.base = var3;
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_lt {
        private static final int INT_VALUE = 8;
        private static final int INT_VALUE_2 = 32;
        private final long[] longValues = new long[2048];
        private final long[] longValues2 = new long[2048];
        private final long[] longValues3 = new long[2048];
        private final long[] longValues4 = new long[2048];

        public ChunkLayers make(CaveLabels[] var1) {
            CaveLabels cavelabels = var1[4];
            ChunkLayers chunklayers = new ChunkLayers(cavelabels.cx, cavelabels.cz, cavelabels.base);

            for (int i = 0; i < 32; i++) {
                for (int j = 0; j < 32; j++) {
                    int k = j - 8;
                    int l = i - 8;
                    CaveLabels cavelabels1 = var1[((l >> 4) + 1) * 3 + (k >> 4) + 1];
                    int i1 = (l & 15) << 4 | k & 15;
                    int j1 = (i * 32 + j) * 2;

                    for (int k1 = 0; k1 < 2; k1++) {
                        this.longValues[j1 + k1] = cavelabels1 == null ? 0L : cavelabels1.caves(i1, k1);
                        this.longValues2[j1 + k1] = cavelabels1 == null ? 0L : cavelabels1.dry(i1, k1);
                    }
                }
            }

            this.priv_aana(cavelabels, chunklayers);
            this.priv_bbna(this.longValues, chunklayers, chunklayers.room, chunklayers.spot);
            this.priv_bbna(this.longValues2, chunklayers, chunklayers.flight, null);
            return chunklayers;
        }

        private void priv_aana(CaveLabels var1, ChunkLayers var2) {
            for (int i = 0; i < 512; i++) {
                int j = i & 3;
                int k = i >> 2 & 3;
                int l = (i >> 4) * 4;
                int i1 = l >> 6;
                long j1 = 15L << l;
                int k1 = 0;
                int l1 = 0;
                int i2 = 0;

                for (int j2 = 0; j2 < 16; j2++) {
                    int k2 = (k << 2) + (j2 >> 2) << 4 | (j << 2) + (j2 & 3);
                    int l2 = (k2 << 1) + i1;
                    long i3 = j1 & CaveLabels.under(var1.cover[k2], i1);
                    k1 += Long.bitCount(var1.air[l2] & i3);
                    l1 += Long.bitCount(var1.water[l2] & i3);
                    i2 += Long.bitCount(var1.lava[l2] & i3);
                }

                var2.open[i] = (byte)(k1 + l1 + i2);
                var2.kind[i] = (byte)(k1 >= l1 + i2 ? 0 : (l1 >= i2 ? 2 : 3));
            }
        }

        private void priv_anb(long[] var1, int var2) {
            int i = var2;
            int j = 32 - var2;

            for (int k = var2 - 1; k < j + 1; k++) {
                for (int l = i; l < j; l++) {
                    int i1 = (k * 32 + l) * 2;
                    this.longValues3[i1] = var1[i1 - 2] & var1[i1] & var1[i1 + 2];
                    this.longValues3[i1 + 1] = var1[i1 - 1] & var1[i1 + 1] & var1[i1 + 3];
                }
            }

            for (int l1 = i; l1 < j; l1++) {
                for (int j2 = i; j2 < j; j2++) {
                    int k2 = (l1 * 32 + j2) * 2;
                    long j1 = this.longValues3[k2 - 64] & this.longValues3[k2] & this.longValues3[k2 + 64];
                    long k1 = this.longValues3[k2 + 1 - 64] & this.longValues3[k2 + 1] & this.longValues3[k2 + 1 + 64];
                    this.longValues4[k2] = j1 & j1 << 1 & (j1 >>> 1 | k1 << 63);
                    this.longValues4[k2 + 1] = k1 & (k1 << 1 | j1 >>> 63) & k1 >>> 1;
                }
            }

            for (int i2 = i; i2 < j; i2++) {
                System.arraycopy(this.longValues4, (i2 * 32 + i) * 2, var1, (i2 * 32 + i) * 2, (j - i) * 2);
            }
        }

        private void priv_bbna(long[] var1, ChunkLayers var2, byte[] var3, short[] var4) {
            long[] along = var1;

            for (int i = 1; i <= 8; i++) {
                if (i > 1) {
                    this.priv_anb(along, i - 1);
                    along = var1;
                }

                boolean flag = false;

                for (int j = 0; j < 512; j++) {
                    if (i <= 1 || var3[j] >= i - 1) {
                        int k = 8 + (j & 3) * 4;
                        int l = 8 + (j >> 2 & 3) * 4;
                        int i1 = (j >> 4) * 4;
                        int j1 = i1 >> 6;
                        int k1 = Integer.MAX_VALUE;
                        int l1 = 0;
                        int i2 = 0;

                        for (int j2 = 0; j2 < 16; j2++) {
                            int k2 = k + (j2 & 3);
                            int l2 = l + (j2 >> 2);
                            long i3 = along[(l2 * 32 + k2) * 2 + j1] >>> i1 & 15L;

                            while (i3 != 0L) {
                                int j3 = Long.numberOfTrailingZeros(i3);
                                i3 &= i3 - 1L;
                                i2++;
                                int k3 = 2 * (j2 & 3) - 3;
                                int l3 = 2 * (j2 >> 2) - 3;
                                int i4 = 2 * j3 - 3;
                                int j4 = k3 * k3 + i4 * i4 + l3 * l3;
                                if (j4 < k1) {
                                    k1 = j4;
                                    l1 = k2 - 8 | l2 - 8 << 4 | i1 + j3 << 8;
                                }
                            }
                        }

                        if (i2 > 0) {
                            flag = true;
                            var3[j] = (byte)i;
                            if (var4 != null) {
                                var4[j] = (short)l1;
                            } else if (i == 2) {
                                var2.spots[j] = (byte)i2;
                            }
                        }
                    }
                }

                if (!flag) {
                    return;
                }
            }
        }
    }
}

package zelesta.topka.features.module.impl.utils.cave;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class LightFlags {
    public static final byte NATURAL = 0;
    public static final byte DUG = 1;
    public static final byte WATER = 2;
    public static final byte LAVA = 3;
    public static final int NEAR = 4;
    private static final int[] INT_VALUES = new int[]{0, 3, 5, 8, 10, 12, 13, 14, 15};
    private static final LightFlags EMPTY = new LightFlags(
        0, 0, new double[0], new double[0], new double[0], new float[0], new byte[0], new byte[0], new short[0]
    );
    public final int count;
    public final int dugCount;
    public final double[] x;
    public final double[] y;
    public final double[] z;
    public final float[] edge;
    public final byte[] kind;
    public final byte[] level;
    public final short[] weight;

    private LightFlags(int var1, int var2, double[] var3, double[] var4, double[] var5, float[] var6, byte[] var7, byte[] var8, short[] var9) {
        this.count = var1;
        this.dugCount = var2;
        this.x = var3;
        this.y = var4;
        this.z = var5;
        this.edge = var6;
        this.kind = var7;
        this.level = var8;
        this.weight = var9;
    }

    public static LightFlags empty() {
        return EMPTY;
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_no {
        private double[] doubleValues = new double[1024];
        private double[] doubleValues2 = new double[1024];
        private double[] doubleValues3 = new double[1024];
        private float[] floatValues = new float[1024];
        private byte[] fields = new byte[1024];
        private byte[] fields2 = new byte[1024];
        private short[] fields3 = new short[1024];
        private int intValue;
        private int intValue2;
        private int[] intValues = new int[0];
        private int intValue3 = -1;
        private int[] intValues2 = new int[0];
        private int intValue4 = -1;

        public LightFlags write(DugRooms var1, int var2, int var3, List<int[]> var4, int var5, int var6, int var7, int var8) {
            this.intValue = 0;
            this.intValue2 = var8;
            int i = this.priv_gnc(var4, var5, var6, var7);
            if (var1 != null) {
                this.priv_fnc(var1);
                this.priv_pnc(var1);
            }

            int j = this.intValue;
            return new LightFlags(
                j,
                i,
                Arrays.copyOf(this.doubleValues, j),
                Arrays.copyOf(this.doubleValues2, j),
                Arrays.copyOf(this.doubleValues3, j),
                Arrays.copyOf(this.floatValues, j),
                Arrays.copyOf(this.fields, j),
                Arrays.copyOf(this.fields2, j),
                Arrays.copyOf(this.fields3, j)
            );
        }

        private int[] priv_lnc(int var1) {
            if (this.intValue4 != var1) {
                this.intValue4 = var1;
                this.intValues2 = priv_mnc(var1);
            }

            return this.intValues2;
        }

        private int[] priv_wnc() {
            if (this.intValue3 != 4) {
                this.intValue3 = 4;
                this.intValues = priv_mnc(4);
            }

            return this.intValues;
        }

        private static byte priv_nnc(byte var0) {
            return (byte)(var0 == 2 ? 2 : (var0 == 3 ? 3 : 0));
        }

        private void priv_fnc(DugRooms var1) {
            int i = var1.side();
            int j = i * i;
            int[] aint = this.priv_wnc();

            for (int k : aint) {
                int l = k >> 16;
                short short1 = (short)k;
                ChunkLayers chunklayers = var1.chunk(l, short1);
                if (chunklayers != null) {
                    for (int i1 = 0; i1 < 512; i1++) {
                        byte b0 = chunklayers.open[i1];
                        if (b0 != 0) {
                            int j1 = var1.at(l, short1, i1);
                            if (var1.lit[j1] && !var1.home[j1]) {
                                float f = Math.min(1.0F, (float)b0 / 40.0F);
                                float f1 = 1.6F + 2.2F * f;
                                double d0 = (double)((chunklayers.cx << 4) + ((i1 & 3) << 2)) + 2.0;
                                double d1 = (double)((chunklayers.cz << 4) + ((i1 >> 2 & 3) << 2)) + 2.0;
                                double d2 = (double)(chunklayers.base + (i1 >> 4 << 2)) + 2.0;
                                if (!this.priv_onc(
                                    d0, d2, d1, f1, priv_nnc(chunklayers.kind[i1]), LightFlags.INT_VALUES[chunklayers.room[i1]], Math.min(255, b0 * 4)
                                )) {
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }

        private boolean priv_onc(double var1, double var3, double var5, float var7, byte var8, int var9, int var10) {
            if (this.intValue >= this.intValue2) {
                return false;
            } else {
                if (this.intValue == this.doubleValues.length) {
                    int i = this.intValue * 2;
                    this.doubleValues = Arrays.copyOf(this.doubleValues, i);
                    this.doubleValues2 = Arrays.copyOf(this.doubleValues2, i);
                    this.doubleValues3 = Arrays.copyOf(this.doubleValues3, i);
                    this.floatValues = Arrays.copyOf(this.floatValues, i);
                    this.fields = Arrays.copyOf(this.fields, i);
                    this.fields2 = Arrays.copyOf(this.fields2, i);
                    this.fields3 = Arrays.copyOf(this.fields3, i);
                }

                this.doubleValues[this.intValue] = var1;
                this.doubleValues2[this.intValue] = var3;
                this.doubleValues3[this.intValue] = var5;
                this.floatValues[this.intValue] = var7;
                this.fields[this.intValue] = var8;
                this.fields2[this.intValue] = (byte)var9;
                this.fields3[this.intValue] = (short)var10;
                this.intValue++;
                return true;
            }
        }

        private int priv_gnc(List<int[]> var1, int var2, int var3, int var4) {
            IntOpenHashSet intopenhashset = new IntOpenHashSet();

            for (int[] aint : var1) {
                for (int i : aint) {
                    if (intopenhashset.add(i)) {
                        double d0 = (double)(var2 + (i & 511)) + 1.0;
                        double d1 = (double)(var3 + (i >> 9 & 511)) + 1.0;
                        double d2 = (double)(var4 + (i >> 18)) + 1.0;
                        if (!this.priv_onc(d0, d2, d1, 2.0F, (byte)1, 0, 255)) {
                            return this.intValue;
                        }
                    }
                }
            }

            return this.intValue;
        }

        private static int[] priv_mnc(int var0) {
            ArrayList<int[]> arraylist = new ArrayList<>();

            for (int i = -var0; i <= var0; i++) {
                for (int j = -var0; j <= var0; j++) {
                    arraylist.add(new int[]{j * j + i * i, j << 16 | i & 65535});
                }
            }

            arraylist.sort((var0x, var1x) -> Integer.compare(var0x[0], var1x[0]));
            return arraylist.stream().mapToInt(var0x -> var0x[1]).toArray();
        }

        private void priv_pnc(DugRooms var1) {
            int i = var1.radius() - 1;
            int[] aint = this.priv_lnc(i);

            for (int j : aint) {
                int k = j >> 16;
                short short1 = (short)j;
                if (Math.max(Math.abs(k), Math.abs(short1)) > 4) {
                    ChunkLayers chunklayers = var1.chunk(k, short1);
                    if (chunklayers != null) {
                        for (int b0 = 0; b0 < 32; b0 += 2) {
                            for (int l = 0; l < 4; l++) {
                                int b1 = 0;
                                int i1 = 0;
                                int b2 = 0;
                                int b3 = 0;
                                boolean flag = false;

                                for (int j1 = 0; j1 < 8; j1++) {
                                    int k1 = ChunkLayers.index((l & 1) * 2 + (j1 & 1), b0 + (j1 >> 2), (l >> 1) * 2 + (j1 >> 1 & 1));
                                    byte b4 = chunklayers.open[k1];
                                    if (b4 != 0) {
                                        int l1 = var1.at(k, short1, k1);
                                        if (var1.lit[l1] && !var1.home[l1]) {
                                            flag = true;
                                            b1 += b4;
                                            i1 = Math.max(i1, chunklayers.room[k1]);
                                            b2 += chunklayers.kind[k1] == 2 ? b4 : 0;
                                            b3 += chunklayers.kind[k1] == 3 ? b4 : 0;
                                        }
                                    }
                                }

                                if (flag && b1 >= 24) {
                                    int i2 = b2 * 2 > b1 ? 2 : (b3 * 2 > b1 ? 3 : 0);
                                    float f = 3.0F + 4.0F * Math.min(1.0F, (float)b1 / 256.0F);
                                    double d2 = (double)((chunklayers.cx << 4) + ((l & 1) << 3)) + 4.0;
                                    double d0 = (double)((chunklayers.cz << 4) + (l >> 1 << 3)) + 4.0;
                                    double d1 = (double)(chunklayers.base + (b0 << 2)) + 4.0;
                                    if (!this.priv_onc(d2, d1, d0, f, (byte)i2, LightFlags.INT_VALUES[i1], Math.min(255, b1 / 2))) {
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

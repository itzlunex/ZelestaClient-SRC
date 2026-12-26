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

    private LightFlags(int count, int dugCount, double[] x, double[] y, double[] z, float[] edge, byte[] kind, byte[] level, short[] weight) {
        this.count = count;
        this.dugCount = dugCount;
        this.x = x;
        this.y = y;
        this.z = z;
        this.edge = edge;
        this.kind = kind;
        this.level = level;
        this.weight = weight;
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
        private int count2;
        private int maxBoxes;
        private int[] intValues = new int[0];
        private int intValue3 = -1;
        private int[] intValues2 = new int[0];
        private int intValue4 = -1;

        public LightFlags write(DugRooms dugRooms, int cx, int cz, List<int[]> list, int var5, int var6, int base, int maxBoxes) {
            this.count2 = 0;
            this.maxBoxes = maxBoxes;
            int dugCount = this.countCovered(list, var5, var6, base);
            if (dugRooms != null) {
                this.findLights(dugRooms);
                this.findCaveLights(dugRooms);
            }

            int count = this.count2;
            return new LightFlags(
                count,
                dugCount,
                Arrays.copyOf(this.doubleValues, count),
                Arrays.copyOf(this.doubleValues2, count),
                Arrays.copyOf(this.doubleValues3, count),
                Arrays.copyOf(this.floatValues, count),
                Arrays.copyOf(this.fields, count),
                Arrays.copyOf(this.fields2, count),
                Arrays.copyOf(this.fields3, count)
            );
        }

        private int[] offsetsForRadius(int var1) {
            if (this.intValue4 != var1) {
                this.intValue4 = var1;
                this.intValues2 = spiralOffsets(var1);
            }

            return this.intValues2;
        }

        private int[] defaultOffsets() {
            if (this.intValue3 != 4) {
                this.intValue3 = 4;
                this.intValues = spiralOffsets(4);
            }

            return this.intValues;
        }

        private static byte toBoxKind(byte var0) {
            return (byte)(var0 == 2 ? 2 : (var0 == 3 ? 3 : 0));
        }

        private void findLights(DugRooms dugRooms) {
            int side = dugRooms.side();
            int j = side * side;
            int[] defaultOffsets = this.defaultOffsets();

            for (int defaultOffset : defaultOffsets) {
                int l = defaultOffset >> 16;
                short defaultOffset2 = (short)defaultOffset;
                ChunkLayers chunkLayers = dugRooms.chunk(l, defaultOffset2);
                if (chunkLayers != null) {
                    for (int i1 = 0; i1 < 512; i1++) {
                        byte b0 = chunkLayers.open[i1];
                        if (b0 != 0) {
                            int j1 = dugRooms.at(l, defaultOffset2, i1);
                            if (dugRooms.lit[j1] && !dugRooms.home[j1]) {
                                float f = Math.min(1.0F, (float)b0 / 40.0F);
                                float f1 = 1.6F + 2.2F * f;
                                double d0 = (double)((chunkLayers.cx << 4) + ((i1 & 3) << 2)) + 2.0;
                                double d1 = (double)((chunkLayers.cz << 4) + ((i1 >> 2 & 3) << 2)) + 2.0;
                                double d2 = (double)(chunkLayers.base + (i1 >> 4 << 2)) + 2.0;
                                if (!this.addBox(
                                    d0, d2, d1, f1, toBoxKind(chunkLayers.kind[i1]), LightFlags.INT_VALUES[chunkLayers.room[i1]], Math.min(255, b0 * 4)
                                )) {
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }

        private boolean addBox(double var1, double var3, double var5, float var7, byte var8, int var9, int var10) {
            if (this.count2 >= this.maxBoxes) {
                return false;
            } else {
                if (this.count2 == this.doubleValues.length) {
                    int i = this.count2 * 2;
                    this.doubleValues = Arrays.copyOf(this.doubleValues, i);
                    this.doubleValues2 = Arrays.copyOf(this.doubleValues2, i);
                    this.doubleValues3 = Arrays.copyOf(this.doubleValues3, i);
                    this.floatValues = Arrays.copyOf(this.floatValues, i);
                    this.fields = Arrays.copyOf(this.fields, i);
                    this.fields2 = Arrays.copyOf(this.fields2, i);
                    this.fields3 = Arrays.copyOf(this.fields3, i);
                }

                this.doubleValues[this.count2] = var1;
                this.doubleValues2[this.count2] = var3;
                this.doubleValues3[this.count2] = var5;
                this.floatValues[this.count2] = var7;
                this.fields[this.count2] = var8;
                this.fields2[this.count2] = (byte)var9;
                this.fields3[this.count2] = (short)var10;
                this.count2++;
                return true;
            }
        }

        private int countCovered(List<int[]> list, int var2, int var3, int base) {
            IntOpenHashSet intOpenHashSet = new IntOpenHashSet();

            for (int[] aint : list) {
                for (int i : aint) {
                    if (intOpenHashSet.add(i)) {
                        double d0 = (double)(var2 + (i & 511)) + 1.0;
                        double d1 = (double)(var3 + (i >> 9 & 511)) + 1.0;
                        double d2 = (double)(base + (i >> 18)) + 1.0;
                        if (!this.addBox(d0, d2, d1, 2.0F, (byte)1, 0, 255)) {
                            return this.count2;
                        }
                    }
                }
            }

            return this.count2;
        }

        private static int[] spiralOffsets(int var0) {
            ArrayList<int[]> list = new ArrayList<>();

            for (int i = -var0; i <= var0; i++) {
                for (int j = -var0; j <= var0; j++) {
                    list.add(new int[]{j * j + i * i, j << 16 | i & 65535});
                }
            }

            list.sort((var0x, var1x) -> Integer.compare(var0x[0], var1x[0]));
            return list.stream().mapToInt(var0x -> var0x[1]).toArray();
        }

        private void findCaveLights(DugRooms dugRooms) {
            int i = dugRooms.radius() - 1;
            int[] aint = this.offsetsForRadius(i);

            for (int defaultOffset : aint) {
                int k = defaultOffset >> 16;
                short defaultOffset2 = (short)defaultOffset;
                if (Math.max(Math.abs(k), Math.abs(defaultOffset2)) > 4) {
                    ChunkLayers chunkLayers = dugRooms.chunk(k, defaultOffset2);
                    if (chunkLayers != null) {
                        for (int b0 = 0; b0 < 32; b0 += 2) {
                            for (int l = 0; l < 4; l++) {
                                int b1 = 0;
                                int i1 = 0;
                                int b2 = 0;
                                int b3 = 0;
                                boolean flag = false;

                                for (int j1 = 0; j1 < 8; j1++) {
                                    int k1 = ChunkLayers.index((l & 1) * 2 + (j1 & 1), b0 + (j1 >> 2), (l >> 1) * 2 + (j1 >> 1 & 1));
                                    byte b4 = chunkLayers.open[k1];
                                    if (b4 != 0) {
                                        int l1 = dugRooms.at(k, defaultOffset2, k1);
                                        if (dugRooms.lit[l1] && !dugRooms.home[l1]) {
                                            flag = true;
                                            b1 += b4;
                                            i1 = Math.max(i1, chunkLayers.room[k1]);
                                            b2 += chunkLayers.kind[k1] == 2 ? b4 : 0;
                                            b3 += chunkLayers.kind[k1] == 3 ? b4 : 0;
                                        }
                                    }
                                }

                                if (flag && b1 >= 24) {
                                    int i2 = b2 * 2 > b1 ? 2 : (b3 * 2 > b1 ? 3 : 0);
                                    float f = 3.0F + 4.0F * Math.min(1.0F, (float)b1 / 256.0F);
                                    double d2 = (double)((chunkLayers.cx << 4) + ((l & 1) << 3)) + 4.0;
                                    double d0 = (double)((chunkLayers.cz << 4) + (l >> 1 << 3)) + 4.0;
                                    double d1 = (double)(chunkLayers.base + (b0 << 2)) + 4.0;
                                    if (!this.addBox(d2, d1, d0, f, (byte)i2, LightFlags.INT_VALUES[i1], Math.min(255, b1 / 2))) {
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

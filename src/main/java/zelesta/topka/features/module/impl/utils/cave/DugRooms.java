package zelesta.topka.features.module.impl.utils.cave;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.ChunkPos;

@Environment(EnvType.CLIENT)
public final class DugRooms {
    private static final int[] INT_VALUES = new int[]{60, 250, 800, 2500, 8000, 25000, 80000};
    public static final int BEST = 7;
    private static final int INT_VALUE = 160;
    private final int radius;
    private final int side;
    private final ChunkLayers[] chunkLayerss;
    public final boolean[] lit;
    public final boolean[] home;
    private int intValue;
    private final int[] intValues;
    private final byte[] fields;
    private int originX;
    private int originZ;

    public int originX() {
        return this.originX;
    }

    public int radius() {
        return this.radius;
    }

    public DugRooms(int radius) {
        this.radius = radius;
        this.side = (2 * radius + 1) * 4;
        this.chunkLayerss = new ChunkLayers[(2 * radius + 1) * (2 * radius + 1)];
        int i = this.side * this.side * 32;
        this.lit = new boolean[i];
        this.home = new boolean[i];
        this.fields = new byte[i];
        this.intValues = new int[i];
    }

    public int at(int var1, int defaultOffset, int var3) {
        int i = (var1 + this.radius) * 4 + (var3 & 3);
        int j = (defaultOffset + this.radius) * 4 + (var3 >> 2 & 3);
        return ((var3 >> 4) * this.side + j) * this.side + i;
    }

    public ChunkLayers chunk(int var1, int defaultOffset) {
        return this.chunkLayerss[(defaultOffset + this.radius) * (2 * this.radius + 1) + var1 + this.radius];
    }

    public int side() {
        return this.side;
    }

    public void markHome(int blockX, int blockY, int blockZ) {
        this.clearHome();
        int i = blockX - this.originX >> 2;
        int j = blockZ - this.originZ >> 2;
        int k = blockY - -64 >> 2;
        if (i >= 0 && j >= 0 && k >= 0 && i < this.side && j < this.side && k < 32) {
            int l = (k * this.side + j) * this.side + i;
            int i1 = this.side * this.side;
            int j1 = 0;
            this.intValues[0] = l;
            int k1 = 1;
            if (this.lit[l]) {
                this.home[this.intValues[0]] = true;
                this.intValue = 1;
                int l1 = this.intValues[0] % this.side;
                int i2 = this.intValues[0] / this.side % this.side;
                int j2 = this.intValues[0] / i1;

                while (j1 < k1) {
                    int k2 = this.intValues[j1++];
                    int l2 = k2 % this.side;
                    int i3 = k2 / this.side % this.side;
                    int j3 = k2 / i1;

                    for (int k3 = 0; k3 < 6; k3++) {
                        int l3 = l2 + (k3 == 0 ? -1 : (k3 == 1 ? 1 : 0));
                        int i4 = i3 + (k3 == 2 ? -1 : (k3 == 3 ? 1 : 0));
                        int j4 = j3 + (k3 == 4 ? -1 : (k3 == 5 ? 1 : 0));
                        if (l3 >= 0
                            && i4 >= 0
                            && j4 >= 0
                            && l3 < this.side
                            && i4 < this.side
                            && j4 < 32
                            && Math.abs(l3 - l1) <= 6
                            && Math.abs(i4 - i2) <= 6
                            && Math.abs(j4 - j2) <= 6) {
                            int k4 = (j4 * this.side + i4) * this.side + l3;
                            if (this.lit[k4] && !this.home[k4]) {
                                this.home[k4] = true;
                                this.intValue++;
                                this.intValues[k1++] = k4;
                            }
                        }
                    }
                }
            }
        }
    }

    public void clearHome() {
        if (this.intValue != 0) {
            Arrays.fill(this.home, false);
            this.intValue = 0;
        }
    }

    private ChunkLayers layersAt(int var1) {
        int i = var1 % this.side;
        int j = var1 / this.side % this.side;
        return this.chunkLayerss[(j >> 2) * (2 * this.radius + 1) + (i >> 2)];
    }

    private void markSolid(int var1) {
        if (this.roomSize(var1, false) <= 0) {
            this.fields[var1] = (byte)(this.fields[var1] | 1);
        } else {
            int i = this.floodFill(var1, 1, false);
            int b0 = 0;
            boolean flag = false;

            for (int j = 0; j < i; j++) {
                int k = this.intValues[j];
                b0 += this.layersAt(k).open[this.localIndex(k)];
                int l = k % this.side;
                int i1 = k / this.side % this.side;
                flag |= l == 0 || i1 == 0 || l == this.side - 1 || i1 == this.side - 1;
            }

            if (b0 >= 160 || flag) {
                for (int j1 = 0; j1 < i; j1++) {
                    this.lit[this.intValues[j1]] = true;
                }
            }
        }
    }

    private DugRooms.Cave measureCave(int var1) {
        if (this.roomSize(var1, true) <= 0) {
            this.fields[var1] = (byte)(this.fields[var1] | 2);
            return null;
        } else {
            int i = this.floodFill(var1, 2, true);
            int spots = 0;
            int j = -1;
            byte b1 = 0;
            byte spot = 0;
            int maxValue = Integer.MAX_VALUE;
            int l = 0;
            int maxValue2 = Integer.MAX_VALUE;
            int j1 = 0;
            int maxValue3 = Integer.MAX_VALUE;
            int l1 = 0;

            for (int i2 = 0; i2 < i; i2++) {
                int j2 = this.intValues[i2];
                int k2 = this.localIndex(j2);
                ChunkLayers chunkLayers = this.layersAt(j2);
                spots += chunkLayers.spots[k2];
                if (chunkLayers.flight[k2] > b1 || chunkLayers.flight[k2] == b1 && (chunkLayers.spots[k2] > spot || chunkLayers.spots[k2] == spot && j2 < j)) {
                    b1 = chunkLayers.flight[k2];
                    spot = chunkLayers.spots[k2];
                    j = j2;
                }

                int l2 = j2 % this.side;
                int i3 = j2 / this.side % this.side;
                int j3 = j2 / (this.side * this.side);
                maxValue = Math.min(maxValue, l2);
                l = Math.max(l, l2);
                maxValue2 = Math.min(maxValue2, j3);
                j1 = Math.max(j1, j3);
                maxValue3 = Math.min(maxValue3, i3);
                l1 = Math.max(l1, i3);
            }

            int rating = rating(spots);
            if (rating == 0) {
                return null;
            } else {
                ChunkLayers chunkLayers = this.layersAt(j);
                short short1 = chunkLayers.spot[this.localIndex(j)];
                return new DugRooms.Cave(
                    (double)((chunkLayers.cx << 4) + (short1 & 15)) + 0.5,
                    (double)(chunkLayers.base + (short1 >> 8)) + 0.5,
                    (double)((chunkLayers.cz << 4) + (short1 >> 4 & 15)) + 0.5,
                    rating,
                    (l - maxValue + 1) * 4,
                    (l1 - maxValue3 + 1) * 4,
                    (j1 - maxValue2 + 1) * 4,
                    chunkLayers.base + maxValue2 * 4,
                    spots
                );
            }
        }
    }

    private int roomSize(int var1, boolean var2) {
        ChunkLayers chunkLayers = this.layersAt(var1);
        if (chunkLayers == null) {
            return 0;
        } else {
            int i = this.localIndex(var1);
            return var2 ? chunkLayers.flight[i] - 2 : chunkLayers.open[i];
        }
    }

    private int localIndex(int var1) {
        int i = var1 % this.side;
        int j = var1 / this.side % this.side;
        int k = var1 / (this.side * this.side);
        return k << 4 | (j & 3) << 2 | i & 3;
    }

    public int roomAt(int var1) {
        ChunkLayers chunkLayers = this.layersAt(var1);
        return chunkLayers == null ? 0 : chunkLayers.room[this.localIndex(var1)];
    }

    private int floodFill(int var1, int var2, boolean var3) {
        int i = 1;
        this.intValues[0] = var1;
        this.fields[var1] = (byte)(this.fields[var1] | (byte)var2);
        int j = this.side * this.side;

        for (int k = 0; k < i; k++) {
            int l = this.intValues[k];
            int i1 = l % this.side;
            int j1 = l / this.side % this.side;
            int k1 = l / j;

            for (int l1 = 0; l1 < 6; l1++) {
                int i2 = switch (l1) {
                    case 0 -> i1 > 0 ? l - 1 : -1;
                    case 1 -> i1 < this.side - 1 ? l + 1 : -1;
                    case 2 -> j1 > 0 ? l - this.side : -1;
                    case 3 -> j1 < this.side - 1 ? l + this.side : -1;
                    case 4 -> k1 > 0 ? l - j : -1;
                    default -> k1 < 31 ? l + j : -1;
                };
                if (i2 >= 0 && (this.fields[i2] & var2) == 0 && this.roomSize(i2, var3) > 0) {
                    this.fields[i2] = (byte)(this.fields[i2] | (byte)var2);
                    this.intValues[i++] = i2;
                }
            }
        }

        return i;
    }

    public int originZ() {
        return this.originZ;
    }

    public static int rating(int spots) {
        int i = 0;

        while (i < 7 && spots >= INT_VALUES[i]) {
            i++;
        }

        return i;
    }

    public List<DugRooms.Cave> look(Long2ObjectMap<ChunkLayers> long2ObjectMap, int cx, int cz) {
        int i = 2 * this.radius + 1;
        this.originX = cx - this.radius << 4;
        this.originZ = cz - this.radius << 4;

        for (int j = 0; j < i; j++) {
            for (int k = 0; k < i; k++) {
                this.chunkLayerss[j * i + k] = (ChunkLayers)long2ObjectMap.get(ChunkPos.toLong(cx - this.radius + k, cz - this.radius + j));
            }
        }

        Arrays.fill(this.lit, false);
        Arrays.fill(this.fields, (byte)0);
        ArrayList<DugRooms.Cave> list = new ArrayList<>();

        for (int l = 0; l < this.fields.length; l++) {
            if ((this.fields[l] & 1) == 0) {
                this.markSolid(l);
            }

            if ((this.fields[l] & 2) == 0) {
                DugRooms.Cave cave = this.measureCave(l);
                if (cave != null) {
                    list.add(cave);
                }
            }
        }

        list.sort((cave, cave2) -> Integer.compare(cave2.spots, cave.spots));
        return list;
    }

    @Environment(EnvType.CLIENT)
    public static record Cave(double x, double y, double z, int rating, int width, int depth, int height, int floorY, int spots) {
    }
}

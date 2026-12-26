package zelesta.topka.features.module.impl.player.basefinder;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SearchedArea {
    public static final int CELL = 4;
    public final List<SearchedArea.Clip> rects;
    public final int x0;
    public final int z0;
    public final int width;
    public final int depth;
    public final byte[] cells;
    private int intValue;
    private int intValue2;
    private List<int[]> list = new ArrayList<>();
    private int intValue3;

    public void passed() {
        this.intValue3++;
    }

    public SearchedArea(List<SearchedArea.Clip> list) {
        this.rects = List.copyOf(list);
        int maxValue = Integer.MAX_VALUE;
        int maxValue2 = Integer.MAX_VALUE;
        int minValue = Integer.MIN_VALUE;
        int minValue2 = Integer.MIN_VALUE;

        for (SearchedArea.Clip clip : list) {
            maxValue = Math.min(maxValue, clip.minX);
            maxValue2 = Math.min(maxValue2, clip.minZ);
            minValue = Math.max(minValue, clip.maxX);
            minValue2 = Math.max(minValue2, clip.maxZ);
        }

        this.x0 = Math.floorDiv(maxValue, 4);
        this.z0 = Math.floorDiv(maxValue2, 4);
        this.width = Math.floorDiv(minValue, 4) - this.x0 + 1;
        this.depth = Math.floorDiv(minValue2, 4) - this.z0 + 1;
        this.cells = new byte[this.width * this.depth];
        int j1 = 0;

        for (int k1 = 0; k1 < this.depth; k1++) {
            for (int i1 = 0; i1 < this.width; i1++) {
                double x = ((double)(this.x0 + i1) + 0.5) * 4.0;
                double z = ((double)(this.z0 + k1) + 0.5) * 4.0;

                for (SearchedArea.Clip clip : list) {
                    if (clip.contains(x, z)) {
                        this.cells[k1 * this.width + i1] = 1;
                        j1++;
                        break;
                    }
                }
            }
        }

        this.intValue = Math.max(1, j1);
    }

    public double done() {
        return (double)this.intValue2 / (double)this.intValue;
    }

    public int[] next(double x, double z, double radius) {
        while (this.intValue3 < this.list.size()) {
            int[] aint = this.list.get(this.intValue3);
            int[] aint1 = this.nearestPending(aint[0], aint[1], radius);
            if (aint1 != null) {
                return aint1;
            }

            this.intValue3++;
        }

        return this.farthestPending(x, z, radius);
    }

    public boolean contains(double x, double z) {
        int i = (int)Math.floor(x / 4.0) - this.x0;
        int j = (int)Math.floor(z / 4.0) - this.z0;
        if (i >= 0 && i < this.width && j >= 0 && j < this.depth && this.cells[j * this.width + i] != 0) {
            for (SearchedArea.Clip rect : this.rects) {
                if (rect.contains(x, z)) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean pending(int var1, int var2) {
        int i = Math.floorDiv(var1, 4) - this.x0;
        int j = Math.floorDiv(var2, 4) - this.z0;
        return i >= 0 && i < this.width && j >= 0 && j < this.depth && this.cells[j * this.width + i] == 1;
    }

    public void blocked(int[] var1) {
        if (this.pending(var1[0], var1[1])) {
            int i = Math.floorDiv(var1[0], 4) - this.x0;
            int j = Math.floorDiv(var1[1], 4) - this.z0;
            this.cells[j * this.width + i] = 3;
        }

        this.passed();
    }

    public void lay(double radius, double x, double z) {
        List sweep = List.of();
        double maxValue = Double.MAX_VALUE;

        for (int i = 0; i < 8; i++) {
            List sweep2 = this.buildSweep(radius, (i & 1) != 0, (i & 2) != 0, (i & 4) != 0);
            double maxValue2 = 0.0;
            double x2 = x;
            double z2 = z;

            for (int j = 0; j < sweep2.size(); j++) {
                int[] aint = (int[])sweep2.get(j);
                maxValue2 += Math.hypot((double)aint[0] - x2, (double)aint[1] - z2) * (j == 0 ? 0.15 : 1.0);
                x2 = (double)aint[0];
                z2 = (double)aint[1];
            }

            if (!sweep2.isEmpty() && maxValue2 < maxValue) {
                maxValue = maxValue2;
                sweep = sweep2;
            }
        }

        this.list = new ArrayList<>(sweep);
        this.intValue3 = 0;
    }

    public boolean worth(int[] var1, double var2) {
        return this.countPending((double)var1[0] + 0.5, (double)var1[1] + 0.5, var2) > 0;
    }

    private int countPending(double var1, double var3, double var5) {
        int i = 0;
        int j = (int)Math.ceil(var5 / 4.0);
        int k = (int)Math.floor(var1 / 4.0) - this.x0;
        int l = (int)Math.floor(var3 / 4.0) - this.z0;

        for (int i1 = Math.max(0, l - j); i1 <= Math.min(this.depth - 1, l + j); i1++) {
            for (int j1 = Math.max(0, k - j); j1 <= Math.min(this.width - 1, k + j); j1++) {
                double d0 = ((double)(this.x0 + j1) + 0.5) * 4.0 - var1;
                double d1 = ((double)(this.z0 + i1) + 0.5) * 4.0 - var3;
                if (this.cells[i1 * this.width + j1] == 1 && d0 * d0 + d1 * d1 <= var5 * var5) {
                    i++;
                }
            }
        }

        return i;
    }

    private int[] nearestPending(int var1, int var2, double radius) {
        if (this.pending(var1, var2)) {
            return new int[]{var1, var2};
        } else {
            int i = Math.floorDiv(var1, 4) - this.x0;
            int j = Math.floorDiv(var2, 4) - this.z0;
            int k = (int)Math.ceil(radius / 4.0);
            double d0 = radius * radius;
            int[] aint = null;

            for (int l = Math.max(0, j - k); l <= Math.min(this.depth - 1, j + k); l++) {
                for (int i1 = Math.max(0, i - k); i1 <= Math.min(this.width - 1, i + k); i1++) {
                    if (this.cells[l * this.width + i1] == 1) {
                        int j1 = (this.x0 + i1) * 4 + 2;
                        int k1 = (this.z0 + l) * 4 + 2;
                        double d1 = (double)((j1 - var1) * (j1 - var1) + (k1 - var2) * (k1 - var2));
                        if (d1 < d0) {
                            d0 = d1;
                            aint = new int[]{j1, k1};
                        }
                    }
                }
            }

            return aint;
        }
    }

    public void retain(BaseSites.Callback_ra callback) {
        for (int i = 0; i < this.cells.length; i++) {
            if (this.cells[i] != 0 && !callback.includes(this.x0 + i % this.width >> 2, this.z0 + i / this.width >> 2)) {
                if (this.cells[i] == 2) {
                    this.intValue2--;
                }

                this.cells[i] = 0;
                this.intValue--;
            }
        }

        this.intValue = Math.max(1, this.intValue);
    }

    private List<int[]> buildSweep(double radius, boolean var3, boolean var4, boolean var5) {
        int i = var3 ? this.width : this.depth;
        int j = var3 ? this.depth : this.width;
        double d0 = Math.max(6.0, radius - 4.0);
        int k = Math.max(1, (int)Math.ceil((double)(i * 4 - 8) / (2.0 * d0)));
        double d1 = (double)i * 4.0 / (double)k;
        ArrayList list = new ArrayList();
        boolean flag = var5;

        for (int l = 0; l < k; l++) {
            int i1 = var4 ? k - 1 - l : l;
            double d2 = ((double)i1 + 0.5) * d1;
            int maxValue = Integer.MAX_VALUE;
            int minValue = Integer.MIN_VALUE;

            for (int l1 = 0; l1 < j; l1++) {
                for (int i2 = (int)Math.floor((d2 - d1 / 2.0) / 4.0); (double)i2 < (d2 + d1 / 2.0) / 4.0; i2++) {
                    if (i2 >= 0 && i2 < i && this.cells[var3 ? l1 * this.width + i2 : i2 * this.width + l1] == 1) {
                        maxValue = Math.min(maxValue, l1);
                        minValue = Math.max(minValue, l1);
                        break;
                    }
                }
            }

            if (minValue >= maxValue) {
                double d7 = Math.sqrt(Math.max(0.0, radius * radius - d1 * d1 / 4.0)) * 0.85;
                double d3 = (double)(maxValue * 4) + d7;
                double d4 = (double)((minValue + 1) * 4) - d7;
                if (d3 > d4) {
                    d3 = d4 = (double)((maxValue + minValue + 1) * 4) / 2.0;
                }

                double[] adouble = flag ? new double[]{d4, d3} : new double[]{d3, d4};

                for (int j2 = 0; j2 < (d4 - d3 < 3.0 ? 1 : 2); j2++) {
                    double d5 = var3 ? d2 : adouble[j2];
                    double d6 = var3 ? adouble[j2] : d2;
                    int k2 = this.x0 * 4 + (int)Math.floor(d5);
                    int l2 = this.z0 * 4 + (int)Math.floor(d6);
                    int[] aint = this.nearestPending(k2, l2, radius);
                    if (aint != null) {
                        list.add(aint);
                    }
                }

                flag = !flag;
            }
        }

        return list;
    }

    private int[] farthestPending(double x, double z, double radius) {
        if (this.intValue2 == this.intValue) {
            return null;
        } else {
            int[] aint = null;
            double d0 = 0.0;

            for (int i = 0; i < this.depth; i++) {
                for (int j = 0; j < this.width; j++) {
                    if (this.cells[i * this.width + j] == 1) {
                        double d1 = ((double)(this.x0 + j) + 0.5) * 4.0;
                        double d2 = ((double)(this.z0 + i) + 0.5) * 4.0;
                        double d3 = (double)this.countPending(d1, d2, radius * 0.9) / (Math.hypot(d1 - x, d2 - z) + 10.0);
                        if (d3 > d0) {
                            d0 = d3;
                            aint = new int[]{(int)Math.floor(d1), (int)Math.floor(d2)};
                        }
                    }
                }
            }

            return aint;
        }
    }

    public void see(double x, double z, double radius) {
        int i = (int)Math.ceil(radius / 4.0) + 1;
        int j = (int)Math.floor(x / 4.0) - this.x0;
        int k = (int)Math.floor(z / 4.0) - this.z0;

        for (int l = Math.max(0, k - i); l <= Math.min(this.depth - 1, k + i); l++) {
            for (int i1 = Math.max(0, j - i); i1 <= Math.min(this.width - 1, j + i); i1++) {
                int j1 = l * this.width + i1;
                if (this.cells[j1] == 1) {
                    double d0 = ((double)(this.x0 + i1) + 0.5) * 4.0 - x;
                    double d1 = ((double)(this.z0 + l) + 0.5) * 4.0 - z;
                    if (d0 * d0 + d1 * d1 <= radius * radius) {
                        this.cells[j1] = 2;
                        this.intValue2++;
                    }
                }
            }
        }
    }

    public void known(SearchedArea.Callback_qh callback) {
        for (int i = 0; i < this.depth; i++) {
            for (int j = 0; j < this.width; j++) {
                int k = i * this.width + j;
                if ((this.cells[k] == 1 || this.cells[k] == 3) && callback.at(this.x0 + j, this.z0 + i)) {
                    this.cells[k] = 2;
                    this.intValue2++;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public interface Callback_qh {
        boolean at(int var1, int var2);
    }

    @Environment(EnvType.CLIENT)
    public static record Clip(int minX, int minZ, int maxX, int maxZ) {
        public boolean contains(double x, double z) {
            return x >= (double)this.minX && x < (double)(this.maxX + 1) && z >= (double)this.minZ && z < (double)(this.maxZ + 1);
        }

        public double middleZ() {
            return (double)(this.minZ + this.maxZ + 1) / 2.0;
        }

        public double middleX() {
            return (double)(this.minX + this.maxX + 1) / 2.0;
        }
    }
}

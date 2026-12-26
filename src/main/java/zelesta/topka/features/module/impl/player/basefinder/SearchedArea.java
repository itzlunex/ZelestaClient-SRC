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

    public SearchedArea(List<SearchedArea.Clip> var1) {
        this.rects = List.copyOf(var1);
        int i = Integer.MAX_VALUE;
        int j = Integer.MAX_VALUE;
        int k = Integer.MIN_VALUE;
        int l = Integer.MIN_VALUE;

        for (SearchedArea.Clip searchedarea$clip : var1) {
            i = Math.min(i, searchedarea$clip.minX);
            j = Math.min(j, searchedarea$clip.minZ);
            k = Math.max(k, searchedarea$clip.maxX);
            l = Math.max(l, searchedarea$clip.maxZ);
        }

        this.x0 = Math.floorDiv(i, 4);
        this.z0 = Math.floorDiv(j, 4);
        this.width = Math.floorDiv(k, 4) - this.x0 + 1;
        this.depth = Math.floorDiv(l, 4) - this.z0 + 1;
        this.cells = new byte[this.width * this.depth];
        int j1 = 0;

        for (int k1 = 0; k1 < this.depth; k1++) {
            for (int i1 = 0; i1 < this.width; i1++) {
                double d0 = ((double)(this.x0 + i1) + 0.5) * 4.0;
                double d1 = ((double)(this.z0 + k1) + 0.5) * 4.0;

                for (SearchedArea.Clip searchedarea$clip1 : var1) {
                    if (searchedarea$clip1.contains(d0, d1)) {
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

    public int[] next(double var1, double var3, double var5) {
        while (this.intValue3 < this.list.size()) {
            int[] aint = this.list.get(this.intValue3);
            int[] aint1 = this.priv_rhb(aint[0], aint[1], var5);
            if (aint1 != null) {
                return aint1;
            }

            this.intValue3++;
        }

        return this.priv_zhb(var1, var3, var5);
    }

    public boolean contains(double var1, double var3) {
        int i = (int)Math.floor(var1 / 4.0) - this.x0;
        int j = (int)Math.floor(var3 / 4.0) - this.z0;
        if (i >= 0 && i < this.width && j >= 0 && j < this.depth && this.cells[j * this.width + i] != 0) {
            for (SearchedArea.Clip searchedarea$clip : this.rects) {
                if (searchedarea$clip.contains(var1, var3)) {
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

    public void lay(double var1, double var3, double var5) {
        List listx = List.of();
        double d0 = Double.MAX_VALUE;

        for (int i = 0; i < 8; i++) {
            List list1 = this.priv_qhb(var1, (i & 1) != 0, (i & 2) != 0, (i & 4) != 0);
            double d1 = 0.0;
            double d2 = var3;
            double d3 = var5;

            for (int j = 0; j < list1.size(); j++) {
                int[] aint = (int[])list1.get(j);
                d1 += Math.hypot((double)aint[0] - d2, (double)aint[1] - d3) * (j == 0 ? 0.15 : 1.0);
                d2 = (double)aint[0];
                d3 = (double)aint[1];
            }

            if (!list1.isEmpty() && d1 < d0) {
                d0 = d1;
                listx = list1;
            }
        }

        this.list = new ArrayList<>(listx);
        this.intValue3 = 0;
    }

    public boolean worth(int[] var1, double var2) {
        return this.priv_shb((double)var1[0] + 0.5, (double)var1[1] + 0.5, var2) > 0;
    }

    private int priv_shb(double var1, double var3, double var5) {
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

    private int[] priv_rhb(int var1, int var2, double var3) {
        if (this.pending(var1, var2)) {
            return new int[]{var1, var2};
        } else {
            int i = Math.floorDiv(var1, 4) - this.x0;
            int j = Math.floorDiv(var2, 4) - this.z0;
            int k = (int)Math.ceil(var3 / 4.0);
            double d0 = var3 * var3;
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

    public void retain(BaseSites.Callback_ra var1) {
        for (int i = 0; i < this.cells.length; i++) {
            if (this.cells[i] != 0 && !var1.includes(this.x0 + i % this.width >> 2, this.z0 + i / this.width >> 2)) {
                if (this.cells[i] == 2) {
                    this.intValue2--;
                }

                this.cells[i] = 0;
                this.intValue--;
            }
        }

        this.intValue = Math.max(1, this.intValue);
    }

    private List<int[]> priv_qhb(double var1, boolean var3, boolean var4, boolean var5) {
        int i = var3 ? this.width : this.depth;
        int j = var3 ? this.depth : this.width;
        double d0 = Math.max(6.0, var1 - 4.0);
        int k = Math.max(1, (int)Math.ceil((double)(i * 4 - 8) / (2.0 * d0)));
        double d1 = (double)i * 4.0 / (double)k;
        ArrayList arraylist = new ArrayList();
        boolean flag = var5;

        for (int l = 0; l < k; l++) {
            int i1 = var4 ? k - 1 - l : l;
            double d2 = ((double)i1 + 0.5) * d1;
            int j1 = Integer.MAX_VALUE;
            int k1 = Integer.MIN_VALUE;

            for (int l1 = 0; l1 < j; l1++) {
                for (int i2 = (int)Math.floor((d2 - d1 / 2.0) / 4.0); (double)i2 < (d2 + d1 / 2.0) / 4.0; i2++) {
                    if (i2 >= 0 && i2 < i && this.cells[var3 ? l1 * this.width + i2 : i2 * this.width + l1] == 1) {
                        j1 = Math.min(j1, l1);
                        k1 = Math.max(k1, l1);
                        break;
                    }
                }
            }

            if (k1 >= j1) {
                double d7 = Math.sqrt(Math.max(0.0, var1 * var1 - d1 * d1 / 4.0)) * 0.85;
                double d3 = (double)(j1 * 4) + d7;
                double d4 = (double)((k1 + 1) * 4) - d7;
                if (d3 > d4) {
                    d3 = d4 = (double)((j1 + k1 + 1) * 4) / 2.0;
                }

                double[] adouble = flag ? new double[]{d4, d3} : new double[]{d3, d4};

                for (int j2 = 0; j2 < (d4 - d3 < 3.0 ? 1 : 2); j2++) {
                    double d5 = var3 ? d2 : adouble[j2];
                    double d6 = var3 ? adouble[j2] : d2;
                    int k2 = this.x0 * 4 + (int)Math.floor(d5);
                    int l2 = this.z0 * 4 + (int)Math.floor(d6);
                    int[] aint = this.priv_rhb(k2, l2, var1);
                    if (aint != null) {
                        arraylist.add(aint);
                    }
                }

                flag = !flag;
            }
        }

        return arraylist;
    }

    private int[] priv_zhb(double var1, double var3, double var5) {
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
                        double d3 = (double)this.priv_shb(d1, d2, var5 * 0.9) / (Math.hypot(d1 - var1, d2 - var3) + 10.0);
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

    public void see(double var1, double var3, double var5) {
        int i = (int)Math.ceil(var5 / 4.0) + 1;
        int j = (int)Math.floor(var1 / 4.0) - this.x0;
        int k = (int)Math.floor(var3 / 4.0) - this.z0;

        for (int l = Math.max(0, k - i); l <= Math.min(this.depth - 1, k + i); l++) {
            for (int i1 = Math.max(0, j - i); i1 <= Math.min(this.width - 1, j + i); i1++) {
                int j1 = l * this.width + i1;
                if (this.cells[j1] == 1) {
                    double d0 = ((double)(this.x0 + i1) + 0.5) * 4.0 - var1;
                    double d1 = ((double)(this.z0 + l) + 0.5) * 4.0 - var3;
                    if (d0 * d0 + d1 * d1 <= var5 * var5) {
                        this.cells[j1] = 2;
                        this.intValue2++;
                    }
                }
            }
        }
    }

    public void known(SearchedArea.Callback_qh var1) {
        for (int i = 0; i < this.depth; i++) {
            for (int j = 0; j < this.width; j++) {
                int k = i * this.width + j;
                if ((this.cells[k] == 1 || this.cells[k] == 3) && var1.at(this.x0 + j, this.z0 + i)) {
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
        public boolean contains(double var1, double var3) {
            return var1 >= (double)this.minX && var1 < (double)(this.maxX + 1) && var3 >= (double)this.minZ && var3 < (double)(this.maxZ + 1);
        }

        public double middleZ() {
            return (double)(this.minZ + this.maxZ + 1) / 2.0;
        }

        public double middleX() {
            return (double)(this.minX + this.maxX + 1) / 2.0;
        }
    }
}

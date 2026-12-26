package zelesta.topka.features.module.impl.utils.cave;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class TunnelStretches {
    private static final double DOUBLE_VALUE = 3.0;
    private static final double DOUBLE_VALUE_2 = 5.6;
    private static final double DOUBLE_VALUE_3 = 7.0;
    private static final int INT_VALUE = 8;
    private static final int INT_VALUE_2 = 3;
    private static final double DOUBLE_VALUE_4 = 15.0;
    private static final double DOUBLE_VALUE_5 = 6.0;
    private int[] intValues = new int[0];
    private byte[] fields = new byte[16384];
    private byte[] fields2 = new byte[16384];
    private boolean[] flags = new boolean[16384];
    private boolean[] flags2 = new boolean[16384];
    private int stretches;
    private OpenSpace openSpace;
    private boolean flag;
    private double doubleValue;
    private double doubleValue2;
    private double doubleValue3;
    private int intValue;
    private boolean flag2;
    private static final int INT_VALUE_3 = 400;
    private final double[] doubleValues = new double[801];
    private final double[] doubleValues2 = new double[801];
    private final double[] doubleValues3 = new double[801];
    private final boolean[] flags3 = new boolean[801];
    private final double[] doubleValues4 = new double[801];

    public List<TunnelStretches.Tunnel> find(OpenSpace var1, boolean var2, double var3) {
        this.openSpace = var1;
        this.flag = var1.compared;
        this.priv_gnn(var1.compared ? var1.dug : var1.open);
        boolean flagx = var2 && this.flag;
        ArrayList arraylist = new ArrayList();
        int i = var1.wide;

        for (int j = 0; j < i * i; j++) {
            if ((j % i + j / i & 1) == 0) {
                for (int k = this.intValues[j]; k < this.intValues[j + 1]; k++) {
                    if (!this.flags[k] && !this.flags2[k] && this.fields2[k] >= (flagx ? 2 : 3)) {
                        TunnelStretches.Inner_np tunnelstretches$inner_np = this.priv_wnn(j % i, j / i, k, flagx);
                        if (tunnelstretches$inner_np != null) {
                            this.priv_bno(tunnelstretches$inner_np);
                            arraylist.add(tunnelstretches$inner_np);
                        } else {
                            this.priv_onn(j % i, j / i, this.fields[k]);
                        }
                    }
                }
            }
        }

        List<TunnelStretches.Tunnel> list = this.priv_tno(arraylist, var3);
        if (!var1.veiled) {
            return list;
        } else {
            ArrayList arraylist1 = new ArrayList();

            for (TunnelStretches.Tunnel tunnelstretches$tunnel : list) {
                if (var1.bare(tunnelstretches$tunnel.light()) < 0.3) {
                    arraylist1.add(tunnelstretches$tunnel);
                }
            }

            return arraylist1;
        }
    }

    private int priv_pnn(int var1, int var2, double var3, double var5) {
        int i = this.openSpace.wide;
        if (var1 >= 0 && var2 >= 0 && var1 < i && var2 < i) {
            int j = var2 * i + var1;
            int k = -1;

            for (int l = this.intValues[j]; l < this.intValues[j + 1]; l++) {
                double d0 = Math.abs((double)this.fields[l] - var3);
                if (d0 <= var5) {
                    var5 = d0;
                    k = l;
                }
            }

            return k;
        } else {
            return -1;
        }
    }

    private void priv_mnn(int var1) {
        int i = 400 + var1;
        this.doubleValues[i] = (this.doubleValue + this.doubleValue2) / 2.0;
        this.doubleValues3[i] = this.doubleValue2 - this.doubleValue + 0.5;
        this.doubleValues2[i] = this.doubleValue3;
    }

    private int priv_lnn(TunnelStretches.Inner_np var1, int var2, boolean var3) {
        int i = 0;
        int j = 0;

        for (int k = 0; k <= 400; k++) {
            int l = 400 + k * var2;
            this.flags3[l] = this.priv_nnn(var1, (double)(k * var2), var3);
            this.priv_mnn(k * var2);
            if (this.flags3[l]) {
                i = k;
                j = 0;
            } else if (++j > 3) {
                break;
            }
        }

        return i;
    }

    private boolean priv_aann(TunnelStretches.Inner_np var1) {
        double d0 = 0.0;
        double d1 = 0.0;
        double d2 = 0.0;
        double d3 = 0.0;
        double d4 = 0.0;
        double d5 = 0.0;
        double d6 = 0.0;

        for (int i = var1.from; i <= var1.to; i++) {
            int j = 400 + i;
            if (this.flags3[j]) {
                d0++;
                d1 += (double)i;
                d2 += (double)i * (double)i;
                d3 += this.doubleValues[j];
                d4 += (double)i * this.doubleValues[j];
                d5 += this.doubleValues2[j];
                d6 += (double)i * this.doubleValues2[j];
            }
        }

        double d14 = d2 - d1 * d1 / d0;
        if (!(d0 < 4.0) && !(d14 < 4.0)) {
            double d7 = (d4 - d1 * d3 / d0) / d14;
            double d8 = (d3 - d7 * d1) / d0;
            double d9 = (d6 - d1 * d5 / d0) / d14;
            double d10 = (d5 - d9 * d1) / d0;
            var1.x = var1.x - var1.uz * d8;
            var1.z = var1.z + var1.ux * d8;
            double d11 = var1.ux - var1.uz * d7;
            double d12 = var1.uz + var1.ux * d7;
            double d13 = Math.sqrt(d11 * d11 + d12 * d12);
            var1.ux = d11 / d13;
            var1.uz = d12 / d13;
            var1.rise = Math.clamp(d9, -1.2, 1.2);
            var1.floor = d10;
            return true;
        } else {
            return false;
        }
    }

    private boolean priv_fnn(int var1, int var2, int var3) {
        return OpenSpace.bit(this.openSpace.solid, var1 * 2, var2 - 1) && OpenSpace.bit(this.openSpace.solid, var1 * 2, var3);
    }

    private boolean priv_bbnn(TunnelStretches.Inner_np var1, boolean var2) {
        int i = var1.from;
        int j = var1.to;
        int k = 0;
        int l = j - i + 1;
        if ((double)l < 7.0) {
            return false;
        } else {
            int i1 = 0;
            int j1 = 0;
            int k1 = 0;
            int l1 = 0;
            int i2 = 0;
            int j2 = 0;
            int k2 = 0;
            double d0 = 0.0;

            for (int l2 = i; l2 <= j; l2++) {
                int i3 = 400 + l2;
                this.flags3[i3] = this.priv_nnn(var1, (double)l2, var2);
                this.priv_mnn(l2);
                if (this.flags3[i3]) {
                    this.doubleValues4[k++] = this.doubleValues3[i3];
                    i1 += this.intValue >= 3 ? 1 : 0;
                    k2 += this.flag2 && Math.abs(this.doubleValues[i3]) <= 1.0 ? 1 : 0;
                    d0 += Math.abs(this.doubleValues[i3]);
                    double d1 = var1.x + var1.ux * (double)l2;
                    double d2 = var1.z + var1.uz * (double)l2;
                    int k3 = (int)Math.round(this.doubleValue3);
                    j1 += (this.priv_ano(d1, d2, var1, this.doubleValue - 1.0, k3) ? 1 : 0)
                        + (this.priv_ano(d1, d2, var1, this.doubleValue2 + 1.0, k3) ? 1 : 0);
                    double d3 = this.doubleValues[i3];
                    int l3 = (int)Math.floor(d1 - var1.uz * d3);
                    int i4 = (int)Math.floor(d2 + var1.ux * d3);
                    int j4 = this.priv_pnn(l3, i4, this.doubleValue3, 2.5);
                    if (j4 >= 0) {
                        int k4 = this.fields[j4] + this.fields2[j4];
                        k1 += this.openSpace.is(this.openSpace.solid, l3, this.fields[j4] - 1, i4) && this.openSpace.is(this.openSpace.solid, l3, k4, i4)
                            ? 1
                            : 0;
                        j2 += this.flags[j4] ? 1 : 0;
                    }

                    for (int l5 = 0; l5 < 5; l5++) {
                        double d4 = l5 == 0
                            ? this.doubleValue - 0.8
                            : (l5 == 1 ? this.doubleValue2 + 0.8 : (l5 == 2 ? this.doubleValue : (l5 == 3 ? this.doubleValue2 : d3)));
                        int l4 = (int)Math.floor(d1 - var1.uz * d4);
                        int i5 = (int)Math.floor(d2 + var1.ux * d4);

                        for (int j5 = k3 - 1; j5 <= k3 + 3; j5++) {
                            if (this.openSpace.is(this.openSpace.solid, l4, j5, i5)) {
                                l1 += this.openSpace.is(this.openSpace.shaft, l4, j5, i5) ? 1 : 0;
                                i2 += this.openSpace.is(this.openSpace.hall, l4, j5, i5) ? 1 : 0;
                            }
                        }
                    }
                }
            }

            if (k >= 5 && !((double)k < 0.78 * (double)l) && !((double)j2 > 0.5 * (double)k)) {
                Arrays.sort(this.doubleValues4, 0, k);
                double d5 = this.doubleValues4[k / 2];
                int k5 = 0;

                for (int j3 = 0; j3 < k; j3++) {
                    k5 += Math.abs(this.doubleValues4[j3] - d5) <= 1.1 ? 1 : 0;
                }

                var1.width = d5;
                var1.drill = d5 >= 3.0 * Math.max(Math.abs(var1.ux), Math.abs(var1.uz)) - 0.45 && (double)i1 >= 0.75 * (double)k;
                if ((double)l < 7.0 + d5 || d0 / (double)k > 0.8) {
                    return false;
                } else if ((double)l1 > 0.45 * (double)k || (double)i2 > 1.2 * (double)k) {
                    return false;
                } else if (!var1.drill && !var2) {
                    return false;
                } else {
                    return this.flag
                        ? (double)k5 >= 0.62 * (double)k && (double)j1 >= 0.8 * (double)k && (double)k1 >= 0.4 * (double)k
                        : Math.abs(var1.rise) < 0.03
                            && l >= 16
                            && (double)k >= 0.9 * (double)l
                            && (double)k2 >= 0.88 * (double)k
                            && (double)k5 >= 0.88 * (double)k
                            && (double)j1 >= 1.7 * (double)k
                            && (double)k1 >= 0.94 * (double)k;
                }
            } else {
                return false;
            }
        }
    }

    private boolean priv_nnn(TunnelStretches.Inner_np var1, double var2, boolean var4) {
        double d0 = var1.x + var1.ux * var2;
        double d1 = var1.z + var1.uz * var2;
        double d2 = var1.floor + var1.rise * var2;
        this.doubleValue = this.doubleValue2 = 0.0;
        this.doubleValue3 = d2;
        double d3 = 1.3 + Math.abs(var1.rise);
        int i = 0;
        int j = -1;

        for (int k = 0; k <= 4 && j < 0; k++) {
            i = (k & 1) == 0 ? k / 2 : -(k + 1) / 2;
            j = this.priv_ynn(d0, d1, var1, i, d2, d3);
        }

        if (j < 0) {
            return false;
        } else {
            int i2 = i;
            int l = i;
            byte b0 = this.fields2[j];
            int i1 = this.fields[j];
            int j1 = i1;
            int k1 = b0;
            double d4 = (double)this.fields[j];

            double d5;
            for (d5 = 1.0; l - i < 8 && (j = this.priv_ynn(d0, d1, var1, l + 1, d2, d3)) >= 0; d5++) {
                l++;
                d4 += (double)this.fields[j];
                b0 += this.fields2[j];
                i1 = Math.min(i1, this.fields[j]);
                j1 = Math.max(j1, this.fields[j]);
                k1 = Math.max(k1, this.fields2[j]);
            }

            while (i - i2 < 8 && (j = this.priv_ynn(d0, d1, var1, i2 - 1, d2, d3)) >= 0) {
                i2--;
                d4 += (double)this.fields[j];
                b0 += this.fields2[j];
                i1 = Math.min(i1, this.fields[j]);
                j1 = Math.max(j1, this.fields[j]);
                k1 = Math.max(k1, this.fields2[j]);
                d5++;
            }

            this.doubleValue = (double)i2 * 0.5;
            this.doubleValue2 = (double)l * 0.5;
            this.doubleValue3 = d4 / d5;
            this.intValue = (int)Math.round((double)b0 / d5);
            int l1 = Math.abs(var1.rise) > 0.08 ? 1 : 0;
            this.flag2 = j1 - i1 <= l1 && k1 <= 3 + l1;
            double d6 = this.doubleValue2 - this.doubleValue + 0.5;
            return d6 <= 6.0 && (var4 || d6 >= 1.5);
        }
    }

    private int priv_ynn(double var1, double var3, TunnelStretches.Inner_np var5, int var6, double var7, double var9) {
        double d0 = (double)var6 * 0.5;
        return this.priv_pnn((int)Math.floor(var1 - var5.uz * d0), (int)Math.floor(var3 + var5.ux * d0), var7, var9);
    }

    private boolean priv_ano(double var1, double var3, TunnelStretches.Inner_np var5, double var6, int var8) {
        for (double d0 = 0.0; d0 <= 0.5; d0 += 0.5) {
            double d1 = var6 < 0.0 ? var6 - d0 : var6 + d0;
            int i = (int)Math.floor(var1 - var5.uz * d1);
            int j = (int)Math.floor(var3 + var5.ux * d1);
            if (this.openSpace.is(this.openSpace.solid, i, var8, j) && this.openSpace.is(this.openSpace.solid, i, var8 + 1, j)) {
                return true;
            }
        }

        return false;
    }

    private static int priv_cno(int[] var0, int var1) {
        while (var0[var1] != var1) {
            var1 = var0[var1] = var0[var0[var1]];
        }

        return var1;
    }

    private TunnelStretches.Tunnel priv_jno(List<TunnelStretches.Inner_np> var1, int[][] var2, int var3, boolean var4) {
        ArrayList arraylist = new ArrayList();
        Int2IntOpenHashMap int2intopenhashmap = new Int2IntOpenHashMap();
        double d0 = 0.0;
        double d1 = 0.0;
        double d2 = 0.0;
        double d3 = 0.0;
        double d4 = 0.0;
        double d5 = 0.0;
        TunnelStretches.Mode_qa tunnelstretches$mode_qa = this.priv_hno(var1.get(var3), var4);
        int i = var3;

        while (true) {
            TunnelStretches.Inner_np tunnelstretches$inner_np = var1.get(i);
            tunnelstretches$inner_np.used = true;
            double d6 = tunnelstretches$inner_np.length();
            d1 += d6;
            d0 += d6;
            d2 += tunnelstretches$inner_np.width * d6;
            d5 += tunnelstretches$inner_np.drill ? d6 : 0.0;
            double d7 = Math.toDegrees(Math.atan2(Math.abs(tunnelstretches$inner_np.uz), Math.abs(tunnelstretches$inner_np.ux)));
            d3 += Math.min(d7, 90.0 - d7) * d6;
            d4 += Math.toDegrees(Math.atan(Math.abs(tunnelstretches$inner_np.rise))) * d6;
            double[] adouble = new double[]{tunnelstretches$inner_np.endX(var4), tunnelstretches$inner_np.endY(var4), tunnelstretches$inner_np.endZ(var4)};
            double[] adouble1 = new double[]{tunnelstretches$inner_np.endX(!var4), tunnelstretches$inner_np.endY(!var4), tunnelstretches$inner_np.endZ(!var4)};
            if (!arraylist.isEmpty()) {
                double[] adouble2 = (double[])arraylist.get(arraylist.size() - 1);
                double d8 = Math.sqrt(
                    (adouble[0] - adouble2[0]) * (adouble[0] - adouble2[0])
                        + (adouble[1] - adouble2[1]) * (adouble[1] - adouble2[1])
                        + (adouble[2] - adouble2[2]) * (adouble[2] - adouble2[2])
                );
                d0 += d8;
                if (d8 < 5.0) {
                    for (int k = 0; k < 3; k++) {
                        adouble2[k] = (adouble2[k] + adouble[k]) / 2.0;
                    }
                } else {
                    arraylist.add(adouble);
                }
            } else {
                arraylist.add(adouble);
            }

            arraylist.add(adouble1);
            this.priv_kno(tunnelstretches$inner_np, int2intopenhashmap, d0 - d6, var4);
            int j1 = var2[i][var4 ? 0 : 1];
            if (j1 < 0) {
                TunnelStretches.Mode_qa tunnelstretches$mode_qa1 = this.priv_hno(tunnelstretches$inner_np, !var4);
                int j = arraylist.size();
                double[] adouble5 = new double[j];
                double[] adouble3 = new double[j];
                double[] adouble4 = new double[j];

                for (int l = 0; l < j; l++) {
                    adouble5[l] = (double)this.openSpace.originX + ((double[])arraylist.get(l))[0];
                    adouble3[l] = (double)this.openSpace.base + ((double[])arraylist.get(l))[1];
                    adouble4[l] = (double)this.openSpace.originZ + ((double[])arraylist.get(l))[2];
                }

                int[] aint1 = int2intopenhashmap.keySet().toIntArray();
                int[] aint = new int[aint1.length];

                for (int i1 = 0; i1 < aint1.length; i1++) {
                    aint[i1] = int2intopenhashmap.get(aint1[i1]);
                }

                return new TunnelStretches.Tunnel(
                    adouble5, adouble3, adouble4, d0, d2 / d1, d5 > d1 * 0.4, d3 / d1, d4 / d1, tunnelstretches$mode_qa, tunnelstretches$mode_qa1, aint1, aint
                );
            }

            i = j1 >> 1;
            var4 = (j1 & 1) != 0;
        }
    }

    private TunnelStretches.Mode_qa priv_hno(TunnelStretches.Inner_np var1, boolean var2) {
        int i = var2 ? 1 : -1;
        int j = var2 ? var1.to : var1.from;
        int k = 0;
        int l = 0;

        for (int i1 = 1; i1 <= 3; i1++) {
            double d0 = (double)j + (double)i * ((double)i1 + 0.5);
            int j1 = (int)Math.floor(var1.x + var1.ux * d0);
            int k1 = (int)Math.floor(var1.z + var1.uz * d0);
            int l1 = (int)Math.round(var1.floor + var1.rise * d0) + 1;
            if (this.openSpace.is(this.openSpace.solid, j1, l1, k1)) {
                k++;
            } else if (!this.openSpace.is(this.openSpace.open, j1, l1, k1) && !this.openSpace.is(this.openSpace.lava, j1, l1, k1)) {
                l++;
            }
        }

        return k >= 2 ? TunnelStretches.Mode_qa.DEAD : (l >= 2 ? TunnelStretches.Mode_qa.EDGE : TunnelStretches.Mode_qa.OPEN);
    }

    private void priv_kno(TunnelStretches.Inner_np var1, Int2IntOpenHashMap var2, double var3, boolean var5) {
        double d0 = var1.width / 2.0 + 0.5;

        for (int i = var1.from; i <= var1.to; i++) {
            double d1 = var1.x + var1.ux * (double)i;
            double d2 = var1.z + var1.uz * (double)i;
            double d3 = var1.floor + var1.rise * (double)i;

            for (double d4 = -d0; d4 <= d0; d4 += 0.5) {
                int j = (int)Math.floor(d1 - var1.uz * d4);
                int k = (int)Math.floor(d2 + var1.ux * d4);
                int l = this.priv_pnn(j, k, d3, 2.0 + Math.abs(var1.rise));
                if (l >= 0) {
                    for (int i1 = this.fields[l]; i1 < this.fields[l] + this.fields2[l]; i1++) {
                        var2.putIfAbsent(j & -2 | (k & -2) << 9 | (i1 & -2) << 18, (int)(var3 + (double)(var5 ? var1.to - i : i - var1.from)));
                    }
                }
            }
        }
    }

    public int stretches() {
        return this.stretches;
    }

    private void priv_onn(int var1, int var2, int var3) {
        for (int i = 0; i < 9; i++) {
            int j = this.priv_pnn(var1 + i % 3 - 1, var2 + i / 3 - 1, (double)var3, 1.0);
            if (j >= 0) {
                this.flags2[j] = true;
            }
        }
    }

    private TunnelStretches.Inner_np priv_wnn(int var1, int var2, int var3, boolean var4) {
        TunnelStretches.Inner_np tunnelstretches$inner_np = new TunnelStretches.Inner_np();
        byte b0 = this.fields[var3];
        double d0 = 0.0;
        double d1 = 0.0;
        double d2 = 0.0;
        double d3 = 0.0;
        double d4 = 0.0;
        double d5 = 0.0;
        double d6 = 0.0;
        double d7 = 0.0;
        double d8 = 0.0;

        for (int i = -6; i <= 6; i++) {
            for (int j = -6; j <= 6; j++) {
                int k = Math.max(Math.abs(j), Math.abs(i));
                int l = this.priv_pnn(var1 + j, var2 + i, (double)b0, 1.0 + (double)k * 0.75);
                if (l >= 0 && this.fields2[l] >= (var4 ? 2 : 3)) {
                    double d9 = (double)(this.fields[l] - b0);
                    d0++;
                    d1 += (double)j;
                    d2 += (double)i;
                    d3 += (double)(j * j);
                    d4 += (double)(i * i);
                    d5 += (double)(j * i);
                    d6 += d9;
                    d7 += (double)j * d9;
                    d8 += (double)i * d9;
                }
            }
        }

        if (!(d0 < 7.0) && !(d0 > 110.0)) {
            double d17 = d1 / d0;
            double d18 = d2 / d0;
            double d19 = d3 / d0 - d17 * d17;
            double d10 = d4 / d0 - d18 * d18;
            double d11 = d5 / d0 - d17 * d18;
            double d12 = (d19 + d10) / 2.0;
            double d13 = Math.sqrt((d19 - d10) * (d19 - d10) / 4.0 + d11 * d11);
            if (d12 - d13 > 0.42 * (d12 + d13)) {
                return null;
            } else {
                double d14 = 0.5 * Math.atan2(2.0 * d11, d19 - d10);
                tunnelstretches$inner_np.ux = Math.cos(d14);
                tunnelstretches$inner_np.uz = Math.sin(d14);
                tunnelstretches$inner_np.x = (double)var1 + 0.5 + d17;
                tunnelstretches$inner_np.z = (double)var2 + 0.5 + d18;
                double d15 = d6 / d0;
                double d16 = (d7 / d0 - d17 * d15) * tunnelstretches$inner_np.ux + (d8 / d0 - d18 * d15) * tunnelstretches$inner_np.uz;
                tunnelstretches$inner_np.rise = Math.clamp(d16 / Math.max(0.5, d12 + d13), -1.2, 1.2);
                tunnelstretches$inner_np.floor = (double)b0 + d15;

                for (int i1 = 0; i1 < 7; i1++) {
                    int j1 = this.priv_lnn(tunnelstretches$inner_np, 1, var4);
                    int k1 = -this.priv_lnn(tunnelstretches$inner_np, -1, var4);
                    if (j1 - k1 < 4) {
                        return null;
                    }

                    boolean flagx = k1 < tunnelstretches$inner_np.from || j1 > tunnelstretches$inner_np.to;
                    tunnelstretches$inner_np.from = k1;
                    tunnelstretches$inner_np.to = j1;
                    if (!this.priv_aann(tunnelstretches$inner_np) || !flagx && i1 > 0) {
                        break;
                    }
                }

                return this.priv_bbnn(tunnelstretches$inner_np, var4) ? tunnelstretches$inner_np : null;
            }
        } else {
            return null;
        }
    }

    private void priv_bno(TunnelStretches.Inner_np var1) {
        double d0 = var1.width / 2.0 + 1.0;

        for (int i = var1.from - 1; i <= var1.to + 1; i++) {
            double d1 = var1.x + var1.ux * (double)i;
            double d2 = var1.z + var1.uz * (double)i;
            double d3 = var1.floor + var1.rise * (double)i;

            for (double d4 = -d0; d4 <= d0; d4 += 0.5) {
                int j = this.priv_pnn((int)Math.floor(d1 - var1.uz * d4), (int)Math.floor(d2 + var1.ux * d4), d3, 2.0 + Math.abs(var1.rise));
                if (j >= 0) {
                    this.flags[j] = true;
                }
            }
        }
    }

    private List<TunnelStretches.Tunnel> priv_tno(List<TunnelStretches.Inner_np> var1, double var2) {
        int i = var1.size();
        ArrayList<TunnelStretches.Data_rm> arraylist = new ArrayList<>();

        for (int j = 0; j < i; j++) {
            for (int k = j + 1; k < i; k++) {
                TunnelStretches.Inner_np tunnelstretches$inner_np = var1.get(j);
                TunnelStretches.Inner_np tunnelstretches$inner_np1 = var1.get(k);
                if (tunnelstretches$inner_np.drill == tunnelstretches$inner_np1.drill
                    || !(Math.abs(tunnelstretches$inner_np.width - tunnelstretches$inner_np1.width) > 1.5)) {
                    for (int l = 0; l < 4; l++) {
                        boolean flagx = (l & 1) != 0;
                        boolean flag1 = (l & 2) != 0;
                        double d0 = tunnelstretches$inner_np1.endX(flag1) - tunnelstretches$inner_np.endX(flagx);
                        double d1 = tunnelstretches$inner_np1.endZ(flag1) - tunnelstretches$inner_np.endZ(flagx);
                        double d2 = tunnelstretches$inner_np1.endY(flag1) - tunnelstretches$inner_np.endY(flagx);
                        double d3 = Math.sqrt(d0 * d0 + d1 * d1);
                        if (!(d3 > 15.0) && !(Math.abs(d2) > 3.5 + d3 * 0.6)) {
                            double d4 = flagx ? tunnelstretches$inner_np.ux : -tunnelstretches$inner_np.ux;
                            double d5 = flagx ? tunnelstretches$inner_np.uz : -tunnelstretches$inner_np.uz;
                            double d6 = flag1 ? -tunnelstretches$inner_np1.ux : tunnelstretches$inner_np1.ux;
                            double d7 = flag1 ? -tunnelstretches$inner_np1.uz : tunnelstretches$inner_np1.uz;
                            double d8 = d4 * d6 + d5 * d7;
                            boolean flag2x = d8 > 0.9 && (d3 < 3.0 || (d0 * d4 + d1 * d5) / d3 > 0.85);
                            if (flag2x || d3 <= 6.0 && d8 > -0.35) {
                                arraylist.add(new TunnelStretches.Data_rm(j, flagx, k, flag1, d3 + (1.0 - d8) * 6.0 + Math.abs(d2)));
                            }
                        }
                    }
                }
            }
        }

        arraylist.sort((var0, var1x) -> Double.compare(var0.cost, var1x.cost));
        int[][] aint = new int[i][2];
        int[] aint1 = new int[i];

        for (int i1 = 0; i1 < i; aint1[i1] = i1++) {
            aint[i1][0] = aint[i1][1] = -1;
        }

        for (TunnelStretches.Data_rm tunnelstretches$data_rm : arraylist) {
            int k1 = tunnelstretches$data_rm.aFar ? 1 : 0;
            int l1 = tunnelstretches$data_rm.bFar ? 1 : 0;
            if (aint[tunnelstretches$data_rm.a][k1] < 0
                && aint[tunnelstretches$data_rm.b][l1] < 0
                && priv_cno(aint1, tunnelstretches$data_rm.a) != priv_cno(aint1, tunnelstretches$data_rm.b)) {
                aint[tunnelstretches$data_rm.a][k1] = tunnelstretches$data_rm.b << 1 | l1;
                aint[tunnelstretches$data_rm.b][l1] = tunnelstretches$data_rm.a << 1 | k1;
                aint1[priv_cno(aint1, tunnelstretches$data_rm.a)] = priv_cno(aint1, tunnelstretches$data_rm.b);
            }
        }

        ArrayList<TunnelStretches.Tunnel> arraylist1 = new ArrayList<>();

        for (int j1 = 0; j1 < i; j1++) {
            TunnelStretches.Inner_np tunnelstretches$inner_np2 = var1.get(j1);
            if (!tunnelstretches$inner_np2.used && (aint[j1][0] < 0 || aint[j1][1] < 0)) {
                TunnelStretches.Tunnel tunnelstretches$tunnel = this.priv_jno(var1, aint, j1, aint[j1][0] >= 0);
                if (tunnelstretches$tunnel.length >= var2) {
                    arraylist1.add(tunnelstretches$tunnel);
                }
            }
        }

        arraylist1.sort((var0, var1x) -> Double.compare(var1x.length, var0.length));
        return arraylist1;
    }

    private void priv_gnn(long[] var1) {
        int i = this.openSpace.wide * this.openSpace.wide;
        if (this.intValues.length != i + 1) {
            this.intValues = new int[i + 1];
        }

        int j = 0;

        for (int k = 0; k < i; k++) {
            this.intValues[k] = j;
            long l = var1[k * 2] & ~this.openSpace.hall[k * 2];
            long i1 = var1[k * 2 + 1] & ~this.openSpace.hall[k * 2 + 1];

            while ((l | i1) != 0L) {
                int j1 = l != 0L ? Long.numberOfTrailingZeros(l) : 64 + Long.numberOfTrailingZeros(i1);
                int k1 = j1;

                while (k1 < 128 && ((k1 < 64 ? l : i1) >>> k1 & 1L) != 0L) {
                    k1++;
                }

                l &= ~CaveLabels.under(k1, 0);
                i1 &= ~CaveLabels.under(k1, 1);
                if (k1 - j1 >= 2 && k1 - j1 <= (this.flag ? 6 : 4) && (this.flag || this.priv_fnn(k, j1, k1))) {
                    if (j == this.fields.length) {
                        this.fields = Arrays.copyOf(this.fields, j * 2);
                        this.fields2 = Arrays.copyOf(this.fields2, j * 2);
                        this.flags = new boolean[j * 2];
                        this.flags2 = new boolean[j * 2];
                    }

                    this.fields[j] = (byte)j1;
                    this.fields2[j++] = (byte)(k1 - j1);
                }
            }
        }

        this.intValues[i] = j;
        this.stretches = j;
        Arrays.fill(this.flags, 0, j, false);
        Arrays.fill(this.flags2, 0, j, false);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_rm(int a, boolean aFar, int b, boolean bFar, double cost) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_np {
        public double x;
        public double z;
        public double ux;
        public double uz;
        public double floor;
        public double rise;
        public int from;
        public int to;
        public double width;
        public boolean drill;
        public boolean used;

        public double length() {
            double d0 = (double)(this.to - this.from + 1);
            return d0 * Math.sqrt(1.0 + this.rise * this.rise);
        }

        public double endX(boolean var1) {
            return this.x + this.ux * (double)(var1 ? this.to : this.from);
        }

        public double endZ(boolean var1) {
            return this.z + this.uz * (double)(var1 ? this.to : this.from);
        }

        public double endY(boolean var1) {
            return this.floor + this.rise * (double)(var1 ? this.to : this.from);
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_qa {
        DEAD,
        OPEN,
        EDGE;
    }

    @Environment(EnvType.CLIENT)
    public static record Tunnel(
        double[] x,
        double[] y,
        double[] z,
        double length,
        double width,
        boolean drill,
        double slant,
        double climb,
        TunnelStretches.Mode_qa from,
        TunnelStretches.Mode_qa to,
        int[] light,
        int[] along
    ) {
        public double middle(double[] var1) {
            double d0 = this.length / 2.0;

            for (int i = 1; i < var1.length; i++) {
                double d1 = Math.sqrt(priv_gnm(this.x[i] - this.x[i - 1]) + priv_gnm(this.y[i] - this.y[i - 1]) + priv_gnm(this.z[i] - this.z[i - 1]));
                if (d0 <= d1 || i == var1.length - 1) {
                    double d2 = d1 < 1.0E-6 ? 0.0 : Math.min(1.0, d0 / d1);
                    return var1[i - 1] + (var1[i] - var1[i - 1]) * d2;
                }

                d0 -= d1;
            }

            return var1[0];
        }

        private static double priv_gnm(double var0) {
            return var0 * var0;
        }
    }
}

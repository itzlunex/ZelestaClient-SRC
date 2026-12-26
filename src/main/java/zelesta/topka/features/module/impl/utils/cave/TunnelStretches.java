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
    private boolean compared;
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

    public List<TunnelStretches.Tunnel> find(OpenSpace openSpace, boolean narrow, double shortest) {
        this.openSpace = openSpace;
        this.compared = openSpace.compared;
        this.computeRuns(openSpace.compared ? openSpace.dug : openSpace.open);
        boolean flagx = narrow && this.compared;
        ArrayList list = new ArrayList();
        int wide = openSpace.wide;

        for (int j = 0; j < wide * wide; j++) {
            if ((j % wide + j / wide & 1) == 0) {
                for (int k = this.intValues[j]; k < this.intValues[j + 1]; k++) {
                    if (!this.flags[k] && !this.flags2[k] && this.fields2[k] >= (flagx ? 2 : 3)) {
                        TunnelStretches.Inner_np inner = this.traceStretch(j % wide, j / wide, k, flagx);
                        if (inner != null) {
                            this.markStretch(inner);
                            list.add(inner);
                        } else {
                            this.markAround(j % wide, j / wide, this.fields[k]);
                        }
                    }
                }
            }
        }

        List<TunnelStretches.Tunnel> list2 = this.linkStretches(list, shortest);
        if (!openSpace.veiled) {
            return list2;
        } else {
            ArrayList list3 = new ArrayList();

            for (TunnelStretches.Tunnel tunnel : list2) {
                if (openSpace.bare(tunnel.light()) < 0.3) {
                    list3.add(tunnel);
                }
            }

            return list3;
        }
    }

    private int floorIndexAt(int var1, int var2, double var3, double var5) {
        int wide = this.openSpace.wide;
        if (var1 >= 0 && var2 >= 0 && var1 < wide && var2 < wide) {
            int j = var2 * wide + var1;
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

    private void recordSample(int from) {
        int i = 400 + from;
        this.doubleValues[i] = (this.doubleValue + this.doubleValue2) / 2.0;
        this.doubleValues3[i] = this.doubleValue2 - this.doubleValue + 0.5;
        this.doubleValues2[i] = this.doubleValue3;
    }

    private int countMatching(TunnelStretches.Inner_np inner, int var2, boolean var3) {
        int i = 0;
        int j = 0;

        for (int k = 0; k <= 400; k++) {
            int l = 400 + k * var2;
            this.flags3[l] = this.sampleAt(inner, (double)(k * var2), var3);
            this.recordSample(k * var2);
            if (this.flags3[l]) {
                i = k;
                j = 0;
            } else if (++j > 3) {
                break;
            }
        }

        return i;
    }

    private boolean fitCenterLine(TunnelStretches.Inner_np inner) {
        double d0 = 0.0;
        double d1 = 0.0;
        double d2 = 0.0;
        double d3 = 0.0;
        double d4 = 0.0;
        double d5 = 0.0;
        double d6 = 0.0;

        for (int from = inner.from; from <= inner.to; from++) {
            int j = 400 + from;
            if (this.flags3[j]) {
                d0++;
                d1 += (double)from;
                d2 += (double)from * (double)from;
                d3 += this.doubleValues[j];
                d4 += (double)from * this.doubleValues[j];
                d5 += this.doubleValues2[j];
                d6 += (double)from * this.doubleValues2[j];
            }
        }

        double d14 = d2 - d1 * d1 / d0;
        if (!(d0 < 4.0) && !(d14 < 4.0)) {
            double d7 = (d4 - d1 * d3 / d0) / d14;
            double d8 = (d3 - d7 * d1) / d0;
            double d9 = (d6 - d1 * d5 / d0) / d14;
            double floor = (d5 - d9 * d1) / d0;
            inner.x = inner.x - inner.uz * d8;
            inner.z = inner.z + inner.ux * d8;
            double d11 = inner.ux - inner.uz * d7;
            double d12 = inner.uz + inner.ux * d7;
            double length = Math.sqrt(d11 * d11 + d12 * d12);
            inner.ux = d11 / length;
            inner.uz = d12 / length;
            inner.rise = Math.clamp(d9, -1.2, 1.2);
            inner.floor = floor;
            return true;
        } else {
            return false;
        }
    }

    private boolean isWallBlocked(int var1, int var2, int var3) {
        return OpenSpace.bit(this.openSpace.solid, var1 * 2, var2 - 1) && OpenSpace.bit(this.openSpace.solid, var1 * 2, var3);
    }

    private boolean trimStretch(TunnelStretches.Inner_np inner, boolean var2) {
        int from = inner.from;
        int to = inner.to;
        int k = 0;
        int l = to - from + 1;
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

            for (int from2 = from; from2 <= to; from2++) {
                int i3 = 400 + from2;
                this.flags3[i3] = this.sampleAt(inner, (double)from2, var2);
                this.recordSample(from2);
                if (this.flags3[i3]) {
                    this.doubleValues4[k++] = this.doubleValues3[i3];
                    i1 += this.intValue >= 3 ? 1 : 0;
                    k2 += this.flag2 && Math.abs(this.doubleValues[i3]) <= 1.0 ? 1 : 0;
                    d0 += Math.abs(this.doubleValues[i3]);
                    double d1 = inner.x + inner.ux * (double)from2;
                    double d2 = inner.z + inner.uz * (double)from2;
                    int k3 = (int)Math.round(this.doubleValue3);
                    j1 += (this.isSolidAt(d1, d2, inner, this.doubleValue - 1.0, k3) ? 1 : 0)
                        + (this.isSolidAt(d1, d2, inner, this.doubleValue2 + 1.0, k3) ? 1 : 0);
                    double d3 = this.doubleValues[i3];
                    int l3 = (int)Math.floor(d1 - inner.uz * d3);
                    int i4 = (int)Math.floor(d2 + inner.ux * d3);
                    int j4 = this.floorIndexAt(l3, i4, this.doubleValue3, 2.5);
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
                        int l4 = (int)Math.floor(d1 - inner.uz * d4);
                        int i5 = (int)Math.floor(d2 + inner.ux * d4);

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
                double width = this.doubleValues4[k / 2];
                int k5 = 0;

                for (int j3 = 0; j3 < k; j3++) {
                    k5 += Math.abs(this.doubleValues4[j3] - width) <= 1.1 ? 1 : 0;
                }

                inner.width = width;
                inner.drill = width >= 3.0 * Math.max(Math.abs(inner.ux), Math.abs(inner.uz)) - 0.45 && (double)i1 >= 0.75 * (double)k;
                if ((double)l < 7.0 + width || d0 / (double)k > 0.8) {
                    return false;
                } else if ((double)l1 > 0.45 * (double)k || (double)i2 > 1.2 * (double)k) {
                    return false;
                } else if (!inner.drill && !var2) {
                    return false;
                } else {
                    return this.compared
                        ? (double)k5 >= 0.62 * (double)k && (double)j1 >= 0.8 * (double)k && (double)k1 >= 0.4 * (double)k
                        : Math.abs(inner.rise) < 0.03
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

    private boolean sampleAt(TunnelStretches.Inner_np inner, double from, boolean var4) {
        double d0 = inner.x + inner.ux * from;
        double d1 = inner.z + inner.uz * from;
        double d2 = inner.floor + inner.rise * from;
        this.doubleValue = this.doubleValue2 = 0.0;
        this.doubleValue3 = d2;
        double d3 = 1.3 + Math.abs(inner.rise);
        int i = 0;
        int j = -1;

        for (int k = 0; k <= 4 && j < 0; k++) {
            i = (k & 1) == 0 ? k / 2 : -(k + 1) / 2;
            j = this.floorAtOffset(d0, d1, inner, i, d2, d3);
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
            for (d5 = 1.0; l - i < 8 && (j = this.floorAtOffset(d0, d1, inner, l + 1, d2, d3)) >= 0; d5++) {
                l++;
                d4 += (double)this.fields[j];
                b0 += this.fields2[j];
                i1 = Math.min(i1, this.fields[j]);
                j1 = Math.max(j1, this.fields[j]);
                k1 = Math.max(k1, this.fields2[j]);
            }

            while (i - i2 < 8 && (j = this.floorAtOffset(d0, d1, inner, i2 - 1, d2, d3)) >= 0) {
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
            int l1 = Math.abs(inner.rise) > 0.08 ? 1 : 0;
            this.flag2 = j1 - i1 <= l1 && k1 <= 3 + l1;
            double d6 = this.doubleValue2 - this.doubleValue + 0.5;
            return d6 <= 6.0 && (var4 || d6 >= 1.5);
        }
    }

    private int floorAtOffset(double var1, double var3, TunnelStretches.Inner_np inner, int var6, double var7, double var9) {
        double d0 = (double)var6 * 0.5;
        return this.floorIndexAt((int)Math.floor(var1 - inner.uz * d0), (int)Math.floor(var3 + inner.ux * d0), var7, var9);
    }

    private boolean isSolidAt(double var1, double var3, TunnelStretches.Inner_np inner, double var6, int var8) {
        for (double d0 = 0.0; d0 <= 0.5; d0 += 0.5) {
            double d1 = var6 < 0.0 ? var6 - d0 : var6 + d0;
            int i = (int)Math.floor(var1 - inner.uz * d1);
            int j = (int)Math.floor(var3 + inner.ux * d1);
            if (this.openSpace.is(this.openSpace.solid, i, var8, j) && this.openSpace.is(this.openSpace.solid, i, var8 + 1, j)) {
                return true;
            }
        }

        return false;
    }

    private static int findRoot(int[] var0, int b) {
        while (var0[b] != b) {
            b = var0[b] = var0[var0[b]];
        }

        return b;
    }

    private TunnelStretches.Tunnel buildTunnel(List<TunnelStretches.Inner_np> list, int[][] var2, int var3, boolean bFar) {
        ArrayList list2 = new ArrayList();
        Int2IntOpenHashMap int2IntOpenHashMap = new Int2IntOpenHashMap();
        double d0 = 0.0;
        double d1 = 0.0;
        double d2 = 0.0;
        double d3 = 0.0;
        double d4 = 0.0;
        double d5 = 0.0;
        TunnelStretches.Mode_qa from = this.endKind(list.get(var3), bFar);
        int i = var3;

        while (true) {
            TunnelStretches.Inner_np inner = list.get(i);
            inner.used = true;
            double length = inner.length();
            d1 += length;
            d0 += length;
            d2 += inner.width * length;
            d5 += inner.drill ? length : 0.0;
            double angle = Math.toDegrees(Math.atan2(Math.abs(inner.uz), Math.abs(inner.ux)));
            d3 += Math.min(angle, 90.0 - angle) * length;
            d4 += Math.toDegrees(Math.atan(Math.abs(inner.rise))) * length;
            double[] adouble = new double[]{inner.endX(bFar), inner.endY(bFar), inner.endZ(bFar)};
            double[] adouble1 = new double[]{inner.endX(!bFar), inner.endY(!bFar), inner.endZ(!bFar)};
            if (!list2.isEmpty()) {
                double[] adouble2 = (double[])list2.get(list2.size() - 1);
                double length2 = Math.sqrt(
                    (adouble[0] - adouble2[0]) * (adouble[0] - adouble2[0])
                        + (adouble[1] - adouble2[1]) * (adouble[1] - adouble2[1])
                        + (adouble[2] - adouble2[2]) * (adouble[2] - adouble2[2])
                );
                d0 += length2;
                if (length2 < 5.0) {
                    for (int k = 0; k < 3; k++) {
                        adouble2[k] = (adouble2[k] + adouble[k]) / 2.0;
                    }
                } else {
                    list2.add(adouble);
                }
            } else {
                list2.add(adouble);
            }

            list2.add(adouble1);
            this.collectBlocks(inner, int2IntOpenHashMap, d0 - length, bFar);
            int j1 = var2[i][bFar ? 0 : 1];
            if (j1 < 0) {
                TunnelStretches.Mode_qa to = this.endKind(inner, !bFar);
                int j = list2.size();
                double[] x = new double[j];
                double[] y = new double[j];
                double[] z = new double[j];

                for (int l = 0; l < j; l++) {
                    x[l] = (double)this.openSpace.originX + ((double[])list2.get(l))[0];
                    y[l] = (double)this.openSpace.base + ((double[])list2.get(l))[1];
                    z[l] = (double)this.openSpace.originZ + ((double[])list2.get(l))[2];
                }

                int[] light = int2IntOpenHashMap.keySet().toIntArray();
                int[] along = new int[light.length];

                for (int i1 = 0; i1 < light.length; i1++) {
                    along[i1] = int2IntOpenHashMap.get(light[i1]);
                }

                return new TunnelStretches.Tunnel(
                    x, y, z, d0, d2 / d1, d5 > d1 * 0.4, d3 / d1, d4 / d1, from, to, light, along
                );
            }

            i = j1 >> 1;
            bFar = (j1 & 1) != 0;
        }
    }

    private TunnelStretches.Mode_qa endKind(TunnelStretches.Inner_np inner, boolean bFar) {
        int i = bFar ? 1 : -1;
        int j = bFar ? inner.to : inner.from;
        int k = 0;
        int l = 0;

        for (int i1 = 1; i1 <= 3; i1++) {
            double d0 = (double)j + (double)i * ((double)i1 + 0.5);
            int j1 = (int)Math.floor(inner.x + inner.ux * d0);
            int k1 = (int)Math.floor(inner.z + inner.uz * d0);
            int l1 = (int)Math.round(inner.floor + inner.rise * d0) + 1;
            if (this.openSpace.is(this.openSpace.solid, j1, l1, k1)) {
                k++;
            } else if (!this.openSpace.is(this.openSpace.open, j1, l1, k1) && !this.openSpace.is(this.openSpace.lava, j1, l1, k1)) {
                l++;
            }
        }

        return k >= 2 ? TunnelStretches.Mode_qa.DEAD : (l >= 2 ? TunnelStretches.Mode_qa.EDGE : TunnelStretches.Mode_qa.OPEN);
    }

    private void collectBlocks(TunnelStretches.Inner_np inner, Int2IntOpenHashMap int2IntOpenHashMap, double var3, boolean bFar) {
        double d0 = inner.width / 2.0 + 0.5;

        for (int from = inner.from; from <= inner.to; from++) {
            double d1 = inner.x + inner.ux * (double)from;
            double d2 = inner.z + inner.uz * (double)from;
            double d3 = inner.floor + inner.rise * (double)from;

            for (double d4 = -d0; d4 <= d0; d4 += 0.5) {
                int j = (int)Math.floor(d1 - inner.uz * d4);
                int k = (int)Math.floor(d2 + inner.ux * d4);
                int l = this.floorIndexAt(j, k, d3, 2.0 + Math.abs(inner.rise));
                if (l >= 0) {
                    for (int i1 = this.fields[l]; i1 < this.fields[l] + this.fields2[l]; i1++) {
                        int2IntOpenHashMap.putIfAbsent(j & -2 | (k & -2) << 9 | (i1 & -2) << 18, (int)(var3 + (double)(bFar ? inner.to - from : from - inner.from)));
                    }
                }
            }
        }
    }

    public int stretches() {
        return this.stretches;
    }

    private void markAround(int var1, int var2, int var3) {
        for (int i = 0; i < 9; i++) {
            int j = this.floorIndexAt(var1 + i % 3 - 1, var2 + i / 3 - 1, (double)var3, 1.0);
            if (j >= 0) {
                this.flags2[j] = true;
            }
        }
    }

    private TunnelStretches.Inner_np traceStretch(int var1, int var2, int var3, boolean var4) {
        TunnelStretches.Inner_np inner = new TunnelStretches.Inner_np();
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
                int l = this.floorIndexAt(var1 + j, var2 + i, (double)b0, 1.0 + (double)k * 0.75);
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
            double length = Math.sqrt((d19 - d10) * (d19 - d10) / 4.0 + d11 * d11);
            if (d12 - length > 0.42 * (d12 + length)) {
                return null;
            } else {
                double d14 = 0.5 * Math.atan2(2.0 * d11, d19 - d10);
                inner.ux = Math.cos(d14);
                inner.uz = Math.sin(d14);
                inner.x = (double)var1 + 0.5 + d17;
                inner.z = (double)var2 + 0.5 + d18;
                double d15 = d6 / d0;
                double d16 = (d7 / d0 - d17 * d15) * inner.ux + (d8 / d0 - d18 * d15) * inner.uz;
                inner.rise = Math.clamp(d16 / Math.max(0.5, d12 + length), -1.2, 1.2);
                inner.floor = (double)b0 + d15;

                for (int i1 = 0; i1 < 7; i1++) {
                    int to = this.countMatching(inner, 1, var4);
                    int from = -this.countMatching(inner, -1, var4);
                    if (to - from < 4) {
                        return null;
                    }

                    boolean flagx = from < inner.from || to > inner.to;
                    inner.from = from;
                    inner.to = to;
                    if (!this.fitCenterLine(inner) || !flagx && i1 > 0) {
                        break;
                    }
                }

                return this.trimStretch(inner, var4) ? inner : null;
            }
        } else {
            return null;
        }
    }

    private void markStretch(TunnelStretches.Inner_np inner) {
        double d0 = inner.width / 2.0 + 1.0;

        for (int i = inner.from - 1; i <= inner.to + 1; i++) {
            double d1 = inner.x + inner.ux * (double)i;
            double d2 = inner.z + inner.uz * (double)i;
            double d3 = inner.floor + inner.rise * (double)i;

            for (double d4 = -d0; d4 <= d0; d4 += 0.5) {
                int j = this.floorIndexAt((int)Math.floor(d1 - inner.uz * d4), (int)Math.floor(d2 + inner.ux * d4), d3, 2.0 + Math.abs(inner.rise));
                if (j >= 0) {
                    this.flags[j] = true;
                }
            }
        }
    }

    private List<TunnelStretches.Tunnel> linkStretches(List<TunnelStretches.Inner_np> list, double shortest) {
        int i = list.size();
        ArrayList<TunnelStretches.Data_rm> list2 = new ArrayList<>();

        for (int a = 0; a < i; a++) {
            for (int b = a + 1; b < i; b++) {
                TunnelStretches.Inner_np inner = list.get(a);
                TunnelStretches.Inner_np inner2 = list.get(b);
                if (inner.drill == inner2.drill
                    || !(Math.abs(inner.width - inner2.width) > 1.5)) {
                    for (int l = 0; l < 4; l++) {
                        boolean bFar = (l & 1) != 0;
                        boolean bFar2 = (l & 2) != 0;
                        double d0 = inner2.endX(bFar2) - inner.endX(bFar);
                        double d1 = inner2.endZ(bFar2) - inner.endZ(bFar);
                        double d2 = inner2.endY(bFar2) - inner.endY(bFar);
                        double length = Math.sqrt(d0 * d0 + d1 * d1);
                        if (!(length > 15.0) && !(Math.abs(d2) > 3.5 + length * 0.6)) {
                            double ux = bFar ? inner.ux : -inner.ux;
                            double uz = bFar ? inner.uz : -inner.uz;
                            double ux2 = bFar2 ? -inner2.ux : inner2.ux;
                            double uz2 = bFar2 ? -inner2.uz : inner2.uz;
                            double d8 = ux * ux2 + uz * uz2;
                            boolean flag2x = d8 > 0.9 && (length < 3.0 || (d0 * ux + d1 * uz) / length > 0.85);
                            if (flag2x || length <= 6.0 && d8 > -0.35) {
                                list2.add(new TunnelStretches.Data_rm(a, bFar, b, bFar2, length + (1.0 - d8) * 6.0 + Math.abs(d2)));
                            }
                        }
                    }
                }
            }
        }

        list2.sort((data, data2) -> Double.compare(data.cost, data2.cost));
        int[][] aint = new int[i][2];
        int[] aint1 = new int[i];

        for (int i1 = 0; i1 < i; aint1[i1] = i1++) {
            aint[i1][0] = aint[i1][1] = -1;
        }

        for (TunnelStretches.Data_rm data : list2) {
            int k1 = data.aFar ? 1 : 0;
            int l1 = data.bFar ? 1 : 0;
            if (aint[data.a][k1] < 0
                && aint[data.b][l1] < 0
                && findRoot(aint1, data.a) != findRoot(aint1, data.b)) {
                aint[data.a][k1] = data.b << 1 | l1;
                aint[data.b][l1] = data.a << 1 | k1;
                aint1[findRoot(aint1, data.a)] = findRoot(aint1, data.b);
            }
        }

        ArrayList<TunnelStretches.Tunnel> list3 = new ArrayList<>();

        for (int j1 = 0; j1 < i; j1++) {
            TunnelStretches.Inner_np inner = list.get(j1);
            if (!inner.used && (aint[j1][0] < 0 || aint[j1][1] < 0)) {
                TunnelStretches.Tunnel tunnel = this.buildTunnel(list, aint, j1, aint[j1][0] >= 0);
                if (tunnel.length >= shortest) {
                    list3.add(tunnel);
                }
            }
        }

        list3.sort((tunnel, tunnel2) -> Double.compare(tunnel2.length, tunnel.length));
        return list3;
    }

    private void computeRuns(long[] var1) {
        int i = this.openSpace.wide * this.openSpace.wide;
        if (this.intValues.length != i + 1) {
            this.intValues = new int[i + 1];
        }

        int stretches = 0;

        for (int k = 0; k < i; k++) {
            this.intValues[k] = stretches;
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
                if (k1 - j1 >= 2 && k1 - j1 <= (this.compared ? 6 : 4) && (this.compared || this.isWallBlocked(k, j1, k1))) {
                    if (stretches == this.fields.length) {
                        this.fields = Arrays.copyOf(this.fields, stretches * 2);
                        this.fields2 = Arrays.copyOf(this.fields2, stretches * 2);
                        this.flags = new boolean[stretches * 2];
                        this.flags2 = new boolean[stretches * 2];
                    }

                    this.fields[stretches] = (byte)j1;
                    this.fields2[stretches++] = (byte)(k1 - j1);
                }
            }
        }

        this.intValues[i] = stretches;
        this.stretches = stretches;
        Arrays.fill(this.flags, 0, stretches, false);
        Arrays.fill(this.flags2, 0, stretches, false);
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

        public double endX(boolean bFar) {
            return this.x + this.ux * (double)(bFar ? this.to : this.from);
        }

        public double endZ(boolean bFar) {
            return this.z + this.uz * (double)(bFar ? this.to : this.from);
        }

        public double endY(boolean bFar) {
            return this.floor + this.rise * (double)(bFar ? this.to : this.from);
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
                double length = Math.sqrt(square(this.x[i] - this.x[i - 1]) + square(this.y[i] - this.y[i - 1]) + square(this.z[i] - this.z[i - 1]));
                if (d0 <= length || i == var1.length - 1) {
                    double d2 = length < 1.0E-6 ? 0.0 : Math.min(1.0, d0 / length);
                    return var1[i - 1] + (var1[i] - var1[i - 1]) * d2;
                }

                d0 -= length;
            }

            return var1[0];
        }

        private static double square(double var0) {
            return var0 * var0;
        }
    }
}

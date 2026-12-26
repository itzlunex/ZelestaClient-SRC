package zelesta.topka.features.module.impl.player.basefinder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class BaseSites {
    private BaseSites() {
    }

    public static long key(int var0, int var1, int var2) {
        return ((long)var0 & 67108863L) << 38 | ((long)var2 & 67108863L) << 12 | (long)var1 & 4095L;
    }

    public static List<BaseSites.Site> sites(Map<Long, BaseSites.With> var0, BaseSites.Callback_ra var1) {
        HashMap hashmap = new HashMap();

        for (Entry entry : var0.entrySet()) {
            long i = (Long)entry.getKey();
            if ((var1 == null || priv_rhd(i) < 0 && var1.includes(priv_dhd(i), priv_qhd(i))) && !((BaseSites.With)entry.getValue()).empty()) {
                double[] adouble = priv_xhd(i, (BaseSites.With)entry.getValue(), var0);
                if (adouble != null && (var1 == null || adouble[4] + adouble[5] + adouble[6] + adouble[7] + adouble[10] + adouble[13] > 0.0)) {
                    hashmap.put(i, adouble);
                }
            }
        }

        ArrayList<BaseSites.Site> arraylist2 = new ArrayList<>();
        HashSet hashset = new HashSet();

        for (Object obj : hashmap.keySet()) {
            long j = (Long)obj;
            if (hashset.add(j)) {
                double[] adouble1 = new double[14];
                ArrayList arraylist = new ArrayList<>(List.of(j));
                ArrayList arraylist1 = new ArrayList();

                while (!arraylist.isEmpty()) {
                    long k = (Long)arraylist.remove(arraylist.size() - 1);
                    arraylist1.add(k);
                    double[] adouble2 = (double[])hashmap.get(k);

                    for (int i1 = 0; i1 < adouble1.length; i1++) {
                        adouble1[i1] += adouble2[i1];
                    }

                    for (int k2 = -2; k2 <= 2; k2++) {
                        for (int j1 = -2; j1 <= 2; j1++) {
                            for (int k1 = -2; k1 <= 2; k1++) {
                                long l1 = key(priv_dhd(k) + k2, priv_rhd(k) + j1, priv_qhd(k) + k1);
                                if (hashmap.containsKey(l1) && hashset.add(l1)) {
                                    arraylist.add(l1);
                                }
                            }
                        }
                    }
                }

                if (!(adouble1[3] <= 0.0)) {
                    int i2 = (int)adouble1[4];
                    int l = (int)adouble1[5];
                    int j2 = (int)adouble1[6];
                    int l2 = (int)adouble1[7];
                    int i3 = (int)adouble1[8];
                    int j3 = (int)adouble1[9];
                    int k3 = (int)adouble1[10];
                    double d0 = Math.min(90.0, (double)i2 * 2.5)
                        + (double)l * 9.0
                        + Math.min(40.0, (double)j2 * 3.0)
                        + Math.min(15.0, (double)l2 * 0.4)
                        + Math.min(24.0, (double)j3 * 0.3);
                    d0 += Math.min(d0 < 2.5 ? 8.0 : 18.0, (double)i3 / 25.0);
                    BaseSites.Data_qi basesites$data_qi = priv_zhd(arraylist1, hashmap);
                    arraylist2.add(
                        new BaseSites.Site(
                            basesites$data_qi.x,
                            basesites$data_qi.y,
                            basesites$data_qi.z,
                            d0,
                            i2,
                            l,
                            k3,
                            j2,
                            l2,
                            j3,
                            i3,
                            priv_shd(arraylist1),
                            basesites$data_qi.storage,
                            basesites$data_qi.farmSize
                        )
                    );
                }
            }
        }

        arraylist2.sort((var0x, var1x) -> var0x.certain() != var1x.certain() ? (var0x.certain() ? -1 : 1) : Double.compare(var1x.score, var0x.score));
        return arraylist2;
    }

    private static BaseSites.Data_qi priv_zhd(List<Long> var0, Map<Long, double[]> var1) {
        double[] adouble = null;
        int i = 0;
        int j = 0;

        for (long k : var0) {
            double[] adouble1 = new double[14];

            for (int l = -1; l <= 1; l++) {
                for (int i1 = -1; i1 <= 1; i1++) {
                    for (int j1 = -1; j1 <= 1; j1++) {
                        double[] adouble2 = var1.get(key(priv_dhd(k) + l, priv_rhd(k) + i1, priv_qhd(k) + j1));

                        for (int k1 = 0; adouble2 != null && k1 < adouble1.length; k1++) {
                            adouble1[k1] += adouble2[k1];
                        }
                    }
                }
            }

            i = Math.max(i, (int)adouble1[4]);

            for (int b0 = 1; b0 <= 3; b0 += 2) {
                double d2 = adouble1[7];
                double d3 = adouble1[11];
                double d0 = adouble1[12];
                double d1 = adouble1[13];
                if (d1 >= (double)(48 * b0) && d2 >= (double)(32 * b0)
                    || d2 >= (double)(16 * b0) && d0 >= (double)(6 * b0) && d3 >= (double)(4 * b0)
                    || d0 >= (double)(16 * b0) && d3 >= (double)(16 * b0) && adouble1[9] >= (double)(32 * b0)) {
                    j = Math.max(j, b0 == 1 ? 1 : 2);
                }
            }

            if (adouble == null || adouble1[3] > adouble[3]) {
                adouble = adouble1;
            }
        }

        return new BaseSites.Data_qi(adouble[0] / adouble[3], adouble[1] / adouble[3], adouble[2] / adouble[3], i, j);
    }

    private static int[] priv_shd(List<Long> var0) {
        int[] aint = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};

        for (long i : var0) {
            int[] aint1 = new int[]{priv_dhd(i) << 4, priv_rhd(i) << 4, priv_qhd(i) << 4};

            for (int j = 0; j < 3; j++) {
                aint[j] = Math.min(aint[j], aint1[j]);
                aint[j + 3] = Math.max(aint[j + 3], aint1[j] + 16);
            }
        }

        return aint;
    }

    private static int priv_qhd(long var0) {
        return (int)(var0 << 26 >> 38);
    }

    private static int priv_dhd(long var0) {
        return (int)(var0 >> 38);
    }

    private static double[] priv_xhd(long var0, BaseSites.With var2, Map<Long, BaseSites.With> var3) {
        int i = 0;
        int j = 0;
        int k = 0;
        int l = 0;
        int i1 = 0;
        int j1 = 0;
        int k1 = 0;
        int l1 = 0;
        int i2 = 0;
        int j2 = 0;
        int k2 = 0;
        int l2 = 0;

        for (int i3 = -3; i3 <= 3; i3++) {
            for (int j3 = -2; j3 <= 2; j3++) {
                for (int k3 = -3; k3 <= 3; k3++) {
                    BaseSites.With basesites$with = var3.get(key(priv_dhd(var0) + i3, priv_rhd(var0) + j3, priv_qhd(var0) + k3));
                    if (basesites$with != null) {
                        i += basesites$with.of(BaseKind.WEB);
                        j += basesites$with.of(BaseKind.RAIL);
                        k2 += basesites$with.of(BaseKind.TIMBER);
                        i1 += basesites$with.of(BaseKind.COPPER);
                        j1 += basesites$with.of(BaseKind.TUFF);
                        k1 += basesites$with.of(BaseKind.SCULK);
                        l1 += basesites$with.of(BaseKind.CITY);
                        i2 += basesites$with.of(BaseKind.STRONGHOLD);
                        j2 += basesites$with.of(BaseKind.WORN);
                        if (Math.abs(i3) <= 1 && Math.abs(j3) <= 1 && Math.abs(k3) <= 1) {
                            k += basesites$with.of(BaseKind.MOSSY);
                            l += basesites$with.of(BaseKind.COBBLE);
                            l2 += basesites$with.of(BaseKind.PORTAL);
                        }
                    }
                }
            }
        }

        boolean flag2 = i >= 2 || j >= 4 && k2 >= 8;
        boolean flag3 = k >= 3 && k + l >= 8;
        boolean flag4 = j1 >= 40 && i1 >= 5;
        boolean flag5 = k1 >= 12 && l1 >= 10 || k1 >= 60;
        boolean flag = i2 >= 40 && j2 * 6 > i2;
        int l3 = var2.of(BaseKind.TRANSFER);
        int i4 = var2.of(BaseKind.AUTOMATION);
        int j4 = var2.of(BaseKind.SOIL);
        int k4 = var2.of(BaseKind.STORAGE);
        int l4 = var2.of(BaseKind.SPAWNER);
        int i5 = var2.of(BaseKind.MACHINE) + l3 + i4;
        int j5 = var2.of(BaseKind.BUILT);
        boolean flag1 = var2.of(BaseKind.OWN_STORAGE) + i5 > 0 || k4 > 2 || j5 > 5;
        int k5 = (flag1 ? var2.of(BaseKind.TIMBER) + var2.of(BaseKind.TORCH) : 0)
            + var2.of(BaseKind.CITY)
            + var2.of(BaseKind.STRONGHOLD)
            + var2.of(BaseKind.WORN)
            + var2.of(BaseKind.TUFF)
            + var2.of(BaseKind.COBBLE) / 4;
        if (flag3) {
            k4 = Math.max(0, k4 - 2);
            k5 -= var2.of(BaseKind.COBBLE) / 4;
        }

        if (flag2) {
            k4 = Math.max(0, k4 - 1);
            k5 = 0;
        }

        if (flag4) {
            k4 = k4 > 14 ? k4 : 0;
            i5 = 0;
            j5 = 0;
            k5 = 0;
        }

        if (flag5) {
            k4 = k4 > 6 ? k4 : 0;
            i5 = 0;
            j5 = 0;
            k5 = 0;
        }

        if (flag) {
            k4 = k4 > 6 ? k4 : 0;
            i5 = 0;
            j5 = 0;
            k5 = 0;
        }

        if (l2 > 0 && k4 <= 1) {
            k4 = 0;
            k5 = 0;
        }

        j5 += Math.max(0, k5) >= 4 ? k5 : 0;
        int l5 = k4 + var2.of(BaseKind.OWN_STORAGE);
        int i6 = flag4 ? 0 : var2.of(BaseKind.FARM);
        int j6 = var2.of(BaseKind.DOUBT);
        if (l5 + l4 + j6 + i5 + i6 + j4 == 0 && j5 < 3) {
            return null;
        } else {
            double d0 = Math.max(var2.weight, 1.0E-6);
            return new double[]{
                var2.sx,
                var2.sy,
                var2.sz,
                d0,
                (double)l5,
                (double)l4,
                (double)i5,
                (double)i6,
                0.0,
                (double)j5,
                (double)j6,
                i5 > 0 ? (double)l3 : 0.0,
                i5 > 0 ? (double)i4 : 0.0,
                (double)j4
            };
        }
    }

    private static int priv_rhd(long var0) {
        return (int)(var0 << 52 >> 52);
    }

    @Environment(EnvType.CLIENT)
    public interface Callback_ra {
        default boolean accepts(double var1, double var3, double var5) {
            return var3 < 0.0 && this.includes((int)Math.floor(var1) >> 4, (int)Math.floor(var5) >> 4);
        }

        boolean includes(int var1, int var2);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_qi(double x, double y, double z, int storage, int farmSize) {
    }

    @Environment(EnvType.CLIENT)
    public static record Site(
        double x,
        double y,
        double z,
        double score,
        int storage,
        int spawners,
        int doubt,
        int machines,
        int farm,
        int built,
        int dug,
        int[] box,
        int nearbyStorage,
        int farmSize
    ) {
        public boolean trace() {
            return this.certain() || this.farmSize > 0 || this.nearbyStorage >= 3 && this.score >= 5.0;
        }

        public String words() {
            StringBuilder stringbuilder = new StringBuilder();
            priv_khd(stringbuilder, this.spawners, "spawner", "spawners");
            priv_khd(stringbuilder, this.storage, "container", "containers");
            priv_khd(stringbuilder, this.machines, "machine", "machines");
            if (this.farm >= 4) {
                priv_khd(stringbuilder, this.farm, "crop", "crops");
            }

            if (stringbuilder.isEmpty() && this.built > 0) {
                priv_khd(stringbuilder, this.built, "built block", "built blocks");
            }

            if (stringbuilder.isEmpty() && this.doubt > 0) {
                return this.doubt == 1 ? "maybe a spawner" : "maybe spawners";
            } else {
                if (stringbuilder.isEmpty() || stringbuilder.length() < 14 && this.dug > 0) {
                    priv_khd(stringbuilder, this.dug > 0 ? 1 : 0, "dug room", "dug rooms");
                }

                return stringbuilder.toString().replaceAll("^1 dug room$", "dug room").replace(", 1 dug room", ", dug room");
            }
        }

        public boolean qualifies(int var1, boolean var2, boolean var3, boolean var4) {
            return this.nearbyStorage >= (var2 ? Math.max(64, var1) : var1) || var3 && this.farmSize >= (var2 ? 2 : 1) || var4 && this.certain();
        }

        private static void priv_khd(StringBuilder var0, int var1, String var2, String var3) {
            if (var1 > 0 && var0.length() < 34) {
                var0.append(var0.isEmpty() ? "" : ", ").append(var1).append(' ').append(var1 == 1 ? var2 : var3);
            }
        }

        public boolean grew(double var1, int var3) {
            return this.score >= var1 * 1.5 + 4.0 || this.goods() > var3 + 2;
        }

        public int goods() {
            return this.storage + this.spawners * 3;
        }

        public boolean certain() {
            return this.spawners > 0;
        }

        public boolean around(double var1, double var3, double var5) {
            return var1 > (double)(this.box[0] - 8)
                && var1 < (double)(this.box[3] + 8)
                && var3 > (double)(this.box[1] - 8)
                && var3 < (double)(this.box[4] + 8)
                && var5 > (double)(this.box[2] - 8)
                && var5 < (double)(this.box[5] + 8);
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class With {
        public final int[] count = new int[BaseKind.values().length];
        public double sx;
        public double sy;
        public double sz;
        public double weight;

        public With() {
        }

        public With(BaseSites.With var1) {
            if (var1 != null) {
                System.arraycopy(var1.count, 0, this.count, 0, this.count.length);
                this.sx = var1.sx;
                this.sy = var1.sy;
                this.sz = var1.sz;
                this.weight = var1.weight;
            }
        }

        public void add(BaseKind var1, int var2, int var3, int var4) {
            this.count[var1.ordinal()]++;

            double d0 = switch (var1) {
                case STORAGE, TRANSFER, AUTOMATION, MACHINE -> 4.0;
                case OWN_STORAGE, SPAWNER, DOUBT -> 6.0;
                case SOIL, FARM, BUILT -> 1.0;
                case TIMBER, TORCH, COBBLE, TUFF, CITY, STRONGHOLD, WORN -> 0.2;
                default -> 0.0;
            };
            this.sx += (double)var2 * d0;
            this.sy += (double)var3 * d0;
            this.sz += (double)var4 * d0;
            this.weight += d0;
        }

        public int of(BaseKind var1) {
            return this.count[var1.ordinal()];
        }

        public boolean empty() {
            for (int i = 1; i < this.count.length; i++) {
                if (this.count[i] > 0) {
                    return false;
                }
            }

            return true;
        }

        public double weight() {
            return this.weight;
        }
    }
}

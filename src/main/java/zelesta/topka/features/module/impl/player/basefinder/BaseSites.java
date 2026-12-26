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

    public static long key(int sx, int sy, int sz) {
        return ((long)sx & 67108863L) << 38 | ((long)sz & 67108863L) << 12 | (long)sy & 4095L;
    }

    public static List<BaseSites.Site> sites(Map<Long, BaseSites.With> map, BaseSites.Callback_ra callback) {
        HashMap map2 = new HashMap();

        for (Entry entry : map.entrySet()) {
            long i = (Long)entry.getKey();
            if ((callback == null || unpackY(i) < 0 && callback.includes(unpackX(i), unpackZ(i))) && !((BaseSites.With)entry.getValue()).empty()) {
                double[] adouble = summarizeCell(i, (BaseSites.With)entry.getValue(), map);
                if (adouble != null && (callback == null || adouble[4] + adouble[5] + adouble[6] + adouble[7] + adouble[10] + adouble[13] > 0.0)) {
                    map2.put(i, adouble);
                }
            }
        }

        ArrayList<BaseSites.Site> list = new ArrayList<>();
        HashSet set = new HashSet();

        for (Object obj : map2.keySet()) {
            long obj2 = (Long)obj;
            if (set.add(obj2)) {
                double[] adouble1 = new double[14];
                ArrayList list2 = new ArrayList<>(List.of(obj2));
                ArrayList list3 = new ArrayList();

                while (!list2.isEmpty()) {
                    long k = (Long)list2.remove(list2.size() - 1);
                    list3.add(k);
                    double[] adouble2 = (double[])map2.get(k);

                    for (int i1 = 0; i1 < adouble1.length; i1++) {
                        adouble1[i1] += adouble2[i1];
                    }

                    for (int k2 = -2; k2 <= 2; k2++) {
                        for (int j1 = -2; j1 <= 2; j1++) {
                            for (int k1 = -2; k1 <= 2; k1++) {
                                long l1 = key(unpackX(k) + k2, unpackY(k) + j1, unpackZ(k) + k1);
                                if (map2.containsKey(l1) && set.add(l1)) {
                                    list2.add(l1);
                                }
                            }
                        }
                    }
                }

                if (!(adouble1[3] <= 0.0)) {
                    int storage = (int)adouble1[4];
                    int spawners = (int)adouble1[5];
                    int machines = (int)adouble1[6];
                    int farm = (int)adouble1[7];
                    int dug = (int)adouble1[8];
                    int built = (int)adouble1[9];
                    int doubt = (int)adouble1[10];
                    double score = Math.min(90.0, (double)storage * 2.5)
                        + (double)spawners * 9.0
                        + Math.min(40.0, (double)machines * 3.0)
                        + Math.min(15.0, (double)farm * 0.4)
                        + Math.min(24.0, (double)built * 0.3);
                    score += Math.min(score < 2.5 ? 8.0 : 18.0, (double)dug / 25.0);
                    BaseSites.Data_qi site = buildSite(list3, map2);
                    list.add(
                        new BaseSites.Site(
                            site.x,
                            site.y,
                            site.z,
                            score,
                            storage,
                            spawners,
                            doubt,
                            machines,
                            farm,
                            built,
                            dug,
                            boundsOf(list3),
                            site.storage,
                            site.farmSize
                        )
                    );
                }
            }
        }

        list.sort((site, site2) -> site.certain() != site2.certain() ? (site.certain() ? -1 : 1) : Double.compare(site2.score, site.score));
        return list;
    }

    private static BaseSites.Data_qi buildSite(List<Long> list, Map<Long, double[]> map) {
        double[] adouble = null;
        int storage = 0;
        int farmSize = 0;

        for (long k : list) {
            double[] adouble1 = new double[14];

            for (int l = -1; l <= 1; l++) {
                for (int i1 = -1; i1 <= 1; i1++) {
                    for (int j1 = -1; j1 <= 1; j1++) {
                        double[] adouble2 = map.get(key(unpackX(k) + l, unpackY(k) + i1, unpackZ(k) + j1));

                        for (int k1 = 0; adouble2 != null && k1 < adouble1.length; k1++) {
                            adouble1[k1] += adouble2[k1];
                        }
                    }
                }
            }

            storage = Math.max(storage, (int)adouble1[4]);

            for (int b0 = 1; b0 <= 3; b0 += 2) {
                double d2 = adouble1[7];
                double d3 = adouble1[11];
                double d0 = adouble1[12];
                double d1 = adouble1[13];
                if (d1 >= (double)(48 * b0) && d2 >= (double)(32 * b0)
                    || d2 >= (double)(16 * b0) && d0 >= (double)(6 * b0) && d3 >= (double)(4 * b0)
                    || d0 >= (double)(16 * b0) && d3 >= (double)(16 * b0) && adouble1[9] >= (double)(32 * b0)) {
                    farmSize = Math.max(farmSize, b0 == 1 ? 1 : 2);
                }
            }

            if (adouble == null || adouble1[3] > adouble[3]) {
                adouble = adouble1;
            }
        }

        return new BaseSites.Data_qi(adouble[0] / adouble[3], adouble[1] / adouble[3], adouble[2] / adouble[3], storage, farmSize);
    }

    private static int[] boundsOf(List<Long> list) {
        int[] aint = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};

        for (long i : list) {
            int[] aint1 = new int[]{unpackX(i) << 4, unpackY(i) << 4, unpackZ(i) << 4};

            for (int j = 0; j < 3; j++) {
                aint[j] = Math.min(aint[j], aint1[j]);
                aint[j + 3] = Math.max(aint[j + 3], aint1[j] + 16);
            }
        }

        return aint;
    }

    private static int unpackZ(long var0) {
        return (int)(var0 << 26 >> 38);
    }

    private static int unpackX(long var0) {
        return (int)(var0 >> 38);
    }

    private static double[] summarizeCell(long var0, BaseSites.With with, Map<Long, BaseSites.With> map) {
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
                    BaseSites.With with2 = map.get(key(unpackX(var0) + i3, unpackY(var0) + j3, unpackZ(var0) + k3));
                    if (with2 != null) {
                        i += with2.of(BaseKind.WEB);
                        j += with2.of(BaseKind.RAIL);
                        k2 += with2.of(BaseKind.TIMBER);
                        i1 += with2.of(BaseKind.COPPER);
                        j1 += with2.of(BaseKind.TUFF);
                        k1 += with2.of(BaseKind.SCULK);
                        l1 += with2.of(BaseKind.CITY);
                        i2 += with2.of(BaseKind.STRONGHOLD);
                        j2 += with2.of(BaseKind.WORN);
                        if (Math.abs(i3) <= 1 && Math.abs(j3) <= 1 && Math.abs(k3) <= 1) {
                            k += with2.of(BaseKind.MOSSY);
                            l += with2.of(BaseKind.COBBLE);
                            l2 += with2.of(BaseKind.PORTAL);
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
        int l3 = with.of(BaseKind.TRANSFER);
        int i4 = with.of(BaseKind.AUTOMATION);
        int j4 = with.of(BaseKind.SOIL);
        int k4 = with.of(BaseKind.STORAGE);
        int l4 = with.of(BaseKind.SPAWNER);
        int i5 = with.of(BaseKind.MACHINE) + l3 + i4;
        int j5 = with.of(BaseKind.BUILT);
        boolean flag1 = with.of(BaseKind.OWN_STORAGE) + i5 > 0 || k4 > 2 || j5 > 5;
        int k5 = (flag1 ? with.of(BaseKind.TIMBER) + with.of(BaseKind.TORCH) : 0)
            + with.of(BaseKind.CITY)
            + with.of(BaseKind.STRONGHOLD)
            + with.of(BaseKind.WORN)
            + with.of(BaseKind.TUFF)
            + with.of(BaseKind.COBBLE) / 4;
        if (flag3) {
            k4 = Math.max(0, k4 - 2);
            k5 -= with.of(BaseKind.COBBLE) / 4;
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
        int l5 = k4 + with.of(BaseKind.OWN_STORAGE);
        int i6 = flag4 ? 0 : with.of(BaseKind.FARM);
        int j6 = with.of(BaseKind.DOUBT);
        if (l5 + l4 + j6 + i5 + i6 + j4 == 0 && j5 < 3) {
            return null;
        } else {
            double weight = Math.max(with.weight, 1.0E-6);
            return new double[]{
                with.sx,
                with.sy,
                with.sz,
                weight,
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

    private static int unpackY(long var0) {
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
            StringBuilder builder = new StringBuilder();
            appendCount(builder, this.spawners, "spawner", "spawners");
            appendCount(builder, this.storage, "container", "containers");
            appendCount(builder, this.machines, "machine", "machines");
            if (this.farm >= 4) {
                appendCount(builder, this.farm, "crop", "crops");
            }

            if (builder.isEmpty() && this.built > 0) {
                appendCount(builder, this.built, "built block", "built blocks");
            }

            if (builder.isEmpty() && this.doubt > 0) {
                return this.doubt == 1 ? "maybe a spawner" : "maybe spawners";
            } else {
                if (builder.isEmpty() || builder.length() < 14 && this.dug > 0) {
                    appendCount(builder, this.dug > 0 ? 1 : 0, "dug room", "dug rooms");
                }

                return builder.toString().replaceAll("^1 dug room$", "dug room").replace(", 1 dug room", ", dug room");
            }
        }

        public boolean qualifies(int minStorage, boolean bigBasesOnly, boolean farms, boolean loneSpawners) {
            return this.nearbyStorage >= (bigBasesOnly ? Math.max(64, minStorage) : minStorage) || farms && this.farmSize >= (bigBasesOnly ? 2 : 1) || loneSpawners && this.certain();
        }

        private static void appendCount(StringBuilder builder, int var1, String text, String text2) {
            if (var1 > 0 && builder.length() < 34) {
                builder.append(builder.isEmpty() ? "" : ", ").append(var1).append(' ').append(var1 == 1 ? text : text2);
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

        public With(BaseSites.With with) {
            if (with != null) {
                System.arraycopy(with.count, 0, this.count, 0, this.count.length);
                this.sx = with.sx;
                this.sy = with.sy;
                this.sz = with.sz;
                this.weight = with.weight;
            }
        }

        public void add(BaseKind baseKind, int x, int y, int z) {
            this.count[baseKind.ordinal()]++;

            double d0 = switch (baseKind) {
                case STORAGE, TRANSFER, AUTOMATION, MACHINE -> 4.0;
                case OWN_STORAGE, SPAWNER, DOUBT -> 6.0;
                case SOIL, FARM, BUILT -> 1.0;
                case TIMBER, TORCH, COBBLE, TUFF, CITY, STRONGHOLD, WORN -> 0.2;
                default -> 0.0;
            };
            this.sx += (double)x * d0;
            this.sy += (double)y * d0;
            this.sz += (double)z * d0;
            this.weight += d0;
        }

        public int of(BaseKind baseKind) {
            return this.count[baseKind.ordinal()];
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

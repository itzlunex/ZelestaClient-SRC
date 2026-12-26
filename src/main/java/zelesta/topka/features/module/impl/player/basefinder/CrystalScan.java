package zelesta.topka.features.module.impl.player.basefinder;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class CrystalScan {
    public static final int RANGE = 24;
    public static final int HEIGHT = 14;
    public static final byte UNKNOWN = 0;
    public static final byte AIR = 1;
    public static final byte SOLID = 2;
    public static final byte STORAGE = 3;
    public static final byte OBSIDIAN = 4;
    public static final byte OTHER = 5;
    private static final int INT_VALUE = 49;
    private static final int INT_VALUE_2 = 2401;
    private static final int[] INT_VALUES = new int[]{1, 49, 2401};
    private final byte[] fields = new byte[69629];
    private final List<Integer> list = new ArrayList<>();
    private final List<Integer> list2 = new ArrayList<>();
    private boolean flag;

    public void put(int var1, int var2, int var3, byte var4) {
        int i = priv_sgu(var1, var2, var3);
        this.fields[i] = var4;
        if (var4 == 3) {
            this.list.add(i);
        }

        if (var4 == 4) {
            this.list2.add(i);
        }
    }

    public CrystalScan.Damage reason() {
        if (this.flag) {
            return CrystalScan.Damage.CRYSTAL;
        } else {
            int i = 0;

            for (int j : this.list2) {
                int k = 0;

                for (int l : INT_VALUES) {
                    if (this.priv_igu(j, l, 1) == 4) {
                        k++;
                    }

                    if (this.priv_igu(j, l, -1) == 4) {
                        k++;
                    }
                }

                if (k == 0 && this.priv_egu(j)) {
                    if (++i >= 3) {
                        return CrystalScan.Damage.DEBRIS;
                    }
                }
            }

            int i2 = 0;

            for (int k2 : this.list) {
                boolean flagx = false;

                for (int i1 : INT_VALUES) {
                    if (this.priv_ugu(k2, i1)) {
                        return CrystalScan.Damage.MISSING_STORAGE;
                    }

                    for (int j1 = 1; j1 <= 2; j1++) {
                        if (this.priv_igu(k2, i1, j1) == 3 || this.priv_igu(k2, i1, -j1) == 3) {
                            flagx = true;
                        }
                    }
                }

                if (!flagx) {
                    i2++;
                }
            }

            int j2 = this.list.size();
            if ((j2 < 6 || i2 * 2 < j2) && (i <= 0 || i2 < 2 || i2 * 3 < j2)) {
                for (int l2 = -12; l2 <= 12; l2++) {
                    for (int i3 = -22; i3 <= 22; i3++) {
                        for (int j3 = -22; j3 <= 22; j3++) {
                            int k3 = priv_sgu(j3, l2, i3);
                            if (this.fields[k3] == 1) {
                                boolean flag1 = Math.abs(j3) <= 21 && Math.abs(i3) <= 21 && Math.abs(l2) <= 11;

                                for (int l3 = 0; l3 < 3; l3++) {
                                    int i4 = INT_VALUES[l3];
                                    int k1 = INT_VALUES[(l3 + 1) % 3];
                                    int l1 = INT_VALUES[(l3 + 2) % 3];
                                    if (this.fields[k3 + i4] == 1
                                        && this.fields[k3 + k1] == 1
                                        && (this.priv_ogu(k3, i4, k1, l1, 2) || flag1 && this.priv_ogu(k3, i4, k1, l1, 3))
                                        && this.priv_egu(k3)) {
                                        return CrystalScan.Damage.BREACH;
                                    }
                                }
                            }
                        }
                    }
                }

                return CrystalScan.Damage.CLEAR;
            } else {
                return CrystalScan.Damage.SCATTERED;
            }
        }
    }

    private boolean priv_vgu(int var1) {
        return this.fields[var1] == 2 || this.fields[var1] == 4;
    }

    public void crystal(int var1, int var2, int var3, boolean var4) {
        if (Math.abs(var1) <= 24 && Math.abs(var3) <= 24 && Math.abs(var2) <= 14) {
            int i = priv_sgu(var1, var2, var3);
            if (this.priv_egu(i) && (!var4 || this.list2.stream().anyMatch(var1x -> priv_xgu(i, var1x, 3)))) {
                this.flag = true;
            }
        }
    }

    private byte priv_igu(int var1, int var2, int var3) {
        int i = var1 + var2 * var3;
        return i >= 0 && i < this.fields.length && priv_xgu(var1, i, Math.abs(var3)) ? this.fields[i] : 0;
    }

    private static boolean priv_xgu(int var0, int var1, int var2) {
        return Math.abs(var0 / 2401 - var1 / 2401) <= Math.min(6, var2)
            && Math.abs(var0 % 49 - var1 % 49) <= var2
            && Math.abs(var0 / 49 % 49 - var1 / 49 % 49) <= var2;
    }

    private static int priv_sgu(int var0, int var1, int var2) {
        return (var1 + 14) * 2401 + (var2 + 24) * 49 + var0 + 24;
    }

    private boolean priv_egu(int var1) {
        if (priv_xgu(var1, priv_sgu(0, 0, 0), 9)) {
            return true;
        } else {
            for (int i : this.list) {
                if (priv_xgu(var1, i, 6)) {
                    return true;
                }
            }

            return false;
        }
    }

    private boolean priv_ugu(int var1, int var2) {
        if (this.priv_igu(var1, var2, -1) == 3 && this.priv_igu(var1, var2, 1) == 1) {
            int i = this.priv_igu(var1, var2, 2) == 1 ? 3 : 2;
            return this.priv_igu(var1, var2, i) == 3
                && this.priv_igu(var1, var2, i + 1) == 3
                && (this.priv_igu(var1, var2, -2) == 3 || this.priv_igu(var1, var2, i + 2) == 3);
        } else {
            return false;
        }
    }

    private boolean priv_ogu(int var1, int var2, int var3, int var4, int var5) {
        if (this.priv_vgu(var1 - var5 * var2) && this.priv_vgu(var1 + var5 * var2) && this.priv_vgu(var1 - var5 * var3) && this.priv_vgu(var1 + var5 * var3)) {
            int i = 0;
            int j = 0;
            int k = 0;
            int l = 0;

            for (int i1 = -var5; i1 <= var5; i1++) {
                for (int j1 = -var5; j1 <= var5; j1++) {
                    int k1 = var1 + i1 * var2 + j1 * var3;
                    byte b0 = this.fields[k1];
                    if (b0 == 0) {
                        return false;
                    }

                    if (Math.abs(i1) != var5 && Math.abs(j1) != var5) {
                        if (b0 == 1) {
                            i++;
                        }
                    } else if (this.priv_vgu(k1)) {
                        j++;
                        if (this.fields[k1 + var4] == 1) {
                            k++;
                        }

                        if (this.fields[k1 - var4] == 1) {
                            l++;
                        }
                    }
                }
            }

            return j >= var5 * 6 + 1 && i >= (var5 == 2 ? 5 : 12) && Math.max(k, l) >= var5 * 4;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Damage {
        CLEAR,
        CRYSTAL,
        DEBRIS,
        MISSING_STORAGE,
        SCATTERED,
        BREACH;
    }
}

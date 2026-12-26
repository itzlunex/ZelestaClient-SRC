package zelesta.hud.hud;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.module.setting.HudModeSetting;
import zelesta.hud.module.setting.HudSetting;
import zelesta.hud.module.setting.HudTextSetting;

@Environment(EnvType.CLIENT)
public final class PieceLayout {
    private static final float FLOAT_VALUE = 0.08F;
    public HudModeSetting<PieceLayout.HeaderSide> headerSide;
    public HudModeSetting<PieceLayout.IconSide> iconSide;
    public HudBooleanSetting swapped;
    public HudTextSetting colOrder;
    public HudBooleanSetting merged;
    public HudModeSetting<PieceLayout.HeaderJoin> headerJoin;
    public HudBooleanSetting rowMerged;
    public boolean rowLockedByMerge;
    public HudTextSetting rowJoins;
    private int intValue = 1;
    public HudBooleanSetting textSeparated;
    public HudModeSetting<PieceLayout.Missing> separator;
    public HudModeSetting<PieceLayout.Separator> missing;
    public HudModeSetting<PieceLayout.Orient> orient;
    public HudModeSetting<PieceLayout.Readout> readout;
    public HudTextSetting order;
    public HudTextSetting rowOrder;
    public HudModeSetting<PieceLayout.Sort> sort;
    private int intValue2;
    public int lastMergeState = -1;
    public String liftedRow;
    private List<String> list = List.of();
    private final List<HudSetting<?>> settings = new ArrayList<>();
    private final List<PieceLayout.NearestRow> pieces = new ArrayList<>();
    private final List<PieceLayout.NearestRow> list2 = new ArrayList<>();

    public void items(int var1) {
        this.intValue2 = var1;
    }

    public boolean place(String var1, float var2, float var3, float[] var4, PieceLayout.NearestRow var5) {
        return this.place(var1, var2, var3, var4, var5, null);
    }

    public boolean place(String var1, float var2, float var3, float[] var4, PieceLayout.NearestRow var5, Boolean var6) {
        if (var1.startsWith("row")) {
            return var5 != null && var5.key().startsWith("row") && this.priv_ln(var1.substring(3), var3);
        } else if (("header".equals(var1) || var1.startsWith("item")) && this.priv_wn(var3, var4)) {
            return true;
        } else if (var1.startsWith("item") && this.order != null) {
            return this.priv_ao(Integer.parseInt(var1.substring(4)), var2, var3);
        } else if (var1.startsWith("col") && this.swapped != null) {
            int i = Integer.parseInt(var1.substring(3));
            if (this.colOrder != null && this.priv_nn(var3) > 2) {
                return this.priv_yn(i, var2, var3);
            } else {
                float f2 = var4[0] + var4[2] / 2.0F;
                if (Math.abs(var2 - f2) < var4[2] * 0.08F) {
                    return false;
                } else {
                    boolean flag = var2 > f2;
                    boolean flag1 = i == 0 ? flag : !flag;
                    if (this.swapped.isOn() != flag1) {
                        this.swapped.setter(Boolean.valueOf(flag1));
                        return true;
                    } else {
                        return false;
                    }
                }
            }
        } else if ("icon".equals(var1) && this.iconSide != null) {
            float f1 = this.vertical() ? var3 - (var4[1] + var4[3] / 2.0F) : var2 - (var4[0] + var4[2] / 2.0F);
            if (Math.abs(f1) < (this.vertical() ? var4[3] : var4[2]) * 0.08F) {
                return false;
            } else {
                PieceLayout.IconSide piecelayout$iconside1 = this.vertical()
                    ? (var3 > var4[1] + var4[3] / 2.0F ? PieceLayout.IconSide.RIGHT : PieceLayout.IconSide.LEFT)
                    : (var2 > var4[0] + var4[2] / 2.0F ? PieceLayout.IconSide.RIGHT : PieceLayout.IconSide.LEFT);
                if (this.iconSide.get() != piecelayout$iconside1) {
                    this.iconSide.setter(piecelayout$iconside1);
                    return true;
                } else {
                    return false;
                }
            }
        } else if (priv_pn(var1) && this.iconSide != null && (Boolean.FALSE.equals(var6) || this.headerSide == null)) {
            if (var6 == null) {
                return false;
            } else {
                float f = var2 - (var4[0] + var4[2] / 2.0F);
                if (Math.abs(f) < var4[2] * 0.08F) {
                    return false;
                } else {
                    PieceLayout.IconSide piecelayout$iconside = f > 0.0F ? PieceLayout.IconSide.LEFT : PieceLayout.IconSide.RIGHT;
                    if (this.iconSide.get() != piecelayout$iconside) {
                        this.iconSide.setter(piecelayout$iconside);
                        return true;
                    } else {
                        return false;
                    }
                }
            }
        } else {
            return false;
        }
    }

    public int slot(int var1, int var2) {
        int[] aint = this.columns(var2);

        for (int i = 0; i < var2; i++) {
            if (aint[i] == var1) {
                return i;
            }
        }

        return var1;
    }

    public void commit() {
        this.pieces.clear();
        this.pieces.addAll(this.list2);
    }

    public void begin() {
        this.list2.clear();
    }

    public void register(HudSetting<?> var1) {
        this.settings.add(var1);
    }

    public PieceLayout.Missing separator() {
        return this.separator == null ? PieceLayout.Missing.NONE : this.separator.get();
    }

    public void rows(List<String> var1) {
        this.list = var1;
    }

    public static int[] order(String var0, int var1) {
        int[] aint = new int[var1];
        boolean[] aboolean = new boolean[var1];
        int i = 0;

        for (String s : var0.split(",")) {
            String s1 = s.trim();
            if (priv_fn(s1)) {
                int j = Integer.parseInt(s1);
                if (j < var1 && !aboolean[j]) {
                    aboolean[j] = true;
                    aint[i++] = j;
                }
            }
        }

        for (int k = 0; k < var1; k++) {
            if (!aboolean[k]) {
                aint[i++] = k;
            }
        }

        return aint;
    }

    public int[] order(int var1) {
        return order(this.order == null ? "" : this.order.get(), var1);
    }

    public static int[] visible(int[] var0, boolean[] var1) {
        int i = 0;

        for (int j : var0) {
            if (var1[j]) {
                i++;
            }
        }

        int[] aint = new int[i];
        int l = 0;

        for (int k : var0) {
            if (var1[k]) {
                aint[l++] = k;
            }
        }

        return aint;
    }

    public void piece(HudContext var1, String var2, float var3, float var4, float var5, float var6) {
        if (var1 != null && !(var5 <= 0.0F) && !(var6 <= 0.0F) && HudLayout.editing()) {
            this.list2.add(new PieceLayout.NearestRow(var2, var1.toScreenX(var3), var1.toScreenY(var4), var1.toScreenW(var5), var1.toScreenH(var6)));
        }
    }

    public boolean move(int var1, int var2, int var3) {
        if (this.order == null) {
            return false;
        } else {
            String s = moved(this.order.get(), var1, var2, var3);
            if (s == null) {
                return false;
            } else {
                this.order.setter(s);
                return true;
            }
        }
    }

    public PieceLayout.Separator missing() {
        return this.missing == null ? PieceLayout.Separator.BAR : this.missing.get();
    }

    public boolean merged() {
        return this.merged != null && this.merged.isOn();
    }

    public int[] columns(int var1) {
        String s = this.colOrder == null ? "" : this.colOrder.get();
        if (!s.isEmpty()) {
            return order(s, var1);
        } else {
            int[] aint = new int[var1];

            for (int i = 0; i < var1; i++) {
                aint[i] = this.swapped() ? var1 - 1 - i : i;
            }

            return aint;
        }
    }

    public PieceLayout.HeaderSide headerSide() {
        if (this.headerSide == null) {
            return PieceLayout.HeaderSide.TOP;
        } else {
            PieceLayout.HeaderSide piecelayout$headerside = this.headerSide.get();
            return piecelayout$headerside == PieceLayout.HeaderSide.BOTTOM && this.headerSide.getDefaultValue() != PieceLayout.HeaderSide.BOTTOM
                ? PieceLayout.HeaderSide.TOP
                : piecelayout$headerside;
        }
    }

    public boolean hasMerge() {
        return this.merged != null;
    }

    public boolean vertical() {
        return this.orient != null && this.orient.get() == PieceLayout.Orient.VERTICAL;
    }

    private static boolean priv_fn(String var0) {
        if (!var0.isEmpty() && var0.length() <= 3) {
            for (int i = 0; i < var0.length(); i++) {
                if (var0.charAt(i) < '0' || var0.charAt(i) > '9') {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public static String moved(String var0, int var1, int var2, int var3) {
        if (var3 > 1 && var1 >= 0 && var1 < var3) {
            int[] aint = order(var0, var3);
            int i = -1;

            for (int j = 0; j < var3; j++) {
                if (aint[j] == var1) {
                    i = j;
                    break;
                }
            }

            int l = i + var2;
            if (i >= 0 && l >= 0 && l < var3) {
                aint[i] = aint[l];
                aint[l] = var1;
                StringBuilder stringbuilder = new StringBuilder();

                for (int k = 0; k < var3; k++) {
                    if (k > 0) {
                        stringbuilder.append(',');
                    }

                    stringbuilder.append(aint[k]);
                }

                return stringbuilder.toString();
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public List<String> rowOrder(List<String> var1) {
        PieceLayout.Sort piecelayout$sort = this.sort == null ? PieceLayout.Sort.CUSTOM : this.sort.get();
        if (piecelayout$sort != PieceLayout.Sort.CUSTOM) {
            ArrayList arraylist1 = new ArrayList<>(var1);
            arraylist1.sort(piecelayout$sort == PieceLayout.Sort.A_Z ? String.CASE_INSENSITIVE_ORDER : String.CASE_INSENSITIVE_ORDER.reversed());
            return arraylist1;
        } else if (this.rowOrder != null && !this.rowOrder.get().isEmpty()) {
            ArrayList arraylist = new ArrayList(var1.size());

            for (String s : this.rowOrder.get().split("\\|")) {
                if (var1.contains(s) && !arraylist.contains(s)) {
                    arraylist.add(s);
                }
            }

            for (String s1 : var1) {
                if (!arraylist.contains(s1)) {
                    arraylist.add(s1);
                }
            }

            return arraylist;
        } else {
            return var1;
        }
    }

    public boolean gapJoined(int var1) {
        if (this.rowMerged()) {
            return true;
        } else {
            String s = this.rowJoins == null ? "" : this.rowJoins.get();
            return var1 >= 0 && var1 < s.length() && s.charAt(var1) == '1';
        }
    }

    public boolean joinedLeft(int var1, int var2) {
        int i = this.slot(var1, var2);
        return i > 0 && this.gapJoined(i - 1);
    }

    public PieceLayout.Readout readout(PieceLayout.Readout var1) {
        return this.readout == null ? var1 : this.readout.get();
    }

    public void gaps(int var1) {
        this.intValue = Math.max(1, var1);
    }

    private static boolean priv_pn(String var0) {
        return "title".equals(var0) || "body".equals(var0);
    }

    private boolean priv_ln(String var1, float var2) {
        if (this.rowOrder != null && (this.sort == null || this.sort.get() == PieceLayout.Sort.CUSTOM)) {
            List<String> listx = this.rowOrder(this.list);
            if (!listx.contains(var1)) {
                return false;
            } else {
                ArrayList arraylist = new ArrayList(listx.size());
                int i = 0;

                for (String s : listx) {
                    if (!s.equals(var1)) {
                        arraylist.add(s);
                        PieceLayout.NearestRow piecelayout$nearestrow = this.priv_aan(s);
                        if (piecelayout$nearestrow != null && piecelayout$nearestrow.y() + piecelayout$nearestrow.h() / 2.0F < var2) {
                            i = arraylist.size();
                        }
                    }
                }

                arraylist.add(Math.min(i, arraylist.size()), var1);
                if (arraylist.equals(listx)) {
                    return false;
                } else {
                    this.rowOrder.setter(String.join("|", arraylist));
                    return true;
                }
            }
        } else {
            return false;
        }
    }

    private boolean priv_wn(float var1, float[] var2) {
        if (this.headerSide != null && this.headerSide.get() != PieceLayout.HeaderSide.HIDDEN) {
            float f = var2[1] + var2[3] / 2.0F;
            float f1 = var2[3] * 0.08F;
            PieceLayout.HeaderSide piecelayout$headerside;
            if (var1 < f - f1) {
                piecelayout$headerside = PieceLayout.HeaderSide.TOP;
            } else {
                if (!(var1 > f + f1)) {
                    return false;
                }

                piecelayout$headerside = PieceLayout.HeaderSide.BOTTOM;
            }

            if (piecelayout$headerside == PieceLayout.HeaderSide.BOTTOM && this.headerSide.getDefaultValue() != PieceLayout.HeaderSide.BOTTOM) {
                return false;
            } else if (this.headerSide() == piecelayout$headerside) {
                return false;
            } else {
                this.headerSide.setter(piecelayout$headerside);
                return true;
            }
        } else {
            return false;
        }
    }

    public boolean swapped() {
        return this.swapped != null && this.swapped.isOn();
    }

    public boolean iconRight() {
        return this.iconSide != null && this.iconSide.get() == PieceLayout.IconSide.RIGHT;
    }

    public boolean anyJoined() {
        return this.rowMerged() || this.rowJoins != null && this.rowJoins.get().indexOf(49) >= 0;
    }

    private boolean priv_ao(int var1, float var2, float var3) {
        int[] aint = this.order(this.intValue2);
        ArrayList<Integer> arraylist = new ArrayList<>();
        float f = Float.MAX_VALUE;
        float f1 = -Float.MAX_VALUE;
        float f2 = Float.MAX_VALUE;
        float f3 = -Float.MAX_VALUE;

        for (int i : aint) {
            PieceLayout.NearestRow piecelayout$nearestrow = this.priv_bbn(i);
            if (piecelayout$nearestrow != null) {
                float f4 = piecelayout$nearestrow.x() + piecelayout$nearestrow.w() / 2.0F;
                float f5 = piecelayout$nearestrow.y() + piecelayout$nearestrow.h() / 2.0F;
                f = Math.min(f, f4);
                f1 = Math.max(f1, f4);
                f2 = Math.min(f2, f5);
                f3 = Math.max(f3, f5);
                if (i != var1) {
                    arraylist.add(i);
                }
            }
        }

        if (arraylist.isEmpty()) {
            return false;
        } else {
            boolean flag = f1 - f >= f3 - f2;
            int j = 0;

            for (int k : arraylist) {
                PieceLayout.NearestRow piecelayout$nearestrow1 = this.priv_bbn(k);
                float f6 = flag
                    ? piecelayout$nearestrow1.x() + piecelayout$nearestrow1.w() / 2.0F
                    : piecelayout$nearestrow1.y() + piecelayout$nearestrow1.h() / 2.0F;
                if (f6 < (flag ? var2 : var3)) {
                    j++;
                }
            }

            ArrayList<Integer> arraylist1 = new ArrayList<>(aint.length);

            for (int i1 : aint) {
                if (i1 != var1) {
                    arraylist1.add(i1);
                }
            }

            int l = j < arraylist.size() ? arraylist1.indexOf(arraylist.get(j)) : arraylist1.indexOf(arraylist.get(arraylist.size() - 1)) + 1;
            arraylist1.add(l, var1);
            boolean flag1 = false;
            StringBuilder stringbuilder = new StringBuilder();

            for (int j1 = 0; j1 < arraylist1.size(); j1++) {
                flag1 |= arraylist1.get(j1) != aint[j1];
                if (j1 > 0) {
                    stringbuilder.append(',');
                }

                stringbuilder.append(arraylist1.get(j1));
            }

            if (!flag1) {
                return false;
            } else {
                this.order.setter(stringbuilder.toString());
                return true;
            }
        }
    }

    private int priv_nn(float var1) {
        return this.priv_mn(var1).size();
    }

    private PieceLayout.NearestRow priv_aan(String var1) {
        String s = "row" + var1;

        for (PieceLayout.NearestRow piecelayout$nearestrow : this.pieces) {
            if (piecelayout$nearestrow.key().equals(s)) {
                return piecelayout$nearestrow;
            }
        }

        return null;
    }

    private List<PieceLayout.NearestRow> priv_mn(float var1) {
        PieceLayout.NearestRow piecelayout$nearestrow = null;

        for (PieceLayout.NearestRow piecelayout$nearestrow1 : this.pieces) {
            if (piecelayout$nearestrow1.key().startsWith("col")
                && (
                    piecelayout$nearestrow == null
                        || Math.abs(var1 - (piecelayout$nearestrow1.y() + piecelayout$nearestrow1.h() / 2.0F))
                            < Math.abs(var1 - (piecelayout$nearestrow.y() + piecelayout$nearestrow.h() / 2.0F))
                )) {
                piecelayout$nearestrow = piecelayout$nearestrow1;
            }
        }

        ArrayList arraylist = new ArrayList();
        if (piecelayout$nearestrow == null) {
            return arraylist;
        } else {
            for (PieceLayout.NearestRow piecelayout$nearestrow2 : this.pieces) {
                if (piecelayout$nearestrow2.key().startsWith("col") && Math.abs(piecelayout$nearestrow2.y() - piecelayout$nearestrow.y()) < 0.5F) {
                    arraylist.add(piecelayout$nearestrow2);
                }
            }

            return arraylist;
        }
    }

    public boolean rowMerged() {
        if (this.rowLockedByMerge && this.merged()) {
            return true;
        } else {
            return this.rowMerged == null ? this.merged() : this.rowMerged.isOn();
        }
    }

    public PieceLayout.HeaderJoin headerJoin() {
        if (this.headerJoin == null) {
            return this.merged() ? PieceLayout.HeaderJoin.FUSED : PieceLayout.HeaderJoin.SEPARATE;
        } else {
            return this.headerJoin.get();
        }
    }

    private boolean priv_yn(int var1, float var2, float var3) {
        List<PieceLayout.NearestRow> listx = this.priv_mn(var3);
        int i = listx.size();
        int[] aint = this.columns(i);
        int j = 0;

        for (PieceLayout.NearestRow piecelayout$nearestrow : listx) {
            if (!piecelayout$nearestrow.key().equals("col" + var1) && piecelayout$nearestrow.x() + piecelayout$nearestrow.w() / 2.0F < var2) {
                j++;
            }
        }

        ArrayList<Integer> arraylist = new ArrayList<>(i);

        for (int k : aint) {
            if (k != var1) {
                arraylist.add(k);
            }
        }

        arraylist.add(Math.min(j, arraylist.size()), var1);
        boolean flag = false;
        boolean flag1 = true;
        StringBuilder stringbuilder = new StringBuilder();

        for (int l = 0; l < i; l++) {
            flag |= arraylist.get(l) != aint[l];
            flag1 &= arraylist.get(l) == i - 1 - l;
            if (l > 0) {
                stringbuilder.append(',');
            }

            stringbuilder.append(arraylist.get(l));
        }

        if (!flag) {
            return false;
        } else {
            this.colOrder.setter(stringbuilder.toString());
            this.swapped.setter(Boolean.valueOf(flag1));
            return true;
        }
    }

    private PieceLayout.NearestRow priv_bbn(int var1) {
        String s = "item" + var1;

        for (PieceLayout.NearestRow piecelayout$nearestrow : this.pieces) {
            if (piecelayout$nearestrow.key().equals(s)) {
                return piecelayout$nearestrow;
            }
        }

        return null;
    }

    public List<HudSetting<?>> settings() {
        return this.settings;
    }

    public PieceLayout.NearestRow pieceAt(double var1, double var3, boolean var5) {
        PieceLayout.NearestRow piecelayout$nearestrow = null;

        for (PieceLayout.NearestRow piecelayout$nearestrow1 : this.pieces) {
            if (piecelayout$nearestrow1.separator() == var5
                && piecelayout$nearestrow1.hit(var1, var3)
                && (
                    piecelayout$nearestrow == null
                        || piecelayout$nearestrow1.w() * piecelayout$nearestrow1.h() < piecelayout$nearestrow.w() * piecelayout$nearestrow.h()
                )) {
                piecelayout$nearestrow = piecelayout$nearestrow1;
            }
        }

        return piecelayout$nearestrow;
    }

    public boolean splitAll() {
        if (this.headerFused()) {
            this.toggleHeaderFused();
        }

        if (this.rowMerged()) {
            this.toggleRowMerged();
        }

        return true;
    }

    public boolean toggleGap(int var1) {
        if (this.rowMerged != null && this.rowJoins != null) {
            int i = Math.max(this.intValue, var1 + 1);
            StringBuilder stringbuilder = new StringBuilder();

            for (int j = 0; j < i; j++) {
                stringbuilder.append((char)(this.gapJoined(j) != (j == var1) ? '1' : '0'));
            }

            boolean flag = stringbuilder.indexOf("0") < 0;
            this.rowJoins.setter(flag ? "" : stringbuilder.toString());
            this.rowMerged.setter(Boolean.valueOf(flag));
            return true;
        } else {
            return this.toggleRowMerged();
        }
    }

    public void clearLift() {
        this.liftedRow = null;
    }

    public PieceLayout.NearestRow rowAt(double var1, double var3) {
        for (PieceLayout.NearestRow piecelayout$nearestrow : this.pieces) {
            if (piecelayout$nearestrow.key().startsWith("row") && piecelayout$nearestrow.hit(var1, var3)) {
                return piecelayout$nearestrow;
            }
        }

        return null;
    }

    public boolean draggable(String var1) {
        if (var1.startsWith("row")) {
            return this.rowOrder != null;
        } else if (var1.startsWith("item")) {
            return this.order != null || this.headerSide != null;
        } else if ("header".equals(var1)) {
            return this.headerSide != null;
        } else if (var1.startsWith("col")) {
            return this.swapped != null;
        } else {
            return "icon".equals(var1) ? this.iconSide != null : this.iconSide != null && priv_pn(var1);
        }
    }

    public PieceLayout.NearestRow nearestRow(double var1) {
        PieceLayout.NearestRow piecelayout$nearestrow = null;
        double d0 = Double.MAX_VALUE;

        for (PieceLayout.NearestRow piecelayout$nearestrow1 : this.pieces) {
            if (piecelayout$nearestrow1.key().startsWith("row")) {
                double d1 = Math.abs(var1 - (double)(piecelayout$nearestrow1.y() + piecelayout$nearestrow1.h() / 2.0F));
                if (d1 < d0) {
                    d0 = d1;
                    piecelayout$nearestrow = piecelayout$nearestrow1;
                }
            }
        }

        return piecelayout$nearestrow;
    }

    public void liftRow(String var1) {
        this.liftedRow = var1;
    }

    public boolean headerMerged() {
        return this.headerJoin() != PieceLayout.HeaderJoin.SEPARATE;
    }

    public boolean headerBottom() {
        return this.headerSide() == PieceLayout.HeaderSide.BOTTOM;
    }

    public boolean hasHeaderMerge() {
        return this.headerJoin != null;
    }

    public boolean headerFused() {
        return this.headerJoin != null ? this.headerJoin.get() == PieceLayout.HeaderJoin.FUSED : this.merged != null && this.merged.isOn();
    }

    public boolean textSeparated() {
        return this.textSeparated != null && this.textSeparated.isOn();
    }

    public boolean joinedRight(int var1, int var2) {
        int i = this.slot(var1, var2);
        return i < var2 - 1 && this.gapJoined(i);
    }

    public boolean headerHidden() {
        return this.headerSide() == PieceLayout.HeaderSide.HIDDEN;
    }

    public boolean toggleTextSeparated() {
        if (this.textSeparated == null) {
            return false;
        } else {
            this.textSeparated.toggle();
            return true;
        }
    }

    public boolean toggleMerged() {
        if (this.merged == null) {
            return false;
        } else {
            this.merged.toggle();
            if (this.headerJoin != null) {
                this.headerJoin.setter(this.merged.isOn() ? PieceLayout.HeaderJoin.FUSED : PieceLayout.HeaderJoin.CHIP);
            }

            return true;
        }
    }

    public boolean toggleRowMerged() {
        if (this.rowMerged == null) {
            return this.toggleMerged();
        } else {
            this.rowMerged.toggle();
            this.rowJoins.setter("");
            return true;
        }
    }

    public boolean toggleHeaderFused() {
        if (this.headerJoin == null) {
            return this.toggleMerged();
        } else {
            boolean flag = !this.headerFused();
            this.headerJoin.setter(flag ? PieceLayout.HeaderJoin.FUSED : PieceLayout.HeaderJoin.CHIP);
            if (this.merged != null) {
                this.merged.setter(Boolean.valueOf(flag));
            }

            return true;
        }
    }

    public boolean toggleHeaderMerged() {
        if (this.headerJoin == null) {
            return this.toggleMerged();
        } else {
            boolean flag = this.headerMerged();
            this.headerJoin.setter(flag ? PieceLayout.HeaderJoin.SEPARATE : PieceLayout.HeaderJoin.CHIP);
            if (flag && this.merged != null) {
                this.merged.setter(Boolean.valueOf(false));
            }

            return true;
        }
    }

    public void onSettingChanged(HudSetting<?> var1) {
        if (var1 == this.rowMerged && this.rowJoins != null) {
            this.rowJoins.setter("");
        }

        if (var1 == this.swapped && this.colOrder != null) {
            this.colOrder.setter("");
        }

        if (var1 == this.merged && this.headerJoin != null) {
            this.headerJoin.setter(this.merged.isOn() ? PieceLayout.HeaderJoin.FUSED : PieceLayout.HeaderJoin.CHIP);
        } else if (var1 == this.headerJoin && this.merged != null) {
            this.merged.setter(Boolean.valueOf(this.headerFused()));
        }
    }

    public boolean reordersRows() {
        return this.rowOrder != null && (this.sort == null || this.sort.get() == PieceLayout.Sort.CUSTOM);
    }

    public List<PieceLayout.NearestRow> pieces() {
        return this.pieces;
    }

    @Environment(EnvType.CLIENT)
    public static enum HeaderJoin {
        SEPARATE,
        CHIP,
        FUSED;
    }

    @Environment(EnvType.CLIENT)
    public static enum HeaderSide {
        TOP,
        BOTTOM,
        HIDDEN;
    }

    @Environment(EnvType.CLIENT)
    public static enum IconSide {
        LEFT,
        RIGHT;
    }

    @Environment(EnvType.CLIENT)
    public static enum Missing {
        NONE,
        LINE,
        DOT,
        BULLET,
        PIPE,
        SLASH,
        DASH;
    }

    @Environment(EnvType.CLIENT)
    public static record NearestRow(String key, float x, float y, float w, float h) {
        public boolean separator() {
            return this.key.startsWith("sep");
        }

        public boolean hit(double var1, double var3) {
            return var1 >= (double)this.x && var1 <= (double)(this.x + this.w) && var3 >= (double)this.y && var3 <= (double)(this.y + this.h);
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Orient {
        HORIZONTAL,
        VERTICAL;
    }

    @Environment(EnvType.CLIENT)
    public static final class Pieces {
        private static final String ZELESTA_HUD_LAYOUT = "zelesta.hud.layout";
        private final HudElement hudElement;
        private final PieceLayout pieceLayout = new PieceLayout();

        public PieceLayout.Pieces mergeHeader() {
            this.pieceLayout.headerJoin = this.priv_kn(new HudModeSetting<>("header_join", PieceLayout.HeaderJoin.CHIP));
            return this;
        }

        public Pieces(HudElement var1) {
            this.hudElement = var1;
        }

        public PieceLayout.Pieces merge() {
            this.pieceLayout.merged = this.priv_kn(new HudBooleanSetting("merged", false));
            return this;
        }

        public PieceLayout.Pieces merge(PieceLayout.Missing var1) {
            this.merge();
            this.pieceLayout.separator = this.priv_kn(new HudModeSetting<>("separator", var1));
            this.pieceLayout.separator.visibleWhen(this.pieceLayout::anyJoined);
            return this;
        }

        public PieceLayout build() {
            this.hudElement.finishPieces(this.pieceLayout);
            return this.pieceLayout;
        }

        public PieceLayout.Pieces swap() {
            this.pieceLayout.swapped = this.priv_kn(new HudBooleanSetting("swapped", false));
            this.pieceLayout.colOrder = new HudTextSetting("col_order", "", 32);
            this.pieceLayout.colOrder.visibleWhen(() -> false);
            this.hudElement.addPiece(this.pieceLayout.colOrder);
            return this;
        }

        public PieceLayout.Pieces reorder() {
            this.pieceLayout.order = new HudTextSetting("order", "", 48);
            this.pieceLayout.order.visibleWhen(() -> false);
            this.hudElement.addPiece(this.pieceLayout.order);
            return this;
        }

        public PieceLayout.Pieces header(PieceLayout.HeaderSide var1) {
            this.pieceLayout.headerSide = this.priv_kn(new HudModeSetting<>("header_side", var1));
            return this;
        }

        public PieceLayout.Pieces missing() {
            this.pieceLayout.missing = this.priv_kn(new HudModeSetting<>("missing", PieceLayout.Separator.BAR));
            return this;
        }

        public PieceLayout.Pieces icon(PieceLayout.IconSide var1) {
            this.pieceLayout.iconSide = this.priv_kn(new HudModeSetting<>("icon_side", var1));
            return this;
        }

        public PieceLayout.Pieces orient() {
            this.pieceLayout.orient = this.priv_kn(new HudModeSetting<>("orient", PieceLayout.Orient.HORIZONTAL));
            return this;
        }

        public PieceLayout.Pieces readout(PieceLayout.Readout var1) {
            this.pieceLayout.readout = this.priv_kn(new HudModeSetting<>("readout", var1));
            return this;
        }

        public PieceLayout.Pieces reorderRows() {
            this.pieceLayout.rowOrder = new HudTextSetting("row_order", "", 512);
            this.pieceLayout.rowOrder.visibleWhen(() -> false);
            this.hudElement.addPiece(this.pieceLayout.rowOrder);
            this.pieceLayout.sort = this.priv_kn(new HudModeSetting<>("sort", PieceLayout.Sort.CUSTOM));
            return this;
        }

        public PieceLayout.Pieces lockRowOnMerge() {
            this.pieceLayout.rowLockedByMerge = true;
            if (this.pieceLayout.rowMerged != null) {
                this.pieceLayout.rowMerged.visibleWhen(() -> !this.pieceLayout.merged());
            }

            return this;
        }

        public PieceLayout.Pieces separateText() {
            this.pieceLayout.textSeparated = this.priv_kn(new HudBooleanSetting("separate_text", false));
            return this;
        }

        private <S extends HudSetting<?>> S priv_kn(S var1) {
            var1.translatedAs("zelesta.hud.layout");
            this.hudElement.addPiece(var1);
            this.pieceLayout.register(var1);
            return var1;
        }

        public PieceLayout.Pieces mergeRow() {
            this.pieceLayout.rowMerged = this.priv_kn(new HudBooleanSetting("row_merged", false));
            this.pieceLayout.rowJoins = new HudTextSetting("row_joins", "", 16);
            this.pieceLayout.rowJoins.visibleWhen(() -> false);
            this.hudElement.addPiece(this.pieceLayout.rowJoins);
            return this;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Readout {
        RING,
        BAR,
        TIMER;
    }

    @Environment(EnvType.CLIENT)
    public static enum Separator {
        BAR,
        DASH,
        CROSS,
        DOT,
        NONE;
    }

    @Environment(EnvType.CLIENT)
    public static enum Sort {
        CUSTOM,
        A_Z,
        Z_A;
    }
}

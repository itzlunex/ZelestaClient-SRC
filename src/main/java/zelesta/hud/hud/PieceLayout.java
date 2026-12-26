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
    private int equipmentSlotCount;
    public int lastMergeState = -1;
    public String liftedRow;
    private List<String> list = List.of();
    private final List<HudSetting<?>> settings = new ArrayList<>();
    private final List<PieceLayout.NearestRow> pieces = new ArrayList<>();
    private final List<PieceLayout.NearestRow> list2 = new ArrayList<>();

    public void items(int equipmentSlotCount) {
        this.equipmentSlotCount = equipmentSlotCount;
    }

    public boolean place(String text, float width, float width2, float[] bounds, PieceLayout.NearestRow nearestRow) {
        return this.place(text, width, width2, bounds, nearestRow, null);
    }

    public boolean place(String text, float width, float width2, float[] bounds, PieceLayout.NearestRow nearestRow, Boolean var6) {
        if (text.startsWith("row")) {
            return nearestRow != null && nearestRow.key().startsWith("row") && this.moveRow(text.substring(3), width2);
        } else if (("header".equals(text) || text.startsWith("item")) && this.moveHeaderSide(width2, bounds)) {
            return true;
        } else if (text.startsWith("item") && this.order != null) {
            return this.moveItem(Integer.parseInt(text.substring(4)), width, width2);
        } else if (text.startsWith("col") && this.swapped != null) {
            int i = Integer.parseInt(text.substring(3));
            if (this.colOrder != null && this.columnCountAt(width2) > 2) {
                return this.moveColumn(i, width, width2);
            } else {
                float f2 = bounds[0] + bounds[2] / 2.0F;
                if (Math.abs(width - f2) < bounds[2] * 0.08F) {
                    return false;
                } else {
                    boolean flag = width > f2;
                    boolean flag1 = i == 0 ? flag : !flag;
                    if (this.swapped.isOn() != flag1) {
                        this.swapped.setter(Boolean.valueOf(flag1));
                        return true;
                    } else {
                        return false;
                    }
                }
            }
        } else if ("icon".equals(text) && this.iconSide != null) {
            float f1 = this.vertical() ? width2 - (bounds[1] + bounds[3] / 2.0F) : width - (bounds[0] + bounds[2] / 2.0F);
            if (Math.abs(f1) < (this.vertical() ? bounds[3] : bounds[2]) * 0.08F) {
                return false;
            } else {
                PieceLayout.IconSide iconSide = this.vertical()
                    ? (width2 > bounds[1] + bounds[3] / 2.0F ? PieceLayout.IconSide.RIGHT : PieceLayout.IconSide.LEFT)
                    : (width > bounds[0] + bounds[2] / 2.0F ? PieceLayout.IconSide.RIGHT : PieceLayout.IconSide.LEFT);
                if (this.iconSide.get() != iconSide) {
                    this.iconSide.setter(iconSide);
                    return true;
                } else {
                    return false;
                }
            }
        } else if (isTextPart(text) && this.iconSide != null && (Boolean.FALSE.equals(var6) || this.headerSide == null)) {
            if (var6 == null) {
                return false;
            } else {
                float f = width - (bounds[0] + bounds[2] / 2.0F);
                if (Math.abs(f) < bounds[2] * 0.08F) {
                    return false;
                } else {
                    PieceLayout.IconSide iconSide = f > 0.0F ? PieceLayout.IconSide.LEFT : PieceLayout.IconSide.RIGHT;
                    if (this.iconSide.get() != iconSide) {
                        this.iconSide.setter(iconSide);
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

    public int slot(int var1, int equipmentSlotCount) {
        int[] aint = this.columns(equipmentSlotCount);

        for (int i = 0; i < equipmentSlotCount; i++) {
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

    public void register(HudSetting<?> hudSetting) {
        this.settings.add(hudSetting);
    }

    public PieceLayout.Missing separator() {
        return this.separator == null ? PieceLayout.Missing.NONE : this.separator.get();
    }

    public void rows(List<String> list) {
        this.list = list;
    }

    public static int[] order(String order, int equipmentSlotCount) {
        int[] aint = new int[equipmentSlotCount];
        boolean[] aboolean = new boolean[equipmentSlotCount];
        int i = 0;

        for (String s : order.split(",")) {
            String s1 = s.trim();
            if (isShortNumber(s1)) {
                int j = Integer.parseInt(s1);
                if (j < equipmentSlotCount && !aboolean[j]) {
                    aboolean[j] = true;
                    aint[i++] = j;
                }
            }
        }

        for (int k = 0; k < equipmentSlotCount; k++) {
            if (!aboolean[k]) {
                aint[i++] = k;
            }
        }

        return aint;
    }

    public int[] order(int equipmentSlotCount) {
        return order(this.order == null ? "" : this.order.get(), equipmentSlotCount);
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

    public void piece(HudContext hud, String name, float x, float y, float width, float height) {
        if (hud != null && !(width <= 0.0F) && !(height <= 0.0F) && HudLayout.editing()) {
            this.list2.add(new PieceLayout.NearestRow(name, hud.toScreenX(x), hud.toScreenY(y), hud.toScreenW(width), hud.toScreenH(height)));
        }
    }

    public boolean move(int var1, int var2, int equipmentSlotCount) {
        if (this.order == null) {
            return false;
        } else {
            String s = moved(this.order.get(), var1, var2, equipmentSlotCount);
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

    public int[] columns(int equipmentSlotCount) {
        String colOrder = this.colOrder == null ? "" : this.colOrder.get();
        if (!colOrder.isEmpty()) {
            return order(colOrder, equipmentSlotCount);
        } else {
            int[] aint = new int[equipmentSlotCount];

            for (int i = 0; i < equipmentSlotCount; i++) {
                aint[i] = this.swapped() ? equipmentSlotCount - 1 - i : i;
            }

            return aint;
        }
    }

    public PieceLayout.HeaderSide headerSide() {
        if (this.headerSide == null) {
            return PieceLayout.HeaderSide.TOP;
        } else {
            PieceLayout.HeaderSide headerSide = this.headerSide.get();
            return headerSide == PieceLayout.HeaderSide.BOTTOM && this.headerSide.getDefaultValue() != PieceLayout.HeaderSide.BOTTOM
                ? PieceLayout.HeaderSide.TOP
                : headerSide;
        }
    }

    public boolean hasMerge() {
        return this.merged != null;
    }

    public boolean vertical() {
        return this.orient != null && this.orient.get() == PieceLayout.Orient.VERTICAL;
    }

    private static boolean isShortNumber(String text) {
        if (!text.isEmpty() && text.length() <= 3) {
            for (int i = 0; i < text.length(); i++) {
                if (text.charAt(i) < '0' || text.charAt(i) > '9') {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public static String moved(String order, int var1, int var2, int equipmentSlotCount) {
        if (equipmentSlotCount > 1 && var1 >= 0 && var1 < equipmentSlotCount) {
            int[] aint = order(order, equipmentSlotCount);
            int i = -1;

            for (int j = 0; j < equipmentSlotCount; j++) {
                if (aint[j] == var1) {
                    i = j;
                    break;
                }
            }

            int l = i + var2;
            if (i >= 0 && l >= 0 && l < equipmentSlotCount) {
                aint[i] = aint[l];
                aint[l] = var1;
                StringBuilder builder = new StringBuilder();

                for (int k = 0; k < equipmentSlotCount; k++) {
                    if (k > 0) {
                        builder.append(',');
                    }

                    builder.append(aint[k]);
                }

                return builder.toString();
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public List<String> rowOrder(List<String> list) {
        PieceLayout.Sort sort = this.sort == null ? PieceLayout.Sort.CUSTOM : this.sort.get();
        if (sort != PieceLayout.Sort.CUSTOM) {
            ArrayList list2 = new ArrayList<>(list);
            list2.sort(sort == PieceLayout.Sort.A_Z ? String.CASE_INSENSITIVE_ORDER : String.CASE_INSENSITIVE_ORDER.reversed());
            return list2;
        } else if (this.rowOrder != null && !this.rowOrder.get().isEmpty()) {
            ArrayList list2 = new ArrayList(list.size());

            for (String s : this.rowOrder.get().split("\\|")) {
                if (list.contains(s) && !list2.contains(s)) {
                    list2.add(s);
                }
            }

            for (String s1 : list) {
                if (!list2.contains(s1)) {
                    list2.add(s1);
                }
            }

            return list2;
        } else {
            return list;
        }
    }

    public boolean gapJoined(int var1) {
        if (this.rowMerged()) {
            return true;
        } else {
            String rowJoins = this.rowJoins == null ? "" : this.rowJoins.get();
            return var1 >= 0 && var1 < rowJoins.length() && rowJoins.charAt(var1) == '1';
        }
    }

    public boolean joinedLeft(int var1, int equipmentSlotCount) {
        int i = this.slot(var1, equipmentSlotCount);
        return i > 0 && this.gapJoined(i - 1);
    }

    public PieceLayout.Readout readout(PieceLayout.Readout ring) {
        return this.readout == null ? ring : this.readout.get();
    }

    public void gaps(int var1) {
        this.intValue = Math.max(1, var1);
    }

    private static boolean isTextPart(String text) {
        return "title".equals(text) || "body".equals(text);
    }

    private boolean moveRow(String text, float width) {
        if (this.rowOrder != null && (this.sort == null || this.sort.get() == PieceLayout.Sort.CUSTOM)) {
            List<String> list = this.rowOrder(this.list);
            if (!list.contains(text)) {
                return false;
            } else {
                ArrayList list2 = new ArrayList(list.size());
                int i = 0;

                for (String s : list) {
                    if (!s.equals(text)) {
                        list2.add(s);
                        PieceLayout.NearestRow nearestRow = this.rowPiece(s);
                        if (nearestRow != null && nearestRow.y() + nearestRow.h() / 2.0F < width) {
                            i = list2.size();
                        }
                    }
                }

                list2.add(Math.min(i, list2.size()), text);
                if (list2.equals(list)) {
                    return false;
                } else {
                    this.rowOrder.setter(String.join("|", list2));
                    return true;
                }
            }
        } else {
            return false;
        }
    }

    private boolean moveHeaderSide(float width, float[] bounds) {
        if (this.headerSide != null && this.headerSide.get() != PieceLayout.HeaderSide.HIDDEN) {
            float f = bounds[1] + bounds[3] / 2.0F;
            float f1 = bounds[3] * 0.08F;
            PieceLayout.HeaderSide top;
            if (width < f - f1) {
                top = PieceLayout.HeaderSide.TOP;
            } else {
                if (!(width > f + f1)) {
                    return false;
                }

                top = PieceLayout.HeaderSide.BOTTOM;
            }

            if (top == PieceLayout.HeaderSide.BOTTOM && this.headerSide.getDefaultValue() != PieceLayout.HeaderSide.BOTTOM) {
                return false;
            } else if (this.headerSide() == top) {
                return false;
            } else {
                this.headerSide.setter(top);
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

    private boolean moveItem(int var1, float width, float width2) {
        int[] aint = this.order(this.equipmentSlotCount);
        ArrayList<Integer> list = new ArrayList<>();
        float maxValue = Float.MAX_VALUE;
        float f1 = -Float.MAX_VALUE;
        float maxValue2 = Float.MAX_VALUE;
        float f3 = -Float.MAX_VALUE;

        for (int i : aint) {
            PieceLayout.NearestRow nearestRow = this.itemPiece(i);
            if (nearestRow != null) {
                float f4 = nearestRow.x() + nearestRow.w() / 2.0F;
                float f5 = nearestRow.y() + nearestRow.h() / 2.0F;
                maxValue = Math.min(maxValue, f4);
                f1 = Math.max(f1, f4);
                maxValue2 = Math.min(maxValue2, f5);
                f3 = Math.max(f3, f5);
                if (i != var1) {
                    list.add(i);
                }
            }
        }

        if (list.isEmpty()) {
            return false;
        } else {
            boolean flag = f1 - maxValue >= f3 - maxValue2;
            int j = 0;

            for (int k : list) {
                PieceLayout.NearestRow nearestRow = this.itemPiece(k);
                float f6 = flag
                    ? nearestRow.x() + nearestRow.w() / 2.0F
                    : nearestRow.y() + nearestRow.h() / 2.0F;
                if (f6 < (flag ? width : width2)) {
                    j++;
                }
            }

            ArrayList<Integer> list2 = new ArrayList<>(aint.length);

            for (int i1 : aint) {
                if (i1 != var1) {
                    list2.add(i1);
                }
            }

            int l = j < list.size() ? list2.indexOf(list.get(j)) : list2.indexOf(list.get(list.size() - 1)) + 1;
            list2.add(l, var1);
            boolean flag1 = false;
            StringBuilder builder = new StringBuilder();

            for (int j1 = 0; j1 < list2.size(); j1++) {
                flag1 |= list2.get(j1) != aint[j1];
                if (j1 > 0) {
                    builder.append(',');
                }

                builder.append(list2.get(j1));
            }

            if (!flag1) {
                return false;
            } else {
                this.order.setter(builder.toString());
                return true;
            }
        }
    }

    private int columnCountAt(float width) {
        return this.columnsNear(width).size();
    }

    private PieceLayout.NearestRow rowPiece(String text) {
        String s = "row" + text;

        for (PieceLayout.NearestRow piece : this.pieces) {
            if (piece.key().equals(s)) {
                return piece;
            }
        }

        return null;
    }

    private List<PieceLayout.NearestRow> columnsNear(float width) {
        PieceLayout.NearestRow piece = null;

        for (PieceLayout.NearestRow piece2 : this.pieces) {
            if (piece2.key().startsWith("col")
                && (
                    piece == null
                        || Math.abs(width - (piece2.y() + piece2.h() / 2.0F))
                            < Math.abs(width - (piece.y() + piece.h() / 2.0F))
                )) {
                piece = piece2;
            }
        }

        ArrayList list = new ArrayList();
        if (piece == null) {
            return list;
        } else {
            for (PieceLayout.NearestRow piece2 : this.pieces) {
                if (piece2.key().startsWith("col") && Math.abs(piece2.y() - piece.y()) < 0.5F) {
                    list.add(piece2);
                }
            }

            return list;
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

    private boolean moveColumn(int var1, float width, float width2) {
        List<PieceLayout.NearestRow> list = this.columnsNear(width2);
        int equipmentSlotCount = list.size();
        int[] aint = this.columns(equipmentSlotCount);
        int j = 0;

        for (PieceLayout.NearestRow nearestRow : list) {
            if (!nearestRow.key().equals("col" + var1) && nearestRow.x() + nearestRow.w() / 2.0F < width) {
                j++;
            }
        }

        ArrayList<Integer> list2 = new ArrayList<>(equipmentSlotCount);

        for (int k : aint) {
            if (k != var1) {
                list2.add(k);
            }
        }

        list2.add(Math.min(j, list2.size()), var1);
        boolean flag = false;
        boolean flag1 = true;
        StringBuilder builder = new StringBuilder();

        for (int l = 0; l < equipmentSlotCount; l++) {
            flag |= list2.get(l) != aint[l];
            flag1 &= list2.get(l) == equipmentSlotCount - 1 - l;
            if (l > 0) {
                builder.append(',');
            }

            builder.append(list2.get(l));
        }

        if (!flag) {
            return false;
        } else {
            this.colOrder.setter(builder.toString());
            this.swapped.setter(Boolean.valueOf(flag1));
            return true;
        }
    }

    private PieceLayout.NearestRow itemPiece(int var1) {
        String s = "item" + var1;

        for (PieceLayout.NearestRow piece : this.pieces) {
            if (piece.key().equals(s)) {
                return piece;
            }
        }

        return null;
    }

    public List<HudSetting<?>> settings() {
        return this.settings;
    }

    public PieceLayout.NearestRow pieceAt(double width, double width2, boolean var5) {
        PieceLayout.NearestRow piece = null;

        for (PieceLayout.NearestRow piece2 : this.pieces) {
            if (piece2.separator() == var5
                && piece2.hit(width, width2)
                && (
                    piece == null
                        || piece2.w() * piece2.h() < piece.w() * piece.h()
                )) {
                piece = piece2;
            }
        }

        return piece;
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
            StringBuilder builder = new StringBuilder();

            for (int j = 0; j < i; j++) {
                builder.append((char)(this.gapJoined(j) != (j == var1) ? '1' : '0'));
            }

            boolean flag = builder.indexOf("0") < 0;
            this.rowJoins.setter(flag ? "" : builder.toString());
            this.rowMerged.setter(Boolean.valueOf(flag));
            return true;
        } else {
            return this.toggleRowMerged();
        }
    }

    public void clearLift() {
        this.liftedRow = null;
    }

    public PieceLayout.NearestRow rowAt(double width, double width2) {
        for (PieceLayout.NearestRow piece : this.pieces) {
            if (piece.key().startsWith("row") && piece.hit(width, width2)) {
                return piece;
            }
        }

        return null;
    }

    public boolean draggable(String text) {
        if (text.startsWith("row")) {
            return this.rowOrder != null;
        } else if (text.startsWith("item")) {
            return this.order != null || this.headerSide != null;
        } else if ("header".equals(text)) {
            return this.headerSide != null;
        } else if (text.startsWith("col")) {
            return this.swapped != null;
        } else {
            return "icon".equals(text) ? this.iconSide != null : this.iconSide != null && isTextPart(text);
        }
    }

    public PieceLayout.NearestRow nearestRow(double width) {
        PieceLayout.NearestRow piece = null;
        double maxValue = Double.MAX_VALUE;

        for (PieceLayout.NearestRow piece2 : this.pieces) {
            if (piece2.key().startsWith("row")) {
                double maxValue2 = Math.abs(width - (double)(piece2.y() + piece2.h() / 2.0F));
                if (maxValue2 < maxValue) {
                    maxValue = maxValue2;
                    piece = piece2;
                }
            }
        }

        return piece;
    }

    public void liftRow(String liftedRow) {
        this.liftedRow = liftedRow;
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

    public boolean joinedRight(int var1, int equipmentSlotCount) {
        int i = this.slot(var1, equipmentSlotCount);
        return i < equipmentSlotCount - 1 && this.gapJoined(i);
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
            boolean headerMerged = this.headerMerged();
            this.headerJoin.setter(headerMerged ? PieceLayout.HeaderJoin.SEPARATE : PieceLayout.HeaderJoin.CHIP);
            if (headerMerged && this.merged != null) {
                this.merged.setter(Boolean.valueOf(false));
            }

            return true;
        }
    }

    public void onSettingChanged(HudSetting<?> hudSetting) {
        if (hudSetting == this.rowMerged && this.rowJoins != null) {
            this.rowJoins.setter("");
        }

        if (hudSetting == this.swapped && this.colOrder != null) {
            this.colOrder.setter("");
        }

        if (hudSetting == this.merged && this.headerJoin != null) {
            this.headerJoin.setter(this.merged.isOn() ? PieceLayout.HeaderJoin.FUSED : PieceLayout.HeaderJoin.CHIP);
        } else if (hudSetting == this.headerJoin && this.merged != null) {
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

        public boolean hit(double width, double width2) {
            return width >= (double)this.x && width <= (double)(this.x + this.w) && width2 >= (double)this.y && width2 <= (double)(this.y + this.h);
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
            this.pieceLayout.headerJoin = this.registerPiece(new HudModeSetting<>("header_join", PieceLayout.HeaderJoin.CHIP));
            return this;
        }

        public Pieces(HudElement hudElement) {
            this.hudElement = hudElement;
        }

        public PieceLayout.Pieces merge() {
            this.pieceLayout.merged = this.registerPiece(new HudBooleanSetting("merged", false));
            return this;
        }

        public PieceLayout.Pieces merge(PieceLayout.Missing none) {
            this.merge();
            this.pieceLayout.separator = this.registerPiece(new HudModeSetting<>("separator", none));
            this.pieceLayout.separator.visibleWhen(this.pieceLayout::anyJoined);
            return this;
        }

        public PieceLayout build() {
            this.hudElement.finishPieces(this.pieceLayout);
            return this.pieceLayout;
        }

        public PieceLayout.Pieces swap() {
            this.pieceLayout.swapped = this.registerPiece(new HudBooleanSetting("swapped", false));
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

        public PieceLayout.Pieces header(PieceLayout.HeaderSide top) {
            this.pieceLayout.headerSide = this.registerPiece(new HudModeSetting<>("header_side", top));
            return this;
        }

        public PieceLayout.Pieces missing() {
            this.pieceLayout.missing = this.registerPiece(new HudModeSetting<>("missing", PieceLayout.Separator.BAR));
            return this;
        }

        public PieceLayout.Pieces icon(PieceLayout.IconSide left) {
            this.pieceLayout.iconSide = this.registerPiece(new HudModeSetting<>("icon_side", left));
            return this;
        }

        public PieceLayout.Pieces orient() {
            this.pieceLayout.orient = this.registerPiece(new HudModeSetting<>("orient", PieceLayout.Orient.HORIZONTAL));
            return this;
        }

        public PieceLayout.Pieces readout(PieceLayout.Readout ring) {
            this.pieceLayout.readout = this.registerPiece(new HudModeSetting<>("readout", ring));
            return this;
        }

        public PieceLayout.Pieces reorderRows() {
            this.pieceLayout.rowOrder = new HudTextSetting("row_order", "", 512);
            this.pieceLayout.rowOrder.visibleWhen(() -> false);
            this.hudElement.addPiece(this.pieceLayout.rowOrder);
            this.pieceLayout.sort = this.registerPiece(new HudModeSetting<>("sort", PieceLayout.Sort.CUSTOM));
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
            this.pieceLayout.textSeparated = this.registerPiece(new HudBooleanSetting("separate_text", false));
            return this;
        }

        private <S extends HudSetting<?>> S registerPiece(S var1) {
            var1.translatedAs("zelesta.hud.layout");
            this.hudElement.addPiece(var1);
            this.pieceLayout.register(var1);
            return var1;
        }

        public PieceLayout.Pieces mergeRow() {
            this.pieceLayout.rowMerged = this.registerPiece(new HudBooleanSetting("row_merged", false));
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

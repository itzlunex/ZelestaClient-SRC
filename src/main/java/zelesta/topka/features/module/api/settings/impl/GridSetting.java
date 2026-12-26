package zelesta.topka.features.module.api.settings.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;

@Environment(EnvType.CLIENT)
public class GridSetting extends Setting<boolean[][]> {
    public final int size;

    public int center() {
        return this.size / 2;
    }

    public GridSetting(Module var1, String var2, int var3) {
        super(var1, var2, new boolean[var3][var3]);
        this.size = var3;
        this.reset();
    }

    public void reset() {
        this.clear();
        int i = this.center();
        int j = Math.max(1, this.size / 7);
        int k = Math.max(2, this.size / 5);

        for (int l = j; l < j + k && i + l < this.size; l++) {
            this.put(i, i - l, true);
            this.put(i, i + l, true);
            this.put(i - l, i, true);
            this.put(i + l, i, true);
        }
    }

    public void put(int var1, int var2, boolean var3) {
        if (this.inBounds(var1, var2)) {
            this.getValue()[var2][var1] = var3;
        }
    }

    public void clear() {
        for (boolean[] aboolean : this.getValue()) {
            Arrays.fill(aboolean, false);
        }
    }

    public boolean isEmpty() {
        for (boolean[] aboolean : this.getValue()) {
            for (boolean flag : aboolean) {
                if (flag) {
                    return false;
                }
            }
        }

        return true;
    }

    public boolean get(int var1, int var2) {
        return this.inBounds(var1, var2) && this.getValue()[var2][var1];
    }

    public GridSetting setVisible(Supplier<Boolean> var1) {
        return (GridSetting)super.setVisible(var1);
    }

    public List<String> toRows() {
        ArrayList arraylist = new ArrayList(this.size);

        for (boolean[] aboolean : this.getValue()) {
            StringBuilder stringbuilder = new StringBuilder(this.size);

            for (boolean flag : aboolean) {
                stringbuilder.append((char)(flag ? '1' : '0'));
            }

            arraylist.add(stringbuilder.toString());
        }

        return arraylist;
    }

    public void fromRows(List<String> var1) {
        this.clear();

        for (int i = 0; i < this.size && i < var1.size(); i++) {
            String s = var1.get(i);

            for (int j = 0; j < this.size && j < s.length(); j++) {
                this.getValue()[i][j] = s.charAt(j) == '1';
            }
        }
    }

    public boolean inBounds(int var1, int var2) {
        return var1 >= 0 && var2 >= 0 && var1 < this.size && var2 < this.size;
    }
}

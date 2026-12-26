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

    public GridSetting(Module parent, String name, int size) {
        super(parent, name, new boolean[size][size]);
        this.size = size;
        this.reset();
    }

    public void reset() {
        this.clear();
        int center = this.center();
        int j = Math.max(1, this.size / 7);
        int k = Math.max(2, this.size / 5);

        for (int l = j; l < j + k && center + l < this.size; l++) {
            this.put(center, center - l, true);
            this.put(center, center + l, true);
            this.put(center - l, center, true);
            this.put(center + l, center, true);
        }
    }

    public void put(int center, int center2, boolean var3) {
        if (this.inBounds(center, center2)) {
            this.getValue()[center2][center] = var3;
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

    public boolean get(int center, int center2) {
        return this.inBounds(center, center2) && this.getValue()[center2][center];
    }

    public GridSetting setVisible(Supplier<Boolean> visible) {
        return (GridSetting)super.setVisible(visible);
    }

    public List<String> toRows() {
        ArrayList list = new ArrayList(this.size);

        for (boolean[] aboolean : this.getValue()) {
            StringBuilder builder = new StringBuilder(this.size);

            for (boolean flag : aboolean) {
                builder.append((char)(flag ? '1' : '0'));
            }

            list.add(builder.toString());
        }

        return list;
    }

    public void fromRows(List<String> list) {
        this.clear();

        for (int i = 0; i < this.size && i < list.size(); i++) {
            String s = list.get(i);

            for (int j = 0; j < this.size && j < s.length(); j++) {
                this.getValue()[i][j] = s.charAt(j) == '1';
            }
        }
    }

    public boolean inBounds(int center, int center2) {
        return center >= 0 && center2 >= 0 && center < this.size && center2 < this.size;
    }
}

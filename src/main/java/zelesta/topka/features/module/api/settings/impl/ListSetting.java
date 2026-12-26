package zelesta.topka.features.module.api.settings.impl;

import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;

@Environment(EnvType.CLIENT)
public class ListSetting extends Setting<String> {
    public List<String> values;
    private String text;
    public Animation animation = new DecelerateAnimation(300, 1.0);
    public boolean opened;

    public ListSetting(Module var1, String var2, String... var3) {
        super(var1, var2, var3[0]);
        this.values = List.of(var3);
        this.set(var3[0]);
        this.text = var3[0];
    }

    public String getValue() {
        if (this.text == null) {
            this.text = (String)super.getValue();
        }

        return this.text;
    }

    public ListSetting set(String var1) {
        ListSetting listsetting = (ListSetting)super.set(var1);
        this.text = (String)super.getValue();
        return listsetting;
    }

    public boolean is(String var1) {
        return this.getValue().equalsIgnoreCase(var1) && this.getVisible().get();
    }

    public int getIndex() {
        int i = 0;

        for (String s : this.values) {
            if (s.equalsIgnoreCase(this.getValue())) {
                return i;
            }

            i++;
        }

        return 0;
    }

    public ListSetting onSetVisible(Runnable var1) {
        return (ListSetting)super.onSetVisible(var1);
    }

    public ListSetting setVisible(Supplier<Boolean> var1) {
        return (ListSetting)super.setVisible(var1);
    }

    public ListSetting onAction(Runnable var1) {
        return (ListSetting)super.onAction(() -> {
            var1.run();
            this.text = (String)super.getValue();
        });
    }
}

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
    public Animation animation6 = new DecelerateAnimation(300, 1.0);
    public boolean opened;

    public ListSetting(Module parent, String name, String... texts) {
        super(parent, name, texts[0]);
        this.values = List.of(texts);
        this.set(texts[0]);
        this.text = texts[0];
    }

    public String getValue() {
        if (this.text == null) {
            this.text = (String)super.getValue();
        }

        return this.text;
    }

    public ListSetting set(String text) {
        ListSetting listSetting = (ListSetting)super.set(text);
        this.text = (String)super.getValue();
        return listSetting;
    }

    public boolean is(String text) {
        return this.getValue().equalsIgnoreCase(text) && this.getVisible().get();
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

    public ListSetting onSetVisible(Runnable onSetVisible) {
        return (ListSetting)super.onSetVisible(onSetVisible);
    }

    public ListSetting setVisible(Supplier<Boolean> visible) {
        return (ListSetting)super.setVisible(visible);
    }

    public ListSetting onAction(Runnable onAction) {
        return (ListSetting)super.onAction(() -> {
            onAction.run();
            this.text = (String)super.getValue();
        });
    }
}

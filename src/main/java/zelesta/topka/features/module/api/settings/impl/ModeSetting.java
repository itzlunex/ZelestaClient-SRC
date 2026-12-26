package zelesta.topka.features.module.api.settings.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;
import zelesta.topka.other.utils.animation.Direction;

@Environment(EnvType.CLIENT)
public class ModeSetting extends Setting<String> {
    public List<String> values;
    private String text;
    public final LinkedHashSet<String> extra = new LinkedHashSet<>();
    public Supplier<Boolean> multiPick;
    private boolean flag;
    private final Map<String, String> map = new HashMap<>();
    public Animation animation7 = new DecelerateAnimation(300, 1.0);
    public Animation animation8 = new DecelerateAnimation(300, 1.0);
    public Animation animation9 = new DecelerateAnimation(300, 1.0);
    public boolean opened = true;

    public ModeSetting(Module module, String name, String... texts) {
        super(module, name, texts[0]);
        this.values = List.of(texts);
        this.set(texts[0]);
        this.text = texts[0];
    }

    public void load(String text) {
        String[] astring = text.split("[|]");
        String s = this.displayNameOf(astring[0]);
        this.values.stream().filter(s::equalsIgnoreCase).findFirst().ifPresent(this::set);
        this.extra.clear();

        for (int i = 1; i < astring.length; i++) {
            String s1 = this.displayNameOf(astring[i]);
            this.values
                .stream()
                .filter(s1::equalsIgnoreCase)
                .filter(text2 -> !text2.equalsIgnoreCase((String)super.getValue()))
                .findFirst()
                .ifPresent(this.extra::add);
        }
    }

    public String getValue() {
        if (this.text == null) {
            this.text = (String)super.getValue();
        }

        return this.text;
    }

    public ModeSetting set(String text) {
        if (this.extra != null) {
            this.extra.remove(text);
        }

        ModeSetting modeSetting = (ModeSetting)super.set(text);
        this.text = (String)super.getValue();
        return modeSetting;
    }

    public boolean is(String name) {
        return this.picked(name) && this.getVisible().get();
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

    public ModeSetting alias(String text, String text2) {
        this.map.put(text.toLowerCase(Locale.ROOT), text2);
        return this;
    }

    public List<String> pickedValues() {
        ArrayList list = new ArrayList();
        list.add((String)super.getValue());
        if (this.multiOn()) {
            list.addAll(this.extra);
        }

        return list;
    }

    public ModeSetting onSetVisible(Runnable onSetVisible) {
        return (ModeSetting)super.onSetVisible(onSetVisible);
    }

    public ModeSetting setVisible(Supplier<Boolean> visible) {
        return (ModeSetting)super.setVisible(visible);
    }

    public float expandAnim() {
        this.animation9.setDirection(this.opened ? Direction.FORWARDS : Direction.BACKWARDS);
        return this.animation9.getOutput();
    }

    public boolean multiOn() {
        return this.multiPick != null && this.multiPick.get();
    }

    public void togglePick(String text) {
        if (text.equalsIgnoreCase((String)super.getValue())) {
            if (!this.extra.isEmpty()) {
                this.set(this.extra.iterator().next());
            }
        } else if (!this.extra.remove(text)) {
            this.extra.add(text);
        }
    }

    private String displayNameOf(String text) {
        return this.map.getOrDefault(text.toLowerCase(Locale.ROOT), text);
    }

    public void pretend(String pickedValue) {
        this.flag = pickedValue != null;
        this.text = this.flag ? pickedValue : (String)super.getValue();
    }

    public ModeSetting multiPick(Supplier<Boolean> multiPick) {
        this.multiPick = multiPick;
        return this;
    }

    public boolean picked(String text) {
        if (this.getValue().equalsIgnoreCase(text)) {
            return true;
        } else if (!this.flag && this.multiOn()) {
            for (String s : this.extra) {
                if (s.equalsIgnoreCase(text)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public List<String> pickedValuesAll() {
        ArrayList list = new ArrayList();
        list.add((String)super.getValue());
        list.addAll(this.extra);
        return list;
    }

    public ModeSetting onAction(Runnable onAction) {
        return (ModeSetting)super.onAction(() -> {
            onAction.run();
            this.text = (String)super.getValue();
        });
    }
}

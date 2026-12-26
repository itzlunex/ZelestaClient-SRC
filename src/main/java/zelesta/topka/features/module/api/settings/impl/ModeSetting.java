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
    public Animation animation = new DecelerateAnimation(300, 1.0);
    public Animation animation2 = new DecelerateAnimation(300, 1.0);
    public Animation animation3 = new DecelerateAnimation(300, 1.0);
    public boolean opened = true;

    public ModeSetting(Module var1, String var2, String... var3) {
        super(var1, var2, var3[0]);
        this.values = List.of(var3);
        this.set(var3[0]);
        this.text = var3[0];
    }

    public void load(String var1) {
        String[] astring = var1.split("[|]");
        String s = this.priv_zch(astring[0]);
        this.values.stream().filter(s::equalsIgnoreCase).findFirst().ifPresent(this::set);
        this.extra.clear();

        for (int i = 1; i < astring.length; i++) {
            String s1 = this.priv_zch(astring[i]);
            this.values
                .stream()
                .filter(s1::equalsIgnoreCase)
                .filter(var1x -> !var1x.equalsIgnoreCase((String)super.getValue()))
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

    public ModeSetting set(String var1) {
        if (this.extra != null) {
            this.extra.remove(var1);
        }

        ModeSetting modesetting = (ModeSetting)super.set(var1);
        this.text = (String)super.getValue();
        return modesetting;
    }

    public boolean is(String var1) {
        return this.picked(var1) && this.getVisible().get();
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

    public ModeSetting alias(String var1, String var2) {
        this.map.put(var1.toLowerCase(Locale.ROOT), var2);
        return this;
    }

    public List<String> pickedValues() {
        ArrayList arraylist = new ArrayList();
        arraylist.add((String)super.getValue());
        if (this.multiOn()) {
            arraylist.addAll(this.extra);
        }

        return arraylist;
    }

    public ModeSetting onSetVisible(Runnable var1) {
        return (ModeSetting)super.onSetVisible(var1);
    }

    public ModeSetting setVisible(Supplier<Boolean> var1) {
        return (ModeSetting)super.setVisible(var1);
    }

    public float expandAnim() {
        this.animation3.setDirection(this.opened ? Direction.FORWARDS : Direction.BACKWARDS);
        return this.animation3.getOutput();
    }

    public boolean multiOn() {
        return this.multiPick != null && this.multiPick.get();
    }

    public void togglePick(String var1) {
        if (var1.equalsIgnoreCase((String)super.getValue())) {
            if (!this.extra.isEmpty()) {
                this.set(this.extra.iterator().next());
            }
        } else if (!this.extra.remove(var1)) {
            this.extra.add(var1);
        }
    }

    private String priv_zch(String var1) {
        return this.map.getOrDefault(var1.toLowerCase(Locale.ROOT), var1);
    }

    public void pretend(String var1) {
        this.flag = var1 != null;
        this.text = this.flag ? var1 : (String)super.getValue();
    }

    public ModeSetting multiPick(Supplier<Boolean> var1) {
        this.multiPick = var1;
        return this;
    }

    public boolean picked(String var1) {
        if (this.getValue().equalsIgnoreCase(var1)) {
            return true;
        } else if (!this.flag && this.multiOn()) {
            for (String s : this.extra) {
                if (s.equalsIgnoreCase(var1)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public List<String> pickedValuesAll() {
        ArrayList arraylist = new ArrayList();
        arraylist.add((String)super.getValue());
        arraylist.addAll(this.extra);
        return arraylist;
    }

    public ModeSetting onAction(Runnable var1) {
        return (ModeSetting)super.onAction(() -> {
            var1.run();
            this.text = (String)super.getValue();
        });
    }
}

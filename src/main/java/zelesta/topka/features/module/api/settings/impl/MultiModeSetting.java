package zelesta.topka.features.module.api.settings.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;
import zelesta.topka.other.utils.animation.Direction;
import zelesta.topka.other.utils.animation.EasedAnimation;

@Environment(EnvType.CLIENT)
public class MultiModeSetting extends Setting<Map<String, BooleanSetting>> {
    private final Map<String, BooleanSetting> map = new LinkedHashMap<>();
    public EasedAnimation animation = new EasedAnimation();
    public Animation expandAnimation = new DecelerateAnimation(300, 1.0);
    public boolean opened = true;

    public String getNames() {
        ArrayList arraylist = new ArrayList();

        for (BooleanSetting booleansetting : this.getValues()) {
            if (booleansetting.getValue()) {
                arraylist.add(booleansetting.getName());
            }
        }

        return String.join(", ", arraylist);
    }

    public MultiModeSetting(Module var1, String var2, BooleanSetting... var3) {
        super(var1, var2, new LinkedHashMap<>());

        for (BooleanSetting booleansetting : var3) {
            this.getValue().put(booleansetting.getName().toLowerCase(), booleansetting);
            this.map.put(booleansetting.getName().toLowerCase(), booleansetting);
        }
    }

    public boolean getValue(String var1) {
        BooleanSetting booleansetting = this.get(var1);
        return booleansetting != null && booleansetting.getValue() && this.getVisible().get();
    }

    public BooleanSetting get(String var1) {
        return this.map.get(var1.toLowerCase());
    }

    public Animation getExpandAnimation() {
        return this.expandAnimation;
    }

    public MultiModeSetting onSetVisible(Runnable var1) {
        return (MultiModeSetting)super.onSetVisible(var1);
    }

    public MultiModeSetting setVisible(Supplier<Boolean> var1) {
        return (MultiModeSetting)super.setVisible(var1);
    }

    @Override
    public EasedAnimation getAnimation() {
        return this.animation;
    }

    public float expandAnim() {
        this.expandAnimation.setDirection(this.opened ? Direction.FORWARDS : Direction.BACKWARDS);
        return this.expandAnimation.getOutput();
    }

    public boolean isAnyTrue() {
        for (BooleanSetting booleansetting : this.map.values()) {
            if (booleansetting.getValue()) {
                return true;
            }
        }

        return false;
    }

    public MultiModeSetting onAction(Runnable var1) {
        return (MultiModeSetting)super.onAction(var1);
    }

    public Collection<BooleanSetting> getValues() {
        return this.getValue().values();
    }
}

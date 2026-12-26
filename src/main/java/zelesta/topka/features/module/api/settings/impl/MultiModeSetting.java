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
    private final Map<String, BooleanSetting> map2 = new LinkedHashMap<>();
    public EasedAnimation animation = new EasedAnimation();
    public Animation expandAnimation = new DecelerateAnimation(300, 1.0);
    public boolean opened = true;

    public String getNames() {
        ArrayList list = new ArrayList();

        for (BooleanSetting booleanSetting : this.getValues()) {
            if (booleanSetting.getValue()) {
                list.add(booleanSetting.getName());
            }
        }

        return String.join(", ", list);
    }

    public MultiModeSetting(Module parent, String name, BooleanSetting... booleanSettings) {
        super(parent, name, new LinkedHashMap<>());

        for (BooleanSetting booleanSetting : booleanSettings) {
            this.getValue().put(booleanSetting.getName().toLowerCase(), booleanSetting);
            this.map2.put(booleanSetting.getName().toLowerCase(), booleanSetting);
        }
    }

    public boolean getValue(String label) {
        BooleanSetting booleanSetting = this.get(label);
        return booleanSetting != null && booleanSetting.getValue() && this.getVisible().get();
    }

    public BooleanSetting get(String label) {
        return this.map2.get(label.toLowerCase());
    }

    public Animation getExpandAnimation() {
        return this.expandAnimation;
    }

    public MultiModeSetting onSetVisible(Runnable onSetVisible) {
        return (MultiModeSetting)super.onSetVisible(onSetVisible);
    }

    public MultiModeSetting setVisible(Supplier<Boolean> visible) {
        return (MultiModeSetting)super.setVisible(visible);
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
        for (BooleanSetting booleanSetting : this.map2.values()) {
            if (booleanSetting.getValue()) {
                return true;
            }
        }

        return false;
    }

    public MultiModeSetting onAction(Runnable onAction) {
        return (MultiModeSetting)super.onAction(onAction);
    }

    public Collection<BooleanSetting> getValues() {
        return this.getValue().values();
    }
}

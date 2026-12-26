package zelesta.topka.features.module.api.settings.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;
import zelesta.topka.other.utils.animation.Direction;

@Environment(EnvType.CLIENT)
public class GroupSetting extends Setting<String> {
    private final List<Setting<?>> children = new ArrayList<>();
    public Animation expandAnimation = new DecelerateAnimation(300, 1.0);
    public boolean opened = true;

    public GroupSetting(Module parent, String name, Setting<?>... settings) {
        super(parent, name, "");

        for (Setting setting : settings) {
            setting.setGroupParent(this);
            this.children.add(setting);
            parent.getSettings().remove(setting);
        }

        parent.getSettings().addAll(this.children);
    }

    public List<Setting<?>> getChildren() {
        return this.children;
    }

    public Animation getExpandAnimation() {
        return this.expandAnimation;
    }

    public GroupSetting onSetVisible(Runnable onSetVisible) {
        return (GroupSetting)super.onSetVisible(onSetVisible);
    }

    public GroupSetting setVisible(Supplier<Boolean> visible) {
        return (GroupSetting)super.setVisible(visible);
    }

    public float expandAnim() {
        this.expandAnimation.setDirection(this.opened ? Direction.FORWARDS : Direction.BACKWARDS);
        return this.expandAnimation.getOutput();
    }

    public GroupSetting onAction(Runnable onAction) {
        return (GroupSetting)super.onAction(onAction);
    }
}

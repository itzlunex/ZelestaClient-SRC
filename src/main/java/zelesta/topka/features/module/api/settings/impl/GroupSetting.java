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

    public GroupSetting(Module var1, String var2, Setting<?>... var3) {
        super(var1, var2, "");

        for (Setting setting : var3) {
            setting.setGroupParent(this);
            this.children.add(setting);
            var1.getSettings().remove(setting);
        }

        var1.getSettings().addAll(this.children);
    }

    public List<Setting<?>> getChildren() {
        return this.children;
    }

    public Animation getExpandAnimation() {
        return this.expandAnimation;
    }

    public GroupSetting onSetVisible(Runnable var1) {
        return (GroupSetting)super.onSetVisible(var1);
    }

    public GroupSetting setVisible(Supplier<Boolean> var1) {
        return (GroupSetting)super.setVisible(var1);
    }

    public float expandAnim() {
        this.expandAnimation.setDirection(this.opened ? Direction.FORWARDS : Direction.BACKWARDS);
        return this.expandAnimation.getOutput();
    }

    public GroupSetting onAction(Runnable var1) {
        return (GroupSetting)super.onAction(var1);
    }
}

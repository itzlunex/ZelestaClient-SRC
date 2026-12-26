package zelesta.topka.features.module.api.settings;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.impl.GroupSetting;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;
import zelesta.topka.other.utils.animation.EasedAnimation;

@Environment(EnvType.CLIENT)
public class Setting<Value> implements Hideable, IMinecraft {
    private Runnable onAction;
    private Runnable onSetVisible;
    private Value cachedValue2;
    public final String name;
    private Supplier<Boolean> visible = () -> true;
    private Module parent;
    private GroupSetting groupParent;
    private final EasedAnimation animation = new EasedAnimation();
    private final Animation animation1 = new DecelerateAnimation(300, 1.0);

    public String getName() {
        return this.name;
    }

    public Setting(String name, Value red) {
        this.name = name;
        this.cachedValue2 = red;
    }

    public Setting(Module parent, String name, Value red) {
        this.parent = parent;
        this.name = name;
        this.cachedValue2 = red;
        parent.getSettings().add(this);
    }

    public Value getValue() {
        return this.cachedValue2;
    }

    public Module getParent() {
        return this.parent;
    }

    public Setting<?> set(Value red) {
        this.cachedValue2 = red;
        if (this.onAction != null) {
            this.onAction.run();
        }

        return this;
    }

    public Runnable getOnSetVisible() {
        return this.onSetVisible;
    }

    public void setGroupParent(GroupSetting groupParent) {
        this.groupParent = groupParent;
    }

    public Animation getAnimation1() {
        return this.animation1;
    }

    public Setting<?> onSetVisible(Runnable onSetVisible) {
        this.onSetVisible = onSetVisible;
        return this;
    }

    public GroupSetting getGroupParent() {
        return this.groupParent;
    }

    public Runnable getOnAction() {
        return this.onAction;
    }

    public Supplier<Boolean> getVisible() {
        return this.visible;
    }

    @Override
    public Setting<?> setVisible(Supplier<Boolean> visible) {
        this.visible = visible;
        if (this.onSetVisible != null) {
            this.onSetVisible.run();
        }

        return this;
    }

    public EasedAnimation getAnimation() {
        return this.animation;
    }

    public Setting<?> onAction(Runnable onAction) {
        this.onAction = onAction;
        return this;
    }
}

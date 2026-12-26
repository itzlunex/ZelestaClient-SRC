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
    private Value value;
    public final String name;
    private Supplier<Boolean> visible = () -> true;
    private Module parent;
    private GroupSetting groupParent;
    private final EasedAnimation animation = new EasedAnimation();
    private final Animation animation1 = new DecelerateAnimation(300, 1.0);

    public String getName() {
        return this.name;
    }

    public Setting(String var1, Value var2) {
        this.name = var1;
        this.value = var2;
    }

    public Setting(Module var1, String var2, Value var3) {
        this.parent = var1;
        this.name = var2;
        this.value = var3;
        var1.getSettings().add(this);
    }

    public Value getValue() {
        return this.value;
    }

    public Module getParent() {
        return this.parent;
    }

    public Setting<?> set(Value var1) {
        this.value = var1;
        if (this.onAction != null) {
            this.onAction.run();
        }

        return this;
    }

    public Runnable getOnSetVisible() {
        return this.onSetVisible;
    }

    public void setGroupParent(GroupSetting var1) {
        this.groupParent = var1;
    }

    public Animation getAnimation1() {
        return this.animation1;
    }

    public Setting<?> onSetVisible(Runnable var1) {
        this.onSetVisible = var1;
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
    public Setting<?> setVisible(Supplier<Boolean> var1) {
        this.visible = var1;
        if (this.onSetVisible != null) {
            this.onSetVisible.run();
        }

        return this;
    }

    public EasedAnimation getAnimation() {
        return this.animation;
    }

    public Setting<?> onAction(Runnable var1) {
        this.onAction = var1;
        return this;
    }
}

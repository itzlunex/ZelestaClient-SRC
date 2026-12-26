package zelesta.topka.features.module.api.settings.impl;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector2f;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.other.utils.animation.EasedAnimation;

@Environment(EnvType.CLIENT)
public class PositionSetting extends Setting<Vector2f> {
    public final Vector2f targetPosition = new Vector2f();
    public final Vector2f position = new Vector2f();
    public final Vector2f size = new Vector2f();
    public boolean active = true;
    public boolean structure = false;
    public boolean lockX = false;
    public EasedAnimation animationX = new EasedAnimation();
    public EasedAnimation animationY = new EasedAnimation();

    public PositionSetting(Module parent, String name, Vector2f cachedValue, boolean var4, boolean structure) {
        super(parent, name, cachedValue);
        this.position.set(cachedValue);
        this.targetPosition.set(cachedValue);
        this.active = var4 && !structure;
        this.structure = structure;
    }

    public PositionSetting(Module parent, String name, Vector2f cachedValue, boolean active) {
        super(parent, name, cachedValue);
        this.position.set(cachedValue);
        this.targetPosition.set(cachedValue);
        this.active = active;
    }

    public PositionSetting(Module parent, String name, Vector2f cachedValue) {
        super(parent, name, cachedValue);
        this.position.set(cachedValue);
        this.targetPosition.set(cachedValue);
    }

    public PositionSetting(Module parent, String name) {
        super(parent, name, new Vector2f());
    }

    public Vector2f getValue() {
        return this.position;
    }

    public Setting<?> set(Vector2f vector2f) {
        this.position.set(vector2f);
        this.targetPosition.set(vector2f);
        return super.set(vector2f);
    }

    public PositionSetting onSetVisible(Runnable onSetVisible) {
        return (PositionSetting)super.onSetVisible(onSetVisible);
    }

    public PositionSetting setVisible(Supplier<Boolean> visible) {
        return (PositionSetting)super.setVisible(visible);
    }

    public PositionSetting onAction(Runnable onAction) {
        return (PositionSetting)super.onAction(onAction);
    }
}

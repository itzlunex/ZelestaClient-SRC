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

    public PositionSetting(Module var1, String var2, Vector2f var3, boolean var4, boolean var5) {
        super(var1, var2, var3);
        this.position.set(var3);
        this.targetPosition.set(var3);
        this.active = var4 && !var5;
        this.structure = var5;
    }

    public PositionSetting(Module var1, String var2, Vector2f var3, boolean var4) {
        super(var1, var2, var3);
        this.position.set(var3);
        this.targetPosition.set(var3);
        this.active = var4;
    }

    public PositionSetting(Module var1, String var2, Vector2f var3) {
        super(var1, var2, var3);
        this.position.set(var3);
        this.targetPosition.set(var3);
    }

    public PositionSetting(Module var1, String var2) {
        super(var1, var2, new Vector2f());
    }

    public Vector2f getValue() {
        return this.position;
    }

    public Setting<?> set(Vector2f var1) {
        this.position.set(var1);
        this.targetPosition.set(var1);
        return super.set(var1);
    }

    public PositionSetting onSetVisible(Runnable var1) {
        return (PositionSetting)super.onSetVisible(var1);
    }

    public PositionSetting setVisible(Supplier<Boolean> var1) {
        return (PositionSetting)super.setVisible(var1);
    }

    public PositionSetting onAction(Runnable var1) {
        return (PositionSetting)super.onAction(var1);
    }
}

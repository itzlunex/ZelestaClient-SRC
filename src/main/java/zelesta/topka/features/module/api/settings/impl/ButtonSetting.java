package zelesta.topka.features.module.api.settings.impl;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.other.utils.animation.EasedAnimation;
import zelesta.topka.other.utils.render.Easings;

@Environment(EnvType.CLIENT)
public class ButtonSetting extends Setting<Boolean> {
    private final Runnable runnable;
    public final EasedAnimation pressAnim = new EasedAnimation();

    public ButtonSetting(Module parent, String name, Runnable action) {
        super(parent, name, false);
        this.runnable = action;
    }

    public ButtonSetting setVisible(Supplier<Boolean> visible) {
        return (ButtonSetting)super.setVisible(visible);
    }

    public void press() {
        if (this.runnable != null) {
            this.runnable.run();
        }

        this.pressAnim.set(1.0);
        this.pressAnim.run(0.0, 0.45F, Easings.QUAD_OUT);
    }
}

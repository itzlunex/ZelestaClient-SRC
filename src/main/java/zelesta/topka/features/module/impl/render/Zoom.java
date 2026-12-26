package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.InputUtil;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;

@ModuleInfo(
    name = "Zoom",
    desc = "Smooth camera zoom",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Zoom extends Module {
    public final BindSetting key = new BindSetting(this, "Zoom key", 67);
    public final NumberSetting level = new NumberSetting(this, "Level", 4.0F, 1.0F, 10.0F, 0.1F);
    public final BooleanSetting smooth = new BooleanSetting(this, "Smooth", true);
    public final NumberSetting speed = new NumberSetting(this, "Speed", 12.0F, 2.0F, 30.0F, 0.5F).setVisible(() -> this.smooth.getValue());
    public final BooleanSetting cinematic = new BooleanSetting(this, "Cinematic camera", true);
    private float floatValue54;
    private long lastTime63 = System.nanoTime();
    private boolean flag145;
    private boolean smoothCameraEnabled;

    public static Zoom get() {
        return Modules.get(Zoom.class);
    }

    public float apply(float returnValueF) {
        long now = System.nanoTime();
        float f = this.lastTime63 == 0L ? 0.016666668F : Math.min((float)(now - this.lastTime63) / 1.0E9F, 0.1F);
        this.lastTime63 = now;
        boolean flagx = this.isEnabled() && mc.currentScreen == null && this.isKeyPressed();
        if (this.cinematic.getValue()) {
            if (flagx && !this.flag145) {
                this.flag145 = true;
                this.smoothCameraEnabled = mc.options.smoothCameraEnabled;
                mc.options.smoothCameraEnabled = true;
            } else if (!flagx && this.flag145) {
                this.restoreSmoothCamera();
            }
        } else if (this.flag145) {
            this.restoreSmoothCamera();
        }

        if (this.smooth.getValue()) {
            float f1 = 1.0F - (float)Math.exp((double)(-this.speed.getValue() * f));
            this.floatValue54 = this.floatValue54 + ((flagx ? 1.0F : 0.0F) - this.floatValue54) * f1;
        } else {
            this.floatValue54 = flagx ? 1.0F : 0.0F;
        }

        return this.floatValue54 < 1.0E-4F ? returnValueF : returnValueF / (1.0F + (this.level.getValue() - 1.0F) * this.floatValue54);
    }

    private boolean isKeyPressed() {
        int i = this.key.getValue();
        return i <= 0 ? false : InputUtil.isKeyPressed(mc.getWindow(), i);
    }

    private void restoreSmoothCamera() {
        if (this.flag145) {
            this.flag145 = false;
            mc.options.smoothCameraEnabled = this.smoothCameraEnabled;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.floatValue54 = 0.0F;
        this.restoreSmoothCamera();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.floatValue54 = 0.0F;
        this.lastTime63 = System.nanoTime();
    }
}

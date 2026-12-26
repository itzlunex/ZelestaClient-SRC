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
    private float floatValue;
    private long longValue = System.nanoTime();
    private boolean flag;
    private boolean flag2;

    public static Zoom get() {
        return Modules.get(Zoom.class);
    }

    public float apply(float var1) {
        long i = System.nanoTime();
        float f = this.longValue == 0L ? 0.016666668F : Math.min((float)(i - this.longValue) / 1.0E9F, 0.1F);
        this.longValue = i;
        boolean flagx = this.isEnabled() && mc.currentScreen == null && this.priv_fkr();
        if (this.cinematic.getValue()) {
            if (flagx && !this.flag) {
                this.flag = true;
                this.flag2 = mc.options.smoothCameraEnabled;
                mc.options.smoothCameraEnabled = true;
            } else if (!flagx && this.flag) {
                this.priv_gkr();
            }
        } else if (this.flag) {
            this.priv_gkr();
        }

        if (this.smooth.getValue()) {
            float f1 = 1.0F - (float)Math.exp((double)(-this.speed.getValue() * f));
            this.floatValue = this.floatValue + ((flagx ? 1.0F : 0.0F) - this.floatValue) * f1;
        } else {
            this.floatValue = flagx ? 1.0F : 0.0F;
        }

        return this.floatValue < 1.0E-4F ? var1 : var1 / (1.0F + (this.level.getValue() - 1.0F) * this.floatValue);
    }

    private boolean priv_fkr() {
        int i = this.key.getValue();
        return i <= 0 ? false : InputUtil.isKeyPressed(mc.getWindow(), i);
    }

    private void priv_gkr() {
        if (this.flag) {
            this.flag = false;
            mc.options.smoothCameraEnabled = this.flag2;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.floatValue = 0.0F;
        this.priv_gkr();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.floatValue = 0.0F;
        this.longValue = System.nanoTime();
    }
}

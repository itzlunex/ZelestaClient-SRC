package zelesta.topka.features.module.impl.utils;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.hit.HitResult.Type;
import org.lwjgl.glfw.GLFW;
import zelesta.mixins.MinecraftClientAccessor;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "AutoClicker",
    desc = "Auto LMB/RMB clicker",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class AutoClicker extends Module {
    private static final int INT_VALUE = 3;
    private static final long LONG_VALUE = 250000000L;
    private final ModeSetting button = new ModeSetting(this, "Button", "Left", "Right", "Both");
    private final ModeSetting activation = new ModeSetting(this, "Activation", "Hold mouse", "Always", "Hold bind");
    private final BindSetting leftClickBind = new BindSetting(this, "Left click bind", -1, true)
        .setVisible(() -> this.activation.is("Hold bind") && !this.button.is("Right"));
    private final BindSetting rightClickBind = new BindSetting(this, "Right click bind", -1, true)
        .setVisible(() -> this.activation.is("Hold bind") && !this.button.is("Left"));
    private final NumberSetting leftCPS = new NumberSetting(this, "Left CPS", 10.0F, 1.0F, 25.0F, 0.5F).setVisible(() -> !this.button.is("Right"));
    private final NumberSetting rightCPS = new NumberSetting(this, "Right CPS", 10.0F, 1.0F, 25.0F, 0.5F).setVisible(() -> !this.button.is("Left"));
    private final NumberSetting randomize = new NumberSetting(this, "Randomize %", 15.0F, 0.0F, 50.0F, 1.0F);
    private final BooleanSetting onlyCharged = new BooleanSetting(this, "Only charged", false).setVisible(() -> !this.button.is("Right"));
    private final BooleanSetting breakBlocks = new BooleanSetting(this, "Break blocks", true).setVisible(() -> !this.button.is("Right"));
    private long longValue;
    private long longValue2;

    public static AutoClicker get() {
        return Modules.get(AutoClicker.class);
    }

    private boolean priv_xml() {
        String s = this.activation.getValue();

        boolean flag = switch (s) {
            case "Always" -> true;
            case "Hold bind" -> this.priv_iml(this.leftClickBind.get());
            default -> mc.options.attackKey.isPressed();
        };
        return !flag ? false : !this.breakBlocks.getValue() || mc.crosshairTarget == null || mc.crosshairTarget.getType() != Type.BLOCK;
    }

    private long priv_vml(float var1) {
        double d0 = 1.0E9 / (double)Math.max(1.0F, var1);
        double d1 = (double)this.randomize.getValue().floatValue() / 100.0;
        double d2 = d1 <= 0.0 ? 1.0 : 1.0 + ThreadLocalRandom.current().nextDouble(-d1, d1);
        return (long)(d0 * d2);
    }

    private boolean priv_iml(int var1) {
        if (var1 == -1) {
            return false;
        } else {
            return var1 >= 0 && var1 <= 7
                ? GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), var1) == 1
                : InputUtil.isKeyPressed(mc.getWindow(), var1);
        }
    }

    private static long priv_uml(long var0, long var2) {
        return var0 != 0L && var2 - var0 <= 250000000L ? var0 : var2;
    }

    private boolean priv_eml() {
        String s = this.activation.getValue();

        return switch (s) {
            case "Always" -> true;
            case "Hold bind" -> this.priv_iml(this.rightClickBind.get());
            default -> mc.options.useKey.isPressed();
        };
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.currentScreen == null) {
            long i = System.nanoTime();
            MinecraftClientAccessor mdd = (MinecraftClientAccessor)mc;
            if (!this.button.is("Right") && this.priv_xml()) {
                this.longValue = priv_uml(this.longValue, i);

                for (int j = 0; i >= this.longValue && j < 3 && (!this.onlyCharged.getValue() || !(mc.player.getAttackCooldownProgress(0.0F) < 0.9F)); j++) {
                    mdd.zelesta$doAttack();
                    this.longValue = this.longValue + this.priv_vml(this.leftCPS.getValue());
                }
            } else {
                this.longValue = 0L;
            }

            if (!this.button.is("Left") && this.priv_eml()) {
                this.longValue2 = priv_uml(this.longValue2, i);

                for (int k = 0; i >= this.longValue2 && k < 3; k++) {
                    mdd.zelesta$doItemUse();
                    this.longValue2 = this.longValue2 + this.priv_vml(this.rightCPS.getValue());
                }
            } else {
                this.longValue2 = 0L;
            }
        } else {
            this.longValue = 0L;
            this.longValue2 = 0L;
        }
    }

    @Override
    public void onDisable() {
        this.longValue = 0L;
        this.longValue2 = 0L;
        super.onDisable();
    }
}

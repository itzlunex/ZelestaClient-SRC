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
    private static final int INT_VALUE_206 = 3;
    private static final long LONG_VALUE_65 = 250000000L;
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
    private long longValue35;
    private long longValue36;

    public static AutoClicker get() {
        return Modules.get(AutoClicker.class);
    }

    private boolean shouldRightClick() {
        String activation = this.activation.getValue();

        boolean flag = switch (activation) {
            case "Always" -> true;
            case "Hold bind" -> this.isBindPressed(this.leftClickBind.get());
            default -> mc.options.attackKey.isPressed();
        };
        return !flag ? false : !this.breakBlocks.getValue() || mc.crosshairTarget == null || mc.crosshairTarget.getType() != Type.BLOCK;
    }

    private long nextInterval(float rightCPS) {
        double d0 = 1.0E9 / (double)Math.max(1.0F, rightCPS);
        double d1 = (double)this.randomize.getValue().floatValue() / 100.0;
        double d2 = d1 <= 0.0 ? 1.0 : 1.0 + ThreadLocalRandom.current().nextDouble(-d1, d1);
        return (long)(d0 * d2);
    }

    private boolean isBindPressed(int rightClickBind) {
        if (rightClickBind == -1) {
            return false;
        } else {
            return rightClickBind >= 0 && rightClickBind <= 7
                ? GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), rightClickBind) == 1
                : InputUtil.isKeyPressed(mc.getWindow(), rightClickBind);
        }
    }

    private static long clampSchedule(long var0, long now) {
        return var0 != 0L && now - var0 <= 250000000L ? var0 : now;
    }

    private boolean shouldLeftClick() {
        String activation = this.activation.getValue();

        return switch (activation) {
            case "Always" -> true;
            case "Hold bind" -> this.isBindPressed(this.rightClickBind.get());
            default -> mc.options.useKey.isPressed();
        };
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.currentScreen == null) {
            long now = System.nanoTime();
            MinecraftClientAccessor mdd = (MinecraftClientAccessor)mc;
            if (!this.button.is("Right") && this.shouldRightClick()) {
                this.longValue35 = clampSchedule(this.longValue35, now);

                for (int j = 0; now >= this.longValue35 && j < 3 && (!this.onlyCharged.getValue() || !(mc.player.getAttackCooldownProgress(0.0F) < 0.9F)); j++) {
                    mdd.zelesta$doAttack();
                    this.longValue35 = this.longValue35 + this.nextInterval(this.leftCPS.getValue());
                }
            } else {
                this.longValue35 = 0L;
            }

            if (!this.button.is("Left") && this.shouldLeftClick()) {
                this.longValue36 = clampSchedule(this.longValue36, now);

                for (int k = 0; now >= this.longValue36 && k < 3; k++) {
                    mdd.zelesta$doItemUse();
                    this.longValue36 = this.longValue36 + this.nextInterval(this.rightCPS.getValue());
                }
            } else {
                this.longValue36 = 0L;
            }
        } else {
            this.longValue35 = 0L;
            this.longValue36 = 0L;
        }
    }

    @Override
    public void onDisable() {
        this.longValue35 = 0L;
        this.longValue36 = 0L;
        super.onDisable();
    }
}

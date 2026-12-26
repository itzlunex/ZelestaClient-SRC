package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;

@ModuleInfo(
    name = "Animations",
    desc = "UI transition animations",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Animations extends Module {
    public BooleanSetting tab = new BooleanSetting(this, "TAB", true);
    public BooleanSetting inventory = new BooleanSetting(this, "Inventory opening", true);
    public BooleanSetting perspective = new BooleanSetting(this, "Perspective change", true);
    public BooleanSetting hotbar = new BooleanSetting(this, "Hotbar raise", true);
    public BooleanSetting slot = new BooleanSetting(this, "Hotbar slot", true);
    public BooleanSetting messages = new BooleanSetting(this, "Chat messages", true);
    public BooleanSetting items = new BooleanSetting(this, "Items", true);
    public BooleanSetting smoothEase = new BooleanSetting(this, "Smooth easing", true);
    public NumberSetting tabSpeed = new NumberSetting(this, "TAB speed", 0.15F, 0.05F, 15.0F, 0.05F).setVisible(() -> this.tab.getValue());
    public NumberSetting inventorySpeed = new NumberSetting(this, "Inventory speed", 0.15F, 0.05F, 15.0F, 0.05F).setVisible(() -> this.inventory.getValue());
    public NumberSetting perspectiveSpeed = new NumberSetting(this, "Perspective speed", 0.12F, 0.05F, 15.0F, 0.05F)
        .setVisible(() -> this.perspective.getValue());
    public NumberSetting hotbarSpeed = new NumberSetting(this, "Hotbar speed", 0.18F, 0.05F, 15.0F, 0.05F).setVisible(() -> this.hotbar.getValue());
    public NumberSetting slotSpeed = new NumberSetting(this, "Slot speed", 0.08F, 0.02F, 15.0F, 0.01F).setVisible(() -> this.slot.getValue());
    public NumberSetting messagesSpeed = new NumberSetting(this, "Messages speed", 1.0F, 0.1F, 15.0F, 0.05F).setVisible(() -> this.messages.getValue());
    public NumberSetting itemSpeed = new NumberSetting(this, "Item speed", 0.2F, 0.02F, 15.0F, 0.01F).setVisible(() -> this.items.getValue());
    private final Animations.Inner_nx innerNx = new Animations.Inner_nx();
    private final Animations.Inner_nx innerNx2 = new Animations.Inner_nx();
    private final Animations.Inner_nx innerNx3 = new Animations.Inner_nx();
    private final Animations.Inner_nx innerNx4 = new Animations.Inner_nx();
    private float slot2 = -1.0F;
    private long lastTime24 = -1L;

    private float easeProgress(float var1) {
        if (!this.smoothEase.getValue()) {
            return var1;
        } else if (var1 <= 0.0F) {
            return 0.0F;
        } else {
            return var1 >= 1.0F ? 1.0F : var1 * var1 * (3.0F - 2.0F * var1);
        }
    }

    public float slot() {
        return this.slot2;
    }

    public static Animations get() {
        return Modules.get(Animations.class);
    }

    public float tab() {
        return this.easeProgress(this.innerNx.get());
    }

    private void updateAnimations(float var1) {
        this.innerNx.smoothValue(mc.options.playerListKey.isPressed(), this.tabSpeed.getValue(), var1);
        this.innerNx3.smoothValue(mc.currentScreen instanceof HandledScreen, this.inventorySpeed.getValue(), var1);
        this.innerNx2.smoothValue(mc.currentScreen instanceof ChatScreen, this.hotbarSpeed.getValue(), var1);
        this.innerNx4.smoothValue(!mc.options.getPerspective().isFirstPerson(), this.perspectiveSpeed.getValue(), var1);
    }

    public float itemSpeed() {
        return this.itemSpeed.getValue();
    }

    public float messagesDuration() {
        return 9.0F / this.messagesSpeed.getValue();
    }

    public float perspective() {
        return this.easeProgress(this.innerNx4.get());
    }

    public float inventory() {
        return this.easeProgress(this.innerNx3.get());
    }

    public float chat() {
        return this.easeProgress(this.innerNx2.get());
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        long lastTime = System.nanoTime();
        if (this.lastTime24 == -1L) {
            this.lastTime24 = lastTime;
        }

        float f = (float)(lastTime - this.lastTime24) / 1.0E9F;
        if (f > 0.2F) {
            f = 0.2F;
        }

        this.lastTime24 = lastTime;
        this.updateAnimations(Math.max(0.0F, f));
        if (mc.player != null) {
            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            if (this.slot2 < 0.0F) {
                this.slot2 = (float)selectedSlot;
            }

            this.slot2 = MathHelper.lerp(MathHelper.clamp(this.slotSpeed.getValue(), 0.0F, 1.0F), this.slot2, (float)selectedSlot);
        }
    }

    @Override
    public void onDisable() {
        this.slot2 = -1.0F;
        this.innerNx.reset();
        this.innerNx2.reset();
        this.innerNx3.reset();
        this.innerNx4.reset();
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.lastTime24 = -1L;
        if (mc.options != null && !mc.options.getPerspective().isFirstPerson()) {
            this.innerNx4.set(1.0F, true);
        }
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_nx {
        private boolean flag;
        private float get;

        public void reset() {
            this.get = 0.0F;
            this.flag = false;
        }

        public float get() {
            return this.get;
        }

        public void set(float var1, boolean var2) {
            this.get = var1;
            this.flag = var2;
        }

        public void smoothValue(boolean isPressed, float var2, float var3) {
            if (isPressed && !this.flag) {
                this.flag = true;
            }

            float f = 1.0F - (float)Math.exp((double)(-var2 * var3 * 60.0F));
            float f1 = isPressed ? 1.0F : 0.0F;
            this.get = this.get + (f1 - this.get) * MathHelper.clamp(f, 0.0F, 1.0F);
        }
    }
}

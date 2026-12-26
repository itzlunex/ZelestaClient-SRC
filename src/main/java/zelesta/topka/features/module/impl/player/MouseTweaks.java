package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.lwjgl.glfw.GLFW;
import zelesta.mixins.HandledScreenAccessor;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;

@ModuleInfo(
    name = "Mouse Tweaks",
    desc = "Shift-drag and quick grab",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class MouseTweaks extends Module {
    public final BooleanSetting hotbarOnly = new BooleanSetting(this, "Hotbar only", false);
    public final BooleanSetting shiftDrag = new BooleanSetting(this, "Shift drag", true);
    public final NumberSetting dragDelay = new NumberSetting(this, "Drag delay", 50.0F, 0.0F, 300.0F, 10.0F).setVisible(this.shiftDrag::getValue);
    private boolean flag;
    private Slot slot;
    private boolean flag2;
    private long longValue;

    public static MouseTweaks get() {
        return Modules.get(MouseTweaks.class);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (this.shiftDrag.getValue() && mc.player != null && mc.interactionManager != null && mc.currentScreen instanceof HandledScreen handledscreen) {
            long j = mc.getWindow().getHandle();
            boolean flagx = GLFW.glfwGetKey(j, 340) == 1 || GLFW.glfwGetKey(j, 344) == 1;
            boolean flag1 = GLFW.glfwGetMouseButton(j, 0) == 1;
            Slot slotx = ((HandledScreenAccessor)handledscreen).getFocusedSlot();
            if (!flagx || !flag1) {
                this.flag2 = false;
                this.slot = null;
            } else if (!this.flag2) {
                this.flag2 = true;
                this.slot = slotx;
            } else if (slotx != null && slotx != this.slot && slotx.hasStack()) {
                long i = System.currentTimeMillis();
                if (i >= this.longValue) {
                    this.slot = slotx;
                    this.longValue = i + this.dragDelay.getValue().longValue();
                    this.flag = true;

                    try {
                        mc.interactionManager.clickSlot(handledscreen.getScreenHandler().syncId, slotx.id, 0, SlotActionType.QUICK_MOVE, mc.player);
                    } finally {
                        this.flag = false;
                    }
                }
            }
        } else {
            this.flag2 = false;
            this.slot = null;
        }
    }

    private void priv_zgr(Item var1) {
        ScreenHandler screenhandler = mc.player.currentScreenHandler;
        PlayerInventory playerinventory = mc.player.getInventory();
        int i = this.hotbarOnly.getValue() ? 9 : 36;
        this.flag = true;

        try {
            for (int j = 0; j < screenhandler.slots.size(); j++) {
                Slot slotx = (Slot)screenhandler.slots.get(j);
                if (slotx.inventory == playerinventory && slotx.index < i && slotx.hasStack() && slotx.getStack().getItem() == var1) {
                    mc.interactionManager.clickSlot(screenhandler.syncId, slotx.id, 0, SlotActionType.QUICK_MOVE, mc.player);
                }
            }
        } finally {
            this.flag = false;
        }
    }

    public static void onSlotClick(int var0, int var1, SlotActionType var2) {
        MouseTweaks mousetweaks = get();
        if (mousetweaks != null
            && mousetweaks.isEnabled()
            && !mousetweaks.flag
            && var2 == SlotActionType.PICKUP
            && var1 == 0
            && mc.player != null
            && mc.world != null
            && mc.interactionManager != null) {
            ScreenHandler screenhandler = mc.player.currentScreenHandler;
            if (var0 >= 0 && var0 < screenhandler.slots.size()) {
                long i = mc.getWindow().getHandle();
                boolean flagx = GLFW.glfwGetKey(i, 340) == 1 || GLFW.glfwGetKey(i, 344) == 1;
                boolean flag1 = GLFW.glfwGetKey(i, 341) == 1 || GLFW.glfwGetKey(i, 345) == 1;
                if (flagx && flag1) {
                    ItemStack itemstack = screenhandler.getSlot(var0).getStack();
                    if (!itemstack.isEmpty()) {
                        mousetweaks.priv_zgr(itemstack.getItem());
                    }
                }
            }
        }
    }
}

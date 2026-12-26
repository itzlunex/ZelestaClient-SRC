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
    private boolean flag123;
    private Slot focusedSlot;
    private boolean flag124;
    private long longValue16;

    public static MouseTweaks get() {
        return Modules.get(MouseTweaks.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (this.shiftDrag.getValue() && mc.player != null && mc.interactionManager != null && mc.currentScreen instanceof HandledScreen handledScreen) {
            long handle = mc.getWindow().getHandle();
            boolean flagx = GLFW.glfwGetKey(handle, 340) == 1 || GLFW.glfwGetKey(handle, 344) == 1;
            boolean flag1 = GLFW.glfwGetMouseButton(handle, 0) == 1;
            Slot focusedSlot = ((HandledScreenAccessor)handledScreen).getFocusedSlot();
            if (!flagx || !flag1) {
                this.flag124 = false;
                this.focusedSlot = null;
            } else if (!this.flag124) {
                this.flag124 = true;
                this.focusedSlot = focusedSlot;
            } else if (focusedSlot != null && focusedSlot != this.focusedSlot && focusedSlot.hasStack()) {
                long now = System.currentTimeMillis();
                if (now >= this.longValue16) {
                    this.focusedSlot = focusedSlot;
                    this.longValue16 = now + this.dragDelay.getValue().longValue();
                    this.flag123 = true;

                    try {
                        mc.interactionManager.clickSlot(handledScreen.getScreenHandler().syncId, focusedSlot.id, 0, SlotActionType.QUICK_MOVE, mc.player);
                    } finally {
                        this.flag123 = false;
                    }
                }
            }
        } else {
            this.flag124 = false;
            this.focusedSlot = null;
        }
    }

    private void dropAllOf(Item item) {
        ScreenHandler currentScreenHandler = mc.player.currentScreenHandler;
        PlayerInventory inventory = mc.player.getInventory();
        int i = this.hotbarOnly.getValue() ? 9 : 36;
        this.flag123 = true;

        try {
            for (int j = 0; j < currentScreenHandler.slots.size(); j++) {
                Slot slot = (Slot)currentScreenHandler.slots.get(j);
                if (slot.inventory == inventory && slot.index < i && slot.hasStack() && slot.getStack().getItem() == item) {
                    mc.interactionManager.clickSlot(currentScreenHandler.syncId, slot.id, 0, SlotActionType.QUICK_MOVE, mc.player);
                }
            }
        } finally {
            this.flag123 = false;
        }
    }

    public static void onSlotClick(int var0, int var1, SlotActionType slotActionType) {
        MouseTweaks mouseTweaks = get();
        if (mouseTweaks != null
            && mouseTweaks.isEnabled()
            && !mouseTweaks.flag123
            && slotActionType == SlotActionType.PICKUP
            && var1 == 0
            && mc.player != null
            && mc.world != null
            && mc.interactionManager != null) {
            ScreenHandler currentScreenHandler = mc.player.currentScreenHandler;
            if (var0 >= 0 && var0 < currentScreenHandler.slots.size()) {
                long handle = mc.getWindow().getHandle();
                boolean flagx = GLFW.glfwGetKey(handle, 340) == 1 || GLFW.glfwGetKey(handle, 344) == 1;
                boolean flag1 = GLFW.glfwGetKey(handle, 341) == 1 || GLFW.glfwGetKey(handle, 345) == 1;
                if (flagx && flag1) {
                    ItemStack stack = currentScreenHandler.getSlot(var0).getStack();
                    if (!stack.isEmpty()) {
                        mouseTweaks.dropAllOf(stack.getItem());
                    }
                }
            }
        }
    }
}

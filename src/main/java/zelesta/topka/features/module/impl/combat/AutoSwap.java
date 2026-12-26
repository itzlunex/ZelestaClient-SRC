package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.client.util.InputUtil;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.component.DataComponentTypes;
import org.lwjgl.glfw.GLFW;
import zelesta.hud.notify.Notifications;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.impl.player.AutoSwapSelectScreen;
import zelesta.topka.features.module.impl.player.AutoSwapWheelScreen;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.utils.other.LegacyTimer;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "Auto Swap",
    category = Category.COMBAT,
    desc = "Swaps items with a keybind."
)
@Environment(EnvType.CLIENT)
public class AutoSwap extends Module {
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Double", "Triple", "Auto");
    private final ModeSetting firstItem = new ModeSetting(this, "First item", "Orb", "Golden apple", "Shield", "Totem", "Firework", "Any food")
        .setVisible(() -> this.mode.is("Double"));
    private final ModeSetting secondItem = new ModeSetting(this, "Second item", "Orb 2", "Golden apple 2", "Shield 2", "Totem 2", "Firework", "Any food")
        .setVisible(() -> this.mode.is("Double"));
    private final ModeSetting itemOnDamage = new ModeSetting(this, "Item on damage", "Golden apple", "Orb").setVisible(() -> this.mode.is("Auto"));
    private final ModeSetting itemWhenSafe = new ModeSetting(this, "Item when safe", "Shield", "Totem", "Firework").setVisible(() -> this.mode.is("Auto"));
    private final BindSetting swapKey = new BindSetting(this, "Swap key", -1);
    private final BindSetting windChargeKey = new BindSetting(this, "Wind charge key", -1);
    private final BindSetting pearlKey = new BindSetting(this, "Pearl key", -1);
    private final BooleanSetting swapNotifications = new BooleanSetting(this, "Swap notifications", true);
    private final BooleanSetting onlyEnchantedTotem = new BooleanSetting(this, "Only enchanted totem", false).setVisible(() -> !this.mode.is("Triple"));
    private final BooleanSetting swapSwordWithAxe = new BooleanSetting(this, "Swap sword with axe", false).setVisible(() -> this.mode.is("Double"));
    private final BooleanSetting tripleAnimation = new BooleanSetting(this, "Triple animation", true).setVisible(() -> this.mode.is("Triple"));
    private boolean flag17;
    private boolean flag18;
    private final LegacyTimer legacyTimer3 = new LegacyTimer();
    private final LegacyTimer legacyTimer4 = new LegacyTimer();
    private boolean isReached;
    private boolean flag19;
    private boolean flag20;
    private int matchingSlot = -1;
    private String text = "";
    public ItemStack[] tripleSlotItems = new ItemStack[]{null, null, null};

    @Subscribe
    public void update(TickEvent tickEvent) {
        if (mc.player == null || mc.world == null) {
            return;
        }

        if (!mc.player.isAlive()) {
            this.setMovementKeysPressed(true);
        }

        if (!this.mode.getValue().equals("Triple") || !(mc.currentScreen instanceof AutoSwapWheelScreen autoSwapWheelScreen)) {
            ScreenHandler currentScreenHandler = mc.player.currentScreenHandler;
            if (this.mode.getValue().equals("Auto")) {
                this.swapForSafety();
            } else if (this.flag19) {
                if (!this.flag20 && this.matchingSlot != -1 && !mc.player.isSprinting()) {
                    int i = this.matchingSlot >= 36 ? this.matchingSlot - 36 : this.matchingSlot;
                    ItemStack stack = mc.player.getInventory().getStack(i).copy();
                    mc.interactionManager
                        .clickSlot(currentScreenHandler.syncId, this.matchingSlot < 9 ? this.matchingSlot + 36 : this.matchingSlot, 40, SlotActionType.SWAP, mc.player);
                    mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(currentScreenHandler.syncId));
                    this.setMovementKeysPressed(true);
                    if (this.swapNotifications.getValue()) {
                        String s = !this.text.isEmpty() ? this.text : (stack.isEmpty() ? "item" : stack.getName().getString());
                        if (!stack.isEmpty()) {
                            Notifications.send("Swapped to " + s, Notifications.Mode_nr.INFO, stack.copy(), 2000L);
                        } else {
                            Notifications.send("Swapped to " + s, Notifications.Mode_nr.INFO, 2000L);
                        }
                    }

                    this.flag20 = true;
                }

                if (this.flag20 || this.legacyTimer3.hasTimeElapsed(500L)) {
                    this.flag19 = false;
                    this.flag20 = false;
                    this.matchingSlot = -1;
                    this.text = "";
                }
            } else if (this.mode.getValue().equals("Double")) {
                if (this.flag17 && this.flag18) {
                    if (this.firstItem.getValue().equals("Orb")) {
                        this.swapItem(Items.PLAYER_HEAD, "Orb", false);
                    } else if (this.firstItem.getValue().equals("Totem")) {
                        this.swapItem(Items.TOTEM_OF_UNDYING, "Totem", this.onlyEnchantedTotem.getValue());
                    } else if (this.firstItem.getValue().equals("Golden apple")) {
                        this.swapItem(Items.GOLDEN_APPLE, "Golden apple", false);
                    } else if (this.firstItem.getValue().equals("Shield")) {
                        this.swapItem(Items.SHIELD, "Shield", false);
                    } else if (this.firstItem.getValue().equals("Firework")) {
                        this.swapItem(Items.FIREWORK_ROCKET, "Firework", false);
                    } else if (this.firstItem.getValue().equals("Any food")) {
                        this.swapBestFood("Food");
                    }

                    this.flag18 = false;
                }

                if (this.flag17) {
                    if (this.secondItem.getValue().equals("Orb 2")) {
                        this.swapItem(Items.PLAYER_HEAD, "Orb", false);
                    } else if (this.secondItem.getValue().equals("Golden apple 2")) {
                        this.swapItem(Items.GOLDEN_APPLE, "Golden apple", false);
                    } else if (this.secondItem.getValue().equals("Totem 2")) {
                        this.swapItem(Items.TOTEM_OF_UNDYING, "Totem", this.onlyEnchantedTotem.getValue());
                    } else if (this.secondItem.getValue().equals("Shield 2")) {
                        this.swapItem(Items.SHIELD, "Shield", false);
                    } else if (this.secondItem.getValue().equals("Firework")) {
                        this.swapItem(Items.FIREWORK_ROCKET, "Firework", false);
                    } else if (this.secondItem.getValue().equals("Any food")) {
                        this.swapBestFood("Food");
                    }

                    this.flag18 = true;
                    if (this.swapSwordWithAxe.getValue()) {
                        this.quickSwapSword();
                    }
                }
            }
        } else if (!this.isSwapKeyPressed() && !autoSwapWheelScreen.isSelectionAnimating()) {
            int hoveredSlot = autoSwapWheelScreen.getHoveredSlot();
            if (this.tripleAnimation.getValue()) {
                if (hoveredSlot < 0) {
                    autoSwapWheelScreen.startCloseAnimation(null);
                    return;
                }

                autoSwapWheelScreen.startSelectionAnimation(hoveredSlot, () -> this.executeTripleSwap(hoveredSlot));
            } else {
                mc.setScreen(null);
                if (hoveredSlot >= 0) {
                    this.executeTripleSwap(hoveredSlot);
                }
            }
        }
    }

    @Subscribe
    public void input(KeyEvent keyEvent) {
        if (mc.currentScreen == null) {
            if (this.windChargeKey.getValue() != -1 && keyEvent.getKey() == this.windChargeKey.getValue()) {
                this.quickSwapItem(Items.WIND_CHARGE);
            } else if (this.pearlKey.getValue() != -1 && keyEvent.getKey() == this.pearlKey.getValue()) {
                this.quickSwapItem(Items.ENDER_PEARL);
            } else if (this.swapKey.get() != -1 && keyEvent.getKey() == this.swapKey.get()) {
                if (this.mode.getValue().equals("Double")) {
                    this.flag17 = true;
                } else if (this.mode.getValue().equals("Triple")) {
                    mc.execute(() -> mc.setScreen(new AutoSwapWheelScreen(this)));
                }
            }
        }
    }

    private boolean isSwapKeyPressed() {
        int swapKey = this.swapKey.get();
        if (swapKey == -1) {
            return false;
        } else {
            long handle = mc.getWindow().getHandle();
            return swapKey >= 0 && swapKey <= 7 ? GLFW.glfwGetMouseButton(handle, swapKey) == 1 : InputUtil.isKeyPressed(mc.getWindow(), swapKey);
        }
    }

    private Item itemByName(String itemWhenSafe) {
        return switch (itemWhenSafe) {
            case "Orb" -> Items.PLAYER_HEAD;
            case "Golden apple" -> Items.GOLDEN_APPLE;
            case "Shield" -> Items.SHIELD;
            case "Totem" -> Items.TOTEM_OF_UNDYING;
            case "Firework" -> Items.FIREWORK_ROCKET;
            default -> null;
        };
    }

    private int findSlotPreferGlint(Item item) {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(item) && (item != Items.TOTEM_OF_UNDYING || !this.onlyEnchantedTotem.getValue() || stack.hasGlint())) {
                return i < 9 ? i + 36 : i;
            }
        }

        return -1;
    }

    private void swapForSafety() {
        if (mc.interactionManager != null) {
            if (mc.player.hurtTime > 0) {
                this.legacyTimer4.reset();
            }

            boolean isReached = this.legacyTimer4.isReached(1000L);
            if (isReached != this.isReached) {
                this.isReached = isReached;
                ItemStack offHandStack = mc.player.getOffHandStack();
                if (!offHandStack.isOf(Items.TOTEM_OF_UNDYING) || !offHandStack.hasGlint()) {
                    Item item = isReached ? this.itemByName(this.itemWhenSafe.getValue()) : this.itemByName(this.itemOnDamage.getValue());
                    if (item != null && !offHandStack.isOf(item)) {
                        int slotPreferGlint = this.findSlotPreferGlint(item);
                        if (slotPreferGlint != -1) {
                            this.swapToOffhand(slotPreferGlint, item);
                        }
                    }
                }
            }
        }
    }

    private void swapToOffhand(int slotPreferGlint, Item item) {
        int syncId = mc.player.playerScreenHandler.syncId;
        mc.interactionManager.clickSlot(syncId, slotPreferGlint, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(syncId, 45, 0, SlotActionType.PICKUP, mc.player);
        if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
            mc.interactionManager.clickSlot(syncId, slotPreferGlint, 0, SlotActionType.PICKUP, mc.player);
        }

        if (this.swapNotifications.getValue()) {
            String s = item.getName().getString();
            Notifications.send("Swapped to " + s, Notifications.Mode_nr.INFO, new ItemStack(item), 2000L);
        }
    }

    private void setMovementKeysPressed(boolean movementKeysPressed) {
        KeyBinding[] keyBindings = new KeyBinding[]{
            mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey
        };

        for (KeyBinding keyBinding : keyBindings) {
            boolean flagx = movementKeysPressed && InputUtil.isKeyPressed(mc.getWindow(), keyBinding.getDefaultKey().getCode());
            keyBinding.setPressed(flagx);
        }
    }

    private void swapItem(Item item, String text, boolean onlyEnchantedTotem) {
        int matchingSlot = item == Items.TOTEM_OF_UNDYING ? this.findTotemSlot(onlyEnchantedTotem) : InventoryUtil.find(item);
        if (matchingSlot != -1) {
            this.queueSwap(matchingSlot, text);
        }

        this.flag17 = false;
    }

    private void swapBestFood(String text) {
        int bestFoodSlot = this.findBestFoodSlot();
        if (bestFoodSlot != -1) {
            this.queueSwap(bestFoodSlot, text);
        }

        this.flag17 = false;
    }

    private void quickSwapItem(Item windCharge) {
        if (mc.player != null && mc.interactionManager != null) {
            int matchingSlot = InventoryUtil.find(windCharge);
            if (matchingSlot != -1) {
                this.queueSwap(matchingSlot, windCharge.getName().getString());
            }
        }
    }

    private void quickSwapSword() {
        if (mc.player != null && mc.interactionManager != null) {
            int slotInTag = this.findSlotInTag(ItemTags.SWORDS);
            int slotInTag2 = this.findSlotInTag(ItemTags.AXES);
            if (slotInTag != -1 && slotInTag2 != -1) {
                int syncId = mc.player.playerScreenHandler.syncId;
                mc.interactionManager.clickSlot(syncId, slotInTag < 9 ? slotInTag + 36 : slotInTag, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(syncId, slotInTag2 < 9 ? slotInTag2 + 36 : slotInTag2, 0, SlotActionType.PICKUP, mc.player);
                if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
                    mc.interactionManager.clickSlot(syncId, slotInTag < 9 ? slotInTag + 36 : slotInTag, 0, SlotActionType.PICKUP, mc.player);
                }
            }
        }
    }

    private void queueSwap(int matchingSlot, String text) {
        this.setMovementKeysPressed(false);
        AttackAura.stoptick = 3;
        this.flag19 = true;
        this.flag20 = false;
        this.matchingSlot = matchingSlot;
        this.text = text;
        this.legacyTimer3.reset();
    }

    private int findMatchingSlot(ItemStack tripleSlotItem) {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (ItemStack.areItemsAndComponentsEqual(stack, tripleSlotItem)) {
                return i < 9 ? i + 36 : i;
            }
        }

        for (int j = 0; j < 36; j++) {
            ItemStack stack = mc.player.getInventory().getStack(j);
            if (!stack.isEmpty() && stack.getItem() == tripleSlotItem.getItem()) {
                return j < 9 ? j + 36 : j;
            }
        }

        return -1;
    }

    private int findTotemSlot(boolean onlyEnchantedTotem) {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (stack.getItem() == Items.TOTEM_OF_UNDYING && stack.hasGlint()) {
                    return i < 9 ? i + 36 : i;
                }
            }

            if (!onlyEnchantedTotem) {
                for (int j = 0; j < 36; j++) {
                    ItemStack stack = mc.player.getInventory().getStack(j);
                    if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
                        return j < 9 ? j + 36 : j;
                    }
                }
            }

            return -1;
        }
    }

    private int findSlotInTag(TagKey<Item> swords) {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isIn(swords)) {
                return i;
            }
        }

        return -1;
    }

    private int findBestFoodSlot() {
        int i = -1;
        float f = -1.0F;

        for (int j = 0; j < 36; j++) {
            ItemStack stack = mc.player.getInventory().getStack(j);
            FoodComponent foodComponent = (FoodComponent)stack.get(DataComponentTypes.FOOD);
            if (foodComponent != null) {
                float f1 = (float)foodComponent.nutrition() + foodComponent.saturation();
                if (f1 > f) {
                    f = f1;
                    i = j < 9 ? j + 36 : j;
                }
            }
        }

        return i;
    }

    public boolean isTripleAnimationsEnabled() {
        return this.tripleAnimation.getValue();
    }

    public void executeTripleSwap(int hoveredSlot) {
        if (mc.player != null) {
            ItemStack tripleSlotItem = this.tripleSlotItems[hoveredSlot];
            if (tripleSlotItem != null && !tripleSlotItem.isEmpty()) {
                int matchingSlot = this.findMatchingSlot(tripleSlotItem);
                if (matchingSlot != -1) {
                    this.queueSwap(matchingSlot, tripleSlotItem.getName().getString());
                    this.flag17 = false;
                }
            }
        }
    }

    @Override
    public void onDisable() {
        if (mc.currentScreen instanceof AutoSwapWheelScreen || mc.currentScreen instanceof AutoSwapSelectScreen) {
            mc.execute(() -> mc.setScreen(null));
        }

        super.onDisable();
    }
}

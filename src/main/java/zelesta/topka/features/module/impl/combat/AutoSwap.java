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
    private boolean flag;
    private boolean flag2;
    private final LegacyTimer legacyTimer = new LegacyTimer();
    private final LegacyTimer legacyTimer2 = new LegacyTimer();
    private boolean flag3;
    private boolean flag4;
    private boolean flag5;
    private int intValue = -1;
    private String text = "";
    public ItemStack[] tripleSlotItems = new ItemStack[]{null, null, null};

    @Subscribe
    public void update(TickEvent var1) {
        if (mc.player == null || mc.world == null) {
            return;
        }

        if (!mc.player.isAlive()) {
            this.priv_mcx(true);
        }

        if (!this.mode.getValue().equals("Triple") || !(mc.currentScreen instanceof AutoSwapWheelScreen autoswapwheelscreen)) {
            ScreenHandler screenhandler = mc.player.currentScreenHandler;
            if (this.mode.getValue().equals("Auto")) {
                this.priv_zcx();
            } else if (this.flag4) {
                if (!this.flag5 && this.intValue != -1 && !mc.player.isSprinting()) {
                    int i = this.intValue >= 36 ? this.intValue - 36 : this.intValue;
                    ItemStack itemstack = mc.player.getInventory().getStack(i).copy();
                    mc.interactionManager
                        .clickSlot(screenhandler.syncId, this.intValue < 9 ? this.intValue + 36 : this.intValue, 40, SlotActionType.SWAP, mc.player);
                    mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(screenhandler.syncId));
                    this.priv_mcx(true);
                    if (this.swapNotifications.getValue()) {
                        String s = !this.text.isEmpty() ? this.text : (itemstack.isEmpty() ? "item" : itemstack.getName().getString());
                        if (!itemstack.isEmpty()) {
                            Notifications.send("Swapped to " + s, Notifications.Mode_nr.INFO, itemstack.copy(), 2000L);
                        } else {
                            Notifications.send("Swapped to " + s, Notifications.Mode_nr.INFO, 2000L);
                        }
                    }

                    this.flag5 = true;
                }

                if (this.flag5 || this.legacyTimer.hasTimeElapsed(500L)) {
                    this.flag4 = false;
                    this.flag5 = false;
                    this.intValue = -1;
                    this.text = "";
                }
            } else if (this.mode.getValue().equals("Double")) {
                if (this.flag && this.flag2) {
                    if (this.firstItem.getValue().equals("Orb")) {
                        this.priv_vcx(Items.PLAYER_HEAD, "Orb", false);
                    } else if (this.firstItem.getValue().equals("Totem")) {
                        this.priv_vcx(Items.TOTEM_OF_UNDYING, "Totem", this.onlyEnchantedTotem.getValue());
                    } else if (this.firstItem.getValue().equals("Golden apple")) {
                        this.priv_vcx(Items.GOLDEN_APPLE, "Golden apple", false);
                    } else if (this.firstItem.getValue().equals("Shield")) {
                        this.priv_vcx(Items.SHIELD, "Shield", false);
                    } else if (this.firstItem.getValue().equals("Firework")) {
                        this.priv_vcx(Items.FIREWORK_ROCKET, "Firework", false);
                    } else if (this.firstItem.getValue().equals("Any food")) {
                        this.priv_ocx("Food");
                    }

                    this.flag2 = false;
                }

                if (this.flag) {
                    if (this.secondItem.getValue().equals("Orb 2")) {
                        this.priv_vcx(Items.PLAYER_HEAD, "Orb", false);
                    } else if (this.secondItem.getValue().equals("Golden apple 2")) {
                        this.priv_vcx(Items.GOLDEN_APPLE, "Golden apple", false);
                    } else if (this.secondItem.getValue().equals("Totem 2")) {
                        this.priv_vcx(Items.TOTEM_OF_UNDYING, "Totem", this.onlyEnchantedTotem.getValue());
                    } else if (this.secondItem.getValue().equals("Shield 2")) {
                        this.priv_vcx(Items.SHIELD, "Shield", false);
                    } else if (this.secondItem.getValue().equals("Firework")) {
                        this.priv_vcx(Items.FIREWORK_ROCKET, "Firework", false);
                    } else if (this.secondItem.getValue().equals("Any food")) {
                        this.priv_ocx("Food");
                    }

                    this.flag2 = true;
                    if (this.swapSwordWithAxe.getValue()) {
                        this.priv_fcx();
                    }
                }
            }
        } else if (!this.priv_rcx() && !autoswapwheelscreen.isSelectionAnimating()) {
            int j = autoswapwheelscreen.getHoveredSlot();
            if (this.tripleAnimation.getValue()) {
                if (j < 0) {
                    autoswapwheelscreen.startCloseAnimation(null);
                    return;
                }

                autoswapwheelscreen.startSelectionAnimation(j, () -> this.executeTripleSwap(j));
            } else {
                mc.setScreen(null);
                if (j >= 0) {
                    this.executeTripleSwap(j);
                }
            }
        }
    }

    @Subscribe
    public void input(KeyEvent var1) {
        if (mc.currentScreen == null) {
            if (this.windChargeKey.getValue() != -1 && var1.getKey() == this.windChargeKey.getValue()) {
                this.priv_icx(Items.WIND_CHARGE);
            } else if (this.pearlKey.getValue() != -1 && var1.getKey() == this.pearlKey.getValue()) {
                this.priv_icx(Items.ENDER_PEARL);
            } else if (this.swapKey.get() != -1 && var1.getKey() == this.swapKey.get()) {
                if (this.mode.getValue().equals("Double")) {
                    this.flag = true;
                } else if (this.mode.getValue().equals("Triple")) {
                    mc.execute(() -> mc.setScreen(new AutoSwapWheelScreen(this)));
                }
            }
        }
    }

    private boolean priv_rcx() {
        int i = this.swapKey.get();
        if (i == -1) {
            return false;
        } else {
            long j = mc.getWindow().getHandle();
            return i >= 0 && i <= 7 ? GLFW.glfwGetMouseButton(j, i) == 1 : InputUtil.isKeyPressed(mc.getWindow(), i);
        }
    }

    private Item priv_scx(String var1) {
        return switch (var1) {
            case "Orb" -> Items.PLAYER_HEAD;
            case "Golden apple" -> Items.GOLDEN_APPLE;
            case "Shield" -> Items.SHIELD;
            case "Totem" -> Items.TOTEM_OF_UNDYING;
            case "Firework" -> Items.FIREWORK_ROCKET;
            default -> null;
        };
    }

    private int priv_xcx(Item var1) {
        for (int i = 0; i < 36; i++) {
            ItemStack itemstack = mc.player.getInventory().getStack(i);
            if (itemstack.isOf(var1) && (var1 != Items.TOTEM_OF_UNDYING || !this.onlyEnchantedTotem.getValue() || itemstack.hasGlint())) {
                return i < 9 ? i + 36 : i;
            }
        }

        return -1;
    }

    private void priv_zcx() {
        if (mc.interactionManager != null) {
            if (mc.player.hurtTime > 0) {
                this.legacyTimer2.reset();
            }

            boolean flagx = this.legacyTimer2.isReached(1000L);
            if (flagx != this.flag3) {
                this.flag3 = flagx;
                ItemStack itemstack = mc.player.getOffHandStack();
                if (!itemstack.isOf(Items.TOTEM_OF_UNDYING) || !itemstack.hasGlint()) {
                    Item item = flagx ? this.priv_scx(this.itemWhenSafe.getValue()) : this.priv_scx(this.itemOnDamage.getValue());
                    if (item != null && !itemstack.isOf(item)) {
                        int i = this.priv_xcx(item);
                        if (i != -1) {
                            this.priv_ecx(i, item);
                        }
                    }
                }
            }
        }
    }

    private void priv_ecx(int var1, Item var2) {
        int i = mc.player.playerScreenHandler.syncId;
        mc.interactionManager.clickSlot(i, var1, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(i, 45, 0, SlotActionType.PICKUP, mc.player);
        if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
            mc.interactionManager.clickSlot(i, var1, 0, SlotActionType.PICKUP, mc.player);
        }

        if (this.swapNotifications.getValue()) {
            String s = var2.getName().getString();
            Notifications.send("Swapped to " + s, Notifications.Mode_nr.INFO, new ItemStack(var2), 2000L);
        }
    }

    private void priv_mcx(boolean var1) {
        KeyBinding[] akeybinding = new KeyBinding[]{
            mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey
        };

        for (KeyBinding keybinding : akeybinding) {
            boolean flagx = var1 && InputUtil.isKeyPressed(mc.getWindow(), keybinding.getDefaultKey().getCode());
            keybinding.setPressed(flagx);
        }
    }

    private void priv_vcx(Item var1, String var2, boolean var3) {
        int i = var1 == Items.TOTEM_OF_UNDYING ? this.priv_lcx(var3) : InventoryUtil.find(var1);
        if (i != -1) {
            this.priv_gcx(i, var2);
        }

        this.flag = false;
    }

    private void priv_ocx(String var1) {
        int i = this.priv_wcx();
        if (i != -1) {
            this.priv_gcx(i, var1);
        }

        this.flag = false;
    }

    private void priv_icx(Item var1) {
        if (mc.player != null && mc.interactionManager != null) {
            int i = InventoryUtil.find(var1);
            if (i != -1) {
                this.priv_gcx(i, var1.getName().getString());
            }
        }
    }

    private void priv_fcx() {
        if (mc.player != null && mc.interactionManager != null) {
            int i = this.priv_pcx(ItemTags.SWORDS);
            int j = this.priv_pcx(ItemTags.AXES);
            if (i != -1 && j != -1) {
                int k = mc.player.playerScreenHandler.syncId;
                mc.interactionManager.clickSlot(k, i < 9 ? i + 36 : i, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(k, j < 9 ? j + 36 : j, 0, SlotActionType.PICKUP, mc.player);
                if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
                    mc.interactionManager.clickSlot(k, i < 9 ? i + 36 : i, 0, SlotActionType.PICKUP, mc.player);
                }
            }
        }
    }

    private void priv_gcx(int var1, String var2) {
        this.priv_mcx(false);
        AttackAura.stoptick = 3;
        this.flag4 = true;
        this.flag5 = false;
        this.intValue = var1;
        this.text = var2;
        this.legacyTimer.reset();
    }

    private int priv_ucx(ItemStack var1) {
        for (int i = 0; i < 36; i++) {
            ItemStack itemstack = mc.player.getInventory().getStack(i);
            if (ItemStack.areItemsAndComponentsEqual(itemstack, var1)) {
                return i < 9 ? i + 36 : i;
            }
        }

        for (int j = 0; j < 36; j++) {
            ItemStack itemstack1 = mc.player.getInventory().getStack(j);
            if (!itemstack1.isEmpty() && itemstack1.getItem() == var1.getItem()) {
                return j < 9 ? j + 36 : j;
            }
        }

        return -1;
    }

    private int priv_lcx(boolean var1) {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < 36; i++) {
                ItemStack itemstack = mc.player.getInventory().getStack(i);
                if (itemstack.getItem() == Items.TOTEM_OF_UNDYING && itemstack.hasGlint()) {
                    return i < 9 ? i + 36 : i;
                }
            }

            if (!var1) {
                for (int j = 0; j < 36; j++) {
                    ItemStack itemstack1 = mc.player.getInventory().getStack(j);
                    if (itemstack1.getItem() == Items.TOTEM_OF_UNDYING) {
                        return j < 9 ? j + 36 : j;
                    }
                }
            }

            return -1;
        }
    }

    private int priv_pcx(TagKey<Item> var1) {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isIn(var1)) {
                return i;
            }
        }

        return -1;
    }

    private int priv_wcx() {
        int i = -1;
        float f = -1.0F;

        for (int j = 0; j < 36; j++) {
            ItemStack itemstack = mc.player.getInventory().getStack(j);
            FoodComponent foodcomponent = (FoodComponent)itemstack.get(DataComponentTypes.FOOD);
            if (foodcomponent != null) {
                float f1 = (float)foodcomponent.nutrition() + foodcomponent.saturation();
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

    public void executeTripleSwap(int var1) {
        if (mc.player != null) {
            ItemStack itemstack = this.tripleSlotItems[var1];
            if (itemstack != null && !itemstack.isEmpty()) {
                int i = this.priv_ucx(itemstack);
                if (i != -1) {
                    this.priv_gcx(i, itemstack.getName().getString());
                    this.flag = false;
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

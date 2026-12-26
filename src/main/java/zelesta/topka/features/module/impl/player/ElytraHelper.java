package zelesta.topka.features.module.impl.player;

import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.component.type.AttributeModifiersComponent.Entry;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.other.ServerUtil;
import zelesta.topka.other.utils.other.SimpleTimer;
import zelesta.topka.other.utils.player.ArmorSwapUtil;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "Elytra Helper",
    desc = "Swaps elytra and boosts",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class ElytraHelper extends Module {
    public final BindSetting swapChestKey = new BindSetting(this, "Swap");
    public final BindSetting fireworkKey = new BindSetting(this, "Firework");
    public final BindSetting pearlKey = new BindSetting(this, "Pearl throw");
    public final BooleanSetting autoStart = new BooleanSetting(this, "Auto start after swap", false);
    public final BooleanSetting useFlyCommand = new BooleanSetting(this, "Use /fly on swap", false).setVisible(() -> this.autoStart.getValue());
    public final BooleanSetting autoFirework = new BooleanSetting(this, "Auto firework", false).setVisible(() -> this.autoStart.getValue());
    public final BooleanSetting swapByUse = new BooleanSetting(this, "Swap by use", true);
    public final ModeSetting fireworkSwapMode = new ModeSetting(this, "Firework swap mode", "Silent packet", "Hotbar select", "Offhand swap");
    public final BooleanSetting autoPvpSwap = new BooleanSetting(this, "AutoPvpSwap", false);
    public final BooleanSetting autoTakeoff = new BooleanSetting(this, "Auto takeoff", false);
    public final BooleanSetting removeElytraOnLanding = new BooleanSetting(this, "Remove elytra on landing", false);
    private static final float FLOAT_VALUE = 20.0F;
    private static final int INT_VALUE = 6;
    private static final double DOUBLE_VALUE = 0.19999997F;
    private static final int INT_VALUE_2 = 15;
    private boolean flag;
    private volatile boolean flag2;
    private int intValue;
    private boolean flag3;
    private boolean flag4;
    private boolean flag5;
    private boolean flag6 = false;
    private boolean flag7 = false;
    private long longValue = 0L;
    private ElytraHelper.Mode_os modeOs = ElytraHelper.Mode_os.IDLE;
    private int intValue2 = -1;
    private int intValue3 = -1;
    private final SimpleTimer simpleTimer = new SimpleTimer();

    public static ElytraHelper get() {
        return Modules.get(ElytraHelper.class);
    }

    public boolean isPvpJustEnded() {
        if (this.flag7 && System.currentTimeMillis() - this.longValue < 3000L) {
            return true;
        } else {
            this.flag7 = false;
            return false;
        }
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if (this.flag
            && mc.player != null
            && !mc.player.isGliding()
            && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            var1.setForward(0.0F);
            var1.setStrafe(0.0F);
        }
    }

    public void clearPvpEnded() {
        this.flag7 = false;
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!var1.isSend()
            && this.flag
            && !this.flag2
            && var1.getPacket() instanceof GameMessageS2CPacket gamemessages2cpacket
            && gamemessages2cpacket.content().getString().contains("Эту команду могут писать только донатеры выше рангом")) {
            this.flag2 = true;
        }
    }

    private void priv_ign() {
        if (mc.player != null) {
            mc.options.jumpKey.setPressed(false);
        }
    }

    private void priv_jgn() {
        boolean flagx = mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
        int i = flagx ? this.priv_xgn() : this.priv_sgn();
        if (i != -1) {
            if (this.swapByUse.getValue() && i < 9) {
                int k = mc.player.getInventory().getSelectedSlot();
                mc.player.getInventory().setSelectedSlot(i);
                mc.interactionManager.syncSelectedSlot();
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                mc.player.getInventory().setSelectedSlot(k);
                mc.interactionManager.syncSelectedSlot();
            } else {
                int j = i < 9 ? i + 36 : i;
                ArmorSwapUtil.swapIntoArmorHandler(j, 6);
            }

            if (!flagx && this.autoStart.getValue()) {
                this.flag = true;
                this.intValue = mc.player.age;
                this.flag2 = false;
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            boolean flagx = ServerUtil.isPvp();
            if (this.flag6 && !flagx) {
                this.flag7 = true;
                this.longValue = System.currentTimeMillis();
            }

            this.flag6 = flagx;
            if (this.autoPvpSwap.getValue()
                && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
                && (ServerUtil.isPvp() || this.priv_zgn())) {
                int i = this.priv_xgn();
                if (i != -1) {
                    int j = i < 9 ? i + 36 : i;
                    ArmorSwapUtil.swapIntoArmorHandler(j, 6);
                }
            }

            if (this.removeElytraOnLanding.getValue()) {
                if (mc.player.isGliding()) {
                    this.flag3 = true;
                } else if (this.flag3 && mc.player.isOnGround() && !this.flag4) {
                    this.flag3 = false;
                    if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                        this.priv_jgn();
                    }
                }
            }

            this.flag4 = mc.player.isOnGround();
            if (this.modeOs != ElytraHelper.Mode_os.IDLE) {
                this.priv_cgn();
            }

            this.priv_kgn();
            this.priv_hgn();
        }
    }

    private void priv_tgn() {
        this.intValue2 = -1;

        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.ENDER_PEARL)) {
                this.intValue2 = i;
                break;
            }
        }

        if (this.intValue2 == -1) {
            mc.player.sendMessage(Text.literal("Pearl not found!").formatted(Formatting.RED), true);
        } else {
            this.intValue3 = mc.player.getInventory().getSelectedSlot();
            this.simpleTimer.reset();
            this.modeOs = ElytraHelper.Mode_os.PREPARE;
        }
    }

    private void priv_qgn() {
        boolean flagx = mc.player.isGliding();
        boolean flag1 = mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
        if (!flagx && flag1) {
            mc.options.jumpKey.setPressed(mc.player.age % 2 == 0);
            if (!this.autoFirework.getValue()) {
                this.flag = false;
                this.priv_ign();
            }
        } else if (flagx
            && this.autoFirework.getValue()
            && !mc.player.isTouchingWater()
            && !mc.player.isOnGround()
            && mc.player.age - this.intValue >= 2) {
            this.priv_rgn();
            this.flag = false;
            this.priv_ign();
        } else if (mc.player.age - this.intValue > 15) {
            this.flag = false;
            this.priv_ign();
        }
    }

    private void priv_rgn() {
        if (mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)) {
            mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND);
            mc.player.swingHand(Hand.OFF_HAND);
        } else if (mc.player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);
        } else {
            int i = -1;

            for (int j = 0; j < 9; j++) {
                if (mc.player.getInventory().getStack(j).isOf(Items.FIREWORK_ROCKET)) {
                    i = j;
                    break;
                }
            }

            if (i != -1) {
                int k = mc.player.getInventory().getSelectedSlot();
                if (this.fireworkSwapMode.is("Silent packet")) {
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
                    InventoryUtil.sendSequencedPacket(
                        var0 -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var0, mc.player.getYaw(), mc.player.getPitch())
                    );
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(k));
                } else if (this.fireworkSwapMode.is("Offhand swap")) {
                    mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i + 36, 40, SlotActionType.SWAP, mc.player);
                    mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND);
                    mc.player.swingHand(Hand.OFF_HAND);
                    mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i + 36, 40, SlotActionType.SWAP, mc.player);
                } else {
                    mc.player.getInventory().setSelectedSlot(i);
                    mc.interactionManager.syncSelectedSlot();
                    mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    mc.player.getInventory().setSelectedSlot(k);
                    mc.interactionManager.syncSelectedSlot();
                }
            }
        }
    }

    private int priv_xgn() {
        ItemStack itemstack = mc.player.getEquippedStack(EquipmentSlot.CHEST);
        float f = itemstack.isOf(Items.ELYTRA) ? -1.0F : this.priv_egn(itemstack);
        int i = -1;

        for (int j = 0; j < 36; j++) {
            ItemStack itemstack1 = mc.player.getInventory().getStack(j);
            if (!itemstack1.isEmpty()
                && itemstack1.contains(DataComponentTypes.EQUIPPABLE)
                && ((EquippableComponent)itemstack1.get(DataComponentTypes.EQUIPPABLE)).slot() == EquipmentSlot.CHEST
                && !itemstack1.isOf(Items.ELYTRA)) {
                float f1 = this.priv_egn(itemstack1);
                if (f1 > f) {
                    f = f1;
                    i = j;
                }
            }
        }

        return i;
    }

    private boolean priv_zgn() {
        for (PlayerEntity playerentity : mc.world.getPlayers()) {
            if (playerentity != mc.player
                && playerentity.isAlive()
                && !Client.get().friendManager().isFriend(playerentity.getName().getString())
                && (double)mc.player.distanceTo(playerentity) <= 5.0) {
                return true;
            }
        }

        return false;
    }

    private void priv_kgn() {
        if (this.flag && mc.player.age >= 5) {
            if (!this.priv_dgn()) {
                this.priv_qgn();
            }
        } else {
            this.flag = mc.player != null && this.flag && mc.player.age >= 5;
        }
    }

    private void priv_cgn() {
        if (mc.interactionManager != null) {
            switch (this.modeOs) {
                case PREPARE:
                    if (!this.simpleTimer.hasTimePassed(50L)) {
                        return;
                    }

                    this.simpleTimer.reset();
                    this.modeOs = ElytraHelper.Mode_os.SWAP;
                    break;
                case SWAP:
                    this.flag5 = false;
                    if (this.intValue2 < 9) {
                        mc.player.getInventory().setSelectedSlot(this.intValue2);
                        mc.interactionManager.syncSelectedSlot();
                        this.flag5 = true;
                    } else if (!mc.player.isSprinting()) {
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.intValue2, this.intValue3, SlotActionType.SWAP, mc.player);
                        this.flag5 = true;
                    }

                    if (!this.flag5) {
                        this.modeOs = ElytraHelper.Mode_os.IDLE;
                        return;
                    }

                    if (!this.simpleTimer.hasTimePassed(30L)) {
                        return;
                    }

                    this.simpleTimer.reset();
                    this.modeOs = ElytraHelper.Mode_os.THROW;
                    break;
                case THROW:
                    if (this.flag5) {
                        InventoryUtil.interactItem(Hand.MAIN_HAND);
                    }

                    if (!this.simpleTimer.hasTimePassed(30L)) {
                        return;
                    }

                    this.simpleTimer.reset();
                    this.modeOs = ElytraHelper.Mode_os.RESTORE;
                    break;
                case RESTORE:
                    if (this.flag5) {
                        if (this.intValue2 < 9) {
                            mc.player.getInventory().setSelectedSlot(this.intValue3);
                            mc.interactionManager.syncSelectedSlot();
                        } else if (mc.player.networkHandler != null) {
                            mc.interactionManager
                                .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue2, this.intValue3, SlotActionType.SWAP, mc.player);
                            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                        }
                    }

                    this.flag5 = false;
                    this.simpleTimer.reset();
                    this.modeOs = ElytraHelper.Mode_os.COOLDOWN;
                    break;
                case COOLDOWN:
                    if (!this.simpleTimer.hasTimePassed(70L)) {
                        return;
                    }

                    this.modeOs = ElytraHelper.Mode_os.IDLE;
            }
        }
    }

    private int priv_sgn() {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.ELYTRA)) {
                return i;
            }
        }

        return -1;
    }

    private boolean priv_dgn() {
        if (this.useFlyCommand.getValue() && !this.flag2) {
            if (this.intValue + 1 == mc.player.age) {
                mc.player.networkHandler.sendChatCommand("fly");
            }

            boolean flagx = mc.player.getAbilities().allowFlying;
            if (flagx && this.intValue <= mc.player.age && mc.player.isOnGround()) {
                mc.player
                    .networkHandler
                    .sendPacket(
                        new PositionAndOnGround(
                            mc.player.getX(),
                            mc.player.getY() + 0.19999997F,
                            mc.player.getZ(),
                            false,
                            mc.player.horizontalCollision
                        )
                    );
                mc.player.setPosition(mc.player.getX(), mc.player.getY() + 0.19999997F, mc.player.getZ());
                this.intValue = mc.player.age + 9;
            }

            if (flagx && !mc.player.isOnGround()) {
                mc.player.getAbilities().flying = true;
                mc.player.setVelocity(0.0, 0.0, 0.0);
                mc.player.sendAbilitiesUpdate();
                this.flag = false;
                return true;
            } else if (mc.player.age - this.intValue > 15
                || mc.player.age - this.intValue > 3 && !mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                this.flag = false;
                return true;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    private void priv_hgn() {
        if (this.autoTakeoff.getValue() && mc.player != null && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            if (mc.player.isOnGround()) {
                mc.player.jump();
            } else if (!mc.player.isGliding() && !mc.player.getAbilities().flying && mc.player.networkHandler != null) {
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            }
        }
    }

    private float priv_egn(ItemStack var1) {
        if (var1.isEmpty()) {
            return 0.0F;
        } else {
            float f = 0.0F;
            Registry registry = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
            Optional optional = registry.getEntry(Enchantments.PROTECTION.getValue());
            if (optional.isPresent()) {
                f += (float)EnchantmentHelper.getLevel((RegistryEntry)optional.get(), var1);
            }

            AttributeModifiersComponent attributemodifierscomponent = (AttributeModifiersComponent)var1.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
            if (attributemodifierscomponent != null) {
                for (Entry entry : attributemodifierscomponent.modifiers()) {
                    if (entry.attribute() == EntityAttributes.ARMOR || entry.attribute() == EntityAttributes.ARMOR_TOUGHNESS) {
                        f = (float)((double)f + entry.modifier().value());
                    }
                }
            }

            return f;
        }
    }

    @Subscribe
    public void onKey(KeyEvent var1) {
        if (mc.player != null && mc.world != null && mc.currentScreen == null) {
            int i = var1.getKey();
            if (i != -1) {
                if (this.swapChestKey.get() != -1 && i == this.swapChestKey.get()) {
                    this.priv_jgn();
                } else if (this.fireworkKey.get() != -1 && i == this.fireworkKey.get() && mc.player.isGliding()) {
                    this.priv_rgn();
                } else if (this.pearlKey.get() != -1 && i == this.pearlKey.get() && !mc.player.isOnGround() && this.modeOs == ElytraHelper.Mode_os.IDLE) {
                    this.priv_tgn();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag = false;
        this.priv_ign();
        this.modeOs = ElytraHelper.Mode_os.IDLE;
        this.intValue2 = -1;
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_os {
        IDLE,
        PREPARE,
        SWAP,
        THROW,
        RESTORE,
        COOLDOWN;
    }
}

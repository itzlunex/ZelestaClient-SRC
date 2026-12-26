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
    private static final float FLOAT_VALUE_36 = 20.0F;
    private static final int INT_VALUE_90 = 6;
    private static final double DOUBLE_VALUE_100 = 0.19999997F;
    private static final int INT_VALUE_91 = 15;
    private boolean flag115;
    private volatile boolean flag116;
    private int age3;
    private boolean flag117;
    private boolean isOnGround3;
    private boolean flag118;
    private boolean isPvp2 = false;
    private boolean flag119 = false;
    private long lastTime21 = 0L;
    private ElytraHelper.Mode_os idle3 = ElytraHelper.Mode_os.IDLE;
    private int intValue106 = -1;
    private int selectedSlot20 = -1;
    private final SimpleTimer simpleTimer6 = new SimpleTimer();

    public static ElytraHelper get() {
        return Modules.get(ElytraHelper.class);
    }

    public boolean isPvpJustEnded() {
        if (this.flag119 && System.currentTimeMillis() - this.lastTime21 < 3000L) {
            return true;
        } else {
            this.flag119 = false;
            return false;
        }
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (this.flag115
            && mc.player != null
            && !mc.player.isGliding()
            && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            moveInputEvent.setForward(0.0F);
            moveInputEvent.setStrafe(0.0F);
        }
    }

    public void clearPvpEnded() {
        this.flag119 = false;
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend()
            && this.flag115
            && !this.flag116
            && packetEvent.getPacket() instanceof GameMessageS2CPacket gameMessageS2CPacket
            && gameMessageS2CPacket.content().getString().contains("Эту команду могут писать только донатеры выше рангом")) {
            this.flag116 = true;
        }
    }

    private void releaseJump() {
        if (mc.player != null) {
            mc.options.jumpKey.setPressed(false);
        }
    }

    private void toggleChestplate() {
        boolean isOf = mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
        int i = isOf ? this.findBestChestplate() : this.findElytraSlot();
        if (i != -1) {
            if (this.swapByUse.getValue() && i < 9) {
                int selectedSlot = mc.player.getInventory().getSelectedSlot();
                mc.player.getInventory().setSelectedSlot(i);
                mc.interactionManager.syncSelectedSlot();
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                mc.player.getInventory().setSelectedSlot(selectedSlot);
                mc.interactionManager.syncSelectedSlot();
            } else {
                int j = i < 9 ? i + 36 : i;
                ArmorSwapUtil.swapIntoArmorHandler(j, 6);
            }

            if (!isOf && this.autoStart.getValue()) {
                this.flag115 = true;
                this.age3 = mc.player.age;
                this.flag116 = false;
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            boolean isPvp = ServerUtil.isPvp();
            if (this.isPvp2 && !isPvp) {
                this.flag119 = true;
                this.lastTime21 = System.currentTimeMillis();
            }

            this.isPvp2 = isPvp;
            if (this.autoPvpSwap.getValue()
                && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
                && (ServerUtil.isPvp() || this.isEnemyNearby())) {
                int bestChestplate = this.findBestChestplate();
                if (bestChestplate != -1) {
                    int j = bestChestplate < 9 ? bestChestplate + 36 : bestChestplate;
                    ArmorSwapUtil.swapIntoArmorHandler(j, 6);
                }
            }

            if (this.removeElytraOnLanding.getValue()) {
                if (mc.player.isGliding()) {
                    this.flag117 = true;
                } else if (this.flag117 && mc.player.isOnGround() && !this.isOnGround3) {
                    this.flag117 = false;
                    if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                        this.toggleChestplate();
                    }
                }
            }

            this.isOnGround3 = mc.player.isOnGround();
            if (this.idle3 != ElytraHelper.Mode_os.IDLE) {
                this.tickSwap();
            }

            this.tryEquipOnJoin();
            this.tickAutoTakeoff();
        }
    }

    private void findPearlOrElytra() {
        this.intValue106 = -1;

        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.ENDER_PEARL)) {
                this.intValue106 = i;
                break;
            }
        }

        if (this.intValue106 == -1) {
            mc.player.sendMessage(Text.literal("Pearl not found!").formatted(Formatting.RED), true);
        } else {
            this.selectedSlot20 = mc.player.getInventory().getSelectedSlot();
            this.simpleTimer6.reset();
            this.idle3 = ElytraHelper.Mode_os.PREPARE;
        }
    }

    private void tickElytraState() {
        boolean isGliding = mc.player.isGliding();
        boolean isOf = mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
        if (!isGliding && isOf) {
            mc.options.jumpKey.setPressed(mc.player.age % 2 == 0);
            if (!this.autoFirework.getValue()) {
                this.flag115 = false;
                this.releaseJump();
            }
        } else if (isGliding
            && this.autoFirework.getValue()
            && !mc.player.isTouchingWater()
            && !mc.player.isOnGround()
            && mc.player.age - this.age3 >= 2) {
            this.useFirework();
            this.flag115 = false;
            this.releaseJump();
        } else if (mc.player.age - this.age3 > 15) {
            this.flag115 = false;
            this.releaseJump();
        }
    }

    private void useFirework() {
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
                int selectedSlot = mc.player.getInventory().getSelectedSlot();
                if (this.fireworkSwapMode.is("Silent packet")) {
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
                    InventoryUtil.sendSequencedPacket(
                        var0 -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var0, mc.player.getYaw(), mc.player.getPitch())
                    );
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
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
                    mc.player.getInventory().setSelectedSlot(selectedSlot);
                    mc.interactionManager.syncSelectedSlot();
                }
            }
        }
    }

    private int findBestChestplate() {
        ItemStack equippedStack = mc.player.getEquippedStack(EquipmentSlot.CHEST);
        float f = equippedStack.isOf(Items.ELYTRA) ? -1.0F : this.armorScore(equippedStack);
        int i = -1;

        for (int j = 0; j < 36; j++) {
            ItemStack stack = mc.player.getInventory().getStack(j);
            if (!stack.isEmpty()
                && stack.contains(DataComponentTypes.EQUIPPABLE)
                && ((EquippableComponent)stack.get(DataComponentTypes.EQUIPPABLE)).slot() == EquipmentSlot.CHEST
                && !stack.isOf(Items.ELYTRA)) {
                float f1 = this.armorScore(stack);
                if (f1 > f) {
                    f = f1;
                    i = j;
                }
            }
        }

        return i;
    }

    private boolean isEnemyNearby() {
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player
                && player.isAlive()
                && !Client.get().friendManager().isFriend(player.getName().getString())
                && (double)mc.player.distanceTo(player) <= 5.0) {
                return true;
            }
        }

        return false;
    }

    private void tryEquipOnJoin() {
        if (this.flag115 && mc.player.age >= 5) {
            if (!this.startFlight()) {
                this.tickElytraState();
            }
        } else {
            this.flag115 = mc.player != null && this.flag115 && mc.player.age >= 5;
        }
    }

    private void tickSwap() {
        if (mc.interactionManager != null) {
            switch (this.idle3) {
                case PREPARE:
                    if (!this.simpleTimer6.hasTimePassed(50L)) {
                        return;
                    }

                    this.simpleTimer6.reset();
                    this.idle3 = ElytraHelper.Mode_os.SWAP;
                    break;
                case SWAP:
                    this.flag118 = false;
                    if (this.intValue106 < 9) {
                        mc.player.getInventory().setSelectedSlot(this.intValue106);
                        mc.interactionManager.syncSelectedSlot();
                        this.flag118 = true;
                    } else if (!mc.player.isSprinting()) {
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.intValue106, this.selectedSlot20, SlotActionType.SWAP, mc.player);
                        this.flag118 = true;
                    }

                    if (!this.flag118) {
                        this.idle3 = ElytraHelper.Mode_os.IDLE;
                        return;
                    }

                    if (!this.simpleTimer6.hasTimePassed(30L)) {
                        return;
                    }

                    this.simpleTimer6.reset();
                    this.idle3 = ElytraHelper.Mode_os.THROW;
                    break;
                case THROW:
                    if (this.flag118) {
                        InventoryUtil.interactItem(Hand.MAIN_HAND);
                    }

                    if (!this.simpleTimer6.hasTimePassed(30L)) {
                        return;
                    }

                    this.simpleTimer6.reset();
                    this.idle3 = ElytraHelper.Mode_os.RESTORE;
                    break;
                case RESTORE:
                    if (this.flag118) {
                        if (this.intValue106 < 9) {
                            mc.player.getInventory().setSelectedSlot(this.selectedSlot20);
                            mc.interactionManager.syncSelectedSlot();
                        } else if (mc.player.networkHandler != null) {
                            mc.interactionManager
                                .clickSlot(mc.player.playerScreenHandler.syncId, this.intValue106, this.selectedSlot20, SlotActionType.SWAP, mc.player);
                            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                        }
                    }

                    this.flag118 = false;
                    this.simpleTimer6.reset();
                    this.idle3 = ElytraHelper.Mode_os.COOLDOWN;
                    break;
                case COOLDOWN:
                    if (!this.simpleTimer6.hasTimePassed(70L)) {
                        return;
                    }

                    this.idle3 = ElytraHelper.Mode_os.IDLE;
            }
        }
    }

    private int findElytraSlot() {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.ELYTRA)) {
                return i;
            }
        }

        return -1;
    }

    private boolean startFlight() {
        if (this.useFlyCommand.getValue() && !this.flag116) {
            if (this.age3 + 1 == mc.player.age) {
                mc.player.networkHandler.sendChatCommand("fly");
            }

            boolean allowFlying = mc.player.getAbilities().allowFlying;
            if (allowFlying && this.age3 <= mc.player.age && mc.player.isOnGround()) {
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
                this.age3 = mc.player.age + 9;
            }

            if (allowFlying && !mc.player.isOnGround()) {
                mc.player.getAbilities().flying = true;
                mc.player.setVelocity(0.0, 0.0, 0.0);
                mc.player.sendAbilitiesUpdate();
                this.flag115 = false;
                return true;
            } else if (mc.player.age - this.age3 > 15
                || mc.player.age - this.age3 > 3 && !mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                this.flag115 = false;
                return true;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    private void tickAutoTakeoff() {
        if (this.autoTakeoff.getValue() && mc.player != null && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            if (mc.player.isOnGround()) {
                mc.player.jump();
            } else if (!mc.player.isGliding() && !mc.player.getAbilities().flying && mc.player.networkHandler != null) {
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            }
        }
    }

    private float armorScore(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0.0F;
        } else {
            float f = 0.0F;
            Registry orThrow = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
            Optional optional = orThrow.getEntry(Enchantments.PROTECTION.getValue());
            if (optional.isPresent()) {
                f += (float)EnchantmentHelper.getLevel((RegistryEntry)optional.get(), stack);
            }

            AttributeModifiersComponent attributeModifiersComponent = (AttributeModifiersComponent)stack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
            if (attributeModifiersComponent != null) {
                for (Entry entry : attributeModifiersComponent.modifiers()) {
                    if (entry.attribute() == EntityAttributes.ARMOR || entry.attribute() == EntityAttributes.ARMOR_TOUGHNESS) {
                        f = (float)((double)f + entry.modifier().value());
                    }
                }
            }

            return f;
        }
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (mc.player != null && mc.world != null && mc.currentScreen == null) {
            int i = keyEvent.getKey();
            if (i != -1) {
                if (this.swapChestKey.get() != -1 && i == this.swapChestKey.get()) {
                    this.toggleChestplate();
                } else if (this.fireworkKey.get() != -1 && i == this.fireworkKey.get() && mc.player.isGliding()) {
                    this.useFirework();
                } else if (this.pearlKey.get() != -1 && i == this.pearlKey.get() && !mc.player.isOnGround() && this.idle3 == ElytraHelper.Mode_os.IDLE) {
                    this.findPearlOrElytra();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag115 = false;
        this.releaseJump();
        this.idle3 = ElytraHelper.Mode_os.IDLE;
        this.intValue106 = -1;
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

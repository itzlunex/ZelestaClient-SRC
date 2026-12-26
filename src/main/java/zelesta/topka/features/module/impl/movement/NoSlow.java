package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Items;
import net.minecraft.item.consume.UseAction;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.network.SequencedPacketCreator;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.UseItemEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.LegacyTimer;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "No Slow",
    category = Category.MOVEMENT,
    desc = "No item-use slowdown"
)
@Environment(EnvType.CLIENT)
public class NoSlow extends Module {
    private static final int INT_VALUE_57 = 3;
    private static final double DOUBLE_VALUE_77 = 0.3;
    private static final double DOUBLE_VALUE_78 = 1.0;
    public ModeSetting type = new ModeSetting(this, "Mode", "Normal", "Grim", "Spooky", "FunTime", "RW")
        .alias("Vanilla", "Normal")
        .alias("Singleplayer", "Normal")
        .alias("MetaHvH", "Normal")
        .alias("NCP", "Normal")
        .alias("Input", "Normal")
        .alias("Grim V3", "Grim")
        .alias("Grim Click", "Grim")
        .alias("Grim Delay", "Grim")
        .alias("Grim Offhand", "Grim")
        .alias("Offhand", "Grim")
        .alias("Ticks", "Grim")
        .alias("HolyWorld", "Grim");
    private final BooleanSetting sneak = new BooleanSetting(this, "Sneak", true);
    private final BooleanSetting soulsand = new BooleanSetting(this, "Soulsand", true);
    private final BooleanSetting honey = new BooleanSetting(this, "Honey", true);
    private final LegacyTimer legacyTimer5 = new LegacyTimer();
    private boolean flag71;
    private boolean isSprinting;
    private boolean flag72;
    private int intValue57;
    private int intValue58;
    private int selectedSlot11 = -1;

    public static NoSlow get() {
        return Modules.get(NoSlow.class);
    }

    @Subscribe
    public void onSneakTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            EntityAttributeInstance attributeInstance = mc.player.getAttributeInstance(EntityAttributes.SNEAKING_SPEED);
            if (attributeInstance != null) {
                double d0 = this.sneak.getValue() && mc.player.isSneaking() ? 1.0 : 0.3;
                if (attributeInstance.getBaseValue() != d0) {
                    attributeInstance.setBaseValue(d0);
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.restoreAll();
    }

    public void sendSequencedPacket(SequencedPacketCreator sequencedPacketCreator) {
        if (mc.interactionManager != null && mc.world != null) {
            mc.interactionManager.sendSequencedPacket(mc.world, sequencedPacketCreator);
        }
    }

    @Subscribe
    public void onUpdate(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            if (mc.player.hurtTime == 10) {
                this.legacyTimer5.reset();
            }

            if (!mc.player.isUsingRiptide()) {
                if (mc.player.isUsingItem()) {
                    this.intValue57++;
                } else {
                    this.resetState();
                }
            }
        }
    }

    @Subscribe
    public void onMove(MoveEvent moveEvent) {
        if (mc.player != null && mc.world != null && (this.soulsand.getValue() || this.honey.getValue())) {
            BlockPos pos = mc.player.getBlockPos().down();
            BlockState blockState = mc.world.getBlockState(pos);
            boolean flagx = this.soulsand.getValue() && blockState.isOf(Blocks.SOUL_SAND)
                || this.honey.getValue()
                    && (
                        blockState.isOf(Blocks.HONEY_BLOCK)
                            || mc.world.getBlockState(mc.player.getBlockPos()).isOf(Blocks.HONEY_BLOCK)
                    );
            if (flagx) {
                Vec3d movement = moveEvent.getMovement();
                moveEvent.setMovement(new Vec3d(movement.x * 2.5, movement.y, movement.z * 2.5));
            }
        }
    }

    @Subscribe
    public void onSlow(UseItemEvent useItemEvent) {
        if (useItemEvent.getType() == 1
            && mc.player != null
            && mc.world != null
            && mc.player.isUsingItem()
            && !mc.player.isGliding()
            && !mc.player.hasVehicle()) {
            String type = this.type.getValue();
            switch (type) {
                case "Normal":
                    useItemEvent.cancel();
                    break;
                case "Grim":
                    this.tickGrim(useItemEvent);
                    break;
                case "Spooky":
                    this.tickSpooky(useItemEvent);
                    break;
                case "FunTime":
                    this.tickFunTime(useItemEvent);
                    break;
                case "RW":
                    this.tickRw(useItemEvent);
            }
        }
    }

    private void removeSlowdown() {
        if (mc.player != null) {
            EntityAttributeInstance attributeInstance = mc.player.getAttributeInstance(EntityAttributes.SNEAKING_SPEED);
            if (attributeInstance != null && attributeInstance.getBaseValue() != 0.3) {
                attributeInstance.setBaseValue(0.3);
            }
        }
    }

    private void resetState() {
        this.restoreSlot();
        this.intValue57 = 0;
        this.intValue58 = 0;
        this.flag71 = false;
        this.isSprinting = false;
        this.flag72 = false;
    }

    private void tickFunTime(UseItemEvent useItemEvent) {
        if (this.intValue57 > 0 && mc.player.getItemUseTime() > 1) {
            boolean flagx = mc.player.getMainHandStack().getItem() instanceof CrossbowItem || mc.player.getOffHandStack().getItem() instanceof CrossbowItem;
            if (flagx) {
                useItemEvent.cancel();
            } else {
                Block block = mc.world.getBlockState(mc.player.getBlockPos()).getBlock();
                if (mc.player.isOnGround() && (block == Blocks.SNOW || block instanceof CarpetBlock)) {
                    useItemEvent.cancel();
                }
            }
        }
    }

    private boolean canSprint() {
        return mc.player.input != null
            && mc.player.input.hasForwardMovement()
            && !mc.player.horizontalCollision
            && !mc.player.isSneaking()
            && !mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
            && (!mc.player.isTouchingWater() || mc.player.isSwimming())
            && (mc.player.getAbilities().allowFlying || mc.player.getHungerManager().getFoodLevel() > 6);
    }

    private void tickGrim(UseItemEvent useItemEvent) {
        if (!mc.options.sneakKey.isPressed() && !mc.player.isSneaking()) {
            int itemUseTime = mc.player.getItemUseTime();
            if (itemUseTime <= 1) {
                this.isSprinting = mc.player.isSprinting();
                this.flag72 = true;
                this.flag71 = false;
                if (this.isSprinting) {
                    mc.player.setSprinting(false);
                }
            } else if (itemUseTime == 2) {
                this.flag71 = false;
            } else {
                if (itemUseTime == 3 && this.flag72) {
                    this.flag72 = false;
                    if (this.isSprinting && this.canSprint()) {
                        mc.player.setSprinting(true);
                    }
                }

                if (itemUseTime < 3 || !this.isMoving()) {
                    this.flag71 = false;
                } else if (this.flag71) {
                    this.flag71 = false;
                } else {
                    this.flag71 = true;
                    useItemEvent.cancel();
                }
            }
        } else {
            this.flag71 = false;
        }
    }

    private void tickSpooky(UseItemEvent useItemEvent) {
        if (!this.isOtherHandUsable()) {
            this.intValue58++;
            if (this.intValue58 >= 2) {
                this.intValue58 = 0;
                if (this.canSprint()) {
                    mc.player.setSprinting(true);
                }

                useItemEvent.cancel();
            }
        }
    }

    private void tickRw(UseItemEvent useItemEvent) {
        if (mc.player.getActiveHand() == Hand.OFF_HAND) {
            int itemInHotBar = InventoryUtil.getItemInHotBar(Items.BOW);
            if (itemInHotBar != -1) {
                int selectedSlot = mc.player.getInventory().getSelectedSlot();
                if (itemInHotBar != selectedSlot && this.intValue57 == 1 && mc.player.networkHandler != null) {
                    this.selectedSlot11 = selectedSlot;
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(itemInHotBar));
                } else if (this.intValue57 > 1 && this.intValue57 < 5) {
                    this.interactItem(Hand.MAIN_HAND);
                } else if (this.intValue57 == 6) {
                    this.restoreSlot();
                }

                if (mc.player.isSwimming() || !this.legacyTimer5.hasTimeElapsed(2000L) || this.intValue57 > 1) {
                    if (this.canSprint()) {
                        mc.player.setSprinting(true);
                    }

                    useItemEvent.cancel();
                }
            }
        }
    }

    private boolean isMoving() {
        return mc.player.input != null && mc.player.input.getMovementInput().lengthSquared() > 1.0E-4F;
    }

    private boolean isOtherHandUsable() {
        if (mc.player.getActiveHand() != Hand.MAIN_HAND) {
            return false;
        } else {
            UseAction useAction = mc.player.getOffHandStack().getUseAction();
            return mc.player.getMainHandStack().getUseAction() == UseAction.BLOCK
                || useAction == UseAction.EAT
                || useAction == UseAction.DRINK;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.restoreAll();
    }

    private void restoreAll() {
        this.restoreSlot();
        this.removeSlowdown();
        this.resetState();
    }

    private void restoreSlot() {
        if (this.selectedSlot11 != -1) {
            if (mc.player != null && mc.player.networkHandler != null) {
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.selectedSlot11));
            }

            this.selectedSlot11 = -1;
        }
    }

    public void interactItem(Hand mainHand) {
        this.sendSequencedPacket(var1xx -> new PlayerInteractItemC2SPacket(mainHand, var1xx, mc.player.getYaw(), mc.player.getPitch()));
    }
}

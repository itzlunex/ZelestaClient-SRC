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
    private static final int INT_VALUE = 3;
    private static final double DOUBLE_VALUE = 0.3;
    private static final double DOUBLE_VALUE_2 = 1.0;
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
    private final LegacyTimer legacyTimer = new LegacyTimer();
    private boolean flag;
    private boolean flag2;
    private boolean flag3;
    private int intValue;
    private int intValue2;
    private int intValue3 = -1;

    public static NoSlow get() {
        return Modules.get(NoSlow.class);
    }

    @Subscribe
    public void onSneakTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            EntityAttributeInstance entityattributeinstance = mc.player.getAttributeInstance(EntityAttributes.SNEAKING_SPEED);
            if (entityattributeinstance != null) {
                double d0 = this.sneak.getValue() && mc.player.isSneaking() ? 1.0 : 0.3;
                if (entityattributeinstance.getBaseValue() != d0) {
                    entityattributeinstance.setBaseValue(d0);
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_zfn();
    }

    public void sendSequencedPacket(SequencedPacketCreator var1) {
        if (mc.interactionManager != null && mc.world != null) {
            mc.interactionManager.sendSequencedPacket(mc.world, var1);
        }
    }

    @Subscribe
    public void onUpdate(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (mc.player.hurtTime == 10) {
                this.legacyTimer.reset();
            }

            if (!mc.player.isUsingRiptide()) {
                if (mc.player.isUsingItem()) {
                    this.intValue++;
                } else {
                    this.priv_sfn();
                }
            }
        }
    }

    @Subscribe
    public void onMove(MoveEvent var1) {
        if (mc.player != null && mc.world != null && (this.soulsand.getValue() || this.honey.getValue())) {
            BlockPos blockpos = mc.player.getBlockPos().down();
            BlockState blockstate = mc.world.getBlockState(blockpos);
            boolean flagx = this.soulsand.getValue() && blockstate.isOf(Blocks.SOUL_SAND)
                || this.honey.getValue()
                    && (
                        blockstate.isOf(Blocks.HONEY_BLOCK)
                            || mc.world.getBlockState(mc.player.getBlockPos()).isOf(Blocks.HONEY_BLOCK)
                    );
            if (flagx) {
                Vec3d vec3d = var1.getMovement();
                var1.setMovement(new Vec3d(vec3d.x * 2.5, vec3d.y, vec3d.z * 2.5));
            }
        }
    }

    @Subscribe
    public void onSlow(UseItemEvent var1) {
        if (var1.getType() == 1
            && mc.player != null
            && mc.world != null
            && mc.player.isUsingItem()
            && !mc.player.isGliding()
            && !mc.player.hasVehicle()) {
            String s = this.type.getValue();
            switch (s) {
                case "Normal":
                    var1.cancel();
                    break;
                case "Grim":
                    this.priv_ifn(var1);
                    break;
                case "Spooky":
                    this.priv_ufn(var1);
                    break;
                case "FunTime":
                    this.priv_ofn(var1);
                    break;
                case "RW":
                    this.priv_gfn(var1);
            }
        }
    }

    private void priv_xfn() {
        if (mc.player != null) {
            EntityAttributeInstance entityattributeinstance = mc.player.getAttributeInstance(EntityAttributes.SNEAKING_SPEED);
            if (entityattributeinstance != null && entityattributeinstance.getBaseValue() != 0.3) {
                entityattributeinstance.setBaseValue(0.3);
            }
        }
    }

    private void priv_sfn() {
        this.priv_efn();
        this.intValue = 0;
        this.intValue2 = 0;
        this.flag = false;
        this.flag2 = false;
        this.flag3 = false;
    }

    private void priv_ofn(UseItemEvent var1) {
        if (this.intValue > 0 && mc.player.getItemUseTime() > 1) {
            boolean flagx = mc.player.getMainHandStack().getItem() instanceof CrossbowItem || mc.player.getOffHandStack().getItem() instanceof CrossbowItem;
            if (flagx) {
                var1.cancel();
            } else {
                Block block = mc.world.getBlockState(mc.player.getBlockPos()).getBlock();
                if (mc.player.isOnGround() && (block == Blocks.SNOW || block instanceof CarpetBlock)) {
                    var1.cancel();
                }
            }
        }
    }

    private boolean priv_pfn() {
        return mc.player.input != null
            && mc.player.input.hasForwardMovement()
            && !mc.player.horizontalCollision
            && !mc.player.isSneaking()
            && !mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
            && (!mc.player.isTouchingWater() || mc.player.isSwimming())
            && (mc.player.getAbilities().allowFlying || mc.player.getHungerManager().getFoodLevel() > 6);
    }

    private void priv_ifn(UseItemEvent var1) {
        if (!mc.options.sneakKey.isPressed() && !mc.player.isSneaking()) {
            int i = mc.player.getItemUseTime();
            if (i <= 1) {
                this.flag2 = mc.player.isSprinting();
                this.flag3 = true;
                this.flag = false;
                if (this.flag2) {
                    mc.player.setSprinting(false);
                }
            } else if (i == 2) {
                this.flag = false;
            } else {
                if (i == 3 && this.flag3) {
                    this.flag3 = false;
                    if (this.flag2 && this.priv_pfn()) {
                        mc.player.setSprinting(true);
                    }
                }

                if (i < 3 || !this.priv_ffn()) {
                    this.flag = false;
                } else if (this.flag) {
                    this.flag = false;
                } else {
                    this.flag = true;
                    var1.cancel();
                }
            }
        } else {
            this.flag = false;
        }
    }

    private void priv_ufn(UseItemEvent var1) {
        if (!this.priv_vfn()) {
            this.intValue2++;
            if (this.intValue2 >= 2) {
                this.intValue2 = 0;
                if (this.priv_pfn()) {
                    mc.player.setSprinting(true);
                }

                var1.cancel();
            }
        }
    }

    private void priv_gfn(UseItemEvent var1) {
        if (mc.player.getActiveHand() == Hand.OFF_HAND) {
            int i = InventoryUtil.getItemInHotBar(Items.BOW);
            if (i != -1) {
                int j = mc.player.getInventory().getSelectedSlot();
                if (i != j && this.intValue == 1 && mc.player.networkHandler != null) {
                    this.intValue3 = j;
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
                } else if (this.intValue > 1 && this.intValue < 5) {
                    this.interactItem(Hand.MAIN_HAND);
                } else if (this.intValue == 6) {
                    this.priv_efn();
                }

                if (mc.player.isSwimming() || !this.legacyTimer.hasTimeElapsed(2000L) || this.intValue > 1) {
                    if (this.priv_pfn()) {
                        mc.player.setSprinting(true);
                    }

                    var1.cancel();
                }
            }
        }
    }

    private boolean priv_ffn() {
        return mc.player.input != null && mc.player.input.getMovementInput().lengthSquared() > 1.0E-4F;
    }

    private boolean priv_vfn() {
        if (mc.player.getActiveHand() != Hand.MAIN_HAND) {
            return false;
        } else {
            UseAction useaction = mc.player.getOffHandStack().getUseAction();
            return mc.player.getMainHandStack().getUseAction() == UseAction.BLOCK
                || useaction == UseAction.EAT
                || useaction == UseAction.DRINK;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_zfn();
    }

    private void priv_zfn() {
        this.priv_efn();
        this.priv_xfn();
        this.priv_sfn();
    }

    private void priv_efn() {
        if (this.intValue3 != -1) {
            if (mc.player != null && mc.player.networkHandler != null) {
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.intValue3));
            }

            this.intValue3 = -1;
        }
    }

    public void interactItem(Hand var1) {
        this.sendSequencedPacket(var1xx -> new PlayerInteractItemC2SPacket(var1, var1xx, mc.player.getYaw(), mc.player.getPitch()));
    }
}

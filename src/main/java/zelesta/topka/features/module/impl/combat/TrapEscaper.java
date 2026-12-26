package zelesta.topka.features.module.impl.combat;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.block.LeverBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Direction.Type;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.other.CooldownTimer;

@ModuleInfo(
    name = "TrapEscaper",
    desc = "Escapes block traps",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class TrapEscaper extends Module {
    public final NumberSetting range = new NumberSetting(this, "Range", 4.5F, 1.0F, 6.0F, 0.1F);
    public final BooleanSetting throughWalls = new BooleanSetting(this, "Through Walls", false);
    public final BooleanSetting returnToSlot = new BooleanSetting(this, "Return To Slot", true);
    public final BooleanSetting breakMinecarts = new BooleanSetting(this, "Break Minecarts", true);
    public final BooleanSetting breakArmorStands = new BooleanSetting(this, "Break ArmorStands", true);
    public final BooleanSetting swordForMinecart = new BooleanSetting(this, "Sword For Minecart", true);
    public final BooleanSetting autoObsidian = new BooleanSetting(this, "Auto Obsidian", false);
    public final NumberSetting delay = new NumberSetting(this, "Delay", 0.0F, 0.0F, 500.0F, 10.0F);
    public final BooleanSetting waterLever = new BooleanSetting(this, "Water Lever", true);
    private final CooldownTimer cooldownTimer = new CooldownTimer();
    private int intValue = -1;
    private BlockPos blockPos;

    public static TrapEscaper get() {
        return Modules.get(TrapEscaper.class);
    }

    private void priv_dea() {
        if (this.returnToSlot.getValue() && this.intValue != -1 && mc.player != null) {
            mc.player.getInventory().setSelectedSlot(this.intValue);
            mc.interactionManager.syncSelectedSlot();
        }

        this.intValue = -1;
    }

    private void priv_cea() {
        for (int i = 0; i < 9; i++) {
            ItemStack itemstack = mc.player.getInventory().getStack(i);
            if (itemstack.isIn(ItemTags.SWORDS)) {
                this.priv_kea(i);
                return;
            }
        }
    }

    private boolean priv_tea() {
        BlockPos blockpos = mc.player.getBlockPos();
        if (this.waterLever.getValue()) {
            for (BlockPos blockpos1 : BlockPos.iterate(blockpos.add(-2, -1, -2), blockpos.add(2, 2, 2))) {
                BlockState blockstate = mc.world.getBlockState(blockpos1);
                if (blockstate.getBlock() instanceof LeverBlock) {
                    BlockHitResult blockhitresult = new BlockHitResult(Vec3d.ofCenter(blockpos1), Direction.UP, blockpos1, false);
                    mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockhitresult);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    return true;
                }
            }
        }

        ArrayList<BlockPos> arraylist = new ArrayList<>();
        arraylist.add(blockpos);
        arraylist.add(blockpos.up());

        for (Direction direction : Type.HORIZONTAL) {
            arraylist.add(blockpos.offset(direction));
        }

        for (BlockPos blockpos3 : arraylist) {
            BlockState blockstate1 = mc.world.getBlockState(blockpos3);
            if (blockstate1.isOf(Blocks.COBWEB)
                || blockstate1.isOf(Blocks.ANVIL)
                || blockstate1.isOf(Blocks.CHIPPED_ANVIL)
                || blockstate1.isOf(Blocks.DAMAGED_ANVIL)) {
                this.priv_jea(blockstate1);
                mc.interactionManager.attackBlock(blockpos3, Direction.UP);
                mc.interactionManager.updateBlockBreakingProgress(blockpos3, Direction.UP);
                mc.player.swingHand(Hand.MAIN_HAND);
                this.blockPos = blockpos3;
                return true;
            }
        }

        if (this.autoObsidian.getValue()) {
            BlockPos blockpos2 = blockpos.up(2);
            if (mc.world.getBlockState(blockpos2).isAir()) {
                int i = this.priv_hea();
                if (i != -1) {
                    this.priv_kea(i);
                    BlockHitResult blockhitresult1 = new BlockHitResult(Vec3d.ofCenter(blockpos2), Direction.UP, blockpos2, false);
                    mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockhitresult1);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    return true;
                }
            }
        }

        return false;
    }

    private void priv_jea(BlockState var1) {
        int i = -1;
        float f = 1.0F;

        for (int j = 0; j < 9; j++) {
            ItemStack itemstack = mc.player.getInventory().getStack(j);
            float f1 = itemstack.getMiningSpeedMultiplier(var1);
            if (f1 > f) {
                f = f1;
                i = j;
            }
        }

        if (i != -1) {
            this.priv_kea(i);
        }
    }

    private int priv_hea() {
        for (int i = 0; i < 9; i++) {
            ItemStack itemstack = mc.player.getInventory().getStack(i);
            if (itemstack.getItem() instanceof BlockItem blockitem
                && (blockitem.getBlock() == Blocks.OBSIDIAN || blockitem.getBlock() == Blocks.CRYING_OBSIDIAN)) {
                return i;
            }
        }

        return -1;
    }

    private void priv_kea(int var1) {
        if (this.intValue == -1) {
            this.intValue = mc.player.getInventory().getSelectedSlot();
        }

        mc.player.getInventory().setSelectedSlot(var1);
        mc.interactionManager.syncSelectedSlot();
    }

    private boolean priv_bea() {
        double d0 = (double)(this.range.getValue() * this.range.getValue());
        Box box = mc.player.getBoundingBox().expand((double)this.range.getValue().floatValue());

        for (Entity entity : mc.world.getOtherEntities(mc.player, box)) {
            if (!(mc.player.squaredDistanceTo(entity) > d0) && (this.throughWalls.getValue() || mc.player.canSee(entity))) {
                boolean flag = entity instanceof AbstractMinecartEntity;
                boolean flag1 = entity instanceof ArmorStandEntity;
                boolean flag2 = entity instanceof ItemFrameEntity || entity instanceof PaintingEntity;
                if (flag && this.breakMinecarts.getValue() || flag1 && this.breakArmorStands.getValue() || flag2) {
                    if (flag && this.swordForMinecart.getValue()) {
                        this.priv_cea();
                    }

                    mc.interactionManager.attackEntity(mc.player, entity);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    return true;
                }
            }
        }

        return false;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null && this.cooldownTimer.finished((double)this.delay.getValue().longValue())) {
            if (this.priv_bea()) {
                this.cooldownTimer.reset();
            } else if (this.priv_tea()) {
                this.cooldownTimer.reset();
            } else {
                this.priv_dea();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_dea();
        this.blockPos = null;
    }
}

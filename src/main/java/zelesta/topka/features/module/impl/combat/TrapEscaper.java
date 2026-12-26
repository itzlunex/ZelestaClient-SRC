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
    private final CooldownTimer cooldownTimer10 = new CooldownTimer();
    private int selectedSlot10 = -1;
    private BlockPos blockPos7;

    public static TrapEscaper get() {
        return Modules.get(TrapEscaper.class);
    }

    private void restoreSlot() {
        if (this.returnToSlot.getValue() && this.selectedSlot10 != -1 && mc.player != null) {
            mc.player.getInventory().setSelectedSlot(this.selectedSlot10);
            mc.interactionManager.syncSelectedSlot();
        }

        this.selectedSlot10 = -1;
    }

    private void selectSword() {
        for (int blockSlot = 0; blockSlot < 9; blockSlot++) {
            ItemStack stack = mc.player.getInventory().getStack(blockSlot);
            if (stack.isIn(ItemTags.SWORDS)) {
                this.selectSlot(blockSlot);
                return;
            }
        }
    }

    private boolean escapeTrap() {
        BlockPos blockPos = mc.player.getBlockPos();
        if (this.waterLever.getValue()) {
            for (BlockPos pos : BlockPos.iterate(blockPos.add(-2, -1, -2), blockPos.add(2, 2, 2))) {
                BlockState blockState = mc.world.getBlockState(pos);
                if (blockState.getBlock() instanceof LeverBlock) {
                    BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false);
                    mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    return true;
                }
            }
        }

        ArrayList<BlockPos> list = new ArrayList<>();
        list.add(blockPos);
        list.add(blockPos.up());

        for (Direction direction : Type.HORIZONTAL) {
            list.add(blockPos.offset(direction));
        }

        for (BlockPos pos : list) {
            BlockState blockState = mc.world.getBlockState(pos);
            if (blockState.isOf(Blocks.COBWEB)
                || blockState.isOf(Blocks.ANVIL)
                || blockState.isOf(Blocks.CHIPPED_ANVIL)
                || blockState.isOf(Blocks.DAMAGED_ANVIL)) {
                this.selectBestTool(blockState);
                mc.interactionManager.attackBlock(pos, Direction.UP);
                mc.interactionManager.updateBlockBreakingProgress(pos, Direction.UP);
                mc.player.swingHand(Hand.MAIN_HAND);
                this.blockPos7 = pos;
                return true;
            }
        }

        if (this.autoObsidian.getValue()) {
            BlockPos pos = blockPos.up(2);
            if (mc.world.getBlockState(pos).isAir()) {
                int blockSlot = this.findBlockSlot();
                if (blockSlot != -1) {
                    this.selectSlot(blockSlot);
                    BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false);
                    mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    return true;
                }
            }
        }

        return false;
    }

    private void selectBestTool(BlockState blockState) {
        int blockSlot = -1;
        float miningSpeedMultiplier = 1.0F;

        for (int blockSlot2 = 0; blockSlot2 < 9; blockSlot2++) {
            ItemStack stack = mc.player.getInventory().getStack(blockSlot2);
            float miningSpeedMultiplier2 = stack.getMiningSpeedMultiplier(blockState);
            if (miningSpeedMultiplier2 > miningSpeedMultiplier) {
                miningSpeedMultiplier = miningSpeedMultiplier2;
                blockSlot = blockSlot2;
            }
        }

        if (blockSlot != -1) {
            this.selectSlot(blockSlot);
        }
    }

    private int findBlockSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof BlockItem blockItem
                && (blockItem.getBlock() == Blocks.OBSIDIAN || blockItem.getBlock() == Blocks.CRYING_OBSIDIAN)) {
                return i;
            }
        }

        return -1;
    }

    private void selectSlot(int blockSlot) {
        if (this.selectedSlot10 == -1) {
            this.selectedSlot10 = mc.player.getInventory().getSelectedSlot();
        }

        mc.player.getInventory().setSelectedSlot(blockSlot);
        mc.interactionManager.syncSelectedSlot();
    }

    private boolean attackBreakable() {
        double d0 = (double)(this.range.getValue() * this.range.getValue());
        Box box = mc.player.getBoundingBox().expand((double)this.range.getValue().floatValue());

        for (Entity otherEntity : mc.world.getOtherEntities(mc.player, box)) {
            if (!(mc.player.squaredDistanceTo(otherEntity) > d0) && (this.throughWalls.getValue() || mc.player.canSee(otherEntity))) {
                boolean flag = otherEntity instanceof AbstractMinecartEntity;
                boolean flag1 = otherEntity instanceof ArmorStandEntity;
                boolean flag2 = otherEntity instanceof ItemFrameEntity || otherEntity instanceof PaintingEntity;
                if (flag && this.breakMinecarts.getValue() || flag1 && this.breakArmorStands.getValue() || flag2) {
                    if (flag && this.swordForMinecart.getValue()) {
                        this.selectSword();
                    }

                    mc.interactionManager.attackEntity(mc.player, otherEntity);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    return true;
                }
            }
        }

        return false;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null && this.cooldownTimer10.finished((double)this.delay.getValue().longValue())) {
            if (this.attackBreakable()) {
                this.cooldownTimer10.reset();
            } else if (this.escapeTrap()) {
                this.cooldownTimer10.reset();
            } else {
                this.restoreSlot();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.restoreSlot();
        this.blockPos7 = null;
    }
}

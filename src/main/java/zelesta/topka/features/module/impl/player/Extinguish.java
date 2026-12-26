package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.block.AbstractFireBlock;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.InteractItemAccess;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "Extinguish",
    category = Category.PLAYER,
    desc = "Puts out fire with a water bucket"
)
@Environment(EnvType.CLIENT)
public class Extinguish extends Module {
    private static final int INT_VALUE_92 = 2;
    private static final int INT_VALUE_93 = 20;
    private static final int INT_VALUE_94 = 10;
    private BlockPos blockPos8;
    private int selectedSlot21 = -1;
    private int intValue107;
    private int intValue108;

    public static Extinguish get() {
        return Modules.get(Extinguish.class);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || !mc.player.isAlive()) {
            this.resetState();
        } else if (this.blockPos8 != null) {
            this.tickWaterPickup();
        } else if (this.intValue108 > 0) {
            this.intValue108--;
        } else if (this.tryPlaceWater()) {
            BlockPos blockPos = mc.player.getBlockPos();
            if (mc.world.getBlockState(blockPos).getBlock() instanceof AbstractFireBlock) {
                mc.interactionManager.attackBlock(blockPos, Direction.UP);
                mc.player.swingHand(Hand.MAIN_HAND);
            } else {
                this.placeWater();
            }
        }
    }

    private void restoreSlot() {
        if (this.selectedSlot21 != -1 && mc.player != null && mc.interactionManager != null) {
            this.selectSlot(this.selectedSlot21);
        }

        this.selectedSlot21 = -1;
    }

    private boolean tryPlaceWater() {
        if (!mc.player.isOnFire() || !mc.player.isOnGround()) {
            return false;
        } else if (mc.player.hasStatusEffect(StatusEffects.FIRE_RESISTANCE)) {
            return false;
        } else if (InventoryUtil.getItemInHotBar(Items.WATER_BUCKET) == -1) {
            return false;
        } else if (mc.player.isTouchingWaterOrRain() || mc.player.isInLava()) {
            return false;
        } else if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) {
            return false;
        } else {
            BlockPos blockPos = mc.player.getBlockPos();
            return mc.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.WATER_EVAPORATES_GAMEPLAY, blockPos)
                ? false
                : mc.world.getBlockState(blockPos).isReplaceable()
                    && mc.world.getBlockState(blockPos.down()).isSideSolidFullSquare(mc.world, blockPos.down(), Direction.UP);
        }
    }

    private void placeWater() {
        int itemInHotBar = InventoryUtil.getItemInHotBar(Items.WATER_BUCKET);
        this.selectedSlot21 = mc.player.getInventory().getSelectedSlot();
        this.selectSlot(itemInHotBar);
        this.blockPos8 = mc.player.getBlockPos();
        this.intValue107 = 0;
        this.useBucketWithRotation(new Rotation(mc.player.getYaw(), 90.0F));
    }

    private void useBucketWithRotation(Rotation wallRotation) {
        float yaw = mc.player.getYaw();
        float pitch = mc.player.getPitch();
        mc.player.setYaw(wallRotation.yaw);
        mc.player.setPitch(wallRotation.pitch);
        ((InteractItemAccess)mc.interactionManager).zelesta$interactItemWithRotation(mc.player, Hand.MAIN_HAND, wallRotation);
        mc.player.swingHand(Hand.MAIN_HAND);
        mc.player.setYaw(yaw);
        mc.player.setPitch(pitch);
    }

    private static boolean isWaterSource(BlockPos blockPos) {
        return mc.world.getFluidState(blockPos).isStill() && mc.world.getFluidState(blockPos).isIn(FluidTags.WATER);
    }

    private void resetState() {
        this.blockPos8 = null;
        this.selectedSlot21 = -1;
        this.intValue107 = 0;
        this.intValue108 = 0;
    }

    private void tickWaterPickup() {
        this.intValue107++;
        if (this.intValue107 >= 2) {
            if (!isWaterSource(this.blockPos8) && isWaterSource(this.blockPos8.up())) {
                this.blockPos8 = this.blockPos8.up();
            }

            boolean flag = mc.player.getMainHandStack().isOf(Items.BUCKET)
                && isWaterSource(this.blockPos8)
                && mc.player.getEyePos().isInRange(Vec3d.ofCenter(this.blockPos8), mc.player.getBlockInteractionRange());
            if (flag || this.intValue107 >= 20) {
                if (flag) {
                    this.useBucketWithRotation(Rotation.between(mc.player.getEyePos(), Vec3d.ofCenter(this.blockPos8)));
                }

                this.restoreSlot();
                this.blockPos8 = null;
                this.intValue108 = 10;
            }
        }
    }

    private void selectSlot(int selectedSlot) {
        mc.player.getInventory().setSelectedSlot(selectedSlot);
        mc.interactionManager.syncSelectedSlot();
    }

    @Override
    public void onDisable() {
        this.restoreSlot();
        this.resetState();
    }
}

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
    private static final int INT_VALUE = 2;
    private static final int INT_VALUE_2 = 20;
    private static final int INT_VALUE_3 = 10;
    private BlockPos blockPos;
    private int intValue = -1;
    private int intValue2;
    private int intValue3;

    public static Extinguish get() {
        return Modules.get(Extinguish.class);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_bgo();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || !mc.player.isAlive()) {
            this.priv_bgo();
        } else if (this.blockPos != null) {
            this.priv_ngn();
        } else if (this.intValue3 > 0) {
            this.intValue3--;
        } else if (this.priv_lgn()) {
            BlockPos blockpos = mc.player.getBlockPos();
            if (mc.world.getBlockState(blockpos).getBlock() instanceof AbstractFireBlock) {
                mc.interactionManager.attackBlock(blockpos, Direction.UP);
                mc.player.swingHand(Hand.MAIN_HAND);
            } else {
                this.priv_mgn();
            }
        }
    }

    private void priv_ago() {
        if (this.intValue != -1 && mc.player != null && mc.interactionManager != null) {
            this.priv_bbgn(this.intValue);
        }

        this.intValue = -1;
    }

    private boolean priv_lgn() {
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
            BlockPos blockpos = mc.player.getBlockPos();
            return mc.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.WATER_EVAPORATES_GAMEPLAY, blockpos)
                ? false
                : mc.world.getBlockState(blockpos).isReplaceable()
                    && mc.world.getBlockState(blockpos.down()).isSideSolidFullSquare(mc.world, blockpos.down(), Direction.UP);
        }
    }

    private void priv_mgn() {
        int i = InventoryUtil.getItemInHotBar(Items.WATER_BUCKET);
        this.intValue = mc.player.getInventory().getSelectedSlot();
        this.priv_bbgn(i);
        this.blockPos = mc.player.getBlockPos();
        this.intValue2 = 0;
        this.priv_aagn(new Rotation(mc.player.getYaw(), 90.0F));
    }

    private void priv_aagn(Rotation var1) {
        float f = mc.player.getYaw();
        float f1 = mc.player.getPitch();
        mc.player.setYaw(var1.yaw);
        mc.player.setPitch(var1.pitch);
        ((InteractItemAccess)mc.interactionManager).zelesta$interactItemWithRotation(mc.player, Hand.MAIN_HAND, var1);
        mc.player.swingHand(Hand.MAIN_HAND);
        mc.player.setYaw(f);
        mc.player.setPitch(f1);
    }

    private static boolean priv_ygn(BlockPos var0) {
        return mc.world.getFluidState(var0).isStill() && mc.world.getFluidState(var0).isIn(FluidTags.WATER);
    }

    private void priv_bgo() {
        this.blockPos = null;
        this.intValue = -1;
        this.intValue2 = 0;
        this.intValue3 = 0;
    }

    private void priv_ngn() {
        this.intValue2++;
        if (this.intValue2 >= 2) {
            if (!priv_ygn(this.blockPos) && priv_ygn(this.blockPos.up())) {
                this.blockPos = this.blockPos.up();
            }

            boolean flag = mc.player.getMainHandStack().isOf(Items.BUCKET)
                && priv_ygn(this.blockPos)
                && mc.player.getEyePos().isInRange(Vec3d.ofCenter(this.blockPos), mc.player.getBlockInteractionRange());
            if (flag || this.intValue2 >= 20) {
                if (flag) {
                    this.priv_aagn(Rotation.between(mc.player.getEyePos(), Vec3d.ofCenter(this.blockPos)));
                }

                this.priv_ago();
                this.blockPos = null;
                this.intValue3 = 10;
            }
        }
    }

    private void priv_bbgn(int var1) {
        mc.player.getInventory().setSelectedSlot(var1);
        mc.interactionManager.syncSelectedSlot();
    }

    @Override
    public void onDisable() {
        this.priv_ago();
        this.priv_bgo();
    }
}

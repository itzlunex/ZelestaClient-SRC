package zelesta.topka.features.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "Water Steal",
    category = Category.OTHER,
    desc = "Collects nearby water"
)
@Environment(EnvType.CLIENT)
public class WaterSteal extends Module {
    private final NumberSetting range = new NumberSetting(this, "Range", 5.0F, 1.0F, 6.0F, 0.5F);
    private final NumberSetting delay = new NumberSetting(this, "Delay", 200.0F, 50.0F, 1000.0F, 25.0F);
    private final BooleanSetting retrieve = new BooleanSetting(this, "Retrieve", true);
    private final NumberSetting retrieveDelay = new NumberSetting(this, "Retrieve delay", 400.0F, 100.0F, 2000.0F, 50.0F).setVisible(this.retrieve::getValue);
    private boolean flag;
    private long longValue;
    private long longValue2;
    private BlockPos blockPos;
    private int intValue = -1;
    private long longValue3 = 0L;

    public static WaterSteal get() {
        return Modules.get(WaterSteal.class);
    }

    private void priv_fna(BlockPos var1) {
        if (mc.player.networkHandler != null) {
            int i = InventoryUtil.getItemInHotBar(Items.WATER_BUCKET);
            if (i != -1) {
                Vec3d vec3d = mc.player.getEyePos();
                Vec3d vec3d1 = Vec3d.ofCenter(var1);
                Vec3d vec3d2 = vec3d1.subtract(vec3d);
                float f = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(vec3d2.z, vec3d2.x)) - 90.0);
                float f1 = (float)MathHelper.clamp(
                    -Math.toDegrees(Math.atan2(vec3d2.y, Math.hypot(vec3d2.x, vec3d2.z))), -89.5, 89.5
                );
                float f2 = mc.player.getYaw();
                float f3 = mc.player.getPitch();
                mc.player.networkHandler.sendPacket(new LookAndOnGround(f, f1, mc.player.isOnGround(), mc.player.horizontalCollision));
                int j = mc.player.getInventory().getSelectedSlot();
                if (j != i) {
                    this.intValue = j;
                    this.longValue3 = System.currentTimeMillis() + 100L;
                    mc.player.getInventory().setSelectedSlot(i);
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
                }

                mc.player.setYaw(f);
                mc.player.setPitch(f1);
                BlockHitResult blockhitresult = new BlockHitResult(vec3d1, Direction.UP, var1, false);
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockhitresult);
                mc.player.swingHand(Hand.MAIN_HAND);
                mc.player.setYaw(f2);
                mc.player.setPitch(f3);
                mc.player.networkHandler.sendPacket(new LookAndOnGround(f2, f3, mc.player.isOnGround(), mc.player.horizontalCollision));
            }
        }
    }

    private boolean priv_gna(BlockPos var1, int var2) {
        if (mc.player.networkHandler == null) {
            return false;
        } else {
            Vec3d vec3d = mc.player.getEyePos();
            Vec3d vec3d1 = Vec3d.ofCenter(var1);
            Vec3d vec3d2 = vec3d1.subtract(vec3d);
            float f = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(vec3d2.z, vec3d2.x)) - 90.0);
            float f1 = (float)MathHelper.clamp(
                -Math.toDegrees(Math.atan2(vec3d2.y, Math.hypot(vec3d2.x, vec3d2.z))), -89.5, 89.5
            );
            float f2 = mc.player.getYaw();
            float f3 = mc.player.getPitch();
            mc.player.networkHandler.sendPacket(new LookAndOnGround(f, f1, mc.player.isOnGround(), mc.player.horizontalCollision));
            int i = mc.player.getInventory().getSelectedSlot();
            if (i != var2) {
                this.intValue = i;
                this.longValue3 = System.currentTimeMillis() + 100L;
                mc.player.getInventory().setSelectedSlot(var2);
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(var2));
            }

            mc.player.setYaw(f);
            mc.player.setPitch(f1);
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.setYaw(f2);
            mc.player.setPitch(f3);
            mc.player.networkHandler.sendPacket(new LookAndOnGround(f2, f3, mc.player.isOnGround(), mc.player.horizontalCollision));
            return true;
        }
    }

    private void priv_ona() {
        this.flag = false;
        this.blockPos = null;
        this.intValue = -1;
        this.longValue = 0L;
        this.longValue2 = 0L;
        this.longValue3 = 0L;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_ona();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null && mc.player.networkHandler != null) {
            long i = System.currentTimeMillis();
            if (this.intValue == -1) {
                if (this.flag && this.retrieve.getValue() && this.blockPos != null) {
                    if (i - this.longValue >= this.retrieveDelay.getValue().longValue()) {
                        this.flag = false;
                        this.priv_fna(this.blockPos);
                        this.blockPos = null;
                    }
                } else if (i - this.longValue2 >= this.delay.getValue().longValue()) {
                    int j = InventoryUtil.getItemInHotBar(Items.BUCKET);
                    if (j != -1) {
                        BlockPos blockpos = mc.player.getBlockPos();
                        int k = (int)Math.ceil((double)this.range.getValue().floatValue());
                        double d0 = (double)this.range.getValue().floatValue() * (double)this.range.getValue().floatValue();
                        Vec3d vec3d = mc.player.getEyePos();

                        for (BlockPos blockpos1 : BlockPos.iterate(blockpos.add(-k, -k, -k), blockpos.add(k, k, k))) {
                            if (!(vec3d.squaredDistanceTo(Vec3d.ofCenter(blockpos1)) > d0)) {
                                FluidState fluidstate = mc.world.getFluidState(blockpos1);
                                if (fluidstate.isStill() && fluidstate.isIn(FluidTags.WATER) && this.priv_gna(blockpos1, j)) {
                                    this.longValue2 = i;
                                    if (this.retrieve.getValue()) {
                                        this.flag = true;
                                        this.longValue = i;
                                        this.blockPos = blockpos1.toImmutable();
                                    }

                                    return;
                                }
                            }
                        }
                    }
                }
            } else if (i >= this.longValue3
                || mc.player.getMainHandStack().isOf(Items.WATER_BUCKET)
                || this.flag && mc.player.getMainHandStack().isOf(Items.BUCKET)) {
                mc.player.getInventory().setSelectedSlot(this.intValue);
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.intValue));
                this.intValue = -1;
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.intValue != -1 && mc.player != null && mc.player.networkHandler != null) {
            mc.player.getInventory().setSelectedSlot(this.intValue);
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.intValue));
        }

        this.priv_ona();
    }
}

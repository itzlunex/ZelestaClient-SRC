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
    private boolean flag155;
    private long lastTime77;
    private long lastTime78;
    private BlockPos blockPos16;
    private int selectedSlot25 = -1;
    private long longValue45 = 0L;

    public static WaterSteal get() {
        return Modules.get(WaterSteal.class);
    }

    private void stealWater(BlockPos pos) {
        if (mc.player.networkHandler != null) {
            int itemInHotBar = InventoryUtil.getItemInHotBar(Items.WATER_BUCKET);
            if (itemInHotBar != -1) {
                Vec3d eyePos = mc.player.getEyePos();
                Vec3d vec = Vec3d.ofCenter(pos);
                Vec3d vec2 = vec.subtract(eyePos);
                float f = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(vec2.z, vec2.x)) - 90.0);
                float clamped = (float)MathHelper.clamp(
                    -Math.toDegrees(Math.atan2(vec2.y, Math.hypot(vec2.x, vec2.z))), -89.5, 89.5
                );
                float yaw = mc.player.getYaw();
                float pitch = mc.player.getPitch();
                mc.player.networkHandler.sendPacket(new LookAndOnGround(f, clamped, mc.player.isOnGround(), mc.player.horizontalCollision));
                int selectedSlot = mc.player.getInventory().getSelectedSlot();
                if (selectedSlot != itemInHotBar) {
                    this.selectedSlot25 = selectedSlot;
                    this.longValue45 = System.currentTimeMillis() + 100L;
                    mc.player.getInventory().setSelectedSlot(itemInHotBar);
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(itemInHotBar));
                }

                mc.player.setYaw(f);
                mc.player.setPitch(clamped);
                BlockHitResult hit = new BlockHitResult(vec, Direction.UP, pos, false);
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
                mc.player.swingHand(Hand.MAIN_HAND);
                mc.player.setYaw(yaw);
                mc.player.setPitch(pitch);
                mc.player.networkHandler.sendPacket(new LookAndOnGround(yaw, pitch, mc.player.isOnGround(), mc.player.horizontalCollision));
            }
        }
    }

    private boolean useBucket(BlockPos pos, int itemInHotBar) {
        if (mc.player.networkHandler == null) {
            return false;
        } else {
            Vec3d eyePos = mc.player.getEyePos();
            Vec3d vec = Vec3d.ofCenter(pos);
            Vec3d vec2 = vec.subtract(eyePos);
            float f = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(vec2.z, vec2.x)) - 90.0);
            float clamped = (float)MathHelper.clamp(
                -Math.toDegrees(Math.atan2(vec2.y, Math.hypot(vec2.x, vec2.z))), -89.5, 89.5
            );
            float yaw = mc.player.getYaw();
            float pitch = mc.player.getPitch();
            mc.player.networkHandler.sendPacket(new LookAndOnGround(f, clamped, mc.player.isOnGround(), mc.player.horizontalCollision));
            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            if (selectedSlot != itemInHotBar) {
                this.selectedSlot25 = selectedSlot;
                this.longValue45 = System.currentTimeMillis() + 100L;
                mc.player.getInventory().setSelectedSlot(itemInHotBar);
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(itemInHotBar));
            }

            mc.player.setYaw(f);
            mc.player.setPitch(clamped);
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.setYaw(yaw);
            mc.player.setPitch(pitch);
            mc.player.networkHandler.sendPacket(new LookAndOnGround(yaw, pitch, mc.player.isOnGround(), mc.player.horizontalCollision));
            return true;
        }
    }

    private void resetState() {
        this.flag155 = false;
        this.blockPos16 = null;
        this.selectedSlot25 = -1;
        this.lastTime77 = 0L;
        this.lastTime78 = 0L;
        this.longValue45 = 0L;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null && mc.player.networkHandler != null) {
            long lastTime = System.currentTimeMillis();
            if (this.selectedSlot25 == -1) {
                if (this.flag155 && this.retrieve.getValue() && this.blockPos16 != null) {
                    if (lastTime - this.lastTime77 >= this.retrieveDelay.getValue().longValue()) {
                        this.flag155 = false;
                        this.stealWater(this.blockPos16);
                        this.blockPos16 = null;
                    }
                } else if (lastTime - this.lastTime78 >= this.delay.getValue().longValue()) {
                    int itemInHotBar = InventoryUtil.getItemInHotBar(Items.BUCKET);
                    if (itemInHotBar != -1) {
                        BlockPos blockPos = mc.player.getBlockPos();
                        int range = (int)Math.ceil((double)this.range.getValue().floatValue());
                        double d0 = (double)this.range.getValue().floatValue() * (double)this.range.getValue().floatValue();
                        Vec3d eyePos = mc.player.getEyePos();

                        for (BlockPos pos : BlockPos.iterate(blockPos.add(-range, -range, -range), blockPos.add(range, range, range))) {
                            if (!(eyePos.squaredDistanceTo(Vec3d.ofCenter(pos)) > d0)) {
                                FluidState fluidState = mc.world.getFluidState(pos);
                                if (fluidState.isStill() && fluidState.isIn(FluidTags.WATER) && this.useBucket(pos, itemInHotBar)) {
                                    this.lastTime78 = lastTime;
                                    if (this.retrieve.getValue()) {
                                        this.flag155 = true;
                                        this.lastTime77 = lastTime;
                                        this.blockPos16 = pos.toImmutable();
                                    }

                                    return;
                                }
                            }
                        }
                    }
                }
            } else if (lastTime >= this.longValue45
                || mc.player.getMainHandStack().isOf(Items.WATER_BUCKET)
                || this.flag155 && mc.player.getMainHandStack().isOf(Items.BUCKET)) {
                mc.player.getInventory().setSelectedSlot(this.selectedSlot25);
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.selectedSlot25));
                this.selectedSlot25 = -1;
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.selectedSlot25 != -1 && mc.player != null && mc.player.networkHandler != null) {
            mc.player.getInventory().setSelectedSlot(this.selectedSlot25);
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.selectedSlot25));
        }

        this.resetState();
    }
}

package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.math.RotationMathUtil;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "NoWeb",
    desc = "Bypasses cobweb slowdown",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class NoWeb extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Grim", "Ignore Web", "Fast", "Forward");
    public final NumberSetting webSpeed = new NumberSetting(this, "Web Speed", 0.4F, 0.1F, 1.2F, 0.02F).setVisible(() -> !this.mode.is("Grim"));
    public final BooleanSetting noBreak = new BooleanSetting(this, "No Break", false).setVisible(() -> this.mode.is("Grim"));
    private boolean flag73;

    public static NoWeb get() {
        return Modules.get(NoWeb.class);
    }

    private void stopBreaking() {
        if (this.flag73 && mc.interactionManager != null) {
            mc.interactionManager.cancelBlockBreaking();
        }

        this.flag73 = false;
    }

    private boolean isInWeb() {
        Box box = mc.player.getBoundingBox();
        int minX = (int)Math.floor(box.minX);
        int maxX = (int)Math.ceil(box.maxX);
        int minY = (int)Math.floor(box.minY);
        int maxY = (int)Math.ceil(box.maxY);
        int minZ = (int)Math.floor(box.minZ);
        int maxZ = (int)Math.ceil(box.maxZ);

        for (int minX2 = minX; minX2 < maxX; minX2++) {
            for (int minY2 = minY; minY2 < maxY; minY2++) {
                for (int minZ2 = minZ; minZ2 < maxZ; minZ2++) {
                    if (mc.world.getBlockState(new BlockPos(minX2, minY2, minZ2)).isOf(Blocks.COBWEB)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void breakWeb() {
        BlockPos web = this.findWeb();
        if (web == null) {
            this.stopBreaking();
        } else {
            Vec3d vec = mc.player.getEyePos().subtract(Vec3d.ofCenter(web));
            Direction facing = Direction.getFacing(vec.x, vec.y, vec.z);
            this.flag73 = true;
            if (mc.interactionManager.updateBlockBreakingProgress(web, facing)) {
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    private void boostInWeb() {
        double webSpeed = (double)this.webSpeed.getValue().floatValue();
        double y = Math.max(0.18, Math.min(1.15, webSpeed * 3.8));
        double y2 = mc.player.getVelocity().y;
        if (mc.options.jumpKey.isPressed()) {
            y2 = y;
        } else if (mc.options.sneakKey.isPressed()) {
            y2 = -y;
        }

        if (MovementUtil.isMoving()) {
            MovementUtil.setSpeed(webSpeed);
            mc.player.setVelocity(mc.player.getVelocity().x, y2, mc.player.getVelocity().z);
        } else {
            mc.player.setVelocity(0.0, y2, 0.0);
        }
    }

    private BlockPos findWeb() {
        BlockPos pos = BlockPos.ofFloored(mc.player.getEyePos());
        if (mc.world.getBlockState(pos).isOf(Blocks.COBWEB)) {
            return pos;
        } else {
            if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == Type.BLOCK) {
                BlockPos blockPos = hit.getBlockPos();
                if (mc.world.getBlockState(blockPos).isOf(Blocks.COBWEB)
                    && mc.player.getBoundingBox().expand(0.05).intersects(new Box(blockPos))) {
                    return blockPos;
                }
            }

            return null;
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            boolean flagx = RotationMathUtil.isPlayerInWeb() || this.isInWeb();
            if (!flagx) {
                this.stopBreaking();
            } else if (this.mode.is("Grim")) {
                if (!this.noBreak.getValue() && mc.interactionManager != null) {
                    this.breakWeb();
                } else {
                    this.stopBreaking();
                }
            } else if (this.mode.is("Ignore Web") || this.mode.is("Fast")) {
                this.stopBreaking();
                this.boostInWeb();
            } else if (this.mode.is("Forward") && mc.options.forwardKey.isPressed()) {
                this.stopBreaking();
                MovementUtil.setSpeed((double)this.webSpeed.getValue().floatValue());
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.stopBreaking();
    }
}

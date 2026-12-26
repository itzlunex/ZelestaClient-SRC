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
    private boolean flag;

    public static NoWeb get() {
        return Modules.get(NoWeb.class);
    }

    private void priv_nfn() {
        if (this.flag && mc.interactionManager != null) {
            mc.interactionManager.cancelBlockBreaking();
        }

        this.flag = false;
    }

    private boolean priv_lfn() {
        Box box = mc.player.getBoundingBox();
        int i = (int)Math.floor(box.minX);
        int j = (int)Math.ceil(box.maxX);
        int k = (int)Math.floor(box.minY);
        int l = (int)Math.ceil(box.maxY);
        int i1 = (int)Math.floor(box.minZ);
        int j1 = (int)Math.ceil(box.maxZ);

        for (int k1 = i; k1 < j; k1++) {
            for (int l1 = k; l1 < l; l1++) {
                for (int i2 = i1; i2 < j1; i2++) {
                    if (mc.world.getBlockState(new BlockPos(k1, l1, i2)).isOf(Blocks.COBWEB)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void priv_yfn() {
        BlockPos blockpos = this.priv_aafn();
        if (blockpos == null) {
            this.priv_nfn();
        } else {
            Vec3d vec3d = mc.player.getEyePos().subtract(Vec3d.ofCenter(blockpos));
            Direction direction = Direction.getFacing(vec3d.x, vec3d.y, vec3d.z);
            this.flag = true;
            if (mc.interactionManager.updateBlockBreakingProgress(blockpos, direction)) {
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    private void priv_mfn() {
        double d0 = (double)this.webSpeed.getValue().floatValue();
        double d1 = Math.max(0.18, Math.min(1.15, d0 * 3.8));
        double d2 = mc.player.getVelocity().y;
        if (mc.options.jumpKey.isPressed()) {
            d2 = d1;
        } else if (mc.options.sneakKey.isPressed()) {
            d2 = -d1;
        }

        if (MovementUtil.isMoving()) {
            MovementUtil.setSpeed(d0);
            mc.player.setVelocity(mc.player.getVelocity().x, d2, mc.player.getVelocity().z);
        } else {
            mc.player.setVelocity(0.0, d2, 0.0);
        }
    }

    private BlockPos priv_aafn() {
        BlockPos blockpos = BlockPos.ofFloored(mc.player.getEyePos());
        if (mc.world.getBlockState(blockpos).isOf(Blocks.COBWEB)) {
            return blockpos;
        } else {
            if (mc.crosshairTarget instanceof BlockHitResult blockhitresult && blockhitresult.getType() == Type.BLOCK) {
                BlockPos blockpos1 = blockhitresult.getBlockPos();
                if (mc.world.getBlockState(blockpos1).isOf(Blocks.COBWEB)
                    && mc.player.getBoundingBox().expand(0.05).intersects(new Box(blockpos1))) {
                    return blockpos1;
                }
            }

            return null;
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            boolean flagx = RotationMathUtil.isPlayerInWeb() || this.priv_lfn();
            if (!flagx) {
                this.priv_nfn();
            } else if (this.mode.is("Grim")) {
                if (!this.noBreak.getValue() && mc.interactionManager != null) {
                    this.priv_yfn();
                } else {
                    this.priv_nfn();
                }
            } else if (this.mode.is("Ignore Web") || this.mode.is("Fast")) {
                this.priv_nfn();
                this.priv_mfn();
            } else if (this.mode.is("Forward") && mc.options.forwardKey.isPressed()) {
                this.priv_nfn();
                MovementUtil.setSpeed((double)this.webSpeed.getValue().floatValue());
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_nfn();
    }
}

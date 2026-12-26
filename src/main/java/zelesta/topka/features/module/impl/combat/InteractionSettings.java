package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.combat.CrystalUtil;

@Environment(EnvType.CLIENT)
public final class InteractionSettings implements IMinecraft {
    private final ModeSetting profile;

    public BlockHitResult interact(BlockPos pos) {
        if (!this.legit()) {
            return CrystalUtil.buildInteractHit(pos);
        } else {
            BlockHitResult crosshair = this.crosshair();
            return crosshair != null && crosshair.getBlockPos().equals(pos) ? crosshair : null;
        }
    }

    public InteractionSettings(Module parent) {
        this.profile = new ModeSetting(parent, "Profile", "Custom", "Legit", "Instant", "Grim");
    }

    public long delay(long shieldDelayMs) {
        if (this.instant()) {
            return 0L;
        } else {
            return this.legit() ? Math.max(100L, shieldDelayMs) : shieldDelayMs;
        }
    }

    public boolean instant() {
        return this.profile.is("Instant");
    }

    public boolean aim(BlockHitResult hit, boolean rotate) {
        if (this.legit()) {
            return hit != null && this.crosshair() != null && this.isSameFace(this.crosshair(), hit);
        } else if (!this.grim() && (!this.custom() || !rotate)) {
            return !rotate || CrystalUtil.aimInTick(hit);
        } else {
            boolean flag = CrystalUtil.verifySentRotation(hit);
            CrystalUtil.aimAt(hit.getPos());
            return flag;
        }
    }

    public boolean custom() {
        return this.profile.is("Custom");
    }

    public boolean singleAction() {
        return this.legit() || this.grim();
    }

    public boolean reachable(BlockHitResult hit, double range) {
        if (hit == null) {
            return false;
        } else {
            Vec3d eyePos = mc.player.getEyePos();
            double d0 = this.reach(range);
            if (eyePos.squaredDistanceTo(hit.getPos()) > d0 * d0) {
                return false;
            } else if (!this.legit()) {
                if (!this.grim()) {
                    return true;
                } else {
                    Vec3d vec = hit.getPos().lerp(eyePos, -0.005);
                    return this.isSameFace(
                        mc.world.raycast(new RaycastContext(eyePos, vec, ShapeType.OUTLINE, FluidHandling.NONE, mc.player)), hit
                    );
                }
            } else {
                BlockHitResult crosshair = this.crosshair();
                return crosshair != null && this.isSameFace(crosshair, hit);
            }
        }
    }

    public BlockHitResult crosshair() {
        if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == Type.BLOCK) {
            return hit;
        }

        return null;
    }

    private boolean isSameFace(BlockHitResult crosshair, BlockHitResult crosshair2) {
        return crosshair.getType() == Type.BLOCK && crosshair.getBlockPos().equals(crosshair2.getBlockPos()) && crosshair.getSide() == crosshair2.getSide();
    }

    public BlockHitResult placement(BlockPos blockPos) {
        if (!this.legit()) {
            return CrystalUtil.buildPlacementHit(blockPos);
        } else {
            BlockHitResult crosshair = this.crosshair();
            return crosshair != null && crosshair.getBlockPos().offset(crosshair.getSide()).equals(blockPos) ? crosshair : null;
        }
    }

    public boolean grim() {
        return this.profile.is("Grim");
    }

    public double reach(double range) {
        return this.singleAction() ? Math.min(range, mc.player.getBlockInteractionRange()) : range;
    }

    public boolean legit() {
        return this.profile.is("Legit");
    }
}

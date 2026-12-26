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

    public BlockHitResult interact(BlockPos var1) {
        if (!this.legit()) {
            return CrystalUtil.buildInteractHit(var1);
        } else {
            BlockHitResult blockhitresult = this.crosshair();
            return blockhitresult != null && blockhitresult.getBlockPos().equals(var1) ? blockhitresult : null;
        }
    }

    public InteractionSettings(Module var1) {
        this.profile = new ModeSetting(var1, "Profile", "Custom", "Legit", "Instant", "Grim");
    }

    public long delay(long var1) {
        if (this.instant()) {
            return 0L;
        } else {
            return this.legit() ? Math.max(100L, var1) : var1;
        }
    }

    public boolean instant() {
        return this.profile.is("Instant");
    }

    public boolean aim(BlockHitResult var1, boolean var2) {
        if (this.legit()) {
            return var1 != null && this.crosshair() != null && this.priv_bbde(this.crosshair(), var1);
        } else if (!this.grim() && (!this.custom() || !var2)) {
            return !var2 || CrystalUtil.aimInTick(var1);
        } else {
            boolean flag = CrystalUtil.verifySentRotation(var1);
            CrystalUtil.aimAt(var1.getPos());
            return flag;
        }
    }

    public boolean custom() {
        return this.profile.is("Custom");
    }

    public boolean singleAction() {
        return this.legit() || this.grim();
    }

    public boolean reachable(BlockHitResult var1, double var2) {
        if (var1 == null) {
            return false;
        } else {
            Vec3d vec3d = mc.player.getEyePos();
            double d0 = this.reach(var2);
            if (vec3d.squaredDistanceTo(var1.getPos()) > d0 * d0) {
                return false;
            } else if (!this.legit()) {
                if (!this.grim()) {
                    return true;
                } else {
                    Vec3d vec3d1 = var1.getPos().lerp(vec3d, -0.005);
                    return this.priv_bbde(
                        mc.world.raycast(new RaycastContext(vec3d, vec3d1, ShapeType.OUTLINE, FluidHandling.NONE, mc.player)), var1
                    );
                }
            } else {
                BlockHitResult blockhitresult = this.crosshair();
                return blockhitresult != null && this.priv_bbde(blockhitresult, var1);
            }
        }
    }

    public BlockHitResult crosshair() {
        if (mc.crosshairTarget instanceof BlockHitResult blockhitresult && blockhitresult.getType() == Type.BLOCK) {
            return blockhitresult;
        }

        return null;
    }

    private boolean priv_bbde(BlockHitResult var1, BlockHitResult var2) {
        return var1.getType() == Type.BLOCK && var1.getBlockPos().equals(var2.getBlockPos()) && var1.getSide() == var2.getSide();
    }

    public BlockHitResult placement(BlockPos var1) {
        if (!this.legit()) {
            return CrystalUtil.buildPlacementHit(var1);
        } else {
            BlockHitResult blockhitresult = this.crosshair();
            return blockhitresult != null && blockhitresult.getBlockPos().offset(blockhitresult.getSide()).equals(var1) ? blockhitresult : null;
        }
    }

    public boolean grim() {
        return this.profile.is("Grim");
    }

    public double reach(double var1) {
        return this.singleAction() ? Math.min(var1, mc.player.getBlockInteractionRange()) : var1;
    }

    public boolean legit() {
        return this.profile.is("Legit");
    }
}

package zelesta.topka.features.module.impl.combat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.registry.Registries;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Arrow Cart",
    desc = "TNT cart on arrow hit",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class ArrowCart extends Module {
    private final NumberSetting range = new NumberSetting(this, "Range", 35.0F, 8.0F, 64.0F, 1.0F);
    private final NumberSetting placeDelay = new NumberSetting(this, "Place delay", 1.0F, 0.0F, 10.0F, 1.0F);
    private static final int INT_VALUE = 80;
    private static final double DOUBLE_VALUE = 0.05;
    private static final double DOUBLE_VALUE_2 = 128.0;
    private final Set<Integer> set = new HashSet<>();
    private final Map<Integer, Integer> map = new HashMap<>();
    private final Map<Integer, BlockPos> map2 = new HashMap<>();
    private int intValue;

    public static ArrowCart get() {
        return Modules.get(ArrowCart.class);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_ccl();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            this.priv_ccl();
        } else if (mc.currentScreen == null) {
            if (this.intValue > 0) {
                this.intValue--;
            }

            this.priv_vck();
        }
    }

    private void priv_ccl() {
        this.set.clear();
        this.map.clear();
        this.map2.clear();
        this.intValue = 0;
    }

    private int priv_acl() {
        return this.priv_tcl("rail");
    }

    private int priv_bcl() {
        return this.priv_tcl("tnt_minecart");
    }

    private void priv_vck() {
        HashSet hashset = new HashSet();

        for (PersistentProjectileEntity persistentprojectileentity : mc.world
            .getEntitiesByClass(
                PersistentProjectileEntity.class, mc.player.getBoundingBox().expand(128.0), var0 -> var0.getOwner() == mc.player && !(var0 instanceof TridentEntity)
            )) {
            int i = persistentprojectileentity.getId();
            hashset.add(i);
            if (!this.set.contains(i)) {
                BlockPos blockpos = this.map2.get(i);
                if (blockpos == null) {
                    if (this.priv_acl() == -1 || this.priv_bcl() == -1 || !this.priv_gck(persistentprojectileentity)) {
                        continue;
                    }

                    BlockPos blockpos1 = this.priv_fck(persistentprojectileentity);
                    if (blockpos1 == null) {
                        continue;
                    }

                    if (mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(blockpos1)) > (double)(this.range.getValue() * this.range.getValue())) {
                        this.set.add(i);
                        continue;
                    }

                    blockpos = blockpos1;
                    this.map2.put(i, blockpos1);
                }

                if (this.intValue <= 0) {
                    int j = this.map.getOrDefault(i, 0);
                    if (j == 0) {
                        if (!this.priv_lck(blockpos) && !this.priv_nck(blockpos)) {
                            this.priv_ock(i);
                        } else {
                            this.map.put(i, 1);
                            this.intValue = this.placeDelay.getValue().intValue();
                        }
                    } else if (j == 1) {
                        if (this.priv_lck(blockpos) && !this.priv_bbck(blockpos)) {
                            this.priv_yck(blockpos);
                            this.priv_ock(i);
                        } else {
                            this.priv_ock(i);
                        }
                    } else {
                        this.priv_ock(i);
                    }
                }
            }
        }

        this.map.keySet().retainAll(hashset);
        this.map2.keySet().retainAll(hashset);
    }

    private int priv_tcl(String var1) {
        for (int i = 0; i < 9; i++) {
            ItemStack itemstack = mc.player.getInventory().getStack(i);
            if (!itemstack.isEmpty() && Registries.ITEM.getId(itemstack.getItem()).getPath().contains(var1)) {
                return i;
            }
        }

        return -1;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_ccl();
    }

    private boolean priv_bbck(BlockPos var1) {
        return !mc.world.getEntitiesByClass(TntMinecartEntity.class, new Box(var1).expand(0.1), var0 -> true).isEmpty();
    }

    private void priv_yck(BlockPos var1) {
        int i = this.priv_bcl();
        if (i != -1) {
            BlockHitResult blockhitresult = new BlockHitResult(
                new Vec3d((double)var1.getX() + 0.5, (double)var1.getY() + 0.15, (double)var1.getZ() + 0.5),
                Direction.UP,
                var1,
                false
            );
            this.priv_aack(i, blockhitresult);
        }
    }

    private BlockPos priv_wck(BlockHitResult var1) {
        BlockPos blockpos = var1.getBlockPos();
        if (this.priv_lck(blockpos)) {
            return blockpos;
        } else {
            BlockPos blockpos1 = var1.getSide() == Direction.UP ? blockpos.up() : blockpos;
            if (this.priv_mck(blockpos1)) {
                return blockpos1;
            } else {
                BlockPos blockpos2 = blockpos.up();
                if (this.priv_mck(blockpos2)) {
                    return blockpos2;
                } else {
                    BlockPos blockpos3 = blockpos.down();
                    return this.priv_mck(blockpos3) ? blockpos3 : null;
                }
            }
        }
    }

    private boolean priv_mck(BlockPos var1) {
        if (this.priv_lck(var1)) {
            return true;
        } else {
            BlockState blockstate = mc.world.getBlockState(var1);
            if (!blockstate.isAir() && !blockstate.isReplaceable()) {
                return false;
            } else {
                BlockState blockstate1 = mc.world.getBlockState(var1.down());
                return !blockstate1.isAir() && !blockstate1.isReplaceable() && blockstate1.getFluidState().isEmpty();
            }
        }
    }

    private ActionResult priv_aack(int var1, BlockHitResult var2) {
        int i = mc.player.getInventory().getSelectedSlot();
        mc.player.getInventory().setSelectedSlot(var1);
        mc.interactionManager.syncSelectedSlot();
        ActionResult actionresult = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, var2);
        if (actionresult.isAccepted()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }

        if (i != var1) {
            mc.player.getInventory().setSelectedSlot(i);
            mc.interactionManager.syncSelectedSlot();
        }

        return actionresult;
    }

    private Vec3d priv_pck(Vec3d var1, Vec3d var2) {
        BlockPos blockpos = BlockPos.ofFloored(var1.x, var1.y, var1.z);
        double d0 = mc.world.getFluidState(blockpos).isEmpty() ? 0.99 : 0.6;
        return new Vec3d(var2.x * d0, var2.y * d0 - 0.05, var2.z * d0);
    }

    private boolean priv_gck(PersistentProjectileEntity var1) {
        return !var1.isOnGround() && var1.getVelocity().lengthSquared() > 1.0E-4;
    }

    private BlockPos priv_fck(PersistentProjectileEntity var1) {
        Vec3d vec3d = var1.getEntityPos();
        Vec3d vec3d1 = var1.getVelocity();

        for (int i = 1; i <= 80; i++) {
            Vec3d vec3d2 = vec3d;
            vec3d = vec3d.add(vec3d1);
            vec3d1 = this.priv_pck(vec3d, vec3d1);
            BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(vec3d2, vec3d, ShapeType.COLLIDER, FluidHandling.NONE, var1));
            if (blockhitresult.getType() != Type.MISS) {
                return this.priv_wck(blockhitresult);
            }

            if (vec3d.y < (double)(mc.world.getBottomY() - 2)) {
                break;
            }
        }

        return null;
    }

    private boolean priv_lck(BlockPos var1) {
        BlockState blockstate = mc.world.getBlockState(var1);
        return Registries.BLOCK.getId(blockstate.getBlock()).getPath().contains("rail");
    }

    private boolean priv_nck(BlockPos var1) {
        int i = this.priv_acl();
        if (i == -1) {
            return false;
        } else {
            BlockPos blockpos = var1.down();
            BlockHitResult blockhitresult = new BlockHitResult(
                new Vec3d((double)var1.getX() + 0.5, (double)var1.getY(), (double)var1.getZ() + 0.5),
                Direction.UP,
                blockpos,
                false
            );
            ActionResult actionresult = this.priv_aack(i, blockhitresult);
            return actionresult.isAccepted() || this.priv_lck(var1);
        }
    }

    private void priv_ock(int var1) {
        this.set.add(var1);
        this.map.remove(var1);
        this.map2.remove(var1);
    }
}

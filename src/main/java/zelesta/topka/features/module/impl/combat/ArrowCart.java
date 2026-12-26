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
    private static final int INT_VALUE_2 = 80;
    private static final double DOUBLE_VALUE_2 = 0.05;
    private static final double DOUBLE_VALUE_3 = 128.0;
    private final Set<Integer> set3 = new HashSet<>();
    private final Map<Integer, Integer> map2 = new HashMap<>();
    private final Map<Integer, BlockPos> map3 = new HashMap<>();
    private int placeDelay2;

    public static ArrowCart get() {
        return Modules.get(ArrowCart.class);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            this.resetState();
        } else if (mc.currentScreen == null) {
            if (this.placeDelay2 > 0) {
                this.placeDelay2--;
            }

            this.trackArrows();
        }
    }

    private void resetState() {
        this.set3.clear();
        this.map2.clear();
        this.map3.clear();
        this.placeDelay2 = 0;
    }

    private int findRailSlot() {
        return this.findHotbarSlot("rail");
    }

    private int findMinecartSlot() {
        return this.findHotbarSlot("tnt_minecart");
    }

    private void trackArrows() {
        HashSet set = new HashSet();

        for (PersistentProjectileEntity persistentProjectileEntity : mc.world
            .getEntitiesByClass(
                PersistentProjectileEntity.class, mc.player.getBoundingBox().expand(128.0), persistentProjectileEntity2 -> persistentProjectileEntity2.getOwner() == mc.player && !(persistentProjectileEntity2 instanceof TridentEntity)
            )) {
            int id = persistentProjectileEntity.getId();
            set.add(id);
            if (!this.set3.contains(id)) {
                BlockPos blockPos = this.map3.get(id);
                if (blockPos == null) {
                    if (this.findRailSlot() == -1 || this.findMinecartSlot() == -1 || !this.isFlying(persistentProjectileEntity)) {
                        continue;
                    }

                    BlockPos blockPos2 = this.predictLanding(persistentProjectileEntity);
                    if (blockPos2 == null) {
                        continue;
                    }

                    if (mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(blockPos2)) > (double)(this.range.getValue() * this.range.getValue())) {
                        this.set3.add(id);
                        continue;
                    }

                    blockPos = blockPos2;
                    this.map3.put(id, blockPos2);
                }

                if (this.placeDelay2 <= 0) {
                    int orDefault = this.map2.getOrDefault(id, 0);
                    if (orDefault == 0) {
                        if (!this.isRail(blockPos) && !this.placeRail(blockPos)) {
                            this.forgetArrow(id);
                        } else {
                            this.map2.put(id, 1);
                            this.placeDelay2 = this.placeDelay.getValue().intValue();
                        }
                    } else if (orDefault == 1) {
                        if (this.isRail(blockPos) && !this.hasMinecart(blockPos)) {
                            this.placeMinecart(blockPos);
                            this.forgetArrow(id);
                        } else {
                            this.forgetArrow(id);
                        }
                    } else {
                        this.forgetArrow(id);
                    }
                }
            }
        }

        this.map2.keySet().retainAll(set);
        this.map3.keySet().retainAll(set);
    }

    private int findHotbarSlot(String text) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && Registries.ITEM.getId(stack.getItem()).getPath().contains(text)) {
                return i;
            }
        }

        return -1;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
    }

    private boolean hasMinecart(BlockPos blockPos) {
        return !mc.world.getEntitiesByClass(TntMinecartEntity.class, new Box(blockPos).expand(0.1), tntMinecartEntity -> true).isEmpty();
    }

    private void placeMinecart(BlockPos blockPos) {
        int minecartSlot = this.findMinecartSlot();
        if (minecartSlot != -1) {
            BlockHitResult hit = new BlockHitResult(
                new Vec3d((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.15, (double)blockPos.getZ() + 0.5),
                Direction.UP,
                blockPos,
                false
            );
            this.interactWithSlot(minecartSlot, hit);
        }
    }

    private BlockPos railPositionFor(BlockHitResult hit) {
        BlockPos blockPos = hit.getBlockPos();
        if (this.isRail(blockPos)) {
            return blockPos;
        } else {
            BlockPos blockPos2 = hit.getSide() == Direction.UP ? blockPos.up() : blockPos;
            if (this.canPlaceRail(blockPos2)) {
                return blockPos2;
            } else {
                BlockPos blockPos3 = blockPos.up();
                if (this.canPlaceRail(blockPos3)) {
                    return blockPos3;
                } else {
                    BlockPos blockPos4 = blockPos.down();
                    return this.canPlaceRail(blockPos4) ? blockPos4 : null;
                }
            }
        }
    }

    private boolean canPlaceRail(BlockPos blockPos) {
        if (this.isRail(blockPos)) {
            return true;
        } else {
            BlockState blockState = mc.world.getBlockState(blockPos);
            if (!blockState.isAir() && !blockState.isReplaceable()) {
                return false;
            } else {
                BlockState blockState2 = mc.world.getBlockState(blockPos.down());
                return !blockState2.isAir() && !blockState2.isReplaceable() && blockState2.getFluidState().isEmpty();
            }
        }
    }

    private ActionResult interactWithSlot(int railSlot, BlockHitResult hit) {
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        mc.player.getInventory().setSelectedSlot(railSlot);
        mc.interactionManager.syncSelectedSlot();
        ActionResult actionResult = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
        if (actionResult.isAccepted()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }

        if (selectedSlot != railSlot) {
            mc.player.getInventory().setSelectedSlot(selectedSlot);
            mc.interactionManager.syncSelectedSlot();
        }

        return actionResult;
    }

    private Vec3d simulateStep(Vec3d entityPos, Vec3d velocity) {
        BlockPos pos = BlockPos.ofFloored(entityPos.x, entityPos.y, entityPos.z);
        double d0 = mc.world.getFluidState(pos).isEmpty() ? 0.99 : 0.6;
        return new Vec3d(velocity.x * d0, velocity.y * d0 - 0.05, velocity.z * d0);
    }

    private boolean isFlying(PersistentProjectileEntity persistentProjectileEntity) {
        return !persistentProjectileEntity.isOnGround() && persistentProjectileEntity.getVelocity().lengthSquared() > 1.0E-4;
    }

    private BlockPos predictLanding(PersistentProjectileEntity persistentProjectileEntity) {
        Vec3d entityPos = persistentProjectileEntity.getEntityPos();
        Vec3d velocity = persistentProjectileEntity.getVelocity();

        for (int i = 1; i <= 80; i++) {
            Vec3d entityPos2 = entityPos;
            entityPos = entityPos.add(velocity);
            velocity = this.simulateStep(entityPos, velocity);
            BlockHitResult hit = mc.world.raycast(new RaycastContext(entityPos2, entityPos, ShapeType.COLLIDER, FluidHandling.NONE, persistentProjectileEntity));
            if (hit.getType() != Type.MISS) {
                return this.railPositionFor(hit);
            }

            if (entityPos.y < (double)(mc.world.getBottomY() - 2)) {
                break;
            }
        }

        return null;
    }

    private boolean isRail(BlockPos blockPos) {
        BlockState blockState = mc.world.getBlockState(blockPos);
        return Registries.BLOCK.getId(blockState.getBlock()).getPath().contains("rail");
    }

    private boolean placeRail(BlockPos blockPos) {
        int railSlot = this.findRailSlot();
        if (railSlot == -1) {
            return false;
        } else {
            BlockPos pos = blockPos.down();
            BlockHitResult hit = new BlockHitResult(
                new Vec3d((double)blockPos.getX() + 0.5, (double)blockPos.getY(), (double)blockPos.getZ() + 0.5),
                Direction.UP,
                pos,
                false
            );
            ActionResult actionResult = this.interactWithSlot(railSlot, hit);
            return actionResult.isAccepted() || this.isRail(blockPos);
        }
    }

    private void forgetArrow(int id) {
        this.set3.add(id);
        this.map2.remove(id);
        this.map3.remove(id);
    }
}

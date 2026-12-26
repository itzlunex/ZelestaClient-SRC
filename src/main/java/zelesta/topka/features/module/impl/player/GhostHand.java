package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.combat.CrystalUtil;

@ModuleInfo(
    name = "Ghost Hand",
    desc = "Interact through walls",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class GhostHand extends Module {
    private final NumberSetting range = new NumberSetting(this, "Range", 4.5F, 1.0F, 6.0F, 0.1F);
    private final BooleanSetting interactThroughWalls = new BooleanSetting(this, "Interact through walls", false);
    private final BooleanSetting onlyContainers = new BooleanSetting(this, "Only containers", false).setVisible(this.interactThroughWalls::getValue);
    private final BooleanSetting attackThroughWalls = new BooleanSetting(this, "Attack through walls", false);
    private final BooleanSetting attackPlayers = new BooleanSetting(this, "Attack players", true).setVisible(this.attackThroughWalls::getValue);
    private final BooleanSetting attackMobs = new BooleanSetting(this, "Attack mobs", false).setVisible(this.attackThroughWalls::getValue);
    private final NumberSetting attackRange = new NumberSetting(this, "Attack range", 3.0F, 1.0F, 6.0F, 0.1F).setVisible(this.attackThroughWalls::getValue);
    private boolean isPressed3;
    private boolean isPressed4;

    public static GhostHand get() {
        return Modules.get(GhostHand.class);
    }

    private void attackThroughWall() {
        if (this.attackThroughWalls.getValue() && !(mc.crosshairTarget instanceof EntityHitResult)) {
            Vec3d eyePos = mc.player.getEyePos();
            Vec3d rotationVec = mc.player.getRotationVec(1.0F);
            double attackRange = (double)this.attackRange.getValue().floatValue();
            LivingEntity entity = null;
            double maxValue = Double.MAX_VALUE;

            for (Entity entity2 : mc.world.getEntities()) {
                if (entity2 instanceof LivingEntity) {
                    LivingEntity entity3 = (LivingEntity)entity2;
                    if (entity3.isAlive()
                        && entity2 != mc.player
                        && (
                            entity3 instanceof PlayerEntity
                                ? this.attackPlayers.getValue()
                                : entity3 instanceof MobEntity && this.attackMobs.getValue()
                        )) {
                        Vec3d center = entity3.getBoundingBox().getCenter();
                        Vec3d vec = center.subtract(eyePos);
                        double length = vec.length();
                        if (!(length < 0.001) && !(length > attackRange)) {
                            double dot = MathHelper.clamp(rotationVec.dotProduct(vec.multiply(1.0 / length)), -1.0, 1.0);
                            if (!(dot < 0.95)) {
                                BlockHitResult hit = mc.world
                                    .raycast(new RaycastContext(eyePos, center, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
                                if (hit.getType() == Type.BLOCK && length < maxValue) {
                                    maxValue = length;
                                    entity = entity3;
                                }
                            }
                        }
                    }
                }
            }

            if (entity != null) {
                mc.interactionManager.attackEntity(mc.player, entity);
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    private void useThroughWall() {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d rotationVec = mc.player.getRotationVec(1.0F);
        double range = (double)this.range.getValue().floatValue();
        boolean flagx = false;

        for (double d1 = 0.5; d1 <= range; d1 += 0.25) {
            Vec3d vec = eyePos.add(rotationVec.multiply(d1));
            BlockPos blockPos = BlockPos.ofFloored(vec);
            BlockState blockState = mc.world.getBlockState(blockPos);
            if (!flagx) {
                if (blockState.isSolidBlock(mc.world, blockPos)) {
                    flagx = true;
                }
            } else if (blockState.isReplaceable()) {
                BlockHitResult placementHit = CrystalUtil.buildPlacementHit(blockPos);
                if (placementHit != null) {
                    CrystalUtil.aimAt(placementHit.getPos());
                    CrystalUtil.place(placementHit, mc.player.getInventory().getSelectedSlot(), true);
                    return;
                }
            }
        }
    }

    private void breakThroughWall() {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d rotationVec = mc.player.getRotationVec(1.0F);
        double range = (double)this.range.getValue().floatValue();
        boolean flagx = false;

        for (double d1 = 0.5; d1 <= range; d1 += 0.25) {
            Vec3d vec = eyePos.add(rotationVec.multiply(d1));
            BlockPos pos = BlockPos.ofFloored(vec);
            BlockState blockState = mc.world.getBlockState(pos);
            if (!flagx) {
                if (blockState.isSolidBlock(mc.world, pos)) {
                    flagx = true;
                }
            } else if (!blockState.isAir()
                && !blockState.isReplaceable()
                && (!this.onlyContainers.getValue() || blockState.getBlock() instanceof BlockWithEntity)) {
                Direction facing = Direction.getFacing(rotationVec.x, rotationVec.y, rotationVec.z);
                if (facing == null) {
                    facing = Direction.UP;
                }

                BlockHitResult hit = new BlockHitResult(vec, facing.getOpposite(), pos, true);
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
                mc.player.swingHand(Hand.MAIN_HAND);
                return;
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            boolean isPressed = mc.options.useKey.isPressed();
            boolean flag1 = isPressed && !this.isPressed3;
            this.isPressed3 = isPressed;
            boolean isPressed2 = mc.options.attackKey.isPressed();
            boolean flag3 = isPressed2 && !this.isPressed4;
            this.isPressed4 = isPressed2;
            if (flag1) {
                ItemStack mainHandStack = mc.player.getMainHandStack();
                if (mainHandStack.getItem() instanceof BlockItem) {
                    this.useThroughWall();
                } else if (this.interactThroughWalls.getValue()) {
                    this.breakThroughWall();
                }
            }

            if (flag3) {
                this.attackThroughWall();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.isPressed3 = false;
        this.isPressed4 = false;
    }
}

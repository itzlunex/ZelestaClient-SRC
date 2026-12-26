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
    private boolean flag;
    private boolean flag2;

    public static GhostHand get() {
        return Modules.get(GhostHand.class);
    }

    private void priv_wgq() {
        if (this.attackThroughWalls.getValue() && !(mc.crosshairTarget instanceof EntityHitResult)) {
            Vec3d vec3d = mc.player.getEyePos();
            Vec3d vec3d1 = mc.player.getRotationVec(1.0F);
            double d0 = (double)this.attackRange.getValue().floatValue();
            LivingEntity livingentity = null;
            double d1 = Double.MAX_VALUE;

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof LivingEntity) {
                    LivingEntity livingentity1 = (LivingEntity)entity;
                    if (livingentity1.isAlive()
                        && entity != mc.player
                        && (
                            livingentity1 instanceof PlayerEntity
                                ? this.attackPlayers.getValue()
                                : livingentity1 instanceof MobEntity && this.attackMobs.getValue()
                        )) {
                        Vec3d vec3d2 = livingentity1.getBoundingBox().getCenter();
                        Vec3d vec3d3 = vec3d2.subtract(vec3d);
                        double d2 = vec3d3.length();
                        if (!(d2 < 0.001) && !(d2 > d0)) {
                            double d3 = MathHelper.clamp(vec3d1.dotProduct(vec3d3.multiply(1.0 / d2)), -1.0, 1.0);
                            if (!(d3 < 0.95)) {
                                BlockHitResult blockhitresult = mc.world
                                    .raycast(new RaycastContext(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
                                if (blockhitresult.getType() == Type.BLOCK && d2 < d1) {
                                    d1 = d2;
                                    livingentity = livingentity1;
                                }
                            }
                        }
                    }
                }
            }

            if (livingentity != null) {
                mc.interactionManager.attackEntity(mc.player, livingentity);
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    private void priv_fgq() {
        Vec3d vec3d = mc.player.getEyePos();
        Vec3d vec3d1 = mc.player.getRotationVec(1.0F);
        double d0 = (double)this.range.getValue().floatValue();
        boolean flagx = false;

        for (double d1 = 0.5; d1 <= d0; d1 += 0.25) {
            Vec3d vec3d2 = vec3d.add(vec3d1.multiply(d1));
            BlockPos blockpos = BlockPos.ofFloored(vec3d2);
            BlockState blockstate = mc.world.getBlockState(blockpos);
            if (!flagx) {
                if (blockstate.isSolidBlock(mc.world, blockpos)) {
                    flagx = true;
                }
            } else if (blockstate.isReplaceable()) {
                BlockHitResult blockhitresult = CrystalUtil.buildPlacementHit(blockpos);
                if (blockhitresult != null) {
                    CrystalUtil.aimAt(blockhitresult.getPos());
                    CrystalUtil.place(blockhitresult, mc.player.getInventory().getSelectedSlot(), true);
                    return;
                }
            }
        }
    }

    private void priv_pgq() {
        Vec3d vec3d = mc.player.getEyePos();
        Vec3d vec3d1 = mc.player.getRotationVec(1.0F);
        double d0 = (double)this.range.getValue().floatValue();
        boolean flagx = false;

        for (double d1 = 0.5; d1 <= d0; d1 += 0.25) {
            Vec3d vec3d2 = vec3d.add(vec3d1.multiply(d1));
            BlockPos blockpos = BlockPos.ofFloored(vec3d2);
            BlockState blockstate = mc.world.getBlockState(blockpos);
            if (!flagx) {
                if (blockstate.isSolidBlock(mc.world, blockpos)) {
                    flagx = true;
                }
            } else if (!blockstate.isAir()
                && !blockstate.isReplaceable()
                && (!this.onlyContainers.getValue() || blockstate.getBlock() instanceof BlockWithEntity)) {
                Direction direction = Direction.getFacing(vec3d1.x, vec3d1.y, vec3d1.z);
                if (direction == null) {
                    direction = Direction.UP;
                }

                BlockHitResult blockhitresult = new BlockHitResult(vec3d2, direction.getOpposite(), blockpos, true);
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockhitresult);
                mc.player.swingHand(Hand.MAIN_HAND);
                return;
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            boolean flagx = mc.options.useKey.isPressed();
            boolean flag1 = flagx && !this.flag;
            this.flag = flagx;
            boolean flag2x = mc.options.attackKey.isPressed();
            boolean flag3 = flag2x && !this.flag2;
            this.flag2 = flag2x;
            if (flag1) {
                ItemStack itemstack = mc.player.getMainHandStack();
                if (itemstack.getItem() instanceof BlockItem) {
                    this.priv_fgq();
                } else if (this.interactThroughWalls.getValue()) {
                    this.priv_pgq();
                }
            }

            if (flag3) {
                this.priv_wgq();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag = false;
        this.flag2 = false;
    }
}

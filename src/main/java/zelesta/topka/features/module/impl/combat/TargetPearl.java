package zelesta.topka.features.module.impl.combat;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.fluid.FluidState;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.InteractItemAccess;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.utils.other.CooldownTimer;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "TargetPearl",
    desc = "Follows enemy pearls",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class TargetPearl extends Module {
    private static final long LONG_VALUE_17 = 300L;
    private static final long LONG_VALUE_18 = 2000L;
    private static final long LONG_VALUE_19 = 250L;
    private static final long LONG_VALUE_20 = 50L;
    private static final int INT_VALUE_46 = 160;
    private static final double DOUBLE_VALUE_50 = 1.5;
    private static final double DOUBLE_VALUE_51 = 120.0;
    private static final double DOUBLE_VALUE_52 = 2.25;
    private static final double DOUBLE_VALUE_53 = 6.25;
    private static final double DOUBLE_VALUE_54 = 0.5;
    private static final double DOUBLE_VALUE_55 = 16.0;
    private final NumberSetting minDistance = new NumberSetting(this, "Min distance", 10.0F, 8.0F, 20.0F, 1.0F);
    private final NumberSetting minHealth = new NumberSetting(this, "Min health", 0.0F, 0.0F, 20.0F, 0.5F);
    private final BooleanSetting ignoreFriends = new BooleanSetting(this, "Ignore friends", true);
    private final BooleanSetting onlyAuraTarget = new BooleanSetting(this, "Only aura target", false);
    private final BooleanSetting stopMotion = new BooleanSetting(this, "Stop motion", false);
    private final BooleanSetting pauseAura = new BooleanSetting(this, "Pause aura", false);
    private final BooleanSetting throwInWeb = new BooleanSetting(this, "Throw in web", true);
    private final Map<Integer, TargetPearl.Inner_md> map11 = new HashMap<>();
    private final CooldownTimer cooldownTimer9 = new CooldownTimer();
    private Vec3d entityPos2;
    private Vec3d zero5 = Vec3d.ZERO;
    private long lastTime11;
    private long longValue11;
    private boolean flag41;
    private float yaw6;

    public static TargetPearl get() {
        return Modules.get(TargetPearl.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (this.flag41 && mc.player != null && mc.world != null) {
            MovementUtil.fixMovement(moveInputEvent, mc.player.getYaw(), this.yaw6);
        }
    }

    private TargetPearl.Data_pj findThrow(Vec3d entityPos, Vec3d vec, TargetPearl.Data_pi data) {
        Vec3d vec2 = data.face() == null
            ? data.pos()
            : data.pos()
                .add(
                    (double)(-data.face().getOffsetX()) * 0.04, (double)(-data.face().getOffsetY()) * 0.04, (double)(-data.face().getOffsetZ()) * 0.04
                );
        float yaw = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(vec2.z - entityPos.z, vec2.x - entityPos.x)) - 90.0);
        TargetPearl.Data_pj data2 = null;

        for (float pitch = -89.0F; pitch <= 89.0F; pitch += 2.0F) {
            TargetPearl.Data_pj data3 = this.evaluateThrow(entityPos, vec, new Rotation(yaw, pitch), data);
            if (data3 != null && isBetterThrow(data3, data2)) {
                data2 = data3;
            }
        }

        if (data2 == null) {
            return null;
        } else {
            TargetPearl.Data_pj data3 = this.refineThrow(entityPos, vec, data, data2);
            double halfDistance = mc.player.getEntityPos().distanceTo(data.pos()) * 0.5;
            return data3.errorSq() <= Math.max(6.25, halfDistance * halfDistance) ? data3 : null;
        }
    }

    private void tryThrow(long lastTime) {
        if (lastTime - this.lastTime11 >= 300L && this.hasReadyPearl() && !mc.player.isUsingItem()) {
            TargetPearl.Inner_md inner = this.closestPearl(lastTime);
            if (inner != null) {
                Vec3d entityPos = mc.player.getEyePos().add(0.0, -0.1, 0.0);
                Vec3d vec = new Vec3d(this.zero5.x, mc.player.isOnGround() ? 0.0 : this.zero5.y, this.zero5.z);
                TargetPearl.Data_pj data = this.findThrow(entityPos, vec, inner.dataPi);
                if (data == null) {
                    inner.longValue2 = lastTime + 250L;
                } else {
                    this.flag41 = true;
                    this.yaw6 = data.rotation().yaw;
                    if (this.throwPearl(data.rotation())) {
                        inner.flag = true;
                        this.lastTime11 = lastTime;
                        this.longValue11 = lastTime + 50L;
                    } else {
                        this.flag41 = false;
                        this.longValue11 = 0L;
                    }
                }
            }
        }
    }

    private boolean throwPearl(Rotation wallRotation) {
        if (this.isReadyPearl(mc.player.getMainHandStack())) {
            return this.usePearlFrom(Hand.MAIN_HAND, wallRotation);
        } else if (this.isReadyPearl(mc.player.getOffHandStack())) {
            return this.usePearlFrom(Hand.OFF_HAND, wallRotation);
        } else {
            PlayerInventory inventory = mc.player.getInventory();
            int selectedSlot = inventory.getSelectedSlot();

            for (int j = 0; j < 36; j++) {
                if (this.isReadyPearl(inventory.getStack(j))) {
                    if (j < 9) {
                        inventory.setSelectedSlot(j);

                        boolean flag1;
                        try {
                            flag1 = this.usePearlFrom(Hand.MAIN_HAND, wallRotation);
                        } finally {
                            inventory.setSelectedSlot(selectedSlot);
                            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
                        }

                        return flag1;
                    }

                    if (mc.player.currentScreenHandler == mc.player.playerScreenHandler) {
                        int syncId = mc.player.playerScreenHandler.syncId;
                        mc.interactionManager.clickSlot(syncId, j, selectedSlot, SlotActionType.SWAP, mc.player);
                        boolean flagx = false;

                        label143: {
                            boolean flag2;
                            try {
                                flagx = true;
                                if (!this.isReadyPearl(mc.player.getMainHandStack())) {
                                    flagx = false;
                                    break label143;
                                }

                                flag2 = this.usePearlFrom(Hand.MAIN_HAND, wallRotation);
                                flagx = false;
                            } finally {
                                if (flagx) {
                                    mc.interactionManager.clickSlot(syncId, j, selectedSlot, SlotActionType.SWAP, mc.player);
                                }
                            }

                            mc.interactionManager.clickSlot(syncId, j, selectedSlot, SlotActionType.SWAP, mc.player);
                            return flag2;
                        }

                        boolean flag2 = false;
                        mc.interactionManager.clickSlot(syncId, j, selectedSlot, SlotActionType.SWAP, mc.player);
                        return flag2;
                    }

                    return false;
                }
            }

            return false;
        }
    }

    private TargetPearl.Inner_md closestPearl(long lastTime) {
        TargetPearl.Inner_md inner = null;
        double maxValue = Double.MAX_VALUE;
        double minDistance = (double)this.minDistance.getValue().floatValue();

        for (TargetPearl.Inner_md inner2 : this.map11.values()) {
            if (!inner2.flag
                && inner2.dataPi != null
                && lastTime >= inner2.longValue2
                && lastTime < inner2.longValue
                && !this.isValidOwner(inner2.owner)) {
                double distance = mc.player.getEntityPos().distanceTo(inner2.dataPi.pos());
                if (distance >= minDistance && distance <= 120.0 && distance < maxValue) {
                    inner = inner2;
                    maxValue = distance;
                }
            }
        }

        return inner;
    }

    private static boolean isFinite(Vec3d velocity) {
        return Double.isFinite(velocity.x) && Double.isFinite(velocity.y) && Double.isFinite(velocity.z);
    }

    private TargetPearl.Data_pi predictLanding(Vec3d entityPos, Vec3d velocity, Entity player, boolean hasNoGravity) {
        if (isFinite(entityPos) && isFinite(velocity)) {
            Vec3d entityPos2 = entityPos;
            Vec3d velocity2 = velocity;
            double d0 = (double)mc.world.getBottomY() - 16.0;

            for (int ticks = 1; ticks <= 160; ticks++) {
                BlockPos pos = BlockPos.ofFloored(entityPos2);
                if (!mc.world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4) || entityPos2.y < d0) {
                    return null;
                }

                if (mc.world.getBlockState(pos).isOf(Blocks.BUBBLE_COLUMN)) {
                    return null;
                }

                double d1 = this.isInWater(entityPos2) ? 0.8 : 0.99;
                velocity2 = velocity2.add(0.0, hasNoGravity ? 0.0 : -0.03, 0.0).multiply(d1);
                Vec3d entityPos3 = entityPos2.add(velocity2);
                BlockHitResult hit = mc.world.raycast(new RaycastContext(entityPos2, entityPos3, ShapeType.COLLIDER, FluidHandling.NONE, player));
                if (hit != null && hit.getType() == Type.BLOCK) {
                    return new TargetPearl.Data_pi(hit.getPos(), hit.getSide(), ticks);
                }

                entityPos2 = entityPos3;
            }

            return null;
        } else {
            return null;
        }
    }

    private void resetState() {
        this.map11.clear();
        this.entityPos2 = null;
        this.zero5 = Vec3d.ZERO;
        this.lastTime11 = 0L;
        this.flag41 = false;
        this.longValue11 = 0L;
    }

    private boolean isValidOwner(Entity owner) {
        if (owner != null && owner != mc.player) {
            if (this.onlyAuraTarget.getValue()) {
                LivingEntity target = AttackAura.target;
                if (target == null || owner != target) {
                    return true;
                }
            }

            return this.ignoreFriends.getValue() && owner instanceof PlayerEntity player
                ? Client.get().friendManager().isFriend(player.getName().getString())
                : false;
        } else {
            return true;
        }
    }

    private static boolean isBetterThrow(TargetPearl.Data_pj data, TargetPearl.Data_pj data2) {
        if (data2 == null) {
            return true;
        } else {
            boolean flagx = data.errorSq() <= 2.25;
            boolean flag1 = data2.errorSq() <= 2.25;
            if (flagx != flag1) {
                return flagx;
            } else {
                return flagx ? data.errorSq() + (double)data.ticks() * 0.002 < data2.errorSq() + (double)data2.ticks() * 0.002 : data.errorSq() < data2.errorSq();
            }
        }
    }

    private TargetPearl.Data_pj refineThrow(Vec3d entityPos, Vec3d vec, TargetPearl.Data_pi data, TargetPearl.Data_pj data2) {
        TargetPearl.Data_pj data3 = data2;
        float[] afloat = new float[]{1.0F, 0.25F, 0.0625F};

        for (float f : afloat) {
            boolean flagx = true;

            while (flagx) {
                flagx = false;
                Rotation rotation = data3.rotation();

                for (int i = 0; i < 2; i++) {
                    for (int j : new int[]{-1, 1}) {
                        float yaw = rotation.yaw + (i == 0 ? (float)j * f : 0.0F);
                        float clamped = MathHelper.clamp(rotation.pitch + (i == 1 ? (float)j * f : 0.0F), -89.5F, 89.5F);
                        TargetPearl.Data_pj data4 = this.evaluateThrow(entityPos, vec, new Rotation(yaw, clamped), data);
                        if (data4 != null && isBetterThrow(data4, data3)) {
                            data3 = data4;
                            flagx = true;
                        }
                    }
                }
            }
        }

        return data3;
    }

    private static Vec3d directionFrom(float yaw, float pitch) {
        float f = pitch * (float) (Math.PI / 180.0);
        float f1 = -yaw * (float) (Math.PI / 180.0);
        float cos = MathHelper.cos((double)f1);
        float sin = MathHelper.sin((double)f1);
        float cos2 = MathHelper.cos((double)f);
        float sin2 = MathHelper.sin((double)f);
        return new Vec3d((double)(sin * cos2), (double)(-sin2), (double)(cos * cos2));
    }

    private boolean isReadyPearl(ItemStack mainHandStack) {
        return mainHandStack.isOf(Items.ENDER_PEARL) && !mc.player.getItemCooldownManager().isCoolingDown(mainHandStack);
    }

    private boolean hasReadyPearl() {
        if (!this.isReadyPearl(mc.player.getMainHandStack()) && !this.isReadyPearl(mc.player.getOffHandStack())) {
            PlayerInventory inventory = mc.player.getInventory();

            for (int i = 0; i < 36; i++) {
                if (this.isReadyPearl(inventory.getStack(i))) {
                    return true;
                }
            }

            return false;
        } else {
            return true;
        }
    }

    private void updatePearls(long now) {
        this.map11.entrySet().removeIf(entry -> now >= entry.getValue().longValue && mc.world.getEntityById(entry.getKey()) == null);

        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof EnderPearlEntity) {
                EnderPearlEntity entity2 = (EnderPearlEntity)entity;
                if (entity2.isAlive()) {
                    TargetPearl.Inner_md ifAbsent = this.map11
                        .computeIfAbsent(entity2.getId(), var4x -> new TargetPearl.Inner_md(this.ownerOf(entity2), now + 2000L));
                    if (!ifAbsent.flag) {
                        if (ifAbsent.owner == null) {
                            ifAbsent.owner = entity2.getOwner();
                        }

                        TargetPearl.Data_pi data = this.predictLanding(
                            entity2.getEntityPos(), entity2.getVelocity(), entity2, entity2.hasNoGravity()
                        );
                        if (data != null) {
                            ifAbsent.dataPi = data;
                            ifAbsent.longValue = now + (long)data.ticks() * 50L + 2000L;
                        }
                    }
                }
            }
        }
    }

    private Entity ownerOf(EnderPearlEntity entity) {
        Entity owner = entity.getOwner();
        if (owner != null) {
            return owner;
        } else {
            PlayerEntity player = null;
            double squaredDistance = 16.0;

            for (PlayerEntity player2 : mc.world.getPlayers()) {
                double squaredDistance2 = player2.squaredDistanceTo(entity);
                if (squaredDistance2 < squaredDistance) {
                    squaredDistance = squaredDistance2;
                    player = player2;
                }
            }

            return player;
        }
    }

    private TargetPearl.Data_pj evaluateThrow(Vec3d entityPos, Vec3d vec, Rotation rotation, TargetPearl.Data_pi data) {
        Vec3d vec2 = directionFrom(rotation.yaw, rotation.pitch);
        Vec3d velocity = vec2.multiply(1.5).add(vec);
        TargetPearl.Data_pi data2 = this.predictLanding(entityPos, velocity, mc.player, false);
        if (data2 == null) {
            return null;
        } else {
            double squaredDistance = data2.pos().squaredDistanceTo(data.pos());
            return new TargetPearl.Data_pj(rotation, squaredDistance, data2.ticks());
        }
    }

    private boolean isInWater(Vec3d entityPos) {
        Box box = new Box(
                entityPos.x - 0.125, entityPos.y, entityPos.z - 0.125, entityPos.x + 0.125, entityPos.y + 0.25, entityPos.z + 0.125
            )
            .contract(0.001);

        for (BlockPos pos : BlockPos.iterate(
            MathHelper.floor(box.minX),
            MathHelper.floor(box.minY),
            MathHelper.floor(box.minZ),
            MathHelper.floor(box.maxX),
            MathHelper.floor(box.maxY),
            MathHelper.floor(box.maxZ)
        )) {
            FluidState fluidState = mc.world.getFluidState(pos);
            if (fluidState.isIn(FluidTags.WATER)
                && (double)((float)pos.getY() + fluidState.getHeight(mc.world, pos)) >= box.minY) {
                return true;
            }
        }

        return false;
    }

    private boolean usePearlFrom(Hand mainHand, Rotation wallRotation) {
        ActionResult actionResult = ((InteractItemAccess)mc.interactionManager).zelesta$interactItemWithRotation(mc.player, mainHand, wallRotation);
        if (!actionResult.isAccepted()) {
            return false;
        } else {
            mc.player.swingHand(mainHand);
            if (this.stopMotion.getValue()) {
                mc.player.setVelocity(0.0, 0.0, 0.0);
            }

            if (this.pauseAura.getValue()) {
                AttackAura.stoptick = 5;
            }

            return true;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            long now = System.currentTimeMillis();
            Vec3d entityPos = mc.player.getEntityPos();
            this.zero5 = this.entityPos2 == null ? Vec3d.ZERO : entityPos.subtract(this.entityPos2);
            this.entityPos2 = entityPos;
            this.updatePearls(now);
            if (mc.currentScreen == null
                && !mc.player.isSpectator()
                && !mc.player.isGliding()
                && (!(this.minHealth.getValue() > 0.0F) || !(mc.player.getHealth() + mc.player.getAbsorptionAmount() < this.minHealth.getValue()))) {
                if (this.longValue11 > 0L && now >= this.longValue11) {
                    this.flag41 = false;
                    this.longValue11 = 0L;
                }

                if (this.throwInWeb.getValue()) {
                    BlockPos blockPos = mc.player.getBlockPos();
                    boolean flagx = mc.world.getBlockState(blockPos).isOf(Blocks.COBWEB)
                        || mc.world.getBlockState(blockPos.up()).isOf(Blocks.COBWEB);
                    if (flagx && this.cooldownTimer9.finished(1500.0) && this.throwPearl(new Rotation(mc.player.getYaw(), mc.player.getPitch()))
                        )
                     {
                        this.lastTime11 = now;
                        this.cooldownTimer9.reset();
                        return;
                    }
                }

                this.tryThrow(now);
            }
        }
    }

    @Override
    public void onDisable() {
        this.resetState();
        super.onDisable();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_pi(Vec3d pos, Direction face, int ticks) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_pj(Rotation rotation, double errorSq, int ticks) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_md {
        private Entity owner;
        private TargetPearl.Data_pi dataPi;
        private long longValue;
        private long longValue2;
        private boolean flag;

        private Inner_md(Entity owner, long var2) {
            this.owner = owner;
            this.longValue = var2;
        }
    }
}

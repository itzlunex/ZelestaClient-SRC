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
    private static final long LONG_VALUE = 300L;
    private static final long LONG_VALUE_2 = 2000L;
    private static final long LONG_VALUE_3 = 250L;
    private static final long LONG_VALUE_4 = 50L;
    private static final int INT_VALUE = 160;
    private static final double DOUBLE_VALUE = 1.5;
    private static final double DOUBLE_VALUE_2 = 120.0;
    private static final double DOUBLE_VALUE_3 = 2.25;
    private static final double DOUBLE_VALUE_4 = 6.25;
    private static final double DOUBLE_VALUE_5 = 0.5;
    private static final double DOUBLE_VALUE_6 = 16.0;
    private final NumberSetting minDistance = new NumberSetting(this, "Min distance", 10.0F, 8.0F, 20.0F, 1.0F);
    private final NumberSetting minHealth = new NumberSetting(this, "Min health", 0.0F, 0.0F, 20.0F, 0.5F);
    private final BooleanSetting ignoreFriends = new BooleanSetting(this, "Ignore friends", true);
    private final BooleanSetting onlyAuraTarget = new BooleanSetting(this, "Only aura target", false);
    private final BooleanSetting stopMotion = new BooleanSetting(this, "Stop motion", false);
    private final BooleanSetting pauseAura = new BooleanSetting(this, "Pause aura", false);
    private final BooleanSetting throwInWeb = new BooleanSetting(this, "Throw in web", true);
    private final Map<Integer, TargetPearl.Inner_md> map = new HashMap<>();
    private final CooldownTimer cooldownTimer = new CooldownTimer();
    private Vec3d vec3d;
    private Vec3d vec3d2 = Vec3d.ZERO;
    private long longValue;
    private long longValue2;
    private boolean flag;
    private float floatValue;

    public static TargetPearl get() {
        return Modules.get(TargetPearl.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if (this.flag && mc.player != null && mc.world != null) {
            MovementUtil.fixMovement(var1, mc.player.getYaw(), this.floatValue);
        }
    }

    private TargetPearl.Data_pj priv_ldy(Vec3d var1, Vec3d var2, TargetPearl.Data_pi var3) {
        Vec3d vec3dx = var3.face() == null
            ? var3.pos()
            : var3.pos()
                .add(
                    (double)(-var3.face().getOffsetX()) * 0.04, (double)(-var3.face().getOffsetY()) * 0.04, (double)(-var3.face().getOffsetZ()) * 0.04
                );
        float f = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(vec3dx.z - var1.z, vec3dx.x - var1.x)) - 90.0);
        TargetPearl.Data_pj targetpearl$data_pj = null;

        for (float f1 = -89.0F; f1 <= 89.0F; f1 += 2.0F) {
            TargetPearl.Data_pj targetpearl$data_pj1 = this.priv_ndy(var1, var2, new Rotation(f, f1), var3);
            if (targetpearl$data_pj1 != null && priv_ydy(targetpearl$data_pj1, targetpearl$data_pj)) {
                targetpearl$data_pj = targetpearl$data_pj1;
            }
        }

        if (targetpearl$data_pj == null) {
            return null;
        } else {
            TargetPearl.Data_pj targetpearl$data_pj2 = this.priv_mdy(var1, var2, var3, targetpearl$data_pj);
            double d0 = mc.player.getEntityPos().distanceTo(var3.pos()) * 0.5;
            return targetpearl$data_pj2.errorSq() <= Math.max(6.25, d0 * d0) ? targetpearl$data_pj2 : null;
        }
    }

    private void priv_gdy(long var1) {
        if (var1 - this.longValue >= 300L && this.priv_tdz() && !mc.player.isUsingItem()) {
            TargetPearl.Inner_md targetpearl$inner_md = this.priv_fdy(var1);
            if (targetpearl$inner_md != null) {
                Vec3d vec3dx = mc.player.getEyePos().add(0.0, -0.1, 0.0);
                Vec3d vec3d1 = new Vec3d(this.vec3d2.x, mc.player.isOnGround() ? 0.0 : this.vec3d2.y, this.vec3d2.z);
                TargetPearl.Data_pj targetpearl$data_pj = this.priv_ldy(vec3dx, vec3d1, targetpearl$inner_md.dataPi);
                if (targetpearl$data_pj == null) {
                    targetpearl$inner_md.longValue2 = var1 + 250L;
                } else {
                    this.flag = true;
                    this.floatValue = targetpearl$data_pj.rotation().yaw;
                    if (this.priv_jdz(targetpearl$data_pj.rotation())) {
                        targetpearl$inner_md.flag = true;
                        this.longValue = var1;
                        this.longValue2 = var1 + 50L;
                    } else {
                        this.flag = false;
                        this.longValue2 = 0L;
                    }
                }
            }
        }
    }

    private boolean priv_jdz(Rotation var1) {
        if (this.priv_cdz(mc.player.getMainHandStack())) {
            return this.priv_hdz(Hand.MAIN_HAND, var1);
        } else if (this.priv_cdz(mc.player.getOffHandStack())) {
            return this.priv_hdz(Hand.OFF_HAND, var1);
        } else {
            PlayerInventory playerinventory = mc.player.getInventory();
            int i = playerinventory.getSelectedSlot();

            for (int j = 0; j < 36; j++) {
                if (this.priv_cdz(playerinventory.getStack(j))) {
                    if (j < 9) {
                        playerinventory.setSelectedSlot(j);

                        boolean flag1;
                        try {
                            flag1 = this.priv_hdz(Hand.MAIN_HAND, var1);
                        } finally {
                            playerinventory.setSelectedSlot(i);
                            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
                        }

                        return flag1;
                    }

                    if (mc.player.currentScreenHandler == mc.player.playerScreenHandler) {
                        int k = mc.player.playerScreenHandler.syncId;
                        mc.interactionManager.clickSlot(k, j, i, SlotActionType.SWAP, mc.player);
                        boolean flagx = false;

                        label143: {
                            boolean flag2;
                            try {
                                flagx = true;
                                if (!this.priv_cdz(mc.player.getMainHandStack())) {
                                    flagx = false;
                                    break label143;
                                }

                                flag2 = this.priv_hdz(Hand.MAIN_HAND, var1);
                                flagx = false;
                            } finally {
                                if (flagx) {
                                    mc.interactionManager.clickSlot(k, j, i, SlotActionType.SWAP, mc.player);
                                }
                            }

                            mc.interactionManager.clickSlot(k, j, i, SlotActionType.SWAP, mc.player);
                            return flag2;
                        }

                        boolean flag2 = false;
                        mc.interactionManager.clickSlot(k, j, i, SlotActionType.SWAP, mc.player);
                        return flag2;
                    }

                    return false;
                }
            }

            return false;
        }
    }

    private TargetPearl.Inner_md priv_fdy(long var1) {
        TargetPearl.Inner_md targetpearl$inner_md = null;
        double d0 = Double.MAX_VALUE;
        double d1 = (double)this.minDistance.getValue().floatValue();

        for (TargetPearl.Inner_md targetpearl$inner_md1 : this.map.values()) {
            if (!targetpearl$inner_md1.flag
                && targetpearl$inner_md1.dataPi != null
                && var1 >= targetpearl$inner_md1.longValue2
                && var1 < targetpearl$inner_md1.longValue
                && !this.priv_pdy(targetpearl$inner_md1.entity)) {
                double d2 = mc.player.getEntityPos().distanceTo(targetpearl$inner_md1.dataPi.pos());
                if (d2 >= d1 && d2 <= 120.0 && d2 < d0) {
                    targetpearl$inner_md = targetpearl$inner_md1;
                    d0 = d2;
                }
            }
        }

        return targetpearl$inner_md;
    }

    private static boolean priv_bdz(Vec3d var0) {
        return Double.isFinite(var0.x) && Double.isFinite(var0.y) && Double.isFinite(var0.z);
    }

    private TargetPearl.Data_pi priv_aady(Vec3d var1, Vec3d var2, Entity var3, boolean var4) {
        if (priv_bdz(var1) && priv_bdz(var2)) {
            Vec3d vec3dx = var1;
            Vec3d vec3d1 = var2;
            double d0 = (double)mc.world.getBottomY() - 16.0;

            for (int i = 1; i <= 160; i++) {
                BlockPos blockpos = BlockPos.ofFloored(vec3dx);
                if (!mc.world.isChunkLoaded(blockpos.getX() >> 4, blockpos.getZ() >> 4) || vec3dx.y < d0) {
                    return null;
                }

                if (mc.world.getBlockState(blockpos).isOf(Blocks.BUBBLE_COLUMN)) {
                    return null;
                }

                double d1 = this.priv_bbdy(vec3dx) ? 0.8 : 0.99;
                vec3d1 = vec3d1.add(0.0, var4 ? 0.0 : -0.03, 0.0).multiply(d1);
                Vec3d vec3d2x = vec3dx.add(vec3d1);
                BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(vec3dx, vec3d2x, ShapeType.COLLIDER, FluidHandling.NONE, var3));
                if (blockhitresult != null && blockhitresult.getType() == Type.BLOCK) {
                    return new TargetPearl.Data_pi(blockhitresult.getPos(), blockhitresult.getSide(), i);
                }

                vec3dx = vec3d2x;
            }

            return null;
        } else {
            return null;
        }
    }

    private void priv_vdy() {
        this.map.clear();
        this.vec3d = null;
        this.vec3d2 = Vec3d.ZERO;
        this.longValue = 0L;
        this.flag = false;
        this.longValue2 = 0L;
    }

    private boolean priv_pdy(Entity var1) {
        if (var1 != null && var1 != mc.player) {
            if (this.onlyAuraTarget.getValue()) {
                LivingEntity livingentity = AttackAura.target;
                if (livingentity == null || var1 != livingentity) {
                    return true;
                }
            }

            return this.ignoreFriends.getValue() && var1 instanceof PlayerEntity playerentity
                ? Client.get().friendManager().isFriend(playerentity.getName().getString())
                : false;
        } else {
            return true;
        }
    }

    private static boolean priv_ydy(TargetPearl.Data_pj var0, TargetPearl.Data_pj var1) {
        if (var1 == null) {
            return true;
        } else {
            boolean flagx = var0.errorSq() <= 2.25;
            boolean flag1 = var1.errorSq() <= 2.25;
            if (flagx != flag1) {
                return flagx;
            } else {
                return flagx ? var0.errorSq() + (double)var0.ticks() * 0.002 < var1.errorSq() + (double)var1.ticks() * 0.002 : var0.errorSq() < var1.errorSq();
            }
        }
    }

    private TargetPearl.Data_pj priv_mdy(Vec3d var1, Vec3d var2, TargetPearl.Data_pi var3, TargetPearl.Data_pj var4) {
        TargetPearl.Data_pj targetpearl$data_pj = var4;
        float[] afloat = new float[]{1.0F, 0.25F, 0.0625F};

        for (float f : afloat) {
            boolean flagx = true;

            while (flagx) {
                flagx = false;
                Rotation rotation = targetpearl$data_pj.rotation();

                for (int i = 0; i < 2; i++) {
                    for (int j : new int[]{-1, 1}) {
                        float f1 = rotation.yaw + (i == 0 ? (float)j * f : 0.0F);
                        float f2 = MathHelper.clamp(rotation.pitch + (i == 1 ? (float)j * f : 0.0F), -89.5F, 89.5F);
                        TargetPearl.Data_pj targetpearl$data_pj1 = this.priv_ndy(var1, var2, new Rotation(f1, f2), var3);
                        if (targetpearl$data_pj1 != null && priv_ydy(targetpearl$data_pj1, targetpearl$data_pj)) {
                            targetpearl$data_pj = targetpearl$data_pj1;
                            flagx = true;
                        }
                    }
                }
            }
        }

        return targetpearl$data_pj;
    }

    private static Vec3d priv_adz(float var0, float var1) {
        float f = var1 * (float) (Math.PI / 180.0);
        float f1 = -var0 * (float) (Math.PI / 180.0);
        float f2 = MathHelper.cos((double)f1);
        float f3 = MathHelper.sin((double)f1);
        float f4 = MathHelper.cos((double)f);
        float f5 = MathHelper.sin((double)f);
        return new Vec3d((double)(f3 * f4), (double)(-f5), (double)(f2 * f4));
    }

    private boolean priv_cdz(ItemStack var1) {
        return var1.isOf(Items.ENDER_PEARL) && !mc.player.getItemCooldownManager().isCoolingDown(var1);
    }

    private boolean priv_tdz() {
        if (!this.priv_cdz(mc.player.getMainHandStack()) && !this.priv_cdz(mc.player.getOffHandStack())) {
            PlayerInventory playerinventory = mc.player.getInventory();

            for (int i = 0; i < 36; i++) {
                if (this.priv_cdz(playerinventory.getStack(i))) {
                    return true;
                }
            }

            return false;
        } else {
            return true;
        }
    }

    private void priv_ody(long var1) {
        this.map.entrySet().removeIf(var2 -> var1 >= var2.getValue().longValue && mc.world.getEntityById(var2.getKey()) == null);

        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof EnderPearlEntity) {
                EnderPearlEntity enderpearlentity = (EnderPearlEntity)entity;
                if (enderpearlentity.isAlive()) {
                    TargetPearl.Inner_md targetpearl$inner_md = this.map
                        .computeIfAbsent(enderpearlentity.getId(), var4x -> new TargetPearl.Inner_md(this.priv_wdy(enderpearlentity), var1 + 2000L));
                    if (!targetpearl$inner_md.flag) {
                        if (targetpearl$inner_md.entity == null) {
                            targetpearl$inner_md.entity = enderpearlentity.getOwner();
                        }

                        TargetPearl.Data_pi targetpearl$data_pi = this.priv_aady(
                            enderpearlentity.getEntityPos(), enderpearlentity.getVelocity(), enderpearlentity, enderpearlentity.hasNoGravity()
                        );
                        if (targetpearl$data_pi != null) {
                            targetpearl$inner_md.dataPi = targetpearl$data_pi;
                            targetpearl$inner_md.longValue = var1 + (long)targetpearl$data_pi.ticks() * 50L + 2000L;
                        }
                    }
                }
            }
        }
    }

    private Entity priv_wdy(EnderPearlEntity var1) {
        Entity entity = var1.getOwner();
        if (entity != null) {
            return entity;
        } else {
            PlayerEntity playerentity = null;
            double d0 = 16.0;

            for (PlayerEntity playerentity1 : mc.world.getPlayers()) {
                double d1 = playerentity1.squaredDistanceTo(var1);
                if (d1 < d0) {
                    d0 = d1;
                    playerentity = playerentity1;
                }
            }

            return playerentity;
        }
    }

    private TargetPearl.Data_pj priv_ndy(Vec3d var1, Vec3d var2, Rotation var3, TargetPearl.Data_pi var4) {
        Vec3d vec3dx = priv_adz(var3.yaw, var3.pitch);
        Vec3d vec3d1 = vec3dx.multiply(1.5).add(var2);
        TargetPearl.Data_pi targetpearl$data_pi = this.priv_aady(var1, vec3d1, mc.player, false);
        if (targetpearl$data_pi == null) {
            return null;
        } else {
            double d0 = targetpearl$data_pi.pos().squaredDistanceTo(var4.pos());
            return new TargetPearl.Data_pj(var3, d0, targetpearl$data_pi.ticks());
        }
    }

    private boolean priv_bbdy(Vec3d var1) {
        Box box = new Box(
                var1.x - 0.125, var1.y, var1.z - 0.125, var1.x + 0.125, var1.y + 0.25, var1.z + 0.125
            )
            .contract(0.001);

        for (BlockPos blockpos : BlockPos.iterate(
            MathHelper.floor(box.minX),
            MathHelper.floor(box.minY),
            MathHelper.floor(box.minZ),
            MathHelper.floor(box.maxX),
            MathHelper.floor(box.maxY),
            MathHelper.floor(box.maxZ)
        )) {
            FluidState fluidstate = mc.world.getFluidState(blockpos);
            if (fluidstate.isIn(FluidTags.WATER)
                && (double)((float)blockpos.getY() + fluidstate.getHeight(mc.world, blockpos)) >= box.minY) {
                return true;
            }
        }

        return false;
    }

    private boolean priv_hdz(Hand var1, Rotation var2) {
        ActionResult actionresult = ((InteractItemAccess)mc.interactionManager).zelesta$interactItemWithRotation(mc.player, var1, var2);
        if (!actionresult.isAccepted()) {
            return false;
        } else {
            mc.player.swingHand(var1);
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
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_vdy();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            long i = System.currentTimeMillis();
            Vec3d vec3dx = mc.player.getEntityPos();
            this.vec3d2 = this.vec3d == null ? Vec3d.ZERO : vec3dx.subtract(this.vec3d);
            this.vec3d = vec3dx;
            this.priv_ody(i);
            if (mc.currentScreen == null
                && !mc.player.isSpectator()
                && !mc.player.isGliding()
                && (!(this.minHealth.getValue() > 0.0F) || !(mc.player.getHealth() + mc.player.getAbsorptionAmount() < this.minHealth.getValue()))) {
                if (this.longValue2 > 0L && i >= this.longValue2) {
                    this.flag = false;
                    this.longValue2 = 0L;
                }

                if (this.throwInWeb.getValue()) {
                    BlockPos blockpos = mc.player.getBlockPos();
                    boolean flagx = mc.world.getBlockState(blockpos).isOf(Blocks.COBWEB)
                        || mc.world.getBlockState(blockpos.up()).isOf(Blocks.COBWEB);
                    if (flagx && this.cooldownTimer.finished(1500.0) && this.priv_jdz(new Rotation(mc.player.getYaw(), mc.player.getPitch()))
                        )
                     {
                        this.longValue = i;
                        this.cooldownTimer.reset();
                        return;
                    }
                }

                this.priv_gdy(i);
            }
        }
    }

    @Override
    public void onDisable() {
        this.priv_vdy();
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
        private Entity entity;
        private TargetPearl.Data_pi dataPi;
        private long longValue;
        private long longValue2;
        private boolean flag;

        private Inner_md(Entity var1, long var2) {
            this.entity = var1;
            this.longValue = var2;
        }
    }
}

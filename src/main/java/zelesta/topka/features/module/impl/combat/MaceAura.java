package zelesta.topka.features.module.impl.combat;

import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.engine.Client;
import zelesta.engine.PreLaunch;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.combat.aura.rotation.PredictRotation;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.math.RotationMathUtil;
import zelesta.topka.other.utils.other.CooldownTimer;
import zelesta.topka.other.utils.player.ArmorSwapUtil;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "Mace Aura",
    desc = "Auto mace smash loop",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class MaceAura extends Module {
    private static volatile boolean nativeModuleGate = true;
    public final MultiModeSetting targets = new MultiModeSetting(
        this, "Targets", new BooleanSetting("Players", true), new BooleanSetting("Hostiles", true), new BooleanSetting("Animals", false)
    );
    public final NumberSetting range = new NumberSetting(this, "Range", 24.0F, 6.0F, 64.0F, 1.0F);
    public final NumberSetting attackRange = new NumberSetting(this, "Attack range", 3.0F, 2.5F, 6.0F, 0.1F);
    public final BooleanSetting autoWindCharge = new BooleanSetting(this, "Auto wind charge", true);
    public final NumberSetting launchRange = new NumberSetting(this, "Launch range", 3.0F, 1.0F, 6.0F, 0.5F).setVisible(this.autoWindCharge::getValue);
    public final BooleanSetting ceilingCheck = new BooleanSetting(this, "Ceiling check", true).setVisible(this.autoWindCharge::getValue);
    public final ModeSetting swapMode = new ModeSetting(this, "Swap mode", "Silent", "Legit");
    public final BooleanSetting swapBack = new BooleanSetting(this, "Swap back", true).setVisible(() -> this.swapMode.is("Legit"));
    public final BooleanSetting pauseWhileEating = new BooleanSetting(this, "Pause while eating", true);
    public final BooleanSetting disableAfterAttack = new BooleanSetting(this, "Disable after attack", false);
    public final NumberSetting smashCharge = new NumberSetting(this, "Smash charge", 0.0F, 0.0F, 1.0F, 0.05F);
    private static final int INT_VALUE_31 = 19;
    private static final double DOUBLE_VALUE_36 = 1.5;
    private static final float FLOAT_VALUE_12 = 80.0F;
    private static final float FLOAT_VALUE_13 = 0.8F;
    private static final float FLOAT_VALUE_14 = 1.0F;
    private static final float FLOAT_VALUE_15 = 0.85F;
    private static final int INT_VALUE_32 = 4;
    private static final long LONG_VALUE_16 = 150L;
    private static final double DOUBLE_VALUE_37 = 0.6;
    private static final int INT_VALUE_33 = 2;
    private MaceAura.Mode_hj ground = MaceAura.Mode_hj.GROUND;
    private LivingEntity currentTarget;
    private float yaw5;
    private float pitch2;
    private float floatValue3;
    private float floatValue4;
    private boolean flag31;
    private boolean flag32;
    private int intValue19;
    private double doubleValue4;
    private Vec3d zero4 = Vec3d.ZERO;
    private Vec3d entityPos;
    private int intValue20;
    private int selectedSlot7 = -1;
    private boolean flag33;
    private final CooldownTimer cooldownTimer7 = new CooldownTimer();

    public LivingEntity currentTarget() {
        return this.currentTarget;
    }

    public static MaceAura get() {
        return Modules.get(MaceAura.class);
    }

    private void rotateTo(Vec3d aimPoint, float var2) {
        if (aimPoint != null) {
            Vec2f vecTAKSA1 = RotationMathUtil.getVecTAKSA1(aimPoint);
            this.rotateSmoothly(vecTAKSA1.x, vecTAKSA1.y, var2);
        }
    }

    private boolean canHitWithRotation(float yaw, float pitch) {
        Vec3d eyePos = mc.player.getEyePos();
        Box box = this.currentTarget.getBoundingBox().expand(0.1);
        boolean isPresent;
        if (!box.contains(eyePos)) {
            isPresent = box.raycast(
                    eyePos, eyePos.add(Vec3d.fromPolar(pitch, yaw).multiply((double)this.attackRange.getValue().floatValue() + 0.5))
                )
                .isPresent();
        } else {
            isPresent = true;
        }

        return isPresent;
    }

    private void lookDown() {
        this.floatValue3 = 0.0F;
        this.floatValue4 = 0.0F;
        Rotation rotation = new Rotation(mc.player.getYaw(), 90.0F);
        RotationComponent.update(rotation, 180.0F, 0.0F, 45.0F, 0.0F, 1, 19, false);
    }

    private boolean isTargetVisible() {
        Vec3d eyePos = mc.player.getEyePos();
        boolean flagx;
        if (mc.world
                .raycast(new RaycastContext(eyePos, eyePos.add(0.0, 3.0, 0.0), ShapeType.COLLIDER, FluidHandling.NONE, mc.player))
                .getType()
            == Type.MISS) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private Vec3d aimPoint() {
        Vec3d eyePos = this.currentTarget.getEyePos();
        Vec3d eyePos2;
        if (this.intValue20 >= 2) {
            double velocityLength = Math.max(mc.player.getVelocity().length(), 0.5);
            double distance = mc.player.getEyePos().distanceTo(eyePos);
            double d0 = Math.min(10.0, distance / velocityLength);
            eyePos2 = eyePos.add(this.zero4.x * d0, 0.0, this.zero4.z * d0);
        } else {
            eyePos2 = eyePos;
        }

        return eyePos2;
    }

    private double targetDistance() {
        return mc.player != null && this.currentTarget != null ? (double)mc.player.distanceTo(this.currentTarget) : Double.MAX_VALUE;
    }

    private void useWindCharge() {
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        int slot = this.findSlot(Items.WIND_CHARGE, true);
        int slot2 = slot != -1 ? slot : this.findSlot(Items.WIND_CHARGE, false);
        if (slot2 != -1) {
            boolean bl = slot == -1;
            int syncId = mc.player.playerScreenHandler.syncId;
            if (!bl) {
                if (slot2 != selectedSlot) {
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot2));
                }
            } else {
                mc.interactionManager.clickSlot(syncId, slot2, selectedSlot, SlotActionType.SWAP, mc.player);
            }

            InventoryUtil.sendSequencedPacket(n -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, n, this.yaw5, this.pitch2));
            if (!bl) {
                if (slot2 != selectedSlot) {
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
                }
            } else {
                mc.interactionManager.clickSlot(syncId, slot2, selectedSlot, SlotActionType.SWAP, mc.player);
            }
        }
    }

    private void performAttack() {
        this.releaseJump();
        if (this.swapBack.getValue()) {
            this.restoreSlot();
        }

        if (this.charged() && this.findMaceSlot() != -1 && !(this.targetDistance() > (double)this.launchRange.getValue().floatValue()) && this.canUseWindCharge()) {
            this.flag32 = true;
            this.intValue19 = 0;
            this.ground = MaceAura.Mode_hj.JUMP;
            this.lookDown();
            this.pressJump();
        } else {
            this.rotateTo(this.aimPoint(), 0.8F);
        }
    }

    private void tickStateMachine(double y) {
        if (mc.player.isOnGround() || y > 0.0 || y == 0.0) {
            this.doubleValue4 = mc.player.getY();
        }

        this.currentTarget = this.findTarget();
        if (this.currentTarget != null && !this.isUsingItemInFluid()) {
            this.updateTargetVelocity();
            if (!this.shouldDeployElytra()) {
                if (mc.player.isOnGround() && this.ground != MaceAura.Mode_hj.JUMP) {
                    this.resetToGround();
                }

                if (!mc.player.isOnGround() && this.ground == MaceAura.Mode_hj.GROUND) {
                    this.ground = MaceAura.Mode_hj.AIR;
                }

                if (this.ground != MaceAura.Mode_hj.GROUND) {
                    AttackAura.stoptick = Math.max(AttackAura.stoptick, 2);
                }

                int i = this.ground.ordinal();
                if (i != 0) {
                    if (i != 1) {
                        if (i - 1 == 1) {
                            this.tickAttack(y);
                        }
                    } else {
                        this.tickGround(y);
                    }
                } else {
                    this.performAttack();
                }
            }
        } else {
            this.releaseJump();
            if (this.currentTarget == null) {
                this.entityPos = null;
            }

            if (mc.player.isOnGround()) {
                this.resetToGround();
            }
        }
    }

    private double distanceToTarget(LivingEntity currentTarget) {
        return this.distanceToHitbox(mc.player.getEyePos(), currentTarget);
    }

    private void rotateSmoothly(float x, float y, float var3) {
        float yaw = mc.player.getYaw();
        float pitch = mc.player.getPitch();
        float f2 = MathHelper.wrapDegrees(x - yaw);
        float y2 = MathHelper.clamp(y, -90.0F, 90.0F);
        this.floatValue3 = MathHelper.lerp(0.85F, this.floatValue3, PredictRotation.towards(f2, var3, 1.2F));
        this.floatValue4 = MathHelper.lerp(0.85F, this.floatValue4, PredictRotation.towards(y2 - pitch, var3, 0.8F));
        Rotation rotation = new Rotation(
            MathHelper.clamp(this.floatValue3, -Math.abs(f2), Math.abs(f2)) + yaw,
            MathHelper.clamp(pitch + MathHelper.clamp(this.floatValue4, -Math.abs(y2 - pitch), Math.abs(y2 - pitch)), -90.0F, 90.0F)
        );
        RotationComponent.update(rotation, 180.0F, 0.0F, 45.0F, 0.0F, 1, 19, false);
    }

    private boolean hasDensity(ItemStack stack) {
        boolean flagx;
        if (mc.world
                .getRegistryManager()
                .getOrThrow(RegistryKeys.ENCHANTMENT)
                .getEntry(Enchantments.WIND_BURST.getValue())
                .map(reference -> EnchantmentHelper.getLevel(reference, stack))
                .orElse(0)
            <= 0) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private void restoreSlot() {
        if (this.flag33 && this.selectedSlot7 != -1 && mc.player != null && mc.interactionManager != null) {
            mc.player.getInventory().setSelectedSlot(this.selectedSlot7);
            mc.interactionManager.syncSelectedSlot();
        }

        this.flag33 = false;
        this.selectedSlot7 = -1;
    }

    private void equipMace() {
        if (!mc.player.getMainHandStack().isOf(Items.MACE)) {
            int maceSlot = this.findMaceSlot();
            if (maceSlot != -1 && maceSlot < 9) {
                if (!this.flag33) {
                    this.selectedSlot7 = mc.player.getInventory().getSelectedSlot();
                }

                this.flag33 = true;
                mc.player.getInventory().setSelectedSlot(maceSlot);
                mc.interactionManager.syncSelectedSlot();
                return;
            }

            this.moveMaceToHotbar();
        }
    }

    private void updateTargetVelocity() {
        Vec3d entityPos = this.currentTarget.getEntityPos();
        if (this.entityPos == null) {
            this.zero4 = Vec3d.ZERO;
            this.intValue20 = 0;
        } else {
            Vec3d vec = entityPos.subtract(this.entityPos);
            this.zero4 = this.zero4.multiply(0.6).add(vec.multiply(0.4));
            int i = this.intValue20;
            if (i < 40) {
                this.intValue20++;
            }
        }

        this.entityPos = entityPos;
    }

    private double distanceToHitbox(Vec3d eyePos, LivingEntity currentTarget) {
        if (eyePos != null && currentTarget != null) {
            Box box = currentTarget.getBoundingBox();
            double x = MathHelper.clamp(eyePos.x, box.minX, box.maxX);
            double y = MathHelper.clamp(eyePos.y, box.minY, box.maxY);
            double z = MathHelper.clamp(eyePos.z, box.minZ, box.maxZ);
            return eyePos.distanceTo(new Vec3d(x, y, z));
        } else {
            return Double.MAX_VALUE;
        }
    }

    private boolean isUsingItemInFluid() {
        boolean flag1;
        if (mc.player.isTouchingWater() || mc.player.isInLava()) {
            flag1 = true;
        } else if (this.pauseWhileEating.getValue() && mc.player.isUsingItem()) {
            ItemStack activeItem = mc.player.getActiveItem();
            boolean flagx;
            if (!activeItem.contains(DataComponentTypes.FOOD) && !activeItem.contains(DataComponentTypes.POTION_CONTENTS)) {
                flagx = false;
            } else {
                flagx = true;
            }

            flag1 = flagx;
        } else {
            flag1 = false;
        }

        return flag1;
    }

    private void moveMaceToHotbar() {
        if (this.cooldownTimer7.finished(150.0)) {
            int maceSlot = this.findMaceSlot();
            if (maceSlot >= 9) {
                mc.interactionManager
                    .clickSlot(mc.player.playerScreenHandler.syncId, maceSlot, mc.player.getInventory().getSelectedSlot(), SlotActionType.SWAP, mc.player);
                this.cooldownTimer7.reset();
            }
        }
    }

    private int findSlot(Item windCharge, boolean var2) {
        int k;
        if (!var2) {
            k = 36;
        } else {
            k = 9;
        }

        int j1 = 0;

        int k1;
        while (true) {
            if (j1 >= k) {
                k1 = -1;
                break;
            }

            if (mc.player.getInventory().getStack(j1).isOf(windCharge)) {
                k1 = j1;
                break;
            }

            j1++;
        }

        return k1;
    }

    private void resetState() {
        this.currentTarget = null;
        this.ground = MaceAura.Mode_hj.GROUND;
        this.floatValue3 = 0.0F;
        this.floatValue4 = 0.0F;
        this.flag32 = false;
        this.intValue19 = 0;
        this.flag33 = false;
        this.selectedSlot7 = -1;
        this.intValue20 = 0;
        this.zero4 = Vec3d.ZERO;
        this.entityPos = null;
    }

    private void releaseJump() {
        if (this.flag31) {
            mc.options.jumpKey.setPressed(false);
            this.flag31 = false;
        }
    }

    private void tickGround(double y) {
        this.intValue19++;
        if (this.flag32) {
            this.lookDown();
        }

        if (mc.player.isOnGround()) {
            if (this.intValue19 > 4) {
                this.releaseJump();
                this.resetToGround();
            }
        } else {
            this.releaseJump();
            if (this.flag32 && y > 0.0) {
                float pitch = this.pitch2;
                if (pitch > 80.0F || pitch == 80.0F) {
                    this.useWindCharge();
                    this.flag32 = false;
                }
            }

            if (!this.flag32 || !(y > 0.0) && (y == 0.0 || 0.0 > y)) {
                this.flag32 = false;
                this.ground = MaceAura.Mode_hj.AIR;
            }
        }
    }

    private boolean shouldDeployElytra() {
        if (!mc.player.isOnGround() && !ArmorSwapUtil.isChestEquippedWith(Items.ELYTRA) && !mc.player.isGliding()) {
            Vec3d velocity = mc.player.getVelocity();
            double y = velocity.y;
            if (!(y > 0.0) && y != 0.0) {
                double y2 = this.doubleValue4;
                double y3 = mc.player.getY();
                if ((y2 - y3 > 1.5 || y2 - y3 != 1.5 && !(1.5 > y2 - y3)) && this.charged()) {
                    double d3 = this.distanceToTarget(this.currentTarget);
                    if (!(d3 > (double)this.attackRange.getValue().floatValue())) {
                        boolean flagx;
                        if (mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(velocity.add(0.0, -0.08, 0.0)))) {
                            flagx = false;
                        } else {
                            flagx = true;
                        }

                        boolean flag1;
                        if (!flagx && !(this.distanceToHitbox(mc.player.getEyePos().add(velocity), this.currentTarget) > d3)) {
                            flag1 = false;
                        } else {
                            flag1 = true;
                        }

                        if (this.canHitWithRotation(this.yaw5, this.pitch2) || flag1) {
                            int maceSlot = this.findMaceSlot();
                            if (maceSlot != -1 && maceSlot < 9) {
                                this.attackWithSlot(maceSlot);
                                if (!this.disableAfterAttack.getValue()) {
                                    this.floatValue3 *= 0.5F;
                                    this.floatValue4 *= 0.5F;
                                    this.ground = MaceAura.Mode_hj.AIR;
                                } else {
                                    this.setEnabled(false, true);
                                }

                                return true;
                            }

                            this.moveMaceToHotbar();
                        }
                    }
                }
            }
        }

        return false;
    }

    private void attackWithSlot(int maceSlot) {
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        boolean flagx;
        if (maceSlot == selectedSlot) {
            flagx = false;
        } else {
            flagx = true;
        }

        if (flagx) {
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(maceSlot));
        }

        mc.interactionManager.attackEntity(mc.player, this.currentTarget);
        mc.player.swingHand(Hand.MAIN_HAND);
        if (flagx) {
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
        }
    }

    private boolean canUseWindCharge() {
        boolean flagx;
        if (this.autoWindCharge.getValue()
            && this.findSlot(Items.WIND_CHARGE, false) != -1
            && !mc.player.getItemCooldownManager().isCoolingDown(Items.WIND_CHARGE.getDefaultStack())
            && (!this.ceilingCheck.getValue() || !this.isTargetVisible())) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private void tickAttack(double y) {
        double d0 = this.distanceToTarget(this.currentTarget);
        float attackRange = this.attackRange.getValue();
        boolean flagx;
        if (!(d0 > (double)attackRange + 3.0) && d0 != (double)attackRange + 3.0 && (double)attackRange + 3.0 > d0) {
            flagx = true;
        } else {
            flagx = false;
        }

        Vec3d aimPoint = this.aimPoint();
        float f1;
        if (!flagx) {
            f1 = 0.8F;
        } else {
            f1 = 1.0F;
        }

        this.rotateTo(aimPoint, f1);
        if (!(y > 0.0) && y != 0.0 && 0.0 > y && this.swapMode.is("Legit")) {
            this.equipMace();
        }
    }

    public boolean charged() {
        if (mc.player != null) {
            float attackCooldownProgress = mc.player.getAttackCooldownProgress(0.0F);
            float smashCharge = this.smashCharge.getValue();
            if (attackCooldownProgress > smashCharge || attackCooldownProgress == smashCharge) {
                return true;
            }
        }

        return false;
    }

    private int findMaceSlot() {
        int i = -1;
        int j = 0;

        int j1;
        while (true) {
            if (j >= 36) {
                j1 = i;
                break;
            }

            ItemStack stack = mc.player.getInventory().getStack(j);
            int i1;
            if (!stack.isOf(Items.MACE)) {
                i1 = i;
            } else {
                if (this.hasDensity(stack)) {
                    j1 = j;
                    break;
                }

                i1 = i != -1 ? i : j;
            }

            int k1 = j + 1;
            i = i1;
            j = k1;
        }

        return j1;
    }

    private void pressJump() {
        mc.options.jumpKey.setPressed(true);
        this.flag31 = true;
    }

    private void resetToGround() {
        this.ground = MaceAura.Mode_hj.GROUND;
        this.flag32 = false;
    }

    private LivingEntity findTarget() {
        float range = this.range.getValue();
        Object currentTarget;
        if (!this.isValidTarget(this.currentTarget, (double)range)) {
            Iterator iterator = mc.world.getEntities().iterator();
            double maxValue = Double.MAX_VALUE;
            Object currentTarget2 = null;

            while (iterator.hasNext()) {
                Object currentTarget3 = iterator.next();
                double maxValue2;
                Object currentTarget4;
                if (currentTarget3 instanceof LivingEntity) {
                    if (!this.isValidTarget((LivingEntity)currentTarget3, (double)range)) {
                        maxValue2 = maxValue;
                        currentTarget4 = currentTarget2;
                    } else {
                        double squaredDistance = mc.player.squaredDistanceTo((Entity)currentTarget3);
                        double maxValue3;
                        Object currentTarget5;
                        if (!(squaredDistance > maxValue)) {
                            if (squaredDistance != maxValue) {
                                if (maxValue > squaredDistance) {
                                    maxValue3 = squaredDistance;
                                    currentTarget5 = currentTarget3;
                                } else {
                                    maxValue3 = maxValue;
                                    currentTarget5 = currentTarget2;
                                }
                            } else {
                                maxValue3 = maxValue;
                                currentTarget5 = currentTarget2;
                            }
                        } else {
                            maxValue3 = maxValue;
                            currentTarget5 = currentTarget2;
                        }

                        maxValue2 = maxValue3;
                        currentTarget4 = currentTarget5;
                    }
                } else {
                    maxValue2 = maxValue;
                    currentTarget4 = currentTarget2;
                }

                maxValue = maxValue2;
                currentTarget2 = currentTarget4;
            }

            currentTarget = currentTarget2;
        } else {
            currentTarget = this.currentTarget;
        }

        return (LivingEntity)currentTarget;
    }

    private boolean isValidTarget(LivingEntity currentTarget, double range) {
        boolean hostiles;
        if (currentTarget == null
            || currentTarget == mc.player
            || !currentTarget.isAlive()
            || currentTarget.isRemoved()
            || currentTarget.isSpectator()
            || currentTarget instanceof ArmorStandEntity
            || (double)mc.player.distanceTo(currentTarget) > range) {
            hostiles = false;
        } else if (currentTarget instanceof PlayerEntity) {
            boolean hostiles2;
            if (this.targets.getValue("Players") && !Client.get().friendManager().isFriend(((PlayerEntity)currentTarget).getName().getString())) {
                hostiles2 = true;
            } else {
                hostiles2 = false;
            }

            hostiles = hostiles2;
        } else if (currentTarget instanceof Monster) {
            hostiles = this.targets.getValue("Hostiles");
        } else {
            boolean hostiles2;
            if (currentTarget instanceof AnimalEntity && this.targets.getValue("Animals")) {
                hostiles2 = true;
            } else {
                hostiles2 = false;
            }

            hostiles = hostiles2;
        }

        return hostiles;
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (nativeModuleGate && mc.player != null && mc.world != null && mc.interactionManager != null) {
            if (AttackAura.get().isEnabled() && MaceElytraTarget.get().trackingRange() > 0.0) {
                this.releaseJump();
                this.currentTarget = null;
                this.entityPos = null;
                this.resetToGround();
            } else {
                this.tickStateMachine(mc.player.getVelocity().y);
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    public Vec3d predictedTargetEye() {
        Vec3d aimPoint;
        if (this.currentTarget != null) {
            aimPoint = this.aimPoint();
        } else {
            aimPoint = null;
        }

        return aimPoint;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (nativeModuleGate && mc.player != null) {
            this.yaw5 = mc.player.getYaw();
            this.pitch2 = mc.player.getPitch();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.restoreSlot();
        this.releaseJump();
        this.resetState();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetState();
    }

    static {
        PreLaunch.confirmNativeTrust(MaceAura.class);
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_hj {
        GROUND,
        JUMP,
        AIR;
    }
}

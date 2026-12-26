package zelesta.topka.features.module.impl.combat;

import java.util.Iterator;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.Hand;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.FishEntity;
import net.minecraft.entity.passive.GolemEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.TridentItem;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.passive.AxolotlEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.engine.Client;
import zelesta.engine.PreLaunch;
import zelesta.topka.features.cosmetic.melee.MeleeController;
import zelesta.topka.features.cosmetic.melee.MeleeRenderer;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.RangeSetting;
import zelesta.topka.features.module.impl.combat.aura.rotation.AimRotation;
import zelesta.topka.features.module.impl.combat.aura.rotation.AuraRotation;
import zelesta.topka.features.module.impl.combat.aura.rotation.RotationMode;
import zelesta.topka.features.module.impl.combat.aura.rotation.SilentRotation;
import zelesta.topka.features.module.impl.movement.AutoJump;
import zelesta.topka.features.module.impl.movement.Speed;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.FreeLookComponent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.screen.clickgui.ClickGuiScreen;
import zelesta.topka.other.utils.aura.RayTraceUtil;
import zelesta.topka.other.utils.combat.CrystalUtil;
import zelesta.topka.other.utils.math.RotationMathUtil;
import zelesta.topka.other.utils.player.MovementUtil;
import zelesta.topka.other.utils.player.TeamUtil;

@ModuleInfo(
    name = "Attack Aura",
    desc = "Auto aims and attacks",
    category = Category.COMBAT,
    key = 82
)
@Environment(EnvType.CLIENT)
public class AttackAura extends Module {
    private static volatile boolean nativeModuleGate = true;
    private static final float FLOAT_VALUE_3 = 0.95F;
    private static final float FLOAT_VALUE_4 = 0.91F;
    private static final double DOUBLE_VALUE_4 = 0.6;
    private static final double DOUBLE_VALUE_5 = 0.4;
    private static final double DOUBLE_VALUE_6 = 1.5;
    private static final double DOUBLE_VALUE_7 = 0.2;
    private static final double DOUBLE_VALUE_8 = 0.25;
    private static final double DOUBLE_VALUE_9 = 4.0;
    private static final double DOUBLE_VALUE_10 = 0.5;
    private static final double DOUBLE_VALUE_11 = 0.2;
    private static final double DOUBLE_VALUE_12 = 6.0;
    private static final int INT_VALUE_3 = 2;
    private static final int INT_VALUE_4 = 8;
    private static final int INT_VALUE_5 = 3;
    private static final int INT_VALUE_6 = 6;
    private static final int INT_VALUE_7 = 2;
    private static final double DOUBLE_VALUE_13 = 0.08;
    private static final int INT_VALUE_8 = 40;
    private static final double DOUBLE_VALUE_14 = 0.08;
    private static final double DOUBLE_VALUE_15 = 0.98;
    private static final int INT_VALUE_9 = 3;
    private static final double DOUBLE_VALUE_16 = 0.0;
    private static final double DOUBLE_VALUE_17 = 0.6;
    private static final int INT_VALUE_10 = 2;
    private static final double DOUBLE_VALUE_18 = 0.5;
    private static final int INT_VALUE_11 = 3;
    private static final int INT_VALUE_12 = 40;
    private static final float FLOAT_VALUE_5 = 0.02F;
    private static final float FLOAT_VALUE_6 = 0.25F;
    private final CooldownTracker cooldownTracker = new CooldownTracker();
    private final ModeSetting clickMode = new ModeSetting(this, "Click mode", "1.9", "1.8").onAction(this::resetState);
    private final RangeSetting cps = new RangeSetting(this, "CPS", 2.0F, 8.0F, 1.0F, 20.0F, 1.0F).setVisible(this::isLegacyClickMode);
    private final BooleanSetting randomizeClicksTiming = new BooleanSetting(this, "Randomize clicks timing", false).setVisible(this::isLegacyClickMode);
    public NumberSetting range = new NumberSetting(this, "Range", 3.0F, 2.5F, 6.0F, 0.05F);
    public NumberSetting aimRange = new NumberSetting(this, "Pre-aim range", 3.0F, 0.0F, 8.0F, 0.1F);
    public NumberSetting fov = new NumberSetting(this, "FOV", 180.0F, 10.0F, 180.0F, 1.0F);
    public MultiModeSetting targets = new MultiModeSetting(
        this,
        "Targets",
        new BooleanSetting("Players", true),
        new BooleanSetting("Unarmored players", true),
        new BooleanSetting("Mobs", false),
        new BooleanSetting("Friends", false)
    );
    private final BooleanSetting donTAttackTeammates = new BooleanSetting(this, "Don't attack teammates", false);
    public ModeSetting priority = new ModeSetting(this, "Target priority", "Distance", "Crosshair", "HP", "Armor");
    public ModeSetting rotation = new ModeSetting(this, "Rotation", rotationModeNames(RotationMode.GRIM));
    public NumberSetting shardSpeed = new NumberSetting(this, "Shard speed", 1.0F, 0.1F, 3.0F, 0.05F).setVisible(() -> this.rotation.is("Shard"));
    public ModeSetting movementFix = new ModeSetting(this, "Movement correction", "Focused", "Free", "Chase", "Off");
    public ModeSetting crits = new ModeSetting(this, "Criticals", "Smart", "Always", "Off").setVisible(() -> !this.isLegacyClickMode());
    private final BooleanSetting groundFallback = new BooleanSetting(this, "Ground fallback", true).setVisible(() -> this.crits.is("Always"));
    public BooleanSetting throughWalls = new BooleanSetting(this, "Through walls", true);
    public BooleanSetting shieldBreaker = new BooleanSetting(this, "Shield breaker", true);
    public BooleanSetting onlyWeapon = new BooleanSetting(this, "Only weapon", false);
    private final BooleanSetting changeViewOnDisable = new BooleanSetting(this, "Change view on disable", false);
    private final NumberSetting hitChance = new NumberSetting(this, "Hit chance", 100.0F, 50.0F, 100.0F, 1.0F);
    private final BooleanSetting fatigueSimulation = new BooleanSetting(this, "Fatigue simulation", false).setVisible(() -> this.hitChance.getValue() < 100.0F);
    public MultiModeSetting pauseWhen = new MultiModeSetting(
        this,
        "Pause when",
        new BooleanSetting("Eating", true),
        new BooleanSetting("Blocking", true),
        new BooleanSetting("Container open", true),
        new BooleanSetting("In web", false),
        new BooleanSetting("Holding shield", false),
        new BooleanSetting("In water", false),
        new BooleanSetting("Charging bow", true),
        new BooleanSetting("Breaking block", false)
    );
    public static LivingEntity target = null;
    public static int stoptick = 0;
    public static LivingEntity lastShieldBreakTarget = null;
    public static long lastShieldBreakTime = 0L;
    public float aimYaw;
    public float aimPitch;
    public Vec3d aimEye = Vec3d.ZERO;
    public Vec3d targetMotion = Vec3d.ZERO;
    public int ticksSinceAttack;
    public int hitCount;
    private int intValue2;
    private LivingEntity target2;
    private boolean flag4;
    private boolean flightStrikeNear;
    private Rotation rotation2;
    private LivingEntity target3;
    private double doubleValue;
    private int intValue3;
    private int intValue4;
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private boolean sprintPaused;
    private int intValue5;
    private boolean flag5;
    private float yaw;

    public static AttackAura get() {
        return Modules.get(AttackAura.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (nativeModuleGate
            && mc.player != null
            && (target != null || this.intValue4 > 0)
            && !this.movementFix.is("Off")
            && !moveInputEvent.isFixed()
            && !Speed.isTPAuraActive()) {
            boolean flagx;
            if (target != null && (this.movementFix.is("Focused") || this.movementFix.is("Chase"))) {
                flagx = true;
            } else {
                flagx = false;
            }

            if (this.isChaseMoving()) {
                moveInputEvent.setForward(1.0F);
                moveInputEvent.setStrafe(0.0F);
                PlayerInput input = moveInputEvent.getInput();
                boolean flag1;
                if (!input.jump() && (input.sneak() || !this.canJumpCrit())) {
                    flag1 = false;
                } else {
                    flag1 = true;
                }

                boolean flag2x = input.sneak();
                boolean flag3;
                if (this.sprintPaused) {
                    flag3 = false;
                } else {
                    flag3 = true;
                }

                moveInputEvent.setInput(new PlayerInput(true, false, false, false, flag1, flag2x, flag3));
                moveInputEvent.setJumpManaged(true);
            }

            float yaw = mc.player.getYaw();
            boolean usesGrimSilent = this.usesGrimSilent();
            if (!usesGrimSilent) {
                float yaw2;
                if (flagx == usesGrimSilent) {
                    yaw2 = mc.gameRenderer.getCamera().getYaw();
                } else {
                    yaw2 = this.centerYaw();
                }

                MovementUtil.fixMovement(moveInputEvent, yaw, yaw2);
            } else {
                boolean isGliding = mc.player.isGliding();
                if (!isGliding) {
                    float centerYaw;
                    if (flagx == isGliding) {
                        centerYaw = Rotation.cameraYaw();
                    } else {
                        centerYaw = this.centerYaw();
                    }

                    MovementUtil.remapMovement(moveInputEvent, yaw, centerYaw);
                }
            }
        }
    }

    private void resetState() {
        this.cooldownTracker.reset();
        this.target2 = null;
        this.flag4 = false;
        this.flightStrikeNear = false;
        this.releaseRotation();
        this.intValue3 = 0;
        this.sprintPaused = false;
        this.intValue5 = 0;
        this.flag5 = false;
    }

    private void applyRotation(Rotation rotation) {
        this.rotation2 = rotation;
        this.aimYaw = this.rotation2.yaw;
        this.aimPitch = this.rotation2.pitch;
        this.aimEye = mc.player.getEyePos();
        this.intValue4 = 3;
        Rotation rotation2 = this.rotation2;
        RotationComponent.update(rotation2, 180.0F, 0.0F, 0, 18);
    }

    private static String[] rotationModeNames(RotationMode grim) {
        return RotationMode.names();
    }

    private AuraRotation activeRotation() {
        RotationMode selectedRotationMode = this.selectedRotationMode();
        return selectedRotationMode.getRotation();
    }

    private boolean isChaseMoving() {
        boolean flagx;
        if (target != null && this.movementFix.is("Chase") && !Speed.isTPAuraActive()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private double serverReachOrMax(LivingEntity target) {
        double maxValue;
        if (target != null) {
            maxValue = this.serverReach(target);
        } else {
            maxValue = Double.MAX_VALUE;
        }

        return maxValue;
    }

    public boolean lookHits(float lastYawClient, float lastPitchClient) {
        boolean flag1;
        if (this.inReach(target)) {
            boolean flagx;
            if (!this.expandedTargetBox().contains(this.serverEye()) && !this.cursorOnTarget(lastYawClient, lastPitchClient)) {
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

    private boolean isLookIgnored() {
        boolean flagx;
        if (!MaceElytraTarget.get().steering() && ElytraTarget.get().ignoresLook()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private static double directionChange(Vec3d targetMotion, Vec3d targetMotion2) {
        double length = Math.hypot(targetMotion.x, targetMotion.z);
        double length2 = Math.hypot(targetMotion2.x, targetMotion2.z);
        double clamped;
        if (!(length * length2 > 1.0E-6) && length * length2 != 1.0E-6 && 1.0E-6 > length * length2) {
            clamped = 0.5;
        } else {
            double x = targetMotion.x;
            double x2 = targetMotion2.x;
            double z = targetMotion.z;
            double z2 = targetMotion2.z;
            clamped = MathHelper.clamp((z2 * z + x * x2) / (length * length2), 0.0, 1.0);
        }

        return clamped;
    }

    private RotationMode selectedRotationMode() {
        RotationMode[] rotationModes = RotationMode.values();
        int i = rotationModes.length;
        int j = 0;

        RotationMode hvh;
        while (true) {
            if (j < i) {
                RotationMode hvh2 = rotationModes[j];
                if (!this.rotation.is(hvh2.getName())) {
                    j++;
                    continue;
                }

                hvh = hvh2;
                break;
            }

            hvh = RotationMode.HVH;
            break;
        }

        return hvh;
    }

    private boolean willBeAirborne() {
        Box box = mc.player.getBoundingBox().offset(0.0, mc.player.getVelocity().y, 0.0);
        ClientWorld world = mc.world;
        ClientPlayerEntity player = mc.player;
        boolean flagx;
        if (world.isSpaceEmpty(player, box)) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean isAimedAtTarget() {
        boolean flagx;
        if (!this.isLookIgnored()) {
            if (!this.lookHits(mc.player.lastYawClient, mc.player.lastPitchClient)
                && !this.lookHits(mc.player.getYaw(), mc.player.getPitch())) {
                flagx = false;
            } else {
                flagx = true;
            }
        } else {
            boolean flag1;
            if (!this.throughWalls.getValue() && !this.isVisible(target)) {
                flag1 = false;
            } else {
                flag1 = true;
            }

            flagx = flag1;
        }

        return flagx;
    }

    private Box expandedTargetBox() {
        return target.getBoundingBox().expand(Math.max(0.0, (double)target.getTargetingMargin()));
    }

    private boolean isWithinReachAfter(int var1) {
        boolean flagx;
        if (!(this.serverReachOrMax(target) + (double)var1 * this.closingSpeed() > this.aimDistance())) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean isFallingOrGrounded() {
        boolean flagx;
        if (!this.isStrafeCritReady() && (mc.player == null || !(mc.player.fallDistance > 0.0) || mc.player.isOnGround())) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean isCritBlockedMidair() {
        boolean flag1;
        if (RotationMathUtil.canCritEnvironment() && !mc.player.isOnGround()) {
            boolean flagx;
            if (!RotationMathUtil.canCrit() ? this.ticksUntilFalling() > 1 : this.willBeAirborne()) {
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

    private boolean isLegacyClickMode() {
        return this.clickMode.is("1.8");
    }

    private boolean shouldAttackNow() {
        boolean flag2x;
        if (this.inReach(target)) {
            boolean flagx;
            if (!this.crits.is("Off") && this.isCritBlockedMidair()) {
                flagx = true;
            } else {
                flagx = false;
            }

            float f;
            if (!flagx) {
                f = 0.95F;
            } else {
                f = 0.91F;
            }

            boolean flag1;
            if (this.canAttackIn(1, f) && (flagx || !this.shouldWaitForCrit())) {
                flag1 = true;
            } else {
                flag1 = false;
            }

            flag2x = flag1;
        } else {
            flag2x = false;
        }

        return flag2x;
    }

    private boolean canAttackFromFlight() {
        MaceElytraTarget maceElytraTarget = MaceElytraTarget.get();
        boolean canAttack;
        if (!maceElytraTarget.steering()) {
            ElytraTarget elytraTarget = ElytraTarget.get();
            boolean canAttack2;
            if (elytraTarget.steering() && elytraTarget.canAttack()) {
                canAttack2 = true;
            } else {
                canAttack2 = false;
            }

            canAttack = canAttack2;
        } else {
            canAttack = maceElytraTarget.canAttack();
        }

        return canAttack;
    }

    public static Box serverBox(LivingEntity target) {
        Vec3d lerpedPos;
        if (target.getInterpolator() != null && target.getInterpolator().isInterpolating()) {
            lerpedPos = target.getInterpolator().getLerpedPos();
        } else {
            lerpedPos = target.getEntityPos();
        }

        return target.getBoundingBox().offset(lerpedPos.subtract(target.getEntityPos()));
    }

    private boolean allowsAttackNow(AuraRotation activeRotation) {
        boolean flagx;
        if (this.crits.is("Smart") && !mc.player.isOnGround() && Speed.isTPAuraActive()) {
            flagx = true;
        } else {
            boolean flag1;
            if (this.isCritConditionMet()
                && (mc.player.isGliding() || this.isWithinReachAfter(2) || this.isReadyToAttack() || RotationMathUtil.canCrit() || activeRotation.allowsAttack(this, target))) {
                flag1 = true;
            } else {
                flag1 = false;
            }

            flagx = flag1;
        }

        return flagx;
    }

    private int ticksUntilCrit() {
        int jumpCritTicks;
        if (!mc.player.isOnGround()) {
            jumpCritTicks = this.ticksUntilFalling();
        } else {
            jumpCritTicks = jumpCritTicks();
        }

        return jumpCritTicks;
    }

    public float centerYaw() {
        Vec3d vec = serverBox(target).getCenter().add(this.targetMotion).subtract(mc.player.getEntityPos());
        if (Math.hypot(vec.x, vec.z) > 0.05) {
            this.yaw = (float)Math.toDegrees(Math.atan2(vec.z, vec.x)) - 90.0F;
        }

        float yaw;
        if (!Float.isNaN(this.yaw)) {
            yaw = this.yaw;
        } else {
            yaw = mc.player.getYaw();
        }

        return yaw;
    }

    private void applyFreeLook() {
        if (mc.player != null && !FreeLookComponent.forced) {
            float freePitch;
            float freeYaw;
            if (this.changeViewOnDisable.getValue()) {
                if (target == null) {
                    return;
                }

                freePitch = this.aimPitch;
                freeYaw = this.aimYaw;
            } else {
                if (!FreeLookComponent.active) {
                    return;
                }

                freePitch = FreeLookComponent.freePitch;
                freeYaw = FreeLookComponent.freeYaw;
            }

            mc.player.setYaw(mc.player.getYaw() + MathHelper.wrapDegrees(freeYaw - mc.player.getYaw()));
            mc.player.setPitch(MathHelper.clamp(freePitch, -90.0F, 0.0F));
            mc.player.lastYaw = mc.player.getYaw();
            mc.player.lastPitch = mc.player.getPitch();
        }
    }

    private boolean canJumpCrit() {
        boolean flag1;
        if (mc.player.isOnGround()
            && !mc.player.isSneaking()
            && !mc.player.hasVehicle()
            && !mc.player.getAbilities().flying
            && !mc.player.isClimbing()
            && !mc.player.isTouchingWater()
            && !mc.player.isInLava()
            && !this.isCeilingAbove()) {
            boolean flagx;
            if (!this.isLegacyClickMode()
                && !this.crits.is("Off")
                && RotationMathUtil.canCritEnvironment()
                && !(this.serverReachOrMax(target) > this.aimDistance() + 0.6)
                && this.ticksUntilCharged() > jumpCritTicks()) {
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

    private float currentYaw(AuraRotation activeRotation) {
        float lastYawClient;
        if (!isClientSideRotation(activeRotation)) {
            float yaw;
            if (!activeRotation.silent()) {
                yaw = mc.player.getYaw();
            } else {
                yaw = this.aimYaw;
            }

            lastYawClient = yaw;
        } else {
            lastYawClient = mc.player.lastYawClient;
        }

        return lastYawClient;
    }

    public boolean inReach(LivingEntity target) {
        if (target != null) {
            double d0 = this.serverReach(target);
            double aimDistance = this.aimDistance();
            if (!(d0 > aimDistance) && (d0 == aimDistance || aimDistance > d0)) {
                return true;
            }
        }

        return false;
    }

    private void resetRotations() {
        RotationMode[] rotationModes = RotationMode.values();
        int i = rotationModes.length;

        for (int j = 0; j < i; j++) {
            rotationModes[j].getRotation().reset();
        }
    }

    private Vec3d predictedAimPoint() {
        Vec3d eyePos = mc.player.getEyePos();
        Box box = target.getBoundingBox();
        Vec3d aimEye = eyePos.add(mc.player.getVelocity());
        double clamped = MathHelper.clamp((horizontalDistance(aimEye, box.offset(this.targetMotion).getCenter()) - box.getLengthX() - 0.6) / 0.4, 0.0, 1.0);
        double d1 = this.doubleValue;
        this.aimEye = eyePos.lerp(aimEye, d1 * clamped);
        Box box1 = box.offset(this.targetMotion.multiply(d1 * clamped));
        Vec3d center = box1.getCenter();
        Vec3d eyePos2 = new Vec3d(
            center.x, MathHelper.clamp(this.aimEye.y, box1.minY + 0.2, box1.maxY + -0.2), center.z
        );
        Vec3d eyePos3;
        if (!this.throughWalls.getValue() && !RotationMathUtil.visibleFrom(this.aimEye, eyePos2)) {
            Vec3d aimPoint = RotationMathUtil.findAimPoint(target, (double)this.range.getValue().floatValue(), false);
            Vec3d eyePos4;
            if (aimPoint != Vec3d.ZERO) {
                eyePos4 = eyePos.add(aimPoint);
            } else {
                eyePos4 = eyePos2;
            }

            eyePos3 = eyePos4;
        } else {
            eyePos3 = eyePos2;
        }

        return eyePos3;
    }

    private void resetSprint(LivingEntity lastShieldBreakTarget) {
        mc.player.sendSprintingPacket();
        mc.player.setSprinting(false);
        mc.player.sendSprintingPacket();
        this.breakShield(lastShieldBreakTarget, false);
        mc.player.setSprinting(true);
        mc.player.sendSprintingPacket();
    }

    private double aimDistance() {
        return Math.max(0.0, (double)this.range.getValue().floatValue() - 0.0);
    }

    private boolean isOutOfReach() {
        double d0 = this.serverReachOrMax(target);
        double aimDistance = this.aimDistance();
        if (!(d0 > aimDistance + 0.6) && (d0 == aimDistance + 0.6 || aimDistance + 0.6 > d0)) {
            float f;
            if (!this.crits.is("Off")) {
                f = 0.91F;
            } else {
                f = 0.95F;
            }

            if (this.canAttackIn(1, f)) {
                return true;
            }
        }

        return false;
    }

    private boolean isCooldownReady() {
        float f;
        if (!this.isStrafeCritReady()) {
            f = 0.95F;
        } else {
            f = 0.91F;
        }

        return this.canAttackIn(0, f);
    }

    private void releaseRotation() {
        if (this.rotation2 != null && RotationComponent.targetRotation == this.rotation2) {
            RotationComponent.resetParentTimeout();
        }

        this.rotation2 = null;
    }

    private boolean isSwordRotation() {
        boolean flagx;
        if (mc.player.getMainHandStack().isIn(ItemTags.SWORDS) && (this.selectedRotationMode() != RotationMode.HVH || !this.isStrafeCritReady())) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private int ticksUntilCooldown(float var1) {
        int j;
        if (mc.player != null) {
            int i;
            if (!this.isLegacyClickMode()) {
                float attackCooldownProgressPerTick = mc.player.getAttackCooldownProgressPerTick();
                float attackCooldownProgress = mc.player.getAttackCooldownProgress(0.5F);
                float f2;
                if (!this.isSwordRotation()) {
                    f2 = var1;
                } else {
                    f2 = 1.0F;
                }

                i = Math.max(0, MathHelper.ceil((f2 - attackCooldownProgress) * attackCooldownProgressPerTick - 1.0E-4F));
            } else {
                i = this.cooldownTracker.ticksUntilAttack(this.ticksSinceAttack);
            }

            j = i;
        } else {
            j = 0;
        }

        return j;
    }

    private static boolean isClientSideRotation(AuraRotation activeRotation) {
        boolean flagx;
        if (!(activeRotation instanceof AimRotation) && !(activeRotation instanceof SilentRotation)) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean canReachTarget(LivingEntity target) {
        boolean flag1;
        if (!this.inReach(target)) {
            if (this.isLookIgnored()) {
                Vec3d serverEye = this.serverEye();
                double distance = RotationMathUtil.getClosestVec(serverEye, serverBox(target)).distanceTo(serverEye);
                double aimDistance = this.aimDistance();
                boolean flagx;
                if (!(distance > aimDistance) && (distance == aimDistance || aimDistance > distance)) {
                    flagx = true;
                } else {
                    flagx = false;
                }

                flag1 = flagx;
            } else {
                flag1 = false;
            }
        } else {
            flag1 = true;
        }

        return flag1;
    }

    private boolean canTrackInFlight() {
        MaceElytraTarget maceElytraTarget = MaceElytraTarget.get();
        ElytraTarget elytraTarget = ElytraTarget.get();
        boolean steering = maceElytraTarget.steering();
        boolean flag1;
        if (!steering && !elytraTarget.steering()) {
            this.releaseRotation();
            flag1 = false;
        } else {
            Vec3d center = target.getBoundingBox().getCenter();
            Vec3d point;
            if (!steering) {
                elytraTarget.track(target);
                double clamped = MathHelper.clamp((this.serverReach(target) - this.aimDistance()) / 6.0, 0.0, 1.0);
                Vec3d vec = elytraTarget.prediction(target);
                point = center.add(vec.multiply(clamped));
            } else {
                maceElytraTarget.track(target);
                point = center;
            }

            Rotation rotation;
            if (!steering) {
                rotation = elytraTarget.rotation(point);
            } else {
                rotation = maceElytraTarget.rotation(target, point, this.targetMotion);
            }

            this.applyRotation(rotation);
            if (this.canAttackFromFlight() && this.isCooldownReady() && this.isAllowedTarget(target) && Speed.allowsAuraAttack(target) && this.canReachTarget(target) && this.isAimedAtTarget()) {
                this.rememberTarget();
                this.flag4 = true;
            }

            boolean flightStrikeNear;
            if (!this.flag4 && (this.ticksUntilCooldown(0.95F) > 2 || !this.willReachIn(2))) {
                flightStrikeNear = false;
            } else {
                flightStrikeNear = true;
            }

            this.flightStrikeNear = flightStrikeNear;
            flag1 = true;
        }

        return flag1;
    }

    private static double horizontalDistance(Vec3d aimEye, Vec3d predictedAimPoint) {
        return Math.hypot(predictedAimPoint.x - aimEye.x, predictedAimPoint.z - aimEye.z);
    }

    private void resetCombatState() {
        target = null;
        this.ticksSinceAttack = 0;
        this.hitCount = 0;
        this.target3 = null;
        this.intValue4 = 0;
        this.yaw = Float.NaN;
        this.resetState();
        this.resetRotations();
    }

    private void updateTargetMotion() {
        Vec3d targetMotion = target.getEntityPos().subtract(target.lastX, target.lastY, target.lastZ);
        double d0;
        if (target != this.target3) {
            d0 = 0.5;
        } else {
            d0 = directionChange(this.targetMotion, targetMotion);
        }

        this.doubleValue = d0;
        this.target3 = target;
        this.targetMotion = targetMotion;
    }

    private double closingSpeed() {
        Vec3d vec = target.getBoundingBox().getCenter().subtract(mc.player.getEyePos());
        double length = Math.hypot(vec.x, vec.z);
        double d1;
        if (!(length > 1.0E-4) && length != 1.0E-4 && 1.0E-4 > length) {
            d1 = 0.0;
        } else {
            Vec3d vec2 = this.targetMotion.subtract(mc.player.getVelocity());
            double x = vec2.x;
            double x2 = vec.x;
            double z = vec2.z;
            double z2 = vec.z;
            d1 = (z2 * z + x * x2) / length;
        }

        return d1;
    }

    private float currentPitch(AuraRotation activeRotation) {
        float lastPitchClient;
        if (!isClientSideRotation(activeRotation)) {
            float pitch;
            if (!activeRotation.silent()) {
                pitch = mc.player.getPitch();
            } else {
                pitch = this.aimPitch;
            }

            lastPitchClient = pitch;
        } else {
            lastPitchClient = mc.player.lastPitchClient;
        }

        return lastPitchClient;
    }

    private boolean isReadyToAttack() {
        boolean flagx;
        if (this.isStrafeCritReady() && this.willBeAirborne()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private boolean isStrafeCritReady() {
        if (!this.isLegacyClickMode() && !this.crits.is("Off") && RotationMathUtil.canCrit()) {
            if (!this.usesStrafeCriticals()) {
                return true;
            }

            double y = mc.player.getVelocity().y;
            if (!(y > 0.0) && y != 0.0 && 0.0 > y) {
                return true;
            }
        }

        return false;
    }

    private boolean canAttackIn(int var1, float var2) {
        ItemStack mainHandStack = mc.player.getMainHandStack();
        boolean flagx;
        if (!mc.player.getItemCooldownManager().isCoolingDown(mainHandStack)) {
            boolean flag1;
            label40: {
                label39: {
                    if (!this.isLegacyClickMode()) {
                        if (mainHandStack.isOf(Items.MACE) && mc.player.fallDistance > 1.5) {
                            return true;
                        }

                        if (!this.isSwordRotation()) {
                            float attackCooldownProgress = mc.player.getAttackCooldownProgress((float)var1 + 0.5F);
                            if (attackCooldownProgress > var2 || attackCooldownProgress == var2) {
                                break label39;
                            }
                        } else {
                            float attackCooldownProgress = mc.player.getAttackCooldownProgress((float)var1 + 0.5F);
                            if (attackCooldownProgress > 0.999F || attackCooldownProgress == 0.999F) {
                                break label39;
                            }
                        }
                    } else if (this.cooldownTracker.ticksUntilAttack(this.ticksSinceAttack) <= var1) {
                        break label39;
                    }

                    flag1 = false;
                    break label40;
                }

                flag1 = true;
            }

            flagx = flag1;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private boolean isCritConditionMet() {
        if (!this.crits.is("Off")) {
            if (this.usesStrafeCriticals()) {
                return this.isStrafeCritReady();
            }

            if (this.crits.is("Always") && !this.groundFallback.getValue()) {
                return this.isStrafeCritReady();
            }

            if (!mc.player.isGliding()) {
                label62:
                if (RotationMathUtil.canCritEnvironment()) {
                    label72: {
                        if (!mc.player.isOnGround()) {
                            if (mc.player.getVelocity().y > 0.0) {
                                break label72;
                            }

                            double fallDistance = mc.player.fallDistance;
                            if (!(fallDistance > 0.0) && (fallDistance == 0.0 || 0.0 > fallDistance)) {
                                break label72;
                            }
                        }

                        if (!RotationMathUtil.canCrit()) {
                            boolean flagx = this.crits.is("Smart");
                            if (this.shouldWaitForCrit() && (!flagx || !this.isWithinReachAfter(this.ticksUntilCrit()))) {
                                int k;
                                if (this.selectedRotationMode() != RotationMode.HVH) {
                                    k = 6;
                                } else {
                                    k = Math.max(6, jumpCritTicks() + 2);
                                }

                                if (flagx) {
                                    int j1 = this.intValue3++;
                                    if (j1 + 1 > k) {
                                        return true;
                                    }
                                }

                                return false;
                            }

                            this.intValue3 = 0;
                            return true;
                        }
                        break label62;
                    }

                    if (this.selectedRotationMode() == RotationMode.HVH && this.crits.is("Smart") && this.isWithinReachAfter(this.ticksUntilFalling())) {
                        return true;
                    }

                    return false;
                }

                this.intValue3 = 0;
                return true;
            }
        }

        return true;
    }

    private boolean willReachIn(int var1) {
        Vec3d vec = mc.player.getVelocity().subtract(this.targetMotion);
        Vec3d serverEye = this.serverEye();
        int i = 0;

        boolean flagx;
        while (true) {
            if (i > var1) {
                flagx = false;
                break;
            }

            Vec3d serverEye2 = serverEye.add(vec.multiply((double)i));
            double distance = RotationMathUtil.getClosestVec(serverEye2, target.getBoundingBox()).distanceTo(serverEye2);
            double aimDistance = this.aimDistance();
            if (!(distance > aimDistance) && (distance == aimDistance || aimDistance > distance)) {
                flagx = true;
                break;
            }

            i++;
        }

        return flagx;
    }

    public Vec3d serverEye() {
        return new Vec3d(
            mc.player.lastXClient, mc.player.lastYClient + (mc.player.getEyeY() - mc.player.getY()), mc.player.lastZClient
        );
    }

    private boolean isAllowedTarget(LivingEntity target) {
        if (target != mc.player && target.isAlive() && !target.isRemoved() && !target.isSpectator() && !(target instanceof ArmorStandEntity)) {
            if (!(target instanceof PlayerEntity)) {
                boolean flag2x;
                if ((
                        target instanceof Monster
                            || target instanceof SlimeEntity
                            || target instanceof PassiveEntity
                            || target instanceof GolemEntity
                            || target instanceof VillagerEntity
                            || target instanceof AnimalEntity
                            || target instanceof FishEntity
                            || target instanceof AxolotlEntity
                    )
                    && this.targets.getValue("Mobs")) {
                    flag2x = true;
                } else {
                    flag2x = false;
                }

                return flag2x;
            }

            if (this.targets.getValue("Players")
                && !AntiBot.isBot((PlayerEntity)target)
                && (!this.donTAttackTeammates.getValue() || !TeamUtil.isTeammate(mc.player, (PlayerEntity)target))
                && (!Client.get().friendManager().isFriend(((PlayerEntity)target).getName().getString()) || this.targets.getValue("Friends"))) {
                EquipmentSlot[] equipmentSlots = EQUIPMENT_SLOTS;
                int equipmentSlotCount = equipmentSlots.length;
                int j = 0;

                boolean flagx;
                while (true) {
                    if (j >= equipmentSlotCount) {
                        flagx = true;
                        break;
                    }

                    if (((PlayerEntity)target).getEquippedStack(equipmentSlots[j]).contains(DataComponentTypes.EQUIPPABLE)) {
                        flagx = false;
                        break;
                    }

                    j++;
                }

                if (flagx) {
                    boolean unarmoredPlayers = this.targets.getValue("Unarmored players");
                    if (!unarmoredPlayers) {
                        return unarmoredPlayers;
                    }
                }

                return true;
            }
        }

        return false;
    }

    private boolean rollHitChance() {
        int ticksSinceAttack = this.ticksSinceAttack;
        if (ticksSinceAttack > 40) {
            this.intValue2 = 0;
        }

        float hitChance = this.hitChance.getValue();
        this.intValue2++;
        boolean flag1;
        if (!(hitChance > 100.0F) && hitChance != 100.0F) {
            float hitChance2;
            if (!this.fatigueSimulation.getValue()) {
                hitChance2 = hitChance;
            } else {
                hitChance2 = hitChance * (1.0F - Math.min(0.25F, (float)(this.intValue2 + -1) * 0.02F));
            }

            float f2 = ThreadLocalRandom.current().nextFloat();
            boolean flagx;
            if (!(f2 * 100.0F > hitChance2) && f2 * 100.0F != hitChance2) {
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

    private double targetScore(LivingEntity target) {
        int j;
        String priority = this.priority.getValue();
        int i = priority.hashCode();
        label36:
        if (i != -893036542) {
            if (i != 2312) {
                if (i == 63533343 && priority.equals("Armor")) {
                    j = 2;
                    break label36;
                }
            } else if (priority.equals("HP")) {
                j = 1;
                break label36;
            }

            j = -1;
        } else {
            j = !priority.equals("Crosshair") ? -1 : 0;
        }

        double strictDistance;
        if (j != 0) {
            if (j != 1) {
                if (j - 1 != 1) {
                    strictDistance = RotationMathUtil.getStrictDistance(target);
                } else {
                    strictDistance = (double)target.getArmor();
                }
            } else {
                float health = target.getHealth();
                float absorptionAmount = target.getAbsorptionAmount();
                strictDistance = (double)(absorptionAmount + health);
            }
        } else {
            strictDistance = this.angleTo(target);
        }

        return strictDistance;
    }

    private boolean isVisible(LivingEntity target) {
        Vec3d eyePos = mc.player.getEyePos();
        Box box = target.getBoundingBox();
        boolean flagx;
        if (!RotationMathUtil.visibleFrom(eyePos, target.getEyePos())
            && !RotationMathUtil.visibleFrom(eyePos, box.getCenter())
            && !RotationMathUtil.visibleFrom(eyePos, new Vec3d(target.getX(), box.minY + 0.25, target.getZ()))) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private LivingEntity findTarget() {
        double d0 = Math.max(
            (double)Math.max(this.range.getValue(), this.aimRange.getValue()),
            Math.max(MaceElytraTarget.get().trackingRange(), ElytraTarget.get().trackingRange())
        );
        LivingEntity target2;
        if (target == null) {
            target2 = null;
        } else {
            double d1 = this.serverReachOrMax(target);
            if (!(d1 > d0 + 1.5)) {
                LivingEntity target3;
                if (d1 != d0 + 1.5 && !(d0 + 1.5 > d1)) {
                    target3 = null;
                } else {
                    boolean flagx;
                    if (!ElytraTarget.get().keepsTarget(target) && !MaceElytraTarget.get().keepsTarget(target)) {
                        flagx = false;
                    } else {
                        flagx = true;
                    }

                    if (!flagx) {
                        if (!this.isValidTarget(target)) {
                            target3 = null;
                        } else {
                            target3 = target;
                        }
                    } else {
                        if (this.isAllowedTarget(target)) {
                            return target;
                        }

                        target3 = null;
                    }
                }

                target2 = target3;
            } else {
                target2 = null;
            }
        }

        LivingEntity target = this.selectTarget(d0);
        LivingEntity target3;
        if (target2 != null) {
            LivingEntity target4;
            if (target != null && target != target2 && this.isBetterTarget(target, target2)) {
                target4 = target;
            } else {
                target4 = target2;
            }

            target3 = target4;
        } else {
            target3 = target;
        }

        return target3;
    }

    private boolean shouldJumpForCrit() {
        boolean flagx;
        if (!TargetStrafe.get().holdsForwardAndJump()
            && (!this.isChaseMoving() || TargetStrafe.get().ownsMovement() || !this.canJumpCrit())
            && (mc.options == null || !mc.options.jumpKey.isPressed())
            && (mc.player == null || mc.player.input == null || !mc.player.input.playerInput.jump())
            && (!AutoJump.get().isEnabled() || mc.player == null || mc.player.input == null || !mc.player.input.playerInput.forward())) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private double angleTo(LivingEntity target) {
        Vec3d vec = target.getBoundingBox().getCenter().subtract(mc.player.getEyePos());
        double d0 = vec.lengthSquared();
        double angle;
        if (!(d0 > 1.0E-6) && d0 != 1.0E-6 && 1.0E-6 > d0) {
            angle = 0.0;
        } else {
            angle = Math.toDegrees(
                Math.acos(
                    MathHelper.clamp(Vec3d.fromPolar(Rotation.cameraPitch(), Rotation.cameraYaw()).dotProduct(vec.normalize()), -1.0, 1.0)
                )
            );
        }

        return angle;
    }

    private void breakShield(LivingEntity lastShieldBreakTarget2, boolean var2) {
        if (!this.rollHitChance()) {
            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            boolean flagx;
            if (var2 && MaceElytraTarget.get().steering()) {
                flagx = true;
            } else {
                flagx = false;
            }

            int axeSlot;
            if (!flagx && this.shieldBreaker.getValue() && lastShieldBreakTarget2.isBlocking() && !AutoGApple.get().holdsMainHand()) {
                axeSlot = this.findAxeSlot();
            } else {
                axeSlot = -1;
            }

            if (axeSlot != -1) {
                mc.player.getInventory().setSelectedSlot(axeSlot);
            }

            if (lastShieldBreakTarget2.isBlocking()) {
                lastShieldBreakTarget = lastShieldBreakTarget2;
                lastShieldBreakTime = System.currentTimeMillis();
            }

            AuraRotation activeRotation = this.activeRotation();
            if (!var2) {
                activeRotation.beforeAttack(this);
            }

            mc.interactionManager.attackEntity(mc.player, lastShieldBreakTarget2);
            if (var2) {
                MaceElytraTarget.get().onAuraAttack(lastShieldBreakTarget2);
                ElytraTarget.get().onAuraAttack(lastShieldBreakTarget2);
            }

            if (this.isLegacyClickMode()) {
                this.cooldownTracker
                    .recordAttack(
                        this.ticksSinceAttack,
                        Math.round(this.cps.getSelectedMin()),
                        Math.round(this.cps.getSelectedMax()),
                        this.randomizeClicksTiming.getValue()
                    );
            }

            this.ticksSinceAttack = 0;
            this.hitCount++;
            mc.player.swingHand(Hand.MAIN_HAND);
            if (!var2) {
                activeRotation.afterAttack(this);
            }

            if (MeleeRenderer.handlesAnyHand()) {
                MeleeController.MAIN.onAttack(true);
            }

            if (axeSlot != -1) {
                mc.player.getInventory().setSelectedSlot(selectedSlot);
            }
        } else {
            this.ticksSinceAttack = 0;
            mc.player.resetTicksSinceLastAttack();
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    private int findAxeSlot() {
        int i = 0;

        int j;
        while (true) {
            if (i >= 9) {
                j = -1;
                break;
            }

            if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem) {
                j = i;
                break;
            }

            i++;
        }

        return j;
    }

    private boolean isBetterTarget(LivingEntity target, LivingEntity target2) {
        boolean flagx = this.inReach(target);
        boolean flag1;
        if (flagx != this.inReach(target2)) {
            flag1 = flagx;
        } else {
            int j;
            String priority = this.priority.getValue();
            int i = priority.hashCode();
            label52:
            if (i != -893036542) {
                if (i != 2312) {
                    if (i == 63533343 && priority.equals("Armor")) {
                        j = 2;
                        break label52;
                    }
                } else if (priority.equals("HP")) {
                    j = 1;
                    break label52;
                }

                j = -1;
            } else {
                j = !priority.equals("Crosshair") ? -1 : 0;
            }

            float f;
            if (j != 0) {
                if (j != 1 && j - 1 != 1) {
                    f = 0.0F;
                } else {
                    f = 0.0F;
                }
            } else {
                f = 0.0F;
            }

            double d0 = this.targetScore(target);
            double d1 = this.targetScore(target2);
            boolean flag2x;
            if (!(d0 > d1 - (double)f) && d0 != d1 - (double)f && d1 - (double)f > d0) {
                flag2x = true;
            } else {
                flag2x = false;
            }

            flag1 = flag2x;
        }

        return flag1;
    }

    private int ticksUntilFalling() {
        double fallDistance = mc.player.fallDistance;
        double y = mc.player.getVelocity().y;
        int i = 0;

        while (!(fallDistance > 0.0) && (fallDistance == 0.0 || 0.0 > fallDistance) && i < 40) {
            double fallDistance2;
            if (y > 0.0 || y == 0.0) {
                fallDistance2 = fallDistance;
            } else if (0.0 > y) {
                fallDistance2 = fallDistance - y;
            } else {
                fallDistance2 = fallDistance;
            }

            int l = i + 1;
            double y2 = (y - 0.08) * 0.98;
            fallDistance = fallDistance2;
            y = y2;
            i = l;
        }

        return i;
    }

    private boolean isCeilingAbove() {
        boolean flagx;
        if (mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(0.0, 0.08, 0.0))) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean shouldWaitForCrit() {
        boolean flag2x;
        if (!this.crits.is("Off") && RotationMathUtil.canCritEnvironment() && !RotationMathUtil.canCrit()) {
            boolean flagx;
            if (mc.player.hurtTime <= 0) {
                flagx = false;
            } else {
                flagx = true;
            }

            boolean flag1 = this.crits.is("Always");
            if (!mc.player.isOnGround()) {
                if (flag1 && !flagx) {
                    flag2x = true;
                } else {
                    int i = this.ticksUntilFalling();
                    int l;
                    if (!flagx) {
                        l = 8;
                    } else {
                        l = 3;
                    }

                    boolean flag3;
                    if (i > l) {
                        flag3 = false;
                    } else {
                        flag3 = true;
                    }

                    flag2x = flag3;
                }
            } else {
                boolean flag4;
                if (!flagx && !this.isCeilingAbove() && (flag1 || this.shouldJumpForCrit())) {
                    flag4 = true;
                } else {
                    flag4 = false;
                }

                flag2x = flag4;
            }
        } else {
            flag2x = false;
        }

        return flag2x;
    }

    private void rememberTarget() {
        this.target2 = target;
        this.intValue3 = 0;
    }

    private boolean shouldPauseAttack() {
        ItemStack activeItem = mc.player.getActiveItem();
        if ((
                !this.pauseWhen.getValue("Eating")
                    || !mc.player.isUsingItem()
                    || !activeItem.contains(DataComponentTypes.FOOD)
                    || AutoGApple.get().isUsingGapple()
            )
            && (!this.pauseWhen.getValue("Blocking") || !mc.player.isBlocking())) {
            if (this.pauseWhen.getValue("Container open") && mc.currentScreen != null) {
                Screen currentScreen = mc.currentScreen;
                boolean flagx;
                if (currentScreen == null) {
                    flagx = false;
                } else {
                    flagx = currentScreen instanceof ClickGuiScreen;
                }

                if (!flagx) {
                    return true;
                }
            }

            if ((!this.pauseWhen.getValue("In web") || !RotationMathUtil.isPlayerInWeb())
                && (
                    !this.pauseWhen.getValue("Holding shield")
                        || !mc.player.getMainHandStack().isOf(Items.SHIELD) && !mc.player.getOffHandStack().isOf(Items.SHIELD)
                )
                && (!this.pauseWhen.getValue("In water") || !mc.player.isTouchingWater())) {
                if (this.pauseWhen.getValue("Charging bow") && mc.player.isUsingItem()) {
                    Item item = activeItem.getItem();
                    boolean flag1;
                    if (item == null) {
                        flag1 = false;
                    } else {
                        flag1 = item instanceof BowItem;
                    }

                    if (flag1) {
                        return true;
                    }

                    Item item2 = activeItem.getItem();
                    boolean flag2x;
                    if (item2 == null) {
                        flag2x = false;
                    } else {
                        flag2x = item2 instanceof CrossbowItem;
                    }

                    if (flag2x) {
                        return true;
                    }

                    Item item3 = activeItem.getItem();
                    boolean flag3;
                    if (item3 == null) {
                        flag3 = false;
                    } else {
                        flag3 = item3 instanceof TridentItem;
                    }

                    if (flag3) {
                        return true;
                    }
                }

                if ((!this.pauseWhen.getValue("Breaking block") || !mc.interactionManager.isBreakingBlock())
                    && (!this.onlyWeapon.getValue() || mc.player.getMainHandStack().contains(DataComponentTypes.WEAPON))) {
                    return false;
                }
            }
        }

        return true;
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (nativeModuleGate) {
            this.target2 = null;
            this.flag4 = false;
            this.flightStrikeNear = false;
            if (mc.player != null && mc.world != null && mc.interactionManager != null) {
                this.sprintPaused = false;
                this.ticksSinceAttack++;
                if (this.intValue4 > 0) {
                    this.intValue4 += -1;
                }

                if (stoptick <= 0) {
                    if (!this.shouldPauseAttack()) {
                        this.flag5 = false;
                        AuraRotation activeRotation = this.activeRotation();
                        target = this.findTarget();
                        if (target != null) {
                            this.updateTargetMotion();
                            if (!this.canTrackInFlight()) {
                                Vec3d predictedAimPoint = this.predictedAimPoint();
                                Rotation rotation = Rotation.between(this.aimEye, predictedAimPoint);
                                if (horizontalDistance(this.aimEye, predictedAimPoint) > 0.2) {
                                    this.aimYaw = rotation.yaw;
                                }

                                this.aimPitch = rotation.pitch;
                                activeRotation.onRotation(this, target, predictedAimPoint, this.isOutOfReach());
                                this.intValue4 = 3;
                                boolean isLegacyClickMode = this.isLegacyClickMode();
                                boolean flag1 = Speed.allowsAuraAttack(target);
                                if (this.isValidTarget(target) && this.isCooldownReady()) {
                                    float aimYaw = this.currentYaw(activeRotation);
                                    float pitch = this.currentPitch(activeRotation);
                                    if (flag1 && this.lookHits(aimYaw, pitch) && activeRotation.canHit(this) && (isLegacyClickMode || this.allowsAttackNow(activeRotation))) {
                                        if (!isLegacyClickMode && !(activeRotation instanceof AimRotation) && this.isFallingOrGrounded()) {
                                            mc.player.setSprinting(false);
                                        }

                                        this.rememberTarget();
                                        activeRotation.onAttack();
                                    }
                                } else {
                                    this.intValue3 = 0;
                                    if (flag1
                                        && !isLegacyClickMode
                                        && !this.isSwordRotation()
                                        && activeRotation.consumeExtraAttack()
                                        && this.isValidTarget(target)
                                        && this.lookHits(this.currentYaw(activeRotation), this.currentPitch(activeRotation))) {
                                        this.rememberTarget();
                                    }
                                }

                                boolean sprintPaused;
                                if (!isLegacyClickMode
                                    && !(activeRotation instanceof AimRotation)
                                    && flag1
                                    && this.target2 == null
                                    && this.intValue5 < 3
                                    && this.shouldAttackNow()) {
                                    sprintPaused = true;
                                } else {
                                    sprintPaused = false;
                                }

                                this.sprintPaused = sprintPaused;
                                int i;
                                if (!this.sprintPaused) {
                                    i = 0;
                                } else {
                                    i = this.intValue5 + 1;
                                }

                                this.intValue5 = i;
                                return;
                            }
                        } else {
                            this.releaseRotation();
                            activeRotation.onIdle(this);
                        }

                        return;
                    }

                    this.flag5 = true;
                    LivingEntity target2;
                    if (!Speed.isTPAuraEatingApple()) {
                        target2 = null;
                    } else {
                        target2 = this.findTarget();
                    }

                    target = target2;
                } else {
                    stoptick += -1;
                    target = null;
                }

                this.releaseRotation();
            }
        }
    }

    public boolean flightStrikeNear() {
        return this.flightStrikeNear;
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (nativeModuleGate && !packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
            mc.execute(this::resetRotations);
        }
    }

    public boolean usesGrimSilent() {
        return this.rotation.is(RotationMode.GRIM_SILENT.getName());
    }

    public static int jumpCritTicks() {
        int j;
        if (mc.player != null) {
            double jumpVelocity = (double)mc.player.getJumpVelocity();
            double d0 = 0.0;
            double jumpVelocity2 = jumpVelocity;
            int i = 0;

            while (!(d0 > 0.0) && (d0 == 0.0 || 0.0 > d0) && i < 40) {
                double d2;
                if (!(jumpVelocity2 > 0.0)) {
                    if (jumpVelocity2 != 0.0) {
                        if (0.0 > jumpVelocity2) {
                            d2 = d0 - jumpVelocity2;
                        } else {
                            d2 = d0;
                        }
                    } else {
                        d2 = d0;
                    }
                } else {
                    d2 = d0;
                }

                int k = i + 1;
                jumpVelocity = (jumpVelocity2 - 0.08) * 0.98;
                d0 = d2;
                jumpVelocity2 = jumpVelocity;
                i = k;
            }

            j = i;
        } else {
            j = 0;
        }

        return j;
    }

    public boolean canAttackIn(LivingEntity target, int var2) {
        if (target != null) {
            double d0 = this.serverReachOrMax(target);
            float range = this.range.getValue();
            if (!(d0 > (double)range) && (d0 == (double)range || (double)range > d0) && this.canAttackIn(var2, 0.95F)) {
                return true;
            }
        }

        return false;
    }

    public boolean cursorOnTarget(float yaw, float pitch) {
        Vec3d serverEye = this.serverEye();
        Vec3d vec = serverEye.add(RayTraceUtil.getVectorForRotation(pitch, yaw).multiply(this.aimDistance()));
        Box box = this.expandedTargetBox();
        Optional optional = box.raycast(serverEye, vec);
        boolean flag1;
        if (!optional.isEmpty()) {
            boolean flagx;
            if (!this.throughWalls.getValue()
                && mc.world
                        .raycast(new RaycastContext(serverEye, (Vec3d)optional.get(), ShapeType.OUTLINE, FluidHandling.NONE, mc.player))
                        .getType()
                    != Type.MISS) {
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

    public int ticksUntilCharged() {
        return this.ticksUntilCooldown(0.91F);
    }

    public double serverReach(LivingEntity target) {
        Vec3d serverEye = this.serverEye();
        return RotationMathUtil.getClosestVec(serverEye, target.getBoundingBox()).distanceTo(serverEye);
    }

    public LivingEntity selectTarget(double var1) {
        Iterator iterator = mc.world.getEntities().iterator();
        boolean flagx = false;
        double maxValue = Double.MAX_VALUE;
        Object target = null;

        while (iterator.hasNext()) {
            Object target2 = iterator.next();
            boolean flag1;
            double maxValue2;
            Object target3;
            if (!(target2 instanceof LivingEntity)) {
                flag1 = flagx;
                maxValue2 = maxValue;
                target3 = target;
            } else if (!(RotationMathUtil.getStrictDistance((Entity)target2) > var1)) {
                if (!this.isValidTarget((LivingEntity)target2)) {
                    flag1 = flagx;
                    maxValue2 = maxValue;
                    target3 = target;
                } else {
                    boolean flag3;
                    double maxValue3;
                    Object target4;
                    label42: {
                        boolean flag2x = this.inReach((LivingEntity)target2);
                        double maxValue4 = this.targetScore((LivingEntity)target2);
                        if (target != null && (!flag2x || flagx)) {
                            if (flag2x != flagx) {
                                flag3 = flagx;
                                maxValue3 = maxValue;
                                target4 = target;
                                break label42;
                            }

                            if (maxValue4 > maxValue) {
                                flag3 = flagx;
                                maxValue3 = maxValue;
                                target4 = target;
                                break label42;
                            }

                            if (maxValue4 == maxValue) {
                                flag3 = flagx;
                                maxValue3 = maxValue;
                                target4 = target;
                                break label42;
                            }

                            if (!(maxValue > maxValue4)) {
                                flag3 = flagx;
                                maxValue3 = maxValue;
                                target4 = target;
                                break label42;
                            }
                        }

                        flag3 = flag2x;
                        maxValue3 = maxValue4;
                        target4 = target2;
                    }

                    flag1 = flag3;
                    maxValue2 = maxValue3;
                    target3 = target4;
                }
            } else {
                flag1 = flagx;
                maxValue2 = maxValue;
                target3 = target;
            }

            flagx = flag1;
            maxValue = maxValue2;
            target = target3;
        }

        return (LivingEntity)target;
    }

    public boolean isSprintPaused() {
        return this.sprintPaused;
    }

    public long msSinceAttack() {
        return (long)this.ticksSinceAttack * 50L;
    }

    public boolean isValidTarget(LivingEntity target2) {
        if (this.isAllowedTarget(target2)) {
            boolean flagx;
            if (target2 == target && (this.rotation.is("HvH") || this.usesGrimSilent()) && TargetStrafe.get().ownsMovement()) {
                flagx = true;
            } else {
                flagx = false;
            }

            if (flagx || !(this.angleTo(target2) > (double)this.fov.getValue().floatValue())) {
                boolean flag1;
                if (!this.throughWalls.getValue() && !this.isVisible(target2)) {
                    flag1 = false;
                } else {
                    flag1 = true;
                }

                return flag1;
            }
        }

        return false;
    }

    public Rotation grimSilentMovementRotation() {
        if (this.isEnabled()
            && mc.player != null
            && mc.world != null
            && target != null
            && stoptick <= 0
            && target.isAlive()
            && !target.isRemoved()
            && !this.shouldPauseAttack()
            && this.rotation2 == null
            && !CrystalUtil.placementRotating()) {
            int currentPriority = RotationComponent.currentPriority;
            if (currentPriority <= 15) {
                AuraRotation activeRotation = this.activeRotation();
                if (activeRotation instanceof SilentRotation && this.isOutOfReach()) {
                    return ((SilentRotation)activeRotation).movementRotation(target, this.aimDistance(), this.throughWalls.getValue());
                }
            }
        }

        return null;
    }

    public boolean usesStrafeCriticals() {
        boolean flagx;
        if (!this.isLegacyClickMode() && !this.crits.is("Off") && this.rotation.is("HvH") && TargetStrafe.get().holdsForwardAndJump()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetCombatState();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (nativeModuleGate && mc.player != null && target != null && this.rotation2 == null && !this.flag5) {
            this.activeRotation().onFrame(this, target);
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (nativeModuleGate) {
            LivingEntity target2 = this.target2;
            boolean flagx = this.flag4;
            this.target2 = null;
            this.flag4 = false;
            if (mc.player != null && mc.interactionManager != null) {
                if (this.sprintPaused) {
                    mc.player.setSprinting(false);
                }

                if (target2 != null
                    && stoptick <= 0
                    && !this.shouldPauseAttack()
                    && !CrystalUtil.placementRotating()
                    && target2.isAlive()
                    && !target2.isRemoved()
                    && Speed.allowsAuraAttack(target2)) {
                    boolean canReachTarget;
                    if (!flagx) {
                        canReachTarget = this.inReach(target2);
                    } else {
                        canReachTarget = this.canReachTarget(target2);
                    }

                    if (canReachTarget && (this.isLegacyClickMode() || !this.isSwordRotation() || this.isCooldownReady())) {
                        if (!flagx) {
                            AuraRotation activeRotation = this.activeRotation();
                            if (!isClientSideRotation(activeRotation) || target2 == target && this.lookHits(mc.player.lastYawClient, mc.player.lastPitchClient)) {
                                if (activeRotation instanceof AimRotation) {
                                    boolean isStrafeCritReady = this.isStrafeCritReady();
                                    if (this.usesStrafeCriticals() && !isStrafeCritReady) {
                                        return;
                                    }

                                    if (isStrafeCritReady && mc.player.isSprinting()) {
                                        this.resetSprint(target2);
                                        return;
                                    }
                                }

                                this.breakShield(target2, false);
                            }
                        } else if (target2 == target && this.canAttackFromFlight() && this.isAimedAtTarget()) {
                            this.breakShield(target2, true);
                        }
                    }
                }
            }
        }
    }

    public void refreshHvHRotationAfterMovement() {
        if (this.isEnabled()
            && target != null
            && !mc.player.isGliding()
            && stoptick <= 0
            && mc.interactionManager != null
            && !this.shouldPauseAttack()
            && !CrystalUtil.placementRotating()
            && this.rotation2 == null) {
            AuraRotation activeRotation = this.activeRotation();
            if (activeRotation instanceof AimRotation && target.isAlive() && !target.isRemoved()) {
                ((AimRotation)activeRotation).aim(this, target, mc.player.getEyePos());
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.applyFreeLook();
        this.resetCombatState();
        RotationComponent.resetParentTimeout();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetCombatState();
    }

    static {
        PreLaunch.confirmNativeTrust(AttackAura.class);
    }
}

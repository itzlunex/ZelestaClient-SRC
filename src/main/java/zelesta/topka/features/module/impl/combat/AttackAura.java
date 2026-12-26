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
    private static final float FLOAT_VALUE = 0.95F;
    private static final float FLOAT_VALUE_2 = 0.91F;
    private static final double DOUBLE_VALUE = 0.6;
    private static final double DOUBLE_VALUE_2 = 0.4;
    private static final double DOUBLE_VALUE_3 = 1.5;
    private static final double DOUBLE_VALUE_4 = 0.2;
    private static final double DOUBLE_VALUE_5 = 0.25;
    private static final double DOUBLE_VALUE_6 = 4.0;
    private static final double DOUBLE_VALUE_7 = 0.5;
    private static final double DOUBLE_VALUE_8 = 0.2;
    private static final double DOUBLE_VALUE_9 = 6.0;
    private static final int INT_VALUE = 2;
    private static final int INT_VALUE_2 = 8;
    private static final int INT_VALUE_3 = 3;
    private static final int INT_VALUE_4 = 6;
    private static final int INT_VALUE_5 = 2;
    private static final double DOUBLE_VALUE_10 = 0.08;
    private static final int INT_VALUE_6 = 40;
    private static final double DOUBLE_VALUE_11 = 0.08;
    private static final double DOUBLE_VALUE_12 = 0.98;
    private static final int INT_VALUE_7 = 3;
    private static final double DOUBLE_VALUE_13 = 0.0;
    private static final double DOUBLE_VALUE_14 = 0.6;
    private static final int INT_VALUE_8 = 2;
    private static final double DOUBLE_VALUE_15 = 0.5;
    private static final int INT_VALUE_9 = 3;
    private static final int INT_VALUE_10 = 40;
    private static final float FLOAT_VALUE_3 = 0.02F;
    private static final float FLOAT_VALUE_4 = 0.25F;
    private final CooldownTracker cooldownTracker = new CooldownTracker();
    private final ModeSetting clickMode = new ModeSetting(this, "Click mode", "1.9", "1.8").onAction(this::priv_ccn);
    private final RangeSetting cps = new RangeSetting(this, "CPS", 2.0F, 8.0F, 1.0F, 20.0F, 1.0F).setVisible(this::priv_jcn);
    private final BooleanSetting randomizeClicksTiming = new BooleanSetting(this, "Randomize clicks timing", false).setVisible(this::priv_jcn);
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
    public ModeSetting rotation = new ModeSetting(this, "Rotation", priv_acn(RotationMode.GRIM));
    public NumberSetting shardSpeed = new NumberSetting(this, "Shard speed", 1.0F, 0.1F, 3.0F, 0.05F).setVisible(() -> this.rotation.is("Shard"));
    public ModeSetting movementFix = new ModeSetting(this, "Movement correction", "Focused", "Free", "Chase", "Off");
    public ModeSetting crits = new ModeSetting(this, "Criticals", "Smart", "Always", "Off").setVisible(() -> !this.priv_jcn());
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
    private int intValue;
    private LivingEntity livingEntity;
    private boolean flag;
    private boolean flightStrikeNear;
    private Rotation rotation2;
    private LivingEntity livingEntity2;
    private double doubleValue;
    private int intValue2;
    private int intValue3;
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private boolean sprintPaused;
    private int intValue4;
    private boolean flag2;
    private float floatValue;

    public static AttackAura get() {
        return Modules.get(AttackAura.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if (nativeModuleGate
            && mc.player != null
            && (target != null || this.intValue3 > 0)
            && !this.movementFix.is("Off")
            && !var1.isFixed()
            && !Speed.isTPAuraActive()) {
            boolean flagx;
            if (target != null && (this.movementFix.is("Focused") || this.movementFix.is("Chase"))) {
                flagx = true;
            } else {
                flagx = false;
            }

            if (this.priv_ucn()) {
                var1.setForward(1.0F);
                var1.setStrafe(0.0F);
                PlayerInput playerinput = var1.getInput();
                boolean flag1;
                if (!playerinput.jump() && (playerinput.sneak() || !this.priv_vcn())) {
                    flag1 = false;
                } else {
                    flag1 = true;
                }

                boolean flag2x = playerinput.sneak();
                boolean flag3;
                if (this.sprintPaused) {
                    flag3 = false;
                } else {
                    flag3 = true;
                }

                var1.setInput(new PlayerInput(true, false, false, false, flag1, flag2x, flag3));
                var1.setJumpManaged(true);
            }

            float f = mc.player.getYaw();
            boolean flag4 = this.usesGrimSilent();
            if (!flag4) {
                float f1;
                if (flagx == flag4) {
                    f1 = mc.gameRenderer.getCamera().getYaw();
                } else {
                    f1 = this.centerYaw();
                }

                MovementUtil.fixMovement(var1, f, f1);
            } else {
                boolean flag5 = mc.player.isGliding();
                if (!flag5) {
                    float f2;
                    if (flagx == flag5) {
                        f2 = Rotation.cameraYaw();
                    } else {
                        f2 = this.centerYaw();
                    }

                    MovementUtil.remapMovement(var1, f, f2);
                }
            }
        }
    }

    private void priv_ccn() {
        this.cooldownTracker.reset();
        this.livingEntity = null;
        this.flag = false;
        this.flightStrikeNear = false;
        this.priv_icn();
        this.intValue2 = 0;
        this.sprintPaused = false;
        this.intValue4 = 0;
        this.flag2 = false;
    }

    private void priv_xcn(Rotation var1) {
        this.rotation2 = var1;
        this.aimYaw = this.rotation2.yaw;
        this.aimPitch = this.rotation2.pitch;
        this.aimEye = mc.player.getEyePos();
        this.intValue3 = 3;
        Rotation rotationx = this.rotation2;
        RotationComponent.update(rotationx, 180.0F, 0.0F, 0, 18);
    }

    private static String[] priv_acn(RotationMode var0) {
        return RotationMode.names();
    }

    private AuraRotation priv_tco() {
        RotationMode rotationmode = this.priv_cco();
        return rotationmode.getRotation();
    }

    private boolean priv_ucn() {
        boolean flagx;
        if (target != null && this.movementFix.is("Chase") && !Speed.isTPAuraActive()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private double priv_wcn(LivingEntity var1) {
        double d0;
        if (var1 != null) {
            d0 = this.serverReach(var1);
        } else {
            d0 = Double.MAX_VALUE;
        }

        return d0;
    }

    public boolean lookHits(float var1, float var2) {
        boolean flag1;
        if (this.inReach(target)) {
            boolean flagx;
            if (!this.priv_ncn().contains(this.serverEye()) && !this.cursorOnTarget(var1, var2)) {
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

    private boolean priv_rcn() {
        boolean flagx;
        if (!MaceElytraTarget.get().steering() && ElytraTarget.get().ignoresLook()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private static double priv_bbcn(Vec3d var0, Vec3d var1) {
        double d0 = Math.hypot(var0.x, var0.z);
        double d1 = Math.hypot(var1.x, var1.z);
        double d2;
        if (!(d0 * d1 > 1.0E-6) && d0 * d1 != 1.0E-6 && 1.0E-6 > d0 * d1) {
            d2 = 0.5;
        } else {
            double d3 = var0.x;
            double d4 = var1.x;
            double d5 = var0.z;
            double d6 = var1.z;
            d2 = MathHelper.clamp((d6 * d5 + d3 * d4) / (d0 * d1), 0.0, 1.0);
        }

        return d2;
    }

    private RotationMode priv_cco() {
        RotationMode[] arotationmode = RotationMode.values();
        int i = arotationmode.length;
        int j = 0;

        RotationMode rotationmode1;
        while (true) {
            if (j < i) {
                RotationMode rotationmode = arotationmode[j];
                if (!this.rotation.is(rotationmode.getName())) {
                    j++;
                    continue;
                }

                rotationmode1 = rotationmode;
                break;
            }

            rotationmode1 = RotationMode.HVH;
            break;
        }

        return rotationmode1;
    }

    private boolean priv_zco() {
        Box box = mc.player.getBoundingBox().offset(0.0, mc.player.getVelocity().y, 0.0);
        ClientWorld clientworld = mc.world;
        ClientPlayerEntity clientplayerentity = mc.player;
        boolean flagx;
        if (clientworld.isSpaceEmpty(clientplayerentity, box)) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean priv_scn() {
        boolean flagx;
        if (!this.priv_rcn()) {
            if (!this.lookHits(mc.player.lastYawClient, mc.player.lastPitchClient)
                && !this.lookHits(mc.player.getYaw(), mc.player.getPitch())) {
                flagx = false;
            } else {
                flagx = true;
            }
        } else {
            boolean flag1;
            if (!this.throughWalls.getValue() && !this.priv_tcp(target)) {
                flag1 = false;
            } else {
                flag1 = true;
            }

            flagx = flag1;
        }

        return flagx;
    }

    private Box priv_ncn() {
        return target.getBoundingBox().expand(Math.max(0.0, (double)target.getTargetingMargin()));
    }

    private boolean priv_aco(int var1) {
        boolean flagx;
        if (!(this.priv_wcn(target) + (double)var1 * this.priv_bco() > this.priv_ycn())) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean priv_sco() {
        boolean flagx;
        if (!this.priv_qco() && (mc.player == null || !(mc.player.fallDistance > 0.0) || mc.player.isOnGround())) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean priv_eco() {
        boolean flag1;
        if (RotationMathUtil.canCritEnvironment() && !mc.player.isOnGround()) {
            boolean flagx;
            if (!RotationMathUtil.canCrit() ? this.priv_pco() > 1 : this.priv_zco()) {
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

    private boolean priv_jcn() {
        return this.clickMode.is("1.8");
    }

    private boolean priv_xco() {
        boolean flag2x;
        if (this.inReach(target)) {
            boolean flagx;
            if (!this.crits.is("Off") && this.priv_eco()) {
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
            if (this.priv_kco(1, f) && (flagx || !this.priv_oco())) {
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

    private boolean priv_ecn() {
        MaceElytraTarget maceelytratarget = MaceElytraTarget.get();
        boolean flag1;
        if (!maceelytratarget.steering()) {
            ElytraTarget elytratarget = ElytraTarget.get();
            boolean flagx;
            if (elytratarget.steering() && elytratarget.canAttack()) {
                flagx = true;
            } else {
                flagx = false;
            }

            flag1 = flagx;
        } else {
            flag1 = maceelytratarget.canAttack();
        }

        return flag1;
    }

    public static Box serverBox(LivingEntity var0) {
        Vec3d vec3d;
        if (var0.getInterpolator() != null && var0.getInterpolator().isInterpolating()) {
            vec3d = var0.getInterpolator().getLerpedPos();
        } else {
            vec3d = var0.getEntityPos();
        }

        return var0.getBoundingBox().offset(vec3d.subtract(var0.getEntityPos()));
    }

    private boolean priv_ico(AuraRotation var1) {
        boolean flagx;
        if (this.crits.is("Smart") && !mc.player.isOnGround() && Speed.isTPAuraActive()) {
            flagx = true;
        } else {
            boolean flag1;
            if (this.priv_uco()
                && (mc.player.isGliding() || this.priv_aco(2) || this.priv_rco() || RotationMathUtil.canCrit() || var1.allowsAttack(this, target))) {
                flag1 = true;
            } else {
                flag1 = false;
            }

            flagx = flag1;
        }

        return flagx;
    }

    private int priv_vco() {
        int i;
        if (!mc.player.isOnGround()) {
            i = this.priv_pco();
        } else {
            i = jumpCritTicks();
        }

        return i;
    }

    public float centerYaw() {
        Vec3d vec3d = serverBox(target).getCenter().add(this.targetMotion).subtract(mc.player.getEntityPos());
        if (Math.hypot(vec3d.x, vec3d.z) > 0.05) {
            this.floatValue = (float)Math.toDegrees(Math.atan2(vec3d.z, vec3d.x)) - 90.0F;
        }

        float f;
        if (!Float.isNaN(this.floatValue)) {
            f = this.floatValue;
        } else {
            f = mc.player.getYaw();
        }

        return f;
    }

    private void priv_bcn() {
        if (mc.player != null && !FreeLookComponent.forced) {
            float f;
            float f1;
            if (this.changeViewOnDisable.getValue()) {
                if (target == null) {
                    return;
                }

                f = this.aimPitch;
                f1 = this.aimYaw;
            } else {
                if (!FreeLookComponent.active) {
                    return;
                }

                f = FreeLookComponent.freePitch;
                f1 = FreeLookComponent.freeYaw;
            }

            mc.player.setYaw(mc.player.getYaw() + MathHelper.wrapDegrees(f1 - mc.player.getYaw()));
            mc.player.setPitch(MathHelper.clamp(f, -90.0F, 0.0F));
            mc.player.lastYaw = mc.player.getYaw();
            mc.player.lastPitch = mc.player.getPitch();
        }
    }

    private boolean priv_vcn() {
        boolean flag1;
        if (mc.player.isOnGround()
            && !mc.player.isSneaking()
            && !mc.player.hasVehicle()
            && !mc.player.getAbilities().flying
            && !mc.player.isClimbing()
            && !mc.player.isTouchingWater()
            && !mc.player.isInLava()
            && !this.priv_gco()) {
            boolean flagx;
            if (!this.priv_jcn()
                && !this.crits.is("Off")
                && RotationMathUtil.canCritEnvironment()
                && !(this.priv_wcn(target) > this.priv_ycn() + 0.6)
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

    private float priv_gcn(AuraRotation var1) {
        float f1;
        if (!priv_pcn(var1)) {
            float f;
            if (!var1.silent()) {
                f = mc.player.getYaw();
            } else {
                f = this.aimYaw;
            }

            f1 = f;
        } else {
            f1 = mc.player.lastYawClient;
        }

        return f1;
    }

    public boolean inReach(LivingEntity var1) {
        if (var1 != null) {
            double d0 = this.serverReach(var1);
            double d1 = this.priv_ycn();
            if (!(d0 > d1) && (d0 == d1 || d1 > d0)) {
                return true;
            }
        }

        return false;
    }

    private void priv_hcn() {
        RotationMode[] arotationmode = RotationMode.values();
        int i = arotationmode.length;

        for (int j = 0; j < i; j++) {
            arotationmode[j].getRotation().reset();
        }
    }

    private Vec3d priv_lcn() {
        Vec3d vec3d = mc.player.getEyePos();
        Box box = target.getBoundingBox();
        Vec3d vec3d1 = vec3d.add(mc.player.getVelocity());
        double d0 = MathHelper.clamp((priv_mcn(vec3d1, box.offset(this.targetMotion).getCenter()) - box.getLengthX() - 0.6) / 0.4, 0.0, 1.0);
        double d1 = this.doubleValue;
        this.aimEye = vec3d.lerp(vec3d1, d1 * d0);
        Box box1 = box.offset(this.targetMotion.multiply(d1 * d0));
        Vec3d vec3d2 = box1.getCenter();
        Vec3d vec3d3 = new Vec3d(
            vec3d2.x, MathHelper.clamp(this.aimEye.y, box1.minY + 0.2, box1.maxY + -0.2), vec3d2.z
        );
        Vec3d vec3d6;
        if (!this.throughWalls.getValue() && !RotationMathUtil.visibleFrom(this.aimEye, vec3d3)) {
            Vec3d vec3d4 = RotationMathUtil.findAimPoint(target, (double)this.range.getValue().floatValue(), false);
            Vec3d vec3d5;
            if (vec3d4 != Vec3d.ZERO) {
                vec3d5 = vec3d.add(vec3d4);
            } else {
                vec3d5 = vec3d3;
            }

            vec3d6 = vec3d5;
        } else {
            vec3d6 = vec3d3;
        }

        return vec3d6;
    }

    private void priv_kcn(LivingEntity var1) {
        mc.player.sendSprintingPacket();
        mc.player.setSprinting(false);
        mc.player.sendSprintingPacket();
        this.priv_mco(var1, false);
        mc.player.setSprinting(true);
        mc.player.sendSprintingPacket();
    }

    private double priv_ycn() {
        return Math.max(0.0, (double)this.range.getValue().floatValue() - 0.0);
    }

    private boolean priv_jco() {
        double d0 = this.priv_wcn(target);
        double d1 = this.priv_ycn();
        if (!(d0 > d1 + 0.6) && (d0 == d1 + 0.6 || d1 + 0.6 > d0)) {
            float f;
            if (!this.crits.is("Off")) {
                f = 0.91F;
            } else {
                f = 0.95F;
            }

            if (this.priv_kco(1, f)) {
                return true;
            }
        }

        return false;
    }

    private boolean priv_hco() {
        float f;
        if (!this.priv_qco()) {
            f = 0.95F;
        } else {
            f = 0.91F;
        }

        return this.priv_kco(0, f);
    }

    private void priv_icn() {
        if (this.rotation2 != null && RotationComponent.targetRotation == this.rotation2) {
            RotationComponent.resetParentTimeout();
        }

        this.rotation2 = null;
    }

    private boolean priv_dco() {
        boolean flagx;
        if (mc.player.getMainHandStack().isIn(ItemTags.SWORDS) && (this.priv_cco() != RotationMode.HVH || !this.priv_qco())) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private int priv_ocn(float var1) {
        int j;
        if (mc.player != null) {
            int i;
            if (!this.priv_jcn()) {
                float f = mc.player.getAttackCooldownProgressPerTick();
                float f1 = mc.player.getAttackCooldownProgress(0.5F);
                float f2;
                if (!this.priv_dco()) {
                    f2 = var1;
                } else {
                    f2 = 1.0F;
                }

                i = Math.max(0, MathHelper.ceil((f2 - f1) * f - 1.0E-4F));
            } else {
                i = this.cooldownTracker.ticksUntilAttack(this.ticksSinceAttack);
            }

            j = i;
        } else {
            j = 0;
        }

        return j;
    }

    private static boolean priv_pcn(AuraRotation var0) {
        boolean flagx;
        if (!(var0 instanceof AimRotation) && !(var0 instanceof SilentRotation)) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean priv_zcn(LivingEntity var1) {
        boolean flag1;
        if (!this.inReach(var1)) {
            if (this.priv_rcn()) {
                Vec3d vec3d = this.serverEye();
                double d0 = RotationMathUtil.getClosestVec(vec3d, serverBox(var1)).distanceTo(vec3d);
                double d1 = this.priv_ycn();
                boolean flagx;
                if (!(d0 > d1) && (d0 == d1 || d1 > d0)) {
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

    private boolean priv_dcn() {
        MaceElytraTarget maceelytratarget = MaceElytraTarget.get();
        ElytraTarget elytratarget = ElytraTarget.get();
        boolean flagx = maceelytratarget.steering();
        boolean flag1;
        if (!flagx && !elytratarget.steering()) {
            this.priv_icn();
            flag1 = false;
        } else {
            Vec3d vec3d = target.getBoundingBox().getCenter();
            Vec3d vec3d2;
            if (!flagx) {
                elytratarget.track(target);
                double d0 = MathHelper.clamp((this.serverReach(target) - this.priv_ycn()) / 6.0, 0.0, 1.0);
                Vec3d vec3d1 = elytratarget.prediction(target);
                vec3d2 = vec3d.add(vec3d1.multiply(d0));
            } else {
                maceelytratarget.track(target);
                vec3d2 = vec3d;
            }

            Rotation rotationx;
            if (!flagx) {
                rotationx = elytratarget.rotation(vec3d2);
            } else {
                rotationx = maceelytratarget.rotation(target, vec3d2, this.targetMotion);
            }

            this.priv_xcn(rotationx);
            if (this.priv_ecn() && this.priv_hco() && this.priv_bcp(target) && Speed.allowsAuraAttack(target) && this.priv_zcn(target) && this.priv_scn()) {
                this.priv_wco();
                this.flag = true;
            }

            boolean flag2x;
            if (!this.flag && (this.priv_ocn(0.95F) > 2 || !this.priv_qcn(2))) {
                flag2x = false;
            } else {
                flag2x = true;
            }

            this.flightStrikeNear = flag2x;
            flag1 = true;
        }

        return flag1;
    }

    private static double priv_mcn(Vec3d var0, Vec3d var1) {
        return Math.hypot(var1.x - var0.x, var1.z - var0.z);
    }

    private void priv_tcn() {
        target = null;
        this.ticksSinceAttack = 0;
        this.hitCount = 0;
        this.livingEntity2 = null;
        this.intValue3 = 0;
        this.floatValue = Float.NaN;
        this.priv_ccn();
        this.priv_hcn();
    }

    private void priv_aacn() {
        Vec3d vec3d = target.getEntityPos().subtract(target.lastX, target.lastY, target.lastZ);
        double d0;
        if (target != this.livingEntity2) {
            d0 = 0.5;
        } else {
            d0 = priv_bbcn(this.targetMotion, vec3d);
        }

        this.doubleValue = d0;
        this.livingEntity2 = target;
        this.targetMotion = vec3d;
    }

    private double priv_bco() {
        Vec3d vec3d = target.getBoundingBox().getCenter().subtract(mc.player.getEyePos());
        double d0 = Math.hypot(vec3d.x, vec3d.z);
        double d1;
        if (!(d0 > 1.0E-4) && d0 != 1.0E-4 && 1.0E-4 > d0) {
            d1 = 0.0;
        } else {
            Vec3d vec3d1 = this.targetMotion.subtract(mc.player.getVelocity());
            double d2 = vec3d1.x;
            double d3 = vec3d.x;
            double d4 = vec3d1.z;
            double d5 = vec3d.z;
            d1 = (d5 * d4 + d2 * d3) / d0;
        }

        return d1;
    }

    private float priv_fcn(AuraRotation var1) {
        float f1;
        if (!priv_pcn(var1)) {
            float f;
            if (!var1.silent()) {
                f = mc.player.getPitch();
            } else {
                f = this.aimPitch;
            }

            f1 = f;
        } else {
            f1 = mc.player.lastPitchClient;
        }

        return f1;
    }

    private boolean priv_rco() {
        boolean flagx;
        if (this.priv_qco() && this.priv_zco()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private boolean priv_qco() {
        if (!this.priv_jcn() && !this.crits.is("Off") && RotationMathUtil.canCrit()) {
            if (!this.usesStrafeCriticals()) {
                return true;
            }

            double d0 = mc.player.getVelocity().y;
            if (!(d0 > 0.0) && d0 != 0.0 && 0.0 > d0) {
                return true;
            }
        }

        return false;
    }

    private boolean priv_kco(int var1, float var2) {
        ItemStack itemstack = mc.player.getMainHandStack();
        boolean flagx;
        if (!mc.player.getItemCooldownManager().isCoolingDown(itemstack)) {
            boolean flag1;
            label40: {
                label39: {
                    if (!this.priv_jcn()) {
                        if (itemstack.isOf(Items.MACE) && mc.player.fallDistance > 1.5) {
                            return true;
                        }

                        if (!this.priv_dco()) {
                            float f = mc.player.getAttackCooldownProgress((float)var1 + 0.5F);
                            if (f > var2 || f == var2) {
                                break label39;
                            }
                        } else {
                            float f1 = mc.player.getAttackCooldownProgress((float)var1 + 0.5F);
                            if (f1 > 0.999F || f1 == 0.999F) {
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

    private boolean priv_uco() {
        if (!this.crits.is("Off")) {
            if (this.usesStrafeCriticals()) {
                return this.priv_qco();
            }

            if (this.crits.is("Always") && !this.groundFallback.getValue()) {
                return this.priv_qco();
            }

            if (!mc.player.isGliding()) {
                label62:
                if (RotationMathUtil.canCritEnvironment()) {
                    label72: {
                        if (!mc.player.isOnGround()) {
                            if (mc.player.getVelocity().y > 0.0) {
                                break label72;
                            }

                            double d0 = mc.player.fallDistance;
                            if (!(d0 > 0.0) && (d0 == 0.0 || 0.0 > d0)) {
                                break label72;
                            }
                        }

                        if (!RotationMathUtil.canCrit()) {
                            boolean flagx = this.crits.is("Smart");
                            if (this.priv_oco() && (!flagx || !this.priv_aco(this.priv_vco()))) {
                                int k;
                                if (this.priv_cco() != RotationMode.HVH) {
                                    k = 6;
                                } else {
                                    k = Math.max(6, jumpCritTicks() + 2);
                                }

                                if (flagx) {
                                    int j1 = this.intValue2++;
                                    if (j1 + 1 > k) {
                                        return true;
                                    }
                                }

                                return false;
                            }

                            this.intValue2 = 0;
                            return true;
                        }
                        break label62;
                    }

                    if (this.priv_cco() == RotationMode.HVH && this.crits.is("Smart") && this.priv_aco(this.priv_pco())) {
                        return true;
                    }

                    return false;
                }

                this.intValue2 = 0;
                return true;
            }
        }

        return true;
    }

    private boolean priv_qcn(int var1) {
        Vec3d vec3d = mc.player.getVelocity().subtract(this.targetMotion);
        Vec3d vec3d1 = this.serverEye();
        int i = 0;

        boolean flagx;
        while (true) {
            if (i > var1) {
                flagx = false;
                break;
            }

            Vec3d vec3d2 = vec3d1.add(vec3d.multiply((double)i));
            double d0 = RotationMathUtil.getClosestVec(vec3d2, target.getBoundingBox()).distanceTo(vec3d2);
            double d1 = this.priv_ycn();
            if (!(d0 > d1) && (d0 == d1 || d1 > d0)) {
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

    private boolean priv_bcp(LivingEntity var1) {
        if (var1 != mc.player && var1.isAlive() && !var1.isRemoved() && !var1.isSpectator() && !(var1 instanceof ArmorStandEntity)) {
            if (!(var1 instanceof PlayerEntity)) {
                boolean flag2x;
                if ((
                        var1 instanceof Monster
                            || var1 instanceof SlimeEntity
                            || var1 instanceof PassiveEntity
                            || var1 instanceof GolemEntity
                            || var1 instanceof VillagerEntity
                            || var1 instanceof AnimalEntity
                            || var1 instanceof FishEntity
                            || var1 instanceof AxolotlEntity
                    )
                    && this.targets.getValue("Mobs")) {
                    flag2x = true;
                } else {
                    flag2x = false;
                }

                return flag2x;
            }

            if (this.targets.getValue("Players")
                && !AntiBot.isBot((PlayerEntity)var1)
                && (!this.donTAttackTeammates.getValue() || !TeamUtil.isTeammate(mc.player, (PlayerEntity)var1))
                && (!Client.get().friendManager().isFriend(((PlayerEntity)var1).getName().getString()) || this.targets.getValue("Friends"))) {
                EquipmentSlot[] aequipmentslot = EQUIPMENT_SLOTS;
                int i = aequipmentslot.length;
                int j = 0;

                boolean flagx;
                while (true) {
                    if (j >= i) {
                        flagx = true;
                        break;
                    }

                    if (((PlayerEntity)var1).getEquippedStack(aequipmentslot[j]).contains(DataComponentTypes.EQUIPPABLE)) {
                        flagx = false;
                        break;
                    }

                    j++;
                }

                if (flagx) {
                    boolean flag1 = this.targets.getValue("Unarmored players");
                    if (!flag1) {
                        return flag1;
                    }
                }

                return true;
            }
        }

        return false;
    }

    private boolean priv_lco() {
        int j = this.ticksSinceAttack;
        if (j > 40) {
            this.intValue = 0;
        }

        float f = this.hitChance.getValue();
        this.intValue++;
        boolean flag1;
        if (!(f > 100.0F) && f != 100.0F) {
            float f1;
            if (!this.fatigueSimulation.getValue()) {
                f1 = f;
            } else {
                f1 = f * (1.0F - Math.min(0.25F, (float)(this.intValue + -1) * 0.02F));
            }

            float f2 = ThreadLocalRandom.current().nextFloat();
            boolean flagx;
            if (!(f2 * 100.0F > f1) && f2 * 100.0F != f1) {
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

    private double priv_acp(LivingEntity var1) {
        int j;
        String s = this.priority.getValue();
        int i = s.hashCode();
        label36:
        if (i != -893036542) {
            if (i != 2312) {
                if (i == 63533343 && s.equals("Armor")) {
                    j = 2;
                    break label36;
                }
            } else if (s.equals("HP")) {
                j = 1;
                break label36;
            }

            j = -1;
        } else {
            j = !s.equals("Crosshair") ? -1 : 0;
        }

        double d0;
        if (j != 0) {
            if (j != 1) {
                if (j - 1 != 1) {
                    d0 = RotationMathUtil.getStrictDistance(var1);
                } else {
                    d0 = (double)var1.getArmor();
                }
            } else {
                float f = var1.getHealth();
                float f1 = var1.getAbsorptionAmount();
                d0 = (double)(f1 + f);
            }
        } else {
            d0 = this.priv_ccp(var1);
        }

        return d0;
    }

    private boolean priv_tcp(LivingEntity var1) {
        Vec3d vec3d = mc.player.getEyePos();
        Box box = var1.getBoundingBox();
        boolean flagx;
        if (!RotationMathUtil.visibleFrom(vec3d, var1.getEyePos())
            && !RotationMathUtil.visibleFrom(vec3d, box.getCenter())
            && !RotationMathUtil.visibleFrom(vec3d, new Vec3d(var1.getX(), box.minY + 0.25, var1.getZ()))) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private LivingEntity priv_aaco() {
        double d0 = Math.max(
            (double)Math.max(this.range.getValue(), this.aimRange.getValue()),
            Math.max(MaceElytraTarget.get().trackingRange(), ElytraTarget.get().trackingRange())
        );
        LivingEntity livingentity;
        if (target == null) {
            livingentity = null;
        } else {
            double d1 = this.priv_wcn(target);
            if (!(d1 > d0 + 1.5)) {
                LivingEntity livingentity1;
                if (d1 != d0 + 1.5 && !(d0 + 1.5 > d1)) {
                    livingentity1 = null;
                } else {
                    boolean flagx;
                    if (!ElytraTarget.get().keepsTarget(target) && !MaceElytraTarget.get().keepsTarget(target)) {
                        flagx = false;
                    } else {
                        flagx = true;
                    }

                    if (!flagx) {
                        if (!this.isValidTarget(target)) {
                            livingentity1 = null;
                        } else {
                            livingentity1 = target;
                        }
                    } else {
                        if (this.priv_bcp(target)) {
                            return target;
                        }

                        livingentity1 = null;
                    }
                }

                livingentity = livingentity1;
            } else {
                livingentity = null;
            }
        }

        LivingEntity livingentity3 = this.selectTarget(d0);
        LivingEntity livingentity2;
        if (livingentity != null) {
            LivingEntity livingentity4;
            if (livingentity3 != null && livingentity3 != livingentity && this.priv_bbco(livingentity3, livingentity)) {
                livingentity4 = livingentity3;
            } else {
                livingentity4 = livingentity;
            }

            livingentity2 = livingentity4;
        } else {
            livingentity2 = livingentity3;
        }

        return livingentity2;
    }

    private boolean priv_fco() {
        boolean flagx;
        if (!TargetStrafe.get().holdsForwardAndJump()
            && (!this.priv_ucn() || TargetStrafe.get().ownsMovement() || !this.priv_vcn())
            && (mc.options == null || !mc.options.jumpKey.isPressed())
            && (mc.player == null || mc.player.input == null || !mc.player.input.playerInput.jump())
            && (!AutoJump.get().isEnabled() || mc.player == null || mc.player.input == null || !mc.player.input.playerInput.forward())) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private double priv_ccp(LivingEntity var1) {
        Vec3d vec3d = var1.getBoundingBox().getCenter().subtract(mc.player.getEyePos());
        double d0 = vec3d.lengthSquared();
        double d1;
        if (!(d0 > 1.0E-6) && d0 != 1.0E-6 && 1.0E-6 > d0) {
            d1 = 0.0;
        } else {
            d1 = Math.toDegrees(
                Math.acos(
                    MathHelper.clamp(Vec3d.fromPolar(Rotation.cameraPitch(), Rotation.cameraYaw()).dotProduct(vec3d.normalize()), -1.0, 1.0)
                )
            );
        }

        return d1;
    }

    private void priv_mco(LivingEntity var1, boolean var2) {
        if (!this.priv_lco()) {
            int i = mc.player.getInventory().getSelectedSlot();
            boolean flagx;
            if (var2 && MaceElytraTarget.get().steering()) {
                flagx = true;
            } else {
                flagx = false;
            }

            int j;
            if (!flagx && this.shieldBreaker.getValue() && var1.isBlocking() && !AutoGApple.get().holdsMainHand()) {
                j = this.priv_nco();
            } else {
                j = -1;
            }

            if (j != -1) {
                mc.player.getInventory().setSelectedSlot(j);
            }

            if (var1.isBlocking()) {
                lastShieldBreakTarget = var1;
                lastShieldBreakTime = System.currentTimeMillis();
            }

            AuraRotation aurarotation = this.priv_tco();
            if (!var2) {
                aurarotation.beforeAttack(this);
            }

            mc.interactionManager.attackEntity(mc.player, var1);
            if (var2) {
                MaceElytraTarget.get().onAuraAttack(var1);
                ElytraTarget.get().onAuraAttack(var1);
            }

            if (this.priv_jcn()) {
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
                aurarotation.afterAttack(this);
            }

            if (MeleeRenderer.handlesAnyHand()) {
                MeleeController.MAIN.onAttack(true);
            }

            if (j != -1) {
                mc.player.getInventory().setSelectedSlot(i);
            }
        } else {
            this.ticksSinceAttack = 0;
            mc.player.resetTicksSinceLastAttack();
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    private int priv_nco() {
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

    private boolean priv_bbco(LivingEntity var1, LivingEntity var2) {
        boolean flagx = this.inReach(var1);
        boolean flag1;
        if (flagx != this.inReach(var2)) {
            flag1 = flagx;
        } else {
            int j;
            String s = this.priority.getValue();
            int i = s.hashCode();
            label52:
            if (i != -893036542) {
                if (i != 2312) {
                    if (i == 63533343 && s.equals("Armor")) {
                        j = 2;
                        break label52;
                    }
                } else if (s.equals("HP")) {
                    j = 1;
                    break label52;
                }

                j = -1;
            } else {
                j = !s.equals("Crosshair") ? -1 : 0;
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

            double d0 = this.priv_acp(var1);
            double d1 = this.priv_acp(var2);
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

    private int priv_pco() {
        double d0 = mc.player.fallDistance;
        double d1 = mc.player.getVelocity().y;
        int i = 0;

        while (!(d0 > 0.0) && (d0 == 0.0 || 0.0 > d0) && i < 40) {
            double d2;
            if (d1 > 0.0 || d1 == 0.0) {
                d2 = d0;
            } else if (0.0 > d1) {
                d2 = d0 - d1;
            } else {
                d2 = d0;
            }

            int l = i + 1;
            double d3 = (d1 - 0.08) * 0.98;
            d0 = d2;
            d1 = d3;
            i = l;
        }

        return i;
    }

    private boolean priv_gco() {
        boolean flagx;
        if (mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(0.0, 0.08, 0.0))) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean priv_oco() {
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
                    int i = this.priv_pco();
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
                if (!flagx && !this.priv_gco() && (flag1 || this.priv_fco())) {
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

    private void priv_wco() {
        this.livingEntity = target;
        this.intValue2 = 0;
    }

    private boolean priv_yco() {
        ItemStack itemstack = mc.player.getActiveItem();
        if ((
                !this.pauseWhen.getValue("Eating")
                    || !mc.player.isUsingItem()
                    || !itemstack.contains(DataComponentTypes.FOOD)
                    || AutoGApple.get().isUsingGapple()
            )
            && (!this.pauseWhen.getValue("Blocking") || !mc.player.isBlocking())) {
            if (this.pauseWhen.getValue("Container open") && mc.currentScreen != null) {
                Screen screen = mc.currentScreen;
                boolean flagx;
                if (screen == null) {
                    flagx = false;
                } else {
                    flagx = screen instanceof ClickGuiScreen;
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
                    Item item = itemstack.getItem();
                    boolean flag1;
                    if (item == null) {
                        flag1 = false;
                    } else {
                        flag1 = item instanceof BowItem;
                    }

                    if (flag1) {
                        return true;
                    }

                    Item item1 = itemstack.getItem();
                    boolean flag2x;
                    if (item1 == null) {
                        flag2x = false;
                    } else {
                        flag2x = item1 instanceof CrossbowItem;
                    }

                    if (flag2x) {
                        return true;
                    }

                    Item item2 = itemstack.getItem();
                    boolean flag3;
                    if (item2 == null) {
                        flag3 = false;
                    } else {
                        flag3 = item2 instanceof TridentItem;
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
    public void onTick(TickEvent var1) {
        if (nativeModuleGate) {
            this.livingEntity = null;
            this.flag = false;
            this.flightStrikeNear = false;
            if (mc.player != null && mc.world != null && mc.interactionManager != null) {
                this.sprintPaused = false;
                this.ticksSinceAttack++;
                if (this.intValue3 > 0) {
                    this.intValue3 += -1;
                }

                if (stoptick <= 0) {
                    if (!this.priv_yco()) {
                        this.flag2 = false;
                        AuraRotation aurarotation = this.priv_tco();
                        target = this.priv_aaco();
                        if (target != null) {
                            this.priv_aacn();
                            if (!this.priv_dcn()) {
                                Vec3d vec3d = this.priv_lcn();
                                Rotation rotationx = Rotation.between(this.aimEye, vec3d);
                                if (priv_mcn(this.aimEye, vec3d) > 0.2) {
                                    this.aimYaw = rotationx.yaw;
                                }

                                this.aimPitch = rotationx.pitch;
                                aurarotation.onRotation(this, target, vec3d, this.priv_jco());
                                this.intValue3 = 3;
                                boolean flagx = this.priv_jcn();
                                boolean flag1 = Speed.allowsAuraAttack(target);
                                if (this.isValidTarget(target) && this.priv_hco()) {
                                    float f = this.priv_gcn(aurarotation);
                                    float f1 = this.priv_fcn(aurarotation);
                                    if (flag1 && this.lookHits(f, f1) && aurarotation.canHit(this) && (flagx || this.priv_ico(aurarotation))) {
                                        if (!flagx && !(aurarotation instanceof AimRotation) && this.priv_sco()) {
                                            mc.player.setSprinting(false);
                                        }

                                        this.priv_wco();
                                        aurarotation.onAttack();
                                    }
                                } else {
                                    this.intValue2 = 0;
                                    if (flag1
                                        && !flagx
                                        && !this.priv_dco()
                                        && aurarotation.consumeExtraAttack()
                                        && this.isValidTarget(target)
                                        && this.lookHits(this.priv_gcn(aurarotation), this.priv_fcn(aurarotation))) {
                                        this.priv_wco();
                                    }
                                }

                                boolean flag2x;
                                if (!flagx
                                    && !(aurarotation instanceof AimRotation)
                                    && flag1
                                    && this.livingEntity == null
                                    && this.intValue4 < 3
                                    && this.priv_xco()) {
                                    flag2x = true;
                                } else {
                                    flag2x = false;
                                }

                                this.sprintPaused = flag2x;
                                int i;
                                if (!this.sprintPaused) {
                                    i = 0;
                                } else {
                                    i = this.intValue4 + 1;
                                }

                                this.intValue4 = i;
                                return;
                            }
                        } else {
                            this.priv_icn();
                            aurarotation.onIdle(this);
                        }

                        return;
                    }

                    this.flag2 = true;
                    LivingEntity livingentity;
                    if (!Speed.isTPAuraEatingApple()) {
                        livingentity = null;
                    } else {
                        livingentity = this.priv_aaco();
                    }

                    target = livingentity;
                } else {
                    stoptick += -1;
                    target = null;
                }

                this.priv_icn();
            }
        }
    }

    public boolean flightStrikeNear() {
        return this.flightStrikeNear;
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (nativeModuleGate && !var1.isSend() && var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
            mc.execute(this::priv_hcn);
        }
    }

    public boolean usesGrimSilent() {
        return this.rotation.is(RotationMode.GRIM_SILENT.getName());
    }

    public static int jumpCritTicks() {
        int j;
        if (mc.player != null) {
            double d3 = (double)mc.player.getJumpVelocity();
            double d0 = 0.0;
            double d1 = d3;
            int i = 0;

            while (!(d0 > 0.0) && (d0 == 0.0 || 0.0 > d0) && i < 40) {
                double d2;
                if (!(d1 > 0.0)) {
                    if (d1 != 0.0) {
                        if (0.0 > d1) {
                            d2 = d0 - d1;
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
                d3 = (d1 - 0.08) * 0.98;
                d0 = d2;
                d1 = d3;
                i = k;
            }

            j = i;
        } else {
            j = 0;
        }

        return j;
    }

    public boolean canAttackIn(LivingEntity var1, int var2) {
        if (var1 != null) {
            double d0 = this.priv_wcn(var1);
            float f = this.range.getValue();
            if (!(d0 > (double)f) && (d0 == (double)f || (double)f > d0) && this.priv_kco(var2, 0.95F)) {
                return true;
            }
        }

        return false;
    }

    public boolean cursorOnTarget(float var1, float var2) {
        Vec3d vec3d = this.serverEye();
        Vec3d vec3d1 = vec3d.add(RayTraceUtil.getVectorForRotation(var2, var1).multiply(this.priv_ycn()));
        Box box = this.priv_ncn();
        Optional optional = box.raycast(vec3d, vec3d1);
        boolean flag1;
        if (!optional.isEmpty()) {
            boolean flagx;
            if (!this.throughWalls.getValue()
                && mc.world
                        .raycast(new RaycastContext(vec3d, (Vec3d)optional.get(), ShapeType.OUTLINE, FluidHandling.NONE, mc.player))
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
        return this.priv_ocn(0.91F);
    }

    public double serverReach(LivingEntity var1) {
        Vec3d vec3d = this.serverEye();
        return RotationMathUtil.getClosestVec(vec3d, var1.getBoundingBox()).distanceTo(vec3d);
    }

    public LivingEntity selectTarget(double var1) {
        Iterator iterator = mc.world.getEntities().iterator();
        boolean flagx = false;
        double d0 = Double.MAX_VALUE;
        Object object = null;

        while (iterator.hasNext()) {
            Object object1 = iterator.next();
            boolean flag1;
            double d1;
            Object object2;
            if (!(object1 instanceof LivingEntity)) {
                flag1 = flagx;
                d1 = d0;
                object2 = object;
            } else if (!(RotationMathUtil.getStrictDistance((Entity)object1) > var1)) {
                if (!this.isValidTarget((LivingEntity)object1)) {
                    flag1 = flagx;
                    d1 = d0;
                    object2 = object;
                } else {
                    boolean flag3;
                    double d3;
                    Object object3;
                    label42: {
                        boolean flag2x = this.inReach((LivingEntity)object1);
                        double d2 = this.priv_acp((LivingEntity)object1);
                        if (object != null && (!flag2x || flagx)) {
                            if (flag2x != flagx) {
                                flag3 = flagx;
                                d3 = d0;
                                object3 = object;
                                break label42;
                            }

                            if (d2 > d0) {
                                flag3 = flagx;
                                d3 = d0;
                                object3 = object;
                                break label42;
                            }

                            if (d2 == d0) {
                                flag3 = flagx;
                                d3 = d0;
                                object3 = object;
                                break label42;
                            }

                            if (!(d0 > d2)) {
                                flag3 = flagx;
                                d3 = d0;
                                object3 = object;
                                break label42;
                            }
                        }

                        flag3 = flag2x;
                        d3 = d2;
                        object3 = object1;
                    }

                    flag1 = flag3;
                    d1 = d3;
                    object2 = object3;
                }
            } else {
                flag1 = flagx;
                d1 = d0;
                object2 = object;
            }

            flagx = flag1;
            d0 = d1;
            object = object2;
        }

        return (LivingEntity)object;
    }

    public boolean isSprintPaused() {
        return this.sprintPaused;
    }

    public long msSinceAttack() {
        return (long)this.ticksSinceAttack * 50L;
    }

    public boolean isValidTarget(LivingEntity var1) {
        if (this.priv_bcp(var1)) {
            boolean flagx;
            if (var1 == target && (this.rotation.is("HvH") || this.usesGrimSilent()) && TargetStrafe.get().ownsMovement()) {
                flagx = true;
            } else {
                flagx = false;
            }

            if (flagx || !(this.priv_ccp(var1) > (double)this.fov.getValue().floatValue())) {
                boolean flag1;
                if (!this.throughWalls.getValue() && !this.priv_tcp(var1)) {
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
            && !this.priv_yco()
            && this.rotation2 == null
            && !CrystalUtil.placementRotating()) {
            int i = RotationComponent.currentPriority;
            if (i <= 15) {
                AuraRotation aurarotation = this.priv_tco();
                if (aurarotation instanceof SilentRotation && this.priv_jco()) {
                    return ((SilentRotation)aurarotation).movementRotation(target, this.priv_ycn(), this.throughWalls.getValue());
                }
            }
        }

        return null;
    }

    public boolean usesStrafeCriticals() {
        boolean flagx;
        if (!this.priv_jcn() && !this.crits.is("Off") && this.rotation.is("HvH") && TargetStrafe.get().holdsForwardAndJump()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_tcn();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (nativeModuleGate && mc.player != null && target != null && this.rotation2 == null && !this.flag2) {
            this.priv_tco().onFrame(this, target);
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (nativeModuleGate) {
            LivingEntity livingentity = this.livingEntity;
            boolean flagx = this.flag;
            this.livingEntity = null;
            this.flag = false;
            if (mc.player != null && mc.interactionManager != null) {
                if (this.sprintPaused) {
                    mc.player.setSprinting(false);
                }

                if (livingentity != null
                    && stoptick <= 0
                    && !this.priv_yco()
                    && !CrystalUtil.placementRotating()
                    && livingentity.isAlive()
                    && !livingentity.isRemoved()
                    && Speed.allowsAuraAttack(livingentity)) {
                    boolean flag1;
                    if (!flagx) {
                        flag1 = this.inReach(livingentity);
                    } else {
                        flag1 = this.priv_zcn(livingentity);
                    }

                    if (flag1 && (this.priv_jcn() || !this.priv_dco() || this.priv_hco())) {
                        if (!flagx) {
                            AuraRotation aurarotation = this.priv_tco();
                            if (!priv_pcn(aurarotation) || livingentity == target && this.lookHits(mc.player.lastYawClient, mc.player.lastPitchClient)) {
                                if (aurarotation instanceof AimRotation) {
                                    boolean flag2x = this.priv_qco();
                                    if (this.usesStrafeCriticals() && !flag2x) {
                                        return;
                                    }

                                    if (flag2x && mc.player.isSprinting()) {
                                        this.priv_kcn(livingentity);
                                        return;
                                    }
                                }

                                this.priv_mco(livingentity, false);
                            }
                        } else if (livingentity == target && this.priv_ecn() && this.priv_scn()) {
                            this.priv_mco(livingentity, true);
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
            && !this.priv_yco()
            && !CrystalUtil.placementRotating()
            && this.rotation2 == null) {
            AuraRotation aurarotation = this.priv_tco();
            if (aurarotation instanceof AimRotation && target.isAlive() && !target.isRemoved()) {
                ((AimRotation)aurarotation).aim(this, target, mc.player.getEyePos());
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_bcn();
        this.priv_tcn();
        RotationComponent.resetParentTimeout();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_tcn();
    }

    static {
        PreLaunch.confirmNativeTrust(AttackAura.class);
    }
}

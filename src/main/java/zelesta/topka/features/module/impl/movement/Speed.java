package zelesta.topka.features.module.impl.movement;

import java.util.ArrayDeque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import zelesta.engine.Client;
import zelesta.engine.PreLaunch;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.features.module.impl.combat.AutoTotem;
import zelesta.topka.features.module.impl.combat.aura.ElytraTargetFlight;
import zelesta.topka.features.module.impl.utils.FakePlayer;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.JumpEvent;
import zelesta.topka.other.manager.event_impl.MoveEvent;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.TimerSpeedImpl;
import zelesta.topka.other.utils.player.ArmorSwapUtil;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "Speed",
    desc = "Faster movement speed",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class Speed extends Module {
    private static volatile boolean nativeModuleGate = true;
    public ModeSetting type = new ModeSetting(
            this, "Mode", "Polar", "Vanilla", "NCP", "Grim Timer", "Spooky Timer", "FunTime", "Vulcan", "Intave", "ElytraSurf", "TPAura"
        )
        .alias("Motion", "NCP")
        .alias("MetaHvH", "NCP")
        .onAction(this::resetTpAura);
    public final NumberSetting polarExpand = new NumberSetting(this, "Polar expand", 0.2F, 0.0F, 1.5F, 0.05F).setVisible(() -> this.type.is("Polar"));
    public final NumberSetting polarSpeed = new NumberSetting(this, "Polar speed", 0.08F, 0.01F, 0.15F, 0.005F).setVisible(() -> this.type.is("Polar"));
    public final ModeSetting polarDirection = new ModeSetting(this, "Direction", "Input", "Target").setVisible(() -> this.type.is("Polar"));
    public NumberSetting speed = new NumberSetting(this, "Vanilla speed", 1.5F, 1.0F, 5.0F, 0.1F).setVisible(() -> this.type.is("Vanilla"));
    public final NumberSetting tpAuraSpeed = new NumberSetting(this, "TPAura speed (BPS)", 22.0F, 4.0F, 30.0F, 0.5F).setVisible(() -> this.type.is("TPAura"));
    public final NumberSetting tpAuraRetreat = new NumberSetting(this, "TPAura retreat distance", 3.5F, 1.0F, 5.0F, 0.1F)
        .setVisible(() -> this.type.is("TPAura"));
    public NumberSetting ncpSpeed = new NumberSetting(this, "Speed", 1.0F, 0.5F, 1.5F, 0.01F).setVisible(() -> this.type.is("NCP"));
    public BooleanSetting ncpAutoJump = new BooleanSetting(this, "Auto jump", true).setVisible(() -> this.type.is("NCP"));
    public NumberSetting timerSlow = new NumberSetting(this, "Slow timer", 0.3F, 0.1F, 1.0F, 0.05F).setVisible(() -> this.type.is("Grim Timer"));
    public NumberSetting timerFast = new NumberSetting(this, "Fast timer", 1.7F, 1.0F, 4.0F, 0.1F).setVisible(() -> this.type.is("Grim Timer"));
    public BooleanSetting timerAuraSync = new BooleanSetting(this, "Aura sync", true).setVisible(() -> this.type.is("Grim Timer"));
    public BooleanSetting timerJump = new BooleanSetting(this, "Auto jump", true).setVisible(() -> this.type.is("Grim Timer"));
    public NumberSetting vulcanSpeed = new NumberSetting(this, "Vulcan speed", 0.29F, 0.24F, 0.32F, 0.01F).setVisible(() -> this.type.is("Vulcan"));
    public BooleanSetting vulcanAutoJump = new BooleanSetting(this, "Vulcan auto jump", true).setVisible(() -> this.type.is("Vulcan"));
    public BooleanSetting vulcanSetbackDisable = new BooleanSetting(this, "Vulcan setback disable", true).setVisible(() -> this.type.is("Vulcan"));
    public NumberSetting intaveBoost = new NumberSetting(this, "Intave boost", 0.27F, 0.05F, 0.27F, 0.01F).setVisible(() -> this.type.is("Intave"));
    public BooleanSetting surfAutoEquip = new BooleanSetting(this, "Auto equip", true).setVisible(() -> this.type.is("ElytraSurf"));
    public BooleanSetting ignoreInFluid = new BooleanSetting(this, "Ignore fluids", false);
    public BooleanSetting ignoreWhileSneaking = new BooleanSetting(this, "Ignore sneaking", false);
    private String text;
    private final ElytraTargetFlight elytraTargetFlight = new ElytraTargetFlight();
    private ClientPlayerEntity player2;
    private double doubleValue15;
    private volatile boolean flag78;
    private int intValue62;
    private volatile int intValue63;
    private int intValue64;
    private int intValue65;
    private int intValue66;
    private boolean flag79;
    private volatile boolean flag80;
    private int intValue67;
    private int intValue68;
    private int intValue69;
    private int intValue70;
    private boolean flag81;
    private Speed.Mode_gz charging = Speed.Mode_gz.CHARGING;
    private boolean flag82;
    private boolean flag83;
    private int intValue71;
    private int intValue72;
    private long lastTime17;
    private boolean flag84;
    private final ArrayDeque<CommonPongC2SPacket> arrayDeque3 = new ArrayDeque<>();
    private static final double DOUBLE_VALUE_80 = 3.0;
    private static final int INT_VALUE_60 = 3;
    private static final double DOUBLE_VALUE_81 = 2.0;
    private static final double DOUBLE_VALUE_82 = 0.6;
    private static final int INT_VALUE_61 = 10;
    private static final double DOUBLE_VALUE_83 = 1.0E-4;
    private static final float FLOAT_VALUE_26 = 0.32F;
    private static final float FLOAT_VALUE_27 = 0.28F;
    private static final float FLOAT_VALUE_28 = 1.5F;
    private static final float FLOAT_VALUE_29 = 0.05F;
    private static final float FLOAT_VALUE_30 = 1.7F;
    private static final long LONG_VALUE_24 = 1250000000L;
    private static final long LONG_VALUE_25 = 2400000000L;
    private static final int INT_VALUE_62 = 4;
    private static final double DOUBLE_VALUE_84 = 0.25;
    private static final double DOUBLE_VALUE_85 = 0.39;
    private static final double DOUBLE_VALUE_86 = 0.2;
    private static final double DOUBLE_VALUE_87 = 0.15;
    private static final double DOUBLE_VALUE_88 = 1.25;
    private static final double DOUBLE_VALUE_89 = 0.3;
    private static final double DOUBLE_VALUE_90 = 1.05;
    private static final int INT_VALUE_63 = 2;

    public static Speed get() {
        return Modules.get(Speed.class);
    }

    @Subscribe(
        priority = -501
    )
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (nativeModuleGate) {
            if (this.type.is("TPAura")) {
                this.tickTpAura(moveInputEvent);
            } else {
                ClientPlayerEntity player = mc.player;
                if (player != null && mc.world != null && this.type.is("NCP") && this.flag79 && this.canMove(player)) {
                    float forward = moveInputEvent.getForward();
                    float strafe = moveInputEvent.getStrafe();
                    if (!((double)Math.abs(forward) <= 1.0E-4) || !((double)Math.abs(strafe) <= 1.0E-4)) {
                        PlayerInput input = moveInputEvent.getInput();
                        boolean flagx = input.sprint();
                        if (!player.horizontalCollision
                            && !player.isUsingItem()
                            && !AttackAura.get().isSprintPaused()
                            && !AutoTotem.get().holdsSprint()) {
                            player.setSprinting(true);
                            flagx = true;
                        }

                        boolean flag1 = input.jump();
                        if (!moveInputEvent.isJumpManaged() && this.shouldAutoJump(player, forward, strafe)) {
                            flag1 = true;
                        }

                        if (flag1 != input.jump() || flagx != input.sprint()) {
                            moveInputEvent.setInput(
                                new PlayerInput(
                                    input.forward(),
                                    input.backward(),
                                    input.left(),
                                    input.right(),
                                    flag1,
                                    input.sneak(),
                                    flagx
                                )
                            );
                        }
                    }
                }
            }
        }
    }

    private void resetTpAura() {
        this.elytraTargetFlight.reset();
        this.player2 = null;
        this.flag78 = false;
        this.intValue62 = 0;
    }

    private double baseSpeed(ClientPlayerEntity player) {
        double d0 = 1.0;
        StatusEffectInstance statusEffect = player.getStatusEffect(StatusEffects.SPEED);
        if (statusEffect != null) {
            d0 *= 1.0 + 0.2 * (double)(statusEffect.getAmplifier() + 1);
        }

        StatusEffectInstance statusEffect2 = player.getStatusEffect(StatusEffects.SLOWNESS);
        if (statusEffect2 != null) {
            d0 /= 1.0 + 0.15 * (double)(statusEffect2.getAmplifier() + 1);
        }

        return d0;
    }

    private void resetNcp() {
        this.flag79 = false;
        this.flag80 = false;
        this.intValue67 = 0;
    }

    private void setStrafeVelocity(ClientPlayerEntity player, float vulcanSpeed) {
        double[] direction = MovementUtil.calculateDirection((double)vulcanSpeed);
        Vec3d velocity = player.getVelocity();
        player.setVelocity(direction[0], velocity.y, direction[1]);
    }

    private void resetGrimTimer() {
        if (this.flag81) {
            TimerSpeedImpl.resetSpeed();
        }

        this.flag81 = false;
        this.intValue68 = 0;
        this.intValue69 = 0;
        this.intValue70 = 0;
    }

    private void startCharging() {
        this.flushPackets();
        this.charging = Speed.Mode_gz.CHARGING;
        this.flag83 = false;
        this.intValue71 = 0;
        this.intValue72 = 0;
        this.lastTime17 = System.nanoTime();
        TimerSpeedImpl.setSpeed(0.05F);
    }

    private void tickTpAura(MoveInputEvent moveInputEvent) {
        ClientPlayerEntity player = mc.player;
        if (player != null && mc.world != null && player.isAlive() && !player.isSpectator() && !this.flag78) {
            if (this.canStrafe(player)
                && (!player.isUsingItem() || isTPAuraEatingApple())
                && !player.isSneaking()
                && !moveInputEvent.getInput().sneak()
                && this.intValue62 <= 0
                && mc.currentScreen == null) {
                AttackAura attackAura = AttackAura.get();
                LivingEntity target = attackAura.isEnabled() ? AttackAura.target : null;
                if (target != null && (!target.isAlive() || target.isRemoved() || target.getEntityWorld() != mc.world)) {
                    target = null;
                }

                Vec2f vec2f = this.elytraTargetFlight
                    .steer(player, target, (double)this.tpAuraRetreat.getValue().floatValue(), moveInputEvent.getForward(), moveInputEvent.getStrafe());
                PlayerInput input = moveInputEvent.getInput();
                boolean flagx = vec2f.lengthSquared() > 0.0F;
                moveInputEvent.setForward(vec2f.y);
                moveInputEvent.setStrafe(vec2f.x);
                moveInputEvent.setInput(
                    new PlayerInput(
                        vec2f.y > 0.0F,
                        vec2f.y < 0.0F,
                        vec2f.x > 0.0F,
                        vec2f.x < 0.0F,
                        input.jump(),
                        input.sneak(),
                        flagx && !attackAura.isSprintPaused() && !AutoTotem.get().holdsSprint()
                    )
                );
            } else {
                this.elytraTargetFlight.pauseLeg();
            }
        } else {
            this.elytraTargetFlight.reset();
        }
    }

    private void tickIntave(ClientPlayerEntity player) {
        if (!MovementUtil.isMoving()) {
            this.intValue66 = 0;
        } else {
            this.intValue66 = player.isOnGround() ? 0 : this.intValue66 + 1;
            if (player.input.getMovementInput().y > 0.0F) {
                player.setSprinting(true);
            }

            if (player.isSprinting() && (player.isOnGround() || this.intValue66 == 11)) {
                MovementUtil.setSpeed(0.2873 + this.intaveBoost.getValue().doubleValue());
            }

            Vec3d velocity = player.getVelocity();
            if (velocity.y > 0.003 && player.isSprinting()) {
                player.setVelocity(velocity.x * 1.00075, velocity.y, velocity.z * 1.00075);
            }
        }
    }

    private void trackBaseY(ClientPlayerEntity player) {
        if (player != null && this.player2 != player) {
            this.player2 = player;
            this.doubleValue15 = player.getY() - 1.0;
        }
    }

    private void releaseJump() {
        if (mc.player != null && !InputUtil.isKeyPressed(mc.getWindow(), mc.options.jumpKey.getDefaultKey().getCode())) {
            mc.options.jumpKey.setPressed(false);
        }
    }

    private void startBoosting() {
        this.charging = Speed.Mode_gz.BOOSTING;
        this.flag83 = false;
        this.intValue71 = 0;
        this.intValue72 = 0;
        this.lastTime17 = System.nanoTime();
        TimerSpeedImpl.setSpeed(1.7F);
    }

    private void resetMode(String text) {
        switch (text) {
            case "Polar":
                this.intValue63 = 0;
                break;
            case "Grim Timer":
                this.resetGrimTimer();
                break;
            case "Spooky Timer":
                this.resetSpookyTimer();
                break;
            case "ElytraSurf":
                this.releaseJump();
                break;
            case "Vulcan":
                this.stopVulcan();
                break;
            case "NCP":
                this.resetNcp();
                break;
            case "TPAura":
                this.resetTpAura();
        }
    }

    private boolean canStrafe(ClientPlayerEntity player) {
        return player != null
            && !player.getAbilities().flying
            && !player.isGliding()
            && !player.isClimbing()
            && !player.hasVehicle()
            && !player.isTouchingWater()
            && !player.isInLava()
            && (!this.ignoreWhileSneaking.getValue() || !player.isSneaking());
    }

    private boolean isBoat(Entity entity) {
        return EntityType.getId(entity.getType()).getPath().contains("boat");
    }

    private void tickPolar(ClientPlayerEntity player) {
        if (this.intValue63 > 0) {
            this.intValue63--;
        } else if (!player.isGliding() && !player.isSwimming() && !player.hasVehicle() && !player.getAbilities().flying) {
            Box box = player.getBoundingBox().expand((double)this.polarExpand.getValue().floatValue());
            int i = 0;

            for (Entity entity : mc.world.getEntities()) {
                if (this.isPushableEntity(player, entity) && box.intersects(entity.getBoundingBox())) {
                    i++;
                }
            }

            i = Math.min(i, 3);
            if (i != 0) {
                LivingEntity target = AttackAura.get().isEnabled() ? AttackAura.target : null;
                double direction;
                if (this.polarDirection.is("Target") && target != null && target.isAlive()) {
                    Vec3d vec = target.getEntityPos().subtract(target.lastX, target.lastY, target.lastZ);
                    Vec3d vec2 = target.getEntityPos().add(vec.multiply(2.0)).subtract(player.getEntityPos());
                    if (Math.hypot(vec2.x, vec2.z) < 0.05) {
                        return;
                    }

                    direction = Math.atan2(-vec2.x, vec2.z);
                } else {
                    if (!this.hasMovementInput(player)) {
                        return;
                    }

                    direction = (double)MovementUtil.getDirection();
                }

                double d7 = (double)(this.polarSpeed.getValue() * (float)i);
                Vec3d velocity = player.getVelocity();
                double d0 = -Math.sin(direction);
                double cos = Math.cos(direction);
                if (player.hurtTime <= 0 || !(velocity.x * d0 + velocity.z * cos < 0.0)) {
                    double d2 = velocity.x + d0 * d7;
                    double d3 = velocity.z + cos * d7;
                    double d4 = Math.max(0.6, velocity.horizontalLength());
                    double length = Math.hypot(d2, d3);
                    if (length > d4) {
                        d2 *= d4 / length;
                        d3 *= d4 / length;
                    }

                    player.setVelocity(d2, velocity.y, d3);
                }
            }
        }
    }

    private void updateGroundState(ClientPlayerEntity player) {
        if (this.flag80) {
            this.flag80 = false;
            this.intValue67 = 2;
        }

        if (this.intValue67 > 0) {
            this.intValue67--;
            this.flag79 = false;
        } else if (!this.canMove(player)) {
            this.resetNcp();
        } else {
            this.flag79 = true;
        }
    }

    private void resetSpookyTimer() {
        this.flushPackets();
        boolean flagx = this.flag82;
        this.flag82 = false;
        this.charging = Speed.Mode_gz.CHARGING;
        this.flag83 = false;
        this.intValue71 = 0;
        this.intValue72 = 0;
        this.lastTime17 = 0L;
        if (flagx) {
            TimerSpeedImpl.resetSpeed();
        }
    }

    private void tickFunTime(ClientPlayerEntity player) {
        if (!player.isSwimming() && !player.isGliding() && !player.isSneaking() && !(player.getBoundingBox().getLengthY() >= 1.5)) {
            float f = player.hasStatusEffect(StatusEffects.SPEED) ? 0.32F : 0.28F;
            this.accelerateStrafe(player, (double)f);
        }
    }

    private boolean canMove(ClientPlayerEntity player) {
        return player != null
            && !player.getAbilities().flying
            && !player.isGliding()
            && !player.isClimbing()
            && !player.hasVehicle()
            && !player.isTouchingWater()
            && !player.isInLava()
            && player.getHungerManager().getFoodLevel() > 6
            && (!this.ignoreWhileSneaking.getValue() || !player.isSneaking());
    }

    private boolean shouldAutoJump(ClientPlayerEntity player, float forward, float strafe) {
        if (!this.ncpAutoJump.getValue() || !player.isOnGround() || player.isSneaking() || !this.hasHeadroom(player)) {
            return false;
        } else if (!player.horizontalCollision) {
            return true;
        } else {
            Step step = Client.get().moduleManager().get(Step.class);
            if (step != null && step.isEnabled()) {
                return false;
            } else {
                double d0 = Math.toRadians((double)player.getYaw()) - Math.atan2((double)strafe, (double)forward);
                double d1 = -Math.sin(d0);
                double cos = Math.cos(d0);
                return mc.world.isSpaceEmpty(player, player.getBoundingBox().offset(d1 * 0.3, 1.05, cos * 0.3));
            }
        }
    }

    private void tickVanilla(ClientPlayerEntity player) {
        if (!player.isSubmergedInWater()) {
            this.accelerateStrafe(player, (double)(this.speed.getValue() / 3.0F));
        }
    }

    private void tickElytraSurf(ClientPlayerEntity player) {
        if (!player.isTouchingWater() && !player.isClimbing()) {
            if (!ArmorSwapUtil.isChestEquippedWith(Items.ELYTRA)) {
                if (this.surfAutoEquip.getValue()) {
                    ArmorSwapUtil.equipChest(Items.ELYTRA);
                }
            } else if (player.isOnGround()) {
                if (!player.isGliding()) {
                    if (MovementUtil.isMoving()) {
                        mc.options.jumpKey.setPressed(true);
                    }
                } else if (!mc.options.jumpKey.isPressed()) {
                    player.jump();
                    Vec3d velocity = player.getVelocity();
                    player.setVelocity(velocity.x, 0.25, velocity.z);
                }
            } else if (!player.isGliding() && player.getVelocity().y < 0.0 && MovementUtil.isMoving()) {
                player.networkHandler.sendPacket(new ClientCommandC2SPacket(player, Mode.START_FALL_FLYING));
            }
        }
    }

    private void flushPackets() {
        if (!this.arrayDeque3.isEmpty()) {
            if (mc.player == null) {
                this.arrayDeque3.clear();
            } else {
                this.flag84 = true;

                CommonPongC2SPacket commonPongC2SPacket;
                try {
                    while ((commonPongC2SPacket = this.arrayDeque3.poll()) != null) {
                        mc.player.networkHandler.sendPacket(commonPongC2SPacket);
                    }
                } finally {
                    this.flag84 = false;
                }
            }
        }
    }

    private void tickGrimTimer(ClientPlayerEntity player) {
        if (this.hasMovementInput(player) && !player.getAbilities().flying && !player.isTouchingWater()) {
            this.flag81 = true;
            if (this.timerAuraSync.getValue()
                && this.intValue70 <= 0
                && AttackAura.get().isEnabled()
                && AttackAura.target != null
                && player.getAttackCooldownProgress(0.5F) >= 0.88F) {
                this.intValue70 = 2;
            }

            if (this.intValue70 > 0) {
                TimerSpeedImpl.setSpeed(1.0F);
                this.intValue70--;
            } else if (this.intValue68 % 2 == 0) {
                TimerSpeedImpl.setSpeed(this.timerFast.getValue());
            } else {
                TimerSpeedImpl.setSpeed(this.timerSlow.getValue());
                player.networkHandler.sendPacket(new ClientCommandC2SPacket(player, Mode.START_FALL_FLYING));
            }

            this.intValue69 = player.verticalCollision ? this.intValue69 + 1 : 0;
            if (this.timerJump.getValue() && this.intValue69 >= 1 && player.isOnGround()) {
                player.jump();
            }

            if (this.intValue68 > 3 && this.intValue68 % 2 == 0) {
                double d0 = player.isOnGround() ? 0.085 : 0.03;
                double direction = (double)MovementUtil.getDirection();
                player.addVelocity(-Math.sin(direction) * d0, 0.03, Math.cos(direction) * d0);
            }

            this.intValue68++;
        } else {
            this.resetGrimTimer();
        }
    }

    private void tickSpookyTimer(ClientPlayerEntity player) {
        if (!MovementUtil.isMoving()) {
            this.resetSpookyTimer();
        } else {
            long now = System.nanoTime();
            if (!this.flag82) {
                this.flag82 = true;
                this.startCharging();
            } else {
                if (this.charging == Speed.Mode_gz.BOOSTING) {
                    if (player.verticalCollision) {
                        this.intValue72++;
                        if (this.flag83) {
                            this.flag83 = false;
                            this.intValue71++;
                        }
                    } else {
                        this.flag83 = true;
                        this.intValue72 = 0;
                        if (this.intValue71 >= 4 && player.getVelocity().y <= 0.0) {
                            this.startCharging();
                            return;
                        }
                    }

                    player.setSprinting(true);
                    if (this.intValue72 > 0) {
                        mc.options.jumpKey.setPressed(true);
                    }
                }

                if (this.charging == Speed.Mode_gz.CHARGING && now - this.lastTime17 >= 1250000000L) {
                    this.startBoosting();
                } else if (this.charging == Speed.Mode_gz.BOOSTING && now - this.lastTime17 >= 2400000000L) {
                    this.startCharging();
                }
            }
        }
    }

    private boolean hasMovementInput(ClientPlayerEntity player) {
        Vec2f movementInput = player.input.getMovementInput();
        return (double)Math.abs(movementInput.x) > 1.0E-4 || (double)Math.abs(movementInput.y) > 1.0E-4;
    }

    private void tickVulcan(ClientPlayerEntity player) {
        if (this.intValue65 > 0) {
            this.intValue65--;
        }

        if (!MovementUtil.isMoving() || player.isTouchingWater() || player.isInLava() || player.isClimbing() || player.isGliding() || player.hasVehicle()) {
            this.intValue64 = 0;
        } else if (player.isOnGround()) {
            this.intValue64 = 0;
            this.intValue65 = 8;
            if (this.vulcanAutoJump.getValue() && !mc.options.sneakKey.isPressed()) {
                player.jump();
                this.setStrafeVelocity(player, Math.min(this.vulcanSpeed.getValue(), 0.27F));
            }
        } else {
            this.intValue64++;
            float vulcanSpeed = this.vulcanSpeed.getValue();

            float vulcanSpeed2 = switch (this.intValue64) {
                case 1 -> Math.min(vulcanSpeed + 0.015F, 0.31F);
                case 2 -> vulcanSpeed;
                case 3 -> Math.max(0.24F, vulcanSpeed - 0.01F);
                default -> Math.min(Math.max(0.24F, vulcanSpeed - 0.005F), 0.295F);
            };
            if (this.intValue64 == 4 && player.getVelocity().y > -0.18) {
                Vec3d velocity = player.getVelocity();
                player.setVelocity(velocity.x, -0.18, velocity.z);
            }

            if (this.intValue64 > 4 && this.intValue64 % 6 == 0) {
                vulcanSpeed2 *= 0.94F;
            }

            if (player.horizontalCollision) {
                vulcanSpeed2 *= 0.65F;
            }

            this.setStrafeVelocity(player, vulcanSpeed2);
        }
    }

    private void accelerateStrafe(ClientPlayerEntity player, double var2) {
        Vec2f movementInput = player.input.getMovementInput();
        float y = movementInput.y;
        float x = movementInput.x;
        float length = (float)Math.sqrt((double)(y * y + x * x));
        if ((double)length < 1.0E-4) {
            Vec3d velocity = player.getVelocity();
            player.setVelocity(0.0, velocity.y, 0.0);
        } else {
            y /= length;
            x /= length;
            float yaw = (float)Math.toRadians((double)player.getYaw());
            double d0 = (double)(-y) * Math.sin((double)yaw) + (double)x * Math.cos((double)yaw);
            double d1 = (double)y * Math.cos((double)yaw) + (double)x * Math.sin((double)yaw);
            Vec3d velocity = player.getVelocity();
            player.setVelocity(d0 * var2, velocity.y, d1 * var2);
        }
    }

    private void stopVulcan() {
        this.intValue64 = 0;
        this.intValue65 = 10;
    }

    private boolean isPushableEntity(ClientPlayerEntity player, Entity entity) {
        return entity != player && entity != FakePlayer.fakePlayer && !(entity instanceof ArmorStandEntity) && !entity.isSpectator()
            ? entity instanceof LivingEntity || this.isBoat(entity)
            : false;
    }

    private boolean hasHeadroom(ClientPlayerEntity player) {
        return mc.world != null && !mc.world.getBlockCollisions(player, player.getBoundingBox().offset(0.0, 1.25, 0.0)).iterator().hasNext();
    }

    @Subscribe(
        priority = 250
    )
    public void onMotion(MoveEvent moveEvent) {
        if (nativeModuleGate) {
            if (!this.type.is("TPAura")) {
                ClientPlayerEntity player = mc.player;
                if (player != null
                    && mc.world != null
                    && this.type.is("NCP")
                    && moveEvent.getMovementType() == MovementType.SELF
                    && this.flag79
                    && this.canMove(player)
                    && this.hasMovementInput(player)) {
                    Vec2f movementInput = player.input.getMovementInput();
                    double d0 = Math.toRadians((double)player.getYaw()) - Math.atan2((double)movementInput.x, (double)movementInput.y);
                    double d1 = 0.39 * this.ncpSpeed.getValue().doubleValue() * this.baseSpeed(player);
                    moveEvent.setMovement(new Vec3d(-Math.sin(d0) * d1, moveEvent.getMovement().y, Math.cos(d0) * d1));
                }
            } else {
                ClientPlayerEntity player = mc.player;
                if (player != null
                    && mc.world != null
                    && moveEvent.getMovementType() == MovementType.SELF
                    && this.canStrafe(player)
                    && player.isAlive()
                    && !player.isSpectator()
                    && (!player.isUsingItem() || isTPAuraEatingApple())
                    && !player.isSneaking()
                    && this.intValue62 <= 0
                    && !this.flag78
                    && mc.currentScreen == null) {
                    this.elytraTargetFlight
                        .move(
                            player,
                            moveEvent,
                            (double)this.tpAuraSpeed.getValue().floatValue() / 20.0,
                            (double)this.tpAuraRetreat.getValue().floatValue()
                        );
                }
            }
        }
    }

    public static boolean isTPAuraEatingApple() {
        ClientPlayerEntity player = mc.player;
        if (player != null && player.isUsingItem() && isTPAuraActive()) {
            ItemStack activeItem = player.getActiveItem();
            return activeItem.isOf(Items.GOLDEN_APPLE) || activeItem.isOf(Items.ENCHANTED_GOLDEN_APPLE);
        } else {
            return false;
        }
    }

    public static boolean holdsNcpSprint() {
        if (Client.get() != null && Client.get().moduleManager() != null) {
            Speed speed = get();
            return speed != null && speed.isEnabled() && speed.type.is("NCP") && speed.flag79;
        } else {
            return false;
        }
    }

    public static boolean allowsAuraAttack(LivingEntity target) {
        if (!isTPAuraActive()) {
            return true;
        } else {
            Speed speed = get();
            ClientPlayerEntity player = mc.player;
            return player != null
                && target != null
                && speed.canStrafe(player)
                && !player.isSneaking()
                && (!player.isUsingItem() || isTPAuraEatingApple())
                && mc.currentScreen == null
                && !speed.flag78
                && speed.intValue62 <= 0
                && speed.elytraTargetFlight.canStrike(player, target);
        }
    }

    @Subscribe(
        priority = 500
    )
    public void onPacket(PacketEvent packetEvent) {
        if (this.type.is("TPAura")) {
            if (!packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
                this.flag78 = true;
            }
        } else if (mc.player != null) {
            if (this.type.is("Polar")) {
                if (!packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
                    this.intValue63 = 10;
                }
            } else if (this.type.is("Spooky Timer")) {
                if (!this.flag84 && this.flag82) {
                    if (packetEvent.isSend() && packetEvent.getPacket() instanceof CommonPongC2SPacket commonPongC2SPacket) {
                        this.arrayDeque3.add(commonPongC2SPacket);
                        packetEvent.cancel();
                    } else if (!packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
                        this.startCharging();
                    }
                }
            } else if (this.type.is("NCP") && !packetEvent.isSend()) {
                if (packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
                    this.flag80 = true;
                }
            } else if (!packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
                if (this.type.is("Grim Timer")) {
                    if (this.intValue68 % 2 == 1) {
                        this.intValue68++;
                    }

                    TimerSpeedImpl.setSpeed(1.0F);
                }

                if (this.type.is("Vulcan") && this.vulcanSetbackDisable.getValue() && this.intValue65 <= 0) {
                    this.setEnabled(false);
                }
            }
        }
    }

    @Subscribe
    public void onJump(JumpEvent jumpEvent) {
        if (this.type.is("Vulcan") && mc.player != null) {
            this.intValue64 = 0;
        }
    }

    public static double tpAuraRenderY(Entity player, double y) {
        if (player != null && player == mc.player && isTPAuraActive()) {
            Speed speed = get();
            speed.trackBaseY(mc.player);
            return speed.doubleValue15;
        } else {
            return y;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.intValue63 = 0;
        this.resetSpookyTimer();
        this.resetGrimTimer();
        this.stopVulcan();
        this.resetNcp();
        this.releaseJump();
        this.resetTpAura();
    }

    public static boolean isTPAuraActive() {
        if (Client.get() != null && Client.get().moduleManager() != null) {
            Speed speed = get();
            return speed != null && speed.isEnabled() && speed.type.is("TPAura");
        } else {
            return false;
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (nativeModuleGate) {
            ClientPlayerEntity player = mc.player;
            if (player != null && mc.world != null) {
                String type = this.type.getValue();
                if (this.text != null && !this.text.equals(type)) {
                    this.resetMode(this.text);
                }

                this.text = type;
                if (type.equals("TPAura")) {
                    this.trackBaseY(player);
                    if (this.flag78) {
                        this.flag78 = false;
                        this.intValue62 = 20;
                        this.elytraTargetFlight.reset();
                    } else if (this.intValue62 > 0) {
                        this.intValue62--;
                    }
                } else if ((!player.isTouchingWater() || !this.ignoreInFluid.getValue())
                    && (!player.isSneaking() || !this.ignoreWhileSneaking.getValue())) {
                    switch (type) {
                        case "Polar":
                            this.tickPolar(player);
                            break;
                        case "Vanilla":
                            this.tickVanilla(player);
                            break;
                        case "NCP":
                            this.updateGroundState(player);
                            break;
                        case "Grim Timer":
                            this.tickGrimTimer(player);
                            break;
                        case "Spooky Timer":
                            this.tickSpookyTimer(player);
                            break;
                        case "FunTime":
                            this.tickFunTime(player);
                            break;
                        case "Vulcan":
                            this.tickVulcan(player);
                            break;
                        case "Intave":
                            this.tickIntave(player);
                            break;
                        case "ElytraSurf":
                            this.tickElytraSurf(player);
                    }
                } else if (type.equals("NCP")) {
                    this.resetNcp();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.intValue63 = 0;
        this.resetSpookyTimer();
        this.resetGrimTimer();
        this.stopVulcan();
        this.resetNcp();
        this.releaseJump();
        this.resetTpAura();
        this.text = null;
    }

    @Override
    public void onEnable() {
        if (this.type.is("TPAura")) {
            this.trackBaseY(mc.player);
        }
    }

    static {
        PreLaunch.confirmNativeTrust(Speed.class);
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_gz {
        CHARGING,
        BOOSTING;
    }
}

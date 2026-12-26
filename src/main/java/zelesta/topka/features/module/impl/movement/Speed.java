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
        .onAction(this::priv_mfs);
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
    private ClientPlayerEntity clientPlayerEntity;
    private double doubleValue;
    private volatile boolean flag;
    private int intValue;
    private volatile int intValue2;
    private int intValue3;
    private int intValue4;
    private int intValue5;
    private boolean flag2;
    private volatile boolean flag3;
    private int intValue6;
    private int intValue7;
    private int intValue8;
    private int intValue9;
    private boolean flag4;
    private Speed.Mode_gz modeGz = Speed.Mode_gz.CHARGING;
    private boolean flag5;
    private boolean flag6;
    private int intValue10;
    private int intValue11;
    private long longValue;
    private boolean flag7;
    private final ArrayDeque<CommonPongC2SPacket> arrayDeque = new ArrayDeque<>();
    private static final double DOUBLE_VALUE = 3.0;
    private static final int INT_VALUE = 3;
    private static final double DOUBLE_VALUE_2 = 2.0;
    private static final double DOUBLE_VALUE_3 = 0.6;
    private static final int INT_VALUE_2 = 10;
    private static final double DOUBLE_VALUE_4 = 1.0E-4;
    private static final float FLOAT_VALUE = 0.32F;
    private static final float FLOAT_VALUE_2 = 0.28F;
    private static final float FLOAT_VALUE_3 = 1.5F;
    private static final float FLOAT_VALUE_4 = 0.05F;
    private static final float FLOAT_VALUE_5 = 1.7F;
    private static final long LONG_VALUE = 1250000000L;
    private static final long LONG_VALUE_2 = 2400000000L;
    private static final int INT_VALUE_3 = 4;
    private static final double DOUBLE_VALUE_5 = 0.25;
    private static final double DOUBLE_VALUE_6 = 0.39;
    private static final double DOUBLE_VALUE_7 = 0.2;
    private static final double DOUBLE_VALUE_8 = 0.15;
    private static final double DOUBLE_VALUE_9 = 1.25;
    private static final double DOUBLE_VALUE_10 = 0.3;
    private static final double DOUBLE_VALUE_11 = 1.05;
    private static final int INT_VALUE_4 = 2;

    public static Speed get() {
        return Modules.get(Speed.class);
    }

    @Subscribe(
        priority = -501
    )
    public void onMoveInput(MoveInputEvent var1) {
        if (nativeModuleGate) {
            if (this.type.is("TPAura")) {
                this.priv_lfs(var1);
            } else {
                ClientPlayerEntity clientplayerentity = mc.player;
                if (clientplayerentity != null && mc.world != null && this.type.is("NCP") && this.flag2 && this.priv_ffs(clientplayerentity)) {
                    float f = var1.getForward();
                    float f1 = var1.getStrafe();
                    if (!((double)Math.abs(f) <= 1.0E-4) || !((double)Math.abs(f1) <= 1.0E-4)) {
                        PlayerInput playerinput = var1.getInput();
                        boolean flagx = playerinput.sprint();
                        if (!clientplayerentity.horizontalCollision
                            && !clientplayerentity.isUsingItem()
                            && !AttackAura.get().isSprintPaused()
                            && !AutoTotem.get().holdsSprint()) {
                            clientplayerentity.setSprinting(true);
                            flagx = true;
                        }

                        boolean flag1 = playerinput.jump();
                        if (!var1.isJumpManaged() && this.priv_nfs(clientplayerentity, f, f1)) {
                            flag1 = true;
                        }

                        if (flag1 != playerinput.jump() || flagx != playerinput.sprint()) {
                            var1.setInput(
                                new PlayerInput(
                                    playerinput.forward(),
                                    playerinput.backward(),
                                    playerinput.left(),
                                    playerinput.right(),
                                    flag1,
                                    playerinput.sneak(),
                                    flagx
                                )
                            );
                        }
                    }
                }
            }
        }
    }

    private void priv_mfs() {
        this.elytraTargetFlight.reset();
        this.clientPlayerEntity = null;
        this.flag = false;
        this.intValue = 0;
    }

    private double priv_aafs(ClientPlayerEntity var1) {
        double d0 = 1.0;
        StatusEffectInstance statuseffectinstance = var1.getStatusEffect(StatusEffects.SPEED);
        if (statuseffectinstance != null) {
            d0 *= 1.0 + 0.2 * (double)(statuseffectinstance.getAmplifier() + 1);
        }

        StatusEffectInstance statuseffectinstance1 = var1.getStatusEffect(StatusEffects.SLOWNESS);
        if (statuseffectinstance1 != null) {
            d0 /= 1.0 + 0.15 * (double)(statuseffectinstance1.getAmplifier() + 1);
        }

        return d0;
    }

    private void priv_bbfs() {
        this.flag2 = false;
        this.flag3 = false;
        this.intValue6 = 0;
    }

    private void priv_rft(ClientPlayerEntity var1, float var2) {
        double[] adouble = MovementUtil.calculateDirection((double)var2);
        Vec3d vec3d = var1.getVelocity();
        var1.setVelocity(adouble[0], vec3d.y, adouble[1]);
    }

    private void priv_bft() {
        if (this.flag4) {
            TimerSpeedImpl.resetSpeed();
        }

        this.flag4 = false;
        this.intValue7 = 0;
        this.intValue8 = 0;
        this.intValue9 = 0;
    }

    private void priv_cft() {
        this.priv_kft();
        this.modeGz = Speed.Mode_gz.CHARGING;
        this.flag6 = false;
        this.intValue10 = 0;
        this.intValue11 = 0;
        this.longValue = System.nanoTime();
        TimerSpeedImpl.setSpeed(0.05F);
    }

    private void priv_lfs(MoveInputEvent var1) {
        ClientPlayerEntity clientplayerentity = mc.player;
        if (clientplayerentity != null && mc.world != null && clientplayerentity.isAlive() && !clientplayerentity.isSpectator() && !this.flag) {
            if (this.priv_wfs(clientplayerentity)
                && (!clientplayerentity.isUsingItem() || isTPAuraEatingApple())
                && !clientplayerentity.isSneaking()
                && !var1.getInput().sneak()
                && this.intValue <= 0
                && mc.currentScreen == null) {
                AttackAura attackaura = AttackAura.get();
                LivingEntity livingentity = attackaura.isEnabled() ? AttackAura.target : null;
                if (livingentity != null && (!livingentity.isAlive() || livingentity.isRemoved() || livingentity.getEntityWorld() != mc.world)) {
                    livingentity = null;
                }

                Vec2f vec2f = this.elytraTargetFlight
                    .steer(clientplayerentity, livingentity, (double)this.tpAuraRetreat.getValue().floatValue(), var1.getForward(), var1.getStrafe());
                PlayerInput playerinput = var1.getInput();
                boolean flagx = vec2f.lengthSquared() > 0.0F;
                var1.setForward(vec2f.y);
                var1.setStrafe(vec2f.x);
                var1.setInput(
                    new PlayerInput(
                        vec2f.y > 0.0F,
                        vec2f.y < 0.0F,
                        vec2f.x > 0.0F,
                        vec2f.x < 0.0F,
                        playerinput.jump(),
                        playerinput.sneak(),
                        flagx && !attackaura.isSprintPaused() && !AutoTotem.get().holdsSprint()
                    )
                );
            } else {
                this.elytraTargetFlight.pauseLeg();
            }
        } else {
            this.elytraTargetFlight.reset();
        }
    }

    private void priv_sft(ClientPlayerEntity var1) {
        if (!MovementUtil.isMoving()) {
            this.intValue5 = 0;
        } else {
            this.intValue5 = var1.isOnGround() ? 0 : this.intValue5 + 1;
            if (var1.input.getMovementInput().y > 0.0F) {
                var1.setSprinting(true);
            }

            if (var1.isSprinting() && (var1.isOnGround() || this.intValue5 == 11)) {
                MovementUtil.setSpeed(0.2873 + this.intaveBoost.getValue().doubleValue());
            }

            Vec3d vec3d = var1.getVelocity();
            if (vec3d.y > 0.003 && var1.isSprinting()) {
                var1.setVelocity(vec3d.x * 1.00075, vec3d.y, vec3d.z * 1.00075);
            }
        }
    }

    private void priv_ifs(ClientPlayerEntity var1) {
        if (var1 != null && this.clientPlayerEntity != var1) {
            this.clientPlayerEntity = var1;
            this.doubleValue = var1.getY() - 1.0;
        }
    }

    private void priv_eft() {
        if (mc.player != null && !InputUtil.isKeyPressed(mc.getWindow(), mc.options.jumpKey.getDefaultKey().getCode())) {
            mc.options.jumpKey.setPressed(false);
        }
    }

    private void priv_jft() {
        this.modeGz = Speed.Mode_gz.BOOSTING;
        this.flag6 = false;
        this.intValue10 = 0;
        this.intValue11 = 0;
        this.longValue = System.nanoTime();
        TimerSpeedImpl.setSpeed(1.7F);
    }

    private void priv_ufs(String var1) {
        switch (var1) {
            case "Polar":
                this.intValue2 = 0;
                break;
            case "Grim Timer":
                this.priv_bft();
                break;
            case "Spooky Timer":
                this.priv_hft();
                break;
            case "ElytraSurf":
                this.priv_eft();
                break;
            case "Vulcan":
                this.priv_zft();
                break;
            case "NCP":
                this.priv_bbfs();
                break;
            case "TPAura":
                this.priv_mfs();
        }
    }

    private boolean priv_wfs(ClientPlayerEntity var1) {
        return var1 != null
            && !var1.getAbilities().flying
            && !var1.isGliding()
            && !var1.isClimbing()
            && !var1.hasVehicle()
            && !var1.isTouchingWater()
            && !var1.isInLava()
            && (!this.ignoreWhileSneaking.getValue() || !var1.isSneaking());
    }

    private boolean priv_vft(Entity var1) {
        return EntityType.getId(var1.getType()).getPath().contains("boat");
    }

    private void priv_vfs(ClientPlayerEntity var1) {
        if (this.intValue2 > 0) {
            this.intValue2--;
        } else if (!var1.isGliding() && !var1.isSwimming() && !var1.hasVehicle() && !var1.getAbilities().flying) {
            Box box = var1.getBoundingBox().expand((double)this.polarExpand.getValue().floatValue());
            int i = 0;

            for (Entity entity : mc.world.getEntities()) {
                if (this.priv_ofs(var1, entity) && box.intersects(entity.getBoundingBox())) {
                    i++;
                }
            }

            i = Math.min(i, 3);
            if (i != 0) {
                LivingEntity livingentity = AttackAura.get().isEnabled() ? AttackAura.target : null;
                double d6;
                if (this.polarDirection.is("Target") && livingentity != null && livingentity.isAlive()) {
                    Vec3d vec3d = livingentity.getEntityPos().subtract(livingentity.lastX, livingentity.lastY, livingentity.lastZ);
                    Vec3d vec3d1 = livingentity.getEntityPos().add(vec3d.multiply(2.0)).subtract(var1.getEntityPos());
                    if (Math.hypot(vec3d1.x, vec3d1.z) < 0.05) {
                        return;
                    }

                    d6 = Math.atan2(-vec3d1.x, vec3d1.z);
                } else {
                    if (!this.priv_uft(var1)) {
                        return;
                    }

                    d6 = (double)MovementUtil.getDirection();
                }

                double d7 = (double)(this.polarSpeed.getValue() * (float)i);
                Vec3d vec3d2 = var1.getVelocity();
                double d0 = -Math.sin(d6);
                double d1 = Math.cos(d6);
                if (var1.hurtTime <= 0 || !(vec3d2.x * d0 + vec3d2.z * d1 < 0.0)) {
                    double d2 = vec3d2.x + d0 * d7;
                    double d3 = vec3d2.z + d1 * d7;
                    double d4 = Math.max(0.6, vec3d2.horizontalLength());
                    double d5 = Math.hypot(d2, d3);
                    if (d5 > d4) {
                        d2 *= d4 / d5;
                        d3 *= d4 / d5;
                    }

                    var1.setVelocity(d2, vec3d2.y, d3);
                }
            }
        }
    }

    private void priv_pfs(ClientPlayerEntity var1) {
        if (this.flag3) {
            this.flag3 = false;
            this.intValue6 = 2;
        }

        if (this.intValue6 > 0) {
            this.intValue6--;
            this.flag2 = false;
        } else if (!this.priv_ffs(var1)) {
            this.priv_bbfs();
        } else {
            this.flag2 = true;
        }
    }

    private void priv_hft() {
        this.priv_kft();
        boolean flagx = this.flag5;
        this.flag5 = false;
        this.modeGz = Speed.Mode_gz.CHARGING;
        this.flag6 = false;
        this.intValue10 = 0;
        this.intValue11 = 0;
        this.longValue = 0L;
        if (flagx) {
            TimerSpeedImpl.resetSpeed();
        }
    }

    private void priv_dft(ClientPlayerEntity var1) {
        if (!var1.isSwimming() && !var1.isGliding() && !var1.isSneaking() && !(var1.getBoundingBox().getLengthY() >= 1.5)) {
            float f = var1.hasStatusEffect(StatusEffects.SPEED) ? 0.32F : 0.28F;
            this.priv_ift(var1, (double)f);
        }
    }

    private boolean priv_ffs(ClientPlayerEntity var1) {
        return var1 != null
            && !var1.getAbilities().flying
            && !var1.isGliding()
            && !var1.isClimbing()
            && !var1.hasVehicle()
            && !var1.isTouchingWater()
            && !var1.isInLava()
            && var1.getHungerManager().getFoodLevel() > 6
            && (!this.ignoreWhileSneaking.getValue() || !var1.isSneaking());
    }

    private boolean priv_nfs(ClientPlayerEntity var1, float var2, float var3) {
        if (!this.ncpAutoJump.getValue() || !var1.isOnGround() || var1.isSneaking() || !this.priv_yfs(var1)) {
            return false;
        } else if (!var1.horizontalCollision) {
            return true;
        } else {
            Step step = Client.get().moduleManager().get(Step.class);
            if (step != null && step.isEnabled()) {
                return false;
            } else {
                double d0 = Math.toRadians((double)var1.getYaw()) - Math.atan2((double)var3, (double)var2);
                double d1 = -Math.sin(d0);
                double d2 = Math.cos(d0);
                return mc.world.isSpaceEmpty(var1, var1.getBoundingBox().offset(d1 * 0.3, 1.05, d2 * 0.3));
            }
        }
    }

    private void priv_gfs(ClientPlayerEntity var1) {
        if (!var1.isSubmergedInWater()) {
            this.priv_ift(var1, (double)(this.speed.getValue() / 3.0F));
        }
    }

    private void priv_xft(ClientPlayerEntity var1) {
        if (!var1.isTouchingWater() && !var1.isClimbing()) {
            if (!ArmorSwapUtil.isChestEquippedWith(Items.ELYTRA)) {
                if (this.surfAutoEquip.getValue()) {
                    ArmorSwapUtil.equipChest(Items.ELYTRA);
                }
            } else if (var1.isOnGround()) {
                if (!var1.isGliding()) {
                    if (MovementUtil.isMoving()) {
                        mc.options.jumpKey.setPressed(true);
                    }
                } else if (!mc.options.jumpKey.isPressed()) {
                    var1.jump();
                    Vec3d vec3d = var1.getVelocity();
                    var1.setVelocity(vec3d.x, 0.25, vec3d.z);
                }
            } else if (!var1.isGliding() && var1.getVelocity().y < 0.0 && MovementUtil.isMoving()) {
                var1.networkHandler.sendPacket(new ClientCommandC2SPacket(var1, Mode.START_FALL_FLYING));
            }
        }
    }

    private void priv_kft() {
        if (!this.arrayDeque.isEmpty()) {
            if (mc.player == null) {
                this.arrayDeque.clear();
            } else {
                this.flag7 = true;

                CommonPongC2SPacket commonpongc2spacket;
                try {
                    while ((commonpongc2spacket = this.arrayDeque.poll()) != null) {
                        mc.player.networkHandler.sendPacket(commonpongc2spacket);
                    }
                } finally {
                    this.flag7 = false;
                }
            }
        }
    }

    private void priv_aft(ClientPlayerEntity var1) {
        if (this.priv_uft(var1) && !var1.getAbilities().flying && !var1.isTouchingWater()) {
            this.flag4 = true;
            if (this.timerAuraSync.getValue()
                && this.intValue9 <= 0
                && AttackAura.get().isEnabled()
                && AttackAura.target != null
                && var1.getAttackCooldownProgress(0.5F) >= 0.88F) {
                this.intValue9 = 2;
            }

            if (this.intValue9 > 0) {
                TimerSpeedImpl.setSpeed(1.0F);
                this.intValue9--;
            } else if (this.intValue7 % 2 == 0) {
                TimerSpeedImpl.setSpeed(this.timerFast.getValue());
            } else {
                TimerSpeedImpl.setSpeed(this.timerSlow.getValue());
                var1.networkHandler.sendPacket(new ClientCommandC2SPacket(var1, Mode.START_FALL_FLYING));
            }

            this.intValue8 = var1.verticalCollision ? this.intValue8 + 1 : 0;
            if (this.timerJump.getValue() && this.intValue8 >= 1 && var1.isOnGround()) {
                var1.jump();
            }

            if (this.intValue7 > 3 && this.intValue7 % 2 == 0) {
                double d0 = var1.isOnGround() ? 0.085 : 0.03;
                double d1 = (double)MovementUtil.getDirection();
                var1.addVelocity(-Math.sin(d1) * d0, 0.03, Math.cos(d1) * d0);
            }

            this.intValue7++;
        } else {
            this.priv_bft();
        }
    }

    private void priv_tft(ClientPlayerEntity var1) {
        if (!MovementUtil.isMoving()) {
            this.priv_hft();
        } else {
            long i = System.nanoTime();
            if (!this.flag5) {
                this.flag5 = true;
                this.priv_cft();
            } else {
                if (this.modeGz == Speed.Mode_gz.BOOSTING) {
                    if (var1.verticalCollision) {
                        this.intValue11++;
                        if (this.flag6) {
                            this.flag6 = false;
                            this.intValue10++;
                        }
                    } else {
                        this.flag6 = true;
                        this.intValue11 = 0;
                        if (this.intValue10 >= 4 && var1.getVelocity().y <= 0.0) {
                            this.priv_cft();
                            return;
                        }
                    }

                    var1.setSprinting(true);
                    if (this.intValue11 > 0) {
                        mc.options.jumpKey.setPressed(true);
                    }
                }

                if (this.modeGz == Speed.Mode_gz.CHARGING && i - this.longValue >= 1250000000L) {
                    this.priv_jft();
                } else if (this.modeGz == Speed.Mode_gz.BOOSTING && i - this.longValue >= 2400000000L) {
                    this.priv_cft();
                }
            }
        }
    }

    private boolean priv_uft(ClientPlayerEntity var1) {
        Vec2f vec2f = var1.input.getMovementInput();
        return (double)Math.abs(vec2f.x) > 1.0E-4 || (double)Math.abs(vec2f.y) > 1.0E-4;
    }

    private void priv_qft(ClientPlayerEntity var1) {
        if (this.intValue4 > 0) {
            this.intValue4--;
        }

        if (!MovementUtil.isMoving() || var1.isTouchingWater() || var1.isInLava() || var1.isClimbing() || var1.isGliding() || var1.hasVehicle()) {
            this.intValue3 = 0;
        } else if (var1.isOnGround()) {
            this.intValue3 = 0;
            this.intValue4 = 8;
            if (this.vulcanAutoJump.getValue() && !mc.options.sneakKey.isPressed()) {
                var1.jump();
                this.priv_rft(var1, Math.min(this.vulcanSpeed.getValue(), 0.27F));
            }
        } else {
            this.intValue3++;
            float f = this.vulcanSpeed.getValue();

            float f1 = switch (this.intValue3) {
                case 1 -> Math.min(f + 0.015F, 0.31F);
                case 2 -> f;
                case 3 -> Math.max(0.24F, f - 0.01F);
                default -> Math.min(Math.max(0.24F, f - 0.005F), 0.295F);
            };
            if (this.intValue3 == 4 && var1.getVelocity().y > -0.18) {
                Vec3d vec3d = var1.getVelocity();
                var1.setVelocity(vec3d.x, -0.18, vec3d.z);
            }

            if (this.intValue3 > 4 && this.intValue3 % 6 == 0) {
                f1 *= 0.94F;
            }

            if (var1.horizontalCollision) {
                f1 *= 0.65F;
            }

            this.priv_rft(var1, f1);
        }
    }

    private void priv_ift(ClientPlayerEntity var1, double var2) {
        Vec2f vec2f = var1.input.getMovementInput();
        float f = vec2f.y;
        float f1 = vec2f.x;
        float f2 = (float)Math.sqrt((double)(f * f + f1 * f1));
        if ((double)f2 < 1.0E-4) {
            Vec3d vec3d1 = var1.getVelocity();
            var1.setVelocity(0.0, vec3d1.y, 0.0);
        } else {
            f /= f2;
            f1 /= f2;
            float f3 = (float)Math.toRadians((double)var1.getYaw());
            double d0 = (double)(-f) * Math.sin((double)f3) + (double)f1 * Math.cos((double)f3);
            double d1 = (double)f * Math.cos((double)f3) + (double)f1 * Math.sin((double)f3);
            Vec3d vec3d = var1.getVelocity();
            var1.setVelocity(d0 * var2, vec3d.y, d1 * var2);
        }
    }

    private void priv_zft() {
        this.intValue3 = 0;
        this.intValue4 = 10;
    }

    private boolean priv_ofs(ClientPlayerEntity var1, Entity var2) {
        return var2 != var1 && var2 != FakePlayer.fakePlayer && !(var2 instanceof ArmorStandEntity) && !var2.isSpectator()
            ? var2 instanceof LivingEntity || this.priv_vft(var2)
            : false;
    }

    private boolean priv_yfs(ClientPlayerEntity var1) {
        return mc.world != null && !mc.world.getBlockCollisions(var1, var1.getBoundingBox().offset(0.0, 1.25, 0.0)).iterator().hasNext();
    }

    @Subscribe(
        priority = 250
    )
    public void onMotion(MoveEvent var1) {
        if (nativeModuleGate) {
            if (!this.type.is("TPAura")) {
                ClientPlayerEntity clientplayerentity1 = mc.player;
                if (clientplayerentity1 != null
                    && mc.world != null
                    && this.type.is("NCP")
                    && var1.getMovementType() == MovementType.SELF
                    && this.flag2
                    && this.priv_ffs(clientplayerentity1)
                    && this.priv_uft(clientplayerentity1)) {
                    Vec2f vec2f = clientplayerentity1.input.getMovementInput();
                    double d0 = Math.toRadians((double)clientplayerentity1.getYaw()) - Math.atan2((double)vec2f.x, (double)vec2f.y);
                    double d1 = 0.39 * this.ncpSpeed.getValue().doubleValue() * this.priv_aafs(clientplayerentity1);
                    var1.setMovement(new Vec3d(-Math.sin(d0) * d1, var1.getMovement().y, Math.cos(d0) * d1));
                }
            } else {
                ClientPlayerEntity clientplayerentity = mc.player;
                if (clientplayerentity != null
                    && mc.world != null
                    && var1.getMovementType() == MovementType.SELF
                    && this.priv_wfs(clientplayerentity)
                    && clientplayerentity.isAlive()
                    && !clientplayerentity.isSpectator()
                    && (!clientplayerentity.isUsingItem() || isTPAuraEatingApple())
                    && !clientplayerentity.isSneaking()
                    && this.intValue <= 0
                    && !this.flag
                    && mc.currentScreen == null) {
                    this.elytraTargetFlight
                        .move(
                            clientplayerentity,
                            var1,
                            (double)this.tpAuraSpeed.getValue().floatValue() / 20.0,
                            (double)this.tpAuraRetreat.getValue().floatValue()
                        );
                }
            }
        }
    }

    public static boolean isTPAuraEatingApple() {
        ClientPlayerEntity clientplayerentity = mc.player;
        if (clientplayerentity != null && clientplayerentity.isUsingItem() && isTPAuraActive()) {
            ItemStack itemstack = clientplayerentity.getActiveItem();
            return itemstack.isOf(Items.GOLDEN_APPLE) || itemstack.isOf(Items.ENCHANTED_GOLDEN_APPLE);
        } else {
            return false;
        }
    }

    public static boolean holdsNcpSprint() {
        if (Client.get() != null && Client.get().moduleManager() != null) {
            Speed speedx = get();
            return speedx != null && speedx.isEnabled() && speedx.type.is("NCP") && speedx.flag2;
        } else {
            return false;
        }
    }

    public static boolean allowsAuraAttack(LivingEntity var0) {
        if (!isTPAuraActive()) {
            return true;
        } else {
            Speed speedx = get();
            ClientPlayerEntity clientplayerentity = mc.player;
            return clientplayerentity != null
                && var0 != null
                && speedx.priv_wfs(clientplayerentity)
                && !clientplayerentity.isSneaking()
                && (!clientplayerentity.isUsingItem() || isTPAuraEatingApple())
                && mc.currentScreen == null
                && !speedx.flag
                && speedx.intValue <= 0
                && speedx.elytraTargetFlight.canStrike(clientplayerentity, var0);
        }
    }

    @Subscribe(
        priority = 500
    )
    public void onPacket(PacketEvent var1) {
        if (this.type.is("TPAura")) {
            if (!var1.isSend() && var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
                this.flag = true;
            }
        } else if (mc.player != null) {
            if (this.type.is("Polar")) {
                if (!var1.isSend() && var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
                    this.intValue2 = 10;
                }
            } else if (this.type.is("Spooky Timer")) {
                if (!this.flag7 && this.flag5) {
                    if (var1.isSend() && var1.getPacket() instanceof CommonPongC2SPacket commonpongc2spacket) {
                        this.arrayDeque.add(commonpongc2spacket);
                        var1.cancel();
                    } else if (!var1.isSend() && var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
                        this.priv_cft();
                    }
                }
            } else if (this.type.is("NCP") && !var1.isSend()) {
                if (var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
                    this.flag3 = true;
                }
            } else if (!var1.isSend() && var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
                if (this.type.is("Grim Timer")) {
                    if (this.intValue7 % 2 == 1) {
                        this.intValue7++;
                    }

                    TimerSpeedImpl.setSpeed(1.0F);
                }

                if (this.type.is("Vulcan") && this.vulcanSetbackDisable.getValue() && this.intValue4 <= 0) {
                    this.setEnabled(false);
                }
            }
        }
    }

    @Subscribe
    public void onJump(JumpEvent var1) {
        if (this.type.is("Vulcan") && mc.player != null) {
            this.intValue3 = 0;
        }
    }

    public static double tpAuraRenderY(Entity var0, double var1) {
        if (var0 != null && var0 == mc.player && isTPAuraActive()) {
            Speed speedx = get();
            speedx.priv_ifs(mc.player);
            return speedx.doubleValue;
        } else {
            return var1;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.intValue2 = 0;
        this.priv_hft();
        this.priv_bft();
        this.priv_zft();
        this.priv_bbfs();
        this.priv_eft();
        this.priv_mfs();
    }

    public static boolean isTPAuraActive() {
        if (Client.get() != null && Client.get().moduleManager() != null) {
            Speed speedx = get();
            return speedx != null && speedx.isEnabled() && speedx.type.is("TPAura");
        } else {
            return false;
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (nativeModuleGate) {
            ClientPlayerEntity clientplayerentity = mc.player;
            if (clientplayerentity != null && mc.world != null) {
                String s = this.type.getValue();
                if (this.text != null && !this.text.equals(s)) {
                    this.priv_ufs(this.text);
                }

                this.text = s;
                if (s.equals("TPAura")) {
                    this.priv_ifs(clientplayerentity);
                    if (this.flag) {
                        this.flag = false;
                        this.intValue = 20;
                        this.elytraTargetFlight.reset();
                    } else if (this.intValue > 0) {
                        this.intValue--;
                    }
                } else if ((!clientplayerentity.isTouchingWater() || !this.ignoreInFluid.getValue())
                    && (!clientplayerentity.isSneaking() || !this.ignoreWhileSneaking.getValue())) {
                    switch (s) {
                        case "Polar":
                            this.priv_vfs(clientplayerentity);
                            break;
                        case "Vanilla":
                            this.priv_gfs(clientplayerentity);
                            break;
                        case "NCP":
                            this.priv_pfs(clientplayerentity);
                            break;
                        case "Grim Timer":
                            this.priv_aft(clientplayerentity);
                            break;
                        case "Spooky Timer":
                            this.priv_tft(clientplayerentity);
                            break;
                        case "FunTime":
                            this.priv_dft(clientplayerentity);
                            break;
                        case "Vulcan":
                            this.priv_qft(clientplayerentity);
                            break;
                        case "Intave":
                            this.priv_sft(clientplayerentity);
                            break;
                        case "ElytraSurf":
                            this.priv_xft(clientplayerentity);
                    }
                } else if (s.equals("NCP")) {
                    this.priv_bbfs();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.intValue2 = 0;
        this.priv_hft();
        this.priv_bft();
        this.priv_zft();
        this.priv_bbfs();
        this.priv_eft();
        this.priv_mfs();
        this.text = null;
    }

    @Override
    public void onEnable() {
        if (this.type.is("TPAura")) {
            this.priv_ifs(mc.player);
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

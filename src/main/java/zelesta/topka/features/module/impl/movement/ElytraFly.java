package zelesta.topka.features.module.impl.movement;

import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.InputUtil;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.other.TimerSpeedImpl;
import zelesta.topka.other.utils.player.ArmorSwapUtil;
import zelesta.topka.other.utils.player.InventoryUtil;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "Elytra Fly",
    category = Category.MOVEMENT,
    desc = "Custom elytra flight"
)
@Environment(EnvType.CLIENT)
public class ElytraFly extends Module {
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Vanilla", "Pitch40", "Bounce", "Up", "Vertical", "GrimGlide", "Dragon", "Climb");
    private final NumberSetting speed = new NumberSetting(this, "Speed", 1.6F, 0.5F, 10.0F, 0.05F)
        .setVisible(() -> this.mode.is("Vanilla") || this.mode.is("Pitch40") || this.mode.is("Bounce") || this.mode.is("Dragon") || this.mode.is("Climb"));
    private final NumberSetting verticalSpeed = new NumberSetting(this, "Vertical speed", 0.8F, 0.2F, 5.0F, 0.05F)
        .setVisible(() -> this.mode.is("Vanilla") || this.mode.is("Dragon"));
    private final BooleanSetting verticalControl = new BooleanSetting(this, "Vertical control", true)
        .setVisible(() -> this.mode.is("Vanilla") || this.mode.is("Dragon"));
    private final BooleanSetting stopOnLanding = new BooleanSetting(this, "Stop on landing", true).setVisible(() -> !this.mode.is("Vertical"));
    private final NumberSetting pitchAngle = new NumberSetting(this, "Pitch angle", 40.0F, 10.0F, 80.0F, 1.0F).setVisible(() -> this.mode.is("Pitch40"));
    private final NumberSetting bounceHeight = new NumberSetting(this, "Bounce height", 0.42F, 0.2F, 1.0F, 0.02F).setVisible(() -> this.mode.is("Bounce"));
    private final NumberSetting upSpeed = new NumberSetting(this, "Up speed", 0.0305F, 0.01F, 0.1F, 5.0E-4F).setVisible(() -> this.mode.is("Up"));
    private final NumberSetting boostSpeed = new NumberSetting(this, "Boost speed", 0.05F, 0.01F, 0.2F, 0.005F).setVisible(() -> this.mode.is("Vertical"));
    private final NumberSetting rampTime = new NumberSetting(this, "Ramp time", 100.0F, 10.0F, 500.0F, 10.0F).setVisible(() -> this.mode.is("Vertical"));
    private final NumberSetting pitchBoost = new NumberSetting(this, "Pitch boost", 0.06F, 0.0F, 0.2F, 0.01F).setVisible(() -> this.mode.is("Vertical"));
    private final NumberSetting maxVerticalSpeed = new NumberSetting(this, "Max vertical speed", 1.11F, 0.5F, 3.0F, 0.01F)
        .setVisible(() -> this.mode.is("Vertical"));
    private final ModeSetting grimMode = new ModeSetting(this, "Grim mode", "Normal", "RWFlag", "ReallyWorld").setVisible(() -> this.mode.is("GrimGlide"));
    private final BooleanSetting grimClimb = new BooleanSetting(this, "Grim climb", true).setVisible(() -> this.mode.is("GrimGlide"));
    private final ModeSetting climbTrigger = new ModeSetting(this, "Climb trigger", "On jump", "Always")
        .setVisible(() -> this.mode.is("GrimGlide") && this.grimClimb.getValue());
    private final BooleanSetting recast = new BooleanSetting(this, "Recast", false);
    private final ModeSetting recastMethod = new ModeSetting(this, "Recast method", "Jump", "Packet").setVisible(this.recast::getValue);
    private final NumberSetting recastPitch = new NumberSetting(this, "Recast pitch", 55.0F, -90.0F, 90.0F, 5.0F)
        .setVisible(() -> this.recast.getValue() && this.recastMethod.is("Packet"));
    private final BooleanSetting autoWalk = new BooleanSetting(this, "Auto walk", true)
        .setVisible(() -> this.recast.getValue() && this.recastMethod.is("Packet"));
    private final BooleanSetting allowBroken = new BooleanSetting(this, "Allow broken", false).setVisible(this.recast::getValue);
    private final BindSetting swapElytraKey = new BindSetting(this, "Swap elytra key").setVisible(this.recast::getValue);
    private final BindSetting fireworkKey = new BindSetting(this, "Firework key").setVisible(this.recast::getValue);
    private final BooleanSetting chestplateOnLand = new BooleanSetting(this, "Chestplate on land", false).setVisible(this.recast::getValue);
    private final BooleanSetting fly = new BooleanSetting(this, "Auto /fly", false).setVisible(this.recast::getValue);
    private final BooleanSetting hoverAssist = new BooleanSetting(this, "Hover assist", false);
    private final NumberSetting hoverDistance = new NumberSetting(this, "Hover distance", 1.0F, 0.1F, 3.0F, 0.1F).setVisible(this.hoverAssist::getValue);
    private final NumberSetting verticalHover = new NumberSetting(this, "Vertical hover", 0.02F, -0.05F, 0.1F, 0.01F).setVisible(this.hoverAssist::getValue);
    private final BooleanSetting stopHorizontal = new BooleanSetting(this, "Stop horizontal", true).setVisible(this.hoverAssist::getValue);
    private boolean flag;
    private boolean flag2;
    private long longValue;
    private int intValue;
    private boolean flag3;
    private boolean flag4;
    private int intValue2;
    private int intValue3 = -1;
    private float floatValue = 0.0F;
    private boolean flag5;

    public static ElytraFly get() {
        return Modules.get(ElytraFly.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if (mc.player != null && mc.world != null && this.mode.is("Up")) {
            if (!mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                return;
            }

            if (mc.player.isOnGround()) {
                PlayerInput playerinput = var1.getInput();
                if (!playerinput.jump()) {
                    var1.setInput(
                        new PlayerInput(
                            playerinput.forward(),
                            playerinput.backward(),
                            playerinput.left(),
                            playerinput.right(),
                            true,
                            playerinput.sneak(),
                            playerinput.sprint()
                        )
                    );
                }

                this.flag = true;
            } else if (!mc.player.isGliding()) {
                if (!this.flag) {
                    if (mc.player.networkHandler != null) {
                        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                    }

                    mc.player.startGliding();
                } else {
                    this.flag = false;
                }
            } else {
                this.flag = false;
            }
        }
    }

    private void priv_hfg() {
        if (mc.player != null) {
            mc.player.setPitch(this.floatValue);
        }
    }

    private void priv_cfg() {
        Vec3d vec3d = mc.player.getVelocity();
        boolean flagx = vec3d.y > 0.08 || mc.player.fallDistance > 0.1F;
        boolean flag1 = Math.abs(vec3d.x) <= 0.01 && Math.abs(vec3d.z) <= 0.01;
        if (flagx && flag1) {
            mc.player.setVelocity(0.0, vec3d.y, 0.0);
            if (!this.flag2) {
                this.longValue = System.currentTimeMillis();
                this.flag2 = true;
            }

            float f = Math.min((float)(System.currentTimeMillis() - this.longValue) / this.rampTime.getValue(), 1.0F);
            float f1 = mc.player.getPitch() / 90.0F;
            double d0 = (double)(this.boostSpeed.getValue() * f + this.pitchBoost.getValue() * f1 * f1);
            double d1 = Math.min(vec3d.y + d0, (double)this.maxVerticalSpeed.getValue().floatValue());
            mc.player.setVelocity(0.0, d1, 0.0);
        } else {
            this.flag2 = false;
        }
    }

    private double priv_bfg() {
        double d0 = mc.player.getX() - mc.player.lastX;
        double d1 = mc.player.getZ() - mc.player.lastZ;
        return (double)Math.round(Math.sqrt(d0 * d0 + d1 * d1) * 2000.0) / 100.0;
    }

    private boolean priv_jfg() {
        ItemStack itemstack = mc.player.getEquippedStack(EquipmentSlot.CHEST);
        if (!itemstack.isOf(Items.ELYTRA)) {
            return false;
        } else {
            return itemstack.isDamageable() && itemstack.getMaxDamage() - itemstack.getDamage() <= 1 ? this.allowBroken.getValue() : true;
        }
    }

    private int priv_kfg() {
        var optional = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.RIPTIDE.getValue());
        return optional.<Integer>map(var0 -> EnchantmentHelper.getLevel(var0, mc.player.getMainHandStack())).orElse(0);
    }

    private void priv_afg() {
        if (!mc.player.isGliding()) {
            this.flag4 = false;
        } else {
            if (this.intValue > 0) {
                this.intValue--;
            }

            if (this.grimMode.is("ReallyWorld")) {
                if (this.intValue == 0) {
                    TimerSpeedImpl.setSpeed(mc.player.age % 2 == 0 ? 1.6F : 0.35F);
                } else {
                    TimerSpeedImpl.resetSpeed();
                }
            } else if (this.grimMode.is("RWFlag")) {
                this.intValue2++;
                if (this.intValue2 % 4 == 0) {
                    double d0 = this.priv_bfg();
                    float f = 50.0F;
                    double d1 = d0 >= (double)f ? 0.0 : 0.01;
                    float f1 = mc.player.getYaw();
                    double d2 = -Math.sin(Math.toRadians((double)f1)) * d1 * 0.8;
                    double d4 = Math.cos(Math.toRadians((double)f1)) * d1 * 0.8;
                    mc.player.setVelocity(d2, mc.player.getVelocity().y - 0.01, d4);
                }
            } else {
                Vec3d vec3d1 = mc.player.getVelocity();
                Vec3d vec3d = mc.player.getRotationVector();
                float f2 = mc.player.getPitch() * (float) (Math.PI / 180.0);
                double d10 = Math.sqrt(vec3d.x * vec3d.x + vec3d.z * vec3d.z);
                double d11 = Math.sqrt(vec3d1.x * vec3d1.x + vec3d1.z * vec3d1.z);
                double d3 = vec3d1.y <= 0.0 && mc.player.hasStatusEffect(StatusEffects.SLOW_FALLING) ? 0.01 : 0.08;
                double d5 = (double)MathHelper.cos((double)f2);
                d5 *= d5;
                vec3d1 = vec3d1.add(0.0, d3 * (-1.0 + d5 * 0.75), 0.0);
                if (vec3d1.y < 0.0 && d10 > 0.0) {
                    double d6 = vec3d1.y * -0.1 * d5;
                    vec3d1 = vec3d1.add(vec3d.x * d6 / d10, d6, vec3d.z * d6 / d10);
                }

                if (f2 < 0.0F && d10 > 0.0) {
                    double d12 = d11 * (double)(-MathHelper.sin((double)f2)) * 0.04;
                    vec3d1 = vec3d1.add(-vec3d.x * d12 / d10, d12 * 3.2, -vec3d.z * d12 / d10);
                }

                if (d10 > 0.0) {
                    vec3d1 = vec3d1.add(
                        (vec3d.x / d10 * d11 - vec3d1.x) * 0.1, 0.0, (vec3d.z / d10 * d11 - vec3d1.z) * 0.1
                    );
                }

                double d13 = Math.toRadians((double)mc.player.getYaw());
                double d7 = -Math.sin(d13);
                double d8 = Math.cos(d13);
                if (this.intValue >= 1) {
                    mc.player.setVelocity(vec3d1.multiply(0.99, 0.98, 0.99).add(d7 * 0.09, 0.03, d8 * 0.09));
                } else {
                    mc.player.setVelocity(vec3d1.multiply(0.3, 0.3, 0.3));
                }
            }

            if (this.grimClimb.getValue()) {
                boolean flagx = this.climbTrigger.is("Always") || mc.options.jumpKey.isPressed();
                if (flagx) {
                    double d9 = this.priv_bfg();
                    if (this.flag4) {
                        if (d9 >= 18.9) {
                            this.flag4 = false;
                        }
                    } else if (d9 < 14.0) {
                        this.flag4 = true;
                    }

                    float f3 = !this.flag4 && mc.player.getY() >= 320.0 ? 0.0F : (this.flag4 ? 60.0F : -60.0F);
                    RotationComponent.update(new Rotation(mc.player.getYaw(), f3), 25.0F, 25.0F, 0, 3);
                }
            }
        }
    }

    private void priv_tfg() {
        AttackAura attackaura = AttackAura.get();
        if (attackaura != null && attackaura.isEnabled()) {
            LivingEntity livingentity = AttackAura.target;
            if (livingentity != null && livingentity.isAlive()) {
                double d0 = Math.max(1.0, 3.0 - (double)this.hoverDistance.getValue().floatValue());
                if ((double)mc.player.distanceTo(livingentity) < d0) {
                    Vec3d vec3d = mc.player.getVelocity();
                    double d1 = this.stopHorizontal.getValue() ? 0.0 : vec3d.x * 0.5;
                    double d2 = this.stopHorizontal.getValue() ? 0.0 : vec3d.z * 0.5;
                    mc.player.setVelocity(d1, (double)this.verticalHover.getValue().floatValue(), d2);
                }
            }
        }
    }

    private void priv_aaff() {
        if (mc.player.getAbilities().flying || mc.player.isGliding()) {
            float f = mc.player.forwardSpeed;
            float f1 = mc.player.sidewaysSpeed;
            float f2 = this.speed.getValue() / 3.0F;
            double d0 = 0.0;
            double d1 = 0.0;
            if (f != 0.0F || f1 != 0.0F) {
                float f3 = mc.player.getYaw() * (float) (Math.PI / 180.0);
                d0 = (double)(-MathHelper.sin((double)f3) * f2 * f + MathHelper.cos((double)f3) * f2 * f1);
                d1 = (double)(MathHelper.cos((double)f3) * f2 * f + MathHelper.sin((double)f3) * f2 * f1);
            }

            double d2 = 0.0;
            if (this.verticalControl.getValue()) {
                if (mc.options.jumpKey.isPressed()) {
                    d2 = (double)this.verticalSpeed.getValue().floatValue();
                } else if (mc.options.sneakKey.isPressed()) {
                    d2 = (double)(-this.verticalSpeed.getValue());
                }
            }

            mc.player.setVelocity(d0, d2, d1);
        }
    }

    private void priv_bbff() {
        if (mc.player.isGliding()) {
            Vec3d vec3d = mc.player.getRotationVec(1.0F);
            double d0 = Math.sqrt(vec3d.x * vec3d.x + vec3d.z * vec3d.z);
            double d1 = (double)this.speed.getValue().floatValue();
            double d2 = d0 > 1.0E-4 ? vec3d.x / d0 * d1 * 0.4 : 0.0;
            double d3 = d0 > 1.0E-4 ? vec3d.z / d0 * d1 * 0.4 : 0.0;
            double d4 = mc.options.jumpKey.isPressed() ? d1 * 0.6 : 0.2;
            mc.player.setVelocity(d2, d4, d3);
            mc.player.fallDistance = 0.0;
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null && mc.player.isAlive() && this.recast.getValue()) {
            if (this.chestplateOnLand.getValue()) {
                boolean flagx = mc.player.isGliding();
                if (flagx) {
                    this.flag5 = true;
                } else if (this.flag5 && mc.player.isOnGround() && ArmorSwapUtil.releaseChest(Items.ELYTRA)) {
                    this.flag5 = false;
                }
            } else {
                this.flag5 = false;
            }

            if (this.recastMethod.is("Packet")) {
                if (this.autoWalk.getValue()) {
                    mc.options.forwardKey.setPressed(true);
                }

                if (!mc.player.isGliding()) {
                    if (mc.player.isOnGround()) {
                        this.intValue3 = -1;
                        return;
                    }

                    if (!this.priv_jfg() || mc.player.getVelocity().y >= 0.0 || this.priv_kfg() > 0) {
                        this.intValue3 = -1;
                        return;
                    }

                    if (this.intValue3 == -1) {
                        this.intValue3 = 0;
                        return;
                    }

                    this.intValue3++;
                    if (this.intValue3 == 1) {
                        this.floatValue = mc.player.getPitch();
                        mc.player.setPitch(this.recastPitch.getValue());
                    } else if (this.intValue3 == 2) {
                        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                    } else if (this.intValue3 > 4) {
                        this.priv_hfg();
                        this.intValue3 = -1;
                    }
                } else if (this.intValue3 != -1) {
                    this.priv_hfg();
                    this.intValue3 = -1;
                }
            } else if (!mc.player.getInventory().getStack(38).isOf(Items.ELYTRA)) {
                this.intValue3 = -1;
            } else if (mc.player.isGliding()) {
                this.intValue3 = -1;
            } else if (!mc.player.isOnGround() || !MovementUtil.isMoving()) {
                this.intValue3 = -1;
            } else if (this.intValue3 == -1) {
                this.intValue3 = 0;
            } else {
                this.intValue3++;
                if (this.intValue3 == 1) {
                    mc.options.jumpKey.setPressed(true);
                } else if (this.intValue3 == 2) {
                    mc.options.jumpKey.setPressed(false);
                    this.intValue3 = -1;
                }
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (var1.isSend()) {
                if (this.mode.is("GrimGlide")
                    && this.grimMode.is("Normal")
                    && var1.getPacket() instanceof PlayerMoveC2SPacket
                    && mc.player.isGliding()
                    && this.intValue == 0
                    && !this.flag3) {
                    this.flag3 = true;

                    try {
                        mc.player.networkHandler.sendPacket(new OnGroundOnly(true, true));
                    } finally {
                        this.flag3 = false;
                    }

                    var1.cancel();
                }
            } else if (var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
                this.intValue = 2;
                this.flag3 = true;
                if (this.mode.is("GrimGlide") && this.grimMode.is("ReallyWorld")) {
                    TimerSpeedImpl.resetSpeed();
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.flag2 = false;
        this.intValue = 0;
        this.flag3 = false;
        this.flag4 = false;
        this.intValue2 = 0;
        this.intValue3 = -1;
        this.flag5 = false;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.player.isAlive()) {
            if (this.hoverAssist.getValue() && mc.player.isGliding()) {
                this.priv_tfg();
            }

            if (this.mode.is("Vertical")) {
                this.priv_cfg();
            } else if (this.mode.is("Dragon")) {
                this.priv_aaff();
            } else if (this.mode.is("GrimGlide")) {
                this.priv_afg();
            } else if (this.mode.is("Climb")) {
                this.priv_bbff();
            } else if (mc.player.isGliding()) {
                if (this.mode.is("Up")) {
                    mc.player.setPitch(0.0F);
                    Vec3d vec3d3 = mc.player.getVelocity();
                    mc.player.setVelocity(vec3d3.x, vec3d3.y + (double)this.upSpeed.getValue().floatValue(), vec3d3.z);
                } else if (this.mode.is("Pitch40")) {
                    mc.player.setPitch(-this.pitchAngle.getValue());
                    Vec3d vec3d2 = mc.player.getRotationVec(1.0F);
                    mc.player.setVelocity(vec3d2.multiply((double)this.speed.getValue().floatValue()));
                    mc.player.fallDistance = 0.0;
                } else if (this.mode.is("Bounce")) {
                    Vec3d vec3d1 = mc.player.getRotationVec(1.0F);
                    double d4 = (double)this.speed.getValue().floatValue();
                    Vec3d vec3d4 = mc.player.getVelocity();
                    if (mc.player.isOnGround()) {
                        mc.player.setVelocity(vec3d4.x * d4, (double)this.bounceHeight.getValue().floatValue(), vec3d4.z * d4);
                    } else {
                        mc.player.setVelocity(vec3d1.multiply(d4).x, vec3d4.y, vec3d1.multiply(d4).z);
                    }

                    mc.player.fallDistance = 0.0;
                } else {
                    Vec3d vec3d = mc.player.getRotationVec(1.0F);
                    double d0 = (double)this.speed.getValue().floatValue();
                    double d1 = vec3d.x * d0;
                    double d2 = vec3d.y * d0;
                    double d3 = vec3d.z * d0;
                    if (this.verticalControl.getValue()) {
                        if (mc.options.jumpKey.isPressed()) {
                            d2 = (double)this.verticalSpeed.getValue().floatValue();
                        } else if (mc.options.sneakKey.isPressed()) {
                            d2 = (double)(-this.verticalSpeed.getValue());
                        } else {
                            d2 = Math.max(d2, -0.15);
                        }
                    }

                    boolean flagx = mc.player.input != null && mc.player.input.playerInput.forward();
                    if (!flagx) {
                        d1 *= 0.1;
                        d3 *= 0.1;
                        d2 = Math.max(d2 * 0.1, -0.05);
                    }

                    mc.player.setVelocity(d1, d2, d3);
                    mc.player.fallDistance = 0.0;
                }
            }
        }
    }

    @Subscribe
    public void onKey(KeyEvent var1) {
        if (mc.player != null
            && mc.world != null
            && mc.currentScreen == null
            && this.recast.getValue()
            && (var1.getKey() == this.swapElytraKey.get() || var1.getKey() == this.fireworkKey.get())) {
            if (var1.getKey() == this.fireworkKey.get()) {
                if (mc.player.isGliding()) {
                    InventoryUtil.inventorySwapClick(Items.FIREWORK_ROCKET, false);
                }
            } else if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                ArmorSwapUtil.releaseChest(Items.ELYTRA);
            } else if (ArmorSwapUtil.equipChest(Items.ELYTRA) && this.fly.getValue()) {
                mc.player.networkHandler.sendChatCommand("fly");
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag = false;
        this.flag2 = false;
        this.intValue = 0;
        this.flag3 = false;
        this.flag4 = false;
        this.intValue2 = 0;
        this.intValue3 = -1;
        this.flag5 = false;
        TimerSpeedImpl.resetSpeed();
        this.priv_hfg();
        if (mc.player != null) {
            if (this.mode.is("Vertical")) {
                mc.player.setVelocity(Vec3d.ZERO);
            } else if (this.stopOnLanding.getValue() && mc.player.isGliding()) {
                mc.player.setVelocity(mc.player.getVelocity().multiply(0.3));
            }

            if (!InputUtil.isKeyPressed(mc.getWindow(), mc.options.forwardKey.getDefaultKey().getCode())) {
                mc.options.forwardKey.setPressed(false);
            }
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.flag2 = false;
        this.intValue = 0;
        this.flag3 = false;
        this.flag4 = false;
        this.intValue2 = 0;
        this.intValue3 = -1;
        this.flag5 = false;
        if (mc.player != null) {
            this.floatValue = mc.player.getPitch();
        }
    }
}

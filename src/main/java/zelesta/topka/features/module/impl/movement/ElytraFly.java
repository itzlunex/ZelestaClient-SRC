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
    private boolean flag47;
    private boolean flag48;
    private long lastTime14;
    private int intValue37;
    private boolean flag49;
    private boolean flag50;
    private int intValue38;
    private int intValue39 = -1;
    private float pitch3 = 0.0F;
    private boolean flag51;

    public static ElytraFly get() {
        return Modules.get(ElytraFly.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (mc.player != null && mc.world != null && this.mode.is("Up")) {
            if (!mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                return;
            }

            if (mc.player.isOnGround()) {
                PlayerInput input = moveInputEvent.getInput();
                if (!input.jump()) {
                    moveInputEvent.setInput(
                        new PlayerInput(
                            input.forward(),
                            input.backward(),
                            input.left(),
                            input.right(),
                            true,
                            input.sneak(),
                            input.sprint()
                        )
                    );
                }

                this.flag47 = true;
            } else if (!mc.player.isGliding()) {
                if (!this.flag47) {
                    if (mc.player.networkHandler != null) {
                        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                    }

                    mc.player.startGliding();
                } else {
                    this.flag47 = false;
                }
            } else {
                this.flag47 = false;
            }
        }
    }

    private void restorePitch() {
        if (mc.player != null) {
            mc.player.setPitch(this.pitch3);
        }
    }

    private void tickPitchCycle() {
        Vec3d velocity = mc.player.getVelocity();
        boolean flagx = velocity.y > 0.08 || mc.player.fallDistance > 0.1F;
        boolean flag1 = Math.abs(velocity.x) <= 0.01 && Math.abs(velocity.z) <= 0.01;
        if (flagx && flag1) {
            mc.player.setVelocity(0.0, velocity.y, 0.0);
            if (!this.flag48) {
                this.lastTime14 = System.currentTimeMillis();
                this.flag48 = true;
            }

            float f = Math.min((float)(System.currentTimeMillis() - this.lastTime14) / this.rampTime.getValue(), 1.0F);
            float f1 = mc.player.getPitch() / 90.0F;
            double d0 = (double)(this.boostSpeed.getValue() * f + this.pitchBoost.getValue() * f1 * f1);
            double d1 = Math.min(velocity.y + d0, (double)this.maxVerticalSpeed.getValue().floatValue());
            mc.player.setVelocity(0.0, d1, 0.0);
        } else {
            this.flag48 = false;
        }
    }

    private double horizontalBps() {
        double d0 = mc.player.getX() - mc.player.lastX;
        double d1 = mc.player.getZ() - mc.player.lastZ;
        return (double)Math.round(Math.sqrt(d0 * d0 + d1 * d1) * 2000.0) / 100.0;
    }

    private boolean hasUsableElytra() {
        ItemStack equippedStack = mc.player.getEquippedStack(EquipmentSlot.CHEST);
        if (!equippedStack.isOf(Items.ELYTRA)) {
            return false;
        } else {
            return equippedStack.isDamageable() && equippedStack.getMaxDamage() - equippedStack.getDamage() <= 1 ? this.allowBroken.getValue() : true;
        }
    }

    private int unbreakingLevel() {
        var optional = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.RIPTIDE.getValue());
        return optional.<Integer>map(reference -> EnchantmentHelper.getLevel(reference, mc.player.getMainHandStack())).orElse(0);
    }

    private void tickReallyWorld() {
        if (!mc.player.isGliding()) {
            this.flag50 = false;
        } else {
            if (this.intValue37 > 0) {
                this.intValue37--;
            }

            if (this.grimMode.is("ReallyWorld")) {
                if (this.intValue37 == 0) {
                    TimerSpeedImpl.setSpeed(mc.player.age % 2 == 0 ? 1.6F : 0.35F);
                } else {
                    TimerSpeedImpl.resetSpeed();
                }
            } else if (this.grimMode.is("RWFlag")) {
                this.intValue38++;
                if (this.intValue38 % 4 == 0) {
                    double horizontalBps = this.horizontalBps();
                    float f = 50.0F;
                    double d1 = horizontalBps >= (double)f ? 0.0 : 0.01;
                    float yaw = mc.player.getYaw();
                    double d2 = -Math.sin(Math.toRadians((double)yaw)) * d1 * 0.8;
                    double d4 = Math.cos(Math.toRadians((double)yaw)) * d1 * 0.8;
                    mc.player.setVelocity(d2, mc.player.getVelocity().y - 0.01, d4);
                }
            } else {
                Vec3d velocity = mc.player.getVelocity();
                Vec3d rotationVector = mc.player.getRotationVector();
                float f2 = mc.player.getPitch() * (float) (Math.PI / 180.0);
                double length = Math.sqrt(rotationVector.x * rotationVector.x + rotationVector.z * rotationVector.z);
                double length2 = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
                double d3 = velocity.y <= 0.0 && mc.player.hasStatusEffect(StatusEffects.SLOW_FALLING) ? 0.01 : 0.08;
                double cos = (double)MathHelper.cos((double)f2);
                cos *= cos;
                velocity = velocity.add(0.0, d3 * (-1.0 + cos * 0.75), 0.0);
                if (velocity.y < 0.0 && length > 0.0) {
                    double d6 = velocity.y * -0.1 * cos;
                    velocity = velocity.add(rotationVector.x * d6 / length, d6, rotationVector.z * d6 / length);
                }

                if (f2 < 0.0F && length > 0.0) {
                    double d12 = length2 * (double)(-MathHelper.sin((double)f2)) * 0.04;
                    velocity = velocity.add(-rotationVector.x * d12 / length, d12 * 3.2, -rotationVector.z * d12 / length);
                }

                if (length > 0.0) {
                    velocity = velocity.add(
                        (rotationVector.x / length * length2 - velocity.x) * 0.1, 0.0, (rotationVector.z / length * length2 - velocity.z) * 0.1
                    );
                }

                double yaw = Math.toRadians((double)mc.player.getYaw());
                double d7 = -Math.sin(yaw);
                double cos2 = Math.cos(yaw);
                if (this.intValue37 >= 1) {
                    mc.player.setVelocity(velocity.multiply(0.99, 0.98, 0.99).add(d7 * 0.09, 0.03, cos2 * 0.09));
                } else {
                    mc.player.setVelocity(velocity.multiply(0.3, 0.3, 0.3));
                }
            }

            if (this.grimClimb.getValue()) {
                boolean flagx = this.climbTrigger.is("Always") || mc.options.jumpKey.isPressed();
                if (flagx) {
                    double horizontalBps = this.horizontalBps();
                    if (this.flag50) {
                        if (horizontalBps >= 18.9) {
                            this.flag50 = false;
                        }
                    } else if (horizontalBps < 14.0) {
                        this.flag50 = true;
                    }

                    float pitch = !this.flag50 && mc.player.getY() >= 320.0 ? 0.0F : (this.flag50 ? 60.0F : -60.0F);
                    RotationComponent.update(new Rotation(mc.player.getYaw(), pitch), 25.0F, 25.0F, 0, 3);
                }
            }
        }
    }

    private void tickFollowTarget() {
        AttackAura attackAura = AttackAura.get();
        if (attackAura != null && attackAura.isEnabled()) {
            LivingEntity target = AttackAura.target;
            if (target != null && target.isAlive()) {
                double d0 = Math.max(1.0, 3.0 - (double)this.hoverDistance.getValue().floatValue());
                if ((double)mc.player.distanceTo(target) < d0) {
                    Vec3d velocity = mc.player.getVelocity();
                    double halfX = this.stopHorizontal.getValue() ? 0.0 : velocity.x * 0.5;
                    double halfZ = this.stopHorizontal.getValue() ? 0.0 : velocity.z * 0.5;
                    mc.player.setVelocity(halfX, (double)this.verticalHover.getValue().floatValue(), halfZ);
                }
            }
        }
    }

    private void tickCreativeFlight() {
        if (mc.player.getAbilities().flying || mc.player.isGliding()) {
            float forwardSpeed = mc.player.forwardSpeed;
            float sidewaysSpeed = mc.player.sidewaysSpeed;
            float f2 = this.speed.getValue() / 3.0F;
            double d0 = 0.0;
            double d1 = 0.0;
            if (forwardSpeed != 0.0F || sidewaysSpeed != 0.0F) {
                float f3 = mc.player.getYaw() * (float) (Math.PI / 180.0);
                d0 = (double)(-MathHelper.sin((double)f3) * f2 * forwardSpeed + MathHelper.cos((double)f3) * f2 * sidewaysSpeed);
                d1 = (double)(MathHelper.cos((double)f3) * f2 * forwardSpeed + MathHelper.sin((double)f3) * f2 * sidewaysSpeed);
            }

            double verticalSpeed = 0.0;
            if (this.verticalControl.getValue()) {
                if (mc.options.jumpKey.isPressed()) {
                    verticalSpeed = (double)this.verticalSpeed.getValue().floatValue();
                } else if (mc.options.sneakKey.isPressed()) {
                    verticalSpeed = (double)(-this.verticalSpeed.getValue());
                }
            }

            mc.player.setVelocity(d0, verticalSpeed, d1);
        }
    }

    private void tickVanillaBoost() {
        if (mc.player.isGliding()) {
            Vec3d rotationVec = mc.player.getRotationVec(1.0F);
            double length = Math.sqrt(rotationVec.x * rotationVec.x + rotationVec.z * rotationVec.z);
            double speed = (double)this.speed.getValue().floatValue();
            double d2 = length > 1.0E-4 ? rotationVec.x / length * speed * 0.4 : 0.0;
            double d3 = length > 1.0E-4 ? rotationVec.z / length * speed * 0.4 : 0.0;
            double d4 = mc.options.jumpKey.isPressed() ? speed * 0.6 : 0.2;
            mc.player.setVelocity(d2, d4, d3);
            mc.player.fallDistance = 0.0;
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null && mc.player.isAlive() && this.recast.getValue()) {
            if (this.chestplateOnLand.getValue()) {
                boolean isGliding = mc.player.isGliding();
                if (isGliding) {
                    this.flag51 = true;
                } else if (this.flag51 && mc.player.isOnGround() && ArmorSwapUtil.releaseChest(Items.ELYTRA)) {
                    this.flag51 = false;
                }
            } else {
                this.flag51 = false;
            }

            if (this.recastMethod.is("Packet")) {
                if (this.autoWalk.getValue()) {
                    mc.options.forwardKey.setPressed(true);
                }

                if (!mc.player.isGliding()) {
                    if (mc.player.isOnGround()) {
                        this.intValue39 = -1;
                        return;
                    }

                    if (!this.hasUsableElytra() || mc.player.getVelocity().y >= 0.0 || this.unbreakingLevel() > 0) {
                        this.intValue39 = -1;
                        return;
                    }

                    if (this.intValue39 == -1) {
                        this.intValue39 = 0;
                        return;
                    }

                    this.intValue39++;
                    if (this.intValue39 == 1) {
                        this.pitch3 = mc.player.getPitch();
                        mc.player.setPitch(this.recastPitch.getValue());
                    } else if (this.intValue39 == 2) {
                        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                    } else if (this.intValue39 > 4) {
                        this.restorePitch();
                        this.intValue39 = -1;
                    }
                } else if (this.intValue39 != -1) {
                    this.restorePitch();
                    this.intValue39 = -1;
                }
            } else if (!mc.player.getInventory().getStack(38).isOf(Items.ELYTRA)) {
                this.intValue39 = -1;
            } else if (mc.player.isGliding()) {
                this.intValue39 = -1;
            } else if (!mc.player.isOnGround() || !MovementUtil.isMoving()) {
                this.intValue39 = -1;
            } else if (this.intValue39 == -1) {
                this.intValue39 = 0;
            } else {
                this.intValue39++;
                if (this.intValue39 == 1) {
                    mc.options.jumpKey.setPressed(true);
                } else if (this.intValue39 == 2) {
                    mc.options.jumpKey.setPressed(false);
                    this.intValue39 = -1;
                }
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (mc.player != null && mc.world != null) {
            if (packetEvent.isSend()) {
                if (this.mode.is("GrimGlide")
                    && this.grimMode.is("Normal")
                    && packetEvent.getPacket() instanceof PlayerMoveC2SPacket
                    && mc.player.isGliding()
                    && this.intValue37 == 0
                    && !this.flag49) {
                    this.flag49 = true;

                    try {
                        mc.player.networkHandler.sendPacket(new OnGroundOnly(true, true));
                    } finally {
                        this.flag49 = false;
                    }

                    packetEvent.cancel();
                }
            } else if (packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
                this.intValue37 = 2;
                this.flag49 = true;
                if (this.mode.is("GrimGlide") && this.grimMode.is("ReallyWorld")) {
                    TimerSpeedImpl.resetSpeed();
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.flag48 = false;
        this.intValue37 = 0;
        this.flag49 = false;
        this.flag50 = false;
        this.intValue38 = 0;
        this.intValue39 = -1;
        this.flag51 = false;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.player.isAlive()) {
            if (this.hoverAssist.getValue() && mc.player.isGliding()) {
                this.tickFollowTarget();
            }

            if (this.mode.is("Vertical")) {
                this.tickPitchCycle();
            } else if (this.mode.is("Dragon")) {
                this.tickCreativeFlight();
            } else if (this.mode.is("GrimGlide")) {
                this.tickReallyWorld();
            } else if (this.mode.is("Climb")) {
                this.tickVanillaBoost();
            } else if (mc.player.isGliding()) {
                if (this.mode.is("Up")) {
                    mc.player.setPitch(0.0F);
                    Vec3d velocity = mc.player.getVelocity();
                    mc.player.setVelocity(velocity.x, velocity.y + (double)this.upSpeed.getValue().floatValue(), velocity.z);
                } else if (this.mode.is("Pitch40")) {
                    mc.player.setPitch(-this.pitchAngle.getValue());
                    Vec3d rotationVec = mc.player.getRotationVec(1.0F);
                    mc.player.setVelocity(rotationVec.multiply((double)this.speed.getValue().floatValue()));
                    mc.player.fallDistance = 0.0;
                } else if (this.mode.is("Bounce")) {
                    Vec3d rotationVec = mc.player.getRotationVec(1.0F);
                    double speed = (double)this.speed.getValue().floatValue();
                    Vec3d velocity = mc.player.getVelocity();
                    if (mc.player.isOnGround()) {
                        mc.player.setVelocity(velocity.x * speed, (double)this.bounceHeight.getValue().floatValue(), velocity.z * speed);
                    } else {
                        mc.player.setVelocity(rotationVec.multiply(speed).x, velocity.y, rotationVec.multiply(speed).z);
                    }

                    mc.player.fallDistance = 0.0;
                } else {
                    Vec3d rotationVec = mc.player.getRotationVec(1.0F);
                    double speed = (double)this.speed.getValue().floatValue();
                    double d1 = rotationVec.x * speed;
                    double verticalSpeed = rotationVec.y * speed;
                    double d3 = rotationVec.z * speed;
                    if (this.verticalControl.getValue()) {
                        if (mc.options.jumpKey.isPressed()) {
                            verticalSpeed = (double)this.verticalSpeed.getValue().floatValue();
                        } else if (mc.options.sneakKey.isPressed()) {
                            verticalSpeed = (double)(-this.verticalSpeed.getValue());
                        } else {
                            verticalSpeed = Math.max(verticalSpeed, -0.15);
                        }
                    }

                    boolean flagx = mc.player.input != null && mc.player.input.playerInput.forward();
                    if (!flagx) {
                        d1 *= 0.1;
                        d3 *= 0.1;
                        verticalSpeed = Math.max(verticalSpeed * 0.1, -0.05);
                    }

                    mc.player.setVelocity(d1, verticalSpeed, d3);
                    mc.player.fallDistance = 0.0;
                }
            }
        }
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (mc.player != null
            && mc.world != null
            && mc.currentScreen == null
            && this.recast.getValue()
            && (keyEvent.getKey() == this.swapElytraKey.get() || keyEvent.getKey() == this.fireworkKey.get())) {
            if (keyEvent.getKey() == this.fireworkKey.get()) {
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
        this.flag47 = false;
        this.flag48 = false;
        this.intValue37 = 0;
        this.flag49 = false;
        this.flag50 = false;
        this.intValue38 = 0;
        this.intValue39 = -1;
        this.flag51 = false;
        TimerSpeedImpl.resetSpeed();
        this.restorePitch();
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
        this.flag48 = false;
        this.intValue37 = 0;
        this.flag49 = false;
        this.flag50 = false;
        this.intValue38 = 0;
        this.intValue39 = -1;
        this.flag51 = false;
        if (mc.player != null) {
            this.pitch3 = mc.player.getPitch();
        }
    }
}

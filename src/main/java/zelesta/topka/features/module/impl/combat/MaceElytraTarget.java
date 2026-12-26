package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.RegistryKeys;
import zelesta.engine.PreLaunch;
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
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.player.ArmorSwapUtil;

@ModuleInfo(
    name = "Mace Elytra Target",
    desc = "Elytra mace dive attack",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class MaceElytraTarget extends Module {
    private static volatile boolean nativeModuleGate = true;
    private static final double DOUBLE_VALUE_38 = 64.0;
    private static final double DOUBLE_VALUE_39 = 6.0;
    private static final double DOUBLE_VALUE_40 = 10.0;
    private static final double DOUBLE_VALUE_41 = 1.0;
    private static final int INT_VALUE_34 = 15;
    private static final int INT_VALUE_35 = 7;
    private static final float[] FLOAT_VALUES = new float[]{
        0.155F, 0.16F, 0.19F, 0.22F, 0.22F, 0.27F, 0.28F, 0.34F, 0.37F, 0.37F, 0.34F, 0.34F, 0.2F, 0.18F, 0.16F, 0.16F, 0.13F, 0.13F, 0.13F
    };
    public final NumberSetting height = new NumberSetting(this, "Height", 25.0F, 25.0F, 60.0F, 1.0F);
    public final NumberSetting elytraDelay = new NumberSetting(this, "Elytra delay", 2.0F, 0.0F, 40.0F, 1.0F);
    public final NumberSetting fireworkDelay = new NumberSetting(this, "Firework delay", 8.0F, 0.0F, 40.0F, 1.0F);
    public final BooleanSetting offhandFirework = new BooleanSetting(this, "Offhand firework", true);
    public final BooleanSetting altFireworkSwap = new BooleanSetting(this, "Alt firework swap", false).setVisible(this.offhandFirework::getValue);
    public final BooleanSetting pauseWhileEating = new BooleanSetting(this, "Pause while eating", true);
    public final BooleanSetting peekAssist = new BooleanSetting(this, "Peek assist", true);
    public final BooleanSetting windBurstSync = new BooleanSetting(this, "Wind burst sync", true);
    public final BooleanSetting boost = new BooleanSetting(this, "Boost", false);
    public final BooleanSetting customSpeed = new BooleanSetting(this, "Custom speed", false).setVisible(this.boost::getValue);
    private final NumberSetting[] numberSettings = new NumberSetting[FLOAT_VALUES.length];
    private MaceElytraTarget.Mode_nu approach2 = MaceElytraTarget.Mode_nu.APPROACH;
    private LivingEntity target4;
    private boolean flag34;
    private int intValue21;
    private int fireworkDelay2;
    private int intValue22;
    private int intValue23;
    private int elytra = -1;
    private ItemStack empty2 = ItemStack.EMPTY;

    public boolean steering() {
        LivingEntity target = AttackAura.target;
        boolean flagx;
        if (target != null && target.isAlive() && !target.isRemoved() && this.isAuraTracking() && !this.isPausedForEating()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    public void track(LivingEntity target) {
        if (this.approach2 != MaceElytraTarget.Mode_nu.PULL_UP) {
            boolean flagx;
            if (!target.isGliding() && this.isGroundBelowTarget(target)) {
                flagx = true;
            } else {
                flagx = false;
            }

            this.flag34 = flagx;
            double d0 = this.horizontalDistanceTo(target);
            if (this.approach2 == MaceElytraTarget.Mode_nu.DIVE && !mc.player.isOnGround()) {
                if (target == this.target4 && this.flag34 && this.peekAssist.getValue() && !(d0 > 6.0)) {
                    double y = mc.player.getY();
                    double y2 = target.getY();
                    if (y > y2 || y != y2 && !(y2 > y)) {
                        return;
                    }
                }

                this.startPullUp();
            } else {
                if (this.target4 != target) {
                    this.target4 = target;
                    this.approach2 = MaceElytraTarget.Mode_nu.APPROACH;
                }

                if (this.approach2 != MaceElytraTarget.Mode_nu.WIND_BURST) {
                    if (this.peekAssist.getValue() && this.flag34) {
                        double y = mc.player.getY();
                        double y2 = target.getY();
                        if (this.approach2 == MaceElytraTarget.Mode_nu.DIVE) {
                            this.approach2 = MaceElytraTarget.Mode_nu.APPROACH;
                        }

                        if (this.approach2 == MaceElytraTarget.Mode_nu.APPROACH && !(d0 > 6.0) && (d0 == 6.0 || 6.0 > d0)) {
                            this.startClimb();
                        }

                        if (this.approach2 == MaceElytraTarget.Mode_nu.CLIMB) {
                            float height = this.height.getValue();
                            if (y - y2 > (double)height || y - y2 == (double)height) {
                                this.approach2 = MaceElytraTarget.Mode_nu.DESCEND;
                            }
                        }

                        if (this.approach2 == MaceElytraTarget.Mode_nu.DESCEND
                            && (!(y - y2 > 0.0) && (y - y2 == 0.0 || 0.0 > y - y2) || mc.player.isOnGround())) {
                            this.approach2 = MaceElytraTarget.Mode_nu.APPROACH;
                        }
                    } else {
                        this.approach2 = MaceElytraTarget.Mode_nu.APPROACH;
                    }
                }
            }
        }
    }

    public MaceElytraTarget() {
        for (int i = 0; i < this.numberSettings.length; i++) {
            int j = i * 5;
            this.numberSettings[i] = new NumberSetting(this, j + " degrees", 0.15F, 0.0F, 1.0F, 0.005F)
                .setVisible(() -> this.boost.getValue() && this.customSpeed.getValue());
        }
    }

    public static MaceElytraTarget get() {
        return Modules.get(MaceElytraTarget.class);
    }

    @Subscribe(
        priority = -250
    )
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (nativeModuleGate) {
            if (this.approach2 == MaceElytraTarget.Mode_nu.PULL_UP && AttackAura.get().isEnabled() && CombatInventory.ready()) {
                if (!mc.player.isGliding() && this.intValue21 == 0 && CombatInventory.hasElytra()) {
                    CombatInventory.jump(moveInputEvent);
                    this.intValue21 = CombatInventory.glideRetryTicks(2);
                }
            } else if (this.steering() && this.target4 == AttackAura.target) {
                if (this.approach2 == MaceElytraTarget.Mode_nu.DIVE && !mc.player.isOnGround() && !moveInputEvent.getInput().sneak()) {
                    double d0 = this.horizontalDistanceTo(this.target4);
                    Vec3d vec = this.target4.getEntityPos().subtract(mc.player.getEntityPos());
                    Vec3d vec2 = mc.player.getVelocity().subtract(this.target4.getVelocity());
                    if (d0 > 0.8) {
                        double x = vec2.x;
                        double x2 = vec.x;
                        double z = vec2.z;
                        double z2 = vec.z;
                        if (!(z * z2 + x * x2 > d0 * 0.2) && z * z2 + x * x2 != d0 * 0.2 && d0 * 0.2 > z * z2 + x * x2) {
                            moveInputEvent.setForward(1.0F);
                            moveInputEvent.setStrafe(0.0F);
                        }
                    }
                } else if (this.approach2 != MaceElytraTarget.Mode_nu.DIVE && this.approach2 != MaceElytraTarget.Mode_nu.WIND_BURST && CombatInventory.hasElytra()) {
                    if (!mc.player.isOnGround()) {
                        if (!mc.player.isGliding() && this.intValue21 == 0 && CombatInventory.hasRockets()) {
                            CombatInventory.jump(moveInputEvent);
                            this.intValue21 = CombatInventory.glideRetryTicks(this.elytraDelay.getValue().intValue());
                        }
                    } else {
                        CombatInventory.jump(moveInputEvent);
                        this.intValue21 = CombatInventory.glideRetryTicks(2);
                    }
                }
            }
        }
    }

    private void startPullUp() {
        if (this.approach2 != MaceElytraTarget.Mode_nu.PULL_UP) {
            this.approach2 = MaceElytraTarget.Mode_nu.PULL_UP;
            this.intValue23 = 15;
            this.fireworkDelay2 = 0;
            this.intValue21 = 0;
        }
    }

    private boolean isOwnElytraEquipped() {
        boolean flagx;
        if (this.elytra >= 0 && mc.player != null) {
            if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
                && ItemStack.areItemsAndComponentsEqual(mc.player.getInventory().getStack(this.elytra), this.empty2)
                && (!CombatInventory.swapChest(this.elytra) || mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA))) {
                flagx = false;
            } else {
                this.elytra = -1;
                this.empty2 = ItemStack.EMPTY;
                flagx = true;
            }
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean hasBreachOrDensity() {
        return mc.world
            .getRegistryManager()
            .getOrThrow(RegistryKeys.ENCHANTMENT)
            .getEntry(Enchantments.WIND_BURST.getValue())
            .map(reference -> EnchantmentHelper.getLevel(reference, mc.player.getMainHandStack()) > 0)
            .orElse(false);
    }

    private boolean equipElytra() {
        int elytra = CombatInventory.findElytra();
        if (elytra >= 0) {
            ItemStack equippedStack = mc.player.getEquippedStack(EquipmentSlot.CHEST).copy();
            if (CombatInventory.swapChest(elytra) && CombatInventory.hasElytra()) {
                this.elytra = elytra;
                this.empty2 = equippedStack;
                return true;
            }
        }

        return false;
    }

    private void useRocket() {
        if (mc.player.isGliding() && this.fireworkDelay2 == 0 && CombatInventory.useRocket(this.offhandFirework.getValue(), this.altFireworkSwap.getValue())) {
            this.fireworkDelay2 = Math.max(1, this.fireworkDelay.getValue().intValue());
        }
    }

    private boolean isPausedForEating() {
        boolean flagx;
        if (this.pauseWhileEating.getValue() && CombatInventory.consumingItem()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private Rotation upwardRotation() {
        return new Rotation(mc.player.getYaw(), -85.0F);
    }

    private boolean restoreChestplate() {
        if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            if (this.elytra >= 0 && !this.isOwnElytraEquipped()) {
                return false;
            }

            if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                if (CombatInventory.canClickInventory()) {
                    if (ArmorSwapUtil.releaseChest(Items.ELYTRA)) {
                        boolean flagx;
                        if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                            flagx = false;
                        } else {
                            flagx = true;
                        }

                        return flagx;
                    }

                    for (int elytra = 9; elytra < 36; elytra++) {
                        if (mc.player.getInventory().getStack(elytra).isEmpty()) {
                            return CombatInventory.swapChest(elytra);
                        }
                    }
                }

                return false;
            }
        }

        return true;
    }

    private boolean tickPullUp() {
        Vec3d velocity = mc.player.getVelocity();
        double y = velocity.y;
        if (!(y > 0.0)
            && y != 0.0
            && 0.0 > y
            && (mc.player.isGliding() || this.approach2 != MaceElytraTarget.Mode_nu.APPROACH)
            && this.willLand(velocity, 1.0 - velocity.y)) {
            mc.player.setVelocity(velocity.x, 0.0, velocity.z);
            this.startPullUp();
        }

        if ((
                this.approach2 == MaceElytraTarget.Mode_nu.DIVE
                    || this.approach2 == MaceElytraTarget.Mode_nu.DESCEND
                    || this.approach2 == MaceElytraTarget.Mode_nu.WIND_BURST
            )
            && !this.steering()) {
            this.startPullUp();
        }

        if (this.approach2 == MaceElytraTarget.Mode_nu.PULL_UP) {
            boolean flagx;
            if (mc.player.isGliding() && velocity.y > 0.35 && !this.willLand(velocity, 10.0)) {
                flagx = true;
            } else {
                flagx = false;
            }

            if (!flagx) {
                int i = this.intValue23--;
                if (i - 1 > 0) {
                    Rotation upwardRotation = this.upwardRotation();
                    RotationComponent.update(upwardRotation, 180.0F, 0.0F, 0, 18);
                    if (!CombatInventory.hasElytra()) {
                        this.equipElytra();
                    }

                    this.useRocket();
                    return true;
                }
            }

            MaceElytraTarget.Mode_nu approach;
            label50: {
                if (this.flag34 && this.peekAssist.getValue()) {
                    double d1 = this.horizontalDistanceTo(this.target4);
                    if (!(d1 > 6.0) && (d1 == 6.0 || 6.0 > d1)) {
                        approach = MaceElytraTarget.Mode_nu.CLIMB;
                        break label50;
                    }
                }

                approach = MaceElytraTarget.Mode_nu.APPROACH;
            }

            this.approach2 = approach;
        }

        return false;
    }

    private boolean isAuraTracking() {
        boolean flagx;
        if (AttackAura.get().isEnabled() && this.trackingRange() > 0.0) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private void startClimb() {
        this.approach2 = MaceElytraTarget.Mode_nu.CLIMB;
        this.fireworkDelay2 = 0;
    }

    private boolean isGroundBelowTarget(LivingEntity target) {
        Box box = target.getBoundingBox();
        Box box1 = new Box(box.minX, box.minY + -1.5, box.minZ, box.maxX, box.minY, box.maxZ);
        ClientWorld world = mc.world;
        return world.getBlockCollisions(target, box1).iterator().hasNext();
    }

    private double horizontalDistanceTo(LivingEntity target) {
        return Math.hypot(target.getX() - mc.player.getX(), target.getZ() - mc.player.getZ());
    }

    private void resetState() {
        this.target4 = null;
        this.flag34 = false;
        this.approach2 = MaceElytraTarget.Mode_nu.APPROACH;
        this.elytra = -1;
        this.empty2 = ItemStack.EMPTY;
        this.intValue21 = 0;
        this.fireworkDelay2 = 0;
        this.intValue22 = 0;
        this.intValue23 = 0;
    }

    public double trackingRange() {
        if (this.isEnabled() && CombatInventory.ready() && CombatInventory.findItem(Items.MACE) >= 0) {
            boolean flagx;
            if (this.approach2 != MaceElytraTarget.Mode_nu.DIVE
                && this.approach2 != MaceElytraTarget.Mode_nu.WIND_BURST
                && this.approach2 != MaceElytraTarget.Mode_nu.PULL_UP
                && (!mc.player.isGliding() || !CombatInventory.hasElytra())) {
                flagx = false;
            } else {
                flagx = true;
            }

            if (flagx || CombatInventory.hasRockets() && (CombatInventory.hasElytra() || CombatInventory.findElytra() >= 0)) {
                return (double)AttackAura.get().range.getValue().floatValue() + 2.0 + 64.0;
            }
        }

        return 0.0;
    }

    public void onAuraAttack(LivingEntity lastShieldBreakTarget) {
        if (lastShieldBreakTarget == this.target4 && this.approach2 == MaceElytraTarget.Mode_nu.DIVE && this.peekAssist.getValue()) {
            if (this.windBurstSync.getValue()) {
                double fallDistance = mc.player.fallDistance;
                if ((fallDistance > 3.0 || fallDistance == 3.0) && this.hasBreachOrDensity()) {
                    this.approach2 = MaceElytraTarget.Mode_nu.WIND_BURST;
                    this.intValue22 = 7;
                    return;
                }
            }

            this.startPullUp();
        }
    }

    public boolean keepsTarget(LivingEntity target) {
        boolean flagx;
        if (this.target4 == target && this.isAuraTracking()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    public Rotation rotation(LivingEntity target, Vec3d center, Vec3d targetMotion) {
        Rotation upwardRotation;
        if (this.approach2 != MaceElytraTarget.Mode_nu.PULL_UP) {
            Vec3d eyePos = mc.player.getEyePos();
            if (this.approach2 != MaceElytraTarget.Mode_nu.CLIMB) {
                Vec3d point;
                if (this.approach2 == MaceElytraTarget.Mode_nu.APPROACH && this.flag34 && this.horizontalDistanceTo(target) > 6.0) {
                    point = target.getEyePos().add(0.0, 1.0, 0.0);
                } else {
                    point = center;
                }

                double clamped = Math.clamp((eyePos.distanceTo(point) - 4.0) * 0.25, 0.0, 2.0);
                double d0 = targetMotion.lengthSquared();
                Vec3d center2;
                if (!(d0 > 9.0)) {
                    if (d0 != 9.0) {
                        if (9.0 > d0) {
                            center2 = point.add(targetMotion.multiply(clamped));
                        } else {
                            center2 = point;
                        }
                    } else {
                        center2 = point;
                    }
                } else {
                    center2 = point;
                }

                upwardRotation = Rotation.between(eyePos, center2);
            } else {
                upwardRotation = Rotation.between(eyePos, target.getEyePos().add(0.0, (double)this.height.getValue().floatValue(), 0.0));
            }
        } else {
            upwardRotation = this.upwardRotation();
        }

        return upwardRotation;
    }

    private boolean willLand(Vec3d velocity, double inverseY) {
        Box box = mc.player.getBoundingBox();
        Box box1 = new Box(box.minX, box.minY - inverseY, box.minZ, box.maxX, box.minY, box.maxZ)
            .stretch(velocity.x, 0.0, velocity.z);
        ClientWorld world = mc.world;
        ClientPlayerEntity player = mc.player;
        return world.getBlockCollisions(player, box1).iterator().hasNext();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    public boolean controlsBoost() {
        boolean flagx;
        if (this.isEnabled()
            && this.boost.getValue()
            && this.target4 != null
            && this.target4 == AttackAura.target
            && this.approach2 != MaceElytraTarget.Mode_nu.DIVE
            && this.approach2 != MaceElytraTarget.Mode_nu.WIND_BURST
            && this.steering()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    public Vec3d rocketVelocity(Vec3d vec) {
        int i = Math.min(FLOAT_VALUES.length - 1, Math.round(Math.abs(mc.player.getPitch()) / 5.0F));
        float numberSetting;
        if (!this.customSpeed.getValue()) {
            numberSetting = FLOAT_VALUES[i];
        } else {
            numberSetting = this.numberSettings[i].getValue();
        }

        return vec.multiply(0.5).add(mc.player.getRotationVector().multiply((double)numberSetting + 0.75));
    }

    @Subscribe(
        priority = -250
    )
    public void onUpdate(UpdateEvent updateEvent) {
        if (nativeModuleGate) {
            if (mc.player != null && mc.world != null) {
                if (mc.currentScreen == null && !this.isPausedForEating()) {
                    if (this.intValue21 > 0) {
                        this.intValue21 += -1;
                    }

                    if (this.fireworkDelay2 > 0) {
                        this.fireworkDelay2 += -1;
                    }

                    if (this.approach2 == MaceElytraTarget.Mode_nu.PULL_UP && mc.player.isOnGround()) {
                        this.approach2 = MaceElytraTarget.Mode_nu.APPROACH;
                    }

                    if (this.target4 == null
                        || !AttackAura.get().isEnabled()
                        || !CombatInventory.ready()
                        || mc.player.isOnGround()
                        || !this.tickPullUp()) {
                        MaceElytraTarget.Mode_nu approach;
                        label112:
                        if (this.steering()) {
                            if (this.target4 != AttackAura.target || !CombatInventory.equipMace()) {
                                return;
                            }

                            if (this.approach2 == MaceElytraTarget.Mode_nu.WIND_BURST) {
                                int i = this.intValue22--;
                                if (i - 1 > 0) {
                                    return;
                                }

                                this.approach2 = MaceElytraTarget.Mode_nu.APPROACH;
                                if (this.peekAssist.getValue() && this.flag34) {
                                    this.startClimb();
                                }
                            }

                            if (this.approach2 == MaceElytraTarget.Mode_nu.DIVE) {
                                return;
                            }

                            if (this.approach2 == MaceElytraTarget.Mode_nu.DESCEND) {
                                double y = mc.player.getVelocity().y;
                                if (!(y > -1.0) && y != -1.0 && -1.0 > y) {
                                    double distance = mc.player.getEyePos().distanceTo(this.target4.getBoundingBox().getCenter());
                                    if (!(distance > 10.0) && (distance == 10.0 || 10.0 > distance) && this.restoreChestplate()) {
                                        approach = MaceElytraTarget.Mode_nu.DIVE;
                                        break label112;
                                    }
                                }
                            }

                            if (CombatInventory.hasElytra() || CombatInventory.hasRockets() && this.equipElytra()) {
                                this.useRocket();
                            }

                            return;
                        } else {
                            if (!mc.player.isGliding()) {
                                if (this.isOwnElytraEquipped()) {
                                    this.resetState();
                                }

                                return;
                            }

                            this.target4 = null;
                            approach = MaceElytraTarget.Mode_nu.APPROACH;
                        }

                        this.approach2 = approach;
                    }
                }
            } else {
                this.resetState();
            }
        }
    }

    public boolean canAttack() {
        boolean isGliding;
        if (!mc.player.getMainHandStack().isOf(Items.MACE) || this.isPausedForEating()) {
            isGliding = false;
        } else if (this.approach2 != MaceElytraTarget.Mode_nu.APPROACH) {
            boolean isGliding2;
            label28: {
                if (this.approach2 == MaceElytraTarget.Mode_nu.DIVE && !mc.player.isOnGround() && !mc.player.isGliding()) {
                    double y = mc.player.getVelocity().y;
                    if (!(y > 0.0) && y != 0.0 && 0.0 > y && mc.player.fallDistance > 1.5) {
                        isGliding2 = true;
                        break label28;
                    }
                }

                isGliding2 = false;
            }

            isGliding = isGliding2;
        } else {
            isGliding = mc.player.isGliding();
        }

        return isGliding;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null && !mc.player.isGliding()) {
            this.isOwnElytraEquipped();
        }

        this.resetState();
    }

    static {
        PreLaunch.confirmNativeTrust(MaceElytraTarget.class);
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_nu {
        APPROACH,
        CLIMB,
        DESCEND,
        DIVE,
        WIND_BURST,
        PULL_UP;
    }
}

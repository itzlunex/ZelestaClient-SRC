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
    private static final double DOUBLE_VALUE = 64.0;
    private static final double DOUBLE_VALUE_2 = 6.0;
    private static final double DOUBLE_VALUE_3 = 10.0;
    private static final double DOUBLE_VALUE_4 = 1.0;
    private static final int INT_VALUE = 15;
    private static final int INT_VALUE_2 = 7;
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
    private MaceElytraTarget.Mode_nu modeNu = MaceElytraTarget.Mode_nu.APPROACH;
    private LivingEntity livingEntity;
    private boolean flag;
    private int intValue;
    private int intValue2;
    private int intValue3;
    private int intValue4;
    private int intValue5 = -1;
    private ItemStack itemStack = ItemStack.EMPTY;

    public boolean steering() {
        LivingEntity livingentity = AttackAura.target;
        boolean flagx;
        if (livingentity != null && livingentity.isAlive() && !livingentity.isRemoved() && this.priv_eds() && !this.priv_wds()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    public void track(LivingEntity var1) {
        if (this.modeNu != MaceElytraTarget.Mode_nu.PULL_UP) {
            boolean flagx;
            if (!var1.isGliding() && this.priv_pds(var1)) {
                flagx = true;
            } else {
                flagx = false;
            }

            this.flag = flagx;
            double d0 = this.priv_fds(var1);
            if (this.modeNu == MaceElytraTarget.Mode_nu.DIVE && !mc.player.isOnGround()) {
                if (var1 == this.livingEntity && this.flag && this.peekAssist.getValue() && !(d0 > 6.0)) {
                    double d1 = mc.player.getY();
                    double d2 = var1.getY();
                    if (d1 > d2 || d1 != d2 && !(d2 > d1)) {
                        return;
                    }
                }

                this.priv_sds();
            } else {
                if (this.livingEntity != var1) {
                    this.livingEntity = var1;
                    this.modeNu = MaceElytraTarget.Mode_nu.APPROACH;
                }

                if (this.modeNu != MaceElytraTarget.Mode_nu.WIND_BURST) {
                    if (this.peekAssist.getValue() && this.flag) {
                        double d3 = mc.player.getY();
                        double d4 = var1.getY();
                        if (this.modeNu == MaceElytraTarget.Mode_nu.DIVE) {
                            this.modeNu = MaceElytraTarget.Mode_nu.APPROACH;
                        }

                        if (this.modeNu == MaceElytraTarget.Mode_nu.APPROACH && !(d0 > 6.0) && (d0 == 6.0 || 6.0 > d0)) {
                            this.priv_ids();
                        }

                        if (this.modeNu == MaceElytraTarget.Mode_nu.CLIMB) {
                            float f = this.height.getValue();
                            if (d3 - d4 > (double)f || d3 - d4 == (double)f) {
                                this.modeNu = MaceElytraTarget.Mode_nu.DESCEND;
                            }
                        }

                        if (this.modeNu == MaceElytraTarget.Mode_nu.DESCEND
                            && (!(d3 - d4 > 0.0) && (d3 - d4 == 0.0 || 0.0 > d3 - d4) || mc.player.isOnGround())) {
                            this.modeNu = MaceElytraTarget.Mode_nu.APPROACH;
                        }
                    } else {
                        this.modeNu = MaceElytraTarget.Mode_nu.APPROACH;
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
    public void onMoveInput(MoveInputEvent var1) {
        if (nativeModuleGate) {
            if (this.modeNu == MaceElytraTarget.Mode_nu.PULL_UP && AttackAura.get().isEnabled() && CombatInventory.ready()) {
                if (!mc.player.isGliding() && this.intValue == 0 && CombatInventory.hasElytra()) {
                    CombatInventory.jump(var1);
                    this.intValue = CombatInventory.glideRetryTicks(2);
                }
            } else if (this.steering() && this.livingEntity == AttackAura.target) {
                if (this.modeNu == MaceElytraTarget.Mode_nu.DIVE && !mc.player.isOnGround() && !var1.getInput().sneak()) {
                    double d0 = this.priv_fds(this.livingEntity);
                    Vec3d vec3d = this.livingEntity.getEntityPos().subtract(mc.player.getEntityPos());
                    Vec3d vec3d1 = mc.player.getVelocity().subtract(this.livingEntity.getVelocity());
                    if (d0 > 0.8) {
                        double d1 = vec3d1.x;
                        double d2 = vec3d.x;
                        double d3 = vec3d1.z;
                        double d4 = vec3d.z;
                        if (!(d3 * d4 + d1 * d2 > d0 * 0.2) && d3 * d4 + d1 * d2 != d0 * 0.2 && d0 * 0.2 > d3 * d4 + d1 * d2) {
                            var1.setForward(1.0F);
                            var1.setStrafe(0.0F);
                        }
                    }
                } else if (this.modeNu != MaceElytraTarget.Mode_nu.DIVE && this.modeNu != MaceElytraTarget.Mode_nu.WIND_BURST && CombatInventory.hasElytra()) {
                    if (!mc.player.isOnGround()) {
                        if (!mc.player.isGliding() && this.intValue == 0 && CombatInventory.hasRockets()) {
                            CombatInventory.jump(var1);
                            this.intValue = CombatInventory.glideRetryTicks(this.elytraDelay.getValue().intValue());
                        }
                    } else {
                        CombatInventory.jump(var1);
                        this.intValue = CombatInventory.glideRetryTicks(2);
                    }
                }
            }
        }
    }

    private void priv_sds() {
        if (this.modeNu != MaceElytraTarget.Mode_nu.PULL_UP) {
            this.modeNu = MaceElytraTarget.Mode_nu.PULL_UP;
            this.intValue4 = 15;
            this.intValue2 = 0;
            this.intValue = 0;
        }
    }

    private boolean priv_ods() {
        boolean flagx;
        if (this.intValue5 >= 0 && mc.player != null) {
            if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
                && ItemStack.areItemsAndComponentsEqual(mc.player.getInventory().getStack(this.intValue5), this.itemStack)
                && (!CombatInventory.swapChest(this.intValue5) || mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA))) {
                flagx = false;
            } else {
                this.intValue5 = -1;
                this.itemStack = ItemStack.EMPTY;
                flagx = true;
            }
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean priv_lds() {
        return mc.world
            .getRegistryManager()
            .getOrThrow(RegistryKeys.ENCHANTMENT)
            .getEntry(Enchantments.WIND_BURST.getValue())
            .map(var0 -> EnchantmentHelper.getLevel(var0, mc.player.getMainHandStack()) > 0)
            .orElse(false);
    }

    private boolean priv_uds() {
        int i = CombatInventory.findElytra();
        if (i >= 0) {
            ItemStack itemstack = mc.player.getEquippedStack(EquipmentSlot.CHEST).copy();
            if (CombatInventory.swapChest(i) && CombatInventory.hasElytra()) {
                this.intValue5 = i;
                this.itemStack = itemstack;
                return true;
            }
        }

        return false;
    }

    private void priv_qds() {
        if (mc.player.isGliding() && this.intValue2 == 0 && CombatInventory.useRocket(this.offhandFirework.getValue(), this.altFireworkSwap.getValue())) {
            this.intValue2 = Math.max(1, this.fireworkDelay.getValue().intValue());
        }
    }

    private boolean priv_wds() {
        boolean flagx;
        if (this.pauseWhileEating.getValue() && CombatInventory.consumingItem()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private Rotation priv_xds() {
        return new Rotation(mc.player.getYaw(), -85.0F);
    }

    private boolean priv_vds() {
        if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            if (this.intValue5 >= 0 && !this.priv_ods()) {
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

                    for (int k = 9; k < 36; k++) {
                        if (mc.player.getInventory().getStack(k).isEmpty()) {
                            return CombatInventory.swapChest(k);
                        }
                    }
                }

                return false;
            }
        }

        return true;
    }

    private boolean priv_rds() {
        Vec3d vec3d = mc.player.getVelocity();
        double d0 = vec3d.y;
        if (!(d0 > 0.0)
            && d0 != 0.0
            && 0.0 > d0
            && (mc.player.isGliding() || this.modeNu != MaceElytraTarget.Mode_nu.APPROACH)
            && this.priv_zds(vec3d, 1.0 - vec3d.y)) {
            mc.player.setVelocity(vec3d.x, 0.0, vec3d.z);
            this.priv_sds();
        }

        if ((
                this.modeNu == MaceElytraTarget.Mode_nu.DIVE
                    || this.modeNu == MaceElytraTarget.Mode_nu.DESCEND
                    || this.modeNu == MaceElytraTarget.Mode_nu.WIND_BURST
            )
            && !this.steering()) {
            this.priv_sds();
        }

        if (this.modeNu == MaceElytraTarget.Mode_nu.PULL_UP) {
            boolean flagx;
            if (mc.player.isGliding() && vec3d.y > 0.35 && !this.priv_zds(vec3d, 10.0)) {
                flagx = true;
            } else {
                flagx = false;
            }

            if (!flagx) {
                int i = this.intValue4--;
                if (i - 1 > 0) {
                    Rotation rotation = this.priv_xds();
                    RotationComponent.update(rotation, 180.0F, 0.0F, 0, 18);
                    if (!CombatInventory.hasElytra()) {
                        this.priv_uds();
                    }

                    this.priv_qds();
                    return true;
                }
            }

            MaceElytraTarget.Mode_nu maceelytratarget$mode_nu;
            label50: {
                if (this.flag && this.peekAssist.getValue()) {
                    double d1 = this.priv_fds(this.livingEntity);
                    if (!(d1 > 6.0) && (d1 == 6.0 || 6.0 > d1)) {
                        maceelytratarget$mode_nu = MaceElytraTarget.Mode_nu.CLIMB;
                        break label50;
                    }
                }

                maceelytratarget$mode_nu = MaceElytraTarget.Mode_nu.APPROACH;
            }

            this.modeNu = maceelytratarget$mode_nu;
        }

        return false;
    }

    private boolean priv_eds() {
        boolean flagx;
        if (AttackAura.get().isEnabled() && this.trackingRange() > 0.0) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private void priv_ids() {
        this.modeNu = MaceElytraTarget.Mode_nu.CLIMB;
        this.intValue2 = 0;
    }

    private boolean priv_pds(LivingEntity var1) {
        Box box = var1.getBoundingBox();
        Box box1 = new Box(box.minX, box.minY + -1.5, box.minZ, box.maxX, box.minY, box.maxZ);
        ClientWorld clientworld = mc.world;
        return clientworld.getBlockCollisions(var1, box1).iterator().hasNext();
    }

    private double priv_fds(LivingEntity var1) {
        return Math.hypot(var1.getX() - mc.player.getX(), var1.getZ() - mc.player.getZ());
    }

    private void priv_gds() {
        this.livingEntity = null;
        this.flag = false;
        this.modeNu = MaceElytraTarget.Mode_nu.APPROACH;
        this.intValue5 = -1;
        this.itemStack = ItemStack.EMPTY;
        this.intValue = 0;
        this.intValue2 = 0;
        this.intValue3 = 0;
        this.intValue4 = 0;
    }

    public double trackingRange() {
        if (this.isEnabled() && CombatInventory.ready() && CombatInventory.findItem(Items.MACE) >= 0) {
            boolean flagx;
            if (this.modeNu != MaceElytraTarget.Mode_nu.DIVE
                && this.modeNu != MaceElytraTarget.Mode_nu.WIND_BURST
                && this.modeNu != MaceElytraTarget.Mode_nu.PULL_UP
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

    public void onAuraAttack(LivingEntity var1) {
        if (var1 == this.livingEntity && this.modeNu == MaceElytraTarget.Mode_nu.DIVE && this.peekAssist.getValue()) {
            if (this.windBurstSync.getValue()) {
                double d0 = mc.player.fallDistance;
                if ((d0 > 3.0 || d0 == 3.0) && this.priv_lds()) {
                    this.modeNu = MaceElytraTarget.Mode_nu.WIND_BURST;
                    this.intValue3 = 7;
                    return;
                }
            }

            this.priv_sds();
        }
    }

    public boolean keepsTarget(LivingEntity var1) {
        boolean flagx;
        if (this.livingEntity == var1 && this.priv_eds()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    public Rotation rotation(LivingEntity var1, Vec3d var2, Vec3d var3) {
        Rotation rotation;
        if (this.modeNu != MaceElytraTarget.Mode_nu.PULL_UP) {
            Vec3d vec3d = mc.player.getEyePos();
            if (this.modeNu != MaceElytraTarget.Mode_nu.CLIMB) {
                Vec3d vec3d1;
                if (this.modeNu == MaceElytraTarget.Mode_nu.APPROACH && this.flag && this.priv_fds(var1) > 6.0) {
                    vec3d1 = var1.getEyePos().add(0.0, 1.0, 0.0);
                } else {
                    vec3d1 = var2;
                }

                double d1 = Math.clamp((vec3d.distanceTo(vec3d1) - 4.0) * 0.25, 0.0, 2.0);
                double d0 = var3.lengthSquared();
                Vec3d vec3d2;
                if (!(d0 > 9.0)) {
                    if (d0 != 9.0) {
                        if (9.0 > d0) {
                            vec3d2 = vec3d1.add(var3.multiply(d1));
                        } else {
                            vec3d2 = vec3d1;
                        }
                    } else {
                        vec3d2 = vec3d1;
                    }
                } else {
                    vec3d2 = vec3d1;
                }

                rotation = Rotation.between(vec3d, vec3d2);
            } else {
                rotation = Rotation.between(vec3d, var1.getEyePos().add(0.0, (double)this.height.getValue().floatValue(), 0.0));
            }
        } else {
            rotation = this.priv_xds();
        }

        return rotation;
    }

    private boolean priv_zds(Vec3d var1, double var2) {
        Box box = mc.player.getBoundingBox();
        Box box1 = new Box(box.minX, box.minY - var2, box.minZ, box.maxX, box.minY, box.maxZ)
            .stretch(var1.x, 0.0, var1.z);
        ClientWorld clientworld = mc.world;
        ClientPlayerEntity clientplayerentity = mc.player;
        return clientworld.getBlockCollisions(clientplayerentity, box1).iterator().hasNext();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_gds();
    }

    public boolean controlsBoost() {
        boolean flagx;
        if (this.isEnabled()
            && this.boost.getValue()
            && this.livingEntity != null
            && this.livingEntity == AttackAura.target
            && this.modeNu != MaceElytraTarget.Mode_nu.DIVE
            && this.modeNu != MaceElytraTarget.Mode_nu.WIND_BURST
            && this.steering()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    public Vec3d rocketVelocity(Vec3d var1) {
        int i = Math.min(FLOAT_VALUES.length - 1, Math.round(Math.abs(mc.player.getPitch()) / 5.0F));
        float f;
        if (!this.customSpeed.getValue()) {
            f = FLOAT_VALUES[i];
        } else {
            f = this.numberSettings[i].getValue();
        }

        return var1.multiply(0.5).add(mc.player.getRotationVector().multiply((double)f + 0.75));
    }

    @Subscribe(
        priority = -250
    )
    public void onUpdate(UpdateEvent var1) {
        if (nativeModuleGate) {
            if (mc.player != null && mc.world != null) {
                if (mc.currentScreen == null && !this.priv_wds()) {
                    if (this.intValue > 0) {
                        this.intValue += -1;
                    }

                    if (this.intValue2 > 0) {
                        this.intValue2 += -1;
                    }

                    if (this.modeNu == MaceElytraTarget.Mode_nu.PULL_UP && mc.player.isOnGround()) {
                        this.modeNu = MaceElytraTarget.Mode_nu.APPROACH;
                    }

                    if (this.livingEntity == null
                        || !AttackAura.get().isEnabled()
                        || !CombatInventory.ready()
                        || mc.player.isOnGround()
                        || !this.priv_rds()) {
                        MaceElytraTarget.Mode_nu maceelytratarget$mode_nu;
                        label112:
                        if (this.steering()) {
                            if (this.livingEntity != AttackAura.target || !CombatInventory.equipMace()) {
                                return;
                            }

                            if (this.modeNu == MaceElytraTarget.Mode_nu.WIND_BURST) {
                                int i = this.intValue3--;
                                if (i - 1 > 0) {
                                    return;
                                }

                                this.modeNu = MaceElytraTarget.Mode_nu.APPROACH;
                                if (this.peekAssist.getValue() && this.flag) {
                                    this.priv_ids();
                                }
                            }

                            if (this.modeNu == MaceElytraTarget.Mode_nu.DIVE) {
                                return;
                            }

                            if (this.modeNu == MaceElytraTarget.Mode_nu.DESCEND) {
                                double d0 = mc.player.getVelocity().y;
                                if (!(d0 > -1.0) && d0 != -1.0 && -1.0 > d0) {
                                    double d1 = mc.player.getEyePos().distanceTo(this.livingEntity.getBoundingBox().getCenter());
                                    if (!(d1 > 10.0) && (d1 == 10.0 || 10.0 > d1) && this.priv_vds()) {
                                        maceelytratarget$mode_nu = MaceElytraTarget.Mode_nu.DIVE;
                                        break label112;
                                    }
                                }
                            }

                            if (CombatInventory.hasElytra() || CombatInventory.hasRockets() && this.priv_uds()) {
                                this.priv_qds();
                            }

                            return;
                        } else {
                            if (!mc.player.isGliding()) {
                                if (this.priv_ods()) {
                                    this.priv_gds();
                                }

                                return;
                            }

                            this.livingEntity = null;
                            maceelytratarget$mode_nu = MaceElytraTarget.Mode_nu.APPROACH;
                        }

                        this.modeNu = maceelytratarget$mode_nu;
                    }
                }
            } else {
                this.priv_gds();
            }
        }
    }

    public boolean canAttack() {
        boolean flag1;
        if (!mc.player.getMainHandStack().isOf(Items.MACE) || this.priv_wds()) {
            flag1 = false;
        } else if (this.modeNu != MaceElytraTarget.Mode_nu.APPROACH) {
            boolean flagx;
            label28: {
                if (this.modeNu == MaceElytraTarget.Mode_nu.DIVE && !mc.player.isOnGround() && !mc.player.isGliding()) {
                    double d0 = mc.player.getVelocity().y;
                    if (!(d0 > 0.0) && d0 != 0.0 && 0.0 > d0 && mc.player.fallDistance > 1.5) {
                        flagx = true;
                        break label28;
                    }
                }

                flagx = false;
            }

            flag1 = flagx;
        } else {
            flag1 = mc.player.isGliding();
        }

        return flag1;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null && !mc.player.isGliding()) {
            this.priv_ods();
        }

        this.priv_gds();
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

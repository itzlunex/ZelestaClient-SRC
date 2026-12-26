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
    private static final int INT_VALUE = 19;
    private static final double DOUBLE_VALUE = 1.5;
    private static final float FLOAT_VALUE = 80.0F;
    private static final float FLOAT_VALUE_2 = 0.8F;
    private static final float FLOAT_VALUE_3 = 1.0F;
    private static final float FLOAT_VALUE_4 = 0.85F;
    private static final int INT_VALUE_2 = 4;
    private static final long LONG_VALUE = 150L;
    private static final double DOUBLE_VALUE_2 = 0.6;
    private static final int INT_VALUE_3 = 2;
    private MaceAura.Mode_hj modeHj = MaceAura.Mode_hj.GROUND;
    private LivingEntity currentTarget;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private boolean flag;
    private boolean flag2;
    private int intValue;
    private double doubleValue;
    private Vec3d vec3d = Vec3d.ZERO;
    private Vec3d vec3d2;
    private int intValue2;
    private int intValue3 = -1;
    private boolean flag3;
    private final CooldownTimer cooldownTimer = new CooldownTimer();

    public LivingEntity currentTarget() {
        return this.currentTarget;
    }

    public static MaceAura get() {
        return Modules.get(MaceAura.class);
    }

    private void priv_bbdq(Vec3d var1, float var2) {
        if (var1 != null) {
            Vec2f vec2f = RotationMathUtil.getVecTAKSA1(var1);
            this.priv_adr(vec2f.x, vec2f.y, var2);
        }
    }

    private boolean priv_ydq(float var1, float var2) {
        Vec3d vec3dx = mc.player.getEyePos();
        Box box = this.currentTarget.getBoundingBox().expand(0.1);
        boolean flagx;
        if (!box.contains(vec3dx)) {
            flagx = box.raycast(
                    vec3dx, vec3dx.add(Vec3d.fromPolar(var2, var1).multiply((double)this.attackRange.getValue().floatValue() + 0.5))
                )
                .isPresent();
        } else {
            flagx = true;
        }

        return flagx;
    }

    private void priv_aadq() {
        this.floatValue3 = 0.0F;
        this.floatValue4 = 0.0F;
        Rotation rotation = new Rotation(mc.player.getYaw(), 90.0F);
        RotationComponent.update(rotation, 180.0F, 0.0F, 45.0F, 0.0F, 1, 19, false);
    }

    private boolean priv_cdr() {
        Vec3d vec3dx = mc.player.getEyePos();
        boolean flagx;
        if (mc.world
                .raycast(new RaycastContext(vec3dx, vec3dx.add(0.0, 3.0, 0.0), ShapeType.COLLIDER, FluidHandling.NONE, mc.player))
                .getType()
            == Type.MISS) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private Vec3d priv_edr() {
        Vec3d vec3dx = this.currentTarget.getEyePos();
        Vec3d vec3d1;
        if (this.intValue2 >= 2) {
            double d1 = Math.max(mc.player.getVelocity().length(), 0.5);
            double d2 = mc.player.getEyePos().distanceTo(vec3dx);
            double d0 = Math.min(10.0, d2 / d1);
            vec3d1 = vec3dx.add(this.vec3d.x * d0, 0.0, this.vec3d.z * d0);
        } else {
            vec3d1 = vec3dx;
        }

        return vec3d1;
    }

    private double priv_idr() {
        return mc.player != null && this.currentTarget != null ? (double)mc.player.distanceTo(this.currentTarget) : Double.MAX_VALUE;
    }

    private void priv_tdr() {
        int n2 = mc.player.getInventory().getSelectedSlot();
        int n3 = this.priv_rdr(Items.WIND_CHARGE, true);
        int n4 = n3 != -1 ? n3 : this.priv_rdr(Items.WIND_CHARGE, false);
        if (n4 != -1) {
            boolean bl = n3 == -1;
            int n5 = mc.player.playerScreenHandler.syncId;
            if (!bl) {
                if (n4 != n2) {
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(n4));
                }
            } else {
                mc.interactionManager.clickSlot(n5, n4, n2, SlotActionType.SWAP, mc.player);
            }

            InventoryUtil.sendSequencedPacket(n -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, n, this.floatValue, this.floatValue2));
            if (!bl) {
                if (n4 != n2) {
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(n2));
                }
            } else {
                mc.interactionManager.clickSlot(n5, n4, n2, SlotActionType.SWAP, mc.player);
            }
        }
    }

    private void priv_pdq() {
        this.priv_sdr();
        if (this.swapBack.getValue()) {
            this.priv_hdr();
        }

        if (this.charged() && this.priv_ddr() != -1 && !(this.priv_idr() > (double)this.launchRange.getValue().floatValue()) && this.priv_bdr()) {
            this.flag2 = true;
            this.intValue = 0;
            this.modeHj = MaceAura.Mode_hj.JUMP;
            this.priv_aadq();
            this.priv_zdr();
        } else {
            this.priv_bbdq(this.priv_edr(), 0.8F);
        }
    }

    private void priv_odq(double var1) {
        if (mc.player.isOnGround() || var1 > 0.0 || var1 == 0.0) {
            this.doubleValue = mc.player.getY();
        }

        this.currentTarget = this.priv_odr();
        if (this.currentTarget != null && !this.priv_gdq()) {
            this.priv_xdr();
            if (!this.priv_mdq()) {
                if (mc.player.isOnGround() && this.modeHj != MaceAura.Mode_hj.JUMP) {
                    this.priv_fdq();
                }

                if (!mc.player.isOnGround() && this.modeHj == MaceAura.Mode_hj.GROUND) {
                    this.modeHj = MaceAura.Mode_hj.AIR;
                }

                if (this.modeHj != MaceAura.Mode_hj.GROUND) {
                    AttackAura.stoptick = Math.max(AttackAura.stoptick, 2);
                }

                int i = this.modeHj.ordinal();
                if (i != 0) {
                    if (i != 1) {
                        if (i - 1 == 1) {
                            this.priv_ldq(var1);
                        }
                    } else {
                        this.priv_wdq(var1);
                    }
                } else {
                    this.priv_pdq();
                }
            }
        } else {
            this.priv_sdr();
            if (this.currentTarget == null) {
                this.vec3d2 = null;
            }

            if (mc.player.isOnGround()) {
                this.priv_fdq();
            }
        }
    }

    private double priv_udr(LivingEntity var1) {
        return this.priv_vdr(mc.player.getEyePos(), var1);
    }

    private void priv_adr(float var1, float var2, float var3) {
        float f = mc.player.getYaw();
        float f1 = mc.player.getPitch();
        float f2 = MathHelper.wrapDegrees(var1 - f);
        float f3 = MathHelper.clamp(var2, -90.0F, 90.0F);
        this.floatValue3 = MathHelper.lerp(0.85F, this.floatValue3, PredictRotation.towards(f2, var3, 1.2F));
        this.floatValue4 = MathHelper.lerp(0.85F, this.floatValue4, PredictRotation.towards(f3 - f1, var3, 0.8F));
        Rotation rotation = new Rotation(
            MathHelper.clamp(this.floatValue3, -Math.abs(f2), Math.abs(f2)) + f,
            MathHelper.clamp(f1 + MathHelper.clamp(this.floatValue4, -Math.abs(f3 - f1), Math.abs(f3 - f1)), -90.0F, 90.0F)
        );
        RotationComponent.update(rotation, 180.0F, 0.0F, 45.0F, 0.0F, 1, 19, false);
    }

    private boolean priv_qdr(ItemStack var1) {
        boolean flagx;
        if (mc.world
                .getRegistryManager()
                .getOrThrow(RegistryKeys.ENCHANTMENT)
                .getEntry(Enchantments.WIND_BURST.getValue())
                .map(var1xx -> EnchantmentHelper.getLevel(var1xx, var1))
                .orElse(0)
            <= 0) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private void priv_hdr() {
        if (this.flag3 && this.intValue3 != -1 && mc.player != null && mc.interactionManager != null) {
            mc.player.getInventory().setSelectedSlot(this.intValue3);
            mc.interactionManager.syncSelectedSlot();
        }

        this.flag3 = false;
        this.intValue3 = -1;
    }

    private void priv_jdr() {
        if (!mc.player.getMainHandStack().isOf(Items.MACE)) {
            int i = this.priv_ddr();
            if (i != -1 && i < 9) {
                if (!this.flag3) {
                    this.intValue3 = mc.player.getInventory().getSelectedSlot();
                }

                this.flag3 = true;
                mc.player.getInventory().setSelectedSlot(i);
                mc.interactionManager.syncSelectedSlot();
                return;
            }

            this.priv_kdr();
        }
    }

    private void priv_xdr() {
        Vec3d vec3dx = this.currentTarget.getEntityPos();
        if (this.vec3d2 == null) {
            this.vec3d = Vec3d.ZERO;
            this.intValue2 = 0;
        } else {
            Vec3d vec3d1 = vec3dx.subtract(this.vec3d2);
            this.vec3d = this.vec3d.multiply(0.6).add(vec3d1.multiply(0.4));
            int i = this.intValue2;
            if (i < 40) {
                this.intValue2++;
            }
        }

        this.vec3d2 = vec3dx;
    }

    private double priv_vdr(Vec3d var1, LivingEntity var2) {
        if (var1 != null && var2 != null) {
            Box box = var2.getBoundingBox();
            double x = MathHelper.clamp(var1.x, box.minX, box.maxX);
            double y = MathHelper.clamp(var1.y, box.minY, box.maxY);
            double z = MathHelper.clamp(var1.z, box.minZ, box.maxZ);
            return var1.distanceTo(new Vec3d(x, y, z));
        } else {
            return Double.MAX_VALUE;
        }
    }

    private boolean priv_gdq() {
        boolean flag1;
        if (mc.player.isTouchingWater() || mc.player.isInLava()) {
            flag1 = true;
        } else if (this.pauseWhileEating.getValue() && mc.player.isUsingItem()) {
            ItemStack itemstack = mc.player.getActiveItem();
            boolean flagx;
            if (!itemstack.contains(DataComponentTypes.FOOD) && !itemstack.contains(DataComponentTypes.POTION_CONTENTS)) {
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

    private void priv_kdr() {
        if (this.cooldownTimer.finished(150.0)) {
            int i = this.priv_ddr();
            if (i >= 9) {
                mc.interactionManager
                    .clickSlot(mc.player.playerScreenHandler.syncId, i, mc.player.getInventory().getSelectedSlot(), SlotActionType.SWAP, mc.player);
                this.cooldownTimer.reset();
            }
        }
    }

    private int priv_rdr(Item var1, boolean var2) {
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

            if (mc.player.getInventory().getStack(j1).isOf(var1)) {
                k1 = j1;
                break;
            }

            j1++;
        }

        return k1;
    }

    private void priv_vdq() {
        this.currentTarget = null;
        this.modeHj = MaceAura.Mode_hj.GROUND;
        this.floatValue3 = 0.0F;
        this.floatValue4 = 0.0F;
        this.flag2 = false;
        this.intValue = 0;
        this.flag3 = false;
        this.intValue3 = -1;
        this.intValue2 = 0;
        this.vec3d = Vec3d.ZERO;
        this.vec3d2 = null;
    }

    private void priv_sdr() {
        if (this.flag) {
            mc.options.jumpKey.setPressed(false);
            this.flag = false;
        }
    }

    private void priv_wdq(double var1) {
        this.intValue++;
        if (this.flag2) {
            this.priv_aadq();
        }

        if (mc.player.isOnGround()) {
            if (this.intValue > 4) {
                this.priv_sdr();
                this.priv_fdq();
            }
        } else {
            this.priv_sdr();
            if (this.flag2 && var1 > 0.0) {
                float f = this.floatValue2;
                if (f > 80.0F || f == 80.0F) {
                    this.priv_tdr();
                    this.flag2 = false;
                }
            }

            if (!this.flag2 || !(var1 > 0.0) && (var1 == 0.0 || 0.0 > var1)) {
                this.flag2 = false;
                this.modeHj = MaceAura.Mode_hj.AIR;
            }
        }
    }

    private boolean priv_mdq() {
        if (!mc.player.isOnGround() && !ArmorSwapUtil.isChestEquippedWith(Items.ELYTRA) && !mc.player.isGliding()) {
            Vec3d vec3dx = mc.player.getVelocity();
            double d0 = vec3dx.y;
            if (!(d0 > 0.0) && d0 != 0.0) {
                double d1 = this.doubleValue;
                double d2 = mc.player.getY();
                if ((d1 - d2 > 1.5 || d1 - d2 != 1.5 && !(1.5 > d1 - d2)) && this.charged()) {
                    double d3 = this.priv_udr(this.currentTarget);
                    if (!(d3 > (double)this.attackRange.getValue().floatValue())) {
                        boolean flagx;
                        if (mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(vec3dx.add(0.0, -0.08, 0.0)))) {
                            flagx = false;
                        } else {
                            flagx = true;
                        }

                        boolean flag1;
                        if (!flagx && !(this.priv_vdr(mc.player.getEyePos().add(vec3dx), this.currentTarget) > d3)) {
                            flag1 = false;
                        } else {
                            flag1 = true;
                        }

                        if (this.priv_ydq(this.floatValue, this.floatValue2) || flag1) {
                            int i = this.priv_ddr();
                            if (i != -1 && i < 9) {
                                this.priv_ndq(i);
                                if (!this.disableAfterAttack.getValue()) {
                                    this.floatValue3 *= 0.5F;
                                    this.floatValue4 *= 0.5F;
                                    this.modeHj = MaceAura.Mode_hj.AIR;
                                } else {
                                    this.setEnabled(false, true);
                                }

                                return true;
                            }

                            this.priv_kdr();
                        }
                    }
                }
            }
        }

        return false;
    }

    private void priv_ndq(int var1) {
        int i = mc.player.getInventory().getSelectedSlot();
        boolean flagx;
        if (var1 == i) {
            flagx = false;
        } else {
            flagx = true;
        }

        if (flagx) {
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(var1));
        }

        mc.interactionManager.attackEntity(mc.player, this.currentTarget);
        mc.player.swingHand(Hand.MAIN_HAND);
        if (flagx) {
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
        }
    }

    private boolean priv_bdr() {
        boolean flagx;
        if (this.autoWindCharge.getValue()
            && this.priv_rdr(Items.WIND_CHARGE, false) != -1
            && !mc.player.getItemCooldownManager().isCoolingDown(Items.WIND_CHARGE.getDefaultStack())
            && (!this.ceilingCheck.getValue() || !this.priv_cdr())) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private void priv_ldq(double var1) {
        double d0 = this.priv_udr(this.currentTarget);
        float f = this.attackRange.getValue();
        boolean flagx;
        if (!(d0 > (double)f + 3.0) && d0 != (double)f + 3.0 && (double)f + 3.0 > d0) {
            flagx = true;
        } else {
            flagx = false;
        }

        Vec3d vec3dx = this.priv_edr();
        float f1;
        if (!flagx) {
            f1 = 0.8F;
        } else {
            f1 = 1.0F;
        }

        this.priv_bbdq(vec3dx, f1);
        if (!(var1 > 0.0) && var1 != 0.0 && 0.0 > var1 && this.swapMode.is("Legit")) {
            this.priv_jdr();
        }
    }

    public boolean charged() {
        if (mc.player != null) {
            float f = mc.player.getAttackCooldownProgress(0.0F);
            float f1 = this.smashCharge.getValue();
            if (f > f1 || f == f1) {
                return true;
            }
        }

        return false;
    }

    private int priv_ddr() {
        int i = -1;
        int j = 0;

        int j1;
        while (true) {
            if (j >= 36) {
                j1 = i;
                break;
            }

            ItemStack itemstack = mc.player.getInventory().getStack(j);
            int i1;
            if (!itemstack.isOf(Items.MACE)) {
                i1 = i;
            } else {
                if (this.priv_qdr(itemstack)) {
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

    private void priv_zdr() {
        mc.options.jumpKey.setPressed(true);
        this.flag = true;
    }

    private void priv_fdq() {
        this.modeHj = MaceAura.Mode_hj.GROUND;
        this.flag2 = false;
    }

    private LivingEntity priv_odr() {
        float f = this.range.getValue();
        Object object4;
        if (!this.priv_gdr(this.currentTarget, (double)f)) {
            Iterator iterator = mc.world.getEntities().iterator();
            double d0 = Double.MAX_VALUE;
            Object object = null;

            while (iterator.hasNext()) {
                Object object1 = iterator.next();
                double d1;
                Object object2;
                if (object1 instanceof LivingEntity) {
                    if (!this.priv_gdr((LivingEntity)object1, (double)f)) {
                        d1 = d0;
                        object2 = object;
                    } else {
                        double d2 = mc.player.squaredDistanceTo((Entity)object1);
                        double d3;
                        Object object3;
                        if (!(d2 > d0)) {
                            if (d2 != d0) {
                                if (d0 > d2) {
                                    d3 = d2;
                                    object3 = object1;
                                } else {
                                    d3 = d0;
                                    object3 = object;
                                }
                            } else {
                                d3 = d0;
                                object3 = object;
                            }
                        } else {
                            d3 = d0;
                            object3 = object;
                        }

                        d1 = d3;
                        object2 = object3;
                    }
                } else {
                    d1 = d0;
                    object2 = object;
                }

                d0 = d1;
                object = object2;
            }

            object4 = object;
        } else {
            object4 = this.currentTarget;
        }

        return (LivingEntity)object4;
    }

    private boolean priv_gdr(LivingEntity var1, double var2) {
        boolean flag1;
        if (var1 == null
            || var1 == mc.player
            || !var1.isAlive()
            || var1.isRemoved()
            || var1.isSpectator()
            || var1 instanceof ArmorStandEntity
            || (double)mc.player.distanceTo(var1) > var2) {
            flag1 = false;
        } else if (var1 instanceof PlayerEntity) {
            boolean flagx;
            if (this.targets.getValue("Players") && !Client.get().friendManager().isFriend(((PlayerEntity)var1).getName().getString())) {
                flagx = true;
            } else {
                flagx = false;
            }

            flag1 = flagx;
        } else if (var1 instanceof Monster) {
            flag1 = this.targets.getValue("Hostiles");
        } else {
            boolean flag2x;
            if (var1 instanceof AnimalEntity && this.targets.getValue("Animals")) {
                flag2x = true;
            } else {
                flag2x = false;
            }

            flag1 = flag2x;
        }

        return flag1;
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (nativeModuleGate && mc.player != null && mc.world != null && mc.interactionManager != null) {
            if (AttackAura.get().isEnabled() && MaceElytraTarget.get().trackingRange() > 0.0) {
                this.priv_sdr();
                this.currentTarget = null;
                this.vec3d2 = null;
                this.priv_fdq();
            } else {
                this.priv_odq(mc.player.getVelocity().y);
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_vdq();
    }

    public Vec3d predictedTargetEye() {
        Vec3d vec3dx;
        if (this.currentTarget != null) {
            vec3dx = this.priv_edr();
        } else {
            vec3dx = null;
        }

        return vec3dx;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (nativeModuleGate && mc.player != null) {
            this.floatValue = mc.player.getYaw();
            this.floatValue2 = mc.player.getPitch();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_hdr();
        this.priv_sdr();
        this.priv_vdq();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_vdq();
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

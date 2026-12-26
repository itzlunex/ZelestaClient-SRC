package zelesta.topka.features.module.impl.combat;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.impl.render.EntityEsp;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Elytra Target",
    desc = "Chases aura on elytra",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class ElytraTarget extends Module {
    private static final double DOUBLE_VALUE = 64.0;
    private static final double DOUBLE_VALUE_2 = 72.0;
    private static final int INT_VALUE = 4;
    private static final int INT_VALUE_2 = 9;
    private static final int INT_VALUE_3 = 6;
    private static final int INT_VALUE_4 = 2;
    private static final double DOUBLE_VALUE_3 = 6.0;
    private static final double DOUBLE_VALUE_4 = 1.7;
    private static final ElytraTarget.Data_mc DATA_MC = new ElytraTarget.Data_mc(180.0F, 180.0F, 10, 120.0, true, 5, 4, 7.0, 16);
    private static final ElytraTarget.Data_mc DATA_MC_2 = new ElytraTarget.Data_mc(60.0F, 45.0F, 10, 120.0, false, 5, 4, 7.0, 12);
    private static final ElytraTarget.Data_mc DATA_MC_3 = new ElytraTarget.Data_mc(40.0F, 30.0F, 16, 100.0, false, 8, 5, 8.0, 8);
    public final ModeSetting bypass = new ModeSetting(this, "Bypass", "Vanilla", "Grim", "Matrix");
    private final BooleanSetting autoFireworks = new BooleanSetting(this, "Auto fireworks", true);
    private final BooleanSetting pauseWhileEating = new BooleanSetting(this, "Pause while eating", true);
    private final BooleanSetting autoEquipElytra = new BooleanSetting(this, "Auto equip elytra", false);
    private final BooleanSetting peekAssist = new BooleanSetting(this, "Peek assist", true);
    private final BooleanSetting onlyGroundPeek = new BooleanSetting(this, "Only ground peek", true).setVisible(this.peekAssist::getValue);
    private int intValue;
    private int intValue2;
    private int intValue3;
    private LivingEntity livingEntity;
    private ElytraTarget.Mode_kg modeKg = ElytraTarget.Mode_kg.APPROACH;
    private float floatValue;
    private float floatValue2;
    private double doubleValue;
    private Vec3d vec3d = Vec3d.ZERO;
    private int intValue4;
    private final List<Vec3d> list = new ArrayList<>(9);
    private final BufferAllocator bufferAllocator = new BufferAllocator(4096);

    public boolean steering() {
        return this.priv_bdn() != null && CombatInventory.hasElytra() && !this.priv_qdn() && (mc.player.isGliding() || this.priv_kdn());
    }

    public void track(LivingEntity var1) {
        if (this.livingEntity != var1) {
            this.livingEntity = var1;
            this.modeKg = ElytraTarget.Mode_kg.APPROACH;
            this.intValue3 = 0;
            this.list.clear();
        }

        this.priv_tdn(var1);
        this.vec3d = this.priv_cdn(var1);
        if (!this.priv_hdn(var1)) {
            this.modeKg = ElytraTarget.Mode_kg.APPROACH;
        } else {
            if (this.priv_kdn() && mc.player.isOnGround()) {
                this.modeKg = ElytraTarget.Mode_kg.CLIMB;
            }

            double d0 = mc.player.getY() - var1.getY();
            if (this.modeKg == ElytraTarget.Mode_kg.BANK && --this.intValue3 <= 0) {
                this.modeKg = ElytraTarget.Mode_kg.CLIMB;
            }

            if (this.modeKg == ElytraTarget.Mode_kg.CLIMB && d0 >= this.priv_adn().climbHeight()) {
                this.modeKg = ElytraTarget.Mode_kg.DIVE;
                this.doubleValue = Double.POSITIVE_INFINITY;
            }

            if (this.modeKg == ElytraTarget.Mode_kg.DIVE) {
                double d1 = mc.player.getEyePos().distanceTo(var1.getBoundingBox().getCenter());
                this.doubleValue = Math.min(this.doubleValue, d1);
                if (mc.player.getVelocity().y < -0.25 && (d0 < 1.25 && d1 > 3.0 || this.doubleValue < 5.0 && d1 > this.doubleValue + 1.5)) {
                    this.priv_ddn();
                }
            }
        }
    }

    public static ElytraTarget get() {
        return Modules.get(ElytraTarget.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if (this.intValue2 <= 0
            && this.priv_bdn() != null
            && !this.priv_qdn()
            && !mc.player.isGliding()
            && CombatInventory.hasElytra()
            && CombatInventory.hasRockets()
            && (!mc.player.isOnGround() || this.priv_kdn())) {
            CombatInventory.jump(var1);
            this.intValue2 = CombatInventory.glideRetryTicks(this.priv_adn().glideRetryTicks());
        }
    }

    public double trackingRange() {
        return this.priv_bbdm() && (mc.player.isGliding() || this.livingEntity != null && (!mc.player.isOnGround() || this.priv_kdn()))
            ? 64.0
            : 0.0;
    }

    public boolean ignoresLook() {
        return this.bypass.is("Vanilla");
    }

    public void onAuraAttack(LivingEntity var1) {
        if (var1 == this.livingEntity
            && this.steering()
            && this.priv_hdn(var1)
            && (this.modeKg == ElytraTarget.Mode_kg.APPROACH || this.modeKg == ElytraTarget.Mode_kg.DIVE)) {
            this.priv_ddn();
        }
    }

    public boolean keepsTarget(LivingEntity var1) {
        return this.livingEntity == var1 && this.trackingRange() > 0.0;
    }

    public Rotation rotation(Vec3d var1) {
        if (this.modeKg == ElytraTarget.Mode_kg.BANK) {
            return this.priv_jdn(new Rotation(this.floatValue2, -45.0F));
        } else if (this.modeKg == ElytraTarget.Mode_kg.CLIMB) {
            return this.priv_jdn(new Rotation(this.floatValue2 + 45.0F, -88.0F));
        } else {
            Rotation rotation = Rotation.between(mc.player.getEyePos(), var1);
            Vec3d vec3dx = mc.player.getVelocity();
            if (vec3dx.horizontalLengthSquared() >= 0.04) {
                this.floatValue = Rotation.between(Vec3d.ZERO, vec3dx).yaw;
            } else if (var1.subtract(mc.player.getEyePos()).horizontalLengthSquared() > 0.5) {
                this.floatValue = rotation.yaw;
            }

            return this.priv_jdn(rotation);
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_rdn();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        LivingEntity livingentity = this.priv_bdn();
        if (livingentity != null && livingentity == this.livingEntity && this.steering()) {
            Vec3d vec3dx = this.prediction(livingentity);
            if (vec3dx.lengthSquared() != 0.0) {
                Vec3d vec3d1 = mc.gameRenderer.getCamera().getCameraPos();
                Vec3d vec3d2 = livingentity.getLerpedPos(var1.getTickDelta()).subtract(livingentity.getEntityPos());
                Box box = livingentity.getBoundingBox().offset(vec3d2.add(vec3dx).subtract(vec3d1));
                Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
                int i = ColorUtil.getClientColor1(1);
                int[] aint = new int[]{i, i, i, i};
                EntityEsp.drawBoxFill(
                    immediate.getBuffer(EntityEsp.BOX_FILL_LAYER),
                    matrix4f,
                    box.minX,
                    box.minY,
                    box.minZ,
                    box.maxX,
                    box.maxY,
                    box.maxZ,
                    aint,
                    38
                );
                immediate.draw(EntityEsp.BOX_FILL_LAYER);
                EntityEsp.drawBoxOutline(
                    immediate.getBuffer(EntityEsp.BOX_LINE_LAYER),
                    matrix4f,
                    box.minX,
                    box.minY,
                    box.minZ,
                    box.maxX,
                    box.maxY,
                    box.maxZ,
                    aint,
                    255,
                    1000000.0,
                    0.0
                );
                immediate.draw(EntityEsp.BOX_LINE_LAYER);
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        LivingEntity livingentity = this.priv_bdn();
        if (livingentity == null) {
            this.priv_rdn();
        } else {
            if (this.intValue > 0) {
                this.intValue--;
            }

            if (this.intValue2 > 0) {
                this.intValue2--;
            }

            if (!this.priv_qdn()) {
                if (!CombatInventory.hasElytra() && this.autoEquipElytra.getValue()) {
                    int i = CombatInventory.findElytra();
                    if (i >= 0) {
                        CombatInventory.swapChest(i);
                    }
                }

                if (this.modeKg == ElytraTarget.Mode_kg.APPROACH
                    && mc.player.isOnGround()
                    && this.priv_hdn(livingentity)
                    && mc.player.squaredDistanceTo(livingentity) <= 6.25
                    && CombatInventory.hasElytra()
                    && CombatInventory.hasRockets()) {
                    this.livingEntity = livingentity;
                    this.floatValue2 = Rotation.cameraYaw() + 45.0F;
                    this.modeKg = ElytraTarget.Mode_kg.CLIMB;
                }

                if (mc.player.isGliding() && this.autoFireworks.getValue() && this.intValue <= 0) {
                    ElytraTarget.Data_mc elytratarget$data_mc = this.priv_adn();
                    Vec3d vec3dx = mc.player.getVelocity();
                    boolean flag = this.modeKg == ElytraTarget.Mode_kg.CLIMB && vec3dx.y < 0.65;
                    if ((flag || !(vec3dx.length() * 72.0 >= elytratarget$data_mc.boostBelowSpeed()))
                        && (this.modeKg != ElytraTarget.Mode_kg.APPROACH && this.modeKg != ElytraTarget.Mode_kg.DIVE || !AttackAura.get().flightStrikeNear())) {
                        boolean flag1 = elytratarget$data_mc.offhandSwap() || mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET);
                        if (CombatInventory.useRocket(flag1)) {
                            this.intValue = elytratarget$data_mc.rocketInterval();
                        }
                    }
                }
            }
        }
    }

    public Vec3d prediction(LivingEntity var1) {
        return var1 == this.livingEntity ? this.vec3d : Vec3d.ZERO;
    }

    private boolean priv_bbdm() {
        return this.isEnabled() && !(MaceElytraTarget.get().trackingRange() > 0.0) && CombatInventory.ready()
            ? CombatInventory.hasElytra() || this.autoEquipElytra.getValue() && CombatInventory.findElytra() >= 0
            : false;
    }

    private boolean priv_kdn() {
        return this.modeKg != ElytraTarget.Mode_kg.APPROACH && CombatInventory.hasRockets();
    }

    private void priv_rdn() {
        this.livingEntity = null;
        this.modeKg = ElytraTarget.Mode_kg.APPROACH;
        this.intValue = 0;
        this.intValue2 = 0;
        this.intValue3 = 0;
        this.floatValue = 0.0F;
        this.vec3d = Vec3d.ZERO;
        this.list.clear();
    }

    private boolean priv_qdn() {
        return this.pauseWhileEating.getValue() && CombatInventory.consumingItem();
    }

    private boolean priv_hdn(LivingEntity var1) {
        return this.peekAssist.getValue() && (!this.onlyGroundPeek.getValue() || !var1.isGliding());
    }

    private LivingEntity priv_bdn() {
        AttackAura attackaura = AttackAura.get();
        return attackaura.isEnabled() && this.priv_bbdm() ? AttackAura.target : null;
    }

    private ElytraTarget.Data_mc priv_adn() {
        if (this.bypass.is("Grim")) {
            return DATA_MC_2;
        } else {
            return this.bypass.is("Matrix") ? DATA_MC_3 : DATA_MC;
        }
    }

    private Vec3d priv_cdn(LivingEntity var1) {
        int i = this.list.size() - 1;
        if (i < 1) {
            return Vec3d.ZERO;
        } else {
            int j = Math.min(4, i);
            Vec3d vec3dx = this.list.get(i).subtract(this.list.get(i - j)).multiply(1.0 / (double)j);
            int k = Math.min(4, i - j);
            Vec3d vec3d1 = Vec3d.ZERO;
            if (k > 0) {
                Vec3d vec3d2 = this.list.get(i - j).subtract(this.list.get(i - j - k)).multiply(1.0 / (double)k);
                vec3d1 = vec3dx.subtract(vec3d2).multiply(2.0 / (double)(j + k));
            }

            if (!var1.isGliding()) {
                vec3dx = new Vec3d(vec3dx.x, 0.0, vec3dx.z);
                vec3d1 = new Vec3d(vec3d1.x, 0.0, vec3d1.z);
            }

            if (vec3dx.lengthSquared() < 0.01) {
                return Vec3d.ZERO;
            } else {
                double d2 = mc.player.getEyePos().distanceTo(var1.getBoundingBox().getCenter());
                double d0 = Math.min((double)this.priv_adn().leadTicks(), d2 / Math.max(1.0, mc.player.getVelocity().length()) + 2.0);
                double d1 = Math.max(1.7, vec3dx.length());
                Vec3d vec3d3 = Vec3d.ZERO;

                for (int l = 0; (double)l < d0; l++) {
                    if (l < 6) {
                        vec3dx = vec3dx.add(vec3d1);
                    }

                    if (vec3dx.length() > d1) {
                        vec3dx = vec3dx.normalize().multiply(d1);
                    }

                    vec3d3 = vec3d3.add(vec3dx.multiply(Math.min(1.0, d0 - (double)l)));
                }

                Vec3d vec3d4 = var1.getBoundingBox().getCenter();
                BlockHitResult blockhitresult = mc.world
                    .raycast(new RaycastContext(vec3d4, vec3d4.add(vec3d3), ShapeType.COLLIDER, FluidHandling.NONE, var1));
                return blockhitresult.getType() == Type.MISS ? vec3d3 : blockhitresult.getPos().subtract(vec3d4);
            }
        }
    }

    private void priv_tdn(LivingEntity var1) {
        Vec3d vec3dx = var1.getEntityPos();
        if (!this.list.isEmpty() && (mc.player.age - this.intValue4 > 1 || vec3dx.distanceTo(this.list.getLast()) > 6.0)) {
            this.list.clear();
        }

        this.intValue4 = mc.player.age;
        this.list.add(vec3dx);
        if (this.list.size() > 9) {
            this.list.removeFirst();
        }
    }

    private void priv_ddn() {
        this.modeKg = ElytraTarget.Mode_kg.BANK;
        this.floatValue2 = this.floatValue + 45.0F;
        this.intValue3 = this.priv_adn().bankTicks();
    }

    public boolean canAttack() {
        return mc.player.isGliding();
    }

    private Rotation priv_jdn(Rotation var1) {
        ElytraTarget.Data_mc elytratarget$data_mc = this.priv_adn();
        float f = MathHelper.wrapDegrees(var1.yaw - mc.player.lastYawClient);
        float f1 = var1.pitch - mc.player.lastPitchClient;
        return new Rotation(
            mc.player.lastYawClient + MathHelper.clamp(f, -elytratarget$data_mc.yawStep(), elytratarget$data_mc.yawStep()),
            mc.player.lastPitchClient + MathHelper.clamp(f1, -elytratarget$data_mc.pitchStep(), elytratarget$data_mc.pitchStep())
        );
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_rdn();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_mc(
        float yawStep,
        float pitchStep,
        int rocketInterval,
        double boostBelowSpeed,
        boolean offhandSwap,
        int glideRetryTicks,
        int bankTicks,
        double climbHeight,
        int leadTicks
    ) {
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_kg {
        APPROACH,
        BANK,
        CLIMB,
        DIVE;
    }
}

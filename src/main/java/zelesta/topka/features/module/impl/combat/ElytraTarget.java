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
    private static final double DOUBLE_VALUE_30 = 64.0;
    private static final double DOUBLE_VALUE_31 = 72.0;
    private static final int INT_VALUE_26 = 4;
    private static final int INT_VALUE_27 = 9;
    private static final int INT_VALUE_28 = 6;
    private static final int INT_VALUE_29 = 2;
    private static final double DOUBLE_VALUE_32 = 6.0;
    private static final double DOUBLE_VALUE_33 = 1.7;
    private static final ElytraTarget.Data_mc DATA_MC = new ElytraTarget.Data_mc(180.0F, 180.0F, 10, 120.0, true, 5, 4, 7.0, 16);
    private static final ElytraTarget.Data_mc DATA_MC_2 = new ElytraTarget.Data_mc(60.0F, 45.0F, 10, 120.0, false, 5, 4, 7.0, 12);
    private static final ElytraTarget.Data_mc DATA_MC_3 = new ElytraTarget.Data_mc(40.0F, 30.0F, 16, 100.0, false, 8, 5, 8.0, 8);
    public final ModeSetting bypass = new ModeSetting(this, "Bypass", "Vanilla", "Grim", "Matrix");
    private final BooleanSetting autoFireworks = new BooleanSetting(this, "Auto fireworks", true);
    private final BooleanSetting pauseWhileEating = new BooleanSetting(this, "Pause while eating", true);
    private final BooleanSetting autoEquipElytra = new BooleanSetting(this, "Auto equip elytra", false);
    private final BooleanSetting peekAssist = new BooleanSetting(this, "Peek assist", true);
    private final BooleanSetting onlyGroundPeek = new BooleanSetting(this, "Only ground peek", true).setVisible(this.peekAssist::getValue);
    private int intValue15;
    private int intValue16;
    private int intValue17;
    private LivingEntity target;
    private ElytraTarget.Mode_kg approach = ElytraTarget.Mode_kg.APPROACH;
    private float yaw3;
    private float yaw4;
    private double positiveInfinity;
    private Vec3d zero = Vec3d.ZERO;
    private int age;
    private final List<Vec3d> list2 = new ArrayList<>(9);
    private final BufferAllocator bufferAllocator3 = new BufferAllocator(4096);

    public boolean steering() {
        return this.currentTarget() != null && CombatInventory.hasElytra() && !this.isPausedForEating() && (mc.player.isGliding() || this.isPursuing());
    }

    public void track(LivingEntity target) {
        if (this.target != target) {
            this.target = target;
            this.approach = ElytraTarget.Mode_kg.APPROACH;
            this.intValue17 = 0;
            this.list2.clear();
        }

        this.recordTargetPosition(target);
        this.zero = this.predictAim(target);
        if (!this.shouldPeek(target)) {
            this.approach = ElytraTarget.Mode_kg.APPROACH;
        } else {
            if (this.isPursuing() && mc.player.isOnGround()) {
                this.approach = ElytraTarget.Mode_kg.CLIMB;
            }

            double deltaY = mc.player.getY() - target.getY();
            if (this.approach == ElytraTarget.Mode_kg.BANK && --this.intValue17 <= 0) {
                this.approach = ElytraTarget.Mode_kg.CLIMB;
            }

            if (this.approach == ElytraTarget.Mode_kg.CLIMB && deltaY >= this.activeProfile().climbHeight()) {
                this.approach = ElytraTarget.Mode_kg.DIVE;
                this.positiveInfinity = Double.POSITIVE_INFINITY;
            }

            if (this.approach == ElytraTarget.Mode_kg.DIVE) {
                double distance = mc.player.getEyePos().distanceTo(target.getBoundingBox().getCenter());
                this.positiveInfinity = Math.min(this.positiveInfinity, distance);
                if (mc.player.getVelocity().y < -0.25 && (deltaY < 1.25 && distance > 3.0 || this.positiveInfinity < 5.0 && distance > this.positiveInfinity + 1.5)) {
                    this.startBanking();
                }
            }
        }
    }

    public static ElytraTarget get() {
        return Modules.get(ElytraTarget.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (this.intValue16 <= 0
            && this.currentTarget() != null
            && !this.isPausedForEating()
            && !mc.player.isGliding()
            && CombatInventory.hasElytra()
            && CombatInventory.hasRockets()
            && (!mc.player.isOnGround() || this.isPursuing())) {
            CombatInventory.jump(moveInputEvent);
            this.intValue16 = CombatInventory.glideRetryTicks(this.activeProfile().glideRetryTicks());
        }
    }

    public double trackingRange() {
        return this.canFly() && (mc.player.isGliding() || this.target != null && (!mc.player.isOnGround() || this.isPursuing()))
            ? 64.0
            : 0.0;
    }

    public boolean ignoresLook() {
        return this.bypass.is("Vanilla");
    }

    public void onAuraAttack(LivingEntity target) {
        if (target == this.target
            && this.steering()
            && this.shouldPeek(target)
            && (this.approach == ElytraTarget.Mode_kg.APPROACH || this.approach == ElytraTarget.Mode_kg.DIVE)) {
            this.startBanking();
        }
    }

    public boolean keepsTarget(LivingEntity target) {
        return this.target == target && this.trackingRange() > 0.0;
    }

    public Rotation rotation(Vec3d center) {
        if (this.approach == ElytraTarget.Mode_kg.BANK) {
            return this.limitRotation(new Rotation(this.yaw4, -45.0F));
        } else if (this.approach == ElytraTarget.Mode_kg.CLIMB) {
            return this.limitRotation(new Rotation(this.yaw4 + 45.0F, -88.0F));
        } else {
            Rotation rotation = Rotation.between(mc.player.getEyePos(), center);
            Vec3d velocity = mc.player.getVelocity();
            if (velocity.horizontalLengthSquared() >= 0.04) {
                this.yaw3 = Rotation.between(Vec3d.ZERO, velocity).yaw;
            } else if (center.subtract(mc.player.getEyePos()).horizontalLengthSquared() > 0.5) {
                this.yaw3 = rotation.yaw;
            }

            return this.limitRotation(rotation);
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        LivingEntity currentTarget = this.currentTarget();
        if (currentTarget != null && currentTarget == this.target && this.steering()) {
            Vec3d vec = this.prediction(currentTarget);
            if (vec.lengthSquared() != 0.0) {
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                Vec3d vec2 = currentTarget.getLerpedPos(renderEvent.getTickDelta()).subtract(currentTarget.getEntityPos());
                Box box = currentTarget.getBoundingBox().offset(vec2.add(vec).subtract(cameraPos));
                Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator3);
                Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
                int clientColor1 = ColorUtil.getClientColor1(1);
                int[] colors = new int[]{clientColor1, clientColor1, clientColor1, clientColor1};
                EntityEsp.drawBoxFill(
                    consumers.getBuffer(EntityEsp.BOX_FILL_LAYER),
                    positionMatrix,
                    box.minX,
                    box.minY,
                    box.minZ,
                    box.maxX,
                    box.maxY,
                    box.maxZ,
                    colors,
                    38
                );
                consumers.draw(EntityEsp.BOX_FILL_LAYER);
                EntityEsp.drawBoxOutline(
                    consumers.getBuffer(EntityEsp.BOX_LINE_LAYER),
                    positionMatrix,
                    box.minX,
                    box.minY,
                    box.minZ,
                    box.maxX,
                    box.maxY,
                    box.maxZ,
                    colors,
                    255,
                    1000000.0,
                    0.0
                );
                consumers.draw(EntityEsp.BOX_LINE_LAYER);
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        LivingEntity target = this.currentTarget();
        if (target == null) {
            this.resetState();
        } else {
            if (this.intValue15 > 0) {
                this.intValue15--;
            }

            if (this.intValue16 > 0) {
                this.intValue16--;
            }

            if (!this.isPausedForEating()) {
                if (!CombatInventory.hasElytra() && this.autoEquipElytra.getValue()) {
                    int elytra = CombatInventory.findElytra();
                    if (elytra >= 0) {
                        CombatInventory.swapChest(elytra);
                    }
                }

                if (this.approach == ElytraTarget.Mode_kg.APPROACH
                    && mc.player.isOnGround()
                    && this.shouldPeek(target)
                    && mc.player.squaredDistanceTo(target) <= 6.25
                    && CombatInventory.hasElytra()
                    && CombatInventory.hasRockets()) {
                    this.target = target;
                    this.yaw4 = Rotation.cameraYaw() + 45.0F;
                    this.approach = ElytraTarget.Mode_kg.CLIMB;
                }

                if (mc.player.isGliding() && this.autoFireworks.getValue() && this.intValue15 <= 0) {
                    ElytraTarget.Data_mc activeProfile = this.activeProfile();
                    Vec3d velocity = mc.player.getVelocity();
                    boolean flag = this.approach == ElytraTarget.Mode_kg.CLIMB && velocity.y < 0.65;
                    if ((flag || !(velocity.length() * 72.0 >= activeProfile.boostBelowSpeed()))
                        && (this.approach != ElytraTarget.Mode_kg.APPROACH && this.approach != ElytraTarget.Mode_kg.DIVE || !AttackAura.get().flightStrikeNear())) {
                        boolean offhandFirework = activeProfile.offhandSwap() || mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET);
                        if (CombatInventory.useRocket(offhandFirework)) {
                            this.intValue15 = activeProfile.rocketInterval();
                        }
                    }
                }
            }
        }
    }

    public Vec3d prediction(LivingEntity target) {
        return target == this.target ? this.zero : Vec3d.ZERO;
    }

    private boolean canFly() {
        return this.isEnabled() && !(MaceElytraTarget.get().trackingRange() > 0.0) && CombatInventory.ready()
            ? CombatInventory.hasElytra() || this.autoEquipElytra.getValue() && CombatInventory.findElytra() >= 0
            : false;
    }

    private boolean isPursuing() {
        return this.approach != ElytraTarget.Mode_kg.APPROACH && CombatInventory.hasRockets();
    }

    private void resetState() {
        this.target = null;
        this.approach = ElytraTarget.Mode_kg.APPROACH;
        this.intValue15 = 0;
        this.intValue16 = 0;
        this.intValue17 = 0;
        this.yaw3 = 0.0F;
        this.zero = Vec3d.ZERO;
        this.list2.clear();
    }

    private boolean isPausedForEating() {
        return this.pauseWhileEating.getValue() && CombatInventory.consumingItem();
    }

    private boolean shouldPeek(LivingEntity living) {
        return this.peekAssist.getValue() && (!this.onlyGroundPeek.getValue() || !living.isGliding());
    }

    private LivingEntity currentTarget() {
        AttackAura attackAura = AttackAura.get();
        return attackAura.isEnabled() && this.canFly() ? AttackAura.target : null;
    }

    private ElytraTarget.Data_mc activeProfile() {
        if (this.bypass.is("Grim")) {
            return DATA_MC_2;
        } else {
            return this.bypass.is("Matrix") ? DATA_MC_3 : DATA_MC;
        }
    }

    private Vec3d predictAim(LivingEntity target) {
        int i = this.list2.size() - 1;
        if (i < 1) {
            return Vec3d.ZERO;
        } else {
            int j = Math.min(4, i);
            Vec3d vec = this.list2.get(i).subtract(this.list2.get(i - j)).multiply(1.0 / (double)j);
            int k = Math.min(4, i - j);
            Vec3d zero = Vec3d.ZERO;
            if (k > 0) {
                Vec3d vec2 = this.list2.get(i - j).subtract(this.list2.get(i - j - k)).multiply(1.0 / (double)k);
                zero = vec.subtract(vec2).multiply(2.0 / (double)(j + k));
            }

            if (!target.isGliding()) {
                vec = new Vec3d(vec.x, 0.0, vec.z);
                zero = new Vec3d(zero.x, 0.0, zero.z);
            }

            if (vec.lengthSquared() < 0.01) {
                return Vec3d.ZERO;
            } else {
                double distance = mc.player.getEyePos().distanceTo(target.getBoundingBox().getCenter());
                double d0 = Math.min((double)this.activeProfile().leadTicks(), distance / Math.max(1.0, mc.player.getVelocity().length()) + 2.0);
                double length = Math.max(1.7, vec.length());
                Vec3d zero2 = Vec3d.ZERO;

                for (int l = 0; (double)l < d0; l++) {
                    if (l < 6) {
                        vec = vec.add(zero);
                    }

                    if (vec.length() > length) {
                        vec = vec.normalize().multiply(length);
                    }

                    zero2 = zero2.add(vec.multiply(Math.min(1.0, d0 - (double)l)));
                }

                Vec3d center = target.getBoundingBox().getCenter();
                BlockHitResult hit = mc.world
                    .raycast(new RaycastContext(center, center.add(zero2), ShapeType.COLLIDER, FluidHandling.NONE, target));
                return hit.getType() == Type.MISS ? zero2 : hit.getPos().subtract(center);
            }
        }
    }

    private void recordTargetPosition(LivingEntity target) {
        Vec3d entityPos = target.getEntityPos();
        if (!this.list2.isEmpty() && (mc.player.age - this.age > 1 || entityPos.distanceTo(this.list2.getLast()) > 6.0)) {
            this.list2.clear();
        }

        this.age = mc.player.age;
        this.list2.add(entityPos);
        if (this.list2.size() > 9) {
            this.list2.removeFirst();
        }
    }

    private void startBanking() {
        this.approach = ElytraTarget.Mode_kg.BANK;
        this.yaw4 = this.yaw3 + 45.0F;
        this.intValue17 = this.activeProfile().bankTicks();
    }

    public boolean canAttack() {
        return mc.player.isGliding();
    }

    private Rotation limitRotation(Rotation rotation) {
        ElytraTarget.Data_mc activeProfile = this.activeProfile();
        float f = MathHelper.wrapDegrees(rotation.yaw - mc.player.lastYawClient);
        float f1 = rotation.pitch - mc.player.lastPitchClient;
        return new Rotation(
            mc.player.lastYawClient + MathHelper.clamp(f, -activeProfile.yawStep(), activeProfile.yawStep()),
            mc.player.lastPitchClient + MathHelper.clamp(f1, -activeProfile.pitchStep(), activeProfile.pitchStep())
        );
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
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

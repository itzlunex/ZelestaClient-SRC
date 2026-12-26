package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.movement.Speed;
import zelesta.topka.features.module.impl.render.EntityEsp;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "Target Strafe",
    desc = "Orbits aura target",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class TargetStrafe extends Module {
    public final ModeSetting style = new ModeSetting(this, "Style", "Basic", "Strafe", "Circle", "Grim", "Matrix", "HvH");
    public final NumberSetting flipDelay = new NumberSetting(this, "Flip delay", 3.0F, 1.0F, 8.0F, 0.5F).setVisible(() -> this.style.is("Strafe"));
    public final BooleanSetting flipOnHit = new BooleanSetting(this, "Flip on hit", true).setVisible(() -> this.style.is("Strafe"));
    public final NumberSetting radius = new NumberSetting(this, "Radius", 1.0F, 0.0F, 3.0F, 0.1F).setVisible(() -> this.style.is("Circle"));
    public final BooleanSetting circleJump = new BooleanSetting(this, "Auto jump", true).setVisible(() -> this.style.is("Circle"));
    public final BooleanSetting showCircle = new BooleanSetting(this, "Show circle", true).setVisible(() -> this.style.is("Circle"));
    public final ModeSetting walkPoint = new ModeSetting(this, "Walk point", "Cube", "Center", "Circle").setVisible(() -> this.style.is("Grim"));
    public final NumberSetting grimRadius = new NumberSetting(this, "Walk radius", 0.87F, 0.1F, 1.5F, 0.01F).setVisible(() -> this.style.is("Grim"));
    public final NumberSetting matrixRadius = new NumberSetting(this, "Orbit radius", 2.5F, 0.1F, 7.0F, 0.1F).setVisible(() -> this.style.is("Matrix"));
    public final ModeSetting typeMatrix = new ModeSetting(this, "Matrix point", "Circle", "Cube").setVisible(() -> this.style.is("Matrix"));
    public final NumberSetting matrixSpeed = new NumberSetting(this, "Orbit speed", 0.3F, 0.1F, 1.0F, 0.01F).setVisible(() -> this.style.is("Matrix"));
    public final MultiModeSetting options = new MultiModeSetting(
        this,
        "Options",
        new BooleanSetting("Auto jump", true),
        new BooleanSetting("Only while pressing", false),
        new BooleanSetting("Front", false),
        new BooleanSetting("Direction mode", false)
    );
    public final ModeSetting directionMode = new ModeSetting(this, "Direction", "Clockwise", "Counter Clockwise", "Random")
        .setVisible(() -> this.options.getValue("Direction mode"));
    private int strafe = 1;
    private int intValue31;
    private boolean flag42;
    private long lastTime12;
    private int intValue32;
    private double angle = Double.NaN;
    private int hitCount;
    private final BufferAllocator bufferAllocator5 = new BufferAllocator(16384);

    public static TargetStrafe get() {
        return Modules.get(TargetStrafe.class);
    }

    @Subscribe(
        priority = 250
    )
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (mc.player == null || mc.world == null || !this.ownsMovement()) {
            this.intValue31 = 0;
            this.angle = Double.NaN;
        } else if (!moveInputEvent.isFixed()) {
            if (this.usesStrafeInput()) {
                if (this.holdsForwardAndJump()) {
                    moveInputEvent.setForward(1.0F);
                    if (this.style.is("HvH")) {
                        moveInputEvent.setStrafe(0.0F);
                    }

                    PlayerInput input = moveInputEvent.getInput();
                    moveInputEvent.setInput(
                        new PlayerInput(
                            input.forward(),
                            input.backward(),
                            input.left(),
                            input.right(),
                            true,
                            input.sneak(),
                            !AttackAura.get().isSprintPaused()
                        )
                    );
                    moveInputEvent.setJumpManaged(true);
                    this.remapForGrim(moveInputEvent);
                    moveInputEvent.setFixed(true);
                }
            } else if (this.style.is("Circle")) {
                this.tickBasicStrafe(moveInputEvent);
            } else {
                moveInputEvent.setFixed(true);
                if (this.style.is("Grim")) {
                    this.tickPositionStrafe(moveInputEvent);
                } else if (this.style.is("Matrix")) {
                    if (mc.player.isOnGround() && (this.options.getValue("Auto jump") || this.shouldJumpNow())) {
                        this.forceJump(moveInputEvent);
                    }
                } else {
                    int hitCount = AttackAura.get().hitCount;
                    if (moveInputEvent.getStrafe() != 0.0F) {
                        this.strafe = moveInputEvent.getStrafe() > 0.0F ? 1 : -1;
                        this.intValue31 = 0;
                    } else if (mc.player.horizontalCollision
                        || ++this.intValue31 >= this.flipDelay.getValue().intValue() * 20
                        || this.flipOnHit.getValue() && hitCount != this.hitCount) {
                        this.strafe = -this.strafe;
                        this.intValue31 = 0;
                    }

                    this.hitCount = hitCount;
                    moveInputEvent.setForward(1.0F);
                    moveInputEvent.setStrafe((float)this.strafe);
                    this.remapForGrim(moveInputEvent);
                    if (this.shouldJumpNow()) {
                        this.forceJump(moveInputEvent);
                    }
                }
            }
        }
    }

    private void remapForGrim(MoveInputEvent moveInputEvent) {
        AttackAura attackAura = AttackAura.get();
        if (attackAura.usesGrimSilent()) {
            MovementUtil.remapMovement(moveInputEvent, mc.player.getYaw(), attackAura.centerYaw());
        }
    }

    private void boostTowards(Vec3d entityPos, double x, double z) {
        double deltaX = x - entityPos.x;
        double deltaZ = z - entityPos.z;
        double length = Math.hypot(deltaX, deltaZ);
        if (!(length < 0.01)) {
            float f = (float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F;
            double matrixSpeed = (double)this.matrixSpeed.getValue().floatValue();
            mc.player
                .setVelocity(-Math.sin(Math.toRadians((double)f)) * matrixSpeed, mc.player.getVelocity().y, Math.cos(Math.toRadians((double)f)) * matrixSpeed);
        }
    }

    private void moveTowards(MoveInputEvent moveInputEvent, double x, double z) {
        float f = (float)Math.toDegrees(Math.atan2(z, x)) - 90.0F;
        MovementUtil.setMovementYaw(moveInputEvent, mc.player.getYaw(), f);
    }

    private void forceJump(MoveInputEvent moveInputEvent) {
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

        moveInputEvent.setJumpManaged(true);
    }

    private boolean isMovementAllowed() {
        return !this.options.getValue("Only while pressing")
            ? true
            : mc.options.forwardKey.isPressed()
                || mc.options.backKey.isPressed()
                || mc.options.leftKey.isPressed()
                || mc.options.rightKey.isPressed();
    }

    private void tickBasicStrafe(MoveInputEvent moveInputEvent) {
        LivingEntity target = AttackAura.target;
        if (mc.player.horizontalCollision) {
            this.toggleDirection();
        } else if (System.currentTimeMillis() - this.lastTime12 > 2600L && Math.random() < 0.01) {
            this.toggleDirection();
        }

        float radius = this.radius.getValue();
        if (!(radius <= 0.0F) && (moveInputEvent.getForward() != 0.0F || moveInputEvent.getStrafe() != 0.0F)) {
            Vec3d vec = mc.player.getEyePos().subtract(target.getEyePos());
            double length = Math.hypot(vec.x, vec.z);
            if (!(length < 0.001)) {
                float angle = (float)Math.toDegrees(Math.atan2(-vec.x, vec.z));
                double clamped = MathHelper.clamp((length - (double)radius) * 12.0, -35.0, 35.0);
                float f2 = angle + (this.flag42 ? 1.0F : -1.0F) * (90.0F + (float)clamped);
                MovementUtil.setMovementYaw(moveInputEvent, mc.player.getYaw(), f2);
                moveInputEvent.setFixed(true);
                if (this.circleJump.getValue() && mc.player.isOnGround()) {
                    this.forceJump(moveInputEvent);
                }
            }
        }
    }

    private void resetState() {
        this.strafe = 1;
        this.intValue31 = 0;
        this.flag42 = false;
        this.intValue32 = 0;
        this.angle = Double.NaN;
        this.hitCount = 0;
    }

    private boolean usesStrafeInput() {
        return this.style.is("Basic") || this.style.is("HvH");
    }

    private void tickPositionStrafe(MoveInputEvent moveInputEvent) {
        LivingEntity target = AttackAura.target;
        Vec3d entityPos = mc.player.getEntityPos();
        Vec3d vec = target.getEntityPos().add(AttackAura.get().targetMotion);
        float grimRadius = this.grimRadius.getValue();
        if (mc.player.horizontalCollision && System.currentTimeMillis() - this.lastTime12 > 500L) {
            this.toggleDirection();
        }

        int strafeDirection = this.strafeDirection();
        Vec3d vec2;
        if (this.options.getValue("Front")) {
            float headYaw = target.getHeadYaw();
            vec2 = new Vec3d(
                vec.x - Math.sin(Math.toRadians((double)headYaw)) * (double)grimRadius * (double)strafeDirection,
                entityPos.y,
                vec.z + Math.cos(Math.toRadians((double)headYaw)) * (double)grimRadius * (double)strafeDirection
            );
        } else if (this.walkPoint.is("Cube")) {
            double grimRadius2 = (double)grimRadius;
            Vec3d[] vecs = new Vec3d[]{
                new Vec3d(vec.x + grimRadius2, entityPos.y, vec.z + grimRadius2),
                new Vec3d(vec.x - grimRadius2, entityPos.y, vec.z + grimRadius2),
                new Vec3d(vec.x - grimRadius2, entityPos.y, vec.z - grimRadius2),
                new Vec3d(vec.x + grimRadius2, entityPos.y, vec.z - grimRadius2)
            };
            if (entityPos.squaredDistanceTo(vecs[this.intValue32]) < 0.25) {
                this.intValue32 = (this.intValue32 + (strafeDirection > 0 ? 1 : 3)) % 4;
            }

            vec2 = vecs[this.intValue32];
        } else if (this.walkPoint.is("Circle")) {
            double d1 = Math.atan2(entityPos.z - vec.z, entityPos.x - vec.x) + (double)strafeDirection * Math.toRadians(40.0);
            vec2 = new Vec3d(vec.x + Math.cos(d1) * (double)grimRadius, entityPos.y, vec.z + Math.sin(d1) * (double)grimRadius);
        } else {
            vec2 = new Vec3d(vec.x, entityPos.y, vec.z);
        }

        Vec3d vec3 = vec2.subtract(entityPos);
        if (Math.hypot(vec3.x, vec3.z) < 0.05) {
            moveInputEvent.setForward(0.0F);
            moveInputEvent.setStrafe(0.0F);
        } else {
            this.moveTowards(moveInputEvent, vec3.x, vec3.z);
        }

        if (this.options.getValue("Auto jump") && this.shouldJumpNow()) {
            this.forceJump(moveInputEvent);
        }
    }

    private boolean shouldJumpNow() {
        return mc.player.isOnGround() && AttackAura.get().ticksUntilCharged() <= AttackAura.jumpCritTicks();
    }

    private void toggleDirection() {
        this.flag42 = !this.flag42;
        this.lastTime12 = System.currentTimeMillis();
    }

    public boolean holdsForwardAndJump() {
        return this.ownsMovement()
            && this.usesStrafeInput()
            && mc.player != null
            && !mc.player.hasVehicle()
            && !mc.player.getAbilities().flying
            && !mc.player.isGliding();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    public boolean ownsMovement() {
        return this.isEnabled() && AttackAura.target != null && AttackAura.get().isEnabled() && !Speed.isTPAuraActive() && this.isMovementAllowed();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && this.style.is("Matrix")) {
            LivingEntity target = AttackAura.target;
            if (target != null && this.ownsMovement()) {
                float matrixRadius = this.matrixRadius.getValue();
                Vec3d entityPos = mc.player.getEntityPos();
                Vec3d entityPos2 = target.getEntityPos();
                if (this.options.getValue("Front")) {
                    float headYaw = target.getHeadYaw();
                    Vec3d vec = new Vec3d(
                        entityPos2.x - Math.sin(Math.toRadians((double)headYaw)) * (double)matrixRadius * (double)this.strafeDirection(),
                        entityPos.y,
                        entityPos2.z + Math.cos(Math.toRadians((double)headYaw)) * (double)matrixRadius * (double)this.strafeDirection()
                    );
                    this.boostTowards(entityPos, vec.x, vec.z);
                } else if (this.typeMatrix.is("Cube")) {
                    double matrixRadius2 = (double)matrixRadius;
                    Vec3d[] vecs = new Vec3d[]{
                        new Vec3d(entityPos2.x - matrixRadius2, entityPos.y, entityPos2.z - matrixRadius2),
                        new Vec3d(entityPos2.x - matrixRadius2, entityPos.y, entityPos2.z + matrixRadius2),
                        new Vec3d(entityPos2.x + matrixRadius2, entityPos.y, entityPos2.z + matrixRadius2),
                        new Vec3d(entityPos2.x + matrixRadius2, entityPos.y, entityPos2.z - matrixRadius2)
                    };
                    if (entityPos.squaredDistanceTo(vecs[this.intValue32]) < 0.25) {
                        this.intValue32 = (this.intValue32 + (this.strafeDirection() > 0 ? 1 : 3)) % 4;
                    }

                    Vec3d vec = vecs[this.intValue32];
                    this.boostTowards(entityPos, vec.x, vec.z);
                } else {
                    if (Double.isNaN(this.angle)) {
                        this.angle = Math.atan2(entityPos.z - entityPos2.z, entityPos.x - entityPos2.x);
                    }

                    this.angle = this.angle
                        + (double)((float)this.strafeDirection() * this.matrixSpeed.getValue()) / Math.max(entityPos.distanceTo(entityPos2), (double)matrixRadius);
                    this.boostTowards(entityPos, entityPos2.x + (double)matrixRadius * Math.cos(this.angle), entityPos2.z + (double)matrixRadius * Math.sin(this.angle));
                }
            } else {
                this.angle = Double.NaN;
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        boolean flagx = this.showCircle.getValue() && this.style.is("Circle");
        boolean flag1 = this.style.is("Matrix") && mc.player != null && !Double.isNaN(this.angle);
        if ((flagx || flag1) && mc.player != null && AttackAura.target != null) {
            LivingEntity target = AttackAura.target;
            float f = flagx ? this.radius.getValue() : this.matrixRadius.getValue();
            if (!(f <= 0.0F)) {
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                Vec3d vec = target.getEntityPos().add(target.getVelocity().multiply((double)renderEvent.getTickDelta()));
                Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
                Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator5);
                VertexConsumer buffer = consumers.getBuffer(EntityEsp.BOX_LINE_LAYER);
                float deltaX = (float)(vec.x - cameraPos.x);
                float y2 = (float)(vec.y - cameraPos.y + 0.05);
                float deltaZ = (float)(vec.z - cameraPos.z);

                for (int j = 0; j < 40; j++) {
                    double d0 = (double)j * Math.PI * 2.0 / 40.0;
                    double d1 = (double)(j + 1) * Math.PI * 2.0 / 40.0;
                    float x1 = deltaX + (float)(Math.cos(d0) * (double)f);
                    float z1 = deltaZ + (float)(Math.sin(d0) * (double)f);
                    float x2 = deltaX + (float)(Math.cos(d1) * (double)f);
                    float z2 = deltaZ + (float)(Math.sin(d1) * (double)f);
                    EntityEsp.drawDashedLineSegment(
                        buffer,
                        positionMatrix,
                        (double)x1,
                        (double)y2,
                        (double)z1,
                        (double)x2,
                        (double)y2,
                        (double)z2,
                        -592157441,
                        -592157441,
                        1000000.0,
                        0.0
                    );
                }

                consumers.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
        this.bufferAllocator5.clear();
    }

    private int strafeDirection() {
        if (this.options.getValue("Direction mode") && this.directionMode.is("Random")) {
            return System.currentTimeMillis() / 3000L % 2L == 0L ? 1 : -1;
        } else if (this.options.getValue("Direction mode")) {
            return this.directionMode.is("Counter Clockwise") ? -1 : 1;
        } else {
            return this.flag42 ? -1 : 1;
        }
    }
}

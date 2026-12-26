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
    private int intValue = 1;
    private int intValue2;
    private boolean flag;
    private long longValue;
    private int intValue3;
    private double doubleValue = Double.NaN;
    private int intValue4;
    private final BufferAllocator bufferAllocator = new BufferAllocator(16384);

    public static TargetStrafe get() {
        return Modules.get(TargetStrafe.class);
    }

    @Subscribe(
        priority = 250
    )
    public void onMoveInput(MoveInputEvent var1) {
        if (mc.player == null || mc.world == null || !this.ownsMovement()) {
            this.intValue2 = 0;
            this.doubleValue = Double.NaN;
        } else if (!var1.isFixed()) {
            if (this.priv_udz()) {
                if (this.holdsForwardAndJump()) {
                    var1.setForward(1.0F);
                    if (this.style.is("HvH")) {
                        var1.setStrafe(0.0F);
                    }

                    PlayerInput playerinput = var1.getInput();
                    var1.setInput(
                        new PlayerInput(
                            playerinput.forward(),
                            playerinput.backward(),
                            playerinput.left(),
                            playerinput.right(),
                            true,
                            playerinput.sneak(),
                            !AttackAura.get().isSprintPaused()
                        )
                    );
                    var1.setJumpManaged(true);
                    this.priv_fdz(var1);
                    var1.setFixed(true);
                }
            } else if (this.style.is("Circle")) {
                this.priv_ldz(var1);
            } else {
                var1.setFixed(true);
                if (this.style.is("Grim")) {
                    this.priv_gdz(var1);
                } else if (this.style.is("Matrix")) {
                    if (mc.player.isOnGround() && (this.options.getValue("Auto jump") || this.priv_ndz())) {
                        this.priv_ydz(var1);
                    }
                } else {
                    int i = AttackAura.get().hitCount;
                    if (var1.getStrafe() != 0.0F) {
                        this.intValue = var1.getStrafe() > 0.0F ? 1 : -1;
                        this.intValue2 = 0;
                    } else if (mc.player.horizontalCollision
                        || ++this.intValue2 >= this.flipDelay.getValue().intValue() * 20
                        || this.flipOnHit.getValue() && i != this.intValue4) {
                        this.intValue = -this.intValue;
                        this.intValue2 = 0;
                    }

                    this.intValue4 = i;
                    var1.setForward(1.0F);
                    var1.setStrafe((float)this.intValue);
                    this.priv_fdz(var1);
                    if (this.priv_ndz()) {
                        this.priv_ydz(var1);
                    }
                }
            }
        }
    }

    private void priv_fdz(MoveInputEvent var1) {
        AttackAura attackaura = AttackAura.get();
        if (attackaura.usesGrimSilent()) {
            MovementUtil.remapMovement(var1, mc.player.getYaw(), attackaura.centerYaw());
        }
    }

    private void priv_wdz(Vec3d var1, double var2, double var4) {
        double d0 = var2 - var1.x;
        double d1 = var4 - var1.z;
        double d2 = Math.hypot(d0, d1);
        if (!(d2 < 0.01)) {
            float f = (float)Math.toDegrees(Math.atan2(d1, d0)) - 90.0F;
            double d3 = (double)this.matrixSpeed.getValue().floatValue();
            mc.player
                .setVelocity(-Math.sin(Math.toRadians((double)f)) * d3, mc.player.getVelocity().y, Math.cos(Math.toRadians((double)f)) * d3);
        }
    }

    private void priv_pdz(MoveInputEvent var1, double var2, double var4) {
        float f = (float)Math.toDegrees(Math.atan2(var4, var2)) - 90.0F;
        MovementUtil.setMovementYaw(var1, mc.player.getYaw(), f);
    }

    private void priv_ydz(MoveInputEvent var1) {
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

        var1.setJumpManaged(true);
    }

    private boolean priv_vdz() {
        return !this.options.getValue("Only while pressing")
            ? true
            : mc.options.forwardKey.isPressed()
                || mc.options.backKey.isPressed()
                || mc.options.leftKey.isPressed()
                || mc.options.rightKey.isPressed();
    }

    private void priv_ldz(MoveInputEvent var1) {
        LivingEntity livingentity = AttackAura.target;
        if (mc.player.horizontalCollision) {
            this.priv_mdz();
        } else if (System.currentTimeMillis() - this.longValue > 2600L && Math.random() < 0.01) {
            this.priv_mdz();
        }

        float f = this.radius.getValue();
        if (!(f <= 0.0F) && (var1.getForward() != 0.0F || var1.getStrafe() != 0.0F)) {
            Vec3d vec3d = mc.player.getEyePos().subtract(livingentity.getEyePos());
            double d0 = Math.hypot(vec3d.x, vec3d.z);
            if (!(d0 < 0.001)) {
                float f1 = (float)Math.toDegrees(Math.atan2(-vec3d.x, vec3d.z));
                double d1 = MathHelper.clamp((d0 - (double)f) * 12.0, -35.0, 35.0);
                float f2 = f1 + (this.flag ? 1.0F : -1.0F) * (90.0F + (float)d1);
                MovementUtil.setMovementYaw(var1, mc.player.getYaw(), f2);
                var1.setFixed(true);
                if (this.circleJump.getValue() && mc.player.isOnGround()) {
                    this.priv_ydz(var1);
                }
            }
        }
    }

    private void priv_idz() {
        this.intValue = 1;
        this.intValue2 = 0;
        this.flag = false;
        this.intValue3 = 0;
        this.doubleValue = Double.NaN;
        this.intValue4 = 0;
    }

    private boolean priv_udz() {
        return this.style.is("Basic") || this.style.is("HvH");
    }

    private void priv_gdz(MoveInputEvent var1) {
        LivingEntity livingentity = AttackAura.target;
        Vec3d vec3d = mc.player.getEntityPos();
        Vec3d vec3d1 = livingentity.getEntityPos().add(AttackAura.get().targetMotion);
        float f = this.grimRadius.getValue();
        if (mc.player.horizontalCollision && System.currentTimeMillis() - this.longValue > 500L) {
            this.priv_mdz();
        }

        int i = this.priv_odz();
        Vec3d vec3d2;
        if (this.options.getValue("Front")) {
            float f1 = livingentity.getHeadYaw();
            vec3d2 = new Vec3d(
                vec3d1.x - Math.sin(Math.toRadians((double)f1)) * (double)f * (double)i,
                vec3d.y,
                vec3d1.z + Math.cos(Math.toRadians((double)f1)) * (double)f * (double)i
            );
        } else if (this.walkPoint.is("Cube")) {
            double d0 = (double)f;
            Vec3d[] avec3d = new Vec3d[]{
                new Vec3d(vec3d1.x + d0, vec3d.y, vec3d1.z + d0),
                new Vec3d(vec3d1.x - d0, vec3d.y, vec3d1.z + d0),
                new Vec3d(vec3d1.x - d0, vec3d.y, vec3d1.z - d0),
                new Vec3d(vec3d1.x + d0, vec3d.y, vec3d1.z - d0)
            };
            if (vec3d.squaredDistanceTo(avec3d[this.intValue3]) < 0.25) {
                this.intValue3 = (this.intValue3 + (i > 0 ? 1 : 3)) % 4;
            }

            vec3d2 = avec3d[this.intValue3];
        } else if (this.walkPoint.is("Circle")) {
            double d1 = Math.atan2(vec3d.z - vec3d1.z, vec3d.x - vec3d1.x) + (double)i * Math.toRadians(40.0);
            vec3d2 = new Vec3d(vec3d1.x + Math.cos(d1) * (double)f, vec3d.y, vec3d1.z + Math.sin(d1) * (double)f);
        } else {
            vec3d2 = new Vec3d(vec3d1.x, vec3d.y, vec3d1.z);
        }

        Vec3d vec3d3 = vec3d2.subtract(vec3d);
        if (Math.hypot(vec3d3.x, vec3d3.z) < 0.05) {
            var1.setForward(0.0F);
            var1.setStrafe(0.0F);
        } else {
            this.priv_pdz(var1, vec3d3.x, vec3d3.z);
        }

        if (this.options.getValue("Auto jump") && this.priv_ndz()) {
            this.priv_ydz(var1);
        }
    }

    private boolean priv_ndz() {
        return mc.player.isOnGround() && AttackAura.get().ticksUntilCharged() <= AttackAura.jumpCritTicks();
    }

    private void priv_mdz() {
        this.flag = !this.flag;
        this.longValue = System.currentTimeMillis();
    }

    public boolean holdsForwardAndJump() {
        return this.ownsMovement()
            && this.priv_udz()
            && mc.player != null
            && !mc.player.hasVehicle()
            && !mc.player.getAbilities().flying
            && !mc.player.isGliding();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_idz();
    }

    public boolean ownsMovement() {
        return this.isEnabled() && AttackAura.target != null && AttackAura.get().isEnabled() && !Speed.isTPAuraActive() && this.priv_vdz();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && this.style.is("Matrix")) {
            LivingEntity livingentity = AttackAura.target;
            if (livingentity != null && this.ownsMovement()) {
                float f = this.matrixRadius.getValue();
                Vec3d vec3d = mc.player.getEntityPos();
                Vec3d vec3d1 = livingentity.getEntityPos();
                if (this.options.getValue("Front")) {
                    float f1 = livingentity.getHeadYaw();
                    Vec3d vec3d2 = new Vec3d(
                        vec3d1.x - Math.sin(Math.toRadians((double)f1)) * (double)f * (double)this.priv_odz(),
                        vec3d.y,
                        vec3d1.z + Math.cos(Math.toRadians((double)f1)) * (double)f * (double)this.priv_odz()
                    );
                    this.priv_wdz(vec3d, vec3d2.x, vec3d2.z);
                } else if (this.typeMatrix.is("Cube")) {
                    double d0 = (double)f;
                    Vec3d[] avec3d = new Vec3d[]{
                        new Vec3d(vec3d1.x - d0, vec3d.y, vec3d1.z - d0),
                        new Vec3d(vec3d1.x - d0, vec3d.y, vec3d1.z + d0),
                        new Vec3d(vec3d1.x + d0, vec3d.y, vec3d1.z + d0),
                        new Vec3d(vec3d1.x + d0, vec3d.y, vec3d1.z - d0)
                    };
                    if (vec3d.squaredDistanceTo(avec3d[this.intValue3]) < 0.25) {
                        this.intValue3 = (this.intValue3 + (this.priv_odz() > 0 ? 1 : 3)) % 4;
                    }

                    Vec3d vec3d3 = avec3d[this.intValue3];
                    this.priv_wdz(vec3d, vec3d3.x, vec3d3.z);
                } else {
                    if (Double.isNaN(this.doubleValue)) {
                        this.doubleValue = Math.atan2(vec3d.z - vec3d1.z, vec3d.x - vec3d1.x);
                    }

                    this.doubleValue = this.doubleValue
                        + (double)((float)this.priv_odz() * this.matrixSpeed.getValue()) / Math.max(vec3d.distanceTo(vec3d1), (double)f);
                    this.priv_wdz(vec3d, vec3d1.x + (double)f * Math.cos(this.doubleValue), vec3d1.z + (double)f * Math.sin(this.doubleValue));
                }
            } else {
                this.doubleValue = Double.NaN;
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        boolean flagx = this.showCircle.getValue() && this.style.is("Circle");
        boolean flag1 = this.style.is("Matrix") && mc.player != null && !Double.isNaN(this.doubleValue);
        if ((flagx || flag1) && mc.player != null && AttackAura.target != null) {
            LivingEntity livingentity = AttackAura.target;
            float f = flagx ? this.radius.getValue() : this.matrixRadius.getValue();
            if (!(f <= 0.0F)) {
                Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
                Vec3d vec3d1 = livingentity.getEntityPos().add(livingentity.getVelocity().multiply((double)var1.getTickDelta()));
                Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
                Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                VertexConsumer vertexconsumer = immediate.getBuffer(EntityEsp.BOX_LINE_LAYER);
                float f1 = (float)(vec3d1.x - vec3d.x);
                float f2 = (float)(vec3d1.y - vec3d.y + 0.05);
                float f3 = (float)(vec3d1.z - vec3d.z);

                for (int j = 0; j < 40; j++) {
                    double d0 = (double)j * Math.PI * 2.0 / 40.0;
                    double d1 = (double)(j + 1) * Math.PI * 2.0 / 40.0;
                    float f4 = f1 + (float)(Math.cos(d0) * (double)f);
                    float f5 = f3 + (float)(Math.sin(d0) * (double)f);
                    float f6 = f1 + (float)(Math.cos(d1) * (double)f);
                    float f7 = f3 + (float)(Math.sin(d1) * (double)f);
                    EntityEsp.drawDashedLineSegment(
                        vertexconsumer,
                        matrix4f,
                        (double)f4,
                        (double)f2,
                        (double)f5,
                        (double)f6,
                        (double)f2,
                        (double)f7,
                        -592157441,
                        -592157441,
                        1000000.0,
                        0.0
                    );
                }

                immediate.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_idz();
        this.bufferAllocator.clear();
    }

    private int priv_odz() {
        if (this.options.getValue("Direction mode") && this.directionMode.is("Random")) {
            return System.currentTimeMillis() / 3000L % 2L == 0L ? 1 : -1;
        } else if (this.options.getValue("Direction mode")) {
            return this.directionMode.is("Counter Clockwise") ? -1 : 1;
        } else {
            return this.flag ? -1 : 1;
        }
    }
}

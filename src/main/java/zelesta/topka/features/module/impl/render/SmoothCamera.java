package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.CameraPositionEvent;
import zelesta.topka.other.manager.event_impl.RotationEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.FreeLookComponent;
import zelesta.topka.other.manager.rotation.RotationComponent;

@ModuleInfo(
    name = "Smooth Camera",
    desc = "Smooth third-person camera",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class SmoothCamera extends Module {
    private static final float FLOAT_VALUE_119 = 0.26F;
    private static final float FLOAT_VALUE_120 = 0.13F;
    private static final float FLOAT_VALUE_121 = 0.5F;
    private static final float FLOAT_VALUE_122 = 0.13F;
    private static final double DOUBLE_VALUE_120 = 64.0;
    private static final double DOUBLE_VALUE_121 = 4096.0;
    private static final double DOUBLE_VALUE_122 = 1.6;
    private static final int INT_VALUE_165 = 10;
    public final ModeSetting style = new ModeSetting(this, "Style", "Zelesta", "Helsing").onAction(() -> this.flag140 = true);
    private final NumberSetting followSpeed = new NumberSetting(this, "Follow speed", 0.08F, 0.01F, 0.3F, 0.01F).setVisible(() -> this.style.is("Helsing"));
    public NumberSetting distance = new NumberSetting(this, "Distance", 4.1F, 2.0F, 8.0F, 0.1F);
    public NumberSetting rotationSmoothing = new NumberSetting(this, "Snap smoothing", 0.12F, 0.0F, 0.4F, 0.01F).setVisible(() -> this.style.is("Zelesta"));
    public NumberSetting horizontalSmoothing = new NumberSetting(this, "Horizontal smoothing", 0.12F, 0.0F, 0.4F, 0.01F)
        .setVisible(() -> this.style.is("Zelesta"));
    public NumberSetting verticalSmoothing = new NumberSetting(this, "Vertical smoothing", 0.2F, 0.0F, 0.5F, 0.01F).setVisible(() -> this.style.is("Zelesta"));
    public NumberSetting jumpDampening = new NumberSetting(this, "Jump dampening", 0.6F, 0.0F, 1.0F, 0.05F).setVisible(() -> this.style.is("Zelesta"));
    public BooleanSetting stableFov = new BooleanSetting(this, "Stable FOV", true);
    private float distance2;
    private float distance3;
    private float yaw13;
    private float pitch10;
    private float floatValue38;
    private float floatValue39;
    private float yaw14;
    private float pitch11;
    private boolean active;
    private boolean flag135;
    private boolean flag136;
    private long lastTime47;
    private float floatValue40;
    private Vec3d pos4;
    private final double[] doubleValues = new double[3];
    private boolean flag137;
    private double doubleValue32 = Double.NaN;
    private double doubleValue33 = Double.NaN;
    private float floatValue41;
    private float floatValue42;
    private float floatValue43;
    private int age4;
    private boolean flag138;
    private boolean flag139;
    private boolean flag140 = true;

    public static SmoothCamera get() {
        return Modules.get(SmoothCamera.class);
    }

    @Subscribe
    public void onCameraPosition(CameraPositionEvent cameraPositionEvent) {
        if (this.flag137) {
            this.flag137 = false;
            if (mc.player != null && mc.world != null && !mc.options.getPerspective().isFirstPerson()) {
                Vec3d pos = cameraPositionEvent.getPos();
                if (this.style.is("Helsing")) {
                    this.pos4 = this.pos4 != null && !(this.pos4.squaredDistanceTo(pos) > 4096.0)
                        ? this.pos4.lerp(pos, (double)this.followFactor())
                        : pos;
                    cameraPositionEvent.setPos(this.pos4);
                } else {
                    float tickProgress = mc.getRenderTickCounter().getTickProgress(true);
                    if (mc.getCameraEntity() == mc.player) {
                        pos = pos.subtract(0.0, this.smoothedY(mc.player, tickProgress), 0.0);
                    }

                    if (this.pos4 != null && !(this.pos4.squaredDistanceTo(pos) > 64.0)) {
                        float horizontalSmoothing = this.horizontalSmoothing.getValue();
                        float verticalSmoothing = this.verticalSmoothing.getValue();
                        this.pos4 = new Vec3d(
                            this.smoothPosition(this.pos4.x, pos.x, 0, horizontalSmoothing, this.floatValue40),
                            this.smoothPosition(this.pos4.y, pos.y, 1, verticalSmoothing, this.floatValue40),
                            this.smoothPosition(this.pos4.z, pos.z, 2, horizontalSmoothing, this.floatValue40)
                        );
                    } else {
                        this.pos4 = pos;
                        this.doubleValues[0] = this.doubleValues[1] = this.doubleValues[2] = 0.0;
                    }

                    cameraPositionEvent.setPos(this.pos4.add(0.0, (double)this.getInterpolatedHeightOffset(tickProgress), 0.0));
                }
            }
        }
    }

    public float getInterpolatedHeightOffset(float tickProgress) {
        return this.floatValue42 + (this.floatValue41 - this.floatValue42) * tickProgress;
    }

    public float getInterpolatedDistance(float tickProgress) {
        if (this.distance2 <= 0.01F && this.distance3 <= 0.01F) {
            return this.distance.getValue();
        }
        return Math.max(0.5F, this.distance3 + (this.distance2 - this.distance3) * tickProgress);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            this.updateGroundY(mc.player);
            boolean flagx = !mc.options.getPerspective().isFirstPerson();
            if (flagx && !this.flag139) {
                this.resetCamera(true);
            }

            if (!flagx && this.flag139) {
                this.flag140 = true;
                this.flag138 = false;
            }

            this.flag139 = flagx;
            if (flagx) {
                this.updateCamera();
            }
        }
    }

    private void updateCamera() {
        if (mc.player != null) {
            if (this.flag140) {
                this.resetCamera(true);
            } else {
                this.distance3 = this.distance2;
                this.floatValue42 = this.floatValue41;
                float distance = this.distance.getValue();
                float f1 = this.flag138 ? 0.26F : 0.13F;
                this.distance2 = this.distance2 + (distance - this.distance2) * f1;
                if (this.flag138 && Math.abs(distance - this.distance2) <= 0.02F) {
                    this.distance2 = distance;
                    this.flag138 = false;
                }

                float f2 = mc.player.isSneaking() ? -0.5F : 0.0F;
                this.floatValue41 = this.floatValue41 + (f2 - this.floatValue41) * 0.13F;
            }
        }
    }

    private void resetCamera(boolean var1) {
        if (mc.player != null) {
            this.yaw13 = this.targetYaw();
            this.pitch10 = this.targetPitch();
            this.floatValue38 = this.floatValue39 = 0.0F;
            this.flag136 = false;
            this.lastTime47 = 0L;
            this.floatValue40 = 0.0F;
            this.pos4 = null;
            this.doubleValues[0] = this.doubleValues[1] = this.doubleValues[2] = 0.0;
            this.doubleValue32 = this.doubleValue33 = mc.player.getY();
            float distance = this.distance.getValue();
            this.distance2 = this.distance3 = var1 ? 0.0F : distance;
            this.floatValue41 = this.floatValue42 = 0.0F;
            this.flag138 = var1;
            this.flag140 = false;
        }
    }

    private float smoothYaw(float var1, float rotationSmoothing, float var3) {
        float f = 2.0F / rotationSmoothing;
        float f1 = f * var3;
        float f2 = 1.0F / (1.0F + f1 + 0.48F * f1 * f1 + 0.235F * f1 * f1 * f1);
        float f3 = this.yaw13 - var1;
        float f4 = (this.floatValue38 + f * f3) * var3;
        this.floatValue38 = (this.floatValue38 - f * f4) * f2;
        return var1 + (f3 + f4) * f2;
    }

    private double smoothPosition(double var1, double var3, int var5, float horizontalSmoothing, float var7) {
        if (horizontalSmoothing <= 0.001F) {
            this.doubleValues[var5] = 0.0;
            return var3;
        } else {
            double d0 = 2.0 / (double)horizontalSmoothing;
            double d1 = d0 * (double)var7;
            double d2 = 1.0 / (1.0 + d1 + 0.48 * d1 * d1 + 0.235 * d1 * d1 * d1);
            double d3 = var1 - var3;
            double d4 = (this.doubleValues[var5] + d0 * d3) * (double)var7;
            this.doubleValues[var5] = (this.doubleValues[var5] - d0 * d4) * d2;
            return var3 + (d3 + d4) * d2;
        }
    }

    private float targetYaw() {
        return FreeLookComponent.active ? FreeLookComponent.freeYaw : mc.player.getYaw();
    }

    private float smoothPitch(float pitch, float rotationSmoothing, float var3) {
        float f = 2.0F / rotationSmoothing;
        float f1 = f * var3;
        float f2 = 1.0F / (1.0F + f1 + 0.48F * f1 * f1 + 0.235F * f1 * f1 * f1);
        float deltaPitch = this.pitch10 - pitch;
        float f4 = (this.floatValue39 + f * deltaPitch) * var3;
        this.floatValue39 = (this.floatValue39 - f * f4) * f2;
        return pitch + (deltaPitch + f4) * f2;
    }

    private float followFactor() {
        return (float)(-Math.expm1(Math.log1p((double)(-this.followSpeed.getValue())) * (double)this.floatValue40 * 60.0));
    }

    private double smoothedY(ClientPlayerEntity player, float tickProgress) {
        float jumpDampening = this.jumpDampening.getValue();
        if (!(jumpDampening <= 0.0F) && !Double.isNaN(this.doubleValue32)) {
            double y = MathHelper.lerp((double)tickProgress, player.lastY, player.getY());
            double y2 = MathHelper.lerp((double)tickProgress, this.doubleValue33, this.doubleValue32);
            double deltaY = y - y2;
            return deltaY <= 0.0 ? 0.0 : Math.min(deltaY, 1.6) * (double)jumpDampening;
        } else {
            return 0.0;
        }
    }

    private float targetPitch() {
        return FreeLookComponent.active ? FreeLookComponent.freePitch : mc.player.getPitch();
    }

    private void updateGroundY(ClientPlayerEntity player) {
        double y = player.getY();
        this.doubleValue33 = Double.isNaN(this.doubleValue32) ? y : this.doubleValue32;
        if (Double.isNaN(this.doubleValue32)
            || player.isOnGround()
            || player.isTouchingWater()
            || player.isClimbing()
            || player.isGliding()
            || player.getAbilities().flying
            || player.hasVehicle()
            || y < this.doubleValue32) {
            this.doubleValue32 = y;
        }
    }

    public float stabilizeFov(float var1) {
        ClientPlayerEntity player = mc.player;
        if (this.isEnabled()
            && this.stableFov.getValue()
            && player != null
            && !mc.options.getPerspective().isFirstPerson()
            && !player.isUsingItem()) {
            if (var1 >= this.floatValue43) {
                this.floatValue43 = var1;
                this.age4 = player.age;
            } else if (player.age - this.age4 > 10) {
                this.floatValue43 = var1;
            }

            return this.floatValue43;
        } else {
            this.floatValue43 = var1;
            this.age4 = player != null ? player.age : 0;
            return var1;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.flag140 = true;
        this.flag139 = false;
        this.flag137 = false;
    }

    @Subscribe(
        priority = -250
    )
    public void onRotation(RotationEvent rotationEvent) {
        this.flag137 = false;
        if (mc.player != null && mc.world != null && !mc.options.getPerspective().isFirstPerson()) {
            if (this.flag140) {
                this.resetCamera(true);
            }

            long now = System.nanoTime();
            this.floatValue40 = this.lastTime47 == 0L ? 0.0F : MathHelper.clamp((float)(now - this.lastTime47) / 1.0E9F, 0.0F, 0.1F);
            this.lastTime47 = now;
            this.flag137 = true;
            float yaw = rotationEvent.getYaw();
            float pitch = rotationEvent.getPitch();
            if (this.style.is("Helsing")) {
                float followFactor = this.followFactor();
                this.yaw13 = this.flag136 ? this.yaw13 + MathHelper.wrapDegrees(yaw - this.yaw13) * followFactor : yaw;
                this.pitch10 = this.flag136 ? MathHelper.lerp(followFactor, this.pitch10, pitch) : pitch;
                this.flag136 = true;
                rotationEvent.setYaw(this.yaw13);
                rotationEvent.setPitch(this.pitch10);
            } else {
                boolean active = FreeLookComponent.active;
                boolean flag1 = RotationComponent.isRotating() && !active;
                float rotationSmoothing = this.rotationSmoothing.getValue();
                if (!this.flag136 || rotationSmoothing <= 0.001F) {
                    this.yaw13 = yaw;
                    this.pitch10 = pitch;
                    this.floatValue38 = this.floatValue39 = 0.0F;
                } else if (flag1) {
                    float f3 = this.yaw13 + MathHelper.wrapDegrees(yaw - this.yaw13);
                    this.yaw13 = this.smoothYaw(f3, rotationSmoothing, this.floatValue40);
                    this.pitch10 = MathHelper.clamp(this.smoothPitch(pitch, rotationSmoothing, this.floatValue40), -90.0F, 90.0F);
                } else {
                    boolean flag2x = active != this.active || this.flag135;
                    float yaw2 = flag2x ? yaw : this.yaw14;
                    float pitch2 = flag2x ? pitch : this.pitch11;
                    float f6 = (float)Math.exp((double)(-this.floatValue40 / rotationSmoothing));
                    float f7 = MathHelper.wrapDegrees(this.yaw13 - yaw2) * f6;
                    float f8 = (this.pitch10 - pitch2) * f6;
                    this.yaw13 = yaw + (Math.abs(f7) < 0.01F ? 0.0F : f7);
                    this.pitch10 = MathHelper.clamp(pitch + (Math.abs(f8) < 0.01F ? 0.0F : f8), -90.0F, 90.0F);
                    this.floatValue38 = this.floatValue39 = 0.0F;
                }

                this.yaw14 = yaw;
                this.pitch11 = pitch;
                this.active = active;
                this.flag135 = flag1;
                this.flag136 = true;
                rotationEvent.setYaw(this.yaw13);
                rotationEvent.setPitch(this.pitch10);
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag140 = true;
        this.flag138 = false;
        this.flag139 = false;
        this.flag137 = false;
        this.pos4 = null;
        this.doubleValue32 = this.doubleValue33 = Double.NaN;
        this.floatValue41 = 0.0F;
        this.floatValue42 = 0.0F;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.flag140 = true;
        this.flag139 = false;
        if (mc.player != null && !mc.options.getPerspective().isFirstPerson()) {
            this.resetCamera(true);
            this.flag139 = true;
        }
    }
}

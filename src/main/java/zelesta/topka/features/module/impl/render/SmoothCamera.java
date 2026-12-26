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
    private static final float FLOAT_VALUE = 0.26F;
    private static final float FLOAT_VALUE_2 = 0.13F;
    private static final float FLOAT_VALUE_3 = 0.5F;
    private static final float FLOAT_VALUE_4 = 0.13F;
    private static final double DOUBLE_VALUE = 64.0;
    private static final double DOUBLE_VALUE_2 = 4096.0;
    private static final double DOUBLE_VALUE_3 = 1.6;
    private static final int INT_VALUE = 10;
    public final ModeSetting style = new ModeSetting(this, "Style", "Zelesta", "Helsing").onAction(() -> this.flag7 = true);
    private final NumberSetting followSpeed = new NumberSetting(this, "Follow speed", 0.08F, 0.01F, 0.3F, 0.01F).setVisible(() -> this.style.is("Helsing"));
    public NumberSetting distance = new NumberSetting(this, "Distance", 4.1F, 2.0F, 8.0F, 0.1F);
    public NumberSetting rotationSmoothing = new NumberSetting(this, "Snap smoothing", 0.12F, 0.0F, 0.4F, 0.01F).setVisible(() -> this.style.is("Zelesta"));
    public NumberSetting horizontalSmoothing = new NumberSetting(this, "Horizontal smoothing", 0.12F, 0.0F, 0.4F, 0.01F)
        .setVisible(() -> this.style.is("Zelesta"));
    public NumberSetting verticalSmoothing = new NumberSetting(this, "Vertical smoothing", 0.2F, 0.0F, 0.5F, 0.01F).setVisible(() -> this.style.is("Zelesta"));
    public NumberSetting jumpDampening = new NumberSetting(this, "Jump dampening", 0.6F, 0.0F, 1.0F, 0.05F).setVisible(() -> this.style.is("Zelesta"));
    public BooleanSetting stableFov = new BooleanSetting(this, "Stable FOV", true);
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;
    private float floatValue6;
    private float floatValue7;
    private float floatValue8;
    private boolean flag;
    private boolean flag2;
    private boolean flag3;
    private long longValue;
    private float floatValue9;
    private Vec3d vec3d;
    private final double[] doubleValues = new double[3];
    private boolean flag4;
    private double doubleValue = Double.NaN;
    private double doubleValue2 = Double.NaN;
    private float floatValue10;
    private float floatValue11;
    private float floatValue12;
    private int intValue;
    private boolean flag5;
    private boolean flag6;
    private boolean flag7 = true;

    public static SmoothCamera get() {
        return Modules.get(SmoothCamera.class);
    }

    @Subscribe
    public void onCameraPosition(CameraPositionEvent var1) {
        if (this.flag4) {
            this.flag4 = false;
            if (mc.player != null && mc.world != null && !mc.options.getPerspective().isFirstPerson()) {
                Vec3d vec3dx = var1.getPos();
                if (this.style.is("Helsing")) {
                    this.vec3d = this.vec3d != null && !(this.vec3d.squaredDistanceTo(vec3dx) > 4096.0)
                        ? this.vec3d.lerp(vec3dx, (double)this.priv_aajn())
                        : vec3dx;
                    var1.setPos(this.vec3d);
                } else {
                    float f = mc.getRenderTickCounter().getTickProgress(true);
                    if (mc.getCameraEntity() == mc.player) {
                        vec3dx = vec3dx.subtract(0.0, this.priv_ajo(mc.player, f), 0.0);
                    }

                    if (this.vec3d != null && !(this.vec3d.squaredDistanceTo(vec3dx) > 64.0)) {
                        float f1 = this.horizontalSmoothing.getValue();
                        float f2 = this.verticalSmoothing.getValue();
                        this.vec3d = new Vec3d(
                            this.priv_bjo(this.vec3d.x, vec3dx.x, 0, f1, this.floatValue9),
                            this.priv_bjo(this.vec3d.y, vec3dx.y, 1, f2, this.floatValue9),
                            this.priv_bjo(this.vec3d.z, vec3dx.z, 2, f1, this.floatValue9)
                        );
                    } else {
                        this.vec3d = vec3dx;
                        this.doubleValues[0] = this.doubleValues[1] = this.doubleValues[2] = 0.0;
                    }

                    var1.setPos(this.vec3d.add(0.0, (double)this.getInterpolatedHeightOffset(f), 0.0));
                }
            }
        }
    }

    public float getInterpolatedHeightOffset(float var1) {
        return this.floatValue11 + (this.floatValue10 - this.floatValue11) * var1;
    }

    public float getInterpolatedDistance(float var1) {
        if (this.floatValue <= 0.01F && this.floatValue2 <= 0.01F) {
            return this.distance.getValue();
        }
        return Math.max(0.5F, this.floatValue2 + (this.floatValue - this.floatValue2) * var1);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            this.priv_bbjn(mc.player);
            boolean flagx = !mc.options.getPerspective().isFirstPerson();
            if (flagx && !this.flag6) {
                this.priv_jjo(true);
            }

            if (!flagx && this.flag6) {
                this.flag7 = true;
                this.flag5 = false;
            }

            this.flag6 = flagx;
            if (flagx) {
                this.priv_hjo();
            }
        }
    }

    private void priv_hjo() {
        if (mc.player != null) {
            if (this.flag7) {
                this.priv_jjo(true);
            } else {
                this.floatValue2 = this.floatValue;
                this.floatValue11 = this.floatValue10;
                float f = this.distance.getValue();
                float f1 = this.flag5 ? 0.26F : 0.13F;
                this.floatValue = this.floatValue + (f - this.floatValue) * f1;
                if (this.flag5 && Math.abs(f - this.floatValue) <= 0.02F) {
                    this.floatValue = f;
                    this.flag5 = false;
                }

                float f2 = mc.player.isSneaking() ? -0.5F : 0.0F;
                this.floatValue10 = this.floatValue10 + (f2 - this.floatValue10) * 0.13F;
            }
        }
    }

    private void priv_jjo(boolean var1) {
        if (mc.player != null) {
            this.floatValue3 = this.priv_kjo();
            this.floatValue4 = this.priv_djo();
            this.floatValue5 = this.floatValue6 = 0.0F;
            this.flag3 = false;
            this.longValue = 0L;
            this.floatValue9 = 0.0F;
            this.vec3d = null;
            this.doubleValues[0] = this.doubleValues[1] = this.doubleValues[2] = 0.0;
            this.doubleValue = this.doubleValue2 = mc.player.getY();
            float f = this.distance.getValue();
            this.floatValue = this.floatValue2 = var1 ? 0.0F : f;
            this.floatValue10 = this.floatValue11 = 0.0F;
            this.flag5 = var1;
            this.flag7 = false;
        }
    }

    private float priv_tjo(float var1, float var2, float var3) {
        float f = 2.0F / var2;
        float f1 = f * var3;
        float f2 = 1.0F / (1.0F + f1 + 0.48F * f1 * f1 + 0.235F * f1 * f1 * f1);
        float f3 = this.floatValue3 - var1;
        float f4 = (this.floatValue5 + f * f3) * var3;
        this.floatValue5 = (this.floatValue5 - f * f4) * f2;
        return var1 + (f3 + f4) * f2;
    }

    private double priv_bjo(double var1, double var3, int var5, float var6, float var7) {
        if (var6 <= 0.001F) {
            this.doubleValues[var5] = 0.0;
            return var3;
        } else {
            double d0 = 2.0 / (double)var6;
            double d1 = d0 * (double)var7;
            double d2 = 1.0 / (1.0 + d1 + 0.48 * d1 * d1 + 0.235 * d1 * d1 * d1);
            double d3 = var1 - var3;
            double d4 = (this.doubleValues[var5] + d0 * d3) * (double)var7;
            this.doubleValues[var5] = (this.doubleValues[var5] - d0 * d4) * d2;
            return var3 + (d3 + d4) * d2;
        }
    }

    private float priv_kjo() {
        return FreeLookComponent.active ? FreeLookComponent.freeYaw : mc.player.getYaw();
    }

    private float priv_cjo(float var1, float var2, float var3) {
        float f = 2.0F / var2;
        float f1 = f * var3;
        float f2 = 1.0F / (1.0F + f1 + 0.48F * f1 * f1 + 0.235F * f1 * f1 * f1);
        float f3 = this.floatValue4 - var1;
        float f4 = (this.floatValue6 + f * f3) * var3;
        this.floatValue6 = (this.floatValue6 - f * f4) * f2;
        return var1 + (f3 + f4) * f2;
    }

    private float priv_aajn() {
        return (float)(-Math.expm1(Math.log1p((double)(-this.followSpeed.getValue())) * (double)this.floatValue9 * 60.0));
    }

    private double priv_ajo(ClientPlayerEntity var1, float var2) {
        float f = this.jumpDampening.getValue();
        if (!(f <= 0.0F) && !Double.isNaN(this.doubleValue)) {
            double d0 = MathHelper.lerp((double)var2, var1.lastY, var1.getY());
            double d1 = MathHelper.lerp((double)var2, this.doubleValue2, this.doubleValue);
            double d2 = d0 - d1;
            return d2 <= 0.0 ? 0.0 : Math.min(d2, 1.6) * (double)f;
        } else {
            return 0.0;
        }
    }

    private float priv_djo() {
        return FreeLookComponent.active ? FreeLookComponent.freePitch : mc.player.getPitch();
    }

    private void priv_bbjn(ClientPlayerEntity var1) {
        double d0 = var1.getY();
        this.doubleValue2 = Double.isNaN(this.doubleValue) ? d0 : this.doubleValue;
        if (Double.isNaN(this.doubleValue)
            || var1.isOnGround()
            || var1.isTouchingWater()
            || var1.isClimbing()
            || var1.isGliding()
            || var1.getAbilities().flying
            || var1.hasVehicle()
            || d0 < this.doubleValue) {
            this.doubleValue = d0;
        }
    }

    public float stabilizeFov(float var1) {
        ClientPlayerEntity clientplayerentity = mc.player;
        if (this.isEnabled()
            && this.stableFov.getValue()
            && clientplayerentity != null
            && !mc.options.getPerspective().isFirstPerson()
            && !clientplayerentity.isUsingItem()) {
            if (var1 >= this.floatValue12) {
                this.floatValue12 = var1;
                this.intValue = clientplayerentity.age;
            } else if (clientplayerentity.age - this.intValue > 10) {
                this.floatValue12 = var1;
            }

            return this.floatValue12;
        } else {
            this.floatValue12 = var1;
            this.intValue = clientplayerentity != null ? clientplayerentity.age : 0;
            return var1;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.flag7 = true;
        this.flag6 = false;
        this.flag4 = false;
    }

    @Subscribe(
        priority = -250
    )
    public void onRotation(RotationEvent var1) {
        this.flag4 = false;
        if (mc.player != null && mc.world != null && !mc.options.getPerspective().isFirstPerson()) {
            if (this.flag7) {
                this.priv_jjo(true);
            }

            long i = System.nanoTime();
            this.floatValue9 = this.longValue == 0L ? 0.0F : MathHelper.clamp((float)(i - this.longValue) / 1.0E9F, 0.0F, 0.1F);
            this.longValue = i;
            this.flag4 = true;
            float f = var1.getYaw();
            float f1 = var1.getPitch();
            if (this.style.is("Helsing")) {
                float f9 = this.priv_aajn();
                this.floatValue3 = this.flag3 ? this.floatValue3 + MathHelper.wrapDegrees(f - this.floatValue3) * f9 : f;
                this.floatValue4 = this.flag3 ? MathHelper.lerp(f9, this.floatValue4, f1) : f1;
                this.flag3 = true;
                var1.setYaw(this.floatValue3);
                var1.setPitch(this.floatValue4);
            } else {
                boolean flagx = FreeLookComponent.active;
                boolean flag1 = RotationComponent.isRotating() && !flagx;
                float f2 = this.rotationSmoothing.getValue();
                if (!this.flag3 || f2 <= 0.001F) {
                    this.floatValue3 = f;
                    this.floatValue4 = f1;
                    this.floatValue5 = this.floatValue6 = 0.0F;
                } else if (flag1) {
                    float f3 = this.floatValue3 + MathHelper.wrapDegrees(f - this.floatValue3);
                    this.floatValue3 = this.priv_tjo(f3, f2, this.floatValue9);
                    this.floatValue4 = MathHelper.clamp(this.priv_cjo(f1, f2, this.floatValue9), -90.0F, 90.0F);
                } else {
                    boolean flag2x = flagx != this.flag || this.flag2;
                    float f4 = flag2x ? f : this.floatValue7;
                    float f5 = flag2x ? f1 : this.floatValue8;
                    float f6 = (float)Math.exp((double)(-this.floatValue9 / f2));
                    float f7 = MathHelper.wrapDegrees(this.floatValue3 - f4) * f6;
                    float f8 = (this.floatValue4 - f5) * f6;
                    this.floatValue3 = f + (Math.abs(f7) < 0.01F ? 0.0F : f7);
                    this.floatValue4 = MathHelper.clamp(f1 + (Math.abs(f8) < 0.01F ? 0.0F : f8), -90.0F, 90.0F);
                    this.floatValue5 = this.floatValue6 = 0.0F;
                }

                this.floatValue7 = f;
                this.floatValue8 = f1;
                this.flag = flagx;
                this.flag2 = flag1;
                this.flag3 = true;
                var1.setYaw(this.floatValue3);
                var1.setPitch(this.floatValue4);
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag7 = true;
        this.flag5 = false;
        this.flag6 = false;
        this.flag4 = false;
        this.vec3d = null;
        this.doubleValue = this.doubleValue2 = Double.NaN;
        this.floatValue10 = 0.0F;
        this.floatValue11 = 0.0F;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.flag7 = true;
        this.flag6 = false;
        if (mc.player != null && !mc.options.getPerspective().isFirstPerson()) {
            this.priv_jjo(true);
            this.flag6 = true;
        }
    }
}

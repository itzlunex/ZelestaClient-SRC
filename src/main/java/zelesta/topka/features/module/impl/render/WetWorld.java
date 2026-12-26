package zelesta.topka.features.module.impl.render;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.attribute.EnvironmentAttributeInterpolator;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.LightType;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.block.enums.CameraSubmersionType;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.JumpEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.JumpWavesRenderer;
import zelesta.topka.other.utils.render.shader.WetWorldRenderer;

@ModuleInfo(
    name = "Wet World",
    desc = "Wet block reflections",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class WetWorld extends Module {
    private static final int INT_VALUE = 10277862;
    private static final float FLOAT_VALUE = 0.18F;
    private static final float FLOAT_VALUE_2 = 6.0F;
    private static final float FLOAT_VALUE_3 = 0.6F;
    private static final int INT_VALUE_2 = 3;
    private static final int INT_VALUE_3 = 0;
    private static final double DOUBLE_VALUE = 0.85;
    private static final double DOUBLE_VALUE_2 = 1.15;
    private static final double DOUBLE_VALUE_3 = 0.17;
    private static final double DOUBLE_VALUE_4 = 0.22;
    private static final double DOUBLE_VALUE_5 = 0.5;
    private static WetWorld instance;
    private static final double DOUBLE_VALUE_6 = 1024.0;
    private static final double DOUBLE_VALUE_7 = 120.0;
    private final WetWorldRenderer.Inner_mw innerMw = new WetWorldRenderer.Inner_mw();
    private double doubleValue;
    private long longValue;
    private float floatValue = -1.0F;
    public final ModeSetting quality = new ModeSetting(this, "Quality", "High", "Low", "Medium", "Ultra");
    public final NumberSetting wetness = new NumberSetting(this, "Wetness", 1.0F, 0.2F, 3.0F, 0.05F);
    public final NumberSetting reflectionStrength = new NumberSetting(this, "Reflection Strength", 0.75F, 0.1F, 1.5F, 0.05F);
    public final NumberSetting darkening = new NumberSetting(this, "Wet Darkening", 0.3F, 0.0F, 0.8F, 0.05F);
    public final NumberSetting puddles = new NumberSetting(this, "Puddles", 0.5F, 0.0F, 1.0F, 0.05F);
    public final BooleanSetting ripples = new BooleanSetting(this, "Ripples", true);
    public final NumberSetting rippleSpeed = new NumberSetting(this, "Ripple Speed", 1.0F, 0.1F, 3.0F, 0.1F).setVisible(() -> this.ripples.getValue());
    public final BooleanSetting rainOnly = new BooleanSetting(this, "Rain Only", false);
    public final BooleanSetting walkAnimation = new BooleanSetting(this, "Walk animation", true);
    public final ModeSetting walkStyle = new ModeSetting(this, "Walk style", "Ripple", "Swell", "Puddle").setVisible(() -> this.walkAnimation.getValue());
    public final NumberSetting stepSize = new NumberSetting(this, "Step size", 1.6F, 0.5F, 5.0F, 0.1F).setVisible(() -> this.walkAnimation.getValue());
    public final NumberSetting stepHeight = new NumberSetting(this, "Step height", 0.12F, 0.02F, 0.5F, 0.01F).setVisible(() -> this.walkAnimation.getValue());
    public final BooleanSetting jumpAnimation = new BooleanSetting(this, "Jump animation", true);
    public final ModeSetting jumpStyle = new ModeSetting(this, "Jump style", "Splash", "Wave", "Burst").setVisible(() -> this.jumpAnimation.getValue());
    public final NumberSetting splashSize = new NumberSetting(this, "Splash size", 3.5F, 1.0F, 10.0F, 0.25F).setVisible(() -> this.jumpAnimation.getValue());
    public final NumberSetting splashHeight = new NumberSetting(this, "Splash height", 0.35F, 0.05F, 1.2F, 0.05F)
        .setVisible(() -> this.jumpAnimation.getValue());
    public final NumberSetting droplets = new NumberSetting(this, "Droplets", 14.0F, 0.0F, 24.0F, 1.0F)
        .setVisible(() -> this.jumpAnimation.getValue() || this.walkStyle.is("Puddle"));
    public final NumberSetting waveRefraction = new NumberSetting(this, "Wave refraction", 1.0F, 0.0F, 3.0F, 0.05F).setVisible(this::priv_qkl);
    public final ModeSetting waveTint = new ModeSetting(this, "Wave tint", "Normal", "Custom").setVisible(this::priv_qkl);
    public final ColorSetting waveColor = new ColorSetting(this, "Wave color", -11552513).setVisible(() -> this.waveTint.is("Custom"));
    public final NumberSetting waveTintAmount = new NumberSetting(this, "Wave tint amount", 0.35F, 0.05F, 1.0F, 0.05F)
        .setVisible(() -> this.waveTint.is("Custom"));
    private final List<WetWorld.Data_hd> list = new ArrayList<>();
    private Vec3d vec3d;
    private double doubleValue2;
    private boolean flag;
    private boolean flag2 = true;
    private double doubleValue3;

    public WetWorld() {
        instance = this;
    }

    public static WetWorld getInstance() {
        return instance;
    }

    public int getQualityIndex() {
        if (this.quality.is("Low")) {
            return 0;
        } else if (this.quality.is("Medium")) {
            return 1;
        } else if (this.quality.is("High")) {
            return 2;
        } else {
            return this.quality.is("Ultra") ? 3 : 2;
        }
    }

    public void renderWetWorld(Matrix4f var1, Vector4f var2, float var3) {
        if (this.isEnabled() && mc.world != null && mc.player != null) {
            float f = MathHelper.clamp(mc.world.getRainGradient(var3), 0.0F, 1.0F);
            if (!this.rainOnly.getValue() || !(f <= 0.01F)) {
                Camera camera = mc.gameRenderer.getCamera();
                if (camera.getSubmersionType() == CameraSubmersionType.NONE) {
                    float f1 = this.rainOnly.getValue() ? f : 1.0F;
                    float f2 = this.priv_ekl();
                    this.innerMw.projection.set(var1);
                    this.innerMw.inverseProjection.set(var1).invert();
                    this.innerMw.viewRotation.rotation(camera.getRotation());
                    Vec3d vec3dx = camera.getCameraPos();
                    this.innerMw
                        .camera
                        .set(
                            (float)MathHelper.floorMod(vec3dx.x, 1024.0),
                            (float)vec3dx.y,
                            (float)MathHelper.floorMod(vec3dx.z, 1024.0),
                            this.priv_ikl(camera, f2)
                        );
                    this.innerMw
                        .surface
                        .set(
                            this.reflectionStrength.getValue() * this.wetness.getValue() * 1.15F * f1,
                            MathHelper.clamp(this.darkening.getValue() * (0.4F + 0.6F * this.wetness.getValue()), 0.0F, 0.8F) * f1,
                            this.puddles.getValue(),
                            0.0F
                        );
                    this.innerMw.quality = WetWorldRenderer.Quality.values()[this.getQualityIndex()];
                    this.innerMw.ripples = this.ripples.getValue();
                    this.priv_ukl(f);
                    this.priv_vkl(camera, var2, f, var3);
                    WetWorldRenderer.render(this.innerMw);
                }
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            boolean flagx = mc.player.isOnGround() && !mc.player.isTouchingWater() && !mc.player.isInLava();
            Vec3d vec3dx = mc.player.getEntityPos();
            if (this.priv_rkl(1.0F)) {
                if (this.walkAnimation.getValue() && flagx && this.flag2 && this.vec3d != null) {
                    this.priv_skl(vec3dx);
                }

                if (this.jumpAnimation.getValue() && flagx && !this.flag2) {
                    float f = (float)MathHelper.clamp(-this.doubleValue3 / 0.5, 0.35, 1.8);
                    this.priv_xkl(
                        vec3dx,
                        this.splashSize.getValue() * (0.75F + 0.25F * f),
                        this.splashHeight.getValue() * f,
                        3 + this.jumpStyle.getIndex(),
                        1.7F + 0.15F * this.splashSize.getValue()
                    );
                }
            }

            this.doubleValue3 = mc.player.getVelocity().y;
            this.flag2 = flagx;
            this.vec3d = vec3dx;
        }
    }

    @Subscribe
    public void onJump(JumpEvent var1) {
        if (mc.player != null && mc.world != null && this.jumpAnimation.getValue() && this.priv_rkl(1.0F)) {
            this.priv_xkl(mc.player.getEntityPos(), this.splashSize.getValue() * 0.45F, this.splashHeight.getValue() * 0.3F, 0, 1.3F);
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.floatValue = -1.0F;
        this.priv_zkl();
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            long i = System.currentTimeMillis();
            this.list.removeIf(var2x -> i - var2x.startMs() > var2x.lifeMs());
            if (!this.list.isEmpty() && this.priv_rkl(var1.getTickDelta())) {
                Vec3d vec3dx = mc.gameRenderer.getCamera().getCameraPos();
                ArrayList arraylist = new ArrayList(this.list.size());

                for (WetWorld.Data_hd wetworld$data_hd : this.list) {
                    float f = (float)(i - wetworld$data_hd.startMs()) / 1000.0F;
                    float f1 = (float)(i - wetworld$data_hd.startMs()) / (float)wetworld$data_hd.lifeMs();
                    float f2 = (float)Math.pow((double)(1.0F - f1), 1.3) * Math.min(1.0F, f * 20.0F);
                    arraylist.add(
                        JumpWavesRenderer.splash(
                            wetworld$data_hd.pos(), vec3dx, wetworld$data_hd.radius(), f, wetworld$data_hd.amplitude(), wetworld$data_hd.animation(), f2
                        )
                    );
                }

                boolean flagx = this.waveTint.is("Custom");
                JumpWavesRenderer.Data_mu jumpwavesrenderer$data_mu = new JumpWavesRenderer.Data_mu(
                    this.waveRefraction.getValue(),
                    6.0F,
                    flagx ? this.waveColor.getValue() : 10277862,
                    flagx ? this.waveTintAmount.getValue() : 0.18F,
                    0.6F,
                    this.droplets.getValue().intValue()
                );
                JumpWavesRenderer.renderWater(
                    arraylist, jumpwavesrenderer$data_mu, var1.getMatrixStack().peek().getPositionMatrix(), var1.getProjectionMatrix()
                );
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_zkl();
        this.floatValue = -1.0F;
        WetWorldRenderer.releaseTextures();
    }

    private float priv_ikl(Camera var1, float var2) {
        float f = mc.world.getDimension().hasSkyLight() ? (float)mc.world.getLightLevel(LightType.SKY, var1.getBlockPos()) / 15.0F : 0.0F;
        this.floatValue = this.floatValue < 0.0F ? f : this.floatValue + (f - this.floatValue) * (1.0F - (float)Math.exp((double)(-3.0F * var2)));
        return this.floatValue;
    }

    private float priv_ekl() {
        long i = System.nanoTime();
        float f = this.longValue == 0L ? 0.0F : Math.min((float)(i - this.longValue) / 1.0E9F, 0.5F);
        this.longValue = i;
        this.doubleValue = (this.doubleValue + (double)(f * this.rippleSpeed.getValue())) % 120.0;
        return f;
    }

    private boolean priv_rkl(float var1) {
        return !this.rainOnly.getValue() || mc.world.getRainGradient(var1) > 0.01F;
    }

    private void priv_ukl(float var1) {
        CustomFog customfog = CustomFog.get();
        float f = (float)mc.options.getClampedViewDistance() * 16.0F;
        float f1 = f * 0.75F;
        if (customfog != null && customfog.paintsVanilla()) {
            float f2 = customfog.distance.getValue();
            f = Math.min(f, Math.max(4.0F, f2));
            f1 = Math.min(customfog.fogStart(f, f2), f - 1.0F);
        }

        this.innerMw.fog.set(f1, f, var1, (float)this.doubleValue);
    }

    private void priv_xkl(Vec3d var1, float var2, float var3, int var4, float var5) {
        if (this.list.size() >= 16) {
            this.list.remove(0);
        }

        this.list.add(new WetWorld.Data_hd(var1, System.currentTimeMillis(), var2, var3, var4, (long)(var5 * 1000.0F)));
    }

    private void priv_zkl() {
        this.list.clear();
        this.vec3d = null;
        this.doubleValue2 = 0.0;
        this.flag2 = true;
        this.doubleValue3 = 0.0;
    }

    private void priv_vkl(Camera var1, Vector4f var2, float var3, float var4) {
        EnvironmentAttributeInterpolator environmentattributeinterpolator = var1.getEnvironmentAttributeInterpolator();
        this.innerMw.horizon.set(var2.x, var2.y, var2.z, 0.0F);
        if (ShaderSky.replacesVanilla()) {
            this.innerMw.zenith.set(this.innerMw.horizon).mul(0.85F);
        } else {
            int i = (Integer)environmentattributeinterpolator.get(EnvironmentAttributes.SKY_COLOR_VISUAL, var4);
            this.innerMw.zenith.set((float)(i >> 16 & 0xFF) / 255.0F, (float)(i >> 8 & 0xFF) / 255.0F, (float)(i & 0xFF) / 255.0F, 0.0F);
            CustomFog customfog = CustomFog.get();
            if (customfog != null && customfog.paintsVanilla() && customfog.affectSky.getValue()) {
                this.innerMw.zenith.lerp(this.innerMw.horizon, customfog.domeZenith());
            }
        }

        float f3 = (Float)environmentattributeinterpolator.get(EnvironmentAttributes.SUN_ANGLE_VISUAL, var4) * (float) (Math.PI / 180.0);
        float f4 = MathHelper.cos((double)f3);
        float f = f4 < 0.0F ? -1.0F : 1.0F;
        float f1 = MathHelper.clamp(Math.abs(f4) * 5.0F, 0.0F, 1.0F) * (1.0F - 0.85F * var3) * this.floatValue;
        this.innerMw.sunDirection.set(-MathHelper.sin((double)f3) * f, f4 * f, 0.0F, f4 < 0.0F ? f1 * 0.45F : f1);
        if (f4 < 0.0F) {
            this.innerMw.sunColor.set(0.62F, 0.74F, 1.0F, 0.0F);
        } else {
            float f2 = 1.0F - MathHelper.clamp(f4 * 2.2F, 0.0F, 1.0F);
            this.innerMw.sunColor.set(1.0F, MathHelper.lerp(f2, 0.96F, 0.66F), MathHelper.lerp(f2, 0.88F, 0.36F), 0.0F);
        }
    }

    private boolean priv_qkl() {
        return this.walkAnimation.getValue() || this.jumpAnimation.getValue();
    }

    private void priv_skl(Vec3d var1) {
        double d0 = var1.x - this.vec3d.x;
        double d1 = var1.z - this.vec3d.z;
        double d2 = Math.sqrt(d0 * d0 + d1 * d1);
        if (!(d2 < 0.01)) {
            this.doubleValue2 += d2;
            if (!(this.doubleValue2 < (mc.player.isSprinting() ? 1.15 : 0.85))) {
                this.doubleValue2 = 0.0;
                this.flag = !this.flag;
                double d3 = this.flag ? 0.17 : -0.17;
                Vec3d vec3dx = new Vec3d(var1.x - d1 / d2 * d3, var1.y, var1.z + d0 / d2 * d3);
                float f = (float)MathHelper.clamp(d2 / 0.22, 0.45, 1.4) * (mc.player.isSneaking() ? 0.5F : 1.0F);
                this.priv_xkl(
                    vec3dx,
                    this.stepSize.getValue() * (0.7F + 0.3F * f),
                    this.stepHeight.getValue() * f,
                    this.walkStyle.getIndex(),
                    1.3F + 0.12F * this.stepSize.getValue()
                );
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_hd(Vec3d pos, long startMs, float radius, float amplitude, int animation, long lifeMs) {
    }
}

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
    private static final int INT_VALUE_194 = 10277862;
    private static final float FLOAT_VALUE_153 = 0.18F;
    private static final float FLOAT_VALUE_154 = 6.0F;
    private static final float FLOAT_VALUE_155 = 0.6F;
    private static final int INT_VALUE_195 = 3;
    private static final int INT_VALUE_196 = 0;
    private static final double DOUBLE_VALUE_135 = 0.85;
    private static final double DOUBLE_VALUE_136 = 1.15;
    private static final double DOUBLE_VALUE_137 = 0.17;
    private static final double DOUBLE_VALUE_138 = 0.22;
    private static final double DOUBLE_VALUE_139 = 0.5;
    private static WetWorld instance;
    private static final double DOUBLE_VALUE_140 = 1024.0;
    private static final double DOUBLE_VALUE_141 = 120.0;
    private final WetWorldRenderer.Inner_mw innerMw = new WetWorldRenderer.Inner_mw();
    private double doubleValue35;
    private long lastTime61;
    private float floatValue53 = -1.0F;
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
    public final NumberSetting waveRefraction = new NumberSetting(this, "Wave refraction", 1.0F, 0.0F, 3.0F, 0.05F).setVisible(this::hasRipples);
    public final ModeSetting waveTint = new ModeSetting(this, "Wave tint", "Normal", "Custom").setVisible(this::hasRipples);
    public final ColorSetting waveColor = new ColorSetting(this, "Wave color", -11552513).setVisible(() -> this.waveTint.is("Custom"));
    public final NumberSetting waveTintAmount = new NumberSetting(this, "Wave tint amount", 0.35F, 0.05F, 1.0F, 0.05F)
        .setVisible(() -> this.waveTint.is("Custom"));
    private final List<WetWorld.Data_hd> list49 = new ArrayList<>();
    private Vec3d entityPos6;
    private double doubleValue36;
    private boolean flag142;
    private boolean flag143 = true;
    private double doubleValue37;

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

    public void renderWetWorld(Matrix4f matrix, Vector4f vector4f, float tickProgress) {
        if (this.isEnabled() && mc.world != null && mc.player != null) {
            float rainGradient = MathHelper.clamp(mc.world.getRainGradient(tickProgress), 0.0F, 1.0F);
            if (!this.rainOnly.getValue() || !(rainGradient <= 0.01F)) {
                Camera camera = mc.gameRenderer.getCamera();
                if (camera.getSubmersionType() == CameraSubmersionType.NONE) {
                    float rainGradient2 = this.rainOnly.getValue() ? rainGradient : 1.0F;
                    float frameDelta = this.frameDelta();
                    this.innerMw.projection.set(matrix);
                    this.innerMw.inverseProjection.set(matrix).invert();
                    this.innerMw.viewRotation.rotation(camera.getRotation());
                    Vec3d cameraPos = camera.getCameraPos();
                    this.innerMw
                        .camera
                        .set(
                            (float)MathHelper.floorMod(cameraPos.x, 1024.0),
                            (float)cameraPos.y,
                            (float)MathHelper.floorMod(cameraPos.z, 1024.0),
                            this.exposure(camera, frameDelta)
                        );
                    this.innerMw
                        .surface
                        .set(
                            this.reflectionStrength.getValue() * this.wetness.getValue() * 1.15F * rainGradient2,
                            MathHelper.clamp(this.darkening.getValue() * (0.4F + 0.6F * this.wetness.getValue()), 0.0F, 0.8F) * rainGradient2,
                            this.puddles.getValue(),
                            0.0F
                        );
                    this.innerMw.high = WetWorldRenderer.Quality.values()[this.getQualityIndex()];
                    this.innerMw.ripples = this.ripples.getValue();
                    this.applyFog(rainGradient);
                    this.applyFogColor(camera, vector4f, rainGradient, tickProgress);
                    WetWorldRenderer.render(this.innerMw);
                }
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            boolean flagx = mc.player.isOnGround() && !mc.player.isTouchingWater() && !mc.player.isInLava();
            Vec3d entityPos = mc.player.getEntityPos();
            if (this.isActive(1.0F)) {
                if (this.walkAnimation.getValue() && flagx && this.flag143 && this.entityPos6 != null) {
                    this.updateFootsteps(entityPos);
                }

                if (this.jumpAnimation.getValue() && flagx && !this.flag143) {
                    float clamped = (float)MathHelper.clamp(-this.doubleValue37 / 0.5, 0.35, 1.8);
                    this.addRipple(
                        entityPos,
                        this.splashSize.getValue() * (0.75F + 0.25F * clamped),
                        this.splashHeight.getValue() * clamped,
                        3 + this.jumpStyle.getIndex(),
                        1.7F + 0.15F * this.splashSize.getValue()
                    );
                }
            }

            this.doubleValue37 = mc.player.getVelocity().y;
            this.flag143 = flagx;
            this.entityPos6 = entityPos;
        }
    }

    @Subscribe
    public void onJump(JumpEvent jumpEvent) {
        if (mc.player != null && mc.world != null && this.jumpAnimation.getValue() && this.isActive(1.0F)) {
            this.addRipple(mc.player.getEntityPos(), this.splashSize.getValue() * 0.45F, this.splashHeight.getValue() * 0.3F, 0, 1.3F);
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.floatValue53 = -1.0F;
        this.resetState();
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            long now = System.currentTimeMillis();
            this.list49.removeIf(data -> now - data.startMs() > data.lifeMs());
            if (!this.list49.isEmpty() && this.isActive(renderEvent.getTickDelta())) {
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                ArrayList list = new ArrayList(this.list49.size());

                for (WetWorld.Data_hd data : this.list49) {
                    float ageSeconds = (float)(now - data.startMs()) / 1000.0F;
                    float f1 = (float)(now - data.startMs()) / (float)data.lifeMs();
                    float fade = (float)Math.pow((double)(1.0F - f1), 1.3) * Math.min(1.0F, ageSeconds * 20.0F);
                    list.add(
                        JumpWavesRenderer.splash(
                            data.pos(), cameraPos, data.radius(), ageSeconds, data.amplitude(), data.animation(), fade
                        )
                    );
                }

                boolean flagx = this.waveTint.is("Custom");
                JumpWavesRenderer.Data_mu data = new JumpWavesRenderer.Data_mu(
                    this.waveRefraction.getValue(),
                    6.0F,
                    flagx ? this.waveColor.getValue() : 10277862,
                    flagx ? this.waveTintAmount.getValue() : 0.18F,
                    0.6F,
                    this.droplets.getValue().intValue()
                );
                JumpWavesRenderer.renderWater(
                    list, data, renderEvent.getMatrixStack().peek().getPositionMatrix(), renderEvent.getProjectionMatrix()
                );
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
        this.floatValue53 = -1.0F;
        WetWorldRenderer.releaseTextures();
    }

    private float exposure(Camera camera, float frameDelta) {
        float f = mc.world.getDimension().hasSkyLight() ? (float)mc.world.getLightLevel(LightType.SKY, camera.getBlockPos()) / 15.0F : 0.0F;
        this.floatValue53 = this.floatValue53 < 0.0F ? f : this.floatValue53 + (f - this.floatValue53) * (1.0F - (float)Math.exp((double)(-3.0F * frameDelta)));
        return this.floatValue53;
    }

    private float frameDelta() {
        long now = System.nanoTime();
        float f = this.lastTime61 == 0L ? 0.0F : Math.min((float)(now - this.lastTime61) / 1.0E9F, 0.5F);
        this.lastTime61 = now;
        this.doubleValue35 = (this.doubleValue35 + (double)(f * this.rippleSpeed.getValue())) % 120.0;
        return f;
    }

    private boolean isActive(float tickDelta) {
        return !this.rainOnly.getValue() || mc.world.getRainGradient(tickDelta) > 0.01F;
    }

    private void applyFog(float rainGradient) {
        CustomFog customFog = CustomFog.get();
        float environmentalEnd = (float)mc.options.getClampedViewDistance() * 16.0F;
        float f1 = environmentalEnd * 0.75F;
        if (customFog != null && customFog.paintsVanilla()) {
            float distance = customFog.distance.getValue();
            environmentalEnd = Math.min(environmentalEnd, Math.max(4.0F, distance));
            f1 = Math.min(customFog.fogStart(environmentalEnd, distance), environmentalEnd - 1.0F);
        }

        this.innerMw.fog.set(f1, environmentalEnd, rainGradient, (float)this.doubleValue35);
    }

    private void addRipple(Vec3d pos, float radius, float amplitude, int animation, float var5) {
        if (this.list49.size() >= 16) {
            this.list49.remove(0);
        }

        this.list49.add(new WetWorld.Data_hd(pos, System.currentTimeMillis(), radius, amplitude, animation, (long)(var5 * 1000.0F)));
    }

    private void resetState() {
        this.list49.clear();
        this.entityPos6 = null;
        this.doubleValue36 = 0.0;
        this.flag143 = true;
        this.doubleValue37 = 0.0;
    }

    private void applyFogColor(Camera camera, Vector4f vector4f, float rainGradient, float tickProgress) {
        EnvironmentAttributeInterpolator environmentAttributeInterpolator = camera.getEnvironmentAttributeInterpolator();
        this.innerMw.horizon.set(vector4f.x, vector4f.y, vector4f.z, 0.0F);
        if (ShaderSky.replacesVanilla()) {
            this.innerMw.zenith.set(this.innerMw.horizon).mul(0.85F);
        } else {
            int i = (Integer)environmentAttributeInterpolator.get(EnvironmentAttributes.SKY_COLOR_VISUAL, tickProgress);
            this.innerMw.zenith.set((float)(i >> 16 & 0xFF) / 255.0F, (float)(i >> 8 & 0xFF) / 255.0F, (float)(i & 0xFF) / 255.0F, 0.0F);
            CustomFog customFog = CustomFog.get();
            if (customFog != null && customFog.paintsVanilla() && customFog.affectSky.getValue()) {
                this.innerMw.zenith.lerp(this.innerMw.horizon, customFog.domeZenith());
            }
        }

        float f3 = (Float)environmentAttributeInterpolator.get(EnvironmentAttributes.SUN_ANGLE_VISUAL, tickProgress) * (float) (Math.PI / 180.0);
        float cos = MathHelper.cos((double)f3);
        float f = cos < 0.0F ? -1.0F : 1.0F;
        float f1 = MathHelper.clamp(Math.abs(cos) * 5.0F, 0.0F, 1.0F) * (1.0F - 0.85F * rainGradient) * this.floatValue53;
        this.innerMw.sunDirection.set(-MathHelper.sin((double)f3) * f, cos * f, 0.0F, cos < 0.0F ? f1 * 0.45F : f1);
        if (cos < 0.0F) {
            this.innerMw.sunColor.set(0.62F, 0.74F, 1.0F, 0.0F);
        } else {
            float inverseClamped = 1.0F - MathHelper.clamp(cos * 2.2F, 0.0F, 1.0F);
            this.innerMw.sunColor.set(1.0F, MathHelper.lerp(inverseClamped, 0.96F, 0.66F), MathHelper.lerp(inverseClamped, 0.88F, 0.36F), 0.0F);
        }
    }

    private boolean hasRipples() {
        return this.walkAnimation.getValue() || this.jumpAnimation.getValue();
    }

    private void updateFootsteps(Vec3d entityPos) {
        double deltaX = entityPos.x - this.entityPos6.x;
        double deltaZ = entityPos.z - this.entityPos6.z;
        double length = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        if (!(length < 0.01)) {
            this.doubleValue36 += length;
            if (!(this.doubleValue36 < (mc.player.isSprinting() ? 1.15 : 0.85))) {
                this.doubleValue36 = 0.0;
                this.flag142 = !this.flag142;
                double d3 = this.flag142 ? 0.17 : -0.17;
                Vec3d entityPos2 = new Vec3d(entityPos.x - deltaZ / length * d3, entityPos.y, entityPos.z + deltaX / length * d3);
                float f = (float)MathHelper.clamp(length / 0.22, 0.45, 1.4) * (mc.player.isSneaking() ? 0.5F : 1.0F);
                this.addRipple(
                    entityPos2,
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

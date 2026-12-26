package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.CameraPositionEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.ShockwavePipeline;

@ModuleInfo(
    name = "Explosion Wave",
    desc = "Explosion shockwaves",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class ExplosionWave extends Module {
    public static ExplosionWave INSTANCE;
    public final ModeSetting style = new ModeSetting(this, "Style", "Classic", "Fireball", "Implosion", "Nova");
    public final NumberSetting lifetime = new NumberSetting(this, "Lifetime", 1800.0F, 400.0F, 6000.0F, 100.0F);
    public final NumberSetting radiusScale = new NumberSetting(this, "Radius scale", 1.0F, 0.3F, 4.0F, 0.1F);
    public final BooleanSetting smoke = new BooleanSetting(this, "Smoke", true);
    public final NumberSetting smokeAmount = new NumberSetting(this, "Smoke amount", 60.0F, 10.0F, 200.0F, 5.0F).setVisible(this.smoke::getValue);
    public final BooleanSetting flash = new BooleanSetting(this, "Flash", true).setVisible(() -> this.style.is("Classic"));
    public final BooleanSetting wave = new BooleanSetting(this, "World wave", true);
    public final BooleanSetting screenWave = new BooleanSetting(this, "Screen wave", true);
    public final NumberSetting wavePower = new NumberSetting(this, "Wave power", 26.0F, 0.0F, 60.0F, 1.0F)
        .setVisible(() -> this.wave.getValue() || this.screenWave.getValue());
    public final NumberSetting thickness = new NumberSetting(this, "Wave thickness", 1.0F, 0.3F, 2.5F, 0.05F).setVisible(this.screenWave::getValue);
    public final BooleanSetting chromatic = new BooleanSetting(this, "Chromatic edge", true).setVisible(this.screenWave::getValue);
    public final NumberSetting chromaticPower = new NumberSetting(this, "Chromatic power", 1.5F, 0.2F, 3.0F, 0.1F)
        .setVisible(() -> this.screenWave.getValue() && this.chromatic.getValue());
    public final BooleanSetting screenFlash = new BooleanSetting(this, "Screen flash", true);
    public final NumberSetting screenFlashPower = new NumberSetting(this, "Flash power", 0.5F, 0.1F, 1.0F, 0.05F).setVisible(this.screenFlash::getValue);
    public final NumberSetting maxDistance = new NumberSetting(this, "Max distance", 64.0F, 10.0F, 128.0F, 1.0F);
    public final BooleanSetting shake = new BooleanSetting(this, "Shake", true);
    public final NumberSetting shakePower = new NumberSetting(this, "Shake power", 0.55F, 0.0F, 2.0F, 0.05F).setVisible(this.shake::getValue);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom", "Orange", "Red", "Blue", "Green", "White", "Purple");
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -29670).setVisible(() -> this.colorMode.is("Custom"));
    public final ModeSetting explosionFilter = new ModeSetting(this, "Explosion type", "All", "Only TNT");
    private final List<ExplosionWave.Inner_lk> list17 = new CopyOnWriteArrayList<>();
    private final List<ExplosionWave.Inner_lk> list18 = new CopyOnWriteArrayList<>();
    private static float shakeX = 0.0F;
    private static float shakeY = 0.0F;
    private static float shakeZ = 0.0F;
    private static final RenderPipeline RENDER_PIPELINE_12 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/tnt_wave"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_8 = RenderLayer.of(
        "tnt_wave", RenderSetup.builder(RENDER_PIPELINE_12).expectedBufferSize(8192).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_13 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/tnt_flash"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_9 = RenderLayer.of(
        "tnt_flash", RenderSetup.builder(RENDER_PIPELINE_13).expectedBufferSize(8192).build()
    );
    private final BufferAllocator bufferAllocator17 = new BufferAllocator(262144);
    private final ShockwavePipeline shockwavePipeline = new ShockwavePipeline();
    private float floatValue18;
    private float floatValue19;
    private float floatValue20;
    private float floatValue21;
    private float floatValue22;
    private float floatValue23;
    private float floatValue24;
    private float floatValue25;
    private static final int INT_VALUE_111 = 34;
    private static final int INT_VALUE_112 = 22;

    public ExplosionWave() {
        INSTANCE = this;
    }

    public static ExplosionWave get() {
        return Modules.get(ExplosionWave.class);
    }

    @Subscribe
    public void onCameraPosition(CameraPositionEvent cameraPositionEvent) {
        if (this.shake.getValue() && (shakeX != 0.0F || shakeY != 0.0F || shakeZ != 0.0F)) {
            cameraPositionEvent.setPos(cameraPositionEvent.getPos().add((double)shakeX, (double)shakeY, (double)shakeZ));
        }
    }

    private void renderImplosion(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, ExplosionWave.Inner_lk inner, float var5, int currentColor) {
        Random random = new Random(inner.seed);
        int i = currentColor >> 16 & 0xFF;
        int j = currentColor >> 8 & 0xFF;
        int k = currentColor & 0xFF;
        float radius = inner.radius;
        float f1 = 0.35F;
        if (var5 < f1) {
            float f10 = var5 / f1;
            float f11 = radius * 1.1F * (1.0F - f10 * f10);
            int i1 = (int)((0.3F + 0.7F * f10) * 255.0F);

            for (int j1 = 0; j1 < 3; j1++) {
                float f12 = random.nextFloat() * 1.2F - 0.6F;
                float f14 = random.nextFloat() * (float) (Math.PI * 2);
                this.renderOrbitRing(buffer, positionMatrix, cameraPos, inner, f11, 0.1F, f12, f14, i, j, k, i1);
            }

            for (int k1 = 0; k1 < 22; k1++) {
                float f13 = random.nextFloat() * 2.0F - 1.0F;
                float f15 = random.nextFloat() * 2.0F - 1.0F;
                float f16 = random.nextFloat() * 2.0F - 1.0F;
                float length = Math.max(0.05F, (float)Math.sqrt((double)(f13 * f13 + f15 * f15 + f16 * f16)));
                float f9 = radius * (1.0F - f10) * (0.8F + random.nextFloat() * 0.5F);
                this.renderRibbonSegment(
                    buffer,
                    positionMatrix,
                    cameraPos,
                    inner,
                    f13 / length * f9,
                    f15 / length * f9,
                    f16 / length * f9,
                    f13 / length,
                    f15 / length,
                    f16 / length,
                    0.5F * (1.0F - f10) + 0.1F,
                    0.04F,
                    i,
                    j,
                    k,
                    i1
                );
            }

            this.renderGlowDisc(buffer, positionMatrix, cameraPos, inner, 0.0F, 0.0F, 0.0F, radius * 0.18F * f10 + 0.05F, 255, 255, 255, (int)(f10 * 200.0F), 0);
        } else {
            float f2 = (var5 - f1) / (1.0F - f1);
            float f3 = 1.0F - (1.0F - f2) * (1.0F - f2) * (1.0F - f2);
            float f4 = 1.0F - f2;
            this.renderGlowDisc(
                buffer,
                positionMatrix,
                cameraPos,
                inner,
                0.0F,
                0.0F,
                0.0F,
                radius * (0.3F + 0.6F * f3),
                lerpColor(i, 255, 0.5F),
                lerpColor(j, 255, 0.5F),
                lerpColor(k, 255, 0.5F),
                (int)(f4 * f4 * 230.0F),
                0
            );
            this.renderOrbitRing(buffer, positionMatrix, cameraPos, inner, radius * 1.3F * f3, 0.25F * f4 + 0.05F, 0.0F, 0.0F, i, j, k, (int)(f4 * 230.0F));

            for (int l = 0; l < 16; l++) {
                float f5 = random.nextFloat() * 2.0F - 1.0F;
                float f6 = random.nextFloat() * 1.4F - 0.4F;
                float f7 = random.nextFloat() * 2.0F - 1.0F;
                float length = Math.max(0.05F, (float)Math.sqrt((double)(f5 * f5 + f6 * f6 + f7 * f7)));
                this.renderRibbonSegment(buffer, positionMatrix, cameraPos, inner, 0.0F, 0.0F, 0.0F, f5 / length, f6 / length, f7 / length, radius * 0.9F * f3, 0.09F * f4, i, j, k, (int)(f4 * 255.0F));
            }
        }
    }

    private void renderNova(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, ExplosionWave.Inner_lk inner, float var5, int currentColor) {
        Random random = new Random(inner.seed);
        int i = currentColor >> 16 & 0xFF;
        int j = currentColor >> 8 & 0xFF;
        int k = currentColor & 0xFF;
        float radius = inner.radius;
        float f1 = 1.0F - (1.0F - var5) * (1.0F - var5);
        float f2 = (float)Math.pow((double)(1.0F - var5), 1.5);

        for (int l = 0; l < 3; l++) {
            float f3 = (float)(l - 1) * 0.45F + (random.nextFloat() - 0.5F) * 0.2F;
            float f4 = random.nextFloat() * (float) (Math.PI * 2);
            this.renderOrbitRing(buffer, positionMatrix, cameraPos, inner, radius * 1.2F * f1 * (0.8F + (float)l * 0.15F), 0.18F * (1.0F - var5) + 0.05F, f3, f4, i, j, k, (int)(f2 * 255.0F));
        }

        this.renderGlowSphere(buffer, positionMatrix, cameraPos, inner, radius * 0.9F * Math.min(1.0F, f1 * 1.3F), i, j, k, (int)((1.0F - var5) * 70.0F));
        float f8 = 1.0F - (float)Math.pow((double)(1.0F - Math.min(1.0F, var5 * 3.0F)), 3.0);

        for (int i1 = 0; i1 < 12; i1++) {
            float f10 = random.nextFloat() * 2.0F - 1.0F;
            float f5 = random.nextFloat() * 0.9F + 0.1F;
            float f6 = random.nextFloat() * 2.0F - 1.0F;
            float length = Math.max(0.05F, (float)Math.sqrt((double)(f10 * f10 + f5 * f5 + f6 * f6)));
            this.renderRibbonSegment(
                buffer,
                positionMatrix,
                cameraPos,
                inner,
                0.0F,
                0.0F,
                0.0F,
                f10 / length,
                f5 / length,
                f6 / length,
                radius * 1.4F * f8 * (1.0F - var5),
                0.12F,
                lerpColor(i, 255, 0.4F),
                lerpColor(j, 255, 0.4F),
                lerpColor(k, 255, 0.4F),
                (int)(f2 * 255.0F)
            );
        }

        float clamped = MathHelper.clamp(1.0F - var5 * 4.0F, 0.0F, 1.0F);
        if (clamped > 0.0F) {
            this.renderGlowDisc(buffer, positionMatrix, cameraPos, inner, 0.0F, 0.0F, 0.0F, radius * 0.5F, 255, 255, 255, (int)(clamped * clamped * 220.0F), 0);
        }
    }

    private void spawnParticles(ExplosionWave.Inner_lk inner) {
        if (mc.world != null && mc.particleManager != null) {
            ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
            int smokeAmount = this.smokeAmount.getValue().intValue();
            float f = inner.radius * 0.7F;

            for (int j = 0; j < smokeAmount; j++) {
                double d0 = threadLocalRandom.nextDouble(-1.0, 1.0);
                double d2 = threadLocalRandom.nextDouble(-1.0, 1.0);
                double d4 = threadLocalRandom.nextDouble(-0.3, 1.0);
                double length = Math.sqrt(d0 * d0 + d4 * d4 + d2 * d2);
                if (length < 0.001) {
                    length = 1.0;
                }

                d0 /= length;
                d4 /= length;
                d2 /= length;
                double d8 = inner.x + d0 * (double)f * 0.35;
                double d9 = inner.y + d4 * (double)f * 0.35;
                double d10 = inner.z + d2 * (double)f * 0.35;
                double d11 = 0.35 + threadLocalRandom.nextDouble() * 0.55;
                boolean flag = threadLocalRandom.nextFloat() < 0.45F;
                SimpleParticleType simpleParticleType = flag ? ParticleTypes.LARGE_SMOKE : ParticleTypes.CAMPFIRE_COSY_SMOKE;
                this.addParticle(simpleParticleType, d8, d9, d10, d0 * d11, d4 * d11 + 0.12, d2 * d11);
            }

            int k = Math.max(6, smokeAmount / 4);

            for (int l = 0; l < k; l++) {
                double d1 = threadLocalRandom.nextDouble(-1.0, 1.0);
                double d3 = threadLocalRandom.nextDouble(-0.2, 1.0);
                double d5 = threadLocalRandom.nextDouble(-1.0, 1.0);
                double d7 = 0.25 + threadLocalRandom.nextDouble() * 0.4;
                this.addParticle(
                    threadLocalRandom.nextBoolean() ? ParticleTypes.FLAME : ParticleTypes.LAVA,
                    inner.x + d1 * (double)f * 0.3,
                    inner.y + d3 * (double)f * 0.3,
                    inner.z + d5 * (double)f * 0.3,
                    d1 * d7,
                    d3 * d7 + 0.1,
                    d5 * d7
                );
            }
        }
    }

    private static float explosionRadius(ExplosionS2CPacket explosionS2CPacket) {
        String s = String.valueOf(explosionS2CPacket.explosionParticle());
        return !s.contains("explosion_emitter") && !s.contains("ExplosionEmitter") ? 2.0F : 4.0F;
    }

    private void renderFlash(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, ExplosionWave.Inner_lk inner, float var5, int currentColor) {
        float f = var5 * inner.radius;
        float f1 = (float)Math.pow((double)(1.0F - var5), 1.6) * 0.85F;
        if (!(f1 <= 0.01F) && !(f <= 0.05F)) {
            int i = currentColor >> 16 & 0xFF;
            int j = currentColor >> 8 & 0xFF;
            int k = currentColor & 0xFF;
            byte b0 = 96;

            for (int l = 0; l < 2; l++) {
                float f2 = l == 0 ? 0.3F : 0.75F;
                float f3 = l == 0 ? f1 : f1 * 0.35F;
                int i1 = (int)(f3 * 255.0F);
                if (i1 > 0) {
                    float f4 = Math.max(0.01F, f - f2);
                    float f5 = f + f2;

                    for (int j1 = 0; j1 < b0; j1++) {
                        float f6 = (float)((double)j1 * Math.PI * 2.0 / (double)b0);
                        float f7 = (float)((double)(j1 + 1) * Math.PI * 2.0 / (double)b0);
                        float cos = (float)Math.cos((double)f6);
                        float sin = (float)Math.sin((double)f6);
                        float cos2 = (float)Math.cos((double)f7);
                        float sin2 = (float)Math.sin((double)f7);
                        this.putVertex(buffer, positionMatrix, cameraPos, inner, cos * f4, 0.04F, sin * f4, i, j, k, i1);
                        this.putVertex(buffer, positionMatrix, cameraPos, inner, cos * f5, 0.04F, sin * f5, i, j, k, i1);
                        this.putVertex(buffer, positionMatrix, cameraPos, inner, cos2 * f5, 0.04F, sin2 * f5, i, j, k, i1);
                        this.putVertex(buffer, positionMatrix, cameraPos, inner, cos2 * f4, 0.04F, sin2 * f4, i, j, k, i1);
                    }
                }
            }
        }
    }

    public static float shakeZ() {
        return shakeZ;
    }

    private void renderLightning(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, ExplosionWave.Inner_lk inner, float var5) {
        if (!(var5 < 0.12F)) {
            Random random = new Random(inner.seed);
            float radius = inner.radius;
            float f1 = MathHelper.clamp((var5 - 0.12F) / 0.25F, 0.0F, 1.0F) * (1.0F - var5);

            for (int i = 0; i < 34; i++) {
                float[] afloat = randomDirection(random, radius, var5);
                float halfRadius = afloat[3] * 1.35F;
                int j = 38 + random.nextInt(30);
                int k = (int)(f1 * 0.55F * 255.0F);
                this.renderGlowDisc(buffer, positionMatrix, cameraPos, inner, afloat[0], afloat[1] + var5 * radius * 0.45F, afloat[2], halfRadius, j, j, j, k, k / 3);
            }
        }
    }

    private void renderFireball(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, ExplosionWave.Inner_lk inner, float var5) {
        Random random = new Random(inner.seed);
        float radius = inner.radius;
        float f1 = 1.0F - var5;

        for (int i = 0; i < 34; i++) {
            float[] afloat = randomDirection(random, radius, var5);
            float clamped = MathHelper.clamp(1.0F - var5 * 2.4F - random.nextFloat() * 0.25F, 0.0F, 1.0F);
            if (!(clamped <= 0.02F)) {
                float f3 = 1.0F;
                float clamped2 = MathHelper.clamp(0.18F + clamped * 0.85F, 0.0F, 1.0F);
                float clamped3 = MathHelper.clamp((clamped - 0.6F) * 1.6F, 0.0F, 1.0F);
                int j = (int)(clamped * f1 * 0.85F * 255.0F);
                this.renderGlowDisc(
                    buffer, positionMatrix, cameraPos, inner, afloat[0], afloat[1], afloat[2], afloat[3], (int)(f3 * 255.0F), (int)(clamped2 * 255.0F), (int)(clamped3 * 255.0F), j, 0
                );
            }
        }

        float clamped = MathHelper.clamp(1.0F - var5 * 5.0F, 0.0F, 1.0F);
        if (clamped > 0.0F) {
            this.renderGlowDisc(buffer, positionMatrix, cameraPos, inner, 0.0F, 0.0F, 0.0F, radius * (0.35F + (1.0F - clamped) * 0.5F), 255, 240, 200, (int)(clamped * clamped * 230.0F), 0);
        }

        for (int l = 0; l < 22; l++) {
            float f15 = random.nextFloat() * 2.0F - 1.0F;
            float f16 = random.nextFloat() * 1.2F - 0.2F;
            float f17 = random.nextFloat() * 2.0F - 1.0F;
            float length = Math.max(0.05F, (float)Math.sqrt((double)(f15 * f15 + f16 * f16 + f17 * f17)));
            float f19 = radius * (1.1F + random.nextFloat() * 1.3F);
            float f6 = var5 * 1.6F;
            float f7 = f15 / length * f19 * f6;
            float f8 = f16 / length * f19 * f6 - 4.9F * f6 * f6;
            float f9 = f17 / length * f19 * f6;
            float f10 = f15 / length * f19;
            float f11 = f16 / length * f19 - 9.8F * f6;
            float f12 = f17 / length * f19;
            float length2 = Math.max(0.01F, (float)Math.sqrt((double)(f10 * f10 + f11 * f11 + f12 * f12)));
            int k = (int)(MathHelper.clamp(1.0F - var5 * 1.8F, 0.0F, 1.0F) * 255.0F);
            if (k > 2) {
                this.renderRibbonSegment(buffer, positionMatrix, cameraPos, inner, f7, f8, f9, -f10 / length2, -f11 / length2, -f12 / length2, 0.35F, 0.035F, 255, 170, 60, k);
            }
        }
    }

    private void renderShockwave(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, ExplosionWave.Inner_lk inner, float var5) {
        float clamped = MathHelper.clamp(var5 * 2.5F, 0.0F, 1.0F);
        if (!(clamped >= 1.0F)) {
            float f1 = (0.4F + clamped * 1.3F) * inner.radius * 0.32F;
            float f2 = (1.0F - clamped) * (1.0F - clamped) * 0.7F;
            int i = (int)(f2 * 255.0F);
            if (i > 0) {
                float[] afloat = new float[]{1.0F, 0.95F, 0.8F};
                float[] afloat1 = new float[]{1.0F, 0.55F, 0.12F};
                byte b0 = 12;
                byte b1 = 36;

                for (int j = 0; j < b0; j++) {
                    float f3 = ((float)j / (float)b0 - 0.5F) * (float) Math.PI;
                    float f4 = ((float)(j + 1) / (float)b0 - 0.5F) * (float) Math.PI;
                    float f5 = MathHelper.sin((double)f3) * f1;
                    float f6 = MathHelper.sin((double)f4) * f1;
                    float f7 = MathHelper.cos((double)f3) * f1;
                    float f8 = MathHelper.cos((double)f4) * f1;
                    float f9 = Math.abs((float)j / (float)(b0 - 1) - 0.5F) * 2.0F;
                    float f10 = MathHelper.lerp(f9, afloat[0], afloat1[0]);
                    float f11 = MathHelper.lerp(f9, afloat[1], afloat1[1]);
                    float f12 = MathHelper.lerp(f9, afloat[2], afloat1[2]);
                    int k = (int)(f10 * 255.0F);
                    int l = (int)(f11 * 255.0F);
                    int i1 = (int)(f12 * 255.0F);

                    for (int j1 = 0; j1 < b1; j1++) {
                        float f13 = (float)((double)j1 * Math.PI * 2.0 / (double)b1);
                        float f14 = (float)((double)(j1 + 1) * Math.PI * 2.0 / (double)b1);
                        float cos = (float)Math.cos((double)f13);
                        float sin = (float)Math.sin((double)f13);
                        float cos2 = (float)Math.cos((double)f14);
                        float sin2 = (float)Math.sin((double)f14);
                        this.putVertex(buffer, positionMatrix, cameraPos, inner, cos * f7, f5, sin * f7, k, l, i1, i);
                        this.putVertex(buffer, positionMatrix, cameraPos, inner, cos * f8, f6, sin * f8, k, l, i1, i);
                        this.putVertex(buffer, positionMatrix, cameraPos, inner, cos2 * f8, f6, sin2 * f8, k, l, i1, i);
                        this.putVertex(buffer, positionMatrix, cameraPos, inner, cos2 * f7, f5, sin2 * f7, k, l, i1, i);
                    }
                }
            }
        }
    }

    public static float shakeX() {
        return shakeX;
    }

    public static void clearShake() {
        shakeX = 0.0F;
        shakeY = 0.0F;
        shakeZ = 0.0F;
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            case "Orange", "Оранжевый" -> -29670;
            case "Red", "Красный" -> -48060;
            case "Blue", "Синий" -> -12303105;
            case "Green", "Зелёный" -> -12255420;
            case "White", "Белый" -> -1;
            case "Purple", "Фиолетовый" -> -6258433;
            default -> GlassTheme.getVisualColor();
        };
    }

    public static float shakeY() {
        return shakeY;
    }

    private static String explosionKind(ExplosionS2CPacket explosionS2CPacket) {
        String s = String.valueOf(explosionS2CPacket.explosionSound()).toLowerCase();
        return s.contains("wind") ? "wind_charge" : "tnt";
    }

    private void addParticle(ParticleEffect particleEffect, double var2, double var4, double var6, double var8, double var10, double var12) {
        try {
            ParticleManager particleManager = mc.particleManager;
            if (particleManager == null) {
                return;
            }

            particleManager.addParticle(particleEffect, var2, var4, var6, var8, var10, var12);
        } catch (Throwable throwable) {
        }
    }

    private void updateCameraAxes() {
        Camera camera = mc.gameRenderer.getCamera();
        float yaw = (float)Math.toRadians((double)camera.getYaw());
        float pitch = (float)Math.toRadians((double)camera.getPitch());
        float cos = MathHelper.cos((double)pitch);
        float sin = MathHelper.sin((double)pitch);
        float cos2 = MathHelper.cos((double)yaw);
        float sin2 = MathHelper.sin((double)yaw);
        this.floatValue18 = -cos2;
        this.floatValue19 = -sin2;
        this.floatValue20 = sin2 * sin;
        this.floatValue21 = -cos;
        this.floatValue22 = -cos2 * sin;
        this.floatValue23 = -sin2 * cos;
        this.floatValue24 = -sin;
        this.floatValue25 = cos2 * cos;
    }

    private float[] projectToScreen(ExplosionWave.Inner_lk inner, int scaledWidth, int scaledHeight) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d cameraPos = camera.getCameraPos();
        double deltaX = inner.x - cameraPos.x;
        double deltaY = inner.y - cameraPos.y;
        double deltaZ = inner.z - cameraPos.z;
        Quaternionf rotation = camera.getRotation();
        Quaternionf quaternionf = new Quaternionf(rotation).conjugate();
        Vector3f vector3f = new Vector3f((float)deltaX, (float)deltaY, (float)deltaZ);
        quaternionf.transform(vector3f);
        float f = -vector3f.z;
        if (f <= 0.05F) {
            return null;
        } else {
            float fov = (float)((Integer)mc.options.getFov().getValue()).intValue();
            float f2 = 1.0F / (float)Math.tan(Math.toRadians((double)fov) / 2.0);
            float f3 = (float)scaledWidth / (float)scaledHeight;
            float f4 = vector3f.x * f2 / f3 / f;
            float f5 = vector3f.y * f2 / f;
            if (!(f4 < -1.6F) && !(f4 > 1.6F) && !(f5 < -1.6F) && !(f5 > 1.6F)) {
                float f6 = (f4 * 0.5F + 0.5F) * (float)scaledWidth;
                float f7 = (1.0F - (f5 * 0.5F + 0.5F)) * (float)scaledHeight;
                return new float[]{f6, f7};
            } else {
                return null;
            }
        }
    }

    private void putVertex(
        VertexConsumer buffer,
        Matrix4f positionMatrix,
        Vec3d cameraPos,
        ExplosionWave.Inner_lk inner,
        float var5,
        float var6,
        float var7,
        int var8,
        int var9,
        int var10,
        int var11
    ) {
        buffer.vertex(
                positionMatrix,
                (float)(inner.x + (double)var5 - cameraPos.x),
                (float)(inner.y + (double)var6 - cameraPos.y),
                (float)(inner.z + (double)var7 - cameraPos.z)
            )
            .color(var8, var9, var10, var11);
    }

    private static int lerpColor(int var0, int var1, float var2) {
        return Math.round((float)var0 + (float)(var1 - var0) * var2);
    }

    private void renderGlowDisc(
        VertexConsumer buffer,
        Matrix4f positionMatrix,
        Vec3d cameraPos,
        ExplosionWave.Inner_lk inner,
        float var5,
        float var6,
        float var7,
        float halfRadius,
        int var9,
        int var10,
        int var11,
        int var12,
        int var13
    ) {
        if (var12 > 1 || var13 > 1) {
            byte b0 = 14;

            for (int i = 0; i < b0; i++) {
                float f = (float) (Math.PI * 2) * (float)i / (float)b0;
                float f1 = (float) (Math.PI * 2) * (float)(i + 1) / (float)b0;
                float f2 = MathHelper.cos((double)f) * halfRadius;
                float f3 = MathHelper.sin((double)f) * halfRadius;
                float f4 = MathHelper.cos((double)f1) * halfRadius;
                float f5 = MathHelper.sin((double)f1) * halfRadius;
                this.putVertex(buffer, positionMatrix, cameraPos, inner, var5, var6, var7, var9, var10, var11, var12);
                this.putVertex(
                    buffer,
                    positionMatrix,
                    cameraPos,
                    inner,
                    var5 + this.floatValue18 * f2 + this.floatValue20 * f3,
                    var6 + this.floatValue21 * f3,
                    var7 + this.floatValue19 * f2 + this.floatValue22 * f3,
                    var9,
                    var10,
                    var11,
                    var13
                );
                this.putVertex(
                    buffer,
                    positionMatrix,
                    cameraPos,
                    inner,
                    var5 + this.floatValue18 * f4 + this.floatValue20 * f5,
                    var6 + this.floatValue21 * f5,
                    var7 + this.floatValue19 * f4 + this.floatValue22 * f5,
                    var9,
                    var10,
                    var11,
                    var13
                );
                this.putVertex(buffer, positionMatrix, cameraPos, inner, var5, var6, var7, var9, var10, var11, var12);
            }
        }
    }

    private void renderGlowSphere(VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, ExplosionWave.Inner_lk inner, float var5, int var6, int var7, int var8, int var9) {
        if (var9 > 1 && !(var5 <= 0.05F)) {
            byte b0 = 8;
            byte b1 = 32;

            for (int i = 0; i < b0; i++) {
                float f = (float)i / (float)b0 * (float) (Math.PI / 2);
                float f1 = (float)(i + 1) / (float)b0 * (float) (Math.PI / 2);
                int j = (int)((float)var9 * (1.0F - (float)i / (float)b0 * 0.8F));
                int k = (int)((float)var9 * (1.0F - (float)(i + 1) / (float)b0 * 0.8F));
                float f2 = MathHelper.sin((double)f) * var5;
                float f3 = MathHelper.sin((double)f1) * var5;
                float f4 = MathHelper.cos((double)f) * var5;
                float f5 = MathHelper.cos((double)f1) * var5;

                for (int l = 0; l < b1; l++) {
                    float f6 = (float) (Math.PI * 2) * (float)l / (float)b1;
                    float f7 = (float) (Math.PI * 2) * (float)(l + 1) / (float)b1;
                    float cos = MathHelper.cos((double)f6);
                    float sin = MathHelper.sin((double)f6);
                    float cos2 = MathHelper.cos((double)f7);
                    float sin2 = MathHelper.sin((double)f7);
                    this.putVertex(buffer, positionMatrix, cameraPos, inner, cos * f4, f2, sin * f4, var6, var7, var8, j);
                    this.putVertex(buffer, positionMatrix, cameraPos, inner, cos * f5, f3, sin * f5, var6, var7, var8, k);
                    this.putVertex(buffer, positionMatrix, cameraPos, inner, cos2 * f5, f3, sin2 * f5, var6, var7, var8, k);
                    this.putVertex(buffer, positionMatrix, cameraPos, inner, cos2 * f4, f2, sin2 * f4, var6, var7, var8, j);
                }
            }
        }
    }

    private static float[] randomDirection(Random random, float radius, float var2) {
        float f = random.nextFloat() * 2.0F - 1.0F;
        float f1 = Math.abs(random.nextFloat() * 2.0F - 1.0F) * 0.8F;
        float f2 = random.nextFloat() * 2.0F - 1.0F;
        float length = Math.max(0.05F, (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2)));
        float f4 = 0.5F + random.nextFloat() * 0.5F;
        float f5 = radius * 0.45F * f4 * (1.0F - (float)Math.exp((double)(-var2 * 6.0F)));
        float f6 = var2 * radius * 0.35F;
        float f7 = radius * (0.16F + random.nextFloat() * 0.2F) * (0.6F + var2 * 1.3F);
        return new float[]{f / length * f5, f1 / length * f5 + f6, f2 / length * f5, f7};
    }

    private void renderRibbonSegment(
        VertexConsumer buffer,
        Matrix4f positionMatrix,
        Vec3d cameraPos,
        ExplosionWave.Inner_lk inner,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        int var13,
        int var14,
        int var15,
        int var16
    ) {
        if (var16 > 1 && !(var11 <= 0.01F)) {
            float f = var9 * this.floatValue25 - var10 * this.floatValue24;
            float f1 = var10 * this.floatValue23 - var8 * this.floatValue25;
            float f2 = var8 * this.floatValue24 - var9 * this.floatValue23;
            float length = (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2));
            if (!(length < 1.0E-4F)) {
                f = f / length * var12;
                f1 = f1 / length * var12;
                f2 = f2 / length * var12;
                float f4 = var5 + var8 * var11;
                float f5 = var6 + var9 * var11;
                float f6 = var7 + var10 * var11;
                this.putVertex(buffer, positionMatrix, cameraPos, inner, var5 - f, var6 - f1, var7 - f2, var13, var14, var15, var16);
                this.putVertex(buffer, positionMatrix, cameraPos, inner, var5 + f, var6 + f1, var7 + f2, var13, var14, var15, var16);
                this.putVertex(buffer, positionMatrix, cameraPos, inner, f4, f5, f6, var13, var14, var15, 0);
                this.putVertex(buffer, positionMatrix, cameraPos, inner, f4, f5, f6, var13, var14, var15, 0);
            }
        }
    }

    private void renderScreenDistortion() {
        if (mc.getWindow() != null) {
            int scaledWidth = mc.getWindow().getScaledWidth();
            int scaledHeight = mc.getWindow().getScaledHeight();
            float scaleFactor = (float)mc.getWindow().getScaleFactor();
            long now = System.currentTimeMillis();
            long lifetime = this.lifetime.getValue().longValue();
            ArrayList list = new ArrayList();
            float f1 = 0.0F;

            for (ExplosionWave.Inner_lk inner : this.list17) {
                float clamped = MathHelper.clamp((float)(now - inner.startTime) / (float)lifetime, 0.0F, 1.0F);
                if (!(clamped >= 1.0F)) {
                    if (this.screenFlash.getValue()) {
                        float f3 = (float)(now - inner.startTime) / 180.0F;
                        if (f3 < 1.0F) {
                            float clamped2 = 1.0F;
                            if (mc.player != null) {
                                double length = Math.sqrt(mc.player.squaredDistanceTo(inner.x, inner.y, inner.z));
                                clamped2 = MathHelper.clamp(1.0F - (float)(length / (double)this.maxDistance.getValue().floatValue()), 0.0F, 1.0F);
                            }

                            f1 += (1.0F - f3) * (1.0F - f3) * clamped2;
                        }
                    }

                    if (this.screenWave.getValue()) {
                        float[] afloat = this.projectToScreen(inner, scaledWidth, scaledHeight);
                        if (afloat != null) {
                            float clamped2 = MathHelper.clamp(clamped * 1.8F, 0.0F, 1.0F);
                            if (!(clamped2 >= 1.0F)) {
                                float f13 = (float)Math.max(scaledWidth, scaledHeight) * 0.85F;
                                float f5 = clamped2 * f13;
                                float strength = this.wavePower.getValue() * (1.0F - clamped2) * (1.0F - clamped2);
                                if (!(strength <= 0.2F)) {
                                    float originX = afloat[0] * scaleFactor;
                                    float originY = ((float)scaledHeight - afloat[1]) * scaleFactor;
                                    float thickness = (90.0F + 140.0F * (1.0F - clamped2)) * scaleFactor * this.thickness.getValue();
                                    float chroma = this.chromatic.getValue() ? this.chromaticPower.getValue() * (1.0F - clamped2) : 0.0F;
                                    list.add(new ShockwavePipeline.Data_kb(originX, originY, f5 * scaleFactor, thickness, strength, chroma));
                                    if (list.size() >= 8) {
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }

            float f11 = Math.min(1.0F, f1) * this.screenFlashPower.getValue();
            if (!list.isEmpty() || f11 > 0.01F) {
                this.shockwavePipeline.draw(list, f11);
            }
        }
    }

    private static float[] rotatePoint(float var0, float var1, float cos, float sin, float cos2, float sin2) {
        float f = MathHelper.cos((double)var0) * var1;
        float f1 = MathHelper.sin((double)var0) * var1;
        float f2 = f1 * sin;
        f1 *= cos;
        return new float[]{f * cos2 - f1 * sin2, f2, f * sin2 + f1 * cos2};
    }

    private void renderOrbitRing(
        VertexConsumer buffer,
        Matrix4f positionMatrix,
        Vec3d cameraPos,
        ExplosionWave.Inner_lk inner,
        float var5,
        float var6,
        float var7,
        float var8,
        int var9,
        int var10,
        int var11,
        int var12
    ) {
        if (var12 > 1 && !(var5 <= 0.02F)) {
            float cos = MathHelper.cos((double)var7);
            float sin = MathHelper.sin((double)var7);
            float cos2 = MathHelper.cos((double)var8);
            float sin2 = MathHelper.sin((double)var8);
            byte b0 = 64;
            float f4 = Math.max(0.01F, var5 - var6);
            float f5 = var5 + var6;

            for (int i = 0; i < b0; i++) {
                float f6 = (float) (Math.PI * 2) * (float)i / (float)b0;
                float f7 = (float) (Math.PI * 2) * (float)(i + 1) / (float)b0;
                float[] afloat = rotatePoint(f6, f4, cos, sin, cos2, sin2);
                float[] afloat1 = rotatePoint(f6, f5, cos, sin, cos2, sin2);
                float[] afloat2 = rotatePoint(f7, f5, cos, sin, cos2, sin2);
                float[] afloat3 = rotatePoint(f7, f4, cos, sin, cos2, sin2);
                this.putVertex(buffer, positionMatrix, cameraPos, inner, afloat[0], afloat[1], afloat[2], var9, var10, var11, var12 / 3);
                this.putVertex(buffer, positionMatrix, cameraPos, inner, afloat1[0], afloat1[1], afloat1[2], var9, var10, var11, var12);
                this.putVertex(buffer, positionMatrix, cameraPos, inner, afloat2[0], afloat2[1], afloat2[2], var9, var10, var11, var12);
                this.putVertex(buffer, positionMatrix, cameraPos, inner, afloat3[0], afloat3[1], afloat3[2], var9, var10, var11, var12 / 3);
            }
        }
    }

    public void onExplosion(double x, double y, double z, float var7, String text) {
        if (this.isEnabled() && this.acceptsExplosionType(text)) {
            if (mc.player != null) {
                double maxDistance = (double)this.maxDistance.getValue().floatValue();
                if (mc.player.squaredDistanceTo(x, y, z) > maxDistance * maxDistance) {
                    return;
                }
            }

            long now = System.currentTimeMillis();

            for (ExplosionWave.Inner_lk inner : this.list17) {
                if (now - inner.startTime < 150L
                    && (inner.x - x) * (inner.x - x)
                            + (inner.y - y) * (inner.y - y)
                            + (inner.z - z) * (inner.z - z)
                        < 1.0) {
                    return;
                }
            }

            float radius = Math.max(1.8F, var7 * 2.0F * this.radiusScale.getValue());
            ExplosionWave.Inner_lk inner = new ExplosionWave.Inner_lk(
                x, y, z, radius, System.currentTimeMillis(), ThreadLocalRandom.current().nextLong()
            );
            this.list17.add(inner);
            if (this.list17.size() > 12) {
                this.list17.remove(0);
            }

            if (this.smoke.getValue()) {
                this.list18.add(inner);
            }
        }
    }

    public void onExplosion(double x, double y, double z, float var7) {
        this.onExplosion(x, y, z, var7, "");
    }

    public boolean acceptsExplosionType(String text) {
        String s = text == null ? "" : text.toLowerCase();
        return !this.explosionFilter.is("Only TNT") && !this.explosionFilter.is("Только TNT") ? true : s.contains("tnt");
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (!this.list18.isEmpty()) {
            if (mc.world != null && mc.particleManager != null && this.isEnabled()) {
                for (ExplosionWave.Inner_lk inner : this.list18) {
                    this.spawnParticles(inner);
                }
            }

            this.list18.clear();
        }

        if (mc.world == null) {
            this.list17.clear();
            clearShake();
        } else {
            long now = System.currentTimeMillis();
            long lifetime = this.lifetime.getValue().longValue();
            this.list17.removeIf(inner -> now - inner.startTime > lifetime);
            if (!this.list17.isEmpty() && this.shake.getValue()) {
                float shakePower = this.shakePower.getValue();
                float f1 = 0.0F;

                for (ExplosionWave.Inner_lk inner : this.list17) {
                    float clamped = MathHelper.clamp((float)(now - inner.startTime) / (float)lifetime, 0.0F, 1.0F);
                    float clamped2 = 1.0F;
                    if (mc.player != null) {
                        double length = Math.sqrt(mc.player.squaredDistanceTo(inner.x, inner.y, inner.z));
                        clamped2 = MathHelper.clamp(1.0F - (float)(length / Math.max(4.0, (double)this.maxDistance.getValue().floatValue() * 0.6)), 0.1F, 1.0F);
                    }

                    f1 += (1.0F - clamped) * (1.0F - clamped) * clamped2;
                }

                float f4 = Math.min(1.0F, f1) * shakePower * 0.3F;
                float f5 = (float)now / 24.0F;
                shakeX = MathHelper.sin((double)f5) * f4;
                shakeY = MathHelper.cos((double)(f5 * 1.37F)) * f4;
                shakeZ = MathHelper.sin((double)(f5 * 0.83F)) * f4;
            } else {
                clearShake();
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend() && packetEvent.getPacket() instanceof ExplosionS2CPacket explosionS2CPacket) {
            Vec3d vec = explosionS2CPacket.center();
            if (vec == null) {
                return;
            }

            float f = explosionRadius(explosionS2CPacket);
            String s = explosionKind(explosionS2CPacket);
            if ("wind_charge".equals(s)) {
                return;
            }

            this.onExplosion(vec.getX(), vec.getY(), vec.getZ(), f, s);
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.list17.clear();
        this.list18.clear();
        clearShake();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.world != null && mc.player != null) {
            boolean flag = this.style.is("Classic");
            if (!this.list17.isEmpty() && (this.wave.getValue() || this.flash.getValue() || !flag)) {
                long now = System.currentTimeMillis();
                long lifetime = this.lifetime.getValue().longValue();
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                MatrixStack matrixStack = renderEvent.getMatrixStack();
                Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
                int currentColor = this.currentColor();
                this.updateCameraAxes();
                Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator17);
                boolean flag1 = this.style.is("Fireball") && this.smoke.getValue();
                if (this.wave.getValue() || flag1) {
                    VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_8);

                    for (ExplosionWave.Inner_lk inner : this.list17) {
                        float clamped = MathHelper.clamp((float)(now - inner.startTime) / (float)lifetime, 0.0F, 1.0F);
                        if (this.wave.getValue()) {
                            this.renderFlash(buffer, positionMatrix, cameraPos, inner, clamped, currentColor);
                        }

                        if (flag1) {
                            this.renderLightning(buffer, positionMatrix, cameraPos, inner, clamped);
                        }
                    }

                    consumers.draw();
                }

                if (!flag || this.flash.getValue()) {
                    VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_9);

                    for (ExplosionWave.Inner_lk inner : this.list17) {
                        float clamped = MathHelper.clamp((float)(now - inner.startTime) / (float)lifetime, 0.0F, 1.0F);
                        String style = this.style.getValue();
                        switch (style) {
                            case "Fireball":
                                this.renderFireball(buffer, positionMatrix, cameraPos, inner, clamped);
                                break;
                            case "Implosion":
                                this.renderImplosion(buffer, positionMatrix, cameraPos, inner, clamped, currentColor);
                                break;
                            case "Nova":
                                this.renderNova(buffer, positionMatrix, cameraPos, inner, clamped, currentColor);
                                break;
                            default:
                                this.renderShockwave(buffer, positionMatrix, cameraPos, inner, clamped);
                        }
                    }
                }

                consumers.draw();
            }

            if ((this.screenWave.getValue() || this.screenFlash.getValue()) && !this.list17.isEmpty()) {
                this.renderScreenDistortion();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list17.clear();
        this.list18.clear();
        clearShake();
        this.shockwavePipeline.close();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_lk {
        public final double x;
        public final double y;
        public final double z;
        public final float radius;
        public final long startTime;
        public final long seed;

        public Inner_lk(double x, double y, double z, float radius, long startTime, long seed) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.radius = radius;
            this.startTime = startTime;
            this.seed = seed;
        }
    }
}

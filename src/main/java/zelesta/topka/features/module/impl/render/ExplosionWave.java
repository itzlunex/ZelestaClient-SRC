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
    private final List<ExplosionWave.Inner_lk> list = new CopyOnWriteArrayList<>();
    private final List<ExplosionWave.Inner_lk> list2 = new CopyOnWriteArrayList<>();
    private static float shakeX = 0.0F;
    private static float shakeY = 0.0F;
    private static float shakeZ = 0.0F;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/tnt_wave"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "tnt_wave", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(8192).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/tnt_flash"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "tnt_flash", RenderSetup.builder(RENDER_PIPELINE_2).expectedBufferSize(8192).build()
    );
    private final BufferAllocator bufferAllocator = new BufferAllocator(262144);
    private final ShockwavePipeline shockwavePipeline = new ShockwavePipeline();
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;
    private float floatValue6;
    private float floatValue7;
    private float floatValue8;
    private static final int INT_VALUE = 34;
    private static final int INT_VALUE_2 = 22;

    public ExplosionWave() {
        INSTANCE = this;
    }

    public static ExplosionWave get() {
        return Modules.get(ExplosionWave.class);
    }

    @Subscribe
    public void onCameraPosition(CameraPositionEvent var1) {
        if (this.shake.getValue() && (shakeX != 0.0F || shakeY != 0.0F || shakeZ != 0.0F)) {
            var1.setPos(var1.getPos().add((double)shakeX, (double)shakeY, (double)shakeZ));
        }
    }

    private void priv_aaib(VertexConsumer var1, Matrix4f var2, Vec3d var3, ExplosionWave.Inner_lk var4, float var5, int var6) {
        Random random = new Random(var4.seed);
        int i = var6 >> 16 & 0xFF;
        int j = var6 >> 8 & 0xFF;
        int k = var6 & 0xFF;
        float f = var4.radius;
        float f1 = 0.35F;
        if (var5 < f1) {
            float f10 = var5 / f1;
            float f11 = f * 1.1F * (1.0F - f10 * f10);
            int i1 = (int)((0.3F + 0.7F * f10) * 255.0F);

            for (int j1 = 0; j1 < 3; j1++) {
                float f12 = random.nextFloat() * 1.2F - 0.6F;
                float f14 = random.nextFloat() * (float) (Math.PI * 2);
                this.priv_tic(var1, var2, var3, var4, f11, 0.1F, f12, f14, i, j, k, i1);
            }

            for (int k1 = 0; k1 < 22; k1++) {
                float f13 = random.nextFloat() * 2.0F - 1.0F;
                float f15 = random.nextFloat() * 2.0F - 1.0F;
                float f16 = random.nextFloat() * 2.0F - 1.0F;
                float f17 = Math.max(0.05F, (float)Math.sqrt((double)(f13 * f13 + f15 * f15 + f16 * f16)));
                float f9 = f * (1.0F - f10) * (0.8F + random.nextFloat() * 0.5F);
                this.priv_hic(
                    var1,
                    var2,
                    var3,
                    var4,
                    f13 / f17 * f9,
                    f15 / f17 * f9,
                    f16 / f17 * f9,
                    f13 / f17,
                    f15 / f17,
                    f16 / f17,
                    0.5F * (1.0F - f10) + 0.1F,
                    0.04F,
                    i,
                    j,
                    k,
                    i1
                );
            }

            this.priv_bic(var1, var2, var3, var4, 0.0F, 0.0F, 0.0F, f * 0.18F * f10 + 0.05F, 255, 255, 255, (int)(f10 * 200.0F), 0);
        } else {
            float f2 = (var5 - f1) / (1.0F - f1);
            float f3 = 1.0F - (1.0F - f2) * (1.0F - f2) * (1.0F - f2);
            float f4 = 1.0F - f2;
            this.priv_bic(
                var1,
                var2,
                var3,
                var4,
                0.0F,
                0.0F,
                0.0F,
                f * (0.3F + 0.6F * f3),
                priv_aic(i, 255, 0.5F),
                priv_aic(j, 255, 0.5F),
                priv_aic(k, 255, 0.5F),
                (int)(f4 * f4 * 230.0F),
                0
            );
            this.priv_tic(var1, var2, var3, var4, f * 1.3F * f3, 0.25F * f4 + 0.05F, 0.0F, 0.0F, i, j, k, (int)(f4 * 230.0F));

            for (int l = 0; l < 16; l++) {
                float f5 = random.nextFloat() * 2.0F - 1.0F;
                float f6 = random.nextFloat() * 1.4F - 0.4F;
                float f7 = random.nextFloat() * 2.0F - 1.0F;
                float f8 = Math.max(0.05F, (float)Math.sqrt((double)(f5 * f5 + f6 * f6 + f7 * f7)));
                this.priv_hic(var1, var2, var3, var4, 0.0F, 0.0F, 0.0F, f5 / f8, f6 / f8, f7 / f8, f * 0.9F * f3, 0.09F * f4, i, j, k, (int)(f4 * 255.0F));
            }
        }
    }

    private void priv_bbib(VertexConsumer var1, Matrix4f var2, Vec3d var3, ExplosionWave.Inner_lk var4, float var5, int var6) {
        Random random = new Random(var4.seed);
        int i = var6 >> 16 & 0xFF;
        int j = var6 >> 8 & 0xFF;
        int k = var6 & 0xFF;
        float f = var4.radius;
        float f1 = 1.0F - (1.0F - var5) * (1.0F - var5);
        float f2 = (float)Math.pow((double)(1.0F - var5), 1.5);

        for (int l = 0; l < 3; l++) {
            float f3 = (float)(l - 1) * 0.45F + (random.nextFloat() - 0.5F) * 0.2F;
            float f4 = random.nextFloat() * (float) (Math.PI * 2);
            this.priv_tic(var1, var2, var3, var4, f * 1.2F * f1 * (0.8F + (float)l * 0.15F), 0.18F * (1.0F - var5) + 0.05F, f3, f4, i, j, k, (int)(f2 * 255.0F));
        }

        this.priv_jic(var1, var2, var3, var4, f * 0.9F * Math.min(1.0F, f1 * 1.3F), i, j, k, (int)((1.0F - var5) * 70.0F));
        float f8 = 1.0F - (float)Math.pow((double)(1.0F - Math.min(1.0F, var5 * 3.0F)), 3.0);

        for (int i1 = 0; i1 < 12; i1++) {
            float f10 = random.nextFloat() * 2.0F - 1.0F;
            float f5 = random.nextFloat() * 0.9F + 0.1F;
            float f6 = random.nextFloat() * 2.0F - 1.0F;
            float f7 = Math.max(0.05F, (float)Math.sqrt((double)(f10 * f10 + f5 * f5 + f6 * f6)));
            this.priv_hic(
                var1,
                var2,
                var3,
                var4,
                0.0F,
                0.0F,
                0.0F,
                f10 / f7,
                f5 / f7,
                f6 / f7,
                f * 1.4F * f8 * (1.0F - var5),
                0.12F,
                priv_aic(i, 255, 0.4F),
                priv_aic(j, 255, 0.4F),
                priv_aic(k, 255, 0.4F),
                (int)(f2 * 255.0F)
            );
        }

        float f9 = MathHelper.clamp(1.0F - var5 * 4.0F, 0.0F, 1.0F);
        if (f9 > 0.0F) {
            this.priv_bic(var1, var2, var3, var4, 0.0F, 0.0F, 0.0F, f * 0.5F, 255, 255, 255, (int)(f9 * f9 * 220.0F), 0);
        }
    }

    private void priv_gib(ExplosionWave.Inner_lk var1) {
        if (mc.world != null && mc.particleManager != null) {
            ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
            int i = this.smokeAmount.getValue().intValue();
            float f = var1.radius * 0.7F;

            for (int j = 0; j < i; j++) {
                double d0 = threadlocalrandom.nextDouble(-1.0, 1.0);
                double d2 = threadlocalrandom.nextDouble(-1.0, 1.0);
                double d4 = threadlocalrandom.nextDouble(-0.3, 1.0);
                double d6 = Math.sqrt(d0 * d0 + d4 * d4 + d2 * d2);
                if (d6 < 0.001) {
                    d6 = 1.0;
                }

                d0 /= d6;
                d4 /= d6;
                d2 /= d6;
                double d8 = var1.x + d0 * (double)f * 0.35;
                double d9 = var1.y + d4 * (double)f * 0.35;
                double d10 = var1.z + d2 * (double)f * 0.35;
                double d11 = 0.35 + threadlocalrandom.nextDouble() * 0.55;
                boolean flag = threadlocalrandom.nextFloat() < 0.45F;
                SimpleParticleType simpleparticletype = flag ? ParticleTypes.LARGE_SMOKE : ParticleTypes.CAMPFIRE_COSY_SMOKE;
                this.priv_fib(simpleparticletype, d8, d9, d10, d0 * d11, d4 * d11 + 0.12, d2 * d11);
            }

            int k = Math.max(6, i / 4);

            for (int l = 0; l < k; l++) {
                double d1 = threadlocalrandom.nextDouble(-1.0, 1.0);
                double d3 = threadlocalrandom.nextDouble(-0.2, 1.0);
                double d5 = threadlocalrandom.nextDouble(-1.0, 1.0);
                double d7 = 0.25 + threadlocalrandom.nextDouble() * 0.4;
                this.priv_fib(
                    threadlocalrandom.nextBoolean() ? ParticleTypes.FLAME : ParticleTypes.LAVA,
                    var1.x + d1 * (double)f * 0.3,
                    var1.y + d3 * (double)f * 0.3,
                    var1.z + d5 * (double)f * 0.3,
                    d1 * d7,
                    d3 * d7 + 0.1,
                    d5 * d7
                );
            }
        }
    }

    private static float priv_vib(ExplosionS2CPacket var0) {
        String s = String.valueOf(var0.explosionParticle());
        return !s.contains("explosion_emitter") && !s.contains("ExplosionEmitter") ? 2.0F : 4.0F;
    }

    private void priv_pib(VertexConsumer var1, Matrix4f var2, Vec3d var3, ExplosionWave.Inner_lk var4, float var5, int var6) {
        float f = var5 * var4.radius;
        float f1 = (float)Math.pow((double)(1.0F - var5), 1.6) * 0.85F;
        if (!(f1 <= 0.01F) && !(f <= 0.05F)) {
            int i = var6 >> 16 & 0xFF;
            int j = var6 >> 8 & 0xFF;
            int k = var6 & 0xFF;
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
                        float f8 = (float)Math.cos((double)f6);
                        float f9 = (float)Math.sin((double)f6);
                        float f10 = (float)Math.cos((double)f7);
                        float f11 = (float)Math.sin((double)f7);
                        this.priv_kic(var1, var2, var3, var4, f8 * f4, 0.04F, f9 * f4, i, j, k, i1);
                        this.priv_kic(var1, var2, var3, var4, f8 * f5, 0.04F, f9 * f5, i, j, k, i1);
                        this.priv_kic(var1, var2, var3, var4, f10 * f5, 0.04F, f11 * f5, i, j, k, i1);
                        this.priv_kic(var1, var2, var3, var4, f10 * f4, 0.04F, f11 * f4, i, j, k, i1);
                    }
                }
            }
        }
    }

    public static float shakeZ() {
        return shakeZ;
    }

    private void priv_mib(VertexConsumer var1, Matrix4f var2, Vec3d var3, ExplosionWave.Inner_lk var4, float var5) {
        if (!(var5 < 0.12F)) {
            Random random = new Random(var4.seed);
            float f = var4.radius;
            float f1 = MathHelper.clamp((var5 - 0.12F) / 0.25F, 0.0F, 1.0F) * (1.0F - var5);

            for (int i = 0; i < 34; i++) {
                float[] afloat = priv_yib(random, f, var5);
                float f2 = afloat[3] * 1.35F;
                int j = 38 + random.nextInt(30);
                int k = (int)(f1 * 0.55F * 255.0F);
                this.priv_bic(var1, var2, var3, var4, afloat[0], afloat[1] + var5 * f * 0.45F, afloat[2], f2, j, j, j, k, k / 3);
            }
        }
    }

    private void priv_nib(VertexConsumer var1, Matrix4f var2, Vec3d var3, ExplosionWave.Inner_lk var4, float var5) {
        Random random = new Random(var4.seed);
        float f = var4.radius;
        float f1 = 1.0F - var5;

        for (int i = 0; i < 34; i++) {
            float[] afloat = priv_yib(random, f, var5);
            float f2 = MathHelper.clamp(1.0F - var5 * 2.4F - random.nextFloat() * 0.25F, 0.0F, 1.0F);
            if (!(f2 <= 0.02F)) {
                float f3 = 1.0F;
                float f4 = MathHelper.clamp(0.18F + f2 * 0.85F, 0.0F, 1.0F);
                float f5 = MathHelper.clamp((f2 - 0.6F) * 1.6F, 0.0F, 1.0F);
                int j = (int)(f2 * f1 * 0.85F * 255.0F);
                this.priv_bic(
                    var1, var2, var3, var4, afloat[0], afloat[1], afloat[2], afloat[3], (int)(f3 * 255.0F), (int)(f4 * 255.0F), (int)(f5 * 255.0F), j, 0
                );
            }
        }

        float f14 = MathHelper.clamp(1.0F - var5 * 5.0F, 0.0F, 1.0F);
        if (f14 > 0.0F) {
            this.priv_bic(var1, var2, var3, var4, 0.0F, 0.0F, 0.0F, f * (0.35F + (1.0F - f14) * 0.5F), 255, 240, 200, (int)(f14 * f14 * 230.0F), 0);
        }

        for (int l = 0; l < 22; l++) {
            float f15 = random.nextFloat() * 2.0F - 1.0F;
            float f16 = random.nextFloat() * 1.2F - 0.2F;
            float f17 = random.nextFloat() * 2.0F - 1.0F;
            float f18 = Math.max(0.05F, (float)Math.sqrt((double)(f15 * f15 + f16 * f16 + f17 * f17)));
            float f19 = f * (1.1F + random.nextFloat() * 1.3F);
            float f6 = var5 * 1.6F;
            float f7 = f15 / f18 * f19 * f6;
            float f8 = f16 / f18 * f19 * f6 - 4.9F * f6 * f6;
            float f9 = f17 / f18 * f19 * f6;
            float f10 = f15 / f18 * f19;
            float f11 = f16 / f18 * f19 - 9.8F * f6;
            float f12 = f17 / f18 * f19;
            float f13 = Math.max(0.01F, (float)Math.sqrt((double)(f10 * f10 + f11 * f11 + f12 * f12)));
            int k = (int)(MathHelper.clamp(1.0F - var5 * 1.8F, 0.0F, 1.0F) * 255.0F);
            if (k > 2) {
                this.priv_hic(var1, var2, var3, var4, f7, f8, f9, -f10 / f13, -f11 / f13, -f12 / f13, 0.35F, 0.035F, 255, 170, 60, k);
            }
        }
    }

    private void priv_wib(VertexConsumer var1, Matrix4f var2, Vec3d var3, ExplosionWave.Inner_lk var4, float var5) {
        float f = MathHelper.clamp(var5 * 2.5F, 0.0F, 1.0F);
        if (!(f >= 1.0F)) {
            float f1 = (0.4F + f * 1.3F) * var4.radius * 0.32F;
            float f2 = (1.0F - f) * (1.0F - f) * 0.7F;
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
                        float f15 = (float)Math.cos((double)f13);
                        float f16 = (float)Math.sin((double)f13);
                        float f17 = (float)Math.cos((double)f14);
                        float f18 = (float)Math.sin((double)f14);
                        this.priv_kic(var1, var2, var3, var4, f15 * f7, f5, f16 * f7, k, l, i1, i);
                        this.priv_kic(var1, var2, var3, var4, f15 * f8, f6, f16 * f8, k, l, i1, i);
                        this.priv_kic(var1, var2, var3, var4, f17 * f8, f6, f18 * f8, k, l, i1, i);
                        this.priv_kic(var1, var2, var3, var4, f17 * f7, f5, f18 * f7, k, l, i1, i);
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

    private int priv_ric() {
        String s = this.colorMode.getValue();

        return switch (s) {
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

    private static String priv_oib(ExplosionS2CPacket var0) {
        String s = String.valueOf(var0.explosionSound()).toLowerCase();
        return s.contains("wind") ? "wind_charge" : "tnt";
    }

    private void priv_fib(ParticleEffect var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        try {
            ParticleManager particlemanager = mc.particleManager;
            if (particlemanager == null) {
                return;
            }

            particlemanager.addParticle(var1, var2, var4, var6, var8, var10, var12);
        } catch (Throwable var15) {
        }
    }

    private void priv_lib() {
        Camera camera = mc.gameRenderer.getCamera();
        float f = (float)Math.toRadians((double)camera.getYaw());
        float f1 = (float)Math.toRadians((double)camera.getPitch());
        float f2 = MathHelper.cos((double)f1);
        float f3 = MathHelper.sin((double)f1);
        float f4 = MathHelper.cos((double)f);
        float f5 = MathHelper.sin((double)f);
        this.floatValue = -f4;
        this.floatValue2 = -f5;
        this.floatValue3 = f5 * f3;
        this.floatValue4 = -f2;
        this.floatValue5 = -f4 * f3;
        this.floatValue6 = -f5 * f2;
        this.floatValue7 = -f3;
        this.floatValue8 = f4 * f2;
    }

    private float[] priv_qic(ExplosionWave.Inner_lk var1, int var2, int var3) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d vec3d = camera.getCameraPos();
        double d0 = var1.x - vec3d.x;
        double d1 = var1.y - vec3d.y;
        double d2 = var1.z - vec3d.z;
        Quaternionf quaternionf = camera.getRotation();
        Quaternionf quaternionf1 = new Quaternionf(quaternionf).conjugate();
        Vector3f vector3f = new Vector3f((float)d0, (float)d1, (float)d2);
        quaternionf1.transform(vector3f);
        float f = -vector3f.z;
        if (f <= 0.05F) {
            return null;
        } else {
            float f1 = (float)((Integer)mc.options.getFov().getValue()).intValue();
            float f2 = 1.0F / (float)Math.tan(Math.toRadians((double)f1) / 2.0);
            float f3 = (float)var2 / (float)var3;
            float f4 = vector3f.x * f2 / f3 / f;
            float f5 = vector3f.y * f2 / f;
            if (!(f4 < -1.6F) && !(f4 > 1.6F) && !(f5 < -1.6F) && !(f5 > 1.6F)) {
                float f6 = (f4 * 0.5F + 0.5F) * (float)var2;
                float f7 = (1.0F - (f5 * 0.5F + 0.5F)) * (float)var3;
                return new float[]{f6, f7};
            } else {
                return null;
            }
        }
    }

    private void priv_kic(
        VertexConsumer var1,
        Matrix4f var2,
        Vec3d var3,
        ExplosionWave.Inner_lk var4,
        float var5,
        float var6,
        float var7,
        int var8,
        int var9,
        int var10,
        int var11
    ) {
        var1.vertex(
                var2,
                (float)(var4.x + (double)var5 - var3.x),
                (float)(var4.y + (double)var6 - var3.y),
                (float)(var4.z + (double)var7 - var3.z)
            )
            .color(var8, var9, var10, var11);
    }

    private static int priv_aic(int var0, int var1, float var2) {
        return Math.round((float)var0 + (float)(var1 - var0) * var2);
    }

    private void priv_bic(
        VertexConsumer var1,
        Matrix4f var2,
        Vec3d var3,
        ExplosionWave.Inner_lk var4,
        float var5,
        float var6,
        float var7,
        float var8,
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
                float f2 = MathHelper.cos((double)f) * var8;
                float f3 = MathHelper.sin((double)f) * var8;
                float f4 = MathHelper.cos((double)f1) * var8;
                float f5 = MathHelper.sin((double)f1) * var8;
                this.priv_kic(var1, var2, var3, var4, var5, var6, var7, var9, var10, var11, var12);
                this.priv_kic(
                    var1,
                    var2,
                    var3,
                    var4,
                    var5 + this.floatValue * f2 + this.floatValue3 * f3,
                    var6 + this.floatValue4 * f3,
                    var7 + this.floatValue2 * f2 + this.floatValue5 * f3,
                    var9,
                    var10,
                    var11,
                    var13
                );
                this.priv_kic(
                    var1,
                    var2,
                    var3,
                    var4,
                    var5 + this.floatValue * f4 + this.floatValue3 * f5,
                    var6 + this.floatValue4 * f5,
                    var7 + this.floatValue2 * f4 + this.floatValue5 * f5,
                    var9,
                    var10,
                    var11,
                    var13
                );
                this.priv_kic(var1, var2, var3, var4, var5, var6, var7, var9, var10, var11, var12);
            }
        }
    }

    private void priv_jic(VertexConsumer var1, Matrix4f var2, Vec3d var3, ExplosionWave.Inner_lk var4, float var5, int var6, int var7, int var8, int var9) {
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
                    float f8 = MathHelper.cos((double)f6);
                    float f9 = MathHelper.sin((double)f6);
                    float f10 = MathHelper.cos((double)f7);
                    float f11 = MathHelper.sin((double)f7);
                    this.priv_kic(var1, var2, var3, var4, f8 * f4, f2, f9 * f4, var6, var7, var8, j);
                    this.priv_kic(var1, var2, var3, var4, f8 * f5, f3, f9 * f5, var6, var7, var8, k);
                    this.priv_kic(var1, var2, var3, var4, f10 * f5, f3, f11 * f5, var6, var7, var8, k);
                    this.priv_kic(var1, var2, var3, var4, f10 * f4, f2, f11 * f4, var6, var7, var8, j);
                }
            }
        }
    }

    private static float[] priv_yib(Random var0, float var1, float var2) {
        float f = var0.nextFloat() * 2.0F - 1.0F;
        float f1 = Math.abs(var0.nextFloat() * 2.0F - 1.0F) * 0.8F;
        float f2 = var0.nextFloat() * 2.0F - 1.0F;
        float f3 = Math.max(0.05F, (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2)));
        float f4 = 0.5F + var0.nextFloat() * 0.5F;
        float f5 = var1 * 0.45F * f4 * (1.0F - (float)Math.exp((double)(-var2 * 6.0F)));
        float f6 = var2 * var1 * 0.35F;
        float f7 = var1 * (0.16F + var0.nextFloat() * 0.2F) * (0.6F + var2 * 1.3F);
        return new float[]{f / f3 * f5, f1 / f3 * f5 + f6, f2 / f3 * f5, f7};
    }

    private void priv_hic(
        VertexConsumer var1,
        Matrix4f var2,
        Vec3d var3,
        ExplosionWave.Inner_lk var4,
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
            float f = var9 * this.floatValue8 - var10 * this.floatValue7;
            float f1 = var10 * this.floatValue6 - var8 * this.floatValue8;
            float f2 = var8 * this.floatValue7 - var9 * this.floatValue6;
            float f3 = (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2));
            if (!(f3 < 1.0E-4F)) {
                f = f / f3 * var12;
                f1 = f1 / f3 * var12;
                f2 = f2 / f3 * var12;
                float f4 = var5 + var8 * var11;
                float f5 = var6 + var9 * var11;
                float f6 = var7 + var10 * var11;
                this.priv_kic(var1, var2, var3, var4, var5 - f, var6 - f1, var7 - f2, var13, var14, var15, var16);
                this.priv_kic(var1, var2, var3, var4, var5 + f, var6 + f1, var7 + f2, var13, var14, var15, var16);
                this.priv_kic(var1, var2, var3, var4, f4, f5, f6, var13, var14, var15, 0);
                this.priv_kic(var1, var2, var3, var4, f4, f5, f6, var13, var14, var15, 0);
            }
        }
    }

    private void priv_dic() {
        if (mc.getWindow() != null) {
            int i = mc.getWindow().getScaledWidth();
            int j = mc.getWindow().getScaledHeight();
            float f = (float)mc.getWindow().getScaleFactor();
            long k = System.currentTimeMillis();
            long l = this.lifetime.getValue().longValue();
            ArrayList arraylist = new ArrayList();
            float f1 = 0.0F;

            for (ExplosionWave.Inner_lk explosionwave$inner_lk : this.list) {
                float f2 = MathHelper.clamp((float)(k - explosionwave$inner_lk.startTime) / (float)l, 0.0F, 1.0F);
                if (!(f2 >= 1.0F)) {
                    if (this.screenFlash.getValue()) {
                        float f3 = (float)(k - explosionwave$inner_lk.startTime) / 180.0F;
                        if (f3 < 1.0F) {
                            float f4 = 1.0F;
                            if (mc.player != null) {
                                double d0 = Math.sqrt(mc.player.squaredDistanceTo(explosionwave$inner_lk.x, explosionwave$inner_lk.y, explosionwave$inner_lk.z));
                                f4 = MathHelper.clamp(1.0F - (float)(d0 / (double)this.maxDistance.getValue().floatValue()), 0.0F, 1.0F);
                            }

                            f1 += (1.0F - f3) * (1.0F - f3) * f4;
                        }
                    }

                    if (this.screenWave.getValue()) {
                        float[] afloat = this.priv_qic(explosionwave$inner_lk, i, j);
                        if (afloat != null) {
                            float f12 = MathHelper.clamp(f2 * 1.8F, 0.0F, 1.0F);
                            if (!(f12 >= 1.0F)) {
                                float f13 = (float)Math.max(i, j) * 0.85F;
                                float f5 = f12 * f13;
                                float f6 = this.wavePower.getValue() * (1.0F - f12) * (1.0F - f12);
                                if (!(f6 <= 0.2F)) {
                                    float f7 = afloat[0] * f;
                                    float f8 = ((float)j - afloat[1]) * f;
                                    float f9 = (90.0F + 140.0F * (1.0F - f12)) * f * this.thickness.getValue();
                                    float f10 = this.chromatic.getValue() ? this.chromaticPower.getValue() * (1.0F - f12) : 0.0F;
                                    arraylist.add(new ShockwavePipeline.Data_kb(f7, f8, f5 * f, f9, f6, f10));
                                    if (arraylist.size() >= 8) {
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }

            float f11 = Math.min(1.0F, f1) * this.screenFlashPower.getValue();
            if (!arraylist.isEmpty() || f11 > 0.01F) {
                this.shockwavePipeline.draw(arraylist, f11);
            }
        }
    }

    private static float[] priv_cic(float var0, float var1, float var2, float var3, float var4, float var5) {
        float f = MathHelper.cos((double)var0) * var1;
        float f1 = MathHelper.sin((double)var0) * var1;
        float f2 = f1 * var3;
        f1 *= var2;
        return new float[]{f * var4 - f1 * var5, f2, f * var5 + f1 * var4};
    }

    private void priv_tic(
        VertexConsumer var1,
        Matrix4f var2,
        Vec3d var3,
        ExplosionWave.Inner_lk var4,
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
            float f = MathHelper.cos((double)var7);
            float f1 = MathHelper.sin((double)var7);
            float f2 = MathHelper.cos((double)var8);
            float f3 = MathHelper.sin((double)var8);
            byte b0 = 64;
            float f4 = Math.max(0.01F, var5 - var6);
            float f5 = var5 + var6;

            for (int i = 0; i < b0; i++) {
                float f6 = (float) (Math.PI * 2) * (float)i / (float)b0;
                float f7 = (float) (Math.PI * 2) * (float)(i + 1) / (float)b0;
                float[] afloat = priv_cic(f6, f4, f, f1, f2, f3);
                float[] afloat1 = priv_cic(f6, f5, f, f1, f2, f3);
                float[] afloat2 = priv_cic(f7, f5, f, f1, f2, f3);
                float[] afloat3 = priv_cic(f7, f4, f, f1, f2, f3);
                this.priv_kic(var1, var2, var3, var4, afloat[0], afloat[1], afloat[2], var9, var10, var11, var12 / 3);
                this.priv_kic(var1, var2, var3, var4, afloat1[0], afloat1[1], afloat1[2], var9, var10, var11, var12);
                this.priv_kic(var1, var2, var3, var4, afloat2[0], afloat2[1], afloat2[2], var9, var10, var11, var12);
                this.priv_kic(var1, var2, var3, var4, afloat3[0], afloat3[1], afloat3[2], var9, var10, var11, var12 / 3);
            }
        }
    }

    public void onExplosion(double var1, double var3, double var5, float var7, String var8) {
        if (this.isEnabled() && this.acceptsExplosionType(var8)) {
            if (mc.player != null) {
                double d0 = (double)this.maxDistance.getValue().floatValue();
                if (mc.player.squaredDistanceTo(var1, var3, var5) > d0 * d0) {
                    return;
                }
            }

            long i = System.currentTimeMillis();

            for (ExplosionWave.Inner_lk explosionwave$inner_lk : this.list) {
                if (i - explosionwave$inner_lk.startTime < 150L
                    && (explosionwave$inner_lk.x - var1) * (explosionwave$inner_lk.x - var1)
                            + (explosionwave$inner_lk.y - var3) * (explosionwave$inner_lk.y - var3)
                            + (explosionwave$inner_lk.z - var5) * (explosionwave$inner_lk.z - var5)
                        < 1.0) {
                    return;
                }
            }

            float f = Math.max(1.8F, var7 * 2.0F * this.radiusScale.getValue());
            ExplosionWave.Inner_lk explosionwave$inner_lk1 = new ExplosionWave.Inner_lk(
                var1, var3, var5, f, System.currentTimeMillis(), ThreadLocalRandom.current().nextLong()
            );
            this.list.add(explosionwave$inner_lk1);
            if (this.list.size() > 12) {
                this.list.remove(0);
            }

            if (this.smoke.getValue()) {
                this.list2.add(explosionwave$inner_lk1);
            }
        }
    }

    public void onExplosion(double var1, double var3, double var5, float var7) {
        this.onExplosion(var1, var3, var5, var7, "");
    }

    public boolean acceptsExplosionType(String var1) {
        String s = var1 == null ? "" : var1.toLowerCase();
        return !this.explosionFilter.is("Only TNT") && !this.explosionFilter.is("Только TNT") ? true : s.contains("tnt");
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (!this.list2.isEmpty()) {
            if (mc.world != null && mc.particleManager != null && this.isEnabled()) {
                for (ExplosionWave.Inner_lk explosionwave$inner_lk : this.list2) {
                    this.priv_gib(explosionwave$inner_lk);
                }
            }

            this.list2.clear();
        }

        if (mc.world == null) {
            this.list.clear();
            clearShake();
        } else {
            long j = System.currentTimeMillis();
            long i = this.lifetime.getValue().longValue();
            this.list.removeIf(var4x -> j - var4x.startTime > i);
            if (!this.list.isEmpty() && this.shake.getValue()) {
                float f = this.shakePower.getValue();
                float f1 = 0.0F;

                for (ExplosionWave.Inner_lk explosionwave$inner_lk1 : this.list) {
                    float f2 = MathHelper.clamp((float)(j - explosionwave$inner_lk1.startTime) / (float)i, 0.0F, 1.0F);
                    float f3 = 1.0F;
                    if (mc.player != null) {
                        double d0 = Math.sqrt(mc.player.squaredDistanceTo(explosionwave$inner_lk1.x, explosionwave$inner_lk1.y, explosionwave$inner_lk1.z));
                        f3 = MathHelper.clamp(1.0F - (float)(d0 / Math.max(4.0, (double)this.maxDistance.getValue().floatValue() * 0.6)), 0.1F, 1.0F);
                    }

                    f1 += (1.0F - f2) * (1.0F - f2) * f3;
                }

                float f4 = Math.min(1.0F, f1) * f * 0.3F;
                float f5 = (float)j / 24.0F;
                shakeX = MathHelper.sin((double)f5) * f4;
                shakeY = MathHelper.cos((double)(f5 * 1.37F)) * f4;
                shakeZ = MathHelper.sin((double)(f5 * 0.83F)) * f4;
            } else {
                clearShake();
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!var1.isSend() && var1.getPacket() instanceof ExplosionS2CPacket explosions2cpacket) {
            Vec3d vec3d = explosions2cpacket.center();
            if (vec3d == null) {
                return;
            }

            float f = priv_vib(explosions2cpacket);
            String s = priv_oib(explosions2cpacket);
            if ("wind_charge".equals(s)) {
                return;
            }

            this.onExplosion(vec3d.getX(), vec3d.getY(), vec3d.getZ(), f, s);
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.list.clear();
        this.list2.clear();
        clearShake();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.world != null && mc.player != null) {
            boolean flag = this.style.is("Classic");
            if (!this.list.isEmpty() && (this.wave.getValue() || this.flash.getValue() || !flag)) {
                long i = System.currentTimeMillis();
                long j = this.lifetime.getValue().longValue();
                Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
                MatrixStack matrixstack = var1.getMatrixStack();
                Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
                int k = this.priv_ric();
                this.priv_lib();
                Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                boolean flag1 = this.style.is("Fireball") && this.smoke.getValue();
                if (this.wave.getValue() || flag1) {
                    VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER);

                    for (ExplosionWave.Inner_lk explosionwave$inner_lk : this.list) {
                        float f = MathHelper.clamp((float)(i - explosionwave$inner_lk.startTime) / (float)j, 0.0F, 1.0F);
                        if (this.wave.getValue()) {
                            this.priv_pib(vertexconsumer, matrix4f, vec3d, explosionwave$inner_lk, f, k);
                        }

                        if (flag1) {
                            this.priv_mib(vertexconsumer, matrix4f, vec3d, explosionwave$inner_lk, f);
                        }
                    }

                    immediate.draw();
                }

                if (!flag || this.flash.getValue()) {
                    VertexConsumer vertexconsumer1 = immediate.getBuffer(RENDER_LAYER_2);

                    for (ExplosionWave.Inner_lk explosionwave$inner_lk1 : this.list) {
                        float f1 = MathHelper.clamp((float)(i - explosionwave$inner_lk1.startTime) / (float)j, 0.0F, 1.0F);
                        String s = this.style.getValue();
                        switch (s) {
                            case "Fireball":
                                this.priv_nib(vertexconsumer1, matrix4f, vec3d, explosionwave$inner_lk1, f1);
                                break;
                            case "Implosion":
                                this.priv_aaib(vertexconsumer1, matrix4f, vec3d, explosionwave$inner_lk1, f1, k);
                                break;
                            case "Nova":
                                this.priv_bbib(vertexconsumer1, matrix4f, vec3d, explosionwave$inner_lk1, f1, k);
                                break;
                            default:
                                this.priv_wib(vertexconsumer1, matrix4f, vec3d, explosionwave$inner_lk1, f1);
                        }
                    }
                }

                immediate.draw();
            }

            if ((this.screenWave.getValue() || this.screenFlash.getValue()) && !this.list.isEmpty()) {
                this.priv_dic();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list.clear();
        this.list2.clear();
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

        public Inner_lk(double var1, double var3, double var5, float var7, long var8, long var10) {
            this.x = var1;
            this.y = var3;
            this.z = var5;
            this.radius = var7;
            this.startTime = var8;
            this.seed = var10;
        }
    }
}

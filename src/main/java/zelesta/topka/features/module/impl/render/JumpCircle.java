package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.util.Util;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.block.PlantBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.CarpetBlock;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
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
import zelesta.topka.other.utils.animation.EasedAnimation;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Easing;
import zelesta.topka.other.utils.render.Easings;
import zelesta.topka.other.utils.render.JumpDecalPipeline;
import zelesta.topka.other.utils.render.JumpWavesRenderer;

@ModuleInfo(
    name = "Jump Circle",
    desc = "Jump ring effect",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class JumpCircle extends Module {
    private final List<JumpCircle.Inner_jl> list26 = new ArrayList<>();
    public NumberSetting size_c = new NumberSetting(this, "Size", 1.0F, 0.2F, 3.0F, 0.1F);
    public BooleanSetting glow = new BooleanSetting(this, "Glow", true).setVisible(() -> this.isTexturedStyle() || this.isSmoothGlow());
    public BooleanSetting allPlayers = new BooleanSetting(this, "All players", false);
    public ModeSetting style = new ModeSetting(
        this,
        "Style",
        "Romb",
        "Smooth Glow",
        "Distortion",
        "Rift",
        "Nova",
        "Fracture",
        "Portal",
        "Sci-Fi",
        "Ripple Wave",
        "Terrain",
        "Vortex",
        "Iridescent",
        "Boxes"
    );
    public NumberSetting waveWidth = new NumberSetting(this, "Wave width", 1.0F, 0.05F, 1.5F, 0.05F).setVisible(() -> this.style.is("Ripple Wave"));
    public NumberSetting waveStrength = new NumberSetting(this, "Wave strength", 2.0F, 0.1F, 2.0F, 0.1F).setVisible(() -> this.style.is("Ripple Wave"));
    public NumberSetting decalWarp = new NumberSetting(this, "Warp", 1.0F, 0.0F, 3.0F, 0.05F).setVisible(this::isDistortionStyle);
    public NumberSetting decalWidth = new NumberSetting(this, "Ring width", 1.0F, 0.3F, 3.0F, 0.05F).setVisible(() -> this.isDistortionStyle() || this.isSmoothGlow());
    public BooleanSetting decalChroma = new BooleanSetting(this, "Chromatic edge", true).setVisible(() -> this.style.is("Distortion"));
    public NumberSetting decalGlow = new NumberSetting(this, "Glow strength", 1.0F, 0.0F, 3.0F, 0.05F)
        .setVisible(() -> this.isDistortionStyle() || this.isSmoothGlow() && this.glow.getValue());
    public NumberSetting crackDensity = new NumberSetting(this, "Crack lines", 8.0F, 4.0F, 16.0F, 1.0F).setVisible(() -> this.style.is("Fracture"));
    public NumberSetting soulsCount = new NumberSetting(this, "Souls count", 6.0F, 2.0F, 16.0F, 1.0F).setVisible(() -> this.style.is("Fracture"));
    public ModeSetting animation = new ModeSetting(this, "Animation", "Smooth", "Bounce", "Elastic", "Pop");
    public ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public ColorSetting customColor = new ColorSetting(this, "Custom color", -6862849).setVisible(() -> this.colorMode.is("Custom"));
    public NumberSetting lifetime = new NumberSetting(this, "Lifetime", 800.0F, 200.0F, 2500.0F, 50.0F);
    public NumberSetting spinSpeed = new NumberSetting(this, "Spin speed", 0.0F, 0.0F, 5.0F, 0.1F);
    public NumberSetting circlesPerJump = new NumberSetting(this, "Circles per jump", 1.0F, 1.0F, 5.0F, 1.0F);
    private final WeakHashMap<UUID, Boolean> weakHashMap = new WeakHashMap<>();
    public BufferAllocator allocator = new BufferAllocator(262144);
    private final Vector3f vector3f4 = new Vector3f();
    private static final int INT_VALUE_130 = 1024;
    private static final RenderPipeline RENDER_PIPELINE_18 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/world/textured_quads"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    public static final Function<Identifier, RenderLayer> ROMB_ESP = Util.memoize(id -> {
        RenderSetup renderSetup = RenderSetup.builder(RENDER_PIPELINE_18).texture("Sampler0", id).translucent().expectedBufferSize(1536).build();
        return RenderLayer.of("wtex", renderSetup);
    });
    private static final RenderPipeline RENDER_PIPELINE_19 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "jumpcircle_ring"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_14 = RenderLayer.of(
        "jumpcircle_ring", RenderSetup.builder(RENDER_PIPELINE_19).expectedBufferSize(4096).build()
    );
    private static final Identifier JUMP_NEW = Identifier.of("client", "textures/visuals/jump_new.png");
    private static final Identifier BK_PORTAL = Identifier.of("client", "textures/visuals/jumpcircle/bk_portal.png");
    private static final Identifier BK_SCIFI = Identifier.of("client", "textures/visuals/jumpcircle/bk_scifi.png");
    private static final float FLOAT_VALUE_86 = 1.5F;
    private static final float FLOAT_VALUE_87 = 0.35F;
    private static final float FLOAT_VALUE_88 = 0.18F;
    private static final float FLOAT_VALUE_89 = 1.6F;
    private static final float FLOAT_VALUE_90 = 1.0F;
    private final JumpDecalPipeline jumpDecalPipeline = new JumpDecalPipeline();
    private final float[] floatValues5 = new float[408];
    private final Matrix4f matrix4f3 = new Matrix4f();
    private final Matrix4f matrix4f4 = new Matrix4f();
    private static final int INT_VALUE_131 = 48;
    private static final float[] FLOAT_VALUES_4 = new float[49];
    private static final float[] FLOAT_VALUES_5 = new float[49];

    private void renderScreenRings(RenderEvent renderEvent, long now) {
        if (mc.getFramebuffer() != null) {
            Framebuffer framebuffer = mc.getFramebuffer();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            boolean flag = this.style.is("Rift");
            boolean isSmoothGlow = this.isSmoothGlow();
            float f = (isSmoothGlow ? 1.0F : 1.6F) * this.size_c.getValue() * (flag ? 1.15F : 1.0F);
            float f1 = isSmoothGlow ? 0.07F : (flag ? 0.05F : 0.16F);
            double target = isSmoothGlow ? 1.35 : (flag ? 1.15 : 1.6);
            this.matrix4f3.set(renderEvent.getProjectionMatrix()).mul(renderEvent.getMatrixStack().peek().getPositionMatrix());
            this.matrix4f3.invert(this.matrix4f4);
            Vector4f vector4f = new Vector4f();
            Arrays.fill(this.floatValues5, 0.0F);
            int i = 0;

            for (int j = this.list26.size() - 1; j >= 0 && i < 24; j--) {
                JumpCircle.Inner_jl inner = this.list26.get(j);
                if (now - inner.lastTime > this.lifetimeMs() && !inner.flag) {
                    inner.easedAnimation.run(0.0, 0.5, Easings.SINE_OUT);
                    inner.easedAnimation2.run(target, 0.5, Easings.SINE_OUT);
                    inner.flag = true;
                }

                inner.easedAnimation.update();
                inner.easedAnimation2.update();
                float f2 = (float)inner.easedAnimation.getValue();
                float f3 = (float)inner.easedAnimation2.getValue();
                if (!(f2 <= 0.01F) && !(f3 <= 0.01F)) {
                    float deltaX = (float)(inner.vec3d.x - cameraPos.x);
                    float f5 = (float)(inner.vec3d.y - 0.05 - cameraPos.y);
                    float deltaZ = (float)(inner.vec3d.z - cameraPos.z);
                    vector4f.set(deltaX, f5, deltaZ, 1.0F);
                    this.matrix4f3.transform(vector4f);
                    float f7 = vector4f.w > 0.01F ? vector4f.x / vector4f.w * 0.5F + 0.5F : 0.5F;
                    float f8 = vector4f.w > 0.01F ? vector4f.y / vector4f.w * 0.5F + 0.5F : 0.5F;
                    float f9 = (float)(now - inner.lastTime) / 1000.0F;
                    int k = this.circleColor(isSmoothGlow ? 0 : (int)(f9 * 120.0F) % 360);
                    int l = 24 + i * 16;
                    this.floatValues5[l] = deltaX;
                    this.floatValues5[l + 1] = f5;
                    this.floatValues5[l + 2] = deltaZ;
                    this.floatValues5[l + 3] = f * f3;
                    this.floatValues5[l + 4] = f1 * this.decalWidth.getValue() * (0.6F + 0.4F * this.size_c.getValue());
                    this.floatValues5[l + 5] = f2;
                    this.floatValues5[l + 6] = isSmoothGlow
                        ? f9 * (0.6F + this.spinSpeed.getValue() * (float) (Math.PI * 2))
                        : (float)(inner.lastTime % 9973L) * 0.013F;
                    this.floatValues5[l + 7] = isSmoothGlow ? 2.0F : (flag ? 1.0F : 0.0F);
                    this.floatValues5[l + 8] = (float)(k >> 16 & 0xFF) / 255.0F;
                    this.floatValues5[l + 9] = (float)(k >> 8 & 0xFF) / 255.0F;
                    this.floatValues5[l + 10] = (float)(k & 0xFF) / 255.0F;
                    this.floatValues5[l + 12] = f7;
                    this.floatValues5[l + 13] = f8;
                    if (isSmoothGlow) {
                        int i1 = this.circleColor(180);
                        this.floatValues5[l + 11] = (float)(i1 >> 16 & 0xFF) / 255.0F;
                        this.floatValues5[l + 14] = (float)(i1 >> 8 & 0xFF) / 255.0F;
                        this.floatValues5[l + 15] = (float)(i1 & 0xFF) / 255.0F;
                    }

                    i++;
                }
            }

            if (i != 0) {
                this.floatValues5[0] = (float)i;
                this.floatValues5[1] = (float)(now % 100000L) / 1000.0F;
                this.floatValues5[2] = (float)framebuffer.textureWidth;
                this.floatValues5[3] = (float)framebuffer.textureHeight;
                this.floatValues5[4] = 14.0F * this.decalWarp.getValue() * ((float)framebuffer.textureHeight / 1080.0F + 0.25F);
                this.floatValues5[5] = this.decalChroma.getValue() ? 1.4F : 0.0F;
                this.floatValues5[6] = isSmoothGlow && !this.glow.getValue() ? 0.0F : this.decalGlow.getValue();
                this.floatValues5[7] = isSmoothGlow ? 1.0F : 0.0F;
                this.matrix4f4.get(this.floatValues5, 8);
                this.jumpDecalPipeline.apply(framebuffer, this.floatValues5);
            }
        }
    }

    private void renderWaves(RenderEvent renderEvent, long now) {
        Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
        float lifetimeMs = (float)this.lifetimeMs();
        float f1 = lifetimeMs * 0.35F;
        float f2 = lifetimeMs - f1;
        float f3 = 1.5F * this.size_c.getValue();
        ArrayList list = new ArrayList();

        for (JumpCircle.Inner_jl inner : this.list26) {
            float elapsed = (float)(now - inner.lastTime);
            if (!(elapsed >= lifetimeMs)) {
                float radius;
                float glow;
                if (elapsed < f1) {
                    glow = 1.0F - (float)Math.pow((double)(1.0F - elapsed / f1), 3.0);
                    radius = f3 * glow;
                } else {
                    float f7 = (elapsed - f1) / f2;
                    radius = f3 * (1.0F + f7 * 0.18F);
                    glow = (1.0F - f7) * (1.0F - f7);
                }

                if (!(radius <= 0.001F) && !(glow <= 0.001F)) {
                    float thickness = this.waveWidth.getValue() * (1.0F - 0.5F * elapsed / lifetimeMs);
                    list.add(JumpWavesRenderer.jumpWave(inner.vec3d, cameraPos, radius, thickness, this.waveStrength.getValue() * glow, glow));
                }
            }
        }

        JumpWavesRenderer.renderJumpWaves(list, this.circleColor(0), renderEvent.getMatrixStack().peek().getPositionMatrix(), renderEvent.getProjectionMatrix());
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (this.allPlayers.getValue() && mc.player != null && mc.world != null) {
            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != mc.player
                    && Boolean.TRUE.equals(this.weakHashMap.put(player.getUuid(), player.isOnGround()))
                    && !player.isOnGround()) {
                    this.list26.add(new JumpCircle.Inner_jl(this, this, player.getEntityPos().add(0.0, 0.05, 0.0)));
                }
            }
        }
    }

    private int circleColor(int colorIndex) {
        String colorMode = this.colorMode.getValue();

        return switch (colorMode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.fade(colorIndex);
        };
    }

    private Identifier circleTexture() {
        String style = this.style.getValue();

        return switch (style) {
            case "Portal" -> BK_PORTAL;
            case "Sci-Fi" -> BK_SCIFI;
            default -> JUMP_NEW;
        };
    }

    private boolean isSmoothGlow() {
        return this.style.is("Smooth Glow");
    }

    private boolean isTexturedStyle() {
        return this.style.is("Romb") || this.style.is("Portal") || this.style.is("Sci-Fi");
    }

    private static void drawFracture(VertexConsumer buffer, Matrix4f positionMatrix, float var2, int crackDensity, int var4, int alpha) {
        int i = var4 >> 16 & 0xFF;
        int j = var4 >> 8 & 0xFF;
        int k = var4 & 0xFF;
        float f = 0.035F;

        for (int l = 0; l < crackDensity; l++) {
            float f1 = (float)((double)l * Math.PI * 2.0 / (double)crackDensity);
            float cos = MathHelper.cos((double)f1);
            float sin = MathHelper.sin((double)f1);
            float f4 = var2 * 0.5F;
            float f5 = (l % 2 == 0 ? 0.15F : -0.15F) * var2;
            float f6 = cos * f4 - sin * f5;
            float f7 = sin * f4 + cos * f5;
            float f8 = cos * var2;
            float f9 = sin * var2;
            buffer.vertex(positionMatrix, -sin * f, 0.0F, cos * f).color(i, j, k, alpha);
            buffer.vertex(positionMatrix, f6 - sin * f, 0.0F, f7 + cos * f).color(i, j, k, alpha);
            buffer.vertex(positionMatrix, f6 + sin * f, 0.0F, f7 - cos * f).color(i, j, k, alpha);
            buffer.vertex(positionMatrix, sin * f, 0.0F, -cos * f).color(i, j, k, alpha);
            buffer.vertex(positionMatrix, f6 - sin * f, 0.0F, f7 + cos * f).color(i, j, k, alpha);
            buffer.vertex(positionMatrix, f8, 0.0F, f9).color(i, j, k, 0);
            buffer.vertex(positionMatrix, f8 + sin * f * 0.5F, 0.0F, f9 - cos * f * 0.5F).color(i, j, k, 0);
            buffer.vertex(positionMatrix, f6 + sin * f, 0.0F, f7 - cos * f).color(i, j, k, alpha);
        }
    }

    private void drawTerrain(VertexConsumer buffer, MatrixStack matrixStack, Vec3d vec, float var4, float elapsed, int color, int color2, int alpha) {
        if (mc.world != null && alpha > 4) {
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            matrixStack.push();
            matrixStack.translate(-(vec.x - cameraPos.x), -(vec.y - cameraPos.y), -(vec.z - cameraPos.z));
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            float f = var4 * 1.15F;
            byte b0 = 48;
            float f1 = 0.14F + 0.06F * MathHelper.sin((double)(elapsed * 0.008F));
            float[] afloat = new float[b0 + 1];
            float[] afloat1 = new float[b0 + 1];
            float[] afloat2 = new float[b0 + 1];

            for (int i = 0; i <= b0; i++) {
                float f2 = (float)i / (float)b0 * (float) (Math.PI * 2);
                double d0 = vec.x + (double)(MathHelper.cos((double)f2) * f);
                double d1 = vec.z + (double)(MathHelper.sin((double)f2) * f);
                double d2 = this.groundHeight(d0, vec.y, d1) + 0.04;
                afloat[i] = (float)(d0 - cameraPos.x);
                afloat1[i] = (float)(d2 - cameraPos.y);
                afloat2[i] = (float)(d1 - cameraPos.z);
            }

            int k = ColorUtil.replAlpha(color, alpha);
            int l = ColorUtil.replAlpha(color2, alpha);

            for (int i1 = 0; i1 < b0; i1++) {
                int j = (i1 & 1) == 0 ? k : l;
                int j1 = j & 16777215;
                float f3 = (float)i1 / (float)b0 * (float) (Math.PI * 2);
                float f9 = (float)(i1 + 1) / (float)b0 * (float) (Math.PI * 2);
                float f4 = MathHelper.cos((double)f3) * f1;
                float f5 = MathHelper.sin((double)f3) * f1;
                float f6 = MathHelper.cos((double)f9) * f1;
                float f7 = MathHelper.sin((double)f9) * f1;
                buffer.vertex(positionMatrix, afloat[i1] - f4, afloat1[i1], afloat2[i1] - f5).color(j1);
                buffer.vertex(positionMatrix, afloat[i1] + f4, afloat1[i1], afloat2[i1] + f5).color(j);
                buffer.vertex(positionMatrix, afloat[i1 + 1] + f6, afloat1[i1 + 1], afloat2[i1 + 1] + f7).color(j);
                buffer.vertex(positionMatrix, afloat[i1 + 1] - f6, afloat1[i1 + 1], afloat2[i1 + 1] - f7).color(j1);
                float f8 = 0.28F;
                buffer.vertex(positionMatrix, afloat[i1], afloat1[i1], afloat2[i1]).color(j);
                buffer.vertex(positionMatrix, afloat[i1], afloat1[i1] + f8, afloat2[i1]).color(j1);
                buffer.vertex(positionMatrix, afloat[i1 + 1], afloat1[i1 + 1] + f8, afloat2[i1 + 1]).color(j1);
                buffer.vertex(positionMatrix, afloat[i1 + 1], afloat1[i1 + 1], afloat2[i1 + 1]).color(j);
            }

            matrixStack.pop();
        }
    }

    private static void drawFractureSouls(VertexConsumer buffer, Matrix4f positionMatrix, float var2, int soulsCount, float elapsed, int var5, int alpha) {
        int i = var5 >> 16 & 0xFF;
        int j = var5 >> 8 & 0xFF;
        int k = var5 & 0xFF;
        float f = 0.08F;

        for (int l = 0; l < soulsCount; l++) {
            float f1 = (float)l * 137.5F;
            float f2 = (elapsed * 0.001F + (float)l * (1.0F / (float)soulsCount)) % 1.0F;
            float f3 = var2 * (0.2F + 0.6F * (float)(l * 37 % 100) / 100.0F);
            float f4 = (float)Math.toRadians((double)f1);
            float f5 = MathHelper.cos((double)f4) * f3;
            float f6 = MathHelper.sin((double)f4) * f3;
            float f7 = f2 * 1.2F;
            int i1 = (int)((float)alpha * (1.0F - f2) * MathHelper.sin((double)(f2 * (float) Math.PI)));
            if (i1 > 2) {
                buffer.vertex(positionMatrix, f5 - f, f7, f6).color(i, j, k, 0);
                buffer.vertex(positionMatrix, f5, f7 + f, f6).color(i, j, k, i1);
                buffer.vertex(positionMatrix, f5 + f, f7, f6).color(i, j, k, 0);
                buffer.vertex(positionMatrix, f5, f7 - f, f6).color(i, j, k, i1);
            }
        }
    }

    private static void drawVortex(VertexConsumer buffer, Matrix4f positionMatrix, float var2, float elapsed, int from, int to, int alpha) {
        if (alpha > 4) {
            float f = elapsed * 0.005F;
            byte b0 = 6;
            byte b1 = 16;

            for (int i = 0; i < b0; i++) {
                float f1 = f + (float)i * (float) (Math.PI * 2) / (float)b0;

                for (int j = 0; j < b1; j++) {
                    float progress = (float)j / (float)b1;
                    float progress2 = (float)(j + 1) / (float)b1;
                    float f4 = var2 * 1.25F * progress;
                    float f5 = var2 * 1.25F * progress2;
                    float f6 = f1 + progress * 2.4F;
                    float f7 = f1 + progress2 * 2.4F;
                    float f8 = (0.09F - 0.06F * progress) * Math.max(0.5F, var2);
                    float f9 = (0.09F - 0.06F * progress2) * Math.max(0.5F, var2);
                    float f10 = MathHelper.cos((double)f6) * f4;
                    float f11 = MathHelper.sin((double)f6) * f4;
                    float f12 = MathHelper.cos((double)f7) * f5;
                    float f13 = MathHelper.sin((double)f7) * f5;
                    float f14 = -MathHelper.sin((double)f6) * f8;
                    float f15 = MathHelper.cos((double)f6) * f8;
                    float f16 = -MathHelper.sin((double)f7) * f9;
                    float f17 = MathHelper.cos((double)f7) * f9;
                    int k = ColorUtil.replAlpha(ColorUtil.interpolateColor(from, to, progress), (int)((float)alpha * (1.0F - progress * 0.75F)));
                    int l = ColorUtil.replAlpha(ColorUtil.interpolateColor(from, to, progress2), (int)((float)alpha * (1.0F - progress2 * 0.85F)));
                    buffer.vertex(positionMatrix, f10 - f14, 0.02F + progress * 0.16F, f11 - f15).color(k & 16777215);
                    buffer.vertex(positionMatrix, f10 + f14, 0.02F + progress * 0.16F, f11 + f15).color(k);
                    buffer.vertex(positionMatrix, f12 + f16, 0.02F + progress2 * 0.16F, f13 + f17).color(l);
                    buffer.vertex(positionMatrix, f12 - f16, 0.02F + progress2 * 0.16F, f13 - f17).color(l & 16777215);
                }
            }
        }
    }

    private static void drawIridescent(VertexConsumer buffer, Matrix4f positionMatrix, float var2, float elapsed, int alpha) {
        if (alpha > 4) {
            float f = elapsed * 0.0024F;
            byte b0 = 48;

            for (int i = 0; i < 2; i++) {
                float f1 = var2 * (i == 0 ? 1.15F : 0.72F);
                float f2 = (i == 0 ? 0.16F : 0.09F) * Math.max(0.6F, var2 * 0.65F);
                float f3 = 0.02F + (float)i * 0.08F;
                float f4 = i == 0 ? 1.0F : -1.4F;

                for (int j = 0; j < b0; j++) {
                    float f5 = (float)j / (float)b0 * (float) (Math.PI * 2);
                    float f6 = (float)(j + 1) / (float)b0 * (float) (Math.PI * 2);
                    float f7 = ((float)j / (float)b0 + f * f4) % 1.0F;
                    float f8 = ((float)(j + 1) / (float)b0 + f * f4) % 1.0F;
                    if (f7 < 0.0F) {
                        f7++;
                    }

                    if (f8 < 0.0F) {
                        f8++;
                    }

                    int k = ColorUtil.replAlpha(Color.HSBtoRGB(f7, 0.75F, 1.0F), alpha);
                    int l = ColorUtil.replAlpha(Color.HSBtoRGB(f8, 0.75F, 1.0F), alpha);
                    float cos = MathHelper.cos((double)f5);
                    float sin = MathHelper.sin((double)f5);
                    float cos2 = MathHelper.cos((double)f6);
                    float sin2 = MathHelper.sin((double)f6);
                    buffer.vertex(positionMatrix, cos * (f1 - f2), f3, sin * (f1 - f2)).color(k & 16777215);
                    buffer.vertex(positionMatrix, cos * f1, f3 + 0.01F, sin * f1).color(k);
                    buffer.vertex(positionMatrix, cos2 * f1, f3 + 0.01F, sin2 * f1).color(l);
                    buffer.vertex(positionMatrix, cos2 * (f1 - f2), f3, sin2 * (f1 - f2)).color(l & 16777215);
                    buffer.vertex(positionMatrix, cos * f1, f3 + 0.01F, sin * f1).color(k);
                    buffer.vertex(positionMatrix, cos * (f1 + f2), f3, sin * (f1 + f2)).color(k & 16777215);
                    buffer.vertex(positionMatrix, cos2 * (f1 + f2), f3, sin2 * (f1 + f2)).color(l & 16777215);
                    buffer.vertex(positionMatrix, cos2 * f1, f3 + 0.01F, sin2 * f1).color(l);
                }
            }
        }
    }

    private void drawTexture(VertexConsumer buffer, Matrix4f positionMatrix, Matrix3f normalMatrix, float var4, float var5, float var6, float var7, int[] var8, int alpha) {
        if (alpha > 0) {
            this.vector3f4.set(0.0F, 0.0F, 1.0F);
            normalMatrix.transform(this.vector3f4);
            this.vector3f4.normalize();
            float x = this.vector3f4.x;
            float y = this.vector3f4.y;
            float z = this.vector3f4.z;
            float f3 = var4 + var6;
            float f4 = var5 + var7;
            buffer.vertex(positionMatrix, var4, var5, 0.0F)
                .color(ColorUtil.replAlpha(var8[0], alpha))
                .texture(0.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(x, y, z);
            buffer.vertex(positionMatrix, f3, var5, 0.0F)
                .color(ColorUtil.replAlpha(var8[1], alpha))
                .texture(1.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(x, y, z);
            buffer.vertex(positionMatrix, f3, f4, 0.0F)
                .color(ColorUtil.replAlpha(var8[2], alpha))
                .texture(1.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(x, y, z);
            buffer.vertex(positionMatrix, var4, f4, 0.0F)
                .color(ColorUtil.replAlpha(var8[3], alpha))
                .texture(0.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(x, y, z);
        }
    }

    private void drawTextureGlow(Immediate consumers, MatrixStack matrixStack, float var3, float var4) {
        VertexConsumer buffer = consumers.getBuffer(ROMB_ESP.apply(this.circleTexture()));
        byte b0 = 20;
        float f = var3 * 0.15F;
        float f1 = var3 * 0.25F;
        this.vector3f4.set(0.0F, 1.0F, 0.0F);
        matrixStack.peek().getNormalMatrix().transform(this.vector3f4);
        this.vector3f4.normalize();
        float x = this.vector3f4.x;
        float y = this.vector3f4.y;
        float z = this.vector3f4.z;
        Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
        int i = this.circleColor(0);
        int j = this.circleColor(90);
        int k = this.circleColor(180);
        int l = this.circleColor(270);

        for (int i1 = 0; i1 < b0; i1++) {
            float f5 = (float)i1 / (float)b0;
            float f6 = f * f5;
            float f7 = var4 * (1.0F - f5) * 0.15F;
            if (!(f7 <= 0.004F)) {
                float f8 = var3 + f1 * f5;
                float f9 = f8 / 2.0F;
                int j1 = (int)(f7 * 255.0F);
                buffer.vertex(positionMatrix, -f9, f6, -f9)
                    .color(i >> 16 & 0xFF, i >> 8 & 0xFF, i & 0xFF, j1)
                    .texture(0.0F, 0.0F)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(x, y, z);
                buffer.vertex(positionMatrix, -f9, f6, f9)
                    .color(j >> 16 & 0xFF, j >> 8 & 0xFF, j & 0xFF, j1)
                    .texture(0.0F, 1.0F)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(x, y, z);
                buffer.vertex(positionMatrix, f9, f6, f9)
                    .color(k >> 16 & 0xFF, k >> 8 & 0xFF, k & 0xFF, j1)
                    .texture(1.0F, 1.0F)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(x, y, z);
                buffer.vertex(positionMatrix, f9, f6, -f9)
                    .color(l >> 16 & 0xFF, l >> 8 & 0xFF, l & 0xFF, j1)
                    .texture(1.0F, 0.0F)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(x, y, z);
            }
        }
    }

    private static void drawBoxes(VertexConsumer buffer, Matrix4f positionMatrix, float var2, float var3, int from, int to, int alpha) {
        if (alpha > 4) {
            float clamped = MathHelper.clamp(var3, 0.0F, 1.3F);
            byte b0 = 12;
            float f1 = var2 * (0.45F + 0.75F * Math.min(1.0F, clamped));

            for (int i = 0; i < b0; i++) {
                float f2 = (float)i * (float) (Math.PI * 2) / (float)b0 + clamped * 0.6F;
                float f3 = MathHelper.cos((double)f2) * f1;
                float f4 = MathHelper.sin((double)f2) * f1;
                float f5 = MathHelper.sin((double)(Math.min(1.0F, clamped) * (float) Math.PI)) * (0.35F + 0.18F * (float)(i % 3));
                float f6 = (0.065F + 0.03F * (float)(i % 2)) * Math.max(0.6F, var2 * 0.7F) * Math.max(0.2F, 1.0F - clamped * 0.55F);
                int j = ColorUtil.replAlpha(ColorUtil.interpolateColor(from, to, (float)i / (float)b0), alpha);
                float f7 = f3 - f6;
                float f8 = f3 + f6;
                float f9 = f5 + f6 * 2.0F;
                float f10 = f4 - f6;
                float f11 = f4 + f6;
                buffer.vertex(positionMatrix, f7, f5, f11).color(j);
                buffer.vertex(positionMatrix, f8, f5, f11).color(j);
                buffer.vertex(positionMatrix, f8, f9, f11).color(j);
                buffer.vertex(positionMatrix, f7, f9, f11).color(j);
                buffer.vertex(positionMatrix, f8, f5, f10).color(j);
                buffer.vertex(positionMatrix, f7, f5, f10).color(j);
                buffer.vertex(positionMatrix, f7, f9, f10).color(j);
                buffer.vertex(positionMatrix, f8, f9, f10).color(j);
                buffer.vertex(positionMatrix, f7, f5, f10).color(j);
                buffer.vertex(positionMatrix, f7, f5, f11).color(j);
                buffer.vertex(positionMatrix, f7, f9, f11).color(j);
                buffer.vertex(positionMatrix, f7, f9, f10).color(j);
                buffer.vertex(positionMatrix, f8, f5, f11).color(j);
                buffer.vertex(positionMatrix, f8, f5, f10).color(j);
                buffer.vertex(positionMatrix, f8, f9, f10).color(j);
                buffer.vertex(positionMatrix, f8, f9, f11).color(j);
                buffer.vertex(positionMatrix, f7, f9, f11).color(j);
                buffer.vertex(positionMatrix, f8, f9, f11).color(j);
                buffer.vertex(positionMatrix, f8, f9, f10).color(j);
                buffer.vertex(positionMatrix, f7, f9, f10).color(j);
                buffer.vertex(positionMatrix, f7, f5, f10).color(j);
                buffer.vertex(positionMatrix, f8, f5, f10).color(j);
                buffer.vertex(positionMatrix, f8, f5, f11).color(j);
                buffer.vertex(positionMatrix, f7, f5, f11).color(j);
            }
        }
    }

    private static void drawNova(VertexConsumer buffer, Matrix4f positionMatrix, float var2, float elapsed, int var4, int var5, int alpha) {
        int i = var4 >> 16 & 0xFF;
        int j = var4 >> 8 & 0xFF;
        int k = var4 & 0xFF;
        int l = var5 >> 16 & 0xFF;
        int i1 = var5 >> 8 & 0xFF;
        int j1 = var5 & 0xFF;
        float f = var2 * 0.28F;

        for (int k1 = 0; k1 < 48; k1++) {
            float f1 = FLOAT_VALUES_4[k1];
            float f2 = FLOAT_VALUES_5[k1];
            float f3 = FLOAT_VALUES_4[k1 + 1];
            float f4 = FLOAT_VALUES_5[k1 + 1];
            buffer.vertex(positionMatrix, 0.0F, 0.0F, 0.0F).color(i, j, k, alpha);
            buffer.vertex(positionMatrix, f1 * f, 0.0F, f2 * f).color(l, i1, j1, (int)((float)alpha * 0.4F));
            buffer.vertex(positionMatrix, f3 * f, 0.0F, f4 * f).color(l, i1, j1, (int)((float)alpha * 0.4F));
            buffer.vertex(positionMatrix, 0.0F, 0.0F, 0.0F).color(i, j, k, alpha);
        }

        byte b0 = 16;
        float f13 = (float)(Math.PI / (double)b0);

        for (int l1 = 0; l1 < b0; l1++) {
            float f14 = (float)((double)l1 * 2.0 * Math.PI / (double)b0) + elapsed * 0.0015F;
            boolean flag = l1 % 2 == 0;
            float f5 = var2 * (flag ? 1.0F + 0.18F * MathHelper.sin((double)(elapsed * 0.008F + (float)l1)) : 0.58F);
            float cos = MathHelper.cos((double)f14);
            float sin = MathHelper.sin((double)f14);
            float cos2 = MathHelper.cos((double)(f14 - f13 * 0.7F));
            float sin2 = MathHelper.sin((double)(f14 - f13 * 0.7F));
            float cos3 = MathHelper.cos((double)(f14 + f13 * 0.7F));
            float sin3 = MathHelper.sin((double)(f14 + f13 * 0.7F));
            float f12 = f * 0.85F;
            buffer.vertex(positionMatrix, cos2 * f12, 0.0F, sin2 * f12).color(i, j, k, alpha);
            buffer.vertex(positionMatrix, cos * f5, 0.0F, sin * f5).color(l, i1, j1, 0);
            buffer.vertex(positionMatrix, cos * f5, 0.0F, sin * f5).color(l, i1, j1, 0);
            buffer.vertex(positionMatrix, cos3 * f12, 0.0F, sin3 * f12).color(i, j, k, alpha);
        }

        byte b1 = 12;

        for (int i2 = 0; i2 < b1; i2++) {
            float f15 = (float)((double)i2 * 2.0 * Math.PI / (double)b1) + elapsed * 0.003F;
            float f16 = var2 * (0.6F + 0.35F * MathHelper.sin((double)(elapsed * 0.005F + (float)i2 * 1.7F)));
            float f17 = MathHelper.cos((double)f15) * f16;
            float f18 = MathHelper.sin((double)f15) * f16;
            float f19 = var2 * 0.045F;
            int j2 = (int)((float)alpha * (0.4F + 0.6F * MathHelper.sin((double)(elapsed * 0.01F + (float)i2))));
            buffer.vertex(positionMatrix, f17 - f19, 0.0F, f18).color(i, j, k, 0);
            buffer.vertex(positionMatrix, f17, 0.0F, f18 + f19).color(l, i1, j1, j2);
            buffer.vertex(positionMatrix, f17 + f19, 0.0F, f18).color(i, j, k, 0);
            buffer.vertex(positionMatrix, f17, 0.0F, f18 - f19).color(l, i1, j1, j2);
        }
    }

    private boolean isDistortionStyle() {
        return this.style.is("Distortion") || this.style.is("Rift");
    }

    private long lifetimeMs() {
        return Math.max(200L, this.lifetime.getValue().longValue());
    }

    private double groundHeight(double var1, double y, double var5) {
        if (mc.world == null) {
            return y;
        } else {
            int i = MathHelper.floor(var1);
            int j = MathHelper.floor(var5);
            int k = MathHelper.floor(y + 1.5);

            for (int l = 0; l <= 4; l++) {
                BlockPos pos = new BlockPos(i, k - l, j);
                BlockState blockState = mc.world.getBlockState(pos);
                if (!blockState.isAir() && !(blockState.getBlock() instanceof PlantBlock) && !(blockState.getBlock() instanceof CarpetBlock)) {
                    VoxelShape collisionShape = blockState.getCollisionShape(mc.world, pos);
                    if (!collisionShape.isEmpty()) {
                        return (double)pos.getY() + collisionShape.getMax(Axis.Y);
                    }
                }
            }

            return y - 0.05;
        }
    }

    @Subscribe
    public void onJump(JumpEvent jumpEvent) {
        int circlesPerJump = Math.max(1, this.circlesPerJump.getValue().intValue());

        for (int j = 0; j < circlesPerJump; j++) {
            this.list26.add(new JumpCircle.Inner_jl(this, this, mc.player.getEntityPos().add(0.0, 0.05, 0.0)));
        }
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (!this.list26.isEmpty()) {
            long now = System.currentTimeMillis();
            long j = 800L + this.lifetimeMs();
            this.list26.removeIf(inner -> now - inner.lastTime > j);
            if (!this.list26.isEmpty()) {
                if (this.isDistortionStyle() || this.isSmoothGlow()) {
                    this.renderScreenRings(renderEvent, now);
                } else if (this.style.is("Ripple Wave")) {
                    this.renderWaves(renderEvent, now);
                } else {
                    Immediate consumers = VertexConsumerProvider.immediate(this.allocator);
                    MatrixStack matrixStack = renderEvent.getMatrixStack();
                    int k = this.circleColor(1);
                    short short1 = 255;

                    for (JumpCircle.Inner_jl inner : this.list26) {
                        if (now - inner.lastTime > this.lifetimeMs() && !inner.flag) {
                            inner.easedAnimation.run(0.0, 0.5, Easings.SINE_OUT);
                            inner.easedAnimation2.run(2.0, 0.5, Easings.SINE_OUT);
                            inner.flag = true;
                        }

                        inner.easedAnimation.update();
                        inner.easedAnimation2.update();
                        float f = (float)inner.easedAnimation2.getValue();
                        double deltaX = inner.vec3d.x - mc.gameRenderer.getCamera().getCameraPos().x;
                        double deltaY = inner.vec3d.y - mc.gameRenderer.getCamera().getCameraPos().y;
                        double deltaZ = inner.vec3d.z - mc.gameRenderer.getCamera().getCameraPos().z;
                        float f1 = this.size_c.getValue() * f;
                        float f2 = this.spinSpeed.getValue() * (float)(now - inner.lastTime) / 1000.0F * 360.0F;
                        float f3 = 1.0F;
                        if (!(f1 <= 0.0F)) {
                            int alpha = (int)((float)short1 * f3 * inner.easedAnimation.get());
                            matrixStack.push();
                            matrixStack.translate(deltaX, deltaY, deltaZ);
                            boolean isTexturedStyle = this.isTexturedStyle();
                            if (isTexturedStyle) {
                                matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
                            }

                            if (f2 != 0.0F) {
                                matrixStack.multiply((isTexturedStyle ? RotationAxis.POSITIVE_Z : RotationAxis.POSITIVE_Y).rotationDegrees(f2));
                            }

                            Entry entry = matrixStack.peek();
                            Matrix4f positionMatrix = entry.getPositionMatrix();
                            Matrix3f normalMatrix = entry.getNormalMatrix();
                            if (this.style.is("Nova")) {
                                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_14);
                                drawNova(buffer, positionMatrix, f1, (float)(now - inner.lastTime), this.circleColor(0), this.circleColor(180), alpha);
                            } else if (this.style.is("Fracture")) {
                                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_14);
                                int crackDensity = this.crackDensity.getValue().intValue();
                                drawFracture(buffer, positionMatrix, f1, crackDensity, this.circleColor(0), alpha);
                                int soulsCount = this.soulsCount.getValue().intValue();
                                drawFractureSouls(buffer, positionMatrix, f1, soulsCount, (float)(now - inner.lastTime), this.circleColor(180), alpha);
                            } else if (this.style.is("Terrain")) {
                                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_14);
                                this.drawTerrain(
                                    buffer,
                                    matrixStack,
                                    inner.vec3d,
                                    f1,
                                    (float)(now - inner.lastTime),
                                    this.circleColor(0),
                                    this.circleColor(180),
                                    alpha
                                );
                            } else if (this.style.is("Vortex")) {
                                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_14);
                                drawVortex(buffer, positionMatrix, f1, (float)(now - inner.lastTime), this.circleColor(0), this.circleColor(180), alpha);
                            } else if (this.style.is("Iridescent")) {
                                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_14);
                                drawIridescent(buffer, positionMatrix, f1, (float)(now - inner.lastTime), alpha);
                            } else if (this.style.is("Boxes")) {
                                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_14);
                                drawBoxes(
                                    buffer,
                                    positionMatrix,
                                    f1,
                                    (float)(now - inner.lastTime) / Math.max(200.0F, (float)this.lifetimeMs()),
                                    this.circleColor(0),
                                    this.circleColor(180),
                                    alpha
                                );
                            } else {
                                VertexConsumer buffer = consumers.getBuffer(ROMB_ESP.apply(this.circleTexture()));
                                this.drawTexture(
                                    buffer,
                                    positionMatrix,
                                    normalMatrix,
                                    -f1 / 2.0F,
                                    -f1 / 2.0F,
                                    f1,
                                    f1,
                                    new int[]{this.circleColor(0), this.circleColor(90), this.circleColor(180), this.circleColor(360)},
                                    alpha
                                );
                            }

                            matrixStack.pop();
                            if (isTexturedStyle && this.glow.getValue()) {
                                matrixStack.push();
                                matrixStack.translate(deltaX, deltaY, deltaZ);
                                this.drawTextureGlow(consumers, matrixStack, f1, f3 * inner.easedAnimation.get());
                                matrixStack.pop();
                            }
                        }
                    }

                    consumers.draw();
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.jumpDecalPipeline.reset();
    }

    static {
        for (int i = 0; i <= 48; i++) {
            double d0 = (double)i / 48.0 * Math.PI * 2.0;
            FLOAT_VALUES_4[i] = MathHelper.cos((double)((float)d0));
            FLOAT_VALUES_5[i] = MathHelper.sin((double)((float)d0));
        }
    }

    @Environment(EnvType.CLIENT)
    private class Inner_jl {
        private final Vec3d vec3d;
        private final long lastTime;
        private final EasedAnimation easedAnimation = new EasedAnimation();
        private final EasedAnimation easedAnimation2 = new EasedAnimation();
        private boolean flag;

        public Inner_jl(JumpCircle jumpCircle, JumpCircle jumpCircle2, Vec3d vec) {
            this.vec3d = vec;
            this.lastTime = System.currentTimeMillis();
            String animation = jumpCircle2.animation.getValue();

            Easing easing = switch (animation) {
                case "Bounce" -> Easings.BACK_OUT;
                case "Elastic" -> Easings.ELASTIC_OUT;
                case "Pop" -> Easings.EXPO_OUT;
                default -> Easings.SINE_OUT;
            };
            this.easedAnimation.run(1.0, 0.5, easing);
            this.easedAnimation2.run(1.0, 0.5, easing);
        }
    }
}

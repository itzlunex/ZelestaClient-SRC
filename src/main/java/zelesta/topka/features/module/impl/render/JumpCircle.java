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
    private final List<JumpCircle.Inner_jl> list = new ArrayList<>();
    public NumberSetting size_c = new NumberSetting(this, "Size", 1.0F, 0.2F, 3.0F, 0.1F);
    public BooleanSetting glow = new BooleanSetting(this, "Glow", true).setVisible(() -> this.priv_ris() || this.priv_aair());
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
    public NumberSetting decalWarp = new NumberSetting(this, "Warp", 1.0F, 0.0F, 3.0F, 0.05F).setVisible(this::priv_yir);
    public NumberSetting decalWidth = new NumberSetting(this, "Ring width", 1.0F, 0.3F, 3.0F, 0.05F).setVisible(() -> this.priv_yir() || this.priv_aair());
    public BooleanSetting decalChroma = new BooleanSetting(this, "Chromatic edge", true).setVisible(() -> this.style.is("Distortion"));
    public NumberSetting decalGlow = new NumberSetting(this, "Glow strength", 1.0F, 0.0F, 3.0F, 0.05F)
        .setVisible(() -> this.priv_yir() || this.priv_aair() && this.glow.getValue());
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
    private final Vector3f vector3f = new Vector3f();
    private static final int INT_VALUE = 1024;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/world/textured_quads"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    public static final Function<Identifier, RenderLayer> ROMB_ESP = Util.memoize(var0x -> {
        RenderSetup rendersetup = RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", var0x).translucent().expectedBufferSize(1536).build();
        return RenderLayer.of("wtex", rendersetup);
    });
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "jumpcircle_ring"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "jumpcircle_ring", RenderSetup.builder(RENDER_PIPELINE_2).expectedBufferSize(4096).build()
    );
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/visuals/jump_new.png");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/visuals/jumpcircle/bk_portal.png");
    private static final Identifier IDENTIFIER_3 = Identifier.of("client", "textures/visuals/jumpcircle/bk_scifi.png");
    private static final float FLOAT_VALUE = 1.5F;
    private static final float FLOAT_VALUE_2 = 0.35F;
    private static final float FLOAT_VALUE_3 = 0.18F;
    private static final float FLOAT_VALUE_4 = 1.6F;
    private static final float FLOAT_VALUE_5 = 1.0F;
    private final JumpDecalPipeline jumpDecalPipeline = new JumpDecalPipeline();
    private final float[] floatValues = new float[408];
    private final Matrix4f matrix4f = new Matrix4f();
    private final Matrix4f matrix4f2 = new Matrix4f();
    private static final int INT_VALUE_2 = 48;
    private static final float[] FLOAT_VALUES = new float[49];
    private static final float[] FLOAT_VALUES_2 = new float[49];

    private void priv_bbir(RenderEvent var1, long var2) {
        if (mc.getFramebuffer() != null) {
            Framebuffer framebuffer = mc.getFramebuffer();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            boolean flag = this.style.is("Rift");
            boolean flag1 = this.priv_aair();
            float f = (flag1 ? 1.0F : 1.6F) * this.size_c.getValue() * (flag ? 1.15F : 1.0F);
            float f1 = flag1 ? 0.07F : (flag ? 0.05F : 0.16F);
            double d0 = flag1 ? 1.35 : (flag ? 1.15 : 1.6);
            this.matrix4f.set(var1.getProjectionMatrix()).mul(var1.getMatrixStack().peek().getPositionMatrix());
            this.matrix4f.invert(this.matrix4f2);
            Vector4f vector4f = new Vector4f();
            Arrays.fill(this.floatValues, 0.0F);
            int i = 0;

            for (int j = this.list.size() - 1; j >= 0 && i < 24; j--) {
                JumpCircle.Inner_jl jumpcircle$inner_jl = this.list.get(j);
                if (var2 - jumpcircle$inner_jl.longValue > this.priv_lir() && !jumpcircle$inner_jl.flag) {
                    jumpcircle$inner_jl.easedAnimation.run(0.0, 0.5, Easings.SINE_OUT);
                    jumpcircle$inner_jl.easedAnimation2.run(d0, 0.5, Easings.SINE_OUT);
                    jumpcircle$inner_jl.flag = true;
                }

                jumpcircle$inner_jl.easedAnimation.update();
                jumpcircle$inner_jl.easedAnimation2.update();
                float f2 = (float)jumpcircle$inner_jl.easedAnimation.getValue();
                float f3 = (float)jumpcircle$inner_jl.easedAnimation2.getValue();
                if (!(f2 <= 0.01F) && !(f3 <= 0.01F)) {
                    float f4 = (float)(jumpcircle$inner_jl.vec3d.x - vec3d.x);
                    float f5 = (float)(jumpcircle$inner_jl.vec3d.y - 0.05 - vec3d.y);
                    float f6 = (float)(jumpcircle$inner_jl.vec3d.z - vec3d.z);
                    vector4f.set(f4, f5, f6, 1.0F);
                    this.matrix4f.transform(vector4f);
                    float f7 = vector4f.w > 0.01F ? vector4f.x / vector4f.w * 0.5F + 0.5F : 0.5F;
                    float f8 = vector4f.w > 0.01F ? vector4f.y / vector4f.w * 0.5F + 0.5F : 0.5F;
                    float f9 = (float)(var2 - jumpcircle$inner_jl.longValue) / 1000.0F;
                    int k = this.priv_mir(flag1 ? 0 : (int)(f9 * 120.0F) % 360);
                    int l = 24 + i * 16;
                    this.floatValues[l] = f4;
                    this.floatValues[l + 1] = f5;
                    this.floatValues[l + 2] = f6;
                    this.floatValues[l + 3] = f * f3;
                    this.floatValues[l + 4] = f1 * this.decalWidth.getValue() * (0.6F + 0.4F * this.size_c.getValue());
                    this.floatValues[l + 5] = f2;
                    this.floatValues[l + 6] = flag1
                        ? f9 * (0.6F + this.spinSpeed.getValue() * (float) (Math.PI * 2))
                        : (float)(jumpcircle$inner_jl.longValue % 9973L) * 0.013F;
                    this.floatValues[l + 7] = flag1 ? 2.0F : (flag ? 1.0F : 0.0F);
                    this.floatValues[l + 8] = (float)(k >> 16 & 0xFF) / 255.0F;
                    this.floatValues[l + 9] = (float)(k >> 8 & 0xFF) / 255.0F;
                    this.floatValues[l + 10] = (float)(k & 0xFF) / 255.0F;
                    this.floatValues[l + 12] = f7;
                    this.floatValues[l + 13] = f8;
                    if (flag1) {
                        int i1 = this.priv_mir(180);
                        this.floatValues[l + 11] = (float)(i1 >> 16 & 0xFF) / 255.0F;
                        this.floatValues[l + 14] = (float)(i1 >> 8 & 0xFF) / 255.0F;
                        this.floatValues[l + 15] = (float)(i1 & 0xFF) / 255.0F;
                    }

                    i++;
                }
            }

            if (i != 0) {
                this.floatValues[0] = (float)i;
                this.floatValues[1] = (float)(var2 % 100000L) / 1000.0F;
                this.floatValues[2] = (float)framebuffer.textureWidth;
                this.floatValues[3] = (float)framebuffer.textureHeight;
                this.floatValues[4] = 14.0F * this.decalWarp.getValue() * ((float)framebuffer.textureHeight / 1080.0F + 0.25F);
                this.floatValues[5] = this.decalChroma.getValue() ? 1.4F : 0.0F;
                this.floatValues[6] = flag1 && !this.glow.getValue() ? 0.0F : this.decalGlow.getValue();
                this.floatValues[7] = flag1 ? 1.0F : 0.0F;
                this.matrix4f2.get(this.floatValues, 8);
                this.jumpDecalPipeline.apply(framebuffer, this.floatValues);
            }
        }
    }

    private void priv_ais(RenderEvent var1, long var2) {
        Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
        float f = (float)this.priv_lir();
        float f1 = f * 0.35F;
        float f2 = f - f1;
        float f3 = 1.5F * this.size_c.getValue();
        ArrayList arraylist = new ArrayList();

        for (JumpCircle.Inner_jl jumpcircle$inner_jl : this.list) {
            float f4 = (float)(var2 - jumpcircle$inner_jl.longValue);
            if (!(f4 >= f)) {
                float f5;
                float f6;
                if (f4 < f1) {
                    f6 = 1.0F - (float)Math.pow((double)(1.0F - f4 / f1), 3.0);
                    f5 = f3 * f6;
                } else {
                    float f7 = (f4 - f1) / f2;
                    f5 = f3 * (1.0F + f7 * 0.18F);
                    f6 = (1.0F - f7) * (1.0F - f7);
                }

                if (!(f5 <= 0.001F) && !(f6 <= 0.001F)) {
                    float f8 = this.waveWidth.getValue() * (1.0F - 0.5F * f4 / f);
                    arraylist.add(JumpWavesRenderer.jumpWave(jumpcircle$inner_jl.vec3d, vec3d, f5, f8, this.waveStrength.getValue() * f6, f6));
                }
            }
        }

        JumpWavesRenderer.renderJumpWaves(arraylist, this.priv_mir(0), var1.getMatrixStack().peek().getPositionMatrix(), var1.getProjectionMatrix());
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (this.allPlayers.getValue() && mc.player != null && mc.world != null) {
            for (PlayerEntity playerentity : mc.world.getPlayers()) {
                if (playerentity != mc.player
                    && Boolean.TRUE.equals(this.weakHashMap.put(playerentity.getUuid(), playerentity.isOnGround()))
                    && !playerentity.isOnGround()) {
                    this.list.add(new JumpCircle.Inner_jl(this, this, playerentity.getEntityPos().add(0.0, 0.05, 0.0)));
                }
            }
        }
    }

    private int priv_mir(int var1) {
        String s = this.colorMode.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.fade(var1);
        };
    }

    private Identifier priv_nir() {
        String s = this.style.getValue();

        return switch (s) {
            case "Portal" -> IDENTIFIER_2;
            case "Sci-Fi" -> IDENTIFIER_3;
            default -> IDENTIFIER;
        };
    }

    private boolean priv_aair() {
        return this.style.is("Smooth Glow");
    }

    private boolean priv_ris() {
        return this.style.is("Romb") || this.style.is("Portal") || this.style.is("Sci-Fi");
    }

    private static void priv_tis(VertexConsumer var0, Matrix4f var1, float var2, int var3, int var4, int var5) {
        int i = var4 >> 16 & 0xFF;
        int j = var4 >> 8 & 0xFF;
        int k = var4 & 0xFF;
        float f = 0.035F;

        for (int l = 0; l < var3; l++) {
            float f1 = (float)((double)l * Math.PI * 2.0 / (double)var3);
            float f2 = MathHelper.cos((double)f1);
            float f3 = MathHelper.sin((double)f1);
            float f4 = var2 * 0.5F;
            float f5 = (l % 2 == 0 ? 0.15F : -0.15F) * var2;
            float f6 = f2 * f4 - f3 * f5;
            float f7 = f3 * f4 + f2 * f5;
            float f8 = f2 * var2;
            float f9 = f3 * var2;
            var0.vertex(var1, -f3 * f, 0.0F, f2 * f).color(i, j, k, var5);
            var0.vertex(var1, f6 - f3 * f, 0.0F, f7 + f2 * f).color(i, j, k, var5);
            var0.vertex(var1, f6 + f3 * f, 0.0F, f7 - f2 * f).color(i, j, k, var5);
            var0.vertex(var1, f3 * f, 0.0F, -f2 * f).color(i, j, k, var5);
            var0.vertex(var1, f6 - f3 * f, 0.0F, f7 + f2 * f).color(i, j, k, var5);
            var0.vertex(var1, f8, 0.0F, f9).color(i, j, k, 0);
            var0.vertex(var1, f8 + f3 * f * 0.5F, 0.0F, f9 - f2 * f * 0.5F).color(i, j, k, 0);
            var0.vertex(var1, f6 + f3 * f, 0.0F, f7 - f2 * f).color(i, j, k, var5);
        }
    }

    private void priv_jis(VertexConsumer var1, MatrixStack var2, Vec3d var3, float var4, float var5, int var6, int var7, int var8) {
        if (mc.world != null && var8 > 4) {
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            var2.push();
            var2.translate(-(var3.x - vec3d.x), -(var3.y - vec3d.y), -(var3.z - vec3d.z));
            Matrix4f matrix4fx = var2.peek().getPositionMatrix();
            float f = var4 * 1.15F;
            byte b0 = 48;
            float f1 = 0.14F + 0.06F * MathHelper.sin((double)(var5 * 0.008F));
            float[] afloat = new float[b0 + 1];
            float[] afloat1 = new float[b0 + 1];
            float[] afloat2 = new float[b0 + 1];

            for (int i = 0; i <= b0; i++) {
                float f2 = (float)i / (float)b0 * (float) (Math.PI * 2);
                double d0 = var3.x + (double)(MathHelper.cos((double)f2) * f);
                double d1 = var3.z + (double)(MathHelper.sin((double)f2) * f);
                double d2 = this.priv_his(d0, var3.y, d1) + 0.04;
                afloat[i] = (float)(d0 - vec3d.x);
                afloat1[i] = (float)(d2 - vec3d.y);
                afloat2[i] = (float)(d1 - vec3d.z);
            }

            int k = ColorUtil.replAlpha(var6, var8);
            int l = ColorUtil.replAlpha(var7, var8);

            for (int i1 = 0; i1 < b0; i1++) {
                int j = (i1 & 1) == 0 ? k : l;
                int j1 = j & 16777215;
                float f3 = (float)i1 / (float)b0 * (float) (Math.PI * 2);
                float f9 = (float)(i1 + 1) / (float)b0 * (float) (Math.PI * 2);
                float f4 = MathHelper.cos((double)f3) * f1;
                float f5 = MathHelper.sin((double)f3) * f1;
                float f6 = MathHelper.cos((double)f9) * f1;
                float f7 = MathHelper.sin((double)f9) * f1;
                var1.vertex(matrix4fx, afloat[i1] - f4, afloat1[i1], afloat2[i1] - f5).color(j1);
                var1.vertex(matrix4fx, afloat[i1] + f4, afloat1[i1], afloat2[i1] + f5).color(j);
                var1.vertex(matrix4fx, afloat[i1 + 1] + f6, afloat1[i1 + 1], afloat2[i1 + 1] + f7).color(j);
                var1.vertex(matrix4fx, afloat[i1 + 1] - f6, afloat1[i1 + 1], afloat2[i1 + 1] - f7).color(j1);
                float f8 = 0.28F;
                var1.vertex(matrix4fx, afloat[i1], afloat1[i1], afloat2[i1]).color(j);
                var1.vertex(matrix4fx, afloat[i1], afloat1[i1] + f8, afloat2[i1]).color(j1);
                var1.vertex(matrix4fx, afloat[i1 + 1], afloat1[i1 + 1] + f8, afloat2[i1 + 1]).color(j1);
                var1.vertex(matrix4fx, afloat[i1 + 1], afloat1[i1 + 1], afloat2[i1 + 1]).color(j);
            }

            var2.pop();
        }
    }

    private static void priv_cis(VertexConsumer var0, Matrix4f var1, float var2, int var3, float var4, int var5, int var6) {
        int i = var5 >> 16 & 0xFF;
        int j = var5 >> 8 & 0xFF;
        int k = var5 & 0xFF;
        float f = 0.08F;

        for (int l = 0; l < var3; l++) {
            float f1 = (float)l * 137.5F;
            float f2 = (var4 * 0.001F + (float)l * (1.0F / (float)var3)) % 1.0F;
            float f3 = var2 * (0.2F + 0.6F * (float)(l * 37 % 100) / 100.0F);
            float f4 = (float)Math.toRadians((double)f1);
            float f5 = MathHelper.cos((double)f4) * f3;
            float f6 = MathHelper.sin((double)f4) * f3;
            float f7 = f2 * 1.2F;
            int i1 = (int)((float)var6 * (1.0F - f2) * MathHelper.sin((double)(f2 * (float) Math.PI)));
            if (i1 > 2) {
                var0.vertex(var1, f5 - f, f7, f6).color(i, j, k, 0);
                var0.vertex(var1, f5, f7 + f, f6).color(i, j, k, i1);
                var0.vertex(var1, f5 + f, f7, f6).color(i, j, k, 0);
                var0.vertex(var1, f5, f7 - f, f6).color(i, j, k, i1);
            }
        }
    }

    private static void priv_kis(VertexConsumer var0, Matrix4f var1, float var2, float var3, int var4, int var5, int var6) {
        if (var6 > 4) {
            float f = var3 * 0.005F;
            byte b0 = 6;
            byte b1 = 16;

            for (int i = 0; i < b0; i++) {
                float f1 = f + (float)i * (float) (Math.PI * 2) / (float)b0;

                for (int j = 0; j < b1; j++) {
                    float f2 = (float)j / (float)b1;
                    float f3 = (float)(j + 1) / (float)b1;
                    float f4 = var2 * 1.25F * f2;
                    float f5 = var2 * 1.25F * f3;
                    float f6 = f1 + f2 * 2.4F;
                    float f7 = f1 + f3 * 2.4F;
                    float f8 = (0.09F - 0.06F * f2) * Math.max(0.5F, var2);
                    float f9 = (0.09F - 0.06F * f3) * Math.max(0.5F, var2);
                    float f10 = MathHelper.cos((double)f6) * f4;
                    float f11 = MathHelper.sin((double)f6) * f4;
                    float f12 = MathHelper.cos((double)f7) * f5;
                    float f13 = MathHelper.sin((double)f7) * f5;
                    float f14 = -MathHelper.sin((double)f6) * f8;
                    float f15 = MathHelper.cos((double)f6) * f8;
                    float f16 = -MathHelper.sin((double)f7) * f9;
                    float f17 = MathHelper.cos((double)f7) * f9;
                    int k = ColorUtil.replAlpha(ColorUtil.interpolateColor(var4, var5, f2), (int)((float)var6 * (1.0F - f2 * 0.75F)));
                    int l = ColorUtil.replAlpha(ColorUtil.interpolateColor(var4, var5, f3), (int)((float)var6 * (1.0F - f3 * 0.85F)));
                    var0.vertex(var1, f10 - f14, 0.02F + f2 * 0.16F, f11 - f15).color(k & 16777215);
                    var0.vertex(var1, f10 + f14, 0.02F + f2 * 0.16F, f11 + f15).color(k);
                    var0.vertex(var1, f12 + f16, 0.02F + f3 * 0.16F, f13 + f17).color(l);
                    var0.vertex(var1, f12 - f16, 0.02F + f3 * 0.16F, f13 - f17).color(l & 16777215);
                }
            }
        }
    }

    private static void priv_dis(VertexConsumer var0, Matrix4f var1, float var2, float var3, int var4) {
        if (var4 > 4) {
            float f = var3 * 0.0024F;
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

                    int k = ColorUtil.replAlpha(Color.HSBtoRGB(f7, 0.75F, 1.0F), var4);
                    int l = ColorUtil.replAlpha(Color.HSBtoRGB(f8, 0.75F, 1.0F), var4);
                    float f9 = MathHelper.cos((double)f5);
                    float f10 = MathHelper.sin((double)f5);
                    float f11 = MathHelper.cos((double)f6);
                    float f12 = MathHelper.sin((double)f6);
                    var0.vertex(var1, f9 * (f1 - f2), f3, f10 * (f1 - f2)).color(k & 16777215);
                    var0.vertex(var1, f9 * f1, f3 + 0.01F, f10 * f1).color(k);
                    var0.vertex(var1, f11 * f1, f3 + 0.01F, f12 * f1).color(l);
                    var0.vertex(var1, f11 * (f1 - f2), f3, f12 * (f1 - f2)).color(l & 16777215);
                    var0.vertex(var1, f9 * f1, f3 + 0.01F, f10 * f1).color(k);
                    var0.vertex(var1, f9 * (f1 + f2), f3, f10 * (f1 + f2)).color(k & 16777215);
                    var0.vertex(var1, f11 * (f1 + f2), f3, f12 * (f1 + f2)).color(l & 16777215);
                    var0.vertex(var1, f11 * f1, f3 + 0.01F, f12 * f1).color(l);
                }
            }
        }
    }

    private void priv_sis(VertexConsumer var1, Matrix4f var2, Matrix3f var3, float var4, float var5, float var6, float var7, int[] var8, int var9) {
        if (var9 > 0) {
            this.vector3f.set(0.0F, 0.0F, 1.0F);
            var3.transform(this.vector3f);
            this.vector3f.normalize();
            float f = this.vector3f.x;
            float f1 = this.vector3f.y;
            float f2 = this.vector3f.z;
            float f3 = var4 + var6;
            float f4 = var5 + var7;
            var1.vertex(var2, var4, var5, 0.0F)
                .color(ColorUtil.replAlpha(var8[0], var9))
                .texture(0.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(f, f1, f2);
            var1.vertex(var2, f3, var5, 0.0F)
                .color(ColorUtil.replAlpha(var8[1], var9))
                .texture(1.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(f, f1, f2);
            var1.vertex(var2, f3, f4, 0.0F)
                .color(ColorUtil.replAlpha(var8[2], var9))
                .texture(1.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(f, f1, f2);
            var1.vertex(var2, var4, f4, 0.0F)
                .color(ColorUtil.replAlpha(var8[3], var9))
                .texture(0.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(f, f1, f2);
        }
    }

    private void priv_zis(Immediate var1, MatrixStack var2, float var3, float var4) {
        VertexConsumer vertexconsumer = var1.getBuffer(ROMB_ESP.apply(this.priv_nir()));
        byte b0 = 20;
        float f = var3 * 0.15F;
        float f1 = var3 * 0.25F;
        this.vector3f.set(0.0F, 1.0F, 0.0F);
        var2.peek().getNormalMatrix().transform(this.vector3f);
        this.vector3f.normalize();
        float f2 = this.vector3f.x;
        float f3 = this.vector3f.y;
        float f4 = this.vector3f.z;
        Matrix4f matrix4fx = var2.peek().getPositionMatrix();
        int i = this.priv_mir(0);
        int j = this.priv_mir(90);
        int k = this.priv_mir(180);
        int l = this.priv_mir(270);

        for (int i1 = 0; i1 < b0; i1++) {
            float f5 = (float)i1 / (float)b0;
            float f6 = f * f5;
            float f7 = var4 * (1.0F - f5) * 0.15F;
            if (!(f7 <= 0.004F)) {
                float f8 = var3 + f1 * f5;
                float f9 = f8 / 2.0F;
                int j1 = (int)(f7 * 255.0F);
                vertexconsumer.vertex(matrix4fx, -f9, f6, -f9)
                    .color(i >> 16 & 0xFF, i >> 8 & 0xFF, i & 0xFF, j1)
                    .texture(0.0F, 0.0F)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(f2, f3, f4);
                vertexconsumer.vertex(matrix4fx, -f9, f6, f9)
                    .color(j >> 16 & 0xFF, j >> 8 & 0xFF, j & 0xFF, j1)
                    .texture(0.0F, 1.0F)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(f2, f3, f4);
                vertexconsumer.vertex(matrix4fx, f9, f6, f9)
                    .color(k >> 16 & 0xFF, k >> 8 & 0xFF, k & 0xFF, j1)
                    .texture(1.0F, 1.0F)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(f2, f3, f4);
                vertexconsumer.vertex(matrix4fx, f9, f6, -f9)
                    .color(l >> 16 & 0xFF, l >> 8 & 0xFF, l & 0xFF, j1)
                    .texture(1.0F, 0.0F)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(f2, f3, f4);
            }
        }
    }

    private static void priv_qis(VertexConsumer var0, Matrix4f var1, float var2, float var3, int var4, int var5, int var6) {
        if (var6 > 4) {
            float f = MathHelper.clamp(var3, 0.0F, 1.3F);
            byte b0 = 12;
            float f1 = var2 * (0.45F + 0.75F * Math.min(1.0F, f));

            for (int i = 0; i < b0; i++) {
                float f2 = (float)i * (float) (Math.PI * 2) / (float)b0 + f * 0.6F;
                float f3 = MathHelper.cos((double)f2) * f1;
                float f4 = MathHelper.sin((double)f2) * f1;
                float f5 = MathHelper.sin((double)(Math.min(1.0F, f) * (float) Math.PI)) * (0.35F + 0.18F * (float)(i % 3));
                float f6 = (0.065F + 0.03F * (float)(i % 2)) * Math.max(0.6F, var2 * 0.7F) * Math.max(0.2F, 1.0F - f * 0.55F);
                int j = ColorUtil.replAlpha(ColorUtil.interpolateColor(var4, var5, (float)i / (float)b0), var6);
                float f7 = f3 - f6;
                float f8 = f3 + f6;
                float f9 = f5 + f6 * 2.0F;
                float f10 = f4 - f6;
                float f11 = f4 + f6;
                var0.vertex(var1, f7, f5, f11).color(j);
                var0.vertex(var1, f8, f5, f11).color(j);
                var0.vertex(var1, f8, f9, f11).color(j);
                var0.vertex(var1, f7, f9, f11).color(j);
                var0.vertex(var1, f8, f5, f10).color(j);
                var0.vertex(var1, f7, f5, f10).color(j);
                var0.vertex(var1, f7, f9, f10).color(j);
                var0.vertex(var1, f8, f9, f10).color(j);
                var0.vertex(var1, f7, f5, f10).color(j);
                var0.vertex(var1, f7, f5, f11).color(j);
                var0.vertex(var1, f7, f9, f11).color(j);
                var0.vertex(var1, f7, f9, f10).color(j);
                var0.vertex(var1, f8, f5, f11).color(j);
                var0.vertex(var1, f8, f5, f10).color(j);
                var0.vertex(var1, f8, f9, f10).color(j);
                var0.vertex(var1, f8, f9, f11).color(j);
                var0.vertex(var1, f7, f9, f11).color(j);
                var0.vertex(var1, f8, f9, f11).color(j);
                var0.vertex(var1, f8, f9, f10).color(j);
                var0.vertex(var1, f7, f9, f10).color(j);
                var0.vertex(var1, f7, f5, f10).color(j);
                var0.vertex(var1, f8, f5, f10).color(j);
                var0.vertex(var1, f8, f5, f11).color(j);
                var0.vertex(var1, f7, f5, f11).color(j);
            }
        }
    }

    private static void priv_bis(VertexConsumer var0, Matrix4f var1, float var2, float var3, int var4, int var5, int var6) {
        int i = var4 >> 16 & 0xFF;
        int j = var4 >> 8 & 0xFF;
        int k = var4 & 0xFF;
        int l = var5 >> 16 & 0xFF;
        int i1 = var5 >> 8 & 0xFF;
        int j1 = var5 & 0xFF;
        float f = var2 * 0.28F;

        for (int k1 = 0; k1 < 48; k1++) {
            float f1 = FLOAT_VALUES[k1];
            float f2 = FLOAT_VALUES_2[k1];
            float f3 = FLOAT_VALUES[k1 + 1];
            float f4 = FLOAT_VALUES_2[k1 + 1];
            var0.vertex(var1, 0.0F, 0.0F, 0.0F).color(i, j, k, var6);
            var0.vertex(var1, f1 * f, 0.0F, f2 * f).color(l, i1, j1, (int)((float)var6 * 0.4F));
            var0.vertex(var1, f3 * f, 0.0F, f4 * f).color(l, i1, j1, (int)((float)var6 * 0.4F));
            var0.vertex(var1, 0.0F, 0.0F, 0.0F).color(i, j, k, var6);
        }

        byte b0 = 16;
        float f13 = (float)(Math.PI / (double)b0);

        for (int l1 = 0; l1 < b0; l1++) {
            float f14 = (float)((double)l1 * 2.0 * Math.PI / (double)b0) + var3 * 0.0015F;
            boolean flag = l1 % 2 == 0;
            float f5 = var2 * (flag ? 1.0F + 0.18F * MathHelper.sin((double)(var3 * 0.008F + (float)l1)) : 0.58F);
            float f6 = MathHelper.cos((double)f14);
            float f7 = MathHelper.sin((double)f14);
            float f8 = MathHelper.cos((double)(f14 - f13 * 0.7F));
            float f9 = MathHelper.sin((double)(f14 - f13 * 0.7F));
            float f10 = MathHelper.cos((double)(f14 + f13 * 0.7F));
            float f11 = MathHelper.sin((double)(f14 + f13 * 0.7F));
            float f12 = f * 0.85F;
            var0.vertex(var1, f8 * f12, 0.0F, f9 * f12).color(i, j, k, var6);
            var0.vertex(var1, f6 * f5, 0.0F, f7 * f5).color(l, i1, j1, 0);
            var0.vertex(var1, f6 * f5, 0.0F, f7 * f5).color(l, i1, j1, 0);
            var0.vertex(var1, f10 * f12, 0.0F, f11 * f12).color(i, j, k, var6);
        }

        byte b1 = 12;

        for (int i2 = 0; i2 < b1; i2++) {
            float f15 = (float)((double)i2 * 2.0 * Math.PI / (double)b1) + var3 * 0.003F;
            float f16 = var2 * (0.6F + 0.35F * MathHelper.sin((double)(var3 * 0.005F + (float)i2 * 1.7F)));
            float f17 = MathHelper.cos((double)f15) * f16;
            float f18 = MathHelper.sin((double)f15) * f16;
            float f19 = var2 * 0.045F;
            int j2 = (int)((float)var6 * (0.4F + 0.6F * MathHelper.sin((double)(var3 * 0.01F + (float)i2))));
            var0.vertex(var1, f17 - f19, 0.0F, f18).color(i, j, k, 0);
            var0.vertex(var1, f17, 0.0F, f18 + f19).color(l, i1, j1, j2);
            var0.vertex(var1, f17 + f19, 0.0F, f18).color(i, j, k, 0);
            var0.vertex(var1, f17, 0.0F, f18 - f19).color(l, i1, j1, j2);
        }
    }

    private boolean priv_yir() {
        return this.style.is("Distortion") || this.style.is("Rift");
    }

    private long priv_lir() {
        return Math.max(200L, this.lifetime.getValue().longValue());
    }

    private double priv_his(double var1, double var3, double var5) {
        if (mc.world == null) {
            return var3;
        } else {
            int i = MathHelper.floor(var1);
            int j = MathHelper.floor(var5);
            int k = MathHelper.floor(var3 + 1.5);

            for (int l = 0; l <= 4; l++) {
                BlockPos blockpos = new BlockPos(i, k - l, j);
                BlockState blockstate = mc.world.getBlockState(blockpos);
                if (!blockstate.isAir() && !(blockstate.getBlock() instanceof PlantBlock) && !(blockstate.getBlock() instanceof CarpetBlock)) {
                    VoxelShape voxelshape = blockstate.getCollisionShape(mc.world, blockpos);
                    if (!voxelshape.isEmpty()) {
                        return (double)blockpos.getY() + voxelshape.getMax(Axis.Y);
                    }
                }
            }

            return var3 - 0.05;
        }
    }

    @Subscribe
    public void onJump(JumpEvent var1) {
        int i = Math.max(1, this.circlesPerJump.getValue().intValue());

        for (int j = 0; j < i; j++) {
            this.list.add(new JumpCircle.Inner_jl(this, this, mc.player.getEntityPos().add(0.0, 0.05, 0.0)));
        }
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (!this.list.isEmpty()) {
            long i = System.currentTimeMillis();
            long j = 800L + this.priv_lir();
            this.list.removeIf(var4x -> i - var4x.longValue > j);
            if (!this.list.isEmpty()) {
                if (this.priv_yir() || this.priv_aair()) {
                    this.priv_bbir(var1, i);
                } else if (this.style.is("Ripple Wave")) {
                    this.priv_ais(var1, i);
                } else {
                    Immediate immediate = VertexConsumerProvider.immediate(this.allocator);
                    MatrixStack matrixstack = var1.getMatrixStack();
                    int k = this.priv_mir(1);
                    short short1 = 255;

                    for (JumpCircle.Inner_jl jumpcircle$inner_jl : this.list) {
                        if (i - jumpcircle$inner_jl.longValue > this.priv_lir() && !jumpcircle$inner_jl.flag) {
                            jumpcircle$inner_jl.easedAnimation.run(0.0, 0.5, Easings.SINE_OUT);
                            jumpcircle$inner_jl.easedAnimation2.run(2.0, 0.5, Easings.SINE_OUT);
                            jumpcircle$inner_jl.flag = true;
                        }

                        jumpcircle$inner_jl.easedAnimation.update();
                        jumpcircle$inner_jl.easedAnimation2.update();
                        float f = (float)jumpcircle$inner_jl.easedAnimation2.getValue();
                        double d0 = jumpcircle$inner_jl.vec3d.x - mc.gameRenderer.getCamera().getCameraPos().x;
                        double d1 = jumpcircle$inner_jl.vec3d.y - mc.gameRenderer.getCamera().getCameraPos().y;
                        double d2 = jumpcircle$inner_jl.vec3d.z - mc.gameRenderer.getCamera().getCameraPos().z;
                        float f1 = this.size_c.getValue() * f;
                        float f2 = this.spinSpeed.getValue() * (float)(i - jumpcircle$inner_jl.longValue) / 1000.0F * 360.0F;
                        float f3 = 1.0F;
                        if (!(f1 <= 0.0F)) {
                            int l = (int)((float)short1 * f3 * jumpcircle$inner_jl.easedAnimation.get());
                            matrixstack.push();
                            matrixstack.translate(d0, d1, d2);
                            boolean flag = this.priv_ris();
                            if (flag) {
                                matrixstack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
                            }

                            if (f2 != 0.0F) {
                                matrixstack.multiply((flag ? RotationAxis.POSITIVE_Z : RotationAxis.POSITIVE_Y).rotationDegrees(f2));
                            }

                            Entry entry = matrixstack.peek();
                            Matrix4f matrix4fx = entry.getPositionMatrix();
                            Matrix3f matrix3f = entry.getNormalMatrix();
                            if (this.style.is("Nova")) {
                                VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER);
                                priv_bis(vertexconsumer, matrix4fx, f1, (float)(i - jumpcircle$inner_jl.longValue), this.priv_mir(0), this.priv_mir(180), l);
                            } else if (this.style.is("Fracture")) {
                                VertexConsumer vertexconsumer1 = immediate.getBuffer(RENDER_LAYER);
                                int i1 = this.crackDensity.getValue().intValue();
                                priv_tis(vertexconsumer1, matrix4fx, f1, i1, this.priv_mir(0), l);
                                int j1 = this.soulsCount.getValue().intValue();
                                priv_cis(vertexconsumer1, matrix4fx, f1, j1, (float)(i - jumpcircle$inner_jl.longValue), this.priv_mir(180), l);
                            } else if (this.style.is("Terrain")) {
                                VertexConsumer vertexconsumer2 = immediate.getBuffer(RENDER_LAYER);
                                this.priv_jis(
                                    vertexconsumer2,
                                    matrixstack,
                                    jumpcircle$inner_jl.vec3d,
                                    f1,
                                    (float)(i - jumpcircle$inner_jl.longValue),
                                    this.priv_mir(0),
                                    this.priv_mir(180),
                                    l
                                );
                            } else if (this.style.is("Vortex")) {
                                VertexConsumer vertexconsumer3 = immediate.getBuffer(RENDER_LAYER);
                                priv_kis(vertexconsumer3, matrix4fx, f1, (float)(i - jumpcircle$inner_jl.longValue), this.priv_mir(0), this.priv_mir(180), l);
                            } else if (this.style.is("Iridescent")) {
                                VertexConsumer vertexconsumer4 = immediate.getBuffer(RENDER_LAYER);
                                priv_dis(vertexconsumer4, matrix4fx, f1, (float)(i - jumpcircle$inner_jl.longValue), l);
                            } else if (this.style.is("Boxes")) {
                                VertexConsumer vertexconsumer5 = immediate.getBuffer(RENDER_LAYER);
                                priv_qis(
                                    vertexconsumer5,
                                    matrix4fx,
                                    f1,
                                    (float)(i - jumpcircle$inner_jl.longValue) / Math.max(200.0F, (float)this.priv_lir()),
                                    this.priv_mir(0),
                                    this.priv_mir(180),
                                    l
                                );
                            } else {
                                VertexConsumer vertexconsumer6 = immediate.getBuffer(ROMB_ESP.apply(this.priv_nir()));
                                this.priv_sis(
                                    vertexconsumer6,
                                    matrix4fx,
                                    matrix3f,
                                    -f1 / 2.0F,
                                    -f1 / 2.0F,
                                    f1,
                                    f1,
                                    new int[]{this.priv_mir(0), this.priv_mir(90), this.priv_mir(180), this.priv_mir(360)},
                                    l
                                );
                            }

                            matrixstack.pop();
                            if (flag && this.glow.getValue()) {
                                matrixstack.push();
                                matrixstack.translate(d0, d1, d2);
                                this.priv_zis(immediate, matrixstack, f1, f3 * jumpcircle$inner_jl.easedAnimation.get());
                                matrixstack.pop();
                            }
                        }
                    }

                    immediate.draw();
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
            FLOAT_VALUES[i] = MathHelper.cos((double)((float)d0));
            FLOAT_VALUES_2[i] = MathHelper.sin((double)((float)d0));
        }
    }

    @Environment(EnvType.CLIENT)
    private class Inner_jl {
        private final Vec3d vec3d;
        private final long longValue;
        private final EasedAnimation easedAnimation = new EasedAnimation();
        private final EasedAnimation easedAnimation2 = new EasedAnimation();
        private boolean flag;

        public Inner_jl(JumpCircle var1, JumpCircle var2, Vec3d var3) {
            this.vec3d = var3;
            this.longValue = System.currentTimeMillis();
            String s = var2.animation.getValue();

            Easing easing = switch (s) {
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

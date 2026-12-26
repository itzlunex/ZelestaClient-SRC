package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.util.Util;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.GlowScene;

@ModuleInfo(
    name = "World Cubes",
    desc = "Glowing world grid",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class WorldCubes extends Module {
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/particles/glow.png");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/particles/circle.png");
    public ModeSetting typeColor = new ModeSetting(this, "Color Mode", "Theme", "Rainbow", "Custom");
    public NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.typeColor.is("Rainbow"));
    public ColorSetting tintColor = new ColorSetting(this, "Color", -16711681).setVisible(() -> this.typeColor.is("Custom"));
    public NumberSetting range = new NumberSetting(this, "Radius (cells)", 4.0F, 1.0F, 30.0F, 1.0F);
    public NumberSetting vRange = new NumberSetting(this, "Height (cells)", 2.0F, 1.0F, 20.0F, 1.0F);
    public NumberSetting lineAlphaS = new NumberSetting(this, "Line opacity", 0.22F, 0.04F, 1.0F, 0.02F);
    public BooleanSetting showGlow = new BooleanSetting(this, "Corner glow", true);
    public NumberSetting glowSize = new NumberSetting(this, "Glow size", 0.08F, 0.02F, 1.0F, 0.02F).setVisible(() -> this.showGlow.getValue());
    public NumberSetting glowBright = new NumberSetting(this, "Glow brightness", 1.8F, 0.5F, 4.0F, 0.1F).setVisible(() -> this.showGlow.getValue());
    public BooleanSetting shaderGlow = new BooleanSetting(this, "Shader glow", false);
    public NumberSetting shaderGlowRadius = new NumberSetting(this, "Shader glow radius", 0.5F, 0.05F, 1.0F, 0.05F)
        .setVisible(() -> this.shaderGlow.getValue());
    public NumberSetting shaderGlowStrength = new NumberSetting(this, "Shader glow strength", 1.6F, 0.0F, 4.0F, 0.05F)
        .setVisible(() -> this.shaderGlow.getValue());
    private static final int INT_VALUE = 12;
    private final BufferAllocator bufferAllocator = new BufferAllocator(262144);
    private final Vector3f vector3f = new Vector3f();
    private final Vector3f vector3f2 = new Vector3f();
    private final Vector3f vector3f3 = new Vector3f();
    private final Vector3f vector3f4 = new Vector3f();
    public static final RenderPipeline ROMB_ESP_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation("pipeline/wtex")
            .withVertexShader("core/position_tex_color")
            .withFragmentShader("core/position_tex_color")
            .withSampler("Sampler0")
            .withBlend(BlendFunction.LIGHTNING)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withCull(false)
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .build()
    );
    public static final Function<Identifier, RenderLayer> ROMB_ESP = Util.memoize(var0 -> {
        RenderSetup rendersetup = RenderSetup.builder(ROMB_ESP_PIPELINE).texture("Sampler0", var0).translucent().expectedBufferSize(1536).build();
        return RenderLayer.of("wtex", rendersetup);
    });
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "world_cubes_grid"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "world_cubes_lines", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(16384).build()
    );

    private void priv_fkn(
        Immediate var1,
        RenderLayer var2,
        Matrix4f var3,
        Vec3d var4,
        int var5,
        int var6,
        int var7,
        int var8,
        int var9,
        int var10,
        float var11,
        float var12,
        int var13,
        int var14
    ) {
        if (!(var11 <= 0.5F)) {
            int i = var13 + 1;
            int j = var14 + 1;
            int k = var5 - i * 12;
            int l = var5 + i * 12;
            int i1 = var7 - i * 12;
            int j1 = var7 + i * 12;
            int k1 = var6 - j * 12;
            int l1 = var6 + j * 12;
            float f = (float)(var13 * 12);
            float f1 = f * 0.45F;
            float f2 = Math.max(6.0F, f - f1);
            float f3 = (float)(var14 * 12);
            float f4 = f3 * 0.45F;
            float f5 = Math.max(6.0F, f3 - f4);
            Camera camera = mc.gameRenderer.getCamera();
            Quaternionf quaternionf = camera.getRotation();
            this.vector3f.set(-var12, -var12, 0.0F).rotate(quaternionf);
            this.vector3f2.set(var12, -var12, 0.0F).rotate(quaternionf);
            this.vector3f3.set(var12, var12, 0.0F).rotate(quaternionf);
            this.vector3f4.set(-var12, var12, 0.0F).rotate(quaternionf);
            float f6 = (float)Math.toRadians((double)camera.getYaw());
            float f7 = (float)Math.toRadians((double)camera.getPitch());
            float f8 = (float)Math.cos((double)f7);
            float f9 = (float)(-Math.sin((double)f6) * (double)f8);
            float f10 = (float)(-Math.sin((double)f7));
            float f11 = (float)(Math.cos((double)f6) * (double)f8);
            VertexConsumer vertexconsumer = var1.getBuffer(var2);

            for (int i2 = k; i2 <= l; i2 += 12) {
                float f12 = (float)((double)i2 - var4.x);

                for (int j2 = k1; j2 <= l1; j2 += 12) {
                    float f13 = (float)((double)j2 - var4.y);

                    for (int k2 = i1; k2 <= j1; k2 += 12) {
                        float f14 = (float)((double)k2 - var4.z);
                        if (!(f12 * f9 + f13 * f10 + f14 * f11 < -var12 * 2.0F)) {
                            float f15 = priv_okn(f12, f13, f14, f1, f2, f4, f5);
                            int l2 = (int)(var11 * f15);
                            if (l2 > 0) {
                                vertexconsumer.vertex(var3, f12 + this.vector3f.x, f13 + this.vector3f.y, f14 + this.vector3f.z)
                                    .color(var8, var9, var10, l2)
                                    .texture(0.0F, 1.0F)
                                    .overlay(OverlayTexture.DEFAULT_UV)
                                    .light(15728880)
                                    .normal(0.0F, 0.0F, 1.0F);
                                vertexconsumer.vertex(var3, f12 + this.vector3f2.x, f13 + this.vector3f2.y, f14 + this.vector3f2.z)
                                    .color(var8, var9, var10, l2)
                                    .texture(1.0F, 1.0F)
                                    .overlay(OverlayTexture.DEFAULT_UV)
                                    .light(15728880)
                                    .normal(0.0F, 0.0F, 1.0F);
                                vertexconsumer.vertex(var3, f12 + this.vector3f3.x, f13 + this.vector3f3.y, f14 + this.vector3f3.z)
                                    .color(var8, var9, var10, l2)
                                    .texture(1.0F, 0.0F)
                                    .overlay(OverlayTexture.DEFAULT_UV)
                                    .light(15728880)
                                    .normal(0.0F, 0.0F, 1.0F);
                                vertexconsumer.vertex(var3, f12 + this.vector3f4.x, f13 + this.vector3f4.y, f14 + this.vector3f4.z)
                                    .color(var8, var9, var10, l2)
                                    .texture(0.0F, 0.0F)
                                    .overlay(OverlayTexture.DEFAULT_UV)
                                    .light(15728880)
                                    .normal(0.0F, 0.0F, 1.0F);
                            }
                        }
                    }
                }
            }
        }
    }

    public int getColor() {
        String s = this.typeColor.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.tintColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            boolean flag = this.shaderGlow.getValue();
            GlowScene glowscene = flag ? GlowScene.getInstance() : null;
            if (glowscene != null) {
                glowscene.captureBefore();
            }

            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            int i = priv_pkn(vec3d.x);
            int j = priv_pkn(vec3d.y);
            int k = priv_pkn(vec3d.z);
            int l = this.getColor();
            int i1 = l >> 16 & 0xFF;
            int j1 = l >> 8 & 0xFF;
            int k1 = l & 0xFF;
            float f = this.lineAlphaS.getValue() * 255.0F;
            int l1 = this.range.getValue().intValue();
            int i2 = this.vRange.getValue().intValue();
            MatrixStack matrixstack = var1.getMatrixStack();
            Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER);
            this.priv_gkn(vertexconsumer, matrix4f, vec3d, i, j, k, i1, j1, k1, f, l1, i2);
            if (this.showGlow.getValue()) {
                float f1 = this.glowSize.getValue();
                float f2 = this.glowBright.getValue();
                float f3 = Math.min(255.0F, 15.0F * f2);
                this.priv_fkn(immediate, ROMB_ESP.apply(IDENTIFIER), matrix4f, vec3d, i, j, k, i1, j1, k1, f3, f1 * 2.0F, l1, i2);
                float f4 = Math.min(255.0F, 255.0F * f2);
                this.priv_fkn(immediate, ROMB_ESP.apply(IDENTIFIER_2), matrix4f, vec3d, i, j, k, i1, j1, k1, f4, f1, l1, i2);
            }

            immediate.draw();
            if (glowscene != null) {
                glowscene.finishSolid(l, this.shaderGlowRadius.getValue(), this.shaderGlowStrength.getValue(), 1.2F, 1.0F);
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        GlowScene.getInstance().invalidate();
    }

    private void priv_gkn(
        VertexConsumer var1, Matrix4f var2, Vec3d var3, int var4, int var5, int var6, int var7, int var8, int var9, float var10, int var11, int var12
    ) {
        if (!(var10 <= 0.5F)) {
            int i = var11 + 1;
            int j = var12 + 1;
            int k = var4 - i * 12;
            int l = var4 + i * 12;
            int i1 = var6 - i * 12;
            int j1 = var6 + i * 12;
            int k1 = var5 - j * 12;
            int l1 = var5 + j * 12;
            float f = (float)(var11 * 12);
            float f1 = f * 0.45F;
            float f2 = Math.max(6.0F, f - f1);
            float f3 = (float)(var12 * 12);
            float f4 = f3 * 0.45F;
            float f5 = Math.max(6.0F, f3 - f4);

            for (int i2 = k; i2 <= l; i2 += 12) {
                float f6 = (float)((double)i2 - var3.x);

                for (int j2 = i1; j2 <= j1; j2 += 12) {
                    float f7 = (float)((double)j2 - var3.z);
                    float f8 = priv_okn(f6, (float)((double)k1 - var3.y), f7, f1, f2, f4, f5);
                    int k2 = (int)(var10 * f8);

                    for (int l2 = k1; l2 < l1; l2 += 12) {
                        float f9 = (float)((double)l2 - var3.y);
                        float f10 = f9 + 12.0F;
                        float f11 = priv_okn(f6, f10, f7, f1, f2, f4, f5);
                        int i3 = (int)(var10 * f11);
                        if (k2 > 0 || i3 > 0) {
                            var1.vertex(var2, f6, f9, f7).color(var7, var8, var9, k2);
                            var1.vertex(var2, f6, f10, f7).color(var7, var8, var9, i3);
                        }

                        k2 = i3;
                    }
                }
            }

            for (int j3 = k1; j3 <= l1; j3 += 12) {
                float f12 = (float)((double)j3 - var3.y);

                for (int l3 = i1; l3 <= j1; l3 += 12) {
                    float f14 = (float)((double)l3 - var3.z);
                    float f16 = priv_okn((float)((double)k - var3.x), f12, f14, f1, f2, f4, f5);
                    int j4 = (int)(var10 * f16);

                    for (int l4 = k; l4 < l; l4 += 12) {
                        float f18 = (float)((double)l4 - var3.x);
                        float f20 = f18 + 12.0F;
                        float f22 = priv_okn(f20, f12, f14, f1, f2, f4, f5);
                        int j5 = (int)(var10 * f22);
                        if (j4 > 0 || j5 > 0) {
                            var1.vertex(var2, f18, f12, f14).color(var7, var8, var9, j4);
                            var1.vertex(var2, f20, f12, f14).color(var7, var8, var9, j5);
                        }

                        j4 = j5;
                    }
                }
            }

            for (int k3 = k1; k3 <= l1; k3 += 12) {
                float f13 = (float)((double)k3 - var3.y);

                for (int i4 = k; i4 <= l; i4 += 12) {
                    float f15 = (float)((double)i4 - var3.x);
                    float f17 = priv_okn(f15, f13, (float)((double)i1 - var3.z), f1, f2, f4, f5);
                    int k4 = (int)(var10 * f17);

                    for (int i5 = i1; i5 < j1; i5 += 12) {
                        float f19 = (float)((double)i5 - var3.z);
                        float f21 = f19 + 12.0F;
                        float f23 = priv_okn(f15, f13, f21, f1, f2, f4, f5);
                        int k5 = (int)(var10 * f23);
                        if (k4 > 0 || k5 > 0) {
                            var1.vertex(var2, f15, f13, f19).color(var7, var8, var9, k4);
                            var1.vertex(var2, f15, f13, f21).color(var7, var8, var9, k5);
                        }

                        k4 = k5;
                    }
                }
            }
        }
    }

    private static int priv_pkn(double var0) {
        return (int)Math.round(var0 / 12.0) * 12;
    }

    private static float priv_vkn(float var0) {
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private static float priv_okn(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        float f = MathHelper.sqrt(var0 * var0 + var2 * var2);
        float f1 = 1.0F - priv_vkn(MathHelper.clamp((f - var3) / var4, 0.0F, 1.0F));
        if (f1 <= 0.0F) {
            return 0.0F;
        } else {
            float f2 = Math.abs(var1);
            float f3 = 1.0F - priv_vkn(MathHelper.clamp((f2 - var5) / var6, 0.0F, 1.0F));
            return f1 * f3;
        }
    }
}

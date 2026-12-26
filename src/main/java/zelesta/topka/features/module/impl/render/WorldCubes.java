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
    private static final Identifier GLOW_8 = Identifier.of("client", "textures/particles/glow.png");
    private static final Identifier CIRCLE_4 = Identifier.of("client", "textures/particles/circle.png");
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
    private static final int INT_VALUE_198 = 12;
    private final BufferAllocator bufferAllocator49 = new BufferAllocator(262144);
    private final Vector3f vector3f13 = new Vector3f();
    private final Vector3f vector3f14 = new Vector3f();
    private final Vector3f vector3f15 = new Vector3f();
    private final Vector3f vector3f16 = new Vector3f();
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
    public static final Function<Identifier, RenderLayer> ROMB_ESP = Util.memoize(id -> {
        RenderSetup renderSetup = RenderSetup.builder(ROMB_ESP_PIPELINE).texture("Sampler0", id).translucent().expectedBufferSize(1536).build();
        return RenderLayer.of("wtex", renderSetup);
    });
    private static final RenderPipeline RENDER_PIPELINE_51 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "world_cubes_grid"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_45 = RenderLayer.of(
        "world_cubes_lines", RenderSetup.builder(RENDER_PIPELINE_51).expectedBufferSize(16384).build()
    );

    private void renderGrid(
        Immediate consumers,
        RenderLayer renderLayer,
        Matrix4f positionMatrix,
        Vec3d cameraPos,
        int var5,
        int var6,
        int var7,
        int var8,
        int var9,
        int var10,
        float var11,
        float glowSize,
        int range,
        int vRange
    ) {
        if (!(var11 <= 0.5F)) {
            int i = range + 1;
            int j = vRange + 1;
            int k = var5 - i * 12;
            int l = var5 + i * 12;
            int i1 = var7 - i * 12;
            int j1 = var7 + i * 12;
            int k1 = var6 - j * 12;
            int l1 = var6 + j * 12;
            float f = (float)(range * 12);
            float f1 = f * 0.45F;
            float f2 = Math.max(6.0F, f - f1);
            float f3 = (float)(vRange * 12);
            float f4 = f3 * 0.45F;
            float f5 = Math.max(6.0F, f3 - f4);
            Camera camera = mc.gameRenderer.getCamera();
            Quaternionf rotation = camera.getRotation();
            this.vector3f13.set(-glowSize, -glowSize, 0.0F).rotate(rotation);
            this.vector3f14.set(glowSize, -glowSize, 0.0F).rotate(rotation);
            this.vector3f15.set(glowSize, glowSize, 0.0F).rotate(rotation);
            this.vector3f16.set(-glowSize, glowSize, 0.0F).rotate(rotation);
            float yaw = (float)Math.toRadians((double)camera.getYaw());
            float pitch = (float)Math.toRadians((double)camera.getPitch());
            float cos = (float)Math.cos((double)pitch);
            float f9 = (float)(-Math.sin((double)yaw) * (double)cos);
            float f10 = (float)(-Math.sin((double)pitch));
            float f11 = (float)(Math.cos((double)yaw) * (double)cos);
            VertexConsumer buffer = consumers.getBuffer(renderLayer);

            for (int i2 = k; i2 <= l; i2 += 12) {
                float f12 = (float)((double)i2 - cameraPos.x);

                for (int j2 = k1; j2 <= l1; j2 += 12) {
                    float f13 = (float)((double)j2 - cameraPos.y);

                    for (int k2 = i1; k2 <= j1; k2 += 12) {
                        float f14 = (float)((double)k2 - cameraPos.z);
                        if (!(f12 * f9 + f13 * f10 + f14 * f11 < -glowSize * 2.0F)) {
                            float f15 = edgeFade(f12, f13, f14, f1, f2, f4, f5);
                            int l2 = (int)(var11 * f15);
                            if (l2 > 0) {
                                buffer.vertex(positionMatrix, f12 + this.vector3f13.x, f13 + this.vector3f13.y, f14 + this.vector3f13.z)
                                    .color(var8, var9, var10, l2)
                                    .texture(0.0F, 1.0F)
                                    .overlay(OverlayTexture.DEFAULT_UV)
                                    .light(15728880)
                                    .normal(0.0F, 0.0F, 1.0F);
                                buffer.vertex(positionMatrix, f12 + this.vector3f14.x, f13 + this.vector3f14.y, f14 + this.vector3f14.z)
                                    .color(var8, var9, var10, l2)
                                    .texture(1.0F, 1.0F)
                                    .overlay(OverlayTexture.DEFAULT_UV)
                                    .light(15728880)
                                    .normal(0.0F, 0.0F, 1.0F);
                                buffer.vertex(positionMatrix, f12 + this.vector3f15.x, f13 + this.vector3f15.y, f14 + this.vector3f15.z)
                                    .color(var8, var9, var10, l2)
                                    .texture(1.0F, 0.0F)
                                    .overlay(OverlayTexture.DEFAULT_UV)
                                    .light(15728880)
                                    .normal(0.0F, 0.0F, 1.0F);
                                buffer.vertex(positionMatrix, f12 + this.vector3f16.x, f13 + this.vector3f16.y, f14 + this.vector3f16.z)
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
        String typeColor = this.typeColor.getValue();

        return switch (typeColor) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.tintColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            boolean shaderGlow = this.shaderGlow.getValue();
            GlowScene glowScene = shaderGlow ? GlowScene.getInstance() : null;
            if (glowScene != null) {
                glowScene.captureBefore();
            }

            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            int i = snapToGrid(cameraPos.x);
            int j = snapToGrid(cameraPos.y);
            int k = snapToGrid(cameraPos.z);
            int color = this.getColor();
            int i1 = color >> 16 & 0xFF;
            int j1 = color >> 8 & 0xFF;
            int k1 = color & 0xFF;
            float f = this.lineAlphaS.getValue() * 255.0F;
            int range = this.range.getValue().intValue();
            int vRange = this.vRange.getValue().intValue();
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator49);
            VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_45);
            this.drawGrid(buffer, positionMatrix, cameraPos, i, j, k, i1, j1, k1, f, range, vRange);
            if (this.showGlow.getValue()) {
                float glowSize = this.glowSize.getValue();
                float glowBright = this.glowBright.getValue();
                float f3 = Math.min(255.0F, 15.0F * glowBright);
                this.renderGrid(consumers, ROMB_ESP.apply(GLOW_8), positionMatrix, cameraPos, i, j, k, i1, j1, k1, f3, glowSize * 2.0F, range, vRange);
                float f4 = Math.min(255.0F, 255.0F * glowBright);
                this.renderGrid(consumers, ROMB_ESP.apply(CIRCLE_4), positionMatrix, cameraPos, i, j, k, i1, j1, k1, f4, glowSize, range, vRange);
            }

            consumers.draw();
            if (glowScene != null) {
                glowScene.finishSolid(color, this.shaderGlowRadius.getValue(), this.shaderGlowStrength.getValue(), 1.2F, 1.0F);
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        GlowScene.getInstance().invalidate();
    }

    private void drawGrid(
        VertexConsumer buffer, Matrix4f positionMatrix, Vec3d cameraPos, int var4, int var5, int var6, int var7, int var8, int var9, float var10, int range, int vRange
    ) {
        if (!(var10 <= 0.5F)) {
            int i = range + 1;
            int j = vRange + 1;
            int k = var4 - i * 12;
            int l = var4 + i * 12;
            int i1 = var6 - i * 12;
            int j1 = var6 + i * 12;
            int k1 = var5 - j * 12;
            int l1 = var5 + j * 12;
            float f = (float)(range * 12);
            float f1 = f * 0.45F;
            float f2 = Math.max(6.0F, f - f1);
            float f3 = (float)(vRange * 12);
            float f4 = f3 * 0.45F;
            float f5 = Math.max(6.0F, f3 - f4);

            for (int i2 = k; i2 <= l; i2 += 12) {
                float f6 = (float)((double)i2 - cameraPos.x);

                for (int j2 = i1; j2 <= j1; j2 += 12) {
                    float f7 = (float)((double)j2 - cameraPos.z);
                    float f8 = edgeFade(f6, (float)((double)k1 - cameraPos.y), f7, f1, f2, f4, f5);
                    int k2 = (int)(var10 * f8);

                    for (int l2 = k1; l2 < l1; l2 += 12) {
                        float f9 = (float)((double)l2 - cameraPos.y);
                        float f10 = f9 + 12.0F;
                        float f11 = edgeFade(f6, f10, f7, f1, f2, f4, f5);
                        int i3 = (int)(var10 * f11);
                        if (k2 > 0 || i3 > 0) {
                            buffer.vertex(positionMatrix, f6, f9, f7).color(var7, var8, var9, k2);
                            buffer.vertex(positionMatrix, f6, f10, f7).color(var7, var8, var9, i3);
                        }

                        k2 = i3;
                    }
                }
            }

            for (int j3 = k1; j3 <= l1; j3 += 12) {
                float f12 = (float)((double)j3 - cameraPos.y);

                for (int l3 = i1; l3 <= j1; l3 += 12) {
                    float f14 = (float)((double)l3 - cameraPos.z);
                    float f16 = edgeFade((float)((double)k - cameraPos.x), f12, f14, f1, f2, f4, f5);
                    int j4 = (int)(var10 * f16);

                    for (int l4 = k; l4 < l; l4 += 12) {
                        float f18 = (float)((double)l4 - cameraPos.x);
                        float f20 = f18 + 12.0F;
                        float f22 = edgeFade(f20, f12, f14, f1, f2, f4, f5);
                        int j5 = (int)(var10 * f22);
                        if (j4 > 0 || j5 > 0) {
                            buffer.vertex(positionMatrix, f18, f12, f14).color(var7, var8, var9, j4);
                            buffer.vertex(positionMatrix, f20, f12, f14).color(var7, var8, var9, j5);
                        }

                        j4 = j5;
                    }
                }
            }

            for (int k3 = k1; k3 <= l1; k3 += 12) {
                float f13 = (float)((double)k3 - cameraPos.y);

                for (int i4 = k; i4 <= l; i4 += 12) {
                    float f15 = (float)((double)i4 - cameraPos.x);
                    float f17 = edgeFade(f15, f13, (float)((double)i1 - cameraPos.z), f1, f2, f4, f5);
                    int k4 = (int)(var10 * f17);

                    for (int i5 = i1; i5 < j1; i5 += 12) {
                        float f19 = (float)((double)i5 - cameraPos.z);
                        float f21 = f19 + 12.0F;
                        float f23 = edgeFade(f15, f13, f21, f1, f2, f4, f5);
                        int k5 = (int)(var10 * f23);
                        if (k4 > 0 || k5 > 0) {
                            buffer.vertex(positionMatrix, f15, f13, f19).color(var7, var8, var9, k4);
                            buffer.vertex(positionMatrix, f15, f13, f21).color(var7, var8, var9, k5);
                        }

                        k4 = k5;
                    }
                }
            }
        }
    }

    private static int snapToGrid(double var0) {
        return (int)Math.round(var0 / 12.0) * 12;
    }

    private static float smoothStep(float var0) {
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private static float edgeFade(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        float length = MathHelper.sqrt(var0 * var0 + var2 * var2);
        float f1 = 1.0F - smoothStep(MathHelper.clamp((length - var3) / var4, 0.0F, 1.0F));
        if (f1 <= 0.0F) {
            return 0.0F;
        } else {
            float f2 = Math.abs(var1);
            float f3 = 1.0F - smoothStep(MathHelper.clamp((f2 - var5) / var6, 0.0F, 1.0F));
            return f1 * f3;
        }
    }
}

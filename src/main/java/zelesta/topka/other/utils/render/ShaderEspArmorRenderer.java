package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.LayeringTransform;
import net.minecraft.client.render.OutputTarget;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.RenderSetup.TextureSpec;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import zelesta.topka.features.module.impl.render.Chams;

@Environment(EnvType.CLIENT)
public final class ShaderEspArmorRenderer {
    private static final Identifier SHADER_ESP_MODEL = Identifier.of("client", "core/shader_esp_model");
    private static final String SAMPLER0 = "Sampler0";
    private static final String TEXTURES_ATLAS = "textures/atlas/";
    private static final String EQUIPMENT = "/equipment/";
    private static final int INT_VALUE = 2;
    private static final int INT_VALUE_2 = 4096;
    public static final int ARMOR_PATTERN = Chams.styleId("Liquid") | Chams.speedCode(false, 1.0F) << 16;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/shader_esp_model"))
            .withVertexShader(SHADER_ESP_MODEL)
            .withFragmentShader(SHADER_ESP_MODEL)
            .withSampler("Sampler0")
            .withUniform("Globals", UniformType.UNIFORM_BUFFER)
            .withVertexFormat(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, DrawMode.QUADS)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(true)
            .withCull(false)
            .build()
    );
    private static Framebuffer lambdaStatic0;
    private static Framebuffer lambdaStatic1;
    private static final OutputTarget ESP_MODEL = new OutputTarget("client:esp_model", () -> lambdaStatic0);
    private static final OutputTarget LIQUID_ARMOR = new OutputTarget("client:liquid_armor", () -> lambdaStatic1);
    private static final Map<Identifier, RenderLayer> MAP = new HashMap<>();
    private static final Map<Identifier, RenderLayer> MAP_2 = new HashMap<>();
    private static final Map<RenderLayer, Optional<Identifier>> MAP_3 = new IdentityHashMap<>();
    private static final Immediate IMMEDIATE = VertexConsumerProvider.immediate(new BufferAllocator(65536));
    private static boolean flag;
    private static boolean flag2;
    private static int intValue;
    private static int intValue2;
    private static int intValue3;
    private static int intValue4;

    public static RenderLayer armorLayer(Identifier id) {
        flag2 = true;
        return MAP_2.computeIfAbsent(
            id,
            id2 -> RenderLayer.of(
                    "client:liquid_armor/" + id2,
                    RenderSetup.builder(RENDER_PIPELINE)
                        .texture("Sampler0", id2)
                        .layeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                        .outputTarget(LIQUID_ARMOR)
                        .build()
                )
        );
    }

    private static RenderLayer createLayer(Identifier id) {
        RenderSetup renderSetup = RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", id).outputTarget(ESP_MODEL).build();
        return RenderLayer.of("client:esp_model/" + id, renderSetup);
    }

    private static boolean isGreenish(int outlineColor) {
        return (float)(outlineColor >> 8 & 0xFF) > (float)(outlineColor >> 16 & 0xFF) * 1.5F;
    }

    public static void beginFrame() {
        flag2 = false;
        Chams chams = Chams.getInstance();
        flag = chams != null && chams.isEnabled() && chams.isPatternStyle() && !Chams.getAllTargets().isEmpty();
        if (flag) {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (lambdaStatic0 == null) {
                lambdaStatic0 = new SimpleFramebuffer("zelesta esp model", framebuffer.textureWidth * 2, framebuffer.textureHeight * 2, true);
            } else if (lambdaStatic0.textureWidth != framebuffer.textureWidth * 2 || lambdaStatic0.textureHeight != framebuffer.textureHeight * 2) {
                lambdaStatic0.resize(framebuffer.textureWidth * 2, framebuffer.textureHeight * 2);
            }

            RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(lambdaStatic0.getColorAttachment(), 0, lambdaStatic0.getDepthAttachment(), 1.0);
            intValue = 0xFF000000 | chams.getColor();
            intValue2 = 0xFF000000 | chams.friendTint.getValue();
            intValue3 = chams.patternCode(chams.usesRainbowPattern());
            intValue4 = chams.patternCode(false);
        }
    }

    private ShaderEspArmorRenderer() {
    }

    public static void flush() {
        if (flag) {
            IMMEDIATE.draw();
        }
    }

    public static GpuTextureView view() {
        return flag && lambdaStatic0 != null ? lambdaStatic0.getColorAttachmentView() : null;
    }

    public static VertexConsumer consumerFor(RenderLayer renderLayer, int outlineColor) {
        if (!flag) {
            return null;
        } else {
            Identifier id = textureOf(renderLayer);
            if (id != null && !id.getPath().startsWith("textures/atlas/")) {
                RenderLayer ifAbsent = MAP.computeIfAbsent(id, ShaderEspArmorRenderer::createLayer);
                Chams chams = Chams.getInstance();
                boolean flagx = chams.friendColor.getValue() && isGreenish(outlineColor);
                boolean flag1 = !chams.onArmor.getValue() && id.getPath().contains("/equipment/");
                return new Unnamed_Ddj(IMMEDIATE.getBuffer(ifAbsent), flag1 ? 16777216 : (flagx ? intValue2 : intValue), flagx ? intValue4 : intValue3);
            } else {
                return null;
            }
        }
    }

    public static Framebuffer armorFramebuffer() {
        return flag2 ? lambdaStatic1 : null;
    }

    public static void prepareArmorFramebuffer() {
        if (flag2) {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (lambdaStatic1 == null) {
                lambdaStatic1 = new SimpleFramebuffer("zelesta liquid armor", framebuffer.textureWidth, framebuffer.textureHeight, true);
            } else if (lambdaStatic1.textureWidth != framebuffer.textureWidth || lambdaStatic1.textureHeight != framebuffer.textureHeight) {
                lambdaStatic1.resize(framebuffer.textureWidth, framebuffer.textureHeight);
            }

            RenderSystem.getDevice().createCommandEncoder().clearColorTexture(lambdaStatic1.getColorAttachment(), 0);
            lambdaStatic1.copyDepthFrom(framebuffer);
        }
    }

    public static Identifier textureOf(RenderLayer renderLayer) {
        if (MAP_3.size() > 4096) {
            MAP_3.clear();
        }

        return MAP_3.computeIfAbsent(renderLayer, renderLayer2 -> renderLayer2.renderSetup.textures.values().stream().findFirst().map(TextureSpec::location)).orElse(null);
    }
}

package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.SequencedMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import zelesta.topka.features.module.impl.render.ItemChams;
import zelesta.topka.features.module.impl.render.ItemReplacer;

@Environment(EnvType.CLIENT)
public final class ShaderEspModelRenderer {
    public static final int BATCH_ORDER = 1048576;
    private static final Identifier SHADER_ESP_MODEL = Identifier.of("client", "core/shader_esp_model");
    private static final String SAMPLER0 = "Sampler0";
    private static final String GLINT = "glint";
    private static final RenderPipeline PIPELINE = createPipeline("hand_pattern", DrawMode.QUADS, true);
    private static final RenderPipeline PIPELINE_2 = createPipeline("hand_pattern_untextured", DrawMode.TRIANGLES, false);
    public static final RenderLayer UNTEXTURED_LAYER = RenderLayer.of(
        "client:hand_pattern_untextured", RenderSetup.builder(PIPELINE_2).build()
    );
    private static final Map<Identifier, RenderLayer> MAP = new HashMap<>();
    private static final Map<RenderLayer, Optional<RenderLayer>> MAP_2 = new HashMap<>();
    private static final SequencedMap<RenderLayer, BufferAllocator> SEQUENCED_MAP = new LinkedHashMap<>();
    private static final Immediate IMMEDIATE = VertexConsumerProvider.immediate(SEQUENCED_MAP, new BufferAllocator(4096));
    private static boolean patternBatchActive;
    private static boolean flag2;

    private ShaderEspModelRenderer() {
    }

    public static VertexConsumer substitute(VertexConsumerProvider consumers, RenderLayer renderLayer) {
        boolean isRenderingMask = HandEffectsPipeline.isRenderingMask();
        if (!isRenderingMask && !patternBatchActive) {
            return null;
        } else {
            RenderPipeline renderPipeline = renderLayer.getRenderPipeline();
            if (renderPipeline != PIPELINE && renderPipeline != PIPELINE_2) {
                Optional ifAbsent = MAP_2.computeIfAbsent(renderLayer, ShaderEspModelRenderer::outlineLayerFor);
                if (ifAbsent.isEmpty()) {
                    return Unnamed_Dcb.INSTANCE;
                } else {
                    ItemChams itemChams = ItemChams.get();
                    VertexConsumerProvider object = consumers;
                    if (patternBatchActive && flag2) {
                        SEQUENCED_MAP.computeIfAbsent((RenderLayer)ifAbsent.get(), renderLayer2 -> new BufferAllocator(16384));
                        object = IMMEDIATE;
                    }

                    return new Unnamed_Ddj(object.getBuffer((RenderLayer)ifAbsent.get()), itemChams.patternColor(isRenderingMask), itemChams.patternCode());
                }
            } else {
                return null;
            }
        }
    }

    private static RenderPipeline createPipeline(String text, DrawMode triangles, boolean var2) {
        Builder builder = RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/" + text))
            .withVertexShader(SHADER_ESP_MODEL)
            .withFragmentShader(SHADER_ESP_MODEL)
            .withUniform("Globals", UniformType.UNIFORM_BUFFER)
            .withVertexFormat(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, triangles)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(true)
            .withCull(false);
        if (var2) {
            builder.withSampler("Sampler0");
        } else {
            builder.withShaderDefine("UNTEXTURED");
        }

        return RenderPipelines.register(builder.build());
    }

    private static Optional<RenderLayer> outlineLayerFor(RenderLayer renderLayer) {
        if (renderLayer == ItemReplacer.WEAPON_TRIANGLES_LAYER) {
            return Optional.of(UNTEXTURED_LAYER);
        } else {
            Identifier id = ShaderEspArmorRenderer.textureOf(renderLayer);
            return id != null && !id.getPath().contains("glint") && renderLayer.getDrawMode() == DrawMode.QUADS
                ? Optional.of(MAP.computeIfAbsent(id, ShaderEspModelRenderer::createPatternLayer))
                : Optional.empty();
        }
    }

    public static void setPatternBatchActive(boolean patternBatchActive2) {
        patternBatchActive = patternBatchActive2;
    }

    public static OrderedRenderCommandQueue patternQueue(OrderedRenderCommandQueue orderedRenderCommandQueue) {
        return (OrderedRenderCommandQueue)orderedRenderCommandQueue.getBatchingQueue(1048576);
    }

    public static void endWorldPass() {
        flag2 = false;
        IMMEDIATE.draw();
    }

    public static void beginWorldPass() {
        flag2 = true;
    }

    private static RenderLayer createPatternLayer(Identifier id) {
        return RenderLayer.of("client:hand_pattern/" + id, RenderSetup.builder(PIPELINE).texture("Sampler0", id).build());
    }
}

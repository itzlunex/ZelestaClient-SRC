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
    private static final Identifier IDENTIFIER = Identifier.of("client", "core/shader_esp_model");
    private static final String SAMPLER0 = "Sampler0";
    private static final String GLINT = "glint";
    private static final RenderPipeline RENDER_PIPELINE = priv_grz("hand_pattern", DrawMode.QUADS, true);
    private static final RenderPipeline RENDER_PIPELINE_2 = priv_grz("hand_pattern_untextured", DrawMode.TRIANGLES, false);
    public static final RenderLayer UNTEXTURED_LAYER = RenderLayer.of(
        "client:hand_pattern_untextured", RenderSetup.builder(RENDER_PIPELINE_2).build()
    );
    private static final Map<Identifier, RenderLayer> MAP = new HashMap<>();
    private static final Map<RenderLayer, Optional<RenderLayer>> MAP_2 = new HashMap<>();
    private static final SequencedMap<RenderLayer, BufferAllocator> SEQUENCED_MAP = new LinkedHashMap<>();
    private static final Immediate IMMEDIATE = VertexConsumerProvider.immediate(SEQUENCED_MAP, new BufferAllocator(4096));
    private static boolean flag;
    private static boolean flag2;

    private ShaderEspModelRenderer() {
    }

    public static VertexConsumer substitute(VertexConsumerProvider var0, RenderLayer var1) {
        boolean flagx = HandEffectsPipeline.isRenderingMask();
        if (!flagx && !flag) {
            return null;
        } else {
            RenderPipeline renderpipeline = var1.getRenderPipeline();
            if (renderpipeline != RENDER_PIPELINE && renderpipeline != RENDER_PIPELINE_2) {
                Optional optional = MAP_2.computeIfAbsent(var1, ShaderEspModelRenderer::priv_vrz);
                if (optional.isEmpty()) {
                    return Unnamed_Dcb.INSTANCE;
                } else {
                    ItemChams itemchams = ItemChams.get();
                    VertexConsumerProvider object = var0;
                    if (flag && flag2) {
                        SEQUENCED_MAP.computeIfAbsent((RenderLayer)optional.get(), var0x -> new BufferAllocator(16384));
                        object = IMMEDIATE;
                    }

                    return new Unnamed_Ddj(object.getBuffer((RenderLayer)optional.get()), itemchams.patternColor(flagx), itemchams.patternCode());
                }
            } else {
                return null;
            }
        }
    }

    private static RenderPipeline priv_grz(String var0, DrawMode var1, boolean var2) {
        Builder builder = RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/" + var0))
            .withVertexShader(IDENTIFIER)
            .withFragmentShader(IDENTIFIER)
            .withUniform("Globals", UniformType.UNIFORM_BUFFER)
            .withVertexFormat(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, var1)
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

    private static Optional<RenderLayer> priv_vrz(RenderLayer var0) {
        if (var0 == ItemReplacer.WEAPON_TRIANGLES_LAYER) {
            return Optional.of(UNTEXTURED_LAYER);
        } else {
            Identifier identifier = ShaderEspArmorRenderer.textureOf(var0);
            return identifier != null && !identifier.getPath().contains("glint") && var0.getDrawMode() == DrawMode.QUADS
                ? Optional.of(MAP.computeIfAbsent(identifier, ShaderEspModelRenderer::priv_orz))
                : Optional.empty();
        }
    }

    public static void setPatternBatchActive(boolean var0) {
        flag = var0;
    }

    public static OrderedRenderCommandQueue patternQueue(OrderedRenderCommandQueue var0) {
        return (OrderedRenderCommandQueue)var0.getBatchingQueue(1048576);
    }

    public static void endWorldPass() {
        flag2 = false;
        IMMEDIATE.draw();
    }

    public static void beginWorldPass() {
        flag2 = true;
    }

    private static RenderLayer priv_orz(Identifier var0) {
        return RenderLayer.of("client:hand_pattern/" + var0, RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", var0).build());
    }
}

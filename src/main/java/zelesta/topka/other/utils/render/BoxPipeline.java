package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntUnaryOperator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.impl.render.EntityEsp;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public class BoxPipeline implements IMinecraft {
    private static final RenderLayer LAYER = createLayer("box_clear_fill", DrawMode.QUADS, true);
    private static final RenderLayer LAYER_2 = createLayer("box_clear_line", DrawMode.DEBUG_LINES, false);

    private static boolean isUniformColor(int var0, IntUnaryOperator intUnaryOperator) {
        int i = intUnaryOperator.applyAsInt(0) & 16777215;

        for (int j = 1; j < var0; j++) {
            if ((intUnaryOperator.applyAsInt(j) & 16777215) != i) {
                return false;
            }
        }

        return true;
    }

    private static RenderLayer createLayer(String text, DrawMode quads, boolean var2) {
        return RenderLayer.of(
            "zelesta_" + text,
            RenderSetup.builder(
                    RenderPipelines.register(
                        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("client", "pipeline/" + text))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, quads)
                            .withCull(var2)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .build()
                    )
                )
                .expectedBufferSize(4096)
                .build()
        );
    }

    public static void draw(
        RenderEvent renderEvent,
        BufferAllocator bufferAllocator,
        List<Box> list,
        IntUnaryOperator intUnaryOperator,
        boolean fill,
        boolean outline,
        boolean glow,
        float glowRadius,
        float glowStrength,
        int alpha,
        int alpha2,
        boolean var11
    ) {
        if (!list.isEmpty()) {
            int[] colors = new int[4];
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Immediate consumers = VertexConsumerProvider.immediate(bufferAllocator);
            GlowScene glowScene = null;
            if (glow) {
                glowScene = GlowScene.getInstance();
                glowScene.captureBefore();
            }

            if (fill) {
                VertexConsumer buffer = consumers.getBuffer(var11 ? LAYER : EntityEsp.BOX_FILL_LAYER);

                for (int i = 0; i < list.size(); i++) {
                    Box box = list.get(i);
                    Arrays.fill(colors, intUnaryOperator.applyAsInt(i));
                    EntityEsp.drawBoxFill(
                        buffer,
                        positionMatrix,
                        box.minX - cameraPos.x,
                        box.minY - cameraPos.y,
                        box.minZ - cameraPos.z,
                        box.maxX - cameraPos.x,
                        box.maxY - cameraPos.y,
                        box.maxZ - cameraPos.z,
                        colors,
                        alpha
                    );
                }
            }

            if (outline) {
                VertexConsumer buffer = consumers.getBuffer(var11 ? LAYER_2 : EntityEsp.BOX_LINE_LAYER);

                for (int j = 0; j < list.size(); j++) {
                    Box box1 = list.get(j);
                    Arrays.fill(colors, intUnaryOperator.applyAsInt(j));
                    EntityEsp.drawBoxOutline(
                        buffer,
                        positionMatrix,
                        box1.minX - cameraPos.x,
                        box1.minY - cameraPos.y,
                        box1.minZ - cameraPos.z,
                        box1.maxX - cameraPos.x,
                        box1.maxY - cameraPos.y,
                        box1.maxZ - cameraPos.z,
                        colors,
                        alpha2,
                        10.0,
                        0.01
                    );
                }
            }

            consumers.draw();
            if (glowScene != null) {
                float insideFade = var11 ? 1.0F : 0.55F;
                if (isUniformColor(list.size(), intUnaryOperator)) {
                    glowScene.finishSolid(intUnaryOperator.applyAsInt(0), glowRadius, glowStrength, 1.2F, 1.0F, insideFade);
                } else {
                    glowScene.finishMixed(glowRadius, glowStrength, 1.2F, 1.0F, insideFade);
                }
            }
        }
    }

    public static void draw(
        RenderEvent renderEvent, BufferAllocator bufferAllocator, Box box, int currentColor, boolean fill, boolean outline, boolean glow, float glowRadius, float glowStrength, int alpha, int smokeAlpha
    ) {
        draw(renderEvent, bufferAllocator, List.of(box), currentColor, fill, outline, glow, glowRadius, glowStrength, alpha, smokeAlpha);
    }

    public static void draw(
        RenderEvent renderEvent,
        BufferAllocator bufferAllocator,
        List<Box> list,
        int currentColor,
        boolean fill,
        boolean outline,
        boolean glow,
        float glowRadius,
        float glowStrength,
        int alpha,
        int alpha2
    ) {
        draw(renderEvent, bufferAllocator, list, var1x -> currentColor, fill, outline, glow, glowRadius, glowStrength, alpha, alpha2, false);
    }
}

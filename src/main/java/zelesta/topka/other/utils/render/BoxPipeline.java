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
    private static final RenderLayer RENDER_LAYER = priv_xri("box_clear_fill", DrawMode.QUADS, true);
    private static final RenderLayer RENDER_LAYER_2 = priv_xri("box_clear_line", DrawMode.DEBUG_LINES, false);

    private static boolean priv_eri(int var0, IntUnaryOperator var1) {
        int i = var1.applyAsInt(0) & 16777215;

        for (int j = 1; j < var0; j++) {
            if ((var1.applyAsInt(j) & 16777215) != i) {
                return false;
            }
        }

        return true;
    }

    private static RenderLayer priv_xri(String var0, DrawMode var1, boolean var2) {
        return RenderLayer.of(
            "zelesta_" + var0,
            RenderSetup.builder(
                    RenderPipelines.register(
                        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("client", "pipeline/" + var0))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, var1)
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
        RenderEvent var0,
        BufferAllocator var1,
        List<Box> var2,
        IntUnaryOperator var3,
        boolean var4,
        boolean var5,
        boolean var6,
        float var7,
        float var8,
        int var9,
        int var10,
        boolean var11
    ) {
        if (!var2.isEmpty()) {
            int[] aint = new int[4];
            MatrixStack matrixstack = var0.getMatrixStack();
            Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            Immediate immediate = VertexConsumerProvider.immediate(var1);
            GlowScene glowscene = null;
            if (var6) {
                glowscene = GlowScene.getInstance();
                glowscene.captureBefore();
            }

            if (var4) {
                VertexConsumer vertexconsumer = immediate.getBuffer(var11 ? RENDER_LAYER : EntityEsp.BOX_FILL_LAYER);

                for (int i = 0; i < var2.size(); i++) {
                    Box box = var2.get(i);
                    Arrays.fill(aint, var3.applyAsInt(i));
                    EntityEsp.drawBoxFill(
                        vertexconsumer,
                        matrix4f,
                        box.minX - vec3d.x,
                        box.minY - vec3d.y,
                        box.minZ - vec3d.z,
                        box.maxX - vec3d.x,
                        box.maxY - vec3d.y,
                        box.maxZ - vec3d.z,
                        aint,
                        var9
                    );
                }
            }

            if (var5) {
                VertexConsumer vertexconsumer1 = immediate.getBuffer(var11 ? RENDER_LAYER_2 : EntityEsp.BOX_LINE_LAYER);

                for (int j = 0; j < var2.size(); j++) {
                    Box box1 = var2.get(j);
                    Arrays.fill(aint, var3.applyAsInt(j));
                    EntityEsp.drawBoxOutline(
                        vertexconsumer1,
                        matrix4f,
                        box1.minX - vec3d.x,
                        box1.minY - vec3d.y,
                        box1.minZ - vec3d.z,
                        box1.maxX - vec3d.x,
                        box1.maxY - vec3d.y,
                        box1.maxZ - vec3d.z,
                        aint,
                        var10,
                        10.0,
                        0.01
                    );
                }
            }

            immediate.draw();
            if (glowscene != null) {
                float f = var11 ? 1.0F : 0.55F;
                if (priv_eri(var2.size(), var3)) {
                    glowscene.finishSolid(var3.applyAsInt(0), var7, var8, 1.2F, 1.0F, f);
                } else {
                    glowscene.finishMixed(var7, var8, 1.2F, 1.0F, f);
                }
            }
        }
    }

    public static void draw(
        RenderEvent var0, BufferAllocator var1, Box var2, int var3, boolean var4, boolean var5, boolean var6, float var7, float var8, int var9, int var10
    ) {
        draw(var0, var1, List.of(var2), var3, var4, var5, var6, var7, var8, var9, var10);
    }

    public static void draw(
        RenderEvent var0,
        BufferAllocator var1,
        List<Box> var2,
        int var3,
        boolean var4,
        boolean var5,
        boolean var6,
        float var7,
        float var8,
        int var9,
        int var10
    ) {
        draw(var0, var1, var2, var1x -> var3, var4, var5, var6, var7, var8, var9, var10, false);
    }
}

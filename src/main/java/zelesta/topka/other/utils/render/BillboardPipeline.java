package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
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
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class BillboardPipeline {
    private static final BlendFunction BLEND_FUNCTION = new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/billboard_effects"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BLEND_FUNCTION)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/billboard_effects_depth"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BLEND_FUNCTION)
            .build()
    );
    private static final Function<Identifier, RenderLayer> FUNCTION = Util.memoize(
        var0 -> RenderLayer.of(
                "billboard_effects", RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", var0).translucent().expectedBufferSize(16384).build()
            )
    );
    private static final Function<Identifier, RenderLayer> FUNCTION_2 = Util.memoize(
        var0 -> RenderLayer.of(
                "billboard_effects_depth",
                RenderSetup.builder(RENDER_PIPELINE_2).texture("Sampler0", var0).translucent().expectedBufferSize(16384).build()
            )
    );
    private static final Vector3f VECTOR3F = new Vector3f();
    private static final Vector3f VECTOR3F_2 = new Vector3f();

    public static void ground(Immediate var0, Matrix4f var1, Identifier var2, Vec3d var3, Vec3d var4, float var5, float var6, float var7, int var8) {
        float f = -MathHelper.sin((double)var7);
        float f1 = MathHelper.cos((double)var7);
        float f2 = f1 * var5 * 0.5F;
        float f3 = -f * var5 * 0.5F;
        float f4 = f * var6 * 0.5F;
        float f5 = f1 * var6 * 0.5F;
        float f6 = (float)(var4.x - var3.x);
        float f7 = (float)(var4.y - var3.y);
        float f8 = (float)(var4.z - var3.z);
        VertexConsumer vertexconsumer = var0.getBuffer(FUNCTION_2.apply(var2));
        vertexconsumer.vertex(var1, f6 - f2 - f4, f7, f8 - f3 - f5).texture(0.0F, 1.0F).color(var8);
        vertexconsumer.vertex(var1, f6 + f2 - f4, f7, f8 + f3 - f5).texture(1.0F, 1.0F).color(var8);
        vertexconsumer.vertex(var1, f6 + f2 + f4, f7, f8 + f3 + f5).texture(1.0F, 0.0F).color(var8);
        vertexconsumer.vertex(var1, f6 - f2 + f4, f7, f8 - f3 + f5).texture(0.0F, 0.0F).color(var8);
    }

    public static void streak(Immediate var0, Matrix4f var1, Identifier var2, Vec3d var3, Vec3d var4, Vec3d var5, float var6, int var7) {
        float f = (float)(var4.x - var3.x);
        float f1 = (float)(var4.y - var3.y);
        float f2 = (float)(var4.z - var3.z);
        float f3 = (float)(var5.x - var3.x);
        float f4 = (float)(var5.y - var3.y);
        float f5 = (float)(var5.z - var3.z);
        float f6 = f3 - f;
        float f7 = f4 - f1;
        float f8 = f5 - f2;
        float f9 = f7 * f2 - f8 * f1;
        float f10 = f8 * f - f6 * f2;
        float f11 = f6 * f1 - f7 * f;
        float f12 = MathHelper.sqrt(f9 * f9 + f10 * f10 + f11 * f11);
        if (!(f12 < 1.0E-6F)) {
            float f13 = var6 * 0.5F / f12;
            f9 *= f13;
            f10 *= f13;
            f11 *= f13;
            VertexConsumer vertexconsumer = var0.getBuffer(FUNCTION_2.apply(var2));
            vertexconsumer.vertex(var1, f - f9, f1 - f10, f2 - f11).texture(0.0F, 1.0F).color(var7);
            vertexconsumer.vertex(var1, f + f9, f1 + f10, f2 + f11).texture(1.0F, 1.0F).color(var7);
            vertexconsumer.vertex(var1, f3 + f9, f4 + f10, f5 + f11).texture(1.0F, 0.0F).color(var7);
            vertexconsumer.vertex(var1, f3 - f9, f4 - f10, f5 - f11).texture(0.0F, 0.0F).color(var7);
        }
    }

    public static void quad(Immediate var0, Matrix4f var1, Identifier var2, float var3, float var4, float var5, float var6, int var7) {
        VertexConsumer vertexconsumer = buffer(var0, var2);
        vertexconsumer.vertex(var1, -0.5F, -0.5F, 0.0F).texture(var3, var6).color(var7);
        vertexconsumer.vertex(var1, 0.5F, -0.5F, 0.0F).texture(var5, var6).color(var7);
        vertexconsumer.vertex(var1, 0.5F, 0.5F, 0.0F).texture(var5, var4).color(var7);
        vertexconsumer.vertex(var1, -0.5F, 0.5F, 0.0F).texture(var3, var4).color(var7);
    }

    private BillboardPipeline() {
    }

    public static VertexConsumer buffer(Immediate var0, Identifier var1) {
        return var0.getBuffer(FUNCTION.apply(var1));
    }

    public static void draw(Immediate var0, Matrix4f var1, Identifier var2, Camera var3, Vec3d var4, Vec3d var5, float var6, float var7, int var8) {
        draw(var0, var1, var2, var3, var4, var5, var6, var7, var8, false);
    }

    public static void draw(
        Immediate var0, Matrix4f var1, Identifier var2, Camera var3, Vec3d var4, Vec3d var5, float var6, float var7, int var8, boolean var9
    ) {
        Quaternionf quaternionf = var3.getRotation();
        float f = var6 * 0.5F;
        quaternionf.transform(1.0F, 0.0F, 0.0F, VECTOR3F);
        quaternionf.transform(0.0F, 1.0F, 0.0F, VECTOR3F_2);
        if (var7 != 0.0F) {
            float f1 = (float)Math.toRadians((double)var7);
            float f2 = MathHelper.cos((double)f1);
            float f3 = MathHelper.sin((double)f1);
            float f4 = VECTOR3F.x;
            float f5 = VECTOR3F.y;
            float f6 = VECTOR3F.z;
            VECTOR3F.set(f4 * f2 + VECTOR3F_2.x * f3, f5 * f2 + VECTOR3F_2.y * f3, f6 * f2 + VECTOR3F_2.z * f3);
            VECTOR3F_2.set(VECTOR3F_2.x * f2 - f4 * f3, VECTOR3F_2.y * f2 - f5 * f3, VECTOR3F_2.z * f2 - f6 * f3);
        }

        float f10 = VECTOR3F.x * f;
        float f11 = VECTOR3F.y * f;
        float f12 = VECTOR3F.z * f;
        float f13 = VECTOR3F_2.x * f;
        float f14 = VECTOR3F_2.y * f;
        float f15 = VECTOR3F_2.z * f;
        float f7 = (float)(var5.x - var4.x);
        float f8 = (float)(var5.y - var4.y);
        float f9 = (float)(var5.z - var4.z);
        VertexConsumer vertexconsumer = var0.getBuffer((var9 ? FUNCTION_2 : FUNCTION).apply(var2));
        vertexconsumer.vertex(var1, f7 - f10 - f13, f8 - f11 - f14, f9 - f12 - f15).texture(0.0F, 1.0F).color(var8);
        vertexconsumer.vertex(var1, f7 + f10 - f13, f8 + f11 - f14, f9 + f12 - f15).texture(1.0F, 1.0F).color(var8);
        vertexconsumer.vertex(var1, f7 + f10 + f13, f8 + f11 + f14, f9 + f12 + f15).texture(1.0F, 0.0F).color(var8);
        vertexconsumer.vertex(var1, f7 - f10 + f13, f8 - f11 + f14, f9 - f12 + f15).texture(0.0F, 0.0F).color(var8);
    }
}

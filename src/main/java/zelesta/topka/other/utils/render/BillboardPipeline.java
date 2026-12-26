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
        id -> RenderLayer.of(
                "billboard_effects", RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", id).translucent().expectedBufferSize(16384).build()
            )
    );
    private static final Function<Identifier, RenderLayer> FUNCTION_2 = Util.memoize(
        id -> RenderLayer.of(
                "billboard_effects_depth",
                RenderSetup.builder(RENDER_PIPELINE_2).texture("Sampler0", id).translucent().expectedBufferSize(16384).build()
            )
    );
    private static final Vector3f VECTOR3F = new Vector3f();
    private static final Vector3f VECTOR3F_2 = new Vector3f();

    public static void ground(Immediate consumers, Matrix4f positionMatrix, Identifier glow, Vec3d cameraPos, Vec3d vec, float var5, float var6, float angle, int color) {
        float f = -MathHelper.sin((double)angle);
        float cos = MathHelper.cos((double)angle);
        float f2 = cos * var5 * 0.5F;
        float f3 = -f * var5 * 0.5F;
        float f4 = f * var6 * 0.5F;
        float f5 = cos * var6 * 0.5F;
        float deltaX = (float)(vec.x - cameraPos.x);
        float deltaY = (float)(vec.y - cameraPos.y);
        float deltaZ = (float)(vec.z - cameraPos.z);
        VertexConsumer buffer = consumers.getBuffer(FUNCTION_2.apply(glow));
        buffer.vertex(positionMatrix, deltaX - f2 - f4, deltaY, deltaZ - f3 - f5).texture(0.0F, 1.0F).color(color);
        buffer.vertex(positionMatrix, deltaX + f2 - f4, deltaY, deltaZ + f3 - f5).texture(1.0F, 1.0F).color(color);
        buffer.vertex(positionMatrix, deltaX + f2 + f4, deltaY, deltaZ + f3 + f5).texture(1.0F, 0.0F).color(color);
        buffer.vertex(positionMatrix, deltaX - f2 + f4, deltaY, deltaZ - f3 + f5).texture(0.0F, 0.0F).color(color);
    }

    public static void streak(Immediate consumers, Matrix4f matrix, Identifier glow, Vec3d cameraPos, Vec3d pos, Vec3d pos2, float var6, int var7) {
        float deltaX = (float)(pos.x - cameraPos.x);
        float deltaY = (float)(pos.y - cameraPos.y);
        float deltaZ = (float)(pos.z - cameraPos.z);
        float deltaX2 = (float)(pos2.x - cameraPos.x);
        float deltaY2 = (float)(pos2.y - cameraPos.y);
        float deltaZ2 = (float)(pos2.z - cameraPos.z);
        float f6 = deltaX2 - deltaX;
        float f7 = deltaY2 - deltaY;
        float f8 = deltaZ2 - deltaZ;
        float f9 = f7 * deltaZ - f8 * deltaY;
        float f10 = f8 * deltaX - f6 * deltaZ;
        float f11 = f6 * deltaY - f7 * deltaX;
        float length = MathHelper.sqrt(f9 * f9 + f10 * f10 + f11 * f11);
        if (!(length < 1.0E-6F)) {
            float f13 = var6 * 0.5F / length;
            f9 *= f13;
            f10 *= f13;
            f11 *= f13;
            VertexConsumer buffer = consumers.getBuffer(FUNCTION_2.apply(glow));
            buffer.vertex(matrix, deltaX - f9, deltaY - f10, deltaZ - f11).texture(0.0F, 1.0F).color(var7);
            buffer.vertex(matrix, deltaX + f9, deltaY + f10, deltaZ + f11).texture(1.0F, 1.0F).color(var7);
            buffer.vertex(matrix, deltaX2 + f9, deltaY2 + f10, deltaZ2 + f11).texture(1.0F, 0.0F).color(var7);
            buffer.vertex(matrix, deltaX2 - f9, deltaY2 - f10, deltaZ2 - f11).texture(0.0F, 0.0F).color(var7);
        }
    }

    public static void quad(Immediate consumers, Matrix4f matrix, Identifier id, float var3, float var4, float var5, float var6, int var7) {
        VertexConsumer consumer = buffer(consumers, id);
        consumer.vertex(matrix, -0.5F, -0.5F, 0.0F).texture(var3, var6).color(var7);
        consumer.vertex(matrix, 0.5F, -0.5F, 0.0F).texture(var5, var6).color(var7);
        consumer.vertex(matrix, 0.5F, 0.5F, 0.0F).texture(var5, var4).color(var7);
        consumer.vertex(matrix, -0.5F, 0.5F, 0.0F).texture(var3, var4).color(var7);
    }

    private BillboardPipeline() {
    }

    public static VertexConsumer buffer(Immediate consumers, Identifier id) {
        return consumers.getBuffer(FUNCTION.apply(id));
    }

    public static void draw(Immediate consumers, Matrix4f matrix, Identifier texture, Camera camera, Vec3d cameraPos, Vec3d pos, float size, float angleDegrees, int color) {
        draw(consumers, matrix, texture, camera, cameraPos, pos, size, angleDegrees, color, false);
    }

    public static void draw(
        Immediate consumers, Matrix4f matrix, Identifier texture, Camera camera, Vec3d cameraPos, Vec3d pos, float size, float angleDegrees, int color, boolean var9
    ) {
        Quaternionf rotation = camera.getRotation();
        float halfSize = size * 0.5F;
        rotation.transform(1.0F, 0.0F, 0.0F, VECTOR3F);
        rotation.transform(0.0F, 1.0F, 0.0F, VECTOR3F_2);
        if (angleDegrees != 0.0F) {
            float angleDegrees2 = (float)Math.toRadians((double)angleDegrees);
            float cos = MathHelper.cos((double)angleDegrees2);
            float sin = MathHelper.sin((double)angleDegrees2);
            float x = VECTOR3F.x;
            float y = VECTOR3F.y;
            float z = VECTOR3F.z;
            VECTOR3F.set(x * cos + VECTOR3F_2.x * sin, y * cos + VECTOR3F_2.y * sin, z * cos + VECTOR3F_2.z * sin);
            VECTOR3F_2.set(VECTOR3F_2.x * cos - x * sin, VECTOR3F_2.y * cos - y * sin, VECTOR3F_2.z * cos - z * sin);
        }

        float f10 = VECTOR3F.x * halfSize;
        float f11 = VECTOR3F.y * halfSize;
        float f12 = VECTOR3F.z * halfSize;
        float f13 = VECTOR3F_2.x * halfSize;
        float f14 = VECTOR3F_2.y * halfSize;
        float f15 = VECTOR3F_2.z * halfSize;
        float deltaX = (float)(pos.x - cameraPos.x);
        float deltaY = (float)(pos.y - cameraPos.y);
        float deltaZ = (float)(pos.z - cameraPos.z);
        VertexConsumer buffer = consumers.getBuffer((var9 ? FUNCTION_2 : FUNCTION).apply(texture));
        buffer.vertex(matrix, deltaX - f10 - f13, deltaY - f11 - f14, deltaZ - f12 - f15).texture(0.0F, 1.0F).color(color);
        buffer.vertex(matrix, deltaX + f10 - f13, deltaY + f11 - f14, deltaZ + f12 - f15).texture(1.0F, 1.0F).color(color);
        buffer.vertex(matrix, deltaX + f10 + f13, deltaY + f11 + f14, deltaZ + f12 + f15).texture(1.0F, 0.0F).color(color);
        buffer.vertex(matrix, deltaX - f10 + f13, deltaY - f11 + f14, deltaZ - f12 + f15).texture(0.0F, 0.0F).color(color);
    }
}

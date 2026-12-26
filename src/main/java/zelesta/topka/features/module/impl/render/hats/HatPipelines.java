package zelesta.topka.features.module.impl.render.hats;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.EntityPose;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.impl.movement.Speed;
import zelesta.topka.features.module.impl.render.Emotes;
import zelesta.topka.features.module.impl.render.Hats;
import zelesta.topka.features.module.impl.render.Wings;
import zelesta.topka.features.module.impl.render.pet.CatColor;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.ShaderEspModelRenderer;

@Environment(EnvType.CLIENT)
public class HatPipelines {
    private static final Map<Integer, Float> MAP = new ConcurrentHashMap<>();
    private static final Map<Integer, Float> MAP_2 = new ConcurrentHashMap<>();
    private static long longValue = 0L;
    private static final double DOUBLE_VALUE = 0.22;
    private static final float FLOAT_VALUE = -45.0F;
    private static final BufferAllocator BUFFER_ALLOCATOR = new BufferAllocator(262144);
    private static final BufferAllocator BUFFER_ALLOCATOR_2 = new BufferAllocator(131072);
    private static final BufferAllocator BUFFER_ALLOCATOR_3 = new BufferAllocator(131072);
    public static final RenderPipeline HAT_TRIANGLES_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/hat_triangles"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    public static final RenderPipeline HAT_SOLID_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/hat_solid"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(true)
            .build()
    );
    public static final RenderPipeline HAT_LINES_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/hat_lines"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    public static final RenderLayer HAT_TRIANGLES_LAYER = RenderLayer.of(
        "client_hat_triangles", RenderSetup.builder(HAT_TRIANGLES_PIPELINE).expectedBufferSize(65536).build()
    );
    public static final RenderLayer HAT_SOLID_LAYER = RenderLayer.of(
        "client_hat_solid", RenderSetup.builder(HAT_SOLID_PIPELINE).expectedBufferSize(65536).build()
    );
    public static final RenderLayer HAT_LINES_LAYER = RenderLayer.of(
        "client_hat_lines", RenderSetup.builder(HAT_LINES_PIPELINE).expectedBufferSize(65536).build()
    );

    public static void render(RenderEvent var0, Hats var1) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.player != null && minecraftclient.world != null && var1.isEnabled() && !Emotes.isPlaying()) {
            Camera camera = minecraftclient.gameRenderer.getCamera();
            Vec3d vec3d = camera.getCameraPos();
            float f = var0.getTickDelta();
            long i = System.nanoTime();
            float f1 = longValue == 0L ? 0.016F : MathHelper.clamp((float)(i - longValue) / 1.0E9F, 0.001F, 0.08F);
            longValue = i;
            float f2 = 1.0F - (float)Math.exp((double)(-18.0F * f1));
            float f3 = (float)(System.currentTimeMillis() % 1000000L) / 1000.0F;
            List<AbstractClientPlayerEntity> list = minecraftclient.world.getPlayers();
            Immediate immediate = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR);
            Immediate immediate1 = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR_2);
            Immediate immediate2 = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR_3);
            Object object = var1.isTextured()
                ? new HatPatternConsumer(immediate.getBuffer(ShaderEspModelRenderer.UNTEXTURED_LAYER), var1.patternCode())
                : immediate.getBuffer(HAT_TRIANGLES_LAYER);
            VertexConsumer vertexconsumer = immediate2.getBuffer(HAT_SOLID_LAYER);
            VertexConsumer vertexconsumer1 = immediate1.getBuffer(HAT_LINES_LAYER);
            int j = var1.getPrimaryColor();
            int k = var1.getSecondaryColor();
            float f4 = var1.scale.getValue();
            float f5 = var1.heightOffset.getValue();
            boolean flag = !var1.isTextured();
            String s = var1.mode.getValue();

            for (AbstractClientPlayerEntity abstractclientplayerentity : list) {
                if (var1.appliesTo(abstractclientplayerentity)) {
                    double d0 = MathHelper.lerp((double)f, abstractclientplayerentity.lastRenderX, abstractclientplayerentity.getX())
                        - vec3d.x;
                    double d1 = Speed.tpAuraRenderY(
                            abstractclientplayerentity,
                            MathHelper.lerp((double)f, abstractclientplayerentity.lastRenderY, abstractclientplayerentity.getY())
                        )
                        - vec3d.y;
                    double d2 = MathHelper.lerp((double)f, abstractclientplayerentity.lastRenderZ, abstractclientplayerentity.getZ())
                        - vec3d.z;
                    float f6 = MathHelper.lerpAngleDegrees(f, abstractclientplayerentity.lastHeadYaw, abstractclientplayerentity.headYaw);
                    float f7 = abstractclientplayerentity.getPitch(f);
                    Float f8 = MAP.get(abstractclientplayerentity.getId());
                    Float f9 = MAP_2.get(abstractclientplayerentity.getId());
                    float f10;
                    if (f8 != null && !Float.isNaN(f8) && !(Math.abs(MathHelper.wrapDegrees(f6 - f8)) > 90.0F)) {
                        f10 = MathHelper.lerpAngleDegrees(f2, f8, f6);
                    } else {
                        f10 = f6;
                    }

                    float f11;
                    if (f9 != null && !Float.isNaN(f9) && !(Math.abs(f7 - f9) > 60.0F)) {
                        f11 = MathHelper.lerp(f2, f9, f7);
                    } else {
                        f11 = f7;
                    }

                    MAP.put(abstractclientplayerentity.getId(), f10);
                    MAP_2.put(abstractclientplayerentity.getId(), f11);
                    float f12 = abstractclientplayerentity.getLeaningPitch(f);
                    boolean flag1 = s.equals("China");
                    float f13 = flag1 && !var1.chinaFollowPitch.getValue() ? 0.0F : f11;
                    MatrixStack matrixstack = var0.getMatrixStack();
                    matrixstack.push();
                    if (!abstractclientplayerentity.isGliding() && !(f12 > 0.0F)) {
                        matrixstack.translate(d0, d1 + (double)abstractclientplayerentity.getEyeHeight(abstractclientplayerentity.getPose()) - 0.22, d2);
                        matrixstack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-f10));
                        matrixstack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f13));
                    } else {
                        float f14 = MathHelper.lerpAngleDegrees(f, abstractclientplayerentity.lastBodyYaw, abstractclientplayerentity.bodyYaw);
                        matrixstack.translate(d0, d1, d2);
                        Wings.applyBodyRotation(matrixstack, abstractclientplayerentity, f14, f);
                        matrixstack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
                        matrixstack.translate(0.0, (double)abstractclientplayerentity.getEyeHeight(EntityPose.STANDING) - 0.22, 0.0);
                        matrixstack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-MathHelper.wrapDegrees(f10 - f14)));
                        float f15 = abstractclientplayerentity.isGliding()
                            ? -45.0F
                            : MathHelper.lerp(f12, f13, abstractclientplayerentity.isTouchingWater() ? -45.0F : f13);
                        matrixstack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f15));
                    }

                    matrixstack.translate(0.0, 0.44 + (double)f5, 0.0);
                    matrixstack.scale(f4, f4, f4);
                    Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
                    HatMesh hatmesh = new HatMesh((VertexConsumer)object, vertexconsumer1, matrix4f);
                    switch (s) {
                        case "China":
                            float f16 = var1.chinaOpacity.getValue();
                            boolean flag2 = !var1.isTextured() && f16 >= 0.99F;
                            priv_rlp(
                                matrix4f,
                                (VertexConsumer)(flag2 ? vertexconsumer : object),
                                (VertexConsumer)object,
                                j,
                                var1.getChinaSecondaryColor(),
                                var1.colorMode.is("Rainbow"),
                                var1.rainbowSpeed.getValue(),
                                var1.chinaRadius.getValue(),
                                var1.chinaHeight.getValue(),
                                f16,
                                var1.chinaSpin.getValue(),
                                var1.chinaRimGlow.getValue(),
                                f3,
                                flag
                            );
                            break;
                        case "Crown":
                            HaloRenderer.render(hatmesh, j, k);
                            break;
                        case "Horns":
                            priv_zlp(matrix4f, (VertexConsumer)object, j, k);
                            break;
                        case "Ears":
                            HatRenderer.render(
                                hatmesh.with(matrix4f, vertexconsumer), CatColor.byLabel(var1.catColor.getValue()), f3, abstractclientplayerentity
                            );
                            break;
                        case "TopHat":
                            priv_xlp(matrix4f, (VertexConsumer)object, j, k, flag);
                            break;
                        case "Witch":
                            priv_elp(matrix4f, (VertexConsumer)object, j, k, flag);
                    }

                    matrixstack.pop();
                }
            }

            immediate2.draw();
            immediate.draw();
            immediate1.draw();
        }
    }

    private static void priv_elp(Matrix4f var0, VertexConsumer var1, int var2, int var3, boolean var4) {
        byte b0 = 72;
        float f = 0.68F;
        float f1 = 0.34F;
        float f2 = 0.36F;
        float f3 = 0.0F;
        float f4 = 0.48F;
        float f5 = -0.16F;
        int i = ColorUtil.multDark(var2, 0.58F);

        for (int j = 0; j < b0; j++) {
            float f6 = (float)((double)(j * 2) * Math.PI / (double)b0);
            float f7 = (float)((double)((j + 1) * 2) * Math.PI / (double)b0);
            float f8 = (float)Math.cos((double)f6);
            float f9 = (float)Math.sin((double)f6);
            float f10 = (float)Math.cos((double)f7);
            float f11 = (float)Math.sin((double)f7);
            float f12 = f8 * f;
            float f13 = f9 * f;
            float f14 = f10 * f;
            float f15 = f11 * f;
            var1.vertex(var0, 0.0F, 0.0F, 0.0F).color(var2);
            var1.vertex(var0, f12, 0.0F, f13).color(var2);
            var1.vertex(var0, f14, 0.0F, f15).color(var2);
            if (var4) {
                var1.vertex(var0, 0.0F, -0.003F, 0.0F).color(i);
                var1.vertex(var0, f14, -0.003F, f15).color(i);
                var1.vertex(var0, f12, -0.003F, f13).color(i);
                float f16 = f8 * (f + 0.01F);
                float f17 = f9 * (f + 0.01F);
                float f18 = f10 * (f + 0.01F);
                float f19 = f11 * (f + 0.01F);
                int k = var2 & 16777215;
                var1.vertex(var0, f12, 5.0E-4F, f13).color(var2);
                var1.vertex(var0, f16, 5.0E-4F, f17).color(k);
                var1.vertex(var0, f18, 5.0E-4F, f19).color(k);
                var1.vertex(var0, f12, 5.0E-4F, f13).color(var2);
                var1.vertex(var0, f18, 5.0E-4F, f19).color(k);
                var1.vertex(var0, f14, 5.0E-4F, f15).color(var2);
            }
        }

        for (int l = 0; l < b0; l++) {
            float f20 = (float)((double)(l * 2) * Math.PI / (double)b0);
            float f21 = (float)((double)((l + 1) * 2) * Math.PI / (double)b0);
            float f22 = (float)Math.cos((double)f20) * f1;
            float f23 = (float)Math.sin((double)f20) * f1;
            float f24 = (float)Math.cos((double)f21) * f1;
            float f25 = (float)Math.sin((double)f21) * f1;
            var1.vertex(var0, f22, 0.0F, f23).color(var3);
            var1.vertex(var0, f24, 0.0F, f25).color(var3);
            var1.vertex(var0, f24, 0.06F, f25).color(var3);
            var1.vertex(var0, f22, 0.0F, f23).color(var3);
            var1.vertex(var0, f24, 0.06F, f25).color(var3);
            var1.vertex(var0, f22, 0.06F, f23).color(var3);
            var1.vertex(var0, f22, 0.06F, f23).color(var2);
            var1.vertex(var0, f24, 0.06F, f25).color(var2);
            var1.vertex(var0, f3, f4, f5).color(var2);
        }
    }

    private static void priv_slp(Matrix4f var0, VertexConsumer var1, float var2, int var3, int var4) {
        float[][] afloat = new float[][]{
            {var2 * 0.22F, 0.05F, 0.05F, 0.08F},
            {var2 * 0.29F, 0.14F, 0.0F, 0.065F},
            {var2 * 0.36F, 0.24F, -0.09F, 0.045F},
            {var2 * 0.44F, 0.32F, -0.22F, 0.005F}
        };

        for (int i = 0; i < afloat.length - 1; i++) {
            float[] afloat1 = afloat[i];
            float[] afloat2 = afloat[i + 1];
            int j = priv_ilp(var3, var4, (float)i / 3.0F);
            int k = priv_ilp(var3, var4, (float)(i + 1) / 3.0F);
            byte b0 = 12;

            for (int l = 0; l < b0; l++) {
                float f = (float)((double)(l * 2) * Math.PI / (double)b0);
                float f1 = (float)((double)((l + 1) * 2) * Math.PI / (double)b0);
                float f2 = (float)Math.cos((double)f) * afloat1[3];
                float f3 = (float)Math.sin((double)f) * afloat1[3];
                float f4 = (float)Math.cos((double)f1) * afloat1[3];
                float f5 = (float)Math.sin((double)f1) * afloat1[3];
                float f6 = (float)Math.cos((double)f) * afloat2[3];
                float f7 = (float)Math.sin((double)f) * afloat2[3];
                float f8 = (float)Math.cos((double)f1) * afloat2[3];
                float f9 = (float)Math.sin((double)f1) * afloat2[3];
                var1.vertex(var0, afloat1[0] + f2, afloat1[1] + f3, afloat1[2]).color(j);
                var1.vertex(var0, afloat1[0] + f4, afloat1[1] + f5, afloat1[2]).color(j);
                var1.vertex(var0, afloat2[0] + f8, afloat2[1] + f9, afloat2[2]).color(k);
                var1.vertex(var0, afloat1[0] + f2, afloat1[1] + f3, afloat1[2]).color(j);
                var1.vertex(var0, afloat2[0] + f8, afloat2[1] + f9, afloat2[2]).color(k);
                var1.vertex(var0, afloat2[0] + f6, afloat2[1] + f7, afloat2[2]).color(k);
            }
        }
    }

    private static int priv_ilp(int var0, int var1, float var2) {
        var2 = MathHelper.clamp(var2, 0.0F, 1.0F);
        int i = var0 >> 24 & 0xFF;
        int j = var0 >> 16 & 0xFF;
        int k = var0 >> 8 & 0xFF;
        int l = var0 & 0xFF;
        int i1 = var1 >> 24 & 0xFF;
        int j1 = var1 >> 16 & 0xFF;
        int k1 = var1 >> 8 & 0xFF;
        int l1 = var1 & 0xFF;
        int i2 = (int)((float)i + (float)(i1 - i) * var2);
        int j2 = (int)((float)j + (float)(j1 - j) * var2);
        int k2 = (int)((float)k + (float)(k1 - k) * var2);
        int l2 = (int)((float)l + (float)(l1 - l) * var2);
        return i2 << 24 | j2 << 16 | k2 << 8 | l2;
    }

    private static void priv_rlp(
        Matrix4f var0,
        VertexConsumer var1,
        VertexConsumer var2,
        int var3,
        int var4,
        boolean var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        boolean var11,
        float var12,
        boolean var13
    ) {
        short short1 = 128;
        int i = MathHelper.clamp(Math.round(var9 * 255.0F), 0, 255);
        float f = var12 * var10 * 2.0F;
        int j = var5 ? ColorUtil.getGlobalRainbow(var6, 0L) : ColorUtil.interpolateColor(var3, var4, 0.35F);
        int k = i << 24 | j & 16777215;
        float f1 = var7 + 0.032F;

        for (int l = 0; l < short1; l++) {
            float f2 = (float)l / (float)short1;
            float f3 = (float)(l + 1) / (float)short1;
            float f4 = f2 * (float) (Math.PI * 2);
            float f5 = f3 * (float) (Math.PI * 2);
            float f6 = MathHelper.cos((double)f4);
            float f7 = MathHelper.sin((double)f4);
            float f8 = MathHelper.cos((double)f5);
            float f9 = MathHelper.sin((double)f5);
            float f10 = f6 * var7;
            float f11 = f7 * var7;
            float f12 = f8 * var7;
            float f13 = f9 * var7;
            int i1;
            int j1;
            if (var5) {
                float f14 = (f2 + var12 * var6 * 0.35F) % 1.0F;
                float f15 = (f3 + var12 * var6 * 0.35F) % 1.0F;
                i1 = Color.HSBtoRGB(f14, 0.78F, 1.0F);
                j1 = Color.HSBtoRGB(f15, 0.78F, 1.0F);
            } else {
                float f20 = 0.5F + 0.5F * MathHelper.sin((double)(f4 + f));
                float f21 = 0.5F + 0.5F * MathHelper.sin((double)(f5 + f));
                i1 = ColorUtil.multDark(ColorUtil.interpolateColor(var3, var4, f20), 0.88F);
                j1 = ColorUtil.multDark(ColorUtil.interpolateColor(var3, var4, f21), 0.88F);
            }

            int l2 = i << 24 | i1 & 16777215;
            int i3 = i << 24 | j1 & 16777215;
            var1.vertex(var0, 0.0F, var8, 0.0F).color(k);
            var1.vertex(var0, f10, 0.0F, f11).color(l2);
            var1.vertex(var0, f12, 0.0F, f13).color(i3);
            if (var13 && var11) {
                float f16 = f6 * f1;
                float f17 = f7 * f1;
                float f18 = f8 * f1;
                float f19 = f9 * f1;
                int k1 = MathHelper.clamp(Math.round((float)i * 0.45F), 0, 255);
                int l1 = k1 << 24 | i1 & 16777215;
                int i2 = k1 << 24 | j1 & 16777215;
                int j2 = i1 & 16777215;
                int k2 = j1 & 16777215;
                var2.vertex(var0, f10, 0.0F, f11).color(l1);
                var2.vertex(var0, f16, -0.008F, f17).color(j2);
                var2.vertex(var0, f18, -0.008F, f19).color(k2);
                var2.vertex(var0, f10, 0.0F, f11).color(l1);
                var2.vertex(var0, f18, -0.008F, f19).color(k2);
                var2.vertex(var0, f12, 0.0F, f13).color(i2);
            }
        }
    }

    private static void priv_zlp(Matrix4f var0, VertexConsumer var1, int var2, int var3) {
        priv_slp(var0, var1, 1.0F, var2, var3);
        priv_slp(var0, var1, -1.0F, var2, var3);
    }

    private static void priv_xlp(Matrix4f var0, VertexConsumer var1, int var2, int var3, boolean var4) {
        byte b0 = 72;
        float f = 0.55F;
        float f1 = 0.35F;
        float f2 = 0.38F;
        float f3 = 0.08F;
        int i = ColorUtil.multDark(var2, 0.58F);

        for (int j = 0; j < b0; j++) {
            float f4 = (float)((double)(j * 2) * Math.PI / (double)b0);
            float f5 = (float)((double)((j + 1) * 2) * Math.PI / (double)b0);
            float f6 = (float)Math.cos((double)f4);
            float f7 = (float)Math.sin((double)f4);
            float f8 = (float)Math.cos((double)f5);
            float f9 = (float)Math.sin((double)f5);
            float f10 = f6 * f;
            float f11 = f7 * f;
            float f12 = f8 * f;
            float f13 = f9 * f;
            var1.vertex(var0, 0.0F, 0.0F, 0.0F).color(var2);
            var1.vertex(var0, f10, 0.0F, f11).color(var2);
            var1.vertex(var0, f12, 0.0F, f13).color(var2);
            if (var4) {
                var1.vertex(var0, 0.0F, -0.003F, 0.0F).color(i);
                var1.vertex(var0, f12, -0.003F, f13).color(i);
                var1.vertex(var0, f10, -0.003F, f11).color(i);
                float f14 = f6 * (f + 0.01F);
                float f15 = f7 * (f + 0.01F);
                float f16 = f8 * (f + 0.01F);
                float f17 = f9 * (f + 0.01F);
                int k = var2 & 16777215;
                var1.vertex(var0, f10, 5.0E-4F, f11).color(var2);
                var1.vertex(var0, f14, 5.0E-4F, f15).color(k);
                var1.vertex(var0, f16, 5.0E-4F, f17).color(k);
                var1.vertex(var0, f10, 5.0E-4F, f11).color(var2);
                var1.vertex(var0, f16, 5.0E-4F, f17).color(k);
                var1.vertex(var0, f12, 5.0E-4F, f13).color(var2);
            }
        }

        for (int l = 0; l < b0; l++) {
            float f18 = (float)((double)(l * 2) * Math.PI / (double)b0);
            float f19 = (float)((double)((l + 1) * 2) * Math.PI / (double)b0);
            float f20 = (float)Math.cos((double)f18) * f1;
            float f21 = (float)Math.sin((double)f18) * f1;
            float f22 = (float)Math.cos((double)f19) * f1;
            float f23 = (float)Math.sin((double)f19) * f1;
            var1.vertex(var0, f20, 0.0F, f21).color(var3);
            var1.vertex(var0, f22, 0.0F, f23).color(var3);
            var1.vertex(var0, f22, f3, f23).color(var3);
            var1.vertex(var0, f20, 0.0F, f21).color(var3);
            var1.vertex(var0, f22, f3, f23).color(var3);
            var1.vertex(var0, f20, f3, f21).color(var3);
            var1.vertex(var0, f20, f3, f21).color(var2);
            var1.vertex(var0, f22, f3, f23).color(var2);
            var1.vertex(var0, f22, f2, f23).color(var2);
            var1.vertex(var0, f20, f3, f21).color(var2);
            var1.vertex(var0, f22, f2, f23).color(var2);
            var1.vertex(var0, f20, f2, f21).color(var2);
            var1.vertex(var0, 0.0F, f2, 0.0F).color(var2);
            var1.vertex(var0, f20, f2, f21).color(var2);
            var1.vertex(var0, f22, f2, f23).color(var2);
        }
    }

    public static void clearSmoothed() {
        MAP.clear();
        MAP_2.clear();
        longValue = 0L;
    }
}

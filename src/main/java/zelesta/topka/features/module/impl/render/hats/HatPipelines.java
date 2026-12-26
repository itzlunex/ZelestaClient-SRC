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
    private static long lastTime = 0L;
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

    public static void render(RenderEvent renderEvent, Hats hats) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.world != null && hats.isEnabled() && !Emotes.isPlaying()) {
            Camera camera = client.gameRenderer.getCamera();
            Vec3d cameraPos = camera.getCameraPos();
            float tickDelta = renderEvent.getTickDelta();
            long now = System.nanoTime();
            float clamped = lastTime == 0L ? 0.016F : MathHelper.clamp((float)(now - lastTime) / 1.0E9F, 0.001F, 0.08F);
            lastTime = now;
            float f2 = 1.0F - (float)Math.exp((double)(-18.0F * clamped));
            float f3 = (float)(System.currentTimeMillis() % 1000000L) / 1000.0F;
            List<AbstractClientPlayerEntity> players = client.world.getPlayers();
            Immediate consumers = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR);
            Immediate consumers2 = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR_2);
            Immediate consumers3 = VertexConsumerProvider.immediate(BUFFER_ALLOCATOR_3);
            Object buffer = hats.isTextured()
                ? new HatPatternConsumer(consumers.getBuffer(ShaderEspModelRenderer.UNTEXTURED_LAYER), hats.patternCode())
                : consumers.getBuffer(HAT_TRIANGLES_LAYER);
            VertexConsumer buffer2 = consumers3.getBuffer(HAT_SOLID_LAYER);
            VertexConsumer buffer3 = consumers2.getBuffer(HAT_LINES_LAYER);
            int primaryColor = hats.getPrimaryColor();
            int secondaryColor = hats.getSecondaryColor();
            float scale = hats.scale.getValue();
            float heightOffset = hats.heightOffset.getValue();
            boolean flag = !hats.isTextured();
            String mode = hats.mode.getValue();

            for (AbstractClientPlayerEntity player : players) {
                if (hats.appliesTo(player)) {
                    double deltaX = MathHelper.lerp((double)tickDelta, player.lastRenderX, player.getX())
                        - cameraPos.x;
                    double d1 = Speed.tpAuraRenderY(
                            player,
                            MathHelper.lerp((double)tickDelta, player.lastRenderY, player.getY())
                        )
                        - cameraPos.y;
                    double deltaZ = MathHelper.lerp((double)tickDelta, player.lastRenderZ, player.getZ())
                        - cameraPos.z;
                    float headYaw = MathHelper.lerpAngleDegrees(tickDelta, player.lastHeadYaw, player.headYaw);
                    float pitch = player.getPitch(tickDelta);
                    Float f8 = MAP.get(player.getId());
                    Float f9 = MAP_2.get(player.getId());
                    float headYaw2;
                    if (f8 != null && !Float.isNaN(f8) && !(Math.abs(MathHelper.wrapDegrees(headYaw - f8)) > 90.0F)) {
                        headYaw2 = MathHelper.lerpAngleDegrees(f2, f8, headYaw);
                    } else {
                        headYaw2 = headYaw;
                    }

                    float pitch2;
                    if (f9 != null && !Float.isNaN(f9) && !(Math.abs(pitch - f9) > 60.0F)) {
                        pitch2 = MathHelper.lerp(f2, f9, pitch);
                    } else {
                        pitch2 = pitch;
                    }

                    MAP.put(player.getId(), headYaw2);
                    MAP_2.put(player.getId(), pitch2);
                    float leaningPitch = player.getLeaningPitch(tickDelta);
                    boolean flag1 = mode.equals("China");
                    float pitch3 = flag1 && !hats.chinaFollowPitch.getValue() ? 0.0F : pitch2;
                    MatrixStack matrixStack = renderEvent.getMatrixStack();
                    matrixStack.push();
                    if (!player.isGliding() && !(leaningPitch > 0.0F)) {
                        matrixStack.translate(deltaX, d1 + (double)player.getEyeHeight(player.getPose()) - 0.22, deltaZ);
                        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-headYaw2));
                        matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch3));
                    } else {
                        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, player.lastBodyYaw, player.bodyYaw);
                        matrixStack.translate(deltaX, d1, deltaZ);
                        Wings.applyBodyRotation(matrixStack, player, bodyYaw, tickDelta);
                        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
                        matrixStack.translate(0.0, (double)player.getEyeHeight(EntityPose.STANDING) - 0.22, 0.0);
                        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-MathHelper.wrapDegrees(headYaw2 - bodyYaw)));
                        float pitch4 = player.isGliding()
                            ? -45.0F
                            : MathHelper.lerp(leaningPitch, pitch3, player.isTouchingWater() ? -45.0F : pitch3);
                        matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch4));
                    }

                    matrixStack.translate(0.0, 0.44 + (double)heightOffset, 0.0);
                    matrixStack.scale(scale, scale, scale);
                    Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
                    HatMesh hatMesh = new HatMesh((VertexConsumer)buffer, buffer3, positionMatrix);
                    switch (mode) {
                        case "China":
                            float chinaOpacity = hats.chinaOpacity.getValue();
                            boolean flag2 = !hats.isTextured() && chinaOpacity >= 0.99F;
                            drawChinaHat(
                                positionMatrix,
                                (VertexConsumer)(flag2 ? buffer2 : buffer),
                                (VertexConsumer)buffer,
                                primaryColor,
                                hats.getChinaSecondaryColor(),
                                hats.colorMode.is("Rainbow"),
                                hats.rainbowSpeed.getValue(),
                                hats.chinaRadius.getValue(),
                                hats.chinaHeight.getValue(),
                                chinaOpacity,
                                hats.chinaSpin.getValue(),
                                hats.chinaRimGlow.getValue(),
                                f3,
                                flag
                            );
                            break;
                        case "Crown":
                            HaloRenderer.render(hatMesh, primaryColor, secondaryColor);
                            break;
                        case "Horns":
                            drawHorns(positionMatrix, (VertexConsumer)buffer, primaryColor, secondaryColor);
                            break;
                        case "Ears":
                            HatRenderer.render(
                                hatMesh.with(positionMatrix, buffer2), CatColor.byLabel(hats.catColor.getValue()), f3, player
                            );
                            break;
                        case "TopHat":
                            drawTopHat(positionMatrix, (VertexConsumer)buffer, primaryColor, secondaryColor, flag);
                            break;
                        case "Witch":
                            drawWitchHat(positionMatrix, (VertexConsumer)buffer, primaryColor, secondaryColor, flag);
                    }

                    matrixStack.pop();
                }
            }

            consumers3.draw();
            consumers.draw();
            consumers2.draw();
        }
    }

    private static void drawWitchHat(Matrix4f positionMatrix, VertexConsumer buffer, int color, int secondaryColor, boolean var4) {
        byte b0 = 72;
        float f = 0.68F;
        float f1 = 0.34F;
        float f2 = 0.36F;
        float f3 = 0.0F;
        float f4 = 0.48F;
        float f5 = -0.16F;
        int i = ColorUtil.multDark(color, 0.58F);

        for (int j = 0; j < b0; j++) {
            float f6 = (float)((double)(j * 2) * Math.PI / (double)b0);
            float f7 = (float)((double)((j + 1) * 2) * Math.PI / (double)b0);
            float cos = (float)Math.cos((double)f6);
            float sin = (float)Math.sin((double)f6);
            float cos2 = (float)Math.cos((double)f7);
            float sin2 = (float)Math.sin((double)f7);
            float f12 = cos * f;
            float f13 = sin * f;
            float f14 = cos2 * f;
            float f15 = sin2 * f;
            buffer.vertex(positionMatrix, 0.0F, 0.0F, 0.0F).color(color);
            buffer.vertex(positionMatrix, f12, 0.0F, f13).color(color);
            buffer.vertex(positionMatrix, f14, 0.0F, f15).color(color);
            if (var4) {
                buffer.vertex(positionMatrix, 0.0F, -0.003F, 0.0F).color(i);
                buffer.vertex(positionMatrix, f14, -0.003F, f15).color(i);
                buffer.vertex(positionMatrix, f12, -0.003F, f13).color(i);
                float f16 = cos * (f + 0.01F);
                float f17 = sin * (f + 0.01F);
                float f18 = cos2 * (f + 0.01F);
                float f19 = sin2 * (f + 0.01F);
                int k = color & 16777215;
                buffer.vertex(positionMatrix, f12, 5.0E-4F, f13).color(color);
                buffer.vertex(positionMatrix, f16, 5.0E-4F, f17).color(k);
                buffer.vertex(positionMatrix, f18, 5.0E-4F, f19).color(k);
                buffer.vertex(positionMatrix, f12, 5.0E-4F, f13).color(color);
                buffer.vertex(positionMatrix, f18, 5.0E-4F, f19).color(k);
                buffer.vertex(positionMatrix, f14, 5.0E-4F, f15).color(color);
            }
        }

        for (int l = 0; l < b0; l++) {
            float f20 = (float)((double)(l * 2) * Math.PI / (double)b0);
            float f21 = (float)((double)((l + 1) * 2) * Math.PI / (double)b0);
            float f22 = (float)Math.cos((double)f20) * f1;
            float f23 = (float)Math.sin((double)f20) * f1;
            float f24 = (float)Math.cos((double)f21) * f1;
            float f25 = (float)Math.sin((double)f21) * f1;
            buffer.vertex(positionMatrix, f22, 0.0F, f23).color(secondaryColor);
            buffer.vertex(positionMatrix, f24, 0.0F, f25).color(secondaryColor);
            buffer.vertex(positionMatrix, f24, 0.06F, f25).color(secondaryColor);
            buffer.vertex(positionMatrix, f22, 0.0F, f23).color(secondaryColor);
            buffer.vertex(positionMatrix, f24, 0.06F, f25).color(secondaryColor);
            buffer.vertex(positionMatrix, f22, 0.06F, f23).color(secondaryColor);
            buffer.vertex(positionMatrix, f22, 0.06F, f23).color(color);
            buffer.vertex(positionMatrix, f24, 0.06F, f25).color(color);
            buffer.vertex(positionMatrix, f3, f4, f5).color(color);
        }
    }

    private static void drawHorn(Matrix4f positionMatrix, VertexConsumer buffer, float var2, int primaryColor, int secondaryColor) {
        float[][] afloat = new float[][]{
            {var2 * 0.22F, 0.05F, 0.05F, 0.08F},
            {var2 * 0.29F, 0.14F, 0.0F, 0.065F},
            {var2 * 0.36F, 0.24F, -0.09F, 0.045F},
            {var2 * 0.44F, 0.32F, -0.22F, 0.005F}
        };

        for (int i = 0; i < afloat.length - 1; i++) {
            float[] afloat1 = afloat[i];
            float[] afloat2 = afloat[i + 1];
            int j = lerpColor(primaryColor, secondaryColor, (float)i / 3.0F);
            int k = lerpColor(primaryColor, secondaryColor, (float)(i + 1) / 3.0F);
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
                buffer.vertex(positionMatrix, afloat1[0] + f2, afloat1[1] + f3, afloat1[2]).color(j);
                buffer.vertex(positionMatrix, afloat1[0] + f4, afloat1[1] + f5, afloat1[2]).color(j);
                buffer.vertex(positionMatrix, afloat2[0] + f8, afloat2[1] + f9, afloat2[2]).color(k);
                buffer.vertex(positionMatrix, afloat1[0] + f2, afloat1[1] + f3, afloat1[2]).color(j);
                buffer.vertex(positionMatrix, afloat2[0] + f8, afloat2[1] + f9, afloat2[2]).color(k);
                buffer.vertex(positionMatrix, afloat2[0] + f6, afloat2[1] + f7, afloat2[2]).color(k);
            }
        }
    }

    private static int lerpColor(int primaryColor, int secondaryColor, float var2) {
        var2 = MathHelper.clamp(var2, 0.0F, 1.0F);
        int i = primaryColor >> 24 & 0xFF;
        int j = primaryColor >> 16 & 0xFF;
        int k = primaryColor >> 8 & 0xFF;
        int l = primaryColor & 0xFF;
        int i1 = secondaryColor >> 24 & 0xFF;
        int j1 = secondaryColor >> 16 & 0xFF;
        int k1 = secondaryColor >> 8 & 0xFF;
        int l1 = secondaryColor & 0xFF;
        int i2 = (int)((float)i + (float)(i1 - i) * var2);
        int j2 = (int)((float)j + (float)(j1 - j) * var2);
        int k2 = (int)((float)k + (float)(k1 - k) * var2);
        int l2 = (int)((float)l + (float)(l1 - l) * var2);
        return i2 << 24 | j2 << 16 | k2 << 8 | l2;
    }

    private static void drawChinaHat(
        Matrix4f positionMatrix,
        VertexConsumer buffer,
        VertexConsumer buffer2,
        int from,
        int to,
        boolean var5,
        float rainbowSpeed,
        float chinaRadius,
        float chinaHeight,
        float chinaOpacity,
        float chinaSpin,
        boolean chinaRimGlow,
        float var12,
        boolean var13
    ) {
        short short1 = 128;
        int clamped = MathHelper.clamp(Math.round(chinaOpacity * 255.0F), 0, 255);
        float f = var12 * chinaSpin * 2.0F;
        int j = var5 ? ColorUtil.getGlobalRainbow(rainbowSpeed, 0L) : ColorUtil.interpolateColor(from, to, 0.35F);
        int k = clamped << 24 | j & 16777215;
        float f1 = chinaRadius + 0.032F;

        for (int l = 0; l < short1; l++) {
            float f2 = (float)l / (float)short1;
            float f3 = (float)(l + 1) / (float)short1;
            float f4 = f2 * (float) (Math.PI * 2);
            float f5 = f3 * (float) (Math.PI * 2);
            float cos = MathHelper.cos((double)f4);
            float sin = MathHelper.sin((double)f4);
            float cos2 = MathHelper.cos((double)f5);
            float sin2 = MathHelper.sin((double)f5);
            float f10 = cos * chinaRadius;
            float f11 = sin * chinaRadius;
            float f12 = cos2 * chinaRadius;
            float f13 = sin2 * chinaRadius;
            int i1;
            int j1;
            if (var5) {
                float f14 = (f2 + var12 * rainbowSpeed * 0.35F) % 1.0F;
                float f15 = (f3 + var12 * rainbowSpeed * 0.35F) % 1.0F;
                i1 = Color.HSBtoRGB(f14, 0.78F, 1.0F);
                j1 = Color.HSBtoRGB(f15, 0.78F, 1.0F);
            } else {
                float progress = 0.5F + 0.5F * MathHelper.sin((double)(f4 + f));
                float progress2 = 0.5F + 0.5F * MathHelper.sin((double)(f5 + f));
                i1 = ColorUtil.multDark(ColorUtil.interpolateColor(from, to, progress), 0.88F);
                j1 = ColorUtil.multDark(ColorUtil.interpolateColor(from, to, progress2), 0.88F);
            }

            int l2 = clamped << 24 | i1 & 16777215;
            int i3 = clamped << 24 | j1 & 16777215;
            buffer.vertex(positionMatrix, 0.0F, chinaHeight, 0.0F).color(k);
            buffer.vertex(positionMatrix, f10, 0.0F, f11).color(l2);
            buffer.vertex(positionMatrix, f12, 0.0F, f13).color(i3);
            if (var13 && chinaRimGlow) {
                float f16 = cos * f1;
                float f17 = sin * f1;
                float f18 = cos2 * f1;
                float f19 = sin2 * f1;
                int clamped2 = MathHelper.clamp(Math.round((float)clamped * 0.45F), 0, 255);
                int l1 = clamped2 << 24 | i1 & 16777215;
                int i2 = clamped2 << 24 | j1 & 16777215;
                int j2 = i1 & 16777215;
                int k2 = j1 & 16777215;
                buffer2.vertex(positionMatrix, f10, 0.0F, f11).color(l1);
                buffer2.vertex(positionMatrix, f16, -0.008F, f17).color(j2);
                buffer2.vertex(positionMatrix, f18, -0.008F, f19).color(k2);
                buffer2.vertex(positionMatrix, f10, 0.0F, f11).color(l1);
                buffer2.vertex(positionMatrix, f18, -0.008F, f19).color(k2);
                buffer2.vertex(positionMatrix, f12, 0.0F, f13).color(i2);
            }
        }
    }

    private static void drawHorns(Matrix4f positionMatrix, VertexConsumer buffer, int primaryColor, int secondaryColor) {
        drawHorn(positionMatrix, buffer, 1.0F, primaryColor, secondaryColor);
        drawHorn(positionMatrix, buffer, -1.0F, primaryColor, secondaryColor);
    }

    private static void drawTopHat(Matrix4f positionMatrix, VertexConsumer buffer, int color, int secondaryColor, boolean var4) {
        byte b0 = 72;
        float f = 0.55F;
        float f1 = 0.35F;
        float f2 = 0.38F;
        float f3 = 0.08F;
        int i = ColorUtil.multDark(color, 0.58F);

        for (int j = 0; j < b0; j++) {
            float f4 = (float)((double)(j * 2) * Math.PI / (double)b0);
            float f5 = (float)((double)((j + 1) * 2) * Math.PI / (double)b0);
            float cos = (float)Math.cos((double)f4);
            float sin = (float)Math.sin((double)f4);
            float cos2 = (float)Math.cos((double)f5);
            float sin2 = (float)Math.sin((double)f5);
            float f10 = cos * f;
            float f11 = sin * f;
            float f12 = cos2 * f;
            float f13 = sin2 * f;
            buffer.vertex(positionMatrix, 0.0F, 0.0F, 0.0F).color(color);
            buffer.vertex(positionMatrix, f10, 0.0F, f11).color(color);
            buffer.vertex(positionMatrix, f12, 0.0F, f13).color(color);
            if (var4) {
                buffer.vertex(positionMatrix, 0.0F, -0.003F, 0.0F).color(i);
                buffer.vertex(positionMatrix, f12, -0.003F, f13).color(i);
                buffer.vertex(positionMatrix, f10, -0.003F, f11).color(i);
                float f14 = cos * (f + 0.01F);
                float f15 = sin * (f + 0.01F);
                float f16 = cos2 * (f + 0.01F);
                float f17 = sin2 * (f + 0.01F);
                int k = color & 16777215;
                buffer.vertex(positionMatrix, f10, 5.0E-4F, f11).color(color);
                buffer.vertex(positionMatrix, f14, 5.0E-4F, f15).color(k);
                buffer.vertex(positionMatrix, f16, 5.0E-4F, f17).color(k);
                buffer.vertex(positionMatrix, f10, 5.0E-4F, f11).color(color);
                buffer.vertex(positionMatrix, f16, 5.0E-4F, f17).color(k);
                buffer.vertex(positionMatrix, f12, 5.0E-4F, f13).color(color);
            }
        }

        for (int l = 0; l < b0; l++) {
            float f18 = (float)((double)(l * 2) * Math.PI / (double)b0);
            float f19 = (float)((double)((l + 1) * 2) * Math.PI / (double)b0);
            float f20 = (float)Math.cos((double)f18) * f1;
            float f21 = (float)Math.sin((double)f18) * f1;
            float f22 = (float)Math.cos((double)f19) * f1;
            float f23 = (float)Math.sin((double)f19) * f1;
            buffer.vertex(positionMatrix, f20, 0.0F, f21).color(secondaryColor);
            buffer.vertex(positionMatrix, f22, 0.0F, f23).color(secondaryColor);
            buffer.vertex(positionMatrix, f22, f3, f23).color(secondaryColor);
            buffer.vertex(positionMatrix, f20, 0.0F, f21).color(secondaryColor);
            buffer.vertex(positionMatrix, f22, f3, f23).color(secondaryColor);
            buffer.vertex(positionMatrix, f20, f3, f21).color(secondaryColor);
            buffer.vertex(positionMatrix, f20, f3, f21).color(color);
            buffer.vertex(positionMatrix, f22, f3, f23).color(color);
            buffer.vertex(positionMatrix, f22, f2, f23).color(color);
            buffer.vertex(positionMatrix, f20, f3, f21).color(color);
            buffer.vertex(positionMatrix, f22, f2, f23).color(color);
            buffer.vertex(positionMatrix, f20, f2, f21).color(color);
            buffer.vertex(positionMatrix, 0.0F, f2, 0.0F).color(color);
            buffer.vertex(positionMatrix, f20, f2, f21).color(color);
            buffer.vertex(positionMatrix, f22, f2, f23).color(color);
        }
    }

    public static void clearSmoothed() {
        MAP.clear();
        MAP_2.clear();
        lastTime = 0L;
    }
}

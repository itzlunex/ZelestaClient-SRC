package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.movement.Speed;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.theme.GlassTheme;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Wings",
    desc = "Animated back wings",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Wings extends Module {
    public final ModeSetting type = new ModeSetting(this, "Wings", "Wings 1", "Dragon", "Butterfly", "Phoenix", "Crystal", "Mechanical", "Fairy", "Demon");
    public final BooleanSetting self = new BooleanSetting(this, "On self", true);
    public final BooleanSetting players = new BooleanSetting(this, "On players", false);
    public final ModeSetting colorMode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom");
    public final ColorSetting wingColor = new ColorSetting(this, "Wing color", -10040065).setVisible(() -> this.colorMode.is("Custom"));
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.colorMode.is("Rainbow"));
    public final NumberSetting opacity = new NumberSetting(this, "Opacity", 0.9F, 0.2F, 1.0F, 0.05F);
    public final NumberSetting size = new NumberSetting(this, "Size", 1.0F, 0.3F, 2.5F, 0.05F);
    public final BooleanSetting flapping = new BooleanSetting(this, "Flapping", true);
    public final NumberSetting flapStrength = new NumberSetting(this, "Flap strength", 30.0F, 5.0F, 60.0F, 1.0F).setVisible(() -> this.flapping.getValue());
    public final NumberSetting flapSpeed = new NumberSetting(this, "Flap speed", 3.0F, 0.5F, 8.0F, 0.5F).setVisible(() -> this.flapping.getValue());
    public final NumberSetting heightOffset = new NumberSetting(this, "Height", 0.0F, -0.5F, 0.5F, 0.01F);
    public final NumberSetting depthOffset = new NumberSetting(this, "Depth", 0.0F, -0.3F, 0.5F, 0.01F);
    public final BooleanSetting throughWalls = new BooleanSetting(this, "Through walls", false);
    private static final float FLOAT_VALUE_156 = 8.0F;
    private static final int INT_VALUE_197 = 220;
    private static final Wings.Inner_if[] INNER_IFS = new Wings.Inner_if[]{
        new Wings.Inner_if(0.08F, 0.1F, 0.88F),
        new Wings.Inner_if(0.28F, 0.34F, 0.78F),
        new Wings.Inner_if(0.56F, 0.82F, 0.62F),
        new Wings.Inner_if(0.86F, 0.3F, 0.52F),
        new Wings.Inner_if(1.14F, 0.46F, 0.4F),
        new Wings.Inner_if(1.24F, 0.04F, 0.3F),
        new Wings.Inner_if(1.02F, -0.18F, 0.28F),
        new Wings.Inner_if(1.18F, -0.64F, 0.22F),
        new Wings.Inner_if(0.86F, -0.46F, 0.2F),
        new Wings.Inner_if(0.8F, -0.98F, 0.14F),
        new Wings.Inner_if(0.54F, -0.74F, 0.16F),
        new Wings.Inner_if(0.3F, -1.16F, 0.12F),
        new Wings.Inner_if(0.1F, -0.54F, 0.18F)
    };
    private static final Wings.Inner_if[] INNER_IFS_2 = new Wings.Inner_if[]{
        new Wings.Inner_if(0.1F, 0.12F, 0.9F),
        new Wings.Inner_if(0.22F, 0.4F, 0.8F),
        new Wings.Inner_if(0.48F, 0.72F, 0.65F),
        new Wings.Inner_if(0.8F, 0.6F, 0.55F),
        new Wings.Inner_if(1.1F, 0.7F, 0.42F),
        new Wings.Inner_if(1.3F, 0.3F, 0.35F),
        new Wings.Inner_if(1.2F, -0.1F, 0.3F),
        new Wings.Inner_if(1.05F, -0.5F, 0.25F),
        new Wings.Inner_if(0.7F, -0.35F, 0.22F),
        new Wings.Inner_if(0.5F, -0.7F, 0.18F),
        new Wings.Inner_if(0.2F, -0.5F, 0.15F),
        new Wings.Inner_if(0.05F, -0.3F, 0.2F)
    };
    private static final Wings.Inner_if[] INNER_IFS_3 = new Wings.Inner_if[]{
        new Wings.Inner_if(0.12F, 0.15F, 0.92F),
        new Wings.Inner_if(0.3F, 0.5F, 0.85F),
        new Wings.Inner_if(0.5F, 0.9F, 0.7F),
        new Wings.Inner_if(0.7F, 0.8F, 0.6F),
        new Wings.Inner_if(0.85F, 0.55F, 0.5F),
        new Wings.Inner_if(0.75F, 0.2F, 0.45F),
        new Wings.Inner_if(0.55F, -0.15F, 0.4F),
        new Wings.Inner_if(0.4F, -0.6F, 0.3F),
        new Wings.Inner_if(0.25F, -0.85F, 0.2F),
        new Wings.Inner_if(0.12F, -0.65F, 0.25F),
        new Wings.Inner_if(0.06F, -0.35F, 0.3F)
    };
    private static final Wings.Inner_if[] INNER_IFS_4 = new Wings.Inner_if[]{
        new Wings.Inner_if(0.1F, 0.14F, 0.9F),
        new Wings.Inner_if(0.25F, 0.45F, 0.82F),
        new Wings.Inner_if(0.52F, 0.78F, 0.68F),
        new Wings.Inner_if(0.82F, 0.5F, 0.55F),
        new Wings.Inner_if(1.15F, 0.55F, 0.42F),
        new Wings.Inner_if(1.28F, 0.15F, 0.32F),
        new Wings.Inner_if(1.2F, -0.25F, 0.28F),
        new Wings.Inner_if(1.1F, -0.55F, 0.24F),
        new Wings.Inner_if(1.25F, -0.85F, 0.18F),
        new Wings.Inner_if(0.9F, -0.65F, 0.16F),
        new Wings.Inner_if(0.6F, -0.9F, 0.14F),
        new Wings.Inner_if(0.3F, -0.7F, 0.12F),
        new Wings.Inner_if(0.08F, -0.4F, 0.16F)
    };
    private static final Wings.Inner_if[] INNER_IFS_5 = new Wings.Inner_if[]{
        new Wings.Inner_if(0.15F, 0.1F, 0.85F),
        new Wings.Inner_if(0.4F, 0.35F, 0.75F),
        new Wings.Inner_if(0.7F, 0.6F, 0.6F),
        new Wings.Inner_if(1.0F, 0.4F, 0.5F),
        new Wings.Inner_if(0.85F, 0.1F, 0.45F),
        new Wings.Inner_if(1.1F, -0.15F, 0.35F),
        new Wings.Inner_if(0.9F, -0.45F, 0.3F),
        new Wings.Inner_if(0.65F, -0.3F, 0.25F),
        new Wings.Inner_if(0.45F, -0.6F, 0.2F),
        new Wings.Inner_if(0.2F, -0.4F, 0.22F),
        new Wings.Inner_if(0.08F, -0.15F, 0.3F)
    };
    private static final Wings.Inner_if[] INNER_IFS_6 = new Wings.Inner_if[]{
        new Wings.Inner_if(0.08F, 0.08F, 0.9F),
        new Wings.Inner_if(0.2F, 0.25F, 0.82F),
        new Wings.Inner_if(0.45F, 0.4F, 0.7F),
        new Wings.Inner_if(0.7F, 0.35F, 0.58F),
        new Wings.Inner_if(0.95F, 0.25F, 0.48F),
        new Wings.Inner_if(0.9F, 0.0F, 0.4F),
        new Wings.Inner_if(1.1F, -0.15F, 0.32F),
        new Wings.Inner_if(0.8F, -0.3F, 0.28F),
        new Wings.Inner_if(0.55F, -0.2F, 0.25F),
        new Wings.Inner_if(0.4F, -0.45F, 0.2F),
        new Wings.Inner_if(0.15F, -0.3F, 0.22F),
        new Wings.Inner_if(0.05F, -0.1F, 0.28F)
    };
    private static final Wings.Inner_if[] INNER_IFS_7 = new Wings.Inner_if[]{
        new Wings.Inner_if(0.1F, 0.12F, 0.9F),
        new Wings.Inner_if(0.25F, 0.38F, 0.82F),
        new Wings.Inner_if(0.42F, 0.65F, 0.68F),
        new Wings.Inner_if(0.55F, 0.7F, 0.58F),
        new Wings.Inner_if(0.6F, 0.45F, 0.5F),
        new Wings.Inner_if(0.5F, 0.15F, 0.42F),
        new Wings.Inner_if(0.38F, -0.1F, 0.35F),
        new Wings.Inner_if(0.3F, -0.35F, 0.28F),
        new Wings.Inner_if(0.18F, -0.45F, 0.22F),
        new Wings.Inner_if(0.08F, -0.25F, 0.26F)
    };
    private static final Wings.Inner_if[] INNER_IFS_8 = new Wings.Inner_if[]{
        new Wings.Inner_if(0.1F, 0.12F, 0.88F),
        new Wings.Inner_if(0.25F, 0.38F, 0.8F),
        new Wings.Inner_if(0.55F, 0.65F, 0.65F),
        new Wings.Inner_if(0.85F, 0.5F, 0.52F),
        new Wings.Inner_if(1.15F, 0.55F, 0.4F),
        new Wings.Inner_if(1.25F, 0.2F, 0.32F),
        new Wings.Inner_if(1.1F, -0.1F, 0.28F),
        new Wings.Inner_if(1.3F, -0.45F, 0.22F),
        new Wings.Inner_if(1.15F, -0.7F, 0.18F),
        new Wings.Inner_if(0.85F, -0.55F, 0.16F),
        new Wings.Inner_if(0.55F, -0.85F, 0.14F),
        new Wings.Inner_if(0.25F, -0.65F, 0.12F),
        new Wings.Inner_if(0.08F, -0.35F, 0.18F)
    };
    private static final int[] INT_VALUES_6 = new int[]{2, 4, 7, 9, 11};
    private static final int[] INT_VALUES_7 = new int[]{2, 4, 6, 8};
    private static final RenderPipeline RENDER_PIPELINE_45 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "wings_tri"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_46 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "wings_line"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_47 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "wings_strip"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINE_STRIP)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_48 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "wings_tri_no_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_49 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "wings_line_no_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_50 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "wings_strip_no_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINE_STRIP)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_39 = RenderLayer.of(
        "wings_tri", RenderSetup.builder(RENDER_PIPELINE_45).expectedBufferSize(32768).build()
    );
    private static final RenderLayer RENDER_LAYER_40 = RenderLayer.of(
        "wings_line", RenderSetup.builder(RENDER_PIPELINE_46).expectedBufferSize(4096).build()
    );
    private static final RenderLayer RENDER_LAYER_41 = RenderLayer.of(
        "wings_strip", RenderSetup.builder(RENDER_PIPELINE_47).expectedBufferSize(4096).build()
    );
    private static final RenderLayer RENDER_LAYER_42 = RenderLayer.of(
        "wings_tri_no_depth", RenderSetup.builder(RENDER_PIPELINE_48).expectedBufferSize(32768).build()
    );
    private static final RenderLayer RENDER_LAYER_43 = RenderLayer.of(
        "wings_line_no_depth", RenderSetup.builder(RENDER_PIPELINE_49).expectedBufferSize(4096).build()
    );
    private static final RenderLayer RENDER_LAYER_44 = RenderLayer.of(
        "wings_strip_no_depth", RenderSetup.builder(RENDER_PIPELINE_50).expectedBufferSize(4096).build()
    );
    private static final float FLOAT_VALUE_157 = -0.125F;
    private static final float FLOAT_VALUE_158 = 1.501F;
    private static final float FLOAT_VALUE_159 = -0.2F;
    private static final float FLOAT_VALUE_160 = 0.5F;
    private static final float FLOAT_VALUE_161 = -0.12F;
    private static final Wings.Inner_hq INNER_HQ = new Wings.Inner_hq(0.14F, 0.82F, 0.95F, 0.1F, 0.58F, 0.05F, 0.06F, -5.0F, -2.0F, 0.13F);
    private static final Wings.Inner_hq INNER_HQ_2 = new Wings.Inner_hq(0.14F, 0.78F, 0.95F, 0.1F, 0.5F, 0.05F, 0.06F, -5.0F, -2.0F, 0.18F);
    private static final Wings.Inner_hq INNER_HQ_3 = new Wings.Inner_hq(0.1F, 1.0F, 1.0F, 0.18F, 4.5F, 0.06F, 0.02F, -11.0F, -4.0F, 0.12F);
    private final BufferAllocator bufferAllocator48 = new BufferAllocator(65536);

    public static Wings get() {
        return Modules.get(Wings.class);
    }

    public static void applyBodyRotation(MatrixStack matrixStack, PlayerEntity player, float bodyYaw, float tickDelta) {
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - bodyYaw));
        float lerpedPitch = player.getLerpedPitch(tickDelta);
        if (player.isGliding()) {
            float f3 = (float)player.getGlidingTicks() + tickDelta;
            float clamped = MathHelper.clamp(f3 * f3 / 100.0F, 0.0F, 1.0F);
            if (!player.isUsingRiptide()) {
                matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(clamped * (-90.0F - lerpedPitch)));
            }

            Vec3d rotationVec = player.getRotationVec(tickDelta);
            Vec3d velocity = player.getVelocity();
            if (velocity.horizontalLengthSquared() > 1.0E-5 && rotationVec.horizontalLengthSquared() > 1.0E-5) {
                double dot = velocity.getHorizontal().normalize().dotProduct(rotationVec.getHorizontal().normalize());
                double d1 = velocity.x * rotationVec.z - velocity.z * rotationVec.x;
                matrixStack.multiply(RotationAxis.POSITIVE_Y.rotation((float)(Math.signum(d1) * Math.acos(Math.min(1.0, Math.abs(dot))))));
            }
        } else {
            float leaningPitch = player.getLeaningPitch(tickDelta);
            if (leaningPitch > 0.0F) {
                float f2 = player.isTouchingWater() ? -90.0F - lerpedPitch : -90.0F;
                matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.lerp(leaningPitch, 0.0F, f2)));
                if (player.isSwimming()) {
                    matrixStack.translate(0.0F, -1.0F, 0.3F);
                }
            }
        }
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null && (this.self.getValue() || this.players.getValue())) {
            float tickDelta = renderEvent.getTickDelta();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator48);
            if (this.self.getValue() && mc.player.isAlive() && !mc.options.getPerspective().isFirstPerson() && !Emotes.isPlaying()) {
                this.renderWings(consumers, renderEvent.getMatrixStack(), mc.player, tickDelta, cameraPos);
            }

            if (this.players.getValue()) {
                for (PlayerEntity player : mc.world.getPlayers()) {
                    if (player != mc.player
                        && player.isAlive()
                        && !player.isRemoved()
                        && !(mc.player.distanceTo(player) > 32.0F)) {
                        this.renderWings(consumers, renderEvent.getMatrixStack(), player, tickDelta, cameraPos);
                    }
                }
            }

            consumers.draw();
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    private void drawOutline(VertexConsumer buffer, Matrix4f positionMatrix, float var3, Wings.Inner_if[] wingShape, float var5, int var6, int currentColor) {
        for (int i = 0; i < wingShape.length; i++) {
            Wings.Inner_if inner = wingShape[i];
            Wings.Inner_if inner2 = wingShape[(i + 1) % wingShape.length];
            buffer.vertex(positionMatrix, 0.0F, 0.0F, 0.0F).color(var6);
            buffer.vertex(positionMatrix, var3 * inner.x * var5, inner.y * var5, 0.0F).color(this.scaleAlpha(currentColor, inner.alphaMul));
            buffer.vertex(positionMatrix, var3 * inner2.x * var5, inner2.y * var5, 0.0F)
                .color(this.scaleAlpha(currentColor, inner2.alphaMul));
        }
    }

    private void drawWing(Immediate consumers, MatrixStack matrixStack, float var3, float var4, int currentColor, int currentColor2, int currentColor3, Wings.Inner_hq inner, boolean var9) {
        Wings.Inner_if[] wingShape = this.wingShape();
        int[] featherIndices = this.featherIndices();
        matrixStack.push();
        matrixStack.translate(var3 * inner.sideOffset, inner.sideYOffset, inner.sideZOffset);
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var3 * var4));
        matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var3 * inner.sideRoll));
        matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(inner.sidePitch));
        Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
        float opacity = this.opacity.getValue();
        RenderLayer renderLayer = var9 ? RENDER_LAYER_39 : RENDER_LAYER_42;
        VertexConsumer buffer = consumers.getBuffer(renderLayer);
        this.drawOutline(buffer, positionMatrix, var3, wingShape, 1.0F, withAlpha(currentColor, (int)(235.0F * opacity)), withAlpha(currentColor, (int)(140.0F * opacity)));
        this.drawOutline(
            consumers.getBuffer(renderLayer), positionMatrix, var3, wingShape, 1.15F, withAlpha(currentColor2, (int)(130.0F * opacity)), withAlpha(currentColor2, (int)(45.0F * opacity))
        );
        this.drawOutline(
            consumers.getBuffer(renderLayer), positionMatrix, var3, wingShape, 0.78F, withAlpha(currentColor3, (int)(180.0F * opacity)), withAlpha(currentColor3, (int)(60.0F * opacity))
        );
        RenderLayer renderLayer2 = var9 ? RENDER_LAYER_41 : RENDER_LAYER_44;
        VertexConsumer buffer2 = consumers.getBuffer(renderLayer2);

        for (Wings.Inner_if inner2 : wingShape) {
            buffer2.vertex(positionMatrix, var3 * inner2.x, inner2.y, 0.0F).color(withAlpha(currentColor, (int)(255.0F * opacity)));
        }

        buffer2.vertex(positionMatrix, var3 * wingShape[0].x, wingShape[0].y, 0.0F).color(withAlpha(currentColor, (int)(255.0F * opacity)));
        RenderLayer renderLayer3 = var9 ? RENDER_LAYER_40 : RENDER_LAYER_43;
        VertexConsumer buffer3 = consumers.getBuffer(renderLayer3);

        for (int featherIndice : featherIndices) {
            if (featherIndice < wingShape.length) {
                Wings.Inner_if inner2 = wingShape[featherIndice];
                int currentColor4 = withAlpha(currentColor2, (int)(220.0F * opacity));
                buffer3.vertex(positionMatrix, 0.0F, 0.0F, 0.0F).color(currentColor4);
                buffer3.vertex(positionMatrix, var3 * inner2.x * 0.96F, inner2.y * 0.96F, 0.0F)
                    .color(this.scaleAlpha(currentColor4, inner2.alphaMul));
            }
        }

        matrixStack.pop();
    }

    private static int lerpColor(int currentColor, int currentColor2, float var2) {
        int i = (int)((float)(currentColor >> 16 & 0xFF) + (float)((currentColor2 >> 16 & 0xFF) - (currentColor >> 16 & 0xFF)) * var2);
        int j = (int)((float)(currentColor >> 8 & 0xFF) + (float)((currentColor2 >> 8 & 0xFF) - (currentColor >> 8 & 0xFF)) * var2);
        int k = (int)((float)(currentColor & 0xFF) + (float)((currentColor2 & 0xFF) - (currentColor & 0xFF)) * var2);
        int l = (int)((float)alpha(currentColor) + (float)(alpha(currentColor2) - alpha(currentColor)) * var2);
        return MathHelper.clamp(l, 0, 255) << 24 | i << 16 | j << 8 | k;
    }

    private void renderWings(Immediate consumers, MatrixStack matrixStack, PlayerEntity player, float tickDelta, Vec3d cameraPos) {
        Vec3d lerpedPos = player.getLerpedPos(tickDelta);
        double deltaX = lerpedPos.x - cameraPos.x;
        double d1 = Speed.tpAuraRenderY(player, lerpedPos.y) - cameraPos.y;
        double deltaZ = lerpedPos.z - cameraPos.z;
        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, player.lastBodyYaw, player.bodyYaw);
        float speed = MathHelper.clamp(player.limbAnimator.getSpeed(), 0.0F, 1.0F);
        Wings.Inner_hq inner = player.isGliding() ? INNER_HQ : (player.isSwimming() ? INNER_HQ_2 : INNER_HQ_3);
        float f2 = 0.0F;
        if (this.flapping.getValue()) {
            float f3 = this.flapStrength.getValue() / 30.0F;
            float f4 = this.flapSpeed.getValue() / 3.0F;
            f2 = (float)Math.sin((double)(((float)player.age + tickDelta) * inner.flapSpeed * f4)) * inner.flapAmplitude * f3;
        }

        float f5 = (8.0F + f2 + speed * inner.motionSpreadBoost) * inner.openMultiplier;
        float f6 = this.size.getValue() * inner.scaleMultiplier;
        int currentColor = this.currentColor();
        if ((currentColor >> 24 & 0xFF) == 0) {
            currentColor |= -16777216;
        }

        int currentColor2 = lerpColor(currentColor, -1, 0.28F);
        int currentColor3 = lerpColor(currentColor, -1, 0.55F);
        boolean flag = !this.throughWalls.getValue();
        boolean isInSneakingPose = player.isInSneakingPose();
        MatrixStack matrixStack2 = new MatrixStack();
        matrixStack2.multiplyPositionMatrix(matrixStack.peek().getPositionMatrix());
        matrixStack2.translate(deltaX, d1 + (double)(isInSneakingPose ? -0.125F : 0.0F), deltaZ);
        applyBodyRotation(matrixStack2, player, bodyYaw, tickDelta);
        matrixStack2.translate(0.0F, 1.501F, 0.0F);
        if (isInSneakingPose) {
            matrixStack2.translate(0.0F, -0.2F, 0.0F);
            matrixStack2.multiply(RotationAxis.POSITIVE_X.rotation(-0.5F));
        }

        matrixStack2.translate(0.0F, -0.12F + this.heightOffset.getValue(), inner.anchorZ + this.depthOffset.getValue());
        matrixStack2.scale(f6, f6, f6);
        this.drawWing(consumers, matrixStack2, -1.0F, f5, currentColor, currentColor2, currentColor3, inner, flag);
        this.drawWing(consumers, matrixStack2, 1.0F, f5, currentColor, currentColor2, currentColor3, inner, flag);
    }

    private static int alpha(int currentColor) {
        return currentColor >> 24 & 0xFF;
    }

    private static int withAlpha(int currentColor, int var1) {
        return MathHelper.clamp(var1, 0, 255) << 24 | currentColor & 16777215;
    }

    private int scaleAlpha(int currentColor, float alphaMul) {
        float alphaMul2 = Math.max(0.4F, alphaMul);
        return withAlpha(currentColor, Math.max(0, Math.min(255, (int)((float)alpha(currentColor) * alphaMul2))));
    }

    private int[] featherIndices() {
        return this.wingShape().length <= 10 ? INT_VALUES_7 : INT_VALUES_6;
    }

    private int currentColor() {
        String colorMode = this.colorMode.getValue();
        switch (colorMode) {
            case "Rainbow":
                return ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom":
                return this.wingColor.getValue();
            default:
                return GlassTheme.getVisualColor();
        }
    }

    private Wings.Inner_if[] wingShape() {
        String type = this.type.getValue();
        switch (type) {
            case "Dragon":
                return INNER_IFS_2;
            case "Butterfly":
                return INNER_IFS_3;
            case "Phoenix":
                return INNER_IFS_4;
            case "Crystal":
                return INNER_IFS_5;
            case "Mechanical":
                return INNER_IFS_6;
            case "Fairy":
                return INNER_IFS_7;
            case "Demon":
                return INNER_IFS_8;
            default:
                return INNER_IFS;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_hq {
        public final float anchorZ;
        public final float openMultiplier;
        public final float scaleMultiplier;
        public final float motionSpreadBoost;
        public final float flapAmplitude;
        public final float sideOffset;
        public final float sideYOffset;
        public final float sideZOffset;
        public final float sideRoll;
        public final float sidePitch;
        public final float flapSpeed;

        public Inner_hq(float anchorZ, float openMultiplier, float scaleMultiplier, float motionSpreadBoost, float flapAmplitude, float sideOffset, float sideZOffset, float sideRoll, float sidePitch, float flapSpeed) {
            this.anchorZ = anchorZ;
            this.openMultiplier = openMultiplier;
            this.scaleMultiplier = scaleMultiplier;
            this.motionSpreadBoost = motionSpreadBoost;
            this.flapAmplitude = flapAmplitude;
            this.sideOffset = sideOffset;
            this.sideYOffset = 0.0F;
            this.sideZOffset = sideZOffset;
            this.sideRoll = sideRoll;
            this.sidePitch = sidePitch;
            this.flapSpeed = flapSpeed;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_if {
        public final float x;
        public final float y;
        public final float alphaMul;

        public Inner_if(float x, float y, float alphaMul) {
            this.x = x;
            this.y = y;
            this.alphaMul = alphaMul;
        }
    }
}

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
    private static final float FLOAT_VALUE = 8.0F;
    private static final int INT_VALUE = 220;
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
    private static final int[] INT_VALUES = new int[]{2, 4, 7, 9, 11};
    private static final int[] INT_VALUES_2 = new int[]{2, 4, 6, 8};
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "wings_tri"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "wings_line"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_3 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "wings_strip"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINE_STRIP)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_4 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "wings_tri_no_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_5 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "wings_line_no_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_6 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "wings_strip_no_depth"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINE_STRIP)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "wings_tri", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(32768).build()
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "wings_line", RenderSetup.builder(RENDER_PIPELINE_2).expectedBufferSize(4096).build()
    );
    private static final RenderLayer RENDER_LAYER_3 = RenderLayer.of(
        "wings_strip", RenderSetup.builder(RENDER_PIPELINE_3).expectedBufferSize(4096).build()
    );
    private static final RenderLayer RENDER_LAYER_4 = RenderLayer.of(
        "wings_tri_no_depth", RenderSetup.builder(RENDER_PIPELINE_4).expectedBufferSize(32768).build()
    );
    private static final RenderLayer RENDER_LAYER_5 = RenderLayer.of(
        "wings_line_no_depth", RenderSetup.builder(RENDER_PIPELINE_5).expectedBufferSize(4096).build()
    );
    private static final RenderLayer RENDER_LAYER_6 = RenderLayer.of(
        "wings_strip_no_depth", RenderSetup.builder(RENDER_PIPELINE_6).expectedBufferSize(4096).build()
    );
    private static final float FLOAT_VALUE_2 = -0.125F;
    private static final float FLOAT_VALUE_3 = 1.501F;
    private static final float FLOAT_VALUE_4 = -0.2F;
    private static final float FLOAT_VALUE_5 = 0.5F;
    private static final float FLOAT_VALUE_6 = -0.12F;
    private static final Wings.Inner_hq INNER_HQ = new Wings.Inner_hq(0.14F, 0.82F, 0.95F, 0.1F, 0.58F, 0.05F, 0.06F, -5.0F, -2.0F, 0.13F);
    private static final Wings.Inner_hq INNER_HQ_2 = new Wings.Inner_hq(0.14F, 0.78F, 0.95F, 0.1F, 0.5F, 0.05F, 0.06F, -5.0F, -2.0F, 0.18F);
    private static final Wings.Inner_hq INNER_HQ_3 = new Wings.Inner_hq(0.1F, 1.0F, 1.0F, 0.18F, 4.5F, 0.06F, 0.02F, -11.0F, -4.0F, 0.12F);
    private final BufferAllocator bufferAllocator = new BufferAllocator(65536);

    public static Wings get() {
        return Modules.get(Wings.class);
    }

    public static void applyBodyRotation(MatrixStack var0, PlayerEntity var1, float var2, float var3) {
        var0.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - var2));
        float f = var1.getLerpedPitch(var3);
        if (var1.isGliding()) {
            float f3 = (float)var1.getGlidingTicks() + var3;
            float f4 = MathHelper.clamp(f3 * f3 / 100.0F, 0.0F, 1.0F);
            if (!var1.isUsingRiptide()) {
                var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f4 * (-90.0F - f)));
            }

            Vec3d vec3d = var1.getRotationVec(var3);
            Vec3d vec3d1 = var1.getVelocity();
            if (vec3d1.horizontalLengthSquared() > 1.0E-5 && vec3d.horizontalLengthSquared() > 1.0E-5) {
                double d0 = vec3d1.getHorizontal().normalize().dotProduct(vec3d.getHorizontal().normalize());
                double d1 = vec3d1.x * vec3d.z - vec3d1.z * vec3d.x;
                var0.multiply(RotationAxis.POSITIVE_Y.rotation((float)(Math.signum(d1) * Math.acos(Math.min(1.0, Math.abs(d0))))));
            }
        } else {
            float f1 = var1.getLeaningPitch(var3);
            if (f1 > 0.0F) {
                float f2 = var1.isTouchingWater() ? -90.0F - f : -90.0F;
                var0.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.lerp(f1, 0.0F, f2)));
                if (var1.isSwimming()) {
                    var0.translate(0.0F, -1.0F, 0.3F);
                }
            }
        }
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null && (this.self.getValue() || this.players.getValue())) {
            float f = var1.getTickDelta();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            if (this.self.getValue() && mc.player.isAlive() && !mc.options.getPerspective().isFirstPerson() && !Emotes.isPlaying()) {
                this.priv_bbkm(immediate, var1.getMatrixStack(), mc.player, f, vec3d);
            }

            if (this.players.getValue()) {
                for (PlayerEntity playerentity : mc.world.getPlayers()) {
                    if (playerentity != mc.player
                        && playerentity.isAlive()
                        && !playerentity.isRemoved()
                        && !(mc.player.distanceTo(playerentity) > 32.0F)) {
                        this.priv_bbkm(immediate, var1.getMatrixStack(), playerentity, f, vec3d);
                    }
                }
            }

            immediate.draw();
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    private void priv_bkn(VertexConsumer var1, Matrix4f var2, float var3, Wings.Inner_if[] var4, float var5, int var6, int var7) {
        for (int i = 0; i < var4.length; i++) {
            Wings.Inner_if wings$inner_if = var4[i];
            Wings.Inner_if wings$inner_if1 = var4[(i + 1) % var4.length];
            var1.vertex(var2, 0.0F, 0.0F, 0.0F).color(var6);
            var1.vertex(var2, var3 * wings$inner_if.x * var5, wings$inner_if.y * var5, 0.0F).color(this.priv_tkn(var7, wings$inner_if.alphaMul));
            var1.vertex(var2, var3 * wings$inner_if1.x * var5, wings$inner_if1.y * var5, 0.0F)
                .color(this.priv_tkn(var7, wings$inner_if1.alphaMul));
        }
    }

    private void priv_akn(Immediate var1, MatrixStack var2, float var3, float var4, int var5, int var6, int var7, Wings.Inner_hq var8, boolean var9) {
        Wings.Inner_if[] awings$inner_if = this.priv_nkm();
        int[] aint = this.priv_ykm();
        var2.push();
        var2.translate(var3 * var8.sideOffset, var8.sideYOffset, var8.sideZOffset);
        var2.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var3 * var4));
        var2.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var3 * var8.sideRoll));
        var2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var8.sidePitch));
        Matrix4f matrix4f = var2.peek().getPositionMatrix();
        float f = this.opacity.getValue();
        RenderLayer renderlayer = var9 ? RENDER_LAYER : RENDER_LAYER_4;
        VertexConsumer vertexconsumer = var1.getBuffer(renderlayer);
        this.priv_bkn(vertexconsumer, matrix4f, var3, awings$inner_if, 1.0F, priv_ckn(var5, (int)(235.0F * f)), priv_ckn(var5, (int)(140.0F * f)));
        this.priv_bkn(
            var1.getBuffer(renderlayer), matrix4f, var3, awings$inner_if, 1.15F, priv_ckn(var6, (int)(130.0F * f)), priv_ckn(var6, (int)(45.0F * f))
        );
        this.priv_bkn(
            var1.getBuffer(renderlayer), matrix4f, var3, awings$inner_if, 0.78F, priv_ckn(var7, (int)(180.0F * f)), priv_ckn(var7, (int)(60.0F * f))
        );
        RenderLayer renderlayer1 = var9 ? RENDER_LAYER_3 : RENDER_LAYER_6;
        VertexConsumer vertexconsumer1 = var1.getBuffer(renderlayer1);

        for (Wings.Inner_if wings$inner_if : awings$inner_if) {
            vertexconsumer1.vertex(matrix4f, var3 * wings$inner_if.x, wings$inner_if.y, 0.0F).color(priv_ckn(var5, (int)(255.0F * f)));
        }

        vertexconsumer1.vertex(matrix4f, var3 * awings$inner_if[0].x, awings$inner_if[0].y, 0.0F).color(priv_ckn(var5, (int)(255.0F * f)));
        RenderLayer renderlayer2 = var9 ? RENDER_LAYER_2 : RENDER_LAYER_5;
        VertexConsumer vertexconsumer2 = var1.getBuffer(renderlayer2);

        for (int i : aint) {
            if (i < awings$inner_if.length) {
                Wings.Inner_if wings$inner_if1 = awings$inner_if[i];
                int j = priv_ckn(var6, (int)(220.0F * f));
                vertexconsumer2.vertex(matrix4f, 0.0F, 0.0F, 0.0F).color(j);
                vertexconsumer2.vertex(matrix4f, var3 * wings$inner_if1.x * 0.96F, wings$inner_if1.y * 0.96F, 0.0F)
                    .color(this.priv_tkn(j, wings$inner_if1.alphaMul));
            }
        }

        var2.pop();
    }

    private static int priv_hkn(int var0, int var1, float var2) {
        int i = (int)((float)(var0 >> 16 & 0xFF) + (float)((var1 >> 16 & 0xFF) - (var0 >> 16 & 0xFF)) * var2);
        int j = (int)((float)(var0 >> 8 & 0xFF) + (float)((var1 >> 8 & 0xFF) - (var0 >> 8 & 0xFF)) * var2);
        int k = (int)((float)(var0 & 0xFF) + (float)((var1 & 0xFF) - (var0 & 0xFF)) * var2);
        int l = (int)((float)priv_jkn(var0) + (float)(priv_jkn(var1) - priv_jkn(var0)) * var2);
        return MathHelper.clamp(l, 0, 255) << 24 | i << 16 | j << 8 | k;
    }

    private void priv_bbkm(Immediate var1, MatrixStack var2, PlayerEntity var3, float var4, Vec3d var5) {
        Vec3d vec3d = var3.getLerpedPos(var4);
        double d0 = vec3d.x - var5.x;
        double d1 = Speed.tpAuraRenderY(var3, vec3d.y) - var5.y;
        double d2 = vec3d.z - var5.z;
        float f = MathHelper.lerpAngleDegrees(var4, var3.lastBodyYaw, var3.bodyYaw);
        float f1 = MathHelper.clamp(var3.limbAnimator.getSpeed(), 0.0F, 1.0F);
        Wings.Inner_hq wings$inner_hq = var3.isGliding() ? INNER_HQ : (var3.isSwimming() ? INNER_HQ_2 : INNER_HQ_3);
        float f2 = 0.0F;
        if (this.flapping.getValue()) {
            float f3 = this.flapStrength.getValue() / 30.0F;
            float f4 = this.flapSpeed.getValue() / 3.0F;
            f2 = (float)Math.sin((double)(((float)var3.age + var4) * wings$inner_hq.flapSpeed * f4)) * wings$inner_hq.flapAmplitude * f3;
        }

        float f5 = (8.0F + f2 + f1 * wings$inner_hq.motionSpreadBoost) * wings$inner_hq.openMultiplier;
        float f6 = this.size.getValue() * wings$inner_hq.scaleMultiplier;
        int i = this.priv_aakm();
        if ((i >> 24 & 0xFF) == 0) {
            i |= -16777216;
        }

        int j = priv_hkn(i, -1, 0.28F);
        int k = priv_hkn(i, -1, 0.55F);
        boolean flag = !this.throughWalls.getValue();
        boolean flag1 = var3.isInSneakingPose();
        MatrixStack matrixstack = new MatrixStack();
        matrixstack.multiplyPositionMatrix(var2.peek().getPositionMatrix());
        matrixstack.translate(d0, d1 + (double)(flag1 ? -0.125F : 0.0F), d2);
        applyBodyRotation(matrixstack, var3, f, var4);
        matrixstack.translate(0.0F, 1.501F, 0.0F);
        if (flag1) {
            matrixstack.translate(0.0F, -0.2F, 0.0F);
            matrixstack.multiply(RotationAxis.POSITIVE_X.rotation(-0.5F));
        }

        matrixstack.translate(0.0F, -0.12F + this.heightOffset.getValue(), wings$inner_hq.anchorZ + this.depthOffset.getValue());
        matrixstack.scale(f6, f6, f6);
        this.priv_akn(var1, matrixstack, -1.0F, f5, i, j, k, wings$inner_hq, flag);
        this.priv_akn(var1, matrixstack, 1.0F, f5, i, j, k, wings$inner_hq, flag);
    }

    private static int priv_jkn(int var0) {
        return var0 >> 24 & 0xFF;
    }

    private static int priv_ckn(int var0, int var1) {
        return MathHelper.clamp(var1, 0, 255) << 24 | var0 & 16777215;
    }

    private int priv_tkn(int var1, float var2) {
        float f = Math.max(0.4F, var2);
        return priv_ckn(var1, Math.max(0, Math.min(255, (int)((float)priv_jkn(var1) * f))));
    }

    private int[] priv_ykm() {
        return this.priv_nkm().length <= 10 ? INT_VALUES_2 : INT_VALUES;
    }

    private int priv_aakm() {
        String s = this.colorMode.getValue();
        switch (s) {
            case "Rainbow":
                return ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom":
                return this.wingColor.getValue();
            default:
                return GlassTheme.getVisualColor();
        }
    }

    private Wings.Inner_if[] priv_nkm() {
        String s = this.type.getValue();
        switch (s) {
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

        public Inner_hq(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10) {
            this.anchorZ = var1;
            this.openMultiplier = var2;
            this.scaleMultiplier = var3;
            this.motionSpreadBoost = var4;
            this.flapAmplitude = var5;
            this.sideOffset = var6;
            this.sideYOffset = 0.0F;
            this.sideZOffset = var7;
            this.sideRoll = var8;
            this.sidePitch = var9;
            this.flapSpeed = var10;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_if {
        public final float x;
        public final float y;
        public final float alphaMul;

        public Inner_if(float var1, float var2, float var3) {
            this.x = var1;
            this.y = var2;
            this.alphaMul = var3;
        }
    }
}

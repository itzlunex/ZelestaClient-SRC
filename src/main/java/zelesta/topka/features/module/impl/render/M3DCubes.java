package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.world.Heightmap.Type;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MotionEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.animation.EasedAnimation;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Easings;

@ModuleInfo(
    name = "3D Cubes",
    desc = "Glowing 3D cubes",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class M3DCubes extends Module {
    public ModeSetting typeColor = new ModeSetting(this, "Color Mode", "Theme", "Rainbow", "Custom");
    public NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F)
        .withManualMax(6.0F)
        .setVisible(() -> this.typeColor.is("Rainbow"));
    public ColorSetting tintColor = new ColorSetting(this, "Color", -16711681).setVisible(() -> this.typeColor.is("Custom"));
    public NumberSetting count = new NumberSetting(this, "Cube count", 100.0F, 50.0F, 300.0F, 1.0F).withManualMax(500.0F);
    public NumberSetting cubeSize = new NumberSetting(this, "Cube size", 0.26F, 0.1F, 0.6F, 0.02F).withManualMax(0.9F);
    private static final long LONG_VALUE_41 = 1500L;
    private static final double DOUBLE_VALUE_115 = 9216.0;
    private static final float[][] FLOAT_VALUES_7 = new float[][]{
        {-1.0F, -1.0F, -1.0F},
        {1.0F, -1.0F, -1.0F},
        {1.0F, -1.0F, 1.0F},
        {-1.0F, -1.0F, 1.0F},
        {-1.0F, 1.0F, -1.0F},
        {1.0F, 1.0F, -1.0F},
        {1.0F, 1.0F, 1.0F},
        {-1.0F, 1.0F, 1.0F}
    };
    private static final int[][] INT_VALUES_4 = new int[][]{{0, 1, 2, 3}, {4, 5, 6, 7}, {0, 1, 5, 4}, {2, 3, 7, 6}, {1, 2, 6, 5}, {3, 0, 4, 7}};
    private static final int[][] INT_VALUES_5 = new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
    private final List<M3DCubes.Inner_ix> list33 = new ArrayList<>();
    private final List<M3DCubes.Inner_ix> list34 = new ArrayList<>();
    private final BufferAllocator bufferAllocator33 = new BufferAllocator(65536);
    private long lastTime41 = System.nanoTime();
    private static final Identifier GLOW_4 = Identifier.of("client", "textures/particles/glow.png");
    private static final RenderPipeline RENDER_PIPELINE_22 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "svetoch_fill"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_17 = RenderLayer.of(
        "svetoch_fill", RenderSetup.builder(RENDER_PIPELINE_22).expectedBufferSize(8192).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_23 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "svetoch_lines"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_18 = RenderLayer.of(
        "svetoch_lines", RenderSetup.builder(RENDER_PIPELINE_23).expectedBufferSize(8192).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_24 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "svetoch_glow"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_19 = RenderLayer.of(
        "svetoch_glow_big", RenderSetup.builder(RENDER_PIPELINE_24).texture("Sampler0", GLOW_4).translucent().expectedBufferSize(4096).build()
    );

    private static void putGlowQuad(VertexConsumer buffer, Matrix4f glowMatrix, int var2, int var3, int var4, int var5, float var6) {
        if (var5 > 0) {
            buffer.vertex(glowMatrix, -var6, -var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(0.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
            buffer.vertex(glowMatrix, var6, -var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(1.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
            buffer.vertex(glowMatrix, var6, var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(1.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
            buffer.vertex(glowMatrix, -var6, var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(0.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.list33.clear();
    }

    public int getColor() {
        String typeColor = this.typeColor.getValue();

        return switch (typeColor) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.tintColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    @Override
    public void toggle() {
        super.toggle();
        this.list33.clear();
    }

    @Subscribe
    public void onUpdate(MotionEvent motionEvent) {
        if (mc.player != null && mc.world != null) {
            int count = this.count.getValue().intValue();
            int clamped = Math.clamp((long)Math.ceilDiv(count, 60), 3, 9);
            byte b0 = 24;

            for (int k = 0; k < clamped && this.list33.size() < count; k++) {
                Vec3d vec = mc.player
                    .getEntityPos()
                    .add((double)MathHelper2.randomValue((float)(-b0), (float)b0), 0.0, (double)MathHelper2.randomValue((float)(-b0), (float)b0));
                BlockPos topPosition = mc.world.getTopPosition(Type.MOTION_BLOCKING, BlockPos.ofFloored(vec));
                double d0 = (double)((float)topPosition.getX() + MathHelper2.randomValue(-3.0F, 3.0F));
                double d1 = (double)((float)topPosition.getZ() + MathHelper2.randomValue(-3.0F, 3.0F));
                double d2 = mc.player.getY() + (double)MathHelper2.randomValue(mc.player.getHeight(), (float)b0);
                Vec3d vec2 = new Vec3d(d0, d2, d1);

                while (!mc.world.isAir(BlockPos.ofFloored(vec2)) && vec2.y < (double)mc.world.getTopYInclusive()) {
                    vec2 = vec2.add(0.0, 1.0, 0.0);
                }

                Vec3d vec3 = new Vec3d(
                    mc.player.getVelocity().x + (double)MathHelper2.randomValue(-0.6F, 0.6F),
                    MathHelper2.randomValue(-0.01, 0.44),
                    mc.player.getVelocity().z + (double)MathHelper2.randomValue(-0.6F, 0.6F)
                );
                this.list33.add(new M3DCubes.Inner_ix(vec2, vec3));
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (!this.list33.isEmpty() && mc.player != null && mc.world != null) {
            long now = System.currentTimeMillis();
            long now2 = System.nanoTime();
            float f = (float)Math.min((double)(now2 - this.lastTime41) / 1.0E9, 0.1) * 60.0F;
            this.lastTime41 = now2;
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            Quaternionf rotation = mc.gameRenderer.getCamera().getRotation();
            float f1 = (float)(now % 9000L) / 9000.0F * 360.0F;
            float f2 = (float)Math.toRadians((double)(f1 * 0.5F));
            int color = this.getColor();
            int l = color >> 16 & 0xFF;
            int i1 = color >> 8 & 0xFF;
            int j1 = color & 0xFF;
            float cubeSize = this.cubeSize.getValue();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator33);
            this.list34.clear();
            Iterator iterator = this.list33.iterator();

            while (iterator.hasNext()) {
                M3DCubes.Inner_ix inner = (M3DCubes.Inner_ix)iterator.next();
                inner.update(now, f);
                if (inner.shouldRemove()) {
                    iterator.remove();
                } else {
                    double deltaZ;
                    double deltaY;
                    double deltaX;
                    if (!(inner.alphaValue <= 0.01F)
                        && !(
                            (deltaX = inner.x - cameraPos.x) * deltaX
                                    + (deltaY = inner.y - cameraPos.y) * deltaY
                                    + (deltaZ = inner.z - cameraPos.z) * deltaZ
                                > 9216.0
                        )) {
                        inner.cubeMatrix
                            .set(positionMatrix)
                            .translate((float)deltaX, (float)deltaY, (float)deltaZ)
                            .rotateY((float)Math.toRadians((double)(f1 + inner.phase)))
                            .rotateX(f2);
                        inner.glowMatrix.set(positionMatrix).translate((float)deltaX, (float)deltaY, (float)deltaZ).rotate(rotation);
                        this.list34.add(inner);
                    }
                }
            }

            if (!this.list34.isEmpty()) {
                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER_17);

                for (M3DCubes.Inner_ix inner : this.list34) {
                    int k1 = (int)(inner.alphaValue * 0.2F * 255.0F);
                    if (k1 > 0) {
                        int[][] aint1 = INT_VALUES_4;
                        int l1 = aint1.length;

                        for (int k2 = 0; k2 < l1; k2++) {
                            int[] aint;
                            for (int i2 : aint = aint1[k2]) {
                                float[] afloat = FLOAT_VALUES_7[i2];
                                buffer.vertex(inner.cubeMatrix, afloat[0] * cubeSize, afloat[1] * cubeSize, afloat[2] * cubeSize)
                                    .color(l, i1, j1, k1);
                            }
                        }
                    }
                }

                buffer = consumers.getBuffer(RENDER_LAYER_18);

                for (M3DCubes.Inner_ix inner : this.list34) {
                    int j2 = (int)(inner.alphaValue * 255.0F);
                    if (j2 > 0) {
                        for (int[] aint2 : INT_VALUES_5) {
                            float[] afloat1 = FLOAT_VALUES_7[aint2[0]];
                            float[] afloat2 = FLOAT_VALUES_7[aint2[1]];
                            buffer.vertex(inner.cubeMatrix, afloat1[0] * cubeSize, afloat1[1] * cubeSize, afloat1[2] * cubeSize)
                                .color(l, i1, j1, j2);
                            buffer.vertex(inner.cubeMatrix, afloat2[0] * cubeSize, afloat2[1] * cubeSize, afloat2[2] * cubeSize)
                                .color(l, i1, j1, j2);
                        }
                    }
                }

                buffer = consumers.getBuffer(RENDER_LAYER_19);

                for (M3DCubes.Inner_ix inner : this.list34) {
                    putGlowQuad(buffer, inner.glowMatrix, l, i1, j1, (int)(80.0F * inner.alphaValue), cubeSize * 6.0F);
                }

                consumers.draw();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_ix {
        private static final double DOUBLE_VALUE = 0.05;
        private static final double DOUBLE_VALUE_2 = 0.85;
        private static final double DOUBLE_VALUE_3 = 1.0E-4;
        public double x;
        public double y;
        public double z;
        public double mX;
        public double mY;
        public double mZ;
        public final long start;
        public final float phase;
        public boolean fadingOut;
        public float alphaValue;
        public final EasedAnimation alpha = new EasedAnimation();
        public final Matrix4f cubeMatrix = new Matrix4f();
        public final Matrix4f glowMatrix = new Matrix4f();

        public Inner_ix(Vec3d vec, Vec3d vec2) {
            this.start = System.currentTimeMillis();
            this.phase = (float)(Math.random() * 100.0);
            this.x = vec.x;
            this.y = vec.y;
            this.z = vec.z;
            this.mX = vec2.x * 0.05;
            this.mY = vec2.y * 0.05;
            this.mZ = vec2.z * 0.05;
            this.alpha.set(0.0);
            this.alpha.run(1.0, 0.5, Easings.LINEAR, true);
        }

        public void update(long now, float var3) {
            double x = this.x + this.mX * (double)var3;
            double y = this.y + this.mY * (double)var3;
            double z = this.z + this.mZ * (double)var3;
            if (Math.floor(x) == Math.floor(this.x) && Math.floor(y) == Math.floor(this.y) && Math.floor(z) == Math.floor(this.z)) {
                if (isSolid(x, y, z)) {
                    this.mX = -this.mX * 0.85;
                    this.mY = -this.mY * 0.85;
                    this.mZ = -this.mZ * 0.85;
                } else {
                    this.x = x;
                    this.y = y;
                    this.z = z;
                }
            } else {
                if (isSolid(x, this.y, this.z)) {
                    this.mX = -this.mX * 0.85;
                } else {
                    this.x = x;
                }

                if (isSolid(this.x, y, this.z)) {
                    this.mY = -this.mY * 0.85;
                } else {
                    this.y = y;
                }

                if (isSolid(this.x, this.y, z)) {
                    this.mZ = -this.mZ * 0.85;
                } else {
                    this.z = z;
                }
            }

            this.mY -= 1.0E-4 * (double)var3;
            if (!this.fadingOut && now - this.start > 1500L) {
                this.fadingOut = true;
                this.alpha.run(0.0, 2.0, Easings.LINEAR, true);
            }

            this.alpha.update();
            this.alphaValue = this.alpha.get();
        }

        private static boolean isSolid(double x, double y, double z) {
            BlockPos pos = BlockPos.ofFloored(x, y, z);
            return IMinecraft.mc.world.getBlockState(pos).isFullCube(IMinecraft.mc.world, pos);
        }

        public boolean shouldRemove() {
            return this.fadingOut && this.alphaValue <= 0.01F;
        }
    }
}

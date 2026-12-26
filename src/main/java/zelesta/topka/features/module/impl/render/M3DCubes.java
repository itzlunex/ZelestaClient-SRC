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
    private static final long LONG_VALUE = 1500L;
    private static final double DOUBLE_VALUE = 9216.0;
    private static final float[][] FLOAT_VALUES = new float[][]{
        {-1.0F, -1.0F, -1.0F},
        {1.0F, -1.0F, -1.0F},
        {1.0F, -1.0F, 1.0F},
        {-1.0F, -1.0F, 1.0F},
        {-1.0F, 1.0F, -1.0F},
        {1.0F, 1.0F, -1.0F},
        {1.0F, 1.0F, 1.0F},
        {-1.0F, 1.0F, 1.0F}
    };
    private static final int[][] INT_VALUES = new int[][]{{0, 1, 2, 3}, {4, 5, 6, 7}, {0, 1, 5, 4}, {2, 3, 7, 6}, {1, 2, 6, 5}, {3, 0, 4, 7}};
    private static final int[][] INT_VALUES_2 = new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
    private final List<M3DCubes.Inner_ix> list = new ArrayList<>();
    private final List<M3DCubes.Inner_ix> list2 = new ArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(65536);
    private long longValue = System.nanoTime();
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/particles/glow.png");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "svetoch_fill"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "svetoch_fill", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(8192).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "svetoch_lines"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "svetoch_lines", RenderSetup.builder(RENDER_PIPELINE_2).expectedBufferSize(8192).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_3 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "svetoch_glow"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_3 = RenderLayer.of(
        "svetoch_glow_big", RenderSetup.builder(RENDER_PIPELINE_3).texture("Sampler0", IDENTIFIER).translucent().expectedBufferSize(4096).build()
    );

    private static void priv_xjq(VertexConsumer var0, Matrix4f var1, int var2, int var3, int var4, int var5, float var6) {
        if (var5 > 0) {
            var0.vertex(var1, -var6, -var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(0.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
            var0.vertex(var1, var6, -var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(1.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
            var0.vertex(var1, var6, var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(1.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
            var0.vertex(var1, -var6, var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(0.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.list.clear();
    }

    public int getColor() {
        String s = this.typeColor.getValue();

        return switch (s) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.tintColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    @Override
    public void toggle() {
        super.toggle();
        this.list.clear();
    }

    @Subscribe
    public void onUpdate(MotionEvent var1) {
        if (mc.player != null && mc.world != null) {
            int i = this.count.getValue().intValue();
            int j = Math.clamp((long)Math.ceilDiv(i, 60), 3, 9);
            byte b0 = 24;

            for (int k = 0; k < j && this.list.size() < i; k++) {
                Vec3d vec3d = mc.player
                    .getEntityPos()
                    .add((double)MathHelper2.randomValue((float)(-b0), (float)b0), 0.0, (double)MathHelper2.randomValue((float)(-b0), (float)b0));
                BlockPos blockpos = mc.world.getTopPosition(Type.MOTION_BLOCKING, BlockPos.ofFloored(vec3d));
                double d0 = (double)((float)blockpos.getX() + MathHelper2.randomValue(-3.0F, 3.0F));
                double d1 = (double)((float)blockpos.getZ() + MathHelper2.randomValue(-3.0F, 3.0F));
                double d2 = mc.player.getY() + (double)MathHelper2.randomValue(mc.player.getHeight(), (float)b0);
                Vec3d vec3d1 = new Vec3d(d0, d2, d1);

                while (!mc.world.isAir(BlockPos.ofFloored(vec3d1)) && vec3d1.y < (double)mc.world.getTopYInclusive()) {
                    vec3d1 = vec3d1.add(0.0, 1.0, 0.0);
                }

                Vec3d vec3d2 = new Vec3d(
                    mc.player.getVelocity().x + (double)MathHelper2.randomValue(-0.6F, 0.6F),
                    MathHelper2.randomValue(-0.01, 0.44),
                    mc.player.getVelocity().z + (double)MathHelper2.randomValue(-0.6F, 0.6F)
                );
                this.list.add(new M3DCubes.Inner_ix(vec3d1, vec3d2));
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent var1) {
        if (!this.list.isEmpty() && mc.player != null && mc.world != null) {
            long i = System.currentTimeMillis();
            long j = System.nanoTime();
            float f = (float)Math.min((double)(j - this.longValue) / 1.0E9, 0.1) * 60.0F;
            this.longValue = j;
            MatrixStack matrixstack = var1.getMatrixStack();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f matrix4f = matrixstack.peek().getPositionMatrix();
            Quaternionf quaternionf = mc.gameRenderer.getCamera().getRotation();
            float f1 = (float)(i % 9000L) / 9000.0F * 360.0F;
            float f2 = (float)Math.toRadians((double)(f1 * 0.5F));
            int k = this.getColor();
            int l = k >> 16 & 0xFF;
            int i1 = k >> 8 & 0xFF;
            int j1 = k & 0xFF;
            float f3 = this.cubeSize.getValue();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            this.list2.clear();
            Iterator iterator = this.list.iterator();

            while (iterator.hasNext()) {
                M3DCubes.Inner_ix m3dcubes$inner_ix = (M3DCubes.Inner_ix)iterator.next();
                m3dcubes$inner_ix.update(i, f);
                if (m3dcubes$inner_ix.shouldRemove()) {
                    iterator.remove();
                } else {
                    double d0;
                    double d1;
                    double d2;
                    if (!(m3dcubes$inner_ix.alphaValue <= 0.01F)
                        && !(
                            (d2 = m3dcubes$inner_ix.x - vec3d.x) * d2
                                    + (d1 = m3dcubes$inner_ix.y - vec3d.y) * d1
                                    + (d0 = m3dcubes$inner_ix.z - vec3d.z) * d0
                                > 9216.0
                        )) {
                        m3dcubes$inner_ix.cubeMatrix
                            .set(matrix4f)
                            .translate((float)d2, (float)d1, (float)d0)
                            .rotateY((float)Math.toRadians((double)(f1 + m3dcubes$inner_ix.phase)))
                            .rotateX(f2);
                        m3dcubes$inner_ix.glowMatrix.set(matrix4f).translate((float)d2, (float)d1, (float)d0).rotate(quaternionf);
                        this.list2.add(m3dcubes$inner_ix);
                    }
                }
            }

            if (!this.list2.isEmpty()) {
                VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER);

                for (M3DCubes.Inner_ix m3dcubes$inner_ix1 : this.list2) {
                    int k1 = (int)(m3dcubes$inner_ix1.alphaValue * 0.2F * 255.0F);
                    if (k1 > 0) {
                        int[][] aint1 = INT_VALUES;
                        int l1 = aint1.length;

                        for (int k2 = 0; k2 < l1; k2++) {
                            int[] aint;
                            for (int i2 : aint = aint1[k2]) {
                                float[] afloat = FLOAT_VALUES[i2];
                                vertexconsumer.vertex(m3dcubes$inner_ix1.cubeMatrix, afloat[0] * f3, afloat[1] * f3, afloat[2] * f3)
                                    .color(l, i1, j1, k1);
                            }
                        }
                    }
                }

                vertexconsumer = immediate.getBuffer(RENDER_LAYER_2);

                for (M3DCubes.Inner_ix m3dcubes$inner_ix2 : this.list2) {
                    int j2 = (int)(m3dcubes$inner_ix2.alphaValue * 255.0F);
                    if (j2 > 0) {
                        for (int[] aint2 : INT_VALUES_2) {
                            float[] afloat1 = FLOAT_VALUES[aint2[0]];
                            float[] afloat2 = FLOAT_VALUES[aint2[1]];
                            vertexconsumer.vertex(m3dcubes$inner_ix2.cubeMatrix, afloat1[0] * f3, afloat1[1] * f3, afloat1[2] * f3)
                                .color(l, i1, j1, j2);
                            vertexconsumer.vertex(m3dcubes$inner_ix2.cubeMatrix, afloat2[0] * f3, afloat2[1] * f3, afloat2[2] * f3)
                                .color(l, i1, j1, j2);
                        }
                    }
                }

                vertexconsumer = immediate.getBuffer(RENDER_LAYER_3);

                for (M3DCubes.Inner_ix m3dcubes$inner_ix3 : this.list2) {
                    priv_xjq(vertexconsumer, m3dcubes$inner_ix3.glowMatrix, l, i1, j1, (int)(80.0F * m3dcubes$inner_ix3.alphaValue), f3 * 6.0F);
                }

                immediate.draw();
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

        public Inner_ix(Vec3d var1, Vec3d var2) {
            this.start = System.currentTimeMillis();
            this.phase = (float)(Math.random() * 100.0);
            this.x = var1.x;
            this.y = var1.y;
            this.z = var1.z;
            this.mX = var2.x * 0.05;
            this.mY = var2.y * 0.05;
            this.mZ = var2.z * 0.05;
            this.alpha.set(0.0);
            this.alpha.run(1.0, 0.5, Easings.LINEAR, true);
        }

        public void update(long var1, float var3) {
            double d0 = this.x + this.mX * (double)var3;
            double d1 = this.y + this.mY * (double)var3;
            double d2 = this.z + this.mZ * (double)var3;
            if (Math.floor(d0) == Math.floor(this.x) && Math.floor(d1) == Math.floor(this.y) && Math.floor(d2) == Math.floor(this.z)) {
                if (priv_mjp(d0, d1, d2)) {
                    this.mX = -this.mX * 0.85;
                    this.mY = -this.mY * 0.85;
                    this.mZ = -this.mZ * 0.85;
                } else {
                    this.x = d0;
                    this.y = d1;
                    this.z = d2;
                }
            } else {
                if (priv_mjp(d0, this.y, this.z)) {
                    this.mX = -this.mX * 0.85;
                } else {
                    this.x = d0;
                }

                if (priv_mjp(this.x, d1, this.z)) {
                    this.mY = -this.mY * 0.85;
                } else {
                    this.y = d1;
                }

                if (priv_mjp(this.x, this.y, d2)) {
                    this.mZ = -this.mZ * 0.85;
                } else {
                    this.z = d2;
                }
            }

            this.mY -= 1.0E-4 * (double)var3;
            if (!this.fadingOut && var1 - this.start > 1500L) {
                this.fadingOut = true;
                this.alpha.run(0.0, 2.0, Easings.LINEAR, true);
            }

            this.alpha.update();
            this.alphaValue = this.alpha.get();
        }

        private static boolean priv_mjp(double var0, double var2, double var4) {
            BlockPos blockpos = BlockPos.ofFloored(var0, var2, var4);
            return IMinecraft.mc.world.getBlockState(blockpos).isFullCube(IMinecraft.mc.world, blockpos);
        }

        public boolean shouldRemove() {
            return this.fadingOut && this.alphaValue <= 0.01F;
        }
    }
}

package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.TintSettings;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "LineGlyphs",
    desc = "Glowing grid glyphs",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class LineGlyphs extends Module {
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/line_glyphs"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = FireFlies.layer("client_line_glyphs", RENDER_PIPELINE, "textures/particles/firefly_bloom.png");
    private static final float[][] FLOAT_VALUES = new float[][]{{1.0F, 0.0F, 1.0F}, {1.5F, 4.0F, 0.1F}, {1.9F, 9.0F, 0.04F}};
    private static final long LONG_VALUE = 500L;
    private static final long LONG_VALUE_2 = 400L;
    private static final long LONG_VALUE_3 = 120L;
    public final NumberSetting count = new NumberSetting(this, "Count", 70.0F, 10.0F, 200.0F, 1.0F);
    public final BooleanSetting slowSpeed = new BooleanSetting(this, "Slow speed", false);
    public final BooleanSetting glow = new BooleanSetting(this, "Glow", true);
    private final TintSettings color = new TintSettings(this, "Color", "Custom color", -6862849);
    private final List<LineGlyphs.Inner_is> list = new ArrayList<>();
    private final Random random = new Random();
    private final BufferAllocator bufferAllocator = new BufferAllocator(65536);
    private final Vector3f vector3f = new Vector3f();
    private float[] floatValues = new float[48];
    private float[] floatValues2 = new float[16];
    private int[] intValues = new int[16];

    private BlockPos priv_liy() {
        double d0 = (double)((Integer)mc.options.getFov().getValue()).intValue();
        float f = mc.player.getYaw();
        BlockPos blockpos = BlockPos.ofFloored(mc.player.getX(), mc.player.getY(), mc.player.getZ());

        for (int i = 0; i < 16; i++) {
            double d1 = (double)this.priv_niy(6, 24);
            float f1 = (float)Math.toRadians((double)this.priv_niy((int)((double)f - d0 * 0.75), (int)((double)f + d0 * 0.75)));
            BlockPos blockpos1 = blockpos.add(
                (int)((double)(-MathHelper.sin((double)f1)) * d1), this.priv_niy(0, 12), (int)((double)MathHelper.cos((double)f1) * d1)
            );
            if (this.priv_miy(blockpos1)) {
                return blockpos1;
            }
        }

        return blockpos;
    }

    private int priv_niy(int var1, int var2) {
        return var2 <= var1 ? var1 : this.random.nextInt(var2 - var1) + var1;
    }

    private static BlockPos priv_yiy(BlockPos var0, int var1, int var2, int var3) {
        float f = (float)Math.toRadians((double)var1);
        int i = (int)(MathHelper.sin((double)((float)Math.toRadians((double)var2))) * (float)var3);
        float f1 = var2 != 0 ? 0.0F : (float)var3;
        return var0.add((int)(-MathHelper.sin((double)f) * f1), i, (int)(MathHelper.cos((double)f) * f1));
    }

    private boolean priv_miy(BlockPos var1) {
        BlockState blockstate = mc.world.getBlockState(var1);
        return blockstate.isAir() ? true : blockstate.getFluidState().isEmpty() && blockstate.getCollisionShape(mc.world, var1).isEmpty();
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            boolean flag = this.slowSpeed.getValue();

            for (LineGlyphs.Inner_is lineglyphs$inner_is : this.list) {
                lineglyphs$inner_is.priv_hiy(flag);
            }

            long j = System.currentTimeMillis();
            this.list.removeIf(var2x -> var2x.flag && j - var2x.longValue2 > 500L);
            int i = this.count.getValue().intValue();

            while (this.list.size() < i) {
                this.list.add(new LineGlyphs.Inner_is(this.priv_liy(), this.priv_niy(7, 12)));
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.list.clear();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null && !this.list.isEmpty()) {
            Camera camera = mc.gameRenderer.getCamera();
            Vec3d vec3d = camera.getCameraPos();
            camera.getRotation().transform(0.0F, 0.0F, -1.0F, this.vector3f);
            float f = var1.getTickDelta();
            float f1 = 2.0F / (var1.getProjectionMatrix().m11() * (float)mc.getWindow().getFramebufferHeight());
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            boolean flag = this.glow.getValue();
            int i = flag ? FLOAT_VALUES.length : 1;
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            VertexConsumer vertexconsumer = immediate.getBuffer(flag ? FireFlies.BLOOM_LAYER : RENDER_LAYER);

            for (int j = 0; j < this.list.size(); j++) {
                LineGlyphs.Inner_is lineglyphs$inner_is = this.list.get(j);
                int k = lineglyphs$inner_is.list.size();
                if (k >= 2) {
                    if (this.floatValues2.length < k) {
                        this.floatValues = new float[k * 6];
                        this.floatValues2 = new float[k * 2];
                        this.intValues = new int[k * 2];
                    }

                    float f2 = lineglyphs$inner_is.priv_kiy(f, vec3d);
                    float f3 = 1.0E-4F + 3.0F * MathHelper.clamp(1.0F - f2 / 20.0F, 0.0F, 1.0F);
                    float f4 = lineglyphs$inner_is.priv_diy();

                    for (int l = 0; l < k; l++) {
                        int i1 = this.color.get((long)j * 400L + (long)l * 120L) | 0xFF000000;
                        this.intValues[l] = ColorUtil.overCol(i1, -1, 0.1F);
                    }

                    for (int k2 = 0; k2 < i; k2++) {
                        float[] afloat = FLOAT_VALUES[k2];
                        float f5 = Math.min(f3 * afloat[0] + afloat[1], 15.0F) * 0.5F * f1;
                        float f6 = f4 * afloat[2];

                        for (int j1 = 0; j1 < k - 1; j1++) {
                            int k1 = j1 * 3;
                            int l1 = k1 + 3;
                            float f7 = this.floatValues[k1] * this.vector3f.x
                                + this.floatValues[k1 + 1] * this.vector3f.y
                                + this.floatValues[k1 + 2] * this.vector3f.z;
                            float f8 = this.floatValues[l1] * this.vector3f.x
                                + this.floatValues[l1 + 1] * this.vector3f.y
                                + this.floatValues[l1 + 2] * this.vector3f.z;
                            if (!(f7 < -0.5F) || !(f8 < -0.5F)) {
                                int i2 = ColorUtil.replAlpha(this.intValues[j1], f6 * (0.25F + (float)j1 / (float)k / 1.75F));
                                int j2 = ColorUtil.replAlpha(this.intValues[j1 + 1], f6 * (0.25F + (float)(j1 + 1) / (float)k / 1.75F));
                                FireFlies.beam(
                                    vertexconsumer,
                                    matrix4f,
                                    this.floatValues[k1],
                                    this.floatValues[k1 + 1],
                                    this.floatValues[k1 + 2],
                                    this.floatValues[l1],
                                    this.floatValues[l1 + 1],
                                    this.floatValues[l1 + 2],
                                    f5 * this.floatValues2[j1],
                                    f5 * this.floatValues2[j1 + 1],
                                    i2,
                                    j2
                                );
                            }
                        }
                    }
                }
            }

            immediate.draw();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list.clear();
    }

    @Environment(EnvType.CLIENT)
    private final class Inner_is {
        private final List<BlockPos> list = new ArrayList<>();
        private final long longValue = System.currentTimeMillis();
        private int intValue = LineGlyphs.this.random.nextInt(4) * 90;
        private int intValue2 = (LineGlyphs.this.random.nextInt(2) - 1) * 90;
        private int intValue3;
        private int intValue4;
        private int intValue5;
        private boolean flag;
        private long longValue2;

        private Inner_is(BlockPos var2, int var3) {
            this.list.add(var2);
            this.intValue3 = var3;
        }

        private float priv_kiy(float var1, Vec3d var2) {
            float f = MathHelper.clamp(1.0F - ((float)this.intValue4 - var1) / (float)Math.max(1, this.intValue5), 0.0F, 1.0F);
            int i = this.list.size();
            float f1 = Float.MAX_VALUE;

            for (int j = 0; j < i; j++) {
                BlockPos blockpos = this.list.get(j);
                float f2 = (float)((double)blockpos.getX() - var2.x);
                float f3 = (float)((double)blockpos.getY() - var2.y);
                float f4 = (float)((double)blockpos.getZ() - var2.z);
                float f5 = (float)Math.sqrt((double)(f2 * f2 + f3 * f3 + f4 * f4));
                f1 = Math.min(f1, f5);
                if (j == i - 1 && !this.flag) {
                    BlockPos blockpos1 = this.list.get(i - 2);
                    f2 = (float)((double)MathHelper.lerp(f, blockpos1.getX(), blockpos.getX()) - var2.x);
                    f3 = (float)((double)MathHelper.lerp(f, blockpos1.getY(), blockpos.getY()) - var2.y);
                    f4 = (float)((double)MathHelper.lerp(f, blockpos1.getZ(), blockpos.getZ()) - var2.z);
                    f5 = (float)Math.sqrt((double)(f2 * f2 + f3 * f3 + f4 * f4));
                }

                LineGlyphs.this.floatValues[j * 3] = f2;
                LineGlyphs.this.floatValues[j * 3 + 1] = f3;
                LineGlyphs.this.floatValues[j * 3 + 2] = f4;
                LineGlyphs.this.floatValues2[j] = f5;
            }

            return f1;
        }

        private float priv_diy() {
            long i = System.currentTimeMillis();
            return this.flag ? Math.max(0.0F, 1.0F - (float)(i - this.longValue2) / 500.0F) : Math.min(1.0F, (float)(i - this.longValue) / 500.0F);
        }

        private void priv_hiy(boolean var1) {
            if (this.intValue3 == 0 && !this.flag) {
                this.flag = true;
                this.longValue2 = System.currentTimeMillis();
            }

            if (this.intValue4 > 0) {
                this.intValue4 = Math.max(0, this.intValue4 - (var1 ? 1 : 2));
            } else if (!this.flag) {
                BlockPos blockpos = this.list.get(this.list.size() - 1);

                for (int i = 0; i < 6; i++) {
                    int j = this.intValue2;

                    for (int k = 0; k < 150 && Math.abs(j - this.intValue2) != 90; k++) {
                        j = (LineGlyphs.this.random.nextInt(4) - 2) * 90;
                    }

                    int i1 = LineGlyphs.this.random.nextInt(4) * 90;
                    int l = LineGlyphs.this.priv_niy(0, 3);
                    BlockPos blockpos1 = LineGlyphs.priv_yiy(blockpos, i1, j, l);
                    if (LineGlyphs.this.priv_miy(blockpos1)) {
                        this.intValue = i1;
                        this.intValue2 = j;
                        this.intValue4 = this.intValue5 = l;
                        this.list.add(blockpos1);
                        this.intValue3--;
                        return;
                    }
                }

                this.intValue3 = 0;
            }
        }
    }
}

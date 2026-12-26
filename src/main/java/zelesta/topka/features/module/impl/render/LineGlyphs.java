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
    private static final RenderPipeline PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/line_glyphs"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_16 = FireFlies.layer("client_line_glyphs", PIPELINE_2, "textures/particles/firefly_bloom.png");
    private static final float[][] FLOAT_VALUES_6 = new float[][]{{1.0F, 0.0F, 1.0F}, {1.5F, 4.0F, 0.1F}, {1.9F, 9.0F, 0.04F}};
    private static final long LONG_VALUE_38 = 500L;
    private static final long LONG_VALUE_39 = 400L;
    private static final long LONG_VALUE_40 = 120L;
    public final NumberSetting count = new NumberSetting(this, "Count", 70.0F, 10.0F, 200.0F, 1.0F);
    public final BooleanSetting slowSpeed = new BooleanSetting(this, "Slow speed", false);
    public final BooleanSetting glow = new BooleanSetting(this, "Glow", true);
    private final TintSettings color = new TintSettings(this, "Color", "Custom color", -6862849);
    private final List<LineGlyphs.Inner_is> list32 = new ArrayList<>();
    private final Random random9 = new Random();
    private final BufferAllocator bufferAllocator31 = new BufferAllocator(65536);
    private final Vector3f vector3f5 = new Vector3f();
    private float[] floatValues6 = new float[48];
    private float[] floatValues7 = new float[16];
    private int[] intValues3 = new int[16];

    private BlockPos randomSpawnPosition() {
        double fov = (double)((Integer)mc.options.getFov().getValue()).intValue();
        float yaw = mc.player.getYaw();
        BlockPos pos = BlockPos.ofFloored(mc.player.getX(), mc.player.getY(), mc.player.getZ());

        for (int i = 0; i < 16; i++) {
            double d1 = (double)this.randomInRange(6, 24);
            float f1 = (float)Math.toRadians((double)this.randomInRange((int)((double)yaw - fov * 0.75), (int)((double)yaw + fov * 0.75)));
            BlockPos pos2 = pos.add(
                (int)((double)(-MathHelper.sin((double)f1)) * d1), this.randomInRange(0, 12), (int)((double)MathHelper.cos((double)f1) * d1)
            );
            if (this.isPassable(pos2)) {
                return pos2;
            }
        }

        return pos;
    }

    private int randomInRange(int var1, int var2) {
        return var2 <= var1 ? var1 : this.random9.nextInt(var2 - var1) + var1;
    }

    private static BlockPos offsetByAngles(BlockPos pos, int var1, int var2, int var3) {
        float f = (float)Math.toRadians((double)var1);
        int i = (int)(MathHelper.sin((double)((float)Math.toRadians((double)var2))) * (float)var3);
        float f1 = var2 != 0 ? 0.0F : (float)var3;
        return pos.add((int)(-MathHelper.sin((double)f) * f1), i, (int)(MathHelper.cos((double)f) * f1));
    }

    private boolean isPassable(BlockPos pos) {
        BlockState blockState = mc.world.getBlockState(pos);
        return blockState.isAir() ? true : blockState.getFluidState().isEmpty() && blockState.getCollisionShape(mc.world, pos).isEmpty();
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            boolean slowSpeed = this.slowSpeed.getValue();

            for (LineGlyphs.Inner_is inner : this.list32) {
                inner.tick(slowSpeed);
            }

            long now = System.currentTimeMillis();
            this.list32.removeIf(inner -> inner.flag && now - inner.lastTime2 > 500L);
            int count = this.count.getValue().intValue();

            while (this.list32.size() < count) {
                this.list32.add(new LineGlyphs.Inner_is(this.randomSpawnPosition(), this.randomInRange(7, 12)));
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.list32.clear();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null && !this.list32.isEmpty()) {
            Camera camera = mc.gameRenderer.getCamera();
            Vec3d cameraPos = camera.getCameraPos();
            camera.getRotation().transform(0.0F, 0.0F, -1.0F, this.vector3f5);
            float tickDelta = renderEvent.getTickDelta();
            float f1 = 2.0F / (renderEvent.getProjectionMatrix().m11() * (float)mc.getWindow().getFramebufferHeight());
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            boolean glow = this.glow.getValue();
            int i = glow ? FLOAT_VALUES_6.length : 1;
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator31);
            VertexConsumer buffer = consumers.getBuffer(glow ? FireFlies.BLOOM_LAYER : RENDER_LAYER_16);

            for (int j = 0; j < this.list32.size(); j++) {
                LineGlyphs.Inner_is inner = this.list32.get(j);
                int k = inner.list.size();
                if (k >= 2) {
                    if (this.floatValues7.length < k) {
                        this.floatValues6 = new float[k * 6];
                        this.floatValues7 = new float[k * 2];
                        this.intValues3 = new int[k * 2];
                    }

                    float f2 = inner.render(tickDelta, cameraPos);
                    float f3 = 1.0E-4F + 3.0F * MathHelper.clamp(1.0F - f2 / 20.0F, 0.0F, 1.0F);
                    float fadeAlpha = inner.fadeAlpha();

                    for (int l = 0; l < k; l++) {
                        int from = this.color.get((long)j * 400L + (long)l * 120L) | 0xFF000000;
                        this.intValues3[l] = ColorUtil.overCol(from, -1, 0.1F);
                    }

                    for (int k2 = 0; k2 < i; k2++) {
                        float[] afloat = FLOAT_VALUES_6[k2];
                        float f5 = Math.min(f3 * afloat[0] + afloat[1], 15.0F) * 0.5F * f1;
                        float f6 = fadeAlpha * afloat[2];

                        for (int j1 = 0; j1 < k - 1; j1++) {
                            int k1 = j1 * 3;
                            int l1 = k1 + 3;
                            float f7 = this.floatValues6[k1] * this.vector3f5.x
                                + this.floatValues6[k1 + 1] * this.vector3f5.y
                                + this.floatValues6[k1 + 2] * this.vector3f5.z;
                            float f8 = this.floatValues6[l1] * this.vector3f5.x
                                + this.floatValues6[l1 + 1] * this.vector3f5.y
                                + this.floatValues6[l1 + 2] * this.vector3f5.z;
                            if (!(f7 < -0.5F) || !(f8 < -0.5F)) {
                                int i2 = ColorUtil.replAlpha(this.intValues3[j1], f6 * (0.25F + (float)j1 / (float)k / 1.75F));
                                int j2 = ColorUtil.replAlpha(this.intValues3[j1 + 1], f6 * (0.25F + (float)(j1 + 1) / (float)k / 1.75F));
                                FireFlies.beam(
                                    buffer,
                                    positionMatrix,
                                    this.floatValues6[k1],
                                    this.floatValues6[k1 + 1],
                                    this.floatValues6[k1 + 2],
                                    this.floatValues6[l1],
                                    this.floatValues6[l1 + 1],
                                    this.floatValues6[l1 + 2],
                                    f5 * this.floatValues7[j1],
                                    f5 * this.floatValues7[j1 + 1],
                                    i2,
                                    j2
                                );
                            }
                        }
                    }
                }
            }

            consumers.draw();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.list32.clear();
    }

    @Environment(EnvType.CLIENT)
    private final class Inner_is {
        private final List<BlockPos> list = new ArrayList<>();
        private final long lastTime = System.currentTimeMillis();
        private int intValue = LineGlyphs.this.random9.nextInt(4) * 90;
        private int intValue2 = (LineGlyphs.this.random9.nextInt(2) - 1) * 90;
        private int intValue3;
        private int intValue4;
        private int intValue5;
        private boolean flag;
        private long lastTime2;

        private Inner_is(BlockPos randomSpawnPosition, int var3) {
            this.list.add(randomSpawnPosition);
            this.intValue3 = var3;
        }

        private float render(float tickDelta, Vec3d cameraPos) {
            float clamped = MathHelper.clamp(1.0F - ((float)this.intValue4 - tickDelta) / (float)Math.max(1, this.intValue5), 0.0F, 1.0F);
            int i = this.list.size();
            float maxValue = Float.MAX_VALUE;

            for (int j = 0; j < i; j++) {
                BlockPos pos = this.list.get(j);
                float deltaX = (float)((double)pos.getX() - cameraPos.x);
                float deltaY = (float)((double)pos.getY() - cameraPos.y);
                float deltaZ = (float)((double)pos.getZ() - cameraPos.z);
                float length = (float)Math.sqrt((double)(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ));
                maxValue = Math.min(maxValue, length);
                if (j == i - 1 && !this.flag) {
                    BlockPos pos2 = this.list.get(i - 2);
                    deltaX = (float)((double)MathHelper.lerp(clamped, pos2.getX(), pos.getX()) - cameraPos.x);
                    deltaY = (float)((double)MathHelper.lerp(clamped, pos2.getY(), pos.getY()) - cameraPos.y);
                    deltaZ = (float)((double)MathHelper.lerp(clamped, pos2.getZ(), pos.getZ()) - cameraPos.z);
                    length = (float)Math.sqrt((double)(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ));
                }

                LineGlyphs.this.floatValues6[j * 3] = deltaX;
                LineGlyphs.this.floatValues6[j * 3 + 1] = deltaY;
                LineGlyphs.this.floatValues6[j * 3 + 2] = deltaZ;
                LineGlyphs.this.floatValues7[j] = length;
            }

            return maxValue;
        }

        private float fadeAlpha() {
            long now = System.currentTimeMillis();
            return this.flag ? Math.max(0.0F, 1.0F - (float)(now - this.lastTime2) / 500.0F) : Math.min(1.0F, (float)(now - this.lastTime) / 500.0F);
        }

        private void tick(boolean slowSpeed) {
            if (this.intValue3 == 0 && !this.flag) {
                this.flag = true;
                this.lastTime2 = System.currentTimeMillis();
            }

            if (this.intValue4 > 0) {
                this.intValue4 = Math.max(0, this.intValue4 - (slowSpeed ? 1 : 2));
            } else if (!this.flag) {
                BlockPos pos = this.list.get(this.list.size() - 1);

                for (int i = 0; i < 6; i++) {
                    int j = this.intValue2;

                    for (int k = 0; k < 150 && Math.abs(j - this.intValue2) != 90; k++) {
                        j = (LineGlyphs.this.random9.nextInt(4) - 2) * 90;
                    }

                    int i1 = LineGlyphs.this.random9.nextInt(4) * 90;
                    int l = LineGlyphs.this.randomInRange(0, 3);
                    BlockPos pos2 = LineGlyphs.offsetByAngles(pos, i1, j, l);
                    if (LineGlyphs.this.isPassable(pos2)) {
                        this.intValue = i1;
                        this.intValue2 = j;
                        this.intValue4 = this.intValue5 = l;
                        this.list.add(pos2);
                        this.intValue3--;
                        return;
                    }
                }

                this.intValue3 = 0;
            }
        }
    }
}

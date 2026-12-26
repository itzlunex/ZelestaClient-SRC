package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import org.lwjgl.system.MemoryUtil;
import zelesta.topka.features.module.impl.render.WindSway;

@Environment(EnvType.CLIENT)
public final class WindParamsBinder {
    private static final int INT_VALUE = 16;
    private static final double DOUBLE_VALUE = 3600.0;
    private static GpuBuffer gpuBuffer;
    private static ByteBuffer byteBuffer;
    private static boolean flag;
    private static boolean flag2;
    private static boolean flag3;
    private static long longValue;
    private static double doubleValue;

    public static void beginFrame() {
        WindSway windsway = WindSway.get();
        if (!flag2 && windsway != null && windsway.isEnabled()) {
            try {
                if (!flag) {
                    flag = true;
                    if (!RenderSystem.getDevice().precompilePipeline(WindSway.SOLID_PIPELINE).isValid()
                        || !RenderSystem.getDevice().precompilePipeline(WindSway.CUTOUT_PIPELINE).isValid()) {
                        flag2 = true;
                        flag3 = false;
                        return;
                    }
                }

                if (gpuBuffer == null || gpuBuffer.isClosed()) {
                    gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "client:wind_params", 136, 16L);
                    byteBuffer = MemoryUtil.memAlloc(16);
                }

                long i = System.nanoTime();
                float f = longValue == 0L ? 0.016F : Math.min((float)(i - longValue) * 1.0E-9F, 0.1F);
                longValue = i;
                doubleValue = (doubleValue + (double)f * (0.25 + (double)windsway.speed.getValue().floatValue() * 1.5)) % 3600.0;
                byteBuffer.clear();
                byteBuffer.putFloat((float)doubleValue);
                byteBuffer.putFloat(windsway.grass.getValue());
                byteBuffer.putFloat(windsway.leaves.getValue());
                byteBuffer.putFloat(windsway.gusts.getValue() ? 1.0F : 0.0F);
                byteBuffer.flip();
                RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpuBuffer.slice(), byteBuffer);
                flag3 = true;
            } catch (RuntimeException var4) {
                flag2 = true;
                flag3 = false;
                reset();
            }
        } else {
            flag3 = false;
            longValue = 0L;
        }
    }

    private WindParamsBinder() {
    }

    public static void reset() {
        flag3 = false;
        longValue = 0L;
        if (gpuBuffer != null) {
            gpuBuffer.close();
            gpuBuffer = null;
        }

        if (byteBuffer != null) {
            MemoryUtil.memFree(byteBuffer);
            byteBuffer = null;
        }
    }

    public static void bind(RenderPass var0) {
        if (gpuBuffer != null && !gpuBuffer.isClosed()) {
            var0.setUniform("WindParams", gpuBuffer);
        }
    }

    public static RenderPipeline substitute(RenderPipeline var0) {
        if (!flag3 || gpuBuffer == null || gpuBuffer.isClosed()) {
            return var0;
        } else if (var0 == RenderPipelines.SOLID_TERRAIN) {
            return WindSway.SOLID_PIPELINE;
        } else {
            return var0 == RenderPipelines.CUTOUT_TERRAIN ? WindSway.CUTOUT_PIPELINE : var0;
        }
    }
}

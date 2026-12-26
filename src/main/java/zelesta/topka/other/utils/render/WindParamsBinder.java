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
    private static GpuBuffer buffer;
    private static ByteBuffer byteBuffer;
    private static boolean flag;
    private static boolean flag2;
    private static boolean flag3;
    private static long lastTime;
    private static double doubleValue;

    public static void beginFrame() {
        WindSway windSway = WindSway.get();
        if (!flag2 && windSway != null && windSway.isEnabled()) {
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

                if (buffer == null || buffer.isClosed()) {
                    buffer = RenderSystem.getDevice().createBuffer(() -> "client:wind_params", 136, 16L);
                    byteBuffer = MemoryUtil.memAlloc(16);
                }

                long now = System.nanoTime();
                float f = lastTime == 0L ? 0.016F : Math.min((float)(now - lastTime) * 1.0E-9F, 0.1F);
                lastTime = now;
                doubleValue = (doubleValue + (double)f * (0.25 + (double)windSway.speed.getValue().floatValue() * 1.5)) % 3600.0;
                byteBuffer.clear();
                byteBuffer.putFloat((float)doubleValue);
                byteBuffer.putFloat(windSway.grass.getValue());
                byteBuffer.putFloat(windSway.leaves.getValue());
                byteBuffer.putFloat(windSway.gusts.getValue() ? 1.0F : 0.0F);
                byteBuffer.flip();
                RenderSystem.getDevice().createCommandEncoder().writeToBuffer(buffer.slice(), byteBuffer);
                flag3 = true;
            } catch (RuntimeException runtimeException) {
                flag2 = true;
                flag3 = false;
                reset();
            }
        } else {
            flag3 = false;
            lastTime = 0L;
        }
    }

    private WindParamsBinder() {
    }

    public static void reset() {
        flag3 = false;
        lastTime = 0L;
        if (buffer != null) {
            buffer.close();
            buffer = null;
        }

        if (byteBuffer != null) {
            MemoryUtil.memFree(byteBuffer);
            byteBuffer = null;
        }
    }

    public static void bind(RenderPass renderPass) {
        if (buffer != null && !buffer.isClosed()) {
            renderPass.setUniform("WindParams", buffer);
        }
    }

    public static RenderPipeline substitute(RenderPipeline renderPipeline) {
        if (!flag3 || buffer == null || buffer.isClosed()) {
            return renderPipeline;
        } else if (renderPipeline == RenderPipelines.SOLID_TERRAIN) {
            return WindSway.SOLID_PIPELINE;
        } else {
            return renderPipeline == RenderPipelines.CUTOUT_TERRAIN ? WindSway.CUTOUT_PIPELINE : renderPipeline;
        }
    }
}

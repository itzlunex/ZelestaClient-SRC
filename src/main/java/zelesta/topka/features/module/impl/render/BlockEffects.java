package zelesta.topka.features.module.impl.render;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.client.util.BufferAllocator;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.utils.render.BoxPipeline;

@Environment(EnvType.CLIENT)
public final class BlockEffects {
    private static final long LONG_VALUE = 300L;
    private final Map<BlockPos, Long> map = new LinkedHashMap<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(16384);

    public void clear() {
        this.map.clear();
    }

    public void add(BlockPos var1) {
        this.map.put(var1.toImmutable(), System.currentTimeMillis());
    }

    public void render(RenderEvent var1, String var2, String var3, int var4, int var5) {
        long i = System.currentTimeMillis();
        this.map.values().removeIf(var2x -> i - var2x > 300L);

        for (Entry entry : this.map.entrySet()) {
            long j = i - (Long)entry.getValue();
            float f = Math.clamp((float)j / 300.0F, 0.0F, 1.0F);

            float f1 = switch (var3) {
                case "Decrease" -> 1.0F - f;
                case "Fill" -> f;
                case "Flash" -> j < 100L ? (float)j / 100.0F : 1.0F - (float)(j - 100L) / 400.0F;
                case "TNT" -> 1.0F + (float)Math.max(0L, j - 200L) / 400.0F;
                case "Pull" -> Math.max(1.0F, 1.5F - (float)j / 400.0F);
                case "Hover" -> 1.0F + (float)j / 1500.0F;
                default -> 1.0F;
            };

            float f2 = switch (var3) {
                case "Fade" -> 1.0F - f;
                case "Grow" -> f;
                default -> Math.min(1.0F, f1);
            };
            Box box = new Box((BlockPos)entry.getKey());
            if (var3.equals("Grow")) {
                box = new Box(box.minX, box.minY, box.minZ, box.maxX, box.minY + (double)f, box.maxZ);
            } else if (f1 != 1.0F) {
                box = box.expand((double)((f1 - 1.0F) / 2.0F));
            }

            int l = Math.round((float)(var4 >>> 24) * f2);
            int k = Math.round((float)(var5 >>> 24) * f2);
            if (var2.equals("Fill") || var2.equals("Both") || var2.equals("Shader")) {
                BoxPipeline.draw(var1, this.bufferAllocator, box, var4 | 0xFF000000, true, false, false, 0.0F, 0.0F, l, 0);
            }

            if (var2.equals("Line") || var2.equals("Both") || var2.equals("Shader")) {
                boolean flag = var2.equals("Shader");
                BoxPipeline.draw(var1, this.bufferAllocator, box, var5 | 0xFF000000, false, true, flag, 3.0F, 0.8F, 0, k);
            }
        }
    }
}

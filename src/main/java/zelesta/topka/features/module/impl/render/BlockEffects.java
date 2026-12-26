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

    public void add(BlockPos cell) {
        this.map.put(cell.toImmutable(), System.currentTimeMillis());
    }

    public void render(RenderEvent renderEvent, String render, String animation, int var4, int var5) {
        long now = System.currentTimeMillis();
        this.map.values().removeIf(var2x -> now - var2x > 300L);

        for (Entry entry : this.map.entrySet()) {
            long elapsed = now - (Long)entry.getValue();
            float clamped = Math.clamp((float)elapsed / 300.0F, 0.0F, 1.0F);

            float f1 = switch (animation) {
                case "Decrease" -> 1.0F - clamped;
                case "Fill" -> clamped;
                case "Flash" -> elapsed < 100L ? (float)elapsed / 100.0F : 1.0F - (float)(elapsed - 100L) / 400.0F;
                case "TNT" -> 1.0F + (float)Math.max(0L, elapsed - 200L) / 400.0F;
                case "Pull" -> Math.max(1.0F, 1.5F - (float)elapsed / 400.0F);
                case "Hover" -> 1.0F + (float)elapsed / 1500.0F;
                default -> 1.0F;
            };

            float f2 = switch (animation) {
                case "Fade" -> 1.0F - clamped;
                case "Grow" -> clamped;
                default -> Math.min(1.0F, f1);
            };
            Box box = new Box((BlockPos)entry.getKey());
            if (animation.equals("Grow")) {
                box = new Box(box.minX, box.minY, box.minZ, box.maxX, box.minY + (double)clamped, box.maxZ);
            } else if (f1 != 1.0F) {
                box = box.expand((double)((f1 - 1.0F) / 2.0F));
            }

            int alpha = Math.round((float)(var4 >>> 24) * f2);
            int smokeAlpha = Math.round((float)(var5 >>> 24) * f2);
            if (render.equals("Fill") || render.equals("Both") || render.equals("Shader")) {
                BoxPipeline.draw(renderEvent, this.bufferAllocator, box, var4 | 0xFF000000, true, false, false, 0.0F, 0.0F, alpha, 0);
            }

            if (render.equals("Line") || render.equals("Both") || render.equals("Shader")) {
                boolean glow = render.equals("Shader");
                BoxPipeline.draw(renderEvent, this.bufferAllocator, box, var5 | 0xFF000000, false, true, glow, 3.0F, 0.8F, 0, smokeAlpha);
            }
        }
    }
}

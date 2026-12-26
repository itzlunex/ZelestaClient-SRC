package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.client.render.command.BatchingRenderCommandQueue;
import org.spongepowered.asm.mixin.Mixin;

@Environment(EnvType.CLIENT)
@Mixin({BatchingRenderCommandQueue.class})
public abstract class BatchingRenderCommandQueueMixin implements OrderedRenderCommandQueue {
    public RenderCommandQueue getBatchingQueue(int var1) {
        return this;
    }
}

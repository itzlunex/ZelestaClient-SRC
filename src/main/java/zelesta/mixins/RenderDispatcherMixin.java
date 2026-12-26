package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl;
import net.minecraft.client.render.command.RenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.utils.render.ShaderEspModelRenderer;

@Environment(EnvType.CLIENT)
@Mixin({RenderDispatcher.class})
public class RenderDispatcherMixin {
    @Shadow
    @Final
    private OrderedRenderCommandQueueImpl queue;

    @WrapOperation(
        method = {"render"},
        at = {@At(
            value = "INVOKE",
            target = "Ljava/util/Iterator;next()Ljava/lang/Object;"
        )}
    )
    private Object zelesta$markPatternBatch(Iterator<?> var1, Operation<Object> var2) {
        Object object = var2.call(new Object[]{var1});
        ShaderEspModelRenderer.setPatternBatchActive(object == this.queue.getBatchingQueues().get(1048576));
        return object;
    }

    @Inject(
        method = {"render"},
        at = {@At("RETURN")}
    )
    private void zelesta$endPatternBatch(CallbackInfo var1) {
        ShaderEspModelRenderer.setPatternBatchActive(false);
    }
}

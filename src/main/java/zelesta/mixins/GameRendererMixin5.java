package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.item.HeldItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.cars.CarRenderer;

@Environment(EnvType.CLIENT)
@Mixin({GameRenderer.class})
public abstract class GameRendererMixin5 {
    @Inject(
        method = {"bobView"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$cars_seatedView(MatrixStack var1, float var2, CallbackInfo var3) {
        if (CarRenderer.cockpitActive()) {
            var3.cancel();
        }
    }

    @WrapOperation(
        method = {"renderHand"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"
        )}
    )
    private void zelesta$cars_seatedHands(HeldItemRenderer var1, float var2, MatrixStack var3, OrderedRenderCommandQueue var4, ClientPlayerEntity var5, int var6, Operation<Void> var7) {
        if (!CarRenderer.cockpitActive()) {
            var7.call(new Object[]{var1, var2, var3, var4, var5, var6});
        }
    }
}

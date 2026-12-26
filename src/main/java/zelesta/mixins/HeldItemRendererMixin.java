package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.cosmetic.melee.MeleeRenderer;
import zelesta.topka.features.cosmetic.watch.OmnitrixRenderer;
import zelesta.topka.features.cosmetic.watch.OmnitrixState;
import zelesta.topka.other.utils.render.HandEffectsPipeline;

@Environment(EnvType.CLIENT)
@Mixin({HeldItemRenderer.class})
public abstract class HeldItemRendererMixin {
    @Inject(
        method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$beginMeleeHands(float var1, MatrixStack var2, OrderedRenderCommandQueue var3, ClientPlayerEntity var4, int var5, CallbackInfo var6) {
        if (OmnitrixState.rendersHands() && (HandEffectsPipeline.isRenderingMask() || OmnitrixRenderer.INSTANCE.render(var4, var2, var3, var5))) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            minecraftclient.gameRenderer.getEntityRenderDispatcher().render();
            minecraftclient.getBufferBuilders().getEntityVertexConsumers().draw();
            var6.cancel();
        } else {
            MeleeRenderer.beginHands();
        }
    }

    @Inject(
        method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/command/RenderDispatcher;render()V"
        )},
        require = 1
    )
    private void zelesta$endMeleeHands(float var1, MatrixStack var2, OrderedRenderCommandQueue var3, ClientPlayerEntity var4, int var5, CallbackInfo var6) {
        MeleeRenderer.flushHandItem((HeldItemRenderer)(Object)this, var4, var2, var3, var5);
    }

    @Inject(
        method = {"renderFirstPersonItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$renderMeleeSkin(
        AbstractClientPlayerEntity var1,
        float var2,
        float var3,
        Hand var4,
        float var5,
        ItemStack var6,
        float var7,
        MatrixStack var8,
        OrderedRenderCommandQueue var9,
        int var10,
        CallbackInfo var11
    ) {
        if (!var1.isUsingSpyglass()) {
            if (MeleeRenderer.hidesEmptyMainHand(var1, var4, var6)) {
                var11.cancel();
            } else if (MeleeRenderer.rendersFirstPerson(var6)) {
                float f = MeleeRenderer.holdsSkinnedItem(var4) ? 0.0F : var7;
                if (MeleeRenderer.renderFirstPerson(var1, var4, var8, var9, var10, f)) {
                    var11.cancel();
                }
            } else if (MeleeRenderer.attachesHandItem(var1, var4, var6) && MeleeRenderer.deferHandItem(var6, var4, var7)) {
                var11.cancel();
            }
        }
    }
}

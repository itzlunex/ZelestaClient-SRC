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
    private void zelesta$beginMeleeHands(float var1, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, ClientPlayerEntity player, int var5, CallbackInfo ci) {
        if (OmnitrixState.rendersHands() && (HandEffectsPipeline.isRenderingMask() || OmnitrixRenderer.INSTANCE.render(player, matrices, orderedRenderCommandQueue, var5))) {
            MinecraftClient client = MinecraftClient.getInstance();
            client.gameRenderer.getEntityRenderDispatcher().render();
            client.getBufferBuilders().getEntityVertexConsumers().draw();
            ci.cancel();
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
    private void zelesta$endMeleeHands(float var1, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, ClientPlayerEntity player, int var5, CallbackInfo ci) {
        MeleeRenderer.flushHandItem((HeldItemRenderer)(Object)this, player, matrices, orderedRenderCommandQueue, var5);
    }

    @Inject(
        method = {"renderFirstPersonItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$renderMeleeSkin(
        AbstractClientPlayerEntity player,
        float var2,
        float var3,
        Hand offHand,
        float var5,
        ItemStack stackInHand,
        float var7,
        MatrixStack matrices,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int var10,
        CallbackInfo ci
    ) {
        if (!player.isUsingSpyglass()) {
            if (MeleeRenderer.hidesEmptyMainHand(player, offHand, stackInHand)) {
                ci.cancel();
            } else if (MeleeRenderer.rendersFirstPerson(stackInHand)) {
                float f = MeleeRenderer.holdsSkinnedItem(offHand) ? 0.0F : var7;
                if (MeleeRenderer.renderFirstPerson(player, offHand, matrices, orderedRenderCommandQueue, var10, f)) {
                    ci.cancel();
                }
            } else if (MeleeRenderer.attachesHandItem(player, offHand, stackInHand) && MeleeRenderer.deferHandItem(stackInHand, offHand, var7)) {
                ci.cancel();
            }
        }
    }
}

package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.cosmetic.pat.PatEntityState;
import zelesta.topka.features.cosmetic.pat.PatManager;

@Environment(EnvType.CLIENT)
@Mixin({LivingEntityRenderer.class})
public abstract class LivingEntityRendererMixin {
    @Inject(
        method = {"updateRenderState"},
        at = {@At("TAIL")}
    )
    private void zelesta$capturePatTarget(LivingEntity var1, LivingEntityRenderState var2, float var3, CallbackInfo var4) {
        ((PatEntityState)var2).zelesta$setPatEntityId(var1.getId());
    }

    @Inject(
        method = {"render"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/LivingEntityRenderer;scale(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;)V",
            shift = Shift.AFTER
        )}
    )
    private void zelesta$squashPattedEntity(LivingEntityRenderState var1, MatrixStack var2, OrderedRenderCommandQueue var3, CameraRenderState var4, CallbackInfo var5) {
        float f = PatManager.INSTANCE.squash(((PatEntityState)var1).zelesta$getPatEntityId());
        if (f != 1.0F) {
            var2.scale(1.0F, f, 1.0F);
        }
    }
}

package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.EndCrystals;

@Environment(EnvType.CLIENT)
@Mixin({EndCrystalEntityRenderer.class})
public class EndCrystalEntityRendererMixin {
    @Shadow
    @Final
    private EndCrystalEntityModel model;

    @Inject(
        method = {"render"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$renderCustomCrystal(EndCrystalEntityRenderState var1, MatrixStack var2, OrderedRenderCommandQueue var3, CameraRenderState var4, CallbackInfo var5) {
        EndCrystals endcrystals = EndCrystals.get();
        if (endcrystals != null && endcrystals.isEnabled()) {
            var5.cancel();
            endcrystals.renderCrystal(var1, var2, this.model);
        }
    }
}

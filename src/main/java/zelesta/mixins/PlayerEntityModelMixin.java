package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.Emotes;
import zelesta.topka.features.module.impl.render.Ghosted;

@Environment(EnvType.CLIENT)
@Mixin({PlayerEntityModel.class})
public class PlayerEntityModelMixin {
    @Inject(
        method = {"setAngles"},
        at = {@At("TAIL")}
    )
    private void zelesta$onAnglesPosed(PlayerEntityRenderState playerEntityRenderState, CallbackInfo ci) {
        Ghosted.onModelPosed(playerEntityRenderState, (PlayerEntityModel)(Object)this);
        Emotes.onModelPosed(playerEntityRenderState, (PlayerEntityModel)(Object)this);
    }
}

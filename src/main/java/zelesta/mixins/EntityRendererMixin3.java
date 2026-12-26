package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.client.render.entity.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.Removals;

@Environment(EnvType.CLIENT)
@Mixin({EntityRenderer.class})
public class EntityRendererMixin3 {
    @Inject(
        method = {"updateRenderState"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$noEntityFire(Entity entity, EntityRenderState entityRenderState, float var3, CallbackInfo ci) {
        if (Removals.hides("Entity fire")) {
            entityRenderState.onFire = false;
        }
    }

    @Inject(
        method = {"updateShadow"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$noEntityShadow(Entity entity, EntityRenderState entityRenderState, CallbackInfo ci) {
        if (Removals.hides("Entity shadows")) {
            entityRenderState.shadowPieces.clear();
            ci.cancel();
        }
    }
}

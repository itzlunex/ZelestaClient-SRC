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
    private void zelesta$noEntityFire(Entity var1, EntityRenderState var2, float var3, CallbackInfo var4) {
        if (Removals.hides("Entity fire")) {
            var2.onFire = false;
        }
    }

    @Inject(
        method = {"updateShadow"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$noEntityShadow(Entity var1, EntityRenderState var2, CallbackInfo var3) {
        if (Removals.hides("Entity shadows")) {
            var2.shadowPieces.clear();
            var3.cancel();
        }
    }
}

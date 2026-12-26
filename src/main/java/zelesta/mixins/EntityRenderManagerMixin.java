package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.render.KillEffect;

@Environment(EnvType.CLIENT)
@Mixin({EntityRenderManager.class})
public class EntityRenderManagerMixin {
    @Inject(
        method = {"shouldRender"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$hideKillVictim(Entity var1, Frustum var2, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> var9) {
        if (KillEffect.hidesEntity(var1)) {
            var9.setReturnValue(false);
        }
    }
}

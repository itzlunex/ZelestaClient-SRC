package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.manager.event_impl.TridentHitEvent;

@Environment(EnvType.CLIENT)
@Mixin({TridentEntity.class})
public class TridentEntityMixin {
    @Inject(
        method = {"onEntityHit"},
        at = {@At("HEAD")}
    )
    private void zelesta$onTridentEntityHit(EntityHitResult entityHit, CallbackInfo ci) {
        if (entityHit.getEntity() instanceof LivingEntity target) {
            new TridentHitEvent((TridentEntity)(Object)this, target).hook();
        }
    }
}

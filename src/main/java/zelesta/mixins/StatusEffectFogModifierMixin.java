package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.render.fog.StatusEffectFogModifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.render.Removals;

@Environment(EnvType.CLIENT)
@Mixin({StatusEffectFogModifier.class})
public abstract class StatusEffectFogModifierMixin {
    @Shadow
    public abstract RegistryEntry<StatusEffect> getStatusEffect();

    @Inject(
        method = {"shouldApply"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onShouldApply(@Nullable CameraSubmersionType var1, Entity var2, CallbackInfoReturnable<Boolean> var3) {
        RegistryEntry registryentry = this.getStatusEffect();
        if ((registryentry.equals(StatusEffects.BLINDNESS) || registryentry.equals(StatusEffects.DARKNESS)) && Removals.hides("Blindness and darkness")) {
            var3.setReturnValue(false);
        }
    }
}

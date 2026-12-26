package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.player.NoDelay;
import zelesta.topka.other.manager.event_impl.JumpEvent;
import zelesta.topka.other.manager.event_impl.SwingDurationEvent;

@Environment(EnvType.CLIENT)
@Mixin({LivingEntity.class})
public abstract class LivingEntityMixin {
    @Shadow
    public abstract boolean hasStatusEffect(RegistryEntry<StatusEffect> miningFatigue);

    @Shadow
    @Nullable
    public abstract StatusEffectInstance getStatusEffect(RegistryEntry<StatusEffect> miningFatigue);

    @ModifyConstant(
        method = {"tickMovement"},
        constant = {@Constant(
            intValue = 10
        )},
        require = 1
    )
    private int modifyJumpTicks(int var1) {
        if ((Object)this != MinecraftClient.getInstance().player) {
            return var1;
        } else {
            NoDelay noDelay = NoDelay.get();
            return noDelay != null && noDelay.isEnabled() && noDelay.jump.getValue() ? 0 : var1;
        }
    }

    @Inject(
        method = {"getHandSwingDuration"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void swingProgressHook(CallbackInfoReturnable<Integer> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if ((Object)this == client.player) {
            SwingDurationEvent swingDurationEvent = new SwingDurationEvent();
            swingDurationEvent.hook();
            if (swingDurationEvent.isCancelled()) {
                float animation = swingDurationEvent.getAnimation();
                if (StatusEffectUtil.hasHaste(client.player)) {
                    animation *= (float)(6 - (1 + StatusEffectUtil.getHasteAmplifier(client.player)));
                } else {
                    animation *= this.hasStatusEffect(StatusEffects.MINING_FATIGUE) ? (float)(6 + (1 + this.getStatusEffect(StatusEffects.MINING_FATIGUE).getAmplifier()) * 2) : 6.0F;
                }

                cir.setReturnValue(Math.max(1, Math.round(animation)));
            }
        }
    }

    @Inject(
        method = {"jump"},
        at = {@At("HEAD")}
    )
    public void jumpYo(CallbackInfo ci) {
        LivingEntity living = (LivingEntity)(Object)this;
        if (living instanceof ClientPlayerEntity) {
            new JumpEvent().hook();
        }
    }
}

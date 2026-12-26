package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.fluid.Fluid;
import net.minecraft.registry.tag.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import zelesta.topka.features.module.impl.player.NoPush;

@Environment(EnvType.CLIENT)
@Mixin({LivingEntity.class})
public abstract class LivingEntityMixin2 {
    @Redirect(
        method = {"travel", "travelGliding"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;updateMovementInFluid(Lnet/minecraft/registry/tag/TagKey;D)Z"
        ),
        require = 0
    )
    private boolean zelesta$noFluidPush(Entity entity, TagKey<Fluid> tagKey, double var3) {
        if (entity == MinecraftClient.getInstance().player) {
            NoPush noPush = NoPush.get();
            if (noPush != null && noPush.isEnabled()) {
                if (tagKey == FluidTags.WATER && noPush.water.getValue()) {
                    return false;
                }

                if (tagKey == FluidTags.LAVA && noPush.lava.getValue()) {
                    return false;
                }
            }
        }

        return entity.updateMovementInFluid(tagKey, var3);
    }
}

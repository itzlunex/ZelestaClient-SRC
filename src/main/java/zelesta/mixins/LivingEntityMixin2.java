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
    private boolean zelesta$noFluidPush(Entity var1, TagKey<Fluid> var2, double var3) {
        if (var1 == MinecraftClient.getInstance().player) {
            NoPush nopush = NoPush.get();
            if (nopush != null && nopush.isEnabled()) {
                if (var2 == FluidTags.WATER && nopush.water.getValue()) {
                    return false;
                }

                if (var2 == FluidTags.LAVA && nopush.lava.getValue()) {
                    return false;
                }
            }
        }

        return var1.updateMovementInFluid(var2, var3);
    }
}

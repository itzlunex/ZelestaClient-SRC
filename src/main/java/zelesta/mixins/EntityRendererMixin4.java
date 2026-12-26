package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.render.cars.CarController;
import zelesta.topka.features.module.impl.render.cars.CarRenderer;

@Environment(EnvType.CLIENT)
@Mixin({EntityRenderer.class})
public abstract class EntityRendererMixin4 {
    @Inject(
        method = {"getBoundingBox"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void zelesta$cars_mountBounds(Entity var1, CallbackInfoReturnable<Box> var2) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (var1 == minecraftclient.player && minecraftclient.player != null && CarController.visible()) {
            float f = CarRenderer.partialTick();
            if (CarController.mounted() || !(CarController.boarding(f) <= 0.0F)) {
                Vec3d vec3d = CarRenderer.riderOffset(f);
                Box box = (Box)var2.getReturnValue();
                Box box1 = box.offset(vec3d).expand(0.8 * (double)minecraftclient.player.getScale());
                var2.setReturnValue(box.union(box1));
            }
        }
    }
}

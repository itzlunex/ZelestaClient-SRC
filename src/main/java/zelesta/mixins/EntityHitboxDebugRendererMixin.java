package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.debug.EntityHitboxDebugRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.features.module.impl.movement.Speed;

@Environment(EnvType.CLIENT)
@Mixin({EntityHitboxDebugRenderer.class})
public abstract class EntityHitboxDebugRendererMixin {
    @ModifyExpressionValue(
        method = {"drawHitbox"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getLerpedPos(F)Lnet/minecraft/util/math/Vec3d;"
        )},
        require = 1
    )
    private Vec3d moveClientHitbox(Vec3d var1, Entity var2, float var3, boolean var4) {
        if (var4) {
            return var1;
        } else {
            double d0 = Speed.tpAuraRenderY(var2, var1.y);
            return d0 == var1.y ? var1 : new Vec3d(var1.x, d0, var1.z);
        }
    }
}

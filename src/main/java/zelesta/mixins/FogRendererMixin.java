package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.features.module.impl.render.CustomFog;
import zelesta.topka.other.utils.render.ShaderSkyRenderer;

@Environment(EnvType.CLIENT)
@Mixin({FogRenderer.class})
public class FogRendererMixin {
    @ModifyReturnValue(
        method = {"getFogColor"},
        at = {@At("RETURN")}
    )
    private Vector4f tintFogColor(Vector4f vector4f) {
        Vector4f vector4f2 = ShaderSkyRenderer.shaderFogColor(vector4f);
        CustomFog customFog = CustomFog.get();
        if (customFog != null && customFog.overridesColor()) {
            vector4f2 = customFog.applyToVanilla(vector4f);
        }

        return vector4f2;
    }

    @WrapOperation(
        method = {"applyFog"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"
        )}
    )
    private void scaleFogDistance(
        FogRenderer fogRenderer,
        ByteBuffer buffer,
        int var3,
        Vector4f vector4f,
        float var5,
        float var6,
        float var7,
        float environmentalEnd,
        float var9,
        float var10,
        Operation<Void> operation
    ) {
        CustomFog customFog = CustomFog.get();
        if (customFog != null && customFog.paintsVanilla()) {
            float distance = customFog.distance.getValue();
            environmentalEnd = Math.min(environmentalEnd, Math.max(4.0F, distance));
            var7 = Math.min(customFog.fogStart(environmentalEnd, distance), environmentalEnd - 1.0F);
        }

        operation.call(new Object[]{fogRenderer, buffer, var3, vector4f, var5, var6, var7, environmentalEnd, var9, var10});
    }
}

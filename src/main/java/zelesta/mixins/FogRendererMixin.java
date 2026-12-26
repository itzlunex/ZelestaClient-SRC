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
    private Vector4f tintFogColor(Vector4f var1) {
        Vector4f vector4f = ShaderSkyRenderer.shaderFogColor(var1);
        CustomFog customfog = CustomFog.get();
        if (customfog != null && customfog.overridesColor()) {
            vector4f = customfog.applyToVanilla(var1);
        }

        return vector4f;
    }

    @WrapOperation(
        method = {"applyFog"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"
        )}
    )
    private void scaleFogDistance(
        FogRenderer var1,
        ByteBuffer var2,
        int var3,
        Vector4f var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        Operation<Void> var11
    ) {
        CustomFog customfog = CustomFog.get();
        if (customfog != null && customfog.paintsVanilla()) {
            float f = customfog.distance.getValue();
            var8 = Math.min(var8, Math.max(4.0F, f));
            var7 = Math.min(customfog.fogStart(var8, f), var8 - 1.0F);
        }

        var11.call(new Object[]{var1, var2, var3, var4, var5, var6, var7, var8, var9, var10});
    }
}

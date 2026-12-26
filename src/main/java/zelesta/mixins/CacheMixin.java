package zelesta.mixins;

import com.mojang.blaze3d.shaders.ShaderType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.gl.ShaderLoader.Cache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.other.utils.render.shader.ShaderVeil;

@Environment(EnvType.CLIENT)
@Mixin({Cache.class})
public class CacheMixin {
    @Inject(
        method = {"getSource"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void white$provideEmbeddedSource(Identifier var1, ShaderType var2, CallbackInfoReturnable<String> var3) {
        String s = ShaderVeil.getSource(var1, var2);
        if (s != null) {
            var3.setReturnValue(s);
        }
    }
}

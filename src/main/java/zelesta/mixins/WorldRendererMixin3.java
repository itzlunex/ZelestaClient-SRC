package zelesta.mixins;

import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.chunk.ChunkBuilder.BuiltChunk;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import zelesta.topka.features.module.impl.render.ChunkAnimator;

@Environment(EnvType.CLIENT)
@Mixin(
    value = {WorldRenderer.class},
    priority = 1100
)
public class WorldRendererMixin3 {
    @ModifyArg(
        method = {"renderBlockLayers"},
        require = 0,
        index = 0,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gl/DynamicUniforms$ChunkSectionsValue;<init>(Lorg/joml/Matrix4fc;IIIFII)V"
        )
    )
    private Matrix4fc zelesta$animateSection(Matrix4fc matrix4fc, @Local BuiltChunk builtChunk) {
        if (matrix4fc instanceof Matrix4f matrix) {
            ChunkAnimator.animate(builtChunk, builtChunk.getOrigin(), matrix);
        }

        return matrix4fc;
    }
}

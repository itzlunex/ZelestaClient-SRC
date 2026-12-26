package zelesta.mixins;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.memory.ObjectAllocator;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.cars.CarRenderer;

@Environment(EnvType.CLIENT)
@Mixin({WorldRenderer.class})
public abstract class WorldRendererMixin2 {
    @Inject(
        method = {"render"},
        at = {@At("HEAD")}
    )
    private void zelesta$cars_mountWorldStart(
        ObjectAllocator objectAllocator,
        RenderTickCounter renderTickCounter,
        boolean var3,
        Camera camera,
        Matrix4f matrix,
        Matrix4f matrix2,
        Matrix4f matrix3,
        GpuBufferSlice gpuBufferSlice,
        Vector4f vector4f,
        boolean var10,
        CallbackInfo ci
    ) {
        CarRenderer.beginWorld();
        CarRenderer.frameMatrices(matrix, matrix2);
    }

    @Inject(
        method = {"render"},
        at = {@At("RETURN")}
    )
    private void zelesta$cars_mountWorldEnd(CallbackInfo ci) {
        CarRenderer.endWorld();
    }
}

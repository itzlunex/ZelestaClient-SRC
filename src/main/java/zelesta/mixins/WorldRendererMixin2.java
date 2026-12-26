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
        ObjectAllocator var1,
        RenderTickCounter var2,
        boolean var3,
        Camera var4,
        Matrix4f var5,
        Matrix4f var6,
        Matrix4f var7,
        GpuBufferSlice var8,
        Vector4f var9,
        boolean var10,
        CallbackInfo var11
    ) {
        CarRenderer.beginWorld();
        CarRenderer.frameMatrices(var5, var6);
    }

    @Inject(
        method = {"render"},
        at = {@At("RETURN")}
    )
    private void zelesta$cars_mountWorldEnd(CallbackInfo var1) {
        CarRenderer.endWorld();
    }
}

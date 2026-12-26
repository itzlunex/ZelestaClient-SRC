package zelesta.hudmixins;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.IndexType;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.ScreenRect;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import zelesta.topka.other.utils.render.GuiPrimitives;
import zelesta.topka.other.utils.render.Unnamed_Dj;

@Environment(EnvType.CLIENT)
@Mixin({GuiRenderer.class})
public abstract class GuiRendererMixin {
    @Unique
    private static final RenderPipeline MINEE_HUD_ITEM = RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
        .withLocation(Identifier.of("client", "pipeline/hud_item"))
        .withFragmentShader(Identifier.of("client", "core/hud_item"))
        .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
        .build();
    @Shadow
    @Final
    private List<?> preparations;

    @Inject(
        method = {"endBuffer"},
        at = {@At("HEAD")}
    )
    private void minee$rememberMarkers(BufferBuilder bufferBuilder, RenderPipeline renderPipeline, TextureSetup textureSetup, @Nullable ScreenRect screenRect, CallbackInfo ci) {
        GuiPrimitives.onRecordMesh(renderPipeline, this.preparations.size());
    }

    @WrapOperation(
        method = {"renderPreparedDraws"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/render/GuiRenderer;render(Ljava/util/function/Supplier;Lnet/minecraft/client/gl/Framebuffer;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBuffer;Lcom/mojang/blaze3d/vertex/VertexFormat$IndexType;II)V"
        )}
    )
    private void minee$drawAroundMarkers(
        GuiRenderer guiRenderer,
        Supplier<String> supplier,
        Framebuffer framebuffer,
        GpuBufferSlice gpuBufferSlice,
        GpuBufferSlice gpuBufferSlice2,
        GpuBuffer gpuBuffer,
        IndexType indexType,
        int var8,
        int var9,
        Operation<Void> operation
    ) {
        if (!GuiPrimitives.hasRuns()) {
            operation.call(new Object[]{guiRenderer, supplier, framebuffer, gpuBufferSlice, gpuBufferSlice2, gpuBuffer, indexType, var8, var9});
        } else {
            int i = var8;
            GuiPrimitives.beginSharedPass(var8, var9);

            try {
                for (int j = var8; j < var9; j++) {
                    List list = GuiPrimitives.runAt(j);
                    if (list != null) {
                        if (i < j) {
                            operation.call(new Object[]{guiRenderer, supplier, framebuffer, gpuBufferSlice, gpuBufferSlice2, gpuBuffer, indexType, i, j});
                        }

                        GuiPrimitives.run(list, framebuffer);
                        i = j + 1;
                    }
                }

                if (i < var9) {
                    operation.call(new Object[]{guiRenderer, supplier, framebuffer, gpuBufferSlice, gpuBufferSlice2, gpuBuffer, indexType, i, var9});
                }
            } finally {
                GuiPrimitives.endSharedPass();
            }
        }
    }

    @WrapOperation(
        method = {"render(Ljava/util/function/Supplier;Lnet/minecraft/client/gl/Framebuffer;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBuffer;Lcom/mojang/blaze3d/vertex/VertexFormat$IndexType;II)V"},
        at = {@At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/blaze3d/textures/GpuTextureView;Ljava/util/OptionalInt;Lcom/mojang/blaze3d/textures/GpuTextureView;Ljava/util/OptionalDouble;)Lcom/mojang/blaze3d/systems/RenderPass;"
        )},
        require = 1
    )
    private RenderPass minee$openSharedPass(
        CommandEncoder commandEncoder, Supplier<String> supplier, GpuTextureView gpuTextureView, OptionalInt optionalInt, GpuTextureView gpuTextureView2, OptionalDouble optionalDouble, Operation<RenderPass> operation
    ) {
        return GuiPrimitives.sharedPass(() -> (RenderPass)operation.call(new Object[]{commandEncoder, supplier, gpuTextureView, optionalInt, gpuTextureView2, optionalDouble}));
    }

    @WrapWithCondition(
        method = {"render(Ljava/util/function/Supplier;Lnet/minecraft/client/gl/Framebuffer;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBuffer;Lcom/mojang/blaze3d/vertex/VertexFormat$IndexType;II)V"},
        at = {@At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderPass;close()V"
        )},
        require = 1
    )
    private boolean minee$keepSharedPass(RenderPass renderPass) {
        return !GuiPrimitives.isShared(renderPass);
    }

    @ModifyArgs(
        method = {"prepareItem"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/render/state/TexturedQuadGuiElementRenderState;<init>(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/texture/TextureSetup;Lorg/joml/Matrix3x2f;IIIIFFFFILnet/minecraft/client/gui/ScreenRect;Lnet/minecraft/client/gui/ScreenRect;)V"
        )
    )
    private void minee$prepareHudItem(Args args, @Local(argsOnly = true) ItemGuiElementRenderState itemGuiElementRenderState) {
        float f = ((Unnamed_Dj.Callback_az)(Object)itemGuiElementRenderState).minee$alpha();
        if (!(f < 0.0F)) {
            if (f < 0.999F) {
                args.set(11, Unnamed_Dj.blitColor(f));
            }

            Matrix3x2f matrix3x2f = itemGuiElementRenderState.pose();
            if (Math.abs(matrix3x2f.m00() - 1.0F) > 0.001F || Math.abs(matrix3x2f.m11() - 1.0F) > 0.001F) {
                TextureSetup textureSetup = (TextureSetup)args.get(1);
                args.set(0, MINEE_HUD_ITEM);
                args.set(1, TextureSetup.of(textureSetup.texure0(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR)));
            }
        }
    }

    @Inject(
        method = {"render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V"},
        at = {@At("TAIL")}
    )
    private void minee$frameDrawn(GpuBufferSlice gpuBufferSlice, CallbackInfo ci) {
        GuiPrimitives.onGuiRendered();
    }
}

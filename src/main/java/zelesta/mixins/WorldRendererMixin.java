package zelesta.mixins;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.client.util.memory.ObjectAllocator;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.gl.PostEffectProcessor.FramebufferSet;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.hud.hud.ScreenProjection;
import zelesta.topka.features.cosmetic.CosmeticFeatureRenderer;
import zelesta.topka.features.module.impl.render.Chams;
import zelesta.topka.features.module.impl.render.LiquidArmor;
import zelesta.topka.features.module.impl.render.Removals;
import zelesta.topka.features.module.impl.render.ShaderSky;
import zelesta.topka.features.module.impl.render.TextLyrics;
import zelesta.topka.features.module.impl.render.WetWorld;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.utils.render.ArmorGlassPipeline;
import zelesta.topka.other.utils.render.FogDomeRenderer;
import zelesta.topka.other.utils.render.ShaderEspArmorRenderer;
import zelesta.topka.other.utils.render.ShaderEspModelRenderer;
import zelesta.topka.other.utils.render.ShaderSkyRenderer;

@Environment(EnvType.CLIENT)
@Mixin({WorldRenderer.class})
public class WorldRendererMixin {
    @Shadow
    @Nullable
    private Framebuffer entityOutlineFramebuffer;

    @Inject(
        method = {"drawEntityOutlinesFramebuffer"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 0
    )
    private void espCancelOutlineDraw(CallbackInfo ci) {
        if (Chams.drawsOutlines()) {
            ci.cancel();
        }
    }

    @WrapWithCondition(
        method = {"render"},
        at = {@At(
            value = "INVOKE",
            ordinal = 0,
            target = "Lnet/minecraft/client/gl/PostEffectProcessor;render(Lnet/minecraft/client/render/FrameGraphBuilder;IILnet/minecraft/client/gl/PostEffectProcessor$FramebufferSet;)V"
        )},
        require = 1
    )
    private boolean espReplaceOutlineBlur(PostEffectProcessor postEffectProcessor, FrameGraphBuilder frameGraphBuilder, int var3, int var4, FramebufferSet framebufferSet) {
        return !Chams.drawsOutlines();
    }

    @Inject(
        method = {"method_62215"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/SkyRendering;renderTopSky(I)V",
            shift = Shift.AFTER
        )},
        require = 0
    )
    private static void renderShaderSkyLayer(GpuBufferSlice gpuBufferSlice, SkyRenderState skyRenderState, SkyRendering skyRendering, CallbackInfo ci) {
        ShaderSky shaderSky = ShaderSky.getInstance();
        if (shaderSky != null && shaderSky.isEnabled()) {
            ShaderSkyRenderer.getInstance().renderSky(true, true);
            if (ShaderSkyRenderer.getInstance().defersFogDome()) {
                return;
            }
        }

        FogDomeRenderer.render(false);
    }

    @Inject(
        method = {"method_62215"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/SkyRendering;renderEndSky()V",
            shift = Shift.AFTER
        )},
        require = 0
    )
    private static void renderShaderEndSkyLayer(GpuBufferSlice gpuBufferSlice, SkyRenderState skyRenderState, SkyRendering skyRendering, CallbackInfo ci) {
        ShaderSky shaderSky = ShaderSky.getInstance();
        if (shaderSky != null && shaderSky.isEnabled()) {
            ShaderSkyRenderer.getInstance().renderSky(skyRenderState.endFlashIntensity <= 0.0F, false);
        }
    }

    @Inject(
        method = {"method_62214"},
        at = {@At(
            value = "INVOKE",
            ordinal = 0,
            shift = Shift.AFTER,
            target = "Lnet/minecraft/client/render/SectionRenderState;renderSection(Lnet/minecraft/client/render/BlockRenderLayerGroup;Lnet/minecraft/client/gl/GpuSampler;)V"
        )},
        require = 1
    )
    private void renderShaderSkyBehindTerrain(CallbackInfo ci) {
        ShaderSkyRenderer.getInstance().renderBehindTerrain();
    }

    @Inject(
        method = {"method_62214"},
        at = {@At("HEAD")}
    )
    private void beginThirdPersonItemPattern(CallbackInfo ci) {
        ArmorGlassPipeline.beginWorldPass();
        ShaderEspModelRenderer.beginWorldPass();
    }

    @Inject(
        method = {"method_62214"},
        at = {@At("RETURN")},
        require = 1
    )
    private void endArmorWorldPass(CallbackInfo ci) {
        ArmorGlassPipeline.endWorldPass();
    }

    @Inject(
        method = {"method_62214"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/TexturedRenderLayers;getBannerPatterns()Lnet/minecraft/client/render/RenderLayer;",
            ordinal = 0
        )}
    )
    private void drawThirdPersonItemPattern(CallbackInfo ci) {
        ShaderEspModelRenderer.endWorldPass();
    }

    @Inject(
        method = {"method_62214"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/command/RenderDispatcher;render()V",
            ordinal = 0
        )},
        require = 1
    )
    private void prepareArmorRendering(CallbackInfo ci) {
        ShaderEspArmorRenderer.prepareArmorFramebuffer();
        ArmorGlassPipeline.captureScene();
    }

    @Inject(
        method = {"render"},
        at = {@At("HEAD")},
        require = 1
    )
    private void beginModelPattern(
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
        ShaderEspArmorRenderer.beginFrame();
    }

    @Inject(
        method = {"render"},
        at = {@At("RETURN")}
    )
    private void publishWorldRenderEvent(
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
        MatrixStack matrixStack = new MatrixStack();
        Matrix4f matrix4 = new Matrix4f(matrix);
        matrixStack.multiplyPositionMatrix(new Matrix4f(matrix4));
        WetWorld wetWorld = WetWorld.getInstance();
        if (wetWorld != null && wetWorld.isEnabled()) {
            wetWorld.renderWetWorld(matrix2, vector4f, renderTickCounter.getTickProgress(true));
        }

        ScreenProjection.capture(matrix, matrix2);
        new RenderEvent(matrixStack, new Matrix4f(matrix2), renderTickCounter.getTickProgress(true)).hook();
        Chams.getInstance().customFboReference = this.entityOutlineFramebuffer;
        if (Chams.getInstance().isEnabled()) {
            Chams.getInstance().onRender3D();
        }

        LiquidArmor liquidArmor = LiquidArmor.getInstance();
        if (liquidArmor != null && liquidArmor.isEnabled()) {
            liquidArmor.onRender3D();
        }

        CosmeticFeatureRenderer.drawCapeOverOutlines(matrix);
        TextLyrics.get().renderWorld(matrix4, matrix2, renderTickCounter.getTickProgress(true));
    }

    @Inject(
        method = {"hasBlindnessOrDarkness"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onHasBlindnessOrDarkness(Camera camera, CallbackInfoReturnable<Boolean> cir) {
        if (Removals.hides("Blindness and darkness")) {
            cir.setReturnValue(false);
        }
    }

    @WrapOperation(
        method = {"fillEntityRenderStates"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/EntityRenderManager;shouldRender(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/Frustum;DDD)Z"
        )},
        require = 1
    )
    private boolean zelesta$filterEntityRender(
        EntityRenderManager entityRenderManager, Entity entity, Frustum frustum, double var4, double var6, double var8, Operation<Boolean> operation
    ) {
        EntityType type = entity.getType();
        return (type == EntityType.ARMOR_STAND || type == EntityType.TEXT_DISPLAY) && Removals.hides("Holograms")
                || (type == EntityType.ITEM_FRAME || type == EntityType.GLOW_ITEM_FRAME) && Removals.hides("Item frames")
                || type == EntityType.EXPERIENCE_BOTTLE && Removals.hides("XP bottles")
                || type == EntityType.EXPERIENCE_ORB && Removals.hides("XP orbs")
            ? false
            : (Boolean)operation.call(new Object[]{entityRenderManager, entity, frustum, var4, var6, var8});
    }
}

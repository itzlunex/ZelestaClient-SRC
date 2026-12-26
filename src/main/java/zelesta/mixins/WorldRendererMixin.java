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
    private void espCancelOutlineDraw(CallbackInfo var1) {
        if (Chams.drawsOutlines()) {
            var1.cancel();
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
    private boolean espReplaceOutlineBlur(PostEffectProcessor var1, FrameGraphBuilder var2, int var3, int var4, FramebufferSet var5) {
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
    private static void renderShaderSkyLayer(GpuBufferSlice var0, SkyRenderState var1, SkyRendering var2, CallbackInfo var3) {
        ShaderSky shadersky = ShaderSky.getInstance();
        if (shadersky != null && shadersky.isEnabled()) {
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
    private static void renderShaderEndSkyLayer(GpuBufferSlice var0, SkyRenderState var1, SkyRendering var2, CallbackInfo var3) {
        ShaderSky shadersky = ShaderSky.getInstance();
        if (shadersky != null && shadersky.isEnabled()) {
            ShaderSkyRenderer.getInstance().renderSky(var1.endFlashIntensity <= 0.0F, false);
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
    private void renderShaderSkyBehindTerrain(CallbackInfo var1) {
        ShaderSkyRenderer.getInstance().renderBehindTerrain();
    }

    @Inject(
        method = {"method_62214"},
        at = {@At("HEAD")}
    )
    private void beginThirdPersonItemPattern(CallbackInfo var1) {
        ArmorGlassPipeline.beginWorldPass();
        ShaderEspModelRenderer.beginWorldPass();
    }

    @Inject(
        method = {"method_62214"},
        at = {@At("RETURN")},
        require = 1
    )
    private void endArmorWorldPass(CallbackInfo var1) {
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
    private void drawThirdPersonItemPattern(CallbackInfo var1) {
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
    private void prepareArmorRendering(CallbackInfo var1) {
        ShaderEspArmorRenderer.prepareArmorFramebuffer();
        ArmorGlassPipeline.captureScene();
    }

    @Inject(
        method = {"render"},
        at = {@At("HEAD")},
        require = 1
    )
    private void beginModelPattern(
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
        ShaderEspArmorRenderer.beginFrame();
    }

    @Inject(
        method = {"render"},
        at = {@At("RETURN")}
    )
    private void publishWorldRenderEvent(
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
        MatrixStack matrixstack = new MatrixStack();
        Matrix4f matrix4f = new Matrix4f(var5);
        matrixstack.multiplyPositionMatrix(new Matrix4f(matrix4f));
        WetWorld wetworld = WetWorld.getInstance();
        if (wetworld != null && wetworld.isEnabled()) {
            wetworld.renderWetWorld(var6, var9, var2.getTickProgress(true));
        }

        ScreenProjection.capture(var5, var6);
        new RenderEvent(matrixstack, new Matrix4f(var6), var2.getTickProgress(true)).hook();
        Chams.getInstance().customFboReference = this.entityOutlineFramebuffer;
        if (Chams.getInstance().isEnabled()) {
            Chams.getInstance().onRender3D();
        }

        LiquidArmor liquidarmor = LiquidArmor.getInstance();
        if (liquidarmor != null && liquidarmor.isEnabled()) {
            liquidarmor.onRender3D();
        }

        CosmeticFeatureRenderer.drawCapeOverOutlines(var5);
        TextLyrics.get().renderWorld(matrix4f, var6, var2.getTickProgress(true));
    }

    @Inject(
        method = {"hasBlindnessOrDarkness"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onHasBlindnessOrDarkness(Camera var1, CallbackInfoReturnable<Boolean> var2) {
        if (Removals.hides("Blindness and darkness")) {
            var2.setReturnValue(false);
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
        EntityRenderManager var1, Entity var2, Frustum var3, double var4, double var6, double var8, Operation<Boolean> var10
    ) {
        EntityType entitytype = var2.getType();
        return (entitytype == EntityType.ARMOR_STAND || entitytype == EntityType.TEXT_DISPLAY) && Removals.hides("Holograms")
                || (entitytype == EntityType.ITEM_FRAME || entitytype == EntityType.GLOW_ITEM_FRAME) && Removals.hides("Item frames")
                || entitytype == EntityType.EXPERIENCE_BOTTLE && Removals.hides("XP bottles")
                || entitytype == EntityType.EXPERIENCE_ORB && Removals.hides("XP orbs")
            ? false
            : (Boolean)var10.call(new Object[]{var1, var2, var3, var4, var6, var8});
    }
}

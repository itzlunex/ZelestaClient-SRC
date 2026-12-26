package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.render.ProjectionMatrix3;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.fog.FogRenderer.FogType;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.combat.BackTrack;
import zelesta.topka.features.module.impl.player.FreeCam;
import zelesta.topka.features.module.impl.render.AspectRatio;
import zelesta.topka.features.module.impl.render.EchoHand;
import zelesta.topka.features.module.impl.render.ItemChams;
import zelesta.topka.features.module.impl.render.KillEffect;
import zelesta.topka.features.module.impl.render.MotionBlur;
import zelesta.topka.features.module.impl.render.Removals;
import zelesta.topka.features.module.impl.render.Zoom;
import zelesta.topka.other.inventorypreset.InventoryPresetOverlay;
import zelesta.topka.other.manager.event_impl.GlassHandsRenderEvent;
import zelesta.topka.other.screen.HudDragManager;
import zelesta.topka.other.screen.InputOverlay;
import zelesta.topka.other.utils.player.BlockBreaker;
import zelesta.topka.other.utils.render.HandEffectsPipeline;
import zelesta.topka.other.utils.render.Unnamed_Ddm;

@Environment(EnvType.CLIENT)
@Mixin({GameRenderer.class})
public abstract class GameRendererMixin {
    @Shadow
    @Final
    private MinecraftClient client;
    @Shadow
    @Final
    private GuiRenderer guiRenderer;
    @Shadow
    @Final
    private FogRenderer fogRenderer;
    @Shadow
    @Final
    GuiRenderState guiState;
    @Shadow
    @Final
    private Camera camera;
    @Unique
    private boolean zelesta$capturingHands;

    @Inject(
        method = {"close"},
        at = {@At("RETURN")}
    )
    private void onClose(CallbackInfo var1) {
        if (Client.get() != null && Client.get().render2D() != null) {
            Client.get().render2D().close();
        }
    }

    @Inject(
        method = {"render"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;renderWithTooltip(Lnet/minecraft/client/gui/DrawContext;IIF)V"
        )},
        require = 1
    )
    private void zelesta$flushHudBelowScreen(RenderTickCounter var1, boolean var2, CallbackInfo var3) {
        if (this.client.world != null) {
            this.guiRenderer.render(this.fogRenderer.getFogBuffer(FogType.NONE));
        }
    }

    @Inject(
        method = {"render"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V",
            shift = Shift.AFTER
        )}
    )
    private void afterGuiRender(RenderTickCounter var1, boolean var2, CallbackInfo var3) {
        boolean flag = InputOverlay.isActive();
        if (!flag) {
            if (this.client.world == null || this.client.player == null) {
                return;
            }

            if (this.client.getOverlay() != null) {
                return;
            }

            if (!(this.client.currentScreen instanceof InventoryScreen)) {
                return;
            }
        }

        this.guiState.clear();
        int i = (int)this.client.mouse.getScaledX(this.client.getWindow());
        int j = (int)this.client.mouse.getScaledY(this.client.getWindow());
        float f = var1.getTickProgress(false);
        DrawContext drawcontext = new DrawContext(this.client, this.guiState, i, j);
        if (this.client.currentScreen instanceof InventoryScreen) {
            InventoryPresetOverlay.render(drawcontext, i, j);
        }

        if (flag) {
            InputOverlay.renderOverlay();
        }

        this.guiRenderer.render(this.fogRenderer.getFogBuffer(FogType.NONE));
    }

    @Inject(
        method = {"updateCrosshairTarget"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$freeCamTarget(float var1, CallbackInfo var2) {
        if (FreeCam.isActive()) {
            HitResult hitresult = FreeCam.get().cameraTarget();
            if (hitresult != null) {
                this.client.crosshairTarget = hitresult;
                this.client.targetedEntity = null;
            }
        }
    }

    @Inject(
        method = {"tiltViewWhenHurt"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$hurtCam(MatrixStack var1, float var2, CallbackInfo var3) {
        if (Removals.hides("Hurt cam") || BackTrack.get() != null && BackTrack.get().isEnabled() && BackTrack.get().isHoldingTarget()) {
            var3.cancel();
        }
    }

    @WrapOperation(
        method = {"renderWorld"},
        at = {@At(
            value = "INVOKE",
            target = "Ljava/lang/Math;max(FF)F",
            ordinal = 0
        )},
        require = 1
    )
    private float onScreenDistortion(float var1, float var2, Operation<Float> var3) {
        return (Float)var3.call(new Object[]{Removals.hides("Portal overlay") ? 0.0F : var1, Removals.hides("Nausea") ? 0.0F : var2});
    }

    @Inject(
        method = {"showFloatingItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onShowFloatingItem(ItemStack var1, CallbackInfo var2) {
        if (var1.isOf(Items.TOTEM_OF_UNDYING) && Removals.hides("Totem pop animation")) {
            var2.cancel();
        }
    }

    @Shadow
    public abstract float getFov(Camera var1, float var2, boolean var3);

    @Shadow
    public abstract float getFarPlaneDistance();

    @Inject(
        method = {"getBasicProjectionMatrix"},
        at = {@At("TAIL")},
        cancellable = true
    )
    private void zelesta$aspectRatio(float var1, CallbackInfoReturnable<Matrix4f> var2) {
        AspectRatio aspectratio = AspectRatio.get();
        if (aspectratio != null && aspectratio.isEnabled()) {
            float f = aspectratio.getRatio();
            var2.setReturnValue(new Matrix4f().perspective((float)((double)var1 * (Math.PI / 180.0)), f, 0.05F, this.getFarPlaneDistance()));
        }
    }

    @Inject(
        method = {"renderHand"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void spectator$hideHand(CallbackInfo var1) {
        if (BlockBreaker.isActive() || KillEffect.holdsCamera() || FreeCam.isActive()) {
            var1.cancel();
        }
    }

    @Shadow
    protected abstract void renderHand(float var1, boolean var2, Matrix4f var3);

    @WrapOperation(
        method = {"renderWorld"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/ProjectionMatrix3;set(IIF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
        )},
        require = 1
    )
    private GpuBufferSlice zelesta$captureHandProjection(ProjectionMatrix3 var1, int var2, int var3, float var4, Operation<GpuBufferSlice> var5) {
        HudDragManager.getInstance().beginFrame(var2, var3, var4);
        return (GpuBufferSlice)var5.call(new Object[]{var1, var2, var3, var4});
    }

    @Inject(
        method = {"getFov"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void zelesta$zoomFov(Camera var1, float var2, boolean var3, CallbackInfoReturnable<Float> var4) {
        Zoom zoom = Zoom.get();
        if (zoom != null && zoom.isEnabled()) {
            var4.setReturnValue(zoom.apply(var4.getReturnValueF()));
        }
    }

    @Inject(
        method = {"renderHand"},
        at = {@At("RETURN")}
    )
    private void zelesta$handEffectsPost(float var1, boolean var2, Matrix4f var3, CallbackInfo var4) {
        if ((ItemChams.get().usesPatternPipeline() || EchoHand.get().isEnabled())
            && !this.zelesta$capturingHands
            && this.client.options.getPerspective().isFirstPerson()) {
            this.zelesta$capturingHands = true;

            try {
                HandEffectsPipeline.renderMask(() -> this.renderHand(var1, var2, var3));
            } finally {
                this.zelesta$capturingHands = false;
            }
        }
    }

    @Inject(
        method = {"renderWorld"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;draw()V",
            shift = Shift.AFTER
        )}
    )
    private void afterHandsDrawn(RenderTickCounter var1, CallbackInfo var2) {
        if (ItemChams.get().isGlassActive()) {
            new GlassHandsRenderEvent(GlassHandsRenderEvent.Phase.POST, new MatrixStack(), var1.getTickProgress(true)).hook();
        }

        if (HandEffectsPipeline.consumeMask()) {
            EchoHand echohand = EchoHand.get();
            if (echohand.isEnabled()) {
                echohand.drawPostEffect();
            }

            ItemChams itemchams = ItemChams.get();
            if (itemchams.usesPatternPipeline()) {
                itemchams.drawPostEffect();
            }
        }
    }

    @Inject(
        method = {"renderWorld"},
        at = {@At(
            value = "INVOKE_STRING",
            target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
            args = {"ldc=hand"}
        )}
    )
    public void hookWorldRender(
        RenderTickCounter var1,
        CallbackInfo var2,
        @Local(ordinal = 0) Matrix4f var3,
        @Local(ordinal = 1) Matrix4f var4,
        @Local(ordinal = 0) float var5,
        @Local MatrixStack var6
    ) {
        if (this.client.world != null && this.client.player != null) {
            MatrixStack matrixstack = new MatrixStack();
            matrixstack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(this.camera.getPitch()));
            matrixstack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(this.camera.getYaw() + 180.0F));
            Unnamed_Ddm.Inner_fo.lastProjMat.set(this.client.gameRenderer.getBasicProjectionMatrix(this.getFov(this.camera, var5, true)));
            Unnamed_Ddm.Inner_fo.lastModMat.set(RenderSystem.getModelViewMatrix());
            Unnamed_Ddm.Inner_fo.lastWorldSpaceMatrix.set(matrixstack.peek().getPositionMatrix());
            MotionBlur motionblur = MotionBlur.get();
            if (motionblur != null) {
                motionblur.renderWorld(this.camera, Unnamed_Ddm.Inner_fo.lastProjMat);
            }
        }
    }
}

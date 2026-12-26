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
    private void onClose(CallbackInfo ci) {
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
    private void zelesta$flushHudBelowScreen(RenderTickCounter renderTickCounter, boolean var2, CallbackInfo ci) {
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
    private void afterGuiRender(RenderTickCounter renderTickCounter, boolean var2, CallbackInfo ci) {
        boolean isActive = InputOverlay.isActive();
        if (!isActive) {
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
        int scaledX = (int)this.client.mouse.getScaledX(this.client.getWindow());
        int scaledY = (int)this.client.mouse.getScaledY(this.client.getWindow());
        float tickProgress = renderTickCounter.getTickProgress(false);
        DrawContext context = new DrawContext(this.client, this.guiState, scaledX, scaledY);
        if (this.client.currentScreen instanceof InventoryScreen) {
            InventoryPresetOverlay.render(context, scaledX, scaledY);
        }

        if (isActive) {
            InputOverlay.renderOverlay();
        }

        this.guiRenderer.render(this.fogRenderer.getFogBuffer(FogType.NONE));
    }

    @Inject(
        method = {"updateCrosshairTarget"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$freeCamTarget(float var1, CallbackInfo ci) {
        if (FreeCam.isActive()) {
            HitResult cameraTarget = FreeCam.get().cameraTarget();
            if (cameraTarget != null) {
                this.client.crosshairTarget = cameraTarget;
                this.client.targetedEntity = null;
            }
        }
    }

    @Inject(
        method = {"tiltViewWhenHurt"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$hurtCam(MatrixStack matrices, float var2, CallbackInfo ci) {
        if (Removals.hides("Hurt cam") || BackTrack.get() != null && BackTrack.get().isEnabled() && BackTrack.get().isHoldingTarget()) {
            ci.cancel();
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
    private float onScreenDistortion(float var1, float var2, Operation<Float> operation) {
        return (Float)operation.call(new Object[]{Removals.hides("Portal overlay") ? 0.0F : var1, Removals.hides("Nausea") ? 0.0F : var2});
    }

    @Inject(
        method = {"showFloatingItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onShowFloatingItem(ItemStack stack, CallbackInfo ci) {
        if (stack.isOf(Items.TOTEM_OF_UNDYING) && Removals.hides("Totem pop animation")) {
            ci.cancel();
        }
    }

    @Shadow
    public abstract float getFov(Camera camera, float var2, boolean var3);

    @Shadow
    public abstract float getFarPlaneDistance();

    @Inject(
        method = {"getBasicProjectionMatrix"},
        at = {@At("TAIL")},
        cancellable = true
    )
    private void zelesta$aspectRatio(float var1, CallbackInfoReturnable<Matrix4f> cir) {
        AspectRatio aspectRatio = AspectRatio.get();
        if (aspectRatio != null && aspectRatio.isEnabled()) {
            float ratio = aspectRatio.getRatio();
            cir.setReturnValue(new Matrix4f().perspective((float)((double)var1 * (Math.PI / 180.0)), ratio, 0.05F, this.getFarPlaneDistance()));
        }
    }

    @Inject(
        method = {"renderHand"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void spectator$hideHand(CallbackInfo ci) {
        if (BlockBreaker.isActive() || KillEffect.holdsCamera() || FreeCam.isActive()) {
            ci.cancel();
        }
    }

    @Shadow
    protected abstract void renderHand(float var1, boolean var2, Matrix4f matrix);

    @WrapOperation(
        method = {"renderWorld"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/ProjectionMatrix3;set(IIF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
        )},
        require = 1
    )
    private GpuBufferSlice zelesta$captureHandProjection(ProjectionMatrix3 projectionMatrix3, int var2, int var3, float var4, Operation<GpuBufferSlice> operation) {
        HudDragManager.getInstance().beginFrame(var2, var3, var4);
        return (GpuBufferSlice)operation.call(new Object[]{projectionMatrix3, var2, var3, var4});
    }

    @Inject(
        method = {"getFov"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void zelesta$zoomFov(Camera camera, float var2, boolean var3, CallbackInfoReturnable<Float> cir) {
        Zoom zoom = Zoom.get();
        if (zoom != null && zoom.isEnabled()) {
            cir.setReturnValue(zoom.apply(cir.getReturnValueF()));
        }
    }

    @Inject(
        method = {"renderHand"},
        at = {@At("RETURN")}
    )
    private void zelesta$handEffectsPost(float var1, boolean var2, Matrix4f matrix, CallbackInfo ci) {
        if ((ItemChams.get().usesPatternPipeline() || EchoHand.get().isEnabled())
            && !this.zelesta$capturingHands
            && this.client.options.getPerspective().isFirstPerson()) {
            this.zelesta$capturingHands = true;

            try {
                HandEffectsPipeline.renderMask(() -> this.renderHand(var1, var2, matrix));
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
    private void afterHandsDrawn(RenderTickCounter renderTickCounter, CallbackInfo ci) {
        if (ItemChams.get().isGlassActive()) {
            new GlassHandsRenderEvent(GlassHandsRenderEvent.Phase.POST, new MatrixStack(), renderTickCounter.getTickProgress(true)).hook();
        }

        if (HandEffectsPipeline.consumeMask()) {
            EchoHand echoHand = EchoHand.get();
            if (echoHand.isEnabled()) {
                echoHand.drawPostEffect();
            }

            ItemChams itemChams = ItemChams.get();
            if (itemChams.usesPatternPipeline()) {
                itemChams.drawPostEffect();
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
        RenderTickCounter renderTickCounter,
        CallbackInfo ci,
        @Local(ordinal = 0) Matrix4f matrix,
        @Local(ordinal = 1) Matrix4f matrix2,
        @Local(ordinal = 0) float var5,
        @Local MatrixStack matrices
    ) {
        if (this.client.world != null && this.client.player != null) {
            MatrixStack matrices2 = new MatrixStack();
            matrices2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(this.camera.getPitch()));
            matrices2.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(this.camera.getYaw() + 180.0F));
            Unnamed_Ddm.Inner_fo.lastProjMat.set(this.client.gameRenderer.getBasicProjectionMatrix(this.getFov(this.camera, var5, true)));
            Unnamed_Ddm.Inner_fo.lastModMat.set(RenderSystem.getModelViewMatrix());
            Unnamed_Ddm.Inner_fo.lastWorldSpaceMatrix.set(matrices2.peek().getPositionMatrix());
            MotionBlur motionBlur = MotionBlur.get();
            if (motionBlur != null) {
                motionBlur.renderWorld(this.camera, Unnamed_Ddm.Inner_fo.lastProjMat);
            }
        }
    }
}

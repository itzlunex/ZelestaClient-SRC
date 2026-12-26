package zelesta.mixins;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.SwingAnimationType;
import net.minecraft.component.type.SwingAnimationComponent;
import net.minecraft.util.Hand;
import net.minecraft.util.Arm;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.item.ItemDisplayContext;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.cosmetic.melee.MeleeRenderer;
import zelesta.topka.features.module.impl.render.ItemChams;
import zelesta.topka.features.module.impl.render.ItemReplacer;
import zelesta.topka.features.module.impl.render.Removals;
import zelesta.topka.features.module.impl.render.SwingAnimation;
import zelesta.topka.features.module.impl.render.ViewModel;
import zelesta.topka.other.manager.event_impl.GlassHandsRenderEvent;
import zelesta.topka.other.screen.HudDragManager;
import zelesta.topka.other.utils.render.HandEffectsPipeline;

@Environment(EnvType.CLIENT)
@Mixin({HeldItemRenderer.class})
public abstract class HeldItemRendererMixin2 {
    @WrapWithCondition(
        method = {"renderMapInOneHand"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionfc;)V",
            ordinal = 1
        )}
    )
    private boolean cancelMapRotationX(MatrixStack matrices, Quaternionfc quaternionfc) {
        return false;
    }

    @WrapWithCondition(
        method = {"renderMapInOneHand"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionfc;)V",
            ordinal = 2
        )}
    )
    private boolean cancelMapRotationY(MatrixStack matrices, Quaternionfc quaternionfc) {
        return false;
    }

    @WrapOperation(
        method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionfc;)V",
            ordinal = 0
        )},
        slice = {@Slice(
            from = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/render/item/HeldItemRenderer;getHandRenderType(Lnet/minecraft/client/network/ClientPlayerEntity;)Lnet/minecraft/client/render/item/HeldItemRenderer$HandRenderType;"
            ),
            to = @At(
                value = "FIELD",
                target = "Lnet/minecraft/client/render/item/HeldItemRenderer$HandRenderType;renderMainHand:Z"
            )
        )}
    )
    private void replacePitchRotation(MatrixStack matrices, Quaternionfc quaternionfc, Operation<Void> operation, @Local(ordinal = 3) float var4) {
        if (!Removals.hides("Hand sway")) {
            float pitch = MinecraftClient.getInstance().gameRenderer.getCamera().getPitch();
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((pitch - var4) * 0.1F));
        }
    }

    @WrapOperation(
        method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionfc;)V",
            ordinal = 1
        )},
        slice = {@Slice(
            from = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/render/item/HeldItemRenderer;getHandRenderType(Lnet/minecraft/client/network/ClientPlayerEntity;)Lnet/minecraft/client/render/item/HeldItemRenderer$HandRenderType;"
            ),
            to = @At(
                value = "FIELD",
                target = "Lnet/minecraft/client/render/item/HeldItemRenderer$HandRenderType;renderMainHand:Z"
            )
        )}
    )
    private void replaceYawRotation(MatrixStack matrices, Quaternionfc quaternionfc, Operation<Void> operation, @Local(ordinal = 4) float var4) {
        if (!Removals.hides("Hand sway")) {
            float yaw = MinecraftClient.getInstance().gameRenderer.getCamera().getYaw();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((yaw - var4) * 0.1F));
        }
    }

    @Inject(
        method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
        at = {@At("HEAD")}
    )
    private void onRenderItemPre(float tickDelta, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, ClientPlayerEntity player, int var5, CallbackInfo ci) {
        if (isHandCaptureActive()) {
            new GlassHandsRenderEvent(GlassHandsRenderEvent.Phase.PRE, matrices, tickDelta).hook();
        }
    }

    private static boolean isHandCaptureActive() {
        return ItemChams.get().isGlassActive();
    }

    @Inject(
        method = {"renderFirstPersonItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$hideHandTexture(
        AbstractClientPlayerEntity player,
        float var2,
        float var3,
        Hand hand,
        float var5,
        ItemStack stack,
        float var7,
        MatrixStack matrices,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int var10,
        CallbackInfo ci
    ) {
        if (ItemChams.get().shouldHideHandsTexture() && !HandEffectsPipeline.isRenderingMask() && !MeleeRenderer.handlesFirstPerson()) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"renderFirstPersonItem"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/util/math/MatrixStack;push()V",
            shift = Shift.AFTER,
            ordinal = 0
        )}
    )
    private void onRenderFirstPersonItem(
        AbstractClientPlayerEntity player,
        float var2,
        float var3,
        Hand hand,
        float var5,
        ItemStack stack,
        float var7,
        MatrixStack matrices,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int var10,
        CallbackInfo ci
    ) {
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        if (!MeleeRenderer.handlesFirstPerson()) {
            ViewModel viewModel = ViewModel.get();
            if (viewModel != null && viewModel.shouldApplyTransforms()) {
                HudDragManager.getInstance().capturePoseAxes(arm, matrices);
                viewModel.applyHandTranslation(matrices, arm);
            }
        }
    }

    @Inject(
        method = {"renderArmHoldingItem"},
        at = {@At("HEAD")}
    )
    private void zelesta$viewModelArm(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var3, float var4, float var5, Arm arm, CallbackInfo ci) {
        ViewModel viewModel = ViewModel.get();
        if (viewModel != null && viewModel.shouldApplyTransforms() && !MeleeRenderer.handlesFirstPerson()) {
            viewModel.applyArmScale(matrices, arm);
            float f = arm == Arm.RIGHT ? 1.0F : -1.0F;
            matrices.push();
            matrices.translate(f * 0.64F, -0.6F, -0.72F);
            HudDragManager.getInstance().updateHandBounds(arm, matrices);
            matrices.pop();
        }
    }

    @WrapOperation(
        method = {"renderFirstPersonItem"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/item/HeldItemRenderer;swingArm(FLnet/minecraft/client/util/math/MatrixStack;ILnet/minecraft/util/Arm;)V"
        )},
        require = 1
    )
    private void zelesta$holdSwingWhileEditing(HeldItemRenderer heldItemRenderer, float var2, MatrixStack matrices, int var4, Arm arm, Operation<Void> operation) {
        operation.call(new Object[]{heldItemRenderer, HudDragManager.isEditing() ? 0.0F : var2, matrices, var4, arm});
    }

    @WrapOperation(
        method = {"renderFirstPersonItem"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/component/type/SwingAnimationComponent;type()Lnet/minecraft/util/SwingAnimationType;"
        )},
        require = 1
    )
    private SwingAnimationType zelesta$replaceHeldSwing(
        SwingAnimationComponent swingAnimationComponent,
        Operation<SwingAnimationType> operation,
        @Local(argsOnly = true) AbstractClientPlayerEntity player,
        @Local(argsOnly = true) Hand preferredHand,
        @Local(argsOnly = true) ItemStack stackInHand,
        @Local(argsOnly = true) MatrixStack matrices,
        @Local(argsOnly = true,ordinal = 2) float var7,
        @Local(argsOnly = true,ordinal = 3) float var8,
        @Local Arm arm
    ) {
        if (HudDragManager.isEditing()) {
            return SwingAnimationType.NONE;
        } else {
            SwingAnimation swingAnimation = SwingAnimation.get();
            if (swingAnimation != null && swingAnimation.replacesSwing(player, preferredHand, stackInHand)) {
                swingAnimation.applyPose(matrices, arm, var7, var8);
                return SwingAnimationType.NONE;
            } else {
                return (SwingAnimationType)operation.call(new Object[]{swingAnimationComponent});
            }
        }
    }

    @WrapOperation(
        method = {"renderFirstPersonItem"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderArmHoldingItem(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;IFFLnet/minecraft/util/Arm;)V"
        )},
        require = 1
    )
    private void zelesta$holdArmSwingWhileEditing(
        HeldItemRenderer heldItemRenderer, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var4, float var5, float var6, Arm arm, Operation<Void> operation
    ) {
        operation.call(new Object[]{heldItemRenderer, matrices, orderedRenderCommandQueue, var4, var5, HudDragManager.isEditing() ? 0.0F : var6, arm});
    }

    @Inject(
        method = {"renderFirstPersonItem"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V",
            ordinal = 0
        )}
    )
    public void injectBeforeRenderCrossBowItem(
        AbstractClientPlayerEntity player,
        float var2,
        float var3,
        Hand hand,
        float var5,
        ItemStack stack,
        float var7,
        MatrixStack matrices,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int var10,
        CallbackInfo ci
    ) {
        ViewModel viewModel = ViewModel.get();
        if (viewModel.shouldApplyTransforms() && !MeleeRenderer.handlesFirstPerson()) {
            boolean flag = hand == Hand.MAIN_HAND;
            Arm arm = flag ? player.getMainArm() : player.getMainArm().getOpposite();
            viewModel.applyHandScale(matrices, arm);
            HudDragManager.getInstance().updateHandBounds(arm, matrices);
        }
    }

    @Inject(
        method = {"renderFirstPersonItem"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V",
            ordinal = 1
        )}
    )
    public void injectBeforeRenderItem(
        AbstractClientPlayerEntity player,
        float var2,
        float var3,
        Hand hand,
        float var5,
        ItemStack stack,
        float var7,
        MatrixStack matrices,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int var10,
        CallbackInfo ci
    ) {
        ViewModel viewModel = ViewModel.get();
        if (viewModel.shouldApplyTransforms() && !MeleeRenderer.handlesFirstPerson()) {
            boolean flag = hand == Hand.MAIN_HAND;
            Arm arm = flag ? player.getMainArm() : player.getMainArm().getOpposite();
            viewModel.applyHandScale(matrices, arm);
            HudDragManager.getInstance().updateHandBounds(arm, matrices);
        }
    }

    @WrapOperation(
        method = {"renderFirstPersonItem"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"
        )}
    )
    private void renderFirstPersonItemOrCosmetic(
        HeldItemRenderer heldItemRenderer,
        LivingEntity living,
        ItemStack stack,
        ItemDisplayContext itemDisplayContext,
        MatrixStack matrices,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int var7,
        Operation<Void> operation,
        @Local(ordinal = 0,argsOnly = true) AbstractClientPlayerEntity player,
        @Local(ordinal = 0,argsOnly = true) float var10
    ) {
        ItemReplacer itemReplacer = ItemReplacer.get();
        if (itemReplacer != null && itemReplacer.isEnabled() && itemReplacer.shouldReplace(player, stack)) {
            itemReplacer.renderCustomWeapon(player, stack, itemDisplayContext, matrices, orderedRenderCommandQueue, var7);
        } else {
            operation.call(new Object[]{heldItemRenderer, living, stack, itemDisplayContext, matrices, orderedRenderCommandQueue, var7});
        }
    }

    @Inject(
        method = {"renderItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onItemReplacerRender(LivingEntity living, ItemStack stack, ItemDisplayContext itemDisplayContext, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var6, CallbackInfo ci) {
        ItemReplacer itemReplacer = ItemReplacer.get();
        if (itemReplacer != null && itemReplacer.isEnabled() && itemReplacer.shouldReplace(living, stack)) {
            itemReplacer.renderCustomWeapon(living, stack, itemDisplayContext, matrices, orderedRenderCommandQueue, var6);
            ci.cancel();
        }
    }
}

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
    private boolean cancelMapRotationX(MatrixStack var1, Quaternionfc var2) {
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
    private boolean cancelMapRotationY(MatrixStack var1, Quaternionfc var2) {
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
    private void replacePitchRotation(MatrixStack var1, Quaternionfc var2, Operation<Void> var3, @Local(ordinal = 3) float var4) {
        if (!Removals.hides("Hand sway")) {
            float f = MinecraftClient.getInstance().gameRenderer.getCamera().getPitch();
            var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees((f - var4) * 0.1F));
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
    private void replaceYawRotation(MatrixStack var1, Quaternionfc var2, Operation<Void> var3, @Local(ordinal = 4) float var4) {
        if (!Removals.hides("Hand sway")) {
            float f = MinecraftClient.getInstance().gameRenderer.getCamera().getYaw();
            var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((f - var4) * 0.1F));
        }
    }

    @Inject(
        method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
        at = {@At("HEAD")}
    )
    private void onRenderItemPre(float var1, MatrixStack var2, OrderedRenderCommandQueue var3, ClientPlayerEntity var4, int var5, CallbackInfo var6) {
        if (isHandCaptureActive()) {
            new GlassHandsRenderEvent(GlassHandsRenderEvent.Phase.PRE, var2, var1).hook();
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
        AbstractClientPlayerEntity var1,
        float var2,
        float var3,
        Hand var4,
        float var5,
        ItemStack var6,
        float var7,
        MatrixStack var8,
        OrderedRenderCommandQueue var9,
        int var10,
        CallbackInfo var11
    ) {
        if (ItemChams.get().shouldHideHandsTexture() && !HandEffectsPipeline.isRenderingMask() && !MeleeRenderer.handlesFirstPerson()) {
            var11.cancel();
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
        AbstractClientPlayerEntity var1,
        float var2,
        float var3,
        Hand var4,
        float var5,
        ItemStack var6,
        float var7,
        MatrixStack var8,
        OrderedRenderCommandQueue var9,
        int var10,
        CallbackInfo var11
    ) {
        Arm arm = var4 == Hand.MAIN_HAND ? var1.getMainArm() : var1.getMainArm().getOpposite();
        if (!MeleeRenderer.handlesFirstPerson()) {
            ViewModel viewmodel = ViewModel.get();
            if (viewmodel != null && viewmodel.shouldApplyTransforms()) {
                HudDragManager.getInstance().capturePoseAxes(arm, var8);
                viewmodel.applyHandTranslation(var8, arm);
            }
        }
    }

    @Inject(
        method = {"renderArmHoldingItem"},
        at = {@At("HEAD")}
    )
    private void zelesta$viewModelArm(MatrixStack var1, OrderedRenderCommandQueue var2, int var3, float var4, float var5, Arm var6, CallbackInfo var7) {
        ViewModel viewmodel = ViewModel.get();
        if (viewmodel != null && viewmodel.shouldApplyTransforms() && !MeleeRenderer.handlesFirstPerson()) {
            viewmodel.applyArmScale(var1, var6);
            float f = var6 == Arm.RIGHT ? 1.0F : -1.0F;
            var1.push();
            var1.translate(f * 0.64F, -0.6F, -0.72F);
            HudDragManager.getInstance().updateHandBounds(var6, var1);
            var1.pop();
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
    private void zelesta$holdSwingWhileEditing(HeldItemRenderer var1, float var2, MatrixStack var3, int var4, Arm var5, Operation<Void> var6) {
        var6.call(new Object[]{var1, HudDragManager.isEditing() ? 0.0F : var2, var3, var4, var5});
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
        SwingAnimationComponent var1,
        Operation<SwingAnimationType> var2,
        @Local(argsOnly = true) AbstractClientPlayerEntity var3,
        @Local(argsOnly = true) Hand var4,
        @Local(argsOnly = true) ItemStack var5,
        @Local(argsOnly = true) MatrixStack var6,
        @Local(argsOnly = true,ordinal = 2) float var7,
        @Local(argsOnly = true,ordinal = 3) float var8,
        @Local Arm var9
    ) {
        if (HudDragManager.isEditing()) {
            return SwingAnimationType.NONE;
        } else {
            SwingAnimation swinganimation = SwingAnimation.get();
            if (swinganimation != null && swinganimation.replacesSwing(var3, var4, var5)) {
                swinganimation.applyPose(var6, var9, var7, var8);
                return SwingAnimationType.NONE;
            } else {
                return (SwingAnimationType)var2.call(new Object[]{var1});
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
        HeldItemRenderer var1, MatrixStack var2, OrderedRenderCommandQueue var3, int var4, float var5, float var6, Arm var7, Operation<Void> var8
    ) {
        var8.call(new Object[]{var1, var2, var3, var4, var5, HudDragManager.isEditing() ? 0.0F : var6, var7});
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
        AbstractClientPlayerEntity var1,
        float var2,
        float var3,
        Hand var4,
        float var5,
        ItemStack var6,
        float var7,
        MatrixStack var8,
        OrderedRenderCommandQueue var9,
        int var10,
        CallbackInfo var11
    ) {
        ViewModel viewmodel = ViewModel.get();
        if (viewmodel.shouldApplyTransforms() && !MeleeRenderer.handlesFirstPerson()) {
            boolean flag = var4 == Hand.MAIN_HAND;
            Arm arm = flag ? var1.getMainArm() : var1.getMainArm().getOpposite();
            viewmodel.applyHandScale(var8, arm);
            HudDragManager.getInstance().updateHandBounds(arm, var8);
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
        AbstractClientPlayerEntity var1,
        float var2,
        float var3,
        Hand var4,
        float var5,
        ItemStack var6,
        float var7,
        MatrixStack var8,
        OrderedRenderCommandQueue var9,
        int var10,
        CallbackInfo var11
    ) {
        ViewModel viewmodel = ViewModel.get();
        if (viewmodel.shouldApplyTransforms() && !MeleeRenderer.handlesFirstPerson()) {
            boolean flag = var4 == Hand.MAIN_HAND;
            Arm arm = flag ? var1.getMainArm() : var1.getMainArm().getOpposite();
            viewmodel.applyHandScale(var8, arm);
            HudDragManager.getInstance().updateHandBounds(arm, var8);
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
        HeldItemRenderer var1,
        LivingEntity var2,
        ItemStack var3,
        ItemDisplayContext var4,
        MatrixStack var5,
        OrderedRenderCommandQueue var6,
        int var7,
        Operation<Void> var8,
        @Local(ordinal = 0,argsOnly = true) AbstractClientPlayerEntity var9,
        @Local(ordinal = 0,argsOnly = true) float var10
    ) {
        ItemReplacer itemreplacer = ItemReplacer.get();
        if (itemreplacer != null && itemreplacer.isEnabled() && itemreplacer.shouldReplace(var9, var3)) {
            itemreplacer.renderCustomWeapon(var9, var3, var4, var5, var6, var7);
        } else {
            var8.call(new Object[]{var1, var2, var3, var4, var5, var6, var7});
        }
    }

    @Inject(
        method = {"renderItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onItemReplacerRender(LivingEntity var1, ItemStack var2, ItemDisplayContext var3, MatrixStack var4, OrderedRenderCommandQueue var5, int var6, CallbackInfo var7) {
        ItemReplacer itemreplacer = ItemReplacer.get();
        if (itemreplacer != null && itemreplacer.isEnabled() && itemreplacer.shouldReplace(var1, var2)) {
            itemreplacer.renderCustomWeapon(var1, var2, var3, var4, var5, var6);
            var7.cancel();
        }
    }
}

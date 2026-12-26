package zelesta.mixins;

import java.util.WeakHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.ItemPhysics;

@Environment(EnvType.CLIENT)
@Mixin({ItemEntityRenderer.class})
public class ItemEntityRendererMixin {
    @Unique
    private static final java.util.Map<ItemEntityRenderState, Boolean> zelesta$groundState = new WeakHashMap<>();

    @Inject(
        method = {"updateRenderState"},
        at = {@At("TAIL")}
    )
    private void zelesta$captureGround(ItemEntity var1, ItemEntityRenderState var2, float var3, CallbackInfo var4) {
        zelesta$groundState.put(var2, var1.isOnGround());
    }

    @ModifyArg(
        method = {"render"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/util/math/MatrixStack;translate(FFF)V"
        ),
        index = 1
    )
    private float zelesta$cancelBob(float var1) {
        return zelesta$physicsOn() ? 0.0F : var1;
    }

    @Redirect(
        method = {"render"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/ItemEntity;getRotation(FF)F"
        )
    )
    private static float zelesta$cancelSpin(float var0, float var1, ItemEntityRenderState var2, MatrixStack var3, OrderedRenderCommandQueue var4, CameraRenderState var5) {
        return zelesta$physicsOn() ? 0.0F : ItemEntity.getRotation(var0, var1);
    }

    @Inject(
        method = {"render"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/ItemEntityRenderer;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/ItemStackEntityRenderState;Lnet/minecraft/util/math/random/Random;Lnet/minecraft/util/math/Box;)V"
        )}
    )
    private void zelesta$applyPhysics(ItemEntityRenderState var1, MatrixStack var2, OrderedRenderCommandQueue var3, CameraRenderState var4, CallbackInfo var5) {
        if (zelesta$physicsOn()) {
            ItemPhysics itemphysics = ItemPhysics.get();
            if (itemphysics.reduceSize.getValue()) {
                float f = itemphysics.groundScale.getValue();
                var2.scale(f, f, f);
            }

            boolean flag = zelesta$groundState.getOrDefault(var1, Boolean.FALSE);
            if (flag && itemphysics.laysOnGround()) {
                var2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            } else if (!flag && itemphysics.spinsInAir()) {
                var2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var1.age * 30.0F * itemphysics.spinSpeed.getValue() % 360.0F));
            }
        }
    }

    @Unique
    private static boolean zelesta$physicsOn() {
        ItemPhysics itemphysics = ItemPhysics.get();
        return itemphysics != null && itemphysics.isEnabled();
    }
}

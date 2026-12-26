package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.input.Input;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.manager.event_impl.InputEvent;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;

@Environment(EnvType.CLIENT)
@Mixin({KeyboardInput.class})
public abstract class KeyboardInputMixin extends Input {
    @Shadow
    @Final
    private GameOptions settings;

    @ModifyExpressionValue(
        method = {"tick"},
        at = {@At(
            value = "NEW",
            target = "(ZZZZZZZ)Lnet/minecraft/util/PlayerInput;"
        )}
    )
    private PlayerInput tickHook(PlayerInput var1) {
        InputEvent inputevent = new InputEvent(var1);
        inputevent.hook();
        return inputevent.getInput();
    }

    @Unique
    private float abobaGetMovementMultiplier(boolean var1, boolean var2) {
        if (var1 == var2) {
            return 0.0F;
        } else {
            return var1 ? 1.0F : -1.0F;
        }
    }

    @Inject(
        method = {"tick"},
        at = {@At(
            value = "FIELD",
            target = "Lnet/minecraft/client/input/KeyboardInput;playerInput:Lnet/minecraft/util/PlayerInput;",
            ordinal = 0,
            shift = Shift.AFTER
        )},
        cancellable = true
    )
    public void injectInputEvent(CallbackInfo var1) {
        MoveInputEvent moveinputevent = new MoveInputEvent(
            this.playerInput,
            this.abobaGetMovementMultiplier(this.playerInput.forward(), this.playerInput.backward()),
            this.abobaGetMovementMultiplier(this.playerInput.left(), this.playerInput.right())
        );
        moveinputevent.hook();
        if (!moveinputevent.isCancelled()) {
            float f = moveinputevent.getForward();
            float f1 = moveinputevent.getStrafe();
            this.movementVector = new Vec2f(f1, f).normalize();
            this.playerInput = new PlayerInput(
                f > 0.0F,
                f < 0.0F,
                f1 > 0.0F,
                f1 < 0.0F,
                moveinputevent.getInput().jump(),
                moveinputevent.getInput().sneak(),
                moveinputevent.getInput().sprint()
            );
            var1.cancel();
        }
    }
}

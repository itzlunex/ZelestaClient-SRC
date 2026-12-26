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
    private PlayerInput tickHook(PlayerInput input) {
        InputEvent inputEvent = new InputEvent(input);
        inputEvent.hook();
        return inputEvent.getInput();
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
    public void injectInputEvent(CallbackInfo ci) {
        MoveInputEvent moveInputEvent = new MoveInputEvent(
            this.playerInput,
            this.abobaGetMovementMultiplier(this.playerInput.forward(), this.playerInput.backward()),
            this.abobaGetMovementMultiplier(this.playerInput.left(), this.playerInput.right())
        );
        moveInputEvent.hook();
        if (!moveInputEvent.isCancelled()) {
            float forward = moveInputEvent.getForward();
            float strafe = moveInputEvent.getStrafe();
            this.movementVector = new Vec2f(strafe, forward).normalize();
            this.playerInput = new PlayerInput(
                forward > 0.0F,
                forward < 0.0F,
                strafe > 0.0F,
                strafe < 0.0F,
                moveInputEvent.getInput().jump(),
                moveInputEvent.getInput().sneak(),
                moveInputEvent.getInput().sprint()
            );
            ci.cancel();
        }
    }
}

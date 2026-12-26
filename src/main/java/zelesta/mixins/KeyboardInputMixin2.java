package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.input.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.cars.CarController;

@Environment(EnvType.CLIENT)
@Mixin({KeyboardInput.class})
public abstract class KeyboardInputMixin2 extends Input {
    @Inject(
        method = {"tick"},
        at = {@At("TAIL")}
    )
    private void zelesta$cars_mountThrottle(CallbackInfo var1) {
        if (CarController.driving()) {
            if (!CarController.controlsAvailable(MinecraftClient.getInstance())) {
                this.movementVector = Vec2f.ZERO;
            } else if (CarController.entering()) {
                this.movementVector = new Vec2f(0.0F, 1.0F);
                this.playerInput = new PlayerInput(false, false, false, false, false, false, false);
            } else {
                float f = (float)((this.playerInput.forward() ? 1 : 0) - (this.playerInput.backward() ? 1 : 0));
                float f1 = CarController.pedal(f);
                this.movementVector = new Vec2f(0.0F, Float.isFinite(f1) ? Math.clamp(f1, -1.0F, 1.0F) : 0.0F);
                PlayerInput playerinput = this.playerInput;
                this.playerInput = new PlayerInput(
                    playerinput.forward(),
                    playerinput.backward(),
                    false,
                    false,
                    playerinput.jump() || CarController.wantsHop(),
                    playerinput.sneak(),
                    playerinput.sprint() || f > 0.0F
                );
            }
        }
    }
}

package zelesta.mixins;

import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.utils.other.TimerSpeed;

@Environment(EnvType.CLIENT)
@Mixin(
    targets = {"net/minecraft/client/render/RenderTickCounter$Dynamic"}
)
public class DynamicMixin implements TimerSpeed {
    @Unique
    private float speed = 1.0F;

    @Inject(
        method = {"<init>"},
        at = {@At("RETURN")}
    )
    private void zelesta$initSpeed(float var1, long var2, FloatUnaryOperator var4, CallbackInfo var5) {
        this.speed = 1.0F;
    }

    @Override
    public float getSpeed() {
        return this.speed <= 0.05F ? 1.0F : this.speed;
    }

    @Override
    public void setSpeed(float var1) {
        this.speed = var1 <= 0.05F ? 1.0F : var1;
    }

    @Redirect(
        method = {"beginRenderTick(J)I"},
        at = @At(
            value = "INVOKE",
            target = "Lit/unimi/dsi/fastutil/floats/FloatUnaryOperator;apply(F)F"
        )
    )
    private float applySpeedToDelta(FloatUnaryOperator var1, float var2) {
        float f = this.speed <= 0.05F ? 1.0F : this.speed;
        return var1.apply(var2) / f;
    }
}

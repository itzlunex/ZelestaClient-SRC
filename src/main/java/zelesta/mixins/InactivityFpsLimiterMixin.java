package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.InactivityFpsLimiter;
import net.minecraft.client.option.InactivityFpsLimiter.LimitReason;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.other.boot.BootManager;
import zelesta.topka.other.screen.GlassWidgets;

@Environment(EnvType.CLIENT)
@Mixin({InactivityFpsLimiter.class})
public abstract class InactivityFpsLimiterMixin {
    @Shadow
    @Final
    private MinecraftClient client;
    @Shadow
    private int maxFps;

    @Shadow
    public abstract LimitReason getLimitReason();

    @Inject(
        method = {"update"},
        at = {@At("RETURN")},
        cancellable = true,
        require = 1
    )
    private void zelesta$menuAtRefreshRate(CallbackInfoReturnable<Integer> cir) {
        if (this.getLimitReason() == LimitReason.OUT_OF_LEVEL_MENU && (GlassWidgets.enabled() || BootManager.holdsMusic(this.client))) {
            cir.setReturnValue(Math.min(this.maxFps, Math.max((Integer)cir.getReturnValue(), this.client.getWindow().getRefreshRate())));
        }
    }
}

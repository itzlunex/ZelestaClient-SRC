package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.OrderedText;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.client.gui.hud.ChatHud.Backend;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.render.Animations;

@Environment(EnvType.CLIENT)
@Mixin(
    targets = {"net/minecraft/client/gui/hud/ChatHud$1"}
)
public abstract class ChatHudMessageConsumerMixin {
    @WrapOperation(
        method = {"accept"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/hud/ChatHud$Backend;text(IFLnet/minecraft/text/OrderedText;)Z"
        )},
        require = 0
    )
    private boolean zelesta$animateMessage(
        Backend var1, int var2, float var3, OrderedText var4, Operation<Boolean> var5, @Local(argsOnly = true,ordinal = 0) Visible var6
    ) {
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (animations != null && animations.isEnabled() && animations.messages.getValue() && minecraftclient.world != null) {
            float f = (float)minecraftclient.inGameHud.getTicks() + minecraftclient.getRenderTickCounter().getTickProgress(false);
            float f1 = Math.min(1.0F, Math.max(0.0F, (f - (float)var6.addedTime()) / animations.messagesDuration()));
            float f2 = 1.0F - (float)Math.pow(2.0, (double)(-10.0F * f1));
            int i = Math.round((1.0F - f2) * 8.0F);
            return (Boolean)var5.call(new Object[]{var1, var2 - i, var3 * f2, var4});
        } else {
            return (Boolean)var5.call(new Object[]{var1, var2, var3, var4});
        }
    }
}

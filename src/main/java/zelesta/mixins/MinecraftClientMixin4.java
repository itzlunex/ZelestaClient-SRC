package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.impl.combat.AutoGApple;
import zelesta.topka.features.module.impl.movement.SuperFirework;
import zelesta.topka.features.module.impl.player.MultiTask;
import zelesta.topka.features.module.impl.player.NoDelay;
import zelesta.topka.features.module.impl.player.NoInteract;
import zelesta.topka.features.module.impl.utils.Panic;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.screen.GlassWidgets;
import zelesta.topka.other.screen.StyledVideoOptionsScreen;

@Environment(EnvType.CLIENT)
@Mixin({MinecraftClient.class})
public abstract class MinecraftClientMixin4 {
    @Unique
    private static final String SODIUM_VIDEO_SCREEN = "net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen";
    @Shadow
    public Screen currentScreen;
    @Shadow
    public ClientPlayerEntity player;
    @Shadow
    @Final
    public GameOptions options;
    @Shadow
    public int itemUseCooldown;

    @Shadow
    protected abstract boolean doAttack();

    @Inject(
        method = {"tick"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$postTick(CallbackInfo var1) {
        new TickEvent().hook();
    }

    @Inject(
        method = {"getWindowTitle"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$windowTitle(CallbackInfoReturnable<String> var1) {
        if (!Panic.isPanicActive()) {
            var1.setReturnValue("lunexsolutions.lol");
        }
    }

    @ModifyVariable(
        method = {"setScreen"},
        at = @At("HEAD"),
        argsOnly = true,
        require = 1
    )
    private Screen zelesta$ownSodiumScreen(Screen var1) {
        return (Screen)(var1 != null
                && GlassWidgets.enabled()
                && "net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen".equals(var1.getClass().getName())
            ? new StyledVideoOptionsScreen(this.currentScreen)
            : var1);
    }

    @Inject(
        method = {"doItemUse"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$longerRocket(CallbackInfo var1) {
        SuperFirework superfirework = Modules.get(SuperFirework.class);
        if (superfirework != null) {
            superfirework.selectLongerRocket();
        }
    }

    @Inject(
        method = {"doItemUse"},
        at = {@At("RETURN")},
        require = 1
    )
    private void zelesta$skipUseDelay(CallbackInfo var1) {
        NoDelay nodelay = NoDelay.get();
        if (nodelay != null && this.player != null && nodelay.skipsUseDelay(this.player)) {
            this.itemUseCooldown = 0;
        }
    }

    @WrapOperation(
        method = {"doItemUse"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"
        )},
        require = 1
    )
    private ActionResult zelesta$noInteract(
        ClientPlayerInteractionManager var1, ClientPlayerEntity var2, Hand var3, BlockHitResult var4, Operation<ActionResult> var5
    ) {
        NoInteract nointeract = NoInteract.get();
        return nointeract != null && nointeract.isEnabled()
            ? nointeract.interact(var2, var3, var4, () -> var5.call(var1, var2, var3, var4))
            : var5.call(var1, var2, var3, var4);
    }

    @ModifyExpressionValue(
        method = {"doItemUse"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;isBreakingBlock()Z"
        )},
        require = 1
    )
    private boolean zelesta$useWhileMining(boolean var1) {
        return var1 && !MultiTask.active();
    }

    @ModifyExpressionValue(
        method = {"handleBlockBreaking"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"
        )},
        require = 1
    )
    private boolean zelesta$mineWhileUsing(boolean var1) {
        return var1 && !MultiTask.active();
    }

    @Inject(
        method = {"handleInputEvents"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z",
            ordinal = 0
        )},
        require = 1
    )
    private void zelesta$attackWhileUsing(CallbackInfo var1) {
        if (this.player.isUsingItem() && MultiTask.keepsAttackInput()) {
            while (this.options.attackKey.wasPressed()) {
                this.doAttack();
            }
        }
    }

    @ModifyExpressionValue(
        method = {"handleInputEvents"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/option/KeyBinding;isPressed()Z",
            ordinal = 2
        )},
        require = 1
    )
    private boolean zelesta$keepEatingGapple(boolean var1) {
        return var1 || AutoGApple.get().isUsingGapple();
    }
}

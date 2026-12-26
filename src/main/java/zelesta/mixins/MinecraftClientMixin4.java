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
    private void zelesta$postTick(CallbackInfo ci) {
        new TickEvent().hook();
    }

    @Inject(
        method = {"getWindowTitle"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$windowTitle(CallbackInfoReturnable<String> cir) {
        if (!Panic.isPanicActive()) {
            cir.setReturnValue("lunexsolutions.lol");
        }
    }

    @ModifyVariable(
        method = {"setScreen"},
        at = @At("HEAD"),
        argsOnly = true,
        require = 1
    )
    private Screen zelesta$ownSodiumScreen(Screen screen) {
        return (Screen)(screen != null
                && GlassWidgets.enabled()
                && "net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen".equals(screen.getClass().getName())
            ? new StyledVideoOptionsScreen(this.currentScreen)
            : screen);
    }

    @Inject(
        method = {"doItemUse"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$longerRocket(CallbackInfo ci) {
        SuperFirework superFirework = Modules.get(SuperFirework.class);
        if (superFirework != null) {
            superFirework.selectLongerRocket();
        }
    }

    @Inject(
        method = {"doItemUse"},
        at = {@At("RETURN")},
        require = 1
    )
    private void zelesta$skipUseDelay(CallbackInfo ci) {
        NoDelay noDelay = NoDelay.get();
        if (noDelay != null && this.player != null && noDelay.skipsUseDelay(this.player)) {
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
        ClientPlayerInteractionManager clientPlayerInteractionManager, ClientPlayerEntity player, Hand hand, BlockHitResult hit, Operation<ActionResult> operation
    ) {
        NoInteract noInteract = NoInteract.get();
        return noInteract != null && noInteract.isEnabled()
            ? noInteract.interact(player, hand, hit, () -> operation.call(clientPlayerInteractionManager, player, hand, hit))
            : operation.call(clientPlayerInteractionManager, player, hand, hit);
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
    private void zelesta$attackWhileUsing(CallbackInfo ci) {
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

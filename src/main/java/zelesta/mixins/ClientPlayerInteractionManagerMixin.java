package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.ActionResult.Success;
import net.minecraft.util.ActionResult.SwingSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.combat.AntiTrap;
import zelesta.topka.features.module.impl.combat.PearlFeint;
import zelesta.topka.features.module.impl.combat.aura.neuro.NeuroDummy;
import zelesta.topka.features.module.impl.player.NoDelay;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.InteractBlockEvent;
import zelesta.topka.other.manager.event_impl.UseItemEvent;
import zelesta.topka.other.manager.rotation.InteractItemAccess;
import zelesta.topka.other.manager.rotation.Rotation;

@Environment(EnvType.CLIENT)
@Mixin({ClientPlayerInteractionManager.class})
public abstract class ClientPlayerInteractionManagerMixin implements InteractItemAccess {
    @Unique
    private Rotation zelesta$itemUseRotation;

    @Shadow
    public abstract ActionResult interactItem(PlayerEntity var1, Hand var2);

    @Override
    public ActionResult zelesta$interactItemWithRotation(PlayerEntity var1, Hand var2, Rotation var3) {
        Rotation rotation = this.zelesta$itemUseRotation;
        this.zelesta$itemUseRotation = var3;

        ActionResult actionresult;
        try {
            actionresult = this.interactItem(var1, var2);
        } finally {
            this.zelesta$itemUseRotation = rotation;
        }

        return actionresult;
    }

    @ModifyExpressionValue(
        method = {"method_41929"},
        at = {@At(
            value = "NEW",
            target = "(Lnet/minecraft/util/Hand;IFF)Lnet/minecraft/network/packet/c2s/play/PlayerInteractItemC2SPacket;"
        )},
        require = 1
    )
    private PlayerInteractItemC2SPacket zelesta$applyItemUseRotation(PlayerInteractItemC2SPacket var1) {
        PearlFeint pearlfeint = PearlFeint.get();
        if (pearlfeint != null && pearlfeint.isEnabled()) {
            pearlfeint.observeItemUse(var1.getHand());
        }

        Rotation rotation = this.zelesta$itemUseRotation;
        if (rotation == null) {
            return var1;
        } else {
            this.zelesta$itemUseRotation = null;
            return new PlayerInteractItemC2SPacket(var1.getHand(), var1.getSequence(), rotation.yaw, rotation.pitch);
        }
    }

    @ModifyExpressionValue(
        method = {"updateBlockBreakingProgress"},
        at = {@At(
            value = "FIELD",
            target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;blockBreakingCooldown:I",
            opcode = 180,
            ordinal = 0
        )},
        require = 1
    )
    private int zelesta$skipBlockBreakDelay(int var1) {
        NoDelay nodelay = NoDelay.get();
        return nodelay != null && nodelay.isEnabled() && nodelay.blockBreak.getValue() ? 0 : var1;
    }

    @Inject(
        method = {"interactItem"},
        at = {@At("RETURN")}
    )
    public void interactItemHook(PlayerEntity var1, Hand var2, CallbackInfoReturnable<ActionResult> var3) {
        if (var3.getReturnValue() instanceof Success success && !success.swingSource().equals(SwingSource.CLIENT)) {
            UseItemEvent useitemevent = new UseItemEvent((byte)0);
            useitemevent.hook();
        }
    }

    @Inject(
        method = {"attackEntity"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onAttackEntity(PlayerEntity var1, Entity var2, CallbackInfo var3) {
        if (var2 instanceof NeuroDummy neurodummy) {
            neurodummy.hit(var1);
            var3.cancel();
        } else if (AntiTrap.shouldIgnore(var2)) {
            var3.cancel();
        } else {
            AttackEvent attackevent = new AttackEvent(var2);
            attackevent.hook();
            if (attackevent.isCancelled()) {
                var3.cancel();
            }
        }
    }

    @Inject(
        method = {"interactEntity"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onInteractEntity(PlayerEntity var1, Entity var2, Hand var3, CallbackInfoReturnable<ActionResult> var4) {
        if (var2 instanceof NeuroDummy || AntiTrap.shouldIgnore(var2)) {
            var4.setReturnValue(ActionResult.PASS);
        }
    }

    @Inject(
        method = {"interactEntityAtLocation"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onInteractEntityAtLocation(PlayerEntity var1, Entity var2, EntityHitResult var3, Hand var4, CallbackInfoReturnable<ActionResult> var5) {
        if (var2 instanceof NeuroDummy || AntiTrap.shouldIgnore(var2)) {
            var5.setReturnValue(ActionResult.PASS);
        }
    }

    @Inject(
        method = {"stopUsingItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    public void stopUsingItemHook(CallbackInfo var1) {
        UseItemEvent useitemevent = new UseItemEvent((byte)2);
        useitemevent.hook();
        if (useitemevent.isCancelled()) {
            var1.cancel();
        }
    }

    @Inject(
        method = {"interactItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void gameModeHook(PlayerEntity var1, Hand var2, CallbackInfoReturnable<ActionResult> var3) {
        UseItemEvent useitemevent = new UseItemEvent((byte)-1, var2);
        useitemevent.hook();
        if (useitemevent.isCancelled()) {
            var3.setReturnValue(ActionResult.PASS);
        }
    }

    @Inject(
        method = {"interactBlock"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void interactBlockHook(ClientPlayerEntity var1, Hand var2, BlockHitResult var3, CallbackInfoReturnable<ActionResult> var4) {
        InteractBlockEvent interactblockevent = new InteractBlockEvent(var1, var2, var3);
        interactblockevent.hook();
        if (interactblockevent.isCancelled()) {
            var4.setReturnValue(ActionResult.PASS);
        }
    }
}

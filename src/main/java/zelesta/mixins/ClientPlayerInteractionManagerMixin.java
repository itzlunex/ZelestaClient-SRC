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
    public abstract ActionResult interactItem(PlayerEntity player, Hand mainHand);

    @Override
    public ActionResult zelesta$interactItemWithRotation(PlayerEntity player, Hand mainHand, Rotation wallRotation) {
        Rotation rotation = this.zelesta$itemUseRotation;
        this.zelesta$itemUseRotation = wallRotation;

        ActionResult actionResult;
        try {
            actionResult = this.interactItem(player, mainHand);
        } finally {
            this.zelesta$itemUseRotation = rotation;
        }

        return actionResult;
    }

    @ModifyExpressionValue(
        method = {"method_41929"},
        at = {@At(
            value = "NEW",
            target = "(Lnet/minecraft/util/Hand;IFF)Lnet/minecraft/network/packet/c2s/play/PlayerInteractItemC2SPacket;"
        )},
        require = 1
    )
    private PlayerInteractItemC2SPacket zelesta$applyItemUseRotation(PlayerInteractItemC2SPacket playerInteractItemC2SPacket) {
        PearlFeint pearlFeint = PearlFeint.get();
        if (pearlFeint != null && pearlFeint.isEnabled()) {
            pearlFeint.observeItemUse(playerInteractItemC2SPacket.getHand());
        }

        Rotation rotation = this.zelesta$itemUseRotation;
        if (rotation == null) {
            return playerInteractItemC2SPacket;
        } else {
            this.zelesta$itemUseRotation = null;
            return new PlayerInteractItemC2SPacket(playerInteractItemC2SPacket.getHand(), playerInteractItemC2SPacket.getSequence(), rotation.yaw, rotation.pitch);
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
        NoDelay noDelay = NoDelay.get();
        return noDelay != null && noDelay.isEnabled() && noDelay.blockBreak.getValue() ? 0 : var1;
    }

    @Inject(
        method = {"interactItem"},
        at = {@At("RETURN")}
    )
    public void interactItemHook(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if (cir.getReturnValue() instanceof Success success && !success.swingSource().equals(SwingSource.CLIENT)) {
            UseItemEvent useItemEvent = new UseItemEvent((byte)0);
            useItemEvent.hook();
        }
    }

    @Inject(
        method = {"attackEntity"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onAttackEntity(PlayerEntity player, Entity target, CallbackInfo ci) {
        if (target instanceof NeuroDummy neuroDummy) {
            neuroDummy.hit(player);
            ci.cancel();
        } else if (AntiTrap.shouldIgnore(target)) {
            ci.cancel();
        } else {
            AttackEvent attackEvent = new AttackEvent(target);
            attackEvent.hook();
            if (attackEvent.isCancelled()) {
                ci.cancel();
            }
        }
    }

    @Inject(
        method = {"interactEntity"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onInteractEntity(PlayerEntity player, Entity target, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if (target instanceof NeuroDummy || AntiTrap.shouldIgnore(target)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }

    @Inject(
        method = {"interactEntityAtLocation"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onInteractEntityAtLocation(PlayerEntity player, Entity target, EntityHitResult entityHit, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if (target instanceof NeuroDummy || AntiTrap.shouldIgnore(target)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }

    @Inject(
        method = {"stopUsingItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    public void stopUsingItemHook(CallbackInfo ci) {
        UseItemEvent useItemEvent = new UseItemEvent((byte)2);
        useItemEvent.hook();
        if (useItemEvent.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"interactItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void gameModeHook(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        UseItemEvent useItemEvent = new UseItemEvent((byte)-1, hand);
        useItemEvent.hook();
        if (useItemEvent.isCancelled()) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }

    @Inject(
        method = {"interactBlock"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void interactBlockHook(ClientPlayerEntity player, Hand hand, BlockHitResult hitResult, CallbackInfoReturnable<ActionResult> cir) {
        InteractBlockEvent interactBlockEvent = new InteractBlockEvent(player, hand, hitResult);
        interactBlockEvent.hook();
        if (interactBlockEvent.isCancelled()) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }
}

package zelesta.topka.other.manager.event_impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.topka.other.manager.CancellableEvent;

@Environment(EnvType.CLIENT)
public class InteractBlockEvent extends CancellableEvent {
    private ClientPlayerEntity player;
    private Hand hand;
    private BlockHitResult hitResult;

    public ClientPlayerEntity getPlayer() {
        return this.player;
    }

    public Hand getHand() {
        return this.hand;
    }

    public BlockHitResult getHitResult() {
        return this.hitResult;
    }

    public void setPlayer(ClientPlayerEntity player) {
        this.player = player;
    }

    public void setHand(Hand hand) {
        this.hand = hand;
    }

    public void setHitResult(BlockHitResult hitResult) {
        this.hitResult = hitResult;
    }

    public InteractBlockEvent(ClientPlayerEntity player, Hand hand, BlockHitResult hitResult) {
        this.player = player;
        this.hand = hand;
        this.hitResult = hitResult;
    }
}

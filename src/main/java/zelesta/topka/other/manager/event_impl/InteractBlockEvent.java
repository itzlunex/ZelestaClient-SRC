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

    public void setPlayer(ClientPlayerEntity var1) {
        this.player = var1;
    }

    public void setHand(Hand var1) {
        this.hand = var1;
    }

    public void setHitResult(BlockHitResult var1) {
        this.hitResult = var1;
    }

    public InteractBlockEvent(ClientPlayerEntity var1, Hand var2, BlockHitResult var3) {
        this.player = var1;
        this.hand = var2;
        this.hitResult = var3;
    }
}

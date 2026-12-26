package zelesta.topka.other.utils.roles;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.network.message.ChatVisibility;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.CommandExecutionC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatCommandSignedC2SPacket;

@Environment(EnvType.CLIENT)
public final class TpaReplies {
    private static final int INT_VALUE = 20;
    private static final int INT_VALUE_2 = 120;
    private static final int INT_VALUE_3 = 40;
    private static final int INT_VALUE_4 = 600;
    private static final int INT_VALUE_5 = 400;
    private int intValue;
    private long longValue = -1L;
    private int intValue2;

    public void reset() {
        this.intValue = 0;
        this.longValue = -1L;
        this.intValue2 = 0;
    }

    public TpaReplies.Answer status(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player != null && client.world != null && client.getNetworkHandler() != null) {
            if (client.options.getChatVisibility().getValue() == ChatVisibility.HIDDEN) {
                return TpaReplies.Answer.CHAT_HIDDEN;
            } else if (this.intValue + 20 <= 120 && (this.longValue < 0L || this.intValue2 <= 40)) {
                return isMoving(player) ? TpaReplies.Answer.READY : TpaReplies.Answer.MOVING;
            } else {
                return TpaReplies.Answer.BUSY;
            }
        } else {
            return TpaReplies.Answer.OFFLINE;
        }
    }

    public void tick() {
        if (this.longValue < 0L) {
            this.intValue = Math.max(0, this.intValue - 1);
        } else if (++this.intValue2 > 600) {
            this.longValue = -1L;
        }
    }

    public boolean send(MinecraftClient client, String command) {
        String text = command.strip();
        if (!text.isEmpty() && this.status(client) == TpaReplies.Answer.READY) {
            client.player.networkHandler.sendChatCommand(text);
            return true;
        } else {
            return false;
        }
    }

    private static boolean isMoving(ClientPlayerEntity player) {
        PlayerInput playerInput = player.input.playerInput;
        boolean flag = playerInput.forward() || playerInput.backward() || playerInput.left() || playerInput.right() || playerInput.jump();
        return !flag && player.getVelocity().horizontalLengthSquared() < 1.0E-4;
    }

    public void packetSent(Packet<?> packet) {
        if (packet instanceof ChatMessageC2SPacket || packet instanceof CommandExecutionC2SPacket || packet instanceof ChatCommandSignedC2SPacket) {
            this.intValue += 20;
        }
    }

    public void packetReceived(Packet<?> packet) {
        if (packet instanceof WorldTimeUpdateS2CPacket worldTimeUpdateS2CPacket) {
            long i = worldTimeUpdateS2CPacket.time();
            if (this.longValue >= 0L) {
                long j = i - this.longValue;
                int k = j > 0L && j <= 400L ? (int)j : this.intValue2;
                this.intValue = Math.max(0, this.intValue - k);
            }

            this.longValue = i;
            this.intValue2 = 0;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Answer {
        READY,
        OFFLINE,
        MOVING,
        CHAT_HIDDEN,
        BUSY;
    }
}

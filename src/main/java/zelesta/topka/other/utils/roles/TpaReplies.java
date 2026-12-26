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

    public TpaReplies.Answer status(MinecraftClient var1) {
        ClientPlayerEntity clientplayerentity = var1.player;
        if (clientplayerentity != null && var1.world != null && var1.getNetworkHandler() != null) {
            if (var1.options.getChatVisibility().getValue() == ChatVisibility.HIDDEN) {
                return TpaReplies.Answer.CHAT_HIDDEN;
            } else if (this.intValue + 20 <= 120 && (this.longValue < 0L || this.intValue2 <= 40)) {
                return priv_ita(clientplayerentity) ? TpaReplies.Answer.READY : TpaReplies.Answer.MOVING;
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

    public boolean send(MinecraftClient var1, String var2) {
        String s = var2.strip();
        if (!s.isEmpty() && this.status(var1) == TpaReplies.Answer.READY) {
            var1.player.networkHandler.sendChatCommand(s);
            return true;
        } else {
            return false;
        }
    }

    private static boolean priv_ita(ClientPlayerEntity var0) {
        PlayerInput playerinput = var0.input.playerInput;
        boolean flag = playerinput.forward() || playerinput.backward() || playerinput.left() || playerinput.right() || playerinput.jump();
        return !flag && var0.getVelocity().horizontalLengthSquared() < 1.0E-4;
    }

    public void packetSent(Packet<?> var1) {
        if (var1 instanceof ChatMessageC2SPacket || var1 instanceof CommandExecutionC2SPacket || var1 instanceof ChatCommandSignedC2SPacket) {
            this.intValue += 20;
        }
    }

    public void packetReceived(Packet<?> var1) {
        if (var1 instanceof WorldTimeUpdateS2CPacket worldtimeupdates2cpacket) {
            long i = worldtimeupdates2cpacket.time();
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

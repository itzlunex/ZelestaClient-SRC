package zelesta.mixins;

import io.netty.channel.ChannelFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.network.ClientConnection;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({ConnectScreen.class})
public abstract class ConnectScreenMixin extends Screen {
    @Unique
    private static final long CONNECT_TIMEOUT_MS = 15000L;
    @Shadow
    volatile ClientConnection connection;
    @Shadow
    ChannelFuture future;
    @Shadow
    volatile boolean connectingCancelled;
    @Shadow
    @Final
    Screen parent;
    @Shadow
    @Final
    Text failureErrorMessage;
    @Shadow
    private Text status;
    @Unique
    private long zelesta$futureSeenAt = -1L;

    protected ConnectScreenMixin(Text var1) {
        super(var1);
    }

    @Inject(
        method = {"tick"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$timeoutUnreachable(CallbackInfo var1) {
        boolean var10000;
        label39: {
            if (this.status.getContent() instanceof TranslatableTextContent translatabletextcontent
                && "connect.connecting".equals(translatabletextcontent.getKey())
                && (this.future == null || !this.future.isDone())) {
                var10000 = true;
                break label39;
            }

            var10000 = false;
        }

        boolean flag = var10000;
        if (flag && !this.connectingCancelled && this.future != null) {
            if (this.zelesta$futureSeenAt < 0L) {
                this.zelesta$futureSeenAt = Util.getMeasuringTimeMs();
            } else if (Util.getMeasuringTimeMs() - this.zelesta$futureSeenAt >= 15000L) {
                this.connectingCancelled = true;
                if (this.future != null) {
                    this.future.cancel(true);
                    this.future = null;
                }

                if (this.connection != null) {
                    this.connection.disconnect(ConnectScreen.ABORTED_TEXT);
                }

                this.client.setScreen(new DisconnectedScreen(this.parent, this.failureErrorMessage, Text.literal("Connection timed out")));
            }
        }
    }
}

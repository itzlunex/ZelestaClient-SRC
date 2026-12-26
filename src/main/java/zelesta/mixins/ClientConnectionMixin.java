package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelPipeline;
import io.netty.handler.proxy.HttpProxyHandler;
import io.netty.handler.proxy.Socks4ProxyHandler;
import io.netty.handler.proxy.Socks5ProxyHandler;
import java.net.InetSocketAddress;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.handler.PacketSizeLogger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.combat.AutoGApple;
import zelesta.topka.features.module.impl.utils.ClientSpoofer;
import zelesta.topka.other.manager.event_impl.CloseEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.proxy.Proxy;
import zelesta.topka.other.proxy.ProxyManager;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
@Mixin({ClientConnection.class})
public class ClientConnectionMixin {
    @Unique
    private static boolean stackOverflowFix;

    @WrapOperation(
        method = {"handlePacket"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/packet/Packet;apply(Lnet/minecraft/network/listener/PacketListener;)V"
        )}
    )
    private static <T extends PacketListener> void triggerReceivePacketEvent(Packet<T> packet, PacketListener packetListener, Operation<Void> operation) {
        if (packetListener.getSide() != NetworkSide.CLIENTBOUND) {
            operation.call(new Object[]{packet, packetListener});
        } else {
            PacketEvent packetEvent = new PacketEvent(packet, PacketEvent.Mode_hf.RECEIVE);
            packetEvent.hook();
            if (!packetEvent.isCancelled()) {
                operation.call(new Object[]{packetEvent.getPacket(), packetListener});
            }
        }
    }

    @Inject(
        method = {"send(Lnet/minecraft/network/packet/Packet;)V"},
        at = {@At("HEAD")},
        cancellable = true
    )
    public void triggerSendPacketEvent(Packet<?> packet, CallbackInfo ci) {
        if (!stackOverflowFix && ((ClientConnection)(Object)this).getSide() == NetworkSide.CLIENTBOUND) {
            PacketEvent packetEvent = new PacketEvent(packet, PacketEvent.Mode_hf.SEND);
            packetEvent.hook();
            if (packetEvent.isCancelled()) {
                ci.cancel();
            } else {
                Packet packet2 = packetEvent.getPacket();
                if (packet2 != packet) {
                    ci.cancel();
                    stackOverflowFix = true;

                    try {
                        if (IMinecraft.mc.getNetworkHandler() != null) {
                            IMinecraft.mc.getNetworkHandler().sendPacket(packet2);
                        }
                    } finally {
                        stackOverflowFix = false;
                    }
                } else if (packet instanceof CloseHandledScreenC2SPacket closeHandledScreenC2SPacket) {
                    MinecraftClient client = MinecraftClient.getInstance();
                    CloseEvent closeEvent = new CloseEvent(client.currentScreen, closeHandledScreenC2SPacket.getSyncId());
                    closeEvent.hook();
                    if (closeEvent.isCancelled()) {
                        ci.cancel();
                    }
                }
            }
        }
    }

    @WrapMethod(
        method = {"send(Lnet/minecraft/network/packet/Packet;Lio/netty/channel/ChannelFutureListener;Z)V"}
    )
    private void spoofClient(Packet<?> packet, ChannelFutureListener channelFutureListener, boolean var3, Operation<Void> operation) {
        Object object = packet;
        if (packet instanceof CustomPayloadC2SPacket customPayloadC2SPacket && ((ClientConnection)(Object)this).getSide() == NetworkSide.CLIENTBOUND) {
            object = ClientSpoofer.show(customPayloadC2SPacket);
        }

        if (object != null) {
            operation.call(new Object[]{object, channelFutureListener, var3});
        }
    }

    @Inject(
        method = {"sendInternal"},
        at = {@At("RETURN")},
        require = 1
    )
    private void traceGappleNetworkWrite(Packet<?> packet, ChannelFutureListener channelFutureListener, boolean var3, CallbackInfo ci) {
        if (AutoGApple.isTracedOutgoingPacket(packet) && ((ClientConnection)(Object)this).getSide() == NetworkSide.CLIENTBOUND && Client.get() != null) {
            AutoGApple autoGApple = AutoGApple.get();
            if (autoGApple != null) {
                autoGApple.onNetworkWrite(packet, var3);
            }
        }
    }

    @Inject(
        method = {"addHandlers"},
        at = {@At("RETURN")}
    )
    private static void addProxyHandler(ChannelPipeline channelPipeline, NetworkSide networkSide, boolean var2, PacketSizeLogger packetSizeLogger, CallbackInfo ci) {
        Proxy currentProxy = currentProxy();
        if (currentProxy != null && networkSide == NetworkSide.CLIENTBOUND && !var2) {
            InetSocketAddress inetSocketAddress = new InetSocketAddress(currentProxy.getHost(), currentProxy.getPort());
            switch (currentProxy.getType()) {
                case SOCKS4:
                    channelPipeline.addFirst(
                        "zelesta_socks4_proxy",
                        currentProxy.getUser().isEmpty() ? new Socks4ProxyHandler(inetSocketAddress) : new Socks4ProxyHandler(inetSocketAddress, currentProxy.getUser())
                    );
                    break;
                case HTTP:
                    channelPipeline.addFirst(
                        "zelesta_http_proxy",
                        currentProxy.getUser().isEmpty()
                            ? new HttpProxyHandler(inetSocketAddress)
                            : new HttpProxyHandler(inetSocketAddress, currentProxy.getUser(), currentProxy.getPass())
                    );
                    break;
                default:
                    channelPipeline.addFirst(
                        "zelesta_socks5_proxy",
                        currentProxy.getUser().isEmpty()
                            ? new Socks5ProxyHandler(inetSocketAddress)
                            : new Socks5ProxyHandler(inetSocketAddress, currentProxy.getUser(), currentProxy.getPass())
                    );
            }
        }
    }

    @Unique
    private static Proxy currentProxy() {
        if (Client.get() == null) {
            return null;
        } else {
            ProxyManager proxyManager = Client.get().proxyManager();
            return proxyManager == null ? null : proxyManager.getActive();
        }
    }
}

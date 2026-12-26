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
    private static <T extends PacketListener> void triggerReceivePacketEvent(Packet<T> var0, PacketListener var1, Operation<Void> var2) {
        if (var1.getSide() != NetworkSide.CLIENTBOUND) {
            var2.call(new Object[]{var0, var1});
        } else {
            PacketEvent packetevent = new PacketEvent(var0, PacketEvent.Mode_hf.RECEIVE);
            packetevent.hook();
            if (!packetevent.isCancelled()) {
                var2.call(new Object[]{packetevent.getPacket(), var1});
            }
        }
    }

    @Inject(
        method = {"send(Lnet/minecraft/network/packet/Packet;)V"},
        at = {@At("HEAD")},
        cancellable = true
    )
    public void triggerSendPacketEvent(Packet<?> var1, CallbackInfo var2) {
        if (!stackOverflowFix && ((ClientConnection)(Object)this).getSide() == NetworkSide.CLIENTBOUND) {
            PacketEvent packetevent = new PacketEvent(var1, PacketEvent.Mode_hf.SEND);
            packetevent.hook();
            if (packetevent.isCancelled()) {
                var2.cancel();
            } else {
                Packet packet = packetevent.getPacket();
                if (packet != var1) {
                    var2.cancel();
                    stackOverflowFix = true;

                    try {
                        if (IMinecraft.mc.getNetworkHandler() != null) {
                            IMinecraft.mc.getNetworkHandler().sendPacket(packet);
                        }
                    } finally {
                        stackOverflowFix = false;
                    }
                } else if (var1 instanceof CloseHandledScreenC2SPacket closehandledscreenc2spacket) {
                    MinecraftClient minecraftclient = MinecraftClient.getInstance();
                    CloseEvent closeevent = new CloseEvent(minecraftclient.currentScreen, closehandledscreenc2spacket.getSyncId());
                    closeevent.hook();
                    if (closeevent.isCancelled()) {
                        var2.cancel();
                    }
                }
            }
        }
    }

    @WrapMethod(
        method = {"send(Lnet/minecraft/network/packet/Packet;Lio/netty/channel/ChannelFutureListener;Z)V"}
    )
    private void spoofClient(Packet<?> var1, ChannelFutureListener var2, boolean var3, Operation<Void> var4) {
        Object object = var1;
        if (var1 instanceof CustomPayloadC2SPacket custompayloadc2spacket && ((ClientConnection)(Object)this).getSide() == NetworkSide.CLIENTBOUND) {
            object = ClientSpoofer.show(custompayloadc2spacket);
        }

        if (object != null) {
            var4.call(new Object[]{object, var2, var3});
        }
    }

    @Inject(
        method = {"sendInternal"},
        at = {@At("RETURN")},
        require = 1
    )
    private void traceGappleNetworkWrite(Packet<?> var1, ChannelFutureListener var2, boolean var3, CallbackInfo var4) {
        if (AutoGApple.isTracedOutgoingPacket(var1) && ((ClientConnection)(Object)this).getSide() == NetworkSide.CLIENTBOUND && Client.get() != null) {
            AutoGApple autogapple = AutoGApple.get();
            if (autogapple != null) {
                autogapple.onNetworkWrite(var1, var3);
            }
        }
    }

    @Inject(
        method = {"addHandlers"},
        at = {@At("RETURN")}
    )
    private static void addProxyHandler(ChannelPipeline var0, NetworkSide var1, boolean var2, PacketSizeLogger var3, CallbackInfo var4) {
        Proxy proxy = currentProxy();
        if (proxy != null && var1 == NetworkSide.CLIENTBOUND && !var2) {
            InetSocketAddress inetsocketaddress = new InetSocketAddress(proxy.getHost(), proxy.getPort());
            switch (proxy.getType()) {
                case SOCKS4:
                    var0.addFirst(
                        "zelesta_socks4_proxy",
                        proxy.getUser().isEmpty() ? new Socks4ProxyHandler(inetsocketaddress) : new Socks4ProxyHandler(inetsocketaddress, proxy.getUser())
                    );
                    break;
                case HTTP:
                    var0.addFirst(
                        "zelesta_http_proxy",
                        proxy.getUser().isEmpty()
                            ? new HttpProxyHandler(inetsocketaddress)
                            : new HttpProxyHandler(inetsocketaddress, proxy.getUser(), proxy.getPass())
                    );
                    break;
                default:
                    var0.addFirst(
                        "zelesta_socks5_proxy",
                        proxy.getUser().isEmpty()
                            ? new Socks5ProxyHandler(inetsocketaddress)
                            : new Socks5ProxyHandler(inetsocketaddress, proxy.getUser(), proxy.getPass())
                    );
            }
        }
    }

    @Unique
    private static Proxy currentProxy() {
        if (Client.get() == null) {
            return null;
        } else {
            ProxyManager proxymanager = Client.get().proxyManager();
            return proxymanager == null ? null : proxymanager.getActive();
        }
    }
}

package zelesta.mixins;

import java.io.IOException;
import java.net.UnknownHostException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.network.NetworkingBackend;
import net.minecraft.SharedConstants;
import net.minecraft.util.Util;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.multiplayer.DirectConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.MultiplayerServerListPinger;
import net.minecraft.client.gui.screen.world.WorldIcon;
import net.minecraft.client.network.ServerInfo.ServerType;
import net.minecraft.client.network.ServerInfo.Status;
import org.joml.Matrix3x2fStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Render2D;
import zelesta.topka.other.utils.render.Unnamed_Dcx;

@Environment(EnvType.CLIENT)
@Mixin({DirectConnectScreen.class})
public abstract class DirectConnectScreenMixin extends Screen {
    @Unique
    private static final Logger ZELESTA$LOGGER = LoggerFactory.getLogger("client/DirectConnect");
    @Unique
    private static final long PING_DELAY_MS = 450L;
    @Unique
    private static final int CARD_W = 200;
    @Unique
    private static final int CARD_H = 46;
    @Unique
    private static final int CARD_Y = 144;
    @Unique
    private static final int ICON = 32;
    @Shadow
    private TextFieldWidget addressField;
    @Unique
    private MultiplayerServerListPinger zelesta$pinger;
    @Unique
    private ServerInfo zelesta$preview;
    @Unique
    private String zelesta$typed = "";
    @Unique
    private long zelesta$typedAt;
    @Unique
    private WorldIcon zelesta$icon;
    @Unique
    private byte[] zelesta$iconBytes;
    @Unique
    private float zelesta$shown;
    @Unique
    private long zelesta$frameAt;

    protected DirectConnectScreenMixin(Text var1) {
        super(var1);
    }

    @Inject(
        method = {"init"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$initPreview(CallbackInfo var1) {
        if (this.zelesta$pinger == null) {
            this.zelesta$pinger = new MultiplayerServerListPinger();
        }

        this.zelesta$layoutButtons();
    }

    @Unique
    private int zelesta$cardY() {
        return this.addressField == null ? 144 : this.addressField.getY() + this.addressField.getHeight() + 8;
    }

    @Unique
    private void zelesta$layoutButtons() {
        if (this.addressField != null) {
            int i = this.zelesta$cardY() + 46 + 6;
            int j = Integer.MAX_VALUE;
            int k = Integer.MIN_VALUE;

            for (Element element : this.children()) {
                if (element instanceof ButtonWidget) {
                    ButtonWidget buttonwidget = (ButtonWidget)element;
                    if (this.zelesta$inColumn(buttonwidget)) {
                        j = Math.min(j, buttonwidget.getY());
                        k = Math.max(k, buttonwidget.getY() + buttonwidget.getHeight());
                    }
                }
            }

            if (j != Integer.MAX_VALUE && j < i) {
                int l = Math.max(0, this.height - 6 - k);
                int i1 = Math.min(i - j, l);
                if (i1 > 0) {
                    for (Element element1 : this.children()) {
                        if (element1 instanceof ButtonWidget) {
                            ButtonWidget buttonwidget1 = (ButtonWidget)element1;
                            if (this.zelesta$inColumn(buttonwidget1)) {
                                buttonwidget1.setY(buttonwidget1.getY() + i1);
                            }
                        }
                    }
                }
            }
        }
    }

    @Unique
    private boolean zelesta$inColumn(ButtonWidget var1) {
        int i = this.addressField.getX();
        int j = i + this.addressField.getWidth();
        return var1.getX() < j && var1.getX() + var1.getWidth() > i;
    }

    @Inject(
        method = {"removed"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$stopPreview(CallbackInfo var1) {
        if (this.zelesta$pinger != null) {
            this.zelesta$pinger.cancel();
            this.zelesta$pinger = null;
        }

        if (this.zelesta$icon != null) {
            this.zelesta$icon.destroy();
            this.zelesta$icon = null;
            this.zelesta$iconBytes = null;
        }

        this.zelesta$preview = null;
    }

    @Inject(
        method = {"render"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$renderPreview(DrawContext var1, int var2, int var3, float var4, CallbackInfo var5) {
        if (this.zelesta$pinger != null && this.addressField != null) {
            long i = Util.getMeasuringTimeMs();
            String s = this.addressField.getText().strip();
            if (!s.equals(this.zelesta$typed)) {
                this.zelesta$typed = s;
                this.zelesta$typedAt = i;
                if (this.zelesta$preview != null && !this.zelesta$preview.address.equals(s)) {
                    this.zelesta$pinger.cancel();
                    this.zelesta$preview = null;
                }
            }

            if (this.zelesta$preview == null && !s.isEmpty() && i - this.zelesta$typedAt >= 450L && ServerAddress.isValid(s)) {
                this.zelesta$ping(s);
            }

            this.zelesta$pinger.tick();
            float f = Math.clamp((float)(i - this.zelesta$frameAt) / 1000.0F, 0.0F, 0.1F);
            this.zelesta$frameAt = i;
            float f1 = this.zelesta$preview != null ? 1.0F : 0.0F;
            this.zelesta$shown = this.zelesta$shown + (f1 - this.zelesta$shown) * (1.0F - (float)Math.exp((double)(-f * 12.0F)));
            if (!(this.zelesta$shown < 0.01F) && this.zelesta$preview != null) {
                this.zelesta$drawCard(var1, this.zelesta$preview, this.zelesta$shown);
            }
        }
    }

    @Unique
    private void zelesta$ping(String var1) {
        ServerInfo serverinfo = new ServerInfo("", var1, ServerType.OTHER);
        serverinfo.setStatus(Status.PINGING);
        serverinfo.label = Text.empty();
        serverinfo.playerCountLabel = Text.empty();
        this.zelesta$preview = serverinfo;
        MultiplayerServerListPinger multiplayerserverlistpinger = this.zelesta$pinger;
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        NetworkingBackend networkingbackend = NetworkingBackend.remote(minecraftclient.options.shouldUseNativeTransport());
        Util.getDownloadWorkerExecutor().execute(() -> {
            try {
                multiplayerserverlistpinger.add(serverinfo, () -> {
                }, () -> zelesta$markPinged(serverinfo), networkingbackend);
            } catch (UnknownHostException var4x) {
                serverinfo.setStatus(Status.UNREACHABLE);
                serverinfo.label = Text.translatable("multiplayer.status.cannot_resolve");
            } catch (Exception var5x) {
                serverinfo.setStatus(Status.UNREACHABLE);
                serverinfo.label = Text.translatable("multiplayer.status.cannot_connect");
            }
        });
    }

    @Unique
    private static void zelesta$markPinged(ServerInfo var0) {
        var0.setStatus(var0.protocolVersion == SharedConstants.getGameVersion().protocolVersion() ? Status.SUCCESSFUL : Status.INCOMPATIBLE);
    }

    @Unique
    private void zelesta$drawCard(DrawContext var1, ServerInfo var2, float var3) {
        int i = (this.width - 200) / 2;
        int j = this.zelesta$cardY() + Math.round((1.0F - var3) * 6.0F);
        byte b0 = 7;
        boolean flag = var2.getStatus() == Status.INCOMPATIBLE;
        boolean flag1 = var2.getStatus() == Status.SUCCESSFUL || flag;
        boolean flag2 = var2.getStatus() == Status.PINGING || var2.getStatus() == Status.INITIAL;
        WorldIcon worldicon = this.zelesta$icon(var2);
        Matrix3x2fStack matrix3x2fstack = var1.getMatrices();
        float f = matrix3x2fstack.m00;
        float f1 = matrix3x2fstack.m20 + (float)i * f;
        float f2 = matrix3x2fstack.m21 + (float)j * f;
        Render2D.beginGuiOverlay();
        Draw.rect(f1, f2, 200.0F * f, 46.0F * f, ColorUtil.multAlpha(-1945235434, var3), 10.0F * f);
        Draw.outline(f1, f2, 200.0F * f, 46.0F * f, f, ColorUtil.multAlpha(654311423, var3), 10.0F * f);
        if (worldicon != null) {
            Draw.texture(worldicon.getTextureId(), f1 + (float)b0 * f, f2 + (float)b0 * f, 32.0F * f, 32.0F * f, 1.0F, 7.0F * f, ColorUtil.multAlpha(-1, var3));
        } else {
            Draw.rect(f1 + (float)b0 * f, f2 + (float)b0 * f, 32.0F * f, 32.0F * f, ColorUtil.multAlpha(352321535, var3), 7.0F * f);
            Unnamed_Dcx.draw("M", f1 + ((float)b0 + 16.0F) * f, f2 + ((float)b0 + 16.0F) * f, 16.0F * f, ColorUtil.multAlpha(-2130706433, var3));
        }

        int k = !flag1 ? (flag2 ? -1996488705 : -34182) : (flag ? -11930 : (var2.ping < 80L ? -9508960 : (var2.ping < 200L ? -11930 : -34182)));
        Draw.rect(f1 + (float)(200 - b0 - 5) * f, f2 + (float)(b0 + 1) * f, 5.0F * f, 5.0F * f, ColorUtil.multAlpha(k, var3), 2.5F * f);
        Render2D.endGuiOverlay();
        int l = i + b0 + 32 + 7;
        int i1 = i + 200 - b0 - l;
        int j1 = ColorUtil.multAlpha(-1, var3);
        int k1 = ColorUtil.multAlpha(-5722694, var3);
        if (flag2) {
            var1.drawText(this.textRenderer, Text.translatable("multiplayer.status.pinging"), l, j + b0 + 1, k1, false);
        } else if (!flag1) {
            var1.drawText(this.textRenderer, Text.literal("Offline"), l, j + b0 + 1, ColorUtil.multAlpha(-34182, var3), false);
            List list2 = this.textRenderer.wrapLines(var2.label, i1);
            if (!list2.isEmpty()) {
                var1.drawText(this.textRenderer, (OrderedText)list2.getFirst(), l, j + b0 + 13, k1, false);
            }
        } else {
            String s = var2.ping + " ms";
            int l1 = this.textRenderer.getWidth(s);
            int i2 = i + 200 - b0 - 9 - l1 - 4 - l;
            List list = this.textRenderer.wrapLines(flag ? var2.version : var2.playerCountLabel, Math.max(20, i2));
            if (!list.isEmpty()) {
                var1.drawText(this.textRenderer, (OrderedText)list.getFirst(), l, j + b0 + 1, flag ? ColorUtil.multAlpha(-11930, var3) : j1, false);
            }

            var1.drawText(this.textRenderer, Text.literal(s), i + 200 - b0 - 9 - l1, j + b0 + 1, ColorUtil.multAlpha(k, var3), false);
            List list1 = this.textRenderer.wrapLines(var2.label, i1);

            for (int j2 = 0; j2 < Math.min(2, list1.size()); j2++) {
                var1.drawText(this.textRenderer, (OrderedText)list1.get(j2), l, j + b0 + 13 + j2 * 10, j1, false);
            }
        }
    }

    @Unique
    private WorldIcon zelesta$icon(ServerInfo var1) {
        byte[] abyte = var1.getFavicon();
        if (abyte == this.zelesta$iconBytes) {
            return this.zelesta$icon;
        } else {
            if (this.zelesta$icon != null) {
                this.zelesta$icon.destroy();
                this.zelesta$icon = null;
            }

            this.zelesta$iconBytes = abyte;
            if (abyte == null) {
                return null;
            } else {
                WorldIcon worldicon = WorldIcon.forServer(MinecraftClient.getInstance().getTextureManager(), var1.address);

                try {
                    worldicon.load(NativeImage.read(abyte));
                } catch (IOException var5) {
                    ZELESTA$LOGGER.warn("Invalid favicon for {}", var1.address, var5);
                    worldicon.destroy();
                    return null;
                }

                this.zelesta$icon = worldicon;
                return worldicon;
            }
        }
    }
}

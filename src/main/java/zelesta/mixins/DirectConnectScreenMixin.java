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

    protected DirectConnectScreenMixin(Text text) {
        super(text);
    }

    @Inject(
        method = {"init"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$initPreview(CallbackInfo ci) {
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
            int maxValue = Integer.MAX_VALUE;
            int minValue = Integer.MIN_VALUE;

            for (Element element : this.children()) {
                if (element instanceof ButtonWidget) {
                    ButtonWidget buttonWidget = (ButtonWidget)element;
                    if (this.zelesta$inColumn(buttonWidget)) {
                        maxValue = Math.min(maxValue, buttonWidget.getY());
                        minValue = Math.max(minValue, buttonWidget.getY() + buttonWidget.getHeight());
                    }
                }
            }

            if (maxValue != Integer.MAX_VALUE && maxValue < i) {
                int l = Math.max(0, this.height - 6 - minValue);
                int i1 = Math.min(i - maxValue, l);
                if (i1 > 0) {
                    for (Element element : this.children()) {
                        if (element instanceof ButtonWidget) {
                            ButtonWidget buttonWidget = (ButtonWidget)element;
                            if (this.zelesta$inColumn(buttonWidget)) {
                                buttonWidget.setY(buttonWidget.getY() + i1);
                            }
                        }
                    }
                }
            }
        }
    }

    @Unique
    private boolean zelesta$inColumn(ButtonWidget buttonWidget) {
        int x = this.addressField.getX();
        int j = x + this.addressField.getWidth();
        return buttonWidget.getX() < j && buttonWidget.getX() + buttonWidget.getWidth() > x;
    }

    @Inject(
        method = {"removed"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$stopPreview(CallbackInfo ci) {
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
    private void zelesta$renderPreview(DrawContext context, int var2, int var3, float var4, CallbackInfo ci) {
        if (this.zelesta$pinger != null && this.addressField != null) {
            long now = Util.getMeasuringTimeMs();
            String text = this.addressField.getText().strip();
            if (!text.equals(this.zelesta$typed)) {
                this.zelesta$typed = text;
                this.zelesta$typedAt = now;
                if (this.zelesta$preview != null && !this.zelesta$preview.address.equals(text)) {
                    this.zelesta$pinger.cancel();
                    this.zelesta$preview = null;
                }
            }

            if (this.zelesta$preview == null && !text.isEmpty() && now - this.zelesta$typedAt >= 450L && ServerAddress.isValid(text)) {
                this.zelesta$ping(text);
            }

            this.zelesta$pinger.tick();
            float clamped = Math.clamp((float)(now - this.zelesta$frameAt) / 1000.0F, 0.0F, 0.1F);
            this.zelesta$frameAt = now;
            float f1 = this.zelesta$preview != null ? 1.0F : 0.0F;
            this.zelesta$shown = this.zelesta$shown + (f1 - this.zelesta$shown) * (1.0F - (float)Math.exp((double)(-clamped * 12.0F)));
            if (!(this.zelesta$shown < 0.01F) && this.zelesta$preview != null) {
                this.zelesta$drawCard(context, this.zelesta$preview, this.zelesta$shown);
            }
        }
    }

    @Unique
    private void zelesta$ping(String text) {
        ServerInfo serverInfo = new ServerInfo("", text, ServerType.OTHER);
        serverInfo.setStatus(Status.PINGING);
        serverInfo.label = Text.empty();
        serverInfo.playerCountLabel = Text.empty();
        this.zelesta$preview = serverInfo;
        MultiplayerServerListPinger multiplayerServerListPinger = this.zelesta$pinger;
        MinecraftClient client = MinecraftClient.getInstance();
        NetworkingBackend networkingBackend = NetworkingBackend.remote(client.options.shouldUseNativeTransport());
        Util.getDownloadWorkerExecutor().execute(() -> {
            try {
                multiplayerServerListPinger.add(serverInfo, () -> {
                }, () -> zelesta$markPinged(serverInfo), networkingBackend);
            } catch (UnknownHostException unknownHostException) {
                serverInfo.setStatus(Status.UNREACHABLE);
                serverInfo.label = Text.translatable("multiplayer.status.cannot_resolve");
            } catch (Exception exception) {
                serverInfo.setStatus(Status.UNREACHABLE);
                serverInfo.label = Text.translatable("multiplayer.status.cannot_connect");
            }
        });
    }

    @Unique
    private static void zelesta$markPinged(ServerInfo serverInfo) {
        serverInfo.setStatus(serverInfo.protocolVersion == SharedConstants.getGameVersion().protocolVersion() ? Status.SUCCESSFUL : Status.INCOMPATIBLE);
    }

    @Unique
    private void zelesta$drawCard(DrawContext context, ServerInfo serverInfo, float factor) {
        int i = (this.width - 200) / 2;
        int j = this.zelesta$cardY() + Math.round((1.0F - factor) * 6.0F);
        byte b0 = 7;
        boolean flag = serverInfo.getStatus() == Status.INCOMPATIBLE;
        boolean flag1 = serverInfo.getStatus() == Status.SUCCESSFUL || flag;
        boolean flag2 = serverInfo.getStatus() == Status.PINGING || serverInfo.getStatus() == Status.INITIAL;
        WorldIcon worldIcon = this.zelesta$icon(serverInfo);
        Matrix3x2fStack matrices = context.getMatrices();
        float m00 = matrices.m00;
        float x = matrices.m20 + (float)i * m00;
        float y = matrices.m21 + (float)j * m00;
        Render2D.beginGuiOverlay();
        Draw.rect(x, y, 200.0F * m00, 46.0F * m00, ColorUtil.multAlpha(-1945235434, factor), 10.0F * m00);
        Draw.outline(x, y, 200.0F * m00, 46.0F * m00, m00, ColorUtil.multAlpha(654311423, factor), 10.0F * m00);
        if (worldIcon != null) {
            Draw.texture(worldIcon.getTextureId(), x + (float)b0 * m00, y + (float)b0 * m00, 32.0F * m00, 32.0F * m00, 1.0F, 7.0F * m00, ColorUtil.multAlpha(-1, factor));
        } else {
            Draw.rect(x + (float)b0 * m00, y + (float)b0 * m00, 32.0F * m00, 32.0F * m00, ColorUtil.multAlpha(352321535, factor), 7.0F * m00);
            Unnamed_Dcx.draw("M", x + ((float)b0 + 16.0F) * m00, y + ((float)b0 + 16.0F) * m00, 16.0F * m00, ColorUtil.multAlpha(-2130706433, factor));
        }

        int color = !flag1 ? (flag2 ? -1996488705 : -34182) : (flag ? -11930 : (serverInfo.ping < 80L ? -9508960 : (serverInfo.ping < 200L ? -11930 : -34182)));
        Draw.rect(x + (float)(200 - b0 - 5) * m00, y + (float)(b0 + 1) * m00, 5.0F * m00, 5.0F * m00, ColorUtil.multAlpha(color, factor), 2.5F * m00);
        Render2D.endGuiOverlay();
        int l = i + b0 + 32 + 7;
        int i1 = i + 200 - b0 - l;
        int j1 = ColorUtil.multAlpha(-1, factor);
        int k1 = ColorUtil.multAlpha(-5722694, factor);
        if (flag2) {
            context.drawText(this.textRenderer, Text.translatable("multiplayer.status.pinging"), l, j + b0 + 1, k1, false);
        } else if (!flag1) {
            context.drawText(this.textRenderer, Text.literal("Offline"), l, j + b0 + 1, ColorUtil.multAlpha(-34182, factor), false);
            List list = this.textRenderer.wrapLines(serverInfo.label, i1);
            if (!list.isEmpty()) {
                context.drawText(this.textRenderer, (OrderedText)list.getFirst(), l, j + b0 + 13, k1, false);
            }
        } else {
            String s = serverInfo.ping + " ms";
            int width = this.textRenderer.getWidth(s);
            int i2 = i + 200 - b0 - 9 - width - 4 - l;
            List list = this.textRenderer.wrapLines(flag ? serverInfo.version : serverInfo.playerCountLabel, Math.max(20, i2));
            if (!list.isEmpty()) {
                context.drawText(this.textRenderer, (OrderedText)list.getFirst(), l, j + b0 + 1, flag ? ColorUtil.multAlpha(-11930, factor) : j1, false);
            }

            context.drawText(this.textRenderer, Text.literal(s), i + 200 - b0 - 9 - width, j + b0 + 1, ColorUtil.multAlpha(color, factor), false);
            List list2 = this.textRenderer.wrapLines(serverInfo.label, i1);

            for (int j2 = 0; j2 < Math.min(2, list2.size()); j2++) {
                context.drawText(this.textRenderer, (OrderedText)list2.get(j2), l, j + b0 + 13 + j2 * 10, j1, false);
            }
        }
    }

    @Unique
    private WorldIcon zelesta$icon(ServerInfo serverInfo) {
        byte[] favicon = serverInfo.getFavicon();
        if (favicon == this.zelesta$iconBytes) {
            return this.zelesta$icon;
        } else {
            if (this.zelesta$icon != null) {
                this.zelesta$icon.destroy();
                this.zelesta$icon = null;
            }

            this.zelesta$iconBytes = favicon;
            if (favicon == null) {
                return null;
            } else {
                WorldIcon worldIcon = WorldIcon.forServer(MinecraftClient.getInstance().getTextureManager(), serverInfo.address);

                try {
                    worldIcon.load(NativeImage.read(favicon));
                } catch (IOException ioException) {
                    ZELESTA$LOGGER.warn("Invalid favicon for {}", serverInfo.address, ioException);
                    worldIcon.destroy();
                    return null;
                }

                this.zelesta$icon = worldIcon;
                return worldIcon;
            }
        }
    }
}

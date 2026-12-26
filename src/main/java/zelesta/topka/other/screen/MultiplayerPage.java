package zelesta.topka.other.screen;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.NetworkingBackend;
import net.minecraft.util.Formatting;
import net.minecraft.SharedConstants;
import net.minecraft.util.Util;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.NoticeScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.DirectConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.AddServerScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.MutableText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.OrderedText;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.option.ServerList;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.MultiplayerServerListPinger;
import net.minecraft.client.gui.screen.world.WorldIcon;
import net.minecraft.client.network.ServerInfo.ServerType;
import net.minecraft.client.network.ServerInfo.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Unnamed_Dcx;

@Environment(EnvType.CLIENT)
public final class MultiplayerPage extends MenuListPage<ServerInfo> {
    private static final Logger LOGGER_2 = LoggerFactory.getLogger("client/MainMenu");
    private static final int INT_VALUE_2 = -9508960;
    private static final int INT_VALUE_3 = -11930;
    private static final int INT_VALUE_4 = -34182;
    private static final int INT_VALUE_5 = 3;
    private static final float FLOAT_VALUE_7 = 16.0F;
    private static final float FLOAT_VALUE_8 = 8.5F;
    private static final float FLOAT_VALUE_9 = 12.0F;
    private final Map<ServerInfo, MultiplayerPage.Data_di> map2 = new HashMap<>();
    private final MenuVersionLabel menuVersionLabel = new MenuVersionLabel(this.client.textRenderer, BOLD, 11.5F);
    private final MenuVersionLabel menuVersionLabel2 = new MenuVersionLabel(this.client.textRenderer, REGULAR, 9.0F);
    private ServerList serverList;
    private MultiplayerServerListPinger multiplayerServerListPinger;

    @Override
    public String subtitle() {
        return this.items.size() + (this.items.size() == 1 ? " server" : " servers");
    }

    public MultiplayerPage(MainMenuScreen menu) {
        super(menu, "Multiplayer");
    }

    @Override
    public void close() {
        if (this.multiplayerServerListPinger != null) {
            this.multiplayerServerListPinger.cancel();
            this.multiplayerServerListPinger = null;
        }

        this.map2.values().forEach(data -> data.icon().destroy());
        this.map2.clear();
    }

    @Override
    public void open() {
        this.close();
        this.multiplayerServerListPinger = new MultiplayerServerListPinger();
        this.serverList = new ServerList(this.client);
        this.serverList.loadFile();
        ArrayList items = new ArrayList(this.serverList.size());

        for (int i = 0; i < this.serverList.size(); i++) {
            ServerInfo serverInfo = this.serverList.get(i);
            items.add(serverInfo);
            this.pingServer(serverInfo, this.multiplayerServerListPinger);
        }

        this.setItems(items);
    }

    @Override
    public void tick() {
        if (this.multiplayerServerListPinger != null) {
            this.multiplayerServerListPinger.tick();
        }
    }

    public void activate(ServerInfo serverInfo) {
        ConnectScreen.connect(this.menu, this.client, ServerAddress.parse(serverInfo.address), serverInfo, false, null);
    }

    public List<MenuPage.Action> itemActions(ServerInfo selected) {
        return List.of(
            new MenuPage.Action("Join", () -> this.activate(selected)),
            new MenuPage.Action("Edit", () -> this.editServer(selected)),
            new MenuPage.Action("Delete", () -> this.confirmDelete(selected), true)
        );
    }

    @Override
    public MenuPage.Action createAction() {
        return new MenuPage.Action("Add server", this::openAddServer);
    }

    @Override
    public List<MenuPage.Action> headerActions() {
        MenuPage.Action action = new MenuPage.Action("Direct connect", this::openDirectConnect);
        MenuPage.Action action2 = new MenuPage.Action("Refresh", this::open);
        return FabricLoader.getInstance().isModLoaded("viafabricplus")
            ? List.of(new MenuPage.Action("ViaFabricPlus", this::openProtocolSelection), action, action2)
            : List.of(action, action2);
    }

    private void openAddServer() {
        ServerInfo serverInfo = createServerInfo();
        this.client.setScreen(new AddServerScreen(this.menu, Text.translatable("manageServer.add.title"), var2 -> {
            if (var2) {
                ServerInfo serverInfo2 = this.serverList.tryUnhide(serverInfo.address);
                if (serverInfo2 != null) {
                    serverInfo2.copyWithSettingsFrom(serverInfo);
                } else {
                    this.serverList.add(serverInfo, false);
                }

                this.serverList.saveFile();
            }

            this.client.setScreen(this.menu);
        }, serverInfo));
    }

    private void editServer(ServerInfo selected) {
        ServerInfo serverInfo = new ServerInfo(selected.name, selected.address, ServerType.OTHER);
        serverInfo.copyWithSettingsFrom(selected);
        this.client.setScreen(new AddServerScreen(this.menu, Text.translatable("manageServer.edit.title"), var3 -> {
            if (var3) {
                selected.copyWithSettingsFrom(serverInfo);
                this.serverList.saveFile();
            }

            this.client.setScreen(this.menu);
        }, serverInfo));
    }

    private void pingServer(ServerInfo serverInfo, MultiplayerServerListPinger multiplayerServerListPinger) {
        serverInfo.setStatus(Status.PINGING);
        serverInfo.label = ScreenTexts.EMPTY;
        serverInfo.playerCountLabel = ScreenTexts.EMPTY;
        NetworkingBackend networkingBackend = NetworkingBackend.remote(this.client.options.shouldUseNativeTransport());
        Util.getDownloadWorkerExecutor().execute(() -> {
            try {
                multiplayerServerListPinger.add(serverInfo, () -> this.client.execute(this.serverList::saveFile), () -> markPinged(serverInfo), networkingBackend);
            } catch (UnknownHostException unknownHostException) {
                serverInfo.setStatus(Status.UNREACHABLE);
                serverInfo.label = Text.translatable("multiplayer.status.cannot_resolve");
            } catch (Exception exception) {
                serverInfo.setStatus(Status.UNREACHABLE);
                serverInfo.label = Text.translatable("multiplayer.status.cannot_connect");
            }
        });
    }

    private void openDirectConnect() {
        ServerInfo serverInfo = createServerInfo();
        this.client.setScreen(new DirectConnectScreen(this.menu, var2 -> {
            if (var2) {
                this.activate(serverInfo);
            } else {
                this.client.setScreen(this.menu);
            }
        }, serverInfo));
    }

    private WorldIcon serverIcon(ServerInfo serverInfo) {
        byte[] favicon = serverInfo.getFavicon();
        MultiplayerPage.Data_di data = this.map2.get(serverInfo);
        if (data != null && data.bytes() == favicon) {
            return data.icon();
        } else {
            if (data != null) {
                data.icon().destroy();
                this.map2.remove(serverInfo);
            }

            if (favicon == null) {
                return null;
            } else {
                WorldIcon icon = WorldIcon.forServer(this.client.getTextureManager(), serverInfo.address);

                try {
                    icon.load(NativeImage.read(favicon));
                } catch (IOException ioException) {
                    LOGGER_2.warn("Invalid favicon for server {}", serverInfo.name, ioException);
                    icon.destroy();
                    serverInfo.setFavicon(null);
                    return null;
                }

                this.map2.put(serverInfo, new MultiplayerPage.Data_di(favicon, icon));
                return icon;
            }
        }
    }

    public static void markPinged(ServerInfo serverInfo) {
        serverInfo.setStatus(serverInfo.protocolVersion == SharedConstants.getGameVersion().protocolVersion() ? Status.SUCCESSFUL : Status.INCOMPATIBLE);
    }

    private static int statusColor(ServerInfo serverInfo) {
        if (serverInfo.getStatus() != Status.SUCCESSFUL) {
            return serverInfo.getStatus() == Status.PINGING ? -1996488705 : -34182;
        } else {
            return serverInfo.ping < 80L ? -9508960 : (serverInfo.ping < 200L ? -11930 : -34182);
        }
    }

    private static ServerInfo createServerInfo() {
        return new ServerInfo(I18n.translate("selectServer.defaultName", new Object[0]), "", ServerType.OTHER);
    }

    private void confirmDelete(ServerInfo selected) {
        this.client
            .setScreen(
                new ConfirmScreen(
                    var2 -> {
                        if (var2) {
                            this.serverList.remove(selected);
                            this.serverList.saveFile();
                        }

                        this.client.setScreen(this.menu);
                    },
                    Text.translatable("selectServer.deleteQuestion"),
                    Text.translatable("selectServer.deleteWarning", new Object[]{selected.name}),
                    Text.translatable("selectServer.deleteButton"),
                    ScreenTexts.CANCEL
                )
            );
    }

    private static void drawTag(float x, float y, float width, String text, int color, float alpha) {
        Draw.rect(x, y, width, 16.0F, MainMenuScreen.fade(620756991, alpha), 8.0F);
        REGULAR.drawCentered(text, x + width / 2.0F, y + 8.0F - REGULAR.getInkCenterY(text, 8.5F), 8.5F, MainMenuScreen.fade(color, alpha));
    }

    private void openProtocolSelection() {
        try {
            Method method = Class.forName("com.viaversion.viafabricplus.ViaFabricPlus").getMethod("getImpl");
            Method method2 = method.getReturnType().getMethod("openProtocolSelectionScreen", Screen.class);
            method2.invoke(method.invoke(null), this.menu);
        } catch (ReflectiveOperationException | LinkageError throwable) {
            LOGGER_2.warn("Could not open ViaFabricPlus protocol selection", throwable);
            this.client
                .setScreen(
                    new NoticeScreen(
                        () -> this.client.setScreen(this.menu),
                        Text.literal("ViaFabricPlus"),
                        Text.literal("Could not open the protocol selector.")
                    )
                );
        }
    }

    @Override
    public float cardHeight() {
        return 112.0F;
    }

    public void renderCard(DrawContext context, ServerInfo serverInfo, MainMenuScreen.Box box, float alpha) {
        float f = 9.0F;
        float width = 42.0F;
        float x = box.x() + f;
        float y = box.y() + f;
        float centerY = y + width / 2.0F;
        float f5 = box.x() + box.w() / 2.0F;
        float f6 = box.w() - 2.0F * f;
        WorldIcon worldIcon = this.serverIcon(serverInfo);
        if (worldIcon != null) {
            Draw.texture(worldIcon.getTextureId(), x, y, width, width, 1.0F, 9.0F, MainMenuScreen.fade(-1, alpha));
        } else {
            Draw.rect(x, y, width, width, MainMenuScreen.fade(352321535, alpha), 9.0F);
            Unnamed_Dcx.draw("M", x + width / 2.0F, centerY, 20.0F, MainMenuScreen.fade(-1711276033, alpha));
        }

        int color = statusColor(serverInfo);
        float x2 = box.x() + box.w() - f - 6.0F;
        float y2 = centerY - 3.0F;
        Draw.glow(x2, y2, 6.0F, 6.0F, MainMenuScreen.fade(ColorUtil.replAlpha(color, 0.5F), alpha), 3.0F, 6.0F, 0.8F);
        Draw.rect(x2, y2, 6.0F, 6.0F, MainMenuScreen.fade(color, alpha), 3.0F);
        float f9 = x + width + 8.0F;
        float f10 = x2 - 8.0F;
        MainMenuScreen.Box settingsOverlayBox = this.menu.settingsOverlayBox();
        MutableText text = Text.literal(serverInfo.name).formatted(Formatting.BOLD);

        for (OrderedText orderedText : this.menuVersionLabel.lines(text, f10 - f9, 1)) {
            this.menuVersionLabel.draw(context, settingsOverlayBox, orderedText, (f9 + f10) / 2.0F, centerY, MainMenuScreen.fade(-1, alpha));
        }

        float y3 = box.y() + box.h() - f - 16.0F;
        Object object = serverInfo.getStatus() == Status.PINGING ? Text.literal("Pinging...") : serverInfo.label;
        List<OrderedText> list = this.menuVersionLabel2.lines((StringVisitable)object, f6, 3);
        boolean flag = serverInfo.getStatus() == Status.UNREACHABLE || serverInfo.getStatus() == Status.INCOMPATIBLE;
        int j = MainMenuScreen.fade(flag ? -38037 : -1711276033, alpha);
        float f11 = 11.0F;
        float centerY2 = (y + width + y3 - (float)(list.size() - 1) * f11) / 2.0F;

        for (OrderedText orderedText : list) {
            this.menuVersionLabel2.draw(context, settingsOverlayBox, orderedText, f5, centerY2, j);
            centerY2 += f11;
        }

        boolean flag1 = serverInfo.getStatus() == Status.SUCCESSFUL;
        String text2 = flag1 ? serverInfo.ping + " ms" : (serverInfo.getStatus() == Status.PINGING ? "..." : "Offline");
        text2 = REGULAR.fit(text2, 8.5F, f6 - 12.0F);
        if (!text2.isEmpty()) {
            float f13 = 5.0F;
            float width2 = REGULAR.getWidth(text2, 8.5F) + 12.0F;
            String text3 = flag1 ? REGULAR.fit(serverInfo.playerCountLabel.getString() + " online", 8.5F, f6 - width2 - f13 - 12.0F) : "";
            float width3 = text3.isEmpty() ? 0.0F : REGULAR.getWidth(text3, 8.5F) + 12.0F;
            float f16 = width2 + (text3.isEmpty() ? 0.0F : f13 + width3);
            float x3 = f5 - f16 / 2.0F;
            drawTag(x3, y3, width2, text2, color, alpha);
            if (!text3.isEmpty()) {
                drawTag(x3 + width2 + f13, y3, width3, text3, -1711276033, alpha);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_di(byte[] bytes, WorldIcon icon) {
    }
}

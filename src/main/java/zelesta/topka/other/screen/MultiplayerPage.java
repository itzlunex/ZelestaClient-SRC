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
    private static final Logger LOGGER = LoggerFactory.getLogger("client/MainMenu");
    private static final int INT_VALUE = -9508960;
    private static final int INT_VALUE_2 = -11930;
    private static final int INT_VALUE_3 = -34182;
    private static final int INT_VALUE_4 = 3;
    private static final float FLOAT_VALUE = 16.0F;
    private static final float FLOAT_VALUE_2 = 8.5F;
    private static final float FLOAT_VALUE_3 = 12.0F;
    private final Map<ServerInfo, MultiplayerPage.Data_di> map = new HashMap<>();
    private final MenuVersionLabel menuVersionLabel = new MenuVersionLabel(this.client.textRenderer, BOLD, 11.5F);
    private final MenuVersionLabel menuVersionLabel2 = new MenuVersionLabel(this.client.textRenderer, REGULAR, 9.0F);
    private ServerList serverList;
    private MultiplayerServerListPinger multiplayerServerListPinger;

    @Override
    public String subtitle() {
        return this.items.size() + (this.items.size() == 1 ? " server" : " servers");
    }

    public MultiplayerPage(MainMenuScreen var1) {
        super(var1, "Multiplayer");
    }

    @Override
    public void close() {
        if (this.multiplayerServerListPinger != null) {
            this.multiplayerServerListPinger.cancel();
            this.multiplayerServerListPinger = null;
        }

        this.map.values().forEach(var0 -> var0.icon().destroy());
        this.map.clear();
    }

    @Override
    public void open() {
        this.close();
        this.multiplayerServerListPinger = new MultiplayerServerListPinger();
        this.serverList = new ServerList(this.client);
        this.serverList.loadFile();
        ArrayList arraylist = new ArrayList(this.serverList.size());

        for (int i = 0; i < this.serverList.size(); i++) {
            ServerInfo serverinfo = this.serverList.get(i);
            arraylist.add(serverinfo);
            this.priv_qpw(serverinfo, this.multiplayerServerListPinger);
        }

        this.setItems(arraylist);
    }

    @Override
    public void tick() {
        if (this.multiplayerServerListPinger != null) {
            this.multiplayerServerListPinger.tick();
        }
    }

    public void activate(ServerInfo var1) {
        ConnectScreen.connect(this.menu, this.client, ServerAddress.parse(var1.address), var1, false, null);
    }

    public List<MenuPage.Action> itemActions(ServerInfo var1) {
        return List.of(
            new MenuPage.Action("Join", () -> this.activate(var1)),
            new MenuPage.Action("Edit", () -> this.priv_ipw(var1)),
            new MenuPage.Action("Delete", () -> this.priv_opw(var1), true)
        );
    }

    @Override
    public MenuPage.Action createAction() {
        return new MenuPage.Action("Add server", this::priv_epw);
    }

    @Override
    public List<MenuPage.Action> headerActions() {
        MenuPage.Action menupage$action = new MenuPage.Action("Direct connect", this::priv_upw);
        MenuPage.Action menupage$action1 = new MenuPage.Action("Refresh", this::open);
        return FabricLoader.getInstance().isModLoaded("viafabricplus")
            ? List.of(new MenuPage.Action("ViaFabricPlus", this::priv_vpw), menupage$action, menupage$action1)
            : List.of(menupage$action, menupage$action1);
    }

    private void priv_epw() {
        ServerInfo serverinfo = priv_xpw();
        this.client.setScreen(new AddServerScreen(this.menu, Text.translatable("manageServer.add.title"), var2 -> {
            if (var2) {
                ServerInfo serverinfox = this.serverList.tryUnhide(serverinfo.address);
                if (serverinfox != null) {
                    serverinfox.copyWithSettingsFrom(serverinfo);
                } else {
                    this.serverList.add(serverinfo, false);
                }

                this.serverList.saveFile();
            }

            this.client.setScreen(this.menu);
        }, serverinfo));
    }

    private void priv_ipw(ServerInfo var1) {
        ServerInfo serverinfo = new ServerInfo(var1.name, var1.address, ServerType.OTHER);
        serverinfo.copyWithSettingsFrom(var1);
        this.client.setScreen(new AddServerScreen(this.menu, Text.translatable("manageServer.edit.title"), var3 -> {
            if (var3) {
                var1.copyWithSettingsFrom(serverinfo);
                this.serverList.saveFile();
            }

            this.client.setScreen(this.menu);
        }, serverinfo));
    }

    private void priv_qpw(ServerInfo var1, MultiplayerServerListPinger var2) {
        var1.setStatus(Status.PINGING);
        var1.label = ScreenTexts.EMPTY;
        var1.playerCountLabel = ScreenTexts.EMPTY;
        NetworkingBackend networkingbackend = NetworkingBackend.remote(this.client.options.shouldUseNativeTransport());
        Util.getDownloadWorkerExecutor().execute(() -> {
            try {
                var2.add(var1, () -> this.client.execute(this.serverList::saveFile), () -> markPinged(var1), networkingbackend);
            } catch (UnknownHostException var5) {
                var1.setStatus(Status.UNREACHABLE);
                var1.label = Text.translatable("multiplayer.status.cannot_resolve");
            } catch (Exception var6) {
                var1.setStatus(Status.UNREACHABLE);
                var1.label = Text.translatable("multiplayer.status.cannot_connect");
            }
        });
    }

    private void priv_upw() {
        ServerInfo serverinfo = priv_xpw();
        this.client.setScreen(new DirectConnectScreen(this.menu, var2 -> {
            if (var2) {
                this.activate(serverinfo);
            } else {
                this.client.setScreen(this.menu);
            }
        }, serverinfo));
    }

    private WorldIcon priv_spw(ServerInfo var1) {
        byte[] abyte = var1.getFavicon();
        MultiplayerPage.Data_di multiplayerpage$data_di = this.map.get(var1);
        if (multiplayerpage$data_di != null && multiplayerpage$data_di.bytes() == abyte) {
            return multiplayerpage$data_di.icon();
        } else {
            if (multiplayerpage$data_di != null) {
                multiplayerpage$data_di.icon().destroy();
                this.map.remove(var1);
            }

            if (abyte == null) {
                return null;
            } else {
                WorldIcon worldicon = WorldIcon.forServer(this.client.getTextureManager(), var1.address);

                try {
                    worldicon.load(NativeImage.read(abyte));
                } catch (IOException var6) {
                    LOGGER.warn("Invalid favicon for server {}", var1.name, var6);
                    worldicon.destroy();
                    var1.setFavicon(null);
                    return null;
                }

                this.map.put(var1, new MultiplayerPage.Data_di(abyte, worldicon));
                return worldicon;
            }
        }
    }

    public static void markPinged(ServerInfo var0) {
        var0.setStatus(var0.protocolVersion == SharedConstants.getGameVersion().protocolVersion() ? Status.SUCCESSFUL : Status.INCOMPATIBLE);
    }

    private static int priv_zpw(ServerInfo var0) {
        if (var0.getStatus() != Status.SUCCESSFUL) {
            return var0.getStatus() == Status.PINGING ? -1996488705 : -34182;
        } else {
            return var0.ping < 80L ? -9508960 : (var0.ping < 200L ? -11930 : -34182);
        }
    }

    private static ServerInfo priv_xpw() {
        return new ServerInfo(I18n.translate("selectServer.defaultName", new Object[0]), "", ServerType.OTHER);
    }

    private void priv_opw(ServerInfo var1) {
        this.client
            .setScreen(
                new ConfirmScreen(
                    var2 -> {
                        if (var2) {
                            this.serverList.remove(var1);
                            this.serverList.saveFile();
                        }

                        this.client.setScreen(this.menu);
                    },
                    Text.translatable("selectServer.deleteQuestion"),
                    Text.translatable("selectServer.deleteWarning", new Object[]{var1.name}),
                    Text.translatable("selectServer.deleteButton"),
                    ScreenTexts.CANCEL
                )
            );
    }

    private static void priv_rpw(float var0, float var1, float var2, String var3, int var4, float var5) {
        Draw.rect(var0, var1, var2, 16.0F, MainMenuScreen.fade(620756991, var5), 8.0F);
        REGULAR.drawCentered(var3, var0 + var2 / 2.0F, var1 + 8.0F - REGULAR.getInkCenterY(var3, 8.5F), 8.5F, MainMenuScreen.fade(var4, var5));
    }

    private void priv_vpw() {
        try {
            Method method = Class.forName("com.viaversion.viafabricplus.ViaFabricPlus").getMethod("getImpl");
            Method method1 = method.getReturnType().getMethod("openProtocolSelectionScreen", Screen.class);
            method1.invoke(method.invoke(null), this.menu);
        } catch (ReflectiveOperationException | LinkageError var3) {
            LOGGER.warn("Could not open ViaFabricPlus protocol selection", var3);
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

    public void renderCard(DrawContext var1, ServerInfo var2, MainMenuScreen.Box var3, float var4) {
        float f = 9.0F;
        float f1 = 42.0F;
        float f2 = var3.x() + f;
        float f3 = var3.y() + f;
        float f4 = f3 + f1 / 2.0F;
        float f5 = var3.x() + var3.w() / 2.0F;
        float f6 = var3.w() - 2.0F * f;
        WorldIcon worldicon = this.priv_spw(var2);
        if (worldicon != null) {
            Draw.texture(worldicon.getTextureId(), f2, f3, f1, f1, 1.0F, 9.0F, MainMenuScreen.fade(-1, var4));
        } else {
            Draw.rect(f2, f3, f1, f1, MainMenuScreen.fade(352321535, var4), 9.0F);
            Unnamed_Dcx.draw("M", f2 + f1 / 2.0F, f4, 20.0F, MainMenuScreen.fade(-1711276033, var4));
        }

        int i = priv_zpw(var2);
        float f7 = var3.x() + var3.w() - f - 6.0F;
        float f8 = f4 - 3.0F;
        Draw.glow(f7, f8, 6.0F, 6.0F, MainMenuScreen.fade(ColorUtil.replAlpha(i, 0.5F), var4), 3.0F, 6.0F, 0.8F);
        Draw.rect(f7, f8, 6.0F, 6.0F, MainMenuScreen.fade(i, var4), 3.0F);
        float f9 = f2 + f1 + 8.0F;
        float f10 = f7 - 8.0F;
        MainMenuScreen.Box mainmenuscreen$box = this.menu.settingsOverlayBox();
        MutableText mutabletext = Text.literal(var2.name).formatted(Formatting.BOLD);

        for (OrderedText orderedtext : this.menuVersionLabel.lines(mutabletext, f10 - f9, 1)) {
            this.menuVersionLabel.draw(var1, mainmenuscreen$box, orderedtext, (f9 + f10) / 2.0F, f4, MainMenuScreen.fade(-1, var4));
        }

        float f18 = var3.y() + var3.h() - f - 16.0F;
        Object object = var2.getStatus() == Status.PINGING ? Text.literal("Pinging...") : var2.label;
        List<OrderedText> list = this.menuVersionLabel2.lines((StringVisitable)object, f6, 3);
        boolean flag = var2.getStatus() == Status.UNREACHABLE || var2.getStatus() == Status.INCOMPATIBLE;
        int j = MainMenuScreen.fade(flag ? -38037 : -1711276033, var4);
        float f11 = 11.0F;
        float f12 = (f3 + f1 + f18 - (float)(list.size() - 1) * f11) / 2.0F;

        for (OrderedText orderedtext1 : list) {
            this.menuVersionLabel2.draw(var1, mainmenuscreen$box, orderedtext1, f5, f12, j);
            f12 += f11;
        }

        boolean flag1 = var2.getStatus() == Status.SUCCESSFUL;
        String s1 = flag1 ? var2.ping + " ms" : (var2.getStatus() == Status.PINGING ? "..." : "Offline");
        s1 = REGULAR.fit(s1, 8.5F, f6 - 12.0F);
        if (!s1.isEmpty()) {
            float f13 = 5.0F;
            float f14 = REGULAR.getWidth(s1, 8.5F) + 12.0F;
            String s = flag1 ? REGULAR.fit(var2.playerCountLabel.getString() + " online", 8.5F, f6 - f14 - f13 - 12.0F) : "";
            float f15 = s.isEmpty() ? 0.0F : REGULAR.getWidth(s, 8.5F) + 12.0F;
            float f16 = f14 + (s.isEmpty() ? 0.0F : f13 + f15);
            float f17 = f5 - f16 / 2.0F;
            priv_rpw(f17, f18, f14, s1, i, var4);
            if (!s.isEmpty()) {
                priv_rpw(f17 + f14 + f13, f18, f15, s, -1711276033, var4);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_di(byte[] bytes, WorldIcon icon) {
    }
}

package zelesta.topka.other.manager;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Util;
import net.minecraft.text.Text;
import net.minecraft.world.level.storage.LevelStorage;
import net.minecraft.world.level.storage.LevelStorageException;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.world.EditWorldScreen;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.screen.world.WorldIcon;
import net.minecraft.util.path.SymlinkValidationException;
import net.minecraft.world.level.storage.LevelStorage.Session;
import net.minecraft.world.level.storage.LevelStorage.LevelList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.topka.other.screen.MainMenuScreen;
import zelesta.topka.other.screen.MenuListPage;
import zelesta.topka.other.screen.MenuPage;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Unnamed_Dcx;

@Environment(EnvType.CLIENT)
public final class WaypointManager extends MenuListPage<LevelSummary> {
    private static final Logger LOGGER = LoggerFactory.getLogger("client/MainMenu");
    private static final int INT_VALUE = 64;
    private final Map<String, Optional<WorldIcon>> map = new HashMap<>();
    private int intValue;

    @Override
    public String subtitle() {
        return this.items.size() + (this.items.size() == 1 ? " world" : " worlds");
    }

    public WaypointManager(MainMenuScreen var1) {
        super(var1, "Singleplayer");
    }

    @Override
    public void close() {
        this.map.values().forEach(var0 -> var0.ifPresent(WorldIcon::destroy));
        this.map.clear();
    }

    @Override
    public void open() {
        this.close();
        int i = ++this.intValue;
        LevelStorage levelstorage = this.client.getLevelStorage();

        LevelList levellist;
        try {
            levellist = levelstorage.getLevelList();
        } catch (LevelStorageException var5) {
            LOGGER.warn("Failed to list worlds for the main menu", var5);
            return;
        }

        levelstorage.loadSummaries(levellist).thenAcceptAsync(var2x -> {
            if (i == this.intValue) {
                this.setItems(var2x.stream().sorted().toList());
            }
        }, this.client).exceptionally(var0 -> {
            LOGGER.warn("Failed to load world summaries for the main menu", var0);
            return null;
        });
    }

    public void activate(LevelSummary var1) {
        if (!var1.isUnavailable()) {
            if (!var1.isImmediatelyLoadable()) {
                this.client.setScreen(new SelectWorldScreen(this.menu));
            } else {
                this.client.createIntegratedServerLoader().start(var1.getName(), () -> this.client.setScreen(this.menu));
            }
        }
    }

    public List<MenuPage.Action> itemActions(LevelSummary var1) {
        ArrayList arraylist = new ArrayList(3);
        arraylist.add(new MenuPage.Action("Play", () -> this.activate(var1)));
        if (var1.isEditable()) {
            arraylist.add(new MenuPage.Action("Edit", () -> this.priv_spx(var1)));
        }

        if (var1.isDeletable()) {
            arraylist.add(new MenuPage.Action("Delete", () -> this.priv_xpx(var1), true));
        }

        return arraylist;
    }

    @Override
    public MenuPage.Action createAction() {
        return new MenuPage.Action("New world", () -> CreateWorldScreen.show(this.client, () -> this.client.setScreen(this.menu)));
    }

    @Override
    public List<MenuPage.Action> headerActions() {
        return List.of(new MenuPage.Action("Open folder", () -> Util.getOperatingSystem().open(this.client.getLevelStorage().getSavesDirectory())));
    }

    private void priv_spx(LevelSummary var1) {
        String s = var1.getName();

        Session session;
        try {
            session = this.client.getLevelStorage().createSession(s);
        } catch (IOException | SymlinkValidationException var6) {
            LOGGER.error("Failed to access world {}", s, var6);
            SystemToast.addWorldAccessFailureToast(this.client, s);
            this.open();
            return;
        }

        try {
            this.client.setScreen(EditWorldScreen.create(this.client, session, var2x -> {
                session.tryClose();
                this.client.setScreen(this.menu);
            }));
        } catch (IOException var5) {
            session.tryClose();
            LOGGER.error("Failed to open world editor for {}", s, var5);
            SystemToast.addWorldAccessFailureToast(this.client, s);
            this.open();
        }
    }

    private void priv_xpx(LevelSummary var1) {
        this.client
            .setScreen(
                new ConfirmScreen(
                    var2 -> {
                        if (var2) {
                            this.priv_epx(var1.getName());
                        }

                        this.client.setScreen(this.menu);
                    },
                    Text.translatable("selectWorld.deleteQuestion"),
                    Text.translatable("selectWorld.deleteWarning", new Object[]{var1.getDisplayName()}),
                    Text.translatable("selectWorld.deleteButton"),
                    ScreenTexts.CANCEL
                )
            );
    }

    private void priv_epx(String var1) {
        try {
            Session session = this.client.getLevelStorage().createSessionWithoutSymlinkCheck(var1);

            try {
                session.deleteSessionLock();
            } catch (Throwable var6) {
                if (session != null) {
                    try {
                        session.close();
                    } catch (Throwable var5) {
                        var6.addSuppressed(var5);
                    }
                }

                throw var6;
            }

            if (session != null) {
                session.close();
            }
        } catch (IOException var7) {
            LOGGER.warn("Failed to delete world {}", var1, var7);
            SystemToast.addWorldDeleteFailureToast(this.client, var1);
        }
    }

    private Optional<WorldIcon> priv_zpx(LevelSummary var1) {
        Path path = var1.getIconPath();
        if (path != null && Files.isRegularFile(path)) {
            WorldIcon worldicon = WorldIcon.forWorld(this.client.getTextureManager(), var1.getName());

            try {
                Optional optional;
                try (InputStream inputstream = Files.newInputStream(path)) {
                    NativeImage nativeimage = NativeImage.read(inputstream);
                    if (nativeimage.getWidth() == 64 && nativeimage.getHeight() == 64) {
                        worldicon.load(nativeimage);
                        return Optional.of(worldicon);
                    }

                    nativeimage.close();
                    worldicon.destroy();
                    optional = Optional.empty();
                }

                return optional;
            } catch (IOException var10) {
                LOGGER.warn("Failed to load icon for world {}", var1.getName(), var10);
                worldicon.destroy();
                return Optional.empty();
            }
        } else {
            return Optional.empty();
        }
    }

    @Override
    public float cardHeight() {
        return 98.0F;
    }

    public void renderCard(DrawContext var1, LevelSummary var2, MainMenuScreen.Box var3, float var4) {
        Optional optional = this.map.computeIfAbsent(var2.getName(), var2xx -> this.priv_zpx(var2));
        if (optional.isPresent()) {
            float f = 0.5F * var3.h() / var3.w();
            Draw.texture(
                ((WorldIcon)optional.get()).getTextureId(),
                var3.x(),
                var3.y(),
                var3.w(),
                var3.h(),
                0.0F,
                0.5F - f,
                1.0F,
                0.5F + f,
                MainMenuScreen.fade(-1, var4),
                1.0F,
                12.0F
            );
        } else {
            int i = ColorUtil.client();
            Draw.gradientRect(
                var3.x(),
                var3.y(),
                var3.w(),
                var3.h(),
                new int[]{
                    MainMenuScreen.fade(ColorUtil.replAlpha(i, 0.35F), var4),
                    MainMenuScreen.fade(285212671, var4),
                    MainMenuScreen.fade(285212671, var4),
                    MainMenuScreen.fade(ColorUtil.replAlpha(i, 0.12F), var4)
                },
                12.0F
            );
            Unnamed_Dcx.draw("N", var3.x() + var3.w() - 26.0F, var3.y() + 26.0F, 28.0F, MainMenuScreen.fade(822083583, var4));
        }

        int j = MainMenuScreen.fade(-805306368, var4);
        Draw.gradientRect(var3.x(), var3.y(), var3.w(), var3.h(), new int[]{0, 0, j, j}, 12.0F);
        String s = MainMenuScreen.timeAgo(var2.getLastPlayed());
        float f1 = REGULAR.getWidth(s, 8.5F) + 12.0F;
        Draw.rect(var3.x() + 8.0F, var3.y() + 8.0F, f1, 15.0F, MainMenuScreen.fade(1879048192, var4), 7.5F);
        REGULAR.draw(s, var3.x() + 14.0F, var3.y() + 11.5F, 8.5F, MainMenuScreen.fade(-1711276033, var4));
        float f2 = var3.w() - 20.0F;
        BOLD.draw(
            MainMenuScreen.ellipsize(BOLD, var2.getDisplayName(), 12.0F, f2), var3.x() + 10.0F, var3.y() + var3.h() - 32.0F, 12.0F, MainMenuScreen.fade(-1, var4)
        );
        String s1 = MainMenuScreen.ellipsize(REGULAR, var2.getDetails().getString(), 9.0F, f2);
        REGULAR.draw(s1, var3.x() + 10.0F, var3.y() + var3.h() - 16.0F, 9.0F, MainMenuScreen.fade(var2.isUnavailable() ? -38037 : -1711276033, var4));
    }
}

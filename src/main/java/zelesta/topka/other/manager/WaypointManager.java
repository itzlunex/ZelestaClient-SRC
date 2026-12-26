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

    public WaypointManager(MainMenuScreen menu) {
        super(menu, "Singleplayer");
    }

    @Override
    public void close() {
        this.map.values().forEach(optional -> optional.ifPresent(WorldIcon::destroy));
        this.map.clear();
    }

    @Override
    public void open() {
        this.close();
        int i = ++this.intValue;
        LevelStorage levelStorage = this.client.getLevelStorage();

        LevelList levelList;
        try {
            levelList = levelStorage.getLevelList();
        } catch (LevelStorageException levelStorageException) {
            LOGGER.warn("Failed to list worlds for the main menu", levelStorageException);
            return;
        }

        levelStorage.loadSummaries(levelList).thenAcceptAsync(list -> {
            if (i == this.intValue) {
                this.setItems(list.stream().sorted().toList());
            }
        }, this.client).exceptionally(throwable -> {
            LOGGER.warn("Failed to load world summaries for the main menu", throwable);
            return null;
        });
    }

    public void activate(LevelSummary selected) {
        if (!selected.isUnavailable()) {
            if (!selected.isImmediatelyLoadable()) {
                this.client.setScreen(new SelectWorldScreen(this.menu));
            } else {
                this.client.createIntegratedServerLoader().start(selected.getName(), () -> this.client.setScreen(this.menu));
            }
        }
    }

    public List<MenuPage.Action> itemActions(LevelSummary selected) {
        ArrayList list = new ArrayList(3);
        list.add(new MenuPage.Action("Play", () -> this.activate(selected)));
        if (selected.isEditable()) {
            list.add(new MenuPage.Action("Edit", () -> this.editWorld(selected)));
        }

        if (selected.isDeletable()) {
            list.add(new MenuPage.Action("Delete", () -> this.confirmDelete(selected), true));
        }

        return list;
    }

    @Override
    public MenuPage.Action createAction() {
        return new MenuPage.Action("New world", () -> CreateWorldScreen.show(this.client, () -> this.client.setScreen(this.menu)));
    }

    @Override
    public List<MenuPage.Action> headerActions() {
        return List.of(new MenuPage.Action("Open folder", () -> Util.getOperatingSystem().open(this.client.getLevelStorage().getSavesDirectory())));
    }

    private void editWorld(LevelSummary selected) {
        String name = selected.getName();

        Session session;
        try {
            session = this.client.getLevelStorage().createSession(name);
        } catch (IOException | SymlinkValidationException exception) {
            LOGGER.error("Failed to access world {}", name, exception);
            SystemToast.addWorldAccessFailureToast(this.client, name);
            this.open();
            return;
        }

        try {
            this.client.setScreen(EditWorldScreen.create(this.client, session, var2x -> {
                session.tryClose();
                this.client.setScreen(this.menu);
            }));
        } catch (IOException ioException) {
            session.tryClose();
            LOGGER.error("Failed to open world editor for {}", name, ioException);
            SystemToast.addWorldAccessFailureToast(this.client, name);
            this.open();
        }
    }

    private void confirmDelete(LevelSummary selected) {
        this.client
            .setScreen(
                new ConfirmScreen(
                    var2 -> {
                        if (var2) {
                            this.deleteWorld(selected.getName());
                        }

                        this.client.setScreen(this.menu);
                    },
                    Text.translatable("selectWorld.deleteQuestion"),
                    Text.translatable("selectWorld.deleteWarning", new Object[]{selected.getDisplayName()}),
                    Text.translatable("selectWorld.deleteButton"),
                    ScreenTexts.CANCEL
                )
            );
    }

    private void deleteWorld(String name) {
        try {
            Session sessionWithoutSymlinkCheck = this.client.getLevelStorage().createSessionWithoutSymlinkCheck(name);

            try {
                sessionWithoutSymlinkCheck.deleteSessionLock();
            } catch (Throwable throwable) {
                if (sessionWithoutSymlinkCheck != null) {
                    try {
                        sessionWithoutSymlinkCheck.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }
                }

                throw throwable;
            }

            if (sessionWithoutSymlinkCheck != null) {
                sessionWithoutSymlinkCheck.close();
            }
        } catch (IOException ioException) {
            LOGGER.warn("Failed to delete world {}", name, ioException);
            SystemToast.addWorldDeleteFailureToast(this.client, name);
        }
    }

    private Optional<WorldIcon> loadIcon(LevelSummary levelSummary) {
        Path iconPath = levelSummary.getIconPath();
        if (iconPath != null && Files.isRegularFile(iconPath)) {
            WorldIcon worldIcon = WorldIcon.forWorld(this.client.getTextureManager(), levelSummary.getName());

            try {
                Optional optional;
                try (InputStream input = Files.newInputStream(iconPath)) {
                    NativeImage nativeImage = NativeImage.read(input);
                    if (nativeImage.getWidth() == 64 && nativeImage.getHeight() == 64) {
                        worldIcon.load(nativeImage);
                        return Optional.of(worldIcon);
                    }

                    nativeImage.close();
                    worldIcon.destroy();
                    optional = Optional.empty();
                }

                return optional;
            } catch (IOException ioException) {
                LOGGER.warn("Failed to load icon for world {}", levelSummary.getName(), ioException);
                worldIcon.destroy();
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

    public void renderCard(DrawContext context, LevelSummary levelSummary, MainMenuScreen.Box box, float alpha) {
        Optional ifAbsent = this.map.computeIfAbsent(levelSummary.getName(), text -> this.loadIcon(levelSummary));
        if (ifAbsent.isPresent()) {
            float f = 0.5F * box.h() / box.w();
            Draw.texture(
                ((WorldIcon)ifAbsent.get()).getTextureId(),
                box.x(),
                box.y(),
                box.w(),
                box.h(),
                0.0F,
                0.5F - f,
                1.0F,
                0.5F + f,
                MainMenuScreen.fade(-1, alpha),
                1.0F,
                12.0F
            );
        } else {
            int client = ColorUtil.client();
            Draw.gradientRect(
                box.x(),
                box.y(),
                box.w(),
                box.h(),
                new int[]{
                    MainMenuScreen.fade(ColorUtil.replAlpha(client, 0.35F), alpha),
                    MainMenuScreen.fade(285212671, alpha),
                    MainMenuScreen.fade(285212671, alpha),
                    MainMenuScreen.fade(ColorUtil.replAlpha(client, 0.12F), alpha)
                },
                12.0F
            );
            Unnamed_Dcx.draw("N", box.x() + box.w() - 26.0F, box.y() + 26.0F, 28.0F, MainMenuScreen.fade(822083583, alpha));
        }

        int j = MainMenuScreen.fade(-805306368, alpha);
        Draw.gradientRect(box.x(), box.y(), box.w(), box.h(), new int[]{0, 0, j, j}, 12.0F);
        String text = MainMenuScreen.timeAgo(levelSummary.getLastPlayed());
        float width = REGULAR.getWidth(text, 8.5F) + 12.0F;
        Draw.rect(box.x() + 8.0F, box.y() + 8.0F, width, 15.0F, MainMenuScreen.fade(1879048192, alpha), 7.5F);
        REGULAR.draw(text, box.x() + 14.0F, box.y() + 11.5F, 8.5F, MainMenuScreen.fade(-1711276033, alpha));
        float width2 = box.w() - 20.0F;
        BOLD.draw(
            MainMenuScreen.ellipsize(BOLD, levelSummary.getDisplayName(), 12.0F, width2), box.x() + 10.0F, box.y() + box.h() - 32.0F, 12.0F, MainMenuScreen.fade(-1, alpha)
        );
        String text2 = MainMenuScreen.ellipsize(REGULAR, levelSummary.getDetails().getString(), 9.0F, width2);
        REGULAR.draw(text2, box.x() + 10.0F, box.y() + box.h() - 16.0F, 9.0F, MainMenuScreen.fade(levelSummary.isUnavailable() ? -38037 : -1711276033, alpha));
    }
}

package zelesta.topka.other.screen;

import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.util.Util;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.level.storage.LevelStorage;
import net.minecraft.world.level.storage.LevelStorageException;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.option.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screen.option.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.ServerList;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.world.level.storage.LevelStorage.LevelList;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.hud.ZelestaHud;
import zelesta.hud.gui.HitSounds;
import zelesta.hud.gui.SoundPlayer;
import zelesta.hud.gui.UiSound;
import zelesta.hud.gui.UiSounds;
import zelesta.hud.module.HudModules;
import zelesta.hud.module.impl.SoundsModule;
import zelesta.topka.other.boot.BootIntroOverlay;
import zelesta.topka.other.config.ConfigPaths;
import zelesta.topka.other.manager.WaypointManager;
import zelesta.topka.other.theme.ThemeColors;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Easings;
import zelesta.topka.other.utils.render.GlassBlurRenderer;
import zelesta.topka.other.utils.render.MainMenuShaderRenderer;
import zelesta.topka.other.utils.render.Render2D;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.SceneSnapshot;
import zelesta.topka.other.utils.render.UiScale;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public class MainMenuScreen extends Screen {
    private static final Font FONT = FontRegistry.sf_bold;
    private static final Font FONT_2 = FontRegistry.sf_medium;
    private static final Font FONT_3 = FontRegistry.sf_regular;
    private static final MainMenuScreen.Mode_dg[] MODE_DGS = Arrays.stream(MainMenuScreen.Mode_dg.values())
        .filter(mode -> mode != MainMenuScreen.Mode_dg.MODS || FabricLoader.getInstance().isModLoaded("modmenu"))
        .toArray(MainMenuScreen.Mode_dg[]::new);
    private static final Logger LOGGER_3 = LoggerFactory.getLogger("client/MainMenu");
    private static final Path PATH = ConfigPaths.ROOT.resolve("main_menu.properties");
    private static final int[] SETTINGS = loadSettings();
    private static final MainMenuShaderRenderer MAIN_MENU_SHADER_RENDERER = new MainMenuShaderRenderer();
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_TIME_FORMATTER_2 = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH);
    private static final float FLOAT_VALUE_77 = (float)Math.tan(Math.toRadians(35.0));
    private static final float[] FLOAT_VALUES = new float[]{0.0F, 0.25F, 0.55F, 1.0F};
    private static final float[] FLOAT_VALUES_2 = new float[]{0.0F, 0.6F, 1.3F};
    private static final float[] FLOAT_VALUES_3 = new float[]{0.5F, 0.75F, 1.0F};
    private static final float[] FLOAT_VALUES_4 = new float[]{240.0F, 300.0F, 320.0F};
    private static final MainMenuScreen.Data_gb[] DATA_GBS = new MainMenuScreen.Data_gb[]{
        new MainMenuScreen.Data_gb(16766042, 14711314, 0.85F, 0.0F),
        new MainMenuScreen.Data_gb(16054010, 8358040, 0.95F, 0.0F),
        new MainMenuScreen.Data_gb(16054522, 14016230, 0.2F, 1.0F),
        new MainMenuScreen.Data_gb(16764344, 12876390, 0.8F, 0.0F),
        new MainMenuScreen.Data_gb(5788262, 1446685, 0.65F, 0.0F),
        new MainMenuScreen.Data_gb(16777215, 15130578, 0.25F, 0.0F),
        new MainMenuScreen.Data_gb(16777215, 13225946, 0.3F, 0.0F)
    };
    private static final Vector3f[] VECTOR3FS = new Vector3f[0];
    private static final float FLOAT_VALUE_78 = 40.0F;
    private static final float FLOAT_VALUE_79 = 0.0F;
    private static final float FLOAT_VALUE_80 = 2.4F;
    private static final float FLOAT_VALUE_81 = -0.02F;
    private static final int INT_VALUE_22 = -38037;
    private static final int INT_VALUE_23 = -1;
    private static final int INT_VALUE_24 = -1711276033;
    private static final int INT_VALUE_25 = 1728053247;
    private static final long LONG_VALUE_4 = 650L;
    private static final long LONG_VALUE_5 = 520L;
    private static final float FLOAT_VALUE_82 = 33.0F;
    private static final float FLOAT_VALUE_83 = 44.0F;
    private static final float FLOAT_VALUE_84 = 6.0F;
    private static final float FLOAT_VALUE_85 = 12.0F;
    private static final float FLOAT_VALUE_86 = 27.0F;
    private static final float FLOAT_VALUE_87 = 6.0F;
    private static final float FLOAT_VALUE_88 = 10.0F;
    private static final float FLOAT_VALUE_89 = 20.0F;
    private static final float FLOAT_VALUE_90 = 18.0F;
    private static final float FLOAT_VALUE_91 = 236.0F;
    private static final float FLOAT_VALUE_92 = 16.0F;
    private static final float FLOAT_VALUE_93 = 14.0F;
    private static final float FLOAT_VALUE_94 = 34.0F;
    private static final float FLOAT_VALUE_95 = 0.9F;
    private static final float FLOAT_VALUE_96 = 9.0F;
    private static MainMenuScreen frameHost;
    private static boolean flag12;
    private static boolean flag13;
    private static boolean flag14;
    private static int intValue8;
    private static float floatValue66 = 1.0F;
    private static Identifier identifier;
    private long lastTime13 = Util.getMeasuringTimeMs();
    private boolean flag15;
    private boolean flag16;
    private final float[] floatValues7 = new float[MODE_DGS.length];
    private final List<MainMenuScreen.Data_df> list7 = new ArrayList<>();
    private final List<MainMenuScreen.Data_dx> list8 = new ArrayList<>();
    private final MenuPets menuPets = new MenuPets(new MainMenuScreen.Inner_gp());
    private final MenuPetPhysics menuPetPhysics = new MenuPetPhysics(this.menuPets);
    private long lastTime14 = System.nanoTime();
    private long lastTime15;
    private long longValue4;
    private long longValue5;
    private long longValue6;
    private long longValue7;
    private boolean flag17;
    private boolean flag18;
    private float frameDt;
    private float floatValue67;
    private int intValue9 = -1;
    private int intValue10 = -1;
    private float floatValue68 = -1.0F;
    private float alpha5;
    private float alpha6;
    private float current3;
    private float target2;
    private boolean flag19;
    private float floatValue69 = 3.0F;
    private float floatValue70 = -10.0F;
    private float floatValue71 = -1.0F;
    private float progress4;
    private boolean flag20;
    private boolean flag21;
    private float alpha7;
    private boolean flag22;
    private float current4;
    private float current5;
    private float floatValue72;
    private float floatValue73 = 1.0F;
    private float floatValue74;
    private float floatValue75;
    private long lastTime16;
    private float current6;
    private long lastTime17;
    private boolean flag23;
    private volatile LevelSummary levelSummary;
    private ServerInfo serverInfo;
    private int intValue11;
    private Supplier<SkinTextures> supplier;
    private final WaypointManager waypointManager = new WaypointManager(this);
    private final MultiplayerPage multiplayerPage = new MultiplayerPage(this);
    private final QuickSettingsPage quickSettingsPage = new QuickSettingsPage(this);
    private MainMenuScreen.Mode_dg multiplayer;
    private MenuPage menuPage;
    private float current7;
    private float width9;
    private boolean flag24;
    private final String text = randomGreeting();
    private static final float FLOAT_VALUE_97 = 0.72F;

    public MainMenuScreen() {
        super(Text.literal("Main Menu"));
    }

    public void hoverSound() {
        this.playHitSound(HitSounds.UI_HOVER, 0.35F, 1.05F);
    }

    public void pressSound() {
        this.playHitSound(HitSounds.UI_CLICK, 0.5F, 1.0F);
    }

    private void playUiSound(UiSound water, float var2, float var3) {
        SoundPlayer.play(water.id(), var2 * soundVolume(), var3);
    }

    private float entranceProgress(int var1) {
        return easeOut((this.floatValue67 - 0.25F - (float)var1 * 0.07F) / 0.75F);
    }

    private static float soundVolume() {
        if (settingValue(MainMenuScreen.Setting.SOUNDS) != 0) {
            return 0.0F;
        } else {
            SoundsModule sounds = HudModules.sounds();
            return sounds == null ? 0.6F : sounds.volume(UiSounds.Category.MENU);
        }
    }

    public static String timeAgo(long lastPlayed) {
        long i = Math.max(0L, (System.currentTimeMillis() - lastPlayed) / 60000L);
        if (i < 1L) {
            return "just now";
        } else if (i < 60L) {
            return i + "m ago";
        } else {
            long j = i / 60L;
            if (j < 24L) {
                return j + "h ago";
            } else {
                long k = j / 24L;
                return k + "d ago";
            }
        }
    }

    private static void writeSettings(int[] settings) {
        Properties properties = new Properties();

        for (MainMenuScreen.Setting setting : MainMenuScreen.Setting.values()) {
            properties.setProperty(
                setting.name().toLowerCase(Locale.ROOT), setting.options[settings[setting.ordinal()]]
            );
        }

        try {
            Files.createDirectories(PATH.getParent());

            try (BufferedWriter bufferedWriter = Files.newBufferedWriter(PATH, StandardCharsets.UTF_8)) {
                properties.store(bufferedWriter, null);
            }
        } catch (IOException ioException) {
            LOGGER_3.warn("Failed to save main menu settings to {}", PATH, ioException);
        }
    }

    private float sidebarWidth() {
        return MathHelper.clamp((float)this.width * 0.31F, 220.0F, 310.0F);
    }

    private MainMenuScreen.Box buttonBox(int var1) {
        return new MainMenuScreen.Box(16.0F, this.buttonsTop() + (float)var1 * this.buttonHeight(), this.sidebarWidth() - 36.0F, this.buttonHeight() - 4.0F);
    }

    private static String randomGreeting() {
        String[] astring = greetingsFor(LocalTime.now().getHour());
        return astring[ThreadLocalRandom.current().nextInt(astring.length)];
    }

    private int buttonAt(double x, double y) {
        MainMenuScreen.Mode_dg[] modeDgs = MODE_DGS;

        for (int i = 0; i < modeDgs.length; i++) {
            MainMenuScreen.Box box = this.buttonBox(i);
            float w = Math.min(box.w(), this.buttonWidth(modeDgs[i], i == this.intValue9));
            if (new MainMenuScreen.Box(box.x(), box.y() - 2.0F, w, this.buttonHeight()).contains(x, y)) {
                return i;
            }
        }

        return -1;
    }

    private float buttonHeight() {
        float f = (float)this.height - 44.0F - 6.0F - 16.0F - 17.0F - 8.0F;
        return MathHelper.clamp(f / (float)MODE_DGS.length, 22.0F, 33.0F);
    }

    private MainMenuScreen.Box pageBox() {
        float x = this.sidebarWidth() + 4.0F;
        float contentTop = contentTop();
        return new MainMenuScreen.Box(x, contentTop, (float)this.width - x - 16.0F, (float)this.height - contentTop - 16.0F);
    }

    private void loadServers() {
        ServerList serverList = new ServerList(this.client);
        serverList.loadFile();
        this.intValue11 = serverList.size();
        this.serverInfo = this.intValue11 > 0 ? serverList.get(0) : null;
    }

    private static float contentTop() {
        return 56.0F;
    }

    private boolean isOverPage(double x, double y) {
        return this.multiplayer != null && this.current7 > 0.5F && this.pageBox().contains(x, y);
    }

    private static String[] greetingsFor(int hour) {
        if (hour < 4) {
            return new String[]{
                "It's past midnight. Your bed filed a missing person report",
                "Go to sleep. The creepers will still be here tomorrow",
                "Nothing good happens after 2am. Except this, obviously"
            };
        } else if (hour < 6) {
            return new String[]{"Up this early or never went to bed? Don't answer", "The sun isn't even up and neither should you be"};
        } else if (hour < 9) {
            return new String[]{"Good morning. Coffee first, diamonds later", "Rise and grind. Mostly grind"};
        } else if (hour < 12) {
            return new String[]{"Morning! Totally not skipping something important", "Good morning, productivity can wait"};
        } else if (hour < 14) {
            return new String[]{"Lunch break counts as gaming time, right?", "Midday already. Touch grass? This grass counts"};
        } else if (hour < 18) {
            return new String[]{"Good afternoon, professional block placer", "Afternoon. Homework can do itself"};
        } else {
            return hour < 22
                ? new String[]{"Good evening. Just one more game, they said", "Evening! Peak gaming hours detected"}
                : new String[]{"Bedtime was an hour ago, but who's counting", "Sleep is just lag for humans", "Late night session? Bold move"};
        }
    }

    public float frameDt() {
        return this.frameDt;
    }

    private float buttonsTop() {
        float f = this.buttonHeight() * (float)MODE_DGS.length;
        float f1 = (float)this.height * 0.5F - f * 0.5F - 6.0F;
        float f2 = (float)this.height - 16.0F - 17.0F - 8.0F - f;
        return MathHelper.clamp(f1, 50.0F, Math.max(50.0F, f2));
    }

    private MainMenuScreen.Box settingsButtonBox() {
        return new MainMenuScreen.Box((float)this.width - 16.0F - 34.0F, 14.0F, 34.0F, 34.0F);
    }

    private float buttonWidth(MainMenuScreen.Mode_dg modeDg, boolean var2) {
        float f = 57.0F + FONT_2.getWidth(this.buttonLabel(modeDg), 15.0F);
        String text = this.visibleSubtitle(modeDg, var2);
        return text == null ? f : f + 10.0F + FONT_3.getWidth(text, 10.5F);
    }

    private void loadWorlds() {
        LevelStorage levelStorage = this.client.getLevelStorage();

        LevelList levelList;
        try {
            levelList = levelStorage.getLevelList();
        } catch (LevelStorageException levelStorageException) {
            LOGGER_3.warn("Failed to list worlds for the main menu", levelStorageException);
            return;
        }

        if (!levelList.isEmpty()) {
            levelStorage.loadSummaries(levelList)
                .thenAccept(
                    list -> this.levelSummary = list.stream()
                            .filter(levelSummary -> !levelSummary.isUnavailable())
                            .max(Comparator.comparingLong(LevelSummary::getLastPlayed))
                            .orElse(null)
                )
                .exceptionally(throwable -> {
                    LOGGER_3.warn("Failed to load world summaries for the main menu", throwable);
                    return null;
                });
        }
    }

    private static int settingValue(MainMenuScreen.Setting setting) {
        return SETTINGS[setting.ordinal()];
    }

    private static int buttonIndex(MainMenuScreen.Mode_dg accounts) {
        return Arrays.asList(MODE_DGS).indexOf(accounts);
    }

    private static void saveSettings() {
        writeSettings(SETTINGS);
    }

    private static int[] loadSettings() {
        MainMenuScreen.Setting[] settings = MainMenuScreen.Setting.values();
        int[] settings2 = new int[settings.length];

        for (MainMenuScreen.Setting setting : settings) {
            settings2[setting.ordinal()] = setting.fallback;
        }

        if (!Files.exists(PATH)) {
            writeSettings(settings2);
            return settings2;
        } else {
            Properties properties = new Properties();

            try (BufferedReader bufferedReader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                properties.load(bufferedReader);
            } catch (IOException ioException) {
                LOGGER_3.warn("Failed to read main menu settings from {}", PATH, ioException);
                return settings2;
            }

            for (MainMenuScreen.Setting setting : settings) {
                int index = Arrays.asList(setting.options).indexOf(properties.getProperty(setting.name().toLowerCase(Locale.ROOT)));
                if (index >= 0) {
                    settings2[setting.ordinal()] = index;
                }
            }

            return settings2;
        }
    }

    private static boolean isSettingAvailable(MainMenuScreen.Setting setting) {
        return setting != MainMenuScreen.Setting.TIME
            || MainMenuShaderRenderer.Biome.values()[settingValue(MainMenuScreen.Setting.BIOME)] != MainMenuShaderRenderer.Biome.DARK;
    }

    private void layoutPets(boolean var1) {
        MainMenuShaderRenderer.Biome currentBiome = this.currentBiome();
        this.floatValue72 = currentBiome.stageHeight(40.0F, 0.0F) + 1.0F + 2.4F;
        this.menuPets
            .layout(
                currentBiome,
                40.0F,
                this.floatValue72,
                0.0F,
                -0.02F,
                FLOAT_VALUE_77,
                (float)this.width / (float)Math.max(1, this.height),
                this.sidebarWidth() / (float)Math.max(1, this.width),
                var1
            );
        this.menuPetPhysics.place(this.menuPets.playerSpot(), this.menuPets.screenLimitX(), this.menuPets.clearX(), this.menuPets.frontZ());
    }

    private MainMenuScreen.Box footerLinkBox(int var1) {
        String[] astring = new String[]{"Language", "Accessibility"};
        float f = 28.0F;

        for (int i = 0; i < var1; i++) {
            f += FONT_3.getWidth(astring[i], 10.5F) + 16.0F;
        }

        return new MainMenuScreen.Box(f - 3.0F, (float)this.height - 16.0F - 17.0F, FONT_3.getWidth(astring[var1], 10.5F) + 6.0F, 15.0F);
    }

    private void playHitSound(HitSounds uiClick, float var2, float var3) {
        SoundPlayer.play(uiClick.id(), var2 * soundVolume(), var3);
    }

    private static int contrastColor(int color) {
        float f = ((float)ColorUtil.red(color) * 0.299F + (float)ColorUtil.green(color) * 0.587F + (float)ColorUtil.blue(color) * 0.114F) / 255.0F;
        return f > 0.6F ? -15724010 : -1;
    }

    private MenuPage pageFor(MainMenuScreen.Mode_dg multiplayer) {
        return (MenuPage)(switch (multiplayer) {
            case SINGLEPLAYER -> this.waypointManager;
            case MULTIPLAYER -> this.multiplayerPage;
            default -> null;
            case OPTIONS -> this.quickSettingsPage;
        });
    }

    private void togglePage(MainMenuScreen.Mode_dg multiplayer) {
        if (this.multiplayer != null) {
            this.pageFor(this.multiplayer).close();
        }

        this.multiplayer = this.multiplayer == multiplayer ? null : multiplayer;
        if (this.multiplayer != null) {
            this.menuPage = this.pageFor(this.multiplayer);
            this.menuPage.open();
        }
    }

    private float settingsContentHeight() {
        float f = 0.0F;
        float f1 = 212.0F;

        for (MainMenuScreen.Setting setting : MainMenuScreen.Setting.values()) {
            if (isSettingAvailable(setting)) {
                f += 16.0F;
                float f2 = 0.0F;

                for (String option : setting.options) {
                    float f3 = FONT_2.getWidth(option, 10.0F) + 16.0F;
                    if (f2 > 0.0F && f2 + f3 > f1) {
                        f2 = 0.0F;
                        f += 23.0F;
                    }

                    f2 += f3 + 5.0F;
                }

                f += 28.0F;
            }
        }

        return f;
    }

    public static MainMenuScreen frameHost() {
        return frameHost;
    }

    public MainMenuScreen.Box frameBox(int width, int height) {
        if (this.width != width || this.height != height) {
            this.width = width;
            this.height = height;
            this.layoutPets(false);
        }

        return this.pageBox();
    }

    private MainMenuScreen.Box settingsPanelBox() {
        float contentTop = contentTop();
        return new MainMenuScreen.Box(
            (float)this.width - 236.0F - 16.0F, contentTop, 236.0F, Math.min(this.settingsContentHeight() + 16.0F, (float)this.height - contentTop - 16.0F)
        );
    }

    private float maxSettingsScroll() {
        return Math.max(0.0F, this.settingsContentHeight() + 16.0F - this.settingsPanelBox().h());
    }

    public static float easeOut(float current) {
        return (float)Easings.IOS.ease((double)MathHelper.clamp(current, 0.0F, 1.0F));
    }

    public static String ellipsize(Font regular, String displayName, float size, float width) {
        if (regular.getWidth(displayName, size) <= width) {
            return displayName;
        } else {
            String text = displayName;

            while (text.length() > 1 && regular.getWidth(text + "...", size) > width) {
                text = text.substring(0, text.length() - 1);
            }

            return text + "...";
        }
    }

    private MainMenuScreen.Box recallButtonBox() {
        String text = "Recall letters";
        float w = FONT_2.getWidth(text, 10.5F) + 26.0F;
        return new MainMenuScreen.Box((float)this.width - w - 16.0F, (float)this.height - 20.0F - 16.0F, w, 20.0F);
    }

    public boolean frameClick(Click click, boolean var2) {
        double x = click.x();
        double y = click.y();
        int i = this.buttonAt(x, y);
        boolean flagx = i >= 0 || this.footerLinkBox(0).contains(x, y) || this.footerLinkBox(1).contains(x, y);
        if (!flagx || click.button() != 0) {
            return false;
        } else if (i == buttonIndex(MainMenuScreen.Mode_dg.ACCOUNTS) && this.client.currentScreen instanceof AccountManagerScreen) {
            this.playHitSound(HitSounds.UI_CLICK, 0.5F, 1.0F);
            return true;
        } else {
            this.client.setScreen(this);
            if (i >= 0 && MODE_DGS[i] == this.multiplayer) {
                this.playHitSound(HitSounds.UI_CLICK, 0.5F, 1.0F);
            } else {
                this.mouseClicked(click, var2);
            }

            return true;
        }
    }

    private void uploadUniforms() {
        MainMenuShaderRenderer.Biome currentBiome = this.currentBiome();
        int i = settingValue(MainMenuScreen.Setting.QUALITY);
        int j = settingValue(MainMenuScreen.Setting.LETTERS);
        int k = settingValue(MainMenuScreen.Setting.FOG);
        MAIN_MENU_SHADER_RENDERER.set(1, 0.0F, -0.02F, 40.0F, (float)currentBiome.ordinal());
        MAIN_MENU_SHADER_RENDERER.set(2, this.floatValue74, this.floatValue75, this.floatValue73, FLOAT_VALUES_4[i]);
        this.applyDarkBiome();
        MainMenuScreen.Data_gb dataGb = DATA_GBS[j];
        MAIN_MENU_SHADER_RENDERER.set(4, FLOAT_VALUES[k], this.nightAmount(), dataGb.metal(), 1.0F);
        int color = dataGb.top();
        int color2 = dataGb.bottom();
        MAIN_MENU_SHADER_RENDERER.set(
            5, (float)ColorUtil.red(color) / 255.0F, (float)ColorUtil.green(color) / 255.0F, (float)ColorUtil.blue(color) / 255.0F, this.floatValue72
        );
        MAIN_MENU_SHADER_RENDERER.set(6, (float)ColorUtil.red(color2) / 255.0F, (float)ColorUtil.green(color2) / 255.0F, (float)ColorUtil.blue(color2) / 255.0F, 0.0F);
        MAIN_MENU_SHADER_RENDERER.set(80, FLOAT_VALUE_77, dataGb.glass(), 0.0F, 0.0F);
        int weatherIndex = weatherIndex();
        MAIN_MENU_SHADER_RENDERER.set(139, (float)weatherIndex, 0.0F, this.lightningFlash(weatherIndex), 0.0F);
        this.menuPets.uploadStage(MAIN_MENU_SHADER_RENDERER);
        this.menuPets.upload(MAIN_MENU_SHADER_RENDERER);
        int k1 = Objects.hash(
            currentBiome, settingValue(MainMenuScreen.Setting.TIME), weatherIndex, k, i, this.floatValue72, this.width, this.height
        );
        boolean flagx = k1 != intValue8;
        intValue8 = k1;
        SkinTextures skinTextures = this.supplier.get();
        this.menuPetPhysics.upload(MAIN_MENU_SHADER_RENDERER, skinTextures.model() == PlayerSkinType.SLIM);
        identifier = skinTextures.body().texturePath();
        floatValue66 = FLOAT_VALUES_3[i] * this.floatValue73;
        MAIN_MENU_SHADER_RENDERER.render(floatValue66, flagx, this.flag16 ? 1.0F : easeOut(this.floatValue67 / 0.9F), textureView(identifier));
    }

    private void drawMenu(double x, double y) {
        Draw.rect(0.0F, 0.0F, (float)this.width, (float)this.height, fade(805306368, this.entranceProgress(0)));
        MainMenuScreen.Mode_dg[] modeDgs = MODE_DGS;
        int i = this.isOverSettings(x, y) ? -1 : this.buttonAt(x, y);
        if (i >= 0 && i != this.intValue9) {
            this.playHitSound(HitSounds.UI_HOVER, 0.35F, 0.96F + (float)i * 0.025F);
        }

        this.intValue9 = i;
        int j = i >= 0 ? i : (this.multiplayer != null ? buttonIndex(this.multiplayer) : (this.flag21 ? buttonIndex(MainMenuScreen.Mode_dg.ACCOUNTS) : -1));
        if (j >= 0) {
            float target = this.buttonBox(j).y();
            float target2 = this.buttonWidth(modeDgs[j], j == i);
            boolean flagx = this.floatValue68 < 0.0F;
            this.floatValue68 = flagx ? target : approach(this.floatValue68, target, this.frameDt, 18.0F);
            this.width9 = flagx ? target2 : approach(this.width9, target2, this.frameDt, 16.0F);
        }

        this.alpha5 = approach(this.alpha5, j >= 0 ? 1.0F : 0.0F, this.frameDt, 14.0F);
        if (this.alpha5 > 0.01F && this.floatValue68 >= 0.0F) {
            MainMenuScreen.Box box = this.buttonBox(0);
            float halfWidth = box.h() / 2.0F;
            int client = j == buttonIndex(MainMenuScreen.Mode_dg.QUIT) ? -38037 : ColorUtil.client();
            GlassBlurRenderer.requestOverlayGlass(
                box.x() * UiScale.get(),
                this.floatValue68 * UiScale.get(),
                this.width9 * UiScale.get(),
                box.h() * UiScale.get(),
                halfWidth * UiScale.get(),
                32.0F * UiScale.get(),
                this.alpha5,
                26.0F * UiScale.get(),
                0.1F,
                0.11F,
                0.15F,
                0.32F * this.alpha5
            );
            GlassBlurRenderer.flush();
            Draw.glassOutline(box.x(), this.floatValue68, this.width9, box.h(), 1.0F, halfWidth, 0.75F * this.alpha5, 0.7F);
            Draw.glow(
                box.x(),
                this.floatValue68,
                this.width9,
                box.h(),
                fade(ColorUtil.replAlpha(client, 0.12F), this.alpha5),
                halfWidth,
                10.0F,
                0.8F
            );
            Draw.rect(box.x() - 7.0F, this.floatValue68 + 7.0F, 3.0F, box.h() - 14.0F, fade(client, this.alpha5), 1.5F);
        }

        for (int k1 = 0; k1 < modeDgs.length; k1++) {
            MainMenuScreen.Mode_dg modeDg = modeDgs[k1];
            float alpha = this.entranceProgress(k1 + 1);
            if (!(alpha <= 0.001F)) {
                this.floatValues7[k1] = approach(this.floatValues7[k1], k1 != i && !this.isButtonActive(modeDg) ? 0.0F : 1.0F, this.frameDt, 14.0F);
                float progress = this.floatValues7[k1];
                MainMenuScreen.Box box = this.buttonBox(k1);
                float f3 = box.x() + 12.0F - (1.0F - alpha) * 30.0F;
                float centerY = box.y() + box.h() / 2.0F;
                boolean flag1 = modeDg == MainMenuScreen.Mode_dg.QUIT;
                int client = ColorUtil.client();
                int to = flag1 ? -38037 : ColorUtil.interpolateColor(-1, client, 0.85F);
                int color = fade(ColorUtil.interpolateColor(-855638017, to, progress), alpha);
                Unnamed_Dcx.draw(modeDg.icon, f3 + 8.5F, centerY, 17.0F, color);
                String text = this.buttonLabel(modeDg);
                float width = FONT_2.getWidth(text, 15.0F);
                int color2 = fade(ColorUtil.interpolateColor(-637534209, to, progress * 0.7F), alpha);
                FONT_2.draw(text, f3 + 27.0F, centerY - FONT_2.getHeight(15.0F) / 2.0F, 15.0F, color2);
                String text2 = this.visibleSubtitle(modeDg, k1 == i);
                if (text2 != null) {
                    FONT_3.draw(text2, f3 + 27.0F + width + 10.0F, centerY - FONT_3.getHeight(10.5F) / 2.0F + 1.0F, 10.5F, fade(1728053247, alpha * progress));
                }

                if (flag1 && this.current6 > 0.005F) {
                    Draw.rect(f3 + 27.0F, centerY + 10.0F, width * this.current6, 2.0F, fade(-38037, alpha), 1.0F);
                }
            }
        }

        String[] astring = new String[]{"Language", "Accessibility"};
        int l1 = -1;
        float alpha = this.entranceProgress(modeDgs.length + 2);
        int client = ColorUtil.client();

        for (int k2 = 0; k2 < astring.length; k2++) {
            MainMenuScreen.Box box = this.footerLinkBox(k2);
            boolean flag2x = box.contains(x, y);
            if (flag2x) {
                l1 = k2;
            }

            FONT_3.draw(astring[k2], box.x() + 3.0F, box.y() + 2.0F, 10.5F, fade(flag2x ? client : -1711276033, alpha));
            if (flag2x) {
                Draw.rect(box.x() + 3.0F, box.y() + 14.0F, box.w() - 6.0F, 1.0F, fade(client, alpha));
            }
        }

        if (l1 >= 0 && l1 != this.intValue10) {
            this.playHitSound(HitSounds.UI_HOVER, 0.25F, 1.12F);
        }

        this.intValue10 = l1;
    }

    private void applyDarkBiome() {
        if (this.currentBiome() == MainMenuShaderRenderer.Biome.DARK) {
            MAIN_MENU_SHADER_RENDERER.set(3, 0.58F, 0.25F, -0.78F, 1.0F);
        } else {
            switch (settingValue(MainMenuScreen.Setting.TIME)) {
                case 0:
                    MAIN_MENU_SHADER_RENDERER.set(3, 0.35F, 0.8F, -0.45F, 0.0F);
                    break;
                case 1:
                    MAIN_MENU_SHADER_RENDERER.set(3, -0.45F, 0.14F, -0.88F, 0.0F);
                    break;
                default:
                    MAIN_MENU_SHADER_RENDERER.set(3, 0.3F, 0.6F, -0.7F, 1.0F);
            }
        }
    }

    private static GpuTextureView textureView(Identifier id) {
        if (id == null) {
            return null;
        } else {
            AbstractTexture texture = MinecraftClient.getInstance().getTextureManager().getTexture(id);
            if (texture == null) {
                return null;
            } else {
                GpuTextureView glTextureView = texture.getGlTextureView();
                return glTextureView != null && !glTextureView.isClosed() ? glTextureView : null;
            }
        }
    }

    private boolean isOverSettings(double x, double y) {
        return this.alpha6 > 0.5F && this.settingsPanelBox().contains(x, y);
    }

    private boolean isButtonActive(MainMenuScreen.Mode_dg modeDg) {
        return modeDg == this.multiplayer || this.flag21 && modeDg == MainMenuScreen.Mode_dg.ACCOUNTS;
    }

    private String buttonLabel(MainMenuScreen.Mode_dg modeDg) {
        return modeDg == MainMenuScreen.Mode_dg.QUIT && this.lastTime16 != 0L ? "Hold to quit..." : modeDg.label;
    }

    private String visibleSubtitle(MainMenuScreen.Mode_dg modeDg, boolean var2) {
        return var2 && !this.isButtonActive(modeDg) ? this.buttonSubtitle(modeDg) : null;
    }

    private static int weatherIndex() {
        int i = settingValue(MainMenuScreen.Setting.WEATHER);
        if (i > 0) {
            return i - 1;
        } else {
            return switch (MainMenuShaderRenderer.Biome.values()[settingValue(MainMenuScreen.Setting.BIOME)]) {
                case CHERRY_GROVE -> 4;
                case SNOWY_TAIGA -> 3;
                case DARK -> 5;
                default -> 0;
            };
        }
    }

    private String buttonSubtitle(MainMenuScreen.Mode_dg modeDg) {
        return switch (modeDg) {
            case SINGLEPLAYER -> this.levelSummary == null ? null : timeAgo(this.levelSummary.getLastPlayed());
            case MULTIPLAYER -> this.intValue11 == 0 ? null : this.intValue11 + (this.intValue11 == 1 ? " server" : " servers");
            case ACCOUNTS -> this.client.getSession().getUsername();
            default -> null;
        };
    }

    private static void drawPageGlass(MainMenuScreen.Box pageBox, float alpha) {
        Render2D.glass(pageBox.x(), pageBox.y(), pageBox.w(), pageBox.h(), 16.0F, 32.0F, alpha, 26.0F, 0.06F, 0.07F, 0.11F, 0.58F * alpha);
        GlassBlurRenderer.flush();
        Draw.glassOutline(pageBox.x(), pageBox.y(), pageBox.w(), pageBox.h(), 1.0F, 16.0F, 0.5F * alpha, 0.0F);
    }

    private void drawPage(DrawContext context, double x, double y) {
        if (this.flag24) {
            drawPageGlass(this.pageBox(), 1.0F);
        } else {
            this.current7 = approach(this.current7, this.multiplayer != null ? 1.0F : 0.0F, this.frameDt, 12.0F);
            if (!(this.current7 < 0.01F) && this.menuPage != null) {
                MainMenuScreen.Box pageBox = this.pageBox();
                float current = this.current7;
                MainMenuScreen.Box pageBox2 = new MainMenuScreen.Box(
                    pageBox.x() + (1.0F - current * current * (3.0F - 2.0F * current)) * 30.0F, pageBox.y(), pageBox.w(), pageBox.h()
                );
                drawPageGlass(pageBox2, current);
                if (this.multiplayer != null) {
                    boolean flagx = !this.isOverSettings(x, y);
                    this.menuPage.render(context, pageBox2, flagx ? x : -1.0, flagx ? y : -1.0, current);
                }
            }
        }
    }

    private void drawRecallButton(double x, double y) {
        this.alpha7 = approach(this.alpha7, this.menuPets.anyAway() && this.multiplayer == null ? 1.0F : 0.0F, this.frameDt, 8.0F);
        if (this.alpha7 > 0.01F) {
            MainMenuScreen.Box recallButtonBox = this.recallButtonBox();
            boolean flagx = recallButtonBox.contains(x, y);
            float y2 = recallButtonBox.y() + (1.0F - this.alpha7) * 10.0F;
            Draw.rect(recallButtonBox.x(), y2, recallButtonBox.w(), recallButtonBox.h(), fade(flagx ? 1090519039 : 587202559, this.alpha7), 10.0F);
            Draw.outline(recallButtonBox.x(), y2, recallButtonBox.w(), recallButtonBox.h(), 1.0F, fade(1157627903, this.alpha7), 10.0F);
            FONT_2.drawCentered(
                "Recall letters",
                recallButtonBox.x() + recallButtonBox.w() / 2.0F,
                y2 + (20.0F - FONT_2.getHeight(10.5F)) / 2.0F,
                10.5F,
                fade(-1, this.alpha7)
            );
        }

        float alpha = !this.flag22 && this.multiplayer == null
            ? MathHelper.clamp((this.floatValue67 - 1.6F) * 2.0F, 0.0F, 1.0F) * MathHelper.clamp(9.0F - this.floatValue67, 0.0F, 1.0F)
            : 0.0F;
        if (alpha > 0.01F) {
            String text = "Grab a letter and throw it";
            float width = FONT_3.getWidth(text, 10.0F);
            float f1 = MathHelper.sin((double)(this.floatValue67 * 3.0F)) * 1.5F;
            FONT_3.draw(text, (float)this.width - width - 20.0F, (float)this.height - 34.0F + f1, 10.0F, fade(-1711276033, alpha));
        }
    }

    private void drawProfile() {
        float alpha = this.entranceProgress(0);
        float x = 18.0F - (1.0F - alpha) * 20.0F;
        float y = 16.0F;
        float width = 28.0F;
        Identifier playerSkin = this.supplier.get().body().texturePath();
        Draw.rect(x - 1.5F, y - 1.5F, width + 3.0F, width + 3.0F, fade(1090519039, alpha), 8.5F);
        Draw.texture(playerSkin, x, y, width, width, 0.125F, 0.125F, 0.25F, 0.25F, fade(-1, alpha), 1.0F, 7.0F, FilterMode.NEAREST);
        Draw.texture(playerSkin, x, y, width, width, 0.625F, 0.125F, 0.75F, 0.25F, fade(-1, alpha), 1.0F, 7.0F, FilterMode.NEAREST);
        String username = this.client.getSession().getUsername();
        FONT.draw(username, x + width + 10.0F, y + 3.0F, 13.5F, fade(-1, alpha));
        FONT_3.draw(this.text, x + width + 10.0F, y + 18.0F, 9.5F, fade(-1711276033, alpha));
    }

    private void drawSettingsPanel() {
        this.list7.clear();
        MainMenuScreen.Box settingsOverlayBox = this.settingsOverlayBox();
        if (settingsOverlayBox != null) {
            float alpha = this.alpha6;
            float x = settingsOverlayBox.x();
            Render2D.glass(x, settingsOverlayBox.y(), settingsOverlayBox.w(), settingsOverlayBox.h(), 16.0F, 32.0F, alpha, 26.0F, 0.06F, 0.07F, 0.11F, 0.62F * alpha);
            GlassBlurRenderer.flush();
            Draw.glassOutline(x, settingsOverlayBox.y(), settingsOverlayBox.w(), settingsOverlayBox.h(), 1.0F, 16.0F, 0.5F * alpha, 0.0F);
            float f2 = settingsOverlayBox.w() - 24.0F;
            this.target2 = MathHelper.clamp(this.target2, 0.0F, this.maxSettingsScroll());
            this.current3 = approach(this.current3, this.target2, this.frameDt, 16.0F);
            float y = settingsOverlayBox.y() + 10.0F - this.current3;
            RenderStateGuard.enable(x, settingsOverlayBox.y() + 1.0F, settingsOverlayBox.w(), settingsOverlayBox.h() - 2.0F);

            for (MainMenuScreen.Setting setting : MainMenuScreen.Setting.values()) {
                if (isSettingAvailable(setting)) {
                    FONT.draw(setting.title.toUpperCase(Locale.ROOT), x + 12.0F, y + 2.0F, 8.5F, fade(1728053247, alpha));
                    y += 16.0F;
                    float f4 = 0.0F;

                    for (int index = 0; index < setting.options.length; index++) {
                        String option = setting.options[index];
                        float w = FONT_2.getWidth(option, 10.0F) + 16.0F;
                        if (f4 > 0.0F && f4 + w > f2) {
                            f4 = 0.0F;
                            y += 23.0F;
                        }

                        MainMenuScreen.Box box = new MainMenuScreen.Box(x + 12.0F + f4, y, w, 18.0F);
                        float f6 = y + 9.0F;
                        if (f6 > settingsOverlayBox.y() && f6 < settingsOverlayBox.y() + settingsOverlayBox.h()) {
                            this.list7.add(new MainMenuScreen.Data_df(setting, index, box));
                        }

                        boolean flagx = settingValue(setting) == index;
                        int client = ColorUtil.client();
                        int color = ThemeColors.getMode() == ThemeColors.Mode.TWO_COLORS
                            ? ColorUtil.interpolateColor(ThemeColors.getColor1(), ThemeColors.getColor2(), 0.5F)
                            : client;
                        Draw.rect(
                            box.x(),
                            box.y(),
                            box.w(),
                            box.h(),
                            flagx ? fade(client, alpha) : fade(352321535, alpha),
                            9.0F
                        );
                        if (!flagx) {
                            Draw.outline(
                                box.x(),
                                box.y(),
                                box.w(),
                                box.h(),
                                1.0F,
                                fade(587202559, alpha),
                                9.0F
                            );
                        } else {
                            Draw.glow(
                                box.x(),
                                box.y(),
                                box.w(),
                                box.h(),
                                fade(ColorUtil.replAlpha(client, 0.4F), alpha),
                                9.0F,
                                6.0F,
                                0.8F
                            );
                        }

                        Font font = flagx ? FONT : FONT_2;
                        font.drawCentered(
                            option,
                            box.x() + box.w() / 2.0F,
                            box.y() + (18.0F - font.getHeight(10.0F)) / 2.0F,
                            10.0F,
                            fade(flagx ? contrastColor(color) : -570425345, alpha)
                        );
                        f4 += w + 5.0F;
                    }

                    y += 28.0F;
                }
            }

            RenderStateGuard.disable();
        }
    }

    private void warmUpGlass() {
        Render2D.glass(0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 32.0F, 0.002F, 26.0F, 0.0F, 0.0F, 0.0F, 0.002F);
        GlassBlurRenderer.flush();
        Draw.glassOutline(0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.002F, 0.5F);
        Draw.glow(0.0F, 0.0F, 1.0F, 1.0F, 33554431, 1.0F, 1.0F, 0.5F);
        Draw.outline(0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 33554431, 1.0F);
        Draw.rect(0.0F, 0.0F, 1.0F, 1.0F, 16777216, 1.0F);
    }

    private void drawSettingsButton(double x, double y) {
        float alpha = this.entranceProgress(1);
        MainMenuScreen.Box settingsButtonBox = this.settingsButtonBox();
        boolean flagx = settingsButtonBox.contains(x, y);
        if (flagx && !this.flag20) {
            this.playHitSound(HitSounds.UI_HOVER, 0.3F, 1.08F);
        }

        this.flag20 = flagx;
        this.progress4 = approach(this.progress4, !flagx && !this.flag19 ? 0.0F : 1.0F, this.frameDt, 14.0F);
        float halfWidth = settingsButtonBox.h() / 2.0F;
        Render2D.glass(
            settingsButtonBox.x(), settingsButtonBox.y(), settingsButtonBox.w(), settingsButtonBox.h(), halfWidth, 32.0F, alpha, 26.0F, 0.08F, 0.1F, 0.16F, 0.45F
        );
        GlassBlurRenderer.flush();
        Draw.glassOutline(
            settingsButtonBox.x(),
            settingsButtonBox.y(),
            settingsButtonBox.w(),
            settingsButtonBox.h(),
            1.0F,
            halfWidth,
            (0.45F + 0.4F * this.progress4) * alpha,
            this.progress4
        );
        float size = 16.0F;
        int color = ColorUtil.interpolateColor(-1, ColorUtil.client(), this.progress4);
        Unnamed_Dcx.draw("H", settingsButtonBox.x() + settingsButtonBox.w() / 2.0F, settingsButtonBox.y() + settingsButtonBox.h() / 2.0F, size, fade(color, alpha));
        LocalDateTime localDateTime = LocalDateTime.now();
        String text = DATE_TIME_FORMATTER.format(localDateTime);
        String text2 = DATE_TIME_FORMATTER_2.format(localDateTime);
        float f3 = settingsButtonBox.x() - 12.0F;
        float height = FONT.getHeight(15.0F);
        float y2 = settingsButtonBox.y() + (settingsButtonBox.h() - height - 2.0F - FONT_3.getHeight(9.0F)) / 2.0F;
        float centerX = f3 - FONT_3.getWidth(text2, 9.0F) / 2.0F;
        FONT.drawCentered(text, centerX, y2, 15.0F, fade(-1, alpha));
        FONT_3.draw(text2, f3 - FONT_3.getWidth(text2, 9.0F), y2 + height + 2.0F, 9.0F, fade(-1711276033, alpha));
    }

    private void drawRipples(long now) {
        Iterator iterator = this.list8.iterator();

        while (iterator.hasNext()) {
            MainMenuScreen.Data_dx data = (MainMenuScreen.Data_dx)iterator.next();
            float alpha = (float)(now - data.start()) / 520.0F;
            if (alpha >= 1.0F) {
                iterator.remove();
            } else {
                float radius = 4.0F + easeOut(alpha) * 22.0F;
                Draw.outline(data.x() - radius, data.y() - radius, radius * 2.0F, radius * 2.0F, 1.5F, fade(-1426063361, 1.0F - alpha), radius);
            }
        }
    }

    private MainMenuShaderRenderer.Biome currentBiome() {
        int clamped = Math.clamp((long)settingValue(MainMenuScreen.Setting.BIOME), 0, MainMenuShaderRenderer.Biome.values().length - 1);
        return MainMenuShaderRenderer.Biome.values()[clamped];
    }

    private float nightAmount() {
        return settingValue(MainMenuScreen.Setting.TIME) == 1 && this.currentBiome() != MainMenuShaderRenderer.Biome.DARK ? 1.0F : 0.0F;
    }

    private float lightningFlash(int weatherIndex) {
        if (weatherIndex != 2) {
            this.floatValue69 = this.floatValue67 + 2.0F;
            return 0.0F;
        } else {
            ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
            if (this.floatValue67 >= this.floatValue69) {
                this.floatValue70 = this.floatValue67;
                this.floatValue69 = this.floatValue67 + 5.0F + threadLocalRandom.nextFloat() * 9.0F;
                this.floatValue71 = this.floatValue67 + 0.3F + threadLocalRandom.nextFloat() * 1.2F;
            }

            if (this.floatValue71 >= 0.0F && this.floatValue67 >= this.floatValue71) {
                this.floatValue71 = -1.0F;
                float soundVolume = soundVolume();
                if (soundVolume > 0.001F) {
                    this.client
                        .getSoundManager()
                        .play(PositionedSoundInstance.ui(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 0.75F + threadLocalRandom.nextFloat() * 0.2F, 0.45F * soundVolume));
                }
            }

            float f2 = this.floatValue67 - this.floatValue70;
            if (!(f2 < 0.0F) && !(f2 > 1.2F)) {
                float f1 = f2 > 0.16F ? 0.75F * (float)Math.exp((double)(-(f2 - 0.16F) * 7.0F)) : 0.0F;
                return Math.max((float)Math.exp((double)(-f2 * 11.0F)), f1);
            } else {
                return 0.0F;
            }
        }
    }

    private void warmUpFonts() {
        FONT.getHeight(8.5F);

        for (MainMenuScreen.Setting setting : MainMenuScreen.Setting.values()) {
            if (isSettingAvailable(setting)) {
                FONT.getWidth(setting.title.toUpperCase(Locale.ROOT), 8.5F);

                for (String text : setting.options) {
                    FONT_2.getWidth(text, 10.0F);
                    FONT.getWidth(text, 10.0F);
                }
            }
        }
    }

    private void activateButton(MainMenuScreen.Mode_dg multiplayer) {
        this.playHitSound(HitSounds.UI_CLICK, 0.5F, 1.0F);
        switch (multiplayer) {
            case SINGLEPLAYER:
            case MULTIPLAYER:
            case OPTIONS:
                this.togglePage(multiplayer);
                break;
            case ACCOUNTS:
                if (this.multiplayer != null) {
                    this.togglePage(this.multiplayer);
                }

                this.client.setScreen(new AccountManagerScreen(this));
                break;
            case MODS:
                this.openModMenu();
                break;
            case QUIT:
                this.lastTime16 = Util.getMeasuringTimeMs();
        }
    }

    private void applySetting(MainMenuScreen.Data_df data) {
        if (settingValue(data.setting()) != data.index()) {
            SETTINGS[data.setting().ordinal()] = data.index();
            if (data.setting() == MainMenuScreen.Setting.BIOME) {
                this.layoutPets(false);
            }

            saveSettings();
            this.playHitSound(HitSounds.UI_SELECT, 0.45F, 1.05F + (float)data.index() * 0.04F);
        }
    }

    private void toggleSettings() {
        this.flag19 = !this.flag19;
        this.playHitSound(HitSounds.UI_CLICK, 0.45F, this.flag19 ? 1.15F : 0.95F);
    }

    private void openModMenu() {
        try {
            this.client
                .setScreen(
                    (Screen)Class.forName("com.terraformersmc.modmenu.api.ModMenuApi").getMethod("createModsScreen", Screen.class).invoke(null, this)
                );
        } catch (ReflectiveOperationException reflectiveOperationException) {
            ZelestaHud.LOGGER.warn("[zelesta] could not open Mod Menu", reflectiveOperationException);
        }
    }

    public static boolean glassUi() {
        return settingValue(MainMenuScreen.Setting.GLASS_UI) == 0;
    }

    public static void finishVanillaTitleScreenOpen() {
        flag13 = false;
        flag14 = true;
    }

    public static boolean shouldAllowVanillaTitleScreen() {
        return flag13 || flag14;
    }

    public static void deactivateVanillaTitleScreen() {
        flag13 = false;
        flag14 = false;
    }

    public static float approach(float current, float target, float delta, float speed) {
        return current + (target - current) * (1.0F - (float)Math.exp((double)(-speed * 0.72F * delta)));
    }

    public static MainMenuScreen multiplayer() {
        MainMenuScreen mainMenuScreen = new MainMenuScreen();
        mainMenuScreen.multiplayer = MainMenuScreen.Mode_dg.MULTIPLAYER;
        mainMenuScreen.menuPage = mainMenuScreen.multiplayerPage;
        return mainMenuScreen;
    }

    public MainMenuScreen.Box settingsOverlayBox() {
        if (this.alpha6 < 0.01F) {
            return null;
        } else {
            MainMenuScreen.Box settingsPanelBox = this.settingsPanelBox();
            float current = this.alpha6;
            return new MainMenuScreen.Box(
                settingsPanelBox.x() + (1.0F - current * current * (3.0F - 2.0F * current)) * 40.0F, settingsPanelBox.y(), settingsPanelBox.w(), settingsPanelBox.h()
            );
        }
    }

    public void renderFrame(DrawContext context, float var2) {
        this.flag24 = true;
        this.render(context, 0, 0, var2);
        this.flag24 = false;
    }

    public void render(DrawContext context, int var2, int var3, float var4) {
        long now = Util.getMeasuringTimeMs();
        long lastTime = System.nanoTime();
        UiScale.useWindowScale();
        boolean flagx = false;

        try {
            if (this.lastTime15 != 0L) {
                long k = (lastTime - this.lastTime15) / 1000000L;
                if (k >= 100L) {
                    MainMenuScreen.Box settingsButtonBox = this.settingsButtonBox();
                    LOGGER_3.warn(
                        "[zelesta] menu frame {} ms (settings={}, chips={}, overlay={}, boot={}, w={}, h={}, scale={}, appear={}/{}, gear={},{},{},{}, stages world={} panel={} settings={} overlay={})",
                        new Object[]{
                            k,
                            this.flag19,
                            this.list7.size(),
                            this.client.getOverlay() == null ? "none" : this.client.getOverlay().getClass().getSimpleName(),
                            this.flag16,
                            this.width,
                            this.height,
                            this.client.getWindow().getScaleFactor(),
                            this.entranceProgress(0),
                            this.entranceProgress(1),
                            settingsButtonBox.x(),
                            settingsButtonBox.y(),
                            settingsButtonBox.w(),
                            settingsButtonBox.h(),
                            this.longValue4,
                            this.longValue5,
                            this.longValue6,
                            this.longValue7
                        }
                    );
                }
            }

            this.lastTime15 = lastTime;
            this.frameDt = MathHelper.clamp((float)(lastTime - this.lastTime14) / 1.0E9F, 0.0F, 0.1F);
            this.lastTime14 = lastTime;
            BootIntroOverlay bootIntroOverlay = this.client.getOverlay() instanceof BootIntroOverlay bootIntroOverlay2 ? bootIntroOverlay2 : null;
            if (bootIntroOverlay != null) {
                this.flag16 = true;
            }

            boolean flag1 = this.client.getOverlay() != null && (bootIntroOverlay == null || !bootIntroOverlay.revealing());
            if (flag1) {
                this.lastTime13 = now;
            } else if (this.flag15) {
                this.flag15 = false;
                if (!this.flag16) {
                    this.playHitSound(HitSounds.UI_OPEN, 0.55F, 1.0F);
                }
            }

            if (!flag1 && !this.flag17) {
                this.flag17 = true;
                this.warmUpFonts();
            }

            this.floatValue67 = (float)(now - this.lastTime13) / 1000.0F;
            if (this.lastTime16 != 0L && now - this.lastTime16 >= 650L) {
                this.lastTime16 = 0L;
                this.client.scheduleStop();
            }

            this.current6 = this.lastTime16 != 0L
                ? MathHelper.clamp((float)(now - this.lastTime16) / 650.0F, 0.0F, 1.0F)
                : approach(this.current6, 0.0F, this.frameDt, 10.0F);
            double x = this.client.mouse.getX()
                * (double)this.width
                / (double)Math.max(1, this.client.getWindow().getWidth());
            double y = this.client.mouse.getY()
                * (double)this.height
                / (double)Math.max(1, this.client.getWindow().getHeight());
            float clamped = MathHelper.clamp((float)(x / (double)Math.max(1, this.width) * 2.0 - 1.0), -1.0F, 1.0F);
            float clamped2 = MathHelper.clamp((float)(1.0 - y / (double)Math.max(1, this.height) * 2.0), -1.0F, 1.0F);
            this.current4 = approach(this.current4, clamped, this.frameDt, 2.5F);
            this.current5 = approach(this.current5, clamped2, this.frameDt, 2.5F);
            float f2 = FLOAT_VALUES_2[settingValue(MainMenuScreen.Setting.PARALLAX)];
            this.floatValue73 = 1.0F + 0.025F * f2;
            this.floatValue74 = -this.current4 * 0.02F * f2;
            this.floatValue75 = -this.current5 * 0.02F * f2;
            float f3 = clamped / this.floatValue73 + this.floatValue74;
            float f4 = clamped2 / this.floatValue73 + this.floatValue75;
            float frameDt = flag1 ? 0.0F : this.frameDt;
            this.menuPets.update(frameDt, f3, f4);
            if (this.menuPetPhysics.held()) {
                this.menuPetPhysics.drag(this.menuPets.pointAt(f3, f4, this.menuPetPhysics.planeZ()));
            }

            this.menuPetPhysics
                .update(frameDt, this.menuPets.pointAt(f3, f4, this.menuPetPhysics.feet().z + 7.0F), this.menuPets.settled() ? this.menuPets.perches() : VECTOR3FS);
            float takeImpact = this.menuPetPhysics.takeImpact();
            if (takeImpact > 1.0F) {
                this.playHitSound(HitSounds.UI_CLOSE, MathHelper.clamp(takeImpact / 14.0F, 0.15F, 0.7F), 0.78F);
            }

            this.uploadUniforms();
            long now2 = System.nanoTime();
            long i1 = (now2 - lastTime) / 1000000L;
            SceneSnapshot.markNewFrame();
            Render2D.beginOverlay();
            flagx = true;
            if (!this.flag18) {
                this.flag18 = true;
                this.warmUpGlass();
            }

            this.drawMenu(x, y);
            this.drawProfile();
            this.drawSettingsButton(x, y);
            this.alpha6 = approach(this.alpha6, this.flag19 ? 1.0F : 0.0F, this.frameDt, 13.0F);
            this.drawPage(context, x, y);
            long j1 = (System.nanoTime() - now2) / 1000000L;
            long now3 = System.nanoTime();
            this.drawSettingsPanel();
            long l1 = (System.nanoTime() - now3) / 1000000L;
            this.drawRecallButton(x, y);
            this.drawRipples(now);
            long i2 = (System.nanoTime() - now3) / 1000000L;
            this.longValue4 = i1;
            this.longValue5 = j1;
            this.longValue6 = l1;
            this.longValue7 = i2;
        } finally {
            if (flagx) {
                Render2D.endOverlay();
            }

            UiScale.reset();
        }
    }

    public static int fade(int color, float alpha) {
        return ColorUtil.multAlpha(color, MathHelper.clamp(alpha, 0.0F, 1.0F));
    }

    public void renderAccountsFrame(DrawContext context, float var2) {
        this.flag21 = true;
        this.renderFrame(context, var2);
        this.flag21 = false;
    }

    public static boolean renderSharedBackground() {
        if (identifier == null) {
            return false;
        } else {
            MAIN_MENU_SHADER_RENDERER.set(139, (float)weatherIndex(), 0.0F, 0.0F, 0.0F);
            MAIN_MENU_SHADER_RENDERER.render(floatValue66, false, 1.0F, textureView(identifier));
            return true;
        }
    }

    public boolean keyPressed(KeyInput keyInput) {
        if (keyInput.key() == 256 && this.flag19) {
            this.toggleSettings();
            return true;
        } else if (keyInput.key() == 256 && this.multiplayer != null) {
            this.playHitSound(HitSounds.UI_CLOSE, 0.45F, 0.95F);
            this.togglePage(this.multiplayer);
            return true;
        } else if (keyInput.key() == 82) {
            this.menuPets.recallAll();
            return true;
        } else {
            return super.keyPressed(keyInput);
        }
    }

    public boolean mouseDragged(Click click, double var2, double var4) {
        return this.multiplayer != null && this.menuPage.drag(this.pageBox(), click.x(), click.y()) ? true : super.mouseDragged(click, var2, var4);
    }

    public boolean mouseScrolled(double x, double y, double var5, double var7) {
        if (this.isOverSettings(x, y)) {
            this.target2 = MathHelper.clamp(this.target2 - (float)var7 * 24.0F, 0.0F, this.maxSettingsScroll());
            return true;
        } else if (this.isOverPage(x, y)) {
            this.menuPage.scroll(var7);
            return true;
        } else {
            return super.mouseScrolled(x, y, var5, var7);
        }
    }

    public void renderBackground(DrawContext context, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click click, boolean var2) {
        if (click.button() != 0) {
            return super.mouseClicked(click, var2);
        } else {
            double x = click.x();
            double y = click.y();
            this.list8.add(new MainMenuScreen.Data_dx((float)x, (float)y, Util.getMeasuringTimeMs()));
            if (this.alpha6 > 0.5F) {
                for (MainMenuScreen.Data_df data : this.list7) {
                    if (data.box().contains(x, y)) {
                        this.applySetting(data);
                        return true;
                    }
                }
            }

            if (this.settingsButtonBox().contains(x, y)) {
                this.toggleSettings();
                return true;
            } else if (this.flag19) {
                if (!this.settingsPanelBox().contains(x, y)) {
                    this.toggleSettings();
                }

                return true;
            } else if (this.isOverPage(x, y)) {
                this.menuPage.click(this.pageBox(), x, y, var2);
                return true;
            } else if (this.alpha7 > 0.5F && this.recallButtonBox().contains(x, y)) {
                this.playHitSound(HitSounds.UI_CLICK, 0.5F, 1.1F);
                this.menuPets.recallAll();
                return true;
            } else {
                int i = this.buttonAt(x, y);
                if (i >= 0) {
                    this.activateButton(MODE_DGS[i]);
                    return true;
                } else {
                    for (int j = 0; j < 2; j++) {
                        if (this.footerLinkBox(j).contains(x, y)) {
                            this.playHitSound(HitSounds.UI_CLICK, 0.45F, 1.05F);
                            this.client
                                .setScreen(
                                    (Screen)(j == 0
                                        ? new LanguageOptionsScreen(this, this.client.options, this.client.getLanguageManager())
                                        : new AccessibilityOptionsScreen(this, this.client.options))
                                );
                            return true;
                        }
                    }

                    float f3 = (float)(x / (double)this.width * 2.0 - 1.0);
                    float f = (float)(1.0 - y / (double)this.height * 2.0);
                    float f1 = f3 / this.floatValue73 + this.floatValue74;
                    float f2 = f / this.floatValue73 + this.floatValue75;
                    if (this.menuPetPhysics.grab(this.menuPets.pointAt(f1, f2, this.menuPetPhysics.planeZ()))) {
                        this.flag22 = true;
                        this.playHitSound(HitSounds.UI_CLICK, 0.4F, 1.3F);
                        return true;
                    } else if (this.menuPets.press(f1, f2)) {
                        this.flag22 = true;
                        return true;
                    } else {
                        return super.mouseClicked(click, var2);
                    }
                }
            }
        }
    }

    public boolean mouseReleased(Click click) {
        if (click.button() == 0) {
            this.lastTime16 = 0L;
            this.menuPets.release();
            this.menuPetPhysics.release();
            if (this.multiplayer != null) {
                this.menuPage.release();
            }
        }

        return super.mouseReleased(click);
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    public void init() {
        super.init();
        UiScale.reset();
        frameHost = this;
        SoundPlayer.prerender(HitSounds.UI_OPEN, HitSounds.UI_HOVER, HitSounds.UI_CLICK, HitSounds.UI_CLOSE, HitSounds.UI_SELECT);
        this.loadServers();
        if (!this.flag23) {
            this.flag23 = true;
            this.loadWorlds();
        }

        this.supplier = this.client.getSkinProvider().supplySkinTextures(this.client.getGameProfile(), true);
        this.layoutPets(!flag12);
        if (!flag12) {
            flag12 = true;
            this.flag15 = true;
        }

        if (this.multiplayer != null) {
            this.pageFor(this.multiplayer).open();
        }
    }

    public void tick() {
        if (this.multiplayer != null) {
            this.pageFor(this.multiplayer).tick();
        }
    }

    public boolean shouldPause() {
        return false;
    }

    public void removed() {
        if (this.multiplayer != null) {
            this.pageFor(this.multiplayer).close();
        }

        super.removed();
    }

    @Environment(EnvType.CLIENT)
    public static record Box(float x, float y, float w, float h) {
        public boolean contains(double x, double y) {
            return x >= (double)this.x && x <= (double)(this.x + this.w) && y >= (double)this.y && y <= (double)(this.y + this.h);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_df(MainMenuScreen.Setting setting, int index, MainMenuScreen.Box box) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_dx(float x, float y, long start) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_gb(int top, int bottom, float metal, float glass) {
    }

    @Environment(EnvType.CLIENT)
    private final class Inner_gp implements MenuPets.Callback_dm {
        @Override
        public void splashed(float velLength) {
            MainMenuScreen.this.playUiSound(UiSound.WATER, MathHelper.clamp(velLength / 25.0F, 0.15F, 0.55F), 0.8F);
        }

        @Override
        public void returned() {
            MainMenuScreen.this.playHitSound(HitSounds.UI_SELECT, 0.32F, 1.0F);
        }

        @Override
        public void landed(float var1) {
            long now = Util.getMeasuringTimeMs();
            if (now - MainMenuScreen.this.lastTime17 >= 90L) {
                MainMenuScreen.this.lastTime17 = now;
                MainMenuScreen.this.playHitSound(HitSounds.UI_CLOSE, MathHelper.clamp(var1 / 14.0F, 0.12F, 0.7F), 0.78F + Math.min(var1, 20.0F) * 0.008F);
            }
        }

        @Override
        public void grabbed() {
            MainMenuScreen.this.playHitSound(HitSounds.UI_CLICK, 0.5F, 0.85F);
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_dg {
        SINGLEPLAYER("Singleplayer", "C"),
        MULTIPLAYER("Multiplayer", "F"),
        ACCOUNTS("Accounts", "K"),
        MODS("Mods", "U"),
        OPTIONS("Options", "H"),
        QUIT("Quit", "L");

        public final String label;
        public final String icon;

        private Mode_dg(String label, String icon) {
            this.label = label;
            this.icon = icon;
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Setting {
        BIOME(
            "Biome",
            MainMenuShaderRenderer.Biome.DARK.ordinal(),
            Arrays.stream(MainMenuShaderRenderer.Biome.values()).map(biome -> biome.label).toArray(String[]::new)
        ),
        TIME("Time", 2, "Day", "Sunset", "Night"),
        WEATHER("Weather", 0, "Auto", "Clear", "Rain", "Thunder", "Snowy", "Blossom"),
        FOG("Fog", 2, "Off", "Light", "Medium", "Heavy"),
        PARALLAX("Parallax", 1, "Off", "Soft", "Strong"),
        LETTERS("Letters", 6, "Gold", "Chrome", "Liquid Glass", "Rose Gold", "Obsidian", "Pearl", "Moonlight"),
        QUALITY("Quality", 1, "Balanced", "High", "Ultra"),
        SOUNDS("Sounds", 0, "On", "Off"),
        GLASS_UI("Glass UI", 0, "On", "Off");

        public final String title;
        public final int fallback;
        public final String[] options;

        private Setting(String title, int fallback, String... options) {
            this.title = title;
            this.fallback = fallback;
            this.options = options;
        }
    }
}

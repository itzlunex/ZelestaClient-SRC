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
        .filter(var0 -> var0 != MainMenuScreen.Mode_dg.MODS || FabricLoader.getInstance().isModLoaded("modmenu"))
        .toArray(MainMenuScreen.Mode_dg[]::new);
    private static final Logger LOGGER = LoggerFactory.getLogger("client/MainMenu");
    private static final Path PATH = ConfigPaths.ROOT.resolve("main_menu.properties");
    private static final int[] INT_VALUES = priv_eow();
    private static final MainMenuShaderRenderer MAIN_MENU_SHADER_RENDERER = new MainMenuShaderRenderer();
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_TIME_FORMATTER_2 = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH);
    private static final float FLOAT_VALUE = (float)Math.tan(Math.toRadians(35.0));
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
    private static final float FLOAT_VALUE_2 = 40.0F;
    private static final float FLOAT_VALUE_3 = 0.0F;
    private static final float FLOAT_VALUE_4 = 2.4F;
    private static final float FLOAT_VALUE_5 = -0.02F;
    private static final int INT_VALUE = -38037;
    private static final int INT_VALUE_2 = -1;
    private static final int INT_VALUE_3 = -1711276033;
    private static final int INT_VALUE_4 = 1728053247;
    private static final long LONG_VALUE = 650L;
    private static final long LONG_VALUE_2 = 520L;
    private static final float FLOAT_VALUE_6 = 33.0F;
    private static final float FLOAT_VALUE_7 = 44.0F;
    private static final float FLOAT_VALUE_8 = 6.0F;
    private static final float FLOAT_VALUE_9 = 12.0F;
    private static final float FLOAT_VALUE_10 = 27.0F;
    private static final float FLOAT_VALUE_11 = 6.0F;
    private static final float FLOAT_VALUE_12 = 10.0F;
    private static final float FLOAT_VALUE_13 = 20.0F;
    private static final float FLOAT_VALUE_14 = 18.0F;
    private static final float FLOAT_VALUE_15 = 236.0F;
    private static final float FLOAT_VALUE_16 = 16.0F;
    private static final float FLOAT_VALUE_17 = 14.0F;
    private static final float FLOAT_VALUE_18 = 34.0F;
    private static final float FLOAT_VALUE_19 = 0.9F;
    private static final float FLOAT_VALUE_20 = 9.0F;
    private static MainMenuScreen frameHost;
    private static boolean flag;
    private static boolean flag2;
    private static boolean flag3;
    private static int intValue;
    private static float floatValue = 1.0F;
    private static Identifier identifier;
    private long longValue = Util.getMeasuringTimeMs();
    private boolean flag4;
    private boolean flag5;
    private final float[] floatValues = new float[MODE_DGS.length];
    private final List<MainMenuScreen.Data_df> list = new ArrayList<>();
    private final List<MainMenuScreen.Data_dx> list2 = new ArrayList<>();
    private final MenuPets menuPets = new MenuPets(new MainMenuScreen.Inner_gp());
    private final MenuPetPhysics menuPetPhysics = new MenuPetPhysics(this.menuPets);
    private long longValue2 = System.nanoTime();
    private long longValue3;
    private long longValue4;
    private long longValue5;
    private long longValue6;
    private long longValue7;
    private boolean flag6;
    private boolean flag7;
    private float frameDt;
    private float floatValue2;
    private int intValue2 = -1;
    private int intValue3 = -1;
    private float floatValue3 = -1.0F;
    private float floatValue4;
    private float floatValue5;
    private float floatValue6;
    private float floatValue7;
    private boolean flag8;
    private float floatValue8 = 3.0F;
    private float floatValue9 = -10.0F;
    private float floatValue10 = -1.0F;
    private float floatValue11;
    private boolean flag9;
    private boolean flag10;
    private float floatValue12;
    private boolean flag11;
    private float floatValue13;
    private float floatValue14;
    private float floatValue15;
    private float floatValue16 = 1.0F;
    private float floatValue17;
    private float floatValue18;
    private long longValue8;
    private float floatValue19;
    private long longValue9;
    private boolean flag12;
    private volatile LevelSummary levelSummary;
    private ServerInfo serverInfo;
    private int intValue4;
    private Supplier<SkinTextures> supplier;
    private final WaypointManager waypointManager = new WaypointManager(this);
    private final MultiplayerPage multiplayerPage = new MultiplayerPage(this);
    private final QuickSettingsPage quickSettingsPage = new QuickSettingsPage(this);
    private MainMenuScreen.Mode_dg modeDg;
    private MenuPage menuPage;
    private float floatValue20;
    private float floatValue21;
    private boolean flag13;
    private final String text = priv_tox();
    private static final float FLOAT_VALUE_21 = 0.72F;

    public MainMenuScreen() {
        super(Text.literal("Main Menu"));
    }

    public void hoverSound() {
        this.priv_aox(HitSounds.UI_HOVER, 0.35F, 1.05F);
    }

    public void pressSound() {
        this.priv_aox(HitSounds.UI_CLICK, 0.5F, 1.0F);
    }

    private void priv_bbow(UiSound var1, float var2, float var3) {
        SoundPlayer.play(var1.id(), var2 * priv_aaow(), var3);
    }

    private float priv_box(int var1) {
        return easeOut((this.floatValue2 - 0.25F - (float)var1 * 0.07F) / 0.75F);
    }

    private static float priv_aaow() {
        if (priv_vow(MainMenuScreen.Setting.SOUNDS) != 0) {
            return 0.0F;
        } else {
            SoundsModule soundsmodule = HudModules.sounds();
            return soundsmodule == null ? 0.6F : soundsmodule.volume(UiSounds.Category.MENU);
        }
    }

    public static String timeAgo(long var0) {
        long i = Math.max(0L, (System.currentTimeMillis() - var0) / 60000L);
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

    private static void priv_uow(int[] var0) {
        Properties properties = new Properties();

        for (MainMenuScreen.Setting mainmenuscreen$setting : MainMenuScreen.Setting.values()) {
            properties.setProperty(
                mainmenuscreen$setting.name().toLowerCase(Locale.ROOT), mainmenuscreen$setting.options[var0[mainmenuscreen$setting.ordinal()]]
            );
        }

        try {
            Files.createDirectories(PATH.getParent());

            try (BufferedWriter bufferedwriter = Files.newBufferedWriter(PATH, StandardCharsets.UTF_8)) {
                properties.store(bufferedwriter, null);
            }
        } catch (IOException var8) {
            LOGGER.warn("Failed to save main menu settings to {}", PATH, var8);
        }
    }

    private float priv_jox() {
        return MathHelper.clamp((float)this.width * 0.31F, 220.0F, 310.0F);
    }

    private MainMenuScreen.Box priv_dox(int var1) {
        return new MainMenuScreen.Box(16.0F, this.priv_kox() + (float)var1 * this.priv_hox(), this.priv_jox() - 36.0F, this.priv_hox() - 4.0F);
    }

    private static String priv_tox() {
        String[] astring = priv_cox(LocalTime.now().getHour());
        return astring[ThreadLocalRandom.current().nextInt(astring.length)];
    }

    private int priv_fow(double var1, double var3) {
        MainMenuScreen.Mode_dg[] amainmenuscreen$mode_dg = MODE_DGS;

        for (int i = 0; i < amainmenuscreen$mode_dg.length; i++) {
            MainMenuScreen.Box mainmenuscreen$box = this.priv_dox(i);
            float f = Math.min(mainmenuscreen$box.w(), this.priv_aoy(amainmenuscreen$mode_dg[i], i == this.intValue2));
            if (new MainMenuScreen.Box(mainmenuscreen$box.x(), mainmenuscreen$box.y() - 2.0F, f, this.priv_hox()).contains(var1, var3)) {
                return i;
            }
        }

        return -1;
    }

    private float priv_hox() {
        float f = (float)this.height - 44.0F - 6.0F - 16.0F - 17.0F - 8.0F;
        return MathHelper.clamp(f / (float)MODE_DGS.length, 22.0F, 33.0F);
    }

    private MainMenuScreen.Box priv_low() {
        float f = this.priv_jox() + 4.0F;
        float f1 = priv_rox();
        return new MainMenuScreen.Box(f, f1, (float)this.width - f - 16.0F, (float)this.height - f1 - 16.0F);
    }

    private void priv_now() {
        ServerList serverlist = new ServerList(this.client);
        serverlist.loadFile();
        this.intValue4 = serverlist.size();
        this.serverInfo = this.intValue4 > 0 ? serverlist.get(0) : null;
    }

    private static float priv_rox() {
        return 56.0F;
    }

    private boolean priv_mow(double var1, double var3) {
        return this.modeDg != null && this.floatValue20 > 0.5F && this.priv_low().contains(var1, var3);
    }

    private static String[] priv_cox(int var0) {
        if (var0 < 4) {
            return new String[]{
                "It's past midnight. Your bed filed a missing person report",
                "Go to sleep. The creepers will still be here tomorrow",
                "Nothing good happens after 2am. Except this, obviously"
            };
        } else if (var0 < 6) {
            return new String[]{"Up this early or never went to bed? Don't answer", "The sun isn't even up and neither should you be"};
        } else if (var0 < 9) {
            return new String[]{"Good morning. Coffee first, diamonds later", "Rise and grind. Mostly grind"};
        } else if (var0 < 12) {
            return new String[]{"Morning! Totally not skipping something important", "Good morning, productivity can wait"};
        } else if (var0 < 14) {
            return new String[]{"Lunch break counts as gaming time, right?", "Midday already. Touch grass? This grass counts"};
        } else if (var0 < 18) {
            return new String[]{"Good afternoon, professional block placer", "Afternoon. Homework can do itself"};
        } else {
            return var0 < 22
                ? new String[]{"Good evening. Just one more game, they said", "Evening! Peak gaming hours detected"}
                : new String[]{"Bedtime was an hour ago, but who's counting", "Sleep is just lag for humans", "Late night session? Bold move"};
        }
    }

    public float frameDt() {
        return this.frameDt;
    }

    private float priv_kox() {
        float f = this.priv_hox() * (float)MODE_DGS.length;
        float f1 = (float)this.height * 0.5F - f * 0.5F - 6.0F;
        float f2 = (float)this.height - 16.0F - 17.0F - 8.0F - f;
        return MathHelper.clamp(f1, 50.0F, Math.max(50.0F, f2));
    }

    private MainMenuScreen.Box priv_zox() {
        return new MainMenuScreen.Box((float)this.width - 16.0F - 34.0F, 14.0F, 34.0F, 34.0F);
    }

    private float priv_aoy(MainMenuScreen.Mode_dg var1, boolean var2) {
        float f = 57.0F + FONT_2.getWidth(this.priv_yox(var1), 15.0F);
        String s = this.priv_bbox(var1, var2);
        return s == null ? f : f + 10.0F + FONT_3.getWidth(s, 10.5F);
    }

    private void priv_yow() {
        LevelStorage levelstorage = this.client.getLevelStorage();

        LevelList levellist;
        try {
            levellist = levelstorage.getLevelList();
        } catch (LevelStorageException var4) {
            LOGGER.warn("Failed to list worlds for the main menu", var4);
            return;
        }

        if (!levellist.isEmpty()) {
            levelstorage.loadSummaries(levellist)
                .thenAccept(
                    var1x -> this.levelSummary = var1x.stream()
                            .filter(var0 -> !var0.isUnavailable())
                            .max(Comparator.comparingLong(LevelSummary::getLastPlayed))
                            .orElse(null)
                )
                .exceptionally(var0 -> {
                    LOGGER.warn("Failed to load world summaries for the main menu", var0);
                    return null;
                });
        }
    }

    private static int priv_vow(MainMenuScreen.Setting var0) {
        return INT_VALUES[var0.ordinal()];
    }

    private static int priv_xow(MainMenuScreen.Mode_dg var0) {
        return Arrays.asList(MODE_DGS).indexOf(var0);
    }

    private static void priv_iow() {
        priv_uow(INT_VALUES);
    }

    private static int[] priv_eow() {
        MainMenuScreen.Setting[] amainmenuscreen$setting = MainMenuScreen.Setting.values();
        int[] aint = new int[amainmenuscreen$setting.length];

        for (MainMenuScreen.Setting mainmenuscreen$setting : amainmenuscreen$setting) {
            aint[mainmenuscreen$setting.ordinal()] = mainmenuscreen$setting.fallback;
        }

        if (!Files.exists(PATH)) {
            priv_uow(aint);
            return aint;
        } else {
            Properties properties = new Properties();

            try (BufferedReader bufferedreader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                properties.load(bufferedreader);
            } catch (IOException var10) {
                LOGGER.warn("Failed to read main menu settings from {}", PATH, var10);
                return aint;
            }

            for (MainMenuScreen.Setting mainmenuscreen$setting1 : amainmenuscreen$setting) {
                int i = Arrays.asList(mainmenuscreen$setting1.options).indexOf(properties.getProperty(mainmenuscreen$setting1.name().toLowerCase(Locale.ROOT)));
                if (i >= 0) {
                    aint[mainmenuscreen$setting1.ordinal()] = i;
                }
            }

            return aint;
        }
    }

    private static boolean priv_oow(MainMenuScreen.Setting var0) {
        return var0 != MainMenuScreen.Setting.TIME
            || MainMenuShaderRenderer.Biome.values()[priv_vow(MainMenuScreen.Setting.BIOME)] != MainMenuShaderRenderer.Biome.DARK;
    }

    private void priv_gox(boolean var1) {
        MainMenuShaderRenderer.Biome mainmenushaderrenderer$biome = this.priv_oox();
        this.floatValue15 = mainmenushaderrenderer$biome.stageHeight(40.0F, 0.0F) + 1.0F + 2.4F;
        this.menuPets
            .layout(
                mainmenushaderrenderer$biome,
                40.0F,
                this.floatValue15,
                0.0F,
                -0.02F,
                FLOAT_VALUE,
                (float)this.width / (float)Math.max(1, this.height),
                this.priv_jox() / (float)Math.max(1, this.width),
                var1
            );
        this.menuPetPhysics.place(this.menuPets.playerSpot(), this.menuPets.screenLimitX(), this.menuPets.clearX(), this.menuPets.frontZ());
    }

    private MainMenuScreen.Box priv_qox(int var1) {
        String[] astring = new String[]{"Language", "Accessibility"};
        float f = 28.0F;

        for (int i = 0; i < var1; i++) {
            f += FONT_3.getWidth(astring[i], 10.5F) + 16.0F;
        }

        return new MainMenuScreen.Box(f - 3.0F, (float)this.height - 16.0F - 17.0F, FONT_3.getWidth(astring[var1], 10.5F) + 6.0F, 15.0F);
    }

    private void priv_aox(HitSounds var1, float var2, float var3) {
        SoundPlayer.play(var1.id(), var2 * priv_aaow(), var3);
    }

    private static int priv_gow(int var0) {
        float f = ((float)ColorUtil.red(var0) * 0.299F + (float)ColorUtil.green(var0) * 0.587F + (float)ColorUtil.blue(var0) * 0.114F) / 255.0F;
        return f > 0.6F ? -15724010 : -1;
    }

    private MenuPage priv_pow(MainMenuScreen.Mode_dg var1) {
        return (MenuPage)(switch (var1) {
            case SINGLEPLAYER -> this.waypointManager;
            case MULTIPLAYER -> this.multiplayerPage;
            default -> null;
            case OPTIONS -> this.quickSettingsPage;
        });
    }

    private void priv_wow(MainMenuScreen.Mode_dg var1) {
        if (this.modeDg != null) {
            this.priv_pow(this.modeDg).close();
        }

        this.modeDg = this.modeDg == var1 ? null : var1;
        if (this.modeDg != null) {
            this.menuPage = this.priv_pow(this.modeDg);
            this.menuPage.open();
        }
    }

    private float priv_iox() {
        float f = 0.0F;
        float f1 = 212.0F;

        for (MainMenuScreen.Setting mainmenuscreen$setting : MainMenuScreen.Setting.values()) {
            if (priv_oow(mainmenuscreen$setting)) {
                f += 16.0F;
                float f2 = 0.0F;

                for (String s : mainmenuscreen$setting.options) {
                    float f3 = FONT_2.getWidth(s, 10.0F) + 16.0F;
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

    public MainMenuScreen.Box frameBox(int var1, int var2) {
        if (this.width != var1 || this.height != var2) {
            this.width = var1;
            this.height = var2;
            this.priv_gox(false);
        }

        return this.priv_low();
    }

    private MainMenuScreen.Box priv_sox() {
        float f = priv_rox();
        return new MainMenuScreen.Box(
            (float)this.width - 236.0F - 16.0F, f, 236.0F, Math.min(this.priv_iox() + 16.0F, (float)this.height - f - 16.0F)
        );
    }

    private float priv_xox() {
        return Math.max(0.0F, this.priv_iox() + 16.0F - this.priv_sox().h());
    }

    public static float easeOut(float var0) {
        return (float)Easings.IOS.ease((double)MathHelper.clamp(var0, 0.0F, 1.0F));
    }

    public static String ellipsize(Font var0, String var1, float var2, float var3) {
        if (var0.getWidth(var1, var2) <= var3) {
            return var1;
        } else {
            String s = var1;

            while (s.length() > 1 && var0.getWidth(s + "...", var2) > var3) {
                s = s.substring(0, s.length() - 1);
            }

            return s + "...";
        }
    }

    private MainMenuScreen.Box priv_eox() {
        String s = "Recall letters";
        float f = FONT_2.getWidth(s, 10.5F) + 26.0F;
        return new MainMenuScreen.Box((float)this.width - f - 16.0F, (float)this.height - 20.0F - 16.0F, f, 20.0F);
    }

    public boolean frameClick(Click var1, boolean var2) {
        double d0 = var1.x();
        double d1 = var1.y();
        int i = this.priv_fow(d0, d1);
        boolean flagx = i >= 0 || this.priv_qox(0).contains(d0, d1) || this.priv_qox(1).contains(d0, d1);
        if (!flagx || var1.button() != 0) {
            return false;
        } else if (i == priv_xow(MainMenuScreen.Mode_dg.ACCOUNTS) && this.client.currentScreen instanceof AccountManagerScreen) {
            this.priv_aox(HitSounds.UI_CLICK, 0.5F, 1.0F);
            return true;
        } else {
            this.client.setScreen(this);
            if (i >= 0 && MODE_DGS[i] == this.modeDg) {
                this.priv_aox(HitSounds.UI_CLICK, 0.5F, 1.0F);
            } else {
                this.mouseClicked(var1, var2);
            }

            return true;
        }
    }

    private void priv_fox() {
        MainMenuShaderRenderer.Biome mainmenushaderrenderer$biome = this.priv_oox();
        int i = priv_vow(MainMenuScreen.Setting.QUALITY);
        int j = priv_vow(MainMenuScreen.Setting.LETTERS);
        int k = priv_vow(MainMenuScreen.Setting.FOG);
        MAIN_MENU_SHADER_RENDERER.set(1, 0.0F, -0.02F, 40.0F, (float)mainmenushaderrenderer$biome.ordinal());
        MAIN_MENU_SHADER_RENDERER.set(2, this.floatValue17, this.floatValue18, this.floatValue16, FLOAT_VALUES_4[i]);
        this.priv_mox();
        MainMenuScreen.Data_gb mainmenuscreen$data_gb = DATA_GBS[j];
        MAIN_MENU_SHADER_RENDERER.set(4, FLOAT_VALUES[k], this.priv_lox(), mainmenuscreen$data_gb.metal(), 1.0F);
        int l = mainmenuscreen$data_gb.top();
        int i1 = mainmenuscreen$data_gb.bottom();
        MAIN_MENU_SHADER_RENDERER.set(
            5, (float)ColorUtil.red(l) / 255.0F, (float)ColorUtil.green(l) / 255.0F, (float)ColorUtil.blue(l) / 255.0F, this.floatValue15
        );
        MAIN_MENU_SHADER_RENDERER.set(6, (float)ColorUtil.red(i1) / 255.0F, (float)ColorUtil.green(i1) / 255.0F, (float)ColorUtil.blue(i1) / 255.0F, 0.0F);
        MAIN_MENU_SHADER_RENDERER.set(80, FLOAT_VALUE, mainmenuscreen$data_gb.glass(), 0.0F, 0.0F);
        int j1 = priv_pox();
        MAIN_MENU_SHADER_RENDERER.set(139, (float)j1, 0.0F, this.priv_wox(j1), 0.0F);
        this.menuPets.uploadStage(MAIN_MENU_SHADER_RENDERER);
        this.menuPets.upload(MAIN_MENU_SHADER_RENDERER);
        int k1 = Objects.hash(
            mainmenushaderrenderer$biome, priv_vow(MainMenuScreen.Setting.TIME), j1, k, i, this.floatValue15, this.width, this.height
        );
        boolean flagx = k1 != intValue;
        intValue = k1;
        SkinTextures skintextures = this.supplier.get();
        this.menuPetPhysics.upload(MAIN_MENU_SHADER_RENDERER, skintextures.model() == PlayerSkinType.SLIM);
        identifier = skintextures.body().texturePath();
        floatValue = FLOAT_VALUES_3[i] * this.floatValue16;
        MAIN_MENU_SHADER_RENDERER.render(floatValue, flagx, this.flag5 ? 1.0F : easeOut(this.floatValue2 / 0.9F), priv_ioy(identifier));
    }

    private void priv_nox(double var1, double var3) {
        Draw.rect(0.0F, 0.0F, (float)this.width, (float)this.height, fade(805306368, this.priv_box(0)));
        MainMenuScreen.Mode_dg[] amainmenuscreen$mode_dg = MODE_DGS;
        int i = this.priv_coy(var1, var3) ? -1 : this.priv_fow(var1, var3);
        if (i >= 0 && i != this.intValue2) {
            this.priv_aox(HitSounds.UI_HOVER, 0.35F, 0.96F + (float)i * 0.025F);
        }

        this.intValue2 = i;
        int j = i >= 0 ? i : (this.modeDg != null ? priv_xow(this.modeDg) : (this.flag10 ? priv_xow(MainMenuScreen.Mode_dg.ACCOUNTS) : -1));
        if (j >= 0) {
            float f = this.priv_dox(j).y();
            float f1 = this.priv_aoy(amainmenuscreen$mode_dg[j], j == i);
            boolean flagx = this.floatValue3 < 0.0F;
            this.floatValue3 = flagx ? f : approach(this.floatValue3, f, this.frameDt, 18.0F);
            this.floatValue21 = flagx ? f1 : approach(this.floatValue21, f1, this.frameDt, 16.0F);
        }

        this.floatValue4 = approach(this.floatValue4, j >= 0 ? 1.0F : 0.0F, this.frameDt, 14.0F);
        if (this.floatValue4 > 0.01F && this.floatValue3 >= 0.0F) {
            MainMenuScreen.Box mainmenuscreen$box1 = this.priv_dox(0);
            float f6 = mainmenuscreen$box1.h() / 2.0F;
            int i2 = j == priv_xow(MainMenuScreen.Mode_dg.QUIT) ? -38037 : ColorUtil.client();
            GlassBlurRenderer.requestOverlayGlass(
                mainmenuscreen$box1.x() * UiScale.get(),
                this.floatValue3 * UiScale.get(),
                this.floatValue21 * UiScale.get(),
                mainmenuscreen$box1.h() * UiScale.get(),
                f6 * UiScale.get(),
                32.0F * UiScale.get(),
                this.floatValue4,
                26.0F * UiScale.get(),
                0.1F,
                0.11F,
                0.15F,
                0.32F * this.floatValue4
            );
            GlassBlurRenderer.flush();
            Draw.glassOutline(mainmenuscreen$box1.x(), this.floatValue3, this.floatValue21, mainmenuscreen$box1.h(), 1.0F, f6, 0.75F * this.floatValue4, 0.7F);
            Draw.glow(
                mainmenuscreen$box1.x(),
                this.floatValue3,
                this.floatValue21,
                mainmenuscreen$box1.h(),
                fade(ColorUtil.replAlpha(i2, 0.12F), this.floatValue4),
                f6,
                10.0F,
                0.8F
            );
            Draw.rect(mainmenuscreen$box1.x() - 7.0F, this.floatValue3 + 7.0F, 3.0F, mainmenuscreen$box1.h() - 14.0F, fade(i2, this.floatValue4), 1.5F);
        }

        for (int k1 = 0; k1 < amainmenuscreen$mode_dg.length; k1++) {
            MainMenuScreen.Mode_dg mainmenuscreen$mode_dg = amainmenuscreen$mode_dg[k1];
            float f7 = this.priv_box(k1 + 1);
            if (!(f7 <= 0.001F)) {
                this.floatValues[k1] = approach(this.floatValues[k1], k1 != i && !this.priv_aaox(mainmenuscreen$mode_dg) ? 0.0F : 1.0F, this.frameDt, 14.0F);
                float f2 = this.floatValues[k1];
                MainMenuScreen.Box mainmenuscreen$box = this.priv_dox(k1);
                float f3 = mainmenuscreen$box.x() + 12.0F - (1.0F - f7) * 30.0F;
                float f4 = mainmenuscreen$box.y() + mainmenuscreen$box.h() / 2.0F;
                boolean flag1 = mainmenuscreen$mode_dg == MainMenuScreen.Mode_dg.QUIT;
                int k = ColorUtil.client();
                int l = flag1 ? -38037 : ColorUtil.interpolateColor(-1, k, 0.85F);
                int i1 = fade(ColorUtil.interpolateColor(-855638017, l, f2), f7);
                Unnamed_Dcx.draw(mainmenuscreen$mode_dg.icon, f3 + 8.5F, f4, 17.0F, i1);
                String s = this.priv_yox(mainmenuscreen$mode_dg);
                float f5 = FONT_2.getWidth(s, 15.0F);
                int j1 = fade(ColorUtil.interpolateColor(-637534209, l, f2 * 0.7F), f7);
                FONT_2.draw(s, f3 + 27.0F, f4 - FONT_2.getHeight(15.0F) / 2.0F, 15.0F, j1);
                String s1 = this.priv_bbox(mainmenuscreen$mode_dg, k1 == i);
                if (s1 != null) {
                    FONT_3.draw(s1, f3 + 27.0F + f5 + 10.0F, f4 - FONT_3.getHeight(10.5F) / 2.0F + 1.0F, 10.5F, fade(1728053247, f7 * f2));
                }

                if (flag1 && this.floatValue19 > 0.005F) {
                    Draw.rect(f3 + 27.0F, f4 + 10.0F, f5 * this.floatValue19, 2.0F, fade(-38037, f7), 1.0F);
                }
            }
        }

        String[] astring = new String[]{"Language", "Accessibility"};
        int l1 = -1;
        float f8 = this.priv_box(amainmenuscreen$mode_dg.length + 2);
        int j2 = ColorUtil.client();

        for (int k2 = 0; k2 < astring.length; k2++) {
            MainMenuScreen.Box mainmenuscreen$box2 = this.priv_qox(k2);
            boolean flag2x = mainmenuscreen$box2.contains(var1, var3);
            if (flag2x) {
                l1 = k2;
            }

            FONT_3.draw(astring[k2], mainmenuscreen$box2.x() + 3.0F, mainmenuscreen$box2.y() + 2.0F, 10.5F, fade(flag2x ? j2 : -1711276033, f8));
            if (flag2x) {
                Draw.rect(mainmenuscreen$box2.x() + 3.0F, mainmenuscreen$box2.y() + 14.0F, mainmenuscreen$box2.w() - 6.0F, 1.0F, fade(j2, f8));
            }
        }

        if (l1 >= 0 && l1 != this.intValue3) {
            this.priv_aox(HitSounds.UI_HOVER, 0.25F, 1.12F);
        }

        this.intValue3 = l1;
    }

    private void priv_mox() {
        if (this.priv_oox() == MainMenuShaderRenderer.Biome.DARK) {
            MAIN_MENU_SHADER_RENDERER.set(3, 0.58F, 0.25F, -0.78F, 1.0F);
        } else {
            switch (priv_vow(MainMenuScreen.Setting.TIME)) {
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

    private static GpuTextureView priv_ioy(Identifier var0) {
        if (var0 == null) {
            return null;
        } else {
            AbstractTexture abstracttexture = MinecraftClient.getInstance().getTextureManager().getTexture(var0);
            if (abstracttexture == null) {
                return null;
            } else {
                GpuTextureView gputextureview = abstracttexture.getGlTextureView();
                return gputextureview != null && !gputextureview.isClosed() ? gputextureview : null;
            }
        }
    }

    private boolean priv_coy(double var1, double var3) {
        return this.floatValue5 > 0.5F && this.priv_sox().contains(var1, var3);
    }

    private boolean priv_aaox(MainMenuScreen.Mode_dg var1) {
        return var1 == this.modeDg || this.flag10 && var1 == MainMenuScreen.Mode_dg.ACCOUNTS;
    }

    private String priv_yox(MainMenuScreen.Mode_dg var1) {
        return var1 == MainMenuScreen.Mode_dg.QUIT && this.longValue8 != 0L ? "Hold to quit..." : var1.label;
    }

    private String priv_bbox(MainMenuScreen.Mode_dg var1, boolean var2) {
        return var2 && !this.priv_aaox(var1) ? this.priv_joy(var1) : null;
    }

    private static int priv_pox() {
        int i = priv_vow(MainMenuScreen.Setting.WEATHER);
        if (i > 0) {
            return i - 1;
        } else {
            return switch (MainMenuShaderRenderer.Biome.values()[priv_vow(MainMenuScreen.Setting.BIOME)]) {
                case CHERRY_GROVE -> 4;
                case SNOWY_TAIGA -> 3;
                case DARK -> 5;
                default -> 0;
            };
        }
    }

    private String priv_joy(MainMenuScreen.Mode_dg var1) {
        return switch (var1) {
            case SINGLEPLAYER -> this.levelSummary == null ? null : timeAgo(this.levelSummary.getLastPlayed());
            case MULTIPLAYER -> this.intValue4 == 0 ? null : this.intValue4 + (this.intValue4 == 1 ? " server" : " servers");
            case ACCOUNTS -> this.client.getSession().getUsername();
            default -> null;
        };
    }

    private static void priv_toy(MainMenuScreen.Box var0, float var1) {
        Render2D.glass(var0.x(), var0.y(), var0.w(), var0.h(), 16.0F, 32.0F, var1, 26.0F, 0.06F, 0.07F, 0.11F, 0.58F * var1);
        GlassBlurRenderer.flush();
        Draw.glassOutline(var0.x(), var0.y(), var0.w(), var0.h(), 1.0F, 16.0F, 0.5F * var1, 0.0F);
    }

    private void priv_boy(DrawContext var1, double var2, double var4) {
        if (this.flag13) {
            priv_toy(this.priv_low(), 1.0F);
        } else {
            this.floatValue20 = approach(this.floatValue20, this.modeDg != null ? 1.0F : 0.0F, this.frameDt, 12.0F);
            if (!(this.floatValue20 < 0.01F) && this.menuPage != null) {
                MainMenuScreen.Box mainmenuscreen$box = this.priv_low();
                float f = this.floatValue20;
                MainMenuScreen.Box mainmenuscreen$box1 = new MainMenuScreen.Box(
                    mainmenuscreen$box.x() + (1.0F - f * f * (3.0F - 2.0F * f)) * 30.0F, mainmenuscreen$box.y(), mainmenuscreen$box.w(), mainmenuscreen$box.h()
                );
                priv_toy(mainmenuscreen$box1, f);
                if (this.modeDg != null) {
                    boolean flagx = !this.priv_coy(var2, var4);
                    this.menuPage.render(var1, mainmenuscreen$box1, flagx ? var2 : -1.0, flagx ? var4 : -1.0, f);
                }
            }
        }
    }

    private void priv_qoy(double var1, double var3) {
        this.floatValue12 = approach(this.floatValue12, this.menuPets.anyAway() && this.modeDg == null ? 1.0F : 0.0F, this.frameDt, 8.0F);
        if (this.floatValue12 > 0.01F) {
            MainMenuScreen.Box mainmenuscreen$box = this.priv_eox();
            boolean flagx = mainmenuscreen$box.contains(var1, var3);
            float f = mainmenuscreen$box.y() + (1.0F - this.floatValue12) * 10.0F;
            Draw.rect(mainmenuscreen$box.x(), f, mainmenuscreen$box.w(), mainmenuscreen$box.h(), fade(flagx ? 1090519039 : 587202559, this.floatValue12), 10.0F);
            Draw.outline(mainmenuscreen$box.x(), f, mainmenuscreen$box.w(), mainmenuscreen$box.h(), 1.0F, fade(1157627903, this.floatValue12), 10.0F);
            FONT_2.drawCentered(
                "Recall letters",
                mainmenuscreen$box.x() + mainmenuscreen$box.w() / 2.0F,
                f + (20.0F - FONT_2.getHeight(10.5F)) / 2.0F,
                10.5F,
                fade(-1, this.floatValue12)
            );
        }

        float f2 = !this.flag11 && this.modeDg == null
            ? MathHelper.clamp((this.floatValue2 - 1.6F) * 2.0F, 0.0F, 1.0F) * MathHelper.clamp(9.0F - this.floatValue2, 0.0F, 1.0F)
            : 0.0F;
        if (f2 > 0.01F) {
            String s = "Grab a letter and throw it";
            float f3 = FONT_3.getWidth(s, 10.0F);
            float f1 = MathHelper.sin((double)(this.floatValue2 * 3.0F)) * 1.5F;
            FONT_3.draw(s, (float)this.width - f3 - 20.0F, (float)this.height - 34.0F + f1, 10.0F, fade(-1711276033, f2));
        }
    }

    private void priv_hoy() {
        float f = this.priv_box(0);
        float f1 = 18.0F - (1.0F - f) * 20.0F;
        float f2 = 16.0F;
        float f3 = 28.0F;
        Identifier identifierx = this.supplier.get().body().texturePath();
        Draw.rect(f1 - 1.5F, f2 - 1.5F, f3 + 3.0F, f3 + 3.0F, fade(1090519039, f), 8.5F);
        Draw.texture(identifierx, f1, f2, f3, f3, 0.125F, 0.125F, 0.25F, 0.25F, fade(-1, f), 1.0F, 7.0F, FilterMode.NEAREST);
        Draw.texture(identifierx, f1, f2, f3, f3, 0.625F, 0.125F, 0.75F, 0.25F, fade(-1, f), 1.0F, 7.0F, FilterMode.NEAREST);
        String s = this.client.getSession().getUsername();
        FONT.draw(s, f1 + f3 + 10.0F, f2 + 3.0F, 13.5F, fade(-1, f));
        FONT_3.draw(this.text, f1 + f3 + 10.0F, f2 + 18.0F, 9.5F, fade(-1711276033, f));
    }

    private void priv_doy() {
        this.list.clear();
        MainMenuScreen.Box mainmenuscreen$box = this.settingsOverlayBox();
        if (mainmenuscreen$box != null) {
            float f = this.floatValue5;
            float f1 = mainmenuscreen$box.x();
            Render2D.glass(f1, mainmenuscreen$box.y(), mainmenuscreen$box.w(), mainmenuscreen$box.h(), 16.0F, 32.0F, f, 26.0F, 0.06F, 0.07F, 0.11F, 0.62F * f);
            GlassBlurRenderer.flush();
            Draw.glassOutline(f1, mainmenuscreen$box.y(), mainmenuscreen$box.w(), mainmenuscreen$box.h(), 1.0F, 16.0F, 0.5F * f, 0.0F);
            float f2 = mainmenuscreen$box.w() - 24.0F;
            this.floatValue7 = MathHelper.clamp(this.floatValue7, 0.0F, this.priv_xox());
            this.floatValue6 = approach(this.floatValue6, this.floatValue7, this.frameDt, 16.0F);
            float f3 = mainmenuscreen$box.y() + 10.0F - this.floatValue6;
            RenderStateGuard.enable(f1, mainmenuscreen$box.y() + 1.0F, mainmenuscreen$box.w(), mainmenuscreen$box.h() - 2.0F);

            for (MainMenuScreen.Setting mainmenuscreen$setting : MainMenuScreen.Setting.values()) {
                if (priv_oow(mainmenuscreen$setting)) {
                    FONT.draw(mainmenuscreen$setting.title.toUpperCase(Locale.ROOT), f1 + 12.0F, f3 + 2.0F, 8.5F, fade(1728053247, f));
                    f3 += 16.0F;
                    float f4 = 0.0F;

                    for (int i = 0; i < mainmenuscreen$setting.options.length; i++) {
                        String s = mainmenuscreen$setting.options[i];
                        float f5 = FONT_2.getWidth(s, 10.0F) + 16.0F;
                        if (f4 > 0.0F && f4 + f5 > f2) {
                            f4 = 0.0F;
                            f3 += 23.0F;
                        }

                        MainMenuScreen.Box mainmenuscreen$box1 = new MainMenuScreen.Box(f1 + 12.0F + f4, f3, f5, 18.0F);
                        float f6 = f3 + 9.0F;
                        if (f6 > mainmenuscreen$box.y() && f6 < mainmenuscreen$box.y() + mainmenuscreen$box.h()) {
                            this.list.add(new MainMenuScreen.Data_df(mainmenuscreen$setting, i, mainmenuscreen$box1));
                        }

                        boolean flagx = priv_vow(mainmenuscreen$setting) == i;
                        int j = ColorUtil.client();
                        int k = ThemeColors.getMode() == ThemeColors.Mode.TWO_COLORS
                            ? ColorUtil.interpolateColor(ThemeColors.getColor1(), ThemeColors.getColor2(), 0.5F)
                            : j;
                        Draw.rect(
                            mainmenuscreen$box1.x(),
                            mainmenuscreen$box1.y(),
                            mainmenuscreen$box1.w(),
                            mainmenuscreen$box1.h(),
                            flagx ? fade(j, f) : fade(352321535, f),
                            9.0F
                        );
                        if (!flagx) {
                            Draw.outline(
                                mainmenuscreen$box1.x(),
                                mainmenuscreen$box1.y(),
                                mainmenuscreen$box1.w(),
                                mainmenuscreen$box1.h(),
                                1.0F,
                                fade(587202559, f),
                                9.0F
                            );
                        } else {
                            Draw.glow(
                                mainmenuscreen$box1.x(),
                                mainmenuscreen$box1.y(),
                                mainmenuscreen$box1.w(),
                                mainmenuscreen$box1.h(),
                                fade(ColorUtil.replAlpha(j, 0.4F), f),
                                9.0F,
                                6.0F,
                                0.8F
                            );
                        }

                        Font font = flagx ? FONT : FONT_2;
                        font.drawCentered(
                            s,
                            mainmenuscreen$box1.x() + mainmenuscreen$box1.w() / 2.0F,
                            mainmenuscreen$box1.y() + (18.0F - font.getHeight(10.0F)) / 2.0F,
                            10.0F,
                            fade(flagx ? priv_gow(k) : -570425345, f)
                        );
                        f4 += f5 + 5.0F;
                    }

                    f3 += 28.0F;
                }
            }

            RenderStateGuard.disable();
        }
    }

    private void priv_uox() {
        Render2D.glass(0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 32.0F, 0.002F, 26.0F, 0.0F, 0.0F, 0.0F, 0.002F);
        GlassBlurRenderer.flush();
        Draw.glassOutline(0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.002F, 0.5F);
        Draw.glow(0.0F, 0.0F, 1.0F, 1.0F, 33554431, 1.0F, 1.0F, 0.5F);
        Draw.outline(0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 33554431, 1.0F);
        Draw.rect(0.0F, 0.0F, 1.0F, 1.0F, 16777216, 1.0F);
    }

    private void priv_koy(double var1, double var3) {
        float f = this.priv_box(1);
        MainMenuScreen.Box mainmenuscreen$box = this.priv_zox();
        boolean flagx = mainmenuscreen$box.contains(var1, var3);
        if (flagx && !this.flag9) {
            this.priv_aox(HitSounds.UI_HOVER, 0.3F, 1.08F);
        }

        this.flag9 = flagx;
        this.floatValue11 = approach(this.floatValue11, !flagx && !this.flag8 ? 0.0F : 1.0F, this.frameDt, 14.0F);
        float f1 = mainmenuscreen$box.h() / 2.0F;
        Render2D.glass(
            mainmenuscreen$box.x(), mainmenuscreen$box.y(), mainmenuscreen$box.w(), mainmenuscreen$box.h(), f1, 32.0F, f, 26.0F, 0.08F, 0.1F, 0.16F, 0.45F
        );
        GlassBlurRenderer.flush();
        Draw.glassOutline(
            mainmenuscreen$box.x(),
            mainmenuscreen$box.y(),
            mainmenuscreen$box.w(),
            mainmenuscreen$box.h(),
            1.0F,
            f1,
            (0.45F + 0.4F * this.floatValue11) * f,
            this.floatValue11
        );
        float f2 = 16.0F;
        int i = ColorUtil.interpolateColor(-1, ColorUtil.client(), this.floatValue11);
        Unnamed_Dcx.draw("H", mainmenuscreen$box.x() + mainmenuscreen$box.w() / 2.0F, mainmenuscreen$box.y() + mainmenuscreen$box.h() / 2.0F, f2, fade(i, f));
        LocalDateTime localdatetime = LocalDateTime.now();
        String s = DATE_TIME_FORMATTER.format(localdatetime);
        String s1 = DATE_TIME_FORMATTER_2.format(localdatetime);
        float f3 = mainmenuscreen$box.x() - 12.0F;
        float f4 = FONT.getHeight(15.0F);
        float f5 = mainmenuscreen$box.y() + (mainmenuscreen$box.h() - f4 - 2.0F - FONT_3.getHeight(9.0F)) / 2.0F;
        float f6 = f3 - FONT_3.getWidth(s1, 9.0F) / 2.0F;
        FONT.drawCentered(s, f6, f5, 15.0F, fade(-1, f));
        FONT_3.draw(s1, f3 - FONT_3.getWidth(s1, 9.0F), f5 + f4 + 2.0F, 9.0F, fade(-1711276033, f));
    }

    private void priv_roy(long var1) {
        Iterator iterator = this.list2.iterator();

        while (iterator.hasNext()) {
            MainMenuScreen.Data_dx mainmenuscreen$data_dx = (MainMenuScreen.Data_dx)iterator.next();
            float f = (float)(var1 - mainmenuscreen$data_dx.start()) / 520.0F;
            if (f >= 1.0F) {
                iterator.remove();
            } else {
                float f1 = 4.0F + easeOut(f) * 22.0F;
                Draw.outline(mainmenuscreen$data_dx.x() - f1, mainmenuscreen$data_dx.y() - f1, f1 * 2.0F, f1 * 2.0F, 1.5F, fade(-1426063361, 1.0F - f), f1);
            }
        }
    }

    private MainMenuShaderRenderer.Biome priv_oox() {
        int i = Math.clamp((long)priv_vow(MainMenuScreen.Setting.BIOME), 0, MainMenuShaderRenderer.Biome.values().length - 1);
        return MainMenuShaderRenderer.Biome.values()[i];
    }

    private float priv_lox() {
        return priv_vow(MainMenuScreen.Setting.TIME) == 1 && this.priv_oox() != MainMenuShaderRenderer.Biome.DARK ? 1.0F : 0.0F;
    }

    private float priv_wox(int var1) {
        if (var1 != 2) {
            this.floatValue8 = this.floatValue2 + 2.0F;
            return 0.0F;
        } else {
            ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
            if (this.floatValue2 >= this.floatValue8) {
                this.floatValue9 = this.floatValue2;
                this.floatValue8 = this.floatValue2 + 5.0F + threadlocalrandom.nextFloat() * 9.0F;
                this.floatValue10 = this.floatValue2 + 0.3F + threadlocalrandom.nextFloat() * 1.2F;
            }

            if (this.floatValue10 >= 0.0F && this.floatValue2 >= this.floatValue10) {
                this.floatValue10 = -1.0F;
                float f = priv_aaow();
                if (f > 0.001F) {
                    this.client
                        .getSoundManager()
                        .play(PositionedSoundInstance.ui(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 0.75F + threadlocalrandom.nextFloat() * 0.2F, 0.45F * f));
                }
            }

            float f2 = this.floatValue2 - this.floatValue9;
            if (!(f2 < 0.0F) && !(f2 > 1.2F)) {
                float f1 = f2 > 0.16F ? 0.75F * (float)Math.exp((double)(-(f2 - 0.16F) * 7.0F)) : 0.0F;
                return Math.max((float)Math.exp((double)(-f2 * 11.0F)), f1);
            } else {
                return 0.0F;
            }
        }
    }

    private void priv_vox() {
        FONT.getHeight(8.5F);

        for (MainMenuScreen.Setting mainmenuscreen$setting : MainMenuScreen.Setting.values()) {
            if (priv_oow(mainmenuscreen$setting)) {
                FONT.getWidth(mainmenuscreen$setting.title.toUpperCase(Locale.ROOT), 8.5F);

                for (String s : mainmenuscreen$setting.options) {
                    FONT_2.getWidth(s, 10.0F);
                    FONT.getWidth(s, 10.0F);
                }
            }
        }
    }

    private void priv_eoy(MainMenuScreen.Mode_dg var1) {
        this.priv_aox(HitSounds.UI_CLICK, 0.5F, 1.0F);
        switch (var1) {
            case SINGLEPLAYER:
            case MULTIPLAYER:
            case OPTIONS:
                this.priv_wow(var1);
                break;
            case ACCOUNTS:
                if (this.modeDg != null) {
                    this.priv_wow(this.modeDg);
                }

                this.client.setScreen(new AccountManagerScreen(this));
                break;
            case MODS:
                this.priv_xoy();
                break;
            case QUIT:
                this.longValue8 = Util.getMeasuringTimeMs();
        }
    }

    private void priv_soy(MainMenuScreen.Data_df var1) {
        if (priv_vow(var1.setting()) != var1.index()) {
            INT_VALUES[var1.setting().ordinal()] = var1.index();
            if (var1.setting() == MainMenuScreen.Setting.BIOME) {
                this.priv_gox(false);
            }

            priv_iow();
            this.priv_aox(HitSounds.UI_SELECT, 0.45F, 1.05F + (float)var1.index() * 0.04F);
        }
    }

    private void priv_zoy() {
        this.flag8 = !this.flag8;
        this.priv_aox(HitSounds.UI_CLICK, 0.45F, this.flag8 ? 1.15F : 0.95F);
    }

    private void priv_xoy() {
        try {
            this.client
                .setScreen(
                    (Screen)Class.forName("com.terraformersmc.modmenu.api.ModMenuApi").getMethod("createModsScreen", Screen.class).invoke(null, this)
                );
        } catch (ReflectiveOperationException var2) {
            ZelestaHud.LOGGER.warn("[zelesta] could not open Mod Menu", var2);
        }
    }

    public static boolean glassUi() {
        return priv_vow(MainMenuScreen.Setting.GLASS_UI) == 0;
    }

    public static void finishVanillaTitleScreenOpen() {
        flag2 = false;
        flag3 = true;
    }

    public static boolean shouldAllowVanillaTitleScreen() {
        return flag2 || flag3;
    }

    public static void deactivateVanillaTitleScreen() {
        flag2 = false;
        flag3 = false;
    }

    public static float approach(float var0, float var1, float var2, float var3) {
        return var0 + (var1 - var0) * (1.0F - (float)Math.exp((double)(-var3 * 0.72F * var2)));
    }

    public static MainMenuScreen multiplayer() {
        MainMenuScreen mainmenuscreen = new MainMenuScreen();
        mainmenuscreen.modeDg = MainMenuScreen.Mode_dg.MULTIPLAYER;
        mainmenuscreen.menuPage = mainmenuscreen.multiplayerPage;
        return mainmenuscreen;
    }

    public MainMenuScreen.Box settingsOverlayBox() {
        if (this.floatValue5 < 0.01F) {
            return null;
        } else {
            MainMenuScreen.Box mainmenuscreen$box = this.priv_sox();
            float f = this.floatValue5;
            return new MainMenuScreen.Box(
                mainmenuscreen$box.x() + (1.0F - f * f * (3.0F - 2.0F * f)) * 40.0F, mainmenuscreen$box.y(), mainmenuscreen$box.w(), mainmenuscreen$box.h()
            );
        }
    }

    public void renderFrame(DrawContext var1, float var2) {
        this.flag13 = true;
        this.render(var1, 0, 0, var2);
        this.flag13 = false;
    }

    public void render(DrawContext var1, int var2, int var3, float var4) {
        long i = Util.getMeasuringTimeMs();
        long j = System.nanoTime();
        UiScale.useWindowScale();
        boolean flagx = false;

        try {
            if (this.longValue3 != 0L) {
                long k = (j - this.longValue3) / 1000000L;
                if (k >= 100L) {
                    MainMenuScreen.Box mainmenuscreen$box = this.priv_zox();
                    LOGGER.warn(
                        "[zelesta] menu frame {} ms (settings={}, chips={}, overlay={}, boot={}, w={}, h={}, scale={}, appear={}/{}, gear={},{},{},{}, stages world={} panel={} settings={} overlay={})",
                        new Object[]{
                            k,
                            this.flag8,
                            this.list.size(),
                            this.client.getOverlay() == null ? "none" : this.client.getOverlay().getClass().getSimpleName(),
                            this.flag5,
                            this.width,
                            this.height,
                            this.client.getWindow().getScaleFactor(),
                            this.priv_box(0),
                            this.priv_box(1),
                            mainmenuscreen$box.x(),
                            mainmenuscreen$box.y(),
                            mainmenuscreen$box.w(),
                            mainmenuscreen$box.h(),
                            this.longValue4,
                            this.longValue5,
                            this.longValue6,
                            this.longValue7
                        }
                    );
                }
            }

            this.longValue3 = j;
            this.frameDt = MathHelper.clamp((float)(j - this.longValue2) / 1.0E9F, 0.0F, 0.1F);
            this.longValue2 = j;
            BootIntroOverlay bootintrooverlay1 = this.client.getOverlay() instanceof BootIntroOverlay bootintrooverlay ? bootintrooverlay : null;
            if (bootintrooverlay1 != null) {
                this.flag5 = true;
            }

            boolean flag1 = this.client.getOverlay() != null && (bootintrooverlay1 == null || !bootintrooverlay1.revealing());
            if (flag1) {
                this.longValue = i;
            } else if (this.flag4) {
                this.flag4 = false;
                if (!this.flag5) {
                    this.priv_aox(HitSounds.UI_OPEN, 0.55F, 1.0F);
                }
            }

            if (!flag1 && !this.flag6) {
                this.flag6 = true;
                this.priv_vox();
            }

            this.floatValue2 = (float)(i - this.longValue) / 1000.0F;
            if (this.longValue8 != 0L && i - this.longValue8 >= 650L) {
                this.longValue8 = 0L;
                this.client.scheduleStop();
            }

            this.floatValue19 = this.longValue8 != 0L
                ? MathHelper.clamp((float)(i - this.longValue8) / 650.0F, 0.0F, 1.0F)
                : approach(this.floatValue19, 0.0F, this.frameDt, 10.0F);
            double d1 = this.client.mouse.getX()
                * (double)this.width
                / (double)Math.max(1, this.client.getWindow().getWidth());
            double d0 = this.client.mouse.getY()
                * (double)this.height
                / (double)Math.max(1, this.client.getWindow().getHeight());
            float f = MathHelper.clamp((float)(d1 / (double)Math.max(1, this.width) * 2.0 - 1.0), -1.0F, 1.0F);
            float f1 = MathHelper.clamp((float)(1.0 - d0 / (double)Math.max(1, this.height) * 2.0), -1.0F, 1.0F);
            this.floatValue13 = approach(this.floatValue13, f, this.frameDt, 2.5F);
            this.floatValue14 = approach(this.floatValue14, f1, this.frameDt, 2.5F);
            float f2 = FLOAT_VALUES_2[priv_vow(MainMenuScreen.Setting.PARALLAX)];
            this.floatValue16 = 1.0F + 0.025F * f2;
            this.floatValue17 = -this.floatValue13 * 0.02F * f2;
            this.floatValue18 = -this.floatValue14 * 0.02F * f2;
            float f3 = f / this.floatValue16 + this.floatValue17;
            float f4 = f1 / this.floatValue16 + this.floatValue18;
            float f5 = flag1 ? 0.0F : this.frameDt;
            this.menuPets.update(f5, f3, f4);
            if (this.menuPetPhysics.held()) {
                this.menuPetPhysics.drag(this.menuPets.pointAt(f3, f4, this.menuPetPhysics.planeZ()));
            }

            this.menuPetPhysics
                .update(f5, this.menuPets.pointAt(f3, f4, this.menuPetPhysics.feet().z + 7.0F), this.menuPets.settled() ? this.menuPets.perches() : VECTOR3FS);
            float f6 = this.menuPetPhysics.takeImpact();
            if (f6 > 1.0F) {
                this.priv_aox(HitSounds.UI_CLOSE, MathHelper.clamp(f6 / 14.0F, 0.15F, 0.7F), 0.78F);
            }

            this.priv_fox();
            long l = System.nanoTime();
            long i1 = (l - j) / 1000000L;
            SceneSnapshot.markNewFrame();
            Render2D.beginOverlay();
            flagx = true;
            if (!this.flag7) {
                this.flag7 = true;
                this.priv_uox();
            }

            this.priv_nox(d1, d0);
            this.priv_hoy();
            this.priv_koy(d1, d0);
            this.floatValue5 = approach(this.floatValue5, this.flag8 ? 1.0F : 0.0F, this.frameDt, 13.0F);
            this.priv_boy(var1, d1, d0);
            long j1 = (System.nanoTime() - l) / 1000000L;
            long k1 = System.nanoTime();
            this.priv_doy();
            long l1 = (System.nanoTime() - k1) / 1000000L;
            this.priv_qoy(d1, d0);
            this.priv_roy(i);
            long i2 = (System.nanoTime() - k1) / 1000000L;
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

    public static int fade(int var0, float var1) {
        return ColorUtil.multAlpha(var0, MathHelper.clamp(var1, 0.0F, 1.0F));
    }

    public void renderAccountsFrame(DrawContext var1, float var2) {
        this.flag10 = true;
        this.renderFrame(var1, var2);
        this.flag10 = false;
    }

    public static boolean renderSharedBackground() {
        if (identifier == null) {
            return false;
        } else {
            MAIN_MENU_SHADER_RENDERER.set(139, (float)priv_pox(), 0.0F, 0.0F, 0.0F);
            MAIN_MENU_SHADER_RENDERER.render(floatValue, false, 1.0F, priv_ioy(identifier));
            return true;
        }
    }

    public boolean keyPressed(KeyInput var1) {
        if (var1.key() == 256 && this.flag8) {
            this.priv_zoy();
            return true;
        } else if (var1.key() == 256 && this.modeDg != null) {
            this.priv_aox(HitSounds.UI_CLOSE, 0.45F, 0.95F);
            this.priv_wow(this.modeDg);
            return true;
        } else if (var1.key() == 82) {
            this.menuPets.recallAll();
            return true;
        } else {
            return super.keyPressed(var1);
        }
    }

    public boolean mouseDragged(Click var1, double var2, double var4) {
        return this.modeDg != null && this.menuPage.drag(this.priv_low(), var1.x(), var1.y()) ? true : super.mouseDragged(var1, var2, var4);
    }

    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        if (this.priv_coy(var1, var3)) {
            this.floatValue7 = MathHelper.clamp(this.floatValue7 - (float)var7 * 24.0F, 0.0F, this.priv_xox());
            return true;
        } else if (this.priv_mow(var1, var3)) {
            this.menuPage.scroll(var7);
            return true;
        } else {
            return super.mouseScrolled(var1, var3, var5, var7);
        }
    }

    public void renderBackground(DrawContext var1, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click var1, boolean var2) {
        if (var1.button() != 0) {
            return super.mouseClicked(var1, var2);
        } else {
            double d0 = var1.x();
            double d1 = var1.y();
            this.list2.add(new MainMenuScreen.Data_dx((float)d0, (float)d1, Util.getMeasuringTimeMs()));
            if (this.floatValue5 > 0.5F) {
                for (MainMenuScreen.Data_df mainmenuscreen$data_df : this.list) {
                    if (mainmenuscreen$data_df.box().contains(d0, d1)) {
                        this.priv_soy(mainmenuscreen$data_df);
                        return true;
                    }
                }
            }

            if (this.priv_zox().contains(d0, d1)) {
                this.priv_zoy();
                return true;
            } else if (this.flag8) {
                if (!this.priv_sox().contains(d0, d1)) {
                    this.priv_zoy();
                }

                return true;
            } else if (this.priv_mow(d0, d1)) {
                this.menuPage.click(this.priv_low(), d0, d1, var2);
                return true;
            } else if (this.floatValue12 > 0.5F && this.priv_eox().contains(d0, d1)) {
                this.priv_aox(HitSounds.UI_CLICK, 0.5F, 1.1F);
                this.menuPets.recallAll();
                return true;
            } else {
                int i = this.priv_fow(d0, d1);
                if (i >= 0) {
                    this.priv_eoy(MODE_DGS[i]);
                    return true;
                } else {
                    for (int j = 0; j < 2; j++) {
                        if (this.priv_qox(j).contains(d0, d1)) {
                            this.priv_aox(HitSounds.UI_CLICK, 0.45F, 1.05F);
                            this.client
                                .setScreen(
                                    (Screen)(j == 0
                                        ? new LanguageOptionsScreen(this, this.client.options, this.client.getLanguageManager())
                                        : new AccessibilityOptionsScreen(this, this.client.options))
                                );
                            return true;
                        }
                    }

                    float f3 = (float)(d0 / (double)this.width * 2.0 - 1.0);
                    float f = (float)(1.0 - d1 / (double)this.height * 2.0);
                    float f1 = f3 / this.floatValue16 + this.floatValue17;
                    float f2 = f / this.floatValue16 + this.floatValue18;
                    if (this.menuPetPhysics.grab(this.menuPets.pointAt(f1, f2, this.menuPetPhysics.planeZ()))) {
                        this.flag11 = true;
                        this.priv_aox(HitSounds.UI_CLICK, 0.4F, 1.3F);
                        return true;
                    } else if (this.menuPets.press(f1, f2)) {
                        this.flag11 = true;
                        return true;
                    } else {
                        return super.mouseClicked(var1, var2);
                    }
                }
            }
        }
    }

    public boolean mouseReleased(Click var1) {
        if (var1.button() == 0) {
            this.longValue8 = 0L;
            this.menuPets.release();
            this.menuPetPhysics.release();
            if (this.modeDg != null) {
                this.menuPage.release();
            }
        }

        return super.mouseReleased(var1);
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    public void init() {
        super.init();
        UiScale.reset();
        frameHost = this;
        SoundPlayer.prerender(HitSounds.UI_OPEN, HitSounds.UI_HOVER, HitSounds.UI_CLICK, HitSounds.UI_CLOSE, HitSounds.UI_SELECT);
        this.priv_now();
        if (!this.flag12) {
            this.flag12 = true;
            this.priv_yow();
        }

        this.supplier = this.client.getSkinProvider().supplySkinTextures(this.client.getGameProfile(), true);
        this.priv_gox(!flag);
        if (!flag) {
            flag = true;
            this.flag4 = true;
        }

        if (this.modeDg != null) {
            this.priv_pow(this.modeDg).open();
        }
    }

    public void tick() {
        if (this.modeDg != null) {
            this.priv_pow(this.modeDg).tick();
        }
    }

    public boolean shouldPause() {
        return false;
    }

    public void removed() {
        if (this.modeDg != null) {
            this.priv_pow(this.modeDg).close();
        }

        super.removed();
    }

    @Environment(EnvType.CLIENT)
    public static record Box(float x, float y, float w, float h) {
        public boolean contains(double var1, double var3) {
            return var1 >= (double)this.x && var1 <= (double)(this.x + this.w) && var3 >= (double)this.y && var3 <= (double)(this.y + this.h);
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
        public void splashed(float var1) {
            MainMenuScreen.this.priv_bbow(UiSound.WATER, MathHelper.clamp(var1 / 25.0F, 0.15F, 0.55F), 0.8F);
        }

        @Override
        public void returned() {
            MainMenuScreen.this.priv_aox(HitSounds.UI_SELECT, 0.32F, 1.0F);
        }

        @Override
        public void landed(float var1) {
            long i = Util.getMeasuringTimeMs();
            if (i - MainMenuScreen.this.longValue9 >= 90L) {
                MainMenuScreen.this.longValue9 = i;
                MainMenuScreen.this.priv_aox(HitSounds.UI_CLOSE, MathHelper.clamp(var1 / 14.0F, 0.12F, 0.7F), 0.78F + Math.min(var1, 20.0F) * 0.008F);
            }
        }

        @Override
        public void grabbed() {
            MainMenuScreen.this.priv_aox(HitSounds.UI_CLICK, 0.5F, 0.85F);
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

        private Mode_dg(String var3, String var4) {
            this.label = var3;
            this.icon = var4;
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Setting {
        BIOME(
            "Biome",
            MainMenuShaderRenderer.Biome.DARK.ordinal(),
            Arrays.stream(MainMenuShaderRenderer.Biome.values()).map(var0 -> var0.label).toArray(String[]::new)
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

        private Setting(String var3, int var4, String... var5) {
            this.title = var3;
            this.fallback = var4;
            this.options = var5;
        }
    }
}

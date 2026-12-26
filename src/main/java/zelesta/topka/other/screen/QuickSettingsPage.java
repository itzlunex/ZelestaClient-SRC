package zelesta.topka.other.screen;

import java.util.List;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.option.ChatOptionsScreen;
import net.minecraft.client.gui.screen.option.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screen.option.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.SkinOptionsScreen;
import net.minecraft.client.gui.screen.option.SoundOptionsScreen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.gui.screen.option.ControlsOptionsScreen;
import net.minecraft.client.gui.screen.pack.PackScreen;
import net.minecraft.client.gui.screen.option.OnlineOptionsScreen;
import net.minecraft.client.gui.screen.option.TelemetryInfoScreen;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Unnamed_Dcx;

@Environment(EnvType.CLIENT)
public final class QuickSettingsPage extends MenuPage {
    private static final float FLOAT_VALUE = 44.0F;
    private static final float FLOAT_VALUE_2 = 18.0F;
    private static final float FLOAT_VALUE_3 = 8.0F;
    private static final float FLOAT_VALUE_4 = 22.0F;
    private static final float FLOAT_VALUE_5 = 58.0F;
    private static final float FLOAT_VALUE_6 = 36.0F;
    private static final float FLOAT_VALUE_7 = 520.0F;
    private static final float FLOAT_VALUE_8 = 340.0F;
    private static final float FLOAT_VALUE_9 = 12.0F;
    private static final float FLOAT_VALUE_10 = 28.0F;
    private final List<QuickSettingsPage.Data_cj> fieldOfView = List.of(
        new QuickSettingsPage.Data_cj(
            "Field of view",
            30.0,
            110.0,
            () -> (double)((Integer)this.client.options.getFov().getValue()).intValue(),
            var1x -> this.client.options.getFov().setValue((int)Math.round(var1x)),
            var0 -> var0 == 70.0 ? "Normal" : (var0 == 110.0 ? "Quake Pro" : String.valueOf((int)var0))
        ),
        new QuickSettingsPage.Data_cj(
            "Brightness",
            0.0,
            1.0,
            () -> (Double)this.client.options.getGamma().getValue(),
            var1x -> this.client.options.getGamma().setValue(var1x),
            var0 -> var0 <= 0.0 ? "Moody" : (var0 >= 1.0 ? "Bright" : priv_vpp(var0))
        ),
        this.priv_opp("Master volume", SoundCategory.MASTER),
        this.priv_opp("Music", SoundCategory.MUSIC)
    );
    private final List<QuickSettingsPage.Data_ci> video = List.of(
        new QuickSettingsPage.Data_ci("Video", "Graphics, distance, frame rate", "O", this::priv_gpp),
        new QuickSettingsPage.Data_ci("Controls", "Key binds and mouse", "P", () -> new ControlsOptionsScreen(this.menu, this.client.options)),
        new QuickSettingsPage.Data_ci("Music & sounds", "Volume per category", "Q", () -> new SoundOptionsScreen(this.menu, this.client.options)),
        new QuickSettingsPage.Data_ci("Chat", "Visibility, size and links", "R", () -> new ChatOptionsScreen(this.menu, this.client.options)),
        new QuickSettingsPage.Data_ci("Skin", "Visible skin layers", "S", () -> new SkinOptionsScreen(this.menu, this.client.options)),
        new QuickSettingsPage.Data_ci("Language", "Game language", "T", () -> new LanguageOptionsScreen(this.menu, this.client.options, this.client.getLanguageManager())),
        new QuickSettingsPage.Data_ci("Resource packs", "Textures, sounds, models", "U", this::priv_fpp),
        new QuickSettingsPage.Data_ci("Accessibility", "Narrator, contrast, motion", "V", () -> new AccessibilityOptionsScreen(this.menu, this.client.options)),
        new QuickSettingsPage.Data_ci("Online", "Realms and server options", "W", () -> new OnlineOptionsScreen(this.menu, this.client.options)),
        new QuickSettingsPage.Data_ci("Telemetry", "What data is sent", "X", () -> new TelemetryInfoScreen(this.menu, this.client.options))
    );
    private int intValue = -1;
    private float floatValue;
    private final float[] floatValues = new float[this.fieldOfView.size()];
    private final float[] floatValues2 = new float[this.fieldOfView.size()];
    private final float[] floatValues3 = new float[this.video.size()];

    @Override
    public void renderBody(DrawContext var1, MainMenuScreen.Box var2, double var3, double var5, float var7) {
        float f = this.menu.frameDt();

        for (int i = 0; i < this.fieldOfView.size(); i++) {
            MainMenuScreen.Box mainmenuscreen$box = priv_wpp(var2, i);
            float f1 = this.intValue == i ? this.floatValue : MathHelper.clamp(this.fieldOfView.get(i).progress(), 0.0F, 1.0F);
            this.floatValues[i] = MainMenuScreen.approach(this.floatValues[i], f1, f, 18.0F);
            this.floatValues2[i] = MainMenuScreen.approach(
                this.floatValues2[i], this.intValue != i && !mainmenuscreen$box.contains(var3, var5) ? 0.0F : 1.0F, f, 14.0F
            );
            this.priv_bbpp(this.fieldOfView.get(i), mainmenuscreen$box, this.floatValues[i], this.floatValues2[i], var7);
        }

        float f2 = this.priv_mpp(var2);
        float f3 = BOLD.getWidth("GAME SETTINGS", 8.5F);
        BOLD.draw("GAME SETTINGS", var2.x() + 2.0F, f2 + 2.0F, 8.5F, MainMenuScreen.fade(1728053247, var7));
        Draw.rect(var2.x() + f3 + 12.0F, f2 + 6.0F, var2.w() - f3 - 12.0F, 1.0F, MainMenuScreen.fade(352321535, var7));
        int k = ColorUtil.client();

        for (int j = 0; j < this.video.size(); j++) {
            MainMenuScreen.Box mainmenuscreen$box1 = this.priv_ypp(var2, j);
            this.floatValues3[j] = MainMenuScreen.approach(this.floatValues3[j], mainmenuscreen$box1.contains(var3, var5) ? 1.0F : 0.0F, f, 14.0F);
            this.priv_aapp(this.video.get(j), mainmenuscreen$box1, this.floatValues3[j], k, var7);
        }
    }

    @Override
    public boolean clickBody(MainMenuScreen.Box var1, double var2, double var4, boolean var6) {
        for (int i = 0; i < this.fieldOfView.size(); i++) {
            if (priv_wpp(var1, i).contains(var2, var4)) {
                this.intValue = i;
                this.priv_apq(var1, i, var2);
                return true;
            }
        }

        for (int j = 0; j < this.video.size(); j++) {
            if (this.priv_ypp(var1, j).contains(var2, var4)) {
                this.menu.pressSound();
                this.client.setScreen(this.video.get(j).screen().get());
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean dragBody(MainMenuScreen.Box var1, double var2, double var4) {
        if (this.intValue < 0) {
            return false;
        } else {
            this.priv_apq(var1, this.intValue, var2);
            return true;
        }
    }

    @Override
    public String subtitle() {
        return "Quick tweaks and every game setting";
    }

    public QuickSettingsPage(MainMenuScreen var1) {
        super(var1, "Options");
    }

    @Override
    public void release() {
        if (this.intValue >= 0) {
            this.intValue = -1;
            this.client.options.write();
        }
    }

    private void priv_bbpp(QuickSettingsPage.Data_cj var1, MainMenuScreen.Box var2, float var3, float var4, float var5) {
        int i = ColorUtil.client();
        Draw.rect(var2.x(), var2.y(), var2.w(), var2.h(), MainMenuScreen.fade(ColorUtil.interpolateColor(218103807, 352321535, var4), var5), 12.0F);
        Draw.outline(var2.x(), var2.y(), var2.w(), var2.h(), 1.0F, MainMenuScreen.fade(ColorUtil.interpolateColor(352321535, 721420287, var4), var5), 12.0F);
        String s = var1.format().apply(var1.value().getAsDouble());
        float f = MEDIUM.getWidth(s, 10.0F);
        float f1 = var2.y() + 9.0F;
        MEDIUM.draw(MainMenuScreen.ellipsize(MEDIUM, var1.label(), 10.5F, var2.w() - f - 36.0F), var2.x() + 12.0F, f1, 10.5F, MainMenuScreen.fade(-1, var5));
        MEDIUM.draw(s, var2.x() + var2.w() - 12.0F - f, f1 + 0.5F, 10.0F, MainMenuScreen.fade(ColorUtil.interpolateColor(-1711276033, i, var4), var5));
        MainMenuScreen.Box mainmenuscreen$box = priv_lpp(var2);
        Draw.rect(mainmenuscreen$box.x(), mainmenuscreen$box.y(), mainmenuscreen$box.w(), mainmenuscreen$box.h(), MainMenuScreen.fade(587202559, var5), 2.0F);
        Draw.rect(mainmenuscreen$box.x(), mainmenuscreen$box.y(), mainmenuscreen$box.w() * var3, mainmenuscreen$box.h(), MainMenuScreen.fade(i, var5), 2.0F);
        float f2 = 9.0F + 2.0F * var4;
        float f3 = mainmenuscreen$box.x() + mainmenuscreen$box.w() * var3 - f2 / 2.0F;
        float f4 = mainmenuscreen$box.y() + mainmenuscreen$box.h() / 2.0F - f2 / 2.0F;
        if (var4 > 0.01F) {
            Draw.glow(f3, f4, f2, f2, MainMenuScreen.fade(ColorUtil.replAlpha(i, 0.45F), var5 * var4), f2 / 2.0F, 6.0F, 0.8F);
        }

        Draw.rect(f3, f4, f2, f2, MainMenuScreen.fade(-1, var5), f2 / 2.0F);
    }

    private Screen priv_gpp() {
        return (Screen)(FabricLoader.getInstance().isModLoaded("sodium")
            ? new StyledVideoOptionsScreen(this.menu)
            : new VideoOptionsScreen(this.menu, this.client, this.client.options));
    }

    private static MainMenuScreen.Box priv_lpp(MainMenuScreen.Box var0) {
        return new MainMenuScreen.Box(var0.x() + 12.0F, var0.y() + var0.h() - 13.0F, var0.w() - 24.0F, 4.0F);
    }

    private static int priv_npp(MainMenuScreen.Box var0) {
        return var0.w() >= 520.0F ? 3 : 2;
    }

    private Screen priv_fpp() {
        return new PackScreen(this.client.getResourcePackManager(), var1 -> {
            this.client.options.refreshResourcePacks(var1);
            this.client.setScreen(this.menu);
        }, this.client.getResourcePackDir(), Text.translatable("resourcePack.title"));
    }

    private QuickSettingsPage.Data_cj priv_opp(String var1, SoundCategory var2) {
        return new QuickSettingsPage.Data_cj(
            var1,
            0.0,
            1.0,
            () -> (Double)this.client.options.getSoundVolumeOption(var2).getValue(),
            var2xx -> this.client.options.getSoundVolumeOption(var2).setValue(var2xx),
            var0 -> var0 <= 0.0 ? "Off" : priv_vpp(var0)
        );
    }

    private static int priv_ppp(MainMenuScreen.Box var0) {
        return var0.w() >= 340.0F ? 2 : 1;
    }

    private float priv_mpp(MainMenuScreen.Box var1) {
        int i = priv_ppp(var1);
        int j = (this.fieldOfView.size() + i - 1) / i;
        return var1.y() + (float)j * 52.0F + 6.0F;
    }

    private void priv_aapp(QuickSettingsPage.Data_ci var1, MainMenuScreen.Box var2, float var3, int var4, float var5) {
        if (var3 > 0.01F) {
            Draw.glow(var2.x(), var2.y(), var2.w(), var2.h(), MainMenuScreen.fade(ColorUtil.replAlpha(var4, 0.18F), var5 * var3), 12.0F, 10.0F, 0.8F);
        }

        Draw.rect(var2.x(), var2.y(), var2.w(), var2.h(), MainMenuScreen.fade(ColorUtil.interpolateColor(218103807, 452984831, var3), var5), 12.0F);
        Draw.outline(
            var2.x(),
            var2.y(),
            var2.w(),
            var2.h(),
            1.0F,
            MainMenuScreen.fade(ColorUtil.interpolateColor(352321535, ColorUtil.replAlpha(var4, 0.55F), var3), var5),
            12.0F
        );
        float f = Math.min(28.0F, var2.h() - 12.0F);
        float f1 = var2.x() + 10.0F;
        float f2 = var2.y() + (var2.h() - f) / 2.0F;
        Draw.rect(f1, f2, f, f, MainMenuScreen.fade(ColorUtil.interpolateColor(318767103, ColorUtil.replAlpha(var4, 0.22F), var3), var5), f * 0.32F);
        float f3 = f * 0.58F;
        Unnamed_Dcx.draw(var1.icon(), f1 + f / 2.0F, f2 + f / 2.0F, f3, MainMenuScreen.fade(ColorUtil.interpolateColor(-637534209, var4, var3), var5));
        float f4 = f1 + f + 10.0F + var3 * 2.0F;
        float f5 = var2.x() + var2.w() - 10.0F - f4;
        boolean flag = var2.h() >= 44.0F;
        float f6 = flag ? 25.0F : MEDIUM.getHeight(11.5F);
        float f7 = var2.y() + (var2.h() - f6) / 2.0F;
        MEDIUM.draw(MainMenuScreen.ellipsize(MEDIUM, var1.title(), 11.5F, f5), f4, f7, 11.5F, MainMenuScreen.fade(-1, var5));
        if (flag) {
            REGULAR.draw(MainMenuScreen.ellipsize(REGULAR, var1.hint(), 9.0F, f5), f4, f7 + 15.0F, 9.0F, MainMenuScreen.fade(1728053247, var5));
        }
    }

    private MainMenuScreen.Box priv_ypp(MainMenuScreen.Box var1, int var2) {
        int i = priv_npp(var1);
        int j = (this.video.size() + i - 1) / i;
        float f = this.priv_mpp(var1) + 22.0F;
        float f1 = var1.y() + var1.h() - f - (float)(j - 1) * 8.0F;
        float f2 = MathHelper.clamp(f1 / (float)j, 36.0F, 58.0F);
        float f3 = (var1.w() - 8.0F * (float)(i - 1)) / (float)i;
        return new MainMenuScreen.Box(var1.x() + (float)(var2 % i) * (f3 + 8.0F), f + (float)(var2 / i) * (f2 + 8.0F), f3, f2);
    }

    private static MainMenuScreen.Box priv_wpp(MainMenuScreen.Box var0, int var1) {
        int i = priv_ppp(var0);
        float f = (var0.w() - 8.0F * (float)(i - 1)) / (float)i;
        return new MainMenuScreen.Box(var0.x() + (float)(var1 % i) * (f + 8.0F), var0.y() + (float)(var1 / i) * 52.0F, f, 44.0F);
    }

    private static String priv_vpp(double var0) {
        long i = Math.round(var0 * 100.0);
        return i + "%";
    }

    private void priv_apq(MainMenuScreen.Box var1, int var2, double var3) {
        QuickSettingsPage.Data_cj quicksettingspage$data_cj = this.fieldOfView.get(var2);
        MainMenuScreen.Box mainmenuscreen$box = priv_lpp(priv_wpp(var1, var2));
        double d0 = MathHelper.clamp((var3 - (double)mainmenuscreen$box.x()) / (double)mainmenuscreen$box.w(), 0.0, 1.0);
        this.floatValue = (float)d0;
        quicksettingspage$data_cj.apply().accept(quicksettingspage$data_cj.min() + d0 * (quicksettingspage$data_cj.max() - quicksettingspage$data_cj.min()));
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ci(String title, String hint, String icon, Supplier<Screen> screen) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_cj(String label, double min, double max, DoubleSupplier value, DoubleConsumer apply, DoubleFunction<String> format) {
        public float progress() {
            return (float)((this.value.getAsDouble() - this.min) / (this.max - this.min));
        }
    }
}

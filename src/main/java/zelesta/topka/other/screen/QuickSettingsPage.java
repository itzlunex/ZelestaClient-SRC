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
    private static final float FLOAT_VALUE_10 = 44.0F;
    private static final float FLOAT_VALUE_11 = 18.0F;
    private static final float FLOAT_VALUE_12 = 8.0F;
    private static final float FLOAT_VALUE_13 = 22.0F;
    private static final float FLOAT_VALUE_14 = 58.0F;
    private static final float FLOAT_VALUE_15 = 36.0F;
    private static final float FLOAT_VALUE_16 = 520.0F;
    private static final float FLOAT_VALUE_17 = 340.0F;
    private static final float FLOAT_VALUE_18 = 12.0F;
    private static final float FLOAT_VALUE_19 = 28.0F;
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
            var0 -> var0 <= 0.0 ? "Moody" : (var0 >= 1.0 ? "Bright" : percentText(var0))
        ),
        this.soundSlider("Master volume", SoundCategory.MASTER),
        this.soundSlider("Music", SoundCategory.MUSIC)
    );
    private final List<QuickSettingsPage.Data_ci> video = List.of(
        new QuickSettingsPage.Data_ci("Video", "Graphics, distance, frame rate", "O", this::videoScreen),
        new QuickSettingsPage.Data_ci("Controls", "Key binds and mouse", "P", () -> new ControlsOptionsScreen(this.menu, this.client.options)),
        new QuickSettingsPage.Data_ci("Music & sounds", "Volume per category", "Q", () -> new SoundOptionsScreen(this.menu, this.client.options)),
        new QuickSettingsPage.Data_ci("Chat", "Visibility, size and links", "R", () -> new ChatOptionsScreen(this.menu, this.client.options)),
        new QuickSettingsPage.Data_ci("Skin", "Visible skin layers", "S", () -> new SkinOptionsScreen(this.menu, this.client.options)),
        new QuickSettingsPage.Data_ci("Language", "Game language", "T", () -> new LanguageOptionsScreen(this.menu, this.client.options, this.client.getLanguageManager())),
        new QuickSettingsPage.Data_ci("Resource packs", "Textures, sounds, models", "U", this::packScreen),
        new QuickSettingsPage.Data_ci("Accessibility", "Narrator, contrast, motion", "V", () -> new AccessibilityOptionsScreen(this.menu, this.client.options)),
        new QuickSettingsPage.Data_ci("Online", "Realms and server options", "W", () -> new OnlineOptionsScreen(this.menu, this.client.options)),
        new QuickSettingsPage.Data_ci("Telemetry", "What data is sent", "X", () -> new TelemetryInfoScreen(this.menu, this.client.options))
    );
    private int intValue2 = -1;
    private float floatValue2;
    private final float[] floatValues = new float[this.fieldOfView.size()];
    private final float[] floatValues2 = new float[this.fieldOfView.size()];
    private final float[] floatValues3 = new float[this.video.size()];

    @Override
    public void renderBody(DrawContext context, MainMenuScreen.Box box, double var3, double var5, float alpha) {
        float frameDt = this.menu.frameDt();

        for (int i = 0; i < this.fieldOfView.size(); i++) {
            MainMenuScreen.Box box2 = sliderBox(box, i);
            float target = this.intValue2 == i ? this.floatValue2 : MathHelper.clamp(this.fieldOfView.get(i).progress(), 0.0F, 1.0F);
            this.floatValues[i] = MainMenuScreen.approach(this.floatValues[i], target, frameDt, 18.0F);
            this.floatValues2[i] = MainMenuScreen.approach(
                this.floatValues2[i], this.intValue2 != i && !box2.contains(var3, var5) ? 0.0F : 1.0F, frameDt, 14.0F
            );
            this.drawSlider(this.fieldOfView.get(i), box2, this.floatValues[i], this.floatValues2[i], alpha);
        }

        float f2 = this.videoTop(box);
        float width = BOLD.getWidth("GAME SETTINGS", 8.5F);
        BOLD.draw("GAME SETTINGS", box.x() + 2.0F, f2 + 2.0F, 8.5F, MainMenuScreen.fade(1728053247, alpha));
        Draw.rect(box.x() + width + 12.0F, f2 + 6.0F, box.w() - width - 12.0F, 1.0F, MainMenuScreen.fade(352321535, alpha));
        int client = ColorUtil.client();

        for (int j = 0; j < this.video.size(); j++) {
            MainMenuScreen.Box box2 = this.videoOptionBox(box, j);
            this.floatValues3[j] = MainMenuScreen.approach(this.floatValues3[j], box2.contains(var3, var5) ? 1.0F : 0.0F, frameDt, 14.0F);
            this.drawVideoOption(this.video.get(j), box2, this.floatValues3[j], client, alpha);
        }
    }

    @Override
    public boolean clickBody(MainMenuScreen.Box box, double x, double y, boolean var6) {
        for (int i = 0; i < this.fieldOfView.size(); i++) {
            if (sliderBox(box, i).contains(x, y)) {
                this.intValue2 = i;
                this.dragSlider(box, i, x);
                return true;
            }
        }

        for (int j = 0; j < this.video.size(); j++) {
            if (this.videoOptionBox(box, j).contains(x, y)) {
                this.menu.pressSound();
                this.client.setScreen(this.video.get(j).screen().get());
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean dragBody(MainMenuScreen.Box box, double x, double var4) {
        if (this.intValue2 < 0) {
            return false;
        } else {
            this.dragSlider(box, this.intValue2, x);
            return true;
        }
    }

    @Override
    public String subtitle() {
        return "Quick tweaks and every game setting";
    }

    public QuickSettingsPage(MainMenuScreen menu) {
        super(menu, "Options");
    }

    @Override
    public void release() {
        if (this.intValue2 >= 0) {
            this.intValue2 = -1;
            this.client.options.write();
        }
    }

    private void drawSlider(QuickSettingsPage.Data_cj data, MainMenuScreen.Box box, float var3, float progress, float alpha) {
        int client = ColorUtil.client();
        Draw.rect(box.x(), box.y(), box.w(), box.h(), MainMenuScreen.fade(ColorUtil.interpolateColor(218103807, 352321535, progress), alpha), 12.0F);
        Draw.outline(box.x(), box.y(), box.w(), box.h(), 1.0F, MainMenuScreen.fade(ColorUtil.interpolateColor(352321535, 721420287, progress), alpha), 12.0F);
        String text = data.format().apply(data.value().getAsDouble());
        float width = MEDIUM.getWidth(text, 10.0F);
        float y = box.y() + 9.0F;
        MEDIUM.draw(MainMenuScreen.ellipsize(MEDIUM, data.label(), 10.5F, box.w() - width - 36.0F), box.x() + 12.0F, y, 10.5F, MainMenuScreen.fade(-1, alpha));
        MEDIUM.draw(text, box.x() + box.w() - 12.0F - width, y + 0.5F, 10.0F, MainMenuScreen.fade(ColorUtil.interpolateColor(-1711276033, client, progress), alpha));
        MainMenuScreen.Box box2 = sliderTrack(box);
        Draw.rect(box2.x(), box2.y(), box2.w(), box2.h(), MainMenuScreen.fade(587202559, alpha), 2.0F);
        Draw.rect(box2.x(), box2.y(), box2.w() * var3, box2.h(), MainMenuScreen.fade(client, alpha), 2.0F);
        float width2 = 9.0F + 2.0F * progress;
        float x = box2.x() + box2.w() * var3 - width2 / 2.0F;
        float y2 = box2.y() + box2.h() / 2.0F - width2 / 2.0F;
        if (progress > 0.01F) {
            Draw.glow(x, y2, width2, width2, MainMenuScreen.fade(ColorUtil.replAlpha(client, 0.45F), alpha * progress), width2 / 2.0F, 6.0F, 0.8F);
        }

        Draw.rect(x, y2, width2, width2, MainMenuScreen.fade(-1, alpha), width2 / 2.0F);
    }

    private Screen videoScreen() {
        return (Screen)(FabricLoader.getInstance().isModLoaded("sodium")
            ? new StyledVideoOptionsScreen(this.menu)
            : new VideoOptionsScreen(this.menu, this.client, this.client.options));
    }

    private static MainMenuScreen.Box sliderTrack(MainMenuScreen.Box box) {
        return new MainMenuScreen.Box(box.x() + 12.0F, box.y() + box.h() - 13.0F, box.w() - 24.0F, 4.0F);
    }

    private static int videoColumns(MainMenuScreen.Box box) {
        return box.w() >= 520.0F ? 3 : 2;
    }

    private Screen packScreen() {
        return new PackScreen(this.client.getResourcePackManager(), resourcePackManager -> {
            this.client.options.refreshResourcePacks(resourcePackManager);
            this.client.setScreen(this.menu);
        }, this.client.getResourcePackDir(), Text.translatable("resourcePack.title"));
    }

    private QuickSettingsPage.Data_cj soundSlider(String label, SoundCategory music) {
        return new QuickSettingsPage.Data_cj(
            label,
            0.0,
            1.0,
            () -> (Double)this.client.options.getSoundVolumeOption(music).getValue(),
            var2xx -> this.client.options.getSoundVolumeOption(music).setValue(var2xx),
            var0 -> var0 <= 0.0 ? "Off" : percentText(var0)
        );
    }

    private static int sliderColumns(MainMenuScreen.Box box) {
        return box.w() >= 340.0F ? 2 : 1;
    }

    private float videoTop(MainMenuScreen.Box box) {
        int i = sliderColumns(box);
        int j = (this.fieldOfView.size() + i - 1) / i;
        return box.y() + (float)j * 52.0F + 6.0F;
    }

    private void drawVideoOption(QuickSettingsPage.Data_ci data, MainMenuScreen.Box box, float progress, int color, float alpha) {
        if (progress > 0.01F) {
            Draw.glow(box.x(), box.y(), box.w(), box.h(), MainMenuScreen.fade(ColorUtil.replAlpha(color, 0.18F), alpha * progress), 12.0F, 10.0F, 0.8F);
        }

        Draw.rect(box.x(), box.y(), box.w(), box.h(), MainMenuScreen.fade(ColorUtil.interpolateColor(218103807, 452984831, progress), alpha), 12.0F);
        Draw.outline(
            box.x(),
            box.y(),
            box.w(),
            box.h(),
            1.0F,
            MainMenuScreen.fade(ColorUtil.interpolateColor(352321535, ColorUtil.replAlpha(color, 0.55F), progress), alpha),
            12.0F
        );
        float width = Math.min(28.0F, box.h() - 12.0F);
        float x = box.x() + 10.0F;
        float y = box.y() + (box.h() - width) / 2.0F;
        Draw.rect(x, y, width, width, MainMenuScreen.fade(ColorUtil.interpolateColor(318767103, ColorUtil.replAlpha(color, 0.22F), progress), alpha), width * 0.32F);
        float size = width * 0.58F;
        Unnamed_Dcx.draw(data.icon(), x + width / 2.0F, y + width / 2.0F, size, MainMenuScreen.fade(ColorUtil.interpolateColor(-637534209, color, progress), alpha));
        float x2 = x + width + 10.0F + progress * 2.0F;
        float width2 = box.x() + box.w() - 10.0F - x2;
        boolean flag = box.h() >= 44.0F;
        float height = flag ? 25.0F : MEDIUM.getHeight(11.5F);
        float y2 = box.y() + (box.h() - height) / 2.0F;
        MEDIUM.draw(MainMenuScreen.ellipsize(MEDIUM, data.title(), 11.5F, width2), x2, y2, 11.5F, MainMenuScreen.fade(-1, alpha));
        if (flag) {
            REGULAR.draw(MainMenuScreen.ellipsize(REGULAR, data.hint(), 9.0F, width2), x2, y2 + 15.0F, 9.0F, MainMenuScreen.fade(1728053247, alpha));
        }
    }

    private MainMenuScreen.Box videoOptionBox(MainMenuScreen.Box box, int var2) {
        int i = videoColumns(box);
        int j = (this.video.size() + i - 1) / i;
        float f = this.videoTop(box) + 22.0F;
        float f1 = box.y() + box.h() - f - (float)(j - 1) * 8.0F;
        float clamped = MathHelper.clamp(f1 / (float)j, 36.0F, 58.0F);
        float w = (box.w() - 8.0F * (float)(i - 1)) / (float)i;
        return new MainMenuScreen.Box(box.x() + (float)(var2 % i) * (w + 8.0F), f + (float)(var2 / i) * (clamped + 8.0F), w, clamped);
    }

    private static MainMenuScreen.Box sliderBox(MainMenuScreen.Box box, int var1) {
        int i = sliderColumns(box);
        float w = (box.w() - 8.0F * (float)(i - 1)) / (float)i;
        return new MainMenuScreen.Box(box.x() + (float)(var1 % i) * (w + 8.0F), box.y() + (float)(var1 / i) * 52.0F, w, 44.0F);
    }

    private static String percentText(double var0) {
        long i = Math.round(var0 * 100.0);
        return i + "%";
    }

    private void dragSlider(MainMenuScreen.Box box, int var2, double x) {
        QuickSettingsPage.Data_cj data = this.fieldOfView.get(var2);
        MainMenuScreen.Box box2 = sliderTrack(sliderBox(box, var2));
        double clamped = MathHelper.clamp((x - (double)box2.x()) / (double)box2.w(), 0.0, 1.0);
        this.floatValue2 = (float)clamped;
        data.apply().accept(data.min() + clamped * (data.max() - data.min()));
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

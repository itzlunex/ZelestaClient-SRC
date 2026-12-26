package zelesta.hud.module.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.module.setting.HudButtonSetting;
import zelesta.hud.module.setting.HudChecklistSetting;
import zelesta.hud.module.setting.HudColorSetting;
import zelesta.hud.module.setting.HudModeSetting;
import zelesta.hud.module.setting.HudNumberSetting;
import zelesta.hud.render.GlassMaterial;
import zelesta.hud.render.Gradient;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.Paint;
import zelesta.hud.render.font.Fonts;
import zelesta.topka.other.config.ConfigPaths;

@Environment(EnvType.CLIENT)
public final class ThemeModule extends HudModule {
    private boolean flag9;
    private final HudModeSetting<ThemeModule.Mode_bp> preset;
    private final HudNumberSetting hudNumberSetting3;
    private final HudNumberSetting hudNumberSetting4;
    private final HudColorSetting tint;
    private final HudModeSetting<ThemeModule.Mode_cz> label;
    private final HudNumberSetting hudNumberSetting5;
    private final HudNumberSetting hudNumberSetting6;
    private final HudNumberSetting hudNumberSetting7;
    private final HudNumberSetting hudNumberSetting8;
    private final HudNumberSetting hudNumberSetting9;
    private final HudNumberSetting hudNumberSetting10;
    private final HudNumberSetting hudNumberSetting11;
    private final HudNumberSetting hudNumberSetting12;
    private final HudNumberSetting hudNumberSetting13;
    private final HudNumberSetting hudNumberSetting14;
    private final HudNumberSetting hudNumberSetting15;
    private final HudColorSetting specularColor;
    private final HudNumberSetting hudNumberSetting16;
    private final HudNumberSetting hudNumberSetting17;
    private final HudNumberSetting hudNumberSetting18;
    private final HudNumberSetting hudNumberSetting19;
    private final HudBooleanSetting lightMouse;
    private final HudNumberSetting hudNumberSetting20;
    private final HudNumberSetting hudNumberSetting21;
    private final HudNumberSetting hudNumberSetting22;
    private final HudNumberSetting hudNumberSetting23;
    private final HudModeSetting<ThemeModule.Mode_dk> cornerStyle;
    private final HudNumberSetting cornerSmoothness;
    private final HudNumberSetting hudNumberSetting24;
    public static final Path FONTS_DIR = ConfigPaths.HUD.resolve("fonts");
    private static List<Path> list9 = List.of();
    private static long lastTime17;
    private final HudModeSetting<Fonts.Mode_ab> textFont;
    private final HudModeSetting<Fonts.Mode_ab> titleFont;
    private final HudChecklistSetting fontFile;
    private final HudButtonSetting openFonts;

    public ThemeModule() {
        super("theme", Category.INTERFACE, true);
        this.section("glass", 57524);
        this.preset = this.add(new HudModeSetting<>("preset", ThemeModule.Mode_bp.DARK)).onChange(this::onMaterialPresetChanged);
        this.hudNumberSetting3 = this.addMaterialSetting("blur", 80.0, 0.0, 100.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting4 = this.addMaterialSetting("blur_spread", 1.6, 0.5, 4.0, 0.1, "");
        this.tint = this.add(new HudColorSetting("tint", -2146562542, true)).onChange(this::onMaterialSettingChanged);
        this.label = this.add(new HudModeSetting<>("label", ThemeModule.Mode_cz.AUTO)).onChange(this::onMaterialSettingChanged);
        this.hudNumberSetting5 = this.addMaterialSetting("refraction", 6.0, -30.0, 30.0, 0.5, "zelesta.unit.pixels");
        this.hudNumberSetting6 = this.addMaterialSetting("bevel", 10.0, 1.0, 40.0, 0.5, "zelesta.unit.pixels");
        this.hudNumberSetting7 = this.addMaterialSetting("curve", 2.0, 0.5, 6.0, 0.1, "");
        this.hudNumberSetting8 = this.addMaterialSetting("magnify", 100.0, 50.0, 200.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting9 = this.addMaterialSetting("dispersion", 20.0, 0.0, 100.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting10 = this.addMaterialSetting("depth", 8.0, 0.0, 40.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting11 = this.addMaterialSetting("wobble", 0.0, 0.0, 12.0, 0.1, "zelesta.unit.pixels");
        this.hudNumberSetting12 = this.addMaterialSetting("wobble_scale", 1.0, 0.2, 5.0, 0.1, "");
        this.hudNumberSetting13 = this.addMaterialSetting("wobble_speed", 1.0, 0.0, 5.0, 0.1, "");
        this.section("light", 57720);
        this.hudNumberSetting14 = this.addMaterialSetting("specular", 35.0, 0.0, 200.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting15 = this.addMaterialSetting("sharpness", 5.0, 1.0, 20.0, 0.5, "");
        this.specularColor = this.add(new HudColorSetting("specular_color", -1, false)).onChange(this::onMaterialSettingChanged);
        this.hudNumberSetting16 = this.addMaterialSetting("rim", 22.0, 0.0, 100.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting17 = this.addMaterialSetting("rim_width", 1.5, 0.0, 6.0, 0.1, "zelesta.unit.pixels");
        this.hudNumberSetting18 = this.addMaterialSetting("fresnel", 0.0, 0.0, 100.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting19 = this.addMaterialSetting("light_angle", 238.0, 0.0, 360.0, 1.0, "zelesta.unit.degrees");
        this.lightMouse = this.add(new HudBooleanSetting("light_mouse", false)).onChange(this::onMaterialSettingChanged);
        this.section("correction", 58780);
        this.hudNumberSetting20 = this.addMaterialSetting("saturation", 125.0, 0.0, 250.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting21 = this.addMaterialSetting("brightness", 0.0, -50.0, 50.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting22 = this.addMaterialSetting("contrast", 100.0, 50.0, 200.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting23 = this.addMaterialSetting("grain", 0.0, 0.0, 20.0, 0.5, "zelesta.unit.percent");
        this.section("shape", 58633);
        this.cornerStyle = this.add(new HudModeSetting<>("corner_style", ThemeModule.Mode_dk.SQUIRCLE)).onChange(this::onMaterialSettingChanged);
        this.cornerSmoothness = this.add(new HudNumberSetting("corner_smoothness", 2.6, 2.0, 10.0, 0.1, ""))
            .visibleWhen(() -> this.cornerStyle.get() == ThemeModule.Mode_dk.SQUIRCLE)
            .onChange(this::onMaterialSettingChanged);
        this.hudNumberSetting24 = this.addMaterialSetting("corner_scale", 100.0, 0.0, 250.0, 1.0, "zelesta.unit.percent");
        this.section("font", 57752);
        this.textFont = this.add(new HudModeSetting<>("text_font", Fonts.Mode_ab.INTER)).onChange(this::onMaterialSettingChanged);
        this.titleFont = this.add(new HudModeSetting<>("title_font", Fonts.Mode_ab.INTER)).onChange(this::onMaterialSettingChanged);
        this.fontFile = this.add(new HudChecklistSetting("font_file", ThemeModule::listFontFiles)).visibleWhen(this::usesCustomFont).onChange(this::onMaterialSettingChanged);
        this.openFonts = this.add(new HudButtonSetting("open_fonts", 57927, ThemeModule::openFontsFolder)).visibleWhen(this::usesCustomFont);
    }

    @Override
    public int icon() {
        return 57821;
    }

    public void applyAnimated() {
        this.applyMaterial(true);
    }

    @Override
    public boolean isAlwaysOn() {
        return true;
    }

    private void onMaterialPresetChanged() {
        if (!this.flag9) {
            GlassMaterial glassMaterial = switch ((ThemeModule.Mode_bp)this.preset.get()) {
                case UNSET -> GlassMaterial.clear();
                case LIGHT -> GlassMaterial.light();
                case DARK -> GlassMaterial.dark();
            };
            this.flag9 = true;

            try {
                this.hudNumberSetting3.setter(Double.valueOf((double)glassMaterial.blur * 100.0));
                this.hudNumberSetting5.setter(Double.valueOf((double)glassMaterial.refraction));
                this.hudNumberSetting6.setter(Double.valueOf((double)glassMaterial.bevel));
                this.hudNumberSetting7.setter(Double.valueOf((double)glassMaterial.curve));
                this.hudNumberSetting8.setter(Double.valueOf((double)glassMaterial.magnify * 100.0));
                this.hudNumberSetting9.setter(Double.valueOf((double)glassMaterial.dispersion * 100.0));
                this.hudNumberSetting14.setter(Double.valueOf((double)glassMaterial.specular * 100.0));
                this.hudNumberSetting15.setter(Double.valueOf((double)glassMaterial.sharpness));
                this.specularColor.setter(Integer.valueOf(glassMaterial.specularColor));
                this.hudNumberSetting16.setter(Double.valueOf((double)glassMaterial.rim * 100.0));
                this.hudNumberSetting17.setter(Double.valueOf((double)glassMaterial.rimWidth));
                this.hudNumberSetting18.setter(Double.valueOf((double)glassMaterial.fresnel * 100.0));
                this.hudNumberSetting20.setter(Double.valueOf((double)glassMaterial.saturation * 100.0));
                this.hudNumberSetting21.setter(Double.valueOf((double)glassMaterial.fs * 100.0));
                this.hudNumberSetting22.setter(Double.valueOf((double)glassMaterial.contrast * 100.0));
                this.hudNumberSetting23.setter(Double.valueOf((double)glassMaterial.grain * 100.0));
                this.hudNumberSetting11.setter(Double.valueOf((double)glassMaterial.wobble));
                this.hudNumberSetting10.setter(Double.valueOf((double)glassMaterial.depth * 100.0));
                this.tint.setter(Integer.valueOf(glassMaterial.tint.getColor(0)));
                this.label.setter(ThemeModule.Mode_cz.AUTO);
            } finally {
                this.flag9 = false;
            }

            this.applyMaterial(true);
        }
    }

    private void onMaterialSettingChanged() {
        if (!this.flag9) {
            this.applyMaterial(false);
        }
    }

    private boolean usesCustomFont() {
        return this.textFont.get() == Fonts.Mode_ab.CUSTOM || this.titleFont.get() == Fonts.Mode_ab.CUSTOM;
    }

    private static void openFontsFolder() {
        try {
            Files.createDirectories(FONTS_DIR);
        } catch (IOException ioException) {
        }

        Util.getOperatingSystem().open(FONTS_DIR);
    }

    private void applyMaterial(boolean var1) {
        GlassMaterial dark = new GlassMaterial();
        dark.blur = this.hudNumberSetting3.floatValue() / 100.0F;
        dark.refraction = this.hudNumberSetting5.floatValue();
        dark.bevel = this.hudNumberSetting6.floatValue();
        dark.curve = this.hudNumberSetting7.floatValue();
        dark.magnify = this.hudNumberSetting8.floatValue() / 100.0F;
        dark.dispersion = this.hudNumberSetting9.floatValue() / 100.0F;
        dark.specular = this.hudNumberSetting14.floatValue() / 100.0F;
        dark.sharpness = this.hudNumberSetting15.floatValue();
        dark.specularColor = this.specularColor.get();
        dark.rim = this.hudNumberSetting16.floatValue() / 100.0F;
        dark.rimWidth = this.hudNumberSetting17.floatValue();
        dark.fresnel = this.hudNumberSetting18.floatValue() / 100.0F;
        dark.saturation = this.hudNumberSetting20.floatValue() / 100.0F;
        dark.fs = this.hudNumberSetting21.floatValue() / 100.0F;
        dark.contrast = this.hudNumberSetting22.floatValue() / 100.0F;
        dark.grain = this.hudNumberSetting23.floatValue() / 100.0F;
        dark.wobble = this.hudNumberSetting11.floatValue();
        dark.wobbleScale = this.hudNumberSetting12.floatValue();
        dark.wobbleSpeed = this.hudNumberSetting13.floatValue();
        dark.depth = this.hudNumberSetting10.floatValue() / 100.0F;
        dark.tint = Gradient.solid(this.tint.get());
        dark.getName = this.resolveLabelColor();
        dark.lightFollowsMouse = this.lightMouse.isOn();
        Paint.setGlass(dark, var1);
        Paint.lightAngle = this.hudNumberSetting19.floatValue();
        Paint.blurSpread = this.hudNumberSetting4.floatValue();

        Paint.cornerShape = switch ((ThemeModule.Mode_dk)this.cornerStyle.get()) {
            case ROUND, SHARP -> 2.0F;
            case SQUIRCLE -> this.cornerSmoothness.floatValue();
            case BEVEL -> 1.0F;
            case SCOOP -> -1.0F;
        };
        Paint.cornerScale = this.cornerStyle.get() == ThemeModule.Mode_dk.SHARP ? 0.0F : this.hudNumberSetting24.floatValue() / 100.0F;
        Fonts.configure(this.textFont.get(), this.titleFont.get(), this.usesCustomFont() ? this.fontFile.isChecked() : null);
    }

    private HudNumberSetting addMaterialSetting(String name, double defaultValue, double min, double max, double step, String unit) {
        return this.add(new HudNumberSetting(name, defaultValue, min, max, step, unit)).onChange(this::onMaterialSettingChanged);
    }

    private static List<Path> listFontFiles() {
        long now = System.currentTimeMillis();
        if (now - lastTime17 < 2000L) {
            return list9;
        } else {
            lastTime17 = now;

            try {
                Files.createDirectories(FONTS_DIR);

                try (Stream<Path> stream = Files.list(FONTS_DIR)) {
                    list9 = stream.filter(path -> {
                        String fileName = path.getFileName().toString().toLowerCase(Locale.ROOT);
                        return fileName.endsWith(".ttf") || fileName.endsWith(".otf");
                    }).sorted(Comparator.reverseOrder()).toList();
                }
            } catch (IOException ioException) {
                list9 = List.of();
            }

            return list9;
        }
    }

    private int resolveLabelColor() {
        return switch ((ThemeModule.Mode_cz)this.label.get()) {
            case AUTO -> {
                int tint = this.tint.get();
                float f = (float)HudColors.getAlpha(tint) / 255.0F;
                float f1 = ((float)HudColors.getRed(tint) * 0.2126F + (float)HudColors.getGreen(tint) * 0.7152F + (float)HudColors.getBlue(tint) * 0.0722F) / 255.0F;
                yield f1 * f + 0.22F * (1.0F - f) > 0.5F ? -14935010 : -1;
            }
            case LIGHT -> -1;
            case DARK -> -14935010;
        };
    }

    @Override
    public void onConfigLoaded() {
        this.applyMaterial(false);
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_bp {
        UNSET,
        LIGHT,
        DARK;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_cz {
        AUTO,
        LIGHT,
        DARK;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_dk {
        ROUND,
        SQUIRCLE,
        BEVEL,
        SCOOP,
        SHARP;
    }
}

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
    private boolean flag;
    private final HudModeSetting<ThemeModule.Mode_bp> preset;
    private final HudNumberSetting hudNumberSetting;
    private final HudNumberSetting hudNumberSetting2;
    private final HudColorSetting tint;
    private final HudModeSetting<ThemeModule.Mode_cz> label;
    private final HudNumberSetting hudNumberSetting3;
    private final HudNumberSetting hudNumberSetting4;
    private final HudNumberSetting hudNumberSetting5;
    private final HudNumberSetting hudNumberSetting6;
    private final HudNumberSetting hudNumberSetting7;
    private final HudNumberSetting hudNumberSetting8;
    private final HudNumberSetting hudNumberSetting9;
    private final HudNumberSetting hudNumberSetting10;
    private final HudNumberSetting hudNumberSetting11;
    private final HudNumberSetting hudNumberSetting12;
    private final HudNumberSetting hudNumberSetting13;
    private final HudColorSetting specularColor;
    private final HudNumberSetting hudNumberSetting14;
    private final HudNumberSetting hudNumberSetting15;
    private final HudNumberSetting hudNumberSetting16;
    private final HudNumberSetting hudNumberSetting17;
    private final HudBooleanSetting lightMouse;
    private final HudNumberSetting hudNumberSetting18;
    private final HudNumberSetting hudNumberSetting19;
    private final HudNumberSetting hudNumberSetting20;
    private final HudNumberSetting hudNumberSetting21;
    private final HudModeSetting<ThemeModule.Mode_dk> cornerStyle;
    private final HudNumberSetting cornerSmoothness;
    private final HudNumberSetting hudNumberSetting22;
    public static final Path FONTS_DIR = ConfigPaths.HUD.resolve("fonts");
    private static List<Path> list = List.of();
    private static long longValue;
    private final HudModeSetting<Fonts.Mode_ab> textFont;
    private final HudModeSetting<Fonts.Mode_ab> titleFont;
    private final HudChecklistSetting fontFile;
    private final HudButtonSetting openFonts;

    public ThemeModule() {
        super("theme", Category.INTERFACE, true);
        this.section("glass", 57524);
        this.preset = this.add(new HudModeSetting<>("preset", ThemeModule.Mode_bp.DARK)).onChange(this::priv_ov);
        this.hudNumberSetting = this.priv_xv("blur", 80.0, 0.0, 100.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting2 = this.priv_xv("blur_spread", 1.6, 0.5, 4.0, 0.1, "");
        this.tint = this.add(new HudColorSetting("tint", -2146562542, true)).onChange(this::priv_ev);
        this.label = this.add(new HudModeSetting<>("label", ThemeModule.Mode_cz.AUTO)).onChange(this::priv_ev);
        this.hudNumberSetting3 = this.priv_xv("refraction", 6.0, -30.0, 30.0, 0.5, "zelesta.unit.pixels");
        this.hudNumberSetting4 = this.priv_xv("bevel", 10.0, 1.0, 40.0, 0.5, "zelesta.unit.pixels");
        this.hudNumberSetting5 = this.priv_xv("curve", 2.0, 0.5, 6.0, 0.1, "");
        this.hudNumberSetting6 = this.priv_xv("magnify", 100.0, 50.0, 200.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting7 = this.priv_xv("dispersion", 20.0, 0.0, 100.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting8 = this.priv_xv("depth", 8.0, 0.0, 40.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting9 = this.priv_xv("wobble", 0.0, 0.0, 12.0, 0.1, "zelesta.unit.pixels");
        this.hudNumberSetting10 = this.priv_xv("wobble_scale", 1.0, 0.2, 5.0, 0.1, "");
        this.hudNumberSetting11 = this.priv_xv("wobble_speed", 1.0, 0.0, 5.0, 0.1, "");
        this.section("light", 57720);
        this.hudNumberSetting12 = this.priv_xv("specular", 35.0, 0.0, 200.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting13 = this.priv_xv("sharpness", 5.0, 1.0, 20.0, 0.5, "");
        this.specularColor = this.add(new HudColorSetting("specular_color", -1, false)).onChange(this::priv_ev);
        this.hudNumberSetting14 = this.priv_xv("rim", 22.0, 0.0, 100.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting15 = this.priv_xv("rim_width", 1.5, 0.0, 6.0, 0.1, "zelesta.unit.pixels");
        this.hudNumberSetting16 = this.priv_xv("fresnel", 0.0, 0.0, 100.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting17 = this.priv_xv("light_angle", 238.0, 0.0, 360.0, 1.0, "zelesta.unit.degrees");
        this.lightMouse = this.add(new HudBooleanSetting("light_mouse", false)).onChange(this::priv_ev);
        this.section("correction", 58780);
        this.hudNumberSetting18 = this.priv_xv("saturation", 125.0, 0.0, 250.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting19 = this.priv_xv("brightness", 0.0, -50.0, 50.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting20 = this.priv_xv("contrast", 100.0, 50.0, 200.0, 1.0, "zelesta.unit.percent");
        this.hudNumberSetting21 = this.priv_xv("grain", 0.0, 0.0, 20.0, 0.5, "zelesta.unit.percent");
        this.section("shape", 58633);
        this.cornerStyle = this.add(new HudModeSetting<>("corner_style", ThemeModule.Mode_dk.SQUIRCLE)).onChange(this::priv_ev);
        this.cornerSmoothness = this.add(new HudNumberSetting("corner_smoothness", 2.6, 2.0, 10.0, 0.1, ""))
            .visibleWhen(() -> this.cornerStyle.get() == ThemeModule.Mode_dk.SQUIRCLE)
            .onChange(this::priv_ev);
        this.hudNumberSetting22 = this.priv_xv("corner_scale", 100.0, 0.0, 250.0, 1.0, "zelesta.unit.percent");
        this.section("font", 57752);
        this.textFont = this.add(new HudModeSetting<>("text_font", Fonts.Mode_ab.INTER)).onChange(this::priv_ev);
        this.titleFont = this.add(new HudModeSetting<>("title_font", Fonts.Mode_ab.INTER)).onChange(this::priv_ev);
        this.fontFile = this.add(new HudChecklistSetting("font_file", ThemeModule::priv_uv)).visibleWhen(this::priv_iv).onChange(this::priv_ev);
        this.openFonts = this.add(new HudButtonSetting("open_fonts", 57927, ThemeModule::priv_vv)).visibleWhen(this::priv_iv);
    }

    @Override
    public int icon() {
        return 57821;
    }

    public void applyAnimated() {
        this.priv_gv(true);
    }

    @Override
    public boolean isAlwaysOn() {
        return true;
    }

    private void priv_ov() {
        if (!this.flag) {
            GlassMaterial glassmaterial = switch ((ThemeModule.Mode_bp)this.preset.get()) {
                case UNSET -> GlassMaterial.clear();
                case LIGHT -> GlassMaterial.light();
                case DARK -> GlassMaterial.dark();
            };
            this.flag = true;

            try {
                this.hudNumberSetting.setter(Double.valueOf((double)glassmaterial.blur * 100.0));
                this.hudNumberSetting3.setter(Double.valueOf((double)glassmaterial.refraction));
                this.hudNumberSetting4.setter(Double.valueOf((double)glassmaterial.bevel));
                this.hudNumberSetting5.setter(Double.valueOf((double)glassmaterial.curve));
                this.hudNumberSetting6.setter(Double.valueOf((double)glassmaterial.magnify * 100.0));
                this.hudNumberSetting7.setter(Double.valueOf((double)glassmaterial.dispersion * 100.0));
                this.hudNumberSetting12.setter(Double.valueOf((double)glassmaterial.specular * 100.0));
                this.hudNumberSetting13.setter(Double.valueOf((double)glassmaterial.sharpness));
                this.specularColor.setter(Integer.valueOf(glassmaterial.specularColor));
                this.hudNumberSetting14.setter(Double.valueOf((double)glassmaterial.rim * 100.0));
                this.hudNumberSetting15.setter(Double.valueOf((double)glassmaterial.rimWidth));
                this.hudNumberSetting16.setter(Double.valueOf((double)glassmaterial.fresnel * 100.0));
                this.hudNumberSetting18.setter(Double.valueOf((double)glassmaterial.saturation * 100.0));
                this.hudNumberSetting19.setter(Double.valueOf((double)glassmaterial.fs * 100.0));
                this.hudNumberSetting20.setter(Double.valueOf((double)glassmaterial.contrast * 100.0));
                this.hudNumberSetting21.setter(Double.valueOf((double)glassmaterial.grain * 100.0));
                this.hudNumberSetting9.setter(Double.valueOf((double)glassmaterial.wobble));
                this.hudNumberSetting8.setter(Double.valueOf((double)glassmaterial.depth * 100.0));
                this.tint.setter(Integer.valueOf(glassmaterial.tint.getColor(0)));
                this.label.setter(ThemeModule.Mode_cz.AUTO);
            } finally {
                this.flag = false;
            }

            this.priv_gv(true);
        }
    }

    private void priv_ev() {
        if (!this.flag) {
            this.priv_gv(false);
        }
    }

    private boolean priv_iv() {
        return this.textFont.get() == Fonts.Mode_ab.CUSTOM || this.titleFont.get() == Fonts.Mode_ab.CUSTOM;
    }

    private static void priv_vv() {
        try {
            Files.createDirectories(FONTS_DIR);
        } catch (IOException var1) {
        }

        Util.getOperatingSystem().open(FONTS_DIR);
    }

    private void priv_gv(boolean var1) {
        GlassMaterial glassmaterial = new GlassMaterial();
        glassmaterial.blur = this.hudNumberSetting.floatValue() / 100.0F;
        glassmaterial.refraction = this.hudNumberSetting3.floatValue();
        glassmaterial.bevel = this.hudNumberSetting4.floatValue();
        glassmaterial.curve = this.hudNumberSetting5.floatValue();
        glassmaterial.magnify = this.hudNumberSetting6.floatValue() / 100.0F;
        glassmaterial.dispersion = this.hudNumberSetting7.floatValue() / 100.0F;
        glassmaterial.specular = this.hudNumberSetting12.floatValue() / 100.0F;
        glassmaterial.sharpness = this.hudNumberSetting13.floatValue();
        glassmaterial.specularColor = this.specularColor.get();
        glassmaterial.rim = this.hudNumberSetting14.floatValue() / 100.0F;
        glassmaterial.rimWidth = this.hudNumberSetting15.floatValue();
        glassmaterial.fresnel = this.hudNumberSetting16.floatValue() / 100.0F;
        glassmaterial.saturation = this.hudNumberSetting18.floatValue() / 100.0F;
        glassmaterial.fs = this.hudNumberSetting19.floatValue() / 100.0F;
        glassmaterial.contrast = this.hudNumberSetting20.floatValue() / 100.0F;
        glassmaterial.grain = this.hudNumberSetting21.floatValue() / 100.0F;
        glassmaterial.wobble = this.hudNumberSetting9.floatValue();
        glassmaterial.wobbleScale = this.hudNumberSetting10.floatValue();
        glassmaterial.wobbleSpeed = this.hudNumberSetting11.floatValue();
        glassmaterial.depth = this.hudNumberSetting8.floatValue() / 100.0F;
        glassmaterial.tint = Gradient.solid(this.tint.get());
        glassmaterial.getName = this.priv_fv();
        glassmaterial.lightFollowsMouse = this.lightMouse.isOn();
        Paint.setGlass(glassmaterial, var1);
        Paint.lightAngle = this.hudNumberSetting17.floatValue();
        Paint.blurSpread = this.hudNumberSetting2.floatValue();

        Paint.cornerShape = switch ((ThemeModule.Mode_dk)this.cornerStyle.get()) {
            case ROUND, SHARP -> 2.0F;
            case SQUIRCLE -> this.cornerSmoothness.floatValue();
            case BEVEL -> 1.0F;
            case SCOOP -> -1.0F;
        };
        Paint.cornerScale = this.cornerStyle.get() == ThemeModule.Mode_dk.SHARP ? 0.0F : this.hudNumberSetting22.floatValue() / 100.0F;
        Fonts.configure(this.textFont.get(), this.titleFont.get(), this.priv_iv() ? this.fontFile.isChecked() : null);
    }

    private HudNumberSetting priv_xv(String var1, double var2, double var4, double var6, double var8, String var10) {
        return this.add(new HudNumberSetting(var1, var2, var4, var6, var8, var10)).onChange(this::priv_ev);
    }

    private static List<Path> priv_uv() {
        long i = System.currentTimeMillis();
        if (i - longValue < 2000L) {
            return list;
        } else {
            longValue = i;

            try {
                Files.createDirectories(FONTS_DIR);

                try (Stream<Path> stream = Files.list(FONTS_DIR)) {
                    list = stream.filter(var0x -> {
                        String s = var0x.getFileName().toString().toLowerCase(Locale.ROOT);
                        return s.endsWith(".ttf") || s.endsWith(".otf");
                    }).sorted(Comparator.reverseOrder()).toList();
                }
            } catch (IOException var7) {
                list = List.of();
            }

            return list;
        }
    }

    private int priv_fv() {
        return switch ((ThemeModule.Mode_cz)this.label.get()) {
            case AUTO -> {
                int i = this.tint.get();
                float f = (float)HudColors.getAlpha(i) / 255.0F;
                float f1 = ((float)HudColors.getRed(i) * 0.2126F + (float)HudColors.getGreen(i) * 0.7152F + (float)HudColors.getBlue(i) * 0.0722F) / 255.0F;
                yield f1 * f + 0.22F * (1.0F - f) > 0.5F ? -14935010 : -1;
            }
            case LIGHT -> -1;
            case DARK -> -14935010;
        };
    }

    @Override
    public void onConfigLoaded() {
        this.priv_gv(false);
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

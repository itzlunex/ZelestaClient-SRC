package zelesta.topka.features.module.impl.render;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.ShaderSkyRenderer;

@ModuleInfo(
    name = "Shader Sky",
    category = Category.RENDER,
    desc = "Animated shader sky"
)
@Environment(EnvType.CLIENT)
public class ShaderSky extends Module {
    private static final Set<String> SET_2 = Set.of("Aurora", "Northern Lights", "Thunderstorm", "Sun Corona", "Halloween");
    private static final Set<String> SET_3 = Set.of(
        "Aurora", "Northern Lights", "Misty Night", "Milky Way", "Starfall", "Deep Space", "Star Vortex", "Saturn Rings", "Twilight Clouds", "Halloween"
    );
    private static ShaderSky instance;
    public ModeSetting mode = new ModeSetting(
        this,
        "Mode",
        "Aurora",
        "Northern Lights",
        "Starry Sky",
        "Misty Night",
        "Milky Way",
        "Starfall",
        "Deep Space",
        "Nebula",
        "Galaxy",
        "Star Vortex",
        "Black Hole",
        "Saturn Rings",
        "Clouds",
        "Twilight Clouds",
        "Thunderstorm",
        "Sun Corona",
        "Light Pillars",
        "Neon Waves",
        "Contour Lines",
        "Caustics",
        "Neon Cells",
        "Matrix",
        "Embers",
        "Halloween",
        "Sunset",
        "Plasma",
        "Voronoi",
        "Ocean Water"
    );
    public NumberSetting intensity = new NumberSetting(this, "Strength", 1.0F, 0.1F, 1.0F, 0.05F);
    public NumberSetting speed = new NumberSetting(this, "Speed", 1.0F, 0.1F, 3.0F, 0.1F);
    public NumberSetting scale = new NumberSetting(this, "Scale", 1.1F, 0.45F, 3.0F, 0.05F).setVisible(() -> !SET_2.contains(this.mode.getValue()));
    public NumberSetting stars = new NumberSetting(this, "Stars", 0.75F, 0.0F, 1.0F, 0.05F).setVisible(() -> SET_3.contains(this.mode.getValue()));
    public ModeSetting typeColor = new ModeSetting(this, "Color Mode", "Theme", "Rainbow", "Custom");
    public NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.typeColor.is("Rainbow"));
    public ColorSetting color1 = new ColorSetting(this, "Color 1", -8788225).setVisible(() -> this.typeColor.is("Custom"));
    public ColorSetting color2 = new ColorSetting(this, "Color 2", -34074).setVisible(() -> this.typeColor.is("Custom"));
    public BooleanSetting vanillaSky = new BooleanSetting(this, "Vanilla sky", false);
    public NumberSetting starDensity = new NumberSetting(this, "Star density", 1.0F, 0.25F, 2.0F, 0.05F).setVisible(() -> this.mode.is("Starry Sky"));
    public NumberSetting starBrightness = new NumberSetting(this, "Star brightness", 1.0F, 0.2F, 2.5F, 0.1F).setVisible(() -> this.mode.is("Starry Sky"));
    public NumberSetting milkyWay = new NumberSetting(this, "Milky Way", 0.65F, 0.0F, 1.5F, 0.05F).setVisible(() -> this.mode.is("Starry Sky"));
    public ModeSetting starryMoon = new ModeSetting(this, "Moon", "On", "Off").setVisible(() -> this.mode.is("Starry Sky"));
    public ColorSetting starColor = new ColorSetting(this, "Star color", -1).setVisible(() -> this.mode.is("Starry Sky"));

    public static int geteColor2() {
        ShaderSky shaderSky = getInstance();
        String typeColor = shaderSky.typeColor.getValue();

        return switch (typeColor) {
            case "Rainbow" -> ColorUtil.multDark(ColorUtil.getGlobalRainbow(shaderSky.rainbowSpeed.getValue()), 0.25F);
            case "Custom" -> shaderSky.color2.getValue();
            default -> ColorUtil.multDark(ColorUtil.getClientColor1(1), 0.25F);
        };
    }

    public static int geteColor1() {
        ShaderSky shaderSky = getInstance();
        String typeColor = shaderSky.typeColor.getValue();

        return switch (typeColor) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(shaderSky.rainbowSpeed.getValue());
            case "Custom" -> shaderSky.color1.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    public ShaderSky() {
        instance = this;
    }

    public static ShaderSky getInstance() {
        return instance;
    }

    public ModeSetting getMode() {
        return this.mode;
    }

    public NumberSetting getIntensity() {
        return this.intensity;
    }

    public BooleanSetting getVanillaSky() {
        return this.vanillaSky;
    }

    public ModeSetting getTypeColor() {
        return this.typeColor;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        if (this.isEnabled()) {
            ShaderSkyRenderer shaderSkyRenderer = ShaderSkyRenderer.getInstance();
            shaderSkyRenderer.invalidate();
            shaderSkyRenderer.setEnabled(true);
        }
    }

    public ColorSetting getColor2() {
        return this.color2;
    }

    public static boolean replacesVanilla() {
        return instance != null && instance.isEnabled() && !instance.vanillaSky.getValue();
    }

    public ColorSetting getColor1() {
        return this.color1;
    }

    public NumberSetting getSpeed() {
        return this.speed;
    }

    @Override
    public void onDisable() {
        ShaderSkyRenderer.getInstance().setEnabled(false);
    }

    @Override
    public void onEnable() {
        ShaderSkyRenderer shaderSkyRenderer = ShaderSkyRenderer.getInstance();
        shaderSkyRenderer.invalidate();
        shaderSkyRenderer.setEnabled(true);
    }

    public NumberSetting getScale() {
        return this.scale;
    }

    public NumberSetting getStars() {
        return this.stars;
    }
}

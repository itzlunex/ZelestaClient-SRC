package zelesta.topka.other.utils.render.shader;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Shaders that are read straight from the jar, so they work before the game has loaded its resources
 * and resource packs cannot replace them. Paths are relative to assets/client/shaders/.
 */
@Environment(EnvType.CLIENT)
public final class EmbeddedShaders {
    public static final Set<String> PATHS = Set.of(
        "core/arc_fragment.fsh",
        "core/arc_outline_fragment.fsh",
        "core/arc_outline_vertex.vsh",
        "core/arc_vertex.vsh",
        "core/blur.fsh",
        "core/blur.vsh",
        "core/burn_composite.fsh",
        "core/burn_composite.vsh",
        "core/burn_glow.fsh",
        "core/burn_glow.vsh",
        "core/burn_trail.fsh",
        "core/burn_trail.vsh",
        "core/circle_progress.fsh",
        "core/circle_progress.vsh",
        "core/clickgui_dots.fsh",
        "core/clickgui_dots.vsh",
        "core/glass_composite.fsh",
        "core/glass_composite.vsh",
        "core/glass_outline.vsh",
        "core/glass_outline_combine.fsh",
        "core/glass_outline_down.fsh",
        "core/glass_outline_up.fsh",
        "core/glow_outline.fsh",
        "core/glow_outline.vsh",
        "core/grayscale.fsh",
        "core/grayscale.vsh",
        "core/image.fsh",
        "core/image.vsh",
        "core/kawase_down.fsh",
        "core/kawase_down.vsh",
        "core/kawase_up.fsh",
        "core/kawase_up.vsh",
        "core/liquid_glass.fsh",
        "core/liquid_glass.vsh",
        "core/main_menu_grid.fsh",
        "core/main_menu_grid.vsh",
        "core/mask_diff.fsh",
        "core/mask_diff.vsh",
        "core/menu_rays.fsh",
        "core/menu_rays.vsh",
        "core/mirage_glass.fsh",
        "core/mirage_glass.vsh",
        "core/msdf.fsh",
        "core/msdf.vsh",
        "core/outline.fsh",
        "core/outline.vsh",
        "core/rect.fsh",
        "core/rect.vsh",
        "core/scanlines.fsh",
        "core/scanlines.vsh",
        "core/scanworld_composite.fsh",
        "core/scanworld_composite.vsh",
        "core/shader_esp_combine.fsh",
        "core/shader_esp_down.fsh",
        "core/shader_esp_glow.vsh",
        "core/shader_esp_mask.fsh",
        "core/shader_esp_mask.vsh",
        "core/shader_esp_outline.vsh",
        "core/shader_esp_outline_combine.fsh",
        "core/shader_esp_outline_down.fsh",
        "core/shader_esp_outline_mask.fsh",
        "core/shader_esp_outline_up.fsh",
        "core/shader_esp_up.fsh",
        "core/shader_sky.fsh",
        "core/shader_sky.vsh",
        "core/shader_sky_aurora.fsh",
        "core/shader_sky_blur.fsh",
        "core/shader_sky_boxes.fsh",
        "core/shader_sky_celestial.fsh",
        "core/shader_sky_celestial.vsh",
        "core/shader_sky_fractal.fsh",
        "core/shader_sky_fullscreen.vsh",
        "core/texture.fsh",
        "core/texture.vsh",
        "hand_effects_fragment.fsh",
        "hand_effects_vertex.vsh"
    );

    private EmbeddedShaders() {
    }
}

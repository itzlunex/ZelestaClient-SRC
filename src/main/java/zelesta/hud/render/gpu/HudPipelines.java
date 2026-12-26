package zelesta.hud.render.gpu;

import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexFormats;
import zelesta.topka.other.utils.render.KawaseBlur;

@Environment(EnvType.CLIENT)
public final class HudPipelines {
    private static final DrawMode DRAW_MODE = DrawMode.QUADS;
    private static final KawaseBlur SURFACE = KawaseBlur.create("surface", VertexFormats.POSITION_TEXTURE_COLOR, DRAW_MODE);
    private static final KawaseBlur LIQUID_GLASS = KawaseBlur.create("liquid_glass", VertexFormats.POSITION_TEXTURE_COLOR, DRAW_MODE);
    private static final KawaseBlur TEXT = KawaseBlur.create("sdf_text", VertexFormats.POSITION_TEXTURE_COLOR, DRAW_MODE);
    private static final KawaseBlur KAWASE_DOWN = KawaseBlur.create("kawase_down", VertexFormats.POSITION, DRAW_MODE);
    private static final KawaseBlur KAWASE_UP = KawaseBlur.create("kawase_up", VertexFormats.POSITION, DRAW_MODE);
    private static final KawaseBlur ROUNDED_IMAGE = KawaseBlur.create("rounded_image", VertexFormats.POSITION_TEXTURE_COLOR, DRAW_MODE);

    private HudPipelines() {
    }

    public static void register() {
    }

    public static KawaseBlur text() {
        return TEXT;
    }

    public static KawaseBlur liquidGlass() {
        return LIQUID_GLASS;
    }

    public static KawaseBlur roundedImage() {
        return ROUNDED_IMAGE;
    }

    public static KawaseBlur kawaseUp() {
        return KAWASE_UP;
    }

    public static KawaseBlur kawaseDown() {
        return KAWASE_DOWN;
    }

    public static KawaseBlur surface() {
        return SURFACE;
    }
}

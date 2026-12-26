package zelesta.topka.other.utils.render.font;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.topka.other.utils.render.UiScale;

@Environment(EnvType.CLIENT)
public class FontRenderer {
    private static final Logger LOGGER = LoggerFactory.getLogger("client/FontRenderer");
    private final MsdfPipeline msdfPipeline;
    private final Map<String, FontAtlas> map;
    private boolean initialized = false;

    public FontRenderer() {
        this.msdfPipeline = new MsdfPipeline();
        this.map = new HashMap<>();
    }

    public void flush() {
        this.msdfPipeline.flush();
    }

    public void initialize() {
        if (!this.initialized) {
            LOGGER.info("Initializing {} fonts...", this.map.size());
            long now = System.currentTimeMillis();

            for (Entry entry : this.map.entrySet()) {
                ((FontAtlas)entry.getValue()).forceLoad();
            }

            this.initialized = true;
            LOGGER.info("All fonts initialized in {}ms", System.currentTimeMillis() - now);
        }
    }

    public void close() {
        this.msdfPipeline.close();

        for (FontAtlas fontAtlas : this.map.values()) {
            if (fontAtlas != null) {
                fontAtlas.close();
            }
        }

        this.map.clear();
        this.initialized = false;
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public void loadFont(String text, String text2) {
        Identifier id = Identifier.of("client", "fonts/" + text2 + ".json");
        Identifier textureId = Identifier.of("client", "fonts/" + text2 + ".png");
        FontAtlas fontAtlas = new FontAtlas(id, textureId);
        this.map.put(text, fontAtlas);
        LOGGER.info("Registered font: {} -> {}", text, text2);
    }

    public void drawText(String text, String text2, float var3, float var4, float var5, int color, float var7) {
        FontAtlas atlas = this.map.get(text);
        if (atlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawText(atlas, text2, var3 * f, var4 * f, var5 * f, color, 0.0F, 0, var7);
        }
    }

    public void drawText(String name, String text, float x, float y, float size, int color) {
        FontAtlas atlas = this.map.get(name);
        if (atlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawText(atlas, text, x * f, y * f, size * f, color, 0.0F, 0, 0.0F);
        }
    }

    public FontAtlas getFont(String name) {
        return this.map.get(name);
    }

    public void drawTextWithOutline(String text, String text2, float var3, float var4, float var5, int color, float var7, int var8) {
        FontAtlas atlas = this.map.get(text);
        if (atlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawText(atlas, text2, var3 * f, var4 * f, var5 * f, color, var7 * f, var8, 0.0F);
        }
    }

    public void drawTextWithOutline(String text, String text2, float var3, float var4, float var5, int color, float var7, int var8, float var9) {
        FontAtlas atlas = this.map.get(text);
        if (atlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawText(atlas, text2, var3 * f, var4 * f, var5 * f, color, var7 * f, var8, var9);
        }
    }

    public void drawTextFadingReverse(String name, String text, float x, float y, float size, float maxWidth, int color) {
        FontAtlas atlas = this.map.get(name);
        if (atlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawTextFadingReverse(atlas, text, x * f, y * f, size * f, maxWidth * f, color);
        }
    }

    public void drawTextRightAlignFadeLeft(String name, String text, float var3, float var4, float var5, float var6, int color) {
        FontAtlas atlas = this.map.get(name);
        if (atlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawTextRightAlignFadeLeft(atlas, text, var3 * f, var4 * f, var5 * f, var6 * f, color);
        }
    }

    public void drawCenteredText(String text, String text2, float var3, float var4, float var5, int formatCode, float var7) {
        FontAtlas atlas = this.map.get(text);
        if (atlas != null) {
            float f = UiScale.get();
            float size = var5 * f;
            float textWidth = this.msdfPipeline.getTextWidth(atlas, text2, size);
            float textHeight = this.msdfPipeline.getTextHeight(atlas, text2, size);
            float f4 = var3 * f;
            float f5 = var4 * f + textHeight / 2.0F;
            this.msdfPipeline.drawTextRotatedAroundPoint(atlas, text2, var3 * f - textWidth / 2.0F, var4 * f, size, formatCode, 0.0F, 0, var7, f4, f5);
        }
    }

    public void drawCenteredText(String name, String text, float centerX, float y, float size, int color) {
        FontAtlas atlas = this.map.get(name);
        if (atlas != null) {
            float f = UiScale.get();
            float size2 = size * f;
            float textWidth = this.msdfPipeline.getTextWidth(atlas, text, size2);
            this.msdfPipeline.drawText(atlas, text, centerX * f - textWidth / 2.0F, y * f, size2, color, 0.0F, 0, 0.0F);
        }
    }

    public float getTextWidth(String name, String text, float size) {
        FontAtlas atlas = this.map.get(name);
        return atlas == null ? 0.0F : this.msdfPipeline.getTextWidth(atlas, text, size);
    }

    public void drawTextFading(String name, String text, float x, float y, float size, float maxWidth, int color) {
        FontAtlas atlas = this.map.get(name);
        if (atlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawTextFading(atlas, text, x * f, y * f, size * f, maxWidth * f, color);
        }
    }

    public float getLineHeight(String name, float size) {
        FontAtlas fontAtlas = this.map.get(name);
        return fontAtlas == null ? size : fontAtlas.getLineHeight() / fontAtlas.getFontSize() * size;
    }

    public float getInkCenterY(String name, String icon, float size) {
        FontAtlas fontAtlas = this.map.get(name);
        if (fontAtlas != null && !icon.isEmpty()) {
            float maxValue = Float.MAX_VALUE;
            float f1 = -Float.MAX_VALUE;
            int i = 0;

            while (i < icon.length()) {
                int j = icon.codePointAt(i);
                i += Character.charCount(j);
                Glyph glyph = fontAtlas.getGlyph(MsdfPipeline.displayCodePoint(j));
                if (glyph != null && !(glyph.height <= 0.0F)) {
                    maxValue = Math.min(maxValue, glyph.yOffset);
                    f1 = Math.max(f1, glyph.yOffset + glyph.height);
                }
            }

            return maxValue > f1 ? size / 2.0F : (maxValue + f1) / 2.0F * (size / fontAtlas.getFontSize());
        } else {
            return size / 2.0F;
        }
    }

    public void setGradientEnd(int gradientEnd) {
        this.msdfPipeline.setGradientEnd(gradientEnd);
    }

    public void loadAllFonts(Map<String, String> registry) {
        for (Entry entry : registry.entrySet()) {
            this.loadFont((String)entry.getKey(), (String)entry.getValue());
        }
    }
}

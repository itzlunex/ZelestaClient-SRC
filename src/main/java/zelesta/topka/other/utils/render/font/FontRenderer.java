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
            long i = System.currentTimeMillis();

            for (Entry entry : this.map.entrySet()) {
                ((FontAtlas)entry.getValue()).forceLoad();
            }

            this.initialized = true;
            LOGGER.info("All fonts initialized in {}ms", System.currentTimeMillis() - i);
        }
    }

    public void close() {
        this.msdfPipeline.close();

        for (FontAtlas fontatlas : this.map.values()) {
            if (fontatlas != null) {
                fontatlas.close();
            }
        }

        this.map.clear();
        this.initialized = false;
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public void loadFont(String var1, String var2) {
        Identifier identifier = Identifier.of("client", "fonts/" + var2 + ".json");
        Identifier identifier1 = Identifier.of("client", "fonts/" + var2 + ".png");
        FontAtlas fontatlas = new FontAtlas(identifier, identifier1);
        this.map.put(var1, fontatlas);
        LOGGER.info("Registered font: {} -> {}", var1, var2);
    }

    public void drawText(String var1, String var2, float var3, float var4, float var5, int var6, float var7) {
        FontAtlas fontatlas = this.map.get(var1);
        if (fontatlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawText(fontatlas, var2, var3 * f, var4 * f, var5 * f, var6, 0.0F, 0, var7);
        }
    }

    public void drawText(String var1, String var2, float var3, float var4, float var5, int var6) {
        FontAtlas fontatlas = this.map.get(var1);
        if (fontatlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawText(fontatlas, var2, var3 * f, var4 * f, var5 * f, var6, 0.0F, 0, 0.0F);
        }
    }

    public FontAtlas getFont(String var1) {
        return this.map.get(var1);
    }

    public void drawTextWithOutline(String var1, String var2, float var3, float var4, float var5, int var6, float var7, int var8) {
        FontAtlas fontatlas = this.map.get(var1);
        if (fontatlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawText(fontatlas, var2, var3 * f, var4 * f, var5 * f, var6, var7 * f, var8, 0.0F);
        }
    }

    public void drawTextWithOutline(String var1, String var2, float var3, float var4, float var5, int var6, float var7, int var8, float var9) {
        FontAtlas fontatlas = this.map.get(var1);
        if (fontatlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawText(fontatlas, var2, var3 * f, var4 * f, var5 * f, var6, var7 * f, var8, var9);
        }
    }

    public void drawTextFadingReverse(String var1, String var2, float var3, float var4, float var5, float var6, int var7) {
        FontAtlas fontatlas = this.map.get(var1);
        if (fontatlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawTextFadingReverse(fontatlas, var2, var3 * f, var4 * f, var5 * f, var6 * f, var7);
        }
    }

    public void drawTextRightAlignFadeLeft(String var1, String var2, float var3, float var4, float var5, float var6, int var7) {
        FontAtlas fontatlas = this.map.get(var1);
        if (fontatlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawTextRightAlignFadeLeft(fontatlas, var2, var3 * f, var4 * f, var5 * f, var6 * f, var7);
        }
    }

    public void drawCenteredText(String var1, String var2, float var3, float var4, float var5, int var6, float var7) {
        FontAtlas fontatlas = this.map.get(var1);
        if (fontatlas != null) {
            float f = UiScale.get();
            float f1 = var5 * f;
            float f2 = this.msdfPipeline.getTextWidth(fontatlas, var2, f1);
            float f3 = this.msdfPipeline.getTextHeight(fontatlas, var2, f1);
            float f4 = var3 * f;
            float f5 = var4 * f + f3 / 2.0F;
            this.msdfPipeline.drawTextRotatedAroundPoint(fontatlas, var2, var3 * f - f2 / 2.0F, var4 * f, f1, var6, 0.0F, 0, var7, f4, f5);
        }
    }

    public void drawCenteredText(String var1, String var2, float var3, float var4, float var5, int var6) {
        FontAtlas fontatlas = this.map.get(var1);
        if (fontatlas != null) {
            float f = UiScale.get();
            float f1 = var5 * f;
            float f2 = this.msdfPipeline.getTextWidth(fontatlas, var2, f1);
            this.msdfPipeline.drawText(fontatlas, var2, var3 * f - f2 / 2.0F, var4 * f, f1, var6, 0.0F, 0, 0.0F);
        }
    }

    public float getTextWidth(String var1, String var2, float var3) {
        FontAtlas fontatlas = this.map.get(var1);
        return fontatlas == null ? 0.0F : this.msdfPipeline.getTextWidth(fontatlas, var2, var3);
    }

    public void drawTextFading(String var1, String var2, float var3, float var4, float var5, float var6, int var7) {
        FontAtlas fontatlas = this.map.get(var1);
        if (fontatlas != null) {
            float f = UiScale.get();
            this.msdfPipeline.drawTextFading(fontatlas, var2, var3 * f, var4 * f, var5 * f, var6 * f, var7);
        }
    }

    public float getLineHeight(String var1, float var2) {
        FontAtlas fontatlas = this.map.get(var1);
        return fontatlas == null ? var2 : fontatlas.getLineHeight() / fontatlas.getFontSize() * var2;
    }

    public float getInkCenterY(String var1, String var2, float var3) {
        FontAtlas fontatlas = this.map.get(var1);
        if (fontatlas != null && !var2.isEmpty()) {
            float f = Float.MAX_VALUE;
            float f1 = -Float.MAX_VALUE;
            int i = 0;

            while (i < var2.length()) {
                int j = var2.codePointAt(i);
                i += Character.charCount(j);
                Glyph glyph = fontatlas.getGlyph(MsdfPipeline.displayCodePoint(j));
                if (glyph != null && !(glyph.height <= 0.0F)) {
                    f = Math.min(f, glyph.yOffset);
                    f1 = Math.max(f1, glyph.yOffset + glyph.height);
                }
            }

            return f > f1 ? var3 / 2.0F : (f + f1) / 2.0F * (var3 / fontatlas.getFontSize());
        } else {
            return var3 / 2.0F;
        }
    }

    public void setGradientEnd(int var1) {
        this.msdfPipeline.setGradientEnd(var1);
    }

    public void loadAllFonts(Map<String, String> var1) {
        for (Entry entry : var1.entrySet()) {
            this.loadFont((String)entry.getKey(), (String)entry.getValue());
        }
    }
}

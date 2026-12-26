package zelesta.topka.other.utils.render.font;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class FontAtlas {
    private static final Logger LOGGER = LoggerFactory.getLogger("client/Font");
    private final Identifier identifier;
    private final Identifier textureId;
    private final Map<Integer, Glyph> map;
    private float atlasWidth = 512.0F;
    private float atlasHeight = 512.0F;
    private float fontSize = 32.0F;
    private float lineHeight = 40.0F;
    private float distanceRange = 4.0F;
    private boolean flag = false;
    private final AtomicBoolean atomicBoolean = new AtomicBoolean(false);
    private NativeImageBackedTexture textureObject;
    private GpuTextureView glTextureView;
    public final Map<String, Float> widthCache = new LinkedHashMap<String, Float>(512, 0.75F, true) {
        @Override
        public boolean removeEldestEntry(Entry<String, Float> entry) {
            return this.size() > 2048;
        }
    };

    public FontAtlas(Identifier id, Identifier textureId) {
        this.identifier = id;
        this.textureId = textureId;
        this.map = new HashMap<>();
    }

    public void close() {
        if (this.textureObject != null) {
            this.textureObject.close();
            this.textureObject = null;
        }

        this.glTextureView = null;
        this.map.clear();
        this.widthCache.clear();
        this.atomicBoolean.set(false);
    }

    public void ensureLoaded() {
        if (!this.atomicBoolean.get()) {
            synchronized (this) {
                if (!this.atomicBoolean.get()) {
                    this.load();
                }
            }
        }
    }

    public boolean isLoaded() {
        return this.atomicBoolean.get();
    }

    public float getFontSize() {
        return this.fontSize;
    }

    public boolean hasGlyph(int var1) {
        return this.map.containsKey(var1) || getFallbackCodePoint(var1) != var1 && this.map.containsKey(getFallbackCodePoint(var1));
    }

    private void load() {
        try {
            this.loadMetadata();
            this.loadTexture();
            this.atomicBoolean.set(true);
            LOGGER.info("Loaded font: {} with {} glyphs", this.identifier, this.map.size());
        } catch (Exception exception) {
            LOGGER.error("Failed to load font: {}", this.identifier, exception);
            this.atomicBoolean.set(true);
        }
    }

    public Glyph getGlyph(int var1) {
        Glyph glyph = this.map.get(var1);
        if (glyph != null) {
            return glyph;
        } else {
            int fallbackCodePoint = getFallbackCodePoint(var1);
            return fallbackCodePoint != var1 ? this.map.get(fallbackCodePoint) : null;
        }
    }

    public void forceLoad() {
        if (!this.atomicBoolean.get()) {
            synchronized (this) {
                if (!this.atomicBoolean.get()) {
                    this.load();
                }
            }
        }
    }

    private void readGlyph(JsonObject glyph, float var2) {
        int id = -1;
        if (glyph.has("unicode")) {
            id = glyph.get("unicode").getAsInt();
        } else if (glyph.has("char")) {
            String s = glyph.get("char").getAsString();
            if (!s.isEmpty()) {
                id = s.codePointAt(0);
            }
        } else if (glyph.has("id")) {
            id = glyph.get("id").getAsInt();
        }

        if (id >= 0) {
            float xAdvance = this.floatOr(glyph, "advance", 0.0F) * this.fontSize;
            if (xAdvance == 0.0F) {
                xAdvance = this.floatOr(glyph, "xadvance", 0.0F);
            }

            float x = 0.0F;
            float y = 0.0F;
            float width = 0.0F;
            float height = 0.0F;
            float xOffset = 0.0F;
            float yOffset = 0.0F;
            if (glyph.has("atlasBounds")) {
                JsonObject atlasBounds = glyph.getAsJsonObject("atlasBounds");
                float x2 = this.floatOr(atlasBounds, "left", 0.0F);
                float y2 = this.floatOr(atlasBounds, "bottom", 0.0F);
                float f8 = this.floatOr(atlasBounds, "right", 0.0F);
                float f9 = this.floatOr(atlasBounds, "top", 0.0F);
                x = x2;
                width = f8 - x2;
                height = f9 - y2;
                if (this.flag) {
                    y = this.atlasHeight - f9;
                } else {
                    y = y2;
                }
            } else if (glyph.has("x") && glyph.has("y") && glyph.has("width") && glyph.has("height")) {
                x = this.floatOr(glyph, "x", 0.0F);
                y = this.floatOr(glyph, "y", 0.0F);
                width = this.floatOr(glyph, "width", 0.0F);
                height = this.floatOr(glyph, "height", 0.0F);
            }

            if (glyph.has("planeBounds")) {
                JsonObject planeBounds = glyph.getAsJsonObject("planeBounds");
                float f12 = this.floatOr(planeBounds, "left", 0.0F);
                float f13 = this.floatOr(planeBounds, "bottom", 0.0F);
                float f14 = this.floatOr(planeBounds, "right", 0.0F);
                float f15 = this.floatOr(planeBounds, "top", 0.0F);
                xOffset = f12 * this.fontSize;
                float f10 = 0.95F;
                yOffset = (f10 - f15) * this.fontSize;
            } else if (glyph.has("xoffset") && glyph.has("yoffset")) {
                xOffset = this.floatOr(glyph, "xoffset", 0.0F);
                yOffset = this.floatOr(glyph, "yoffset", 0.0F);
            }

            this.map.put(id, new Glyph(id, x, y, width, height, xOffset, yOffset, xAdvance, this.atlasWidth, this.atlasHeight));
        }
    }

    private void loadTexture() {
        InputStream resourceAsStream = null;

        try {
            Optional resource = MinecraftClient.getInstance().getResourceManager().getResource(this.textureId);
            if (resource.isPresent()) {
                resourceAsStream = ((Resource)resource.get()).getInputStream();
            }
        } catch (Exception exception) {
        }

        if (resourceAsStream == null) {
            resourceAsStream = FontAtlas.class.getResourceAsStream("/assets/" + this.textureId.getNamespace() + "/" + this.textureId.getPath());
        }

        if (resourceAsStream == null) {
            LOGGER.warn("Font PNG not found: {}", this.textureId);
        } else {
            try {
                InputStream resourceAsStream2 = resourceAsStream;

                try {
                    NativeImage nativeImage = NativeImage.read(resourceAsStream2);
                    if (this.textureObject != null) {
                        this.textureObject.close();
                    }

                    this.textureObject = new NativeImageBackedTexture(() -> "font " + this.textureId, nativeImage);
                    this.textureObject.upload();
                    MinecraftClient.getInstance().getTextureManager().registerTexture(this.textureId, this.textureObject);
                    this.glTextureView = this.textureObject.getGlTextureView();
                    LOGGER.info("Loaded font texture: {}", this.textureId);
                } catch (Throwable throwable) {
                    if (resourceAsStream != null) {
                        try {
                            resourceAsStream2.close();
                        } catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }

                    throw throwable;
                }

                if (resourceAsStream != null) {
                    resourceAsStream.close();
                }
            } catch (Exception exception) {
                LOGGER.error("Failed to load font texture: {}", this.textureId, exception);
            }
        }
    }

    private float floatOr(JsonObject json, String text, float var3) {
        return json.has(text) ? json.get(text).getAsFloat() : var3;
    }

    private void readAtlasInfo(JsonObject reader) {
        float f = 1.0F;
        if (reader.has("atlas")) {
            JsonObject atlas = reader.getAsJsonObject("atlas");
            this.atlasWidth = this.floatOr(atlas, "width", 512.0F);
            this.atlasHeight = this.floatOr(atlas, "height", 512.0F);
            this.fontSize = this.floatOr(atlas, "size", 32.0F);
            this.distanceRange = this.floatOr(atlas, "distanceRange", 4.0F);
            if (atlas.has("yOrigin")) {
                String yOrigin = atlas.get("yOrigin").getAsString();
                this.flag = yOrigin.equalsIgnoreCase("bottom");
            }

            LOGGER.info(
                "Atlas: {}x{}, size={}, distanceRange={}, yOrigin={}",
                new Object[]{this.atlasWidth, this.atlasHeight, this.fontSize, this.distanceRange, this.flag ? "bottom" : "top"}
            );
        }

        if (reader.has("metrics")) {
            JsonObject metrics = reader.getAsJsonObject("metrics");
            f = this.floatOr(metrics, "emSize", 1.0F);
            float f1 = this.floatOr(metrics, "lineHeight", 1.2F);
            this.lineHeight = f1 * this.fontSize;
        }

        if (reader.has("glyphs")) {
            for (JsonElement glyph : reader.getAsJsonArray("glyphs")) {
                JsonObject glyph2 = glyph.getAsJsonObject();
                this.readGlyph(glyph2, f);
            }
        }
    }

    public static int getFallbackCodePoint(int var0) {
        return switch (var0) {
            case 211 -> 79;
            case 243 -> 111;
            case 260 -> 65;
            case 261 -> 97;
            case 262 -> 67;
            case 263 -> 99;
            case 280 -> 69;
            case 281 -> 101;
            case 321 -> 76;
            case 322 -> 108;
            case 323 -> 78;
            case 324 -> 110;
            case 346 -> 83;
            case 347 -> 115;
            case 377, 379 -> 90;
            case 378, 380 -> 122;
            default -> var0;
        };
    }

    public float getLineHeight() {
        return this.lineHeight;
    }

    public Identifier getTextureId() {
        return this.textureId;
    }

    public int getGlyphCount() {
        return this.map.size();
    }

    public NativeImageBackedTexture getTextureObject() {
        return this.textureObject;
    }

    public GpuTextureView getTextureView() {
        if (this.glTextureView == null || this.glTextureView.isClosed()) {
            this.ensureLoaded();
            if (this.textureObject != null && !this.textureObject.getGlTextureView().isClosed()) {
                this.glTextureView = this.textureObject.getGlTextureView();
            }
        }

        return this.glTextureView;
    }

    public float getAtlasHeight() {
        return this.atlasHeight;
    }

    public float getAtlasWidth() {
        return this.atlasWidth;
    }

    public float getDistanceRange() {
        return this.distanceRange;
    }

    private void loadMetadata() throws Exception {
        InputStream resourceAsStream = null;

        try {
            Optional resource = MinecraftClient.getInstance().getResourceManager().getResource(this.identifier);
            if (resource.isPresent()) {
                resourceAsStream = ((Resource)resource.get()).getInputStream();
            }
        } catch (Exception exception) {
        }

        if (resourceAsStream == null) {
            resourceAsStream = FontAtlas.class.getResourceAsStream("/assets/" + this.identifier.getNamespace() + "/" + this.identifier.getPath());
        }

        if (resourceAsStream == null) {
            LOGGER.warn("Font JSON not found: {}", this.identifier);
        } else {
            InputStream resourceAsStream2 = resourceAsStream;

            try (InputStreamReader inputStreamReader = new InputStreamReader(resourceAsStream, StandardCharsets.UTF_8)) {
                JsonObject reader = JsonParser.parseReader(inputStreamReader).getAsJsonObject();
                this.readAtlasInfo(reader);
            } catch (Throwable throwable) {
                if (resourceAsStream != null) {
                    try {
                        resourceAsStream2.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }
                }

                throw throwable;
            }

            if (resourceAsStream != null) {
                resourceAsStream.close();
            }
        }
    }
}

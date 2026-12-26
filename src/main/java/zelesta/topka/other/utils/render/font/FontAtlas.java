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
    private GpuTextureView gpuTextureView;
    public final Map<String, Float> widthCache = new LinkedHashMap<String, Float>(512, 0.75F, true) {
        @Override
        public boolean removeEldestEntry(Entry<String, Float> var1) {
            return this.size() > 2048;
        }
    };

    public FontAtlas(Identifier var1, Identifier var2) {
        this.identifier = var1;
        this.textureId = var2;
        this.map = new HashMap<>();
    }

    public void close() {
        if (this.textureObject != null) {
            this.textureObject.close();
            this.textureObject = null;
        }

        this.gpuTextureView = null;
        this.map.clear();
        this.widthCache.clear();
        this.atomicBoolean.set(false);
    }

    public void ensureLoaded() {
        if (!this.atomicBoolean.get()) {
            synchronized (this) {
                if (!this.atomicBoolean.get()) {
                    this.priv_rsu();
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

    private void priv_rsu() {
        try {
            this.priv_zsu();
            this.priv_ssu();
            this.atomicBoolean.set(true);
            LOGGER.info("Loaded font: {} with {} glyphs", this.identifier, this.map.size());
        } catch (Exception var2) {
            LOGGER.error("Failed to load font: {}", this.identifier, var2);
            this.atomicBoolean.set(true);
        }
    }

    public Glyph getGlyph(int var1) {
        Glyph glyph = this.map.get(var1);
        if (glyph != null) {
            return glyph;
        } else {
            int i = getFallbackCodePoint(var1);
            return i != var1 ? this.map.get(i) : null;
        }
    }

    public void forceLoad() {
        if (!this.atomicBoolean.get()) {
            synchronized (this) {
                if (!this.atomicBoolean.get()) {
                    this.priv_rsu();
                }
            }
        }
    }

    private void priv_esu(JsonObject var1, float var2) {
        int i = -1;
        if (var1.has("unicode")) {
            i = var1.get("unicode").getAsInt();
        } else if (var1.has("char")) {
            String s = var1.get("char").getAsString();
            if (!s.isEmpty()) {
                i = s.codePointAt(0);
            }
        } else if (var1.has("id")) {
            i = var1.get("id").getAsInt();
        }

        if (i >= 0) {
            float f11 = this.priv_isu(var1, "advance", 0.0F) * this.fontSize;
            if (f11 == 0.0F) {
                f11 = this.priv_isu(var1, "xadvance", 0.0F);
            }

            float f = 0.0F;
            float f1 = 0.0F;
            float f2 = 0.0F;
            float f3 = 0.0F;
            float f4 = 0.0F;
            float f5 = 0.0F;
            if (var1.has("atlasBounds")) {
                JsonObject jsonobject = var1.getAsJsonObject("atlasBounds");
                float f6 = this.priv_isu(jsonobject, "left", 0.0F);
                float f7 = this.priv_isu(jsonobject, "bottom", 0.0F);
                float f8 = this.priv_isu(jsonobject, "right", 0.0F);
                float f9 = this.priv_isu(jsonobject, "top", 0.0F);
                f = f6;
                f2 = f8 - f6;
                f3 = f9 - f7;
                if (this.flag) {
                    f1 = this.atlasHeight - f9;
                } else {
                    f1 = f7;
                }
            } else if (var1.has("x") && var1.has("y") && var1.has("width") && var1.has("height")) {
                f = this.priv_isu(var1, "x", 0.0F);
                f1 = this.priv_isu(var1, "y", 0.0F);
                f2 = this.priv_isu(var1, "width", 0.0F);
                f3 = this.priv_isu(var1, "height", 0.0F);
            }

            if (var1.has("planeBounds")) {
                JsonObject jsonobject1 = var1.getAsJsonObject("planeBounds");
                float f12 = this.priv_isu(jsonobject1, "left", 0.0F);
                float f13 = this.priv_isu(jsonobject1, "bottom", 0.0F);
                float f14 = this.priv_isu(jsonobject1, "right", 0.0F);
                float f15 = this.priv_isu(jsonobject1, "top", 0.0F);
                f4 = f12 * this.fontSize;
                float f10 = 0.95F;
                f5 = (f10 - f15) * this.fontSize;
            } else if (var1.has("xoffset") && var1.has("yoffset")) {
                f4 = this.priv_isu(var1, "xoffset", 0.0F);
                f5 = this.priv_isu(var1, "yoffset", 0.0F);
            }

            this.map.put(i, new Glyph(i, f, f1, f2, f3, f4, f5, f11, this.atlasWidth, this.atlasHeight));
        }
    }

    private void priv_ssu() {
        InputStream inputstream = null;

        try {
            Optional optional = MinecraftClient.getInstance().getResourceManager().getResource(this.textureId);
            if (optional.isPresent()) {
                inputstream = ((Resource)optional.get()).getInputStream();
            }
        } catch (Exception var6) {
        }

        if (inputstream == null) {
            inputstream = FontAtlas.class.getResourceAsStream("/assets/" + this.textureId.getNamespace() + "/" + this.textureId.getPath());
        }

        if (inputstream == null) {
            LOGGER.warn("Font PNG not found: {}", this.textureId);
        } else {
            try {
                InputStream inputstream1 = inputstream;

                try {
                    NativeImage nativeimage = NativeImage.read(inputstream1);
                    if (this.textureObject != null) {
                        this.textureObject.close();
                    }

                    this.textureObject = new NativeImageBackedTexture(() -> "font " + this.textureId, nativeimage);
                    this.textureObject.upload();
                    MinecraftClient.getInstance().getTextureManager().registerTexture(this.textureId, this.textureObject);
                    this.gpuTextureView = this.textureObject.getGlTextureView();
                    LOGGER.info("Loaded font texture: {}", this.textureId);
                } catch (Throwable var7) {
                    if (inputstream != null) {
                        try {
                            inputstream1.close();
                        } catch (Throwable var5) {
                            var7.addSuppressed(var5);
                        }
                    }

                    throw var7;
                }

                if (inputstream != null) {
                    inputstream.close();
                }
            } catch (Exception var8) {
                LOGGER.error("Failed to load font texture: {}", this.textureId, var8);
            }
        }
    }

    private float priv_isu(JsonObject var1, String var2, float var3) {
        return var1.has(var2) ? var1.get(var2).getAsFloat() : var3;
    }

    private void priv_xsu(JsonObject var1) {
        float f = 1.0F;
        if (var1.has("atlas")) {
            JsonObject jsonobject = var1.getAsJsonObject("atlas");
            this.atlasWidth = this.priv_isu(jsonobject, "width", 512.0F);
            this.atlasHeight = this.priv_isu(jsonobject, "height", 512.0F);
            this.fontSize = this.priv_isu(jsonobject, "size", 32.0F);
            this.distanceRange = this.priv_isu(jsonobject, "distanceRange", 4.0F);
            if (jsonobject.has("yOrigin")) {
                String s = jsonobject.get("yOrigin").getAsString();
                this.flag = s.equalsIgnoreCase("bottom");
            }

            LOGGER.info(
                "Atlas: {}x{}, size={}, distanceRange={}, yOrigin={}",
                new Object[]{this.atlasWidth, this.atlasHeight, this.fontSize, this.distanceRange, this.flag ? "bottom" : "top"}
            );
        }

        if (var1.has("metrics")) {
            JsonObject jsonobject2 = var1.getAsJsonObject("metrics");
            f = this.priv_isu(jsonobject2, "emSize", 1.0F);
            float f1 = this.priv_isu(jsonobject2, "lineHeight", 1.2F);
            this.lineHeight = f1 * this.fontSize;
        }

        if (var1.has("glyphs")) {
            for (JsonElement jsonelement : var1.getAsJsonArray("glyphs")) {
                JsonObject jsonobject1 = jsonelement.getAsJsonObject();
                this.priv_esu(jsonobject1, f);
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
        if (this.gpuTextureView == null || this.gpuTextureView.isClosed()) {
            this.ensureLoaded();
            if (this.textureObject != null && !this.textureObject.getGlTextureView().isClosed()) {
                this.gpuTextureView = this.textureObject.getGlTextureView();
            }
        }

        return this.gpuTextureView;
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

    private void priv_zsu() throws Exception {
        InputStream inputstream = null;

        try {
            Optional optional = MinecraftClient.getInstance().getResourceManager().getResource(this.identifier);
            if (optional.isPresent()) {
                inputstream = ((Resource)optional.get()).getInputStream();
            }
        } catch (Exception var9) {
        }

        if (inputstream == null) {
            inputstream = FontAtlas.class.getResourceAsStream("/assets/" + this.identifier.getNamespace() + "/" + this.identifier.getPath());
        }

        if (inputstream == null) {
            LOGGER.warn("Font JSON not found: {}", this.identifier);
        } else {
            InputStream inputstream1 = inputstream;

            try (InputStreamReader inputstreamreader = new InputStreamReader(inputstream, StandardCharsets.UTF_8)) {
                JsonObject jsonobject = JsonParser.parseReader(inputstreamreader).getAsJsonObject();
                this.priv_xsu(jsonobject);
            } catch (Throwable var10) {
                if (inputstream != null) {
                    try {
                        inputstream1.close();
                    } catch (Throwable var6) {
                        var10.addSuppressed(var6);
                    }
                }

                throw var10;
            }

            if (inputstream != null) {
                inputstream.close();
            }
        }
    }
}

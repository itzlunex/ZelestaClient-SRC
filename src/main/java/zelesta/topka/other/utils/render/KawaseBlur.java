package zelesta.topka.other.utils.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.DynamicUniformStorage;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.util.Identifier;
import net.minecraft.client.gl.DynamicUniformStorage.Uploadable;
import org.joml.Matrix4fc;
import zelesta.hud.ZelestaHud;
import zelesta.hud.render.gpu.BlendMode;
import zelesta.hud.render.gpu.UniformBlock;

@Environment(EnvType.CLIENT)
public final class KawaseBlur {
    private static final List<KawaseBlur> LIST = new ArrayList<>();
    private final String name;
    private final Identifier identifier;
    private final Identifier identifier2;
    private final VertexFormat vertexFormat;
    private final DrawMode mode;
    private final List<String> samplers;
    private final boolean screenSpace;
    private final UniformBlock uniformBlock;
    private final ByteBuffer byteBuffer;
    private final Map<String, KawaseBlur.CurrentTexture> currentTextures = new LinkedHashMap<>();
    private final RenderPipeline[] renderPipelines = new RenderPipeline[BlendMode.values().length * KawaseBlur.Mode_be.values().length];
    private DynamicUniformStorage<KawaseBlur.Data_bk> dynamicUniformStorage;
    private boolean flag;
    private final Map<String, KawaseBlur.SafeGetUniform> map = new HashMap<>();
    private Map<String, KawaseBlur.CurrentTexture> map2;

    public boolean ready(BlendMode var1) {
        return this.ready(var1, KawaseBlur.Mode_be.NONE);
    }

    public boolean ready(BlendMode var1, KawaseBlur.Mode_be var2) {
        return RenderSystem.getDevice().precompilePipeline(this.pipeline(var1, var2)).isValid();
    }

    private KawaseBlur(String var1, String var2, String var3, String var4, VertexFormat var5, DrawMode var6, List<String> var7) {
        this.name = var2;
        this.identifier = Identifier.of(var1, "core/" + var3);
        this.identifier2 = Identifier.of(var1, "core/" + var4);
        this.vertexFormat = var5;
        this.mode = var6;
        this.samplers = List.copyOf(var7);
        this.screenSpace = var3.equals("blit");
        UniformBlock uniformblock = UniformBlock.parse(priv_mba("core/" + var4 + ".fsh"));
        if (uniformblock.size() == 0) {
            uniformblock = UniformBlock.parse(priv_mba("core/" + var3 + ".vsh"));
        }

        this.uniformBlock = uniformblock;
        this.byteBuffer = this.uniformBlock.newValues();
    }

    public String name() {
        return this.name;
    }

    public DrawMode mode() {
        return this.mode;
    }

    public static KawaseBlur create(String var0, String var1, String var2, VertexFormat var3, DrawMode var4, String... var5) {
        return priv_pba(new KawaseBlur("zelesta", var0, var1, var2, var3, var4, List.of(var5)));
    }

    public static KawaseBlur create(String var0, VertexFormat var1, DrawMode var2) {
        JsonObject jsonobject = JsonParser.parseString(priv_mba("core/" + var0 + ".json")).getAsJsonObject();
        ArrayList<String> arraylist = new ArrayList<>();
        if (jsonobject.has("samplers")) {
            for (JsonElement jsonelement : jsonobject.getAsJsonArray("samplers")) {
                arraylist.add(jsonelement.getAsJsonObject().get("name").getAsString());
            }
        }

        KawaseBlur kawaseblur = create(
            var0,
            priv_wba(jsonobject.get("vertex").getAsString()),
            priv_wba(jsonobject.get("fragment").getAsString()),
            var1,
            var2,
            arraylist.toArray(String[]::new)
        );
        if (jsonobject.has("uniforms")) {
            for (JsonElement jsonelement1 : jsonobject.getAsJsonArray("uniforms")) {
                JsonObject jsonobject1 = jsonelement1.getAsJsonObject();
                JsonArray jsonarray = jsonobject1.getAsJsonArray("values");
                float[] afloat = new float[jsonarray.size()];

                for (int i = 0; i < afloat.length; i++) {
                    afloat[i] = jsonarray.get(i).getAsFloat();
                }

                kawaseblur.safeGetUniform(jsonobject1.get("name").getAsString()).setter(afloat);
            }
        }

        return kawaseblur;
    }

    public int blockSize() {
        return this.uniformBlock.size();
    }

    public static KawaseBlur vanilla(String var0, String var1, VertexFormat var2, DrawMode var3, String... var4) {
        return priv_pba(new KawaseBlur("minecraft", var0, var1, var1, var2, var3, List.of(var4)));
    }

    private RenderPipeline priv_nba(BlendMode var1, KawaseBlur.Mode_be var2) {
        Builder builder = this.screenSpace ? RenderPipeline.builder(new Snippet[0]) : RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET});
        builder.withLocation(
                priv_lba(
                    "pipeline/"
                        + this.name
                        + "/"
                        + var1.name().toLowerCase(Locale.ROOT)
                        + (var2 == KawaseBlur.Mode_be.NONE ? "" : "_" + var2.name().toLowerCase(Locale.ROOT))
                )
            )
            .withVertexShader(this.identifier)
            .withFragmentShader(this.identifier2)
            .withVertexFormat(this.vertexFormat, this.mode)
            .withDepthTestFunction(var2 == KawaseBlur.Mode_be.NONE ? DepthTestFunction.NO_DEPTH_TEST : DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(var2 == KawaseBlur.Mode_be.TEST_AND_WRITE)
            .withCull(false);
        if (this.uniformBlock.size() > 0) {
            builder.withUniform("MineeParams", UniformType.UNIFORM_BUFFER);
        }

        for (String s : this.samplers) {
            builder.withSampler(s);
        }

        if (var1.function() != null) {
            builder.withBlend(var1.function());
        } else {
            builder.withoutBlend();
        }

        return builder.build();
    }

    public Map<String, KawaseBlur.CurrentTexture> snapshotTextures() {
        if (this.map2 == null) {
            this.map2 = Map.copyOf(this.currentTextures);
        }

        return this.map2;
    }

    public int storeValues(ByteBuffer var1, int var2) {
        int i = this.uniformBlock.size();
        var1.put(var2, this.byteBuffer, 0, i);
        return i;
    }

    public void clearSamplers() {
        this.currentTextures.clear();
        this.map2 = null;
    }

    public boolean screenSpace() {
        return this.screenSpace;
    }

    public KawaseBlur.SafeGetUniform safeGetUniform(String var1) {
        KawaseBlur.SafeGetUniform kawaseblur$safegetuniform = this.map.get(var1);
        if (kawaseblur$safegetuniform == null) {
            UniformBlock.Extract uniformblock$extract = this.uniformBlock.field(var1);
            kawaseblur$safegetuniform = uniformblock$extract == null
                ? KawaseBlur.SafeGetUniform.SNOWMAN
                : new KawaseBlur.SafeGetUniform(this.byteBuffer, uniformblock$extract);
            this.map.put(var1, kawaseblur$safegetuniform);
        }

        return kawaseblur$safegetuniform;
    }

    public VertexFormat vertexFormat() {
        return this.vertexFormat;
    }

    public ByteBuffer snapshotValues() {
        ByteBuffer bytebuffer = this.uniformBlock.newValues();
        bytebuffer.put(0, this.byteBuffer, 0, this.byteBuffer.capacity());
        return bytebuffer;
    }

    public Map<String, KawaseBlur.CurrentTexture> currentTextures() {
        return this.currentTextures;
    }

    public List<String> getSamplers() {
        return this.samplers;
    }

    public static void endFrame() {
        synchronized (LIST) {
            for (KawaseBlur kawaseblur : LIST) {
                if (kawaseblur.flag) {
                    kawaseblur.flag = false;
                    kawaseblur.dynamicUniformStorage.clear();
                }
            }
        }
    }

    public GpuBufferSlice upload(ByteBuffer var1, int var2) {
        return this.upload(var1.slice(var2, this.uniformBlock.size()));
    }

    public GpuBufferSlice upload(ByteBuffer var1) {
        if (this.uniformBlock.size() == 0) {
            return null;
        } else {
            if (this.dynamicUniformStorage == null) {
                this.dynamicUniformStorage = new DynamicUniformStorage("zelesta " + this.name, this.uniformBlock.size(), 32);
            }

            this.flag = true;
            return this.dynamicUniformStorage.write(new KawaseBlur.Data_bk(var1));
        }
    }

    public RenderPipeline pipeline(BlendMode var1, KawaseBlur.Mode_be var2) {
        int i = var1.ordinal() * KawaseBlur.Mode_be.values().length + var2.ordinal();
        RenderPipeline renderpipeline = this.renderPipelines[i];
        if (renderpipeline == null) {
            this.renderPipelines[i] = renderpipeline = this.priv_nba(var1, var2);
        }

        return renderpipeline;
    }

    public RenderPipeline pipeline(BlendMode var1) {
        return this.pipeline(var1, KawaseBlur.Mode_be.NONE);
    }

    private static String priv_mba(String var0) {
        try {
            String s;
            try (InputStream inputstream = KawaseBlur.class.getResourceAsStream("/assets/zelesta/shaders/" + var0)) {
                s = inputstream == null ? "" : new String(inputstream.readAllBytes(), StandardCharsets.UTF_8);
            }

            return s;
        } catch (IOException var7) {
            ZelestaHud.LOGGER.error("[zelesta] cannot read shader {}", var0, var7);
            return "";
        }
    }

    public void setSampler(String var1, GpuTextureView var2, GpuSampler var3) {
        KawaseBlur.CurrentTexture kawaseblur$currenttexture = this.currentTextures.get(var1);
        if (kawaseblur$currenttexture == null || kawaseblur$currenttexture.view() != var2 || kawaseblur$currenttexture.sampler() != var3) {
            this.currentTextures.put(var1, new KawaseBlur.CurrentTexture(var2, var3));
            this.map2 = null;
        }
    }

    public void setSampler(String var1, AbstractTexture var2) {
        GpuTextureView gputextureview = var2.getGlTextureView();
        if (gputextureview == null && var2 instanceof NativeImageBackedTexture nativeimagebackedtexture && nativeimagebackedtexture.getImage() != null) {
            nativeimagebackedtexture.upload();
            gputextureview = var2.getGlTextureView();
        }

        this.setSampler(var1, gputextureview, var2.getSampler());
    }

    private static String priv_wba(String var0) {
        int i = var0.indexOf(58);
        return i < 0 ? var0 : var0.substring(i + 1);
    }

    private static Identifier priv_lba(String var0) {
        return Identifier.of("zelesta", var0);
    }

    private static KawaseBlur priv_pba(KawaseBlur var0) {
        synchronized (LIST) {
            LIST.add(var0);
            return var0;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record CurrentTexture(GpuTextureView view, GpuSampler sampler) {
    }

    @Environment(EnvType.CLIENT)
    public static record Data_bk(ByteBuffer data) implements Uploadable {
        public void write(ByteBuffer var1) {
            ByteBuffer bytebuffer = this.data.duplicate();
            bytebuffer.position(0).limit(Math.min(bytebuffer.capacity(), var1.remaining()));
            var1.put(bytebuffer);
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_be {
        NONE,
        TEST,
        TEST_AND_WRITE;
    }

    @Environment(EnvType.CLIENT)
    public static class SafeGetUniform {
        public static final KawaseBlur.SafeGetUniform SNOWMAN = new KawaseBlur.SafeGetUniform(null, null);
        private final ByteBuffer byteBuffer;
        private final UniformBlock.Extract extract;

        public SafeGetUniform(ByteBuffer var1, UniformBlock.Extract var2) {
            this.byteBuffer = var1;
            this.extract = var2;
        }

        public void setter(int var1) {
            if (this.extract != null) {
                UniformBlock.put(this.byteBuffer, this.extract, 0, var1);
            }
        }

        public void setter(int var1, int var2) {
            if (this.extract != null) {
                UniformBlock.put(this.byteBuffer, this.extract, 0, var1);
                UniformBlock.put(this.byteBuffer, this.extract, 1, var2);
            }
        }

        public void setter(int var1, int var2, int var3, int var4) {
            if (this.extract != null) {
                UniformBlock.put(this.byteBuffer, this.extract, 0, var1);
                UniformBlock.put(this.byteBuffer, this.extract, 1, var2);
                UniformBlock.put(this.byteBuffer, this.extract, 2, var3);
                UniformBlock.put(this.byteBuffer, this.extract, 3, var4);
            }
        }

        public void setter(Matrix4fc var1) {
            if (this.extract != null) {
                UniformBlock.write(this.byteBuffer, this.extract, var1);
            }
        }

        public void setter(float[] var1) {
            if (this.extract != null) {
                UniformBlock.write(this.byteBuffer, this.extract, var1);
            }
        }

        public void setter(float var1, float var2) {
            if (this.extract != null) {
                this.priv_tba(var1, var2);
            }
        }

        public void setter(float var1, float var2, float var3) {
            if (this.extract != null) {
                this.priv_tba(var1, var2);
                UniformBlock.put(this.byteBuffer, this.extract, 2, var3);
            }
        }

        public void setter(float var1, float var2, float var3, float var4) {
            if (this.extract != null) {
                this.priv_tba(var1, var2);
                UniformBlock.put(this.byteBuffer, this.extract, 2, var3);
                UniformBlock.put(this.byteBuffer, this.extract, 3, var4);
            }
        }

        public void setter(float var1) {
            if (this.extract != null) {
                UniformBlock.put(this.byteBuffer, this.extract, 0, var1);
            }
        }

        private void priv_tba(float var1, float var2) {
            UniformBlock.put(this.byteBuffer, this.extract, 0, var1);
            UniformBlock.put(this.byteBuffer, this.extract, 1, var2);
        }
    }
}

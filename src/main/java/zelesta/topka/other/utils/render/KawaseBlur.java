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
    private final ByteBuffer newValues;
    private final Map<String, KawaseBlur.CurrentTexture> currentTextures = new LinkedHashMap<>();
    private final RenderPipeline[] renderPipelines = new RenderPipeline[BlendMode.values().length * KawaseBlur.Mode_be.values().length];
    private DynamicUniformStorage<KawaseBlur.Data_bk> dynamicUniformStorage;
    private boolean flag;
    private final Map<String, KawaseBlur.SafeGetUniform> map = new HashMap<>();
    private Map<String, KawaseBlur.CurrentTexture> map2;

    public boolean ready(BlendMode replace) {
        return this.ready(replace, KawaseBlur.Mode_be.NONE);
    }

    public boolean ready(BlendMode replace, KawaseBlur.Mode_be none) {
        return RenderSystem.getDevice().precompilePipeline(this.pipeline(replace, none)).isValid();
    }

    private KawaseBlur(String text, String name, String text2, String text3, VertexFormat vertexFormat, DrawMode mode, List<String> list) {
        this.name = name;
        this.identifier = Identifier.of(text, "core/" + text2);
        this.identifier2 = Identifier.of(text, "core/" + text3);
        this.vertexFormat = vertexFormat;
        this.mode = mode;
        this.samplers = List.copyOf(list);
        this.screenSpace = text2.equals("blit");
        UniformBlock uniformBlock = UniformBlock.parse(readShader("core/" + text3 + ".fsh"));
        if (uniformBlock.size() == 0) {
            uniformBlock = UniformBlock.parse(readShader("core/" + text2 + ".vsh"));
        }

        this.uniformBlock = uniformBlock;
        this.newValues = this.uniformBlock.newValues();
    }

    public String name() {
        return this.name;
    }

    public DrawMode mode() {
        return this.mode;
    }

    public static KawaseBlur create(String name, String text, String text2, VertexFormat vertexFormat, DrawMode mode, String... texts) {
        return register(new KawaseBlur("zelesta", name, text, text2, vertexFormat, mode, List.of(texts)));
    }

    public static KawaseBlur create(String name, VertexFormat positionTextureColor, DrawMode quads) {
        JsonObject json = JsonParser.parseString(readShader("core/" + name + ".json")).getAsJsonObject();
        ArrayList<String> list = new ArrayList<>();
        if (json.has("samplers")) {
            for (JsonElement sampler : json.getAsJsonArray("samplers")) {
                list.add(sampler.getAsJsonObject().get("name").getAsString());
            }
        }

        KawaseBlur kawaseBlur = create(
            name,
            stripNamespace(json.get("vertex").getAsString()),
            stripNamespace(json.get("fragment").getAsString()),
            positionTextureColor,
            quads,
            list.toArray(String[]::new)
        );
        if (json.has("uniforms")) {
            for (JsonElement uniform : json.getAsJsonArray("uniforms")) {
                JsonObject uniform2 = uniform.getAsJsonObject();
                JsonArray jsonArray = uniform2.getAsJsonArray("values");
                float[] lab = new float[jsonArray.size()];

                for (int i = 0; i < lab.length; i++) {
                    lab[i] = jsonArray.get(i).getAsFloat();
                }

                kawaseBlur.safeGetUniform(uniform2.get("name").getAsString()).setter(lab);
            }
        }

        return kawaseBlur;
    }

    public int blockSize() {
        return this.uniformBlock.size();
    }

    public static KawaseBlur vanilla(String name, String text, VertexFormat vertexFormat, DrawMode mode, String... texts) {
        return register(new KawaseBlur("minecraft", name, text, text, vertexFormat, mode, List.of(texts)));
    }

    private RenderPipeline createPipeline(BlendMode blend, KawaseBlur.Mode_be none) {
        Builder builder = this.screenSpace ? RenderPipeline.builder(new Snippet[0]) : RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET});
        builder.withLocation(
                identifier(
                    "pipeline/"
                        + this.name
                        + "/"
                        + blend.name().toLowerCase(Locale.ROOT)
                        + (none == KawaseBlur.Mode_be.NONE ? "" : "_" + none.name().toLowerCase(Locale.ROOT))
                )
            )
            .withVertexShader(this.identifier)
            .withFragmentShader(this.identifier2)
            .withVertexFormat(this.vertexFormat, this.mode)
            .withDepthTestFunction(none == KawaseBlur.Mode_be.NONE ? DepthTestFunction.NO_DEPTH_TEST : DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(none == KawaseBlur.Mode_be.TEST_AND_WRITE)
            .withCull(false);
        if (this.uniformBlock.size() > 0) {
            builder.withUniform("MineeParams", UniformType.UNIFORM_BUFFER);
        }

        for (String sampler : this.samplers) {
            builder.withSampler(sampler);
        }

        if (blend.function() != null) {
            builder.withBlend(blend.function());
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

    public int storeValues(ByteBuffer buffer, int valuesAt) {
        int i = this.uniformBlock.size();
        buffer.put(valuesAt, this.newValues, 0, i);
        return i;
    }

    public void clearSamplers() {
        this.currentTextures.clear();
        this.map2 = null;
    }

    public boolean screenSpace() {
        return this.screenSpace;
    }

    public KawaseBlur.SafeGetUniform safeGetUniform(String name) {
        KawaseBlur.SafeGetUniform safeGetUniform = this.map.get(name);
        if (safeGetUniform == null) {
            UniformBlock.Extract extract = this.uniformBlock.field(name);
            safeGetUniform = extract == null
                ? KawaseBlur.SafeGetUniform.SNOWMAN
                : new KawaseBlur.SafeGetUniform(this.newValues, extract);
            this.map.put(name, safeGetUniform);
        }

        return safeGetUniform;
    }

    public VertexFormat vertexFormat() {
        return this.vertexFormat;
    }

    public ByteBuffer snapshotValues() {
        ByteBuffer newValues = this.uniformBlock.newValues();
        newValues.put(0, this.newValues, 0, this.newValues.capacity());
        return newValues;
    }

    public Map<String, KawaseBlur.CurrentTexture> currentTextures() {
        return this.currentTextures;
    }

    public List<String> getSamplers() {
        return this.samplers;
    }

    public static void endFrame() {
        synchronized (LIST) {
            for (KawaseBlur kawaseBlur : LIST) {
                if (kawaseBlur.flag) {
                    kawaseBlur.flag = false;
                    kawaseBlur.dynamicUniformStorage.clear();
                }
            }
        }
    }

    public GpuBufferSlice upload(ByteBuffer buffer, int valuesAt) {
        return this.upload(buffer.slice(valuesAt, this.uniformBlock.size()));
    }

    public GpuBufferSlice upload(ByteBuffer snapshotValues) {
        if (this.uniformBlock.size() == 0) {
            return null;
        } else {
            if (this.dynamicUniformStorage == null) {
                this.dynamicUniformStorage = new DynamicUniformStorage("zelesta " + this.name, this.uniformBlock.size(), 32);
            }

            this.flag = true;
            return this.dynamicUniformStorage.write(new KawaseBlur.Data_bk(snapshotValues));
        }
    }

    public RenderPipeline pipeline(BlendMode replace, KawaseBlur.Mode_be none) {
        int i = replace.ordinal() * KawaseBlur.Mode_be.values().length + none.ordinal();
        RenderPipeline renderPipeline = this.renderPipelines[i];
        if (renderPipeline == null) {
            this.renderPipelines[i] = renderPipeline = this.createPipeline(replace, none);
        }

        return renderPipeline;
    }

    public RenderPipeline pipeline(BlendMode blend) {
        return this.pipeline(blend, KawaseBlur.Mode_be.NONE);
    }

    private static String readShader(String text) {
        try {
            String s;
            try (InputStream resourceAsStream = KawaseBlur.class.getResourceAsStream("/assets/zelesta/shaders/" + text)) {
                s = resourceAsStream == null ? "" : new String(resourceAsStream.readAllBytes(), StandardCharsets.UTF_8);
            }

            return s;
        } catch (IOException ioException) {
            ZelestaHud.LOGGER.error("[zelesta] cannot read shader {}", text, ioException);
            return "";
        }
    }

    public void setSampler(String text, GpuTextureView view, GpuSampler sampler) {
        KawaseBlur.CurrentTexture currentTexture = this.currentTextures.get(text);
        if (currentTexture == null || currentTexture.view() != view || currentTexture.sampler() != sampler) {
            this.currentTextures.put(text, new KawaseBlur.CurrentTexture(view, sampler));
            this.map2 = null;
        }
    }

    public void setSampler(String text, AbstractTexture abstractTexture) {
        GpuTextureView glTextureView = abstractTexture.getGlTextureView();
        if (glTextureView == null && abstractTexture instanceof NativeImageBackedTexture nativeImageBackedTexture && nativeImageBackedTexture.getImage() != null) {
            nativeImageBackedTexture.upload();
            glTextureView = abstractTexture.getGlTextureView();
        }

        this.setSampler(text, glTextureView, abstractTexture.getSampler());
    }

    private static String stripNamespace(String vertex) {
        int index = vertex.indexOf(58);
        return index < 0 ? vertex : vertex.substring(index + 1);
    }

    private static Identifier identifier(String text) {
        return Identifier.of("zelesta", text);
    }

    private static KawaseBlur register(KawaseBlur kawaseBlur) {
        synchronized (LIST) {
            LIST.add(kawaseBlur);
            return kawaseBlur;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record CurrentTexture(GpuTextureView view, GpuSampler sampler) {
    }

    @Environment(EnvType.CLIENT)
    public static record Data_bk(ByteBuffer data) implements Uploadable {
        public void write(ByteBuffer buffer) {
            ByteBuffer buffer2 = this.data.duplicate();
            buffer2.position(0).limit(Math.min(buffer2.capacity(), buffer.remaining()));
            buffer.put(buffer2);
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
        private final ByteBuffer newValues2;
        private final UniformBlock.Extract extract;

        public SafeGetUniform(ByteBuffer newValues, UniformBlock.Extract extract) {
            this.newValues2 = newValues;
            this.extract = extract;
        }

        public void setter(int stopCount) {
            if (this.extract != null) {
                UniformBlock.put(this.newValues2, this.extract, 0, stopCount);
            }
        }

        public void setter(int stopCount, int stopCount2) {
            if (this.extract != null) {
                UniformBlock.put(this.newValues2, this.extract, 0, stopCount);
                UniformBlock.put(this.newValues2, this.extract, 1, stopCount2);
            }
        }

        public void setter(int stopCount, int stopCount2, int stopCount3, int stopCount4) {
            if (this.extract != null) {
                UniformBlock.put(this.newValues2, this.extract, 0, stopCount);
                UniformBlock.put(this.newValues2, this.extract, 1, stopCount2);
                UniformBlock.put(this.newValues2, this.extract, 2, stopCount3);
                UniformBlock.put(this.newValues2, this.extract, 3, stopCount4);
            }
        }

        public void setter(Matrix4fc matrix4fc) {
            if (this.extract != null) {
                UniformBlock.write(this.newValues2, this.extract, matrix4fc);
            }
        }

        public void setter(float[] lab) {
            if (this.extract != null) {
                UniformBlock.write(this.newValues2, this.extract, lab);
            }
        }

        public void setter(float var1, float var2) {
            if (this.extract != null) {
                this.set(var1, var2);
            }
        }

        public void setter(float var1, float var2, float var3) {
            if (this.extract != null) {
                this.set(var1, var2);
                UniformBlock.put(this.newValues2, this.extract, 2, var3);
            }
        }

        public void setter(float var1, float var2, float var3, float var4) {
            if (this.extract != null) {
                this.set(var1, var2);
                UniformBlock.put(this.newValues2, this.extract, 2, var3);
                UniformBlock.put(this.newValues2, this.extract, 3, var4);
            }
        }

        public void setter(float var1) {
            if (this.extract != null) {
                UniformBlock.put(this.newValues2, this.extract, 0, var1);
            }
        }

        private void set(float var1, float var2) {
            UniformBlock.put(this.newValues2, this.extract, 0, var1);
            UniformBlock.put(this.newValues2, this.extract, 1, var2);
        }
    }
}

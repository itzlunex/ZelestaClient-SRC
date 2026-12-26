package zelesta.topka.features.module.impl.render.cars;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat.IndexType;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.NativeImage.Format;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public final class CarPipelines {
    public static final int FRAME_BYTES = 1712;
    private static final int INT_VALUE = 64;
    private static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder(new Snippet[0])
        .withLocation(CarModels.id("pipeline/garage_depth_first"))
        .withVertexShader(CarModels.id("core/garage"))
        .withFragmentShader(CarModels.id("core/garage"))
        .withShaderDefine("DEPTH_ONLY")
        .withUniform("GarageFrame", UniformType.UNIFORM_BUFFER)
        .withUniform("GarageMaterial", UniformType.UNIFORM_BUFFER)
        .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
        .withUniform("Projection", UniformType.UNIFORM_BUFFER)
        .withSampler("BaseTex")
        .withSampler("SceneDepth")
        .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
        .withDepthWrite(true)
        .withColorWrite(false)
        .withCull(false)
        .withoutBlend()
        .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR_NORMAL, DrawMode.TRIANGLES)
        .build();
    public static final RenderPipeline OPAQUE = priv_fld("opaque", false, false);
    public static final RenderPipeline OPAQUE_SEEN = priv_pld("opaque_seen", false, false, true);
    public static final RenderPipeline GLASS = priv_fld("glass", true, false);
    public static final RenderPipeline STUDIO_OPAQUE = priv_fld("studio_opaque", false, true);
    public static final RenderPipeline STUDIO_GLASS = priv_fld("studio_glass", true, true);
    private static final Map<String, CarPipelines.Acquire> MAP = new LinkedHashMap<>();
    private static final Map<String, CompletableFuture<CarAsset>> MAP_2 = new LinkedHashMap<>();
    private static final Map<String, Boolean> MAP_3 = new LinkedHashMap<>();
    private static final int INT_VALUE_2 = 3;
    private static GpuBuffer gpuBuffer;
    private static ByteBuffer byteBuffer;
    private static GpuTexture gpuTexture;
    private static GpuTexture gpuTexture2;
    private static GpuTextureView gpuTextureView;
    private static GpuTextureView gpuTextureView2;
    private static GpuSampler gpuSampler;

    public static Matrix4f[] newParts() {
        Matrix4f[] amatrix4f = new Matrix4f[24];

        for (int i = 0; i < amatrix4f.length; i++) {
            amatrix4f[i] = new Matrix4f();
        }

        return amatrix4f;
    }

    private static RenderPipeline priv_pld(String var0, boolean var1, boolean var2, boolean var3) {
        Builder builder = RenderPipeline.builder(new Snippet[0])
            .withLocation(CarModels.id("pipeline/garage_" + var0))
            .withVertexShader(CarModels.id("core/garage"))
            .withFragmentShader(CarModels.id("core/garage"))
            .withUniform("GarageFrame", UniformType.UNIFORM_BUFFER)
            .withUniform("GarageMaterial", UniformType.UNIFORM_BUFFER)
            .withSampler("Env")
            .withSampler("BaseTex")
            .withSampler("MrTex")
            .withSampler("NormalTex")
            .withDepthTestFunction(var3 ? DepthTestFunction.EQUAL_DEPTH_TEST : DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(!var1 && !var3)
            .withCull(false)
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR_NORMAL, DrawMode.TRIANGLES);
        if (var2) {
            builder.withShaderDefine("STUDIO").withUniform("StudioCamera", UniformType.UNIFORM_BUFFER);
        } else {
            builder.withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
                .withUniform("Projection", UniformType.UNIFORM_BUFFER)
                .withUniform("Fog", UniformType.UNIFORM_BUFFER)
                .withSampler("SceneDepth");
        }

        if (var1) {
            builder.withShaderDefine("GLASS_PASS").withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA);
        } else {
            builder.withoutBlend();
        }

        return builder.build();
    }

    private static void priv_wld() {
        GpuDevice gpudevice = RenderSystem.getDevice();
        if (gpuBuffer == null) {
            gpuBuffer = gpudevice.createBuffer(() -> "Realistic Cars vehicle frame", 136, 1712L);
            byteBuffer = MemoryUtil.memAlloc(1712);
        }

        if (gpuTexture == null) {
            CommandEncoder commandencoder = gpudevice.createCommandEncoder();
            gpuTexture = gpudevice.createTexture(() -> "Realistic Cars vehicle white", 5, TextureFormat.RGBA8, 1, 1, 1, 1);
            gpuTexture2 = gpudevice.createTexture(() -> "Realistic Cars vehicle flat normal", 5, TextureFormat.RGBA8, 1, 1, 1, 1);
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(4);
            bytebuffer.put((byte)-1).put((byte)-1).put((byte)-1).put((byte)-1).flip();
            commandencoder.writeToTexture(gpuTexture, bytebuffer, Format.RGBA, 0, 0, 0, 0, 1, 1);
            bytebuffer.clear();
            bytebuffer.put((byte)-128).put((byte)-128).put((byte)-1).put((byte)-1).flip();
            commandencoder.writeToTexture(gpuTexture2, bytebuffer, Format.RGBA, 0, 0, 0, 0, 1, 1);
            MemoryUtil.memFree(bytebuffer);
            gpuTextureView = gpudevice.createTextureView(gpuTexture);
            gpuTextureView2 = gpudevice.createTextureView(gpuTexture2);
        }

        if (gpuSampler == null) {
            int i = Math.max(1, Math.min(8, gpudevice.getMaxSupportedAnisotropy()));
            gpuSampler = gpudevice.createSampler(AddressMode.REPEAT, AddressMode.REPEAT, FilterMode.LINEAR, FilterMode.LINEAR, i, OptionalDouble.empty());
        }
    }

    private static RenderPipeline priv_fld(String var0, boolean var1, boolean var2) {
        return priv_pld(var0, var1, var2, false);
    }

    private static void priv_lld(CommandEncoder var0, Matrix4fc[] var1, CarPipelines.Inner_rr var2) {
        Std140Builder std140builder = Std140Builder.intoBuffer(byteBuffer.clear());

        for (int i = 0; i < 24; i++) {
            std140builder.putMat4f(var1[i]);
        }

        std140builder.putVec4(var2.sun.x, var2.sun.y, var2.sun.z, var2.sunStrength);
        std140builder.putVec4(var2.sunColor.x, var2.sunColor.y, var2.sunColor.z, var2.exposure);
        std140builder.putVec4(var2.skyTop.x, var2.skyTop.y, var2.skyTop.z, var2.build.x);
        std140builder.putVec4(var2.skyEdge.x, var2.skyEdge.y, var2.skyEdge.z, var2.build.y);
        std140builder.putVec4(var2.skyLevel, var2.blockLevel, var2.rain, var2.time);
        std140builder.putVec4(var2.paint.x, var2.paint.y, var2.paint.z, var2.flake);
        std140builder.putVec4(var2.cabin.x, var2.cabin.y, var2.cabin.z, var2.build.z);
        std140builder.putVec4(var2.drl, var2.head, var2.tail, var2.brake);
        std140builder.putVec4(var2.indicatorL, var2.indicatorR, var2.reverse, var2.interior);
        std140builder.putVec4(var2.screenW, var2.screenH, var2.ssaa, var2.cockpit);
        std140builder.putVec4(var2.openClear, var2.openSolid, var2.openOn, var2.openInside);
        var0.writeToBuffer(gpuBuffer.slice(), std140builder.get());
    }

    private CarPipelines() {
    }

    public static void close() {
        for (CarPipelines.Acquire carpipelines$acquire : MAP.values()) {
            carpipelines$acquire.close();
        }

        MAP.clear();
        MAP_2.clear();
        MAP_3.clear();
        if (gpuBuffer != null) {
            gpuBuffer.close();
        }

        if (byteBuffer != null) {
            MemoryUtil.memFree(byteBuffer);
        }

        gpuBuffer = null;
        byteBuffer = null;
        if (gpuTextureView != null) {
            gpuTextureView.close();
        }

        if (gpuTextureView2 != null) {
            gpuTextureView2.close();
        }

        if (gpuTexture != null) {
            gpuTexture.close();
        }

        if (gpuTexture2 != null) {
            gpuTexture2.close();
        }

        gpuTexture2 = null;
        gpuTexture = null;
        gpuTextureView2 = null;
        gpuTextureView = null;
        if (gpuSampler != null) {
            gpuSampler.close();
        }

        gpuSampler = null;
    }

    public static CarPipelines.Acquire acquire(String var0) {
        CarPipelines.Acquire carpipelines$acquire = MAP.get(var0);
        if (carpipelines$acquire != null) {
            MAP.remove(var0);
            MAP.put(var0, carpipelines$acquire);
            return carpipelines$acquire;
        } else if (MAP_3.containsKey(var0)) {
            return null;
        } else {
            CompletableFuture completablefuture = MAP_2.computeIfAbsent(var0, CarAsset::load);
            if (!completablefuture.isDone()) {
                return null;
            } else {
                MAP_2.remove(var0);

                try {
                    carpipelines$acquire = new CarPipelines.Acquire((CarAsset)completablefuture.join());
                } catch (RuntimeException var4) {
                    MAP_3.put(var0, true);
                    CarModels.LOGGER.error("Realistic Cars could not load {}", var0, var4);
                    return null;
                }

                MAP.put(var0, carpipelines$acquire);

                while (MAP.size() > 3) {
                    String s = MAP.keySet().iterator().next();
                    MAP.remove(s).close();
                }

                return carpipelines$acquire;
            }
        }
    }

    public static Vector3f linear(int var0, Vector3f var1) {
        return var1.set(
            (float)Math.pow((double)((float)(var0 >> 16 & 0xFF) / 255.0F), 2.2),
            (float)Math.pow((double)((float)(var0 >> 8 & 0xFF) / 255.0F), 2.2),
            (float)Math.pow((double)((float)(var0 & 0xFF) / 255.0F), 2.2)
        );
    }

    public static void draw(
        CarPipelines.Acquire var0,
        Matrix4fc[] var1,
        CarPipelines.Inner_rr var2,
        CarReflections var3,
        GpuTextureView var4,
        GpuTextureView var5,
        GpuTextureView var6,
        GpuBufferSlice var7,
        GpuBuffer var8
    ) {
        draw(var0, var1, var2, var3, var4, var5, var6, var7, var8, false);
    }

    public static void draw(
        CarPipelines.Acquire var0,
        Matrix4fc[] var1,
        CarPipelines.Inner_rr var2,
        CarReflections var3,
        GpuTextureView var4,
        GpuTextureView var5,
        GpuTextureView var6,
        GpuBufferSlice var7,
        GpuBuffer var8,
        boolean var9
    ) {
        priv_wld();
        GpuDevice gpudevice = RenderSystem.getDevice();
        boolean flag = var9 && var8 == null && gpudevice.precompilePipeline(RENDER_PIPELINE).isValid() && gpudevice.precompilePipeline(OPAQUE_SEEN).isValid();
        RenderPipeline renderpipeline = var8 != null ? STUDIO_OPAQUE : (flag ? OPAQUE_SEEN : OPAQUE);
        RenderPipeline renderpipeline1 = var8 != null ? STUDIO_GLASS : GLASS;
        if (gpudevice.precompilePipeline(renderpipeline).isValid() && gpudevice.precompilePipeline(renderpipeline1).isValid()) {
            CommandEncoder commandencoder = gpudevice.createCommandEncoder();
            priv_lld(commandencoder, var1, var2);
            GpuSampler gpusampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
            RenderPass renderpass = commandencoder.createRenderPass(() -> "Realistic Cars vehicle", var4, OptionalInt.of(0), var5, OptionalDouble.of(1.0));

            try {
                renderpass.setVertexBuffer(0, var0.gpuBuffer);
                renderpass.setIndexBuffer(var0.gpuBuffer2, IndexType.INT);
                if (flag) {
                    renderpass.setPipeline(RENDER_PIPELINE);
                    RenderSystem.bindDefaultUniforms(renderpass);
                    renderpass.setUniform("DynamicTransforms", var7);
                    renderpass.bindTexture("SceneDepth", var6, gpusampler);
                    renderpass.setUniform("GarageFrame", gpuBuffer);

                    for (CarAsset.Draw carasset$draw : var0.list) {
                        CarAsset.Material carasset$material = var0.asset.materials.get(carasset$draw.material());
                        renderpass.setUniform("GarageMaterial", var0.priv_jld(carasset$draw.material()));
                        renderpass.bindTexture("BaseTex", var0.priv_hld(carasset$material.texBase(), gpuTextureView), gpuSampler);
                        renderpass.drawIndexed(carasset$draw.baseVertex(), carasset$draw.firstIndex(), carasset$draw.indexCount(), 1);
                    }
                }

                for (int i = 0; i < 2; i++) {
                    List<CarAsset.Draw> list = i == 0 ? var0.list : var0.list2;
                    if (!list.isEmpty()) {
                        renderpass.setPipeline(i == 0 ? renderpipeline : renderpipeline1);
                        if (var8 == null) {
                            RenderSystem.bindDefaultUniforms(renderpass);
                            renderpass.setUniform("DynamicTransforms", var7);
                            renderpass.bindTexture("SceneDepth", var6, gpusampler);
                        } else {
                            renderpass.setUniform("StudioCamera", var8);
                        }

                        renderpass.setUniform("GarageFrame", gpuBuffer);
                        renderpass.bindTexture("Env", var3.view(), var3.sampler());

                        for (CarAsset.Draw carasset$draw1 : list) {
                            CarAsset.Material carasset$material1 = var0.asset.materials.get(carasset$draw1.material());
                            renderpass.setUniform("GarageMaterial", var0.priv_jld(carasset$draw1.material()));
                            renderpass.bindTexture("BaseTex", var0.priv_hld(carasset$material1.texBase(), gpuTextureView), gpuSampler);
                            renderpass.bindTexture("MrTex", var0.priv_hld(carasset$material1.texMr(), gpuTextureView), gpuSampler);
                            renderpass.bindTexture("NormalTex", var0.priv_hld(carasset$material1.texNormal(), gpuTextureView2), gpuSampler);
                            renderpass.drawIndexed(carasset$draw1.baseVertex(), carasset$draw1.firstIndex(), carasset$draw1.indexCount(), 1);
                        }
                    }
                }
            } catch (Throwable var23) {
                if (renderpass != null) {
                    try {
                        renderpass.close();
                    } catch (Throwable var22) {
                        var23.addSuppressed(var22);
                    }
                }

                throw var23;
            }

            if (renderpass != null) {
                renderpass.close();
            }
        }
    }

    public static Vector4f vec4(float var0, float var1, float var2, float var3) {
        return new Vector4f(var0, var1, var2, var3);
    }

    public static List<RenderPipeline> pipelines() {
        return List.of(OPAQUE, GLASS, RENDER_PIPELINE, OPAQUE_SEEN);
    }

    @Environment(EnvType.CLIENT)
    public static final class Acquire {
        public final CarAsset asset;
        private final GpuBuffer gpuBuffer;
        private final GpuBuffer gpuBuffer2;
        private final GpuBuffer gpuBuffer3;
        private final GpuTexture[] gpuTextures;
        private final GpuTextureView[] gpuTextureViews;
        private final int intValue;
        private final List<CarAsset.Draw> list = new ArrayList<>();
        private final List<CarAsset.Draw> list2 = new ArrayList<>();

        public GpuTextureView groundView() {
            return this.gpuTextureViews[this.asset.groundTexture];
        }

        private GpuBufferSlice priv_jld(int var1) {
            return this.gpuBuffer3.slice((long)(var1 * this.intValue), 64L);
        }

        private GpuTextureView priv_hld(int var1, GpuTextureView var2) {
            return var1 >= 0 ? this.gpuTextureViews[var1] : var2;
        }

        public Acquire(CarAsset var1) {
            this.asset = var1;
            GpuDevice gpudevice = RenderSystem.getDevice();
            this.gpuBuffer = gpudevice.createBuffer(() -> "Realistic Cars vehicle vertices", 32, var1.vertices);
            this.gpuBuffer2 = gpudevice.createBuffer(() -> "Realistic Cars vehicle indices", 64, var1.indices);
            CommandEncoder commandencoder = gpudevice.createCommandEncoder();
            this.gpuTextures = new GpuTexture[var1.images.size()];
            this.gpuTextureViews = new GpuTextureView[var1.images.size()];

            for (int i = 0; i < this.gpuTextures.length; i++) {
                CarAsset.Image carasset$image = var1.images.get(i);
                this.gpuTextures[i] = gpudevice.createTexture(
                    () -> "Realistic Cars vehicle texture",
                    5,
                    TextureFormat.RGBA8,
                    carasset$image.width,
                    carasset$image.height,
                    1,
                    carasset$image.levels.length
                );
                int j = carasset$image.width;
                int k = carasset$image.height;

                for (int l = 0; l < carasset$image.levels.length; l++) {
                    commandencoder.writeToTexture(this.gpuTextures[i], carasset$image.levels[l], Format.RGBA, l, 0, 0, 0, j, k);
                    j = Math.max(1, j >> 1);
                    k = Math.max(1, k >> 1);
                }

                this.gpuTextureViews[i] = gpudevice.createTextureView(this.gpuTextures[i]);
            }

            int i1 = Math.max(1, gpudevice.getUniformOffsetAlignment());
            this.intValue = (64 + i1 - 1) / i1 * i1;
            ByteBuffer bytebuffer = MemoryUtil.memAlloc(this.intValue * var1.materials.size());

            try {
                for (int j1 = 0; j1 < var1.materials.size(); j1++) {
                    CarAsset.Material carasset$material = var1.materials.get(j1);
                    bytebuffer.position(j1 * this.intValue);
                    bytebuffer.limit(bytebuffer.position() + 64);
                    Std140Builder.intoBuffer(bytebuffer.slice().order(ByteOrder.nativeOrder()))
                        .putVec4(
                            carasset$material.base()[0],
                            carasset$material.base()[1],
                            carasset$material.base()[2],
                            carasset$material.base().length > 3 ? carasset$material.base()[3] : 1.0F
                        )
                        .putVec4(carasset$material.metal(), carasset$material.rough(), carasset$material.coat(), carasset$material.normalScale())
                        .putVec4(carasset$material.emissive()[0], carasset$material.emissive()[1], carasset$material.emissive()[2], carasset$material.gain())
                        .putVec4((float)carasset$material.cls(), carasset$material.tint(), (float)carasset$material.alpha(), carasset$material.cutoff());
                    bytebuffer.limit(bytebuffer.capacity());
                }

                bytebuffer.position(0);
                this.gpuBuffer3 = gpudevice.createBuffer(() -> "Realistic Cars vehicle materials", 128, bytebuffer);
            } finally {
                MemoryUtil.memFree(bytebuffer);
            }

            for (CarAsset.Draw carasset$draw : var1.draws) {
                (var1.materials.get(carasset$draw.material()).alpha() == 2 ? this.list2 : this.list).add(carasset$draw);
            }

            var1.releaseCpu();
        }

        public void close() {
            this.gpuBuffer.close();
            this.gpuBuffer2.close();
            this.gpuBuffer3.close();

            for (GpuTextureView gputextureview : this.gpuTextureViews) {
                gputextureview.close();
            }

            for (GpuTexture gputexture : this.gpuTextures) {
                gputexture.close();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_rr {
        public final Vector3f sun = new Vector3f(0.0F, 1.0F, 0.0F);
        public float sunStrength;
        public float skyLevel = 1.0F;
        public float blockLevel;
        public float rain;
        public float time;
        public final Vector3f sunColor = new Vector3f(1.0F);
        public final Vector3f skyTop = new Vector3f(0.3F, 0.45F, 0.8F);
        public final Vector3f skyEdge = new Vector3f(0.7F, 0.8F, 0.95F);
        public final Vector3f paint = new Vector3f(0.5F);
        public final Vector3f cabin = new Vector3f(0.42F, 0.3F, 0.78F);
        public final Vector3f build = new Vector3f(0.75F, 0.56F, 0.97F);
        public float flake = 0.5F;
        public float drl;
        public float head;
        public float tail;
        public float brake;
        public float indicatorL;
        public float indicatorR;
        public float reverse;
        public float interior;
        public float screenW = 1.0F;
        public float screenH = 1.0F;
        public float ssaa = 1.0F;
        public float openClear;
        public float openSolid;
        public float openOn;
        public float openInside;
        public float exposure = 1.0F;
        public float cockpit;
    }
}

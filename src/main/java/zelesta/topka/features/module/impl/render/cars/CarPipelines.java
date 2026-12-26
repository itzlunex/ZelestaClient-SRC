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
    public static final RenderPipeline OPAQUE = createPipeline("opaque", false, false);
    public static final RenderPipeline OPAQUE_SEEN = createPipeline("opaque_seen", false, false, true);
    public static final RenderPipeline GLASS = createPipeline("glass", true, false);
    public static final RenderPipeline STUDIO_OPAQUE = createPipeline("studio_opaque", false, true);
    public static final RenderPipeline STUDIO_GLASS = createPipeline("studio_glass", true, true);
    private static final Map<String, CarPipelines.Acquire> MAP = new LinkedHashMap<>();
    private static final Map<String, CompletableFuture<CarAsset>> MAP_2 = new LinkedHashMap<>();
    private static final Map<String, Boolean> MAP_3 = new LinkedHashMap<>();
    private static final int INT_VALUE_2 = 3;
    private static GpuBuffer buffer;
    private static ByteBuffer byteBuffer;
    private static GpuTexture texture;
    private static GpuTexture texture2;
    private static GpuTextureView textureView;
    private static GpuTextureView textureView2;
    private static GpuSampler sampler;

    public static Matrix4f[] newParts() {
        Matrix4f[] matrixs = new Matrix4f[24];

        for (int i = 0; i < matrixs.length; i++) {
            matrixs[i] = new Matrix4f();
        }

        return matrixs;
    }

    private static RenderPipeline createPipeline(String text, boolean var1, boolean var2, boolean var3) {
        Builder builder = RenderPipeline.builder(new Snippet[0])
            .withLocation(CarModels.id("pipeline/garage_" + text))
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

    private static void ensureBuffers() {
        GpuDevice device = RenderSystem.getDevice();
        if (buffer == null) {
            buffer = device.createBuffer(() -> "Realistic Cars vehicle frame", 136, 1712L);
            byteBuffer = MemoryUtil.memAlloc(1712);
        }

        if (texture == null) {
            CommandEncoder commandEncoder = device.createCommandEncoder();
            texture = device.createTexture(() -> "Realistic Cars vehicle white", 5, TextureFormat.RGBA8, 1, 1, 1, 1);
            texture2 = device.createTexture(() -> "Realistic Cars vehicle flat normal", 5, TextureFormat.RGBA8, 1, 1, 1, 1);
            ByteBuffer buffer = MemoryUtil.memAlloc(4);
            buffer.put((byte)-1).put((byte)-1).put((byte)-1).put((byte)-1).flip();
            commandEncoder.writeToTexture(texture, buffer, Format.RGBA, 0, 0, 0, 0, 1, 1);
            buffer.clear();
            buffer.put((byte)-128).put((byte)-128).put((byte)-1).put((byte)-1).flip();
            commandEncoder.writeToTexture(texture2, buffer, Format.RGBA, 0, 0, 0, 0, 1, 1);
            MemoryUtil.memFree(buffer);
            textureView = device.createTextureView(texture);
            textureView2 = device.createTextureView(texture2);
        }

        if (sampler == null) {
            int maxSupportedAnisotropy = Math.max(1, Math.min(8, device.getMaxSupportedAnisotropy()));
            sampler = device.createSampler(AddressMode.REPEAT, AddressMode.REPEAT, FilterMode.LINEAR, FilterMode.LINEAR, maxSupportedAnisotropy, OptionalDouble.empty());
        }
    }

    private static RenderPipeline createPipeline(String text, boolean var1, boolean var2) {
        return createPipeline(text, var1, var2, false);
    }

    private static void writeFrameUniforms(CommandEncoder commandEncoder, Matrix4fc[] parts, CarPipelines.Inner_rr inner) {
        Std140Builder std140Builder = Std140Builder.intoBuffer(byteBuffer.clear());

        for (int i = 0; i < 24; i++) {
            std140Builder.putMat4f(parts[i]);
        }

        std140Builder.putVec4(inner.sun.x, inner.sun.y, inner.sun.z, inner.sunStrength);
        std140Builder.putVec4(inner.sunColor.x, inner.sunColor.y, inner.sunColor.z, inner.exposure);
        std140Builder.putVec4(inner.skyTop.x, inner.skyTop.y, inner.skyTop.z, inner.build.x);
        std140Builder.putVec4(inner.skyEdge.x, inner.skyEdge.y, inner.skyEdge.z, inner.build.y);
        std140Builder.putVec4(inner.skyLevel, inner.blockLevel, inner.rain, inner.time);
        std140Builder.putVec4(inner.paint.x, inner.paint.y, inner.paint.z, inner.flake);
        std140Builder.putVec4(inner.cabin.x, inner.cabin.y, inner.cabin.z, inner.build.z);
        std140Builder.putVec4(inner.drl, inner.head, inner.tail, inner.brake);
        std140Builder.putVec4(inner.indicatorL, inner.indicatorR, inner.reverse, inner.interior);
        std140Builder.putVec4(inner.screenW, inner.screenH, inner.ssaa, inner.cockpit);
        std140Builder.putVec4(inner.openClear, inner.openSolid, inner.openOn, inner.openInside);
        commandEncoder.writeToBuffer(buffer.slice(), std140Builder.get());
    }

    private CarPipelines() {
    }

    public static void close() {
        for (CarPipelines.Acquire acquire : MAP.values()) {
            acquire.close();
        }

        MAP.clear();
        MAP_2.clear();
        MAP_3.clear();
        if (buffer != null) {
            buffer.close();
        }

        if (byteBuffer != null) {
            MemoryUtil.memFree(byteBuffer);
        }

        buffer = null;
        byteBuffer = null;
        if (textureView != null) {
            textureView.close();
        }

        if (textureView2 != null) {
            textureView2.close();
        }

        if (texture != null) {
            texture.close();
        }

        if (texture2 != null) {
            texture2.close();
        }

        texture2 = null;
        texture = null;
        textureView2 = null;
        textureView = null;
        if (sampler != null) {
            sampler.close();
        }

        sampler = null;
    }

    public static CarPipelines.Acquire acquire(String text) {
        CarPipelines.Acquire acquire = MAP.get(text);
        if (acquire != null) {
            MAP.remove(text);
            MAP.put(text, acquire);
            return acquire;
        } else if (MAP_3.containsKey(text)) {
            return null;
        } else {
            CompletableFuture ifAbsent = MAP_2.computeIfAbsent(text, CarAsset::load);
            if (!ifAbsent.isDone()) {
                return null;
            } else {
                MAP_2.remove(text);

                try {
                    acquire = new CarPipelines.Acquire((CarAsset)ifAbsent.join());
                } catch (RuntimeException runtimeException) {
                    MAP_3.put(text, true);
                    CarModels.LOGGER.error("Realistic Cars could not load {}", text, runtimeException);
                    return null;
                }

                MAP.put(text, acquire);

                while (MAP.size() > 3) {
                    String s = MAP.keySet().iterator().next();
                    MAP.remove(s).close();
                }

                return acquire;
            }
        }
    }

    public static Vector3f linear(int cabinLightArgb, Vector3f vector3f) {
        return vector3f.set(
            (float)Math.pow((double)((float)(cabinLightArgb >> 16 & 0xFF) / 255.0F), 2.2),
            (float)Math.pow((double)((float)(cabinLightArgb >> 8 & 0xFF) / 255.0F), 2.2),
            (float)Math.pow((double)((float)(cabinLightArgb & 0xFF) / 255.0F), 2.2)
        );
    }

    public static void draw(
        CarPipelines.Acquire acquire,
        Matrix4fc[] parts,
        CarPipelines.Inner_rr inner,
        CarReflections carReflections,
        GpuTextureView colorAttachmentView,
        GpuTextureView depthAttachmentView,
        GpuTextureView depthAttachmentView2,
        GpuBufferSlice gpuBufferSlice,
        GpuBuffer gpuBuffer
    ) {
        draw(acquire, parts, inner, carReflections, colorAttachmentView, depthAttachmentView, depthAttachmentView2, gpuBufferSlice, gpuBuffer, false);
    }

    public static void draw(
        CarPipelines.Acquire acquire,
        Matrix4fc[] parts,
        CarPipelines.Inner_rr inner,
        CarReflections carReflections,
        GpuTextureView colorAttachmentView,
        GpuTextureView depthAttachmentView,
        GpuTextureView depthAttachmentView2,
        GpuBufferSlice gpuBufferSlice,
        GpuBuffer gpuBuffer,
        boolean var9
    ) {
        ensureBuffers();
        GpuDevice device = RenderSystem.getDevice();
        boolean flag = var9 && gpuBuffer == null && device.precompilePipeline(RENDER_PIPELINE).isValid() && device.precompilePipeline(OPAQUE_SEEN).isValid();
        RenderPipeline renderPipeline = gpuBuffer != null ? STUDIO_OPAQUE : (flag ? OPAQUE_SEEN : OPAQUE);
        RenderPipeline renderPipeline2 = gpuBuffer != null ? STUDIO_GLASS : GLASS;
        if (device.precompilePipeline(renderPipeline).isValid() && device.precompilePipeline(renderPipeline2).isValid()) {
            CommandEncoder commandEncoder = device.createCommandEncoder();
            writeFrameUniforms(commandEncoder, parts, inner);
            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
            RenderPass renderPass = commandEncoder.createRenderPass(() -> "Realistic Cars vehicle", colorAttachmentView, OptionalInt.of(0), depthAttachmentView, OptionalDouble.of(1.0));

            try {
                renderPass.setVertexBuffer(0, acquire.buffer2);
                renderPass.setIndexBuffer(acquire.buffer3, IndexType.INT);
                if (flag) {
                    renderPass.setPipeline(RENDER_PIPELINE);
                    RenderSystem.bindDefaultUniforms(renderPass);
                    renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                    renderPass.bindTexture("SceneDepth", depthAttachmentView2, gpuSampler);
                    renderPass.setUniform("GarageFrame", buffer);

                    for (CarAsset.Draw draw : acquire.list) {
                        CarAsset.Material material = acquire.asset.materials.get(draw.material());
                        renderPass.setUniform("GarageMaterial", acquire.partSlice(draw.material()));
                        renderPass.bindTexture("BaseTex", acquire.textureOrDefault(material.texBase(), textureView), sampler);
                        renderPass.drawIndexed(draw.baseVertex(), draw.firstIndex(), draw.indexCount(), 1);
                    }
                }

                for (int i = 0; i < 2; i++) {
                    List<CarAsset.Draw> list = i == 0 ? acquire.list : acquire.list2;
                    if (!list.isEmpty()) {
                        renderPass.setPipeline(i == 0 ? renderPipeline : renderPipeline2);
                        if (gpuBuffer == null) {
                            RenderSystem.bindDefaultUniforms(renderPass);
                            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                            renderPass.bindTexture("SceneDepth", depthAttachmentView2, gpuSampler);
                        } else {
                            renderPass.setUniform("StudioCamera", gpuBuffer);
                        }

                        renderPass.setUniform("GarageFrame", buffer);
                        renderPass.bindTexture("Env", carReflections.view(), carReflections.sampler());

                        for (CarAsset.Draw draw : list) {
                            CarAsset.Material material = acquire.asset.materials.get(draw.material());
                            renderPass.setUniform("GarageMaterial", acquire.partSlice(draw.material()));
                            renderPass.bindTexture("BaseTex", acquire.textureOrDefault(material.texBase(), textureView), sampler);
                            renderPass.bindTexture("MrTex", acquire.textureOrDefault(material.texMr(), textureView), sampler);
                            renderPass.bindTexture("NormalTex", acquire.textureOrDefault(material.texNormal(), textureView2), sampler);
                            renderPass.drawIndexed(draw.baseVertex(), draw.firstIndex(), draw.indexCount(), 1);
                        }
                    }
                }
            } catch (Throwable throwable) {
                if (renderPass != null) {
                    try {
                        renderPass.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }
                }

                throw throwable;
            }

            if (renderPass != null) {
                renderPass.close();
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
        private final GpuBuffer buffer2;
        private final GpuBuffer buffer3;
        private final GpuBuffer buffer4;
        private final GpuTexture[] gpuTextures;
        private final GpuTextureView[] gpuTextureViews;
        private final int intValue;
        private final List<CarAsset.Draw> list = new ArrayList<>();
        private final List<CarAsset.Draw> list2 = new ArrayList<>();

        public GpuTextureView groundView() {
            return this.gpuTextureViews[this.asset.groundTexture];
        }

        private GpuBufferSlice partSlice(int var1) {
            return this.buffer4.slice((long)(var1 * this.intValue), 64L);
        }

        private GpuTextureView textureOrDefault(int var1, GpuTextureView textureView) {
            return var1 >= 0 ? this.gpuTextureViews[var1] : textureView;
        }

        public Acquire(CarAsset asset) {
            this.asset = asset;
            GpuDevice device = RenderSystem.getDevice();
            this.buffer2 = device.createBuffer(() -> "Realistic Cars vehicle vertices", 32, asset.vertices);
            this.buffer3 = device.createBuffer(() -> "Realistic Cars vehicle indices", 64, asset.indices);
            CommandEncoder commandEncoder = device.createCommandEncoder();
            this.gpuTextures = new GpuTexture[asset.images.size()];
            this.gpuTextureViews = new GpuTextureView[asset.images.size()];

            for (int i = 0; i < this.gpuTextures.length; i++) {
                CarAsset.Image image = asset.images.get(i);
                this.gpuTextures[i] = device.createTexture(
                    () -> "Realistic Cars vehicle texture",
                    5,
                    TextureFormat.RGBA8,
                    image.width,
                    image.height,
                    1,
                    image.levels.length
                );
                int width = image.width;
                int height = image.height;

                for (int l = 0; l < image.levels.length; l++) {
                    commandEncoder.writeToTexture(this.gpuTextures[i], image.levels[l], Format.RGBA, l, 0, 0, 0, width, height);
                    width = Math.max(1, width >> 1);
                    height = Math.max(1, height >> 1);
                }

                this.gpuTextureViews[i] = device.createTextureView(this.gpuTextures[i]);
            }

            int uniformOffsetAlignment = Math.max(1, device.getUniformOffsetAlignment());
            this.intValue = (64 + uniformOffsetAlignment - 1) / uniformOffsetAlignment * uniformOffsetAlignment;
            ByteBuffer buffer = MemoryUtil.memAlloc(this.intValue * asset.materials.size());

            try {
                for (int j1 = 0; j1 < asset.materials.size(); j1++) {
                    CarAsset.Material material = asset.materials.get(j1);
                    buffer.position(j1 * this.intValue);
                    buffer.limit(buffer.position() + 64);
                    Std140Builder.intoBuffer(buffer.slice().order(ByteOrder.nativeOrder()))
                        .putVec4(
                            material.base()[0],
                            material.base()[1],
                            material.base()[2],
                            material.base().length > 3 ? material.base()[3] : 1.0F
                        )
                        .putVec4(material.metal(), material.rough(), material.coat(), material.normalScale())
                        .putVec4(material.emissive()[0], material.emissive()[1], material.emissive()[2], material.gain())
                        .putVec4((float)material.cls(), material.tint(), (float)material.alpha(), material.cutoff());
                    buffer.limit(buffer.capacity());
                }

                buffer.position(0);
                this.buffer4 = device.createBuffer(() -> "Realistic Cars vehicle materials", 128, buffer);
            } finally {
                MemoryUtil.memFree(buffer);
            }

            for (CarAsset.Draw draw : asset.draws) {
                (asset.materials.get(draw.material()).alpha() == 2 ? this.list2 : this.list).add(draw);
            }

            asset.releaseCpu();
        }

        public void close() {
            this.buffer2.close();
            this.buffer3.close();
            this.buffer4.close();

            for (GpuTextureView gpuTextureView : this.gpuTextureViews) {
                gpuTextureView.close();
            }

            for (GpuTexture gpuTexture : this.gpuTextures) {
                gpuTexture.close();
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

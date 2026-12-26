package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.ShapeIndexBuffer;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Window;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gl.MappableRingBuffer;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.BuiltBuffer.DrawParameters;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import zelesta.hud.ZelestaHud;
import zelesta.hud.render.gpu.BlendMode;
import zelesta.mixins.DrawContextAccessor;

@Environment(EnvType.CLIENT)
public final class GuiPrimitives {
    private static final Matrix4f MATRIX4F = new Matrix4f().setTranslation(0.0F, 0.0F, -11000.0F);
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f();
    private static final Matrix4f MATRIX4F_2 = new Matrix4f();
    public static final RenderPipeline MARKER = RenderPipeline.builder(new Snippet[0])
        .withLocation(Identifier.of("zelesta", "pipeline/gui_marker"))
        .withVertexShader("core/position")
        .withFragmentShader("core/position")
        .withVertexFormat(VertexFormats.POSITION, DrawMode.QUADS)
        .build();
    private static final Int2ObjectSortedMap<List<GuiPrimitives.RunAt>> INT2_OBJECT_SORTED_MAP = new Int2ObjectAVLTreeMap();
    private static List<GuiPrimitives.RunAt> list = new ArrayList<>();
    private static final Map<VertexFormat, MappableRingBuffer> MAP = new HashMap<>();
    private static final Map<VertexFormat, MappableRingBuffer> MAP_2 = new IdentityHashMap<>();
    private static boolean flag;
    private static ByteBuffer byteBuffer;
    private static ByteBuffer byteBuffer2 = ByteBuffer.allocateDirect(262144).order(ByteOrder.nativeOrder());
    private static int intValue;
    private static int frame2;
    private static GpuBufferSlice gpuBufferSlice;
    private static boolean canShare;
    private static RenderPass renderPass;

    private GuiPrimitives() {
    }

    public static void run(List<GuiPrimitives.RunAt> list, Framebuffer framebuffer) {
        try {
            prepareRuns();
            renderRuns(list, framebuffer);
        } catch (RuntimeException runtimeException) {
            ZelestaHud.LOGGER.error("[zelesta] GUI drawing error", runtimeException);
        }
    }

    public static void add(GuiRenderState state, ScreenRect scissor, KawaseBlur shader, BlendMode normal, BufferBuilder bufferBuilder, GuiPrimitives.SetPosition setPosition) {
        BuiltBuffer builtBuffer = bufferBuilder.endNullable();
        if (builtBuffer != null) {
            BuiltBuffer builtBuffer2 = builtBuffer;

            try {
                submit(state, scissor, shader, normal, builtBuffer, setPosition);
            } catch (Throwable throwable) {
                if (builtBuffer != null) {
                    try {
                        builtBuffer2.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }
                }

                throw throwable;
            }

            if (builtBuffer != null) {
                builtBuffer.close();
            }
        }
    }

    public static void add(DrawContext penalizedPathLength, KawaseBlur kawaseBlur, BlendMode normal, BufferBuilder bufferBuilder) {
        add(penalizedPathLength, kawaseBlur, normal, bufferBuilder, null);
    }

    public static void add(DrawContext context, KawaseBlur shader, BlendMode blend, BuiltBuffer builtBuffer, GuiPrimitives.SetPosition setPosition) {
        submit(context.state, ((DrawContextAccessor)context).night$scissorStack().peekLast(), shader, blend, builtBuffer, setPosition);
    }

    public static void add(DrawContext penalizedPathLength, KawaseBlur text, BlendMode normal, BufferBuilder bufferBuilder, GuiPrimitives.SetPosition setPosition) {
        add(penalizedPathLength.state, ((DrawContextAccessor)penalizedPathLength).night$scissorStack().peekLast(), text, normal, bufferBuilder, setPosition);
    }

    public static boolean isShared(RenderPass renderPass2) {
        return renderPass2 != null && renderPass2 == renderPass;
    }

    public static BufferBuilder beginPhase(KawaseBlur text) {
        return Tessellator.getInstance().begin(text.mode(), text.vertexFormat());
    }

    public static Matrix4f pose(DrawContext penalizedPathLength) {
        return pose(penalizedPathLength.getMatrices());
    }

    public static Matrix4f pose(Matrix3x2fc matrix) {
        return new Matrix4f(matrix.m00(), matrix.m01(), 0.0F, 0.0F, matrix.m10(), matrix.m11(), 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, matrix.m20(), matrix.m21(), 0.0F, 1.0F);
    }

    public static void beginSharedPass(int var0, int var1) {
        try {
            prepareRuns();
            ObjectIterator runtimeexception = INT2_OBJECT_SORTED_MAP.subMap(var0, var1).values().iterator();

            while (runtimeexception.hasNext()) {
                List<GuiPrimitives.RunAt> list = (List<GuiPrimitives.RunAt>)runtimeexception.next();

                for (GuiPrimitives.RunAt runAt : list) {
                    if (runAt.setPosition == null) {
                        uploadUniforms(runAt);
                    }
                }
            }
        } catch (RuntimeException runtimeException) {
            ZelestaHud.LOGGER.error("[zelesta] GUI drawing error", runtimeException);
        }

        canShare = canShare();
    }

    public static void endSharedPass() {
        canShare = false;
        closeSharedPass();
    }

    public static void onRecordMesh(RenderPipeline renderPipeline, int preparationCount) {
        if (renderPipeline == MARKER && !list.isEmpty()) {
            INT2_OBJECT_SORTED_MAP.put(preparationCount, list);
            list = new ArrayList<>();
        }
    }

    public static void onGuiRendered() {
        INT2_OBJECT_SORTED_MAP.clear();
        list.clear();
        flag = false;
        gpuBufferSlice = null;
    }

    public static void closeSharedPass() {
        RenderPass renderPass2 = renderPass;
        renderPass = null;
        if (renderPass2 != null) {
            renderPass2.close();
        }
    }

    public static void enableScissor(ScreenRect scissor, RenderPass renderPass) {
        Window window = MinecraftClient.getInstance().getWindow();
        int scaleFactor = window.getScaleFactor();
        int j = scissor.getLeft() * scaleFactor;
        int k = window.getHeight() - scissor.getBottom() * scaleFactor;
        renderPass.enableScissor(j, k, Math.max(0, scissor.width() * scaleFactor), Math.max(0, scissor.height() * scaleFactor));
    }

    public static void endFrame() {
        for (MappableRingBuffer mappableRingBuffer : MAP_2.values()) {
            mappableRingBuffer.rotate();
        }

        MAP_2.clear();
        intValue = 0;
        frame2++;
    }

    public static List<GuiPrimitives.RunAt> runAt(int var0) {
        return INT2_OBJECT_SORTED_MAP.isEmpty() ? null : (List)INT2_OBJECT_SORTED_MAP.get(var0);
    }

    private static void prepareRuns() {
        if (!flag) {
            flag = true;
            gpuBufferSlice = RenderSystem.getDynamicUniforms().write(MATRIX4F, VECTOR4F, VECTOR3F, MATRIX4F_2);
            Object2IntOpenHashMap<VertexFormat> object2IntOpenHashMap = new Object2IntOpenHashMap<>();
            Object2IntOpenHashMap<DrawMode> object2IntOpenHashMap2 = new Object2IntOpenHashMap<>();
            ObjectIterator commandencoder = INT2_OBJECT_SORTED_MAP.values().iterator();

            while (commandencoder.hasNext()) {
                List<GuiPrimitives.RunAt> list = (List<GuiPrimitives.RunAt>)commandencoder.next();

                for (GuiPrimitives.RunAt runAt : list) {
                    object2IntOpenHashMap.addTo(runAt.shader.vertexFormat(), runAt.bytes);
                    object2IntOpenHashMap2.addTo(runAt.shader.mode(), runAt.getIndexCount);
                }
            }

            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

            for (var entry : object2IntOpenHashMap.object2IntEntrySet()) {
                VertexFormat vertexFormat = (VertexFormat)entry.getKey();
                int intValue = entry.getIntValue();
                MappableRingBuffer mappableRingBuffer = MAP.get(vertexFormat);
                if (mappableRingBuffer == null || mappableRingBuffer.size() < intValue) {
                    if (mappableRingBuffer != null) {
                        mappableRingBuffer.close();
                    }

                    int j = Math.max(65536, Integer.highestOneBit(intValue - 1) << 1);
                    mappableRingBuffer = new MappableRingBuffer(() -> "zelesta GUI vertices " + vertexFormat, 42, j);
                    MAP.put(vertexFormat, mappableRingBuffer);
                }

                MAP_2.put(vertexFormat, mappableRingBuffer);
                if (byteBuffer == null || byteBuffer.capacity() < intValue) {
                    byteBuffer = ByteBuffer.allocateDirect(Math.max(65536, Integer.highestOneBit(intValue - 1) << 1)).order(ByteOrder.nativeOrder());
                }

                byteBuffer.clear();
                ObjectIterator objectIterator = INT2_OBJECT_SORTED_MAP.values().iterator();

                while (objectIterator.hasNext()) {
                    List<GuiPrimitives.RunAt> list = (List<GuiPrimitives.RunAt>)objectIterator.next();

                    for (GuiPrimitives.RunAt runAt : list) {
                        if (runAt.shader.vertexFormat() == vertexFormat) {
                            runAt.baseVertex = byteBuffer.position() / vertexFormat.getVertexSize();
                            byteBuffer.put(byteBuffer.position(), byteBuffer2, runAt.at, runAt.bytes);
                            byteBuffer.position(byteBuffer.position() + runAt.bytes);
                        }
                    }
                }

                byteBuffer.flip();
                commandEncoder.writeToBuffer(mappableRingBuffer.getBlocking().slice(0L, (long)intValue), byteBuffer);
            }

            for (var entry : object2IntOpenHashMap2.object2IntEntrySet()) {
                if (entry.getIntValue() > 0) {
                    RenderSystem.getSequentialBuffer((DrawMode)entry.getKey()).getIndexBuffer(entry.getIntValue());
                }
            }
        }
    }

    private static void renderRuns(List<GuiPrimitives.RunAt> list, Framebuffer framebuffer) {
        int i = list.size();

        for (int j = 0; j < i; j++) {
            GuiPrimitives.RunAt runAt = list.get(j);
            if (runAt.setPosition != null) {
                closeSharedPass();
                runAt.setPosition.run(runAt);
                uploadUniforms(runAt);
            }
        }

        boolean flagx = false;

        for (int j1 = 0; j1 < i; j1++) {
            if (!list.get(j1).skippedChunkCount) {
                flagx = true;
                break;
            }
        }

        if (flagx) {
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : framebuffer.getColorAttachmentView();
            RenderPass renderPass = sharedPass(
                () -> commandEncoder.createRenderPass(
                        () -> "zelesta GUI", gpuTextureView, OptionalInt.empty(), framebuffer.useDepthAttachment ? framebuffer.getDepthAttachmentView() : null, OptionalDouble.empty()
                    )
            );

            try {
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                int k = 0;

                while (k < i) {
                    GuiPrimitives.RunAt runAt = list.get(k);
                    if (runAt.skippedChunkCount) {
                        k++;
                    } else {
                        int getIndexCount = runAt.getIndexCount;

                        int i1;
                        for (i1 = k + 1; i1 < i && canMerge(list.get(i1 - 1), list.get(i1)); i1++) {
                            getIndexCount += list.get(i1).getIndexCount;
                        }

                        drawRun(renderPass, runAt, getIndexCount);
                        k = i1;
                    }
                }
            } finally {
                if (!isShared(renderPass)) {
                    renderPass.close();
                }
            }
        }
    }

    private static void drawRun(RenderPass renderPass, GuiPrimitives.RunAt runAt, int getIndexCount) {
        renderPass.setPipeline(runAt.shader.pipeline(runAt.blend));
        if (runAt.map != null) {
            renderPass.setUniform("MineeParams", runAt.map);
        }

        for (java.util.Map.Entry entry : runAt.textures.entrySet()) {
            renderPass.bindTexture(
                (String)entry.getKey(), ((KawaseBlur.CurrentTexture)entry.getValue()).view(), ((KawaseBlur.CurrentTexture)entry.getValue()).sampler()
            );
        }

        if (runAt.scissor != null) {
            enableScissor(runAt.scissor, renderPass);
        } else {
            renderPass.disableScissor();
        }

        renderPass.setVertexBuffer(0, MAP.get(runAt.shader.vertexFormat()).getBlocking());
        ShapeIndexBuffer sequentialBuffer = RenderSystem.getSequentialBuffer(runAt.shader.mode());
        renderPass.setIndexBuffer(sequentialBuffer.getIndexBuffer(getIndexCount), sequentialBuffer.getIndexType());
        renderPass.drawIndexed(runAt.baseVertex, 0, getIndexCount, 1);
    }

    public static void scissor(DrawContext penalizedPathLength, int x, int y, int x2, int y2) {
        penalizedPathLength.getMatrices().pushMatrix();
        penalizedPathLength.getMatrices().identity();
        penalizedPathLength.enableScissor(x, y, x2, y2);
        penalizedPathLength.getMatrices().popMatrix();
    }

    private static boolean isReady(GuiPrimitives.RunAt runAt) {
        if (!runAt.shader.ready(runAt.blend)) {
            return false;
        } else {
            for (String sampler : runAt.shader.getSamplers()) {
                KawaseBlur.CurrentTexture currentTexture = runAt.textures.get(sampler);
                if (currentTexture == null || currentTexture.view() == null) {
                    return false;
                }
            }

            return true;
        }
    }

    private static boolean canMerge(GuiPrimitives.RunAt runAt, GuiPrimitives.RunAt runAt2) {
        DrawMode mode = runAt.shader.mode();
        return !runAt2.skippedChunkCount
            && !runAt.skippedChunkCount
            && runAt.shader == runAt2.shader
            && runAt.blend == runAt2.blend
            && (mode == DrawMode.QUADS || mode == DrawMode.TRIANGLES)
            && runAt2.baseVertex == runAt.baseVertex + runAt.vertexCount
            && Objects.equals(runAt.scissor, runAt2.scissor)
            && Objects.equals(runAt.map, runAt2.map)
            && runAt.textures.equals(runAt2.textures);
    }

    public static boolean canShare() {
        return RenderSystem.outputColorTextureOverride == null;
    }

    private static void uploadUniforms(GuiPrimitives.RunAt runAt) {
        if (!runAt.skippedChunkCount && runAt.frame == frame2 && isReady(runAt)) {
            runAt.map = runAt.shader.blockSize() == 0 ? null : runAt.shader.upload(byteBuffer2, runAt.valuesAt);
        } else {
            runAt.skippedChunkCount = true;
        }
    }

    public static RenderPass sharedPass(Supplier<RenderPass> supplier) {
        if (!canShare) {
            return supplier.get();
        } else {
            if (renderPass == null) {
                renderPass = supplier.get();
            }

            return renderPass;
        }
    }

    public static boolean hasRuns() {
        return !INT2_OBJECT_SORTED_MAP.isEmpty();
    }

    private static void submit(GuiRenderState state, ScreenRect scissor, KawaseBlur shader, BlendMode blend, BuiltBuffer builtBuffer, GuiPrimitives.SetPosition setPosition) {
        DrawParameters drawParameters = builtBuffer.getDrawParameters();
        if (drawParameters.format() == shader.vertexFormat() && drawParameters.mode() == shader.mode()) {
            ByteBuffer buffer = builtBuffer.getBuffer();
            int vertexSize = drawParameters.format().getVertexSize();
            int bytes = buffer.remaining();
            int k = buffer.position();
            float maxValue = Float.MAX_VALUE;
            float maxValue2 = Float.MAX_VALUE;
            float f2 = -Float.MAX_VALUE;
            float f3 = -Float.MAX_VALUE;

            for (int l = 0; l < bytes; l += vertexSize) {
                float f4 = buffer.getFloat(k + l);
                float f5 = buffer.getFloat(k + l + 4);
                maxValue = Math.min(maxValue, f4);
                maxValue2 = Math.min(maxValue2, f5);
                f2 = Math.max(f2, f4);
                f3 = Math.max(f3, f5);
            }

            if (f2 > maxValue && f3 > maxValue2) {
                int maxValue3 = (int)Math.floor((double)maxValue);
                int maxValue4 = (int)Math.floor((double)maxValue2);
                ScreenRect bounds = new ScreenRect(maxValue3, maxValue4, Math.max(1, (int)Math.ceil((double)f2) - maxValue3), Math.max(1, (int)Math.ceil((double)f3) - maxValue4));
                if (scissor != null) {
                    bounds = scissor.intersection(bounds);
                    if (bounds == null) {
                        return;
                    }
                }

                int at = reserve(bytes + shader.blockSize() + 16);
                byteBuffer2.put(at, buffer, k, bytes);
                int valuesAt = at + bytes + 15 & -16;
                shader.storeValues(byteBuffer2, valuesAt);
                state.addSimpleElement(
                    new GuiPrimitives.RunAt(
                        shader, blend, at, bytes, drawParameters.vertexCount(), drawParameters.indexCount(), valuesAt, shader.snapshotTextures(), scissor, bounds, setPosition
                    )
                );
            }
        } else {
            throw new IllegalArgumentException("Mesh " + drawParameters.format() + "/" + drawParameters.mode() + " does not match shader " + shader.name());
        }
    }

    private static int reserve(int var0) {
        int i = intValue;
        intValue = i + var0 + 15 & -16;
        if (intValue > byteBuffer2.capacity()) {
            ByteBuffer buffer = ByteBuffer.allocateDirect(Integer.highestOneBit(intValue) << 1).order(ByteOrder.nativeOrder());
            buffer.put(0, byteBuffer2, 0, i);
            byteBuffer2 = buffer;
        }

        return i;
    }

    @Environment(EnvType.CLIENT)
    public static final class RunAt implements SimpleGuiElementRenderState {
        public final KawaseBlur shader;
        public final BlendMode blend;
        public final int frame = GuiPrimitives.frame2;
        public final int at;
        public final int bytes;
        public final int vertexCount;
        public final int getIndexCount;
        public final int valuesAt;
        public final Map<String, KawaseBlur.CurrentTexture> textures;
        public final ScreenRect scissor;
        public final ScreenRect bounds;
        public final GuiPrimitives.SetPosition setPosition;
        public int baseVertex;
        public boolean skippedChunkCount;
        public GpuBufferSlice map;

        public RunAt(
            KawaseBlur shader,
            BlendMode blend,
            int at,
            int bytes,
            int vertexCount,
            int getIndexCount,
            int valuesAt,
            Map<String, KawaseBlur.CurrentTexture> snapshotTextures,
            ScreenRect scissor,
            ScreenRect bounds,
            GuiPrimitives.SetPosition setPosition
        ) {
            this.shader = shader;
            this.blend = blend;
            this.at = at;
            this.bytes = bytes;
            this.vertexCount = vertexCount;
            this.getIndexCount = getIndexCount;
            this.valuesAt = valuesAt;
            this.textures = (Map<String, KawaseBlur.CurrentTexture>)(setPosition == null ? snapshotTextures : new LinkedHashMap<>(snapshotTextures));
            this.scissor = scissor;
            this.bounds = bounds;
            this.setPosition = setPosition;
        }

        public void skip() {
            this.skippedChunkCount = true;
        }

        public ScreenRect getArea() {
            return this.bounds;
        }

        public void texture(String text, GpuTextureView view, GpuSampler linear) {
            this.textures.put(text, new KawaseBlur.CurrentTexture(view, linear));
        }

        public void setupVertices(VertexConsumer consumer) {
            GuiPrimitives.list.add(this);

            for (int i = 0; i < 4; i++) {
                consumer.vertex(0.0F, 0.0F, 0.0F);
            }
        }

        public RenderPipeline pipeline() {
            return GuiPrimitives.MARKER;
        }

        public TextureSetup textureSetup() {
            return TextureSetup.empty();
        }

        public ScreenRect bounds() {
            return this.bounds;
        }

        public ScreenRect scissorArea() {
            return this.scissor;
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface SetPosition {
        void run(GuiPrimitives.RunAt runAt);
    }
}

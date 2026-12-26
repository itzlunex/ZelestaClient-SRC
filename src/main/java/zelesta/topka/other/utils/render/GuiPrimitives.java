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
    private static int intValue2;
    private static GpuBufferSlice gpuBufferSlice;
    private static boolean flag2;
    private static RenderPass renderPass;

    private GuiPrimitives() {
    }

    public static void run(List<GuiPrimitives.RunAt> var0, Framebuffer var1) {
        try {
            priv_paz();
            priv_waz(var0, var1);
        } catch (RuntimeException var3) {
            ZelestaHud.LOGGER.error("[zelesta] GUI drawing error", var3);
        }
    }

    public static void add(GuiRenderState var0, ScreenRect var1, KawaseBlur var2, BlendMode var3, BufferBuilder var4, GuiPrimitives.SetPosition var5) {
        BuiltBuffer builtbuffer = var4.endNullable();
        if (builtbuffer != null) {
            BuiltBuffer builtbuffer1 = builtbuffer;

            try {
                priv_gaz(var0, var1, var2, var3, builtbuffer, var5);
            } catch (Throwable var11) {
                if (builtbuffer != null) {
                    try {
                        builtbuffer1.close();
                    } catch (Throwable var10) {
                        var11.addSuppressed(var10);
                    }
                }

                throw var11;
            }

            if (builtbuffer != null) {
                builtbuffer.close();
            }
        }
    }

    public static void add(DrawContext var0, KawaseBlur var1, BlendMode var2, BufferBuilder var3) {
        add(var0, var1, var2, var3, null);
    }

    public static void add(DrawContext var0, KawaseBlur var1, BlendMode var2, BuiltBuffer var3, GuiPrimitives.SetPosition var4) {
        priv_gaz(var0.state, ((DrawContextAccessor)var0).night$scissorStack().peekLast(), var1, var2, var3, var4);
    }

    public static void add(DrawContext var0, KawaseBlur var1, BlendMode var2, BufferBuilder var3, GuiPrimitives.SetPosition var4) {
        add(var0.state, ((DrawContextAccessor)var0).night$scissorStack().peekLast(), var1, var2, var3, var4);
    }

    public static boolean isShared(RenderPass var0) {
        return var0 != null && var0 == renderPass;
    }

    public static BufferBuilder beginPhase(KawaseBlur var0) {
        return Tessellator.getInstance().begin(var0.mode(), var0.vertexFormat());
    }

    public static Matrix4f pose(DrawContext var0) {
        return pose(var0.getMatrices());
    }

    public static Matrix4f pose(Matrix3x2fc var0) {
        return new Matrix4f(var0.m00(), var0.m01(), 0.0F, 0.0F, var0.m10(), var0.m11(), 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, var0.m20(), var0.m21(), 0.0F, 1.0F);
    }

    public static void beginSharedPass(int var0, int var1) {
        try {
            priv_paz();
            ObjectIterator runtimeexception = INT2_OBJECT_SORTED_MAP.subMap(var0, var1).values().iterator();

            while (runtimeexception.hasNext()) {
                List<GuiPrimitives.RunAt> listx = (List<GuiPrimitives.RunAt>)runtimeexception.next();

                for (GuiPrimitives.RunAt guiprimitives$runat : listx) {
                    if (guiprimitives$runat.setPosition == null) {
                        priv_laz(guiprimitives$runat);
                    }
                }
            }
        } catch (RuntimeException var6) {
            ZelestaHud.LOGGER.error("[zelesta] GUI drawing error", var6);
        }

        flag2 = canShare();
    }

    public static void endSharedPass() {
        flag2 = false;
        closeSharedPass();
    }

    public static void onRecordMesh(RenderPipeline var0, int var1) {
        if (var0 == MARKER && !list.isEmpty()) {
            INT2_OBJECT_SORTED_MAP.put(var1, list);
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
        RenderPass renderpass = renderPass;
        renderPass = null;
        if (renderpass != null) {
            renderpass.close();
        }
    }

    public static void enableScissor(ScreenRect var0, RenderPass var1) {
        Window window = MinecraftClient.getInstance().getWindow();
        int i = window.getScaleFactor();
        int j = var0.getLeft() * i;
        int k = window.getHeight() - var0.getBottom() * i;
        var1.enableScissor(j, k, Math.max(0, var0.width() * i), Math.max(0, var0.height() * i));
    }

    public static void endFrame() {
        for (MappableRingBuffer mappableringbuffer : MAP_2.values()) {
            mappableringbuffer.rotate();
        }

        MAP_2.clear();
        intValue = 0;
        intValue2++;
    }

    public static List<GuiPrimitives.RunAt> runAt(int var0) {
        return INT2_OBJECT_SORTED_MAP.isEmpty() ? null : (List)INT2_OBJECT_SORTED_MAP.get(var0);
    }

    private static void priv_paz() {
        if (!flag) {
            flag = true;
            gpuBufferSlice = RenderSystem.getDynamicUniforms().write(MATRIX4F, VECTOR4F, VECTOR3F, MATRIX4F_2);
            Object2IntOpenHashMap<VertexFormat> object2intopenhashmap = new Object2IntOpenHashMap<>();
            Object2IntOpenHashMap<DrawMode> object2intopenhashmap1 = new Object2IntOpenHashMap<>();
            ObjectIterator commandencoder = INT2_OBJECT_SORTED_MAP.values().iterator();

            while (commandencoder.hasNext()) {
                List<GuiPrimitives.RunAt> listx = (List<GuiPrimitives.RunAt>)commandencoder.next();

                for (GuiPrimitives.RunAt guiprimitives$runat : listx) {
                    object2intopenhashmap.addTo(guiprimitives$runat.shader.vertexFormat(), guiprimitives$runat.bytes);
                    object2intopenhashmap1.addTo(guiprimitives$runat.shader.mode(), guiprimitives$runat.getIndexCount);
                }
            }

            CommandEncoder commandencoderx = RenderSystem.getDevice().createCommandEncoder();

            for (var entry : object2intopenhashmap.object2IntEntrySet()) {
                VertexFormat vertexformat = (VertexFormat)entry.getKey();
                int i = entry.getIntValue();
                MappableRingBuffer mappableringbuffer = MAP.get(vertexformat);
                if (mappableringbuffer == null || mappableringbuffer.size() < i) {
                    if (mappableringbuffer != null) {
                        mappableringbuffer.close();
                    }

                    int j = Math.max(65536, Integer.highestOneBit(i - 1) << 1);
                    mappableringbuffer = new MappableRingBuffer(() -> "zelesta GUI vertices " + vertexformat, 42, j);
                    MAP.put(vertexformat, mappableringbuffer);
                }

                MAP_2.put(vertexformat, mappableringbuffer);
                if (byteBuffer == null || byteBuffer.capacity() < i) {
                    byteBuffer = ByteBuffer.allocateDirect(Math.max(65536, Integer.highestOneBit(i - 1) << 1)).order(ByteOrder.nativeOrder());
                }

                byteBuffer.clear();
                ObjectIterator var18 = INT2_OBJECT_SORTED_MAP.values().iterator();

                while (var18.hasNext()) {
                    List<GuiPrimitives.RunAt> list1 = (List<GuiPrimitives.RunAt>)var18.next();

                    for (GuiPrimitives.RunAt guiprimitives$runat1 : list1) {
                        if (guiprimitives$runat1.shader.vertexFormat() == vertexformat) {
                            guiprimitives$runat1.baseVertex = byteBuffer.position() / vertexformat.getVertexSize();
                            byteBuffer.put(byteBuffer.position(), byteBuffer2, guiprimitives$runat1.at, guiprimitives$runat1.bytes);
                            byteBuffer.position(byteBuffer.position() + guiprimitives$runat1.bytes);
                        }
                    }
                }

                byteBuffer.flip();
                commandencoderx.writeToBuffer(mappableringbuffer.getBlocking().slice(0L, (long)i), byteBuffer);
            }

            for (var entry1 : object2intopenhashmap1.object2IntEntrySet()) {
                if (entry1.getIntValue() > 0) {
                    RenderSystem.getSequentialBuffer((DrawMode)entry1.getKey()).getIndexBuffer(entry1.getIntValue());
                }
            }
        }
    }

    private static void priv_waz(List<GuiPrimitives.RunAt> var0, Framebuffer var1) {
        int i = var0.size();

        for (int j = 0; j < i; j++) {
            GuiPrimitives.RunAt guiprimitives$runat = var0.get(j);
            if (guiprimitives$runat.setPosition != null) {
                closeSharedPass();
                guiprimitives$runat.setPosition.run(guiprimitives$runat);
                priv_laz(guiprimitives$runat);
            }
        }

        boolean flagx = false;

        for (int j1 = 0; j1 < i; j1++) {
            if (!var0.get(j1).skippedChunkCount) {
                flagx = true;
                break;
            }
        }

        if (flagx) {
            CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
            GpuTextureView gputextureview = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : var1.getColorAttachmentView();
            RenderPass renderpass = sharedPass(
                () -> commandencoder.createRenderPass(
                        () -> "zelesta GUI", gputextureview, OptionalInt.empty(), var1.useDepthAttachment ? var1.getDepthAttachmentView() : null, OptionalDouble.empty()
                    )
            );

            try {
                RenderSystem.bindDefaultUniforms(renderpass);
                renderpass.setUniform("DynamicTransforms", gpuBufferSlice);
                int k = 0;

                while (k < i) {
                    GuiPrimitives.RunAt guiprimitives$runat1 = var0.get(k);
                    if (guiprimitives$runat1.skippedChunkCount) {
                        k++;
                    } else {
                        int l = guiprimitives$runat1.getIndexCount;

                        int i1;
                        for (i1 = k + 1; i1 < i && priv_maz(var0.get(i1 - 1), var0.get(i1)); i1++) {
                            l += var0.get(i1).getIndexCount;
                        }

                        priv_naz(renderpass, guiprimitives$runat1, l);
                        k = i1;
                    }
                }
            } finally {
                if (!isShared(renderpass)) {
                    renderpass.close();
                }
            }
        }
    }

    private static void priv_naz(RenderPass var0, GuiPrimitives.RunAt var1, int var2) {
        var0.setPipeline(var1.shader.pipeline(var1.blend));
        if (var1.map != null) {
            var0.setUniform("MineeParams", var1.map);
        }

        for (java.util.Map.Entry entry : var1.textures.entrySet()) {
            var0.bindTexture(
                (String)entry.getKey(), ((KawaseBlur.CurrentTexture)entry.getValue()).view(), ((KawaseBlur.CurrentTexture)entry.getValue()).sampler()
            );
        }

        if (var1.scissor != null) {
            enableScissor(var1.scissor, var0);
        } else {
            var0.disableScissor();
        }

        var0.setVertexBuffer(0, MAP.get(var1.shader.vertexFormat()).getBlocking());
        ShapeIndexBuffer shapeindexbuffer = RenderSystem.getSequentialBuffer(var1.shader.mode());
        var0.setIndexBuffer(shapeindexbuffer.getIndexBuffer(var2), shapeindexbuffer.getIndexType());
        var0.drawIndexed(var1.baseVertex, 0, var2, 1);
    }

    public static void scissor(DrawContext var0, int var1, int var2, int var3, int var4) {
        var0.getMatrices().pushMatrix();
        var0.getMatrices().identity();
        var0.enableScissor(var1, var2, var3, var4);
        var0.getMatrices().popMatrix();
    }

    private static boolean priv_yaz(GuiPrimitives.RunAt var0) {
        if (!var0.shader.ready(var0.blend)) {
            return false;
        } else {
            for (String s : var0.shader.getSamplers()) {
                KawaseBlur.CurrentTexture kawaseblur$currenttexture = var0.textures.get(s);
                if (kawaseblur$currenttexture == null || kawaseblur$currenttexture.view() == null) {
                    return false;
                }
            }

            return true;
        }
    }

    private static boolean priv_maz(GuiPrimitives.RunAt var0, GuiPrimitives.RunAt var1) {
        DrawMode drawmode = var0.shader.mode();
        return !var1.skippedChunkCount
            && !var0.skippedChunkCount
            && var0.shader == var1.shader
            && var0.blend == var1.blend
            && (drawmode == DrawMode.QUADS || drawmode == DrawMode.TRIANGLES)
            && var1.baseVertex == var0.baseVertex + var0.vertexCount
            && Objects.equals(var0.scissor, var1.scissor)
            && Objects.equals(var0.map, var1.map)
            && var0.textures.equals(var1.textures);
    }

    public static boolean canShare() {
        return RenderSystem.outputColorTextureOverride == null;
    }

    private static void priv_laz(GuiPrimitives.RunAt var0) {
        if (!var0.skippedChunkCount && var0.frame == intValue2 && priv_yaz(var0)) {
            var0.map = var0.shader.blockSize() == 0 ? null : var0.shader.upload(byteBuffer2, var0.valuesAt);
        } else {
            var0.skippedChunkCount = true;
        }
    }

    public static RenderPass sharedPass(Supplier<RenderPass> var0) {
        if (!flag2) {
            return var0.get();
        } else {
            if (renderPass == null) {
                renderPass = var0.get();
            }

            return renderPass;
        }
    }

    public static boolean hasRuns() {
        return !INT2_OBJECT_SORTED_MAP.isEmpty();
    }

    private static void priv_gaz(GuiRenderState var0, ScreenRect var1, KawaseBlur var2, BlendMode var3, BuiltBuffer var4, GuiPrimitives.SetPosition var5) {
        DrawParameters drawparameters = var4.getDrawParameters();
        if (drawparameters.format() == var2.vertexFormat() && drawparameters.mode() == var2.mode()) {
            ByteBuffer bytebuffer = var4.getBuffer();
            int i = drawparameters.format().getVertexSize();
            int j = bytebuffer.remaining();
            int k = bytebuffer.position();
            float f = Float.MAX_VALUE;
            float f1 = Float.MAX_VALUE;
            float f2 = -Float.MAX_VALUE;
            float f3 = -Float.MAX_VALUE;

            for (int l = 0; l < j; l += i) {
                float f4 = bytebuffer.getFloat(k + l);
                float f5 = bytebuffer.getFloat(k + l + 4);
                f = Math.min(f, f4);
                f1 = Math.min(f1, f5);
                f2 = Math.max(f2, f4);
                f3 = Math.max(f3, f5);
            }

            if (f2 > f && f3 > f1) {
                int k1 = (int)Math.floor((double)f);
                int l1 = (int)Math.floor((double)f1);
                ScreenRect screenrect = new ScreenRect(k1, l1, Math.max(1, (int)Math.ceil((double)f2) - k1), Math.max(1, (int)Math.ceil((double)f3) - l1));
                if (var1 != null) {
                    screenrect = var1.intersection(screenrect);
                    if (screenrect == null) {
                        return;
                    }
                }

                int i1 = priv_faz(j + var2.blockSize() + 16);
                byteBuffer2.put(i1, bytebuffer, k, j);
                int j1 = i1 + j + 15 & -16;
                var2.storeValues(byteBuffer2, j1);
                var0.addSimpleElement(
                    new GuiPrimitives.RunAt(
                        var2, var3, i1, j, drawparameters.vertexCount(), drawparameters.indexCount(), j1, var2.snapshotTextures(), var1, screenrect, var5
                    )
                );
            }
        } else {
            throw new IllegalArgumentException("Mesh " + drawparameters.format() + "/" + drawparameters.mode() + " does not match shader " + var2.name());
        }
    }

    private static int priv_faz(int var0) {
        int i = intValue;
        intValue = i + var0 + 15 & -16;
        if (intValue > byteBuffer2.capacity()) {
            ByteBuffer bytebuffer = ByteBuffer.allocateDirect(Integer.highestOneBit(intValue) << 1).order(ByteOrder.nativeOrder());
            bytebuffer.put(0, byteBuffer2, 0, i);
            byteBuffer2 = bytebuffer;
        }

        return i;
    }

    @Environment(EnvType.CLIENT)
    public static final class RunAt implements SimpleGuiElementRenderState {
        public final KawaseBlur shader;
        public final BlendMode blend;
        public final int frame = GuiPrimitives.intValue2;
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
            KawaseBlur var1,
            BlendMode var2,
            int var3,
            int var4,
            int var5,
            int var6,
            int var7,
            Map<String, KawaseBlur.CurrentTexture> var8,
            ScreenRect var9,
            ScreenRect var10,
            GuiPrimitives.SetPosition var11
        ) {
            this.shader = var1;
            this.blend = var2;
            this.at = var3;
            this.bytes = var4;
            this.vertexCount = var5;
            this.getIndexCount = var6;
            this.valuesAt = var7;
            this.textures = (Map<String, KawaseBlur.CurrentTexture>)(var11 == null ? var8 : new LinkedHashMap<>(var8));
            this.scissor = var9;
            this.bounds = var10;
            this.setPosition = var11;
        }

        public void skip() {
            this.skippedChunkCount = true;
        }

        public ScreenRect getArea() {
            return this.bounds;
        }

        public void texture(String var1, GpuTextureView var2, GpuSampler var3) {
            this.textures.put(var1, new KawaseBlur.CurrentTexture(var2, var3));
        }

        public void setupVertices(VertexConsumer var1) {
            GuiPrimitives.list.add(this);

            for (int i = 0; i < 4; i++) {
                var1.vertex(0.0F, 0.0F, 0.0F);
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
        void run(GuiPrimitives.RunAt var1);
    }
}

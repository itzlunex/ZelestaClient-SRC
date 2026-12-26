package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public final class Batch2D {
    private static final Vector4f VECTOR4F = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f VECTOR3F = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f MATRIX4F = new Matrix4f();
    private static final Comparator<Batch2D.Owner> COMPARATOR = Comparator.comparingInt(Batch2D.Owner::batchLayer);
    private static final ArrayList<Batch2D.Owner> ARRAY_LIST = new ArrayList<>(16);
    private static final ArrayList<Batch2D.Data_ea> ARRAY_LIST_2 = new ArrayList<>(64);
    private static final ArrayList<Batch2D.Owner> ARRAY_LIST_3 = new ArrayList<>(8);
    private static boolean enabled = false;
    private static boolean flag = false;

    public static void flushRuns() {
        if (!flag && !ARRAY_LIST_3.isEmpty()) {
            if (ARRAY_LIST.isEmpty()) {
                flushPending();
            } else {
                flag = true;

                try {
                    CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();

                    for (Batch2D.Owner batch2d$owner : ARRAY_LIST_3) {
                        batch2d$owner.uploadBatch(commandencoder);
                    }

                    RenderPass renderpass = priv_nrj(commandencoder);

                    try {
                        priv_mrj(renderpass);
                    } catch (Throwable var11) {
                        if (renderpass != null) {
                            try {
                                renderpass.close();
                            } catch (Throwable var10) {
                                var11.addSuppressed(var10);
                            }
                        }

                        throw var11;
                    }

                    if (renderpass != null) {
                        renderpass.close();
                    }
                } finally {
                    for (Batch2D.Owner batch2d$owner1 : ARRAY_LIST_3) {
                        batch2d$owner1.dropDrawn();
                    }

                    ARRAY_LIST_2.clear();
                    ARRAY_LIST_3.clear();
                    flag = false;
                }
            }
        }
    }

    private static GpuBufferSlice priv_yrj() {
        return RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
    }

    private static RenderPass priv_nrj(CommandEncoder var0) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        GpuBufferSlice gpubufferslice = priv_yrj();
        RenderPass renderpass = var0.createRenderPass(
            () -> "client:2d_batch",
            minecraftclient.getFramebuffer().getColorAttachmentView(),
            OptionalInt.empty(),
            minecraftclient.getFramebuffer().getDepthAttachmentView(),
            OptionalDouble.empty()
        );
        RenderSystem.bindDefaultUniforms(renderpass);
        renderpass.setUniform("DynamicTransforms", gpubufferslice);
        return renderpass;
    }

    private static void priv_mrj(RenderPass var0) {
        int[] aint = null;

        for (Batch2D.Data_ea batch2d$data_ea : ARRAY_LIST_2) {
            if (batch2d$data_ea.scissor() != aint) {
                aint = batch2d$data_ea.scissor();
                RenderStateGuard.apply(var0, aint);
            }

            batch2d$data_ea.owner().drawSegment(var0, batch2d$data_ea.count());
        }

        if (aint != null) {
            var0.disableScissor();
        }
    }

    private Batch2D() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void register(Batch2D.Owner var0) {
        if (!ARRAY_LIST.contains(var0)) {
            ARRAY_LIST.add(var0);
        }
    }

    public static void setEnabled(boolean var0) {
        if (!var0 && enabled) {
            flushPending();
        }

        enabled = var0;
    }

    public static void drawImmediate(Batch2D.Owner var0, boolean var1) {
        if (enabled) {
            register(var0);
        } else {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient != null && minecraftclient.getFramebuffer() != null) {
                CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();
                if (var1) {
                    var0.uploadBatch(commandencoder);
                }

                GpuBufferSlice gpubufferslice = priv_yrj();

                try {
                    RenderPass renderpass = commandencoder.createRenderPass(
                        () -> "client:2d_immediate",
                        minecraftclient.getFramebuffer().getColorAttachmentView(),
                        OptionalInt.empty(),
                        minecraftclient.getFramebuffer().getDepthAttachmentView(),
                        OptionalDouble.empty()
                    );

                    try {
                        RenderStateGuard.apply(renderpass);
                        RenderSystem.bindDefaultUniforms(renderpass);
                        renderpass.setUniform("DynamicTransforms", gpubufferslice);
                        var0.drawBatch(renderpass);
                    } catch (Throwable var13) {
                        if (renderpass != null) {
                            try {
                                renderpass.close();
                            } catch (Throwable var12) {
                                var13.addSuppressed(var12);
                            }
                        }

                        throw var13;
                    }

                    if (renderpass != null) {
                        renderpass.close();
                    }
                } finally {
                    var0.discardBatch();
                }
            } else {
                var0.discardBatch();
            }
        }
    }

    public static void drawImmediate(Batch2D.Owner var0) {
        drawImmediate(var0, true);
    }

    public static void barrier() {
        if (!flag) {
            int i = ARRAY_LIST.size();
            if (i != 0) {
                for (int j = 0; j < i; j++) {
                    if (!ARRAY_LIST.get(j).segmented()) {
                        flushPending();
                        return;
                    }
                }

                ARRAY_LIST.sort(COMPARATOR);
                int[] aint = RenderStateGuard.current();
                boolean flagx = false;

                for (int k = 0; k < i; k++) {
                    Batch2D.Owner batch2d$owner = ARRAY_LIST.get(k);
                    int l = batch2d$owner.takeSegment();
                    if (l > 0) {
                        ARRAY_LIST_2.add(new Batch2D.Data_ea(batch2d$owner, l, aint));
                    }

                    if (!ARRAY_LIST_3.contains(batch2d$owner)) {
                        ARRAY_LIST_3.add(batch2d$owner);
                    }

                    flagx |= batch2d$owner.segmentsFull();
                }

                ARRAY_LIST.clear();
                if (flagx) {
                    flushRuns();
                }
            }
        }
    }

    public static void flushPending() {
        if (!flag) {
            for (Batch2D.Owner batch2d$owner : ARRAY_LIST_3) {
                register(batch2d$owner);
            }

            int i1 = ARRAY_LIST.size();
            if (i1 != 0) {
                MinecraftClient minecraftclient = MinecraftClient.getInstance();
                if (minecraftclient != null && minecraftclient.getFramebuffer() != null) {
                    ARRAY_LIST.sort(COMPARATOR);
                    flag = true;

                    try {
                        CommandEncoder commandencoder = RenderSystem.getDevice().createCommandEncoder();

                        for (int j = 0; j < i1; j++) {
                            ARRAY_LIST.get(j).uploadBatch(commandencoder);
                        }

                        boolean var17 = false  ;

                        try {
                            var17 = true;
                            RenderPass var25 = priv_nrj(commandencoder);

                            try {
                                priv_mrj(var25);
                                RenderStateGuard.apply(var25);

                                for (int k = 0; k < i1; k++) {
                                    ARRAY_LIST.get(k).drawBatch(var25);
                                }
                            } catch (Throwable var19) {
                                if (var25 != null) {
                                    try {
                                        var25.close();
                                    } catch (Throwable var18) {
                                        var19.addSuppressed(var18);
                                    }
                                }

                                throw var19;
                            }

                            if (var25 != null) {
                                var25.close();
                                var17 = false;
                            } else {
                                var17 = false;
                            }
                        } finally {
                            if (var17) {
                                for (int l = 0; l < i1; l++) {
                                    ARRAY_LIST.get(l).discardBatch();
                                }

                                ARRAY_LIST.clear();
                                ARRAY_LIST_2.clear();
                                ARRAY_LIST_3.clear();
                            }
                        }

                        for (int l = 0; l < i1; l++) {
                            ARRAY_LIST.get(l).discardBatch();
                        }

                        ARRAY_LIST.clear();
                        ARRAY_LIST_2.clear();
                        ARRAY_LIST_3.clear();
                    } finally {
                        flag = false;
                    }
                } else {
                    for (int i = 0; i < i1; i++) {
                        ARRAY_LIST.get(i).discardBatch();
                    }

                    ARRAY_LIST.clear();
                    ARRAY_LIST_2.clear();
                    ARRAY_LIST_3.clear();
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ea(Batch2D.Owner owner, int count, int[] scissor) {
    }

    @Environment(EnvType.CLIENT)
    public interface Owner {
        default int batchLayer() {
            return 0;
        }

        default void dropDrawn() {
        }

        void drawBatch(RenderPass var1);

        default boolean segmented() {
            return false;
        }

        default boolean segmentsFull() {
            return false;
        }

        default void drawSegment(RenderPass var1, int var2) {
        }

        void uploadBatch(CommandEncoder var1);

        void discardBatch();

        default int takeSegment() {
            return 0;
        }
    }
}

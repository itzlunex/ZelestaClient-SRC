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
                    CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

                    for (Batch2D.Owner owner : ARRAY_LIST_3) {
                        owner.uploadBatch(commandEncoder);
                    }

                    RenderPass pass = createPass(commandEncoder);

                    try {
                        drawSegments(pass);
                    } catch (Throwable throwable) {
                        if (pass != null) {
                            try {
                                pass.close();
                            } catch (Throwable throwable2) {
                                throwable.addSuppressed(throwable2);
                            }
                        }

                        throw throwable;
                    }

                    if (pass != null) {
                        pass.close();
                    }
                } finally {
                    for (Batch2D.Owner owner : ARRAY_LIST_3) {
                        owner.dropDrawn();
                    }

                    ARRAY_LIST_2.clear();
                    ARRAY_LIST_3.clear();
                    flag = false;
                }
            }
        }
    }

    private static GpuBufferSlice writeTransforms() {
        return RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), VECTOR4F, VECTOR3F, MATRIX4F);
    }

    private static RenderPass createPass(CommandEncoder commandEncoder) {
        MinecraftClient client = MinecraftClient.getInstance();
        GpuBufferSlice writeTransforms = writeTransforms();
        RenderPass renderPass = commandEncoder.createRenderPass(
            () -> "client:2d_batch",
            client.getFramebuffer().getColorAttachmentView(),
            OptionalInt.empty(),
            client.getFramebuffer().getDepthAttachmentView(),
            OptionalDouble.empty()
        );
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", writeTransforms);
        return renderPass;
    }

    private static void drawSegments(RenderPass pass) {
        int[] aint = null;

        for (Batch2D.Data_ea data : ARRAY_LIST_2) {
            if (data.scissor() != aint) {
                aint = data.scissor();
                RenderStateGuard.apply(pass, aint);
            }

            data.owner().drawSegment(pass, data.count());
        }

        if (aint != null) {
            pass.disableScissor();
        }
    }

    private Batch2D() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void register(Batch2D.Owner owner) {
        if (!ARRAY_LIST.contains(owner)) {
            ARRAY_LIST.add(owner);
        }
    }

    public static void setEnabled(boolean enabled2) {
        if (!enabled2 && enabled) {
            flushPending();
        }

        enabled = enabled2;
    }

    public static void drawImmediate(Batch2D.Owner owner, boolean var1) {
        if (enabled) {
            register(owner);
        } else {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null && client.getFramebuffer() != null) {
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                if (var1) {
                    owner.uploadBatch(commandEncoder);
                }

                GpuBufferSlice writeTransforms = writeTransforms();

                try {
                    RenderPass renderPass = commandEncoder.createRenderPass(
                        () -> "client:2d_immediate",
                        client.getFramebuffer().getColorAttachmentView(),
                        OptionalInt.empty(),
                        client.getFramebuffer().getDepthAttachmentView(),
                        OptionalDouble.empty()
                    );

                    try {
                        RenderStateGuard.apply(renderPass);
                        RenderSystem.bindDefaultUniforms(renderPass);
                        renderPass.setUniform("DynamicTransforms", writeTransforms);
                        owner.drawBatch(renderPass);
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
                } finally {
                    owner.discardBatch();
                }
            } else {
                owner.discardBatch();
            }
        }
    }

    public static void drawImmediate(Batch2D.Owner owner) {
        drawImmediate(owner, true);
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
                int[] current = RenderStateGuard.current();
                boolean flagx = false;

                for (int k = 0; k < i; k++) {
                    Batch2D.Owner owner = ARRAY_LIST.get(k);
                    int takeSegment = owner.takeSegment();
                    if (takeSegment > 0) {
                        ARRAY_LIST_2.add(new Batch2D.Data_ea(owner, takeSegment, current));
                    }

                    if (!ARRAY_LIST_3.contains(owner)) {
                        ARRAY_LIST_3.add(owner);
                    }

                    flagx |= owner.segmentsFull();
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
            for (Batch2D.Owner owner : ARRAY_LIST_3) {
                register(owner);
            }

            int i1 = ARRAY_LIST.size();
            if (i1 != 0) {
                MinecraftClient client = MinecraftClient.getInstance();
                if (client != null && client.getFramebuffer() != null) {
                    ARRAY_LIST.sort(COMPARATOR);
                    flag = true;

                    try {
                        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

                        for (int j = 0; j < i1; j++) {
                            ARRAY_LIST.get(j).uploadBatch(commandEncoder);
                        }

                        boolean var17 = false  ;

                        try {
                            var17 = true;
                            RenderPass pass = createPass(commandEncoder);

                            try {
                                drawSegments(pass);
                                RenderStateGuard.apply(pass);

                                for (int k = 0; k < i1; k++) {
                                    ARRAY_LIST.get(k).drawBatch(pass);
                                }
                            } catch (Throwable throwable) {
                                if (pass != null) {
                                    try {
                                        pass.close();
                                    } catch (Throwable throwable2) {
                                        throwable.addSuppressed(throwable2);
                                    }
                                }

                                throw throwable;
                            }

                            if (pass != null) {
                                pass.close();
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

        void drawBatch(RenderPass renderPass);

        default boolean segmented() {
            return false;
        }

        default boolean segmentsFull() {
            return false;
        }

        default void drawSegment(RenderPass pass, int var2) {
        }

        void uploadBatch(CommandEncoder commandEncoder);

        void discardBatch();

        default int takeSegment() {
            return 0;
        }
    }
}

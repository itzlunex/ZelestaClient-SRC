package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.systems.RenderPass;
import java.util.ArrayDeque;
import java.util.Deque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public class RenderStateGuard {
    private static final MinecraftClient MINECRAFT_CLIENT = MinecraftClient.getInstance();
    private static final Deque<int[]> DEQUE = new ArrayDeque<>();

    public static void reset() {
        Batch2D.barrier();
        DEQUE.clear();
    }

    public static void apply(RenderPass renderPass) {
        int[] aint = DEQUE.peek();
        if (aint != null) {
            apply(renderPass, aint);
        }
    }

    public static void apply(RenderPass renderPass, int[] var1) {
        if (var1 == null) {
            renderPass.disableScissor();
        } else {
            renderPass.enableScissor(var1[0], var1[1], Math.max(0, var1[2]), Math.max(0, var1[3]));
        }
    }

    public static int[] current() {
        return DEQUE.peek();
    }

    public static void enable(float x, float y, float w, float var3, float scaleFactor) {
        Batch2D.barrier();
        int height = MINECRAFT_CLIENT.getWindow().getHeight();
        int j = Math.round(x * scaleFactor);
        int k = height - Math.round((y + var3) * scaleFactor);
        int l = Math.round((x + w) * scaleFactor) - j;
        int i1 = height - Math.round(y * scaleFactor) - k;
        if (!DEQUE.isEmpty()) {
            int[] aint = DEQUE.peek();
            int j1 = aint[0];
            int k1 = aint[1];
            int l1 = j1 + aint[2];
            int i2 = k1 + aint[3];
            int j2 = j + l;
            int k2 = k + i1;
            j = Math.max(j, j1);
            k = Math.max(k, k1);
            j2 = Math.min(j2, l1);
            k2 = Math.min(k2, i2);
            l = Math.max(0, j2 - j);
            i1 = Math.max(0, k2 - k);
        }

        DEQUE.push(new int[]{j, k, l, i1});
    }

    public static void enable(float x, float bottom, float var2, float var3) {
        float scaleFactor = Render2D.inOverlayMode
            ? 2.0F
            : (float)MINECRAFT_CLIENT.getWindow()
                .calculateScaleFactor((Integer)MINECRAFT_CLIENT.options.getGuiScale().getValue(), MINECRAFT_CLIENT.forcesUnicodeFont());
        float f1 = UiScale.get();
        enable(x * f1, bottom * f1, var2 * f1, var3 * f1, scaleFactor);
    }

    public static void disable() {
        Batch2D.barrier();
        if (!DEQUE.isEmpty()) {
            DEQUE.pop();
        }
    }
}

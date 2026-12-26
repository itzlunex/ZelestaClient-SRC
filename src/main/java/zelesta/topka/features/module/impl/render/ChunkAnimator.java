package zelesta.topka.features.module.impl.render;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.compat.ModCompat;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.render.Easings;
import zelesta.topka.other.utils.render.FrameEndHook;

@ModuleInfo(
    name = "Chunk Animator",
    desc = "Animated chunk loading",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class ChunkAnimator extends Module {
    private static final int INT_VALUE = 20;
    private static ChunkAnimator chunkAnimator;
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Below", "Above", "Hybrid", "Side");
    public final ModeSetting easing = new ModeSetting(this, "Easing", "Smooth", "Back", "Bounce", "Linear");
    public final NumberSetting duration = new NumberSetting(this, "Duration", 1.0F, 0.2F, 3.0F, 0.1F);
    public final NumberSetting distance = new NumberSetting(this, "Distance", 48.0F, 8.0F, 128.0F, 1.0F);
    private final Map<Object, ChunkAnimator.Data_ld> map = new WeakHashMap<>();

    public static void animate(Object var0, BlockPos var1, Matrix4f var2) {
        ChunkAnimator chunkanimator = chunkAnimator;
        if (chunkanimator != null) {
            boolean flag = chunkanimator.isEnabled();
            if (flag || FrameEndHook.ticksSinceOpened() % 20L == 0L) {
                long i = Util.getMeasuringTimeMs();
                long j = var1.asLong();
                ChunkAnimator.Data_ld chunkanimator$data_ld = chunkanimator.map.get(var0);
                if (chunkanimator$data_ld == null || chunkanimator$data_ld.origin() != j) {
                    chunkanimator$data_ld = new ChunkAnimator.Data_ld(j, flag ? i : 0L);
                    chunkanimator.map.put(var0, chunkanimator$data_ld);
                }

                if (flag) {
                    float f = (float)(i - chunkanimator$data_ld.start()) / (chunkanimator.duration.getValue() * 1000.0F);
                    if (!(f >= 1.0F)) {
                        float f1 = chunkanimator.distance.getValue() * (1.0F - chunkanimator.priv_yho(MathHelper.clamp(f, 0.0F, 1.0F)));
                        if (chunkanimator.mode.is("Side")) {
                            if (mc.player != null) {
                                double d1 = (double)(var1.getX() + 8) - mc.player.getX();
                                double d2 = (double)(var1.getZ() + 8) - mc.player.getZ();
                                double d0 = Math.sqrt(d1 * d1 + d2 * d2);
                                if (d0 > 0.001) {
                                    var2.translate((float)(d1 / d0 * (double)f1), 0.0F, (float)(d2 / d0 * (double)f1));
                                }
                            }
                        } else {
                            String s = chunkanimator.mode.getValue();

                            float f2 = switch (s) {
                                case "Above" -> 1.0F;
                                case "Hybrid" -> {
                                    if (mc.player != null && (double)(var1.getY() + 8) > mc.player.getY()) {
                                        yield 1.0F;
                                    }

                                    yield -1.0F;
                                }
                                default -> -1.0F;
                            };
                            var2.translate(0.0F, f2 * f1, 0.0F);
                        }
                    }
                }
            }
        }
    }

    public ChunkAnimator() {
        chunkAnimator = this;
    }

    @Override
    public void onEnable() {
        if (ModCompat.sodium()) {
            ChatUtil.addChatMessage("§cChunk Animator does not work with Sodium (it replaces chunk rendering).");
            this.setEnabled(false, false);
        }
    }

    private float priv_yho(float var1) {
        String s = this.easing.getValue();

        return switch (s) {
            case "Back" -> (float)Easings.BACK_OUT.ease((double)var1);
            case "Bounce" -> (float)Easings.BOUNCE_OUT.ease((double)var1);
            case "Linear" -> var1;
            default -> (float)Easings.QUART_OUT.ease((double)var1);
        };
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ld(long origin, long start) {
    }
}

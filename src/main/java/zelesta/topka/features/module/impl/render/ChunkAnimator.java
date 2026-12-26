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
    private static final int INT_VALUE_102 = 20;
    private static ChunkAnimator chunkAnimator;
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Below", "Above", "Hybrid", "Side");
    public final ModeSetting easing = new ModeSetting(this, "Easing", "Smooth", "Back", "Bounce", "Linear");
    public final NumberSetting duration = new NumberSetting(this, "Duration", 1.0F, 0.2F, 3.0F, 0.1F);
    public final NumberSetting distance = new NumberSetting(this, "Distance", 48.0F, 8.0F, 128.0F, 1.0F);
    private final Map<Object, ChunkAnimator.Data_ld> map20 = new WeakHashMap<>();

    public static void animate(Object object, BlockPos origin, Matrix4f matrix) {
        ChunkAnimator chunkAnimator2 = chunkAnimator;
        if (chunkAnimator2 != null) {
            boolean isEnabled = chunkAnimator2.isEnabled();
            if (isEnabled || FrameEndHook.ticksSinceOpened() % 20L == 0L) {
                long now = Util.getMeasuringTimeMs();
                long origin2 = origin.asLong();
                ChunkAnimator.Data_ld data = chunkAnimator2.map20.get(object);
                if (data == null || data.origin() != origin2) {
                    data = new ChunkAnimator.Data_ld(origin2, isEnabled ? now : 0L);
                    chunkAnimator2.map20.put(object, data);
                }

                if (isEnabled) {
                    float f = (float)(now - data.start()) / (chunkAnimator2.duration.getValue() * 1000.0F);
                    if (!(f >= 1.0F)) {
                        float f1 = chunkAnimator2.distance.getValue() * (1.0F - chunkAnimator2.applyEasing(MathHelper.clamp(f, 0.0F, 1.0F)));
                        if (chunkAnimator2.mode.is("Side")) {
                            if (mc.player != null) {
                                double d1 = (double)(origin.getX() + 8) - mc.player.getX();
                                double d2 = (double)(origin.getZ() + 8) - mc.player.getZ();
                                double length = Math.sqrt(d1 * d1 + d2 * d2);
                                if (length > 0.001) {
                                    matrix.translate((float)(d1 / length * (double)f1), 0.0F, (float)(d2 / length * (double)f1));
                                }
                            }
                        } else {
                            String mode = chunkAnimator2.mode.getValue();

                            float f2 = switch (mode) {
                                case "Above" -> 1.0F;
                                case "Hybrid" -> {
                                    if (mc.player != null && (double)(origin.getY() + 8) > mc.player.getY()) {
                                        yield 1.0F;
                                    }

                                    yield -1.0F;
                                }
                                default -> -1.0F;
                            };
                            matrix.translate(0.0F, f2 * f1, 0.0F);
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

    private float applyEasing(float part) {
        String easing = this.easing.getValue();

        return switch (easing) {
            case "Back" -> (float)Easings.BACK_OUT.ease((double)part);
            case "Bounce" -> (float)Easings.BOUNCE_OUT.ease((double)part);
            case "Linear" -> part;
            default -> (float)Easings.QUART_OUT.ease((double)part);
        };
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ld(long origin, long start) {
    }
}

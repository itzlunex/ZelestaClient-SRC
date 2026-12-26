package zelesta.hud.hud;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class HudPlacements {
    private HudPlacements() {
    }

    public static void apply(HudPlacements.Mode_i mode) {
        List<HudPlacements.Data_c> list = placementsFor(mode);

        for (HudElement hudElement : HudLayout.elements()) {
            HudPlacements.Data_c data = list.stream().filter(data2 -> data2.id().equals(hudElement.id())).findFirst().orElse(null);
            if (data == null) {
                if (mode.flag) {
                    hudElement.setState(false);
                }
            } else {
                hudElement.place(data.anchor(), data.x(), data.y());
                hudElement.setScale(data.scaleFactor());
                hudElement.setState(true);
            }
        }
    }

    private static List<HudPlacements.Data_c> placementsFor(HudPlacements.Mode_i mode) {
        return switch (mode) {
            case CLASSIC -> List.of(
            new HudPlacements.Data_c("watermark", HudAnchor.TOP_LEFT, 6.0F, 6.0F, 1.0F),
            new HudPlacements.Data_c("fps", HudAnchor.TOP_LEFT, 6.0F, 28.0F, 1.0F),
            new HudPlacements.Data_c("ping", HudAnchor.TOP_LEFT, 6.0F, 48.0F, 1.0F),
            new HudPlacements.Data_c("array_list", HudAnchor.TOP_RIGHT, -6.0F, 6.0F, 1.0F),
            new HudPlacements.Data_c("keybinds", HudAnchor.DIAGONAL, 6.0F, 10.0F, 1.0F),
            new HudPlacements.Data_c("target_hud", HudAnchor.CENTER, 0.0F, 52.0F, 1.0F),
            new HudPlacements.Data_c("warnings", HudAnchor.CENTER, 0.0F, -46.0F, 1.0F),
            new HudPlacements.Data_c("potions", HudAnchor.RIGHT, -6.0F, 0.0F, 1.0F),
            new HudPlacements.Data_c("armor", HudAnchor.BOTTOM, 118.0F, -4.0F, 1.0F),
            new HudPlacements.Data_c("coordinates", HudAnchor.TOP_LEFT, 6.0F, 110.0F, 1.0F),
            new HudPlacements.Data_c("compass", HudAnchor.TOP, 0.0F, 34.0F, 1.0F)
        );
            case MINIMAL -> List.of(
            new HudPlacements.Data_c("watermark", HudAnchor.TOP_LEFT, 6.0F, 6.0F, 0.9F),
            new HudPlacements.Data_c("target_hud", HudAnchor.CENTER, 0.0F, 48.0F, 0.9F),
            new HudPlacements.Data_c("coordinates", HudAnchor.TOP_LEFT, 6.0F, 28.0F, 0.9F)
        );
            case FOCUS -> List.of(
            new HudPlacements.Data_c("watermark", HudAnchor.TOP_LEFT, 6.0F, 6.0F, 1.0F),
            new HudPlacements.Data_c("target_hud", HudAnchor.CENTER, 70.0F, 0.0F, 1.0F),
            new HudPlacements.Data_c("potions", HudAnchor.CENTER, -70.0F, 0.0F, 0.9F),
            new HudPlacements.Data_c("armor", HudAnchor.CENTER, 0.0F, 34.0F, 0.9F),
            new HudPlacements.Data_c("array_list", HudAnchor.TOP_RIGHT, -6.0F, 6.0F, 0.9F),
            new HudPlacements.Data_c("keybinds", HudAnchor.DIAGONAL, 6.0F, 0.0F, 0.9F),
            new HudPlacements.Data_c("coordinates", HudAnchor.TOP_LEFT, 6.0F, 28.0F, 1.0F)
        );
        };
    }

    public static void resetPlacements() {
        for (HudElement hudElement : HudLayout.elements()) {
            hudElement.resetPlacement();
            hudElement.setScale(1.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_c(String id, HudAnchor anchor, float x, float y, float scaleFactor) {
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_i {
        CLASSIC(false),
        MINIMAL(true),
        FOCUS(false);

        private final boolean flag;

        private Mode_i(boolean var3) {
            this.flag = var3;
        }
    }
}

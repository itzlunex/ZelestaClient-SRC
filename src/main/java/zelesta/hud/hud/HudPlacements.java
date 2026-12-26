package zelesta.hud.hud;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class HudPlacements {
    private HudPlacements() {
    }

    public static void apply(HudPlacements.Mode_i var0) {
        List<HudPlacements.Data_c> list = priv_hl(var0);

        for (HudElement hudelement : HudLayout.elements()) {
            HudPlacements.Data_c hudplacements$data_c = list.stream().filter(var1x -> var1x.id().equals(hudelement.id())).findFirst().orElse(null);
            if (hudplacements$data_c == null) {
                if (var0.flag) {
                    hudelement.setState(false);
                }
            } else {
                hudelement.place(hudplacements$data_c.anchor(), hudplacements$data_c.x(), hudplacements$data_c.y());
                hudelement.setScale(hudplacements$data_c.scaleFactor());
                hudelement.setState(true);
            }
        }
    }

    private static List<HudPlacements.Data_c> priv_hl(HudPlacements.Mode_i var0) {
        return switch (var0) {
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
        for (HudElement hudelement : HudLayout.elements()) {
            hudelement.resetPlacement();
            hudelement.setScale(1.0F);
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

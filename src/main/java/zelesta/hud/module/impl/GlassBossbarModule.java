package zelesta.hud.module.impl;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ClientBossBar;
import net.minecraft.entity.boss.BossBar.Color;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.HudModules;
import zelesta.hud.render.Backdrop;
import zelesta.hud.render.Corners;
import zelesta.hud.render.GlassMaterial;
import zelesta.hud.render.Gradient;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.HudDraw;
import zelesta.hud.render.Paint;
import zelesta.hud.render.Shadow;
import zelesta.hud.render.gpu.GaussianBlur;
import zelesta.hud.render.gpu.ShapeBatch;

@Environment(EnvType.CLIENT)
public final class GlassBossbarModule extends HudModule {
    private static final float FLOAT_VALUE = 182.0F;
    private static final float FLOAT_VALUE_2 = 10.5F;

    public GlassBossbarModule() {
        super("glass_bossbar", Category.HUD, false);
    }

    @Override
    public int icon() {
        return 58421;
    }

    public void render(DrawContext context, Collection<ClientBossBar> collection) {
        if (!collection.isEmpty()) {
            boolean isLiquidGlass = PieceStyle.isLiquidGlass();
            GlassMaterial glass = null;
            if (!isLiquidGlass) {
                Backdrop.handleEvents();
                glass = Paint.glass().copy();
                glass.tint = Gradient.solid(-1810886636);
            }

            float halfScaledWindowWidth = (float)context.getScaledWindowWidth() / 2.0F;
            float y = 6.0F;
            if (HudModules.island() != null) {
                y = Math.max(y, HudModules.island().reservedTop((float)context.getScaledWindowWidth()) + 5.0F);
            }

            for (ClientBossBar clientBossBar : collection) {
                float x = halfScaledWindowWidth - 91.0F;
                float x2 = x - 6.0F;
                float width = 194.0F;
                float height = 22.0F;
                if (isLiquidGlass) {
                    GaussianBlur.request(context, x2, y, width, height, Corners.round(8.0F));
                } else {
                    Corners corners = Corners.themed(10.0F);
                    HudDraw.shadow(context, x2, y + 2.0F, width, height, corners, new Shadow(1073741824, 8.0F, 0.0F, 0.0F, 2.0F), 1.0F);
                    ShapeBatch.renderPreparedDraws(context, x2, y, width, height, corners, glass, 1.0F);
                }

                Text name = clientBossBar.getName();
                PieceStyle.styledText(context, name, halfScaledWindowWidth - PieceStyle.styledText(null, name, 0.0F, 0.0F, 10.5F, -1) / 2.0F, y + 7.5F, 10.5F, -1);
                float y2 = y + 14.0F;
                float height2 = 3.5F;
                int from = barColor(clientBossBar.getColor());
                HudDraw.fill(context, x, y2, 182.0F, height2, Corners.round(height2 / 2.0F), 822083583, 822083583, 822083583, 822083583, 1.0F);
                float f8 = 182.0F * Math.clamp(clientBossBar.getPercent(), 0.0F, 1.0F);
                if (f8 > 0.5F) {
                    HudDraw.fill(
                        context,
                        x,
                        y2,
                        Math.max(f8, height2),
                        height2,
                        Corners.round(height2 / 2.0F),
                        Gradient.linear(0.0F, HudColors.lerp(from, -16777216, 0.15F), HudColors.lerp(from, -1, 0.25F)),
                        1.0F
                    );
                }
                byte b0 = switch (clientBossBar.getStyle()) {
                    case NOTCHED_6 -> 6;
                    case NOTCHED_10 -> 10;
                    case NOTCHED_12 -> 12;
                    case NOTCHED_20 -> 20;
                    default -> 0;
                };

                for (int j = 1; j < b0; j++) {
                    float f9 = x + 182.0F * (float)j / (float)b0;
                    HudDraw.fill(context, f9 - 0.4F, y2 - 0.5F, 0.8F, height2 + 1.0F, Corners.NONE, -1879048192, -1879048192, -1879048192, -1879048192, 1.0F);
                }

                y += height + 4.0F;
                if (y >= (float)context.getScaledWindowHeight() / 3.0F) {
                    break;
                }
            }
        }
    }

    private static int barColor(Color color) {
        return switch (color) {
            case PINK -> -36939;
            case BLUE -> -16087809;
            case RED -> Paint.danger;
            case GREEN -> Paint.positive;
            case YELLOW -> -10742;
            case PURPLE -> -4236558;
            case WHITE -> -1710614;
            default -> throw new MatchException(null, null);
        };
    }
}

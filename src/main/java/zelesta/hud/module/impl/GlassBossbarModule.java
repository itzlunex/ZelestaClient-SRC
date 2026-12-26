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

    public void render(DrawContext var1, Collection<ClientBossBar> var2) {
        if (!var2.isEmpty()) {
            boolean flag = PieceStyle.isLiquidGlass();
            GlassMaterial glassmaterial = null;
            if (!flag) {
                Backdrop.handleEvents();
                glassmaterial = Paint.glass().copy();
                glassmaterial.tint = Gradient.solid(-1810886636);
            }

            float f = (float)var1.getScaledWindowWidth() / 2.0F;
            float f1 = 6.0F;
            if (HudModules.island() != null) {
                f1 = Math.max(f1, HudModules.island().reservedTop((float)var1.getScaledWindowWidth()) + 5.0F);
            }

            for (ClientBossBar clientbossbar : var2) {
                float f2 = f - 91.0F;
                float f3 = f2 - 6.0F;
                float f4 = 194.0F;
                float f5 = 22.0F;
                if (flag) {
                    GaussianBlur.request(var1, f3, f1, f4, f5, Corners.round(8.0F));
                } else {
                    Corners corners = Corners.themed(10.0F);
                    HudDraw.shadow(var1, f3, f1 + 2.0F, f4, f5, corners, new Shadow(1073741824, 8.0F, 0.0F, 0.0F, 2.0F), 1.0F);
                    ShapeBatch.renderPreparedDraws(var1, f3, f1, f4, f5, corners, glassmaterial, 1.0F);
                }

                Text text = clientbossbar.getName();
                PieceStyle.styledText(var1, text, f - PieceStyle.styledText(null, text, 0.0F, 0.0F, 10.5F, -1) / 2.0F, f1 + 7.5F, 10.5F, -1);
                float f6 = f1 + 14.0F;
                float f7 = 3.5F;
                int i = priv_gx(clientbossbar.getColor());
                HudDraw.fill(var1, f2, f6, 182.0F, f7, Corners.round(f7 / 2.0F), 822083583, 822083583, 822083583, 822083583, 1.0F);
                float f8 = 182.0F * Math.clamp(clientbossbar.getPercent(), 0.0F, 1.0F);
                if (f8 > 0.5F) {
                    HudDraw.fill(
                        var1,
                        f2,
                        f6,
                        Math.max(f8, f7),
                        f7,
                        Corners.round(f7 / 2.0F),
                        Gradient.linear(0.0F, HudColors.lerp(i, -16777216, 0.15F), HudColors.lerp(i, -1, 0.25F)),
                        1.0F
                    );
                }
                byte b0 = switch (clientbossbar.getStyle()) {
                    case NOTCHED_6 -> 6;
                    case NOTCHED_10 -> 10;
                    case NOTCHED_12 -> 12;
                    case NOTCHED_20 -> 20;
                    default -> 0;
                };

                for (int j = 1; j < b0; j++) {
                    float f9 = f2 + 182.0F * (float)j / (float)b0;
                    HudDraw.fill(var1, f9 - 0.4F, f6 - 0.5F, 0.8F, f7 + 1.0F, Corners.NONE, -1879048192, -1879048192, -1879048192, -1879048192, 1.0F);
                }

                f1 += f5 + 4.0F;
                if (f1 >= (float)var1.getScaledWindowHeight() / 3.0F) {
                    break;
                }
            }
        }
    }

    private static int priv_gx(Color var0) {
        return switch (var0) {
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

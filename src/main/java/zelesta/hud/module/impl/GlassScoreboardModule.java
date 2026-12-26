package zelesta.hud.module.impl;

import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.MutableText;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.number.NumberFormat;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.setting.HudBooleanSetting;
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
import zelesta.topka.features.module.impl.render.Removals;

@Environment(EnvType.CLIENT)
public final class GlassScoreboardModule extends HudModule {
    private static final Comparator<ScoreboardEntry> COMPARATOR = Comparator.comparing(ScoreboardEntry::value)
        .reversed()
        .thenComparing(ScoreboardEntry::owner, String.CASE_INSENSITIVE_ORDER);
    private static final float FLOAT_VALUE = 10.0F;
    private final HudBooleanSetting numbers = this.add(new HudBooleanSetting("numbers", true));

    public GlassScoreboardModule() {
        super("glass_scoreboard", Category.HUD, false);
    }

    @Override
    public int icon() {
        return 58463;
    }

    public void render(DrawContext var1, ScoreboardObjective var2) {
        if (!Removals.hides("Scoreboard")) {
            Scoreboard scoreboard = var2.getScoreboard();
            NumberFormat numberformat = var2.getNumberFormatOr(StyledNumberFormat.YELLOW);
            List<GlassScoreboardModule.Data_gk> list = scoreboard.getScoreboardEntries(var2)
                .stream()
                .filter(var0 -> !var0.hidden())
                .sorted(COMPARATOR)
                .limit(15L)
                .map(var4x -> {
                    Team team = scoreboard.getScoreHolderTeam(var4x.owner());
                    MutableText mutabletext = Team.decorateName(team, var4x.name());
                    MutableText mutabletext1 = var4x.formatted(numberformat);
                    boolean flag = var4x.numberFormatOverride() == null && var2.getNumberFormat() == null;
                    return new GlassScoreboardModule.Data_gk(mutabletext, mutabletext1, this.numbers.isOn() && !flag ? priv_ky(mutabletext1) : 0);
                })
                .toList();
            Text text = var2.getDisplayName();
            int i = (int)Math.ceil((double)PieceStyle.styledTitle(null, text, 0.0F, 0.0F, 10.0F, -1));
            int j = priv_ky(Text.literal(": "));
            int k = i;

            for (GlassScoreboardModule.Data_gk glassscoreboardmodule$data_gk : list) {
                k = Math.max(
                    k,
                    priv_ky(glassscoreboardmodule$data_gk.name())
                        + (glassscoreboardmodule$data_gk.scoreWidth() > 0 ? j + glassscoreboardmodule$data_gk.scoreWidth() : 0)
                );
            }

            int i2 = list.size();
            byte b0 = 10;
            int l = var1.getScaledWindowHeight() / 2 + i2 * b0 / 3;
            int i1 = var1.getScaledWindowWidth() - 6;
            int j1 = i1 - k;
            int k1 = l - i2 * b0;
            float f = (float)(j1 - 6);
            float f1 = (float)(k1 - b0 - 8);
            float f2 = (float)(k + 12);
            float f3 = (float)l - f1 + 5.0F;
            if (PieceStyle.isLiquidGlass()) {
                GaussianBlur.request(var1, f, f1, f2, f3, Corners.round(8.0F));
            } else {
                Backdrop.handleEvents();
                GlassMaterial glassmaterial = Paint.glass().copy();
                glassmaterial.tint = Gradient.solid(-1710223340);
                Corners corners = Corners.themed(11.0F);
                HudDraw.shadow(var1, f, f1 + 2.0F, f2, f3, corners, new Shadow(1157627904, 9.0F, 0.0F, 0.0F, 3.0F), 1.0F);
                ShapeBatch.renderPreparedDraws(var1, f, f1, f2, f3, corners, glassmaterial, 1.0F);
            }

            int j2 = Paint.accent();
            HudDraw.fill(
                var1,
                f + 8.0F,
                (float)k1 - 3.5F,
                f2 - 16.0F,
                0.8F,
                Corners.NONE,
                HudColors.withAlpha(j2, 0),
                HudColors.withAlpha(j2, 192),
                HudColors.withAlpha(j2, 192),
                HudColors.withAlpha(j2, 0),
                1.0F
            );
            PieceStyle.styledTitle(var1, text, (float)j1 + (float)(k - i) / 2.0F, (f1 + (float)k1 - 3.5F) / 2.0F, 10.0F, -1);

            for (int k2 = 0; k2 < i2; k2++) {
                GlassScoreboardModule.Data_gk glassscoreboardmodule$data_gk1 = list.get(k2);
                int l1 = l - (i2 - k2) * b0;
                PieceStyle.styledText(var1, glassscoreboardmodule$data_gk1.name(), (float)j1, (float)l1 + (float)b0 / 2.0F, 10.0F, -1);
                if (glassscoreboardmodule$data_gk1.scoreWidth() > 0) {
                    PieceStyle.styledText(
                        var1,
                        glassscoreboardmodule$data_gk1.score(),
                        (float)(i1 - glassscoreboardmodule$data_gk1.scoreWidth()),
                        (float)l1 + (float)b0 / 2.0F,
                        10.0F,
                        -1
                    );
                }
            }
        }
    }

    private static int priv_ky(Text var0) {
        return (int)Math.ceil((double)PieceStyle.styledText(null, var0, 0.0F, 0.0F, 10.0F, -1));
    }

    @Environment(EnvType.CLIENT)
    private static record Data_gk(Text name, Text score, int scoreWidth) {
    }
}

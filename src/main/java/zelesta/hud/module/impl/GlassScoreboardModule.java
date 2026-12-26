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
    private static final float FLOAT_VALUE_6 = 10.0F;
    private final HudBooleanSetting numbers = this.add(new HudBooleanSetting("numbers", true));

    public GlassScoreboardModule() {
        super("glass_scoreboard", Category.HUD, false);
    }

    @Override
    public int icon() {
        return 58463;
    }

    public void render(DrawContext context, ScoreboardObjective scoreboardObjective) {
        if (!Removals.hides("Scoreboard")) {
            Scoreboard scoreboard = scoreboardObjective.getScoreboard();
            NumberFormat numberFormatOr = scoreboardObjective.getNumberFormatOr(StyledNumberFormat.YELLOW);
            List<GlassScoreboardModule.Data_gk> list = scoreboard.getScoreboardEntries(scoreboardObjective)
                .stream()
                .filter(scoreboardEntry -> !scoreboardEntry.hidden())
                .sorted(COMPARATOR)
                .limit(15L)
                .map(scoreboardEntry -> {
                    Team scoreHolderTeam = scoreboard.getScoreHolderTeam(scoreboardEntry.owner());
                    MutableText name = Team.decorateName(scoreHolderTeam, scoreboardEntry.name());
                    MutableText score = scoreboardEntry.formatted(numberFormatOr);
                    boolean flag = scoreboardEntry.numberFormatOverride() == null && scoreboardObjective.getNumberFormat() == null;
                    return new GlassScoreboardModule.Data_gk(name, score, this.numbers.isOn() && !flag ? styledTextWidth(score) : 0);
                })
                .toList();
            Text displayName = scoreboardObjective.getDisplayName();
            int i = (int)Math.ceil((double)PieceStyle.styledTitle(null, displayName, 0.0F, 0.0F, 10.0F, -1));
            int j = styledTextWidth(Text.literal(": "));
            int k = i;

            for (GlassScoreboardModule.Data_gk data : list) {
                k = Math.max(
                    k,
                    styledTextWidth(data.name())
                        + (data.scoreWidth() > 0 ? j + data.scoreWidth() : 0)
                );
            }

            int i2 = list.size();
            byte b0 = 10;
            int l = context.getScaledWindowHeight() / 2 + i2 * b0 / 3;
            int i1 = context.getScaledWindowWidth() - 6;
            int j1 = i1 - k;
            int k1 = l - i2 * b0;
            float x = (float)(j1 - 6);
            float y = (float)(k1 - b0 - 8);
            float width = (float)(k + 12);
            float height = (float)l - y + 5.0F;
            if (PieceStyle.isLiquidGlass()) {
                GaussianBlur.request(context, x, y, width, height, Corners.round(8.0F));
            } else {
                Backdrop.handleEvents();
                GlassMaterial glass = Paint.glass().copy();
                glass.tint = Gradient.solid(-1710223340);
                Corners corners = Corners.themed(11.0F);
                HudDraw.shadow(context, x, y + 2.0F, width, height, corners, new Shadow(1157627904, 9.0F, 0.0F, 0.0F, 3.0F), 1.0F);
                ShapeBatch.renderPreparedDraws(context, x, y, width, height, corners, glass, 1.0F);
            }

            int color = Paint.accent();
            HudDraw.fill(
                context,
                x + 8.0F,
                (float)k1 - 3.5F,
                width - 16.0F,
                0.8F,
                Corners.NONE,
                HudColors.withAlpha(color, 0),
                HudColors.withAlpha(color, 192),
                HudColors.withAlpha(color, 192),
                HudColors.withAlpha(color, 0),
                1.0F
            );
            PieceStyle.styledTitle(context, displayName, (float)j1 + (float)(k - i) / 2.0F, (y + (float)k1 - 3.5F) / 2.0F, 10.0F, -1);

            for (int k2 = 0; k2 < i2; k2++) {
                GlassScoreboardModule.Data_gk data = list.get(k2);
                int l1 = l - (i2 - k2) * b0;
                PieceStyle.styledText(context, data.name(), (float)j1, (float)l1 + (float)b0 / 2.0F, 10.0F, -1);
                if (data.scoreWidth() > 0) {
                    PieceStyle.styledText(
                        context,
                        data.score(),
                        (float)(i1 - data.scoreWidth()),
                        (float)l1 + (float)b0 / 2.0F,
                        10.0F,
                        -1
                    );
                }
            }
        }
    }

    private static int styledTextWidth(Text name) {
        return (int)Math.ceil((double)PieceStyle.styledText(null, name, 0.0F, 0.0F, 10.0F, -1));
    }

    @Environment(EnvType.CLIENT)
    private static record Data_gk(Text name, Text score, int scoreWidth) {
    }
}

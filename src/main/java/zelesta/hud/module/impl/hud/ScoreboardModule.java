package zelesta.hud.module.impl.hud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.number.NumberFormat;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.font.MsdfFont;
import zelesta.topka.features.module.impl.render.Removals;
import zelesta.topka.unsorted.Unnamed_Se;

@Environment(EnvType.CLIENT)
public final class ScoreboardModule extends HudElement {
    private static final float FLOAT_VALUE_81 = 96.0F;
    private static final float FLOAT_VALUE_82 = 8.0F;
    private static final float FLOAT_VALUE_83 = 6.0F;
    private static final float FLOAT_VALUE_84 = 11.0F;
    private static final float FLOAT_VALUE_85 = 15.0F;
    private static final float FLOAT_VALUE_86 = 11.5F;
    private static final float FLOAT_VALUE_87 = 12.5F;
    private static final float FLOAT_VALUE_88 = 8.0F;
    private static final Comparator<ScoreboardEntry> COMPARATOR_2 = Comparator.comparing(ScoreboardEntry::value)
        .reversed()
        .thenComparing(ScoreboardEntry::owner, String.CASE_INSENSITIVE_ORDER);

    public ScoreboardModule() {
        super("scoreboard", false, HudAnchor.RIGHT, -8.0F, 0.0F);
    }

    @Override
    public int icon() {
        return 57606;
    }

    @Override
    public void render(HudContext context, float innerWidth, float contentHeight) {
        this.measureContent(context, true);
    }

    @Override
    public Measure measure(HudContext context) {
        return this.measureContent(context, false);
    }

    private static float drawText(HudContext context, MsdfFont semibold, Text displayName, float var3, float var4, float size, boolean var6, boolean var7) {
        return Unnamed_Se.draw(
            var7 ? context.penalizedPathLength : null,
            semibold,
            displayName,
            var3,
            var4,
            size * 0.945F,
            context.getName,
            context.getAlpha,
            from -> ensureReadableColor(from),
            var6,
            (text, x, var6x) -> context.textAtBaseline(semibold, text, x, var4, size, var6x)
        );
    }

    private Measure measureContent(HudContext context, boolean var2) {
        MinecraftClient client = MinecraftClient.getInstance();
        ScoreboardObjective scoreboardObjective = this.sidebarObjective(client);
        MsdfFont semibold = context.medium != null ? context.medium : context.regular;
        MsdfFont semibold2 = context.semibold != null ? context.semibold : semibold;
        if (scoreboardObjective != null && semibold != null) {
            Text displayName = scoreboardObjective.getDisplayName();
            List<ScoreboardModule.Data_ed> list = this.collectScores(scoreboardObjective.getScoreboard(), scoreboardObjective);
            float f = drawText(context, semibold2, displayName, 0.0F, 0.0F, 12.5F, true, false);
            float f1 = f;

            for (ScoreboardModule.Data_ed data : list) {
                float f2 = drawText(context, semibold, data.name(), 0.0F, 0.0F, 11.5F, false, false);
                if (data.score() != null) {
                    f2 += 8.0F + drawText(context, semibold, data.score(), 0.0F, 0.0F, 11.5F, false, false);
                }

                f1 = Math.max(f1, f2);
            }

            float getWidth = Math.max(96.0F, (float)Math.ceil((double)(f1 + 16.0F)));
            float getHeight = 27.0F + (float)list.size() * 11.0F;
            if (!var2) {
                return new Measure(getWidth, getHeight);
            } else {
                context.background(0.0F, 0.0F, getWidth, getHeight);
                float f8 = 6.0F;
                float size = 11.8125F;
                drawText(context, semibold2, displayName, (getWidth - f) / 2.0F, semibold2.centeredBaseline(f8 + 7.5F, size), 12.5F, true, true);
                f8 += 15.0F;

                for (ScoreboardModule.Data_ed data : list) {
                    float f4 = semibold.centeredBaseline(f8 + 5.5F, 10.8675F);
                    drawText(context, semibold, data.name(), 8.0F, f4, 11.5F, false, true);
                    if (data.score() != null) {
                        float f5 = drawText(context, semibold, data.score(), 0.0F, 0.0F, 11.5F, false, false);
                        drawText(context, semibold, data.score(), getWidth - 8.0F - f5, f4, 11.5F, false, true);
                    }

                    f8 += 11.0F;
                }

                return new Measure(getWidth, getHeight);
            }
        } else {
            return new Measure(96.0F, 20.0F);
        }
    }

    private ScoreboardObjective sidebarObjective(MinecraftClient client) {
        return !Removals.hides("Scoreboard") && client.world != null && client.world.getScoreboard() != null
            ? client.world.getScoreboard().getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR)
            : null;
    }

    private List<ScoreboardModule.Data_ed> collectScores(Scoreboard scoreboard, ScoreboardObjective scoreboardObjective) {
        NumberFormat numberFormatOr = scoreboardObjective.getNumberFormatOr(StyledNumberFormat.RED);
        ArrayList list = new ArrayList();

        for (ScoreboardEntry scoreboardEntry : scoreboard.getScoreboardEntries(scoreboardObjective).stream().filter(scoreboardEntry2 -> !scoreboardEntry2.hidden()).sorted(COMPARATOR_2).limit(15L).toList()) {
            Team scoreHolderTeam = scoreboard.getScoreHolderTeam(scoreboardEntry.owner());
            MutableText name = Team.decorateName(scoreHolderTeam, scoreboardEntry.name());
            boolean flag = scoreboardEntry.numberFormatOverride() == null && scoreboardObjective.getNumberFormat() == null;
            list.add(new ScoreboardModule.Data_ed(name, flag ? null : scoreboardEntry.formatted(numberFormatOr)));
        }

        return list;
    }

    private static int ensureReadableColor(int from) {
        int i = from >> 16 & 0xFF;
        int j = from >> 8 & 0xFF;
        int k = from & 0xFF;
        float f = (0.2126F * (float)i + 0.7152F * (float)j + 0.0722F * (float)k) / 255.0F;
        return f < 0.2F ? HudColors.lerp(from, -1, 0.2F - f) : from;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext context) {
        return this.sidebarObjective(MinecraftClient.getInstance()) != null;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ed(Text name, Text score) {
    }
}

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
    private static final float FLOAT_VALUE = 96.0F;
    private static final float FLOAT_VALUE_2 = 8.0F;
    private static final float FLOAT_VALUE_3 = 6.0F;
    private static final float FLOAT_VALUE_4 = 11.0F;
    private static final float FLOAT_VALUE_5 = 15.0F;
    private static final float FLOAT_VALUE_6 = 11.5F;
    private static final float FLOAT_VALUE_7 = 12.5F;
    private static final float FLOAT_VALUE_8 = 8.0F;
    private static final Comparator<ScoreboardEntry> COMPARATOR = Comparator.comparing(ScoreboardEntry::value)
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
    public void render(HudContext var1, float var2, float var3) {
        this.priv_wai(var1, true);
    }

    @Override
    public Measure measure(HudContext var1) {
        return this.priv_wai(var1, false);
    }

    private static float priv_lai(HudContext var0, MsdfFont var1, Text var2, float var3, float var4, float var5, boolean var6, boolean var7) {
        return Unnamed_Se.draw(
            var7 ? var0.penalizedPathLength : null,
            var1,
            var2,
            var3,
            var4,
            var5 * 0.945F,
            var0.getName,
            var0.getAlpha,
            var0x -> priv_mai(var0x),
            var6,
            (var4xx, var5xx, var6x) -> var0.textAtBaseline(var1, var4xx, var5xx, var4, var5, var6x)
        );
    }

    private Measure priv_wai(HudContext var1, boolean var2) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        ScoreboardObjective scoreboardobjective = this.priv_fai(minecraftclient);
        MsdfFont msdffont = var1.medium != null ? var1.medium : var1.regular;
        MsdfFont msdffont1 = var1.semibold != null ? var1.semibold : msdffont;
        if (scoreboardobjective != null && msdffont != null) {
            Text text = scoreboardobjective.getDisplayName();
            List<ScoreboardModule.Data_ed> list = this.priv_pai(scoreboardobjective.getScoreboard(), scoreboardobjective);
            float f = priv_lai(var1, msdffont1, text, 0.0F, 0.0F, 12.5F, true, false);
            float f1 = f;

            for (ScoreboardModule.Data_ed scoreboardmodule$data_ed : list) {
                float f2 = priv_lai(var1, msdffont, scoreboardmodule$data_ed.name(), 0.0F, 0.0F, 11.5F, false, false);
                if (scoreboardmodule$data_ed.score() != null) {
                    f2 += 8.0F + priv_lai(var1, msdffont, scoreboardmodule$data_ed.score(), 0.0F, 0.0F, 11.5F, false, false);
                }

                f1 = Math.max(f1, f2);
            }

            float f6 = Math.max(96.0F, (float)Math.ceil((double)(f1 + 16.0F)));
            float f7 = 27.0F + (float)list.size() * 11.0F;
            if (!var2) {
                return new Measure(f6, f7);
            } else {
                var1.background(0.0F, 0.0F, f6, f7);
                float f8 = 6.0F;
                float f3 = 11.8125F;
                priv_lai(var1, msdffont1, text, (f6 - f) / 2.0F, msdffont1.centeredBaseline(f8 + 7.5F, f3), 12.5F, true, true);
                f8 += 15.0F;

                for (ScoreboardModule.Data_ed scoreboardmodule$data_ed1 : list) {
                    float f4 = msdffont.centeredBaseline(f8 + 5.5F, 10.8675F);
                    priv_lai(var1, msdffont, scoreboardmodule$data_ed1.name(), 8.0F, f4, 11.5F, false, true);
                    if (scoreboardmodule$data_ed1.score() != null) {
                        float f5 = priv_lai(var1, msdffont, scoreboardmodule$data_ed1.score(), 0.0F, 0.0F, 11.5F, false, false);
                        priv_lai(var1, msdffont, scoreboardmodule$data_ed1.score(), f6 - 8.0F - f5, f4, 11.5F, false, true);
                    }

                    f8 += 11.0F;
                }

                return new Measure(f6, f7);
            }
        } else {
            return new Measure(96.0F, 20.0F);
        }
    }

    private ScoreboardObjective priv_fai(MinecraftClient var1) {
        return !Removals.hides("Scoreboard") && var1.world != null && var1.world.getScoreboard() != null
            ? var1.world.getScoreboard().getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR)
            : null;
    }

    private List<ScoreboardModule.Data_ed> priv_pai(Scoreboard var1, ScoreboardObjective var2) {
        NumberFormat numberformat = var2.getNumberFormatOr(StyledNumberFormat.RED);
        ArrayList arraylist = new ArrayList();

        for (ScoreboardEntry scoreboardentry : var1.getScoreboardEntries(var2).stream().filter(var0 -> !var0.hidden()).sorted(COMPARATOR).limit(15L).toList()) {
            Team team = var1.getScoreHolderTeam(scoreboardentry.owner());
            MutableText mutabletext = Team.decorateName(team, scoreboardentry.name());
            boolean flag = scoreboardentry.numberFormatOverride() == null && var2.getNumberFormat() == null;
            arraylist.add(new ScoreboardModule.Data_ed(mutabletext, flag ? null : scoreboardentry.formatted(numberformat)));
        }

        return arraylist;
    }

    private static int priv_mai(int var0) {
        int i = var0 >> 16 & 0xFF;
        int j = var0 >> 8 & 0xFF;
        int k = var0 & 0xFF;
        float f = (0.2126F * (float)i + 0.7152F * (float)j + 0.0722F * (float)k) / 255.0F;
        return f < 0.2F ? HudColors.lerp(var0, -1, 0.2F - f) : var0;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext var1) {
        return this.priv_fai(MinecraftClient.getInstance()) != null;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ed(Text name, Text score) {
    }
}

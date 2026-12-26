package zelesta.hud.module.impl.hud;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.PlayerListEntry;
import org.joml.Matrix3x2fStack;
import zelesta.hud.gui.ModuleToast;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.media.MediaTracker;
import zelesta.hud.module.HudModules;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.module.setting.HudModeSetting;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.Paint;

@Environment(EnvType.CLIENT)
public final class IslandModule extends HudElement {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final float FLOAT_VALUE = 9.0F;
    private static final float FLOAT_VALUE_2 = 7.2F;
    private static final float FLOAT_VALUE_3 = 7.5F;
    private static final float FLOAT_VALUE_4 = 6.5F;
    private static final float FLOAT_VALUE_5 = 190.0F;
    private static final float FLOAT_VALUE_6 = 118.0F;
    private static final MediaTracker.Track ZELESTA = new MediaTracker.Track("zelesta", "Tint Glass", true, "");
    private final HudModeSetting<IslandModule.Mode_cm> idle = this.add(new HudModeSetting<>("idle", IslandModule.Mode_cm.CLOCK_FPS));
    private final HudBooleanSetting notices = this.add(new HudBooleanSetting("notices", true));
    private final HudBooleanSetting music = this.add(new HudBooleanSetting("music", true));
    private final HudBooleanSetting timer = this.add(new HudBooleanSetting("timer", true));
    private final HudBooleanSetting victories = this.add(new HudBooleanSetting("victories", true));
    private String text = "";
    private String text2 = "";
    private int intValue;
    private int intValue2;
    private float floatValue = -1.0F;
    private IslandModule.Mode_da modeDa = IslandModule.Mode_da.IDLE;
    private String text3 = "";
    private String text4 = "";
    private String text5 = "";
    private String text6 = "";
    private String text7 = "";
    private int intValue3;
    private int intValue4;
    private float floatValue2 = -1.0F;
    private float floatValue3 = 1.0F;
    private boolean flag;
    private boolean flag2;
    private static final float FLOAT_VALUE_7 = 3.0F;
    private float floatValue4;
    private String text8 = "";
    private String text9 = "";

    public IslandModule() {
        super("island", false, HudAnchor.TOP, 0.0F, 5.0F);
    }

    @Override
    public int icon() {
        return 58181;
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        float f = var1.getAlpha;
        var1.getAlpha = f * this.floatValue3 * this.floatValue3;
        var1.clip(0.0F, 0.0F, var2, var3);
        if (this.flag2) {
            this.flag2 = false;
            var1.spring("is:scene", 0.0, 0.34, 0.9).snap(0.0);
        }

        float f1 = var1.animate("is:scene", 1.0F, 1.0F, 0.34, 0.9);
        float f2 = this.flag ? -3.0F * (1.0F - this.floatValue3) : 3.0F * (1.0F - f1);
        boolean flagx = Math.abs(f2) > 0.01F;
        Matrix3x2fStack matrix3x2fstack = var1.penalizedPathLength.getMatrices();
        if (flagx) {
            matrix3x2fstack.pushMatrix();
            matrix3x2fstack.translate(0.0F, f2);
        }

        switch (this.modeDa) {
            case IDLE:
                this.priv_pab(var1, var3);
                break;
            case MUSIC:
                this.priv_wab(var1, var2, var3);
                break;
            case TIMER:
                this.priv_lab(var1, var3);
                break;
            case MOMENT:
            case NOTICE:
                this.priv_mab(var1, var2, var3);
        }

        if (flagx) {
            matrix3x2fstack.popMatrix();
        }

        var1.unclip();
        var1.getAlpha = f;
    }

    public float reservedTop(float var1) {
        if (!this.isEnabled()) {
            return 0.0F;
        } else {
            float[] afloat = this.bounds();
            if (!(afloat[2] <= 0.0F) && !(afloat[1] > 40.0F)) {
                float f = afloat[0] + afloat[2] / 2.0F;
                return Math.abs(f - var1 / 2.0F) < 110.0F ? afloat[1] + afloat[3] : 0.0F;
            } else {
                return 0.0F;
            }
        }
    }

    public boolean showsNotices() {
        return this.isEnabled() && this.notices.isOn();
    }

    @Override
    public Measure measure(HudContext var1) {
        this.priv_fab(var1);

        return switch (this.modeDa) {
            case IDLE -> {
                float f2 = var1.textWidth(var1.semibold, this.text6, 7.2F);
                float f1 = this.text7.isEmpty() ? 0.0F : 9.0F + var1.textWidth(var1.regular, this.text7, 7.2F);
                yield new Measure(19.0F + f2 + f1 + 9.0F, 16.0F);
            }
            case MUSIC -> new Measure(28.0F + Math.min(var1.textWidth(var1.medium, this.text4, 7.2F), 118.0F) + 9.0F, 18.0F);
            case TIMER -> new Measure(23.0F + var1.textWidth(var1.semibold, this.text4, 7.5F) + 9.0F, 17.0F);
            case MOMENT, NOTICE -> {
                float f = Math.max(
                    var1.textWidth(var1.semibold, this.text4, 7.5F), this.text5.isEmpty() ? 0.0F : var1.textWidth(var1.regular, this.text5, 6.5F)
                );
                yield new Measure(25.0F + Math.min(f, 190.0F) + 9.0F + 3.0F, this.text5.isEmpty() ? 20.0F : 30.0F);
            }
        };
    }

    @Override
    public void onTick() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        String s = LocalTime.now().format(DATE_TIME_FORMATTER);
        String s1 = minecraftclient.getCurrentFps() + " fps";
        switch ((IslandModule.Mode_cm)this.idle.get()) {
            case CLOCK_FPS:
                this.text8 = s;
                this.text9 = s1;
                break;
            case CLOCK:
                this.text8 = s;
                this.text9 = "";
                break;
            case FPS_PING:
                this.text8 = s1;
                this.text9 = "";
                if (minecraftclient.getNetworkHandler() != null && minecraftclient.player != null && !minecraftclient.isIntegratedServerRunning()) {
                    PlayerListEntry playerlistentry = minecraftclient.getNetworkHandler().getPlayerListEntry(minecraftclient.player.getUuid());
                    if (playerlistentry != null) {
                        this.text9 = playerlistentry.getLatency() + " " + I18n.translate("zelesta.unit.ms", new Object[0]);
                    }
                }
                break;
            case HIDDEN:
                this.text8 = this.text9 = "";
        }
    }

    public void victory(Entity var1) {
        if (this.isEnabled() && this.victories.isOn() && var1 != null) {
            this.moment(58036, Paint.positive, I18n.translate("zelesta.island.victory", new Object[0]), var1.getName().getString(), 3.2F);
        }
    }

    private void priv_fab(HudContext var1) {
        float f = Paint.startTime();
        float f1 = Math.min(0.1F, f - this.floatValue4);
        if (!(f1 < 4.0E-4F)) {
            this.floatValue4 = f;
            ModuleToast.Shown moduletoast$shown = this.notices.isOn() && !var1.preview ? ModuleToast.shown() : null;
            MediaTracker.Track mediatracker$track = !this.music.isOn()
                ? MediaTracker.Track.NONE
                : (var1.preview ? ZELESTA : (HudModules.music() != null ? HudModules.music().track() : MediaTracker.Track.NONE));
            StopwatchModule stopwatchmodule = HudModules.stopwatch();
            IslandModule.Mode_da islandmodule$mode_da;
            String s;
            if (moduletoast$shown != null) {
                islandmodule$mode_da = IslandModule.Mode_da.NOTICE;
                s = "notice:" + moduletoast$shown.message() + "|" + moduletoast$shown.subtitle();
            } else if (f < this.floatValue) {
                islandmodule$mode_da = IslandModule.Mode_da.MOMENT;
                s = "moment:" + this.text + "|" + this.text2;
            } else if (this.timer.isOn() && stopwatchmodule != null && stopwatchmodule.isRunning()) {
                islandmodule$mode_da = IslandModule.Mode_da.TIMER;
                s = "timer";
            } else if (mediatracker$track.present() && mediatracker$track.isPlaying()) {
                islandmodule$mode_da = IslandModule.Mode_da.MUSIC;
                s = "music:" + mediatracker$track.message();
            } else {
                islandmodule$mode_da = IslandModule.Mode_da.IDLE;
                s = "idle";
            }

            boolean flagx = s.equals(this.text3);
            this.flag = !flagx;
            this.floatValue3 = MathHelper.clamp(this.floatValue3 + (float)(flagx ? 1 : -1) * f1 / (flagx ? 0.16F : 0.09F), 0.0F, 1.0F);
            if (!flagx && this.floatValue3 <= 0.001F) {
                this.modeDa = islandmodule$mode_da;
                this.text3 = s;
                this.flag2 = true;
            }

            switch (this.modeDa) {
                case IDLE:
                    this.text6 = this.text8;
                    this.text7 = this.text9;
                    this.intValue4 = var1.accent();
                    break;
                case MUSIC:
                    if (mediatracker$track.present()) {
                        this.text4 = mediatracker$track.message();
                        this.text5 = mediatracker$track.artist();
                    }

                    this.intValue4 = var1.accent();
                    break;
                case TIMER:
                    this.text4 = stopwatchmodule == null ? "" : stopwatchmodule.delayMs();
                    this.text5 = "";
                    this.intValue3 = 57824;
                    this.intValue4 = var1.accent();
                    break;
                case MOMENT:
                    this.text4 = this.text;
                    this.text5 = this.text2;
                    this.intValue4 = this.intValue2;
                    this.intValue3 = this.intValue;
                    this.floatValue2 = -1.0F;
                    break;
                case NOTICE:
                    if (moduletoast$shown != null) {
                        this.text4 = moduletoast$shown.message();
                        this.text5 = moduletoast$shown.subtitle();
                        this.intValue4 = moduletoast$shown.kind();
                        this.floatValue2 = moduletoast$shown.remaining();
                    }

                    this.intValue3 = 0;
            }
        }
    }

    private void priv_mab(HudContext var1, float var2, float var3) {
        float f = var3 / 2.0F;
        float f1 = 9.0F;
        if (this.intValue3 != 0) {
            var1.icon(this.intValue3, f1 + 4.5F, f, 10.0F, this.intValue4);
        } else {
            var1.fill(f1 + 1.0F, f - 3.5F, 7.0F, 7.0F, 3.5F, this.intValue4);
        }

        f1 += 16.0F;
        if (this.text5.isEmpty()) {
            var1.centeredText(var1.semibold, this.text4, f1, f, 7.5F, var1.getName);
        } else {
            float f2 = var1.semibold.capHeight(7.0875F);
            float f3 = var1.regular.capHeight(6.1425F);
            float f4 = 3.0F;
            var1.centeredText(var1.semibold, this.text4, f1, f - (f3 + f4) / 2.0F, 7.5F, var1.getName);
            var1.centeredText(var1.regular, this.text5, f1, f + (f2 + f4) / 2.0F, 6.5F, var1.secondary);
        }

        if (this.floatValue2 >= 0.0F) {
            var1.fill(var3 / 2.0F, var3 - 2.6F, (var2 - var3) * this.floatValue2, 1.2F, 0.6F, HudColors.withAlpha(this.intValue4, 153));
        }
    }

    public void moment(int var1, int var2, String var3, String var4, float var5) {
        this.intValue = var1;
        this.intValue2 = var2;
        this.text = var3;
        this.text2 = var4 == null ? "" : var4;
        this.floatValue = Paint.startTime() + var5;
    }

    private void priv_pab(HudContext var1, float var2) {
        float f = 9.0F;
        float f1 = var2 / 2.0F;
        var1.fill(f, (var2 - 5.0F) / 2.0F, 5.0F, 5.0F, 2.5F, this.intValue4);
        f += 10.0F;
        if (this.text7.isEmpty()) {
            var1.centeredText(var1.semibold, this.text6, f, f1, 7.2F, var1.getName);
        } else {
            float f2 = 6.804F;
            float f3 = var1.semibold.centeredBaseline(f1, f2);
            f += var1.textAtBaseline(var1.semibold, this.text6, f, f3, 7.2F, var1.getName);
            var1.textAtBaseline(var1.regular, this.text7, f + 9.0F, f3, 7.2F, var1.secondary);
        }
    }

    private void priv_wab(HudContext var1, float var2, float var3) {
        float f = Paint.startTime();
        float f1 = var3 / 2.0F + 5.0F;

        for (int i = 0; i < 4; i++) {
            float f2 = 0.5F + 0.5F * MathHelper.sin((double)(f * (5.2F + (float)i * 1.3F) + (float)i * 1.9F));
            float f3 = 3.0F + 7.0F * f2 * f2;
            var1.fill(9.0F + (float)i * 3.4F, f1 - f3, 2.0F, f3, 1.0F, this.intValue4);
        }

        float f8 = 28.0F;
        float f9 = var2 - f8 - 9.0F;
        float f10 = var1.textWidth(var1.medium, this.text4, 7.2F);
        float f4 = 0.0F;
        if (f10 > f9) {
            float f5 = f10 - f9;
            float f6 = f5 * 2.0F + 56.0F;
            float f7 = f * 13.0F % f6;
            f4 = f7 < 28.0F ? 0.0F : (f7 < 28.0F + f5 ? f7 - 28.0F : (f7 < 56.0F + f5 ? f5 : f6 - f7));
        }

        var1.clip(f8, 0.0F, f9, var3);
        var1.centeredText(var1.medium, this.text4, f8 - f4, var3 / 2.0F, 7.2F, var1.getName);
        var1.unclip();
    }

    private void priv_lab(HudContext var1, float var2) {
        var1.icon(this.intValue3, 13.5F, var2 / 2.0F, 9.0F, this.intValue4);
        var1.centeredText(var1.semibold, this.text4, 23.0F, var2 / 2.0F, 7.5F, var1.getName);
    }

    @Override
    public boolean hasEnoughInfo(HudContext var1) {
        this.priv_fab(var1);
        return this.modeDa != IslandModule.Mode_da.IDLE || this.idle.get() != IslandModule.Mode_cm.HIDDEN || var1.preview;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_cm {
        CLOCK_FPS,
        CLOCK,
        FPS_PING,
        HIDDEN;
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_da {
        IDLE,
        MUSIC,
        TIMER,
        MOMENT,
        NOTICE;
    }
}

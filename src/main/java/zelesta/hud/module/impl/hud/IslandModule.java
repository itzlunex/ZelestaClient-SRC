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
    private static final float FLOAT_VALUE_43 = 9.0F;
    private static final float FLOAT_VALUE_44 = 7.2F;
    private static final float FLOAT_VALUE_45 = 7.5F;
    private static final float FLOAT_VALUE_46 = 6.5F;
    private static final float FLOAT_VALUE_47 = 190.0F;
    private static final float FLOAT_VALUE_48 = 118.0F;
    private static final MediaTracker.Track ZELESTA = new MediaTracker.Track("zelesta", "Tint Glass", true, "");
    private final HudModeSetting<IslandModule.Mode_cm> idle = this.add(new HudModeSetting<>("idle", IslandModule.Mode_cm.CLOCK_FPS));
    private final HudBooleanSetting notices = this.add(new HudBooleanSetting("notices", true));
    private final HudBooleanSetting music = this.add(new HudBooleanSetting("music", true));
    private final HudBooleanSetting timer = this.add(new HudBooleanSetting("timer", true));
    private final HudBooleanSetting victories = this.add(new HudBooleanSetting("victories", true));
    private String text = "";
    private String text3 = "";
    private int icon;
    private int color;
    private float floatValue7 = -1.0F;
    private IslandModule.Mode_da idle2 = IslandModule.Mode_da.IDLE;
    private String text4 = "";
    private String text5 = "";
    private String text6 = "";
    private String text7 = "";
    private String text8 = "";
    private int icon2;
    private int color2;
    private float floatValue8 = -1.0F;
    private float floatValue9 = 1.0F;
    private boolean flag5;
    private boolean flag6;
    private static final float FLOAT_VALUE_49 = 3.0F;
    private float startTime;
    private String text9 = "";
    private String text10 = "";

    public IslandModule() {
        super("island", false, HudAnchor.TOP, 0.0F, 5.0F);
    }

    @Override
    public int icon() {
        return 58181;
    }

    @Override
    public void render(HudContext context, float innerWidth, float contentHeight) {
        float getAlpha = context.getAlpha;
        context.getAlpha = getAlpha * this.floatValue9 * this.floatValue9;
        context.clip(0.0F, 0.0F, innerWidth, contentHeight);
        if (this.flag6) {
            this.flag6 = false;
            context.spring("is:scene", 0.0, 0.34, 0.9).snap(0.0);
        }

        float f1 = context.animate("is:scene", 1.0F, 1.0F, 0.34, 0.9);
        float f2 = this.flag5 ? -3.0F * (1.0F - this.floatValue9) : 3.0F * (1.0F - f1);
        boolean flagx = Math.abs(f2) > 0.01F;
        Matrix3x2fStack matrices = context.penalizedPathLength.getMatrices();
        if (flagx) {
            matrices.pushMatrix();
            matrices.translate(0.0F, f2);
        }

        switch (this.idle2) {
            case IDLE:
                this.drawIdleContent(context, contentHeight);
                break;
            case MUSIC:
                this.drawMusicContent(context, innerWidth, contentHeight);
                break;
            case TIMER:
                this.drawTimerContent(context, contentHeight);
                break;
            case MOMENT:
            case NOTICE:
                this.drawNoticeContent(context, innerWidth, contentHeight);
        }

        if (flagx) {
            matrices.popMatrix();
        }

        context.unclip();
        context.getAlpha = getAlpha;
    }

    public float reservedTop(float scaledWindowWidth) {
        if (!this.isEnabled()) {
            return 0.0F;
        } else {
            float[] bounds = this.bounds();
            if (!(bounds[2] <= 0.0F) && !(bounds[1] > 40.0F)) {
                float f = bounds[0] + bounds[2] / 2.0F;
                return Math.abs(f - scaledWindowWidth / 2.0F) < 110.0F ? bounds[1] + bounds[3] : 0.0F;
            } else {
                return 0.0F;
            }
        }
    }

    public boolean showsNotices() {
        return this.isEnabled() && this.notices.isOn();
    }

    @Override
    public Measure measure(HudContext context) {
        this.updateIslandState(context);

        return switch (this.idle2) {
            case IDLE -> {
                float f2 = context.textWidth(context.semibold, this.text7, 7.2F);
                float f1 = this.text8.isEmpty() ? 0.0F : 9.0F + context.textWidth(context.regular, this.text8, 7.2F);
                yield new Measure(19.0F + f2 + f1 + 9.0F, 16.0F);
            }
            case MUSIC -> new Measure(28.0F + Math.min(context.textWidth(context.medium, this.text5, 7.2F), 118.0F) + 9.0F, 18.0F);
            case TIMER -> new Measure(23.0F + context.textWidth(context.semibold, this.text5, 7.5F) + 9.0F, 17.0F);
            case MOMENT, NOTICE -> {
                float f = Math.max(
                    context.textWidth(context.semibold, this.text5, 7.5F), this.text6.isEmpty() ? 0.0F : context.textWidth(context.regular, this.text6, 6.5F)
                );
                yield new Measure(25.0F + Math.min(f, 190.0F) + 9.0F + 3.0F, this.text6.isEmpty() ? 20.0F : 30.0F);
            }
        };
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        String text = LocalTime.now().format(DATE_TIME_FORMATTER);
        String text2 = client.getCurrentFps() + " fps";
        switch ((IslandModule.Mode_cm)this.idle.get()) {
            case CLOCK_FPS:
                this.text9 = text;
                this.text10 = text2;
                break;
            case CLOCK:
                this.text9 = text;
                this.text10 = "";
                break;
            case FPS_PING:
                this.text9 = text2;
                this.text10 = "";
                if (client.getNetworkHandler() != null && client.player != null && !client.isIntegratedServerRunning()) {
                    PlayerListEntry playerListEntry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                    if (playerListEntry != null) {
                        this.text10 = playerListEntry.getLatency() + " " + I18n.translate("zelesta.unit.ms", new Object[0]);
                    }
                }
                break;
            case HIDDEN:
                this.text9 = this.text10 = "";
        }
    }

    public void victory(Entity entity) {
        if (this.isEnabled() && this.victories.isOn() && entity != null) {
            this.moment(58036, Paint.positive, I18n.translate("zelesta.island.victory", new Object[0]), entity.getName().getString(), 3.2F);
        }
    }

    private void updateIslandState(HudContext context) {
        float startTime = Paint.startTime();
        float deltaStartTime = Math.min(0.1F, startTime - this.startTime);
        if (!(deltaStartTime < 4.0E-4F)) {
            this.startTime = startTime;
            ModuleToast.Shown shown = this.notices.isOn() && !context.preview ? ModuleToast.shown() : null;
            MediaTracker.Track track = !this.music.isOn()
                ? MediaTracker.Track.NONE
                : (context.preview ? ZELESTA : (HudModules.music() != null ? HudModules.music().track() : MediaTracker.Track.NONE));
            StopwatchModule stopwatch = HudModules.stopwatch();
            IslandModule.Mode_da idle;
            String s;
            if (shown != null) {
                idle = IslandModule.Mode_da.NOTICE;
                s = "notice:" + shown.message() + "|" + shown.subtitle();
            } else if (startTime < this.floatValue7) {
                idle = IslandModule.Mode_da.MOMENT;
                s = "moment:" + this.text + "|" + this.text3;
            } else if (this.timer.isOn() && stopwatch != null && stopwatch.isRunning()) {
                idle = IslandModule.Mode_da.TIMER;
                s = "timer";
            } else if (track.present() && track.isPlaying()) {
                idle = IslandModule.Mode_da.MUSIC;
                s = "music:" + track.message();
            } else {
                idle = IslandModule.Mode_da.IDLE;
                s = "idle";
            }

            boolean flagx = s.equals(this.text4);
            this.flag5 = !flagx;
            this.floatValue9 = MathHelper.clamp(this.floatValue9 + (float)(flagx ? 1 : -1) * deltaStartTime / (flagx ? 0.16F : 0.09F), 0.0F, 1.0F);
            if (!flagx && this.floatValue9 <= 0.001F) {
                this.idle2 = idle;
                this.text4 = s;
                this.flag6 = true;
            }

            switch (this.idle2) {
                case IDLE:
                    this.text7 = this.text9;
                    this.text8 = this.text10;
                    this.color2 = context.accent();
                    break;
                case MUSIC:
                    if (track.present()) {
                        this.text5 = track.message();
                        this.text6 = track.artist();
                    }

                    this.color2 = context.accent();
                    break;
                case TIMER:
                    this.text5 = stopwatch == null ? "" : stopwatch.delayMs();
                    this.text6 = "";
                    this.icon2 = 57824;
                    this.color2 = context.accent();
                    break;
                case MOMENT:
                    this.text5 = this.text;
                    this.text6 = this.text3;
                    this.color2 = this.color;
                    this.icon2 = this.icon;
                    this.floatValue8 = -1.0F;
                    break;
                case NOTICE:
                    if (shown != null) {
                        this.text5 = shown.message();
                        this.text6 = shown.subtitle();
                        this.color2 = shown.kind();
                        this.floatValue8 = shown.remaining();
                    }

                    this.icon2 = 0;
            }
        }
    }

    private void drawNoticeContent(HudContext context, float innerWidth, float contentHeight) {
        float halfContentHeight = contentHeight / 2.0F;
        float x = 9.0F;
        if (this.icon2 != 0) {
            context.icon(this.icon2, x + 4.5F, halfContentHeight, 10.0F, this.color2);
        } else {
            context.fill(x + 1.0F, halfContentHeight - 3.5F, 7.0F, 7.0F, 3.5F, this.color2);
        }

        x += 16.0F;
        if (this.text6.isEmpty()) {
            context.centeredText(context.semibold, this.text5, x, halfContentHeight, 7.5F, context.getName);
        } else {
            float f2 = context.semibold.capHeight(7.0875F);
            float f3 = context.regular.capHeight(6.1425F);
            float f4 = 3.0F;
            context.centeredText(context.semibold, this.text5, x, halfContentHeight - (f3 + f4) / 2.0F, 7.5F, context.getName);
            context.centeredText(context.regular, this.text6, x, halfContentHeight + (f2 + f4) / 2.0F, 6.5F, context.secondary);
        }

        if (this.floatValue8 >= 0.0F) {
            context.fill(contentHeight / 2.0F, contentHeight - 2.6F, (innerWidth - contentHeight) * this.floatValue8, 1.2F, 0.6F, HudColors.withAlpha(this.color2, 153));
        }
    }

    public void moment(int icon, int color, String text, String text2, float var5) {
        this.icon = icon;
        this.color = color;
        this.text = text;
        this.text3 = text2 == null ? "" : text2;
        this.floatValue7 = Paint.startTime() + var5;
    }

    private void drawIdleContent(HudContext context, float contentHeight) {
        float x = 9.0F;
        float halfContentHeight = contentHeight / 2.0F;
        context.fill(x, (contentHeight - 5.0F) / 2.0F, 5.0F, 5.0F, 2.5F, this.color2);
        x += 10.0F;
        if (this.text8.isEmpty()) {
            context.centeredText(context.semibold, this.text7, x, halfContentHeight, 7.2F, context.getName);
        } else {
            float size = 6.804F;
            float f3 = context.semibold.centeredBaseline(halfContentHeight, size);
            x += context.textAtBaseline(context.semibold, this.text7, x, f3, 7.2F, context.getName);
            context.textAtBaseline(context.regular, this.text8, x + 9.0F, f3, 7.2F, context.secondary);
        }
    }

    private void drawMusicContent(HudContext context, float innerWidth, float contentHeight) {
        float startTime = Paint.startTime();
        float f1 = contentHeight / 2.0F + 5.0F;

        for (int i = 0; i < 4; i++) {
            float f2 = 0.5F + 0.5F * MathHelper.sin((double)(startTime * (5.2F + (float)i * 1.3F) + (float)i * 1.9F));
            float height = 3.0F + 7.0F * f2 * f2;
            context.fill(9.0F + (float)i * 3.4F, f1 - height, 2.0F, height, 1.0F, this.color2);
        }

        float x = 28.0F;
        float innerWidth2 = innerWidth - x - 9.0F;
        float f10 = context.textWidth(context.medium, this.text5, 7.2F);
        float f4 = 0.0F;
        if (f10 > innerWidth2) {
            float f5 = f10 - innerWidth2;
            float f6 = f5 * 2.0F + 56.0F;
            float f7 = startTime * 13.0F % f6;
            f4 = f7 < 28.0F ? 0.0F : (f7 < 28.0F + f5 ? f7 - 28.0F : (f7 < 56.0F + f5 ? f5 : f6 - f7));
        }

        context.clip(x, 0.0F, innerWidth2, contentHeight);
        context.centeredText(context.medium, this.text5, x - f4, contentHeight / 2.0F, 7.2F, context.getName);
        context.unclip();
    }

    private void drawTimerContent(HudContext context, float contentHeight) {
        context.icon(this.icon2, 13.5F, contentHeight / 2.0F, 9.0F, this.color2);
        context.centeredText(context.semibold, this.text5, 23.0F, contentHeight / 2.0F, 7.5F, context.getName);
    }

    @Override
    public boolean hasEnoughInfo(HudContext context) {
        this.updateIslandState(context);
        return this.idle2 != IslandModule.Mode_da.IDLE || this.idle.get() != IslandModule.Mode_cm.HIDDEN || context.preview;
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

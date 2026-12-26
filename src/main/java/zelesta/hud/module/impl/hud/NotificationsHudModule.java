package zelesta.hud.module.impl.hud;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.MinecraftClient;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.render.Corners;
import zelesta.hud.render.Paint;
import zelesta.hud.render.gpu.TextureQuads;
import zelesta.topka.other.screen.clickgui.GuiIcons;
import zelesta.topka.other.screen.clickgui.ModuleIconCells;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public final class NotificationsHudModule extends HudElement {
    private static final List<NotificationsHudModule.Data_pu> LIST = new ArrayList<>();
    private static final int INT_VALUE_8 = 5;
    private static final int INT_VALUE_9 = 12;
    private static final long LONG_VALUE_6 = 2800L;
    private static final long LONG_VALUE_7 = 220L;
    private static final long LONG_VALUE_8 = 420L;
    private static final float FLOAT_VALUE_76 = 22.0F;
    private static final float FLOAT_VALUE_77 = 26.0F;
    private static final float FLOAT_VALUE_78 = 260.0F;
    private static volatile NotificationsHudModule.Progress progress;
    private static final float FLOAT_VALUE_79 = 11.0F;
    private final HudBooleanSetting moduleIcons = this.add(new HudBooleanSetting("module_icons", true));
    private final PieceLayout pieceLayout9 = this.pieces().readout(PieceLayout.Readout.BAR).build();

    public NotificationsHudModule() {
        super("notifications", false, HudAnchor.TOP, 0.0F, 137.0F);
    }

    public static void push(String name, boolean isEnabled) {
        push(name, isEnabled, -1);
    }

    public static void push(String name, boolean enabled, int icon) {
        long now = System.currentTimeMillis();
        synchronized (LIST) {
            LIST.add(new NotificationsHudModule.Data_pu(name, enabled, icon, now, now + 2800L));
            int j = 0;

            for (int k = LIST.size() - 1; k >= 0; k--) {
                NotificationsHudModule.Data_pu data = LIST.get(k);
                if (!data.fading(now)) {
                    if (++j > 5) {
                        LIST.set(
                            k,
                            new NotificationsHudModule.Data_pu(
                                data.name(),
                                data.enabled(),
                                data.icon(),
                                data.timestamp(),
                                now
                            )
                        );
                    }
                }
            }

            while (LIST.size() > 12) {
                LIST.remove(0);
            }
        }
    }

    public static NotificationsHudModule.Progress progress() {
        return progress;
    }

    @Override
    public int icon() {
        return 57433;
    }

    @Override
    public void render(HudContext hud, float innerWidth, float contentHeight) {
        long now = System.currentTimeMillis();
        List<NotificationsHudModule.Data_pu> list = this.activeNotifications(hud, now);
        NotificationsHudModule.Progress progress2 = progress;
        if (!list.isEmpty() || progress2 != null) {
            float getAlpha = hud.getAlpha;
            float y = 0.0F;
            if (progress2 != null) {
                PieceStyle.Cell cell = this.progressCell(progress2);
                float w = this.progressWidth(hud, progress2);
                cell.x = (innerWidth - w) / 2.0F;
                cell.y = y;
                cell.w = w;
                PieceStyle.el(hud.penalizedPathLength, hud, cell);
                float width = w - 12.0F;
                if (progress2.fraction() >= 0.0F) {
                    PieceStyle.rr(hud.penalizedPathLength, cell.x + 6.0F, cell.y + 19.0F, width, 2.0F, 1.0F, 872415231, hud.getAlpha);
                }

                float width2 = width * Math.clamp(progress2.fraction(), 0.0F, 1.0F);
                if (width2 > 1.0F) {
                    PieceStyle.rr(hud.penalizedPathLength, cell.x + 6.0F, cell.y + 19.0F, width2, 2.0F, 1.0F, PieceStyle.A(), hud.getAlpha);
                }

                y += 26.0F;
                if (progress2.extra() != null) {
                    PieceStyle.Cell cell2 = this.progressExtraCell(progress2);
                    cell2.x = cell.x;
                    cell2.y = y;
                    cell2.w = w;
                    PieceStyle.el(hud.penalizedPathLength, hud, cell2);
                    y += 26.0F;
                }
            }

            for (NotificationsHudModule.Data_pu data : list) {
                float f17 = data.intro(now);
                float f18 = data.outro(now);
                float f19 = f17 * (1.0F - f18);
                float y2 = y + (1.0F - f17) * -12.0F + f18 * -6.0F;
                y += 26.0F * f19;
                if (!(f19 <= 0.005F)) {
                    hud.getAlpha = getAlpha * f19;
                    PieceStyle.Cell cell = this.notificationCell(data);
                    float width = PieceStyle.el(null, hud, cell).getWidth();
                    cell.x = (innerWidth - width) / 2.0F;
                    cell.y = y2;
                    PieceStyle.el(hud.penalizedPathLength, hud, cell);
                    if (this.hasModuleIcon(data)) {
                        this.drawModuleIcon(hud, data.icon(), cell.x + 9.0F + 5.5F, cell.y + 11.0F);
                    }

                    float width2 = 16.0F;
                    float height = 9.0F;
                    float x = cell.x + width - width2 - 6.0F;
                    float y3 = cell.y + (22.0F - height) / 2.0F;
                    float f10 = data.enabled() ? 0.2F + 0.8F * f17 : 0.8F * (1.0F - f17);
                    int color = ColorUtil.interpolateColor2(-14012868, -13707917, Math.clamp(f10, 0.0F, 1.0F));
                    float clamped = Math.clamp(1.0F - (float)(now - data.timestamp()) / 3220.0F, 0.0F, 1.0F);
                    PieceLayout.Readout readout = this.pieceLayout9.readout(PieceLayout.Readout.BAR);
                    int color2 = data.enabled() ? -13707917 : -1547697;
                    if (readout == PieceLayout.Readout.RING) {
                        float x2 = x + width2 / 2.0F;
                        float centerY = cell.y + 11.0F;
                        PieceStyle.ring(hud.penalizedPathLength, hud, x2, centerY, 6.0F, 1.6F, 1.0F, -14012868);
                        PieceStyle.ring(hud.penalizedPathLength, hud, x2, centerY, 6.0F, 1.6F, clamped, color2);
                    } else if (readout == PieceLayout.Readout.TIMER) {
                        String text = String.format(Locale.ROOT, "%.1fs", clamped * 3220.0F / 1000.0F);
                        PieceStyle.txt(hud.penalizedPathLength, hud, text, x + width2, cell.y + 11.0F, 11.0F, PieceStyle.A(), true, 1);
                    } else {
                        PieceStyle.rr(hud.penalizedPathLength, x, y3, width2, height, height / 2.0F, color, hud.getAlpha);
                        float radius = 3.0F;
                        float f22 = width2 - radius * 2.0F - 2.4F;
                        float x2 = x + 1.2F + f22 * f10;
                        float y4 = y3 + (height - radius * 2.0F) / 2.0F;
                        PieceStyle.rr(hud.penalizedPathLength, x2, y4, radius * 2.0F, radius * 2.0F, radius, -1, hud.getAlpha);
                        float width3 = (width - 12.0F) * clamped;
                        if (width3 > 1.0F) {
                            PieceStyle.rr(
                                hud.penalizedPathLength, cell.x + 6.0F, cell.y + 21.5F, width3, 1.2F, 0.6F, PieceStyle.A(), hud.getAlpha
                            );
                        }
                    }
                }
            }

            hud.getAlpha = getAlpha;
        }
    }

    private static float smoothStep(float var0) {
        float clamped = Math.clamp(var0, 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    @Override
    public boolean popsIn() {
        return false;
    }

    @Override
    public Measure measure(HudContext hud) {
        long now = System.currentTimeMillis();
        List<NotificationsHudModule.Data_pu> list = this.activeNotifications(hud, now);
        NotificationsHudModule.Progress progress2 = progress;
        float getWidth = progress2 == null ? 0.0F : this.progressWidth(hud, progress2);
        float f1 = progress2 == null ? 0.0F : 26.0F * (float)progress2.rows();
        if (list.isEmpty() && progress2 == null) {
            return new Measure(1.0F, 1.0F);
        } else {
            for (NotificationsHudModule.Data_pu data : list) {
                getWidth = Math.max(getWidth, PieceStyle.el(null, hud, this.notificationCell(data)).getWidth());
                f1 += 26.0F * data.presence(now);
            }

            return new Measure(getWidth, Math.max(1.0F, f1));
        }
    }

    private void drawModuleIcon(HudContext hud, int var2, float centerX, float centerY) {
        AbstractTexture texture = MinecraftClient.getInstance().getTextureManager().getTexture(GuiIcons.icons());
        GuiIcons.IconCell iconCell = GuiIcons.iconCell(var2);
        int color = PieceStyle.A();
        int color2 = Paint.gradient(color) ? Paint.gradientEnd() : color;
        TextureQuads.tinted(
            hud.penalizedPathLength,
            texture,
            iconCell.u0(),
            iconCell.v0(),
            iconCell.u1(),
            iconCell.v1(),
            iconCell.left(centerX, 11.0F),
            iconCell.top(centerY, 11.0F),
            11.0F,
            11.0F,
            Corners.NONE,
            hud.getAlpha,
            color,
            color2
        );
    }

    private PieceStyle.Cell progressExtraCell(NotificationsHudModule.Progress progress) {
        PieceStyle.Cell cell = new PieceStyle.Cell();
        cell.h = 22.0F;
        cell.fill = -16777216;
        cell.r = 8.0F;
        cell.text = progress.extra();
        cell.color = -7631975;
        cell.padR = 9.0F;
        cell.padL = 9.0F;
        cell.fontSize = 13.5F;
        return cell;
    }

    private PieceStyle.Cell progressCell(NotificationsHudModule.Progress progress) {
        PieceStyle.Cell cell = new PieceStyle.Cell();
        cell.h = 22.0F;
        cell.fill = -16777216;
        cell.r = 8.0F;
        cell.text = progress.fraction() < 0.0F
            ? progress.title() + " "
            : progress.title() + " " + Math.round(Math.clamp(progress.fraction(), 0.0F, 1.0F) * 100.0F) + "% ";
        cell.color = -1250062;
        cell.text2 = progress.detail();
        cell.color2 = -7631975;
        cell.padR = 9.0F;
        cell.padL = 9.0F;
        cell.fontSize = 14.5F;
        return cell;
    }

    private PieceStyle.Cell notificationCell(NotificationsHudModule.Data_pu data) {
        PieceStyle.Cell cell = new PieceStyle.Cell();
        cell.h = 22.0F;
        cell.fill = -16777216;
        cell.r = 8.0F;
        cell.text = data.name() + " ";
        cell.color = -1250062;
        cell.text2 = data.enabled() ? "enabled" : "disabled";
        cell.color2 = data.enabled() ? PieceStyle.A() : -1250062;
        cell.padR = 26.0F;
        cell.padL = this.hasModuleIcon(data) ? 25.0F : 9.0F;
        cell.fontSize = 14.5F;
        cell.w = cell.padL
            + PieceStyle.measureText(null, cell.text, cell.fontSize, false)
            + Math.max(
                PieceStyle.measureText(null, "enabled", cell.fontSize, false),
                PieceStyle.measureText(null, "disabled", cell.fontSize, false)
            )
            + cell.padR;
        return cell;
    }

    private boolean hasModuleIcon(NotificationsHudModule.Data_pu data) {
        return data.icon() >= 0 && this.moduleIcons.isOn();
    }

    private float progressWidth(HudContext hud, NotificationsHudModule.Progress progress) {
        float width = Math.max(260.0F, PieceStyle.el(null, hud, this.progressCell(progress)).getWidth());
        return progress.extra() == null ? width : Math.max(width, PieceStyle.el(null, hud, this.progressExtraCell(progress)).getWidth());
    }

    private List<NotificationsHudModule.Data_pu> activeNotifications(HudContext hud, long now) {
        ArrayList list = new ArrayList();
        synchronized (LIST) {
            Iterator iterator = LIST.iterator();

            while (iterator.hasNext()) {
                NotificationsHudModule.Data_pu data = (NotificationsHudModule.Data_pu)iterator.next();
                if (data.expired(now)) {
                    iterator.remove();
                } else {
                    list.add(data);
                }
            }
        }

        if (list.isEmpty() && hud != null && hud.preview) {
            list.add(new NotificationsHudModule.Data_pu("Attack Aura", true, ModuleIconCells.cell("Attack Aura"), now - 1000L, now + 1000L));
            list.add(new NotificationsHudModule.Data_pu("No Slow", false, ModuleIconCells.cell("No Slow"), now - 500L, now + 1000L));
        }

        return list;
    }

    @Override
    public float minimumStackHeight() {
        return 26.0F;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext context) {
        synchronized (LIST) {
            return !LIST.isEmpty() || progress != null || context != null && context.preview;
        }
    }

    public static void setProgress(NotificationsHudModule.Progress progress2) {
        progress = progress2;
    }

    @Environment(EnvType.CLIENT)
    public static record Data_pu(String name, boolean enabled, int icon, long timestamp, long fadeStart) {
        public boolean expired(long now) {
            return now >= this.fadeStart + 420L;
        }

        public float outro(long now) {
            return NotificationsHudModule.smoothStep((float)(now - this.fadeStart) / 420.0F);
        }

        public boolean fading(long now) {
            return now >= this.fadeStart;
        }

        public float intro(long now) {
            return NotificationsHudModule.smoothStep((float)(now - this.timestamp) / 220.0F);
        }

        public float presence(long now) {
            return this.intro(now) * (1.0F - this.outro(now));
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Progress(String title, String detail, float fraction, String extra) {
        public int rows() {
            return this.extra == null ? 1 : 2;
        }
    }
}

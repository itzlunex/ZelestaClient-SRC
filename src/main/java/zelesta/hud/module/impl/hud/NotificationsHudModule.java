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
    private static final int INT_VALUE = 5;
    private static final int INT_VALUE_2 = 12;
    private static final long LONG_VALUE = 2800L;
    private static final long LONG_VALUE_2 = 220L;
    private static final long LONG_VALUE_3 = 420L;
    private static final float FLOAT_VALUE = 22.0F;
    private static final float FLOAT_VALUE_2 = 26.0F;
    private static final float FLOAT_VALUE_3 = 260.0F;
    private static volatile NotificationsHudModule.Progress progress;
    private static final float FLOAT_VALUE_4 = 11.0F;
    private final HudBooleanSetting moduleIcons = this.add(new HudBooleanSetting("module_icons", true));
    private final PieceLayout pieceLayout = this.pieces().readout(PieceLayout.Readout.BAR).build();

    public NotificationsHudModule() {
        super("notifications", false, HudAnchor.TOP, 0.0F, 137.0F);
    }

    public static void push(String var0, boolean var1) {
        push(var0, var1, -1);
    }

    public static void push(String var0, boolean var1, int var2) {
        long i = System.currentTimeMillis();
        synchronized (LIST) {
            LIST.add(new NotificationsHudModule.Data_pu(var0, var1, var2, i, i + 2800L));
            int j = 0;

            for (int k = LIST.size() - 1; k >= 0; k--) {
                NotificationsHudModule.Data_pu notificationshudmodule$data_pu = LIST.get(k);
                if (!notificationshudmodule$data_pu.fading(i)) {
                    if (++j > 5) {
                        LIST.set(
                            k,
                            new NotificationsHudModule.Data_pu(
                                notificationshudmodule$data_pu.name(),
                                notificationshudmodule$data_pu.enabled(),
                                notificationshudmodule$data_pu.icon(),
                                notificationshudmodule$data_pu.timestamp(),
                                i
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
    public void render(HudContext var1, float var2, float var3) {
        long i = System.currentTimeMillis();
        List<NotificationsHudModule.Data_pu> list = this.priv_rah(var1, i);
        NotificationsHudModule.Progress notificationshudmodule$progress = progress;
        if (!list.isEmpty() || notificationshudmodule$progress != null) {
            float f = var1.getAlpha;
            float f1 = 0.0F;
            if (notificationshudmodule$progress != null) {
                PieceStyle.Cell piecestyle$cell = this.priv_eah(notificationshudmodule$progress);
                float f2 = this.priv_uah(var1, notificationshudmodule$progress);
                piecestyle$cell.x = (var2 - f2) / 2.0F;
                piecestyle$cell.y = f1;
                piecestyle$cell.w = f2;
                PieceStyle.el(var1.penalizedPathLength, var1, piecestyle$cell);
                float f3 = f2 - 12.0F;
                if (notificationshudmodule$progress.fraction() >= 0.0F) {
                    PieceStyle.rr(var1.penalizedPathLength, piecestyle$cell.x + 6.0F, piecestyle$cell.y + 19.0F, f3, 2.0F, 1.0F, 872415231, var1.getAlpha);
                }

                float f4 = f3 * Math.clamp(notificationshudmodule$progress.fraction(), 0.0F, 1.0F);
                if (f4 > 1.0F) {
                    PieceStyle.rr(var1.penalizedPathLength, piecestyle$cell.x + 6.0F, piecestyle$cell.y + 19.0F, f4, 2.0F, 1.0F, PieceStyle.A(), var1.getAlpha);
                }

                f1 += 26.0F;
                if (notificationshudmodule$progress.extra() != null) {
                    PieceStyle.Cell piecestyle$cell1 = this.priv_iah(notificationshudmodule$progress);
                    piecestyle$cell1.x = piecestyle$cell.x;
                    piecestyle$cell1.y = f1;
                    piecestyle$cell1.w = f2;
                    PieceStyle.el(var1.penalizedPathLength, var1, piecestyle$cell1);
                    f1 += 26.0F;
                }
            }

            for (NotificationsHudModule.Data_pu notificationshudmodule$data_pu : list) {
                float f17 = notificationshudmodule$data_pu.intro(i);
                float f18 = notificationshudmodule$data_pu.outro(i);
                float f19 = f17 * (1.0F - f18);
                float f20 = f1 + (1.0F - f17) * -12.0F + f18 * -6.0F;
                f1 += 26.0F * f19;
                if (!(f19 <= 0.005F)) {
                    var1.getAlpha = f * f19;
                    PieceStyle.Cell piecestyle$cell2 = this.priv_zah(notificationshudmodule$data_pu);
                    float f5 = PieceStyle.el(null, var1, piecestyle$cell2).getWidth();
                    piecestyle$cell2.x = (var2 - f5) / 2.0F;
                    piecestyle$cell2.y = f20;
                    PieceStyle.el(var1.penalizedPathLength, var1, piecestyle$cell2);
                    if (this.priv_sah(notificationshudmodule$data_pu)) {
                        this.priv_xah(var1, notificationshudmodule$data_pu.icon(), piecestyle$cell2.x + 9.0F + 5.5F, piecestyle$cell2.y + 11.0F);
                    }

                    float f6 = 16.0F;
                    float f7 = 9.0F;
                    float f8 = piecestyle$cell2.x + f5 - f6 - 6.0F;
                    float f9 = piecestyle$cell2.y + (22.0F - f7) / 2.0F;
                    float f10 = notificationshudmodule$data_pu.enabled() ? 0.2F + 0.8F * f17 : 0.8F * (1.0F - f17);
                    int l = ColorUtil.interpolateColor2(-14012868, -13707917, Math.clamp(f10, 0.0F, 1.0F));
                    float f11 = Math.clamp(1.0F - (float)(i - notificationshudmodule$data_pu.timestamp()) / 3220.0F, 0.0F, 1.0F);
                    PieceLayout.Readout piecelayout$readout = this.pieceLayout.readout(PieceLayout.Readout.BAR);
                    int i1 = notificationshudmodule$data_pu.enabled() ? -13707917 : -1547697;
                    if (piecelayout$readout == PieceLayout.Readout.RING) {
                        float f12 = f8 + f6 / 2.0F;
                        float f13 = piecestyle$cell2.y + 11.0F;
                        PieceStyle.ring(var1.penalizedPathLength, var1, f12, f13, 6.0F, 1.6F, 1.0F, -14012868);
                        PieceStyle.ring(var1.penalizedPathLength, var1, f12, f13, 6.0F, 1.6F, f11, i1);
                    } else if (piecelayout$readout == PieceLayout.Readout.TIMER) {
                        String s = String.format(Locale.ROOT, "%.1fs", f11 * 3220.0F / 1000.0F);
                        PieceStyle.txt(var1.penalizedPathLength, var1, s, f8 + f6, piecestyle$cell2.y + 11.0F, 11.0F, PieceStyle.A(), true, 1);
                    } else {
                        PieceStyle.rr(var1.penalizedPathLength, f8, f9, f6, f7, f7 / 2.0F, l, var1.getAlpha);
                        float f21 = 3.0F;
                        float f22 = f6 - f21 * 2.0F - 2.4F;
                        float f14 = f8 + 1.2F + f22 * f10;
                        float f15 = f9 + (f7 - f21 * 2.0F) / 2.0F;
                        PieceStyle.rr(var1.penalizedPathLength, f14, f15, f21 * 2.0F, f21 * 2.0F, f21, -1, var1.getAlpha);
                        float f16 = (f5 - 12.0F) * f11;
                        if (f16 > 1.0F) {
                            PieceStyle.rr(
                                var1.penalizedPathLength, piecestyle$cell2.x + 6.0F, piecestyle$cell2.y + 21.5F, f16, 1.2F, 0.6F, PieceStyle.A(), var1.getAlpha
                            );
                        }
                    }
                }
            }

            var1.getAlpha = f;
        }
    }

    private static float priv_qah(float var0) {
        float f = Math.clamp(var0, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    @Override
    public boolean popsIn() {
        return false;
    }

    @Override
    public Measure measure(HudContext var1) {
        long i = System.currentTimeMillis();
        List<NotificationsHudModule.Data_pu> list = this.priv_rah(var1, i);
        NotificationsHudModule.Progress notificationshudmodule$progress = progress;
        float f = notificationshudmodule$progress == null ? 0.0F : this.priv_uah(var1, notificationshudmodule$progress);
        float f1 = notificationshudmodule$progress == null ? 0.0F : 26.0F * (float)notificationshudmodule$progress.rows();
        if (list.isEmpty() && notificationshudmodule$progress == null) {
            return new Measure(1.0F, 1.0F);
        } else {
            for (NotificationsHudModule.Data_pu notificationshudmodule$data_pu : list) {
                f = Math.max(f, PieceStyle.el(null, var1, this.priv_zah(notificationshudmodule$data_pu)).getWidth());
                f1 += 26.0F * notificationshudmodule$data_pu.presence(i);
            }

            return new Measure(f, Math.max(1.0F, f1));
        }
    }

    private void priv_xah(HudContext var1, int var2, float var3, float var4) {
        AbstractTexture abstracttexture = MinecraftClient.getInstance().getTextureManager().getTexture(GuiIcons.icons());
        GuiIcons.IconCell guiicons$iconcell = GuiIcons.iconCell(var2);
        int i = PieceStyle.A();
        int j = Paint.gradient(i) ? Paint.gradientEnd() : i;
        TextureQuads.tinted(
            var1.penalizedPathLength,
            abstracttexture,
            guiicons$iconcell.u0(),
            guiicons$iconcell.v0(),
            guiicons$iconcell.u1(),
            guiicons$iconcell.v1(),
            guiicons$iconcell.left(var3, 11.0F),
            guiicons$iconcell.top(var4, 11.0F),
            11.0F,
            11.0F,
            Corners.NONE,
            var1.getAlpha,
            i,
            j
        );
    }

    private PieceStyle.Cell priv_iah(NotificationsHudModule.Progress var1) {
        PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
        piecestyle$cell.h = 22.0F;
        piecestyle$cell.fill = -16777216;
        piecestyle$cell.r = 8.0F;
        piecestyle$cell.text = var1.extra();
        piecestyle$cell.color = -7631975;
        piecestyle$cell.padR = 9.0F;
        piecestyle$cell.padL = 9.0F;
        piecestyle$cell.fontSize = 13.5F;
        return piecestyle$cell;
    }

    private PieceStyle.Cell priv_eah(NotificationsHudModule.Progress var1) {
        PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
        piecestyle$cell.h = 22.0F;
        piecestyle$cell.fill = -16777216;
        piecestyle$cell.r = 8.0F;
        piecestyle$cell.text = var1.fraction() < 0.0F
            ? var1.title() + " "
            : var1.title() + " " + Math.round(Math.clamp(var1.fraction(), 0.0F, 1.0F) * 100.0F) + "% ";
        piecestyle$cell.color = -1250062;
        piecestyle$cell.text2 = var1.detail();
        piecestyle$cell.color2 = -7631975;
        piecestyle$cell.padR = 9.0F;
        piecestyle$cell.padL = 9.0F;
        piecestyle$cell.fontSize = 14.5F;
        return piecestyle$cell;
    }

    private PieceStyle.Cell priv_zah(NotificationsHudModule.Data_pu var1) {
        PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
        piecestyle$cell.h = 22.0F;
        piecestyle$cell.fill = -16777216;
        piecestyle$cell.r = 8.0F;
        piecestyle$cell.text = var1.name() + " ";
        piecestyle$cell.color = -1250062;
        piecestyle$cell.text2 = var1.enabled() ? "enabled" : "disabled";
        piecestyle$cell.color2 = var1.enabled() ? PieceStyle.A() : -1250062;
        piecestyle$cell.padR = 26.0F;
        piecestyle$cell.padL = this.priv_sah(var1) ? 25.0F : 9.0F;
        piecestyle$cell.fontSize = 14.5F;
        piecestyle$cell.w = piecestyle$cell.padL
            + PieceStyle.measureText(null, piecestyle$cell.text, piecestyle$cell.fontSize, false)
            + Math.max(
                PieceStyle.measureText(null, "enabled", piecestyle$cell.fontSize, false),
                PieceStyle.measureText(null, "disabled", piecestyle$cell.fontSize, false)
            )
            + piecestyle$cell.padR;
        return piecestyle$cell;
    }

    private boolean priv_sah(NotificationsHudModule.Data_pu var1) {
        return var1.icon() >= 0 && this.moduleIcons.isOn();
    }

    private float priv_uah(HudContext var1, NotificationsHudModule.Progress var2) {
        float f = Math.max(260.0F, PieceStyle.el(null, var1, this.priv_eah(var2)).getWidth());
        return var2.extra() == null ? f : Math.max(f, PieceStyle.el(null, var1, this.priv_iah(var2)).getWidth());
    }

    private List<NotificationsHudModule.Data_pu> priv_rah(HudContext var1, long var2) {
        ArrayList arraylist = new ArrayList();
        synchronized (LIST) {
            Iterator iterator = LIST.iterator();

            while (iterator.hasNext()) {
                NotificationsHudModule.Data_pu notificationshudmodule$data_pu = (NotificationsHudModule.Data_pu)iterator.next();
                if (notificationshudmodule$data_pu.expired(var2)) {
                    iterator.remove();
                } else {
                    arraylist.add(notificationshudmodule$data_pu);
                }
            }
        }

        if (arraylist.isEmpty() && var1 != null && var1.preview) {
            arraylist.add(new NotificationsHudModule.Data_pu("Attack Aura", true, ModuleIconCells.cell("Attack Aura"), var2 - 1000L, var2 + 1000L));
            arraylist.add(new NotificationsHudModule.Data_pu("No Slow", false, ModuleIconCells.cell("No Slow"), var2 - 500L, var2 + 1000L));
        }

        return arraylist;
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
    public boolean hasEnoughInfo(HudContext var1) {
        synchronized (LIST) {
            return !LIST.isEmpty() || progress != null || var1 != null && var1.preview;
        }
    }

    public static void setProgress(NotificationsHudModule.Progress var0) {
        progress = var0;
    }

    @Environment(EnvType.CLIENT)
    public static record Data_pu(String name, boolean enabled, int icon, long timestamp, long fadeStart) {
        public boolean expired(long var1) {
            return var1 >= this.fadeStart + 420L;
        }

        public float outro(long var1) {
            return NotificationsHudModule.priv_qah((float)(var1 - this.fadeStart) / 420.0F);
        }

        public boolean fading(long var1) {
            return var1 >= this.fadeStart;
        }

        public float intro(long var1) {
            return NotificationsHudModule.priv_qah((float)(var1 - this.timestamp) / 220.0F);
        }

        public float presence(long var1) {
            return this.intro(var1) * (1.0F - this.outro(var1));
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Progress(String title, String detail, float fraction, String extra) {
        public int rows() {
            return this.extra == null ? 1 : 2;
        }
    }
}

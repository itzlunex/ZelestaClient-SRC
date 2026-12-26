package zelesta.topka.other.screen;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.screen.clickgui.ScrollBar;
import zelesta.topka.other.screen.clickgui.UiSoundPlayer;
import zelesta.topka.other.screen.clickgui.WindowFrame;
import zelesta.topka.other.utils.animation.EasedAnimation;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Easings;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public class ConfirmDialog {
    private static final float FLOAT_VALUE = 190.0F;
    private static final float FLOAT_VALUE_2 = 12.0F;
    private static final float FLOAT_VALUE_3 = 17.0F;
    private static final float FLOAT_VALUE_4 = 5.0F;
    private static final float FLOAT_VALUE_5 = 3.0F;
    private final String text;
    private final String text2;
    private final String text3;
    private final String text4;
    private final String text5;
    private final Runnable runnable;
    private final Runnable runnable2;
    private final boolean flag;
    private final EasedAnimation easedAnimation = new EasedAnimation();
    private final EasedAnimation easedAnimation2 = new EasedAnimation();
    private final EasedAnimation easedAnimation3 = new EasedAnimation();
    private boolean flag2;
    private boolean flag3;
    private WindowFrame windowFrame = new WindowFrame(0.0F, 0.0F, 0.0F, 0.0F);
    private WindowFrame windowFrame2 = new WindowFrame(0.0F, 0.0F, 0.0F, 0.0F);

    public ConfirmDialog(String var1, String var2, String var3, Runnable var4, Runnable var5, boolean var6) {
        this(var1, var2, var3, var6 ? "OK" : "Yes", "No", var4, var5, var6);
    }

    public ConfirmDialog(String var1, String var2, String var3, String var4, String var5, Runnable var6, Runnable var7, boolean var8) {
        this.text = var1;
        this.text2 = var2 == null ? "" : var2;
        this.text3 = var3;
        this.text4 = var4;
        this.text5 = var5;
        this.runnable = var6;
        this.runnable2 = var7;
        this.flag = var8;
    }

    public void close(boolean var1) {
        if (!this.flag2) {
            this.flag2 = true;
            this.flag3 = var1;
        }
    }

    public void finish() {
        Runnable runnablex = this.flag3 ? this.runnable : this.runnable2;
        if (runnablex != null) {
            runnablex.run();
        }
    }

    public void render(float var1, float var2, float var3, float var4, float var5) {
        this.easedAnimation.update();
        this.easedAnimation.run(this.flag2 ? 0.0 : 1.0, this.flag2 ? 0.18 : 0.24, Easings.IOS, true);
        float f = Math.clamp(this.easedAnimation.get(), 0.0F, 1.0F);
        if (!(f <= 0.01F)) {
            float f1 = Math.min(var5, var1 / 214.0F);
            float f2 = 190.0F * f1;
            float f3 = 12.0F * f1;
            List<ConfirmDialog.Inner_ck> list = this.priv_lra(166.0F);
            float f4 = FontRegistry.sf_medium.getHeight(8.4F) + 3.0F;
            float f5 = (float)list.size() * f4;
            float f6 = (25.0F + f5 + 8.0F) * f1;
            float f7 = f6 + 33.0F * f1;
            float f8 = (var1 - f2) / 2.0F;
            float f9 = (var2 - f7) / 2.0F + (1.0F - f) * 5.0F * f1;
            float f10 = f8 + f2 - f3;
            Draw.rect(0.0F, 0.0F, var1, var2, ScrollBar.tint(1711276032, f));
            ScrollBar.card(f8, f9, f2, f7, ScrollBar.menu(), 352321535, f1, f);
            ScrollBar.label(FontRegistry.sf_bold, this.text, f8 + f3, f9 + f3 + 3.0F * f1, 9.0F * f1, f2 - 2.0F * f3, ScrollBar.tint(-1, f));
            float f11 = f9 + f3 + 14.0F * f1;

            for (ConfirmDialog.Inner_ck confirmdialog$inner_ck : list) {
                float f12 = f8 + f3;

                for (ConfirmDialog.Segment confirmdialog$segment : confirmdialog$inner_ck.segments) {
                    FontRegistry.sf_medium
                        .draw(
                            confirmdialog$segment.text,
                            f12,
                            f11,
                            8.4F * f1,
                            ScrollBar.tint(confirmdialog$segment.highlight ? ScrollBar.accent() : -1107296257, f)
                        );
                    f12 += FontRegistry.sf_medium.getWidth(confirmdialog$segment.text, 8.4F * f1);
                }

                f11 += f4 * f1;
            }

            Draw.rect(f8 + f3, f9 + f6, f2 - 2.0F * f3, 0.55F * f1, ScrollBar.tint(234881023, f));
            float f13 = f9 + f6 + 8.0F * f1;
            float f14 = Math.max(43.0F, FontRegistry.sf_bold.getWidth(this.text4, 8.0F) + 16.0F) * f1;
            this.windowFrame = new WindowFrame(f10 - f14, f13, f14, 17.0F * f1);
            if (!this.flag) {
                float f15 = Math.max(43.0F, FontRegistry.sf_medium.getWidth(this.text5, 8.0F) + 16.0F) * f1;
                this.windowFrame2 = new WindowFrame(this.windowFrame.x() - 5.0F * f1 - f15, f13, f15, 17.0F * f1);
                float f17 = this.priv_wra(this.easedAnimation3, this.windowFrame2, var3, var4);
                ScrollBar.card(this.windowFrame2, ScrollBar.mix(285212671, 536870911, f17), 352321535, f1, f);
                ScrollBar.center(
                    FontRegistry.sf_medium,
                    this.text5,
                    this.windowFrame2.cx(),
                    this.windowFrame2.cy(),
                    8.0F * f1,
                    ScrollBar.tint(ScrollBar.mix(-1107296257, -1, f17), f)
                );
            }

            float f16 = this.priv_wra(this.easedAnimation2, this.windowFrame, var3, var4);
            int i = ScrollBar.mix(-1052686, -1, f16);
            ScrollBar.card(this.windowFrame, i, 352321535, f1, f);
            ScrollBar.center(FontRegistry.sf_bold, this.text4, this.windowFrame.cx(), this.windowFrame.cy(), 8.0F * f1, ScrollBar.tint(-15198180, f));
        }
    }

    public boolean isDead() {
        return this.flag2 && (double)this.easedAnimation.get() <= 0.01;
    }

    private float priv_wra(EasedAnimation var1, WindowFrame var2, float var3, float var4) {
        var1.update();
        var1.run(!this.flag2 && var2.contains(var3, var4) ? 1.0 : 0.0, 0.18, Easings.IOS, true);
        return Math.clamp(var1.get(), 0.0F, 1.0F);
    }

    private List<ConfirmDialog.Inner_ck> priv_lra(float var1) {
        ArrayList<ConfirmDialog.Segment> arraylist = new ArrayList<>();

        for (String s : this.text2.split(" ")) {
            if (!s.isEmpty()) {
                arraylist.add(new ConfirmDialog.Segment(s, false));
            }
        }

        if (this.text3 != null && !this.text3.isEmpty()) {
            arraylist.add(new ConfirmDialog.Segment(this.text3, true));
        }

        ArrayList arraylist1 = new ArrayList();
        ConfirmDialog.Inner_ck confirmdialog$inner_ck = new ConfirmDialog.Inner_ck();
        float f2 = 0.0F;

        for (ConfirmDialog.Segment confirmdialog$segment : arraylist) {
            float f = confirmdialog$inner_ck.isEmpty() ? 0.0F : FontRegistry.sf_medium.getWidth(" ", 8.4F);
            float f1 = FontRegistry.sf_medium.getWidth(confirmdialog$segment.text, 8.4F);
            if (!confirmdialog$inner_ck.isEmpty() && f2 + f + f1 > var1) {
                arraylist1.add(confirmdialog$inner_ck);
                confirmdialog$inner_ck = new ConfirmDialog.Inner_ck();
                f2 = 0.0F;
                f = 0.0F;
            }

            f2 += f + f1;
            String s2;
            if (f > 0.0F) {
                String s1 = confirmdialog$segment.text;
                s2 = " " + s1;
            } else {
                s2 = confirmdialog$segment.text;
            }

            confirmdialog$inner_ck.add(s2, confirmdialog$segment.highlight);
        }

        if (!confirmdialog$inner_ck.isEmpty()) {
            arraylist1.add(confirmdialog$inner_ck);
        }

        return arraylist1;
    }

    public boolean sameAs(ConfirmDialog var1) {
        return priv_pra(this.text, var1.text) && priv_pra(this.text2, var1.text2) && priv_pra(this.text3, var1.text3);
    }

    public boolean press(float var1, float var2) {
        if (this.flag2) {
            return false;
        } else if (this.windowFrame.contains(var1, var2)) {
            UiSoundPlayer.button();
            this.close(!this.flag);
            return true;
        } else if (!this.flag && this.windowFrame2.contains(var1, var2)) {
            UiSoundPlayer.button();
            this.close(false);
            return true;
        } else {
            return false;
        }
    }

    private static boolean priv_pra(String var0, String var1) {
        return var0 == null ? var1 == null : var0.equals(var1);
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ck {
        public final List<ConfirmDialog.Segment> segments = new ArrayList<>();

        public boolean isEmpty() {
            return this.segments.isEmpty();
        }

        public void add(String var1, boolean var2) {
            this.segments.add(new ConfirmDialog.Segment(var1, var2));
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Segment {
        public final String text;
        public final boolean highlight;

        public Segment(String var1, boolean var2) {
            this.text = var1;
            this.highlight = var2;
        }
    }
}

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
    private WindowFrame frame = new WindowFrame(0.0F, 0.0F, 0.0F, 0.0F);
    private WindowFrame frame2 = new WindowFrame(0.0F, 0.0F, 0.0F, 0.0F);

    public ConfirmDialog(String text, String text2, String text3, Runnable action, Runnable action2, boolean var6) {
        this(text, text2, text3, var6 ? "OK" : "Yes", "No", action, action2, var6);
    }

    public ConfirmDialog(String text, String text2, String text3, String text4, String text5, Runnable action, Runnable action2, boolean var8) {
        this.text = text;
        this.text2 = text2 == null ? "" : text2;
        this.text3 = text3;
        this.text4 = text4;
        this.text5 = text5;
        this.runnable = action;
        this.runnable2 = action2;
        this.flag = var8;
    }

    public void close(boolean var1) {
        if (!this.flag2) {
            this.flag2 = true;
            this.flag3 = var1;
        }
    }

    public void finish() {
        Runnable action = this.flag3 ? this.runnable : this.runnable2;
        if (action != null) {
            action.run();
        }
    }

    public void render(float width, float height, float x, float y, float var5) {
        this.easedAnimation.update();
        this.easedAnimation.run(this.flag2 ? 0.0 : 1.0, this.flag2 ? 0.18 : 0.24, Easings.IOS, true);
        float a = Math.clamp(this.easedAnimation.get(), 0.0F, 1.0F);
        if (!(a <= 0.01F)) {
            float scale = Math.min(var5, width / 214.0F);
            float width2 = 190.0F * scale;
            float f3 = 12.0F * scale;
            List<ConfirmDialog.Inner_ck> list = this.wrapMessage(166.0F);
            float f4 = FontRegistry.sf_medium.getHeight(8.4F) + 3.0F;
            float f5 = (float)list.size() * f4;
            float f6 = (25.0F + f5 + 8.0F) * scale;
            float height2 = f6 + 33.0F * scale;
            float halfDeltaWidth = (width - width2) / 2.0F;
            float y2 = (height - height2) / 2.0F + (1.0F - a) * 5.0F * scale;
            float f10 = halfDeltaWidth + width2 - f3;
            Draw.rect(0.0F, 0.0F, width, height, ScrollBar.tint(1711276032, a));
            ScrollBar.card(halfDeltaWidth, y2, width2, height2, ScrollBar.menu(), 352321535, scale, a);
            ScrollBar.label(FontRegistry.sf_bold, this.text, halfDeltaWidth + f3, y2 + f3 + 3.0F * scale, 9.0F * scale, width2 - 2.0F * f3, ScrollBar.tint(-1, a));
            float y3 = y2 + f3 + 14.0F * scale;

            for (ConfirmDialog.Inner_ck inner : list) {
                float x2 = halfDeltaWidth + f3;

                for (ConfirmDialog.Segment segment : inner.segments) {
                    FontRegistry.sf_medium
                        .draw(
                            segment.text,
                            x2,
                            y3,
                            8.4F * scale,
                            ScrollBar.tint(segment.highlight ? ScrollBar.accent() : -1107296257, a)
                        );
                    x2 += FontRegistry.sf_medium.getWidth(segment.text, 8.4F * scale);
                }

                y3 += f4 * scale;
            }

            Draw.rect(halfDeltaWidth + f3, y2 + f6, width2 - 2.0F * f3, 0.55F * scale, ScrollBar.tint(234881023, a));
            float y4 = y2 + f6 + 8.0F * scale;
            float w = Math.max(43.0F, FontRegistry.sf_bold.getWidth(this.text4, 8.0F) + 16.0F) * scale;
            this.frame = new WindowFrame(f10 - w, y4, w, 17.0F * scale);
            if (!this.flag) {
                float w2 = Math.max(43.0F, FontRegistry.sf_medium.getWidth(this.text5, 8.0F) + 16.0F) * scale;
                this.frame2 = new WindowFrame(this.frame.x() - 5.0F * scale - w2, y4, w2, 17.0F * scale);
                float progress = this.hoverProgress(this.easedAnimation3, this.frame2, x, y);
                ScrollBar.card(this.frame2, ScrollBar.mix(285212671, 536870911, progress), 352321535, scale, a);
                ScrollBar.center(
                    FontRegistry.sf_medium,
                    this.text5,
                    this.frame2.cx(),
                    this.frame2.cy(),
                    8.0F * scale,
                    ScrollBar.tint(ScrollBar.mix(-1107296257, -1, progress), a)
                );
            }

            float progress = this.hoverProgress(this.easedAnimation2, this.frame, x, y);
            int fill = ScrollBar.mix(-1052686, -1, progress);
            ScrollBar.card(this.frame, fill, 352321535, scale, a);
            ScrollBar.center(FontRegistry.sf_bold, this.text4, this.frame.cx(), this.frame.cy(), 8.0F * scale, ScrollBar.tint(-15198180, a));
        }
    }

    public boolean isDead() {
        return this.flag2 && (double)this.easedAnimation.get() <= 0.01;
    }

    private float hoverProgress(EasedAnimation easedAnimation, WindowFrame frame, float screenMetric, float screenMetric2) {
        easedAnimation.update();
        easedAnimation.run(!this.flag2 && frame.contains(screenMetric, screenMetric2) ? 1.0 : 0.0, 0.18, Easings.IOS, true);
        return Math.clamp(easedAnimation.get(), 0.0F, 1.0F);
    }

    private List<ConfirmDialog.Inner_ck> wrapMessage(float var1) {
        ArrayList<ConfirmDialog.Segment> list = new ArrayList<>();

        for (String text : this.text2.split(" ")) {
            if (!text.isEmpty()) {
                list.add(new ConfirmDialog.Segment(text, false));
            }
        }

        if (this.text3 != null && !this.text3.isEmpty()) {
            list.add(new ConfirmDialog.Segment(this.text3, true));
        }

        ArrayList list2 = new ArrayList();
        ConfirmDialog.Inner_ck inner = new ConfirmDialog.Inner_ck();
        float f2 = 0.0F;

        for (ConfirmDialog.Segment segment : list) {
            float width = inner.isEmpty() ? 0.0F : FontRegistry.sf_medium.getWidth(" ", 8.4F);
            float width2 = FontRegistry.sf_medium.getWidth(segment.text, 8.4F);
            if (!inner.isEmpty() && f2 + width + width2 > var1) {
                list2.add(inner);
                inner = new ConfirmDialog.Inner_ck();
                f2 = 0.0F;
                width = 0.0F;
            }

            f2 += width + width2;
            String text;
            if (width > 0.0F) {
                String text2 = segment.text;
                text = " " + text2;
            } else {
                text = segment.text;
            }

            inner.add(text, segment.highlight);
        }

        if (!inner.isEmpty()) {
            list2.add(inner);
        }

        return list2;
    }

    public boolean sameAs(ConfirmDialog confirmDialog) {
        return sameText(this.text, confirmDialog.text) && sameText(this.text2, confirmDialog.text2) && sameText(this.text3, confirmDialog.text3);
    }

    public boolean press(float x, float y) {
        if (this.flag2) {
            return false;
        } else if (this.frame.contains(x, y)) {
            UiSoundPlayer.button();
            this.close(!this.flag);
            return true;
        } else if (!this.flag && this.frame2.contains(x, y)) {
            UiSoundPlayer.button();
            this.close(false);
            return true;
        } else {
            return false;
        }
    }

    private static boolean sameText(String text, String text2) {
        return text == null ? text2 == null : text.equals(text2);
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ck {
        public final List<ConfirmDialog.Segment> segments = new ArrayList<>();

        public boolean isEmpty() {
            return this.segments.isEmpty();
        }

        public void add(String text, boolean highlight) {
            this.segments.add(new ConfirmDialog.Segment(text, highlight));
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Segment {
        public final String text;
        public final boolean highlight;

        public Segment(String text, boolean highlight) {
            this.text = text;
            this.highlight = highlight;
        }
    }
}

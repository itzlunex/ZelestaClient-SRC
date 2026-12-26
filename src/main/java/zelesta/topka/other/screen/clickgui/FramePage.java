package zelesta.topka.other.screen.clickgui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import zelesta.hud.anim.Spring;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public abstract class FramePage {
    public static final float GROUP_H = 22.0F;
    public static final float ROW_H = 19.5F;
    public static final float GROUP_PAD = 2.5F;
    public static final float GAP = 7.0F;
    private final List<FramePage.Data_fk> list = new ArrayList<>();
    private final Map<Object, FramePage.Inner_gf> map3 = new HashMap<>();
    private WindowFrame window2;
    private WindowFrame main2;
    private WindowFrame frame;
    private FramePage.Callback_hs callbackHs;
    private Object text3;
    private float floatValue3;
    private FramePage.Inner_ez innerEz2;
    private Runnable runnable;
    private float floatValue4;
    private float floatValue5;
    private float floatValue6;
    private long lastFrame2;
    private long lastTime5 = System.nanoTime();
    private int intValue4;
    private float floatValue7;
    private float height;
    public String status = "";
    private long lastTime6;
    public boolean error;
    public boolean inert;
    public float step;
    public float s;
    public float a;
    public float mx;
    public float my;
    public WindowFrame main;
    public WindowFrame side;
    public WindowFrame head;
    public WindowFrame window;

    public final WindowFrame footer(int var1, int var2) {
        float f = 4.0F * this.s;
        WindowFrame windowFrame = new WindowFrame(
            this.side.x() + 8.0F * this.s, this.side.bottom() - 25.4F * this.s, this.side.w() - 16.0F * this.s, 17.0F * this.s
        );
        float w = (windowFrame.w() - f * (float)(var2 - 1)) / (float)var2;
        return new WindowFrame(windowFrame.x() + (w + f) * (float)var1, windowFrame.y(), w, windowFrame.h());
    }

    public final void segmented(Object text, WindowFrame frame, List<String> list, int index, float var5, IntConsumer intConsumer) {
        FramePage.Inner_gf inner = this.fieldState(text, false, false);
        if (inner.segment == null) {
            inner.segment = new Spring((double)index, 0.25, 1.0);
        }

        float clamped = Math.clamp(inner.segment.setOwner((double)index).getFloat(), 0.0F, (float)list.size() - 1.0F);
        float f1 = 1.1F * this.s;
        float w = (frame.w() - 2.0F * f1) / (float)list.size();
        ScrollBar.track(frame, this.s, this.a);
        ScrollBar.thumb(new WindowFrame(frame.x() + f1 + clamped * w, frame.y() + f1, w, frame.h() - 2.0F * f1), this.s, this.a);

        for (int i = 0; i < list.size(); i++) {
            int j = i;
            WindowFrame frame2 = new WindowFrame(frame.x() + f1 + (float)i * w, frame.y(), w, frame.h());
            float progress = Math.max(this.hovered(frame2) ? 0.6F : 0.0F, 1.0F - Math.abs((float)i - clamped));
            String text2 = FontRegistry.sf_bold.fit(list.get(i), var5 * this.s, w - 4.0F * this.s);
            ScrollBar.center(
                FontRegistry.sf_bold, text2, frame2.cx(), frame2.cy(), var5 * this.s, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, progress), this.a)
            );
            if (j != index) {
                this.action(frame2, () -> {
                    UiSoundPlayer.button();
                    intConsumer.accept(j);
                });
            }
        }
    }

    public final void segmented(Object text, WindowFrame frame, List<String> list, int index, IntConsumer intConsumer) {
        this.segmented(text, frame, list, index, 8.0F, intConsumer);
    }

    public final float enter(int var1) {
        float f = (float)(System.nanoTime() - this.lastTime5) / 1000000.0F - (float)var1 * 40.0F;
        float clamped = Math.clamp(f / 260.0F, 0.0F, 1.0F);
        float inverseClamped = 1.0F - clamped;
        return 1.0F - inverseClamped * inverseClamped * inverseClamped;
    }

    public final void field(WindowFrame frame, FramePage.Inner_ez inner, String text, String icon, Runnable action) {
        boolean flag = this.innerEz2 == inner;
        inner.focus = inner.focus + ((flag ? 1.0F : (this.hovered(frame) ? 0.35F : 0.0F)) - inner.focus) * this.step;
        int outline = ScrollBar.mix(352321535, ScrollBar.accent(), flag ? 0.85F * inner.focus : 0.0F);
        ScrollBar.card(frame, ScrollBar.mix(-1946157056, 184549375, 0.25F * inner.focus), outline, this.s, this.a);
        float x = frame.x() + (icon == null ? 6.0F : 16.0F) * this.s;
        if (icon != null) {
            Unnamed_Dcx.draw(icon, frame.x() + 8.5F * this.s, frame.cy(), 7.5F * this.s, ScrollBar.tint(flag ? -1 : -1962934273, this.a));
        }

        float maxWidth = frame.right() - 6.0F * this.s - x;
        float size = 8.0F * this.s;
        Font font = FontRegistry.sf_regular;
        if (inner.text.isEmpty() && !flag) {
            ScrollBar.label(font, text, x, frame.cy(), size, maxWidth, ScrollBar.tint(1728053247, this.a));
        } else {
            float width = font.getWidth(inner.text.substring(0, inner.cursor), size);
            float f4 = Math.max(0.0F, (flag ? width : font.getWidth(inner.text, size)) - maxWidth + this.s);
            RenderStateGuard.enable(x, frame.y() + this.s, maxWidth, frame.h() - 2.0F * this.s);
            if (flag && inner.selected) {
                Draw.rect(
                    x, frame.cy() - 4.5F * this.s, Math.min(maxWidth, font.getWidth(inner.text, size)), 9.0F * this.s, ScrollBar.tint(1090519039, this.a), 1.5F * this.s
                );
            }

            font.draw(inner.text, x - f4, ScrollBar.capY(font, frame.cy(), size), size, ScrollBar.tint(-1, this.a));
            if (flag && !inner.selected && (System.nanoTime() - inner.changed) / 500000000L % 2L == 0L) {
                Draw.rect(x + width - f4, frame.cy() - 4.5F * this.s, 0.7F * this.s, 9.0F * this.s, ScrollBar.tint(-1, this.a), 0.35F * this.s);
            }

            RenderStateGuard.disable();
        }

        this.action(frame, () -> {
            this.innerEz2 = inner;
            this.runnable = action;
            inner.cursor = inner.text.length();
            inner.selected = !inner.text.isEmpty();
            inner.changed = System.nanoTime();
            UiSoundPlayer.editStart();
        });
    }

    public final void action(WindowFrame frame, Runnable action) {
        if (!this.inert) {
            float x = Math.max(frame.x(), this.window2.x());
            float y = Math.max(frame.y(), this.window2.y());
            float w = Math.min(frame.right(), this.window2.right()) - x;
            float h = Math.min(frame.bottom(), this.window2.bottom()) - y;
            if (w > 0.0F && h > 0.0F) {
                this.list.add(new FramePage.Data_fk(new WindowFrame(x, y, w, h), action));
            }
        }
    }

    public static boolean controlDown() {
        long handle = MinecraftClient.getInstance().getWindow().getHandle();
        return GLFW.glfwGetKey(handle, 341) == 1 || GLFW.glfwGetKey(handle, 345) == 1;
    }

    public final float groupHeight(int var1) {
        return (22.0F + 19.5F * (float)var1 + 2.5F) * this.s;
    }

    public final void sectionLabel(String text, float x, float y, float w) {
        ScrollBar.label(FontRegistry.sf_bold, text, x, y, 6.4F * this.s, w, ScrollBar.tint(-1962934273, this.a));
    }

    public String icon() {
        return "E";
    }

    public final void render(WindowFrame window, WindowFrame main, WindowFrame side, WindowFrame head, float mx, float my, float scale, float a, float step) {
        this.window = window;
        this.main = main;
        this.side = side;
        this.head = head;
        this.mx = mx;
        this.my = my;
        this.s = scale;
        this.a = a;
        this.floatValue7 = a;
        this.step = step;
        this.intValue4 = 0;
        this.lastFrame2++;
        if ((this.lastFrame2 & 63L) == 0L) {
            this.map3.values().removeIf(inner -> this.lastFrame2 - inner.lastFrame > 120L);
        }

        this.floatValue4 = this.floatValue4 + (this.floatValue5 - this.floatValue4) * ScrollBar.glide(step);
        this.list.clear();
        this.main2 = null;
        this.window2 = window;
        this.draw();
    }

    public abstract String title();

    public void opened() {
        this.blur();
        this.toTop();
        this.list.clear();
        this.status = "";
        this.error = false;
        this.map3.clear();
        this.lastTime5 = System.nanoTime();
    }

    public boolean mouseClicked(float mx, float my, int boardKey) {
        if (boardKey != 0) {
            return false;
        } else {
            this.blur();

            for (int i = this.list.size() - 1; i >= 0; i--) {
                FramePage.Data_fk data = this.list.get(i);
                if (data.hit().contains(mx, my)) {
                    float mx2 = this.mx;
                    float my2 = this.my;
                    this.mx = mx;
                    this.my = my;

                    try {
                        data.run().run();
                    } finally {
                        this.mx = mx2;
                        this.my = my2;
                    }

                    return true;
                }
            }

            return false;
        }
    }

    public boolean mouseDragged(float mx, float my) {
        if (this.callbackHs == null) {
            return false;
        } else {
            this.updateDrag(mx, my);
            return true;
        }
    }

    public boolean wantsKeyboard() {
        return this.innerEz2 != null;
    }

    public void mouseReleased(int var1) {
        if (var1 == 0) {
            if (this.text3 != null) {
                UiSoundPlayer.sliderRelease();
            }

            this.endDrag();
        }
    }

    public abstract void draw();

    public void blur() {
        this.innerEz2 = null;
        this.runnable = null;
        this.endDrag();
    }

    public final float hover(Object text, WindowFrame main) {
        return this.fieldState(text, this.hovered(main), false).hover;
    }

    public final void draggable(WindowFrame frame, FramePage.Callback_hs callback) {
        this.action(frame, () -> this.beginDrag(frame, callback));
    }

    public final void button(Object text, WindowFrame frame, String icon, String text2, FramePage.Mode_er normal, Runnable action) {
        FramePage.Inner_gf inner = this.fieldState(text, action != null && this.hovered(frame), false);
        float alpha = this.a * (action == null ? 0.45F : 1.0F);

        int color = switch (normal) {
            case NORMAL -> ScrollBar.mix(-1107296257, -1, inner.hover);
            case PRIMARY -> ScrollBar.onAccent();
            case DANGER -> -38045;
        };
        if (normal == FramePage.Mode_er.PRIMARY) {
            ScrollBar.lit(frame.x(), frame.y(), frame.w(), frame.h(), 6.0F * this.s, alpha);
            ScrollBar.lift(frame.x(), frame.y(), frame.w(), frame.h(), 6.0F * this.s, 0.14F * inner.hover, alpha);
            ScrollBar.rim(frame.x(), frame.y(), frame.w(), frame.h(), 6.0F * this.s, 352321535, alpha);
        } else {
            ScrollBar.card(frame, ScrollBar.mix(285212671, 536870911, inner.hover), 352321535, this.s, alpha);
        }

        Font font = FontRegistry.sf_bold;
        float size = 8.2F * this.s;
        float size2 = icon == null ? 0.0F : 9.4F * this.s;
        float f3 = icon != null && !text2.isEmpty() ? 3.6F * this.s : 0.0F;
        String text3 = font.fit(text2, size, frame.w() - size2 - f3 - 8.0F * this.s);
        float f4 = size2 + f3 + font.getWidth(text3, size);
        float f5 = frame.cx() - f4 / 2.0F;
        if (icon != null) {
            Unnamed_Dcx.draw(icon, f5 + size2 / 2.0F, frame.cy(), size2, ScrollBar.tint(color, alpha));
        }

        font.draw(text3, f5 + size2 + f3, ScrollBar.capY(font, frame.cy(), size), size, ScrollBar.tint(color, alpha));
        if (action != null) {
            this.action(frame, () -> {
                UiSoundPlayer.button();
                action.run();
            });
        }
    }

    public final void setStatus(String status, boolean error) {
        this.status = status;
        this.error = error;
        this.lastTime6 = System.nanoTime();
    }

    public final void emptyCard(WindowFrame windowFrame, String icon, String text, String text2) {
        WindowFrame windowFrame2 = this.groupBody(windowFrame);
        Unnamed_Dcx.draw(icon, windowFrame2.cx(), windowFrame2.y() + 13.0F * this.s, 11.0F * this.s, ScrollBar.tint(-1962934273, 0.8F * this.a));
        ScrollBar.center(
            FontRegistry.sf_medium,
            FontRegistry.sf_medium.fit(text, 8.4F * this.s, windowFrame2.w() - 8.0F * this.s),
            windowFrame2.cx(),
            windowFrame2.y() + 28.0F * this.s,
            8.4F * this.s,
            ScrollBar.tint(-1107296257, this.a)
        );
        ScrollBar.center(
            FontRegistry.sf_regular,
            FontRegistry.sf_regular.fit(text2, 7.8F * this.s, windowFrame2.w() - 8.0F * this.s),
            windowFrame2.cx(),
            windowFrame2.y() + 39.0F * this.s,
            7.8F * this.s,
            ScrollBar.tint(-1962934273, this.a)
        );
    }

    private void endDrag() {
        this.callbackHs = null;
        this.text3 = null;
    }

    public final WindowFrame groupBody(WindowFrame windowFrame) {
        return new WindowFrame(windowFrame.x() + 2.5F * this.s, windowFrame.y() + 22.0F * this.s, windowFrame.w() - 5.0F * this.s, windowFrame.h() - 24.5F * this.s);
    }

    public final void infoRow(String text, String serverName, WindowFrame windowFrame) {
        ScrollBar.label(FontRegistry.sf_regular, text, windowFrame.x(), windowFrame.cy(), 8.6F * this.s, windowFrame.w() * 0.5F, ScrollBar.tint(-1107296257, this.a));
        String text2 = FontRegistry.sf_medium.fit(serverName, 8.4F * this.s, windowFrame.w() * 0.5F - 4.0F * this.s);
        ScrollBar.right(FontRegistry.sf_medium, text2, windowFrame.right(), windowFrame.cy(), 8.4F * this.s, ScrollBar.tint(-1, this.a));
    }

    private void beginDrag(WindowFrame frame, FramePage.Callback_hs callback) {
        this.frame = frame;
        this.callbackHs = callback;
        this.updateDrag(this.mx, this.my);
    }

    private void updateDrag(float mx, float my) {
        this.callbackHs
            .update(
                Math.clamp((mx - this.frame.x()) / this.frame.w(), 0.0F, 1.0F),
                Math.clamp((my - this.frame.y()) / this.frame.h(), 0.0F, 1.0F)
            );
    }

    public final void showStatus(WindowFrame windowFrame) {
        if (!this.status.isEmpty()) {
            float f = (float)(System.nanoTime() - this.lastTime6) / 1000000.0F;
            if (f > 4000.0F) {
                this.status = "";
            } else {
                float clamped = Math.clamp((4000.0F - f) / 400.0F, 0.0F, 1.0F);
                ScrollBar.label(
                    FontRegistry.sf_medium,
                    this.status,
                    windowFrame.x(),
                    windowFrame.cy(),
                    7.8F * this.s,
                    windowFrame.w(),
                    ScrollBar.tint(this.error ? -38045 : -10826874, this.a * clamped)
                );
            }
        }
    }

    public final void tile(Object text, WindowFrame frame, boolean listening) {
        FramePage.Inner_gf inner = this.fieldState(text, this.hovered(frame), listening);
        int fill = ScrollBar.mix(ScrollBar.mix(1241513984, 184549375, inner.hover), 402653183, inner.selection);
        int outline = ScrollBar.mix(352321535, 1040187391, inner.selection);
        ScrollBar.card(frame, fill, outline, this.s, this.a);
    }

    public final boolean hovered(WindowFrame frame) {
        return !this.inert && frame.contains(this.mx, this.my) && this.window2.contains(this.mx, this.my);
    }

    private FramePage.Inner_gf fieldState(Object text, boolean var2, boolean listening) {
        FramePage.Inner_gf ifAbsent = this.map3.computeIfAbsent(text, object -> new FramePage.Inner_gf());
        ifAbsent.hover = ifAbsent.hover + ((var2 ? 1.0F : 0.0F) - ifAbsent.hover) * this.step;
        ifAbsent.selection = ifAbsent.selection + ((listening ? 1.0F : 0.0F) - ifAbsent.selection) * this.step;
        ifAbsent.lastFrame = this.lastFrame2;
        return ifAbsent;
    }

    public final WindowFrame groupRow(WindowFrame windowFrame, int var2) {
        return new WindowFrame(windowFrame.x() + 2.5F * this.s, windowFrame.y() + (22.0F + 19.5F * (float)var2) * this.s, windowFrame.w() - 5.0F * this.s, 19.5F * this.s);
    }

    public final void rowFill(Object text, WindowFrame frame, boolean listening) {
        FramePage.Inner_gf inner = this.fieldState(text, this.hovered(frame), listening);
        float f = Math.max(inner.selection, inner.hover * 0.8F);
        if (!(f < 0.02F)) {
            int color = ScrollBar.mix(184549375, 402653183, inner.selection);
            Draw.roundedWidget(frame.x(), frame.y() + 0.8F * this.s, frame.w(), frame.h() - 1.6F * this.s, 3.5F * this.s, ScrollBar.tint(color, this.a * f), 0);
        }
    }

    public final void rowLabel(String text, WindowFrame frame, boolean isToggled, float var4) {
        ScrollBar.label(
            FontRegistry.sf_medium,
            text,
            frame.x() + 4.2F * this.s,
            frame.cy(),
            8.6F * this.s,
            var4 - frame.x() - 9.0F * this.s,
            ScrollBar.tint(isToggled ? -1 : -1107296257, this.a)
        );
    }

    public final WindowFrame rowToggle(Object text, WindowFrame frame, boolean isToggled, Runnable action) {
        FramePage.Inner_gf inner = this.fieldState(text, this.hovered(frame), false);
        if (inner.toggle == null) {
            inner.toggle = ScrollBar.switchSpring(isToggled);
        }

        WindowFrame frame2 = new WindowFrame(frame.right() - 20.5F * this.s, frame.cy() - 4.75F * this.s, 16.5F * this.s, 9.5F * this.s);
        ScrollBar.toggle(
            frame2.x(),
            frame2.y(),
            frame2.w(),
            frame2.h(),
            inner.toggle.setOwner(isToggled ? 1.0 : 0.0).getFloat(),
            inner.hover,
            this.s,
            this.a
        );
        if (action != null) {
            this.action(frame2, () -> {
                action.run();
                UiSoundPlayer.toggle(!isToggled);
            });
        }

        return frame2;
    }

    public final void toggleRow(WindowFrame frame, String text, boolean isToggled, Runnable action) {
        this.rowFill(text + "#row", frame, false);
        WindowFrame windowFrame = this.rowToggle(text, frame, isToggled, null);
        this.rowLabel(text, frame, isToggled, windowFrame.x());
        this.action(frame, () -> {
            action.run();
            UiSoundPlayer.toggle(!isToggled);
        });
    }

    public final void iconButton(Object text, WindowFrame frame, String icon, Runnable action) {
        FramePage.Inner_gf inner = this.fieldState(text, action != null && this.hovered(frame), false);
        float alpha = this.a * (action == null ? 0.45F : 1.0F);
        ScrollBar.card(frame, ScrollBar.mix(285212671, 536870911, inner.hover), 352321535, this.s, alpha);
        Unnamed_Dcx.draw(
            icon, frame.cx(), frame.cy(), Math.min(9.0F * this.s, 0.55F * frame.h()), ScrollBar.tint(ScrollBar.mix(-1107296257, -1, inner.hover), alpha)
        );
        if (action != null) {
            this.action(frame, () -> {
                UiSoundPlayer.button();
                action.run();
            });
        }
    }

    public final void sideTitle(String text, String text2) {
        float x = this.side.x() + 10.0F * this.s;
        float maxWidth = this.side.w() - 20.0F * this.s;
        ScrollBar.label(FontRegistry.sf_bold, text, x, this.side.y() + 13.0F * this.s, 9.0F * this.s, maxWidth, ScrollBar.tint(-1, this.a));
        if (text2 != null) {
            ScrollBar.label(FontRegistry.sf_regular, text2, x, this.side.y() + 24.0F * this.s, 7.8F * this.s, maxWidth, ScrollBar.tint(-1962934273, this.a));
        }
    }

    public final void endClip() {
        RenderStateGuard.disable();
        this.window2 = this.window;
    }

    public final float listOffset(WindowFrame main, float height) {
        this.main2 = main;
        this.floatValue6 = Math.max(0.0F, height - main.h());
        this.floatValue5 = Math.min(this.floatValue5, this.floatValue6);
        this.floatValue4 = Math.min(this.floatValue4, this.floatValue6);
        ScrollBar.scrollbar(main, height, this.floatValue4, this.floatValue6, this.s, this.a);
        return this.floatValue4;
    }

    public final void endMain(float height) {
        this.height = height;
        this.endClip();
    }

    public final void beginClip(WindowFrame window) {
        this.window2 = window;
        RenderStateGuard.enable(window.x(), window.y(), window.w(), window.h());
    }

    public final WindowFrame openGroup(WindowFrame windowFrame, String icon, String text, String text2, float var5) {
        this.a = this.floatValue7 * var5;
        WindowFrame main = new WindowFrame(windowFrame.x(), windowFrame.y() + (1.0F - var5) * 8.0F * this.s, windowFrame.w(), windowFrame.h());
        ScrollBar.panel(main, 0.0F, 0.0F, this.s, this.a);
        float centerY = main.y() + 22.0F * this.s / 2.0F + 0.5F * this.s;
        ScrollBar.accentIcon(icon, main.x() + 11.0F * this.s, centerY, 9.4F * this.s, -1107296257, 0.55F, this.a);
        float width = text2 == null ? 0.0F : FontRegistry.sf_medium.getWidth(text2, 7.8F * this.s);
        ScrollBar.label(
            FontRegistry.sf_bold, text, main.x() + 21.0F * this.s, centerY, 9.4F * this.s, main.w() - width - 32.0F * this.s, ScrollBar.tint(-1, this.a)
        );
        if (text2 != null) {
            ScrollBar.right(FontRegistry.sf_medium, text2, main.right() - 8.0F * this.s, centerY, 7.8F * this.s, ScrollBar.tint(-1962934273, this.a));
        }

        return main;
    }

    public final WindowFrame openGroup(WindowFrame windowFrame, String text, String text2, String text3) {
        return this.openGroup(windowFrame, text, text2, text3, this.enter(this.intValue4++));
    }

    public final float beginMain() {
        float f = this.listOffset(this.main, this.height);
        this.beginClip(this.main);
        return this.main.y() - f;
    }

    public final void toTop() {
        this.floatValue4 = this.floatValue5 = 0.0F;
    }

    public final void closeGroup() {
        this.a = this.floatValue7;
    }

    public final WindowFrame sideBody() {
        return new WindowFrame(
            this.side.x() + 10.0F * this.s, this.side.y() + 38.0F * this.s, this.side.w() - 20.0F * this.s, this.side.h() - 38.0F * this.s - 36.0F * this.s
        );
    }

    public final void footerLine() {
        Draw.rect(
            this.side.x() + 8.0F * this.s,
            this.side.bottom() - 34.0F * this.s,
            this.side.w() - 16.0F * this.s,
            0.55F * this.s,
            ScrollBar.tint(234881023, this.a)
        );
    }

    public boolean sidePanel() {
        return true;
    }

    public final float slider(WindowFrame frame, String text, String text2, float index, DoubleConsumer doubleConsumer) {
        ScrollBar.label(
            FontRegistry.sf_regular, text, frame.x(), frame.y() + 6.5F * this.s, 8.6F * this.s, frame.w() - 40.0F * this.s, ScrollBar.tint(-1107296257, this.a)
        );
        ScrollBar.right(FontRegistry.sf_medium, text2, frame.right(), frame.y() + 6.5F * this.s, 8.4F * this.s, ScrollBar.tint(-1, this.a));
        WindowFrame frame2 = new WindowFrame(frame.x() + 3.5F * this.s, frame.y() + 14.0F * this.s, frame.w() - 7.0F * this.s, 9.0F * this.s);
        boolean flag = text.equals(this.text3);
        FramePage.Inner_gf inner = this.fieldState(text, this.hovered(frame), false);
        if (inner.slider == null) {
            inner.slider = new Spring((double)index, 0.2, 1.0);
        }

        float clamped = Math.clamp(inner.slider.setOwner(flag ? (double)this.floatValue3 : (double)index).getFloat(), 0.0F, 1.0F);
        if (inner.grab == null) {
            inner.grab = ScrollBar.grabSpring();
        }

        ScrollBar.sliderTrack(
            frame2.x(),
            frame2.cy(),
            frame2.w(),
            clamped,
            inner.hover,
            inner.grab.setOwner(flag ? 1.0 : 0.0).getFloat(),
            this.s,
            this.a
        );
        this.action(frame2, () -> {
            this.text3 = text;
            UiSoundPlayer.sliderGrab();
            this.beginDrag(frame2, (var2xx, var3xx) -> {
                this.floatValue3 = var2xx;
                doubleConsumer.accept((double)var2xx);
            });
        });
        return clamped;
    }

    public boolean charTyped(CharInput charInput) {
        if (this.innerEz2 != null && charInput.isValidChar()) {
            this.innerEz2.insert(charInput.asString());
            UiSoundPlayer.type();
            return true;
        } else {
            return false;
        }
    }

    public boolean keyPressed(int var1) {
        FramePage.Inner_ez inner = this.innerEz2;
        if (inner == null) {
            return false;
        } else {
            boolean controlDown = controlDown();
            if (controlDown && var1 == 65) {
                inner.selected = true;
            } else if (controlDown && var1 == 86) {
                inner.insert(MinecraftClient.getInstance().keyboard.getClipboard());
            } else {
                switch (var1) {
                    case 256:
                        this.blur();
                        break;
                    case 257:
                    case 335:
                        Runnable action = this.runnable;
                        this.blur();
                        if (action != null) {
                            action.run();
                        }
                        break;
                    case 259:
                    case 261:
                        if (inner.selected) {
                            inner.set("");
                        } else if (var1 == 259 && inner.cursor > 0) {
                            int cursor = inner.text.offsetByCodePoints(inner.cursor, -1);
                            inner.text = inner.text.substring(0, cursor) + inner.text.substring(inner.cursor);
                            inner.cursor = cursor;
                        } else if (var1 == 261 && inner.cursor < inner.text.length()) {
                            inner.text = inner.text.substring(0, inner.cursor)
                                + inner.text.substring(inner.text.offsetByCodePoints(inner.cursor, 1));
                        }

                        UiSoundPlayer.erase();
                        break;
                    case 262:
                        inner.cursor = inner.cursor < inner.text.length()
                            ? inner.text.offsetByCodePoints(inner.cursor, 1)
                            : inner.cursor;
                        break;
                    case 263:
                        inner.cursor = inner.cursor > 0
                            ? inner.text.offsetByCodePoints(inner.cursor, -1)
                            : 0;
                        break;
                    case 268:
                        inner.cursor = 0;
                        break;
                    case 269:
                        inner.cursor = inner.text.length();
                        break;
                    default:
                        return true;
                }
            }

            if (!controlDown) {
                inner.selected = false;
            }

            inner.changed = System.nanoTime();
            return true;
        }
    }

    public boolean scroll(float lastMouseX, float lastMouseY, float var3) {
        if (this.main2 != null && this.main2.contains(lastMouseX, lastMouseY)) {
            this.floatValue5 = Math.clamp(this.floatValue5 - var3 * 40.0F * this.s, 0.0F, this.floatValue6);
            return true;
        } else {
            return false;
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface Callback_hs {
        void update(float var1, float var2);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_fk(WindowFrame hit, Runnable run) {
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_ez {
        public String text = "";
        public final int limit;
        public int cursor;
        public boolean selected;
        public long changed;
        public float focus;

        public Inner_ez(int limit) {
            this.limit = limit;
        }

        public void insert(String clipboard) {
            String s = this.selected ? "" : this.text.substring(0, this.cursor);
            String s1 = this.selected ? "" : this.text.substring(this.cursor);
            String s2 = clipboard.replaceAll("[\\p{Cntrl}]", "");
            int i = this.limit - s.codePointCount(0, s.length()) - s1.codePointCount(0, s1.length());
            int j = Math.min(i, s2.codePointCount(0, s2.length()));
            if (j >= 1) {
                String s3 = s2.substring(0, s2.offsetByCodePoints(0, j));
                this.text = s + s3 + s1;
                this.cursor = s.length() + s3.length();
                this.selected = false;
                this.changed = System.nanoTime();
            }
        }

        public void set(String text) {
            this.text = text;
            this.cursor = text.length();
            this.selected = false;
        }
    }

    @Environment(EnvType.CLIENT)
    public final class Inner_ge {
        private final float floatValue8;
        private final float floatValue9;
        private final float floatValue10;
        private final float floatValue11;
        private final float beginMain;
        private float floatValue12;
        private float beginMain2;

        public Inner_ge(FramePage framePage, WindowFrame main, float beginMain) {
            this.floatValue11 = 7.0F * framePage.s;
            this.floatValue8 = main.x();
            this.floatValue10 = (main.w() - this.floatValue11) / 2.0F;
            this.floatValue9 = this.floatValue8 + this.floatValue10 + this.floatValue11;
            this.beginMain = beginMain;
            this.floatValue12 = this.beginMain2 = beginMain;
        }

        public WindowFrame next(float h) {
            boolean flag = this.floatValue12 <= this.beginMain2;
            WindowFrame windowFrame = new WindowFrame(
                flag ? this.floatValue8 : this.floatValue9, flag ? this.floatValue12 : this.beginMain2, this.floatValue10, h
            );
            if (flag) {
                this.floatValue12 = this.floatValue12 + h + this.floatValue11;
            } else {
                this.beginMain2 = this.beginMain2 + h + this.floatValue11;
            }

            return windowFrame;
        }

        public WindowFrame full(float h) {
            float y = Math.max(this.floatValue12, this.beginMain2);
            this.floatValue12 = this.beginMain2 = y + h + this.floatValue11;
            return new WindowFrame(this.floatValue8, y, this.floatValue10 * 2.0F + this.floatValue11, h);
        }

        public float height() {
            return Math.max(0.0F, Math.max(this.floatValue12, this.beginMain2) - this.beginMain - this.floatValue11);
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_gf {
        public float hover;
        public float selection;
        public long lastFrame;
        public Spring toggle;
        public Spring segment;
        public Spring slider;
        public Spring grab;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_er {
        NORMAL,
        PRIMARY,
        DANGER;
    }
}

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
    private final Map<Object, FramePage.Inner_gf> map = new HashMap<>();
    private WindowFrame windowFrame;
    private WindowFrame windowFrame2;
    private WindowFrame windowFrame3;
    private FramePage.Callback_hs callbackHs;
    private Object field;
    private float floatValue;
    private FramePage.Inner_ez innerEz;
    private Runnable runnable;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private long longValue;
    private long longValue2 = System.nanoTime();
    private int intValue;
    private float floatValue5;
    private float floatValue6;
    public String status = "";
    private long longValue3;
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
        WindowFrame windowframe = new WindowFrame(
            this.side.x() + 8.0F * this.s, this.side.bottom() - 25.4F * this.s, this.side.w() - 16.0F * this.s, 17.0F * this.s
        );
        float f1 = (windowframe.w() - f * (float)(var2 - 1)) / (float)var2;
        return new WindowFrame(windowframe.x() + (f1 + f) * (float)var1, windowframe.y(), f1, windowframe.h());
    }

    public final void segmented(Object var1, WindowFrame var2, List<String> var3, int var4, float var5, IntConsumer var6) {
        FramePage.Inner_gf framepage$inner_gf = this.priv_vqi(var1, false, false);
        if (framepage$inner_gf.segment == null) {
            framepage$inner_gf.segment = new Spring((double)var4, 0.25, 1.0);
        }

        float f = Math.clamp(framepage$inner_gf.segment.setOwner((double)var4).getFloat(), 0.0F, (float)var3.size() - 1.0F);
        float f1 = 1.1F * this.s;
        float f2 = (var2.w() - 2.0F * f1) / (float)var3.size();
        ScrollBar.track(var2, this.s, this.a);
        ScrollBar.thumb(new WindowFrame(var2.x() + f1 + f * f2, var2.y() + f1, f2, var2.h() - 2.0F * f1), this.s, this.a);

        for (int i = 0; i < var3.size(); i++) {
            int j = i;
            WindowFrame windowframe = new WindowFrame(var2.x() + f1 + (float)i * f2, var2.y(), f2, var2.h());
            float f3 = Math.max(this.hovered(windowframe) ? 0.6F : 0.0F, 1.0F - Math.abs((float)i - f));
            String sx = FontRegistry.sf_bold.fit(var3.get(i), var5 * this.s, f2 - 4.0F * this.s);
            ScrollBar.center(
                FontRegistry.sf_bold, sx, windowframe.cx(), windowframe.cy(), var5 * this.s, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, f3), this.a)
            );
            if (j != var4) {
                this.action(windowframe, () -> {
                    UiSoundPlayer.button();
                    var6.accept(j);
                });
            }
        }
    }

    public final void segmented(Object var1, WindowFrame var2, List<String> var3, int var4, IntConsumer var5) {
        this.segmented(var1, var2, var3, var4, 8.0F, var5);
    }

    public final float enter(int var1) {
        float f = (float)(System.nanoTime() - this.longValue2) / 1000000.0F - (float)var1 * 40.0F;
        float f1 = Math.clamp(f / 260.0F, 0.0F, 1.0F);
        float f2 = 1.0F - f1;
        return 1.0F - f2 * f2 * f2;
    }

    public final void field(WindowFrame var1, FramePage.Inner_ez var2, String var3, String var4, Runnable var5) {
        boolean flag = this.innerEz == var2;
        var2.focus = var2.focus + ((flag ? 1.0F : (this.hovered(var1) ? 0.35F : 0.0F)) - var2.focus) * this.step;
        int i = ScrollBar.mix(352321535, ScrollBar.accent(), flag ? 0.85F * var2.focus : 0.0F);
        ScrollBar.card(var1, ScrollBar.mix(-1946157056, 184549375, 0.25F * var2.focus), i, this.s, this.a);
        float f = var1.x() + (var4 == null ? 6.0F : 16.0F) * this.s;
        if (var4 != null) {
            Unnamed_Dcx.draw(var4, var1.x() + 8.5F * this.s, var1.cy(), 7.5F * this.s, ScrollBar.tint(flag ? -1 : -1962934273, this.a));
        }

        float f1 = var1.right() - 6.0F * this.s - f;
        float f2 = 8.0F * this.s;
        Font font = FontRegistry.sf_regular;
        if (var2.text.isEmpty() && !flag) {
            ScrollBar.label(font, var3, f, var1.cy(), f2, f1, ScrollBar.tint(1728053247, this.a));
        } else {
            float f3 = font.getWidth(var2.text.substring(0, var2.cursor), f2);
            float f4 = Math.max(0.0F, (flag ? f3 : font.getWidth(var2.text, f2)) - f1 + this.s);
            RenderStateGuard.enable(f, var1.y() + this.s, f1, var1.h() - 2.0F * this.s);
            if (flag && var2.selected) {
                Draw.rect(
                    f, var1.cy() - 4.5F * this.s, Math.min(f1, font.getWidth(var2.text, f2)), 9.0F * this.s, ScrollBar.tint(1090519039, this.a), 1.5F * this.s
                );
            }

            font.draw(var2.text, f - f4, ScrollBar.capY(font, var1.cy(), f2), f2, ScrollBar.tint(-1, this.a));
            if (flag && !var2.selected && (System.nanoTime() - var2.changed) / 500000000L % 2L == 0L) {
                Draw.rect(f + f3 - f4, var1.cy() - 4.5F * this.s, 0.7F * this.s, 9.0F * this.s, ScrollBar.tint(-1, this.a), 0.35F * this.s);
            }

            RenderStateGuard.disable();
        }

        this.action(var1, () -> {
            this.innerEz = var2;
            this.runnable = var5;
            var2.cursor = var2.text.length();
            var2.selected = !var2.text.isEmpty();
            var2.changed = System.nanoTime();
            UiSoundPlayer.editStart();
        });
    }

    public final void action(WindowFrame var1, Runnable var2) {
        if (!this.inert) {
            float f = Math.max(var1.x(), this.windowFrame.x());
            float f1 = Math.max(var1.y(), this.windowFrame.y());
            float f2 = Math.min(var1.right(), this.windowFrame.right()) - f;
            float f3 = Math.min(var1.bottom(), this.windowFrame.bottom()) - f1;
            if (f2 > 0.0F && f3 > 0.0F) {
                this.list.add(new FramePage.Data_fk(new WindowFrame(f, f1, f2, f3), var2));
            }
        }
    }

    public static boolean controlDown() {
        long i = MinecraftClient.getInstance().getWindow().getHandle();
        return GLFW.glfwGetKey(i, 341) == 1 || GLFW.glfwGetKey(i, 345) == 1;
    }

    public final float groupHeight(int var1) {
        return (22.0F + 19.5F * (float)var1 + 2.5F) * this.s;
    }

    public final void sectionLabel(String var1, float var2, float var3, float var4) {
        ScrollBar.label(FontRegistry.sf_bold, var1, var2, var3, 6.4F * this.s, var4, ScrollBar.tint(-1962934273, this.a));
    }

    public String icon() {
        return "E";
    }

    public final void render(WindowFrame var1, WindowFrame var2, WindowFrame var3, WindowFrame var4, float var5, float var6, float var7, float var8, float var9) {
        this.window = var1;
        this.main = var2;
        this.side = var3;
        this.head = var4;
        this.mx = var5;
        this.my = var6;
        this.s = var7;
        this.a = var8;
        this.floatValue5 = var8;
        this.step = var9;
        this.intValue = 0;
        this.longValue++;
        if ((this.longValue & 63L) == 0L) {
            this.map.values().removeIf(var1x -> this.longValue - var1x.lastFrame > 120L);
        }

        this.floatValue2 = this.floatValue2 + (this.floatValue3 - this.floatValue2) * ScrollBar.glide(var9);
        this.list.clear();
        this.windowFrame2 = null;
        this.windowFrame = var1;
        this.draw();
    }

    public abstract String title();

    public void opened() {
        this.blur();
        this.toTop();
        this.list.clear();
        this.status = "";
        this.error = false;
        this.map.clear();
        this.longValue2 = System.nanoTime();
    }

    public boolean mouseClicked(float var1, float var2, int var3) {
        if (var3 != 0) {
            return false;
        } else {
            this.blur();

            for (int i = this.list.size() - 1; i >= 0; i--) {
                FramePage.Data_fk framepage$data_fk = this.list.get(i);
                if (framepage$data_fk.hit().contains(var1, var2)) {
                    float f = this.mx;
                    float f1 = this.my;
                    this.mx = var1;
                    this.my = var2;

                    try {
                        framepage$data_fk.run().run();
                    } finally {
                        this.mx = f;
                        this.my = f1;
                    }

                    return true;
                }
            }

            return false;
        }
    }

    public boolean mouseDragged(float var1, float var2) {
        if (this.callbackHs == null) {
            return false;
        } else {
            this.priv_gqi(var1, var2);
            return true;
        }
    }

    public boolean wantsKeyboard() {
        return this.innerEz != null;
    }

    public void mouseReleased(int var1) {
        if (var1 == 0) {
            if (this.field != null) {
                UiSoundPlayer.sliderRelease();
            }

            this.priv_fqi();
        }
    }

    public abstract void draw();

    public void blur() {
        this.innerEz = null;
        this.runnable = null;
        this.priv_fqi();
    }

    public final float hover(Object var1, WindowFrame var2) {
        return this.priv_vqi(var1, this.hovered(var2), false).hover;
    }

    public final void draggable(WindowFrame var1, FramePage.Callback_hs var2) {
        this.action(var1, () -> this.priv_oqi(var1, var2));
    }

    public final void button(Object var1, WindowFrame var2, String var3, String var4, FramePage.Mode_er var5, Runnable var6) {
        FramePage.Inner_gf framepage$inner_gf = this.priv_vqi(var1, var6 != null && this.hovered(var2), false);
        float f = this.a * (var6 == null ? 0.45F : 1.0F);

        int i = switch (var5) {
            case NORMAL -> ScrollBar.mix(-1107296257, -1, framepage$inner_gf.hover);
            case PRIMARY -> ScrollBar.onAccent();
            case DANGER -> -38045;
        };
        if (var5 == FramePage.Mode_er.PRIMARY) {
            ScrollBar.lit(var2.x(), var2.y(), var2.w(), var2.h(), 6.0F * this.s, f);
            ScrollBar.lift(var2.x(), var2.y(), var2.w(), var2.h(), 6.0F * this.s, 0.14F * framepage$inner_gf.hover, f);
            ScrollBar.rim(var2.x(), var2.y(), var2.w(), var2.h(), 6.0F * this.s, 352321535, f);
        } else {
            ScrollBar.card(var2, ScrollBar.mix(285212671, 536870911, framepage$inner_gf.hover), 352321535, this.s, f);
        }

        Font font = FontRegistry.sf_bold;
        float f1 = 8.2F * this.s;
        float f2 = var3 == null ? 0.0F : 9.4F * this.s;
        float f3 = var3 != null && !var4.isEmpty() ? 3.6F * this.s : 0.0F;
        String sx = font.fit(var4, f1, var2.w() - f2 - f3 - 8.0F * this.s);
        float f4 = f2 + f3 + font.getWidth(sx, f1);
        float f5 = var2.cx() - f4 / 2.0F;
        if (var3 != null) {
            Unnamed_Dcx.draw(var3, f5 + f2 / 2.0F, var2.cy(), f2, ScrollBar.tint(i, f));
        }

        font.draw(sx, f5 + f2 + f3, ScrollBar.capY(font, var2.cy(), f1), f1, ScrollBar.tint(i, f));
        if (var6 != null) {
            this.action(var2, () -> {
                UiSoundPlayer.button();
                var6.run();
            });
        }
    }

    public final void setStatus(String var1, boolean var2) {
        this.status = var1;
        this.error = var2;
        this.longValue3 = System.nanoTime();
    }

    public final void emptyCard(WindowFrame var1, String var2, String var3, String var4) {
        WindowFrame windowframe = this.groupBody(var1);
        Unnamed_Dcx.draw(var2, windowframe.cx(), windowframe.y() + 13.0F * this.s, 11.0F * this.s, ScrollBar.tint(-1962934273, 0.8F * this.a));
        ScrollBar.center(
            FontRegistry.sf_medium,
            FontRegistry.sf_medium.fit(var3, 8.4F * this.s, windowframe.w() - 8.0F * this.s),
            windowframe.cx(),
            windowframe.y() + 28.0F * this.s,
            8.4F * this.s,
            ScrollBar.tint(-1107296257, this.a)
        );
        ScrollBar.center(
            FontRegistry.sf_regular,
            FontRegistry.sf_regular.fit(var4, 7.8F * this.s, windowframe.w() - 8.0F * this.s),
            windowframe.cx(),
            windowframe.y() + 39.0F * this.s,
            7.8F * this.s,
            ScrollBar.tint(-1962934273, this.a)
        );
    }

    private void priv_fqi() {
        this.callbackHs = null;
        this.field = null;
    }

    public final WindowFrame groupBody(WindowFrame var1) {
        return new WindowFrame(var1.x() + 2.5F * this.s, var1.y() + 22.0F * this.s, var1.w() - 5.0F * this.s, var1.h() - 24.5F * this.s);
    }

    public final void infoRow(String var1, String var2, WindowFrame var3) {
        ScrollBar.label(FontRegistry.sf_regular, var1, var3.x(), var3.cy(), 8.6F * this.s, var3.w() * 0.5F, ScrollBar.tint(-1107296257, this.a));
        String sx = FontRegistry.sf_medium.fit(var2, 8.4F * this.s, var3.w() * 0.5F - 4.0F * this.s);
        ScrollBar.right(FontRegistry.sf_medium, sx, var3.right(), var3.cy(), 8.4F * this.s, ScrollBar.tint(-1, this.a));
    }

    private void priv_oqi(WindowFrame var1, FramePage.Callback_hs var2) {
        this.windowFrame3 = var1;
        this.callbackHs = var2;
        this.priv_gqi(this.mx, this.my);
    }

    private void priv_gqi(float var1, float var2) {
        this.callbackHs
            .update(
                Math.clamp((var1 - this.windowFrame3.x()) / this.windowFrame3.w(), 0.0F, 1.0F),
                Math.clamp((var2 - this.windowFrame3.y()) / this.windowFrame3.h(), 0.0F, 1.0F)
            );
    }

    public final void showStatus(WindowFrame var1) {
        if (!this.status.isEmpty()) {
            float f = (float)(System.nanoTime() - this.longValue3) / 1000000.0F;
            if (f > 4000.0F) {
                this.status = "";
            } else {
                float f1 = Math.clamp((4000.0F - f) / 400.0F, 0.0F, 1.0F);
                ScrollBar.label(
                    FontRegistry.sf_medium,
                    this.status,
                    var1.x(),
                    var1.cy(),
                    7.8F * this.s,
                    var1.w(),
                    ScrollBar.tint(this.error ? -38045 : -10826874, this.a * f1)
                );
            }
        }
    }

    public final void tile(Object var1, WindowFrame var2, boolean var3) {
        FramePage.Inner_gf framepage$inner_gf = this.priv_vqi(var1, this.hovered(var2), var3);
        int i = ScrollBar.mix(ScrollBar.mix(1241513984, 184549375, framepage$inner_gf.hover), 402653183, framepage$inner_gf.selection);
        int j = ScrollBar.mix(352321535, 1040187391, framepage$inner_gf.selection);
        ScrollBar.card(var2, i, j, this.s, this.a);
    }

    public final boolean hovered(WindowFrame var1) {
        return !this.inert && var1.contains(this.mx, this.my) && this.windowFrame.contains(this.mx, this.my);
    }

    private FramePage.Inner_gf priv_vqi(Object var1, boolean var2, boolean var3) {
        FramePage.Inner_gf framepage$inner_gf = this.map.computeIfAbsent(var1, var0 -> new FramePage.Inner_gf());
        framepage$inner_gf.hover = framepage$inner_gf.hover + ((var2 ? 1.0F : 0.0F) - framepage$inner_gf.hover) * this.step;
        framepage$inner_gf.selection = framepage$inner_gf.selection + ((var3 ? 1.0F : 0.0F) - framepage$inner_gf.selection) * this.step;
        framepage$inner_gf.lastFrame = this.longValue;
        return framepage$inner_gf;
    }

    public final WindowFrame groupRow(WindowFrame var1, int var2) {
        return new WindowFrame(var1.x() + 2.5F * this.s, var1.y() + (22.0F + 19.5F * (float)var2) * this.s, var1.w() - 5.0F * this.s, 19.5F * this.s);
    }

    public final void rowFill(Object var1, WindowFrame var2, boolean var3) {
        FramePage.Inner_gf framepage$inner_gf = this.priv_vqi(var1, this.hovered(var2), var3);
        float f = Math.max(framepage$inner_gf.selection, framepage$inner_gf.hover * 0.8F);
        if (!(f < 0.02F)) {
            int i = ScrollBar.mix(184549375, 402653183, framepage$inner_gf.selection);
            Draw.roundedWidget(var2.x(), var2.y() + 0.8F * this.s, var2.w(), var2.h() - 1.6F * this.s, 3.5F * this.s, ScrollBar.tint(i, this.a * f), 0);
        }
    }

    public final void rowLabel(String var1, WindowFrame var2, boolean var3, float var4) {
        ScrollBar.label(
            FontRegistry.sf_medium,
            var1,
            var2.x() + 4.2F * this.s,
            var2.cy(),
            8.6F * this.s,
            var4 - var2.x() - 9.0F * this.s,
            ScrollBar.tint(var3 ? -1 : -1107296257, this.a)
        );
    }

    public final WindowFrame rowToggle(Object var1, WindowFrame var2, boolean var3, Runnable var4) {
        FramePage.Inner_gf framepage$inner_gf = this.priv_vqi(var1, this.hovered(var2), false);
        if (framepage$inner_gf.toggle == null) {
            framepage$inner_gf.toggle = ScrollBar.switchSpring(var3);
        }

        WindowFrame windowframe = new WindowFrame(var2.right() - 20.5F * this.s, var2.cy() - 4.75F * this.s, 16.5F * this.s, 9.5F * this.s);
        ScrollBar.toggle(
            windowframe.x(),
            windowframe.y(),
            windowframe.w(),
            windowframe.h(),
            framepage$inner_gf.toggle.setOwner(var3 ? 1.0 : 0.0).getFloat(),
            framepage$inner_gf.hover,
            this.s,
            this.a
        );
        if (var4 != null) {
            this.action(windowframe, () -> {
                var4.run();
                UiSoundPlayer.toggle(!var3);
            });
        }

        return windowframe;
    }

    public final void toggleRow(WindowFrame var1, String var2, boolean var3, Runnable var4) {
        this.rowFill(var2 + "#row", var1, false);
        WindowFrame windowframe = this.rowToggle(var2, var1, var3, null);
        this.rowLabel(var2, var1, var3, windowframe.x());
        this.action(var1, () -> {
            var4.run();
            UiSoundPlayer.toggle(!var3);
        });
    }

    public final void iconButton(Object var1, WindowFrame var2, String var3, Runnable var4) {
        FramePage.Inner_gf framepage$inner_gf = this.priv_vqi(var1, var4 != null && this.hovered(var2), false);
        float f = this.a * (var4 == null ? 0.45F : 1.0F);
        ScrollBar.card(var2, ScrollBar.mix(285212671, 536870911, framepage$inner_gf.hover), 352321535, this.s, f);
        Unnamed_Dcx.draw(
            var3, var2.cx(), var2.cy(), Math.min(9.0F * this.s, 0.55F * var2.h()), ScrollBar.tint(ScrollBar.mix(-1107296257, -1, framepage$inner_gf.hover), f)
        );
        if (var4 != null) {
            this.action(var2, () -> {
                UiSoundPlayer.button();
                var4.run();
            });
        }
    }

    public final void sideTitle(String var1, String var2) {
        float f = this.side.x() + 10.0F * this.s;
        float f1 = this.side.w() - 20.0F * this.s;
        ScrollBar.label(FontRegistry.sf_bold, var1, f, this.side.y() + 13.0F * this.s, 9.0F * this.s, f1, ScrollBar.tint(-1, this.a));
        if (var2 != null) {
            ScrollBar.label(FontRegistry.sf_regular, var2, f, this.side.y() + 24.0F * this.s, 7.8F * this.s, f1, ScrollBar.tint(-1962934273, this.a));
        }
    }

    public final void endClip() {
        RenderStateGuard.disable();
        this.windowFrame = this.window;
    }

    public final float listOffset(WindowFrame var1, float var2) {
        this.windowFrame2 = var1;
        this.floatValue4 = Math.max(0.0F, var2 - var1.h());
        this.floatValue3 = Math.min(this.floatValue3, this.floatValue4);
        this.floatValue2 = Math.min(this.floatValue2, this.floatValue4);
        ScrollBar.scrollbar(var1, var2, this.floatValue2, this.floatValue4, this.s, this.a);
        return this.floatValue2;
    }

    public final void endMain(float var1) {
        this.floatValue6 = var1;
        this.endClip();
    }

    public final void beginClip(WindowFrame var1) {
        this.windowFrame = var1;
        RenderStateGuard.enable(var1.x(), var1.y(), var1.w(), var1.h());
    }

    public final WindowFrame openGroup(WindowFrame var1, String var2, String var3, String var4, float var5) {
        this.a = this.floatValue5 * var5;
        WindowFrame windowframe = new WindowFrame(var1.x(), var1.y() + (1.0F - var5) * 8.0F * this.s, var1.w(), var1.h());
        ScrollBar.panel(windowframe, 0.0F, 0.0F, this.s, this.a);
        float f = windowframe.y() + 22.0F * this.s / 2.0F + 0.5F * this.s;
        ScrollBar.accentIcon(var2, windowframe.x() + 11.0F * this.s, f, 9.4F * this.s, -1107296257, 0.55F, this.a);
        float f1 = var4 == null ? 0.0F : FontRegistry.sf_medium.getWidth(var4, 7.8F * this.s);
        ScrollBar.label(
            FontRegistry.sf_bold, var3, windowframe.x() + 21.0F * this.s, f, 9.4F * this.s, windowframe.w() - f1 - 32.0F * this.s, ScrollBar.tint(-1, this.a)
        );
        if (var4 != null) {
            ScrollBar.right(FontRegistry.sf_medium, var4, windowframe.right() - 8.0F * this.s, f, 7.8F * this.s, ScrollBar.tint(-1962934273, this.a));
        }

        return windowframe;
    }

    public final WindowFrame openGroup(WindowFrame var1, String var2, String var3, String var4) {
        return this.openGroup(var1, var2, var3, var4, this.enter(this.intValue++));
    }

    public final float beginMain() {
        float f = this.listOffset(this.main, this.floatValue6);
        this.beginClip(this.main);
        return this.main.y() - f;
    }

    public final void toTop() {
        this.floatValue2 = this.floatValue3 = 0.0F;
    }

    public final void closeGroup() {
        this.a = this.floatValue5;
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

    public final float slider(WindowFrame var1, String var2, String var3, float var4, DoubleConsumer var5) {
        ScrollBar.label(
            FontRegistry.sf_regular, var2, var1.x(), var1.y() + 6.5F * this.s, 8.6F * this.s, var1.w() - 40.0F * this.s, ScrollBar.tint(-1107296257, this.a)
        );
        ScrollBar.right(FontRegistry.sf_medium, var3, var1.right(), var1.y() + 6.5F * this.s, 8.4F * this.s, ScrollBar.tint(-1, this.a));
        WindowFrame windowframe = new WindowFrame(var1.x() + 3.5F * this.s, var1.y() + 14.0F * this.s, var1.w() - 7.0F * this.s, 9.0F * this.s);
        boolean flag = var2.equals(this.field);
        FramePage.Inner_gf framepage$inner_gf = this.priv_vqi(var2, this.hovered(var1), false);
        if (framepage$inner_gf.slider == null) {
            framepage$inner_gf.slider = new Spring((double)var4, 0.2, 1.0);
        }

        float f = Math.clamp(framepage$inner_gf.slider.setOwner(flag ? (double)this.floatValue : (double)var4).getFloat(), 0.0F, 1.0F);
        if (framepage$inner_gf.grab == null) {
            framepage$inner_gf.grab = ScrollBar.grabSpring();
        }

        ScrollBar.sliderTrack(
            windowframe.x(),
            windowframe.cy(),
            windowframe.w(),
            f,
            framepage$inner_gf.hover,
            framepage$inner_gf.grab.setOwner(flag ? 1.0 : 0.0).getFloat(),
            this.s,
            this.a
        );
        this.action(windowframe, () -> {
            this.field = var2;
            UiSoundPlayer.sliderGrab();
            this.priv_oqi(windowframe, (var2xx, var3xx) -> {
                this.floatValue = var2xx;
                var5.accept((double)var2xx);
            });
        });
        return f;
    }

    public boolean charTyped(CharInput var1) {
        if (this.innerEz != null && var1.isValidChar()) {
            this.innerEz.insert(var1.asString());
            UiSoundPlayer.type();
            return true;
        } else {
            return false;
        }
    }

    public boolean keyPressed(int var1) {
        FramePage.Inner_ez framepage$inner_ez = this.innerEz;
        if (framepage$inner_ez == null) {
            return false;
        } else {
            boolean flag = controlDown();
            if (flag && var1 == 65) {
                framepage$inner_ez.selected = true;
            } else if (flag && var1 == 86) {
                framepage$inner_ez.insert(MinecraftClient.getInstance().keyboard.getClipboard());
            } else {
                switch (var1) {
                    case 256:
                        this.blur();
                        break;
                    case 257:
                    case 335:
                        Runnable runnablex = this.runnable;
                        this.blur();
                        if (runnablex != null) {
                            runnablex.run();
                        }
                        break;
                    case 259:
                    case 261:
                        if (framepage$inner_ez.selected) {
                            framepage$inner_ez.set("");
                        } else if (var1 == 259 && framepage$inner_ez.cursor > 0) {
                            int i = framepage$inner_ez.text.offsetByCodePoints(framepage$inner_ez.cursor, -1);
                            framepage$inner_ez.text = framepage$inner_ez.text.substring(0, i) + framepage$inner_ez.text.substring(framepage$inner_ez.cursor);
                            framepage$inner_ez.cursor = i;
                        } else if (var1 == 261 && framepage$inner_ez.cursor < framepage$inner_ez.text.length()) {
                            framepage$inner_ez.text = framepage$inner_ez.text.substring(0, framepage$inner_ez.cursor)
                                + framepage$inner_ez.text.substring(framepage$inner_ez.text.offsetByCodePoints(framepage$inner_ez.cursor, 1));
                        }

                        UiSoundPlayer.erase();
                        break;
                    case 262:
                        framepage$inner_ez.cursor = framepage$inner_ez.cursor < framepage$inner_ez.text.length()
                            ? framepage$inner_ez.text.offsetByCodePoints(framepage$inner_ez.cursor, 1)
                            : framepage$inner_ez.cursor;
                        break;
                    case 263:
                        framepage$inner_ez.cursor = framepage$inner_ez.cursor > 0
                            ? framepage$inner_ez.text.offsetByCodePoints(framepage$inner_ez.cursor, -1)
                            : 0;
                        break;
                    case 268:
                        framepage$inner_ez.cursor = 0;
                        break;
                    case 269:
                        framepage$inner_ez.cursor = framepage$inner_ez.text.length();
                        break;
                    default:
                        return true;
                }
            }

            if (!flag) {
                framepage$inner_ez.selected = false;
            }

            framepage$inner_ez.changed = System.nanoTime();
            return true;
        }
    }

    public boolean scroll(float var1, float var2, float var3) {
        if (this.windowFrame2 != null && this.windowFrame2.contains(var1, var2)) {
            this.floatValue3 = Math.clamp(this.floatValue3 - var3 * 40.0F * this.s, 0.0F, this.floatValue4);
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

        public Inner_ez(int var1) {
            this.limit = var1;
        }

        public void insert(String var1) {
            String s = this.selected ? "" : this.text.substring(0, this.cursor);
            String s1 = this.selected ? "" : this.text.substring(this.cursor);
            String s2 = var1.replaceAll("[\\p{Cntrl}]", "");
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

        public void set(String var1) {
            this.text = var1;
            this.cursor = var1.length();
            this.selected = false;
        }
    }

    @Environment(EnvType.CLIENT)
    public final class Inner_ge {
        private final float floatValue;
        private final float floatValue2;
        private final float floatValue3;
        private final float floatValue4;
        private final float floatValue5;
        private float floatValue6;
        private float floatValue7;

        public Inner_ge(FramePage var1, WindowFrame var2, float var3) {
            this.floatValue4 = 7.0F * var1.s;
            this.floatValue = var2.x();
            this.floatValue3 = (var2.w() - this.floatValue4) / 2.0F;
            this.floatValue2 = this.floatValue + this.floatValue3 + this.floatValue4;
            this.floatValue5 = var3;
            this.floatValue6 = this.floatValue7 = var3;
        }

        public WindowFrame next(float var1) {
            boolean flag = this.floatValue6 <= this.floatValue7;
            WindowFrame windowframe = new WindowFrame(
                flag ? this.floatValue : this.floatValue2, flag ? this.floatValue6 : this.floatValue7, this.floatValue3, var1
            );
            if (flag) {
                this.floatValue6 = this.floatValue6 + var1 + this.floatValue4;
            } else {
                this.floatValue7 = this.floatValue7 + var1 + this.floatValue4;
            }

            return windowframe;
        }

        public WindowFrame full(float var1) {
            float f = Math.max(this.floatValue6, this.floatValue7);
            this.floatValue6 = this.floatValue7 = f + var1 + this.floatValue4;
            return new WindowFrame(this.floatValue, f, this.floatValue3 * 2.0F + this.floatValue4, var1);
        }

        public float height() {
            return Math.max(0.0F, Math.max(this.floatValue6, this.floatValue7) - this.floatValue5 - this.floatValue4);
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

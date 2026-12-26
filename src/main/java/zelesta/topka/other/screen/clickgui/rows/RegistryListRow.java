package zelesta.topka.other.screen.clickgui.rows;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.features.module.api.settings.impl.RegistryListSetting;
import zelesta.topka.other.screen.clickgui.ScrollBar;
import zelesta.topka.other.screen.clickgui.UiSoundPlayer;
import zelesta.topka.other.screen.clickgui.WindowFrame;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.ItemRenderer2D;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class RegistryListRow extends SettingRow {
    private final RegistryListSetting setting8;
    private final Spring spring10 = new Spring(0.0, 0.3, 1.0);
    private final Spring spring11 = new Spring(0.0, 0.2, 1.0);
    private final Spring spring12 = new Spring(0.0, 0.2, 1.0);
    private boolean expanded;
    private boolean wantsKeyboard;
    private String text = "";
    private List<String> list3 = new ArrayList<>();
    private String text2 = null;
    private int intValue = -1;
    private float floatValue6;
    private float floatValue7;
    private float floatValue8;
    private long lastTime;
    private WindowFrame frame = new WindowFrame(0.0F, 0.0F, 0.0F, 0.0F);
    private WindowFrame main = new WindowFrame(0.0F, 0.0F, 0.0F, 0.0F);
    private float floatValue9;
    private float floatValue10;
    private final List<RegistryListRow.Data_sk> list4 = new ArrayList<>();

    public RegistryListRow(Setting<?> setting) {
        super(setting);
        this.setting8 = (RegistryListSetting)setting;
    }

    @Override
    public float render(float x, float lastY, float lastWidth, float x2, float y, float a, float scale, boolean var8) {
        this.lastX = x;
        this.lastY = lastY;
        this.lastWidth = lastWidth;
        float clamped = Math.clamp(this.spring10.setOwner(this.expanded ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        boolean flag = MathHelper2.isHovered(x2, y, x, lastY, lastWidth, 18.8F * scale);
        float clamped2 = Math.clamp(this.spring11.setOwner(!flag && !this.expanded ? 0.0 : 1.0).getFloat(), 0.0F, 1.0F);
        List ids = this.setting8.getIds();
        String text = ids.isEmpty() ? "None" : ids.size() + " selected";
        float size = 8.0F * scale;
        float width = FontRegistry.sf_medium.getWidth(text, size) + 22.0F * scale;
        float x3 = x + lastWidth - width;
        float centerY = lastY + 18.8F * scale / 2.0F;
        ScrollBar.label(FontRegistry.sf_regular, this.setting9.getName(), x, centerY, 8.6F * scale, x3 - x - 6.0F * scale, ScrollBar.tint(-1107296257, a));
        ScrollBar.card(x3, centerY - 6.5F * scale, width, 13.0F * scale, ScrollBar.mix(-1946157056, 402653183, clamped2 * 0.5F), 352321535, scale, a);
        ScrollBar.label(FontRegistry.sf_medium, text, x3 + 6.0F * scale, centerY, size, width - 19.0F * scale, ScrollBar.tint(ids.isEmpty() ? -1107296257 : -1, a));
        Unnamed_Dcx.chevron(x + lastWidth - 7.0F * scale, centerY, 6.0F * scale, 1.0F - 2.0F * clamped, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, clamped2), a));
        float f6 = this.drawSelectedChips(ids, x, lastY + 18.8F * scale, lastWidth, x2, y, scale, a);
        if (clamped > 0.01F) {
            f6 = this.drawPicker(ids, x, f6 + 2.0F * scale, lastWidth, x2, y, scale, a, clamped);
        } else {
            this.floatValue10 = 0.0F;
        }

        this.lastHeight = f6 - lastY;
        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float x, float y, int var3, float scale) {
        if (var3 != 0) {
            return false;
        } else {
            float f = 18.8F * scale;
            if (MathHelper2.isHovered(x, y, this.lastX, this.lastY, this.lastWidth, f)) {
                this.expanded = !this.expanded;
                if (!this.expanded) {
                    this.wantsKeyboard = false;
                }

                UiSoundPlayer.button();
                return true;
            } else {
                for (RegistryListRow.Data_sk data : this.list4) {
                    if (MathHelper2.isHovered(
                        x,
                        y,
                        data.closeX,
                        data.closeY,
                        data.closeS,
                        data.closeS
                    )) {
                        this.setting8.remove(data.id);
                        this.invalidateResults();
                        UiSoundPlayer.button();
                        return true;
                    }
                }

                if (this.expanded && y < this.floatValue10) {
                    if (this.frame.contains(x, y)) {
                        if (!this.text.isEmpty() && this.clearFrame(scale).contains(x, y)) {
                            this.setSearch("");
                            this.wantsKeyboard = true;
                            UiSoundPlayer.button();
                            return true;
                        }

                        this.wantsKeyboard = true;
                        return true;
                    }

                    if (this.main.contains(x, y)) {
                        this.wantsKeyboard = false;
                        List filteredIds = this.filteredIds();
                        float f1 = y - this.main.y() + this.floatValue7;
                        int i = (int)Math.floor((double)(f1 / this.floatValue9));
                        if (i >= 0 && i < filteredIds.size()) {
                            String id = (String)filteredIds.get(i);
                            boolean isToggled = this.setting8.toggle(id);
                            this.invalidateResults();
                            UiSoundPlayer.toggle(isToggled);
                            return true;
                        }

                        return true;
                    }

                    this.wantsKeyboard = false;
                }

                return false;
            }
        }
    }

    @Override
    public boolean mouseScrolled(float x, float y, float var3) {
        if (this.expanded && y < this.floatValue10 && this.main.contains(x, y)) {
            this.floatValue6 = Math.clamp(this.floatValue6 - var3 * 2.0F * this.floatValue9, 0.0F, this.floatValue8);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void clearKeyboardFocus() {
        this.wantsKeyboard = false;
    }

    @Override
    public boolean wantsKeyboard() {
        return this.wantsKeyboard;
    }

    private List<String> filteredIds() {
        List ids = this.setting8.getIds();
        int i = ids.hashCode();
        if (this.text2 != null && this.text2.equals(this.text) && i == this.intValue && this.list3 != null) {
            return this.list3;
        } else {
            List<String> list = this.setting8.search(this.text);
            ArrayList list2 = new ArrayList(list.size());
            ArrayList list3 = new ArrayList(list.size());

            for (String s : list) {
                if (ids.contains(s)) {
                    list2.add(s);
                } else {
                    list3.add(s);
                }
            }

            list2.addAll(list3);
            this.list3 = list2;
            this.text2 = this.text;
            this.intValue = i;
            return list2;
        }
    }

    private void drawSearchField(float x, float y, float scale, float a) {
        boolean flag = y < this.floatValue10 && this.frame.contains(x, y);
        float clamped = Math.clamp(this.spring12.setOwner(!flag && !this.wantsKeyboard ? 0.0 : 1.0).getFloat(), 0.0F, 1.0F);
        int outline = this.wantsKeyboard ? ScrollBar.tint(ScrollBar.mix(ScrollBar.accent(), ScrollBar.accentEnd(), 0.5F), 0.65F) : 352321535;
        ScrollBar.card(this.frame, -1946157056, outline, scale, a);
        ScrollBar.accentIcon("I", this.frame.x() + 7.0F * scale, this.frame.cy(), 8.0F * scale, -1962934273, this.wantsKeyboard ? 1.0F : 0.0F, a);
        WindowFrame windowFrame = this.clearFrame(scale);
        float x2 = this.frame.x() + 14.0F * scale;
        float maxWidth = windowFrame.x() - x2 - 2.0F * scale;
        float size = 6.8F * scale;
        if (this.text.isEmpty()) {
            ScrollBar.label(FontRegistry.sf_regular, "Search by name or ID", x2, this.frame.cy(), size, maxWidth, ScrollBar.tint(-1962934273, a));
        } else {
            FontRegistry.sf_regular
                .drawFadingText(this.text, x2, ScrollBar.capY(FontRegistry.sf_regular, this.frame.cy(), size), maxWidth, ScrollBar.tint(-1, a), size);
            boolean flag1 = y < this.floatValue10 && windowFrame.contains(x, y);
            if (flag1) {
                Draw.rect(windowFrame.x(), windowFrame.y(), windowFrame.w(), windowFrame.h(), ScrollBar.tint(184549375, a), 3.5F * scale);
            }

            Unnamed_Dcx.draw("J", windowFrame.cx(), windowFrame.cy(), 7.0F * scale, ScrollBar.tint(flag1 ? -1 : -1962934273, a));
        }

        if (this.wantsKeyboard && System.currentTimeMillis() / 450L % 2L == 0L) {
            float f5 = x2 + FontRegistry.sf_regular.getWidth(this.text, size);
            float x3 = Math.min(f5 + 0.8F * scale, x2 + maxWidth);
            Draw.rect(x3, this.frame.cy() - 3.5F * scale, 0.65F * scale, 7.0F * scale, ScrollBar.tint(ScrollBar.accent(), a), 0.3F * scale);
        }
    }

    private void invalidateResults() {
        this.text2 = null;
        this.intValue = -1;
    }

    private float drawPicker(List<String> ids, float x, float y, float lastWidth, float x2, float y2, float scale, float a, float var9) {
        List filteredIds = this.filteredIds();
        float f = 3.0F * scale;
        this.frame = new WindowFrame(x + f, y + f, lastWidth - 2.0F * f, 15.0F * scale);
        this.floatValue9 = 15.0F * scale;
        float h = (float)Math.clamp((long)filteredIds.size(), 2, 6) * this.floatValue9;
        this.main = new WindowFrame(this.frame.x(), this.frame.bottom() + 3.0F * scale, this.frame.w() - 4.0F * scale, h);
        float height = this.main.bottom() + f - y;
        this.floatValue10 = y + height * var9;
        float a2 = a * var9;
        RenderStateGuard.enable(x, y, lastWidth, height * var9);
        ScrollBar.card(x, y, lastWidth, height, 1241513984, 352321535, scale, a2);
        this.drawSearchField(x2, y2, scale, a2);
        this.drawResults(filteredIds, ids, x2, y2, scale, a2);
        RenderStateGuard.disable();
        return this.floatValue10 + 3.0F * scale * var9;
    }

    private WindowFrame clearFrame(float scale) {
        float w = 11.0F * scale;
        return new WindowFrame(this.frame.right() - w - 2.0F * scale, this.frame.cy() - w / 2.0F, w, w);
    }

    private void drawResults(List<String> filteredIds, List<String> ids, float x, float y, float scale, float a) {
        float height = (float)filteredIds.size() * this.floatValue9;
        this.floatValue8 = Math.max(0.0F, height - this.main.h());
        this.floatValue6 = Math.clamp(this.floatValue6, 0.0F, this.floatValue8);
        long now = System.nanoTime();
        float clamped = this.lastTime == 0L ? 0.016666668F : Math.clamp((float)(now - this.lastTime) / 1.0E9F, 0.0F, 0.06F);
        this.lastTime = now;
        float f2 = ScrollBar.glide(1.0F - (float)Math.exp((double)(-19.0F * clamped)));
        this.floatValue7 = Math.clamp(this.floatValue7 + (this.floatValue6 - this.floatValue7) * f2, 0.0F, this.floatValue8);
        if (filteredIds.isEmpty()) {
            ScrollBar.center(
                FontRegistry.sf_regular,
                "No matches",
                this.main.cx() + 2.0F * scale,
                this.main.cy(),
                7.8F * scale,
                ScrollBar.tint(-1962934273, a)
            );
        } else {
            RenderStateGuard.enable(this.main.x(), this.main.y(), this.main.w(), this.main.h());
            int j = Math.max(0, (int)(this.floatValue7 / this.floatValue9));
            int k = Math.min(filteredIds.size(), (int)Math.ceil((double)((this.floatValue7 + this.main.h()) / this.floatValue9)));

            for (int l = j; l < k; l++) {
                String id = filteredIds.get(l);
                float f3 = this.main.y() + (float)l * this.floatValue9 - this.floatValue7;
                float centerY = f3 + this.floatValue9 / 2.0F;
                boolean flag = y < this.floatValue10
                    && this.main.contains(x, y)
                    && MathHelper2.isHovered(x, y, this.main.x(), f3, this.main.w(), this.floatValue9);
                boolean flag1 = ids.contains(id);
                if (flag1 || flag) {
                    Draw.rect(
                        this.main.x(),
                        f3 + 0.5F * scale,
                        this.main.w(),
                        this.floatValue9 - scale,
                        ScrollBar.tint(flag1 ? 402653183 : 184549375, a),
                        3.5F * scale
                    );
                }

                float width = 9.0F * scale;
                ItemRenderer2D.drawSpriteIcon(this.setting8.stackFor(id), this.main.x() + 4.0F * scale, centerY - width / 2.0F, width, a);
                float x2 = this.main.x() + 17.0F * scale;
                ScrollBar.label(
                    flag1 ? FontRegistry.sf_medium : FontRegistry.sf_regular,
                    this.setting8.displayName(id),
                    x2,
                    centerY,
                    8.0F * scale,
                    this.main.right() - x2 - 16.0F * scale,
                    ScrollBar.tint(!flag1 && !flag ? -1107296257 : -1, a)
                );
                float width2 = 8.0F * scale;
                ScrollBar.checkbox(this.main.right() - 4.0F * scale - width2, centerY - width2 / 2.0F, width2, flag1 ? 1.0F : 0.0F, flag ? 1.0F : 0.0F, scale, a);
            }

            RenderStateGuard.disable();
            ScrollBar.scrollbar(this.main, height, this.floatValue7, this.floatValue8, scale, a);
        }
    }

    private void setSearch(String search) {
        this.text = search;
        this.floatValue6 = this.floatValue7 = 0.0F;
        this.invalidateResults();
    }

    private float drawSelectedChips(List<String> ids, float x, float var3, float lastWidth, float x2, float y, float scale, float a) {
        this.list4.clear();
        if (ids.isEmpty()) {
            return var3;
        } else {
            float f = 4.0F * scale;
            float f1 = 4.0F * scale;
            float width = 8.0F * scale;
            float f3 = 12.0F * scale;
            float f4 = f1 + width + f;
            float f5 = f4 + f + f3 + 2.0F * scale;
            float lastX = x;
            float y2 = var3 + 2.0F * scale;
            float f8 = 0.0F;

            for (String id : ids) {
                String text = this.setting8.displayName(id);
                float size = 6.8F * scale;
                float width2 = FontRegistry.sf_medium.getWidth(text, size);
                float width3 = Math.min(f5 + width2 + 0.5F * scale, lastWidth);
                float maxWidth = width3 - f5;
                if (maxWidth <= 0.0F) {
                    break;
                }

                boolean flag = width2 > maxWidth;
                if (flag) {
                    for (String text2 : text.split(" ")) {
                        float width4 = FontRegistry.sf_medium.getWidth(text2, size);
                        if (width4 > maxWidth) {
                            size *= maxWidth / (width4 + 0.1F * scale);
                        }
                    }
                }

                float height = flag ? Math.max(15.0F * scale, FontRegistry.sf_medium.getWrappedHeight(text, maxWidth, size) + 2.0F * f1) : 15.0F * scale;
                if (lastX + width3 > x + lastWidth && lastX > x) {
                    lastX = x;
                    y2 += f8 + f;
                    f8 = 0.0F;
                }

                float centerY = y2 + height / 2.0F;
                float x3 = lastX + width3 - f3 - 2.0F * scale;
                float y3 = centerY - f3 / 2.0F;
                this.list4.add(new RegistryListRow.Data_sk(id, x3, y3, f3));
                boolean flag1 = MathHelper2.isHovered(x2, y, x3, y3, f3, f3);
                ScrollBar.card(lastX, y2, width3, height, 285212671, 352321535, scale, a);
                ItemRenderer2D.drawSpriteIcon(this.setting8.stackFor(id), lastX + f1, centerY - width / 2.0F, width, a);
                if (flag) {
                    FontRegistry.sf_medium.drawWrappedText(text, lastX + f4, y2 + f1, maxWidth, ScrollBar.tint(-1, a), size);
                } else {
                    ScrollBar.label(FontRegistry.sf_medium, text, lastX + f4, centerY, size, maxWidth, ScrollBar.tint(-1, a));
                }

                if (flag1) {
                    Draw.rect(x3, y3, f3, f3, ScrollBar.tint(184549375, a), 3.5F * scale);
                }

                Unnamed_Dcx.draw("J", x3 + f3 / 2.0F, centerY, 7.0F * scale, ScrollBar.tint(flag1 ? -38045 : -1962934273, a));
                lastX += width3 + f;
                f8 = Math.max(f8, height);
            }

            return y2 + f8 + f;
        }
    }

    @Override
    public boolean isExpanded() {
        return this.expanded;
    }

    @Override
    public boolean charTyped(char var1) {
        if (!this.wantsKeyboard) {
            return false;
        } else if (var1 >= ' ' && var1 != 127) {
            this.setSearch(this.text + var1);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean keyPressed(int var1) {
        if (!this.wantsKeyboard) {
            return false;
        } else if (var1 == 256 || var1 == 257) {
            this.wantsKeyboard = false;
            return true;
        } else if (var1 == 259) {
            if (!this.text.isEmpty()) {
                this.setSearch(this.text.substring(0, this.text.length() - 1));
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_sk(String id, float closeX, float closeY, float closeS) {
    }
}

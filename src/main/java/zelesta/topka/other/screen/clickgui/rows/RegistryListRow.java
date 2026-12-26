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
    private final RegistryListSetting registryListSetting;
    private final Spring spring = new Spring(0.0, 0.3, 1.0);
    private final Spring spring2 = new Spring(0.0, 0.2, 1.0);
    private final Spring spring3 = new Spring(0.0, 0.2, 1.0);
    private boolean expanded;
    private boolean wantsKeyboard;
    private String text = "";
    private List<String> list = new ArrayList<>();
    private String text2 = null;
    private int intValue = -1;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private long longValue;
    private WindowFrame windowFrame = new WindowFrame(0.0F, 0.0F, 0.0F, 0.0F);
    private WindowFrame windowFrame2 = new WindowFrame(0.0F, 0.0F, 0.0F, 0.0F);
    private float floatValue4;
    private float floatValue5;
    private final List<RegistryListRow.Data_sk> list2 = new ArrayList<>();

    public RegistryListRow(Setting<?> var1) {
        super(var1);
        this.registryListSetting = (RegistryListSetting)var1;
    }

    @Override
    public float render(float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
        this.lastX = var1;
        this.lastY = var2;
        this.lastWidth = var3;
        float f = Math.clamp(this.spring.setOwner(this.expanded ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        boolean flag = MathHelper2.isHovered(var4, var5, var1, var2, var3, 18.8F * var7);
        float f1 = Math.clamp(this.spring2.setOwner(!flag && !this.expanded ? 0.0 : 1.0).getFloat(), 0.0F, 1.0F);
        List listx = this.registryListSetting.getIds();
        String s = listx.isEmpty() ? "None" : listx.size() + " selected";
        float f2 = 8.0F * var7;
        float f3 = FontRegistry.sf_medium.getWidth(s, f2) + 22.0F * var7;
        float f4 = var1 + var3 - f3;
        float f5 = var2 + 18.8F * var7 / 2.0F;
        ScrollBar.label(FontRegistry.sf_regular, this.setting.getName(), var1, f5, 8.6F * var7, f4 - var1 - 6.0F * var7, ScrollBar.tint(-1107296257, var6));
        ScrollBar.card(f4, f5 - 6.5F * var7, f3, 13.0F * var7, ScrollBar.mix(-1946157056, 402653183, f1 * 0.5F), 352321535, var7, var6);
        ScrollBar.label(FontRegistry.sf_medium, s, f4 + 6.0F * var7, f5, f2, f3 - 19.0F * var7, ScrollBar.tint(listx.isEmpty() ? -1107296257 : -1, var6));
        Unnamed_Dcx.chevron(var1 + var3 - 7.0F * var7, f5, 6.0F * var7, 1.0F - 2.0F * f, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, f1), var6));
        float f6 = this.priv_sqs(listx, var1, var2 + 18.8F * var7, var3, var4, var5, var7, var6);
        if (f > 0.01F) {
            f6 = this.priv_xqs(listx, var1, f6 + 2.0F * var7, var3, var4, var5, var7, var6, f);
        } else {
            this.floatValue5 = 0.0F;
        }

        this.lastHeight = f6 - var2;
        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3, float var4) {
        if (var3 != 0) {
            return false;
        } else {
            float f = 18.8F * var4;
            if (MathHelper2.isHovered(var1, var2, this.lastX, this.lastY, this.lastWidth, f)) {
                this.expanded = !this.expanded;
                if (!this.expanded) {
                    this.wantsKeyboard = false;
                }

                UiSoundPlayer.button();
                return true;
            } else {
                for (RegistryListRow.Data_sk registrylistrow$data_sk : this.list2) {
                    if (MathHelper2.isHovered(
                        var1,
                        var2,
                        registrylistrow$data_sk.closeX,
                        registrylistrow$data_sk.closeY,
                        registrylistrow$data_sk.closeS,
                        registrylistrow$data_sk.closeS
                    )) {
                        this.registryListSetting.remove(registrylistrow$data_sk.id);
                        this.priv_zqs();
                        UiSoundPlayer.button();
                        return true;
                    }
                }

                if (this.expanded && var2 < this.floatValue5) {
                    if (this.windowFrame.contains(var1, var2)) {
                        if (!this.text.isEmpty() && this.priv_eqs(var4).contains(var1, var2)) {
                            this.priv_vqs("");
                            this.wantsKeyboard = true;
                            UiSoundPlayer.button();
                            return true;
                        }

                        this.wantsKeyboard = true;
                        return true;
                    }

                    if (this.windowFrame2.contains(var1, var2)) {
                        this.wantsKeyboard = false;
                        List listx = this.priv_rqs();
                        float f1 = var2 - this.windowFrame2.y() + this.floatValue2;
                        int i = (int)Math.floor((double)(f1 / this.floatValue4));
                        if (i >= 0 && i < listx.size()) {
                            String s = (String)listx.get(i);
                            boolean flag = this.registryListSetting.toggle(s);
                            this.priv_zqs();
                            UiSoundPlayer.toggle(flag);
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
    public boolean mouseScrolled(float var1, float var2, float var3) {
        if (this.expanded && var2 < this.floatValue5 && this.windowFrame2.contains(var1, var2)) {
            this.floatValue = Math.clamp(this.floatValue - var3 * 2.0F * this.floatValue4, 0.0F, this.floatValue3);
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

    private List<String> priv_rqs() {
        List listx = this.registryListSetting.getIds();
        int i = listx.hashCode();
        if (this.text2 != null && this.text2.equals(this.text) && i == this.intValue && this.list != null) {
            return this.list;
        } else {
            List<String> list1 = this.registryListSetting.search(this.text);
            ArrayList arraylist = new ArrayList(list1.size());
            ArrayList arraylist1 = new ArrayList(list1.size());

            for (String s : list1) {
                if (listx.contains(s)) {
                    arraylist.add(s);
                } else {
                    arraylist1.add(s);
                }
            }

            arraylist.addAll(arraylist1);
            this.list = arraylist;
            this.text2 = this.text;
            this.intValue = i;
            return arraylist;
        }
    }

    private void priv_iqs(float var1, float var2, float var3, float var4) {
        boolean flag = var2 < this.floatValue5 && this.windowFrame.contains(var1, var2);
        float f = Math.clamp(this.spring3.setOwner(!flag && !this.wantsKeyboard ? 0.0 : 1.0).getFloat(), 0.0F, 1.0F);
        int i = this.wantsKeyboard ? ScrollBar.tint(ScrollBar.mix(ScrollBar.accent(), ScrollBar.accentEnd(), 0.5F), 0.65F) : 352321535;
        ScrollBar.card(this.windowFrame, -1946157056, i, var3, var4);
        ScrollBar.accentIcon("I", this.windowFrame.x() + 7.0F * var3, this.windowFrame.cy(), 8.0F * var3, -1962934273, this.wantsKeyboard ? 1.0F : 0.0F, var4);
        WindowFrame windowframe = this.priv_eqs(var3);
        float f1 = this.windowFrame.x() + 14.0F * var3;
        float f2 = windowframe.x() - f1 - 2.0F * var3;
        float f3 = 6.8F * var3;
        if (this.text.isEmpty()) {
            ScrollBar.label(FontRegistry.sf_regular, "Search by name or ID", f1, this.windowFrame.cy(), f3, f2, ScrollBar.tint(-1962934273, var4));
        } else {
            FontRegistry.sf_regular
                .drawFadingText(this.text, f1, ScrollBar.capY(FontRegistry.sf_regular, this.windowFrame.cy(), f3), f2, ScrollBar.tint(-1, var4), f3);
            boolean flag1 = var2 < this.floatValue5 && windowframe.contains(var1, var2);
            if (flag1) {
                Draw.rect(windowframe.x(), windowframe.y(), windowframe.w(), windowframe.h(), ScrollBar.tint(184549375, var4), 3.5F * var3);
            }

            Unnamed_Dcx.draw("J", windowframe.cx(), windowframe.cy(), 7.0F * var3, ScrollBar.tint(flag1 ? -1 : -1962934273, var4));
        }

        if (this.wantsKeyboard && System.currentTimeMillis() / 450L % 2L == 0L) {
            float f5 = f1 + FontRegistry.sf_regular.getWidth(this.text, f3);
            float f4 = Math.min(f5 + 0.8F * var3, f1 + f2);
            Draw.rect(f4, this.windowFrame.cy() - 3.5F * var3, 0.65F * var3, 7.0F * var3, ScrollBar.tint(ScrollBar.accent(), var4), 0.3F * var3);
        }
    }

    private void priv_zqs() {
        this.text2 = null;
        this.intValue = -1;
    }

    private float priv_xqs(List<String> var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
        List listx = this.priv_rqs();
        float f = 3.0F * var7;
        this.windowFrame = new WindowFrame(var2 + f, var3 + f, var4 - 2.0F * f, 15.0F * var7);
        this.floatValue4 = 15.0F * var7;
        float f1 = (float)Math.clamp((long)listx.size(), 2, 6) * this.floatValue4;
        this.windowFrame2 = new WindowFrame(this.windowFrame.x(), this.windowFrame.bottom() + 3.0F * var7, this.windowFrame.w() - 4.0F * var7, f1);
        float f2 = this.windowFrame2.bottom() + f - var3;
        this.floatValue5 = var3 + f2 * var9;
        float f3 = var8 * var9;
        RenderStateGuard.enable(var2, var3, var4, f2 * var9);
        ScrollBar.card(var2, var3, var4, f2, 1241513984, 352321535, var7, f3);
        this.priv_iqs(var5, var6, var7, f3);
        this.priv_uqs(listx, var1, var5, var6, var7, f3);
        RenderStateGuard.disable();
        return this.floatValue5 + 3.0F * var7 * var9;
    }

    private WindowFrame priv_eqs(float var1) {
        float f = 11.0F * var1;
        return new WindowFrame(this.windowFrame.right() - f - 2.0F * var1, this.windowFrame.cy() - f / 2.0F, f, f);
    }

    private void priv_uqs(List<String> var1, List<String> var2, float var3, float var4, float var5, float var6) {
        float f = (float)var1.size() * this.floatValue4;
        this.floatValue3 = Math.max(0.0F, f - this.windowFrame2.h());
        this.floatValue = Math.clamp(this.floatValue, 0.0F, this.floatValue3);
        long i = System.nanoTime();
        float f1 = this.longValue == 0L ? 0.016666668F : Math.clamp((float)(i - this.longValue) / 1.0E9F, 0.0F, 0.06F);
        this.longValue = i;
        float f2 = ScrollBar.glide(1.0F - (float)Math.exp((double)(-19.0F * f1)));
        this.floatValue2 = Math.clamp(this.floatValue2 + (this.floatValue - this.floatValue2) * f2, 0.0F, this.floatValue3);
        if (var1.isEmpty()) {
            ScrollBar.center(
                FontRegistry.sf_regular,
                "No matches",
                this.windowFrame2.cx() + 2.0F * var5,
                this.windowFrame2.cy(),
                7.8F * var5,
                ScrollBar.tint(-1962934273, var6)
            );
        } else {
            RenderStateGuard.enable(this.windowFrame2.x(), this.windowFrame2.y(), this.windowFrame2.w(), this.windowFrame2.h());
            int j = Math.max(0, (int)(this.floatValue2 / this.floatValue4));
            int k = Math.min(var1.size(), (int)Math.ceil((double)((this.floatValue2 + this.windowFrame2.h()) / this.floatValue4)));

            for (int l = j; l < k; l++) {
                String s = var1.get(l);
                float f3 = this.windowFrame2.y() + (float)l * this.floatValue4 - this.floatValue2;
                float f4 = f3 + this.floatValue4 / 2.0F;
                boolean flag = var4 < this.floatValue5
                    && this.windowFrame2.contains(var3, var4)
                    && MathHelper2.isHovered(var3, var4, this.windowFrame2.x(), f3, this.windowFrame2.w(), this.floatValue4);
                boolean flag1 = var2.contains(s);
                if (flag1 || flag) {
                    Draw.rect(
                        this.windowFrame2.x(),
                        f3 + 0.5F * var5,
                        this.windowFrame2.w(),
                        this.floatValue4 - var5,
                        ScrollBar.tint(flag1 ? 402653183 : 184549375, var6),
                        3.5F * var5
                    );
                }

                float f5 = 9.0F * var5;
                ItemRenderer2D.drawSpriteIcon(this.registryListSetting.stackFor(s), this.windowFrame2.x() + 4.0F * var5, f4 - f5 / 2.0F, f5, var6);
                float f6 = this.windowFrame2.x() + 17.0F * var5;
                ScrollBar.label(
                    flag1 ? FontRegistry.sf_medium : FontRegistry.sf_regular,
                    this.registryListSetting.displayName(s),
                    f6,
                    f4,
                    8.0F * var5,
                    this.windowFrame2.right() - f6 - 16.0F * var5,
                    ScrollBar.tint(!flag1 && !flag ? -1107296257 : -1, var6)
                );
                float f7 = 8.0F * var5;
                ScrollBar.checkbox(this.windowFrame2.right() - 4.0F * var5 - f7, f4 - f7 / 2.0F, f7, flag1 ? 1.0F : 0.0F, flag ? 1.0F : 0.0F, var5, var6);
            }

            RenderStateGuard.disable();
            ScrollBar.scrollbar(this.windowFrame2, f, this.floatValue2, this.floatValue3, var5, var6);
        }
    }

    private void priv_vqs(String var1) {
        this.text = var1;
        this.floatValue = this.floatValue2 = 0.0F;
        this.priv_zqs();
    }

    private float priv_sqs(List<String> var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        this.list2.clear();
        if (var1.isEmpty()) {
            return var3;
        } else {
            float f = 4.0F * var7;
            float f1 = 4.0F * var7;
            float f2 = 8.0F * var7;
            float f3 = 12.0F * var7;
            float f4 = f1 + f2 + f;
            float f5 = f4 + f + f3 + 2.0F * var7;
            float f6 = var2;
            float f7 = var3 + 2.0F * var7;
            float f8 = 0.0F;

            for (String s : var1) {
                String s1 = this.registryListSetting.displayName(s);
                float f9 = 6.8F * var7;
                float f10 = FontRegistry.sf_medium.getWidth(s1, f9);
                float f11 = Math.min(f5 + f10 + 0.5F * var7, var4);
                float f12 = f11 - f5;
                if (f12 <= 0.0F) {
                    break;
                }

                boolean flag = f10 > f12;
                if (flag) {
                    for (String s2 : s1.split(" ")) {
                        float f13 = FontRegistry.sf_medium.getWidth(s2, f9);
                        if (f13 > f12) {
                            f9 *= f12 / (f13 + 0.1F * var7);
                        }
                    }
                }

                float f14 = flag ? Math.max(15.0F * var7, FontRegistry.sf_medium.getWrappedHeight(s1, f12, f9) + 2.0F * f1) : 15.0F * var7;
                if (f6 + f11 > var2 + var4 && f6 > var2) {
                    f6 = var2;
                    f7 += f8 + f;
                    f8 = 0.0F;
                }

                float f15 = f7 + f14 / 2.0F;
                float f16 = f6 + f11 - f3 - 2.0F * var7;
                float f17 = f15 - f3 / 2.0F;
                this.list2.add(new RegistryListRow.Data_sk(s, f16, f17, f3));
                boolean flag1 = MathHelper2.isHovered(var5, var6, f16, f17, f3, f3);
                ScrollBar.card(f6, f7, f11, f14, 285212671, 352321535, var7, var8);
                ItemRenderer2D.drawSpriteIcon(this.registryListSetting.stackFor(s), f6 + f1, f15 - f2 / 2.0F, f2, var8);
                if (flag) {
                    FontRegistry.sf_medium.drawWrappedText(s1, f6 + f4, f7 + f1, f12, ScrollBar.tint(-1, var8), f9);
                } else {
                    ScrollBar.label(FontRegistry.sf_medium, s1, f6 + f4, f15, f9, f12, ScrollBar.tint(-1, var8));
                }

                if (flag1) {
                    Draw.rect(f16, f17, f3, f3, ScrollBar.tint(184549375, var8), 3.5F * var7);
                }

                Unnamed_Dcx.draw("J", f16 + f3 / 2.0F, f15, 7.0F * var7, ScrollBar.tint(flag1 ? -38045 : -1962934273, var8));
                f6 += f11 + f;
                f8 = Math.max(f8, f14);
            }

            return f7 + f8 + f;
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
            this.priv_vqs(this.text + var1);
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
                this.priv_vqs(this.text.substring(0, this.text.length() - 1));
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

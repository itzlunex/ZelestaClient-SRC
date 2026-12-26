package zelesta.topka.other.screen.clickgui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleManager;
import zelesta.topka.other.screen.clickgui.rows.BindRow;
import zelesta.topka.other.screen.clickgui.rows.SettingRow;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ModuleGrid {
    private static final float FLOAT_VALUE = 177.33333F;
    private static final float FLOAT_VALUE_2 = 44.0F;
    private static final float FLOAT_VALUE_3 = 314.0F;
    private final Map<Category, Integer> map = new EnumMap<>(Category.class);
    private final Map<Module, ModuleGrid.Inner_fa> map2 = new LinkedHashMap<>();
    private final List<ModuleGrid.Inner_fa> list = new ArrayList<>();
    private final List<ModuleGrid.Inner_fa> list2 = new ArrayList<>();
    private final Spring spring = new Spring(0.0, 0.28, 1.0);
    private Category category;
    private String text;
    private String text2 = "";
    private float floatValue;
    private float floatValue2;
    private Module module;
    private WindowFrame windowFrame;
    private float floatValue3 = 1.0F;

    public void reset() {
        this.text = null;
        this.category = null;
        this.floatValue = 0.0F;
        this.spring.snap(0.0);
        this.list2.clear();

        for (ModuleGrid.Inner_fa modulegrid$inner_fa : this.map2.values()) {
            modulegrid$inner_fa.placed = false;
            modulegrid$inner_fa.listed = false;
            modulegrid$inner_fa.settings = null;
        }
    }

    public void update(Category var1, String var2) {
        ModuleManager modulemanager = Client.get().moduleManager();
        if (this.map2.size() != modulemanager.size()) {
            this.map2.clear();
            this.map.clear();

            for (Module modulex : modulemanager.values()) {
                this.map2.put(modulex, new ModuleGrid.Inner_fa(modulex));
                this.map.merge(modulex.getCategory(), 1, Integer::sum);
            }

            this.text = null;
        }

        String s = var2.strip().toLowerCase(Locale.ROOT);
        if (var1 != this.category || !s.equals(this.text)) {
            boolean flag = var1 != this.category && s.isEmpty() || this.text == null;
            this.category = var1;
            this.text = s;
            this.text2 = var1.name() + "/" + s;
            this.list.clear();
            if (s.isEmpty()) {
                List listx = ModuleIcons.order(var1);

                for (ModuleGrid.Inner_fa modulegrid$inner_fa : this.map2.values()) {
                    if (modulegrid$inner_fa.module.getCategory() == var1) {
                        this.list.add(modulegrid$inner_fa);
                    }
                }

                this.list
                    .sort(
                        Comparator.<ModuleGrid.Inner_fa>comparingInt(var1x -> listx.indexOf(ModuleIcons.group(var1x.module)))
                            .thenComparing(var0 -> var0.module.getBigName(), String.CASE_INSENSITIVE_ORDER)
                    );
            } else {
                for (ModuleGrid.Inner_fa modulegrid$inner_fa1 : this.map2.values()) {
                    if (modulegrid$inner_fa1.rank(s) != Integer.MAX_VALUE) {
                        this.list.add(modulegrid$inner_fa1);
                    }
                }

                this.list
                    .sort(
                        Comparator.<ModuleGrid.Inner_fa>comparingInt(var1x -> var1x.rank(s))
                            .thenComparing(var0 -> var0.module.getBigName(), String.CASE_INSENSITIVE_ORDER)
                    );
            }

            if (flag) {
                for (ModuleGrid.Inner_fa modulegrid$inner_fa2 : this.map2.values()) {
                    modulegrid$inner_fa2.placed = false;
                    modulegrid$inner_fa2.listed = false;
                }

                this.list2.clear();
            }

            this.floatValue = 0.0F;
            this.spring.snap(0.0);
        }
    }

    public int count(Category var1) {
        return this.map.getOrDefault(var1, 0);
    }

    public boolean isOpen(Module var1) {
        ModuleGrid.Inner_fa modulegrid$inner_fa = this.map2.get(var1);
        return modulegrid$inner_fa != null && modulegrid$inner_fa.open;
    }

    public Module first() {
        return this.list.isEmpty() ? null : this.list.getFirst().module;
    }

    public int total() {
        return this.map2.size();
    }

    public ModuleGrid.Hit hit(float var1, float var2, Module var3) {
        if (this.windowFrame != null && this.windowFrame.contains(var1, var2)) {
            float f = this.floatValue3;
            WindowFrame windowframe = new WindowFrame(this.windowFrame.x(), this.windowFrame.y() - 44.0F * f, this.windowFrame.w(), 0.0F);
            float f1 = this.spring.getFloat();

            for (ModuleGrid.Inner_fa modulegrid$inner_fa : this.list) {
                WindowFrame windowframe1 = this.priv_nql(modulegrid$inner_fa, windowframe, f1, f);
                if (windowframe1.contains(var1, var2)) {
                    if (!(var2 < windowframe1.y() + 25.0F * f)) {
                        if (!modulegrid$inner_fa.open) {
                            return null;
                        }

                        if (priv_aqm(modulegrid$inner_fa, windowframe1, f, modulegrid$inner_fa.module == var3).contains(var1, var2)) {
                            return new ModuleGrid.Hit(modulegrid$inner_fa.module, ModuleGrid.Part.BIND);
                        }

                        if (priv_bbql(modulegrid$inner_fa, windowframe1, f).contains(var1, var2)) {
                            return new ModuleGrid.Hit(modulegrid$inner_fa.module, ModuleGrid.Part.RESET);
                        }

                        return new ModuleGrid.Hit(modulegrid$inner_fa.module, ModuleGrid.Part.SETTINGS);
                    }

                    String s = modulegrid$inner_fa.keyLabel();
                    if (!s.isEmpty() || modulegrid$inner_fa.module == var3) {
                        float f2 = ScrollBar.keycapWidth(modulegrid$inner_fa.module == var3 ? "..." : s, f);
                        if (var1 >= windowframe1.right() - 42.0F * f - f2 && var1 < windowframe1.right() - 42.0F * f) {
                            return new ModuleGrid.Hit(modulegrid$inner_fa.module, ModuleGrid.Part.BIND);
                        }
                    }

                    if (var1 >= windowframe1.right() - 42.0F * f && var1 < windowframe1.right() - 27.0F * f) {
                        return new ModuleGrid.Hit(modulegrid$inner_fa.module, ModuleGrid.Part.EXPAND);
                    }

                    return new ModuleGrid.Hit(modulegrid$inner_fa.module, ModuleGrid.Part.TOGGLE);
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public List<SettingRow> openSettings() {
        ArrayList arraylist = new ArrayList();

        for (ModuleGrid.Inner_fa modulegrid$inner_fa : this.list) {
            if (modulegrid$inner_fa.open && modulegrid$inner_fa.settings != null) {
                arraylist.addAll(modulegrid$inner_fa.settings);
            }
        }

        return arraylist;
    }

    public void refresh(Module var1) {
        ModuleGrid.Inner_fa modulegrid$inner_fa = this.map2.get(var1);
        if (modulegrid$inner_fa != null) {
            modulegrid$inner_fa.settings = null;
        }
    }

    public void render(WindowFrame var1, float var2, float var3, float var4, float var5, Module var6) {
        this.floatValue3 = var4;
        this.windowFrame = new WindowFrame(var1.x(), var1.y() + 44.0F * var4, var1.w(), 314.0F * var4 - 0.6F * var4);
        float[] afloat = new float[3];
        float[] afloat1 = new float[3];
        boolean flag = true;

        for (ModuleGrid.Inner_fa modulegrid$inner_fa : this.list) {
            if (modulegrid$inner_fa.placed) {
                flag = false;
            }
        }

        ArrayList<ModuleGrid.Inner_fa> arraylist = new ArrayList<>();

        for (ModuleGrid.Inner_fa modulegrid$inner_fa1 : this.map2.values()) {
            if (modulegrid$inner_fa1.listed) {
                arraylist.add(modulegrid$inner_fa1);
            }
        }

        for (ModuleGrid.Inner_fa modulegrid$inner_fa2 : this.list) {
            modulegrid$inner_fa2.listed = true;
        }

        for (ModuleGrid.Inner_fa modulegrid$inner_fa3 : arraylist) {
            if (!this.list.contains(modulegrid$inner_fa3)) {
                modulegrid$inner_fa3.listed = false;
                modulegrid$inner_fa3.shown.configure(0.22, 1.0).setOwner(0.0);
                if (!this.list2.contains(modulegrid$inner_fa3)) {
                    this.list2.add(modulegrid$inner_fa3);
                }
            }
        }

        for (int j = 0; j < this.list.size(); j++) {
            ModuleGrid.Inner_fa modulegrid$inner_fa4 = this.list.get(j);
            int i = j % 3;
            float f = (float)i * 181.33333F;
            float f1 = afloat[i];
            float f2 = modulegrid$inner_fa4.estimate();
            float f3 = Math.max(0.0F, modulegrid$inner_fa4.grow.setOwner(modulegrid$inner_fa4.open ? (double)f2 : 0.0).getFloat());
            afloat[i] += 25.0F + f3 + 4.0F;
            afloat1[i] += 25.0F + (modulegrid$inner_fa4.open ? f2 : 0.0F) + 4.0F;
            this.list2.remove(modulegrid$inner_fa4);
            if (!modulegrid$inner_fa4.placed) {
                modulegrid$inner_fa4.placed = true;
                modulegrid$inner_fa4.signature = this.text2;
                modulegrid$inner_fa4.offsetX.snap(0.0);
                modulegrid$inner_fa4.offsetY.snap(0.0);
                modulegrid$inner_fa4.shown.configure(0.28, 1.0).snap(flag ? 1.0 : 0.0);
            } else if (!this.text2.equals(modulegrid$inner_fa4.signature)) {
                modulegrid$inner_fa4.offsetX.snap((double)(modulegrid$inner_fa4.x - f));
                modulegrid$inner_fa4.offsetY.snap((double)(modulegrid$inner_fa4.y - f1));
                modulegrid$inner_fa4.signature = this.text2;
            }

            modulegrid$inner_fa4.shown.configure(0.28, 1.0).setOwner(1.0);
            modulegrid$inner_fa4.x = f + modulegrid$inner_fa4.offsetX.setOwner(0.0).getFloat();
            modulegrid$inner_fa4.y = f1 + modulegrid$inner_fa4.offsetY.setOwner(0.0).getFloat();
        }

        float f4 = Math.max(afloat1[0], Math.max(afloat1[1], afloat1[2]));
        this.floatValue2 = Math.max(0.0F, f4 - 4.0F + 10.0F + 4.0F - 314.0F);
        this.floatValue = Math.min(this.floatValue, this.floatValue2);
        float f5 = this.spring.setOwner((double)this.floatValue).getFloat();
        RenderStateGuard.enable(this.windowFrame.x(), this.windowFrame.y(), this.windowFrame.w(), this.windowFrame.h());
        this.list2.removeIf(var7x -> {
            float fx = var7x.shown.getFloat();
            if (fx < 0.02F) {
                var7x.placed = false;
                return true;
            } else {
                this.priv_yql(var7x, var1, f5, Float.NEGATIVE_INFINITY, var3, var4, var5 * fx, var6);
                return false;
            }
        });
        boolean flag1 = this.windowFrame.contains(var2, var3);

        for (ModuleGrid.Inner_fa modulegrid$inner_fa5 : this.list) {
            float f6 = Math.min(1.0F, modulegrid$inner_fa5.shown.getFloat());
            this.priv_yql(modulegrid$inner_fa5, var1, f5, flag1 ? var2 : Float.NEGATIVE_INFINITY, var3, var4, var5 * f6, var6);
        }

        RenderStateGuard.disable();
    }

    private WindowFrame priv_nql(ModuleGrid.Inner_fa var1, WindowFrame var2, float var3, float var4) {
        float f = 25.0F + Math.max(0.0F, var1.grow.getFloat());
        return new WindowFrame(var2.x() + (10.0F + var1.x) * var4, var2.y() + (44.0F + var1.y - var3) * var4, 177.33333F * var4, f * var4);
    }

    public void toggleOpen(Module var1) {
        ModuleGrid.Inner_fa modulegrid$inner_fa = this.map2.get(var1);
        if (modulegrid$inner_fa != null) {
            modulegrid$inner_fa.open = !modulegrid$inner_fa.open;
            UiSoundPlayer.expand(modulegrid$inner_fa.open);
        }
    }

    private void priv_yql(ModuleGrid.Inner_fa var1, WindowFrame var2, float var3, float var4, float var5, float var6, float var7, Module var8) {
        WindowFrame windowframe = this.priv_nql(var1, var2, var3, var6);
        if (!(windowframe.y() > this.windowFrame.bottom()) && !(windowframe.bottom() < this.windowFrame.y()) && !(var7 < 0.004F)) {
            boolean flag = var1.module.isToggled();
            float f = Math.clamp(var1.on.setOwner(flag ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
            var1.hover = var1.hover + ((windowframe.contains(var4, var5) ? 1.0F : 0.0F) - var1.hover) * 0.25F;
            float f1 = Math.clamp(var1.press.setOwner(var1.module == this.module ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
            float f2 = var1.estimate();
            float f3 = Math.max(0.0F, var1.grow.getFloat());
            float f4 = f2 <= 0.0F ? 0.0F : Math.clamp(f3 / f2, 0.0F, 1.0F);
            ScrollBar.panel(windowframe, f, var1.hover, var6, var7);
            RenderStateGuard.enable(windowframe.x(), windowframe.y(), windowframe.w(), windowframe.h());
            float f5 = windowframe.x();
            float f6 = windowframe.y();
            float f7 = windowframe.w();
            float f8 = f6 + 12.5F * var6;
            if (f3 > 0.5F) {
                this.priv_aaql(var1, windowframe, var4, var5, var6, var7, var8);
            }

            String s = var1.keyLabel();
            boolean flag1 = var1.module == var8;
            float f9 = s.isEmpty() && !flag1 ? 0.0F : ScrollBar.keycapWidth(flag1 ? "..." : s, var6) + 3.0F * var6;
            ScrollBar.tile(var1.icon, f5 + 5.0F * var6, f6 + 4.5F * var6, 16.0F * var6, f, var7);
            ScrollBar.label(
                FontRegistry.sf_bold,
                var1.module.getBigName(),
                f5 + 26.0F * var6,
                f8,
                9.8F * var6,
                f7 - 26.0F * var6 - 40.0F * var6 - f9,
                ScrollBar.tint(ScrollBar.mix(-1107296257, -1, Math.max(f, f4 * 0.9F)), var7)
            );
            ScrollBar.toggle(f5 + f7 - 25.0F * var6, f8 - 5.5F * var6, 19.0F * var6, 11.0F * var6, var1.on.getFloat(), var1.hover, f1, var6, var7);
            Unnamed_Dcx.chevron(f5 + f7 - 34.0F * var6, f8, 9.4F * var6, 1.0F - 2.0F * f4, ScrollBar.tint(ScrollBar.mix(1560281087, -1, f4), var7));
            if (f9 > 0.0F) {
                float f10 = f9 - 3.0F * var6;
                ScrollBar.keycap(var1, f5 + f7 - 42.0F * var6 - f10, f8 - 6.5F * var6, f10, 13.0F * var6, s, 0.0F, flag1, var6, var7);
            }

            RenderStateGuard.disable();
        }
    }

    private void priv_aaql(ModuleGrid.Inner_fa var1, WindowFrame var2, float var3, float var4, float var5, float var6, Module var7) {
        float f = var2.x() + 10.0F * var5;
        float f1 = var2.w() - 20.0F * var5;
        float f2 = var2.y() + 26.0F * var5;
        float f3 = f2;

        for (SettingRow settingrow : var1.settings()) {
            if (settingrow.isVisible()) {
                f2 += settingrow.render(f, f2, f1, var3, var4, var6, var5, true) + 2.0F * var5;
            }
        }

        var1.full = (f2 - f3) / var5 + 28.0F;
        float f4 = var2.y() + (25.0F + var1.full - 15.0F) * var5;
        ScrollBar.label(FontRegistry.sf_medium, "Keybind", f, f4, 8.6F * var5, f1 - 60.0F * var5, ScrollBar.tint(-1107296257, var6));
        WindowFrame windowframe1 = priv_bbql(var1, var2, var5);
        Unnamed_Dcx.reset(windowframe1.cx(), windowframe1.cy(), 9.4F * var5, ScrollBar.tint(windowframe1.contains(var3, var4) ? -1 : -1962934273, var6));
        WindowFrame windowframe = priv_aqm(var1, var2, var5, var1.module == var7);
        ScrollBar.keycap(
            var1.module,
            windowframe.x(),
            windowframe.y(),
            windowframe.w(),
            windowframe.h(),
            var1.keyLabel().isEmpty() ? "None" : var1.keyLabel(),
            windowframe.contains(var3, var4) ? 1.0F : 0.0F,
            var1.module == var7,
            var5,
            var6
        );
    }

    private static WindowFrame priv_bbql(ModuleGrid.Inner_fa var0, WindowFrame var1, float var2) {
        float f = var1.y() + (25.0F + var0.full - 15.0F) * var2;
        return new WindowFrame(var1.right() - 24.0F * var2, f - 9.0F * var2, 18.0F * var2, 18.0F * var2);
    }

    private static WindowFrame priv_aqm(ModuleGrid.Inner_fa var0, WindowFrame var1, float var2, boolean var3) {
        String s = var0.keyLabel().isEmpty() ? "None" : var0.keyLabel();
        float f = ScrollBar.keycapWidth(var3 ? "..." : s, var2);
        float f1 = var1.y() + (25.0F + var0.full - 15.0F) * var2;
        return new WindowFrame(var1.right() - 26.0F * var2 - f, f1 - 6.5F * var2, f, 13.0F * var2);
    }

    public List<SettingRow> settingsOf(Module var1) {
        ModuleGrid.Inner_fa modulegrid$inner_fa = this.map2.get(var1);
        return modulegrid$inner_fa == null ? List.of() : modulegrid$inner_fa.settings();
    }

    public int shown() {
        return this.list.size();
    }

    public boolean scroll(float var1) {
        if (this.floatValue2 <= 0.0F) {
            return false;
        } else {
            this.floatValue = Math.clamp(this.floatValue - var1 * 40.0F, 0.0F, this.floatValue2);
            UiSoundPlayer.scroll();
            return true;
        }
    }

    public void hold(Module var1) {
        this.module = var1;
    }

    @Environment(EnvType.CLIENT)
    public static record Hit(Module module, ModuleGrid.Part part) {
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_fa {
        public final Module module;
        public final String name;
        public final String display;
        public final String words;
        public final String icon;
        public final Spring on;
        public final Spring grow = new Spring(0.0, 0.36, 0.86);
        public final Spring offsetX = new Spring(0.0, 0.42, 0.84);
        public final Spring offsetY = new Spring(0.0, 0.42, 0.84);
        public final Spring shown = new Spring(0.0, 0.28, 1.0);
        public final Spring press = new Spring(0.0, 0.22, 0.9);
        public List<SettingRow> settings;
        public boolean open;
        public boolean placed;
        public boolean listed;
        public String signature;
        public float x;
        public float y;
        public float full;
        public float hover;
        public int key = Integer.MIN_VALUE;
        public String keyLabel;

        public Inner_fa(Module var1) {
            this.module = var1;
            this.name = var1.getName().toLowerCase(Locale.ROOT);
            this.display = var1.getBigName().toLowerCase(Locale.ROOT);
            String s = this.display;
            this.words = " " + s;
            this.icon = ModuleIconCells.of(var1.getBigName(), ModuleIcons.categoryIcon(var1.getCategory()));
            this.on = ScrollBar.switchSpring(var1.isToggled());
        }

        public List<SettingRow> settings() {
            if (this.settings == null) {
                this.settings = ModuleSettingsPanel.createComponents(this.module);
            }

            return this.settings;
        }

        public String keyLabel() {
            if (this.key != this.module.getKey()) {
                this.key = this.module.getKey();
                this.keyLabel = BindRow.shortKey(this.key);
            }

            return this.keyLabel;
        }

        public float estimate() {
            if (this.full > 0.0F) {
                return this.full;
            } else {
                int i = 0;

                for (SettingRow settingrow : this.settings()) {
                    if (settingrow.isVisible()) {
                        i++;
                    }
                }

                return (float)i * 22.0F + 28.0F;
            }
        }

        public int rank(String var1) {
            if (this.name.equals(var1) || this.display.equals(var1)) {
                return 0;
            } else if (!this.name.startsWith(var1) && !this.display.startsWith(var1)) {
                if (this.words.contains(" " + var1)) {
                    return 2;
                } else {
                    return !this.name.contains(var1) && !this.display.contains(var1) ? Integer.MAX_VALUE : 3;
                }
            } else {
                return 1;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Part {
        TOGGLE,
        EXPAND,
        BIND,
        RESET,
        SETTINGS;
    }
}

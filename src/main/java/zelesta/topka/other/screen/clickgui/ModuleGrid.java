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
    private Category render;
    private String text;
    private String signature2 = "";
    private float owner;
    private float floatValue2;
    private Module module2;
    private WindowFrame windowFrame;
    private float scale = 1.0F;

    public void reset() {
        this.text = null;
        this.render = null;
        this.owner = 0.0F;
        this.spring.snap(0.0);
        this.list2.clear();

        for (ModuleGrid.Inner_fa inner : this.map2.values()) {
            inner.placed = false;
            inner.listed = false;
            inner.settings = null;
        }
    }

    public void update(Category render, String text) {
        ModuleManager moduleManager = Client.get().moduleManager();
        if (this.map2.size() != moduleManager.size()) {
            this.map2.clear();
            this.map.clear();

            for (Module module : moduleManager.values()) {
                this.map2.put(module, new ModuleGrid.Inner_fa(module));
                this.map.merge(module.getCategory(), 1, Integer::sum);
            }

            this.text = null;
        }

        String text2 = text.strip().toLowerCase(Locale.ROOT);
        if (render != this.render || !text2.equals(this.text)) {
            boolean flag = render != this.render && text2.isEmpty() || this.text == null;
            this.render = render;
            this.text = text2;
            this.signature2 = render.name() + "/" + text2;
            this.list.clear();
            if (text2.isEmpty()) {
                List list = ModuleIcons.order(render);

                for (ModuleGrid.Inner_fa inner : this.map2.values()) {
                    if (inner.module3.getCategory() == render) {
                        this.list.add(inner);
                    }
                }

                this.list
                    .sort(
                        Comparator.<ModuleGrid.Inner_fa>comparingInt(inner -> list.indexOf(ModuleIcons.group(inner.module3)))
                            .thenComparing(inner -> inner.module3.getBigName(), String.CASE_INSENSITIVE_ORDER)
                    );
            } else {
                for (ModuleGrid.Inner_fa inner : this.map2.values()) {
                    if (inner.rank(text2) != Integer.MAX_VALUE) {
                        this.list.add(inner);
                    }
                }

                this.list
                    .sort(
                        Comparator.<ModuleGrid.Inner_fa>comparingInt(inner -> inner.rank(text2))
                            .thenComparing(inner -> inner.module3.getBigName(), String.CASE_INSENSITIVE_ORDER)
                    );
            }

            if (flag) {
                for (ModuleGrid.Inner_fa inner : this.map2.values()) {
                    inner.placed = false;
                    inner.listed = false;
                }

                this.list2.clear();
            }

            this.owner = 0.0F;
            this.spring.snap(0.0);
        }
    }

    public int count(Category category) {
        return this.map.getOrDefault(category, 0);
    }

    public boolean isOpen(Module module) {
        ModuleGrid.Inner_fa inner = this.map2.get(module);
        return inner != null && inner.open;
    }

    public Module first() {
        return this.list.isEmpty() ? null : this.list.getFirst().module3;
    }

    public int total() {
        return this.map2.size();
    }

    public ModuleGrid.Hit hit(float x, float y, Module module) {
        if (this.windowFrame != null && this.windowFrame.contains(x, y)) {
            float scale = this.scale;
            WindowFrame window = new WindowFrame(this.windowFrame.x(), this.windowFrame.y() - 44.0F * scale, this.windowFrame.w(), 0.0F);
            float f1 = this.spring.getFloat();

            for (ModuleGrid.Inner_fa module2 : this.list) {
                WindowFrame main = this.cardFrame(module2, window, f1, scale);
                if (main.contains(x, y)) {
                    if (!(y < main.y() + 25.0F * scale)) {
                        if (!module2.open) {
                            return null;
                        }

                        if (keybindFrame(module2, main, scale, module2.module3 == module).contains(x, y)) {
                            return new ModuleGrid.Hit(module2.module3, ModuleGrid.Part.BIND);
                        }

                        if (collapseFrame(module2, main, scale).contains(x, y)) {
                            return new ModuleGrid.Hit(module2.module3, ModuleGrid.Part.RESET);
                        }

                        return new ModuleGrid.Hit(module2.module3, ModuleGrid.Part.SETTINGS);
                    }

                    String keyLabel = module2.keyLabel();
                    if (!keyLabel.isEmpty() || module2.module3 == module) {
                        float f2 = ScrollBar.keycapWidth(module2.module3 == module ? "..." : keyLabel, scale);
                        if (x >= main.right() - 42.0F * scale - f2 && x < main.right() - 42.0F * scale) {
                            return new ModuleGrid.Hit(module2.module3, ModuleGrid.Part.BIND);
                        }
                    }

                    if (x >= main.right() - 42.0F * scale && x < main.right() - 27.0F * scale) {
                        return new ModuleGrid.Hit(module2.module3, ModuleGrid.Part.EXPAND);
                    }

                    return new ModuleGrid.Hit(module2.module3, ModuleGrid.Part.TOGGLE);
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public List<SettingRow> openSettings() {
        ArrayList list = new ArrayList();

        for (ModuleGrid.Inner_fa inner : this.list) {
            if (inner.open && inner.settings != null) {
                list.addAll(inner.settings);
            }
        }

        return list;
    }

    public void refresh(Module module) {
        ModuleGrid.Inner_fa inner = this.map2.get(module);
        if (inner != null) {
            inner.settings = null;
        }
    }

    public void render(WindowFrame window, float x, float y, float scale, float a, Module module) {
        this.scale = scale;
        this.windowFrame = new WindowFrame(window.x(), window.y() + 44.0F * scale, window.w(), 314.0F * scale - 0.6F * scale);
        float[] afloat = new float[3];
        float[] afloat1 = new float[3];
        boolean flag = true;

        for (ModuleGrid.Inner_fa inner : this.list) {
            if (inner.placed) {
                flag = false;
            }
        }

        ArrayList<ModuleGrid.Inner_fa> list = new ArrayList<>();

        for (ModuleGrid.Inner_fa inner : this.map2.values()) {
            if (inner.listed) {
                list.add(inner);
            }
        }

        for (ModuleGrid.Inner_fa inner : this.list) {
            inner.listed = true;
        }

        for (ModuleGrid.Inner_fa inner : list) {
            if (!this.list.contains(inner)) {
                inner.listed = false;
                inner.shown.configure(0.22, 1.0).setOwner(0.0);
                if (!this.list2.contains(inner)) {
                    this.list2.add(inner);
                }
            }
        }

        for (int j = 0; j < this.list.size(); j++) {
            ModuleGrid.Inner_fa inner = this.list.get(j);
            int i = j % 3;
            float f = (float)i * 181.33333F;
            float f1 = afloat[i];
            float estimate = inner.estimate();
            float f3 = Math.max(0.0F, inner.grow.setOwner(inner.open ? (double)estimate : 0.0).getFloat());
            afloat[i] += 25.0F + f3 + 4.0F;
            afloat1[i] += 25.0F + (inner.open ? estimate : 0.0F) + 4.0F;
            this.list2.remove(inner);
            if (!inner.placed) {
                inner.placed = true;
                inner.signature = this.signature2;
                inner.offsetX.snap(0.0);
                inner.offsetY.snap(0.0);
                inner.shown.configure(0.28, 1.0).snap(flag ? 1.0 : 0.0);
            } else if (!this.signature2.equals(inner.signature)) {
                inner.offsetX.snap((double)(inner.x - f));
                inner.offsetY.snap((double)(inner.y - f1));
                inner.signature = this.signature2;
            }

            inner.shown.configure(0.28, 1.0).setOwner(1.0);
            inner.x = f + inner.offsetX.setOwner(0.0).getFloat();
            inner.y = f1 + inner.offsetY.setOwner(0.0).getFloat();
        }

        float f4 = Math.max(afloat1[0], Math.max(afloat1[1], afloat1[2]));
        this.floatValue2 = Math.max(0.0F, f4 - 4.0F + 10.0F + 4.0F - 314.0F);
        this.owner = Math.min(this.owner, this.floatValue2);
        float f5 = this.spring.setOwner((double)this.owner).getFloat();
        RenderStateGuard.enable(this.windowFrame.x(), this.windowFrame.y(), this.windowFrame.w(), this.windowFrame.h());
        this.list2.removeIf(module2 -> {
            float shown = module2.shown.getFloat();
            if (shown < 0.02F) {
                module2.placed = false;
                return true;
            } else {
                this.drawCard(module2, window, f5, Float.NEGATIVE_INFINITY, y, scale, a * shown, module);
                return false;
            }
        });
        boolean flag1 = this.windowFrame.contains(x, y);

        for (ModuleGrid.Inner_fa module2 : this.list) {
            float shown = Math.min(1.0F, module2.shown.getFloat());
            this.drawCard(module2, window, f5, flag1 ? x : Float.NEGATIVE_INFINITY, y, scale, a * shown, module);
        }

        RenderStateGuard.disable();
    }

    private WindowFrame cardFrame(ModuleGrid.Inner_fa module, WindowFrame window, float var3, float scale) {
        float f = 25.0F + Math.max(0.0F, module.grow.getFloat());
        return new WindowFrame(window.x() + (10.0F + module.x) * scale, window.y() + (44.0F + module.y - var3) * scale, 177.33333F * scale, f * scale);
    }

    public void toggleOpen(Module module) {
        ModuleGrid.Inner_fa inner = this.map2.get(module);
        if (inner != null) {
            inner.open = !inner.open;
            UiSoundPlayer.expand(inner.open);
        }
    }

    private void drawCard(ModuleGrid.Inner_fa module, WindowFrame window, float var3, float x, float y, float scale, float a, Module module2) {
        WindowFrame main = this.cardFrame(module, window, var3, scale);
        if (!(main.y() > this.windowFrame.bottom()) && !(main.bottom() < this.windowFrame.y()) && !(a < 0.004F)) {
            boolean isToggled = module.module3.isToggled();
            float clamped = Math.clamp(module.on.setOwner(isToggled ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
            module.hover = module.hover + ((main.contains(x, y) ? 1.0F : 0.0F) - module.hover) * 0.25F;
            float clamped2 = Math.clamp(module.press.setOwner(module.module3 == this.module2 ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
            float estimate = module.estimate();
            float grow = Math.max(0.0F, module.grow.getFloat());
            float clamped3 = estimate <= 0.0F ? 0.0F : Math.clamp(grow / estimate, 0.0F, 1.0F);
            ScrollBar.panel(main, clamped, module.hover, scale, a);
            RenderStateGuard.enable(main.x(), main.y(), main.w(), main.h());
            float f5 = main.x();
            float f6 = main.y();
            float f7 = main.w();
            float centerY = f6 + 12.5F * scale;
            if (grow > 0.5F) {
                this.drawSettings(module, main, x, y, scale, a, module2);
            }

            String keyLabel = module.keyLabel();
            boolean listening = module.module3 == module2;
            float f9 = keyLabel.isEmpty() && !listening ? 0.0F : ScrollBar.keycapWidth(listening ? "..." : keyLabel, scale) + 3.0F * scale;
            ScrollBar.tile(module.icon, f5 + 5.0F * scale, f6 + 4.5F * scale, 16.0F * scale, clamped, a);
            ScrollBar.label(
                FontRegistry.sf_bold,
                module.module3.getBigName(),
                f5 + 26.0F * scale,
                centerY,
                9.8F * scale,
                f7 - 26.0F * scale - 40.0F * scale - f9,
                ScrollBar.tint(ScrollBar.mix(-1107296257, -1, Math.max(clamped, clamped3 * 0.9F)), a)
            );
            ScrollBar.toggle(f5 + f7 - 25.0F * scale, centerY - 5.5F * scale, 19.0F * scale, 11.0F * scale, module.on.getFloat(), module.hover, clamped2, scale, a);
            Unnamed_Dcx.chevron(f5 + f7 - 34.0F * scale, centerY, 9.4F * scale, 1.0F - 2.0F * clamped3, ScrollBar.tint(ScrollBar.mix(1560281087, -1, clamped3), a));
            if (f9 > 0.0F) {
                float width = f9 - 3.0F * scale;
                ScrollBar.keycap(module, f5 + f7 - 42.0F * scale - width, centerY - 6.5F * scale, width, 13.0F * scale, keyLabel, 0.0F, listening, scale, a);
            }

            RenderStateGuard.disable();
        }
    }

    private void drawSettings(ModuleGrid.Inner_fa module, WindowFrame main, float x, float y, float scale, float a, Module module2) {
        float x2 = main.x() + 10.0F * scale;
        float f1 = main.w() - 20.0F * scale;
        float f2 = main.y() + 26.0F * scale;
        float f3 = f2;

        for (SettingRow setting : module.settings()) {
            if (setting.isVisible()) {
                f2 += setting.render(x2, f2, f1, x, y, a, scale, true) + 2.0F * scale;
            }
        }

        module.full = (f2 - f3) / scale + 28.0F;
        float centerY = main.y() + (25.0F + module.full - 15.0F) * scale;
        ScrollBar.label(FontRegistry.sf_medium, "Keybind", x2, centerY, 8.6F * scale, f1 - 60.0F * scale, ScrollBar.tint(-1107296257, a));
        WindowFrame windowFrame = collapseFrame(module, main, scale);
        Unnamed_Dcx.reset(windowFrame.cx(), windowFrame.cy(), 9.4F * scale, ScrollBar.tint(windowFrame.contains(x, y) ? -1 : -1962934273, a));
        WindowFrame windowFrame2 = keybindFrame(module, main, scale, module.module3 == module2);
        ScrollBar.keycap(
            module.module3,
            windowFrame2.x(),
            windowFrame2.y(),
            windowFrame2.w(),
            windowFrame2.h(),
            module.keyLabel().isEmpty() ? "None" : module.keyLabel(),
            windowFrame2.contains(x, y) ? 1.0F : 0.0F,
            module.module3 == module2,
            scale,
            a
        );
    }

    private static WindowFrame collapseFrame(ModuleGrid.Inner_fa module, WindowFrame main, float scale) {
        float f = main.y() + (25.0F + module.full - 15.0F) * scale;
        return new WindowFrame(main.right() - 24.0F * scale, f - 9.0F * scale, 18.0F * scale, 18.0F * scale);
    }

    private static WindowFrame keybindFrame(ModuleGrid.Inner_fa module, WindowFrame main, float scale, boolean var3) {
        String keyLabel = module.keyLabel().isEmpty() ? "None" : module.keyLabel();
        float w = ScrollBar.keycapWidth(var3 ? "..." : keyLabel, scale);
        float f1 = main.y() + (25.0F + module.full - 15.0F) * scale;
        return new WindowFrame(main.right() - 26.0F * scale - w, f1 - 6.5F * scale, w, 13.0F * scale);
    }

    public List<SettingRow> settingsOf(Module module) {
        ModuleGrid.Inner_fa inner = this.map2.get(module);
        return inner == null ? List.of() : inner.settings();
    }

    public int shown() {
        return this.list.size();
    }

    public boolean scroll(float var1) {
        if (this.floatValue2 <= 0.0F) {
            return false;
        } else {
            this.owner = Math.clamp(this.owner - var1 * 40.0F, 0.0F, this.floatValue2);
            UiSoundPlayer.scroll();
            return true;
        }
    }

    public void hold(Module module) {
        this.module2 = module;
    }

    @Environment(EnvType.CLIENT)
    public static record Hit(Module module, ModuleGrid.Part part) {
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_fa {
        public final Module module3;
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

        public Inner_fa(Module module) {
            this.module3 = module;
            this.name = module.getName().toLowerCase(Locale.ROOT);
            this.display = module.getBigName().toLowerCase(Locale.ROOT);
            String display = this.display;
            this.words = " " + display;
            this.icon = ModuleIconCells.of(module.getBigName(), ModuleIcons.categoryIcon(module.getCategory()));
            this.on = ScrollBar.switchSpring(module.isToggled());
        }

        public List<SettingRow> settings() {
            if (this.settings == null) {
                this.settings = ModuleSettingsPanel.createComponents(this.module3);
            }

            return this.settings;
        }

        public String keyLabel() {
            if (this.key != this.module3.getKey()) {
                this.key = this.module3.getKey();
                this.keyLabel = BindRow.shortKey(this.key);
            }

            return this.keyLabel;
        }

        public float estimate() {
            if (this.full > 0.0F) {
                return this.full;
            } else {
                int i = 0;

                for (SettingRow setting : this.settings()) {
                    if (setting.isVisible()) {
                        i++;
                    }
                }

                return (float)i * 22.0F + 28.0F;
            }
        }

        public int rank(String text) {
            if (this.name.equals(text) || this.display.equals(text)) {
                return 0;
            } else if (!this.name.startsWith(text) && !this.display.startsWith(text)) {
                if (this.words.contains(" " + text)) {
                    return 2;
                } else {
                    return !this.name.contains(text) && !this.display.contains(text) ? Integer.MAX_VALUE : 3;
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

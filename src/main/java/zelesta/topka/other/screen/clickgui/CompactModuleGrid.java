package zelesta.topka.other.screen.clickgui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleManager;
import zelesta.topka.other.screen.clickgui.rows.BindRow;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class CompactModuleGrid {
    private static final float FLOAT_VALUE = 19.5F;
    private static final float FLOAT_VALUE_2 = 22.0F;
    private static final float FLOAT_VALUE_3 = 2.5F;
    private static final float FLOAT_VALUE_4 = 7.0F;
    private static final float FLOAT_VALUE_5 = 6.0F;
    private static final float FLOAT_VALUE_6 = 8.6F;
    private final Map<Category, Integer> map = new EnumMap<>(Category.class);
    private final List<CompactModuleGrid.Row> list = new ArrayList<>();
    private final List<CompactModuleGrid.Row> list2 = new ArrayList<>();
    private final List<CompactModuleGrid.Section> list3 = new ArrayList<>();
    private final Map<String, CompactModuleGrid.Slot> map2 = new HashMap<>();
    private final List<CompactModuleGrid.Data_jw> list4 = new ArrayList<>();
    private Category category;
    private String text;
    private CompactModuleGrid.Mode_kw all;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private long lastTime;
    private long lastTime2;
    private boolean flag = true;

    public void reset() {
        this.text = null;
        this.map2.clear();
        this.list4.clear();
        this.flag = true;
        this.floatValue2 = this.floatValue = 0.0F;
    }

    public void update(Category category, String text, CompactModuleGrid.Mode_kw all) {
        ModuleManager moduleManager = Client.get().moduleManager();
        if (this.text == null || this.list.size() != moduleManager.size()) {
            this.list.clear();
            this.map.clear();

            for (Module module : moduleManager.values()) {
                this.list.add(new CompactModuleGrid.Row(module));
                this.map.merge(module.getCategory(), 1, Integer::sum);
            }

            this.list.sort(Comparator.comparing(row -> row.module2.getBigName(), String.CASE_INSENSITIVE_ORDER));
            this.text = null;
        }

        boolean flag1 = category != this.category || !text.equals(this.text);
        if (flag1) {
            this.filterRows(category, text.strip().toLowerCase(Locale.ROOT));
        }

        boolean flag2 = false;

        for (CompactModuleGrid.Row row : this.list2) {
            boolean isToggled = row.module2.isToggled();
            flag2 |= row.enabled != isToggled;
            row.enabled = isToggled;
        }

        if (flag1 || all != this.all || flag2 && all != CompactModuleGrid.Mode_kw.ALL) {
            boolean flag3 = this.text != null && all == this.all && (!text.equals(this.text) || category == this.category);
            if (flag1 || all != this.all) {
                this.floatValue = this.floatValue2 = 0.0F;
            }

            if (!flag3) {
                this.lastTime = System.nanoTime();
            }

            this.category = category;
            this.text = text;
            this.all = all;
            this.rebuildSections(category, all, !text.isBlank(), flag3);
        }
    }

    public int count(Category category) {
        return this.map.getOrDefault(category, 0);
    }

    public boolean contains(Module module) {
        for (CompactModuleGrid.Section section : this.list3) {
            for (CompactModuleGrid.Row row : section.rows()) {
                if (row.module2 == module) {
                    return true;
                }
            }
        }

        return false;
    }

    public Module first() {
        return this.list3.isEmpty() ? null : this.list3.getFirst().rows().getFirst().module2;
    }

    public int total() {
        return this.list.size();
    }

    public CompactModuleGrid.Hit hit(WindowFrame main, float x, float y, float scale, Module module) {
        if (!main.contains(x, y)) {
            return null;
        } else {
            float f = (main.w() / scale - 7.0F) / 2.0F;

            for (CompactModuleGrid.Section section : this.list3) {
                CompactModuleGrid.Slot slot = this.map2.get(section.title());
                if (slot != null) {
                    WindowFrame main2 = this.slotFrame(slot, main, f, scale);
                    if (main2.contains(x, y)) {
                        for (CompactModuleGrid.Row module2 : section.rows()) {
                            WindowFrame windowFrame = rowFrame(main2, main2.y() + module2.slotY * scale, scale);
                            if (windowFrame.contains(x, y)) {
                                WindowFrame windowFrame2 = switchFrame(windowFrame, scale);
                                boolean toggle = x >= windowFrame2.x() - 2.0F * scale;
                                return new CompactModuleGrid.Hit(
                                    module2.module2,
                                    keycapFrame(module2, windowFrame, scale, module2.module2 == module).contains(x, y),
                                    toggle
                                );
                            }
                        }

                        return null;
                    }
                }
            }

            return null;
        }
    }

    private void rebuildSections(Category render, CompactModuleGrid.Mode_kw all, boolean var3, boolean var4) {
        ArrayList<CompactModuleGrid.Section> list = new ArrayList<>(this.list3);
        this.list3.clear();
        LinkedHashMap<String, List<CompactModuleGrid.Row>> map = new LinkedHashMap<>();
        LinkedHashMap map2 = new LinkedHashMap();
        if (!var3) {
            for (String s : ModuleIcons.order(render)) {
                map.put(s, new ArrayList<>());
            }
        }

        for (CompactModuleGrid.Row row : this.list2) {
            if (all == CompactModuleGrid.Mode_kw.ALL || row.enabled == (all == CompactModuleGrid.Mode_kw.ON)) {
                String s1 = var3 ? row.module2.getCategory().getName() : ModuleIcons.group(row.module2);
                map.computeIfAbsent(s1, text -> new ArrayList<>()).add(row);
                map2.putIfAbsent(
                    s1, var3 ? ModuleIcons.categoryIcon(row.module2.getCategory()) : ModuleIcons.groupIcon(s1, row.module2)
                );
            }
        }

        for (Entry entry : map.entrySet()) {
            if (!((List)entry.getValue()).isEmpty()) {
                this.list3
                    .add(
                        new CompactModuleGrid.Section(
                            (String)entry.getKey(), (String)map2.get(entry.getKey()), (List<CompactModuleGrid.Row>)entry.getValue()
                        )
                    );
            }
        }

        if (!var4) {
            this.map2.clear();
            this.list4.clear();
            this.flag = true;
        }

        HashSet set = new HashSet();

        for (CompactModuleGrid.Section section : this.list3) {
            set.add(section.title());

            for (CompactModuleGrid.Row row : section.rows()) {
                if (!var4 || !section.title().equals(row.section)) {
                    row.placed = false;
                }

                row.section = section.title();
            }
        }

        if (var4) {
            for (CompactModuleGrid.Section section : list) {
                CompactModuleGrid.Slot slot = this.map2.get(section.title());
                if (!set.contains(section.title()) && slot != null) {
                    this.map2.remove(section.title());
                    this.list4.add(new CompactModuleGrid.Data_jw(section, slot));
                }
            }
        }
    }

    private WindowFrame slotFrame(CompactModuleGrid.Slot slot, WindowFrame main, float var3, float scale) {
        return new WindowFrame(main.x() + slot.x * scale, main.y() - this.floatValue + slot.y * scale, var3 * scale, slot.h * scale);
    }

    private void drawSection(
        CompactModuleGrid.Section section,
        WindowFrame main,
        WindowFrame main2,
        float negativeInfinity,
        float y,
        float scale,
        float a,
        float step,
        Module module,
        Module module2,
        boolean var11
    ) {
        ScrollBar.panel(main, 0.0F, 0.0F, scale, a);
        float centerY = main.y() + 22.0F * scale / 2.0F + 0.5F * scale;
        ScrollBar.accentIcon(section.icon(), main.x() + 10.7F * scale, centerY, 8.6F * scale, -1107296257, 0.55F, a);
        int i = 0;

        for (CompactModuleGrid.Row row : section.rows()) {
            if (row.module2.isToggled()) {
                i++;
            }
        }

        int k = section.rows().size();
        String text = i + "/" + k;
        float width = FontRegistry.sf_regular.getWidth(text, 7.8F * scale);
        ScrollBar.label(FontRegistry.sf_bold, section.title(), main.x() + 19.3F * scale, centerY, 8.6F * scale, main.w() - width - 30.0F * scale, ScrollBar.tint(-1, a));
        ScrollBar.right(FontRegistry.sf_regular, text, main.right() - 7.0F * scale, centerY, 7.8F * scale, ScrollBar.tint(-1962934273, a));

        for (int j = 0; j < section.rows().size(); j++) {
            CompactModuleGrid.Row module3 = section.rows().get(j);
            float y2 = main.y() + (var11 ? module3.slotY : 22.0F + 19.5F * (float)j) * scale;
            float slotAlpha = var11 ? module3.slotAlpha : 1.0F;
            if (y2 < main2.bottom() && y2 + 19.5F * scale > main2.y() && slotAlpha > 0.004F) {
                this.drawRow(
                    module3,
                    rowFrame(main, y2, scale),
                    negativeInfinity,
                    y,
                    scale,
                    a * slotAlpha,
                    step,
                    module3.module2 == module,
                    module3.module2 == module2
                );
            }
        }
    }

    private float sectionHeight(CompactModuleGrid.Section section) {
        return 22.0F + 19.5F * (float)section.rows().size() + 2.5F;
    }

    private void filterRows(Category category, String text) {
        this.list2.clear();
        if (text.isEmpty()) {
            for (CompactModuleGrid.Row row : this.list) {
                if (row.module2.getCategory() == category) {
                    this.list2.add(row);
                }
            }
        } else {
            for (CompactModuleGrid.Row row : this.list) {
                int i = row.searchRank(text);
                if (i == 0) {
                    this.list2.clear();
                    this.list2.add(row);
                    return;
                }

                if (i != Integer.MAX_VALUE) {
                    this.list2.add(row);
                }
            }

            this.list2.sort(Comparator.comparingInt(row -> row.searchRank(text)));
        }
    }

    private static WindowFrame rowFrame(WindowFrame main, float y, float scale) {
        return new WindowFrame(main.x() + 2.5F * scale, y, main.w() - 5.0F * scale, 19.5F * scale);
    }

    private void drawRow(CompactModuleGrid.Row module, WindowFrame windowFrame, float x, float y, float scale, float a, float step, boolean var8, boolean listening) {
        module.hover = module.hover + ((windowFrame.contains(x, y) ? 1.0F : 0.0F) - module.hover) * step;
        if (module.shownState != module.module2.isToggled()) {
            module.shownState = module.module2.isToggled();
            module.flash = 1.0F;
        }

        module.flash = Math.max(0.0F, module.flash - step * 0.5F);
        float f = Math.max(var8 ? 1.0F : 0.0F, module.hover * 0.8F);
        if (f > 0.02F || module.flash > 0.01F) {
            int color = var8 ? 402653183 : 184549375;
            Draw.roundedWidget(
                windowFrame.x(),
                windowFrame.y() + 0.8F * scale,
                windowFrame.w(),
                windowFrame.h() - 1.6F * scale,
                3.5F * scale,
                ScrollBar.tint(color, a * Math.min(1.0F, f + 0.8F * module.flash)),
                0
            );
        }

        WindowFrame windowFrame2 = switchFrame(windowFrame, scale);
        ScrollBar.toggle(
            windowFrame2.x(),
            windowFrame2.y(),
            windowFrame2.w(),
            windowFrame2.h(),
            module.progress.setOwner(module.module2.isToggled() ? 1.0 : 0.0).getFloat(),
            module.hover,
            scale,
            a
        );
        String keyLabel = module.keyLabel();
        WindowFrame windowFrame3 = keycapFrame(module, windowFrame, scale, listening);
        float hover = !listening && keyLabel.isEmpty() ? module.hover : 1.0F;
        if (hover > 0.02F) {
            ScrollBar.keycap(
                module,
                windowFrame3.x(),
                windowFrame3.y(),
                windowFrame3.w(),
                windowFrame3.h(),
                keyLabel,
                windowFrame3.contains(x, y) ? 1.0F : 0.0F,
                listening,
                scale,
                a * hover
            );
        }

        boolean isToggled = module.module2.isToggled();
        float f2 = (hover > 0.02F ? windowFrame3.x() : windowFrame2.x()) - 4.0F * scale;
        ScrollBar.label(
            FontRegistry.sf_medium,
            module.module2.getBigName(),
            windowFrame.x() + 4.2F * scale,
            windowFrame.cy(),
            8.6F * scale,
            f2 - windowFrame.x() - 4.2F * scale,
            ScrollBar.tint(isToggled ? -1 : ScrollBar.mix(-1962934273, -1107296257, var8 ? 1.0F : 0.15F + 0.85F * module.hover), a)
        );
    }

    private static WindowFrame keycapFrame(CompactModuleGrid.Row module, WindowFrame windowFrame, float scale, boolean listening) {
        float w = ScrollBar.keycapWidth(listening ? "..." : module.keyLabel(), scale);
        return new WindowFrame(switchFrame(windowFrame, scale).x() - w - 5.3F * scale, windowFrame.cy() - 5.35F * scale, w, 10.7F * scale);
    }

    private static WindowFrame switchFrame(WindowFrame windowFrame, float scale) {
        return new WindowFrame(windowFrame.right() - 20.5F * scale, windowFrame.cy() - 4.75F * scale, 16.5F * scale, 9.5F * scale);
    }

    public void render(WindowFrame window, WindowFrame main, float negativeInfinity, float my, float scale, float a, float step, Module module, Module module2) {
        long now = System.nanoTime();
        float f = this.lastTime2 == 0L ? 0.0F : Math.min(0.1F, (float)(now - this.lastTime2) / 1.0E9F);
        this.lastTime2 = now;
        float f1 = 1.0F - (float)Math.exp((double)(-16.0F * f));
        float f2 = 1.0F - (float)Math.exp((double)(-20.0F * f));
        float f3 = (main.w() / scale - 7.0F) / 2.0F;
        float f4 = 0.0F;
        float f5 = 0.0F;

        for (CompactModuleGrid.Section section : this.list3) {
            boolean flagx = f4 <= f5;
            float f6 = flagx ? f4 : f5;
            float h = this.sectionHeight(section);
            CompactModuleGrid.Slot slot = this.map2.get(section.title());
            if (slot == null) {
                slot = new CompactModuleGrid.Slot();
                slot.x = flagx ? 0.0F : f3 + 7.0F;
                slot.y = this.flag ? f6 : f6 + 6.0F;
                slot.h = h;
                slot.alpha = this.flag ? 1.0F : 0.0F;
                this.map2.put(section.title(), slot);
            }

            slot.x = slot.x + ((flagx ? 0.0F : f3 + 7.0F) - slot.x) * f1;
            slot.y = slot.y + (f6 - slot.y) * f1;
            slot.h = slot.h + (h - slot.h) * f1;
            slot.alpha = slot.alpha + (1.0F - slot.alpha) * f2;

            for (int j = 0; j < section.rows().size(); j++) {
                CompactModuleGrid.Row row = section.rows().get(j);
                float f8 = 22.0F + 19.5F * (float)j;
                if (!row.placed) {
                    row.placed = true;
                    row.slotY = this.flag ? f8 : f8 + 6.0F;
                    row.slotAlpha = this.flag ? 1.0F : 0.0F;
                }

                row.slotY = row.slotY + (f8 - row.slotY) * f1;
                row.slotAlpha = row.slotAlpha + (1.0F - row.slotAlpha) * f2;
            }

            if (flagx) {
                f4 += h + 7.0F;
            } else {
                f5 += h + 7.0F;
            }
        }

        this.flag = false;
        this.list4.removeIf(data -> {
            CompactModuleGrid.Slot slot = data.slot();
            return (slot.alpha = slot.alpha - data.slot().alpha * f2) < 0.01F;
        });
        float height = Math.max(0.0F, (Math.max(f4, f5) - 7.0F) * scale);
        this.floatValue3 = Math.max(0.0F, height - main.h());
        this.floatValue2 = Math.min(this.floatValue2, this.floatValue3);
        this.floatValue = Math.min(this.floatValue3, this.floatValue + (this.floatValue2 - this.floatValue) * ScrollBar.glide(step));
        if (Math.abs(this.floatValue - this.floatValue2) < 0.1F * scale) {
            this.floatValue = this.floatValue2;
        }

        if (this.list3.isEmpty() && this.list4.isEmpty()) {
            ScrollBar.center(FontRegistry.sf_medium, "No modules found", main.cx(), main.cy(), 8.4F * scale, ScrollBar.tint(-1962934273, a));
        } else {
            RenderStateGuard.enable(main.x() - scale, main.y(), main.w() + 2.0F * scale, main.h());
            if (!main.contains(negativeInfinity, my)) {
                negativeInfinity = Float.NEGATIVE_INFINITY;
            }

            for (CompactModuleGrid.Data_jw data : this.list4) {
                WindowFrame main2 = this.slotFrame(data.slot(), main, f3, scale);
                if (main2.bottom() > main.y() && main2.y() < main.bottom()) {
                    this.drawSection(
                        data.section(),
                        main2,
                        main,
                        Float.NEGATIVE_INFINITY,
                        my,
                        scale,
                        a * data.slot().alpha,
                        step,
                        module,
                        module2,
                        false
                    );
                }
            }

            float f11 = (float)(now - this.lastTime) / 1000000.0F;
            int k = 0;

            for (CompactModuleGrid.Section section : this.list3) {
                CompactModuleGrid.Slot slot = this.map2.get(section.title());
                float clamped = Math.clamp((f11 - (float)(k++) * 40.0F) / 260.0F, 0.0F, 1.0F);
                float f14 = 1.0F - (1.0F - clamped) * (1.0F - clamped) * (1.0F - clamped);
                WindowFrame main2 = this.slotFrame(slot, main, f3, scale);
                main2 = new WindowFrame(main2.x(), main2.y() + (1.0F - f14) * 8.0F * scale, main2.w(), main2.h());
                float a2 = a * f14 * slot.alpha;
                if (a2 > 0.004F && main2.bottom() > main.y() && main2.y() < main.bottom()) {
                    this.drawSection(section, main2, main, negativeInfinity, my, scale, a2, step, module, module2, true);
                }
            }

            RenderStateGuard.disable();
            float f12 = Math.min(1.0F, (this.floatValue3 - this.floatValue) / (20.0F * scale));
            if (f12 > 0.01F) {
                ScrollBar.fadeOut(new WindowFrame(main.x() - scale, main.bottom() - 30.0F * scale, main.w() + 2.0F * scale, 30.0F * scale), window, a * f12);
            }

            ScrollBar.scrollbar(main, height, this.floatValue, this.floatValue3, scale, a);
        }
    }

    public void scroll(float var1, float var2) {
        this.floatValue2 = Math.clamp(this.floatValue2 - var1 * 40.0F * var2, 0.0F, this.floatValue3);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_jw(CompactModuleGrid.Section section, CompactModuleGrid.Slot slot) {
    }

    @Environment(EnvType.CLIENT)
    public static record Hit(Module module, boolean bind, boolean toggle) {
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_kw {
        ALL("All"),
        ON("On"),
        OFF("Off");

        public final String label;

        private Mode_kw(String label) {
            this.label = label;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Row {
        public final Module module2;
        public final String name;
        public final String displayName;
        public boolean enabled;
        public final Spring progress;
        public float hover;
        public float flash;
        public boolean shownState;
        public int key = Integer.MIN_VALUE;
        public String keyLabel;
        public String section;
        public boolean placed;
        public float slotY;
        public float slotAlpha;

        public Row(Module module) {
            this.module2 = module;
            this.name = module.getName().toLowerCase(Locale.ROOT);
            this.displayName = module.getBigName().toLowerCase(Locale.ROOT);
            this.enabled = module.isToggled();
            this.shownState = this.enabled;
            this.progress = ScrollBar.switchSpring(this.enabled);
        }

        public int searchRank(String text) {
            if (this.name.equals(text) || this.displayName.equals(text)) {
                return 0;
            } else if (!this.name.startsWith(text) && !this.displayName.startsWith(text)) {
                return !this.name.contains(text) && !this.displayName.contains(text) ? Integer.MAX_VALUE : 2;
            } else {
                return 1;
            }
        }

        public String keyLabel() {
            if (this.key != this.module2.getKey()) {
                this.key = this.module2.getKey();
                this.keyLabel = BindRow.shortKey(this.key);
            }

            return this.keyLabel;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Section(String title, String icon, List<CompactModuleGrid.Row> rows) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Slot {
        public float x;
        public float y;
        public float h;
        public float alpha;
    }
}

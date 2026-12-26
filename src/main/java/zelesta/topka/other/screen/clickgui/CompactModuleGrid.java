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
    private CompactModuleGrid.Mode_kw modeKw;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private long longValue;
    private long longValue2;
    private boolean flag = true;

    public void reset() {
        this.text = null;
        this.map2.clear();
        this.list4.clear();
        this.flag = true;
        this.floatValue2 = this.floatValue = 0.0F;
    }

    public void update(Category var1, String var2, CompactModuleGrid.Mode_kw var3) {
        ModuleManager modulemanager = Client.get().moduleManager();
        if (this.text == null || this.list.size() != modulemanager.size()) {
            this.list.clear();
            this.map.clear();

            for (Module module : modulemanager.values()) {
                this.list.add(new CompactModuleGrid.Row(module));
                this.map.merge(module.getCategory(), 1, Integer::sum);
            }

            this.list.sort(Comparator.comparing(var0 -> var0.module.getBigName(), String.CASE_INSENSITIVE_ORDER));
            this.text = null;
        }

        boolean flag1 = var1 != this.category || !var2.equals(this.text);
        if (flag1) {
            this.priv_bqd(var1, var2.strip().toLowerCase(Locale.ROOT));
        }

        boolean flag2 = false;

        for (CompactModuleGrid.Row compactmodulegrid$row : this.list2) {
            boolean flagx = compactmodulegrid$row.module.isToggled();
            flag2 |= compactmodulegrid$row.enabled != flagx;
            compactmodulegrid$row.enabled = flagx;
        }

        if (flag1 || var3 != this.modeKw || flag2 && var3 != CompactModuleGrid.Mode_kw.ALL) {
            boolean flag3 = this.text != null && var3 == this.modeKw && (!var2.equals(this.text) || var1 == this.category);
            if (flag1 || var3 != this.modeKw) {
                this.floatValue = this.floatValue2 = 0.0F;
            }

            if (!flag3) {
                this.longValue = System.nanoTime();
            }

            this.category = var1;
            this.text = var2;
            this.modeKw = var3;
            this.priv_tqd(var1, var3, !var2.isBlank(), flag3);
        }
    }

    public int count(Category var1) {
        return this.map.getOrDefault(var1, 0);
    }

    public boolean contains(Module var1) {
        for (CompactModuleGrid.Section compactmodulegrid$section : this.list3) {
            for (CompactModuleGrid.Row compactmodulegrid$row : compactmodulegrid$section.rows()) {
                if (compactmodulegrid$row.module == var1) {
                    return true;
                }
            }
        }

        return false;
    }

    public Module first() {
        return this.list3.isEmpty() ? null : this.list3.getFirst().rows().getFirst().module;
    }

    public int total() {
        return this.list.size();
    }

    public CompactModuleGrid.Hit hit(WindowFrame var1, float var2, float var3, float var4, Module var5) {
        if (!var1.contains(var2, var3)) {
            return null;
        } else {
            float f = (var1.w() / var4 - 7.0F) / 2.0F;

            for (CompactModuleGrid.Section compactmodulegrid$section : this.list3) {
                CompactModuleGrid.Slot compactmodulegrid$slot = this.map2.get(compactmodulegrid$section.title());
                if (compactmodulegrid$slot != null) {
                    WindowFrame windowframe = this.priv_jqd(compactmodulegrid$slot, var1, f, var4);
                    if (windowframe.contains(var2, var3)) {
                        for (CompactModuleGrid.Row compactmodulegrid$row : compactmodulegrid$section.rows()) {
                            WindowFrame windowframe1 = priv_dqd(windowframe, windowframe.y() + compactmodulegrid$row.slotY * var4, var4);
                            if (windowframe1.contains(var2, var3)) {
                                WindowFrame windowframe2 = priv_qqd(windowframe1, var4);
                                boolean flagx = var2 >= windowframe2.x() - 2.0F * var4;
                                return new CompactModuleGrid.Hit(
                                    compactmodulegrid$row.module,
                                    priv_rqd(compactmodulegrid$row, windowframe1, var4, compactmodulegrid$row.module == var5).contains(var2, var3),
                                    flagx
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

    private void priv_tqd(Category var1, CompactModuleGrid.Mode_kw var2, boolean var3, boolean var4) {
        ArrayList<CompactModuleGrid.Section> arraylist = new ArrayList<>(this.list3);
        this.list3.clear();
        LinkedHashMap<String, List<CompactModuleGrid.Row>> linkedhashmap = new LinkedHashMap<>();
        LinkedHashMap linkedhashmap1 = new LinkedHashMap();
        if (!var3) {
            for (String s : ModuleIcons.order(var1)) {
                linkedhashmap.put(s, new ArrayList<>());
            }
        }

        for (CompactModuleGrid.Row compactmodulegrid$row1 : this.list2) {
            if (var2 == CompactModuleGrid.Mode_kw.ALL || compactmodulegrid$row1.enabled == (var2 == CompactModuleGrid.Mode_kw.ON)) {
                String s1 = var3 ? compactmodulegrid$row1.module.getCategory().getName() : ModuleIcons.group(compactmodulegrid$row1.module);
                linkedhashmap.computeIfAbsent(s1, var0 -> new ArrayList<>()).add(compactmodulegrid$row1);
                linkedhashmap1.putIfAbsent(
                    s1, var3 ? ModuleIcons.categoryIcon(compactmodulegrid$row1.module.getCategory()) : ModuleIcons.groupIcon(s1, compactmodulegrid$row1.module)
                );
            }
        }

        for (Entry entry : linkedhashmap.entrySet()) {
            if (!((List)entry.getValue()).isEmpty()) {
                this.list3
                    .add(
                        new CompactModuleGrid.Section(
                            (String)entry.getKey(), (String)linkedhashmap1.get(entry.getKey()), (List<CompactModuleGrid.Row>)entry.getValue()
                        )
                    );
            }
        }

        if (!var4) {
            this.map2.clear();
            this.list4.clear();
            this.flag = true;
        }

        HashSet hashset = new HashSet();

        for (CompactModuleGrid.Section compactmodulegrid$section : this.list3) {
            hashset.add(compactmodulegrid$section.title());

            for (CompactModuleGrid.Row compactmodulegrid$row : compactmodulegrid$section.rows()) {
                if (!var4 || !compactmodulegrid$section.title().equals(compactmodulegrid$row.section)) {
                    compactmodulegrid$row.placed = false;
                }

                compactmodulegrid$row.section = compactmodulegrid$section.title();
            }
        }

        if (var4) {
            for (CompactModuleGrid.Section compactmodulegrid$section1 : arraylist) {
                CompactModuleGrid.Slot compactmodulegrid$slot = this.map2.get(compactmodulegrid$section1.title());
                if (!hashset.contains(compactmodulegrid$section1.title()) && compactmodulegrid$slot != null) {
                    this.map2.remove(compactmodulegrid$section1.title());
                    this.list4.add(new CompactModuleGrid.Data_jw(compactmodulegrid$section1, compactmodulegrid$slot));
                }
            }
        }
    }

    private WindowFrame priv_jqd(CompactModuleGrid.Slot var1, WindowFrame var2, float var3, float var4) {
        return new WindowFrame(var2.x() + var1.x * var4, var2.y() - this.floatValue + var1.y * var4, var3 * var4, var1.h * var4);
    }

    private void priv_hqd(
        CompactModuleGrid.Section var1,
        WindowFrame var2,
        WindowFrame var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        Module var9,
        Module var10,
        boolean var11
    ) {
        ScrollBar.panel(var2, 0.0F, 0.0F, var6, var7);
        float f = var2.y() + 22.0F * var6 / 2.0F + 0.5F * var6;
        ScrollBar.accentIcon(var1.icon(), var2.x() + 10.7F * var6, f, 8.6F * var6, -1107296257, 0.55F, var7);
        int i = 0;

        for (CompactModuleGrid.Row compactmodulegrid$row : var1.rows()) {
            if (compactmodulegrid$row.module.isToggled()) {
                i++;
            }
        }

        int k = var1.rows().size();
        String s = i + "/" + k;
        float f3 = FontRegistry.sf_regular.getWidth(s, 7.8F * var6);
        ScrollBar.label(FontRegistry.sf_bold, var1.title(), var2.x() + 19.3F * var6, f, 8.6F * var6, var2.w() - f3 - 30.0F * var6, ScrollBar.tint(-1, var7));
        ScrollBar.right(FontRegistry.sf_regular, s, var2.right() - 7.0F * var6, f, 7.8F * var6, ScrollBar.tint(-1962934273, var7));

        for (int j = 0; j < var1.rows().size(); j++) {
            CompactModuleGrid.Row compactmodulegrid$row1 = var1.rows().get(j);
            float f1 = var2.y() + (var11 ? compactmodulegrid$row1.slotY : 22.0F + 19.5F * (float)j) * var6;
            float f2 = var11 ? compactmodulegrid$row1.slotAlpha : 1.0F;
            if (f1 < var3.bottom() && f1 + 19.5F * var6 > var3.y() && f2 > 0.004F) {
                this.priv_kqd(
                    compactmodulegrid$row1,
                    priv_dqd(var2, f1, var6),
                    var4,
                    var5,
                    var6,
                    var7 * f2,
                    var8,
                    compactmodulegrid$row1.module == var9,
                    compactmodulegrid$row1.module == var10
                );
            }
        }
    }

    private float priv_cqd(CompactModuleGrid.Section var1) {
        return 22.0F + 19.5F * (float)var1.rows().size() + 2.5F;
    }

    private void priv_bqd(Category var1, String var2) {
        this.list2.clear();
        if (var2.isEmpty()) {
            for (CompactModuleGrid.Row compactmodulegrid$row1 : this.list) {
                if (compactmodulegrid$row1.module.getCategory() == var1) {
                    this.list2.add(compactmodulegrid$row1);
                }
            }
        } else {
            for (CompactModuleGrid.Row compactmodulegrid$row : this.list) {
                int i = compactmodulegrid$row.searchRank(var2);
                if (i == 0) {
                    this.list2.clear();
                    this.list2.add(compactmodulegrid$row);
                    return;
                }

                if (i != Integer.MAX_VALUE) {
                    this.list2.add(compactmodulegrid$row);
                }
            }

            this.list2.sort(Comparator.comparingInt(var1x -> var1x.searchRank(var2)));
        }
    }

    private static WindowFrame priv_dqd(WindowFrame var0, float var1, float var2) {
        return new WindowFrame(var0.x() + 2.5F * var2, var1, var0.w() - 5.0F * var2, 19.5F * var2);
    }

    private void priv_kqd(CompactModuleGrid.Row var1, WindowFrame var2, float var3, float var4, float var5, float var6, float var7, boolean var8, boolean var9) {
        var1.hover = var1.hover + ((var2.contains(var3, var4) ? 1.0F : 0.0F) - var1.hover) * var7;
        if (var1.shownState != var1.module.isToggled()) {
            var1.shownState = var1.module.isToggled();
            var1.flash = 1.0F;
        }

        var1.flash = Math.max(0.0F, var1.flash - var7 * 0.5F);
        float f = Math.max(var8 ? 1.0F : 0.0F, var1.hover * 0.8F);
        if (f > 0.02F || var1.flash > 0.01F) {
            int i = var8 ? 402653183 : 184549375;
            Draw.roundedWidget(
                var2.x(),
                var2.y() + 0.8F * var5,
                var2.w(),
                var2.h() - 1.6F * var5,
                3.5F * var5,
                ScrollBar.tint(i, var6 * Math.min(1.0F, f + 0.8F * var1.flash)),
                0
            );
        }

        WindowFrame windowframe1 = priv_qqd(var2, var5);
        ScrollBar.toggle(
            windowframe1.x(),
            windowframe1.y(),
            windowframe1.w(),
            windowframe1.h(),
            var1.progress.setOwner(var1.module.isToggled() ? 1.0 : 0.0).getFloat(),
            var1.hover,
            var5,
            var6
        );
        String s = var1.keyLabel();
        WindowFrame windowframe = priv_rqd(var1, var2, var5, var9);
        float f1 = !var9 && s.isEmpty() ? var1.hover : 1.0F;
        if (f1 > 0.02F) {
            ScrollBar.keycap(
                var1,
                windowframe.x(),
                windowframe.y(),
                windowframe.w(),
                windowframe.h(),
                s,
                windowframe.contains(var3, var4) ? 1.0F : 0.0F,
                var9,
                var5,
                var6 * f1
            );
        }

        boolean flagx = var1.module.isToggled();
        float f2 = (f1 > 0.02F ? windowframe.x() : windowframe1.x()) - 4.0F * var5;
        ScrollBar.label(
            FontRegistry.sf_medium,
            var1.module.getBigName(),
            var2.x() + 4.2F * var5,
            var2.cy(),
            8.6F * var5,
            f2 - var2.x() - 4.2F * var5,
            ScrollBar.tint(flagx ? -1 : ScrollBar.mix(-1962934273, -1107296257, var8 ? 1.0F : 0.15F + 0.85F * var1.hover), var6)
        );
    }

    private static WindowFrame priv_rqd(CompactModuleGrid.Row var0, WindowFrame var1, float var2, boolean var3) {
        float f = ScrollBar.keycapWidth(var3 ? "..." : var0.keyLabel(), var2);
        return new WindowFrame(priv_qqd(var1, var2).x() - f - 5.3F * var2, var1.cy() - 5.35F * var2, f, 10.7F * var2);
    }

    private static WindowFrame priv_qqd(WindowFrame var0, float var1) {
        return new WindowFrame(var0.right() - 20.5F * var1, var0.cy() - 4.75F * var1, 16.5F * var1, 9.5F * var1);
    }

    public void render(WindowFrame var1, WindowFrame var2, float var3, float var4, float var5, float var6, float var7, Module var8, Module var9) {
        long i = System.nanoTime();
        float f = this.longValue2 == 0L ? 0.0F : Math.min(0.1F, (float)(i - this.longValue2) / 1.0E9F);
        this.longValue2 = i;
        float f1 = 1.0F - (float)Math.exp((double)(-16.0F * f));
        float f2 = 1.0F - (float)Math.exp((double)(-20.0F * f));
        float f3 = (var2.w() / var5 - 7.0F) / 2.0F;
        float f4 = 0.0F;
        float f5 = 0.0F;

        for (CompactModuleGrid.Section compactmodulegrid$section : this.list3) {
            boolean flagx = f4 <= f5;
            float f6 = flagx ? f4 : f5;
            float f7 = this.priv_cqd(compactmodulegrid$section);
            CompactModuleGrid.Slot compactmodulegrid$slot = this.map2.get(compactmodulegrid$section.title());
            if (compactmodulegrid$slot == null) {
                compactmodulegrid$slot = new CompactModuleGrid.Slot();
                compactmodulegrid$slot.x = flagx ? 0.0F : f3 + 7.0F;
                compactmodulegrid$slot.y = this.flag ? f6 : f6 + 6.0F;
                compactmodulegrid$slot.h = f7;
                compactmodulegrid$slot.alpha = this.flag ? 1.0F : 0.0F;
                this.map2.put(compactmodulegrid$section.title(), compactmodulegrid$slot);
            }

            compactmodulegrid$slot.x = compactmodulegrid$slot.x + ((flagx ? 0.0F : f3 + 7.0F) - compactmodulegrid$slot.x) * f1;
            compactmodulegrid$slot.y = compactmodulegrid$slot.y + (f6 - compactmodulegrid$slot.y) * f1;
            compactmodulegrid$slot.h = compactmodulegrid$slot.h + (f7 - compactmodulegrid$slot.h) * f1;
            compactmodulegrid$slot.alpha = compactmodulegrid$slot.alpha + (1.0F - compactmodulegrid$slot.alpha) * f2;

            for (int j = 0; j < compactmodulegrid$section.rows().size(); j++) {
                CompactModuleGrid.Row compactmodulegrid$row = compactmodulegrid$section.rows().get(j);
                float f8 = 22.0F + 19.5F * (float)j;
                if (!compactmodulegrid$row.placed) {
                    compactmodulegrid$row.placed = true;
                    compactmodulegrid$row.slotY = this.flag ? f8 : f8 + 6.0F;
                    compactmodulegrid$row.slotAlpha = this.flag ? 1.0F : 0.0F;
                }

                compactmodulegrid$row.slotY = compactmodulegrid$row.slotY + (f8 - compactmodulegrid$row.slotY) * f1;
                compactmodulegrid$row.slotAlpha = compactmodulegrid$row.slotAlpha + (1.0F - compactmodulegrid$row.slotAlpha) * f2;
            }

            if (flagx) {
                f4 += f7 + 7.0F;
            } else {
                f5 += f7 + 7.0F;
            }
        }

        this.flag = false;
        this.list4.removeIf(var1x -> {
            CompactModuleGrid.Slot compactmodulegrid$slot2 = var1x.slot();
            return (compactmodulegrid$slot2.alpha = compactmodulegrid$slot2.alpha - var1x.slot().alpha * f2) < 0.01F;
        });
        float f10 = Math.max(0.0F, (Math.max(f4, f5) - 7.0F) * var5);
        this.floatValue3 = Math.max(0.0F, f10 - var2.h());
        this.floatValue2 = Math.min(this.floatValue2, this.floatValue3);
        this.floatValue = Math.min(this.floatValue3, this.floatValue + (this.floatValue2 - this.floatValue) * ScrollBar.glide(var7));
        if (Math.abs(this.floatValue - this.floatValue2) < 0.1F * var5) {
            this.floatValue = this.floatValue2;
        }

        if (this.list3.isEmpty() && this.list4.isEmpty()) {
            ScrollBar.center(FontRegistry.sf_medium, "No modules found", var2.cx(), var2.cy(), 8.4F * var5, ScrollBar.tint(-1962934273, var6));
        } else {
            RenderStateGuard.enable(var2.x() - var5, var2.y(), var2.w() + 2.0F * var5, var2.h());
            if (!var2.contains(var3, var4)) {
                var3 = Float.NEGATIVE_INFINITY;
            }

            for (CompactModuleGrid.Data_jw compactmodulegrid$data_jw : this.list4) {
                WindowFrame windowframe = this.priv_jqd(compactmodulegrid$data_jw.slot(), var2, f3, var5);
                if (windowframe.bottom() > var2.y() && windowframe.y() < var2.bottom()) {
                    this.priv_hqd(
                        compactmodulegrid$data_jw.section(),
                        windowframe,
                        var2,
                        Float.NEGATIVE_INFINITY,
                        var4,
                        var5,
                        var6 * compactmodulegrid$data_jw.slot().alpha,
                        var7,
                        var8,
                        var9,
                        false
                    );
                }
            }

            float f11 = (float)(i - this.longValue) / 1000000.0F;
            int k = 0;

            for (CompactModuleGrid.Section compactmodulegrid$section1 : this.list3) {
                CompactModuleGrid.Slot compactmodulegrid$slot1 = this.map2.get(compactmodulegrid$section1.title());
                float f13 = Math.clamp((f11 - (float)(k++) * 40.0F) / 260.0F, 0.0F, 1.0F);
                float f14 = 1.0F - (1.0F - f13) * (1.0F - f13) * (1.0F - f13);
                WindowFrame windowframe1 = this.priv_jqd(compactmodulegrid$slot1, var2, f3, var5);
                windowframe1 = new WindowFrame(windowframe1.x(), windowframe1.y() + (1.0F - f14) * 8.0F * var5, windowframe1.w(), windowframe1.h());
                float f9 = var6 * f14 * compactmodulegrid$slot1.alpha;
                if (f9 > 0.004F && windowframe1.bottom() > var2.y() && windowframe1.y() < var2.bottom()) {
                    this.priv_hqd(compactmodulegrid$section1, windowframe1, var2, var3, var4, var5, f9, var7, var8, var9, true);
                }
            }

            RenderStateGuard.disable();
            float f12 = Math.min(1.0F, (this.floatValue3 - this.floatValue) / (20.0F * var5));
            if (f12 > 0.01F) {
                ScrollBar.fadeOut(new WindowFrame(var2.x() - var5, var2.bottom() - 30.0F * var5, var2.w() + 2.0F * var5, 30.0F * var5), var1, var6 * f12);
            }

            ScrollBar.scrollbar(var2, f10, this.floatValue, this.floatValue3, var5, var6);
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

        private Mode_kw(String var3) {
            this.label = var3;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Row {
        public final Module module;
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

        public Row(Module var1) {
            this.module = var1;
            this.name = var1.getName().toLowerCase(Locale.ROOT);
            this.displayName = var1.getBigName().toLowerCase(Locale.ROOT);
            this.enabled = var1.isToggled();
            this.shownState = this.enabled;
            this.progress = ScrollBar.switchSpring(this.enabled);
        }

        public int searchRank(String var1) {
            if (this.name.equals(var1) || this.displayName.equals(var1)) {
                return 0;
            } else if (!this.name.startsWith(var1) && !this.displayName.startsWith(var1)) {
                return !this.name.contains(var1) && !this.displayName.contains(var1) ? Integer.MAX_VALUE : 2;
            } else {
                return 1;
            }
        }

        public String keyLabel() {
            if (this.key != this.module.getKey()) {
                this.key = this.module.getKey();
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

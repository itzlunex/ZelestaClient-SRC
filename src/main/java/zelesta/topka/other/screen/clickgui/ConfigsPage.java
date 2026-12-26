package zelesta.topka.other.screen.clickgui;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import zelesta.engine.Client;
import zelesta.topka.other.config.ConfigManager;
import zelesta.topka.other.config.ConfigStorage;
import zelesta.topka.other.screen.InputOverlay;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ConfigsPage extends FramePage {
    private static final Pattern PATTERN = Pattern.compile("[\\p{L}\\p{N} _-]{1,40}");
    private static final ConfigManager.Part[] PARTS = ConfigManager.Part.values();
    private final FramePage.Inner_ez innerEz = new FramePage.Inner_ez(40);
    private final Map<String, Long> map = new HashMap<>();
    private final EnumSet<ConfigManager.Part> enumSet = EnumSet.allOf(ConfigManager.Part.class);
    private List<String> entries = List.of();
    private long longValue;
    private String text;
    private String loaded;
    private String text2;
    private ConfigManager.Summary summary;
    private long longValue2 = -1L;

    public void load(String var1) {
        if (!priv_eqe().load(var1, EnumSet.copyOf(this.enumSet))) {
            this.setStatus("Could not load.", true);
        } else {
            priv_eqe().autoSave();
            ConfigStorage.save();
            ClickGuiWindow.get().onConfigLoaded();
            this.loaded = var1;
            this.text2 = null;
            this.setStatus("Config loaded.", false);
        }
    }

    public int count() {
        long i = System.currentTimeMillis();
        if (i >= this.longValue) {
            this.priv_iqe();
        }

        return this.entries.size();
    }

    public List<String> entries() {
        return this.entries;
    }

    public String loaded() {
        return this.loaded;
    }

    @Override
    public String icon() {
        return "#5";
    }

    public String age(String var1) {
        long i = this.map.getOrDefault(var1, 0L);
        if (i <= 0L) {
            return "-";
        } else {
            long j = Math.max(0L, (System.currentTimeMillis() - i) / 1000L);
            if (j < 60L) {
                return "Just now";
            } else if (j < 3600L) {
                long k = j / 60L;
                return k + " min ago";
            } else if (j < 86400L) {
                long l = j / 3600L;
                return l + " h ago";
            } else {
                long i1 = j / 86400L;
                return i1 + " d ago";
            }
        }
    }

    @Override
    public String title() {
        return "Configs";
    }

    @Override
    public void opened() {
        super.opened();
        this.innerEz.set("");
        this.priv_iqe();
    }

    @Override
    public void draw() {
        if (System.currentTimeMillis() >= this.longValue) {
            this.priv_iqe();
        }

        this.priv_vqe();
        ArrayList arraylist = new ArrayList();
        ArrayList arraylist1 = new ArrayList();

        for (String s : this.entries) {
            (priv_eqe().isProtected(s) ? arraylist : arraylist1).add(s);
        }

        float f = this.beginMain();
        FramePage.Inner_ge framepage$inner_ge = new FramePage.Inner_ge(this, this.main, f);
        this.priv_oqe(framepage$inner_ge.next(this.groupHeight(Math.max(1, arraylist.size()))), "#14", "Built-in", arraylist);
        this.priv_oqe(framepage$inner_ge.next(this.groupHeight(arraylist1.isEmpty() ? 3 : arraylist1.size())), "#5", "Your configs", arraylist1);
        this.endMain(framepage$inner_ge.height());
        this.priv_gqe();
    }

    private void priv_iqe() {
        this.longValue = System.currentTimeMillis() + 2500L;
        this.entries = priv_eqe().listConfigs();
        this.map.clear();

        for (String s : this.entries) {
            try {
                this.map.put(s, Files.getLastModifiedTime(priv_eqe().configFile(s)).toMillis());
            } catch (IOException var6) {
                PrintStream printstream = System.err;
                String s1 = String.valueOf(var6);
                printstream.println("[zelesta] Could not read config time " + s + ": " + s1);
                this.map.put(s, 0L);
            }
        }

        if (this.text == null || !this.entries.contains(this.text)) {
            this.text = this.loaded != null && this.entries.contains(this.loaded) ? this.loaded : (this.entries.isEmpty() ? null : this.entries.getFirst());
        }

        this.text2 = null;
    }

    private void priv_uqe() {
        if (this.text != null && !this.text.equals(this.text2)) {
            this.text2 = this.text;
            this.summary = priv_eqe().summary(this.text);

            try {
                this.longValue2 = Files.size(priv_eqe().configFile(this.text));
            } catch (IOException var6) {
                PrintStream printstream = System.err;
                String s2 = this.text;
                String s1 = String.valueOf(var6);
                printstream.println("[zelesta] Could not read config size " + s2 + ": " + s1);
                this.longValue2 = -1L;
            }
        }
    }

    private void priv_vqe() {
        float f = 15.0F * this.s;
        WindowFrame windowframe = new WindowFrame(this.head.right() - f, this.head.cy() - f / 2.0F, f, f);
        WindowFrame windowframe1 = new WindowFrame(windowframe.x() - 4.0F * this.s - f, windowframe.y(), f, f);
        WindowFrame windowframe2 = new WindowFrame(windowframe1.x() - 4.0F * this.s - 104.0F * this.s, windowframe.y(), 104.0F * this.s, f);
        this.field(windowframe2, this.innerEz, "New config name", "#36", this::priv_wqe);
        this.iconButton("create", windowframe1, "#35", this::priv_wqe);
        this.iconButton("folder", windowframe, "#40", () -> Util.getOperatingSystem().open(priv_eqe().getConfigDir()));
        this.showStatus(new WindowFrame(this.side.x() + 10.0F * this.s, this.side.bottom() - 49.0F * this.s, this.side.w() - 20.0F * this.s, 12.0F * this.s));
    }

    private static ConfigManager priv_eqe() {
        return Client.get().configManager();
    }

    private void priv_wqe() {
        String s = this.innerEz.text.strip();
        if (!PATTERN.matcher(s).matches()) {
            this.setStatus("Letters, digits, - or _ only.", true);
        } else {
            this.priv_iqe();
            if (!priv_eqe().isProtected(s) && !this.entries.stream().anyMatch(s::equalsIgnoreCase)) {
                this.priv_lqe(s, true);
            } else {
                this.setStatus("Name already used.", true);
            }
        }
    }

    private void priv_oqe(WindowFrame var1, String var2, String var3, List<String> var4) {
        WindowFrame windowframe = this.openGroup(var1, var2, var3, Integer.toString(var4.size()));
        if (var4.isEmpty()) {
            this.emptyCard(windowframe, "#35", "No saved configs", "Name one above and save.");
        }

        for (int i = 0; i < var4.size(); i++) {
            String s = var4.get(i);
            WindowFrame windowframe1 = this.groupRow(windowframe, i);
            boolean flag = s.equals(this.loaded);
            this.rowFill(s, windowframe1, s.equals(this.text));
            WindowFrame windowframe2 = new WindowFrame(windowframe1.x() + 3.5F * this.s, windowframe1.cy() - 6.0F * this.s, 12.0F * this.s, 12.0F * this.s);
            ScrollBar.card(windowframe2, flag ? -15583194 : 285212671, flag ? 1079692166 : 352321535, this.s, this.a);
            Unnamed_Dcx.draw(flag ? "#52" : "#15", windowframe2.cx(), windowframe2.cy(), 7.0F * this.s, ScrollBar.tint(flag ? -10826874 : -1962934273, this.a));
            String s1 = flag ? "Active" : this.age(s);
            float f = FontRegistry.sf_regular.getWidth(s1, 7.8F * this.s);
            ScrollBar.label(
                FontRegistry.sf_regular,
                s,
                windowframe2.right() + 5.5F * this.s,
                windowframe1.cy(),
                8.6F * this.s,
                windowframe1.right() - f - windowframe2.right() - 14.0F * this.s,
                ScrollBar.tint(!flag && !s.equals(this.text) ? -1107296257 : -1, this.a)
            );
            ScrollBar.right(
                FontRegistry.sf_regular,
                s1,
                windowframe1.right() - 5.0F * this.s,
                windowframe1.cy(),
                7.8F * this.s,
                ScrollBar.tint(flag ? -10826874 : -1962934273, this.a)
            );
            this.action(windowframe1, () -> {
                if (!s.equals(this.text)) {
                    this.text = s;
                    UiSoundPlayer.button();
                }
            });
        }

        this.closeGroup();
    }

    private static String priv_fqe(ConfigManager.Part var0) {
        return switch (var0) {
            case MODULES -> "Module options";
            case KEYBINDS -> "Keybinds";
            case HUD -> "HUD layout";
            case THEME -> "Theme";
            case COSMETICS -> "Cosmetics";
        };
    }

    private void priv_gqe() {
        if (this.text == null) {
            Unnamed_Dcx.draw("#5", this.side.cx(), this.side.cy() - 9.0F * this.s, 12.0F * this.s, ScrollBar.tint(-1962934273, this.a));
            ScrollBar.center(
                FontRegistry.sf_medium,
                "No config selected",
                this.side.cx(),
                this.side.cy() + 7.0F * this.s,
                8.4F * this.s,
                ScrollBar.tint(-1962934273, this.a)
            );
        } else {
            this.priv_uqe();
            String s = this.text;
            boolean flag = priv_eqe().isProtected(s);
            boolean flag1 = s.equals(this.loaded);
            WindowFrame windowframe = new WindowFrame(this.side.right() - 25.0F * this.s, this.side.y() + 10.0F * this.s, 15.0F * this.s, 15.0F * this.s);
            float f = this.side.x() + 10.0F * this.s;
            float f1 = this.side.w() - 20.0F * this.s;
            ScrollBar.label(
                FontRegistry.sf_bold,
                s,
                f,
                this.side.y() + 13.0F * this.s,
                9.0F * this.s,
                flag ? f1 : windowframe.x() - f - 4.0F * this.s,
                ScrollBar.tint(-1, this.a)
            );
            ScrollBar.label(
                FontRegistry.sf_regular,
                flag1 ? "Active config" : (flag ? "Built-in config" : "Saved config"),
                f,
                this.side.y() + 24.0F * this.s,
                7.8F * this.s,
                f1 - 18.0F * this.s,
                ScrollBar.tint(flag1 ? -10826874 : -1962934273, this.a)
            );
            if (!flag) {
                this.iconButton("delete", windowframe, "#34", () -> InputOverlay.show("Delete config", "Delete " + s + " for good?", () -> this.priv_mqe(s)));
            }

            WindowFrame windowframe1 = new WindowFrame(f, this.side.y() + 38.0F * this.s, f1, 57.0F * this.s);
            ScrollBar.card(windowframe1, 1241513984, 352321535, this.s, this.a);
            WindowFrame windowframe2 = new WindowFrame(
                windowframe1.x() + 7.0F * this.s, windowframe1.y() + 3.0F * this.s, windowframe1.w() - 14.0F * this.s, 17.0F * this.s
            );
            this.infoRow("Last saved", this.age(s), windowframe2);
            String s1;
            if (this.summary == null) {
                s1 = "-";
            } else {
                int j = this.summary.total();
                int i = this.summary.enabled();
                s1 = i + " of " + j;
            }

            this.infoRow("Enabled modules", s1, new WindowFrame(windowframe2.x(), windowframe2.y() + 17.0F * this.s, windowframe2.w(), windowframe2.h()));
            this.infoRow(
                "File size",
                this.longValue2 < 0L ? "-" : priv_pqe(this.longValue2),
                new WindowFrame(windowframe2.x(), windowframe2.y() + 34.0F * this.s, windowframe2.w(), windowframe2.h())
            );
            float f2 = windowframe1.bottom() + 12.0F * this.s;
            this.sectionLabel("LOAD WITH", f, f2, f1);
            f2 += 5.0F * this.s;

            for (ConfigManager.Part configmanager$part : PARTS) {
                WindowFrame windowframe3 = new WindowFrame(f - 4.0F * this.s, f2, f1 + 8.0F * this.s, 19.5F * this.s);
                this.toggleRow(windowframe3, priv_fqe(configmanager$part), this.enumSet.contains(configmanager$part), () -> {
                    if (!this.enumSet.remove(configmanager$part)) {
                        this.enumSet.add(configmanager$part);
                    }
                });
                f2 += 19.5F * this.s;
            }

            this.footerLine();
            this.button(
                "load", this.footer(0, 2), "#52", flag1 ? "Reload" : "Load", FramePage.Mode_er.PRIMARY, this.enumSet.isEmpty() ? null : () -> this.load(s)
            );
            this.button(
                "save",
                this.footer(1, 2),
                "#35",
                "Save changes",
                FramePage.Mode_er.NORMAL,
                flag ? null : () -> InputOverlay.show("Save changes", "Write the current setup into " + s + "?", () -> this.priv_lqe(s, false))
            );
        }
    }

    private static String priv_pqe(long var0) {
        return var0 < 1024L ? var0 + " B" : String.format(Locale.ROOT, "%.1f KB", (double)var0 / 1024.0);
    }

    private void priv_mqe(String var1) {
        try {
            Files.deleteIfExists(priv_eqe().configFile(var1));
            if (var1.equals(this.loaded)) {
                this.loaded = null;
            }

            this.text = null;
            this.priv_iqe();
            this.setStatus("Config deleted.", false);
        } catch (IOException var5) {
            PrintStream printstream = System.err;
            String s = String.valueOf(var5);
            printstream.println("[zelesta] Could not delete config " + var1 + ": " + s);
            this.setStatus("Could not delete.", true);
        }
    }

    private void priv_lqe(String var1, boolean var2) {
        if (!priv_eqe().saveChecked(var1)) {
            this.setStatus("Could not save.", true);
        } else {
            ConfigStorage.save();
            this.text = var1;
            this.loaded = var1;
            if (var2) {
                this.innerEz.set("");
            }

            this.priv_iqe();
            this.setStatus(var2 ? "Config saved." : "Changes saved.", false);
        }
    }
}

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

    public void load(String loaded) {
        if (!manager().load(loaded, EnumSet.copyOf(this.enumSet))) {
            this.setStatus("Could not load.", true);
        } else {
            manager().autoSave();
            ConfigStorage.save();
            ClickGuiWindow.get().onConfigLoaded();
            this.loaded = loaded;
            this.text2 = null;
            this.setStatus("Config loaded.", false);
        }
    }

    public int count() {
        long now = System.currentTimeMillis();
        if (now >= this.longValue) {
            this.refresh();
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

    public String age(String text) {
        long orDefault = this.map.getOrDefault(text, 0L);
        if (orDefault <= 0L) {
            return "-";
        } else {
            long j = Math.max(0L, (System.currentTimeMillis() - orDefault) / 1000L);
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
        this.refresh();
    }

    @Override
    public void draw() {
        if (System.currentTimeMillis() >= this.longValue) {
            this.refresh();
        }

        this.drawCreateField();
        ArrayList list = new ArrayList();
        ArrayList list2 = new ArrayList();

        for (String text : this.entries) {
            (manager().isProtected(text) ? list : list2).add(text);
        }

        float beginMain = this.beginMain();
        FramePage.Inner_ge inner = new FramePage.Inner_ge(this, this.main, beginMain);
        this.drawListGroup(inner.next(this.groupHeight(Math.max(1, list.size()))), "#14", "Built-in", list);
        this.drawListGroup(inner.next(this.groupHeight(list2.isEmpty() ? 3 : list2.size())), "#5", "Your configs", list2);
        this.endMain(inner.height());
        this.drawDetails();
    }

    private void refresh() {
        this.longValue = System.currentTimeMillis() + 2500L;
        this.entries = manager().listConfigs();
        this.map.clear();

        for (String text : this.entries) {
            try {
                this.map.put(text, Files.getLastModifiedTime(manager().configFile(text)).toMillis());
            } catch (IOException ioException) {
                PrintStream err = System.err;
                String s1 = String.valueOf(ioException);
                err.println("[zelesta] Could not read config time " + text + ": " + s1);
                this.map.put(text, 0L);
            }
        }

        if (this.text == null || !this.entries.contains(this.text)) {
            this.text = this.loaded != null && this.entries.contains(this.loaded) ? this.loaded : (this.entries.isEmpty() ? null : this.entries.getFirst());
        }

        this.text2 = null;
    }

    private void updateSummary() {
        if (this.text != null && !this.text.equals(this.text2)) {
            this.text2 = this.text;
            this.summary = manager().summary(this.text);

            try {
                this.longValue2 = Files.size(manager().configFile(this.text));
            } catch (IOException ioException) {
                PrintStream err = System.err;
                String text = this.text;
                String s1 = String.valueOf(ioException);
                err.println("[zelesta] Could not read config size " + text + ": " + s1);
                this.longValue2 = -1L;
            }
        }
    }

    private void drawCreateField() {
        float h = 15.0F * this.s;
        WindowFrame frame = new WindowFrame(this.head.right() - h, this.head.cy() - h / 2.0F, h, h);
        WindowFrame frame2 = new WindowFrame(frame.x() - 4.0F * this.s - h, frame.y(), h, h);
        WindowFrame frame3 = new WindowFrame(frame2.x() - 4.0F * this.s - 104.0F * this.s, frame.y(), 104.0F * this.s, h);
        this.field(frame3, this.innerEz, "New config name", "#36", this::createConfig);
        this.iconButton("create", frame2, "#35", this::createConfig);
        this.iconButton("folder", frame, "#40", () -> Util.getOperatingSystem().open(manager().getConfigDir()));
        this.showStatus(new WindowFrame(this.side.x() + 10.0F * this.s, this.side.bottom() - 49.0F * this.s, this.side.w() - 20.0F * this.s, 12.0F * this.s));
    }

    private static ConfigManager manager() {
        return Client.get().configManager();
    }

    private void createConfig() {
        String text = this.innerEz.text.strip();
        if (!PATTERN.matcher(text).matches()) {
            this.setStatus("Letters, digits, - or _ only.", true);
        } else {
            this.refresh();
            if (!manager().isProtected(text) && !this.entries.stream().anyMatch(text::equalsIgnoreCase)) {
                this.saveConfig(text, true);
            } else {
                this.setStatus("Name already used.", true);
            }
        }
    }

    private void drawListGroup(WindowFrame windowFrame, String icon, String text, List<String> list) {
        WindowFrame windowFrame2 = this.openGroup(windowFrame, icon, text, Integer.toString(list.size()));
        if (list.isEmpty()) {
            this.emptyCard(windowFrame2, "#35", "No saved configs", "Name one above and save.");
        }

        for (int i = 0; i < list.size(); i++) {
            String text2 = list.get(i);
            WindowFrame frame = this.groupRow(windowFrame2, i);
            boolean flag = text2.equals(this.loaded);
            this.rowFill(text2, frame, text2.equals(this.text));
            WindowFrame frame2 = new WindowFrame(frame.x() + 3.5F * this.s, frame.cy() - 6.0F * this.s, 12.0F * this.s, 12.0F * this.s);
            ScrollBar.card(frame2, flag ? -15583194 : 285212671, flag ? 1079692166 : 352321535, this.s, this.a);
            Unnamed_Dcx.draw(flag ? "#52" : "#15", frame2.cx(), frame2.cy(), 7.0F * this.s, ScrollBar.tint(flag ? -10826874 : -1962934273, this.a));
            String text3 = flag ? "Active" : this.age(text2);
            float width = FontRegistry.sf_regular.getWidth(text3, 7.8F * this.s);
            ScrollBar.label(
                FontRegistry.sf_regular,
                text2,
                frame2.right() + 5.5F * this.s,
                frame.cy(),
                8.6F * this.s,
                frame.right() - width - frame2.right() - 14.0F * this.s,
                ScrollBar.tint(!flag && !text2.equals(this.text) ? -1107296257 : -1, this.a)
            );
            ScrollBar.right(
                FontRegistry.sf_regular,
                text3,
                frame.right() - 5.0F * this.s,
                frame.cy(),
                7.8F * this.s,
                ScrollBar.tint(flag ? -10826874 : -1962934273, this.a)
            );
            this.action(frame, () -> {
                if (!text2.equals(this.text)) {
                    this.text = text2;
                    UiSoundPlayer.button();
                }
            });
        }

        this.closeGroup();
    }

    private static String partLabel(ConfigManager.Part part) {
        return switch (part) {
            case MODULES -> "Module options";
            case KEYBINDS -> "Keybinds";
            case HUD -> "HUD layout";
            case THEME -> "Theme";
            case COSMETICS -> "Cosmetics";
        };
    }

    private void drawDetails() {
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
            this.updateSummary();
            String text = this.text;
            boolean isProtected = manager().isProtected(text);
            boolean flag1 = text.equals(this.loaded);
            WindowFrame frame = new WindowFrame(this.side.right() - 25.0F * this.s, this.side.y() + 10.0F * this.s, 15.0F * this.s, 15.0F * this.s);
            float x = this.side.x() + 10.0F * this.s;
            float w = this.side.w() - 20.0F * this.s;
            ScrollBar.label(
                FontRegistry.sf_bold,
                text,
                x,
                this.side.y() + 13.0F * this.s,
                9.0F * this.s,
                isProtected ? w : frame.x() - x - 4.0F * this.s,
                ScrollBar.tint(-1, this.a)
            );
            ScrollBar.label(
                FontRegistry.sf_regular,
                flag1 ? "Active config" : (isProtected ? "Built-in config" : "Saved config"),
                x,
                this.side.y() + 24.0F * this.s,
                7.8F * this.s,
                w - 18.0F * this.s,
                ScrollBar.tint(flag1 ? -10826874 : -1962934273, this.a)
            );
            if (!isProtected) {
                this.iconButton("delete", frame, "#34", () -> InputOverlay.show("Delete config", "Delete " + text + " for good?", () -> this.deleteConfig(text)));
            }

            WindowFrame frame2 = new WindowFrame(x, this.side.y() + 38.0F * this.s, w, 57.0F * this.s);
            ScrollBar.card(frame2, 1241513984, 352321535, this.s, this.a);
            WindowFrame windowFrame = new WindowFrame(
                frame2.x() + 7.0F * this.s, frame2.y() + 3.0F * this.s, frame2.w() - 14.0F * this.s, 17.0F * this.s
            );
            this.infoRow("Last saved", this.age(text), windowFrame);
            String text2;
            if (this.summary == null) {
                text2 = "-";
            } else {
                int j = this.summary.total();
                int i = this.summary.enabled();
                text2 = i + " of " + j;
            }

            this.infoRow("Enabled modules", text2, new WindowFrame(windowFrame.x(), windowFrame.y() + 17.0F * this.s, windowFrame.w(), windowFrame.h()));
            this.infoRow(
                "File size",
                this.longValue2 < 0L ? "-" : formatSize(this.longValue2),
                new WindowFrame(windowFrame.x(), windowFrame.y() + 34.0F * this.s, windowFrame.w(), windowFrame.h())
            );
            float y = frame2.bottom() + 12.0F * this.s;
            this.sectionLabel("LOAD WITH", x, y, w);
            y += 5.0F * this.s;

            for (ConfigManager.Part part : PARTS) {
                WindowFrame frame3 = new WindowFrame(x - 4.0F * this.s, y, w + 8.0F * this.s, 19.5F * this.s);
                this.toggleRow(frame3, partLabel(part), this.enumSet.contains(part), () -> {
                    if (!this.enumSet.remove(part)) {
                        this.enumSet.add(part);
                    }
                });
                y += 19.5F * this.s;
            }

            this.footerLine();
            this.button(
                "load", this.footer(0, 2), "#52", flag1 ? "Reload" : "Load", FramePage.Mode_er.PRIMARY, this.enumSet.isEmpty() ? null : () -> this.load(text)
            );
            this.button(
                "save",
                this.footer(1, 2),
                "#35",
                "Save changes",
                FramePage.Mode_er.NORMAL,
                isProtected ? null : () -> InputOverlay.show("Save changes", "Write the current setup into " + text + "?", () -> this.saveConfig(text, false))
            );
        }
    }

    private static String formatSize(long var0) {
        return var0 < 1024L ? var0 + " B" : String.format(Locale.ROOT, "%.1f KB", (double)var0 / 1024.0);
    }

    private void deleteConfig(String text) {
        try {
            Files.deleteIfExists(manager().configFile(text));
            if (text.equals(this.loaded)) {
                this.loaded = null;
            }

            this.text = null;
            this.refresh();
            this.setStatus("Config deleted.", false);
        } catch (IOException ioException) {
            PrintStream err = System.err;
            String s = String.valueOf(ioException);
            err.println("[zelesta] Could not delete config " + text + ": " + s);
            this.setStatus("Could not delete.", true);
        }
    }

    private void saveConfig(String text, boolean var2) {
        if (!manager().saveChecked(text)) {
            this.setStatus("Could not save.", true);
        } else {
            ConfigStorage.save();
            this.text = text;
            this.loaded = text;
            if (var2) {
                this.innerEz.set("");
            }

            this.refresh();
            this.setStatus(var2 ? "Config saved." : "Changes saved.", false);
        }
    }
}

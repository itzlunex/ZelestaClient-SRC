package zelesta.topka.other.screen.clickgui;

import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.MinecraftClient;
import zelesta.engine.Client;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.impl.render.EntityEsp;
import zelesta.topka.other.config.ConfigManager;
import zelesta.topka.other.screen.InputOverlay;
import zelesta.topka.other.screen.clickgui.rows.BindRow;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ModulesPage extends FramePage {
    private static final CompactModuleGrid.Mode_kw[] MODE_KWS = CompactModuleGrid.Mode_kw.values();
    private static final List<String> LIST_4 = Arrays.stream(MODE_KWS).map(mode -> mode.label).toList();
    private final CompactModuleGrid grid = new CompactModuleGrid();
    private final ModuleSettingsPanel moduleSettingsPanel = new ModuleSettingsPanel();
    private final Spring spring3 = ScrollBar.switchSpring(false);
    private Category category = Category.RENDER;
    private CompactModuleGrid.Mode_kw all = CompactModuleGrid.Mode_kw.ALL;
    private String text = "";
    private boolean flag5;
    private Module module2;
    private float floatValue13 = 1.0F;

    public void scope(Category category, String text) {
        if (!text.equals(this.text)) {
            this.flag5 = true;
        }

        this.category = category;
        this.text = text;
    }

    public boolean binding() {
        return this.module2 != null;
    }

    public Category category() {
        return this.category;
    }

    public void activateSearchResult() {
        if (!this.text.isBlank()) {
            this.grid.update(this.category, this.text, this.all);
            Module module = this.grid.first();
            if (module != null) {
                this.selectModule(module);
                toggleModule(module);
            }
        }
    }

    @Override
    public String title() {
        return "Modules";
    }

    public void configLoaded() {
        this.grid.reset();
        this.moduleSettingsPanel.reset();
        this.module2 = null;
    }

    public void cancelBinding() {
        this.module2 = null;
    }

    @Override
    public void opened() {
        super.opened();
        this.module2 = null;
        this.moduleSettingsPanel.reset();
        this.grid.reset();
        this.floatValue13 = 0.0F;
    }

    private void selectModule(Module module) {
        if (module != null && this.moduleSettingsPanel.getModule() != module) {
            this.module2 = null;
            this.moduleSettingsPanel.open(module);
            this.spring3.snap(module.isToggled() ? 1.0 : 0.0);
            this.floatValue13 = 0.0F;
        }
    }

    public CompactModuleGrid grid() {
        return this.grid;
    }

    @Override
    public boolean mouseClicked(float mx, float my, int boardKey) {
        if (this.module2 != null && boardKey >= 2) {
            this.bindKey(boardKey);
            return true;
        } else if (this.moduleSettingsPanel.mouseClicked(mx, my, boardKey)) {
            return true;
        } else if (super.mouseClicked(mx, my, boardKey)) {
            return true;
        } else if (this.main != null && boardKey <= 2) {
            CompactModuleGrid.Hit hit = this.grid.hit(this.main, mx, my, this.s, this.module2);
            if (hit == null) {
                return false;
            } else {
                if (boardKey != 2 && (boardKey != 0 || !hit.bind())) {
                    if (boardKey == 0) {
                        toggleModule(hit.module());
                    } else {
                        if (this.moduleSettingsPanel.getModule() != hit.module()) {
                            UiSoundPlayer.button();
                        }

                        this.selectModule(hit.module());
                    }
                } else {
                    this.selectModule(hit.module());
                    this.startBinding(hit.module());
                }

                return true;
            }
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseDragged(float mx, float my) {
        return super.mouseDragged(mx, my) || this.moduleSettingsPanel.mouseDragged(mx, my);
    }

    @Override
    public boolean wantsKeyboard() {
        return this.module2 != null || this.moduleSettingsPanel.wantsKeyboard() || super.wantsKeyboard();
    }

    @Override
    public void mouseReleased(int var1) {
        super.mouseReleased(var1);
        this.moduleSettingsPanel.mouseReleased(var1);
    }

    @Override
    public void draw() {
        this.grid.update(this.category, this.text, this.all);
        Module module = this.moduleSettingsPanel.getModule();
        if (module == null || this.flag5 && (!this.text.isBlank() || !this.grid.contains(module))) {
            Module defaultModule = this.defaultModule();
            if (defaultModule == null) {
                if (module != null) {
                    this.moduleSettingsPanel.reset();
                }
            } else {
                this.selectModule(defaultModule);
            }
        }

        this.flag5 = false;
        this.floatValue13 = this.floatValue13 + (1.0F - this.floatValue13) * this.step;
        WindowFrame frame = new WindowFrame(this.head.right() - 78.0F * this.s, this.head.cy() - 7.5F * this.s, 78.0F * this.s, 15.0F * this.s);
        this.segmented("filter", frame, LIST_4, this.all.ordinal(), var1x -> {
            this.all = MODE_KWS[var1x];
            this.flag5 = !this.text.isBlank();
        });
        this.grid.render(this.window, this.main, this.mx, this.my, this.s, this.a, this.step, this.moduleSettingsPanel.getModule(), this.module2);
        this.drawSettingsPanel();
    }

    @Override
    public void blur() {
        super.blur();
        this.moduleSettingsPanel.clearFocus();
    }

    @Override
    public boolean charTyped(CharInput charInput) {
        if (this.module2 != null) {
            return true;
        } else {
            return !this.moduleSettingsPanel.wantsKeyboard()
                ? super.charTyped(charInput)
                : charInput.isValidChar() && this.moduleSettingsPanel.charTyped(charInput.asString().charAt(0));
        }
    }

    @Override
    public boolean keyPressed(int var1) {
        if (this.module2 == null) {
            return this.moduleSettingsPanel.wantsKeyboard() ? this.moduleSettingsPanel.keyPressed(var1) : super.keyPressed(var1);
        } else {
            this.bindKey(var1 != 256 && var1 != 259 && var1 != 261 ? var1 : -1);
            return true;
        }
    }

    @Override
    public boolean scroll(float lastMouseX, float lastMouseY, float var3) {
        if (this.main != null && this.main.contains(lastMouseX, lastMouseY)) {
            this.grid.scroll(var3, this.s);
            return true;
        } else {
            return this.moduleSettingsPanel.scroll(lastMouseX, lastMouseY, var3);
        }
    }

    private Module defaultModule() {
        if (this.category == Category.RENDER && this.text.isBlank()) {
            Module module = Client.get().moduleManager().get(EntityEsp.class);
            if (module != null && this.grid.contains(module)) {
                return module;
            }
        }

        return this.grid.first();
    }

    private void drawSettingsPanel() {
        Module module = this.moduleSettingsPanel.getModule();
        if (module == null) {
            Unnamed_Dcx.draw("#43", this.side.cx(), this.side.cy() - 9.0F * this.s, 12.0F * this.s, ScrollBar.tint(-1962934273, this.a));
            ScrollBar.center(
                FontRegistry.sf_medium, "Select a module", this.side.cx(), this.side.cy() + 7.0F * this.s, 8.4F * this.s, ScrollBar.tint(-1962934273, this.a)
            );
        } else {
            float a = this.a * (0.4F + 0.6F * this.floatValue13);
            float x = this.side.x() + 10.0F * this.s;
            float w = this.side.w() - 20.0F * this.s;
            float centerY = this.side.y() + 13.0F * this.s;
            float centerY2 = this.side.y() + 24.0F * this.s;
            float w2 = 19.0F * this.s;
            float h = 10.5F * this.s;
            WindowFrame frame = new WindowFrame(this.side.right() - 10.0F * this.s - w2, (centerY + centerY2 - h) / 2.0F, w2, h);
            float maxWidth = frame.x() - x - 6.0F * this.s;
            ScrollBar.toggle(
                frame.x(),
                frame.y(),
                frame.w(),
                frame.h(),
                this.spring3.setOwner(module.isToggled() ? 1.0 : 0.0).getFloat(),
                this.hover("inspector toggle", frame),
                this.s,
                a
            );
            this.action(
                new WindowFrame(
                    frame.x() - 3.0F * this.s, frame.y() - 3.0F * this.s, frame.w() + 6.0F * this.s, frame.h() + 6.0F * this.s
                ),
                () -> toggleModule(module)
            );
            ScrollBar.label(FontRegistry.sf_bold, module.getBigName(), x, centerY, 9.0F * this.s, maxWidth, ScrollBar.tint(-1, a));
            String desc = module.getDesc();
            String s4;
            if (desc != null && !desc.isBlank()) {
                s4 = desc;
            } else {
                s4 = module.getCategory().getName();
                String s3 = ModuleIcons.group(module);
                s4 = s4 + " / " + s3;
            }

            ScrollBar.label(FontRegistry.sf_regular, s4, x, centerY2, 7.8F * this.s, maxWidth, ScrollBar.tint(-1962934273, a));
            float f8 = 1.0F - this.floatValue13;
            float y = this.side.y() + 38.0F * this.s;
            float f10 = this.side.bottom() - 38.0F * this.s;
            this.moduleSettingsPanel.render(new WindowFrame(x + f8 * f8 * 7.0F * this.s, y, w, f10 - y), this.mx, this.my, a, this.s, this.step);
            Draw.rect(
                this.side.x() + 8.0F * this.s,
                this.side.bottom() - 34.0F * this.s,
                this.side.w() - 16.0F * this.s,
                0.55F * this.s,
                ScrollBar.tint(234881023, this.a)
            );
            ConfigManager configManager = Client.get().configManager();
            boolean hasModuleDefaults = configManager.hasModuleDefaults(module);
            float w3 = 17.0F * this.s;
            WindowFrame main = new WindowFrame(this.side.x() + 12.0F * this.s + w3, this.side.bottom() - 25.4F * this.s, w3, w3);
            this.iconButton(
                "reset",
                new WindowFrame(this.side.x() + 8.0F * this.s, main.y(), w3, w3),
                "#2",
                hasModuleDefaults ? () -> InputOverlay.show("Reset module settings", "Restore the default settings for " + module.getBigName() + "?", "Reset", () -> {
                        configManager.resetModuleSettings(module);
                        this.moduleSettingsPanel.open(module);
                    }) : null
            );
            this.drawKeybind(module, main, a);
        }
    }

    private static void toggleModule(Module module) {
        boolean isToggled = module.isToggled();
        module.toggle();
        if (isToggled != module.isToggled() && MinecraftClient.getInstance().player == null) {
            UiSoundPlayer.toggle(module.isToggled());
        }
    }

    private void drawKeybind(Module module, WindowFrame frame, float alpha) {
        boolean listening = this.module2 == module;
        String text = BindRow.shortKey(module.getKey());
        float size = this.hover("bind box", frame);
        ScrollBar.keycap(module, frame.x(), frame.y(), frame.w(), frame.h(), text, size, listening, this.s, alpha);
        this.action(frame, () -> this.startBinding(module));
    }

    private void startBinding(Module module) {
        this.module2 = this.module2 == module ? null : module;
        if (this.module2 != null) {
            UiSoundPlayer.bindStart();
        }
    }

    private void bindKey(int boardKey) {
        this.module2.setKey(boardKey);
        this.module2 = null;
        if (boardKey == -1) {
            UiSoundPlayer.bindReset();
        } else {
            UiSoundPlayer.bindSet();
        }
    }
}

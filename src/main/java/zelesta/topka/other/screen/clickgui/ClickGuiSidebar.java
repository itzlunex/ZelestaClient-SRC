package zelesta.topka.other.screen.clickgui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.gui.Click;
import net.minecraft.client.MinecraftClient;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.other.theme.ThemeInfectAnimation;
import zelesta.topka.other.utils.render.Batch2D;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ClickGuiSidebar extends ClickGuiLayout {
    private static final float FLOAT_VALUE_17 = 1.4F;
    private static final float FLOAT_VALUE_18 = 43.0F;
    private static final float FLOAT_VALUE_19 = 22.0F;
    private static final float FLOAT_VALUE_20 = 550.0F - 22.0F * (float)ClickGuiSidebar.Mode_ey.values().length - 6.0F;
    private static final float FLOAT_VALUE_21 = 170.0F;
    private static final float FLOAT_VALUE_22 = 20.0F;
    private static final float FLOAT_VALUE_23 = 26.0F;
    private static final Category[] CATEGORYS = new Category[]{Category.COMBAT, Category.MOVEMENT, Category.RENDER, Category.PLAYER, Category.OTHER};
    private final ModuleSettingsPage moduleSettingsPage = new ModuleSettingsPage();
    private final float[] floatValues3 = new float[CATEGORYS.length + ClickGuiSidebar.Mode_ey.values().length];
    private final Spring spring3 = new Spring(43.0, 0.42, 0.86);
    private final Spring spring4 = new Spring(103.0, 0.24, 0.86);
    private final Spring spring5 = new Spring((double)(550.0F - 22.0F * (float)ClickGuiSidebar.Mode_ey.values().length), 0.42, 0.86);
    private final Spring spring6 = new Spring((double)(550.0F - 22.0F * (float)(ClickGuiSidebar.Mode_ey.values().length - 1)), 0.24, 0.86);
    private final Spring spring7 = new Spring(0.0, 0.4, 0.8);
    private final Spring spring8 = new Spring(0.0, 0.24, 1.0);
    private final Spring spring9 = new Spring(0.0, 0.38, 0.9);
    private FramePage framePage2 = this.moduleSettingsPage;
    private Category render = Category.RENDER;
    private String text = "";
    private boolean flag5;
    private boolean flag6;
    private float floatValue5;
    private float progress4;
    private int intValue = 1;
    private long lastTime2;

    public ClickGuiSidebar(ClickGuiWindow clickGuiWindow) {
        super(clickGuiWindow);
    }

    @Override
    public float width() {
        return 560.0F;
    }

    @Override
    public void releaseInput() {
        this.framePage2.blur();
        this.moduleSettingsPage.cancelBinding();
        ClickGuiScreen.searchActive = false;
        this.flag5 = false;
        this.flag6 = false;
        this.spring8.snap(0.0);
        this.spring7.snap(this.text.isEmpty() ? 0.0 : 1.0);
        this.frameTime = 0L;
        this.window = null;
    }

    private boolean clickNavigation(float x, float y) {
        int selectedIndex = this.selectedIndex();
        boolean isSearching = this.isSearching();

        for (int j = 0; j < CATEGORYS.length; j++) {
            if (this.navItemFrame(j).contains(x, y)) {
                if (this.framePage2 != this.moduleSettingsPage || this.render != CATEGORYS[j] || isSearching) {
                    if (isSearching) {
                        this.clearSearch();
                    }

                    this.render = CATEGORYS[j];
                    this.openPage(this.moduleSettingsPage, selectedIndex, j);
                    UiSoundPlayer.category(j, CATEGORYS.length);
                }

                return true;
            }
        }

        ClickGuiSidebar.Mode_ey[] mode_eys = ClickGuiSidebar.Mode_ey.values();

        for (int k = 0; k < mode_eys.length; k++) {
            if (this.navItemFrame(CATEGORYS.length + k).contains(x, y)) {
                FramePage framePage = this.pageFor(mode_eys[k]);
                if (this.framePage2 != framePage || isSearching) {
                    this.text = "";
                    ClickGuiScreen.searchActive = false;
                    this.openPage(framePage, selectedIndex, CATEGORYS.length + k);
                    UiSoundPlayer.category(CATEGORYS.length + k, CATEGORYS.length + mode_eys.length);
                }

                return true;
            }
        }

        return false;
    }

    private WindowFrame navItemFrame(int var1) {
        float f = 18.0F;
        return var1 < CATEGORYS.length
            ? scaledFrame(this.window, this.categoryX(var1), f - 12.0F, this.categoryWidth(var1), 24.0F)
            : scaledFrame(this.window, managerItemX(var1 - CATEGORYS.length), f - 12.0F, 22.0F, 24.0F);
    }

    private static WindowFrame scaledFrame(WindowFrame window, float var1, float var2, float var3, float var4) {
        float f = window.w() / 560.0F;
        return new WindowFrame(window.x() + var1 * f, window.y() + var2 * f, var3 * f, var4 * f);
    }

    private void drawSearch(float x, float y, float a, float step, float var5) {
        float scale = this.scale();
        WindowFrame searchFrame = this.searchFrame();
        float centerY = searchFrame.cy();
        float clamped = Math.clamp(var5, 0.0F, 1.0F);
        float clamped2 = Math.clamp((var5 - 0.35F) * 2.0F, 0.0F, 1.0F);
        boolean flagx = searchFrame.contains(x, y);
        this.floatValue5 = this.floatValue5 + ((flagx ? 1.0F : 0.0F) - this.floatValue5) * step;
        float clamped3 = Math.clamp(this.spring8.setOwner(ClickGuiScreen.searchActive ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        float progress = this.floatValue5 * (1.0F - clamped);
        ScrollBar.card(searchFrame, ScrollBar.mix(285212671, 536870911, progress), ScrollBar.mix(352321535, ScrollBar.accent(), 0.85F * clamped3 * clamped2), scale, a);
        Unnamed_Dcx.draw("I", searchFrame.x() + 10.5F * scale, centerY, 9.5F * scale, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, Math.max(progress, clamped2 * 0.5F)), a));
        float a2 = a * clamped2;
        float x2 = searchFrame.x() + 19.0F * scale;
        float size = 8.4F * scale;
        if (this.text.isEmpty()) {
            ScrollBar.label(
                FontRegistry.sf_medium,
                "Search",
                x2 + 2.5F * scale * clamped3,
                centerY,
                size,
                searchFrame.right() - x2,
                ScrollBar.tint(ScrollBar.mix(ScrollBar.mix(-1962934273, -1, progress), 1728053247, clamped3), a)
            );
        }

        if (!(clamped2 < 0.01F)) {
            float maxWidth = searchFrame.w() - 39.0F * scale;
            if (!this.text.isEmpty()) {
                float width = FontRegistry.sf_medium.getWidth(this.text, size);
                if (ClickGuiScreen.searchActive && this.flag6) {
                    Draw.rect(x2, centerY - 5.5F * scale, Math.min(maxWidth, width), 11.0F * scale, ScrollBar.tint(ScrollBar.accent(), a2 * 0.3F), 2.0F * scale);
                }

                float y2 = ScrollBar.capY(FontRegistry.sf_medium, centerY, size);
                if (width > maxWidth) {
                    FontRegistry.sf_medium.drawFadingTextReverse(this.text, x2, y2, maxWidth, ScrollBar.tint(-1, a2), size);
                } else {
                    float clamped4 = Math.clamp(1.0F - (float)(System.nanoTime() - this.lastTime2) / 1.6E8F, 0.0F, 1.0F);
                    clamped4 *= clamped4;
                    int i = this.text.offsetByCodePoints(this.text.length(), -1);
                    String text = this.text.substring(0, i);
                    FontRegistry.sf_medium.draw(text, x2, y2, size, ScrollBar.tint(-1, a2));
                    FontRegistry.sf_medium
                        .draw(
                            this.text.substring(i),
                            x2 + FontRegistry.sf_medium.getWidth(text, size),
                            y2 - clamped4 * 1.8F * scale,
                            size,
                            ScrollBar.tint(ScrollBar.mix(-1, ScrollBar.accent(), clamped4 * 0.6F), a2)
                        );
                }
            }

            if (ClickGuiScreen.searchActive && !this.flag6) {
                float x3 = x2 + Math.min(maxWidth, FontRegistry.sf_medium.getWidth(this.text, size)) + 0.8F * scale;
                float f14 = (float)(Math.sin((double)System.nanoTime() / 1.8E8) * 0.5 + 0.5);
                Draw.rect(x3, centerY - 5.0F * scale, 0.8F * scale, 10.0F * scale, ScrollBar.tint(ScrollBar.accent(), a2 * (0.3F + 0.7F * f14)), 0.4F * scale);
            }

            WindowFrame clearSearchFrame = this.clearSearchFrame();
            this.progress4 = this.progress4 + ((clearSearchFrame.contains(x, y) ? 1.0F : 0.0F) - this.progress4) * step;
            Unnamed_Dcx.draw("#38", clearSearchFrame.cx(), centerY, 9.0F * scale, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, this.progress4), a2));
        }
    }

    private static float managerItemX(int var0) {
        return 550.0F - 22.0F * (float)(ClickGuiSidebar.Mode_ey.values().length - var0);
    }

    private int selectedIndex() {
        if (this.framePage2 == this.moduleSettingsPage) {
            return categoryIndex(this.render);
        } else {
            ClickGuiSidebar.Mode_ey[] mode_eys = ClickGuiSidebar.Mode_ey.values();

            for (int i = 0; i < mode_eys.length; i++) {
                if (this.pageFor(mode_eys[i]) == this.framePage2) {
                    return CATEGORYS.length + i;
                }
            }

            return 0;
        }
    }

    private void clearSearch() {
        this.setSearchText("");
        ClickGuiScreen.searchActive = false;
    }

    private void drawPage(float mx, float my, float scale, float glomalAnim, float step) {
        float f = this.spring9.setOwner(0.0).getFloat();
        float a = glomalAnim * Math.clamp(1.0F - Math.abs(f) * 1.1F, 0.0F, 1.0F);
        float f2 = f * 26.0F * (float)this.intValue * scale;
        WindowFrame window = new WindowFrame(this.window.x() + f2, this.window.y(), this.window.w(), this.window.h());
        WindowFrame head = scaledFrame(window, 10.0F, 36.0F, 540.0F, 32.0F);
        float f3 = 177.33333F;
        float f4 = 68.0F;
        float f5 = 358.0F - f4 - 10.0F;
        WindowFrame main = scaledFrame(window, 10.0F, f4, this.framePage2.sidePanel() ? f3 * 2.0F + 4.0F : 540.0F, f5);
        WindowFrame side = scaledFrame(window, 10.0F + (f3 + 4.0F) * 2.0F, f4, f3, f5);
        RenderStateGuard.enable(this.window.x(), this.window.y() + 36.0F * scale, this.window.w(), this.window.h() - 36.0F * scale);
        if (this.framePage2 != this.moduleSettingsPage) {
            ScrollBar.label(
                FontRegistry.sf_bold, this.framePage2.title(), head.x() + scale, head.cy(), 10.4F * scale, 140.0F * scale, ScrollBar.tint(-1, a)
            );
            if (this.framePage2.sidePanel()) {
                ScrollBar.panel(side, 0.0F, 0.0F, scale, a);
            }
        }

        this.framePage2.render(window, main, side, head, mx, my, scale, a, step);
        RenderStateGuard.disable();
    }

    private boolean isSearching() {
        return ClickGuiScreen.searchActive || !this.text.isEmpty();
    }

    private float categoryWidth(int var1) {
        float f = 33.0F + FontRegistry.sf_bold.getWidth(CATEGORYS[var1].getName(), 9.0F);
        return f + (26.0F - f) * Math.clamp(this.spring7.getFloat(), 0.0F, 1.0F);
    }

    private void drawSelection(Spring spring, Spring spring2, float owner, float var4, float centerY, float alpha) {
        float scale = this.scale();
        float f1 = spring.configure((double)owner > spring.get() ? 0.42 : 0.24, 0.86).setOwner((double)owner).getFloat();
        float f2 = spring2.configure((double)(owner + var4) > spring2.get() ? 0.24 : 0.42, 0.86).setOwner((double)(owner + var4)).getFloat();
        if (!(alpha < 0.002F)) {
            ScrollBar.lift(this.window.x() + f1 * scale, centerY - 12.0F * scale, Math.max(4.0F, f2 - f1) * scale, 24.0F * scale, 7.0F * scale, 1.0F, alpha);
        }
    }

    private void startSearch() {
        if (this.framePage2 != this.moduleSettingsPage) {
            this.openPage(this.moduleSettingsPage, this.selectedIndex(), categoryIndex(this.render));
        }

        if (!ClickGuiScreen.searchActive) {
            UiSoundPlayer.editStart();
        }

        ClickGuiScreen.searchActive = true;
        this.flag6 = false;
    }

    private FramePage pageFor(ClickGuiSidebar.Mode_ey mode) {
        return (FramePage)(switch (mode) {
            case FRIENDS -> this.friends;
            case CONFIGS -> this.configs;
            case THEMES -> this.themes;
            case COSMETICS -> this.cosmetics;
            case SETTINGS -> this.settings;
        });
    }

    private void handleSearchKey(int var1) {
        this.flag5 = false;
        boolean controlDown = FramePage.controlDown();
        if (controlDown && var1 == 65) {
            this.flag6 = !this.text.isEmpty();
        } else if (controlDown && var1 == 86) {
            this.insertSearchText(MinecraftClient.getInstance().keyboard.getClipboard().replaceAll("[\\p{Cntrl}]", ""));
        } else {
            switch (var1) {
                case 256:
                    if (this.text.isEmpty()) {
                        ClickGuiScreen.searchActive = false;
                    } else {
                        this.clearSearch();
                        UiSoundPlayer.searchClear();
                    }

                    this.flag6 = false;
                    break;
                case 257:
                case 335:
                    ClickGuiScreen.searchActive = false;
                    this.flag6 = false;
                    this.moduleSettingsPage.scope(this.render, this.text, this::clearSearch);
                    this.moduleSettingsPage.activateSearchResult();
                    break;
                case 259:
                case 261:
                    if (this.text.isEmpty()) {
                        return;
                    }

                    if (this.flag6 || controlDown) {
                        this.setSearchText("");
                    } else if (var1 == 259) {
                        this.setSearchText(this.text.substring(0, this.text.offsetByCodePoints(this.text.length(), -1)));
                    }

                    UiSoundPlayer.erase();
            }
        }
    }

    private static int categoryIndex(Category render) {
        for (int i = 0; i < CATEGORYS.length; i++) {
            if (CATEGORYS[i] == render) {
                return i;
            }
        }

        return 0;
    }

    private WindowFrame clearSearchFrame() {
        WindowFrame searchFrame = this.searchFrame();
        float scale = this.scale();
        return new WindowFrame(searchFrame.right() - 20.0F * scale, searchFrame.y(), 20.0F * scale, searchFrame.h());
    }

    private WindowFrame searchFrame() {
        float f = 26.0F + FontRegistry.sf_medium.getWidth("Search", 8.4F);
        float f1 = f + (170.0F - f) * this.spring7.getFloat();
        return scaledFrame(this.window, FLOAT_VALUE_20 - f1, 8.0F, f1, 20.0F);
    }

    private void insertSearchText(String text) {
        String text2 = this.flag6 ? "" : this.text;
        int i = 60 - text2.codePointCount(0, text2.length());
        int j = Math.min(i, text.codePointCount(0, text.length()));
        if (j >= 1) {
            this.setSearchText(text2 + text.substring(0, text.offsetByCodePoints(0, j)));
            this.lastTime2 = System.nanoTime();
            UiSoundPlayer.type();
        }
    }

    private void drawNavigation(float x, float y, float a, float step) {
        float scale = this.scale();
        float centerY = this.window.y() + 18.0F * scale;
        boolean isSearching = this.isSearching();
        int selectedIndex = this.selectedIndex();
        float f2 = this.spring7.setOwner(isSearching ? 1.0 : 0.0).getFloat();
        float clamped = Math.clamp(1.0F - f2 * 2.2F, 0.0F, 1.0F);
        this.logo(this.window.x() + 10.0F * scale, centerY, 23.0F * scale, false, ScrollBar.tint(-1, a));

        for (int j = 0; j < this.floatValues3.length; j++) {
            this.floatValues3[j] = this.floatValues3[j] + ((this.navItemFrame(j).contains(x, y) ? 1.0F : 0.0F) - this.floatValues3[j]) * step;
        }

        float clamped2 = Math.clamp(f2, 0.0F, 1.0F);
        int k = Math.min(selectedIndex, CATEGORYS.length - 1);
        this.drawSelection(this.spring3, this.spring4, this.categoryX(k), this.categoryWidth(k), centerY, a * clamped * (selectedIndex < CATEGORYS.length ? 0.13F : 0.0F));

        for (int l = 0; l < CATEGORYS.length; l++) {
            WindowFrame windowFrame = this.navItemFrame(l);
            boolean flag1 = l == selectedIndex && !isSearching;
            int from = flag1 ? -1 : ScrollBar.mix(-1962934273, -1, 0.6F * this.floatValues3[l]);
            ScrollBar.accentIcon(
                ModuleIcons.categoryIcon(CATEGORYS[l]), windowFrame.x() + (14.5F - 1.5F * clamped2) * scale, centerY, 12.0F * scale, from, flag1 ? 1.0F : 0.0F, a
            );
            if (clamped > 0.004F) {
                ScrollBar.label(
                    FontRegistry.sf_bold,
                    CATEGORYS[l].getName(),
                    windowFrame.x() + 25.0F * scale,
                    centerY,
                    9.0F * scale,
                    windowFrame.w() - 25.0F * scale,
                    ScrollBar.tint(from, a * clamped)
                );
            }
        }

        if (selectedIndex >= CATEGORYS.length) {
            this.drawSelection(this.spring5, this.spring6, managerItemX(selectedIndex - CATEGORYS.length), 22.0F, centerY, a * 0.13F);
        } else {
            this.spring5.snap((double)managerItemX(0));
            this.spring6.snap((double)(managerItemX(0) + 22.0F));
        }

        ClickGuiSidebar.Mode_ey[] mode_eys = ClickGuiSidebar.Mode_ey.values();

        for (int j1 = 0; j1 < mode_eys.length; j1++) {
            int k1 = CATEGORYS.length + j1;
            WindowFrame windowFrame = this.navItemFrame(k1);
            boolean flag2x = k1 == selectedIndex;
            ScrollBar.accentIcon(
                mode_eys[j1].icon,
                windowFrame.cx(),
                centerY,
                12.0F * scale,
                ScrollBar.mix(-1962934273, -1, 0.6F * this.floatValues3[k1]),
                flag2x ? 1.0F : 0.0F,
                a
            );
        }

        this.drawSearch(x, y, a, step, f2);
    }

    private void openPage(FramePage framePage, int selectedIndex, int var3) {
        this.framePage2.blur();
        this.intValue = var3 >= selectedIndex ? 1 : -1;
        this.spring9.snap(1.0);
        this.framePage2 = framePage;
        framePage.opened();
    }

    private void setSearchText(String searchText) {
        this.flag6 = false;
        this.text = searchText;
    }

    @Override
    public void render(int halfFramebufferWidth, int halfFramebufferHeight, float lastMouseX, float lastMouseY, float glomalAnim) {
        if (!(glomalAnim <= 0.001F)) {
            float step = this.frame(halfFramebufferWidth, halfFramebufferHeight);
            float scale = this.scale();
            float glomalAnim2 = Math.clamp(glomalAnim, 0.0F, 1.0F);
            this.window = new WindowFrame(this.x(), this.y() - (1.0F - glomalAnim2) * 10.0F * scale, this.windowWidth(), this.windowHeight());
            Batch2D.flushPending();
            ScrollBar.updateSurface();
            ScrollBar.glass(this.window, scale, glomalAnim2);
            ScrollBar.lift(this.window.x(), this.window.y() + 35.7F * scale, this.window.w(), 0.6F * scale, 0.0F, 0.09F, glomalAnim2);
            this.moduleSettingsPage.scope(this.render, this.text, this::clearSearch);
            this.drawNavigation(lastMouseX, lastMouseY, glomalAnim2, step);
            this.drawPage(lastMouseX, lastMouseY, scale, glomalAnim2, step);
            Batch2D.flushPending();
            ThemeInfectAnimation.render();
        }
    }

    @Override
    public float height() {
        return 358.0F;
    }

    @Override
    public boolean mouseClicked(Click click) {
        if (this.window == null) {
            return false;
        } else {
            float x = (float)click.x();
            float y = (float)click.y();
            int boardKey = click.button();
            if (this.framePage2 == this.moduleSettingsPage && this.moduleSettingsPage.binding() && boardKey >= 2) {
                return this.moduleSettingsPage.mouseClicked(x, y, boardKey);
            } else if (!this.searchFrame().contains(x, y)) {
                if (ClickGuiScreen.searchActive) {
                    ClickGuiScreen.searchActive = false;
                    this.flag6 = false;
                }

                if (boardKey == 0 && this.clickNavigation(x, y)) {
                    return true;
                } else {
                    return this.framePage2.mouseClicked(x, y, boardKey) ? true : this.window.contains(x, y);
                }
            } else {
                if (this.isSearching() && this.clearSearchFrame().contains(x, y)) {
                    this.clearSearch();
                    UiSoundPlayer.searchClear();
                } else if (boardKey == 0) {
                    this.startSearch();
                }

                return true;
            }
        }
    }

    @Override
    public boolean mouseDragged(float lastMouseX, float lastMouseY) {
        return this.framePage2.mouseDragged(lastMouseX, lastMouseY);
    }

    @Override
    public boolean wantsKeyboard() {
        return ClickGuiScreen.searchActive || this.framePage2.wantsKeyboard();
    }

    @Override
    public void mouseReleased(int var1) {
        this.framePage2.mouseReleased(var1);
    }

    @Override
    public void onConfigLoaded() {
        this.moduleSettingsPage.configLoaded();
    }

    private float categoryX(int var1) {
        float f = 43.0F;

        for (int i = 0; i < var1; i++) {
            f += this.categoryWidth(i);
        }

        return f;
    }

    @Override
    public float maxScale() {
        return 1.4F;
    }

    @Override
    public boolean charTyped(CharInput charInput) {
        if (!charInput.isValidChar()) {
            return false;
        } else if (ClickGuiScreen.searchActive) {
            if (this.flag5) {
                this.flag5 = false;
                if ("/".equals(charInput.asString())) {
                    return true;
                }
            }

            this.insertSearchText(charInput.asString());
            return true;
        } else if (this.framePage2.wantsKeyboard()) {
            return this.framePage2.charTyped(charInput);
        } else {
            String s = charInput.asString();
            if (!s.isEmpty() && Character.isLetterOrDigit(s.codePointAt(0))) {
                this.startSearch();
                this.insertSearchText(s);
                return true;
            } else {
                return this.framePage2.charTyped(charInput);
            }
        }
    }

    @Override
    public boolean keyPressed(int var1) {
        if (ClickGuiScreen.searchActive) {
            this.handleSearchKey(var1);
            return true;
        } else if (this.framePage2.wantsKeyboard()) {
            return this.framePage2.keyPressed(var1);
        } else if (var1 == 256 && !this.text.isEmpty()) {
            this.clearSearch();
            UiSoundPlayer.searchClear();
            return true;
        } else if (var1 == 47) {
            this.startSearch();
            this.flag5 = true;
            return true;
        } else {
            return this.framePage2.keyPressed(var1);
        }
    }

    @Override
    public void scroll(float lastMouseX, float lastMouseY, double var3) {
        if (this.window != null) {
            this.framePage2.scroll(lastMouseX, lastMouseY, (float)var3);
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_ey {
        FRIENDS("F"),
        CONFIGS("#5"),
        THEMES("#7"),
        COSMETICS("S"),
        SETTINGS("H");

        public final String icon;

        private Mode_ey(String icon) {
            this.icon = icon;
        }
    }
}

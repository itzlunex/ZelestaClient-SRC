package zelesta.topka.other.screen.clickgui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.gui.Click;
import net.minecraft.util.Identifier;
import zelesta.topka.features.module.impl.render.ClickGui;
import zelesta.topka.other.screen.GlassUi;

@Environment(EnvType.CLIENT)
public final class ClickGuiWindow {
    public static final Identifier ZELESTA_LOGO = Identifier.of("client", "textures/gui/clickgui/zelesta_logo.png");
    private static ClickGuiWindow clickGuiWindow;
    public final FriendsPage friends = new FriendsPage();
    public final ConfigsPage configs = new ConfigsPage();
    public final ThemesPage themes = new ThemesPage();
    public final CosmeticsPage cosmetics = new CosmeticsPage();
    public final HudSettingsPage settings = new HudSettingsPage();
    private final ClickGuiHeader clickGuiHeader = new ClickGuiHeader(this);
    private final ClickGuiSidebar clickGuiSidebar = new ClickGuiSidebar(this);
    private ClickGuiLayout clickGuiLayout;
    private boolean flag;

    private ClickGuiWindow() {
    }

    public float scale() {
        return this.currentLayout().scale();
    }

    public static ClickGuiWindow get() {
        if (clickGuiWindow == null) {
            clickGuiWindow = new ClickGuiWindow();
        }

        return clickGuiWindow;
    }

    public float x() {
        return this.currentLayout().x();
    }

    public boolean contains(float lastMouseX, float lastMouseY) {
        return this.currentLayout().contains(lastMouseX, lastMouseY);
    }

    public static void create() {
        get();
        GuiIcons.loadAsync();
    }

    public float y() {
        return this.currentLayout().y();
    }

    public float windowWidth() {
        return this.currentLayout().windowWidth();
    }

    public void releaseInput() {
        this.flag = false;
        this.currentLayout().releaseInput();
    }

    public float windowHeight() {
        return this.currentLayout().windowHeight();
    }

    public boolean handleEscape() {
        this.flag = false;
        return this.currentLayout().handleEscape();
    }

    private ClickGuiLayout currentLayout() {
        ClickGui clickGui = GlassUi.clickGui();
        Object object = clickGui != null && clickGui.layout.is("Cards") ? this.clickGuiSidebar : this.clickGuiHeader;
        if (this.clickGuiLayout != object) {
            if (this.clickGuiLayout != null) {
                this.clickGuiLayout.releaseInput();
            }

            this.clickGuiLayout = (ClickGuiLayout)object;
        }

        return this.clickGuiLayout;
    }

    public void render(int halfFramebufferWidth, int halfFramebufferHeight, float lastMouseX, float lastMouseY, float glomalAnim) {
        this.currentLayout().render(halfFramebufferWidth, halfFramebufferHeight, lastMouseX, lastMouseY, glomalAnim);
    }

    public boolean mouseClicked(int halfFramebufferWidth, int halfFramebufferHeight, Click click, boolean var4) {
        return this.currentLayout().mouseClicked(click);
    }

    public boolean mouseDragged(float lastMouseX, float lastMouseY) {
        return this.currentLayout().mouseDragged(lastMouseX, lastMouseY);
    }

    public boolean wantsKeyboard() {
        return this.currentLayout().wantsKeyboard();
    }

    public void mouseReleased(int var1) {
        this.currentLayout().mouseReleased(var1);
    }

    public void onConfigLoaded() {
        this.clickGuiHeader.onConfigLoaded();
        this.clickGuiSidebar.onConfigLoaded();
    }

    public void onPanel(float var1, Runnable action) {
        this.currentLayout().onPanel(var1, action);
    }

    public boolean charTyped(CharInput charInput) {
        if (this.flag) {
            this.flag = false;
            return true;
        } else {
            return this.currentLayout().charTyped(charInput);
        }
    }

    public boolean keyPressed(int var1) {
        ClickGuiLayout currentLayout = this.currentLayout();
        boolean wantsKeyboard = currentLayout.wantsKeyboard();
        boolean flag1 = currentLayout.keyPressed(var1);
        this.flag = wantsKeyboard && !currentLayout.wantsKeyboard();
        return flag1;
    }

    public void scroll(float lastMouseX, float lastMouseY, double var3) {
        this.currentLayout().scroll(lastMouseX, lastMouseY, var3);
    }
}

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
        return this.priv_aqn().scale();
    }

    public static ClickGuiWindow get() {
        if (clickGuiWindow == null) {
            clickGuiWindow = new ClickGuiWindow();
        }

        return clickGuiWindow;
    }

    public float x() {
        return this.priv_aqn().x();
    }

    public boolean contains(float var1, float var2) {
        return this.priv_aqn().contains(var1, var2);
    }

    public static void create() {
        get();
        GuiIcons.loadAsync();
    }

    public float y() {
        return this.priv_aqn().y();
    }

    public float windowWidth() {
        return this.priv_aqn().windowWidth();
    }

    public void releaseInput() {
        this.flag = false;
        this.priv_aqn().releaseInput();
    }

    public float windowHeight() {
        return this.priv_aqn().windowHeight();
    }

    public boolean handleEscape() {
        this.flag = false;
        return this.priv_aqn().handleEscape();
    }

    private ClickGuiLayout priv_aqn() {
        ClickGui clickgui = GlassUi.clickGui();
        Object object = clickgui != null && clickgui.layout.is("Cards") ? this.clickGuiSidebar : this.clickGuiHeader;
        if (this.clickGuiLayout != object) {
            if (this.clickGuiLayout != null) {
                this.clickGuiLayout.releaseInput();
            }

            this.clickGuiLayout = (ClickGuiLayout)object;
        }

        return this.clickGuiLayout;
    }

    public void render(int var1, int var2, float var3, float var4, float var5) {
        this.priv_aqn().render(var1, var2, var3, var4, var5);
    }

    public boolean mouseClicked(int var1, int var2, Click var3, boolean var4) {
        return this.priv_aqn().mouseClicked(var3);
    }

    public boolean mouseDragged(float var1, float var2) {
        return this.priv_aqn().mouseDragged(var1, var2);
    }

    public boolean wantsKeyboard() {
        return this.priv_aqn().wantsKeyboard();
    }

    public void mouseReleased(int var1) {
        this.priv_aqn().mouseReleased(var1);
    }

    public void onConfigLoaded() {
        this.clickGuiHeader.onConfigLoaded();
        this.clickGuiSidebar.onConfigLoaded();
    }

    public void onPanel(float var1, Runnable var2) {
        this.priv_aqn().onPanel(var1, var2);
    }

    public boolean charTyped(CharInput var1) {
        if (this.flag) {
            this.flag = false;
            return true;
        } else {
            return this.priv_aqn().charTyped(var1);
        }
    }

    public boolean keyPressed(int var1) {
        ClickGuiLayout clickguilayout = this.priv_aqn();
        boolean flagx = clickguilayout.wantsKeyboard();
        boolean flag1 = clickguilayout.keyPressed(var1);
        this.flag = flagx && !clickguilayout.wantsKeyboard();
        return flag1;
    }

    public void scroll(float var1, float var2, double var3) {
        this.priv_aqn().scroll(var1, var2, var3);
    }
}

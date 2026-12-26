package zelesta.topka.other.screen.clickgui;

import com.mojang.blaze3d.textures.FilterMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.gui.Click;
import net.minecraft.util.Identifier;
import zelesta.topka.other.utils.render.Draw;

@Environment(EnvType.CLIENT)
public abstract class ClickGuiLayout {
    public static final float LOGO_ASPECT = 1.986755F;
    private static final float FLOAT_VALUE_15 = 1.1733333F;
    private static final float FLOAT_VALUE_16 = 2.0F;
    public final FriendsPage friends;
    public final ConfigsPage configs;
    public final ThemesPage themes;
    public final CosmeticsPage cosmetics;
    public final HudSettingsPage settings;
    private float floatValue2;
    private boolean onPanel;
    private int halfFramebufferWidth;
    private int halfFramebufferHeight;
    public long frameTime;
    public WindowFrame window;

    public ClickGuiLayout(ClickGuiWindow clickGuiWindow) {
        this.friends = clickGuiWindow.friends;
        this.configs = clickGuiWindow.configs;
        this.themes = clickGuiWindow.themes;
        this.cosmetics = clickGuiWindow.cosmetics;
        this.settings = clickGuiWindow.settings;
    }

    public float scale() {
        if (this.onPanel) {
            return this.floatValue2;
        } else {
            return this.halfFramebufferWidth > 0 && this.halfFramebufferHeight > 0
                ? Math.max(
                    0.2F, Math.min(this.maxScale(), Math.min(0.81F * (float)this.halfFramebufferHeight / this.height(), 0.81F * (float)this.halfFramebufferWidth / this.width()))
                )
                : this.maxScale();
        }
    }

    public float x() {
        return this.onPanel ? 0.0F : (float)Math.round(((float)this.halfFramebufferWidth - this.windowWidth()) / 2.0F);
    }

    public boolean contains(float x, float y) {
        return this.window != null && this.window.contains(x, y);
    }

    public float y() {
        return this.onPanel ? 0.0F : (float)Math.round(((float)this.halfFramebufferHeight - this.windowHeight()) / 2.0F);
    }

    public float frame(int width, int height) {
        if (!this.onPanel) {
            this.halfFramebufferWidth = width;
            this.halfFramebufferHeight = height;
        }

        long now = System.nanoTime();
        float clamped = this.frameTime == 0L ? 0.016666668F : Math.clamp((float)(now - this.frameTime) / 1.0E9F, 0.0F, 0.06F);
        this.frameTime = now;
        return 1.0F - (float)Math.exp((double)(-19.0F * clamped));
    }

    public abstract float width();

    public float windowWidth() {
        return this.width() * this.scale();
    }

    public abstract void releaseInput();

    public float windowHeight() {
        return this.height() * this.scale();
    }

    public boolean handleEscape() {
        return this.keyPressed(256);
    }

    public abstract void render(int width, int height, float lastMouseX, float lastMouseY, float glomalAnim);

    public abstract float height();

    public abstract boolean mouseClicked(Click click);

    public abstract boolean mouseDragged(float lastMouseX, float lastMouseY);

    public abstract boolean wantsKeyboard();

    public abstract void mouseReleased(int var1);

    public abstract void onConfigLoaded();

    public void onPanel(float var1, Runnable action) {
        boolean onPanel = this.onPanel;
        float f = this.floatValue2;
        float f1 = ClickGuiScreen.S;
        this.onPanel = true;
        this.floatValue2 = var1;
        ClickGuiScreen.S = var1;

        try {
            action.run();
        } finally {
            this.onPanel = onPanel;
            this.floatValue2 = f;
            ClickGuiScreen.S = f1;
        }
    }

    public boolean onPanel() {
        return this.onPanel;
    }

    public void logo(float x, float centerY, float var3, boolean var4, int color) {
        float width = var3 * 1.1733333F;
        Identifier logo = GuiIcons.getLogo();
        float x2 = x - width * 27.0F / 352.0F;
        float y = centerY - width * 176.5F / 352.0F;
        if (!this.onPanel) {
            int i = Math.max(1, Math.round(width * 2.0F));
            logo = var4 ? GuiIcons.crumbLogo(i) : GuiIcons.brandLogo(i);
            width = (float)i / 2.0F;
            x2 = (float)Math.round(x2 * 2.0F) / 2.0F;
            y = (float)Math.round(y * 2.0F) / 2.0F;
        }

        Draw.texture(logo, x2, y, width, width, 0.0F, 0.0F, 1.0F, 1.0F, color, 1.0F, 0.0F, FilterMode.LINEAR, true);
    }

    public abstract float maxScale();

    public abstract boolean charTyped(CharInput charInput);

    public abstract boolean keyPressed(int var1);

    public abstract void scroll(float lastMouseX, float lastMouseY, double var3);
}

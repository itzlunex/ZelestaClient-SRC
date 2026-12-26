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
    private static final float FLOAT_VALUE = 1.1733333F;
    private static final float FLOAT_VALUE_2 = 2.0F;
    public final FriendsPage friends;
    public final ConfigsPage configs;
    public final ThemesPage themes;
    public final CosmeticsPage cosmetics;
    public final HudSettingsPage settings;
    private float floatValue;
    private boolean onPanel;
    private int intValue;
    private int intValue2;
    public long frameTime;
    public WindowFrame window;

    public ClickGuiLayout(ClickGuiWindow var1) {
        this.friends = var1.friends;
        this.configs = var1.configs;
        this.themes = var1.themes;
        this.cosmetics = var1.cosmetics;
        this.settings = var1.settings;
    }

    public float scale() {
        if (this.onPanel) {
            return this.floatValue;
        } else {
            return this.intValue > 0 && this.intValue2 > 0
                ? Math.max(
                    0.2F, Math.min(this.maxScale(), Math.min(0.81F * (float)this.intValue2 / this.height(), 0.81F * (float)this.intValue / this.width()))
                )
                : this.maxScale();
        }
    }

    public float x() {
        return this.onPanel ? 0.0F : (float)Math.round(((float)this.intValue - this.windowWidth()) / 2.0F);
    }

    public boolean contains(float var1, float var2) {
        return this.window != null && this.window.contains(var1, var2);
    }

    public float y() {
        return this.onPanel ? 0.0F : (float)Math.round(((float)this.intValue2 - this.windowHeight()) / 2.0F);
    }

    public float frame(int var1, int var2) {
        if (!this.onPanel) {
            this.intValue = var1;
            this.intValue2 = var2;
        }

        long i = System.nanoTime();
        float f = this.frameTime == 0L ? 0.016666668F : Math.clamp((float)(i - this.frameTime) / 1.0E9F, 0.0F, 0.06F);
        this.frameTime = i;
        return 1.0F - (float)Math.exp((double)(-19.0F * f));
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

    public abstract void render(int var1, int var2, float var3, float var4, float var5);

    public abstract float height();

    public abstract boolean mouseClicked(Click var1);

    public abstract boolean mouseDragged(float var1, float var2);

    public abstract boolean wantsKeyboard();

    public abstract void mouseReleased(int var1);

    public abstract void onConfigLoaded();

    public void onPanel(float var1, Runnable var2) {
        boolean flag = this.onPanel;
        float f = this.floatValue;
        float f1 = ClickGuiScreen.S;
        this.onPanel = true;
        this.floatValue = var1;
        ClickGuiScreen.S = var1;

        try {
            var2.run();
        } finally {
            this.onPanel = flag;
            this.floatValue = f;
            ClickGuiScreen.S = f1;
        }
    }

    public boolean onPanel() {
        return this.onPanel;
    }

    public void logo(float var1, float var2, float var3, boolean var4, int var5) {
        float f = var3 * 1.1733333F;
        Identifier identifier = GuiIcons.getLogo();
        float f1 = var1 - f * 27.0F / 352.0F;
        float f2 = var2 - f * 176.5F / 352.0F;
        if (!this.onPanel) {
            int i = Math.max(1, Math.round(f * 2.0F));
            identifier = var4 ? GuiIcons.crumbLogo(i) : GuiIcons.brandLogo(i);
            f = (float)i / 2.0F;
            f1 = (float)Math.round(f1 * 2.0F) / 2.0F;
            f2 = (float)Math.round(f2 * 2.0F) / 2.0F;
        }

        Draw.texture(identifier, f1, f2, f, f, 0.0F, 0.0F, 1.0F, 1.0F, var5, 1.0F, 0.0F, FilterMode.LINEAR, true);
    }

    public abstract float maxScale();

    public abstract boolean charTyped(CharInput var1);

    public abstract boolean keyPressed(int var1);

    public abstract void scroll(float var1, float var2, double var3);
}

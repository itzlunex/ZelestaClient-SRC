package zelesta.topka.other.screen.clickgui;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderTickCounter;
import zelesta.engine.Client;
import zelesta.hud.hud.Decorations;
import zelesta.topka.features.module.impl.render.ClickGui;
import zelesta.topka.other.manager.Theme;
import zelesta.topka.other.screen.InputOverlay;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;
import zelesta.topka.other.utils.animation.EasedAnimation;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.Easings;
import zelesta.topka.other.utils.render.GrayscalePipeline;
import zelesta.topka.other.utils.render.Render2D;
import zelesta.topka.other.utils.render.ScanLinesPipeline;
import zelesta.topka.other.utils.render.Unnamed_Ddm;

@Environment(EnvType.CLIENT)
public class ClickGuiScreen extends Screen implements IMinecraft {
    public static float S = 1.0F;
    public boolean exit = false;
    public EasedAnimation glomalAnim = new EasedAnimation();
    public double lastMouseX;
    private Decorations.Hovered hovered;
    private float floatValue;
    private float floatValue2;
    public double lastMouseY;
    private static ClickGuiScreen instance;
    public static Theme selectedTheme;
    public static Theme preSelectedTheme;
    public static Theme[] themes;
    public static Animation animation14 = new DecelerateAnimation(300, 1.0);
    public static boolean searchActive = false;
    private final GrayscalePipeline grayscalePipeline = new GrayscalePipeline();
    private final ScanLinesPipeline scanLinesPipeline = new ScanLinesPipeline();
    private final List<ClickGuiScreen.Inner_ca> list = new ArrayList<>();
    private long longValue;
    private long longValue2 = 90L;
    private ClickGuiWindow clickGuiWindow;
    private long longValue3;

    public ClickGuiScreen() {
        super(Text.literal("MenuNight"));
    }

    public static ClickGuiScreen getInstance() {
        return instance;
    }

    private float priv_aaoy() {
        return 2.0F / (float)mc.getWindow().getScaleFactor();
    }

    private Click priv_bboy(Click var1) {
        float f = this.priv_aaoy();
        return new Click(var1.x() / (double)f, var1.y() / (double)f, var1.buttonInfo());
    }

    public void exitGui() {
        if (!this.exit) {
            UiSoundPlayer.close();
            GuiMusic.stop();
            this.exit = true;
            this.glomalAnim.run(0.0, 0.3, Easings.IOS);
        }
    }

    private boolean priv_aoz(String var1) {
        ClickGui clickgui = Client.get().moduleManager().get(ClickGui.class);
        return clickgui != null && clickgui.effect.getValue(var1);
    }

    private void priv_boz(int var1, int var2) {
        if (System.currentTimeMillis() - this.longValue >= this.longValue2) {
            this.longValue = System.currentTimeMillis();
            this.longValue2 = 45L + (long)(Math.random() * 60.0);
            if (this.list.size() <= 90) {
                this.list.add(new ClickGuiScreen.Inner_ca((float)(Math.random() * (double)var1), (float)(Math.random() * (double)var2), Math.random() < 0.3));
            }
        }
    }

    private static float priv_toz(float var0, float var1, float var2) {
        float f = MathHelper.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private void priv_coz(float var1) {
        int i = ColorUtil.client();

        for (int j = this.list.size() - 1; j >= 0; j--) {
            ClickGuiScreen.Inner_ca clickguiscreen$inner_ca = this.list.get(j);
            float f = clickguiscreen$inner_ca.progress();
            if (f >= 1.0F) {
                this.list.remove(j);
            } else {
                float f1 = priv_toz(0.0F, 0.15F, f) * (1.0F - priv_toz(0.6F, 1.0F, f));
                float f2 = f1 * var1;
                if (!(f2 < 0.004F)) {
                    if (clickguiscreen$inner_ca.ring) {
                        float f3 = 1.0F - (1.0F - f) * (1.0F - f) * (1.0F - f);
                        float f4 = clickguiscreen$inner_ca.maxRadius * f3 * S;
                        if (!(f4 < 0.4F)) {
                            float f5 = 1.2F + 2.4F * (1.0F - f3);
                            Draw.outline(
                                clickguiscreen$inner_ca.x - f4,
                                clickguiscreen$inner_ca.y - f4,
                                f4 * 2.0F,
                                f4 * 2.0F,
                                f5,
                                ColorUtil.replAlpha(i, f2 * 0.85F),
                                Math.max(0.01F, f4 - 0.01F)
                            );
                        }
                    } else {
                        float f6 = clickguiscreen$inner_ca.x
                            + (float)Math.sin((double)f * Math.PI * 2.0 + (double)clickguiscreen$inner_ca.phase) * clickguiscreen$inner_ca.sway * S;
                        float f7 = clickguiscreen$inner_ca.y - clickguiscreen$inner_ca.drift * f * S;
                        float f8 = clickguiscreen$inner_ca.size * S;
                        Draw.glow(f6 - f8, f7 - f8, f8 * 2.0F, f8 * 2.0F, ColorUtil.replAlpha(i, f2 * 0.55F), f8, f8 * 3.0F, 0.9F);
                        Draw.circle(f6, f7, f8, ColorUtil.replAlpha(ColorUtil.interpolate(i, -1, 0.55), f2));
                    }
                }
            }
        }
    }

    private void priv_joz() {
        if (this.exit && (this.glomalAnim.isFinished() || this.glomalAnim.get() <= 0.02F)) {
            this.close();
            GuiMusic.stop();
            this.exit = false;
        }
    }

    public void renderOverlay(DrawContext var1, RenderTickCounter var2) {
        int i = (int)((float)mc.getWindow().getScaledWidth() / this.priv_aaoy());
        int j = (int)((float)mc.getWindow().getScaledHeight() / this.priv_aaoy());
        float f = this.glomalAnim.get();
        if (var1 != null) {
            var1.getMatrices().pushMatrix();
        }

        if (this.priv_aoz("Gray background")) {
            this.grayscalePipeline.draw(f);
        }

        if (this.priv_aoz("Dim the background")) {
            Unnamed_Ddm.Inner_et.texture(
                Identifier.of("client", "textures/frame/background.png"), 0.0F, 0.0F, (float)i, (float)j, ColorUtil.multAlpha(ColorUtil.client(), f)
            );
        }

        if (this.priv_aoz("Particles")) {
            this.priv_boz(i, j);
            this.priv_coz(f);
        } else if (!this.list.isEmpty()) {
            this.list.clear();
        }

        S = this.clickGuiWindow == null ? 1.0F : this.clickGuiWindow.scale();
        this.clickGuiWindow.render(i, j, (float)this.lastMouseX, (float)this.lastMouseY, f);
        Decorations.Hovered decorations$hovered = this.hovered;
        if (decorations$hovered == null && !this.clickGuiWindow.contains((float)this.lastMouseX, (float)this.lastMouseY) && !InputOverlay.isActive()) {
            decorations$hovered = Decorations.at((float)i, (float)j, (float)this.lastMouseX, (float)this.lastMouseY);
        }

        Decorations.render((float)i, (float)j, 1.0F, decorations$hovered);
        Render2D.endOverlay();
        if (var1 != null) {
            var1.getMatrices().popMatrix();
        }
    }

    public void render(DrawContext var1, int var2, int var3, float var4) {
        this.priv_joz();
        if (this.client == null || this.client.currentScreen == this) {
            this.glomalAnim.update();
            this.lastMouseX = (double)((float)var2 / this.priv_aaoy());
            this.lastMouseY = (double)((float)var3 / this.priv_aaoy());
            Render2D.beginOverlay();
            this.renderOverlay(var1, null);
        }
    }

    public boolean keyPressed(KeyInput var1) {
        int i = var1.key();
        if (this.exit) {
            return true;
        } else if (InputOverlay.isActive()) {
            if (i == 256) {
                InputOverlay.onEsc();
            }

            return true;
        } else if (i == 256) {
            boolean flag = this.clickGuiWindow.handleEscape();
            System.out.println("[EscDebug] Menu.keyPressed ESC consumed=" + flag);
            if (!flag) {
                this.exitGui();
            }

            return true;
        } else if (this.clickGuiWindow.keyPressed(i)) {
            return true;
        } else {
            ClickGui clickgui = Client.get() != null ? Client.get().moduleManager().get(ClickGui.class) : null;
            int j = clickgui != null ? clickgui.getKey() : -1;
            if ((j <= 0 || i != j) && i != 344) {
                return super.keyPressed(var1);
            } else {
                if (System.currentTimeMillis() - this.longValue3 > 300L) {
                    this.exitGui();
                }

                return true;
            }
        }
    }

    public boolean charTyped(CharInput var1) {
        if (this.exit) {
            return true;
        } else {
            return this.clickGuiWindow.charTyped(var1) ? true : super.charTyped(var1);
        }
    }

    public boolean mouseDragged(Click var1, double var2, double var4) {
        if (this.exit) {
            return true;
        } else {
            Click click = this.priv_bboy(var1);
            float f = (float)click.x();
            float f1 = (float)click.y();
            if (this.hovered != null) {
                int i = (int)((float)mc.getWindow().getScaledWidth() / this.priv_aaoy());
                int j = (int)((float)mc.getWindow().getScaledHeight() / this.priv_aaoy());
                Decorations.move(this.hovered, f - this.floatValue, f1 - this.floatValue2, (float)i, (float)j);
                this.floatValue = f;
                this.floatValue2 = f1;
                return true;
            } else {
                return this.clickGuiWindow.mouseDragged(f, f1) ? true : super.mouseDragged(var1, var2, var4);
            }
        }
    }

    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        if (this.exit) {
            return true;
        } else if (InputOverlay.isActive()) {
            return true;
        } else {
            float f = (float)(var1 / (double)this.priv_aaoy());
            float f1 = (float)(var3 / (double)this.priv_aaoy());
            if (!this.clickGuiWindow.contains(f, f1)) {
                int i = (int)((float)mc.getWindow().getScaledWidth() / this.priv_aaoy());
                int j = (int)((float)mc.getWindow().getScaledHeight() / this.priv_aaoy());
                Decorations.Hovered decorations$hovered = Decorations.at((float)i, (float)j, f, f1);
                if (decorations$hovered != null) {
                    Decorations.resize(decorations$hovered, var7);
                    UiSoundPlayer.scroll();
                    return true;
                }
            }

            this.clickGuiWindow.scroll(f, f1, var7);
            return true;
        }
    }

    public void renderBackground(DrawContext var1, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click var1, boolean var2) {
        if (this.exit) {
            return true;
        } else {
            Click click = this.priv_bboy(var1);
            float f = (float)click.x();
            float f1 = (float)click.y();
            this.lastMouseX = (double)f;
            this.lastMouseY = (double)f1;
            if (InputOverlay.isActive()) {
                return true;
            } else {
                int i = (int)((float)mc.getWindow().getScaledWidth() / this.priv_aaoy());
                int j = (int)((float)mc.getWindow().getScaledHeight() / this.priv_aaoy());
                if (click.button() == 0 && !this.clickGuiWindow.contains(f, f1)) {
                    this.hovered = Decorations.at((float)i, (float)j, f, f1);
                    if (this.hovered != null) {
                        this.floatValue = f;
                        this.floatValue2 = f1;
                        UiSoundPlayer.sliderGrab();
                        return true;
                    }
                }

                boolean flag = this.clickGuiWindow.mouseClicked(i, j, click, var2);
                return flag || super.mouseClicked(var1, var2);
            }
        }
    }

    public boolean mouseReleased(Click var1) {
        if (var1.button() == 0 && this.hovered != null) {
            this.hovered = null;
            Decorations.save();
            UiSoundPlayer.sliderRelease();
        }

        this.clickGuiWindow.mouseReleased(var1.button());
        return super.mouseReleased(var1);
    }

    public void init() {
        instance = this;
        this.exit = false;
        if (this.clickGuiWindow == null) {
            ClickGuiWindow.create();
        }

        this.clickGuiWindow = ClickGuiWindow.get();
        this.clickGuiWindow.releaseInput();
        this.longValue3 = System.currentTimeMillis();
        UiSoundPlayer.open();
        GuiMusic.start(0.15F);
        this.glomalAnim = new EasedAnimation();
        this.glomalAnim.run(1.0, 0.5, Easings.IOS);
        selectedTheme = Client.get().guiManager().getCurrentTheme();
        preSelectedTheme = Client.get().guiManager().getCurrentTheme();
        themes = Theme.values();
    }

    public boolean shouldPause() {
        return false;
    }

    public void removed() {
        ClickGuiWindow.get().releaseInput();
        this.hovered = null;
        Decorations.save();
        super.removed();
        if (Client.get() != null && Client.get().configManager() != null) {
            Client.get().configManager().autoSave();
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ca {
        public final float x;
        public final float y;
        public final boolean ring;
        public final float maxRadius;
        public final float size;
        public final float lifeMs;
        public final float drift;
        public final float sway;
        public final float phase;
        public final long born = System.currentTimeMillis();

        public Inner_ca(float var1, float var2, boolean var3) {
            this.x = var1;
            this.y = var2;
            this.ring = var3;
            this.maxRadius = 12.0F + (float)Math.random() * 10.0F;
            this.size = 1.1F + (float)Math.random() * 1.4F;
            this.lifeMs = var3 ? 1500.0F + (float)Math.random() * 700.0F : 3200.0F + (float)Math.random() * 2200.0F;
            this.drift = 40.0F + (float)Math.random() * 60.0F;
            this.sway = 4.0F + (float)Math.random() * 8.0F;
            this.phase = (float)(Math.random() * Math.PI * 2.0);
        }

        public float progress() {
            return (float)(System.currentTimeMillis() - this.born) / this.lifeMs;
        }
    }
}

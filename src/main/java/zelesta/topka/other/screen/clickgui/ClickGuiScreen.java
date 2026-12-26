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
    private Decorations.Hovered hovered2;
    private float lastMouseX2;
    private float lastMouseY2;
    public double lastMouseY;
    private static ClickGuiScreen instance;
    public static Theme selectedTheme;
    public static Theme preSelectedTheme;
    public static Theme[] themes;
    public static Animation animation14 = new DecelerateAnimation(300, 1.0);
    public static boolean searchActive = false;
    private final GrayscalePipeline grayscalePipeline = new GrayscalePipeline();
    private final ScanLinesPipeline scanLinesPipeline = new ScanLinesPipeline();
    private final List<ClickGuiScreen.Inner_ca> list6 = new ArrayList<>();
    private long lastTime11;
    private long longValue2 = 90L;
    private ClickGuiWindow clickGuiWindow;
    private long lastTime12;

    public ClickGuiScreen() {
        super(Text.literal("MenuNight"));
    }

    public static ClickGuiScreen getInstance() {
        return instance;
    }

    private float scaleFactor() {
        return 2.0F / (float)mc.getWindow().getScaleFactor();
    }

    private Click scaleClick(Click click) {
        float scaleFactor = this.scaleFactor();
        return new Click(click.x() / (double)scaleFactor, click.y() / (double)scaleFactor, click.buttonInfo());
    }

    public void exitGui() {
        if (!this.exit) {
            UiSoundPlayer.close();
            GuiMusic.stop();
            this.exit = true;
            this.glomalAnim.run(0.0, 0.3, Easings.IOS);
        }
    }

    private boolean isEffectEnabled(String label) {
        ClickGui clickGui = Client.get().moduleManager().get(ClickGui.class);
        return clickGui != null && clickGui.effect.getValue(label);
    }

    private void spawnEffect(int halfFramebufferWidth, int halfFramebufferHeight) {
        if (System.currentTimeMillis() - this.lastTime11 >= this.longValue2) {
            this.lastTime11 = System.currentTimeMillis();
            this.longValue2 = 45L + (long)(Math.random() * 60.0);
            if (this.list6.size() <= 90) {
                this.list6.add(new ClickGuiScreen.Inner_ca((float)(Math.random() * (double)halfFramebufferWidth), (float)(Math.random() * (double)halfFramebufferHeight), Math.random() < 0.3));
            }
        }
    }

    private static float smoothStep(float var0, float var1, float progress) {
        float clamped = MathHelper.clamp((progress - var0) / (var1 - var0), 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private void drawEffects(float glomalAnim) {
        int color = ColorUtil.client();

        for (int j = this.list6.size() - 1; j >= 0; j--) {
            ClickGuiScreen.Inner_ca inner = this.list6.get(j);
            float progress = inner.progress();
            if (progress >= 1.0F) {
                this.list6.remove(j);
            } else {
                float f1 = smoothStep(0.0F, 0.15F, progress) * (1.0F - smoothStep(0.6F, 1.0F, progress));
                float alpha = f1 * glomalAnim;
                if (!(alpha < 0.004F)) {
                    if (inner.ring) {
                        float f3 = 1.0F - (1.0F - progress) * (1.0F - progress) * (1.0F - progress);
                        float f4 = inner.maxRadius * f3 * S;
                        if (!(f4 < 0.4F)) {
                            float thickness = 1.2F + 2.4F * (1.0F - f3);
                            Draw.outline(
                                inner.x - f4,
                                inner.y - f4,
                                f4 * 2.0F,
                                f4 * 2.0F,
                                thickness,
                                ColorUtil.replAlpha(color, alpha * 0.85F),
                                Math.max(0.01F, f4 - 0.01F)
                            );
                        }
                    } else {
                        float centerX = inner.x
                            + (float)Math.sin((double)progress * Math.PI * 2.0 + (double)inner.phase) * inner.sway * S;
                        float centerY = inner.y - inner.drift * progress * S;
                        float radius = inner.size * S;
                        Draw.glow(centerX - radius, centerY - radius, radius * 2.0F, radius * 2.0F, ColorUtil.replAlpha(color, alpha * 0.55F), radius, radius * 3.0F, 0.9F);
                        Draw.circle(centerX, centerY, radius, ColorUtil.replAlpha(ColorUtil.interpolate(color, -1, 0.55), alpha));
                    }
                }
            }
        }
    }

    private void finishClosing() {
        if (this.exit && (this.glomalAnim.isFinished() || this.glomalAnim.get() <= 0.02F)) {
            this.close();
            GuiMusic.stop();
            this.exit = false;
        }
    }

    public void renderOverlay(DrawContext context, RenderTickCounter renderTickCounter) {
        int width = (int)((float)mc.getWindow().getScaledWidth() / this.scaleFactor());
        int height = (int)((float)mc.getWindow().getScaledHeight() / this.scaleFactor());
        float glomalAnim = this.glomalAnim.get();
        if (context != null) {
            context.getMatrices().pushMatrix();
        }

        if (this.isEffectEnabled("Gray background")) {
            this.grayscalePipeline.draw(glomalAnim);
        }

        if (this.isEffectEnabled("Dim the background")) {
            Unnamed_Ddm.Inner_et.texture(
                Identifier.of("client", "textures/frame/background.png"), 0.0F, 0.0F, (float)width, (float)height, ColorUtil.multAlpha(ColorUtil.client(), glomalAnim)
            );
        }

        if (this.isEffectEnabled("Particles")) {
            this.spawnEffect(width, height);
            this.drawEffects(glomalAnim);
        } else if (!this.list6.isEmpty()) {
            this.list6.clear();
        }

        S = this.clickGuiWindow == null ? 1.0F : this.clickGuiWindow.scale();
        this.clickGuiWindow.render(width, height, (float)this.lastMouseX, (float)this.lastMouseY, glomalAnim);
        Decorations.Hovered hovered = this.hovered2;
        if (hovered == null && !this.clickGuiWindow.contains((float)this.lastMouseX, (float)this.lastMouseY) && !InputOverlay.isActive()) {
            hovered = Decorations.at((float)width, (float)height, (float)this.lastMouseX, (float)this.lastMouseY);
        }

        Decorations.render((float)width, (float)height, 1.0F, hovered);
        Render2D.endOverlay();
        if (context != null) {
            context.getMatrices().popMatrix();
        }
    }

    public void render(DrawContext context, int var2, int var3, float var4) {
        this.finishClosing();
        if (this.client == null || this.client.currentScreen == this) {
            this.glomalAnim.update();
            this.lastMouseX = (double)((float)var2 / this.scaleFactor());
            this.lastMouseY = (double)((float)var3 / this.scaleFactor());
            Render2D.beginOverlay();
            this.renderOverlay(context, null);
        }
    }

    public boolean keyPressed(KeyInput keyInput) {
        int i = keyInput.key();
        if (this.exit) {
            return true;
        } else if (InputOverlay.isActive()) {
            if (i == 256) {
                InputOverlay.onEsc();
            }

            return true;
        } else if (i == 256) {
            boolean handleEscape = this.clickGuiWindow.handleEscape();
            System.out.println("[EscDebug] Menu.keyPressed ESC consumed=" + handleEscape);
            if (!handleEscape) {
                this.exitGui();
            }

            return true;
        } else if (this.clickGuiWindow.keyPressed(i)) {
            return true;
        } else {
            ClickGui clickGui = Client.get() != null ? Client.get().moduleManager().get(ClickGui.class) : null;
            int j = clickGui != null ? clickGui.getKey() : -1;
            if ((j <= 0 || i != j) && i != 344) {
                return super.keyPressed(keyInput);
            } else {
                if (System.currentTimeMillis() - this.lastTime12 > 300L) {
                    this.exitGui();
                }

                return true;
            }
        }
    }

    public boolean charTyped(CharInput charInput) {
        if (this.exit) {
            return true;
        } else {
            return this.clickGuiWindow.charTyped(charInput) ? true : super.charTyped(charInput);
        }
    }

    public boolean mouseDragged(Click click, double var2, double var4) {
        if (this.exit) {
            return true;
        } else {
            Click click2 = this.scaleClick(click);
            float lastMouseX = (float)click2.x();
            float lastMouseY = (float)click2.y();
            if (this.hovered2 != null) {
                int halfFramebufferWidth = (int)((float)mc.getWindow().getScaledWidth() / this.scaleFactor());
                int halfFramebufferHeight = (int)((float)mc.getWindow().getScaledHeight() / this.scaleFactor());
                Decorations.move(this.hovered2, lastMouseX - this.lastMouseX2, lastMouseY - this.lastMouseY2, (float)halfFramebufferWidth, (float)halfFramebufferHeight);
                this.lastMouseX2 = lastMouseX;
                this.lastMouseY2 = lastMouseY;
                return true;
            } else {
                return this.clickGuiWindow.mouseDragged(lastMouseX, lastMouseY) ? true : super.mouseDragged(click, var2, var4);
            }
        }
    }

    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        if (this.exit) {
            return true;
        } else if (InputOverlay.isActive()) {
            return true;
        } else {
            float lastMouseX = (float)(var1 / (double)this.scaleFactor());
            float lastMouseY = (float)(var3 / (double)this.scaleFactor());
            if (!this.clickGuiWindow.contains(lastMouseX, lastMouseY)) {
                int halfFramebufferWidth = (int)((float)mc.getWindow().getScaledWidth() / this.scaleFactor());
                int halfFramebufferHeight = (int)((float)mc.getWindow().getScaledHeight() / this.scaleFactor());
                Decorations.Hovered hovered = Decorations.at((float)halfFramebufferWidth, (float)halfFramebufferHeight, lastMouseX, lastMouseY);
                if (hovered != null) {
                    Decorations.resize(hovered, var7);
                    UiSoundPlayer.scroll();
                    return true;
                }
            }

            this.clickGuiWindow.scroll(lastMouseX, lastMouseY, var7);
            return true;
        }
    }

    public void renderBackground(DrawContext context, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click click, boolean var2) {
        if (this.exit) {
            return true;
        } else {
            Click click2 = this.scaleClick(click);
            float lastMouseX = (float)click2.x();
            float lastMouseY = (float)click2.y();
            this.lastMouseX = (double)lastMouseX;
            this.lastMouseY = (double)lastMouseY;
            if (InputOverlay.isActive()) {
                return true;
            } else {
                int halfFramebufferWidth = (int)((float)mc.getWindow().getScaledWidth() / this.scaleFactor());
                int halfFramebufferHeight = (int)((float)mc.getWindow().getScaledHeight() / this.scaleFactor());
                if (click2.button() == 0 && !this.clickGuiWindow.contains(lastMouseX, lastMouseY)) {
                    this.hovered2 = Decorations.at((float)halfFramebufferWidth, (float)halfFramebufferHeight, lastMouseX, lastMouseY);
                    if (this.hovered2 != null) {
                        this.lastMouseX2 = lastMouseX;
                        this.lastMouseY2 = lastMouseY;
                        UiSoundPlayer.sliderGrab();
                        return true;
                    }
                }

                boolean flag = this.clickGuiWindow.mouseClicked(halfFramebufferWidth, halfFramebufferHeight, click2, var2);
                return flag || super.mouseClicked(click, var2);
            }
        }
    }

    public boolean mouseReleased(Click click) {
        if (click.button() == 0 && this.hovered2 != null) {
            this.hovered2 = null;
            Decorations.save();
            UiSoundPlayer.sliderRelease();
        }

        this.clickGuiWindow.mouseReleased(click.button());
        return super.mouseReleased(click);
    }

    public void init() {
        instance = this;
        this.exit = false;
        if (this.clickGuiWindow == null) {
            ClickGuiWindow.create();
        }

        this.clickGuiWindow = ClickGuiWindow.get();
        this.clickGuiWindow.releaseInput();
        this.lastTime12 = System.currentTimeMillis();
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
        this.hovered2 = null;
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

        public Inner_ca(float x, float y, boolean ring) {
            this.x = x;
            this.y = y;
            this.ring = ring;
            this.maxRadius = 12.0F + (float)Math.random() * 10.0F;
            this.size = 1.1F + (float)Math.random() * 1.4F;
            this.lifeMs = ring ? 1500.0F + (float)Math.random() * 700.0F : 3200.0F + (float)Math.random() * 2200.0F;
            this.drift = 40.0F + (float)Math.random() * 60.0F;
            this.sway = 4.0F + (float)Math.random() * 8.0F;
            this.phase = (float)(Math.random() * Math.PI * 2.0);
        }

        public float progress() {
            return (float)(System.currentTimeMillis() - this.born) / this.lifeMs;
        }
    }
}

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
    private static final float FLOAT_VALUE = 1.4F;
    private static final float FLOAT_VALUE_2 = 43.0F;
    private static final float FLOAT_VALUE_3 = 22.0F;
    private static final float FLOAT_VALUE_4 = 550.0F - 22.0F * (float)ClickGuiSidebar.Mode_ey.values().length - 6.0F;
    private static final float FLOAT_VALUE_5 = 170.0F;
    private static final float FLOAT_VALUE_6 = 20.0F;
    private static final float FLOAT_VALUE_7 = 26.0F;
    private static final Category[] CATEGORYS = new Category[]{Category.COMBAT, Category.MOVEMENT, Category.RENDER, Category.PLAYER, Category.OTHER};
    private final ModuleSettingsPage moduleSettingsPage = new ModuleSettingsPage();
    private final float[] floatValues = new float[CATEGORYS.length + ClickGuiSidebar.Mode_ey.values().length];
    private final Spring spring = new Spring(43.0, 0.42, 0.86);
    private final Spring spring2 = new Spring(103.0, 0.24, 0.86);
    private final Spring spring3 = new Spring((double)(550.0F - 22.0F * (float)ClickGuiSidebar.Mode_ey.values().length), 0.42, 0.86);
    private final Spring spring4 = new Spring((double)(550.0F - 22.0F * (float)(ClickGuiSidebar.Mode_ey.values().length - 1)), 0.24, 0.86);
    private final Spring spring5 = new Spring(0.0, 0.4, 0.8);
    private final Spring spring6 = new Spring(0.0, 0.24, 1.0);
    private final Spring spring7 = new Spring(0.0, 0.38, 0.9);
    private FramePage framePage = this.moduleSettingsPage;
    private Category category = Category.RENDER;
    private String text = "";
    private boolean flag;
    private boolean flag2;
    private float floatValue;
    private float floatValue2;
    private int intValue = 1;
    private long longValue;

    public ClickGuiSidebar(ClickGuiWindow var1) {
        super(var1);
    }

    @Override
    public float width() {
        return 560.0F;
    }

    @Override
    public void releaseInput() {
        this.framePage.blur();
        this.moduleSettingsPage.cancelBinding();
        ClickGuiScreen.searchActive = false;
        this.flag = false;
        this.flag2 = false;
        this.spring6.snap(0.0);
        this.spring5.snap(this.text.isEmpty() ? 0.0 : 1.0);
        this.frameTime = 0L;
        this.window = null;
    }

    private boolean priv_jpz(float var1, float var2) {
        int i = this.priv_lpy();
        boolean flagx = this.priv_vpy();

        for (int j = 0; j < CATEGORYS.length; j++) {
            if (this.priv_npy(j).contains(var1, var2)) {
                if (this.framePage != this.moduleSettingsPage || this.category != CATEGORYS[j] || flagx) {
                    if (flagx) {
                        this.priv_dpz();
                    }

                    this.category = CATEGORYS[j];
                    this.priv_cpz(this.moduleSettingsPage, i, j);
                    UiSoundPlayer.category(j, CATEGORYS.length);
                }

                return true;
            }
        }

        ClickGuiSidebar.Mode_ey[] aclickguisidebar$mode_ey = ClickGuiSidebar.Mode_ey.values();

        for (int k = 0; k < aclickguisidebar$mode_ey.length; k++) {
            if (this.priv_npy(CATEGORYS.length + k).contains(var1, var2)) {
                FramePage framepage = this.priv_tpz(aclickguisidebar$mode_ey[k]);
                if (this.framePage != framepage || flagx) {
                    this.text = "";
                    ClickGuiScreen.searchActive = false;
                    this.priv_cpz(framepage, i, CATEGORYS.length + k);
                    UiSoundPlayer.category(CATEGORYS.length + k, CATEGORYS.length + aclickguisidebar$mode_ey.length);
                }

                return true;
            }
        }

        return false;
    }

    private WindowFrame priv_npy(int var1) {
        float f = 18.0F;
        return var1 < CATEGORYS.length
            ? priv_gpy(this.window, this.priv_ppy(var1), f - 12.0F, this.priv_fpy(var1), 24.0F)
            : priv_gpy(this.window, priv_wpy(var1 - CATEGORYS.length), f - 12.0F, 22.0F, 24.0F);
    }

    private static WindowFrame priv_gpy(WindowFrame var0, float var1, float var2, float var3, float var4) {
        float f = var0.w() / 560.0F;
        return new WindowFrame(var0.x() + var1 * f, var0.y() + var2 * f, var3 * f, var4 * f);
    }

    private void priv_bpz(float var1, float var2, float var3, float var4, float var5) {
        float f = this.scale();
        WindowFrame windowframe = this.priv_ypy();
        float f1 = windowframe.cy();
        float f2 = Math.clamp(var5, 0.0F, 1.0F);
        float f3 = Math.clamp((var5 - 0.35F) * 2.0F, 0.0F, 1.0F);
        boolean flagx = windowframe.contains(var1, var2);
        this.floatValue = this.floatValue + ((flagx ? 1.0F : 0.0F) - this.floatValue) * var4;
        float f4 = Math.clamp(this.spring6.setOwner(ClickGuiScreen.searchActive ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        float f5 = this.floatValue * (1.0F - f2);
        ScrollBar.card(windowframe, ScrollBar.mix(285212671, 536870911, f5), ScrollBar.mix(352321535, ScrollBar.accent(), 0.85F * f4 * f3), f, var3);
        Unnamed_Dcx.draw("I", windowframe.x() + 10.5F * f, f1, 9.5F * f, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, Math.max(f5, f3 * 0.5F)), var3));
        float f6 = var3 * f3;
        float f7 = windowframe.x() + 19.0F * f;
        float f8 = 8.4F * f;
        if (this.text.isEmpty()) {
            ScrollBar.label(
                FontRegistry.sf_medium,
                "Search",
                f7 + 2.5F * f * f4,
                f1,
                f8,
                windowframe.right() - f7,
                ScrollBar.tint(ScrollBar.mix(ScrollBar.mix(-1962934273, -1, f5), 1728053247, f4), var3)
            );
        }

        if (!(f3 < 0.01F)) {
            float f9 = windowframe.w() - 39.0F * f;
            if (!this.text.isEmpty()) {
                float f10 = FontRegistry.sf_medium.getWidth(this.text, f8);
                if (ClickGuiScreen.searchActive && this.flag2) {
                    Draw.rect(f7, f1 - 5.5F * f, Math.min(f9, f10), 11.0F * f, ScrollBar.tint(ScrollBar.accent(), f6 * 0.3F), 2.0F * f);
                }

                float f11 = ScrollBar.capY(FontRegistry.sf_medium, f1, f8);
                if (f10 > f9) {
                    FontRegistry.sf_medium.drawFadingTextReverse(this.text, f7, f11, f9, ScrollBar.tint(-1, f6), f8);
                } else {
                    float f12 = Math.clamp(1.0F - (float)(System.nanoTime() - this.longValue) / 1.6E8F, 0.0F, 1.0F);
                    f12 *= f12;
                    int i = this.text.offsetByCodePoints(this.text.length(), -1);
                    String s = this.text.substring(0, i);
                    FontRegistry.sf_medium.draw(s, f7, f11, f8, ScrollBar.tint(-1, f6));
                    FontRegistry.sf_medium
                        .draw(
                            this.text.substring(i),
                            f7 + FontRegistry.sf_medium.getWidth(s, f8),
                            f11 - f12 * 1.8F * f,
                            f8,
                            ScrollBar.tint(ScrollBar.mix(-1, ScrollBar.accent(), f12 * 0.6F), f6)
                        );
                }
            }

            if (ClickGuiScreen.searchActive && !this.flag2) {
                float f13 = f7 + Math.min(f9, FontRegistry.sf_medium.getWidth(this.text, f8)) + 0.8F * f;
                float f14 = (float)(Math.sin((double)System.nanoTime() / 1.8E8) * 0.5 + 0.5);
                Draw.rect(f13, f1 - 5.0F * f, 0.8F * f, 10.0F * f, ScrollBar.tint(ScrollBar.accent(), f6 * (0.3F + 0.7F * f14)), 0.4F * f);
            }

            WindowFrame windowframe1 = this.priv_aapy();
            this.floatValue2 = this.floatValue2 + ((windowframe1.contains(var1, var2) ? 1.0F : 0.0F) - this.floatValue2) * var4;
            Unnamed_Dcx.draw("#38", windowframe1.cx(), f1, 9.0F * f, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, this.floatValue2), f6));
        }
    }

    private static float priv_wpy(int var0) {
        return 550.0F - 22.0F * (float)(ClickGuiSidebar.Mode_ey.values().length - var0);
    }

    private int priv_lpy() {
        if (this.framePage == this.moduleSettingsPage) {
            return priv_mpy(this.category);
        } else {
            ClickGuiSidebar.Mode_ey[] aclickguisidebar$mode_ey = ClickGuiSidebar.Mode_ey.values();

            for (int i = 0; i < aclickguisidebar$mode_ey.length; i++) {
                if (this.priv_tpz(aclickguisidebar$mode_ey[i]) == this.framePage) {
                    return CATEGORYS.length + i;
                }
            }

            return 0;
        }
    }

    private void priv_dpz() {
        this.priv_rpz("");
        ClickGuiScreen.searchActive = false;
    }

    private void priv_opy(float var1, float var2, float var3, float var4, float var5) {
        float f = this.spring7.setOwner(0.0).getFloat();
        float f1 = var4 * Math.clamp(1.0F - Math.abs(f) * 1.1F, 0.0F, 1.0F);
        float f2 = f * 26.0F * (float)this.intValue * var3;
        WindowFrame windowframe = new WindowFrame(this.window.x() + f2, this.window.y(), this.window.w(), this.window.h());
        WindowFrame windowframe1 = priv_gpy(windowframe, 10.0F, 36.0F, 540.0F, 32.0F);
        float f3 = 177.33333F;
        float f4 = 68.0F;
        float f5 = 358.0F - f4 - 10.0F;
        WindowFrame windowframe2 = priv_gpy(windowframe, 10.0F, f4, this.framePage.sidePanel() ? f3 * 2.0F + 4.0F : 540.0F, f5);
        WindowFrame windowframe3 = priv_gpy(windowframe, 10.0F + (f3 + 4.0F) * 2.0F, f4, f3, f5);
        RenderStateGuard.enable(this.window.x(), this.window.y() + 36.0F * var3, this.window.w(), this.window.h() - 36.0F * var3);
        if (this.framePage != this.moduleSettingsPage) {
            ScrollBar.label(
                FontRegistry.sf_bold, this.framePage.title(), windowframe1.x() + var3, windowframe1.cy(), 10.4F * var3, 140.0F * var3, ScrollBar.tint(-1, f1)
            );
            if (this.framePage.sidePanel()) {
                ScrollBar.panel(windowframe3, 0.0F, 0.0F, var3, f1);
            }
        }

        this.framePage.render(windowframe, windowframe2, windowframe3, windowframe1, var1, var2, var3, f1, var5);
        RenderStateGuard.disable();
    }

    private boolean priv_vpy() {
        return ClickGuiScreen.searchActive || !this.text.isEmpty();
    }

    private float priv_fpy(int var1) {
        float f = 33.0F + FontRegistry.sf_bold.getWidth(CATEGORYS[var1].getName(), 9.0F);
        return f + (26.0F - f) * Math.clamp(this.spring5.getFloat(), 0.0F, 1.0F);
    }

    private void priv_apz(Spring var1, Spring var2, float var3, float var4, float var5, float var6) {
        float f = this.scale();
        float f1 = var1.configure((double)var3 > var1.get() ? 0.42 : 0.24, 0.86).setOwner((double)var3).getFloat();
        float f2 = var2.configure((double)(var3 + var4) > var2.get() ? 0.24 : 0.42, 0.86).setOwner((double)(var3 + var4)).getFloat();
        if (!(var6 < 0.002F)) {
            ScrollBar.lift(this.window.x() + f1 * f, var5 - 12.0F * f, Math.max(4.0F, f2 - f1) * f, 24.0F * f, 7.0F * f, 1.0F, var6);
        }
    }

    private void priv_kpz() {
        if (this.framePage != this.moduleSettingsPage) {
            this.priv_cpz(this.moduleSettingsPage, this.priv_lpy(), priv_mpy(this.category));
        }

        if (!ClickGuiScreen.searchActive) {
            UiSoundPlayer.editStart();
        }

        ClickGuiScreen.searchActive = true;
        this.flag2 = false;
    }

    private FramePage priv_tpz(ClickGuiSidebar.Mode_ey var1) {
        return (FramePage)(switch (var1) {
            case FRIENDS -> this.friends;
            case CONFIGS -> this.configs;
            case THEMES -> this.themes;
            case COSMETICS -> this.cosmetics;
            case SETTINGS -> this.settings;
        });
    }

    private void priv_hpz(int var1) {
        this.flag = false;
        boolean flagx = FramePage.controlDown();
        if (flagx && var1 == 65) {
            this.flag2 = !this.text.isEmpty();
        } else if (flagx && var1 == 86) {
            this.priv_qpz(MinecraftClient.getInstance().keyboard.getClipboard().replaceAll("[\\p{Cntrl}]", ""));
        } else {
            switch (var1) {
                case 256:
                    if (this.text.isEmpty()) {
                        ClickGuiScreen.searchActive = false;
                    } else {
                        this.priv_dpz();
                        UiSoundPlayer.searchClear();
                    }

                    this.flag2 = false;
                    break;
                case 257:
                case 335:
                    ClickGuiScreen.searchActive = false;
                    this.flag2 = false;
                    this.moduleSettingsPage.scope(this.category, this.text, this::priv_dpz);
                    this.moduleSettingsPage.activateSearchResult();
                    break;
                case 259:
                case 261:
                    if (this.text.isEmpty()) {
                        return;
                    }

                    if (this.flag2 || flagx) {
                        this.priv_rpz("");
                    } else if (var1 == 259) {
                        this.priv_rpz(this.text.substring(0, this.text.offsetByCodePoints(this.text.length(), -1)));
                    }

                    UiSoundPlayer.erase();
            }
        }
    }

    private static int priv_mpy(Category var0) {
        for (int i = 0; i < CATEGORYS.length; i++) {
            if (CATEGORYS[i] == var0) {
                return i;
            }
        }

        return 0;
    }

    private WindowFrame priv_aapy() {
        WindowFrame windowframe = this.priv_ypy();
        float f = this.scale();
        return new WindowFrame(windowframe.right() - 20.0F * f, windowframe.y(), 20.0F * f, windowframe.h());
    }

    private WindowFrame priv_ypy() {
        float f = 26.0F + FontRegistry.sf_medium.getWidth("Search", 8.4F);
        float f1 = f + (170.0F - f) * this.spring5.getFloat();
        return priv_gpy(this.window, FLOAT_VALUE_4 - f1, 8.0F, f1, 20.0F);
    }

    private void priv_qpz(String var1) {
        String s = this.flag2 ? "" : this.text;
        int i = 60 - s.codePointCount(0, s.length());
        int j = Math.min(i, var1.codePointCount(0, var1.length()));
        if (j >= 1) {
            this.priv_rpz(s + var1.substring(0, var1.offsetByCodePoints(0, j)));
            this.longValue = System.nanoTime();
            UiSoundPlayer.type();
        }
    }

    private void priv_bbpy(float var1, float var2, float var3, float var4) {
        float f = this.scale();
        float f1 = this.window.y() + 18.0F * f;
        boolean flagx = this.priv_vpy();
        int i = this.priv_lpy();
        float f2 = this.spring5.setOwner(flagx ? 1.0 : 0.0).getFloat();
        float f3 = Math.clamp(1.0F - f2 * 2.2F, 0.0F, 1.0F);
        this.logo(this.window.x() + 10.0F * f, f1, 23.0F * f, false, ScrollBar.tint(-1, var3));

        for (int j = 0; j < this.floatValues.length; j++) {
            this.floatValues[j] = this.floatValues[j] + ((this.priv_npy(j).contains(var1, var2) ? 1.0F : 0.0F) - this.floatValues[j]) * var4;
        }

        float f4 = Math.clamp(f2, 0.0F, 1.0F);
        int k = Math.min(i, CATEGORYS.length - 1);
        this.priv_apz(this.spring, this.spring2, this.priv_ppy(k), this.priv_fpy(k), f1, var3 * f3 * (i < CATEGORYS.length ? 0.13F : 0.0F));

        for (int l = 0; l < CATEGORYS.length; l++) {
            WindowFrame windowframe = this.priv_npy(l);
            boolean flag1 = l == i && !flagx;
            int i1 = flag1 ? -1 : ScrollBar.mix(-1962934273, -1, 0.6F * this.floatValues[l]);
            ScrollBar.accentIcon(
                ModuleIcons.categoryIcon(CATEGORYS[l]), windowframe.x() + (14.5F - 1.5F * f4) * f, f1, 12.0F * f, i1, flag1 ? 1.0F : 0.0F, var3
            );
            if (f3 > 0.004F) {
                ScrollBar.label(
                    FontRegistry.sf_bold,
                    CATEGORYS[l].getName(),
                    windowframe.x() + 25.0F * f,
                    f1,
                    9.0F * f,
                    windowframe.w() - 25.0F * f,
                    ScrollBar.tint(i1, var3 * f3)
                );
            }
        }

        if (i >= CATEGORYS.length) {
            this.priv_apz(this.spring3, this.spring4, priv_wpy(i - CATEGORYS.length), 22.0F, f1, var3 * 0.13F);
        } else {
            this.spring3.snap((double)priv_wpy(0));
            this.spring4.snap((double)(priv_wpy(0) + 22.0F));
        }

        ClickGuiSidebar.Mode_ey[] aclickguisidebar$mode_ey = ClickGuiSidebar.Mode_ey.values();

        for (int j1 = 0; j1 < aclickguisidebar$mode_ey.length; j1++) {
            int k1 = CATEGORYS.length + j1;
            WindowFrame windowframe1 = this.priv_npy(k1);
            boolean flag2x = k1 == i;
            ScrollBar.accentIcon(
                aclickguisidebar$mode_ey[j1].icon,
                windowframe1.cx(),
                f1,
                12.0F * f,
                ScrollBar.mix(-1962934273, -1, 0.6F * this.floatValues[k1]),
                flag2x ? 1.0F : 0.0F,
                var3
            );
        }

        this.priv_bpz(var1, var2, var3, var4, f2);
    }

    private void priv_cpz(FramePage var1, int var2, int var3) {
        this.framePage.blur();
        this.intValue = var3 >= var2 ? 1 : -1;
        this.spring7.snap(1.0);
        this.framePage = var1;
        var1.opened();
    }

    private void priv_rpz(String var1) {
        this.flag2 = false;
        this.text = var1;
    }

    @Override
    public void render(int var1, int var2, float var3, float var4, float var5) {
        if (!(var5 <= 0.001F)) {
            float f = this.frame(var1, var2);
            float f1 = this.scale();
            float f2 = Math.clamp(var5, 0.0F, 1.0F);
            this.window = new WindowFrame(this.x(), this.y() - (1.0F - f2) * 10.0F * f1, this.windowWidth(), this.windowHeight());
            Batch2D.flushPending();
            ScrollBar.updateSurface();
            ScrollBar.glass(this.window, f1, f2);
            ScrollBar.lift(this.window.x(), this.window.y() + 35.7F * f1, this.window.w(), 0.6F * f1, 0.0F, 0.09F, f2);
            this.moduleSettingsPage.scope(this.category, this.text, this::priv_dpz);
            this.priv_bbpy(var3, var4, f2, f);
            this.priv_opy(var3, var4, f1, f2, f);
            Batch2D.flushPending();
            ThemeInfectAnimation.render();
        }
    }

    @Override
    public float height() {
        return 358.0F;
    }

    @Override
    public boolean mouseClicked(Click var1) {
        if (this.window == null) {
            return false;
        } else {
            float f = (float)var1.x();
            float f1 = (float)var1.y();
            int i = var1.button();
            if (this.framePage == this.moduleSettingsPage && this.moduleSettingsPage.binding() && i >= 2) {
                return this.moduleSettingsPage.mouseClicked(f, f1, i);
            } else if (!this.priv_ypy().contains(f, f1)) {
                if (ClickGuiScreen.searchActive) {
                    ClickGuiScreen.searchActive = false;
                    this.flag2 = false;
                }

                if (i == 0 && this.priv_jpz(f, f1)) {
                    return true;
                } else {
                    return this.framePage.mouseClicked(f, f1, i) ? true : this.window.contains(f, f1);
                }
            } else {
                if (this.priv_vpy() && this.priv_aapy().contains(f, f1)) {
                    this.priv_dpz();
                    UiSoundPlayer.searchClear();
                } else if (i == 0) {
                    this.priv_kpz();
                }

                return true;
            }
        }
    }

    @Override
    public boolean mouseDragged(float var1, float var2) {
        return this.framePage.mouseDragged(var1, var2);
    }

    @Override
    public boolean wantsKeyboard() {
        return ClickGuiScreen.searchActive || this.framePage.wantsKeyboard();
    }

    @Override
    public void mouseReleased(int var1) {
        this.framePage.mouseReleased(var1);
    }

    @Override
    public void onConfigLoaded() {
        this.moduleSettingsPage.configLoaded();
    }

    private float priv_ppy(int var1) {
        float f = 43.0F;

        for (int i = 0; i < var1; i++) {
            f += this.priv_fpy(i);
        }

        return f;
    }

    @Override
    public float maxScale() {
        return 1.4F;
    }

    @Override
    public boolean charTyped(CharInput var1) {
        if (!var1.isValidChar()) {
            return false;
        } else if (ClickGuiScreen.searchActive) {
            if (this.flag) {
                this.flag = false;
                if ("/".equals(var1.asString())) {
                    return true;
                }
            }

            this.priv_qpz(var1.asString());
            return true;
        } else if (this.framePage.wantsKeyboard()) {
            return this.framePage.charTyped(var1);
        } else {
            String s = var1.asString();
            if (!s.isEmpty() && Character.isLetterOrDigit(s.codePointAt(0))) {
                this.priv_kpz();
                this.priv_qpz(s);
                return true;
            } else {
                return this.framePage.charTyped(var1);
            }
        }
    }

    @Override
    public boolean keyPressed(int var1) {
        if (ClickGuiScreen.searchActive) {
            this.priv_hpz(var1);
            return true;
        } else if (this.framePage.wantsKeyboard()) {
            return this.framePage.keyPressed(var1);
        } else if (var1 == 256 && !this.text.isEmpty()) {
            this.priv_dpz();
            UiSoundPlayer.searchClear();
            return true;
        } else if (var1 == 47) {
            this.priv_kpz();
            this.flag = true;
            return true;
        } else {
            return this.framePage.keyPressed(var1);
        }
    }

    @Override
    public void scroll(float var1, float var2, double var3) {
        if (this.window != null) {
            this.framePage.scroll(var1, var2, (float)var3);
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

        private Mode_ey(String var3) {
            this.icon = var3;
        }
    }
}

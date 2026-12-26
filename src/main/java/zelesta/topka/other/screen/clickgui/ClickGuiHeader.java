package zelesta.topka.other.screen.clickgui;

import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.gui.Click;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import zelesta.engine.Client;
import zelesta.hud.anim.Spring;
import zelesta.hud.gui.ModuleToast;
import zelesta.hud.render.CustomPictures;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.other.theme.ThemeInfectAnimation;
import zelesta.topka.other.utils.other.ProfileUtil;
import zelesta.topka.other.utils.render.Batch2D;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ClickGuiHeader extends ClickGuiLayout {
    private static final float FLOAT_VALUE = 594.0F;
    private static final float FLOAT_VALUE_2 = 380.0F;
    private static final float FLOAT_VALUE_3 = 128.0F;
    private static final float FLOAT_VALUE_4 = 36.5F;
    private static final float FLOAT_VALUE_5 = 133.0F;
    private static final float FLOAT_VALUE_6 = 8.6F;
    private static final float FLOAT_VALUE_7 = 1.32F;
    private static final float FLOAT_VALUE_8 = 20.7F;
    private static final float FLOAT_VALUE_9 = 18.7F;
    private static final float FLOAT_VALUE_10 = 347.0F;
    private static final float FLOAT_VALUE_11 = 27.0F;
    private static final float FLOAT_VALUE_12 = 42.0F;
    private static final float FLOAT_VALUE_13 = 316.0F;
    private static final int INT_VALUE = 8;
    private static final float FLOAT_VALUE_14 = 16.0F;
    private static final Category[] CATEGORYS = new Category[]{Category.COMBAT, Category.MOVEMENT, Category.RENDER, Category.PLAYER, Category.OTHER};
    private final ModulesPage modulesPage = new ModulesPage();
    private final float[] floatValues = new float[CATEGORYS.length + ClickGuiHeader.Mode_gc.values().length];
    private final float[] floatValues2 = new float[CATEGORYS.length + ClickGuiHeader.Mode_gc.values().length];
    private final Spring spring = new Spring(0.0, 0.31, 1.0);
    private FramePage framePage = this.modulesPage;
    private Category category = Category.RENDER;
    private String text = "";
    private boolean flag;
    private boolean flag2;
    private float floatValue;
    private float floatValue2;
    private float floatValue3 = -1.0F;
    private long longValue;
    private final Spring spring2 = new Spring(0.0, 0.31, 1.0);
    private boolean flag3;
    private float floatValue4;
    private float floatValue5;
    private boolean flag4;
    private float floatValue6;
    private float floatValue7;
    private String text2;
    private float floatValue8 = 1.0F;

    public ClickGuiHeader(ClickGuiWindow var1) {
        super(var1);
    }

    @Override
    public boolean contains(float var1, float var2) {
        return super.contains(var1, var2)
            || this.window != null
                && (this.flag4 && this.priv_bbqa().contains(var1, var2) || this.flag3 && this.priv_cqb(this.priv_tqb().size()).contains(var1, var2));
    }

    @Override
    public float width() {
        return 594.0F;
    }

    @Override
    public void releaseInput() {
        this.framePage.blur();
        this.modulesPage.cancelBinding();
        ClickGuiScreen.searchActive = false;
        this.flag = false;
        this.flag2 = false;
        this.flag4 = this.flag3 = false;
        this.floatValue6 = this.floatValue4 = this.floatValue = 0.0F;
        this.spring.snap(0.0);
        this.spring2.snap(0.0);
        this.frameTime = 0L;
        this.window = null;
    }

    private void priv_pqa(float var1) {
        float f = this.scale();
        int i = ScrollBar.tint(234881023, var1);
        Draw.rect(this.window.x() + 128.0F * f, this.window.y(), 0.55F * f, this.window.h(), i);
        Draw.rect(
            this.window.x() + 128.0F * f,
            this.window.y() + 36.5F * f,
            (this.framePage != this.friends && this.framePage != this.themes ? 466.0F : 288.0F) * f,
            0.55F * f,
            i
        );
        if (this.framePage.sidePanel()) {
            Draw.rect(this.window.x() + 416.0F * f, this.window.y(), 0.55F * f, this.window.h(), i);
        }
    }

    private void priv_kqb(float var1, float var2, float var3, float var4) {
        float f = this.scale();
        float f1 = 24.834438F * f;
        float f2 = 7.0F * f;
        float f3 = 12.4F * f;
        float f4 = f1 + f2 + FontRegistry.sf_bold.getWidth("Zelesta", f3);
        float f5 = this.window.x() + (128.0F * f - f4) / 2.0F;
        float f6 = this.window.y() + 17.0F * f;
        this.logo(f5, f6, f1, false, ScrollBar.tint(-1, var3));
        ScrollBar.label(FontRegistry.sf_bold, "Zelesta", f5 + f1 + f2, f6, f3, f4, ScrollBar.tint(-1, var3));
        this.priv_rqb(var1, var2, var3, var4);
        this.priv_dqb("MODULES", 64.0F, Integer.toString(this.modulesPage.grid().total()), var3);

        for (int i = 0; i < CATEGORYS.length; i++) {
            Category categoryx = CATEGORYS[i];
            this.priv_qqb(
                this.priv_nqa(i),
                i,
                categoryx.getName(),
                ModuleIcons.categoryIcon(categoryx),
                Integer.toString(this.modulesPage.grid().count(categoryx)),
                this.framePage == this.modulesPage && this.text.isBlank() && this.category == categoryx,
                var1,
                var2,
                var3,
                var4
            );
        }

        this.priv_dqb("MANAGER", 184.0F, null, var3);
        ClickGuiHeader.Mode_gc[] aclickguiheader$mode_gc = ClickGuiHeader.Mode_gc.values();

        for (int j = 0; j < aclickguiheader$mode_gc.length; j++) {
            ClickGuiHeader.Mode_gc clickguiheader$mode_gc = aclickguiheader$mode_gc[j];

            String s = switch (clickguiheader$mode_gc) {
                case FRIENDS -> Integer.toString(Client.get().friendManager().getFriends().size());
                case CONFIGS -> Integer.toString(this.configs.count());
                default -> null;
            };
            this.priv_qqb(
                this.priv_yqa(j),
                CATEGORYS.length + j,
                clickguiheader$mode_gc.label,
                clickguiheader$mode_gc.icon,
                s,
                this.framePage == this.priv_wqb(clickguiheader$mode_gc),
                var1,
                var2,
                var3,
                var4
            );
        }
    }

    private WindowFrame priv_wqa(float var1, float var2, float var3, float var4) {
        float f = this.scale();
        return new WindowFrame(this.window.x() + var1 * f, this.window.y() + var2 * f, var3 * f, var4 * f);
    }

    private void priv_sqb(WindowFrame var1, float var2, float var3) {
        float f = this.scale();
        String s = this.framePage == this.modulesPage ? (this.text.isBlank() ? this.category.getName() : "Search") : null;
        String s1 = this.framePage.title();
        String s2 = s1 + "/" + s;
        if (!s2.equals(this.text2)) {
            this.floatValue8 = this.text2 == null ? 1.0F : 0.0F;
            this.text2 = s2;
        }

        this.floatValue8 = this.floatValue8 + (1.0F - this.floatValue8) * var3;
        float f1 = 8.2F * f;
        float f2 = var1.x() + 3.0F * f;
        float f3 = var1.cy();
        String s3 = "  /  ";
        float f4 = 14.701987F * f;
        this.logo(f2, f3, f4, true, ScrollBar.tint(-419430401, var2));
        f2 += f4 + 4.5F * f;
        f2 = this.priv_eqb("Zelesta", f2, f3, f1, -1962934273, var2);
        f2 = this.priv_eqb(s3, f2, f3, f1, 1728053247, var2);
        float f5 = var2 * this.floatValue8;
        float f6 = (1.0F - this.floatValue8) * 5.0F * f;
        if (s == null) {
            this.priv_xqb(this.framePage.icon(), s1, f2 + f6, f3, f1, f5);
        } else {
            f2 = this.priv_eqb(s1, f2, f3, f1, -1962934273, var2);
            f2 = this.priv_eqb(s3, f2, f3, f1, 1728053247, var2);
            this.priv_xqb(this.text.isBlank() ? ModuleIcons.categoryIcon(this.category) : "I", s, f2 + f6, f3, f1, f5);
        }
    }

    private void priv_vqb(float var1, float var2, float var3, float var4) {
        float f = this.scale();
        WindowFrame windowframe = this.priv_bqb();
        boolean flagx = !this.flag4 && !this.flag3 && windowframe.contains(var1, var2);
        this.floatValue5 = this.floatValue5 + ((!flagx && !this.flag3 ? 0.0F : 1.0F) - this.floatValue5) * var4;
        ScrollBar.card(windowframe, ScrollBar.mix(-1946157056, 536870911, 0.15F * this.floatValue5), 0, f, var3);
        String s = this.configs.loaded();
        boolean flag1 = s != null;
        float f1 = 17.0F * f;
        WindowFrame windowframe1 = new WindowFrame(windowframe.x() + 5.0F * f, windowframe.cy() - f1 / 2.0F, f1, f1);
        ScrollBar.card(windowframe1, flag1 ? -15583194 : 285212671, flag1 ? 1079692166 : 352321535, f, var3);
        Unnamed_Dcx.draw("#15", windowframe1.cx(), windowframe1.cy(), 9.0F * f, ScrollBar.tint(flag1 ? -10826874 : -1962934273, var3));
        float f2 = windowframe1.right() + 6.0F * f;
        float f3 = windowframe.right() - 18.0F * f - f2;
        ScrollBar.label(FontRegistry.sf_bold, flag1 ? s : "No config", f2, windowframe.cy() - 4.3F * f, 8.2F * f, f3, ScrollBar.tint(-1, var3));
        String s3;
        if (flag1) {
            String s2 = this.configs.age(s).toLowerCase(Locale.ROOT);
            s3 = "Saved · " + s2;
        } else {
            s3 = "Pick one to load";
        }

        ScrollBar.label(FontRegistry.sf_regular, s3, f2, windowframe.cy() + 4.8F * f, 7.8F * f, f3, ScrollBar.tint(-1962934273, var3));
        this.priv_uqb(windowframe, this.floatValue5, var3);
    }

    private WindowFrame priv_mqa() {
        return this.priv_lqa(33.0F, 17.0F);
    }

    private WindowFrame priv_yqa(int var1) {
        return this.priv_lqa(192.0F + 20.7F * (float)var1, 18.7F);
    }

    private WindowFrame priv_aaqa() {
        return this.priv_lqa(347.0F, 27.0F);
    }

    private void priv_gqb(float var1, float var2, float var3) {
        if (this.floatValue4 >= 0.01F) {
            List list = this.priv_tqb();
            WindowFrame windowframe = this.priv_cqb(list.size());
            float f = this.priv_oqb(windowframe, this.floatValue4, var3);

            for (int i = 0; i < list.size(); i++) {
                String s = (String)list.get(i);
                this.priv_fqb(this.priv_hqb(windowframe, i), s, "#15", s.equals(this.configs.loaded()), var1, var2, f);
            }

            RenderStateGuard.disable();
        }

        if (!(this.floatValue6 < 0.01F)) {
            ProfileUtil profileutil = ProfileUtil.get();
            float f1 = this.priv_oqb(this.priv_bbqa(), this.floatValue6, var3);
            this.priv_fqb(this.priv_aqb(0), "Discord", "R", profileutil.source() == ProfileUtil.Source.DISCORD, var1, var2, f1);
            this.priv_fqb(
                this.priv_aqb(1),
                CustomPictures.busy() ? "Choosing..." : "Custom picture",
                "K",
                profileutil.source() == ProfileUtil.Source.CUSTOM,
                var1,
                var2,
                f1
            );
            RenderStateGuard.disable();
        }
    }

    private WindowFrame priv_nqa(int var1) {
        return this.priv_lqa(72.0F + 20.7F * (float)var1, 18.7F);
    }

    private WindowFrame priv_bbqa() {
        WindowFrame windowframe = this.priv_aaqa();
        float f = this.scale();
        float f1 = 38.0F * f;
        return this.onPanel() ? this.priv_jqb(windowframe, f1) : new WindowFrame(windowframe.x(), windowframe.bottom() + 4.0F * f, windowframe.w(), f1);
    }

    private WindowFrame priv_jqb(WindowFrame var1, float var2) {
        float f = this.scale();
        float f1 = this.window.bottom() + (this.onPanel() ? -4.0F : 42.0F) * f;
        return new WindowFrame(this.window.x() + 131.0F * f, Math.min(var1.y(), f1 - var2), var1.w(), var2);
    }

    private WindowFrame priv_aqb(int var1) {
        return this.priv_hqb(this.priv_bbqa(), var1);
    }

    private void priv_iqb(float var1, float var2, float var3, float var4) {
        float f = this.scale();
        WindowFrame windowframe = this.priv_aaqa();
        boolean flagx = !this.flag4 && windowframe.contains(var1, var2);
        this.floatValue7 = this.floatValue7 + ((!flagx && !this.flag4 ? 0.0F : 1.0F) - this.floatValue7) * var4;
        ScrollBar.card(windowframe, ScrollBar.mix(-1946157056, 536870911, 0.15F * this.floatValue7), 0, f, var3);
        ProfileUtil profileutil = ProfileUtil.get();
        float f1 = 17.0F * f;
        float f2 = windowframe.x() + 5.0F * f;
        float f3 = windowframe.cy() - f1 / 2.0F;
        drawAccountAvatar(profileutil, f2, f3, f1, var3, f);
        float f4 = f2 + f1 + 6.0F * f;
        float f5 = windowframe.right() - 18.0F * f - f4;
        String s = profileutil.name();
        if (s == null || s.isBlank()) {
            s = MinecraftClient.getInstance().getSession().getUsername();
        }

        ScrollBar.label(FontRegistry.sf_bold, s, f4, windowframe.cy() - 4.3F * f, 8.2F * f, f5, ScrollBar.tint(-1, var3));
        String s1 = profileutil.source() == ProfileUtil.Source.CUSTOM ? "Custom picture" : "Discord picture";
        ScrollBar.label(FontRegistry.sf_regular, s1, f4, windowframe.cy() + 4.8F * f, 7.8F * f, f5, ScrollBar.tint(-1962934273, var3));
        this.priv_uqb(windowframe, this.floatValue7, var3);
    }

    private WindowFrame priv_bqb() {
        return this.priv_lqa(316.0F, 27.0F);
    }

    private WindowFrame priv_hqb(WindowFrame var1, int var2) {
        float f = this.scale();
        return new WindowFrame(var1.x() + 3.0F * f, var1.y() + (3.0F + 16.0F * (float)var2) * f, var1.w() - 6.0F * f, 16.0F * f);
    }

    private List<String> priv_tqb() {
        List list = this.configs.entries();
        return list.subList(0, Math.min(8, list.size()));
    }

    private WindowFrame priv_cqb(int var1) {
        WindowFrame windowframe = this.priv_bqb();
        float f = this.scale();
        return this.priv_jqb(windowframe, (6.0F + 16.0F * (float)var1) * f);
    }

    private void priv_rqb(float var1, float var2, float var3, float var4) {
        WindowFrame windowframe = this.priv_mqa();
        float f = this.scale();
        boolean flagx = windowframe.contains(var1, var2);
        this.floatValue2 = this.floatValue2 + ((!flagx && !ClickGuiScreen.searchActive ? 0.0F : 1.0F) - this.floatValue2) * var4;
        int i = ScrollBar.accent();
        int j = ScrollBar.mix(16777215, i, this.floatValue2 * (ClickGuiScreen.searchActive ? 0.85F : 0.3F));
        ScrollBar.card(windowframe, ScrollBar.mix(-1946157056, 536870911, this.floatValue2 * 0.15F), j, f, var3);
        ScrollBar.accentIcon("I", windowframe.x() + 9.0F * f, windowframe.cy(), 8.0F * f, -1962934273, this.floatValue2, var3);
        float f1 = 8.0F * f;
        float f2 = windowframe.x() + 18.0F * f;
        float f3 = windowframe.w() - 34.0F * f;
        if (this.text.isEmpty() && !ClickGuiScreen.searchActive) {
            this.floatValue3 = -1.0F;
            ScrollBar.label(FontRegistry.sf_regular, "lunexsolutions.lol", f2, windowframe.cy(), f1, f3, ScrollBar.tint(1728053247, var3));
            float f7 = 10.5F * f;
            ScrollBar.keycap(windowframe.right() - f7 - 3.5F * f, windowframe.cy() - f7 / 2.0F, f7, f7, "/", 0.0F, false, f, var3);
        } else {
            float f4 = FontRegistry.sf_regular.getWidth(this.text, f1);
            if (ClickGuiScreen.searchActive && this.flag2 && !this.text.isEmpty()) {
                Draw.rect(
                    f2, windowframe.cy() - 4.5F * f, Math.min(f3, f4), 9.0F * f, ScrollBar.tint(ScrollBar.mix(1090519039, i, 0.25F), var3 * 0.6F), 1.5F * f
                );
            }

            float f5 = ScrollBar.capY(FontRegistry.sf_regular, windowframe.cy(), f1);
            if (f4 > f3) {
                FontRegistry.sf_regular.drawFadingTextReverse(this.text, f2, f5, f3, ScrollBar.tint(-1, var3), f1);
            } else {
                float f6 = Math.clamp(1.0F - (float)(System.nanoTime() - this.longValue) / 1.6E8F, 0.0F, 1.0F);
                f6 *= f6;
                int k = this.text.isEmpty() ? 0 : this.text.offsetByCodePoints(this.text.length(), -1);
                String s = this.text.substring(0, k);
                String s1 = this.text.substring(k);
                FontRegistry.sf_regular.draw(s, f2, f5, f1, ScrollBar.tint(-1, var3));
                FontRegistry.sf_regular
                    .draw(s1, f2 + FontRegistry.sf_regular.getWidth(s, f1), f5 - f6 * 1.8F * f, f1, ScrollBar.tint(ScrollBar.mix(-1, i, f6 * 0.6F), var3));
            }

            if (ClickGuiScreen.searchActive) {
                float f8 = f2 + Math.min(f3, f4) + f;
                this.floatValue3 = this.floatValue3 < 0.0F ? f8 : this.floatValue3 + (f8 - this.floatValue3) * Math.min(1.0F, var4 * 1.3F);
                if (!this.flag2) {
                    float f9 = (float)(Math.sin((double)System.nanoTime() / 1.8E8) * 0.5 + 0.5);
                    Draw.rect(this.floatValue3, windowframe.cy() - 4.0F * f, 0.7F * f, 8.0F * f, ScrollBar.tint(i, var3 * (0.25F + 0.75F * f9)), 0.35F * f);
                }
            } else {
                this.floatValue3 = -1.0F;
            }

            if (!this.text.isEmpty()) {
                WindowFrame windowframe1 = this.priv_zqb();
                boolean flag1 = windowframe1.contains(var1, var2);
                if (flag1) {
                    Draw.rect(windowframe1.x(), windowframe1.y(), windowframe1.w(), windowframe1.h(), ScrollBar.tint(536870911, var3), 3.5F * f);
                }

                Unnamed_Dcx.draw("#38", windowframe1.cx(), windowframe1.cy(), 6.5F * f, ScrollBar.tint(flag1 ? -1 : -1962934273, var3));
            }
        }
    }

    private WindowFrame priv_zqb() {
        WindowFrame windowframe = this.priv_mqa();
        float f = this.scale();
        return new WindowFrame(windowframe.right() - 14.0F * f, windowframe.cy() - 5.5F * f, 11.0F * f, 11.0F * f);
    }

    private void priv_yqb() {
        if (this.framePage != this.modulesPage) {
            this.priv_lqb(this.modulesPage);
        }

        if (!ClickGuiScreen.searchActive) {
            UiSoundPlayer.editStart();
        }

        ClickGuiScreen.searchActive = true;
        this.flag2 = false;
    }

    private void priv_fqb(WindowFrame var1, String var2, String var3, boolean var4, float var5, float var6, float var7) {
        float f = this.scale();
        if (var1.contains(var5, var6)) {
            Draw.rect(var1.x(), var1.y(), var1.w(), var1.h(), ScrollBar.tint(184549375, var7), 3.5F * f);
        }

        Unnamed_Dcx.draw(var3, var1.x() + 9.0F * f, var1.cy(), 8.0F * f, ScrollBar.tint(var4 ? -1 : -1962934273, var7));
        ScrollBar.label(
            FontRegistry.sf_medium, var2, var1.x() + 19.0F * f, var1.cy(), 8.0F * f, var1.w() - 34.0F * f, ScrollBar.tint(var4 ? -1 : -1107296257, var7)
        );
        if (var4) {
            Unnamed_Dcx.check(var1.right() - 8.0F * f, var1.cy(), 7.0F * f, ScrollBar.tint(-1, var7));
        }
    }

    private float priv_oqb(WindowFrame var1, float var2, float var3) {
        float f = this.scale();
        float f1 = var1.h() * var2;
        RenderStateGuard.enable(var1.x() - f, var1.y() - f, var1.w() + 2.0F * f, f1 + 2.0F * f);
        ScrollBar.card(var1, ScrollBar.menu(), 352321535, f, var3 * var2);
        return var3 * var2;
    }

    private void priv_bbqb(String var1) {
        this.flag2 = false;
        this.text = var1;
    }

    private void priv_nqb(int var1) {
        this.flag = false;
        boolean flagx = FramePage.controlDown();
        if (flagx && var1 == 65) {
            this.flag2 = !this.text.isEmpty();
        } else if (flagx && var1 == 86) {
            this.priv_aaqb(MinecraftClient.getInstance().keyboard.getClipboard().replaceAll("[\\p{Cntrl}]", ""));
        } else {
            switch (var1) {
                case 256:
                    ClickGuiScreen.searchActive = false;
                    this.flag2 = false;
                    break;
                case 257:
                case 335:
                    ClickGuiScreen.searchActive = false;
                    this.flag2 = false;
                    this.modulesPage.scope(this.category, this.text);
                    this.modulesPage.activateSearchResult();
                    break;
                case 259:
                case 261:
                    if (this.text.isEmpty()) {
                        return;
                    }

                    if (this.flag2 || flagx) {
                        this.priv_bbqb("");
                    } else if (var1 == 259) {
                        this.priv_bbqb(this.text.substring(0, this.text.offsetByCodePoints(this.text.length(), -1)));
                    }

                    UiSoundPlayer.erase();
            }
        }
    }

    private void priv_uqb(WindowFrame var1, float var2, float var3) {
        float f = this.scale();
        int i = ScrollBar.tint(ScrollBar.mix(-1962934273, -1, var2), var3);
        Unnamed_Dcx.chevron(var1.right() - 9.0F * f, var1.cy() - 2.2F * f, 6.0F * f, -1.0F, i);
        Unnamed_Dcx.chevron(var1.right() - 9.0F * f, var1.cy() + 2.2F * f, 6.0F * f, 1.0F, i);
    }

    private void priv_dqb(String var1, float var2, String var3, float var4) {
        float f = this.scale();
        WindowFrame windowframe = this.priv_lqa(var2 - 5.0F, 10.0F);
        ScrollBar.label(FontRegistry.sf_bold, var1, windowframe.x() + 6.0F * f, windowframe.cy(), 6.4F * f, 70.0F * f, ScrollBar.tint(-1962934273, var4));
        if (var3 != null) {
            ScrollBar.right(FontRegistry.sf_medium, var3, windowframe.right() - 6.0F * f, windowframe.cy(), 6.4F * f, ScrollBar.tint(-1962934273, var4));
        }
    }

    private boolean priv_mqb(float var1, float var2) {
        for (int i = 0; i < CATEGORYS.length; i++) {
            if (this.priv_nqa(i).contains(var1, var2)) {
                Category categoryx = CATEGORYS[i];
                if (this.framePage != this.modulesPage || this.category != categoryx || !this.text.isEmpty()) {
                    this.category = categoryx;
                    this.text = "";
                    this.priv_lqb(this.modulesPage);
                    UiSoundPlayer.category(i, CATEGORYS.length);
                }

                return true;
            }
        }

        ClickGuiHeader.Mode_gc[] aclickguiheader$mode_gc = ClickGuiHeader.Mode_gc.values();

        for (int j = 0; j < aclickguiheader$mode_gc.length; j++) {
            if (this.priv_yqa(j).contains(var1, var2)) {
                FramePage framepage = this.priv_wqb(aclickguiheader$mode_gc[j]);
                if (this.framePage != framepage) {
                    this.priv_lqb(framepage);
                    UiSoundPlayer.category(CATEGORYS.length + j, CATEGORYS.length + aclickguiheader$mode_gc.length);
                }

                return true;
            }
        }

        return false;
    }

    private void priv_lqb(FramePage var1) {
        this.framePage.blur();
        this.framePage = var1;
        ClickGuiScreen.searchActive = false;
        var1.opened();
    }

    private static Identifier priv_pqb() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        return minecraftclient.player != null ? minecraftclient.player.getSkin().body().texturePath() : DefaultSkinHelper.getTexture();
    }

    private void priv_aaqb(String var1) {
        String s = this.flag2 ? "" : this.text;
        int i = 60 - s.codePointCount(0, s.length());
        int j = Math.min(i, var1.codePointCount(0, var1.length()));
        if (j >= 1) {
            this.priv_bbqb(s + var1.substring(0, var1.offsetByCodePoints(0, j)));
            this.longValue = System.nanoTime();
            UiSoundPlayer.type();
        }
    }

    private float priv_eqb(String var1, float var2, float var3, float var4, int var5, float var6) {
        FontRegistry.sf_medium.draw(var1, var2, ScrollBar.capY(FontRegistry.sf_medium, var3, var4), var4, ScrollBar.tint(var5, var6));
        return var2 + FontRegistry.sf_medium.getWidth(var1, var4);
    }

    private FramePage priv_wqb(ClickGuiHeader.Mode_gc var1) {
        return (FramePage)(switch (var1) {
            case FRIENDS -> this.friends;
            case CONFIGS -> this.configs;
            case THEMES -> this.themes;
            case COSMETICS -> this.cosmetics;
            case SETTINGS -> this.settings;
        });
    }

    private void priv_xqb(String var1, String var2, float var3, float var4, float var5, float var6) {
        float f = this.scale();
        ScrollBar.accentIcon(var1, var3 + 4.0F * f, var4, 8.0F * f, -1107296257, 0.55F, var6);
        this.priv_eqb(var2, var3 + 11.0F * f, var4, var5, -1, var6);
    }

    private void priv_qqb(WindowFrame var1, int var2, String var3, String var4, String var5, boolean var6, float var7, float var8, float var9, float var10) {
        float f = this.scale();
        float f1 = this.floatValues[var2] = this.floatValues[var2] + ((var1.contains(var7, var8) ? 1.0F : 0.0F) - this.floatValues[var2]) * var10;
        float f2 = this.floatValues2[var2] = this.floatValues2[var2] + ((var6 ? 1.0F : 0.0F) - this.floatValues2[var2]) * var10;
        if (f2 > 0.015F) {
            ScrollBar.accentCard(var1, f, var9 * f2);
            float f3 = 9.0F * f * f2;
            int i = ScrollBar.tint(ScrollBar.light(ScrollBar.accent()), var9 * f2);
            int j = ScrollBar.tint(ScrollBar.light(ScrollBar.accentEnd()), var9 * f2);
            Draw.gradientRect(this.window.x(), var1.cy() - f3 / 2.0F, 2.0F * f, f3, new int[]{i, i, j, j}, f);
        }

        if (f1 > 0.02F && f2 < 0.98F) {
            Draw.rect(var1.x(), var1.y(), var1.w(), var1.h(), ScrollBar.tint(184549375, var9 * f1 * (1.0F - f2)), 4.5F * f);
        }

        float f4 = Math.max(f2, f1 * 0.7F);
        ScrollBar.accentIcon(var4, var1.x() + 11.0F * f, var1.cy(), 9.0F * f, ScrollBar.mix(-1962934273, -1107296257, f4), f2, var9);
        ScrollBar.label(
            FontRegistry.sf_medium,
            var3,
            var1.x() + 22.0F * f,
            var1.cy(),
            8.6F * f,
            var1.w() - 44.0F * f,
            ScrollBar.tint(ScrollBar.mix(-1107296257, -1, f4), var9)
        );
        if (var5 != null) {
            ScrollBar.right(
                FontRegistry.sf_medium, var5, var1.right() - 6.0F * f, var1.cy(), 7.8F * f, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, f2), var9)
            );
        }
    }

    @Override
    public void render(int var1, int var2, float var3, float var4, float var5) {
        if (!(var5 <= 0.001F)) {
            float f = this.frame(var1, var2);
            float f1 = this.scale();
            float f2 = Math.clamp(var5, 0.0F, 1.0F);
            this.window = new WindowFrame(this.x(), this.y() - (1.0F - f2) * 10.0F * f1, this.windowWidth(), this.windowHeight());
            this.floatValue6 = Math.clamp(this.spring.setOwner(this.flag4 ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
            this.floatValue4 = Math.clamp(this.spring2.setOwner(this.flag3 ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
            this.floatValue = this.floatValue + ((ClickGuiScreen.searchActive ? 1.0F : 0.0F) - this.floatValue) * f;
            Batch2D.flushPending();
            ScrollBar.updateSurface();
            ScrollBar.glass(this.window, f1, f2);
            this.priv_pqa(f2);
            float f3 = !this.flag4 && !this.flag3 ? var3 : Float.NEGATIVE_INFINITY;
            this.modulesPage.scope(this.category, this.text);
            this.priv_kqb(f3, var4, f2, f);
            float f4 = this.framePage.sidePanel() ? 278.0F : 451.0F;
            WindowFrame windowframe = this.priv_wqa(133.0F, 0.0F, f4, 36.5F);
            this.priv_sqb(windowframe, f2, f);
            WindowFrame windowframe1 = this.priv_wqa(133.0F, 41.0F, f4, 331.0F);
            WindowFrame windowframe2 = this.priv_wqa(416.0F, 0.0F, 178.0F, 380.0F);
            this.framePage.render(this.window, windowframe1, windowframe2, windowframe, f3, var4, f1, f2, f);
            Batch2D.flushPending();
            this.priv_vqb(var3, var4, f2, f);
            this.priv_iqb(this.flag3 ? Float.NEGATIVE_INFINITY : var3, var4, f2, f);
            this.priv_gqb(var3, var4, f2);
            ThemeInfectAnimation.render();
        }
    }

    @Override
    public float height() {
        return 380.0F;
    }

    public static void drawAccountAvatar(ProfileUtil var0, float var1, float var2, float var3, float var4, float var5) {
        int i = ScrollBar.tint(-1, var4);
        if (var0.hasAvatar()) {
            Draw.texture(var0.avatarTexture(), var1, var2, var3, var3, 1.2F, var3 / 2.0F, i, true);
        } else {
            Identifier identifier = priv_pqb();
            if (identifier != null) {
                SkinPreview.draw(identifier, var1, var2, var3, var3 / 2.0F, var4);
            } else {
                Draw.rect(var1, var2, var3, var3, ScrollBar.tint(536870911, var4), var3 / 2.0F);
                String s = var0.name();
                String s1 = s != null && !s.isBlank() ? s.substring(0, 1).toUpperCase(Locale.ROOT) : "?";
                ScrollBar.center(FontRegistry.sf_bold, s1, var1 + var3 / 2.0F, var2 + var3 / 2.0F, 6.5F * var5, i);
            }
        }
    }

    @Override
    public boolean mouseClicked(Click var1) {
        if (this.window == null) {
            return false;
        } else {
            float f = (float)var1.x();
            float f1 = (float)var1.y();
            int i = var1.button();
            if (this.framePage == this.modulesPage && this.modulesPage.binding() && i >= 2) {
                return this.modulesPage.mouseClicked(f, f1, i);
            } else if (this.flag3) {
                this.flag3 = false;
                List list = this.priv_tqb();
                WindowFrame windowframe1 = this.priv_cqb(list.size());

                for (int j = 0; i == 0 && j < list.size(); j++) {
                    if (this.priv_hqb(windowframe1, j).contains(f, f1)) {
                        this.configs.load((String)list.get(j));
                        UiSoundPlayer.button();
                        break;
                    }
                }

                return true;
            } else if (this.flag4) {
                this.flag4 = false;
                WindowFrame windowframe = this.priv_bbqa();
                if (i == 0 && windowframe.contains(f, f1)) {
                    if (this.priv_aqb(0).contains(f, f1)) {
                        ProfileUtil.get().useDiscord();
                        UiSoundPlayer.button();
                    }

                    if (this.priv_aqb(1).contains(f, f1)) {
                        UiSoundPlayer.button();
                        CustomPictures.pick(var0 -> ModuleToast.show(ModuleToast.Kind.ERROR, "Profile picture", var0));
                    }
                }

                return true;
            } else if (i == 0 && this.priv_aaqa().contains(f, f1)) {
                ClickGuiScreen.searchActive = false;
                this.framePage.blur();
                this.flag4 = true;
                UiSoundPlayer.expand(true);
                return true;
            } else if (i == 0 && this.priv_bqb().contains(f, f1)) {
                ClickGuiScreen.searchActive = false;
                this.framePage.blur();
                this.flag3 = !this.priv_tqb().isEmpty();
                UiSoundPlayer.expand(true);
                return true;
            } else if (!this.priv_mqa().contains(f, f1)) {
                ClickGuiScreen.searchActive = false;
                if (i == 0 && this.priv_mqb(f, f1)) {
                    return true;
                } else {
                    return this.framePage.mouseClicked(f, f1, i) ? true : this.window.contains(f, f1);
                }
            } else {
                if (i != 0 || !this.text.isEmpty() && this.priv_zqb().contains(f, f1)) {
                    this.priv_bbqb("");
                    if (i == 0) {
                        this.priv_yqb();
                    } else {
                        ClickGuiScreen.searchActive = false;
                    }

                    UiSoundPlayer.searchClear();
                } else {
                    this.priv_yqb();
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
        return ClickGuiScreen.searchActive || this.flag4 || this.flag3 || this.framePage.wantsKeyboard();
    }

    @Override
    public void mouseReleased(int var1) {
        this.framePage.mouseReleased(var1);
    }

    @Override
    public void onConfigLoaded() {
        this.modulesPage.configLoaded();
    }

    @Override
    public float maxScale() {
        return 1.32F;
    }

    @Override
    public boolean charTyped(CharInput var1) {
        if (!var1.isValidChar() || this.flag4 || this.flag3) {
            return false;
        } else if (ClickGuiScreen.searchActive) {
            if (this.flag) {
                this.flag = false;
                if ("/".equals(var1.asString())) {
                    return true;
                }
            }

            this.priv_aaqb(var1.asString());
            return true;
        } else {
            return this.framePage.charTyped(var1);
        }
    }

    @Override
    public boolean keyPressed(int var1) {
        if (!this.flag4 && !this.flag3) {
            if (ClickGuiScreen.searchActive) {
                this.priv_nqb(var1);
                return true;
            } else if (this.framePage.wantsKeyboard()) {
                return this.framePage.keyPressed(var1);
            } else if (var1 == 47) {
                this.priv_yqb();
                this.flag = true;
                return true;
            } else {
                return this.framePage.keyPressed(var1);
            }
        } else {
            if (var1 == 256) {
                this.flag4 = this.flag3 = false;
            }

            return true;
        }
    }

    @Override
    public void scroll(float var1, float var2, double var3) {
        if (!this.flag4 && !this.flag3 && this.window != null) {
            this.framePage.scroll(var1, var2, (float)var3);
        }
    }

    private WindowFrame priv_lqa(float var1, float var2) {
        return this.priv_wqa(5.0F, var1, 118.0F, var2);
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_gc {
        FRIENDS("Friends", "F"),
        CONFIGS("Configs", "#5"),
        THEMES("Themes", "#7"),
        COSMETICS("Cosmetics", "S"),
        SETTINGS("Settings", "H");

        public final String label;
        public final String icon;

        private Mode_gc(String var3, String var4) {
            this.label = var3;
            this.icon = var4;
        }
    }
}

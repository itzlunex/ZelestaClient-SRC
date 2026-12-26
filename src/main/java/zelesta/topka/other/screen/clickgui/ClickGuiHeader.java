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
    private float progress;
    private float floatValue3 = -1.0F;
    private long lastTime;
    private final Spring spring2 = new Spring(0.0, 0.31, 1.0);
    private boolean flag3;
    private float floatValue4;
    private float progress2;
    private boolean flag4;
    private float floatValue6;
    private float progress3;
    private String text2;
    private float floatValue8 = 1.0F;

    public ClickGuiHeader(ClickGuiWindow clickGuiWindow) {
        super(clickGuiWindow);
    }

    @Override
    public boolean contains(float x, float y) {
        return super.contains(x, y)
            || this.window != null
                && (this.flag4 && this.sourceMenuFrame().contains(x, y) || this.flag3 && this.configMenuFrame(this.recentConfigs().size()).contains(x, y));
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

    private void drawSidebarBackground(float a) {
        float scale = this.scale();
        int color = ScrollBar.tint(234881023, a);
        Draw.rect(this.window.x() + 128.0F * scale, this.window.y(), 0.55F * scale, this.window.h(), color);
        Draw.rect(
            this.window.x() + 128.0F * scale,
            this.window.y() + 36.5F * scale,
            (this.framePage != this.friends && this.framePage != this.themes ? 466.0F : 288.0F) * scale,
            0.55F * scale,
            color
        );
        if (this.framePage.sidePanel()) {
            Draw.rect(this.window.x() + 416.0F * scale, this.window.y(), 0.55F * scale, this.window.h(), color);
        }
    }

    private void drawSidebar(float x, float y, float a, float step) {
        float scale = this.scale();
        float f1 = 24.834438F * scale;
        float f2 = 7.0F * scale;
        float size = 12.4F * scale;
        float maxWidth = f1 + f2 + FontRegistry.sf_bold.getWidth("Zelesta", size);
        float x2 = this.window.x() + (128.0F * scale - maxWidth) / 2.0F;
        float centerY = this.window.y() + 17.0F * scale;
        this.logo(x2, centerY, f1, false, ScrollBar.tint(-1, a));
        ScrollBar.label(FontRegistry.sf_bold, "Zelesta", x2 + f1 + f2, centerY, size, maxWidth, ScrollBar.tint(-1, a));
        this.drawSearch(x, y, a, step);
        this.drawSectionLabel("MODULES", 64.0F, Integer.toString(this.modulesPage.grid().total()), a);

        for (int i = 0; i < CATEGORYS.length; i++) {
            Category category = CATEGORYS[i];
            this.drawNavItem(
                this.categoryFrame(i),
                i,
                category.getName(),
                ModuleIcons.categoryIcon(category),
                Integer.toString(this.modulesPage.grid().count(category)),
                this.framePage == this.modulesPage && this.text.isBlank() && this.category == category,
                x,
                y,
                a,
                step
            );
        }

        this.drawSectionLabel("MANAGER", 184.0F, null, a);
        ClickGuiHeader.Mode_gc[] mode_gcs = ClickGuiHeader.Mode_gc.values();

        for (int j = 0; j < mode_gcs.length; j++) {
            ClickGuiHeader.Mode_gc mode = mode_gcs[j];

            String text = switch (mode) {
                case FRIENDS -> Integer.toString(Client.get().friendManager().getFriends().size());
                case CONFIGS -> Integer.toString(this.configs.count());
                default -> null;
            };
            this.drawNavItem(
                this.managerItemFrame(j),
                CATEGORYS.length + j,
                mode.label,
                mode.icon,
                text,
                this.framePage == this.pageFor(mode),
                x,
                y,
                a,
                step
            );
        }
    }

    private WindowFrame scaledFrame(float var1, float var2, float var3, float var4) {
        float scale = this.scale();
        return new WindowFrame(this.window.x() + var1 * scale, this.window.y() + var2 * scale, var3 * scale, var4 * scale);
    }

    private void drawHeading(WindowFrame head, float a, float step) {
        float scale = this.scale();
        String name = this.framePage == this.modulesPage ? (this.text.isBlank() ? this.category.getName() : "Search") : null;
        String title = this.framePage.title();
        String s2 = title + "/" + name;
        if (!s2.equals(this.text2)) {
            this.floatValue8 = this.text2 == null ? 1.0F : 0.0F;
            this.text2 = s2;
        }

        this.floatValue8 = this.floatValue8 + (1.0F - this.floatValue8) * step;
        float size = 8.2F * scale;
        float x = head.x() + 3.0F * scale;
        float centerY = head.cy();
        String text = "  /  ";
        float f4 = 14.701987F * scale;
        this.logo(x, centerY, f4, true, ScrollBar.tint(-419430401, a));
        x += f4 + 4.5F * scale;
        x = this.drawLabel("Zelesta", x, centerY, size, -1962934273, a);
        x = this.drawLabel(text, x, centerY, size, 1728053247, a);
        float a2 = a * this.floatValue8;
        float f6 = (1.0F - this.floatValue8) * 5.0F * scale;
        if (name == null) {
            this.drawHeadingIcon(this.framePage.icon(), title, x + f6, centerY, size, a2);
        } else {
            x = this.drawLabel(title, x, centerY, size, -1962934273, a);
            x = this.drawLabel(text, x, centerY, size, 1728053247, a);
            this.drawHeadingIcon(this.text.isBlank() ? ModuleIcons.categoryIcon(this.category) : "I", name, x + f6, centerY, size, a2);
        }
    }

    private void drawConfigSelector(float x, float y, float a, float step) {
        float scale = this.scale();
        WindowFrame configFrame = this.configFrame();
        boolean flagx = !this.flag4 && !this.flag3 && configFrame.contains(x, y);
        this.progress2 = this.progress2 + ((!flagx && !this.flag3 ? 0.0F : 1.0F) - this.progress2) * step;
        ScrollBar.card(configFrame, ScrollBar.mix(-1946157056, 536870911, 0.15F * this.progress2), 0, scale, a);
        String loaded = this.configs.loaded();
        boolean flag1 = loaded != null;
        float w = 17.0F * scale;
        WindowFrame frame = new WindowFrame(configFrame.x() + 5.0F * scale, configFrame.cy() - w / 2.0F, w, w);
        ScrollBar.card(frame, flag1 ? -15583194 : 285212671, flag1 ? 1079692166 : 352321535, scale, a);
        Unnamed_Dcx.draw("#15", frame.cx(), frame.cy(), 9.0F * scale, ScrollBar.tint(flag1 ? -10826874 : -1962934273, a));
        float x2 = frame.right() + 6.0F * scale;
        float maxWidth = configFrame.right() - 18.0F * scale - x2;
        ScrollBar.label(FontRegistry.sf_bold, flag1 ? loaded : "No config", x2, configFrame.cy() - 4.3F * scale, 8.2F * scale, maxWidth, ScrollBar.tint(-1, a));
        String text;
        if (flag1) {
            String s2 = this.configs.age(loaded).toLowerCase(Locale.ROOT);
            text = "Saved · " + s2;
        } else {
            text = "Pick one to load";
        }

        ScrollBar.label(FontRegistry.sf_regular, text, x2, configFrame.cy() + 4.8F * scale, 7.8F * scale, maxWidth, ScrollBar.tint(-1962934273, a));
        this.drawChevron(configFrame, this.progress2, a);
    }

    private WindowFrame searchFrame() {
        return this.navFrame(33.0F, 17.0F);
    }

    private WindowFrame managerItemFrame(int var1) {
        return this.navFrame(192.0F + 20.7F * (float)var1, 18.7F);
    }

    private WindowFrame profileFrame() {
        return this.navFrame(347.0F, 27.0F);
    }

    private void drawConfigMenu(float x, float y, float a) {
        if (this.floatValue4 >= 0.01F) {
            List recentConfigs = this.recentConfigs();
            WindowFrame sourceMenuFrame = this.configMenuFrame(recentConfigs.size());
            float a2 = this.drawMenuBackground(sourceMenuFrame, this.floatValue4, a);

            for (int i = 0; i < recentConfigs.size(); i++) {
                String text = (String)recentConfigs.get(i);
                this.drawMenuItem(this.menuItemFrame(sourceMenuFrame, i), text, "#15", text.equals(this.configs.loaded()), x, y, a2);
            }

            RenderStateGuard.disable();
        }

        if (!(this.floatValue6 < 0.01F)) {
            ProfileUtil profileUtil = ProfileUtil.get();
            float a2 = this.drawMenuBackground(this.sourceMenuFrame(), this.floatValue6, a);
            this.drawMenuItem(this.sourceItemFrame(0), "Discord", "R", profileUtil.source() == ProfileUtil.Source.DISCORD, x, y, a2);
            this.drawMenuItem(
                this.sourceItemFrame(1),
                CustomPictures.busy() ? "Choosing..." : "Custom picture",
                "K",
                profileUtil.source() == ProfileUtil.Source.CUSTOM,
                x,
                y,
                a2
            );
            RenderStateGuard.disable();
        }
    }

    private WindowFrame categoryFrame(int var1) {
        return this.navFrame(72.0F + 20.7F * (float)var1, 18.7F);
    }

    private WindowFrame sourceMenuFrame() {
        WindowFrame profileFrame = this.profileFrame();
        float scale = this.scale();
        float h = 38.0F * scale;
        return this.onPanel() ? this.menuFrame(profileFrame, h) : new WindowFrame(profileFrame.x(), profileFrame.bottom() + 4.0F * scale, profileFrame.w(), h);
    }

    private WindowFrame menuFrame(WindowFrame profileFrame, float h) {
        float scale = this.scale();
        float f1 = this.window.bottom() + (this.onPanel() ? -4.0F : 42.0F) * scale;
        return new WindowFrame(this.window.x() + 131.0F * scale, Math.min(profileFrame.y(), f1 - h), profileFrame.w(), h);
    }

    private WindowFrame sourceItemFrame(int var1) {
        return this.menuItemFrame(this.sourceMenuFrame(), var1);
    }

    private void drawProfile(float x, float y, float a, float step) {
        float scale = this.scale();
        WindowFrame profileFrame = this.profileFrame();
        boolean flagx = !this.flag4 && profileFrame.contains(x, y);
        this.progress3 = this.progress3 + ((!flagx && !this.flag4 ? 0.0F : 1.0F) - this.progress3) * step;
        ScrollBar.card(profileFrame, ScrollBar.mix(-1946157056, 536870911, 0.15F * this.progress3), 0, scale, a);
        ProfileUtil profileUtil = ProfileUtil.get();
        float width = 17.0F * scale;
        float x2 = profileFrame.x() + 5.0F * scale;
        float y2 = profileFrame.cy() - width / 2.0F;
        drawAccountAvatar(profileUtil, x2, y2, width, a, scale);
        float x3 = x2 + width + 6.0F * scale;
        float maxWidth = profileFrame.right() - 18.0F * scale - x3;
        String name = profileUtil.name();
        if (name == null || name.isBlank()) {
            name = MinecraftClient.getInstance().getSession().getUsername();
        }

        ScrollBar.label(FontRegistry.sf_bold, name, x3, profileFrame.cy() - 4.3F * scale, 8.2F * scale, maxWidth, ScrollBar.tint(-1, a));
        String text = profileUtil.source() == ProfileUtil.Source.CUSTOM ? "Custom picture" : "Discord picture";
        ScrollBar.label(FontRegistry.sf_regular, text, x3, profileFrame.cy() + 4.8F * scale, 7.8F * scale, maxWidth, ScrollBar.tint(-1962934273, a));
        this.drawChevron(profileFrame, this.progress3, a);
    }

    private WindowFrame configFrame() {
        return this.navFrame(316.0F, 27.0F);
    }

    private WindowFrame menuItemFrame(WindowFrame sourceMenuFrame, int var2) {
        float scale = this.scale();
        return new WindowFrame(sourceMenuFrame.x() + 3.0F * scale, sourceMenuFrame.y() + (3.0F + 16.0F * (float)var2) * scale, sourceMenuFrame.w() - 6.0F * scale, 16.0F * scale);
    }

    private List<String> recentConfigs() {
        List entries = this.configs.entries();
        return entries.subList(0, Math.min(8, entries.size()));
    }

    private WindowFrame configMenuFrame(int recentConfigCount) {
        WindowFrame configFrame = this.configFrame();
        float scale = this.scale();
        return this.menuFrame(configFrame, (6.0F + 16.0F * (float)recentConfigCount) * scale);
    }

    private void drawSearch(float x, float y, float a, float step) {
        WindowFrame searchFrame = this.searchFrame();
        float scale = this.scale();
        boolean flagx = searchFrame.contains(x, y);
        this.progress = this.progress + ((!flagx && !ClickGuiScreen.searchActive ? 0.0F : 1.0F) - this.progress) * step;
        int to = ScrollBar.accent();
        int outline = ScrollBar.mix(16777215, to, this.progress * (ClickGuiScreen.searchActive ? 0.85F : 0.3F));
        ScrollBar.card(searchFrame, ScrollBar.mix(-1946157056, 536870911, this.progress * 0.15F), outline, scale, a);
        ScrollBar.accentIcon("I", searchFrame.x() + 9.0F * scale, searchFrame.cy(), 8.0F * scale, -1962934273, this.progress, a);
        float size = 8.0F * scale;
        float x2 = searchFrame.x() + 18.0F * scale;
        float maxWidth = searchFrame.w() - 34.0F * scale;
        if (this.text.isEmpty() && !ClickGuiScreen.searchActive) {
            this.floatValue3 = -1.0F;
            ScrollBar.label(FontRegistry.sf_regular, "lunexsolutions.lol", x2, searchFrame.cy(), size, maxWidth, ScrollBar.tint(1728053247, a));
            float width = 10.5F * scale;
            ScrollBar.keycap(searchFrame.right() - width - 3.5F * scale, searchFrame.cy() - width / 2.0F, width, width, "/", 0.0F, false, scale, a);
        } else {
            float width = FontRegistry.sf_regular.getWidth(this.text, size);
            if (ClickGuiScreen.searchActive && this.flag2 && !this.text.isEmpty()) {
                Draw.rect(
                    x2, searchFrame.cy() - 4.5F * scale, Math.min(maxWidth, width), 9.0F * scale, ScrollBar.tint(ScrollBar.mix(1090519039, to, 0.25F), a * 0.6F), 1.5F * scale
                );
            }

            float y2 = ScrollBar.capY(FontRegistry.sf_regular, searchFrame.cy(), size);
            if (width > maxWidth) {
                FontRegistry.sf_regular.drawFadingTextReverse(this.text, x2, y2, maxWidth, ScrollBar.tint(-1, a), size);
            } else {
                float clamped = Math.clamp(1.0F - (float)(System.nanoTime() - this.lastTime) / 1.6E8F, 0.0F, 1.0F);
                clamped *= clamped;
                int k = this.text.isEmpty() ? 0 : this.text.offsetByCodePoints(this.text.length(), -1);
                String text = this.text.substring(0, k);
                String text2 = this.text.substring(k);
                FontRegistry.sf_regular.draw(text, x2, y2, size, ScrollBar.tint(-1, a));
                FontRegistry.sf_regular
                    .draw(text2, x2 + FontRegistry.sf_regular.getWidth(text, size), y2 - clamped * 1.8F * scale, size, ScrollBar.tint(ScrollBar.mix(-1, to, clamped * 0.6F), a));
            }

            if (ClickGuiScreen.searchActive) {
                float f8 = x2 + Math.min(maxWidth, width) + scale;
                this.floatValue3 = this.floatValue3 < 0.0F ? f8 : this.floatValue3 + (f8 - this.floatValue3) * Math.min(1.0F, step * 1.3F);
                if (!this.flag2) {
                    float f9 = (float)(Math.sin((double)System.nanoTime() / 1.8E8) * 0.5 + 0.5);
                    Draw.rect(this.floatValue3, searchFrame.cy() - 4.0F * scale, 0.7F * scale, 8.0F * scale, ScrollBar.tint(to, a * (0.25F + 0.75F * f9)), 0.35F * scale);
                }
            } else {
                this.floatValue3 = -1.0F;
            }

            if (!this.text.isEmpty()) {
                WindowFrame clearSearchFrame = this.clearSearchFrame();
                boolean flag1 = clearSearchFrame.contains(x, y);
                if (flag1) {
                    Draw.rect(clearSearchFrame.x(), clearSearchFrame.y(), clearSearchFrame.w(), clearSearchFrame.h(), ScrollBar.tint(536870911, a), 3.5F * scale);
                }

                Unnamed_Dcx.draw("#38", clearSearchFrame.cx(), clearSearchFrame.cy(), 6.5F * scale, ScrollBar.tint(flag1 ? -1 : -1962934273, a));
            }
        }
    }

    private WindowFrame clearSearchFrame() {
        WindowFrame searchFrame = this.searchFrame();
        float scale = this.scale();
        return new WindowFrame(searchFrame.right() - 14.0F * scale, searchFrame.cy() - 5.5F * scale, 11.0F * scale, 11.0F * scale);
    }

    private void startSearch() {
        if (this.framePage != this.modulesPage) {
            this.openPage(this.modulesPage);
        }

        if (!ClickGuiScreen.searchActive) {
            UiSoundPlayer.editStart();
        }

        ClickGuiScreen.searchActive = true;
        this.flag2 = false;
    }

    private void drawMenuItem(WindowFrame windowFrame, String text, String icon, boolean var4, float x, float y, float a) {
        float scale = this.scale();
        if (windowFrame.contains(x, y)) {
            Draw.rect(windowFrame.x(), windowFrame.y(), windowFrame.w(), windowFrame.h(), ScrollBar.tint(184549375, a), 3.5F * scale);
        }

        Unnamed_Dcx.draw(icon, windowFrame.x() + 9.0F * scale, windowFrame.cy(), 8.0F * scale, ScrollBar.tint(var4 ? -1 : -1962934273, a));
        ScrollBar.label(
            FontRegistry.sf_medium, text, windowFrame.x() + 19.0F * scale, windowFrame.cy(), 8.0F * scale, windowFrame.w() - 34.0F * scale, ScrollBar.tint(var4 ? -1 : -1107296257, a)
        );
        if (var4) {
            Unnamed_Dcx.check(windowFrame.right() - 8.0F * scale, windowFrame.cy(), 7.0F * scale, ScrollBar.tint(-1, a));
        }
    }

    private float drawMenuBackground(WindowFrame sourceMenuFrame, float var2, float a) {
        float scale = this.scale();
        float f1 = sourceMenuFrame.h() * var2;
        RenderStateGuard.enable(sourceMenuFrame.x() - scale, sourceMenuFrame.y() - scale, sourceMenuFrame.w() + 2.0F * scale, f1 + 2.0F * scale);
        ScrollBar.card(sourceMenuFrame, ScrollBar.menu(), 352321535, scale, a * var2);
        return a * var2;
    }

    private void setSearchText(String searchText) {
        this.flag2 = false;
        this.text = searchText;
    }

    private void handleSearchKey(int var1) {
        this.flag = false;
        boolean controlDown = FramePage.controlDown();
        if (controlDown && var1 == 65) {
            this.flag2 = !this.text.isEmpty();
        } else if (controlDown && var1 == 86) {
            this.insertSearchText(MinecraftClient.getInstance().keyboard.getClipboard().replaceAll("[\\p{Cntrl}]", ""));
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

                    if (this.flag2 || controlDown) {
                        this.setSearchText("");
                    } else if (var1 == 259) {
                        this.setSearchText(this.text.substring(0, this.text.offsetByCodePoints(this.text.length(), -1)));
                    }

                    UiSoundPlayer.erase();
            }
        }
    }

    private void drawChevron(WindowFrame profileFrame, float progress, float a) {
        float scale = this.scale();
        int color = ScrollBar.tint(ScrollBar.mix(-1962934273, -1, progress), a);
        Unnamed_Dcx.chevron(profileFrame.right() - 9.0F * scale, profileFrame.cy() - 2.2F * scale, 6.0F * scale, -1.0F, color);
        Unnamed_Dcx.chevron(profileFrame.right() - 9.0F * scale, profileFrame.cy() + 2.2F * scale, 6.0F * scale, 1.0F, color);
    }

    private void drawSectionLabel(String text, float var2, String text2, float a) {
        float scale = this.scale();
        WindowFrame windowFrame = this.navFrame(var2 - 5.0F, 10.0F);
        ScrollBar.label(FontRegistry.sf_bold, text, windowFrame.x() + 6.0F * scale, windowFrame.cy(), 6.4F * scale, 70.0F * scale, ScrollBar.tint(-1962934273, a));
        if (text2 != null) {
            ScrollBar.right(FontRegistry.sf_medium, text2, windowFrame.right() - 6.0F * scale, windowFrame.cy(), 6.4F * scale, ScrollBar.tint(-1962934273, a));
        }
    }

    private boolean clickNavigation(float x, float y) {
        for (int i = 0; i < CATEGORYS.length; i++) {
            if (this.categoryFrame(i).contains(x, y)) {
                Category category = CATEGORYS[i];
                if (this.framePage != this.modulesPage || this.category != category || !this.text.isEmpty()) {
                    this.category = category;
                    this.text = "";
                    this.openPage(this.modulesPage);
                    UiSoundPlayer.category(i, CATEGORYS.length);
                }

                return true;
            }
        }

        ClickGuiHeader.Mode_gc[] mode_gcs = ClickGuiHeader.Mode_gc.values();

        for (int j = 0; j < mode_gcs.length; j++) {
            if (this.managerItemFrame(j).contains(x, y)) {
                FramePage framePage = this.pageFor(mode_gcs[j]);
                if (this.framePage != framePage) {
                    this.openPage(framePage);
                    UiSoundPlayer.category(CATEGORYS.length + j, CATEGORYS.length + mode_gcs.length);
                }

                return true;
            }
        }

        return false;
    }

    private void openPage(FramePage framePage) {
        this.framePage.blur();
        this.framePage = framePage;
        ClickGuiScreen.searchActive = false;
        framePage.opened();
    }

    private static Identifier playerSkin() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player != null ? client.player.getSkin().body().texturePath() : DefaultSkinHelper.getTexture();
    }

    private void insertSearchText(String text) {
        String text2 = this.flag2 ? "" : this.text;
        int i = 60 - text2.codePointCount(0, text2.length());
        int j = Math.min(i, text.codePointCount(0, text.length()));
        if (j >= 1) {
            this.setSearchText(text2 + text.substring(0, text.offsetByCodePoints(0, j)));
            this.lastTime = System.nanoTime();
            UiSoundPlayer.type();
        }
    }

    private float drawLabel(String text, float x, float centerY, float size, int color, float a) {
        FontRegistry.sf_medium.draw(text, x, ScrollBar.capY(FontRegistry.sf_medium, centerY, size), size, ScrollBar.tint(color, a));
        return x + FontRegistry.sf_medium.getWidth(text, size);
    }

    private FramePage pageFor(ClickGuiHeader.Mode_gc mode) {
        return (FramePage)(switch (mode) {
            case FRIENDS -> this.friends;
            case CONFIGS -> this.configs;
            case THEMES -> this.themes;
            case COSMETICS -> this.cosmetics;
            case SETTINGS -> this.settings;
        });
    }

    private void drawHeadingIcon(String icon, String text, float var3, float centerY, float size, float a) {
        float scale = this.scale();
        ScrollBar.accentIcon(icon, var3 + 4.0F * scale, centerY, 8.0F * scale, -1107296257, 0.55F, a);
        this.drawLabel(text, var3 + 11.0F * scale, centerY, size, -1, a);
    }

    private void drawNavItem(WindowFrame windowFrame, int var2, String text, String icon, String text2, boolean var6, float x, float y, float a, float step) {
        float scale = this.scale();
        float f1 = this.floatValues[var2] = this.floatValues[var2] + ((windowFrame.contains(x, y) ? 1.0F : 0.0F) - this.floatValues[var2]) * step;
        float progress = this.floatValues2[var2] = this.floatValues2[var2] + ((var6 ? 1.0F : 0.0F) - this.floatValues2[var2]) * step;
        if (progress > 0.015F) {
            ScrollBar.accentCard(windowFrame, scale, a * progress);
            float height = 9.0F * scale * progress;
            int i = ScrollBar.tint(ScrollBar.light(ScrollBar.accent()), a * progress);
            int j = ScrollBar.tint(ScrollBar.light(ScrollBar.accentEnd()), a * progress);
            Draw.gradientRect(this.window.x(), windowFrame.cy() - height / 2.0F, 2.0F * scale, height, new int[]{i, i, j, j}, scale);
        }

        if (f1 > 0.02F && progress < 0.98F) {
            Draw.rect(windowFrame.x(), windowFrame.y(), windowFrame.w(), windowFrame.h(), ScrollBar.tint(184549375, a * f1 * (1.0F - progress)), 4.5F * scale);
        }

        float progress2 = Math.max(progress, f1 * 0.7F);
        ScrollBar.accentIcon(icon, windowFrame.x() + 11.0F * scale, windowFrame.cy(), 9.0F * scale, ScrollBar.mix(-1962934273, -1107296257, progress2), progress, a);
        ScrollBar.label(
            FontRegistry.sf_medium,
            text,
            windowFrame.x() + 22.0F * scale,
            windowFrame.cy(),
            8.6F * scale,
            windowFrame.w() - 44.0F * scale,
            ScrollBar.tint(ScrollBar.mix(-1107296257, -1, progress2), a)
        );
        if (text2 != null) {
            ScrollBar.right(
                FontRegistry.sf_medium, text2, windowFrame.right() - 6.0F * scale, windowFrame.cy(), 7.8F * scale, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, progress), a)
            );
        }
    }

    @Override
    public void render(int halfFramebufferWidth, int halfFramebufferHeight, float lastMouseX, float y, float glomalAnim) {
        if (!(glomalAnim <= 0.001F)) {
            float step = this.frame(halfFramebufferWidth, halfFramebufferHeight);
            float scale = this.scale();
            float a = Math.clamp(glomalAnim, 0.0F, 1.0F);
            this.window = new WindowFrame(this.x(), this.y() - (1.0F - a) * 10.0F * scale, this.windowWidth(), this.windowHeight());
            this.floatValue6 = Math.clamp(this.spring.setOwner(this.flag4 ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
            this.floatValue4 = Math.clamp(this.spring2.setOwner(this.flag3 ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
            this.floatValue = this.floatValue + ((ClickGuiScreen.searchActive ? 1.0F : 0.0F) - this.floatValue) * step;
            Batch2D.flushPending();
            ScrollBar.updateSurface();
            ScrollBar.glass(this.window, scale, a);
            this.drawSidebarBackground(a);
            float x = !this.flag4 && !this.flag3 ? lastMouseX : Float.NEGATIVE_INFINITY;
            this.modulesPage.scope(this.category, this.text);
            this.drawSidebar(x, y, a, step);
            float f4 = this.framePage.sidePanel() ? 278.0F : 451.0F;
            WindowFrame head = this.scaledFrame(133.0F, 0.0F, f4, 36.5F);
            this.drawHeading(head, a, step);
            WindowFrame main = this.scaledFrame(133.0F, 41.0F, f4, 331.0F);
            WindowFrame side = this.scaledFrame(416.0F, 0.0F, 178.0F, 380.0F);
            this.framePage.render(this.window, main, side, head, x, y, scale, a, step);
            Batch2D.flushPending();
            this.drawConfigSelector(lastMouseX, y, a, step);
            this.drawProfile(this.flag3 ? Float.NEGATIVE_INFINITY : lastMouseX, y, a, step);
            this.drawConfigMenu(lastMouseX, y, a);
            ThemeInfectAnimation.render();
        }
    }

    @Override
    public float height() {
        return 380.0F;
    }

    public static void drawAccountAvatar(ProfileUtil profileUtil, float x, float y, float width, float a, float scale) {
        int color = ScrollBar.tint(-1, a);
        if (profileUtil.hasAvatar()) {
            Draw.texture(profileUtil.avatarTexture(), x, y, width, width, 1.2F, width / 2.0F, color, true);
        } else {
            Identifier playerSkin = playerSkin();
            if (playerSkin != null) {
                SkinPreview.draw(playerSkin, x, y, width, width / 2.0F, a);
            } else {
                Draw.rect(x, y, width, width, ScrollBar.tint(536870911, a), width / 2.0F);
                String name = profileUtil.name();
                String text = name != null && !name.isBlank() ? name.substring(0, 1).toUpperCase(Locale.ROOT) : "?";
                ScrollBar.center(FontRegistry.sf_bold, text, x + width / 2.0F, y + width / 2.0F, 6.5F * scale, color);
            }
        }
    }

    @Override
    public boolean mouseClicked(Click click) {
        if (this.window == null) {
            return false;
        } else {
            float x = (float)click.x();
            float y = (float)click.y();
            int boardKey = click.button();
            if (this.framePage == this.modulesPage && this.modulesPage.binding() && boardKey >= 2) {
                return this.modulesPage.mouseClicked(x, y, boardKey);
            } else if (this.flag3) {
                this.flag3 = false;
                List recentConfigs = this.recentConfigs();
                WindowFrame sourceMenuFrame = this.configMenuFrame(recentConfigs.size());

                for (int j = 0; boardKey == 0 && j < recentConfigs.size(); j++) {
                    if (this.menuItemFrame(sourceMenuFrame, j).contains(x, y)) {
                        this.configs.load((String)recentConfigs.get(j));
                        UiSoundPlayer.button();
                        break;
                    }
                }

                return true;
            } else if (this.flag4) {
                this.flag4 = false;
                WindowFrame sourceMenuFrame = this.sourceMenuFrame();
                if (boardKey == 0 && sourceMenuFrame.contains(x, y)) {
                    if (this.sourceItemFrame(0).contains(x, y)) {
                        ProfileUtil.get().useDiscord();
                        UiSoundPlayer.button();
                    }

                    if (this.sourceItemFrame(1).contains(x, y)) {
                        UiSoundPlayer.button();
                        CustomPictures.pick(text -> ModuleToast.show(ModuleToast.Kind.ERROR, "Profile picture", text));
                    }
                }

                return true;
            } else if (boardKey == 0 && this.profileFrame().contains(x, y)) {
                ClickGuiScreen.searchActive = false;
                this.framePage.blur();
                this.flag4 = true;
                UiSoundPlayer.expand(true);
                return true;
            } else if (boardKey == 0 && this.configFrame().contains(x, y)) {
                ClickGuiScreen.searchActive = false;
                this.framePage.blur();
                this.flag3 = !this.recentConfigs().isEmpty();
                UiSoundPlayer.expand(true);
                return true;
            } else if (!this.searchFrame().contains(x, y)) {
                ClickGuiScreen.searchActive = false;
                if (boardKey == 0 && this.clickNavigation(x, y)) {
                    return true;
                } else {
                    return this.framePage.mouseClicked(x, y, boardKey) ? true : this.window.contains(x, y);
                }
            } else {
                if (boardKey != 0 || !this.text.isEmpty() && this.clearSearchFrame().contains(x, y)) {
                    this.setSearchText("");
                    if (boardKey == 0) {
                        this.startSearch();
                    } else {
                        ClickGuiScreen.searchActive = false;
                    }

                    UiSoundPlayer.searchClear();
                } else {
                    this.startSearch();
                }

                return true;
            }
        }
    }

    @Override
    public boolean mouseDragged(float lastMouseX, float lastMouseY) {
        return this.framePage.mouseDragged(lastMouseX, lastMouseY);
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
    public boolean charTyped(CharInput charInput) {
        if (!charInput.isValidChar() || this.flag4 || this.flag3) {
            return false;
        } else if (ClickGuiScreen.searchActive) {
            if (this.flag) {
                this.flag = false;
                if ("/".equals(charInput.asString())) {
                    return true;
                }
            }

            this.insertSearchText(charInput.asString());
            return true;
        } else {
            return this.framePage.charTyped(charInput);
        }
    }

    @Override
    public boolean keyPressed(int var1) {
        if (!this.flag4 && !this.flag3) {
            if (ClickGuiScreen.searchActive) {
                this.handleSearchKey(var1);
                return true;
            } else if (this.framePage.wantsKeyboard()) {
                return this.framePage.keyPressed(var1);
            } else if (var1 == 47) {
                this.startSearch();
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
    public void scroll(float lastMouseX, float lastMouseY, double var3) {
        if (!this.flag4 && !this.flag3 && this.window != null) {
            this.framePage.scroll(lastMouseX, lastMouseY, (float)var3);
        }
    }

    private WindowFrame navFrame(float var1, float var2) {
        return this.scaledFrame(5.0F, var1, 118.0F, var2);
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

        private Mode_gc(String label, String icon) {
            this.label = label;
            this.icon = icon;
        }
    }
}

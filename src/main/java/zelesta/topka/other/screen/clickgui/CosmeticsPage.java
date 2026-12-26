package zelesta.topka.other.screen.clickgui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.TextureFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.cosmetic.CosmeticItem;
import zelesta.topka.features.cosmetic.CosmeticSlot;
import zelesta.topka.features.cosmetic.CosmeticsManager;
import zelesta.topka.features.cosmetic.melee.MeleeDraw;
import zelesta.topka.features.cosmetic.melee.MeleeSkin;
import zelesta.topka.other.screen.clickgui.rows.BindRow;
import zelesta.topka.other.utils.render.Batch2D;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.UiScale;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class CosmeticsPage extends FramePage {
    private static final CosmeticSlot[] COSMETIC_SLOTS = CosmeticSlot.values();
    private static final List<String> TAB_LABELS = tabLabels();
    private static final int COSMETIC_SLOT_COUNT = COSMETIC_SLOTS.length;
    private static final String[] TEXTS = new String[]{"#47", "#21", "#24", "#42", "#41", "#48", "#43"};
    private static final int INT_VALUE_2 = 4;
    private static final float FLOAT_VALUE = 0.6F;
    private static final float FLOAT_VALUE_2 = 2.45F;
    private static final float FLOAT_VALUE_3 = 27.0F;
    private static final float FLOAT_VALUE_4 = 168.0F;
    private static final float FLOAT_VALUE_5 = 32.0F;
    private static final float FLOAT_VALUE_6 = 2.0F;
    private static final float FLOAT_VALUE_7 = 3.0F;
    private static final float FLOAT_VALUE_8 = 98.0F;
    private static final long LONG_VALUE = 220000000L;
    private static final List<CosmeticsPage.Data_gd> LIST_2 = List.of(
        CosmeticsPage.Data_gd.toggle("First person", CosmeticsManager::meleeFirstPerson, CosmeticsManager::setMeleeFirstPerson),
        CosmeticsPage.Data_gd.toggle("Third person", CosmeticsManager::meleeThirdPerson, CosmeticsManager::setMeleeThirdPerson),
        CosmeticsPage.Data_gd.slider("View scale", CosmeticsManager::meleeViewScale, meleeViewScale -> CosmeticsManager.setMeleeViewScale((float)meleeViewScale), 0.5F, 1.5F),
        CosmeticsPage.Data_gd.bind("Inspect key", CosmeticsManager::inspectKey, CosmeticsManager::setInspectKey)
    );
    private static final List<CosmeticsPage.Data_gd> LIST_3 = List.of(
        CosmeticsPage.Data_gd.toggle("PatPat", CosmeticsManager::patPatEnabled, CosmeticsManager::setPatPatEnabled),
        CosmeticsPage.Data_gd.bind("PatPat key", CosmeticsManager::patPatKey, CosmeticsManager::setPatPatKey),
        CosmeticsPage.Data_gd.toggle("Skin Wheel", CosmeticsManager::skinWheelEnabled, CosmeticsManager::setSkinWheelEnabled),
        CosmeticsPage.Data_gd.bind("Skin Wheel key", CosmeticsManager::skinWheelKey, CosmeticsManager::setSkinWheelKey)
    );
    private final Map<CosmeticItem, CosmeticsPage.Data_hg> map2 = new HashMap<>();
    private final Spring[] springs = new Spring[TAB_LABELS.size()];
    private final float[] floatValues = new float[TAB_LABELS.size()];
    private final float[] floatValues2 = new float[TAB_LABELS.size()];
    private final CosmeticItem[] cosmeticItems = new CosmeticItem[COSMETIC_SLOTS.length];
    private final Spring spring = new Spring(2.45F, 0.3, 0.86);
    private final Spring spring2 = new Spring(0.0, 0.5, 1.0);
    private int intValue;
    private int intValue2;
    private int intValue3;
    private long lastTime;
    private CosmeticsPage.Inner_jf innerJf;
    private float floatValue;
    private CosmeticsPage.Data_gd text;
    private long lastTime2;
    private long lastTime3;
    private long lastTime4;
    private double owner = 2.45F;
    private double owner2;
    private float floatValue2;
    private boolean flag;
    private boolean flag2;

    @Override
    public String icon() {
        return "S";
    }

    @Override
    public String title() {
        return "Cosmetics";
    }

    @Override
    public void opened() {
        super.opened();
        this.lastTime4 = 0L;
        this.destroyTransition();
        this.intValue = this.intValue2;
        Arrays.setAll(this.springs, var1 -> new Spring(var1 == this.intValue ? 1.0 : 0.0, 0.265, 1.0));
        Arrays.fill(this.cosmeticItems, null);
        this.ensurePreviewItem(this.intValue);
        this.lastTime2 = System.nanoTime();
    }

    @Override
    public boolean mouseClicked(float mx, float my, int var3) {
        if (this.text != null && var3 >= 2 && var3 <= 7) {
            this.bindKey(var3);
            return true;
        } else {
            return super.mouseClicked(mx, my, var3);
        }
    }

    @Override
    public boolean wantsKeyboard() {
        return this.text != null || super.wantsKeyboard();
    }

    @Override
    public void mouseReleased(int var1) {
        if (var1 == 0) {
            this.flag = false;
        }

        super.mouseReleased(var1);
    }

    @Override
    public void draw() {
        long now = System.nanoTime();
        float f = this.lastTime4 == 0L ? 0.0F : (float)(now - this.lastTime4) / 1.0E9F;
        this.lastTime4 = now;
        float y = this.head.bottom();
        float h = this.window.bottom() - 10.0F * this.s - y;
        WindowFrame main = new WindowFrame(this.head.x(), y, 168.0F * this.s, h);
        WindowFrame windowFrame = new WindowFrame(main.right() + 7.0F * this.s, y, this.head.right() - main.right() - 7.0F * this.s, h);
        WindowFrame main2 = new WindowFrame(windowFrame.x(), windowFrame.y() + 40.0F * this.s, windowFrame.w(), windowFrame.h() - 40.0F * this.s);
        WindowFrame windowFrame2 = new WindowFrame(main.x(), y, this.head.w() + 4.0F * this.s, h);
        float clamped = this.innerJf == null ? 1.0F : Math.clamp((float)(now - this.lastTime) / 2.2E8F, 0.0F, 1.0F);
        float f4 = 1.0F - smoothStep(clamped);
        this.floatValue = this.a * smoothStep(Math.clamp((clamped - 0.52F) / 0.4F, 0.0F, 1.0F));
        float f5 = (float)this.intValue3 * (1.0F - clamped) * (1.0F - clamped) * this.s;
        this.inert = this.intValue2 != this.intValue || f4 > 0.5F;
        ScrollBar.panel(main, 0.0F, 0.0F, this.s, this.a);
        this.drawPreview(main, Math.min(f, 0.06F), f5);
        float beginMain = main2.y() - this.listOffset(main2, this.gridHeight(this.intValue));
        this.beginClip(new WindowFrame(main2.x() - 2.0F * this.s, main2.y(), main2.w() + 4.0F * this.s, main2.h()));
        if (this.intValue == COSMETIC_SLOT_COUNT) {
            this.drawOptions(main2, beginMain);
        } else {
            this.drawCatalog(main2, beginMain, f5);
        }

        this.endClip();
        this.inert = false;
        if (f4 > 0.0F) {
            this.innerJf.draw(windowFrame2, this.a * f4);
        }

        if (this.intValue2 != this.intValue) {
            this.captureTransition(windowFrame2);
            this.lastTime = System.nanoTime();
            this.intValue3 = Integer.compare(this.intValue2, this.intValue);
            this.intValue = this.intValue2;
            this.toTop();
            this.ensurePreviewItem(this.intValue);
        } else if (clamped >= 1.0F) {
            this.destroyTransition();
        }

        this.drawTabs(new WindowFrame(windowFrame.x(), windowFrame.y(), windowFrame.w(), 32.0F * this.s));
    }

    @Override
    public void blur() {
        super.blur();
        this.text = null;
        this.flag = false;
    }

    private void captureTransition(WindowFrame windowFrame) {
        MinecraftClient client = MinecraftClient.getInstance();
        Framebuffer framebuffer = client.getFramebuffer();
        if (framebuffer != null && framebuffer.getColorAttachment() != null && framebuffer.textureWidth > 0 && framebuffer.textureHeight > 0) {
            float f = 2.0F * UiScale.get();
            int clamped = Math.clamp((long)((int)Math.ceil((double)(windowFrame.right() * f))), 1, framebuffer.textureWidth);
            int clamped2 = Math.clamp((long)(framebuffer.textureHeight - (int)Math.floor((double)(windowFrame.y() * f))), 1, framebuffer.textureHeight);
            if (this.innerJf == null || !this.innerJf.matches(clamped, clamped2)) {
                this.innerJf = new CosmeticsPage.Inner_jf(clamped, clamped2);
                client.getTextureManager().registerTexture(CosmeticsPage.Inner_jf.COSMETICS_TRANSITION, this.innerJf);
            }

            this.innerJf.u1 = windowFrame.x() * f / (float)clamped;
            this.innerJf.v1 = ((float)framebuffer.textureHeight - windowFrame.y() * f) / (float)clamped2;
            this.innerJf.u2 = windowFrame.right() * f / (float)clamped;
            this.innerJf.v2 = ((float)framebuffer.textureHeight - windowFrame.bottom() * f) / (float)clamped2;
            RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(framebuffer.getColorAttachment(), this.innerJf.getGlTexture(), 0, 0, 0, 0, 0, clamped, clamped2);
        } else {
            this.destroyTransition();
        }
    }

    @Override
    public boolean sidePanel() {
        return false;
    }

    @Override
    public boolean keyPressed(int var1) {
        if (this.text == null) {
            return super.keyPressed(var1);
        } else {
            if (var1 == 256) {
                this.text = null;
            } else {
                this.bindKey(var1 != 261 && var1 != 259 ? var1 : -1);
            }

            return true;
        }
    }

    private static float smoothStep(float var0) {
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private void selectSlot(int var1) {
        this.intValue2 = var1;

        for (int i = 0; i < this.springs.length; i++) {
            this.springs[i].setOwner(i == var1 ? 1.0 : 0.0);
        }

        this.text = null;
        this.flag = false;
    }

    private void snapRotation() {
        this.owner = (double)Math.round((this.spring.get() - 2.45F) / (Math.PI * 2)) * Math.PI * 2.0 + 2.45F;
    }

    private void drawPreview(WindowFrame main, float var2, float var3) {
        if (this.intValue == COSMETIC_SLOT_COUNT) {
            this.beginClip(main.inset(0.55F * this.s, 0.55F * this.s));
            this.drawWearing(main);
            this.endClip();
        } else {
            int i = ScrollBar.tint(ScrollBar.accent(), this.a * 0.16F);
            Draw.gradientRect(main.x(), main.y(), main.w(), main.h(), new int[]{0, 0, i, i}, 6.0F * this.s);
            this.beginClip(main.inset(0.55F * this.s, 0.55F * this.s));
            this.drawItemPreview(main, var2, var3);
            this.endClip();
            CosmeticItem cosmeticItem = this.cosmeticItems[this.intValue];
            if (cosmeticItem != null) {
                boolean isEquipped = CosmeticsManager.isEquipped(cosmeticItem);
                this.button(
                    "equip",
                    new WindowFrame(main.x() + 10.0F * this.s, main.bottom() - 26.0F * this.s, main.w() - 20.0F * this.s, 18.0F * this.s),
                    isEquipped ? "#38" : "#52",
                    isEquipped ? "Take off" : "Wear",
                    isEquipped ? FramePage.Mode_er.NORMAL : FramePage.Mode_er.PRIMARY,
                    () -> this.toggleItem(cosmeticItem)
                );
            }
        }
    }

    private void destroyTransition() {
        if (this.innerJf != null) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(CosmeticsPage.Inner_jf.COSMETICS_TRANSITION);
            this.innerJf = null;
        }
    }

    private float gridHeight(int var1) {
        if (var1 == COSMETIC_SLOT_COUNT) {
            return Math.max(this.groupHeight(LIST_2), this.groupHeight(LIST_3));
        } else {
            int i = CosmeticsManager.catalog(COSMETIC_SLOTS[var1]).size();
            int j = (i + 4 - 1) / 4;
            return Math.max(0.0F, (float)j * 98.0F * this.s + (float)(j - 1) * 7.0F * this.s);
        }
    }

    private void drawCatalog(WindowFrame main, float beginMain, float var3) {
        CosmeticSlot cosmeticSlot = COSMETIC_SLOTS[this.intValue];
        List list = CosmeticsManager.catalog(cosmeticSlot);
        if (list.isEmpty()) {
            Unnamed_Dcx.draw(TEXTS[this.intValue], main.cx(), main.y() + 40.0F * this.s, 12.0F * this.s, ScrollBar.tint(-1962934273, this.a));
            ScrollBar.center(
                FontRegistry.sf_medium, "Nothing here yet", main.cx(), main.y() + 56.0F * this.s, 8.4F * this.s, ScrollBar.tint(-1107296257, this.a)
            );
        } else {
            float w = this.cardWidth(main);
            float h = 98.0F * this.s;
            float f2 = 18.0F * this.s;

            for (int i = 0; i < list.size(); i++) {
                CosmeticItem cosmeticItem = (CosmeticItem)list.get(i);
                float x = main.x() + (float)(i % 4) * (w + 7.0F * this.s);
                float y = beginMain + (float)(i / 4) * (h + 7.0F * this.s);
                WindowFrame frame = new WindowFrame(x, y, w, h);
                if (!(frame.bottom() < main.y()) && !(y > main.bottom())) {
                    boolean isEquipped = CosmeticsManager.isEquipped(cosmeticItem);
                    boolean flag1 = this.cosmeticItems[this.intValue] == cosmeticItem;
                    boolean flag2x = this.hovered(frame);
                    CosmeticsPage.Data_hg ifAbsent = this.map2.computeIfAbsent(cosmeticItem, cosmeticItem2 -> new CosmeticsPage.Data_hg(flag1, isEquipped));
                    float clamped = Math.clamp(ifAbsent.on().setOwner(flag1 ? 1.0 : 0.0).getFloat(), 0.0F, 1.1F);
                    ScrollBar.panel(frame, Math.min(clamped, 1.0F), this.hover(ifAbsent, frame), this.s, this.a);
                    WindowFrame windowFrame = new WindowFrame(
                        frame.x() + 4.0F * this.s, frame.y() + 4.0F * this.s, frame.w() - 8.0F * this.s, frame.h() - f2 - 4.0F * this.s
                    );
                    Draw.gradientRect(
                        windowFrame.x(),
                        windowFrame.y(),
                        windowFrame.w(),
                        windowFrame.h(),
                        new int[]{
                            0,
                            0,
                            ScrollBar.tint(ScrollBar.accent(), this.a * 0.1F * Math.min(clamped, 1.0F)),
                            ScrollBar.tint(ScrollBar.accent(), this.a * 0.1F * Math.min(clamped, 1.0F))
                        },
                        4.5F * this.s
                    );
                    Draw.rect(
                        windowFrame.cx() - windowFrame.w() * 0.26F,
                        windowFrame.bottom() - 9.0F * this.s,
                        windowFrame.w() * 0.52F,
                        5.0F * this.s,
                        ScrollBar.tint(1426063360, this.a),
                        2.5F * this.s
                    );
                    float f6 = ifAbsent.turn().setOwner(flag2x ? 1.0 : 0.0).getFloat();
                    float f7 = cosmeticSlot == CosmeticSlot.MELEE ? 0.0F : 1.9000001F + f6 * 0.9F;
                    drawItem(
                        cosmeticItem,
                        windowFrame.cx() + 7.0F * var3,
                        windowFrame.cy() - f6 * 1.5F * this.s,
                        windowFrame.w() * 0.92F,
                        windowFrame.h() * 0.92F,
                        f7,
                        this.a
                    );
                    float centerY = frame.bottom() - f2 / 2.0F - 1.0F * this.s;
                    String text = FontRegistry.sf_medium.fit(cosmeticItem.displayName(), 8.0F * this.s, frame.w() - 12.0F * this.s);
                    ScrollBar.center(
                        FontRegistry.sf_medium, text, frame.cx(), centerY, 8.0F * this.s, ScrollBar.tint(!flag1 && !flag2x ? -1107296257 : -1, this.floatValue)
                    );
                    float clamped2 = Math.clamp(ifAbsent.worn().setOwner(isEquipped ? 1.0 : 0.0).getFloat(), 0.0F, 1.3F);
                    if (clamped2 > 0.02F) {
                        float width = 11.0F * this.s * clamped2;
                        float centerX = windowFrame.right() - 7.5F * this.s;
                        float centerY2 = windowFrame.y() + 7.5F * this.s;
                        Draw.rect(centerX - width / 2.0F, centerY2 - width / 2.0F, width, width, ScrollBar.tint(-1, this.a * Math.min(clamped2, 1.0F)), width / 2.0F);
                        Unnamed_Dcx.check(centerX, centerY2, width * 0.66F, ScrollBar.tint(-16381941, this.a * Math.min(clamped2, 1.0F)));
                    }

                    this.action(frame, () -> {
                        if (flag1) {
                            this.toggleItem(cosmeticItem);
                        } else {
                            this.setPreviewItem(cosmeticItem);
                            UiSoundPlayer.button();
                        }
                    });
                }
            }
        }
    }

    private void drawTabs(WindowFrame frame) {
        ScrollBar.track(frame, this.s, this.a);
        float f = frame.w() / this.s - 4.0F;
        float f1 = 0.0F;
        float f2 = 0.0F;

        for (int i = 0; i < TAB_LABELS.size(); i++) {
            float f3 = this.floatValues2[i] = this.springs[i].getFloat();
            this.floatValues[i] = f3 * (FontRegistry.sf_bold.getWidth(TAB_LABELS.get(i), 8.0F) + 6.0F);
            f1 += this.floatValues[i];
            f2 += (float)i * f3;
        }

        float f13 = (f - 3.0F * (float)(TAB_LABELS.size() - 1) - f1) / (float)TAB_LABELS.size();
        float f14 = Math.clamp(f2, 0.0F, (float)TAB_LABELS.size() - 1.0F) * (f13 + 3.0F);
        float f4 = 28.0F;
        float x = frame.x() + 2.0F * this.s;
        ScrollBar.thumb(new WindowFrame(x + f14 * this.s, frame.y() + 2.0F * this.s, (f13 + f1) * this.s, f4 * this.s), this.s, this.a);
        float x2 = x;

        for (int j = 0; j < TAB_LABELS.size(); j++) {
            int k = j;
            WindowFrame frame2 = new WindowFrame(x2, frame.y(), (f13 + this.floatValues[j]) * this.s, frame.h());
            boolean flagx = j == this.intValue;
            float f7 = this.hover(TAB_LABELS.get(j), frame2);
            float progress = this.floatValues2[j];
            float centerX = x2 + f13 / 2.0F * this.s;
            int from = ScrollBar.mix(-1962934273, -1, Math.max(progress, 0.7F * f7));
            ScrollBar.accentIcon(TEXTS[j], centerX, frame.cy(), 11.0F * this.s, from, progress, this.a);
            if (progress > 0.6F) {
                float x3 = x2 + (f13 - 3.0F - 6.0F * (1.0F - progress)) * this.s;
                float f11 = smoothStep((progress - 0.6F) / 0.4F);
                float maxWidth = this.floatValues[j] * this.s / progress;
                ScrollBar.label(FontRegistry.sf_bold, TAB_LABELS.get(j), x3, frame.cy(), 8.0F * this.s, maxWidth, ScrollBar.tint(-1, this.a * f11));
            }

            if (j < COSMETIC_SLOT_COUNT && CosmeticsManager.equipped(COSMETIC_SLOTS[j]) != null) {
                Draw.rect(centerX + 5.0F * this.s, frame.cy() - 8.0F * this.s, 3.6F * this.s, 3.6F * this.s, ScrollBar.tint(-10826874, this.a), 1.7F * this.s);
            }

            if (!flagx) {
                this.action(frame2, () -> {
                    this.selectSlot(k);
                    UiSoundPlayer.chip(k, TAB_LABELS.size());
                });
            }

            x2 = frame2.right() + 3.0F * this.s;
        }
    }

    private void setPreviewItem(CosmeticItem previewItem) {
        if (this.cosmeticItems[this.intValue] != previewItem) {
            this.cosmeticItems[this.intValue] = previewItem;
            this.lastTime2 = System.nanoTime();
            this.snapRotation();
        }
    }

    private void drawItemPreview(WindowFrame main, float var2, float var3) {
        CosmeticSlot cosmeticSlot = COSMETIC_SLOTS[this.intValue];
        CosmeticItem cosmeticItem = this.cosmeticItems[this.intValue];
        if (cosmeticItem != null && CosmeticsManager.catalog(cosmeticSlot).contains(cosmeticItem)) {
            boolean isEquipped = CosmeticsManager.isEquipped(cosmeticItem);
            float x = main.x() + 10.0F * this.s;
            float maxWidth = main.w() - 20.0F * this.s;
            ScrollBar.label(
                FontRegistry.sf_bold, cosmeticItem.displayName(), x, main.y() + 15.0F * this.s, 10.4F * this.s, maxWidth, ScrollBar.tint(-1, this.floatValue)
            );
            ScrollBar.label(
                FontRegistry.sf_regular,
                isEquipped ? cosmeticSlot.displayName + ", wearing" : cosmeticSlot.displayName,
                x,
                main.y() + 27.0F * this.s,
                7.8F * this.s,
                maxWidth,
                ScrollBar.tint(isEquipped ? -10826874 : -1962934273, this.floatValue)
            );
            WindowFrame frame = new WindowFrame(main.x(), main.y() + 36.0F * this.s, main.w(), main.h() - 36.0F * this.s - 52.0F * this.s);
            boolean flag1 = cosmeticSlot == CosmeticSlot.MELEE;
            if (!this.flag && !flag1) {
                this.owner += (double)(var2 * 0.6F);
            }

            float f2 = flag1 ? 0.0F : (float)this.spring.setOwner(this.owner).get();
            float f3 = Math.max(0.0F, (float)(System.nanoTime() - this.lastTime2) / 1.0E9F);
            float f4 = 1.0F - (float)Math.exp((double)(-14.0F * f3));
            float f5 = frame.bottom() - 4.0F * this.s;
            float f6 = (float)(System.nanoTime() - this.lastTime3) / 1.0E9F;
            if (!this.inert && f6 < 0.7F) {
                float f7 = f6 / 0.7F;
                float width = main.w() * (0.4F + 0.5F * f7);
                float height = width * 0.18F;
                Draw.outline(
                    main.cx() - width / 2.0F, f5 - height / 2.0F, width, height, 1.2F * this.s, ScrollBar.tint(ScrollBar.accent(), this.a * (1.0F - f7) * 0.9F), height / 2.0F
                );
            }

            float width = main.w() * 0.46F;
            Draw.rect(main.cx() - width / 2.0F, f5 - 3.0F * this.s, width, 6.0F * this.s, ScrollBar.tint(1023410176, this.a), 3.0F * this.s);
            float f12 = this.spring2.setOwner(0.0).getFloat();
            float f13 = 0.9F + 0.1F * f4;
            drawItem(
                cosmeticItem,
                main.cx() + 12.0F * var3,
                frame.cy() + (4.0F - 8.0F * f4) * this.s - f12 * 4.0F * this.s,
                frame.w() * (0.9F + 0.06F * f12) * f13,
                frame.h() * 0.94F * f13,
                f2,
                this.a
            );
            if (!flag1) {
                float f10 = Math.clamp(1.0F - f3 / 2.5F, 0.0F, 1.0F) * (this.flag2 ? 0.0F : 1.0F);
                if (f10 > 0.01F) {
                    ScrollBar.center(
                        FontRegistry.sf_regular,
                        "Drag to turn",
                        main.cx(),
                        frame.bottom() + 6.0F * this.s,
                        7.8F * this.s,
                        ScrollBar.tint(1728053247, this.a * f10)
                    );
                }

                this.draggable(frame, (var1x, var2x) -> {
                    if (!this.flag) {
                        this.flag = true;
                        this.floatValue2 = var1x;
                        this.owner2 = this.owner;
                    } else {
                        this.flag2 = true;
                        this.owner = this.owner2 + (double)(var1x - this.floatValue2) * Math.PI * 2.4;
                    }
                });
            }

            CosmeticItem cosmeticItem2 = CosmeticsManager.equipped(cosmeticSlot);
            String text = cosmeticItem2 != null && cosmeticItem2 != cosmeticItem ? "Replaces " + cosmeticItem2.displayName() : null;
            if (text != null) {
                ScrollBar.center(
                    FontRegistry.sf_regular,
                    FontRegistry.sf_regular.fit(text, 7.8F * this.s, maxWidth),
                    main.cx(),
                    main.bottom() - 35.0F * this.s,
                    7.8F * this.s,
                    ScrollBar.tint(-1962934273, this.floatValue)
                );
            }
        } else {
            Unnamed_Dcx.draw(TEXTS[this.intValue], main.cx(), main.cy() - 9.0F * this.s, 12.0F * this.s, ScrollBar.tint(-1962934273, this.a));
            ScrollBar.center(FontRegistry.sf_medium, "Pick an item", main.cx(), main.cy() + 7.0F * this.s, 8.4F * this.s, ScrollBar.tint(-1962934273, this.a));
        }
    }

    private void drawOptions(WindowFrame main, float beginMain) {
        FramePage.Inner_ge inner = new FramePage.Inner_ge(this, main, beginMain);
        this.drawOptionGroup(inner.next(this.groupHeight(LIST_2)), "#48", "Melee", LIST_2, 0);
        this.drawOptionGroup(inner.next(this.groupHeight(LIST_3)), "F", "Interactions", LIST_3, 1);
    }

    private void drawWearing(WindowFrame main) {
        float x = main.x() + 10.0F * this.s;
        float maxWidth = main.w() - 20.0F * this.s;
        ScrollBar.label(FontRegistry.sf_bold, "Wearing", x, main.y() + 15.0F * this.s, 10.4F * this.s, maxWidth, ScrollBar.tint(-1, this.floatValue));
        ScrollBar.label(
            FontRegistry.sf_regular, "Tap a slot to change it", x, main.y() + 27.0F * this.s, 7.8F * this.s, maxWidth, ScrollBar.tint(-1962934273, this.floatValue)
        );
        float f2 = main.y() + 40.0F * this.s;

        for (int i = 0; i < COSMETIC_SLOTS.length; i++) {
            int j = i;
            CosmeticItem cosmeticItem = CosmeticsManager.equipped(COSMETIC_SLOTS[i]);
            WindowFrame frame = new WindowFrame(main.x() + 4.0F * this.s, f2 + (float)i * 24.0F * this.s, main.w() - 8.0F * this.s, 22.0F * this.s);
            float f3 = this.enter(i);
            float a = this.a * f3;
            this.rowFill("wear " + i, frame, false);
            Draw.rect(
                frame.x() + 5.0F * this.s,
                frame.cy() - 7.0F * this.s,
                14.0F * this.s,
                14.0F * this.s,
                ScrollBar.tint(cosmeticItem == null ? 352321535 : 620756991, a),
                4.0F * this.s
            );
            Unnamed_Dcx.draw(
                TEXTS[i], frame.x() + 12.0F * this.s, frame.cy(), 8.6F * this.s, ScrollBar.tint(cosmeticItem == null ? -1962934273 : -1, a)
            );
            ScrollBar.label(
                FontRegistry.sf_medium,
                COSMETIC_SLOTS[i].displayName,
                frame.x() + 24.0F * this.s + (1.0F - f3) * 6.0F * this.s,
                frame.cy(),
                8.6F * this.s,
                frame.w() * 0.45F,
                ScrollBar.tint(-1107296257, a)
            );
            String displayName = cosmeticItem == null ? "None" : cosmeticItem.displayName();
            ScrollBar.right(
                FontRegistry.sf_medium,
                FontRegistry.sf_medium.fit(displayName, 8.4F * this.s, frame.w() * 0.5F - 8.0F * this.s),
                frame.right() - 6.0F * this.s,
                frame.cy(),
                8.4F * this.s,
                ScrollBar.tint(cosmeticItem == null ? 1728053247 : -1, a)
            );
            this.action(frame, () -> {
                this.selectSlot(j);
                UiSoundPlayer.chip(j, TAB_LABELS.size());
            });
        }
    }

    private void ensurePreviewItem(int var1) {
        if (var1 != COSMETIC_SLOT_COUNT && this.cosmeticItems[var1] == null) {
            List list = CosmeticsManager.catalog(COSMETIC_SLOTS[var1]);
            CosmeticItem cosmeticItem = CosmeticsManager.equipped(COSMETIC_SLOTS[var1]);
            this.cosmeticItems[var1] = cosmeticItem != null ? cosmeticItem : (list.isEmpty() ? null : (CosmeticItem)list.getFirst());
        }
    }

    private static List<String> tabLabels() {
        ArrayList list = new ArrayList();

        for (CosmeticSlot cosmeticSlot : COSMETIC_SLOTS) {
            list.add(cosmeticSlot.displayName);
        }

        list.add("Options");
        return List.copyOf(list);
    }

    private float cardWidth(WindowFrame main) {
        return (main.w() - 7.0F * this.s * 3.0F) / 4.0F;
    }

    private float groupHeight(List<CosmeticsPage.Data_gd> list) {
        float f = 24.5F * this.s;

        for (CosmeticsPage.Data_gd data : list) {
            f += (data.value() != null ? 27.0F : 19.5F) * this.s;
        }

        return f;
    }

    private static void drawItem(CosmeticItem previewItem, float var1, float var2, float var3, float var4, float var5, float a) {
        boolean flagx = MeleeDraw.INSTANCE.draw(previewItem, var1, var2, var3, var4, var5, a);
        if (!flagx && previewItem instanceof MeleeSkin meleeSkin) {
            Identifier icon = meleeSkin.icon;
            float width = Math.min(var3, var4) * 0.92F;
            Draw.texture(icon, var1 - width / 2.0F, var2 - width / 2.0F, width, width, ScrollBar.tint(-1, a));
        }
    }

    private void bindKey(int var1) {
        this.text.setKey().accept(var1);
        this.text = null;
        if (var1 == -1) {
            UiSoundPlayer.bindReset();
        } else {
            UiSoundPlayer.bindSet();
        }
    }

    private void drawOptionGroup(WindowFrame windowFrame, String text, String text2, List<CosmeticsPage.Data_gd> list, int var5) {
        float f = this.enter(var5);
        WindowFrame windowFrame2 = this.openGroup(windowFrame, text, text2, null, f);
        WindowFrame windowFrame3 = this.groupBody(windowFrame2);
        float y = windowFrame3.y();

        for (CosmeticsPage.Data_gd text3 : list) {
            if (text3.toggle() != null) {
                boolean isToggled = text3.toggle().getAsBoolean();
                this.toggleRow(
                    new WindowFrame(windowFrame3.x(), y, windowFrame3.w(), 19.5F * this.s),
                    text3.label(),
                    isToggled,
                    () -> text3.setToggle().accept(!isToggled)
                );
                y += 19.5F * this.s;
            } else if (text3.value() != null) {
                double d0 = text3.value().getAsDouble();
                this.slider(
                    new WindowFrame(windowFrame3.x() + 4.2F * this.s, y + 1.5F * this.s, windowFrame3.w() - 8.4F * this.s, 25.0F * this.s),
                    text3.label(),
                    String.format(Locale.ROOT, "x%.2f", d0),
                    (float)((d0 - (double)text3.min()) / (double)(text3.max() - text3.min())),
                    var1x -> text3.setValue()
                            .accept(
                                (double)Math.round(
                                        ((double)text3.min() + (double)(text3.max() - text3.min()) * var1x)
                                            * 20.0
                                    )
                                    / 20.0
                            )
                );
                y += 27.0F * this.s;
            } else {
                WindowFrame frame = new WindowFrame(windowFrame3.x(), y, windowFrame3.w(), 19.5F * this.s);
                boolean listening = this.text == text3;
                String text4 = BindRow.shortKey(text3.key().getAsInt());
                float w = ScrollBar.keycapWidth(listening ? "..." : text4, this.s);
                WindowFrame windowFrame4 = new WindowFrame(frame.right() - 4.2F * this.s - w, frame.cy() - 5.35F * this.s, w, 10.7F * this.s);
                this.rowFill(text3, frame, listening);
                this.rowLabel(listening ? "Press a key" : text3.label(), frame, true, windowFrame4.x());
                ScrollBar.keycap(
                    text3,
                    windowFrame4.x(),
                    windowFrame4.y(),
                    windowFrame4.w(),
                    windowFrame4.h(),
                    text4,
                    this.hovered(frame) ? 1.0F : 0.0F,
                    listening,
                    this.s,
                    this.a
                );
                this.action(frame, () -> {
                    this.text = listening ? null : text3;
                    if (this.text != null) {
                        UiSoundPlayer.bindStart();
                    }
                });
                y += 19.5F * this.s;
            }
        }

        this.closeGroup();
    }

    private void toggleItem(CosmeticItem cosmeticItem) {
        CosmeticsManager.toggle(cosmeticItem);
        boolean isEquipped = CosmeticsManager.isEquipped(cosmeticItem);
        if (isEquipped) {
            this.lastTime3 = System.nanoTime();
            this.spring2.push(7.0);
        }

        UiSoundPlayer.toggle(isEquipped);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_gd(
        String label,
        BooleanSupplier toggle,
        Consumer<Boolean> setToggle,
        IntSupplier key,
        IntConsumer setKey,
        DoubleSupplier value,
        DoubleConsumer setValue,
        float min,
        float max
    ) {
        public static CosmeticsPage.Data_gd bind(String label, IntSupplier intSupplier, IntConsumer setKey) {
            return new CosmeticsPage.Data_gd(label, null, null, intSupplier, setKey, null, null, 0.0F, 0.0F);
        }

        public static CosmeticsPage.Data_gd toggle(String label, BooleanSupplier toggle, Consumer<Boolean> setToggle) {
            return new CosmeticsPage.Data_gd(label, toggle, setToggle, null, null, null, null, 0.0F, 0.0F);
        }

        public static CosmeticsPage.Data_gd slider(String label, DoubleSupplier doubleSupplier, DoubleConsumer setValue, float min, float max) {
            return new CosmeticsPage.Data_gd(label, null, null, null, null, doubleSupplier, setValue, min, max);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_hg(Spring turn, Spring on, Spring worn) {
        public Data_hg(boolean var1, boolean var2) {
            this(new Spring(0.0, 0.34, 0.7), new Spring(var1 ? 1.0 : 0.0, 0.3, 0.66), new Spring(var2 ? 1.0 : 0.0, 0.3, 0.5));
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_jf extends AbstractTexture {
        private static final Identifier COSMETICS_TRANSITION = Identifier.of("client", "cosmetics_transition");
        private float u1;
        private float v1;
        private float u2;
        private float v2;

        public Inner_jf(int var1, int var2) {
            this.glTexture = RenderSystem.getDevice().createTexture(() -> "client:cosmetics_transition", 5, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.glTextureView = RenderSystem.getDevice().createTextureView(this.glTexture);
            this.sampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        }

        public boolean matches(int var1, int var2) {
            return this.glTexture != null && !this.glTexture.isClosed() && this.glTexture.getWidth(0) == var1 && this.glTexture.getHeight(0) == var2;
        }

        public void draw(WindowFrame windowFrame, float a) {
            Draw.texture(
                COSMETICS_TRANSITION,
                windowFrame.x(),
                windowFrame.y(),
                windowFrame.w(),
                windowFrame.h(),
                this.u1,
                this.v1,
                this.u2,
                this.v2,
                ScrollBar.tint(-1, a),
                1.0F,
                0.0F
            );
            Batch2D.flushPending();
        }
    }
}

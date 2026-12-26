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
    private static final List<String> LIST = priv_mqg();
    private static final int INT_VALUE = COSMETIC_SLOTS.length;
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
        CosmeticsPage.Data_gd.slider("View scale", CosmeticsManager::meleeViewScale, var0 -> CosmeticsManager.setMeleeViewScale((float)var0), 0.5F, 1.5F),
        CosmeticsPage.Data_gd.bind("Inspect key", CosmeticsManager::inspectKey, CosmeticsManager::setInspectKey)
    );
    private static final List<CosmeticsPage.Data_gd> LIST_3 = List.of(
        CosmeticsPage.Data_gd.toggle("PatPat", CosmeticsManager::patPatEnabled, CosmeticsManager::setPatPatEnabled),
        CosmeticsPage.Data_gd.bind("PatPat key", CosmeticsManager::patPatKey, CosmeticsManager::setPatPatKey),
        CosmeticsPage.Data_gd.toggle("Skin Wheel", CosmeticsManager::skinWheelEnabled, CosmeticsManager::setSkinWheelEnabled),
        CosmeticsPage.Data_gd.bind("Skin Wheel key", CosmeticsManager::skinWheelKey, CosmeticsManager::setSkinWheelKey)
    );
    private final Map<CosmeticItem, CosmeticsPage.Data_hg> map = new HashMap<>();
    private final Spring[] springs = new Spring[LIST.size()];
    private final float[] floatValues = new float[LIST.size()];
    private final float[] floatValues2 = new float[LIST.size()];
    private final CosmeticItem[] cosmeticItems = new CosmeticItem[COSMETIC_SLOTS.length];
    private final Spring spring = new Spring(2.45F, 0.3, 0.86);
    private final Spring spring2 = new Spring(0.0, 0.5, 1.0);
    private int intValue;
    private int intValue2;
    private int intValue3;
    private long longValue;
    private CosmeticsPage.Inner_jf innerJf;
    private float floatValue;
    private CosmeticsPage.Data_gd dataGd;
    private long longValue2;
    private long longValue3;
    private long longValue4;
    private double doubleValue = 2.45F;
    private double doubleValue2;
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
        this.longValue4 = 0L;
        this.priv_tqh();
        this.intValue = this.intValue2;
        Arrays.setAll(this.springs, var1 -> new Spring(var1 == this.intValue ? 1.0 : 0.0, 0.265, 1.0));
        Arrays.fill(this.cosmeticItems, null);
        this.priv_yqg(this.intValue);
        this.longValue2 = System.nanoTime();
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3) {
        if (this.dataGd != null && var3 >= 2 && var3 <= 7) {
            this.priv_uqh(var3);
            return true;
        } else {
            return super.mouseClicked(var1, var2, var3);
        }
    }

    @Override
    public boolean wantsKeyboard() {
        return this.dataGd != null || super.wantsKeyboard();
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
        long i = System.nanoTime();
        float f = this.longValue4 == 0L ? 0.0F : (float)(i - this.longValue4) / 1.0E9F;
        this.longValue4 = i;
        float f1 = this.head.bottom();
        float f2 = this.window.bottom() - 10.0F * this.s - f1;
        WindowFrame windowframe = new WindowFrame(this.head.x(), f1, 168.0F * this.s, f2);
        WindowFrame windowframe1 = new WindowFrame(windowframe.right() + 7.0F * this.s, f1, this.head.right() - windowframe.right() - 7.0F * this.s, f2);
        WindowFrame windowframe2 = new WindowFrame(windowframe1.x(), windowframe1.y() + 40.0F * this.s, windowframe1.w(), windowframe1.h() - 40.0F * this.s);
        WindowFrame windowframe3 = new WindowFrame(windowframe.x(), f1, this.head.w() + 4.0F * this.s, f2);
        float f3 = this.innerJf == null ? 1.0F : Math.clamp((float)(i - this.longValue) / 2.2E8F, 0.0F, 1.0F);
        float f4 = 1.0F - priv_aqh(f3);
        this.floatValue = this.a * priv_aqh(Math.clamp((f3 - 0.52F) / 0.4F, 0.0F, 1.0F));
        float f5 = (float)this.intValue3 * (1.0F - f3) * (1.0F - f3) * this.s;
        this.inert = this.intValue2 != this.intValue || f4 > 0.5F;
        ScrollBar.panel(windowframe, 0.0F, 0.0F, this.s, this.a);
        this.priv_cqh(windowframe, Math.min(f, 0.06F), f5);
        float f6 = windowframe2.y() - this.listOffset(windowframe2, this.priv_kqh(this.intValue));
        this.beginClip(new WindowFrame(windowframe2.x() - 2.0F * this.s, windowframe2.y(), windowframe2.w() + 4.0F * this.s, windowframe2.h()));
        if (this.intValue == INT_VALUE) {
            this.priv_zqh(windowframe2, f6);
        } else {
            this.priv_dqh(windowframe2, f6, f5);
        }

        this.endClip();
        this.inert = false;
        if (f4 > 0.0F) {
            this.innerJf.draw(windowframe3, this.a * f4);
        }

        if (this.intValue2 != this.intValue) {
            this.priv_bqh(windowframe3);
            this.longValue = System.nanoTime();
            this.intValue3 = Integer.compare(this.intValue2, this.intValue);
            this.intValue = this.intValue2;
            this.toTop();
            this.priv_yqg(this.intValue);
        } else if (f3 >= 1.0F) {
            this.priv_tqh();
        }

        this.priv_jqh(new WindowFrame(windowframe1.x(), windowframe1.y(), windowframe1.w(), 32.0F * this.s));
    }

    @Override
    public void blur() {
        super.blur();
        this.dataGd = null;
        this.flag = false;
    }

    private void priv_bqh(WindowFrame var1) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        Framebuffer framebuffer = minecraftclient.getFramebuffer();
        if (framebuffer != null && framebuffer.getColorAttachment() != null && framebuffer.textureWidth > 0 && framebuffer.textureHeight > 0) {
            float f = 2.0F * UiScale.get();
            int i = Math.clamp((long)((int)Math.ceil((double)(var1.right() * f))), 1, framebuffer.textureWidth);
            int j = Math.clamp((long)(framebuffer.textureHeight - (int)Math.floor((double)(var1.y() * f))), 1, framebuffer.textureHeight);
            if (this.innerJf == null || !this.innerJf.matches(i, j)) {
                this.innerJf = new CosmeticsPage.Inner_jf(i, j);
                minecraftclient.getTextureManager().registerTexture(CosmeticsPage.Inner_jf.IDENTIFIER, this.innerJf);
            }

            this.innerJf.floatValue = var1.x() * f / (float)i;
            this.innerJf.floatValue2 = ((float)framebuffer.textureHeight - var1.y() * f) / (float)j;
            this.innerJf.floatValue3 = var1.right() * f / (float)i;
            this.innerJf.floatValue4 = ((float)framebuffer.textureHeight - var1.bottom() * f) / (float)j;
            RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(framebuffer.getColorAttachment(), this.innerJf.getGlTexture(), 0, 0, 0, 0, 0, i, j);
        } else {
            this.priv_tqh();
        }
    }

    @Override
    public boolean sidePanel() {
        return false;
    }

    @Override
    public boolean keyPressed(int var1) {
        if (this.dataGd == null) {
            return super.keyPressed(var1);
        } else {
            if (var1 == 256) {
                this.dataGd = null;
            } else {
                this.priv_uqh(var1 != 261 && var1 != 259 ? var1 : -1);
            }

            return true;
        }
    }

    private static float priv_aqh(float var0) {
        return var0 * var0 * (3.0F - 2.0F * var0);
    }

    private void priv_nqg(int var1) {
        this.intValue2 = var1;

        for (int i = 0; i < this.springs.length; i++) {
            this.springs[i].setOwner(i == var1 ? 1.0 : 0.0);
        }

        this.dataGd = null;
        this.flag = false;
    }

    private void priv_bbqg() {
        this.doubleValue = (double)Math.round((this.spring.get() - 2.45F) / (Math.PI * 2)) * Math.PI * 2.0 + 2.45F;
    }

    private void priv_cqh(WindowFrame var1, float var2, float var3) {
        if (this.intValue == INT_VALUE) {
            this.beginClip(var1.inset(0.55F * this.s, 0.55F * this.s));
            this.priv_rqh(var1);
            this.endClip();
        } else {
            int i = ScrollBar.tint(ScrollBar.accent(), this.a * 0.16F);
            Draw.gradientRect(var1.x(), var1.y(), var1.w(), var1.h(), new int[]{0, 0, i, i}, 6.0F * this.s);
            this.beginClip(var1.inset(0.55F * this.s, 0.55F * this.s));
            this.priv_qqh(var1, var2, var3);
            this.endClip();
            CosmeticItem cosmeticitem = this.cosmeticItems[this.intValue];
            if (cosmeticitem != null) {
                boolean flagx = CosmeticsManager.isEquipped(cosmeticitem);
                this.button(
                    "equip",
                    new WindowFrame(var1.x() + 10.0F * this.s, var1.bottom() - 26.0F * this.s, var1.w() - 20.0F * this.s, 18.0F * this.s),
                    flagx ? "#38" : "#52",
                    flagx ? "Take off" : "Wear",
                    flagx ? FramePage.Mode_er.NORMAL : FramePage.Mode_er.PRIMARY,
                    () -> this.priv_eqh(cosmeticitem)
                );
            }
        }
    }

    private void priv_tqh() {
        if (this.innerJf != null) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(CosmeticsPage.Inner_jf.IDENTIFIER);
            this.innerJf = null;
        }
    }

    private float priv_kqh(int var1) {
        if (var1 == INT_VALUE) {
            return Math.max(this.priv_sqh(LIST_2), this.priv_sqh(LIST_3));
        } else {
            int i = CosmeticsManager.catalog(COSMETIC_SLOTS[var1]).size();
            int j = (i + 4 - 1) / 4;
            return Math.max(0.0F, (float)j * 98.0F * this.s + (float)(j - 1) * 7.0F * this.s);
        }
    }

    private void priv_dqh(WindowFrame var1, float var2, float var3) {
        CosmeticSlot cosmeticslot = COSMETIC_SLOTS[this.intValue];
        List list = CosmeticsManager.catalog(cosmeticslot);
        if (list.isEmpty()) {
            Unnamed_Dcx.draw(TEXTS[this.intValue], var1.cx(), var1.y() + 40.0F * this.s, 12.0F * this.s, ScrollBar.tint(-1962934273, this.a));
            ScrollBar.center(
                FontRegistry.sf_medium, "Nothing here yet", var1.cx(), var1.y() + 56.0F * this.s, 8.4F * this.s, ScrollBar.tint(-1107296257, this.a)
            );
        } else {
            float f = this.priv_hqh(var1);
            float f1 = 98.0F * this.s;
            float f2 = 18.0F * this.s;

            for (int i = 0; i < list.size(); i++) {
                CosmeticItem cosmeticitem = (CosmeticItem)list.get(i);
                float f3 = var1.x() + (float)(i % 4) * (f + 7.0F * this.s);
                float f4 = var2 + (float)(i / 4) * (f1 + 7.0F * this.s);
                WindowFrame windowframe = new WindowFrame(f3, f4, f, f1);
                if (!(windowframe.bottom() < var1.y()) && !(f4 > var1.bottom())) {
                    boolean flagx = CosmeticsManager.isEquipped(cosmeticitem);
                    boolean flag1 = this.cosmeticItems[this.intValue] == cosmeticitem;
                    boolean flag2x = this.hovered(windowframe);
                    CosmeticsPage.Data_hg cosmeticspage$data_hg = this.map.computeIfAbsent(cosmeticitem, var2x -> new CosmeticsPage.Data_hg(flag1, flagx));
                    float f5 = Math.clamp(cosmeticspage$data_hg.on().setOwner(flag1 ? 1.0 : 0.0).getFloat(), 0.0F, 1.1F);
                    ScrollBar.panel(windowframe, Math.min(f5, 1.0F), this.hover(cosmeticspage$data_hg, windowframe), this.s, this.a);
                    WindowFrame windowframe1 = new WindowFrame(
                        windowframe.x() + 4.0F * this.s, windowframe.y() + 4.0F * this.s, windowframe.w() - 8.0F * this.s, windowframe.h() - f2 - 4.0F * this.s
                    );
                    Draw.gradientRect(
                        windowframe1.x(),
                        windowframe1.y(),
                        windowframe1.w(),
                        windowframe1.h(),
                        new int[]{
                            0,
                            0,
                            ScrollBar.tint(ScrollBar.accent(), this.a * 0.1F * Math.min(f5, 1.0F)),
                            ScrollBar.tint(ScrollBar.accent(), this.a * 0.1F * Math.min(f5, 1.0F))
                        },
                        4.5F * this.s
                    );
                    Draw.rect(
                        windowframe1.cx() - windowframe1.w() * 0.26F,
                        windowframe1.bottom() - 9.0F * this.s,
                        windowframe1.w() * 0.52F,
                        5.0F * this.s,
                        ScrollBar.tint(1426063360, this.a),
                        2.5F * this.s
                    );
                    float f6 = cosmeticspage$data_hg.turn().setOwner(flag2x ? 1.0 : 0.0).getFloat();
                    float f7 = cosmeticslot == CosmeticSlot.MELEE ? 0.0F : 1.9000001F + f6 * 0.9F;
                    priv_iqh(
                        cosmeticitem,
                        windowframe1.cx() + 7.0F * var3,
                        windowframe1.cy() - f6 * 1.5F * this.s,
                        windowframe1.w() * 0.92F,
                        windowframe1.h() * 0.92F,
                        f7,
                        this.a
                    );
                    float f8 = windowframe.bottom() - f2 / 2.0F - 1.0F * this.s;
                    String s = FontRegistry.sf_medium.fit(cosmeticitem.displayName(), 8.0F * this.s, windowframe.w() - 12.0F * this.s);
                    ScrollBar.center(
                        FontRegistry.sf_medium, s, windowframe.cx(), f8, 8.0F * this.s, ScrollBar.tint(!flag1 && !flag2x ? -1107296257 : -1, this.floatValue)
                    );
                    float f9 = Math.clamp(cosmeticspage$data_hg.worn().setOwner(flagx ? 1.0 : 0.0).getFloat(), 0.0F, 1.3F);
                    if (f9 > 0.02F) {
                        float f10 = 11.0F * this.s * f9;
                        float f11 = windowframe1.right() - 7.5F * this.s;
                        float f12 = windowframe1.y() + 7.5F * this.s;
                        Draw.rect(f11 - f10 / 2.0F, f12 - f10 / 2.0F, f10, f10, ScrollBar.tint(-1, this.a * Math.min(f9, 1.0F)), f10 / 2.0F);
                        Unnamed_Dcx.check(f11, f12, f10 * 0.66F, ScrollBar.tint(-16381941, this.a * Math.min(f9, 1.0F)));
                    }

                    this.action(windowframe, () -> {
                        if (flag1) {
                            this.priv_eqh(cosmeticitem);
                        } else {
                            this.priv_aaqg(cosmeticitem);
                            UiSoundPlayer.button();
                        }
                    });
                }
            }
        }
    }

    private void priv_jqh(WindowFrame var1) {
        ScrollBar.track(var1, this.s, this.a);
        float f = var1.w() / this.s - 4.0F;
        float f1 = 0.0F;
        float f2 = 0.0F;

        for (int i = 0; i < LIST.size(); i++) {
            float f3 = this.floatValues2[i] = this.springs[i].getFloat();
            this.floatValues[i] = f3 * (FontRegistry.sf_bold.getWidth(LIST.get(i), 8.0F) + 6.0F);
            f1 += this.floatValues[i];
            f2 += (float)i * f3;
        }

        float f13 = (f - 3.0F * (float)(LIST.size() - 1) - f1) / (float)LIST.size();
        float f14 = Math.clamp(f2, 0.0F, (float)LIST.size() - 1.0F) * (f13 + 3.0F);
        float f4 = 28.0F;
        float f5 = var1.x() + 2.0F * this.s;
        ScrollBar.thumb(new WindowFrame(f5 + f14 * this.s, var1.y() + 2.0F * this.s, (f13 + f1) * this.s, f4 * this.s), this.s, this.a);
        float f6 = f5;

        for (int j = 0; j < LIST.size(); j++) {
            int k = j;
            WindowFrame windowframe = new WindowFrame(f6, var1.y(), (f13 + this.floatValues[j]) * this.s, var1.h());
            boolean flagx = j == this.intValue;
            float f7 = this.hover(LIST.get(j), windowframe);
            float f8 = this.floatValues2[j];
            float f9 = f6 + f13 / 2.0F * this.s;
            int l = ScrollBar.mix(-1962934273, -1, Math.max(f8, 0.7F * f7));
            ScrollBar.accentIcon(TEXTS[j], f9, var1.cy(), 11.0F * this.s, l, f8, this.a);
            if (f8 > 0.6F) {
                float f10 = f6 + (f13 - 3.0F - 6.0F * (1.0F - f8)) * this.s;
                float f11 = priv_aqh((f8 - 0.6F) / 0.4F);
                float f12 = this.floatValues[j] * this.s / f8;
                ScrollBar.label(FontRegistry.sf_bold, LIST.get(j), f10, var1.cy(), 8.0F * this.s, f12, ScrollBar.tint(-1, this.a * f11));
            }

            if (j < INT_VALUE && CosmeticsManager.equipped(COSMETIC_SLOTS[j]) != null) {
                Draw.rect(f9 + 5.0F * this.s, var1.cy() - 8.0F * this.s, 3.6F * this.s, 3.6F * this.s, ScrollBar.tint(-10826874, this.a), 1.7F * this.s);
            }

            if (!flagx) {
                this.action(windowframe, () -> {
                    this.priv_nqg(k);
                    UiSoundPlayer.chip(k, LIST.size());
                });
            }

            f6 = windowframe.right() + 3.0F * this.s;
        }
    }

    private void priv_aaqg(CosmeticItem var1) {
        if (this.cosmeticItems[this.intValue] != var1) {
            this.cosmeticItems[this.intValue] = var1;
            this.longValue2 = System.nanoTime();
            this.priv_bbqg();
        }
    }

    private void priv_qqh(WindowFrame var1, float var2, float var3) {
        CosmeticSlot cosmeticslot = COSMETIC_SLOTS[this.intValue];
        CosmeticItem cosmeticitem = this.cosmeticItems[this.intValue];
        if (cosmeticitem != null && CosmeticsManager.catalog(cosmeticslot).contains(cosmeticitem)) {
            boolean flagx = CosmeticsManager.isEquipped(cosmeticitem);
            float f = var1.x() + 10.0F * this.s;
            float f1 = var1.w() - 20.0F * this.s;
            ScrollBar.label(
                FontRegistry.sf_bold, cosmeticitem.displayName(), f, var1.y() + 15.0F * this.s, 10.4F * this.s, f1, ScrollBar.tint(-1, this.floatValue)
            );
            ScrollBar.label(
                FontRegistry.sf_regular,
                flagx ? cosmeticslot.displayName + ", wearing" : cosmeticslot.displayName,
                f,
                var1.y() + 27.0F * this.s,
                7.8F * this.s,
                f1,
                ScrollBar.tint(flagx ? -10826874 : -1962934273, this.floatValue)
            );
            WindowFrame windowframe = new WindowFrame(var1.x(), var1.y() + 36.0F * this.s, var1.w(), var1.h() - 36.0F * this.s - 52.0F * this.s);
            boolean flag1 = cosmeticslot == CosmeticSlot.MELEE;
            if (!this.flag && !flag1) {
                this.doubleValue += (double)(var2 * 0.6F);
            }

            float f2 = flag1 ? 0.0F : (float)this.spring.setOwner(this.doubleValue).get();
            float f3 = Math.max(0.0F, (float)(System.nanoTime() - this.longValue2) / 1.0E9F);
            float f4 = 1.0F - (float)Math.exp((double)(-14.0F * f3));
            float f5 = windowframe.bottom() - 4.0F * this.s;
            float f6 = (float)(System.nanoTime() - this.longValue3) / 1.0E9F;
            if (!this.inert && f6 < 0.7F) {
                float f7 = f6 / 0.7F;
                float f8 = var1.w() * (0.4F + 0.5F * f7);
                float f9 = f8 * 0.18F;
                Draw.outline(
                    var1.cx() - f8 / 2.0F, f5 - f9 / 2.0F, f8, f9, 1.2F * this.s, ScrollBar.tint(ScrollBar.accent(), this.a * (1.0F - f7) * 0.9F), f9 / 2.0F
                );
            }

            float f11 = var1.w() * 0.46F;
            Draw.rect(var1.cx() - f11 / 2.0F, f5 - 3.0F * this.s, f11, 6.0F * this.s, ScrollBar.tint(1023410176, this.a), 3.0F * this.s);
            float f12 = this.spring2.setOwner(0.0).getFloat();
            float f13 = 0.9F + 0.1F * f4;
            priv_iqh(
                cosmeticitem,
                var1.cx() + 12.0F * var3,
                windowframe.cy() + (4.0F - 8.0F * f4) * this.s - f12 * 4.0F * this.s,
                windowframe.w() * (0.9F + 0.06F * f12) * f13,
                windowframe.h() * 0.94F * f13,
                f2,
                this.a
            );
            if (!flag1) {
                float f10 = Math.clamp(1.0F - f3 / 2.5F, 0.0F, 1.0F) * (this.flag2 ? 0.0F : 1.0F);
                if (f10 > 0.01F) {
                    ScrollBar.center(
                        FontRegistry.sf_regular,
                        "Drag to turn",
                        var1.cx(),
                        windowframe.bottom() + 6.0F * this.s,
                        7.8F * this.s,
                        ScrollBar.tint(1728053247, this.a * f10)
                    );
                }

                this.draggable(windowframe, (var1x, var2x) -> {
                    if (!this.flag) {
                        this.flag = true;
                        this.floatValue2 = var1x;
                        this.doubleValue2 = this.doubleValue;
                    } else {
                        this.flag2 = true;
                        this.doubleValue = this.doubleValue2 + (double)(var1x - this.floatValue2) * Math.PI * 2.4;
                    }
                });
            }

            CosmeticItem cosmeticitem1 = CosmeticsManager.equipped(cosmeticslot);
            String s = cosmeticitem1 != null && cosmeticitem1 != cosmeticitem ? "Replaces " + cosmeticitem1.displayName() : null;
            if (s != null) {
                ScrollBar.center(
                    FontRegistry.sf_regular,
                    FontRegistry.sf_regular.fit(s, 7.8F * this.s, f1),
                    var1.cx(),
                    var1.bottom() - 35.0F * this.s,
                    7.8F * this.s,
                    ScrollBar.tint(-1962934273, this.floatValue)
                );
            }
        } else {
            Unnamed_Dcx.draw(TEXTS[this.intValue], var1.cx(), var1.cy() - 9.0F * this.s, 12.0F * this.s, ScrollBar.tint(-1962934273, this.a));
            ScrollBar.center(FontRegistry.sf_medium, "Pick an item", var1.cx(), var1.cy() + 7.0F * this.s, 8.4F * this.s, ScrollBar.tint(-1962934273, this.a));
        }
    }

    private void priv_zqh(WindowFrame var1, float var2) {
        FramePage.Inner_ge framepage$inner_ge = new FramePage.Inner_ge(this, var1, var2);
        this.priv_xqh(framepage$inner_ge.next(this.priv_sqh(LIST_2)), "#48", "Melee", LIST_2, 0);
        this.priv_xqh(framepage$inner_ge.next(this.priv_sqh(LIST_3)), "F", "Interactions", LIST_3, 1);
    }

    private void priv_rqh(WindowFrame var1) {
        float f = var1.x() + 10.0F * this.s;
        float f1 = var1.w() - 20.0F * this.s;
        ScrollBar.label(FontRegistry.sf_bold, "Wearing", f, var1.y() + 15.0F * this.s, 10.4F * this.s, f1, ScrollBar.tint(-1, this.floatValue));
        ScrollBar.label(
            FontRegistry.sf_regular, "Tap a slot to change it", f, var1.y() + 27.0F * this.s, 7.8F * this.s, f1, ScrollBar.tint(-1962934273, this.floatValue)
        );
        float f2 = var1.y() + 40.0F * this.s;

        for (int i = 0; i < COSMETIC_SLOTS.length; i++) {
            int j = i;
            CosmeticItem cosmeticitem = CosmeticsManager.equipped(COSMETIC_SLOTS[i]);
            WindowFrame windowframe = new WindowFrame(var1.x() + 4.0F * this.s, f2 + (float)i * 24.0F * this.s, var1.w() - 8.0F * this.s, 22.0F * this.s);
            float f3 = this.enter(i);
            float f4 = this.a * f3;
            this.rowFill("wear " + i, windowframe, false);
            Draw.rect(
                windowframe.x() + 5.0F * this.s,
                windowframe.cy() - 7.0F * this.s,
                14.0F * this.s,
                14.0F * this.s,
                ScrollBar.tint(cosmeticitem == null ? 352321535 : 620756991, f4),
                4.0F * this.s
            );
            Unnamed_Dcx.draw(
                TEXTS[i], windowframe.x() + 12.0F * this.s, windowframe.cy(), 8.6F * this.s, ScrollBar.tint(cosmeticitem == null ? -1962934273 : -1, f4)
            );
            ScrollBar.label(
                FontRegistry.sf_medium,
                COSMETIC_SLOTS[i].displayName,
                windowframe.x() + 24.0F * this.s + (1.0F - f3) * 6.0F * this.s,
                windowframe.cy(),
                8.6F * this.s,
                windowframe.w() * 0.45F,
                ScrollBar.tint(-1107296257, f4)
            );
            String s = cosmeticitem == null ? "None" : cosmeticitem.displayName();
            ScrollBar.right(
                FontRegistry.sf_medium,
                FontRegistry.sf_medium.fit(s, 8.4F * this.s, windowframe.w() * 0.5F - 8.0F * this.s),
                windowframe.right() - 6.0F * this.s,
                windowframe.cy(),
                8.4F * this.s,
                ScrollBar.tint(cosmeticitem == null ? 1728053247 : -1, f4)
            );
            this.action(windowframe, () -> {
                this.priv_nqg(j);
                UiSoundPlayer.chip(j, LIST.size());
            });
        }
    }

    private void priv_yqg(int var1) {
        if (var1 != INT_VALUE && this.cosmeticItems[var1] == null) {
            List list = CosmeticsManager.catalog(COSMETIC_SLOTS[var1]);
            CosmeticItem cosmeticitem = CosmeticsManager.equipped(COSMETIC_SLOTS[var1]);
            this.cosmeticItems[var1] = cosmeticitem != null ? cosmeticitem : (list.isEmpty() ? null : (CosmeticItem)list.getFirst());
        }
    }

    private static List<String> priv_mqg() {
        ArrayList arraylist = new ArrayList();

        for (CosmeticSlot cosmeticslot : COSMETIC_SLOTS) {
            arraylist.add(cosmeticslot.displayName);
        }

        arraylist.add("Options");
        return List.copyOf(arraylist);
    }

    private float priv_hqh(WindowFrame var1) {
        return (var1.w() - 7.0F * this.s * 3.0F) / 4.0F;
    }

    private float priv_sqh(List<CosmeticsPage.Data_gd> var1) {
        float f = 24.5F * this.s;

        for (CosmeticsPage.Data_gd cosmeticspage$data_gd : var1) {
            f += (cosmeticspage$data_gd.value() != null ? 27.0F : 19.5F) * this.s;
        }

        return f;
    }

    private static void priv_iqh(CosmeticItem var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        boolean flagx = MeleeDraw.INSTANCE.draw(var0, var1, var2, var3, var4, var5, var6);
        if (!flagx && var0 instanceof MeleeSkin meleeskin) {
            Identifier identifier = meleeskin.icon;
            float f = Math.min(var3, var4) * 0.92F;
            Draw.texture(identifier, var1 - f / 2.0F, var2 - f / 2.0F, f, f, ScrollBar.tint(-1, var6));
        }
    }

    private void priv_uqh(int var1) {
        this.dataGd.setKey().accept(var1);
        this.dataGd = null;
        if (var1 == -1) {
            UiSoundPlayer.bindReset();
        } else {
            UiSoundPlayer.bindSet();
        }
    }

    private void priv_xqh(WindowFrame var1, String var2, String var3, List<CosmeticsPage.Data_gd> var4, int var5) {
        float f = this.enter(var5);
        WindowFrame windowframe = this.openGroup(var1, var2, var3, null, f);
        WindowFrame windowframe1 = this.groupBody(windowframe);
        float f1 = windowframe1.y();

        for (CosmeticsPage.Data_gd cosmeticspage$data_gd : var4) {
            if (cosmeticspage$data_gd.toggle() != null) {
                boolean flagx = cosmeticspage$data_gd.toggle().getAsBoolean();
                this.toggleRow(
                    new WindowFrame(windowframe1.x(), f1, windowframe1.w(), 19.5F * this.s),
                    cosmeticspage$data_gd.label(),
                    flagx,
                    () -> cosmeticspage$data_gd.setToggle().accept(!flagx)
                );
                f1 += 19.5F * this.s;
            } else if (cosmeticspage$data_gd.value() != null) {
                double d0 = cosmeticspage$data_gd.value().getAsDouble();
                this.slider(
                    new WindowFrame(windowframe1.x() + 4.2F * this.s, f1 + 1.5F * this.s, windowframe1.w() - 8.4F * this.s, 25.0F * this.s),
                    cosmeticspage$data_gd.label(),
                    String.format(Locale.ROOT, "x%.2f", d0),
                    (float)((d0 - (double)cosmeticspage$data_gd.min()) / (double)(cosmeticspage$data_gd.max() - cosmeticspage$data_gd.min())),
                    var1x -> cosmeticspage$data_gd.setValue()
                            .accept(
                                (double)Math.round(
                                        ((double)cosmeticspage$data_gd.min() + (double)(cosmeticspage$data_gd.max() - cosmeticspage$data_gd.min()) * var1x)
                                            * 20.0
                                    )
                                    / 20.0
                            )
                );
                f1 += 27.0F * this.s;
            } else {
                WindowFrame windowframe3 = new WindowFrame(windowframe1.x(), f1, windowframe1.w(), 19.5F * this.s);
                boolean flag1 = this.dataGd == cosmeticspage$data_gd;
                String s = BindRow.shortKey(cosmeticspage$data_gd.key().getAsInt());
                float f2 = ScrollBar.keycapWidth(flag1 ? "..." : s, this.s);
                WindowFrame windowframe2 = new WindowFrame(windowframe3.right() - 4.2F * this.s - f2, windowframe3.cy() - 5.35F * this.s, f2, 10.7F * this.s);
                this.rowFill(cosmeticspage$data_gd, windowframe3, flag1);
                this.rowLabel(flag1 ? "Press a key" : cosmeticspage$data_gd.label(), windowframe3, true, windowframe2.x());
                ScrollBar.keycap(
                    cosmeticspage$data_gd,
                    windowframe2.x(),
                    windowframe2.y(),
                    windowframe2.w(),
                    windowframe2.h(),
                    s,
                    this.hovered(windowframe3) ? 1.0F : 0.0F,
                    flag1,
                    this.s,
                    this.a
                );
                this.action(windowframe3, () -> {
                    this.dataGd = flag1 ? null : cosmeticspage$data_gd;
                    if (this.dataGd != null) {
                        UiSoundPlayer.bindStart();
                    }
                });
                f1 += 19.5F * this.s;
            }
        }

        this.closeGroup();
    }

    private void priv_eqh(CosmeticItem var1) {
        CosmeticsManager.toggle(var1);
        boolean flagx = CosmeticsManager.isEquipped(var1);
        if (flagx) {
            this.longValue3 = System.nanoTime();
            this.spring2.push(7.0);
        }

        UiSoundPlayer.toggle(flagx);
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
        public static CosmeticsPage.Data_gd bind(String var0, IntSupplier var1, IntConsumer var2) {
            return new CosmeticsPage.Data_gd(var0, null, null, var1, var2, null, null, 0.0F, 0.0F);
        }

        public static CosmeticsPage.Data_gd toggle(String var0, BooleanSupplier var1, Consumer<Boolean> var2) {
            return new CosmeticsPage.Data_gd(var0, var1, var2, null, null, null, null, 0.0F, 0.0F);
        }

        public static CosmeticsPage.Data_gd slider(String var0, DoubleSupplier var1, DoubleConsumer var2, float var3, float var4) {
            return new CosmeticsPage.Data_gd(var0, null, null, null, null, var1, var2, var3, var4);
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
        private static final Identifier IDENTIFIER = Identifier.of("client", "cosmetics_transition");
        private float floatValue;
        private float floatValue2;
        private float floatValue3;
        private float floatValue4;

        public Inner_jf(int var1, int var2) {
            this.glTexture = RenderSystem.getDevice().createTexture(() -> "client:cosmetics_transition", 5, TextureFormat.RGBA8, var1, var2, 1, 1);
            this.glTextureView = RenderSystem.getDevice().createTextureView(this.glTexture);
            this.sampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        }

        public boolean matches(int var1, int var2) {
            return this.glTexture != null && !this.glTexture.isClosed() && this.glTexture.getWidth(0) == var1 && this.glTexture.getHeight(0) == var2;
        }

        public void draw(WindowFrame var1, float var2) {
            Draw.texture(
                IDENTIFIER,
                var1.x(),
                var1.y(),
                var1.w(),
                var1.h(),
                this.floatValue,
                this.floatValue2,
                this.floatValue3,
                this.floatValue4,
                ScrollBar.tint(-1, var2),
                1.0F,
                0.0F
            );
            Batch2D.flushPending();
        }
    }
}

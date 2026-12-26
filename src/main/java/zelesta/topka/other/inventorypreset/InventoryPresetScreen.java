package zelesta.topka.other.inventorypreset;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.joml.Matrix3x2fStack;
import zelesta.engine.Client;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.animation.Animation;
import zelesta.topka.other.utils.animation.DecelerateAnimation;
import zelesta.topka.other.utils.animation.Direction;
import zelesta.topka.other.utils.animation.EasedAnimation;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Easings;
import zelesta.topka.other.utils.render.Render2D;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.Unnamed_Dbt;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.Font;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class InventoryPresetScreen extends Screen implements IMinecraft {
    private final Unnamed_Dbt unnamedDbt = new Unnamed_Dbt();
    private static final float FLOAT_VALUE = 400.0F;
    private static final float FLOAT_VALUE_2 = 250.0F;
    private static final float FLOAT_VALUE_3 = 160.0F;
    private static final float FLOAT_VALUE_4 = 18.0F;
    private static final float FLOAT_VALUE_5 = 3.0F;
    private static final float FLOAT_VALUE_6 = 19.0F;
    private static final float FLOAT_VALUE_7 = 6.5F;
    private static final float FLOAT_VALUE_8 = 6.0F;
    private final Screen screen;
    private final List<InventoryPresetScreen.Data_fj> list = new ArrayList<>();
    private final Map<String, Animation> map = new HashMap<>();
    private final EasedAnimation easedAnimation = new EasedAnimation();
    private String text = "";
    private boolean flag;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4 = 1.0F;
    private float floatValue5;
    private float floatValue6;
    private float floatValue7;
    private float floatValue8;
    private InventoryPreset inventoryPreset;

    public InventoryPresetScreen(Screen var1) {
        super(Text.literal("Preset manager"));
        this.screen = var1;
    }

    private void priv_bos() {
        InventoryPreset inventorypreset = this.priv_lor().saveCurrent(this.text);
        if (inventorypreset != null) {
            this.inventoryPreset = inventorypreset;
            this.text = "";
            this.flag = false;
        }
    }

    private boolean priv_aaor(DrawContext var1, ItemStack var2, float var3, float var4, float var5) {
        boolean flagx = priv_tos(this.floatValue7, this.floatValue8, var3, var4, 17.0F, 17.0F);
        Unnamed_Ddm.Inner_fn.rect(var3, var4, 17.0F, 17.0F, ColorUtil.getColor(40, 0.15F * var5), 4.0F);
        if (flagx) {
            Unnamed_Ddm.Inner_fn.outline(var3, var4, 17.0F, 17.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), var5), 4.0F);
        }

        if (!var2.isEmpty()) {
            Matrix3x2fStack matrix3x2fstack = var1.getMatrices();
            matrix3x2fstack.pushMatrix();
            matrix3x2fstack.translate((var3 + 8.5F) * this.floatValue4, (var4 + 8.5F) * this.floatValue4);
            matrix3x2fstack.scale(this.floatValue4, this.floatValue4);
            var1.drawItem(var2, -8, -8);
            var1.drawStackOverlay(this.textRenderer, var2, -8, -8);
            matrix3x2fstack.popMatrix();
        }

        return flagx && !var2.isEmpty();
    }

    private InventoryPresetManager priv_lor() {
        return Client.get().inventoryPresetManager();
    }

    private Animation priv_bbor(String var1) {
        return this.map.computeIfAbsent(var1, var0 -> new DecelerateAnimation(300, 1.0));
    }

    private float priv_aos(String var1, boolean var2) {
        Animation animation = this.priv_bbor(var1 + ":hover");
        animation.setDirection(var2 ? Direction.FORWARDS : Direction.BACKWARDS);
        return animation.getOutput();
    }

    private static boolean priv_tos(float var0, float var1, float var2, float var3, float var4, float var5) {
        return MathHelper2.isHovered(var0, var1, var2, var3, var4, var5);
    }

    private void priv_mor(Font var1, float var2, float var3, float var4, float var5) {
        float f = this.priv_aos("input", priv_tos(this.floatValue7, this.floatValue8, var2, var3, var4, 16.0F) || this.flag);
        Animation animation = this.priv_bbor("input:focus");
        animation.setDirection(this.flag ? Direction.FORWARDS : Direction.BACKWARDS);
        float f1 = animation.getOutput();
        Unnamed_Ddm.Inner_fn.rect(
            var2, var3, var4, 16.0F, ColorUtil.overCol(ColorUtil.getColor(40, 0.15F * var5), ColorUtil.getColor(25, 0.3F * var5), Math.max(f, f1)), 5.0F
        );
        Unnamed_Ddm.Inner_fn.outline(var2, var3, var4, 16.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), var5 * f1), 5.0F);
        boolean flagx = this.text.isEmpty() && f1 < 0.99F;
        if (flagx) {
            var1.draw("Preset name", var2 + 6.0F, var3 + 4.5F + 4.0F * f1, 6.5F, ColorUtil.getColor(255, var5 * (1.0F - f1) * 0.35F));
        }

        if (!this.text.isEmpty()) {
            var1.drawFadingTextReverse(this.text, var2 + 6.0F, var3 + 4.5F, var4 - 14.0F, ColorUtil.getColor(255, var5 * 0.85F), 6.5F);
        }

        if (f1 > 0.01F && System.currentTimeMillis() / 450L % 2L == 0L) {
            Unnamed_Ddm.Inner_fn.rect(
                var2 + 6.5F + var1.getWidth(this.text, 6.5F), var3 + 4.5F, 0.6F, 8.0F, ColorUtil.replAlpha(ColorUtil.client(), var5 * f1), 0.3F
            );
        }
    }

    private void priv_yor(DrawContext var1, Font var2, InventoryPreset var3, float var4, int var5, int var6) {
        float f = this.floatValue5 + 160.0F + 12.0F;
        float f1 = this.floatValue6 + 34.0F;
        if (var3 == null) {
            var2.draw("No saved presets yet", f, f1, 6.5F, ColorUtil.getColor(255, var4 * 0.35F));
        } else {
            var2.draw(var3.name(), f, f1, 6.5F, ColorUtil.replAlpha(ColorUtil.client(), var4));
            float f2 = f + 26.0F;
            float f3 = f1 + 24.0F;
            ItemStack itemstack = ItemStack.EMPTY;
            var2.draw("Armor", f, f1 + 14.0F, 6.0F, ColorUtil.getColor(255, var4 * 0.35F));

            for (int i = 0; i < 4; i++) {
                ItemStack itemstack1 = var3.slot(36 + i).toStack();
                if (this.priv_aaor(var1, itemstack1, f, f3 + (float)i * 19.0F, var4)) {
                    itemstack = itemstack1;
                }
            }

            var2.draw("Offhand", f, f3 + 76.0F + 4.0F, 6.0F, ColorUtil.getColor(255, var4 * 0.35F));
            ItemStack itemstack3 = var3.slot(40).toStack();
            if (this.priv_aaor(var1, itemstack3, f, f3 + 76.0F + 15.0F, var4)) {
                itemstack = itemstack3;
            }

            var2.draw("Inventory", f2, f1 + 14.0F, 6.0F, ColorUtil.getColor(255, var4 * 0.35F));

            for (int k = 0; k < 3; k++) {
                for (int j = 0; j < 9; j++) {
                    ItemStack itemstack2 = var3.slot(9 + k * 9 + j).toStack();
                    if (this.priv_aaor(var1, itemstack2, f2 + (float)j * 19.0F, f3 + (float)k * 19.0F, var4)) {
                        itemstack = itemstack2;
                    }
                }
            }

            var2.draw("Hotbar", f2, f3 + 57.0F + 4.0F, 6.0F, ColorUtil.getColor(255, var4 * 0.35F));

            for (int l = 0; l < 9; l++) {
                ItemStack itemstack4 = var3.slot(l).toStack();
                if (this.priv_aaor(var1, itemstack4, f2 + (float)l * 19.0F, f3 + 57.0F + 15.0F, var4)) {
                    itemstack = itemstack4;
                }
            }

            if (!itemstack.isEmpty()) {
                Render2D.endOverlay();
                var1.drawItemTooltip(this.textRenderer, itemstack, var5, var6);
                Render2D.beginOverlay();
            }
        }
    }

    private boolean priv_nor(Font var1, String var2, float var3, float var4, float var5, float var6, boolean var7) {
        boolean flagx = priv_tos(this.floatValue7, this.floatValue8, var3, var4, var5, 16.0F);
        float f = this.priv_aos("btn:" + var2, flagx);
        Unnamed_Ddm.Inner_fn.glow(var3, var4, var5, 16.0F, ColorUtil.getColor(0, 0.06F * var6), 5.0F, 7.0F, 1.0F);
        Unnamed_Ddm.Inner_fn.rect(
            var3,
            var4,
            var5,
            16.0F,
            ColorUtil.overCol(ColorUtil.getColor(40, 0.15F * var6), ColorUtil.replAlpha(ColorUtil.client(), (var7 ? 0.3F : 0.2F) * var6), f),
            5.0F
        );
        Unnamed_Ddm.Inner_fn.outline(var3, var4, var5, 16.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), var6 * (var7 ? 0.4F + 0.6F * f : f)), 5.0F);
        var1.drawCentered(var2, var3 + var5 / 2.0F, var4 + 4.5F, 6.5F, ColorUtil.getColor(255, var6 * (0.55F + 0.45F * f)));
        return flagx;
    }

    public void render(DrawContext var1, int var2, int var3, float var4) {
        float f = 2.0F;
        float f1 = (float)mc.getWindow().getScaleFactor();
        this.floatValue4 = f / f1;
        float f2 = (float)mc.getWindow().getScaledWidth() / this.floatValue4;
        float f3 = (float)mc.getWindow().getScaledHeight() / this.floatValue4;
        this.floatValue7 = (float)var2 / this.floatValue4;
        this.floatValue8 = (float)var3 / this.floatValue4;
        this.easedAnimation.update();
        float f4 = this.easedAnimation.get();
        this.floatValue = this.unnamedDbt.step(this.floatValue, this.floatValue2, 12.0F);
        this.floatValue5 = f2 / 2.0F - 200.0F;
        this.floatValue6 = f3 / 2.0F - 125.0F + (1.0F - f4) * 30.0F;
        Render2D.beginOverlay();
        Unnamed_Ddm.Inner_fn.rect(0.0F, 0.0F, f2, f3, ColorUtil.getColor(0, 0.6F * f4));
        Unnamed_Ddm.Inner_fn.glow(this.floatValue5, this.floatValue6, 400.0F, 249.5F, ColorUtil.getColor(0, 0.15F * f4), 8.0F, 15.0F, 1.0F);
        Unnamed_Ddm.Inner_eb.blur(
            this.floatValue5, this.floatValue6, 400.0F, 250.0F, f4, 8.0F, ColorUtil.multAlpha(ColorUtil.multDark(ColorUtil.background(), 0.6F), f4)
        );
        Unnamed_Ddm.Inner_fn.outline(this.floatValue5, this.floatValue6, 400.0F, 250.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), f4 * 0.35F), 8.0F);
        Font font = FontRegistry.sf_regular;
        Unnamed_Ddm.Inner_fn.rect(this.floatValue5 + 160.0F, this.floatValue6 + 8.0F, 0.5F, 234.0F, ColorUtil.getColor(255, 0.05F * f4), 1.0F);
        FontRegistry.icon.draw("P", this.floatValue5 + 10.0F, this.floatValue6 + 12.5F, 7.0F, ColorUtil.multAlpha(ColorUtil.client(), f4));
        font.draw("Inventory presets", this.floatValue5 + 22.0F, this.floatValue6 + 11.5F, 7.0F, ColorUtil.getColor(200, f4));
        font.draw("Preview", this.floatValue5 + 160.0F + 12.0F, this.floatValue6 + 11.5F, 7.0F, ColorUtil.getColor(200, f4));
        float f5 = this.floatValue5 + 10.0F;
        float f6 = 140.0F;
        float f7 = this.floatValue6 + 28.0F;
        this.priv_mor(font, f5, f7, f6, f4);
        float f8 = f7 + 16.0F + 3.0F;
        boolean flagx = this.priv_nor(font, "Save current", f5, f8, f6, f4, true);
        this.list.clear();
        List<InventoryPreset> listx = this.priv_lor().presets();
        float f9 = f8 + 16.0F + 6.0F;
        float f10 = this.floatValue6 + 250.0F - 32.0F - f9;
        this.floatValue3 = Math.max(0.0F, (float)listx.size() * 21.0F - f10);
        this.floatValue2 = MathHelper2.clamp(this.floatValue2, 0.0F, this.floatValue3);
        RenderStateGuard.enable(f5, f9, f6, f10, 2.0F);
        InventoryPreset inventorypreset = null;
        float f11 = f9 - this.floatValue;

        for (InventoryPreset inventorypreset1 : listx) {
            boolean flag1 = inventorypreset1.name().equalsIgnoreCase(this.priv_lor().activeName());
            boolean flag2 = priv_tos(this.floatValue7, this.floatValue8, f5, f11, f6, 18.0F);
            if (flag2) {
                inventorypreset = inventorypreset1;
            }

            float f12 = this.priv_aos("row:" + inventorypreset1.name(), flag2);
            Animation animation = this.priv_bbor("active:" + inventorypreset1.name());
            animation.setDirection(flag1 ? Direction.FORWARDS : Direction.BACKWARDS);
            float f13 = animation.getOutput();
            Unnamed_Ddm.Inner_fn.rect(
                f5, f11, f6, 18.0F, ColorUtil.overCol(ColorUtil.getColor(40, 0.15F * f4), ColorUtil.replAlpha(ColorUtil.client(), 0.25F * f4), f13), 5.0F
            );
            Unnamed_Ddm.Inner_fn.outline(f5, f11, f6, 18.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), f4 * Math.max(f12, f13)), 5.0F);
            font.drawFadingText(
                inventorypreset1.name(), f5 + 6.0F, f11 + 5.5F, f6 - 26.0F, ColorUtil.getColor(255, f4 * (0.5F + 0.5F * Math.max(f12, f13))), 6.5F
            );
            boolean flag3 = priv_tos(this.floatValue7, this.floatValue8, f5 + f6 - 18.0F, f11, 18.0F, 18.0F);
            FontRegistry.icon
                .drawCentered("Q", f5 + f6 - 9.0F, f11 + 7.0F, 4.0F, flag3 ? ColorUtil.getColor(235, 70, 70, f4) : ColorUtil.getColor(255, f4 * 0.35F));
            this.list.add(new InventoryPresetScreen.Data_fj(inventorypreset1, f5, f11, f6, 18.0F));
            f11 += 21.0F;
        }

        RenderStateGuard.disable();
        boolean flag4 = this.priv_lor().activePreset().isPresent();
        this.priv_nor(font, flag4 ? "Disable preset" : "No preset selected", f5, this.floatValue6 + 250.0F - 26.0F, f6, f4, false);
        InventoryPreset inventorypreset2 = inventorypreset != null ? inventorypreset : this.inventoryPreset;
        if (inventorypreset2 == null) {
            inventorypreset2 = this.priv_lor().activePreset().orElse(listx.isEmpty() ? null : listx.get(0));
        }

        this.priv_yor(var1, font, inventorypreset2, f4, var2, var3);
        Render2D.endOverlay();
    }

    public boolean keyPressed(KeyInput var1) {
        if (!this.flag) {
            if (var1.key() == 256) {
                this.client.setScreen(this.screen);
                return true;
            } else {
                return super.keyPressed(var1);
            }
        } else {
            if (var1.key() == 257) {
                this.priv_bos();
            } else if (var1.key() == 259 && !this.text.isEmpty()) {
                this.text = this.text.substring(0, this.text.length() - 1);
            } else if (var1.key() == 256) {
                this.flag = false;
            }

            return true;
        }
    }

    public boolean charTyped(CharInput var1) {
        if (this.flag && var1.isValidChar() && this.text.length() < 32) {
            this.text = this.text + var1.asString();
            return true;
        } else {
            return super.charTyped(var1);
        }
    }

    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        this.floatValue2 = MathHelper2.clamp((float)((double)this.floatValue2 - var7 * 24.0), 0.0F, this.floatValue3);
        return true;
    }

    public void renderBackground(DrawContext var1, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click var1, boolean var2) {
        if (var1.button() != 0) {
            return super.mouseClicked(var1, var2);
        } else {
            float f = (float)(var1.x() / (double)this.floatValue4);
            float f1 = (float)(var1.y() / (double)this.floatValue4);
            float f2 = this.floatValue5 + 10.0F;
            float f3 = 140.0F;
            float f4 = this.floatValue6 + 28.0F;
            this.flag = priv_tos(f, f1, f2, f4, f3, 16.0F);
            if (priv_tos(f, f1, f2, f4 + 16.0F + 3.0F, f3, 16.0F)) {
                this.priv_bos();
                return true;
            } else {
                for (InventoryPresetScreen.Data_fj inventorypresetscreen$data_fj : this.list) {
                    if (priv_tos(
                        f,
                        f1,
                        inventorypresetscreen$data_fj.x + inventorypresetscreen$data_fj.w - 18.0F,
                        inventorypresetscreen$data_fj.y,
                        18.0F,
                        inventorypresetscreen$data_fj.h
                    )) {
                        this.priv_lor().delete(inventorypresetscreen$data_fj.preset);
                        if (this.inventoryPreset == inventorypresetscreen$data_fj.preset) {
                            this.inventoryPreset = null;
                        }

                        return true;
                    }

                    if (priv_tos(
                        f,
                        f1,
                        inventorypresetscreen$data_fj.x,
                        inventorypresetscreen$data_fj.y,
                        inventorypresetscreen$data_fj.w - 18.0F,
                        inventorypresetscreen$data_fj.h
                    )) {
                        this.priv_lor().activate(inventorypresetscreen$data_fj.preset);
                        this.client.setScreen(this.screen);
                        return true;
                    }
                }

                if (priv_tos(f, f1, f2, this.floatValue6 + 250.0F - 26.0F, f3, 16.0F) && this.priv_lor().activePreset().isPresent()) {
                    this.priv_lor().deactivate();
                    return true;
                } else {
                    return true;
                }
            }
        }
    }

    public void close() {
        this.client.setScreen(this.screen);
    }

    public void init() {
        this.easedAnimation.set(0.0);
        this.easedAnimation.run(1.0, 0.42F, Easings.IOS);
    }

    public boolean shouldPause() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_fj(InventoryPreset preset, float x, float y, float w, float h) {
    }
}

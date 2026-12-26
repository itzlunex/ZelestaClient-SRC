package zelesta.topka.features.module.impl.player;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Click;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import zelesta.topka.features.module.impl.combat.AutoSwap;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.ItemRenderer2D;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public class AutoSwapSelectScreen extends Screen {
    private float floatValue = 1.0F;
    private final AutoSwap autoSwap;
    private final int intValue;
    private final Screen screen;
    private static final float FLOAT_VALUE = 20.0F;
    private static final float FLOAT_VALUE_2 = 4.0F;
    private static final float FLOAT_VALUE_3 = 5.0F;
    private static final float FLOAT_VALUE_4 = 14.0F;
    private static final float FLOAT_VALUE_5 = 14.0F;
    private static final float FLOAT_VALUE_6 = 44.0F;
    private static final int INT_VALUE = 7;
    private final List<ItemStack> list = new ArrayList<>();

    public AutoSwapSelectScreen(AutoSwap var1, int var2, Screen var3) {
        super(Text.literal("Item selection"));
        this.autoSwap = var1;
        this.intValue = var2;
        this.screen = var3;
    }

    public AutoSwapSelectScreen(AutoSwap var1, int var2) {
        this(var1, var2, null);
    }

    private int priv_eeb() {
        return this.list.isEmpty() ? 0 : (int)Math.ceil((double)this.list.size() / (double)this.priv_xeb());
    }

    private float priv_veb() {
        return Math.max(this.priv_ieb(), 44.0F) + 10.0F;
    }

    private float priv_web() {
        return this.priv_feb() + 5.0F + 14.0F + 4.0F;
    }

    private float priv_peb() {
        return this.priv_geb() + (this.priv_veb() - this.priv_ieb()) / 2.0F;
    }

    private float priv_ueb() {
        return (float)this.priv_eeb() * 20.0F + (float)Math.max(0, this.priv_eeb() - 1) * 4.0F;
    }

    private int priv_xeb() {
        return Math.min(7, Math.max(1, this.list.size()));
    }

    private float priv_geb() {
        return ((float)this.width / this.floatValue - this.priv_veb()) / 2.0F;
    }

    private float priv_leb(int var1) {
        return this.priv_peb() + (float)(var1 % this.priv_xeb()) * 24.0F;
    }

    private float priv_ieb() {
        return (float)this.priv_xeb() * 20.0F + (float)(this.priv_xeb() - 1) * 4.0F;
    }

    private float priv_meb(int var1) {
        return this.priv_web() + (float)(var1 / this.priv_xeb()) * 24.0F;
    }

    private float priv_oeb() {
        return 23.0F + (this.list.isEmpty() ? 20.0F : this.priv_ueb()) + 6.0F + 14.0F + 5.0F;
    }

    private void priv_seb() {
        this.list.clear();

        for (int i = 0; i < 36; i++) {
            ItemStack itemstack = IMinecraft.mc.player.getInventory().getStack(i);
            if (!itemstack.isEmpty()) {
                this.list.add(itemstack);
            }
        }
    }

    public void render(DrawContext var1, int var2, int var3, float var4) {
        this.floatValue = 2.0F / (float)IMinecraft.mc.getWindow().getScaleFactor();
        var2 = (int)((float)var2 / this.floatValue);
        var3 = (int)((float)var3 / this.floatValue);
        this.priv_seb();
        float f = this.priv_geb();
        float f1 = this.priv_feb();
        float f2 = this.priv_veb();
        float f3 = this.priv_oeb();
        Unnamed_Ddm.Inner_eb.blur(f, f1, f2, f3, 1.0F, 8.0F, 0);
        Unnamed_Ddm.Inner_fn.rect(f, f1, f2, f3, ColorUtil.getColor(0, 0.7F), 8.0F);
        String s = "Slot " + (this.intValue + 1) + " select an item";
        float f4 = FontRegistry.sf_regular.getWidth(s, 7.0F);
        FontRegistry.sf_regular.draw(s, f + (f2 - f4) / 2.0F, f1 + 5.0F + 2.0F, 7.0F, ColorUtil.getColor(255, 1.0F));
        if (this.list.isEmpty()) {
            String s1 = "Inventory is empty";
            float f5 = FontRegistry.sf_regular.getWidth(s1, 7.0F);
            FontRegistry.sf_regular.draw(s1, f + (f2 - f5) / 2.0F, this.priv_web() + 4.0F, 7.0F, ColorUtil.getColor(255, 1.0F));
        } else {
            ItemStack itemstack1 = this.autoSwap.tripleSlotItems[this.intValue];

            for (int j = 0; j < this.list.size(); j++) {
                ItemStack itemstack = this.list.get(j);
                float f6 = this.priv_leb(j);
                float f7 = this.priv_meb(j);
                boolean flag = (float)var2 >= f6 && (float)var2 <= f6 + 20.0F && (float)var3 >= f7 && (float)var3 <= f7 + 20.0F;
                boolean flag1 = itemstack1 != null && ItemStack.areItemsAndComponentsEqual(itemstack, itemstack1);
                int i = flag1
                    ? ColorUtil.getColor(255, 255, 255, 0.15F)
                    : (flag ? ColorUtil.getColor(255, 255, 255, 0.12F) : ColorUtil.getColor(255, 255, 255, 0.05F));
                Unnamed_Ddm.Inner_fn.rect(f6, f7, 20.0F, 20.0F, i, 4.0F);
                if (flag1 || flag) {
                    Unnamed_Ddm.Inner_fn.outline(f6, f7, 20.0F, 20.0F, flag1 ? 0.6F : 0.5F, ColorUtil.getColor(255, 255, 255, flag1 ? 0.3F : 0.2F), 4.0F);
                }

                ItemRenderer2D.drawItemCenteredWithContext(var1, itemstack, (f6 + 10.0F) * this.floatValue, (f7 + 10.0F) * this.floatValue, 0.85F, 1.0F);
                if (flag) {
                    String s2 = itemstack.getName().getString();
                    float f8 = FontRegistry.sf_bold.getWidth(s2, 7.0F);
                    FontRegistry.sf_bold.draw(s2, f + (f2 - f8) / 2.0F, this.priv_web() + this.priv_ueb() + 30.0F, 7.0F, ColorUtil.getColor(255, 1.0F));
                }
            }
        }

        float f9 = f + (f2 - 44.0F) / 2.0F;
        float f10 = this.priv_web() + (this.list.isEmpty() ? 20.0F : this.priv_ueb()) + 6.0F;
        boolean flag2 = (float)var2 >= f9 && (float)var2 <= f9 + 44.0F && (float)var3 >= f10 && (float)var3 <= f10 + 14.0F;
        Unnamed_Ddm.Inner_fn.rect(f9, f10, 44.0F, 14.0F, ColorUtil.getColor(255, 255, 255, flag2 ? 0.12F : 0.06F), 4.0F);
        Unnamed_Ddm.Inner_fn.outline(f9, f10, 44.0F, 14.0F, 0.6F, ColorUtil.getColor(255, 255, 255, flag2 ? 0.3F : 0.1F), 4.0F);
        float f11 = FontRegistry.sf_regular.getWidth("Reset", 6.0F);
        FontRegistry.sf_regular.draw("Reset", f9 + (44.0F - f11) / 2.0F, f10 + 3.5F, 6.0F, ColorUtil.getColor(255, flag2 ? 0.9F : 0.45F));
        super.render(var1, var2, var3, var4);
    }

    private float priv_feb() {
        return ((float)this.height / this.floatValue - this.priv_oeb()) / 2.0F;
    }

    public void renderBackground(DrawContext var1, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click var1, boolean var2) {
        double d0 = var1.x() / (double)this.floatValue;
        double d1 = var1.y() / (double)this.floatValue;
        if (var1.button() != 0) {
            return super.mouseClicked(var1, var2);
        } else {
            float f = this.priv_geb();
            float f1 = this.priv_feb();

            for (int i = 0; i < this.list.size(); i++) {
                float f2 = this.priv_leb(i);
                float f3 = this.priv_meb(i);
                if (d0 >= (double)f2 && d0 <= (double)(f2 + 20.0F) && d1 >= (double)f3 && d1 <= (double)(f3 + 20.0F)) {
                    this.autoSwap.tripleSlotItems[this.intValue] = this.list.get(i).copy();
                    this.close();
                    return true;
                }
            }

            float f4 = f + (this.priv_veb() - 44.0F) / 2.0F;
            float f5 = this.priv_web() + (this.list.isEmpty() ? 20.0F : this.priv_ueb()) + 6.0F;
            if (d0 >= (double)f4 && d0 <= (double)(f4 + 44.0F) && d1 >= (double)f5 && d1 <= (double)(f5 + 14.0F)) {
                this.autoSwap.tripleSlotItems[this.intValue] = null;
                this.close();
                return true;
            } else {
                if (d0 < (double)f || d0 > (double)(f + this.priv_veb()) || d1 < (double)f1 || d1 > (double)(f1 + this.priv_oeb())) {
                    this.close();
                }

                return super.mouseClicked(var1, var2);
            }
        }
    }

    public void close() {
        IMinecraft.mc.setScreen(this.screen);
    }

    public boolean shouldPause() {
        return false;
    }
}

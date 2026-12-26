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
    private float floatValue5 = 1.0F;
    private final AutoSwap autoSwap;
    private final int intValue;
    private final Screen screen;
    private static final float FLOAT_VALUE_17 = 20.0F;
    private static final float FLOAT_VALUE_18 = 4.0F;
    private static final float FLOAT_VALUE_19 = 5.0F;
    private static final float FLOAT_VALUE_20 = 14.0F;
    private static final float FLOAT_VALUE_21 = 14.0F;
    private static final float FLOAT_VALUE_22 = 44.0F;
    private static final int INT_VALUE = 7;
    private final List<ItemStack> list = new ArrayList<>();

    public AutoSwapSelectScreen(AutoSwap autoSwap, int var2, Screen screen) {
        super(Text.literal("Item selection"));
        this.autoSwap = autoSwap;
        this.intValue = var2;
        this.screen = screen;
    }

    public AutoSwapSelectScreen(AutoSwap autoSwap, int var2) {
        this(autoSwap, var2, null);
    }

    private int rowCount() {
        return this.list.isEmpty() ? 0 : (int)Math.ceil((double)this.list.size() / (double)this.columnCount());
    }

    private float panelHeight() {
        return Math.max(this.gridWidth(), 44.0F) + 10.0F;
    }

    private float titleBottom() {
        return this.panelY() + 5.0F + 14.0F + 4.0F;
    }

    private float gridTop() {
        return this.panelX() + (this.panelHeight() - this.gridWidth()) / 2.0F;
    }

    private float gridHeight() {
        return (float)this.rowCount() * 20.0F + (float)Math.max(0, this.rowCount() - 1) * 4.0F;
    }

    private int columnCount() {
        return Math.min(7, Math.max(1, this.list.size()));
    }

    private float panelX() {
        return ((float)this.width / this.floatValue5 - this.panelHeight()) / 2.0F;
    }

    private float slotX(int var1) {
        return this.gridTop() + (float)(var1 % this.columnCount()) * 24.0F;
    }

    private float gridWidth() {
        return (float)this.columnCount() * 20.0F + (float)(this.columnCount() - 1) * 4.0F;
    }

    private float slotY(int var1) {
        return this.titleBottom() + (float)(var1 / this.columnCount()) * 24.0F;
    }

    private float contentHeight() {
        return 23.0F + (this.list.isEmpty() ? 20.0F : this.gridHeight()) + 6.0F + 14.0F + 5.0F;
    }

    private void refreshItems() {
        this.list.clear();

        for (int i = 0; i < 36; i++) {
            ItemStack stack = IMinecraft.mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
                this.list.add(stack);
            }
        }
    }

    public void render(DrawContext drawContext, int var2, int var3, float var4) {
        this.floatValue5 = 2.0F / (float)IMinecraft.mc.getWindow().getScaleFactor();
        var2 = (int)((float)var2 / this.floatValue5);
        var3 = (int)((float)var3 / this.floatValue5);
        this.refreshItems();
        float panelX = this.panelX();
        float panelY = this.panelY();
        float panelHeight = this.panelHeight();
        float contentHeight = this.contentHeight();
        Unnamed_Ddm.Inner_eb.blur(panelX, panelY, panelHeight, contentHeight, 1.0F, 8.0F, 0);
        Unnamed_Ddm.Inner_fn.rect(panelX, panelY, panelHeight, contentHeight, ColorUtil.getColor(0, 0.7F), 8.0F);
        String text = "Slot " + (this.intValue + 1) + " select an item";
        float width = FontRegistry.sf_regular.getWidth(text, 7.0F);
        FontRegistry.sf_regular.draw(text, panelX + (panelHeight - width) / 2.0F, panelY + 5.0F + 2.0F, 7.0F, ColorUtil.getColor(255, 1.0F));
        if (this.list.isEmpty()) {
            String text2 = "Inventory is empty";
            float width2 = FontRegistry.sf_regular.getWidth(text2, 7.0F);
            FontRegistry.sf_regular.draw(text2, panelX + (panelHeight - width2) / 2.0F, this.titleBottom() + 4.0F, 7.0F, ColorUtil.getColor(255, 1.0F));
        } else {
            ItemStack tripleSlotItem = this.autoSwap.tripleSlotItems[this.intValue];

            for (int j = 0; j < this.list.size(); j++) {
                ItemStack icon = this.list.get(j);
                float x = this.slotX(j);
                float y = this.slotY(j);
                boolean flag = (float)var2 >= x && (float)var2 <= x + 20.0F && (float)var3 >= y && (float)var3 <= y + 20.0F;
                boolean flag1 = tripleSlotItem != null && ItemStack.areItemsAndComponentsEqual(icon, tripleSlotItem);
                int color = flag1
                    ? ColorUtil.getColor(255, 255, 255, 0.15F)
                    : (flag ? ColorUtil.getColor(255, 255, 255, 0.12F) : ColorUtil.getColor(255, 255, 255, 0.05F));
                Unnamed_Ddm.Inner_fn.rect(x, y, 20.0F, 20.0F, color, 4.0F);
                if (flag1 || flag) {
                    Unnamed_Ddm.Inner_fn.outline(x, y, 20.0F, 20.0F, flag1 ? 0.6F : 0.5F, ColorUtil.getColor(255, 255, 255, flag1 ? 0.3F : 0.2F), 4.0F);
                }

                ItemRenderer2D.drawItemCenteredWithContext(drawContext, icon, (x + 10.0F) * this.floatValue5, (y + 10.0F) * this.floatValue5, 0.85F, 1.0F);
                if (flag) {
                    String text2 = icon.getName().getString();
                    float width2 = FontRegistry.sf_bold.getWidth(text2, 7.0F);
                    FontRegistry.sf_bold.draw(text2, panelX + (panelHeight - width2) / 2.0F, this.titleBottom() + this.gridHeight() + 30.0F, 7.0F, ColorUtil.getColor(255, 1.0F));
                }
            }
        }

        float x = panelX + (panelHeight - 44.0F) / 2.0F;
        float y = this.titleBottom() + (this.list.isEmpty() ? 20.0F : this.gridHeight()) + 6.0F;
        boolean flag2 = (float)var2 >= x && (float)var2 <= x + 44.0F && (float)var3 >= y && (float)var3 <= y + 14.0F;
        Unnamed_Ddm.Inner_fn.rect(x, y, 44.0F, 14.0F, ColorUtil.getColor(255, 255, 255, flag2 ? 0.12F : 0.06F), 4.0F);
        Unnamed_Ddm.Inner_fn.outline(x, y, 44.0F, 14.0F, 0.6F, ColorUtil.getColor(255, 255, 255, flag2 ? 0.3F : 0.1F), 4.0F);
        float width2 = FontRegistry.sf_regular.getWidth("Reset", 6.0F);
        FontRegistry.sf_regular.draw("Reset", x + (44.0F - width2) / 2.0F, y + 3.5F, 6.0F, ColorUtil.getColor(255, flag2 ? 0.9F : 0.45F));
        super.render(drawContext, var2, var3, var4);
    }

    private float panelY() {
        return ((float)this.height / this.floatValue5 - this.contentHeight()) / 2.0F;
    }

    public void renderBackground(DrawContext context, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click click, boolean var2) {
        double d0 = click.x() / (double)this.floatValue5;
        double d1 = click.y() / (double)this.floatValue5;
        if (click.button() != 0) {
            return super.mouseClicked(click, var2);
        } else {
            float panelX = this.panelX();
            float panelY = this.panelY();

            for (int i = 0; i < this.list.size(); i++) {
                float f2 = this.slotX(i);
                float f3 = this.slotY(i);
                if (d0 >= (double)f2 && d0 <= (double)(f2 + 20.0F) && d1 >= (double)f3 && d1 <= (double)(f3 + 20.0F)) {
                    this.autoSwap.tripleSlotItems[this.intValue] = this.list.get(i).copy();
                    this.close();
                    return true;
                }
            }

            float f4 = panelX + (this.panelHeight() - 44.0F) / 2.0F;
            float f5 = this.titleBottom() + (this.list.isEmpty() ? 20.0F : this.gridHeight()) + 6.0F;
            if (d0 >= (double)f4 && d0 <= (double)(f4 + 44.0F) && d1 >= (double)f5 && d1 <= (double)(f5 + 14.0F)) {
                this.autoSwap.tripleSlotItems[this.intValue] = null;
                this.close();
                return true;
            } else {
                if (d0 < (double)panelX || d0 > (double)(panelX + this.panelHeight()) || d1 < (double)panelY || d1 > (double)(panelY + this.contentHeight())) {
                    this.close();
                }

                return super.mouseClicked(click, var2);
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

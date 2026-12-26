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
    private static final float FLOAT_VALUE_39 = 400.0F;
    private static final float FLOAT_VALUE_40 = 250.0F;
    private static final float FLOAT_VALUE_41 = 160.0F;
    private static final float FLOAT_VALUE_42 = 18.0F;
    private static final float FLOAT_VALUE_43 = 3.0F;
    private static final float FLOAT_VALUE_44 = 19.0F;
    private static final float FLOAT_VALUE_45 = 6.5F;
    private static final float FLOAT_VALUE_46 = 6.0F;
    private final Screen screen2;
    private final List<InventoryPresetScreen.Data_fj> list2 = new ArrayList<>();
    private final Map<String, Animation> map6 = new HashMap<>();
    private final EasedAnimation easedAnimation2 = new EasedAnimation();
    private String text = "";
    private boolean isHovered;
    private float floatValue16;
    private float floatValue19;
    private float floatValue23;
    private float floatValue24 = 1.0F;
    private float floatValue25;
    private float floatValue30;
    private float floatValue31;
    private float floatValue32;
    private InventoryPreset inventoryPreset;

    public InventoryPresetScreen(Screen screen) {
        super(Text.literal("Preset manager"));
        this.screen2 = screen;
    }

    private void saveCurrent() {
        InventoryPreset inventoryPreset = this.manager().saveCurrent(this.text);
        if (inventoryPreset != null) {
            this.inventoryPreset = inventoryPreset;
            this.text = "";
            this.isHovered = false;
        }
    }

    private boolean drawSlot(DrawContext context, ItemStack empty, float x, float y, float alpha) {
        boolean isHovered = isHovered(this.floatValue31, this.floatValue32, x, y, 17.0F, 17.0F);
        Unnamed_Ddm.Inner_fn.rect(x, y, 17.0F, 17.0F, ColorUtil.getColor(40, 0.15F * alpha), 4.0F);
        if (isHovered) {
            Unnamed_Ddm.Inner_fn.outline(x, y, 17.0F, 17.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), alpha), 4.0F);
        }

        if (!empty.isEmpty()) {
            Matrix3x2fStack matrices = context.getMatrices();
            matrices.pushMatrix();
            matrices.translate((x + 8.5F) * this.floatValue24, (y + 8.5F) * this.floatValue24);
            matrices.scale(this.floatValue24, this.floatValue24);
            context.drawItem(empty, -8, -8);
            context.drawStackOverlay(this.textRenderer, empty, -8, -8);
            matrices.popMatrix();
        }

        return isHovered && !empty.isEmpty();
    }

    private InventoryPresetManager manager() {
        return Client.get().inventoryPresetManager();
    }

    private Animation animationFor(String text) {
        return this.map6.computeIfAbsent(text, text2 -> new DecelerateAnimation(300, 1.0));
    }

    private float hoverProgress(String text, boolean isHovered) {
        Animation animation = this.animationFor(text + ":hover");
        animation.setDirection(isHovered ? Direction.FORWARDS : Direction.BACKWARDS);
        return animation.getOutput();
    }

    private static boolean isHovered(float var0, float var1, float x, float y, float w, float h) {
        return MathHelper2.isHovered(var0, var1, x, y, w, h);
    }

    private void drawInput(Font font, float x, float y, float w, float alpha) {
        float f = this.hoverProgress("input", isHovered(this.floatValue31, this.floatValue32, x, y, w, 16.0F) || this.isHovered);
        Animation animation = this.animationFor("input:focus");
        animation.setDirection(this.isHovered ? Direction.FORWARDS : Direction.BACKWARDS);
        float output = animation.getOutput();
        Unnamed_Ddm.Inner_fn.rect(
            x, y, w, 16.0F, ColorUtil.overCol(ColorUtil.getColor(40, 0.15F * alpha), ColorUtil.getColor(25, 0.3F * alpha), Math.max(f, output)), 5.0F
        );
        Unnamed_Ddm.Inner_fn.outline(x, y, w, 16.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), alpha * output), 5.0F);
        boolean flagx = this.text.isEmpty() && output < 0.99F;
        if (flagx) {
            font.draw("Preset name", x + 6.0F, y + 4.5F + 4.0F * output, 6.5F, ColorUtil.getColor(255, alpha * (1.0F - output) * 0.35F));
        }

        if (!this.text.isEmpty()) {
            font.drawFadingTextReverse(this.text, x + 6.0F, y + 4.5F, w - 14.0F, ColorUtil.getColor(255, alpha * 0.85F), 6.5F);
        }

        if (output > 0.01F && System.currentTimeMillis() / 450L % 2L == 0L) {
            Unnamed_Ddm.Inner_fn.rect(
                x + 6.5F + font.getWidth(this.text, 6.5F), y + 4.5F, 0.6F, 8.0F, ColorUtil.replAlpha(ColorUtil.client(), alpha * output), 0.3F
            );
        }
    }

    private void drawPresetPreview(DrawContext context, Font font, InventoryPreset activePreset, float alpha, int var5, int var6) {
        float x = this.floatValue25 + 160.0F + 12.0F;
        float y = this.floatValue30 + 34.0F;
        if (activePreset == null) {
            font.draw("No saved presets yet", x, y, 6.5F, ColorUtil.getColor(255, alpha * 0.35F));
        } else {
            font.draw(activePreset.name(), x, y, 6.5F, ColorUtil.replAlpha(ColorUtil.client(), alpha));
            float x2 = x + 26.0F;
            float f3 = y + 24.0F;
            ItemStack empty = ItemStack.EMPTY;
            font.draw("Armor", x, y + 14.0F, 6.0F, ColorUtil.getColor(255, alpha * 0.35F));

            for (int i = 0; i < 4; i++) {
                ItemStack empty2 = activePreset.slot(36 + i).toStack();
                if (this.drawSlot(context, empty2, x, f3 + (float)i * 19.0F, alpha)) {
                    empty = empty2;
                }
            }

            font.draw("Offhand", x, f3 + 76.0F + 4.0F, 6.0F, ColorUtil.getColor(255, alpha * 0.35F));
            ItemStack empty2 = activePreset.slot(40).toStack();
            if (this.drawSlot(context, empty2, x, f3 + 76.0F + 15.0F, alpha)) {
                empty = empty2;
            }

            font.draw("Inventory", x2, y + 14.0F, 6.0F, ColorUtil.getColor(255, alpha * 0.35F));

            for (int k = 0; k < 3; k++) {
                for (int j = 0; j < 9; j++) {
                    ItemStack empty3 = activePreset.slot(9 + k * 9 + j).toStack();
                    if (this.drawSlot(context, empty3, x2 + (float)j * 19.0F, f3 + (float)k * 19.0F, alpha)) {
                        empty = empty3;
                    }
                }
            }

            font.draw("Hotbar", x2, f3 + 57.0F + 4.0F, 6.0F, ColorUtil.getColor(255, alpha * 0.35F));

            for (int sourceSlot = 0; sourceSlot < 9; sourceSlot++) {
                ItemStack empty3 = activePreset.slot(sourceSlot).toStack();
                if (this.drawSlot(context, empty3, x2 + (float)sourceSlot * 19.0F, f3 + 57.0F + 15.0F, alpha)) {
                    empty = empty3;
                }
            }

            if (!empty.isEmpty()) {
                Render2D.endOverlay();
                context.drawItemTooltip(this.textRenderer, empty, var5, var6);
                Render2D.beginOverlay();
            }
        }
    }

    private boolean drawButton(Font font, String text, float x, float y, float w, float alpha, boolean var7) {
        boolean isHovered = isHovered(this.floatValue31, this.floatValue32, x, y, w, 16.0F);
        float progress = this.hoverProgress("btn:" + text, isHovered);
        Unnamed_Ddm.Inner_fn.glow(x, y, w, 16.0F, ColorUtil.getColor(0, 0.06F * alpha), 5.0F, 7.0F, 1.0F);
        Unnamed_Ddm.Inner_fn.rect(
            x,
            y,
            w,
            16.0F,
            ColorUtil.overCol(ColorUtil.getColor(40, 0.15F * alpha), ColorUtil.replAlpha(ColorUtil.client(), (var7 ? 0.3F : 0.2F) * alpha), progress),
            5.0F
        );
        Unnamed_Ddm.Inner_fn.outline(x, y, w, 16.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), alpha * (var7 ? 0.4F + 0.6F * progress : progress)), 5.0F);
        font.drawCentered(text, x + w / 2.0F, y + 4.5F, 6.5F, ColorUtil.getColor(255, alpha * (0.55F + 0.45F * progress)));
        return isHovered;
    }

    public void render(DrawContext context, int var2, int var3, float var4) {
        float f = 2.0F;
        float scaleFactor = (float)mc.getWindow().getScaleFactor();
        this.floatValue24 = f / scaleFactor;
        float halfFramebufferWidth = (float)mc.getWindow().getScaledWidth() / this.floatValue24;
        float halfFramebufferHeight = (float)mc.getWindow().getScaledHeight() / this.floatValue24;
        this.floatValue31 = (float)var2 / this.floatValue24;
        this.floatValue32 = (float)var3 / this.floatValue24;
        this.easedAnimation2.update();
        float alpha = this.easedAnimation2.get();
        this.floatValue16 = this.unnamedDbt.step(this.floatValue16, this.floatValue19, 12.0F);
        this.floatValue25 = halfFramebufferWidth / 2.0F - 200.0F;
        this.floatValue30 = halfFramebufferHeight / 2.0F - 125.0F + (1.0F - alpha) * 30.0F;
        Render2D.beginOverlay();
        Unnamed_Ddm.Inner_fn.rect(0.0F, 0.0F, halfFramebufferWidth, halfFramebufferHeight, ColorUtil.getColor(0, 0.6F * alpha));
        Unnamed_Ddm.Inner_fn.glow(this.floatValue25, this.floatValue30, 400.0F, 249.5F, ColorUtil.getColor(0, 0.15F * alpha), 8.0F, 15.0F, 1.0F);
        Unnamed_Ddm.Inner_eb.blur(
            this.floatValue25, this.floatValue30, 400.0F, 250.0F, alpha, 8.0F, ColorUtil.multAlpha(ColorUtil.multDark(ColorUtil.background(), 0.6F), alpha)
        );
        Unnamed_Ddm.Inner_fn.outline(this.floatValue25, this.floatValue30, 400.0F, 250.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), alpha * 0.35F), 8.0F);
        Font font = FontRegistry.sf_regular;
        Unnamed_Ddm.Inner_fn.rect(this.floatValue25 + 160.0F, this.floatValue30 + 8.0F, 0.5F, 234.0F, ColorUtil.getColor(255, 0.05F * alpha), 1.0F);
        FontRegistry.icon.draw("P", this.floatValue25 + 10.0F, this.floatValue30 + 12.5F, 7.0F, ColorUtil.multAlpha(ColorUtil.client(), alpha));
        font.draw("Inventory presets", this.floatValue25 + 22.0F, this.floatValue30 + 11.5F, 7.0F, ColorUtil.getColor(200, alpha));
        font.draw("Preview", this.floatValue25 + 160.0F + 12.0F, this.floatValue30 + 11.5F, 7.0F, ColorUtil.getColor(200, alpha));
        float x = this.floatValue25 + 10.0F;
        float w = 140.0F;
        float y = this.floatValue30 + 28.0F;
        this.drawInput(font, x, y, w, alpha);
        float y2 = y + 16.0F + 3.0F;
        boolean flagx = this.drawButton(font, "Save current", x, y2, w, alpha, true);
        this.list2.clear();
        List<InventoryPreset> presets = this.manager().presets();
        float y3 = y2 + 16.0F + 6.0F;
        float f10 = this.floatValue30 + 250.0F - 32.0F - y3;
        this.floatValue23 = Math.max(0.0F, (float)presets.size() * 21.0F - f10);
        this.floatValue19 = MathHelper2.clamp(this.floatValue19, 0.0F, this.floatValue23);
        RenderStateGuard.enable(x, y3, w, f10, 2.0F);
        InventoryPreset preset = null;
        float y4 = y3 - this.floatValue16;

        for (InventoryPreset preset2 : presets) {
            boolean flag1 = preset2.name().equalsIgnoreCase(this.manager().activeName());
            boolean isHovered = isHovered(this.floatValue31, this.floatValue32, x, y4, w, 18.0F);
            if (isHovered) {
                preset = preset2;
            }

            float f12 = this.hoverProgress("row:" + preset2.name(), isHovered);
            Animation animation = this.animationFor("active:" + preset2.name());
            animation.setDirection(flag1 ? Direction.FORWARDS : Direction.BACKWARDS);
            float output = animation.getOutput();
            Unnamed_Ddm.Inner_fn.rect(
                x, y4, w, 18.0F, ColorUtil.overCol(ColorUtil.getColor(40, 0.15F * alpha), ColorUtil.replAlpha(ColorUtil.client(), 0.25F * alpha), output), 5.0F
            );
            Unnamed_Ddm.Inner_fn.outline(x, y4, w, 18.0F, 0.5F, ColorUtil.replAlpha(ColorUtil.client(), alpha * Math.max(f12, output)), 5.0F);
            font.drawFadingText(
                preset2.name(), x + 6.0F, y4 + 5.5F, w - 26.0F, ColorUtil.getColor(255, alpha * (0.5F + 0.5F * Math.max(f12, output))), 6.5F
            );
            boolean isHovered2 = isHovered(this.floatValue31, this.floatValue32, x + w - 18.0F, y4, 18.0F, 18.0F);
            FontRegistry.icon
                .drawCentered("Q", x + w - 9.0F, y4 + 7.0F, 4.0F, isHovered2 ? ColorUtil.getColor(235, 70, 70, alpha) : ColorUtil.getColor(255, alpha * 0.35F));
            this.list2.add(new InventoryPresetScreen.Data_fj(preset2, x, y4, w, 18.0F));
            y4 += 21.0F;
        }

        RenderStateGuard.disable();
        boolean isPresent = this.manager().activePreset().isPresent();
        this.drawButton(font, isPresent ? "Disable preset" : "No preset selected", x, this.floatValue30 + 250.0F - 26.0F, w, alpha, false);
        InventoryPreset activePreset = preset != null ? preset : this.inventoryPreset;
        if (activePreset == null) {
            activePreset = this.manager().activePreset().orElse(presets.isEmpty() ? null : presets.get(0));
        }

        this.drawPresetPreview(context, font, activePreset, alpha, var2, var3);
        Render2D.endOverlay();
    }

    public boolean keyPressed(KeyInput keyInput) {
        if (!this.isHovered) {
            if (keyInput.key() == 256) {
                this.client.setScreen(this.screen2);
                return true;
            } else {
                return super.keyPressed(keyInput);
            }
        } else {
            if (keyInput.key() == 257) {
                this.saveCurrent();
            } else if (keyInput.key() == 259 && !this.text.isEmpty()) {
                this.text = this.text.substring(0, this.text.length() - 1);
            } else if (keyInput.key() == 256) {
                this.isHovered = false;
            }

            return true;
        }
    }

    public boolean charTyped(CharInput charInput) {
        if (this.isHovered && charInput.isValidChar() && this.text.length() < 32) {
            this.text = this.text + charInput.asString();
            return true;
        } else {
            return super.charTyped(charInput);
        }
    }

    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        this.floatValue19 = MathHelper2.clamp((float)((double)this.floatValue19 - var7 * 24.0), 0.0F, this.floatValue23);
        return true;
    }

    public void renderBackground(DrawContext context, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click click, boolean var2) {
        if (click.button() != 0) {
            return super.mouseClicked(click, var2);
        } else {
            float f = (float)(click.x() / (double)this.floatValue24);
            float f1 = (float)(click.y() / (double)this.floatValue24);
            float x = this.floatValue25 + 10.0F;
            float w = 140.0F;
            float y = this.floatValue30 + 28.0F;
            this.isHovered = isHovered(f, f1, x, y, w, 16.0F);
            if (isHovered(f, f1, x, y + 16.0F + 3.0F, w, 16.0F)) {
                this.saveCurrent();
                return true;
            } else {
                for (InventoryPresetScreen.Data_fj data : this.list2) {
                    if (isHovered(
                        f,
                        f1,
                        data.x + data.w - 18.0F,
                        data.y,
                        18.0F,
                        data.h
                    )) {
                        this.manager().delete(data.preset);
                        if (this.inventoryPreset == data.preset) {
                            this.inventoryPreset = null;
                        }

                        return true;
                    }

                    if (isHovered(
                        f,
                        f1,
                        data.x,
                        data.y,
                        data.w - 18.0F,
                        data.h
                    )) {
                        this.manager().activate(data.preset);
                        this.client.setScreen(this.screen2);
                        return true;
                    }
                }

                if (isHovered(f, f1, x, this.floatValue30 + 250.0F - 26.0F, w, 16.0F) && this.manager().activePreset().isPresent()) {
                    this.manager().deactivate();
                    return true;
                } else {
                    return true;
                }
            }
        }
    }

    public void close() {
        this.client.setScreen(this.screen2);
    }

    public void init() {
        this.easedAnimation2.set(0.0);
        this.easedAnimation2.run(1.0, 0.42F, Easings.IOS);
    }

    public boolean shouldPause() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_fj(InventoryPreset preset, float x, float y, float w, float h) {
    }
}

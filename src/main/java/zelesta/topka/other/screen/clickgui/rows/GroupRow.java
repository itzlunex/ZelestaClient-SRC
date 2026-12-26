package zelesta.topka.other.screen.clickgui.rows;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.screen.clickgui.ScrollBar;
import zelesta.topka.other.screen.clickgui.UiSoundPlayer;
import zelesta.topka.other.screen.clickgui.WindowFrame;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class GroupRow extends SettingRow {
    private static final float FLOAT_VALUE_5 = 14.5F;
    private static final float FLOAT_VALUE_6 = 1.1F;
    private static final float FLOAT_VALUE_7 = 13.5F;
    private final ModeSetting setting5;
    private final Spring spring4 = new Spring(0.0, 0.3, 1.0);
    private final Spring spring5;
    private final Spring spring6 = new Spring(0.0, 0.2, 1.0);
    private boolean expanded;
    private boolean flag4;
    private long longValue;

    public GroupRow(ModeSetting setting) {
        super(setting);
        this.setting5 = setting;
        this.spring5 = new Spring((double)Math.max(0, setting.getIndex()), 0.25, 1.0);
    }

    @Override
    public float render(float x, float lastY, float lastWidth, float x2, float y, float a, float scale, boolean var8) {
        this.lastX = x;
        this.lastY = lastY;
        this.lastWidth = lastWidth;
        this.flag4 = this.fitsSegmented(lastWidth, scale);
        return this.flag4 ? this.drawSegmented(x, lastY, lastWidth, x2, y, a, scale) : this.drawDropdown(x, lastY, lastWidth, x2, y, a, scale);
    }

    @Override
    public boolean mouseClicked(float x, float y, int var3, float scale) {
        float scale2 = scale;
        if (this.flag4) {
            float f1 = this.lastY + 14.0F * scale;
            if (var3 == 0 && MathHelper2.isHovered(x, y, this.lastX, f1, this.lastWidth, 14.5F * scale)) {
                List list = this.setting5.values;
                float f2 = (this.lastWidth - 2.2F * scale) / (float)list.size();
                int clamped = Math.clamp((long)((int)((x - this.lastX - 1.1F * scale) / f2)), 0, list.size() - 1);
                if (!this.setting5.picked((String)list.get(clamped))) {
                    this.setting5.set((String)list.get(clamped));
                    UiSoundPlayer.chip(clamped, list.size());
                }

                return true;
            } else {
                return false;
            }
        } else if (this.segmentedFrame(scale).contains(x, y)) {
            if (var3 == 1) {
                this.setting5.set(this.setting5.values.get((this.setting5.getIndex() + 1) % this.setting5.values.size()));
                UiSoundPlayer.button();
                return true;
            } else if (var3 == 0) {
                this.expanded = !this.expanded;
                UiSoundPlayer.expand(this.expanded);
                return true;
            } else {
                return false;
            }
        } else {
            if (this.expanded && var3 == 0) {
                List list = this.setting5.values;
                int i = this.columnCount(this.lastWidth, scale);

                for (int j = 0; j < list.size(); j++) {
                    if (this.segmentFrame(j, i, scale2).contains(x, y)) {
                        String red = (String)list.get(j);
                        if (this.setting5.multiOn() && isControlDown()) {
                            this.setting5.togglePick(red);
                        } else {
                            this.setting5.set(red);
                            this.longValue = System.nanoTime() + 140000000L;
                        }

                        UiSoundPlayer.button();
                        return true;
                    }
                }

                this.expanded = false;
            }

            return false;
        }
    }

    @Override
    public boolean isExpanded() {
        return this.expanded;
    }

    private WindowFrame segmentedFrame(float scale) {
        return new WindowFrame(this.lastX, this.lastY + 14.0F * scale, this.lastWidth, 14.5F * scale);
    }

    private float drawDropdown(float x, float lastY, float lastWidth, float x2, float y, float a, float scale) {
        if (this.longValue != 0L && System.nanoTime() >= this.longValue) {
            this.expanded = false;
            this.longValue = 0L;
        }

        float clamped = Math.clamp(this.spring4.setOwner(this.expanded ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        List list = this.setting5.values;
        int i = this.columnCount(lastWidth, scale);
        int j = (list.size() + i - 1) / i;
        float f1 = ((float)j * 13.5F + 3.0F) * scale * clamped;
        WindowFrame windowFrame = this.segmentedFrame(scale);
        float clamped2 = Math.clamp(this.spring6.setOwner(!windowFrame.contains(x2, y) && !this.expanded ? 0.0 : 1.0).getFloat(), 0.0F, 1.0F);
        ScrollBar.label(FontRegistry.sf_medium, this.setting5.getName(), x, lastY + 6.5F * scale, 8.6F * scale, lastWidth, ScrollBar.tint(-1107296257, a));
        Draw.rect(windowFrame.x(), windowFrame.y(), windowFrame.w(), windowFrame.h() + f1, ScrollBar.tint(-1946157056, a), 4.205F * scale);
        String text;
        if (this.setting5.multiOn() && !this.setting5.extra.isEmpty()) {
            int extraSize = this.setting5.extra.size();
            String setting = this.setting5.getValue();
            text = setting + " +" + extraSize;
        } else {
            text = this.setting5.getValue();
        }

        ScrollBar.label(
            FontRegistry.sf_medium, text, windowFrame.x() + 7.0F * scale, windowFrame.cy(), 8.0F * scale, windowFrame.w() - 22.0F * scale, ScrollBar.tint(-1, a)
        );
        Unnamed_Dcx.chevron(
            windowFrame.right() - 9.0F * scale, windowFrame.cy(), 7.0F * scale, 1.0F - 2.0F * clamped, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, clamped2), a)
        );
        if (clamped > 0.01F) {
            RenderStateGuard.enable(windowFrame.x(), windowFrame.bottom(), windowFrame.w(), f1);

            for (int k = 0; k < list.size(); k++) {
                String text2 = (String)list.get(k);
                WindowFrame windowFrame2 = this.segmentFrame(k, i, scale);
                boolean flagx = this.setting5.picked(text2);
                boolean flag1 = windowFrame2.contains(x2, y);
                if (flagx) {
                    ScrollBar.thumb(windowFrame2, scale, a * clamped);
                } else if (flag1) {
                    Draw.rect(windowFrame2.x(), windowFrame2.y(), windowFrame2.w(), windowFrame2.h(), ScrollBar.tint(184549375, a * clamped), 3.5F * scale);
                }

                ScrollBar.label(
                    FontRegistry.sf_medium,
                    text2,
                    windowFrame2.x() + 5.0F * scale,
                    windowFrame2.cy(),
                    8.0F * scale,
                    windowFrame2.w() - 18.0F * scale,
                    ScrollBar.tint(!flagx && !flag1 ? -1962934273 : -1, a * clamped)
                );
                if (flagx) {
                    Unnamed_Dcx.check(windowFrame2.right() - 7.0F * scale, windowFrame2.cy(), 6.5F * scale, ScrollBar.tint(-1, a * clamped));
                }
            }

            RenderStateGuard.disable();
        }

        this.lastHeight = 31.5F * scale + f1;
        return this.lastHeight;
    }

    private boolean fitsSegmented(float lastWidth, float scale) {
        List<String> list = this.setting5.values;
        if (!this.setting5.multiOn() && list.size() >= 2 && list.size() <= 4) {
            float f = (lastWidth - 2.2F * scale) / (float)list.size();

            for (String text : list) {
                if (FontRegistry.sf_bold.getWidth(text, 6.8F * scale) > f - 5.0F * scale) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private static boolean isControlDown() {
        long handle = MinecraftClient.getInstance().getWindow().getHandle();
        return GLFW.glfwGetKey(handle, 341) == 1 || GLFW.glfwGetKey(handle, 345) == 1;
    }

    private int columnCount(float lastWidth, float scale) {
        List<String> list = this.setting5.values;
        if (list.size() < 6) {
            return 1;
        } else {
            float f = lastWidth / 2.0F - 24.0F * scale;

            for (String text : list) {
                if (FontRegistry.sf_medium.getWidth(text, 8.0F * scale) > f) {
                    return 1;
                }
            }

            return 2;
        }
    }

    private float drawSegmented(float x, float lastY, float var3, float x2, float y, float a, float scale) {
        List list = this.setting5.values;
        ScrollBar.label(FontRegistry.sf_medium, this.setting5.getName(), x, lastY + 6.5F * scale, 8.6F * scale, var3, ScrollBar.tint(-1107296257, a));
        float y2 = lastY + 12.0F * scale + 2.0F * scale;
        float h = 14.5F * scale;
        ScrollBar.track(new WindowFrame(x, y2, var3, h), scale, a);
        float f2 = 1.1F * scale;
        float w = (var3 - 2.0F * f2) / (float)list.size();
        int index = Math.max(0, this.setting5.getIndex());
        float clamped = Math.clamp(this.spring5.setOwner((double)index).getFloat(), 0.0F, (float)list.size() - 1.0F);
        ScrollBar.thumb(new WindowFrame(x + f2 + w * clamped, y2 + f2, w, h - 2.0F * f2), scale, a);

        for (int j = 0; j < list.size(); j++) {
            float centerX = x + f2 + w * ((float)j + 0.5F);
            boolean flagx = MathHelper2.isHovered(x2, y, x + f2 + w * (float)j, y2, w, h);
            float progress = Math.max(flagx ? 0.6F : 0.0F, 1.0F - Math.abs((float)j - clamped));
            ScrollBar.center(
                FontRegistry.sf_bold, (String)list.get(j), centerX, y2 + h / 2.0F, 6.8F * scale, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, progress), a)
            );
        }

        this.lastHeight = 31.5F * scale;
        return this.lastHeight;
    }

    private WindowFrame segmentFrame(int var1, int var2, float scale) {
        WindowFrame windowFrame = this.segmentedFrame(scale);
        float w = (windowFrame.w() - 4.0F * scale) / (float)var2;
        return new WindowFrame(
            windowFrame.x() + 2.0F * scale + w * (float)(var1 % var2), windowFrame.bottom() + (1.0F + 13.5F * (float)(var1 / var2)) * scale, w, 13.5F * scale
        );
    }
}

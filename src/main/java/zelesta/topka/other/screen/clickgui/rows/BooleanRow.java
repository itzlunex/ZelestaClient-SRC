package zelesta.topka.other.screen.clickgui.rows;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.other.screen.clickgui.ScrollBar;
import zelesta.topka.other.screen.clickgui.UiSoundPlayer;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.RenderStateGuard;
import zelesta.topka.other.utils.render.Unnamed_Dcx;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class BooleanRow extends SettingRow {
    private static final float FLOAT_VALUE = 15.4F;
    private static final float FLOAT_VALUE_2 = 4.5F;
    private static final int INT_VALUE = 12;
    private final MultiModeSetting setting2;
    private final Map<BooleanSetting, Spring> map = new IdentityHashMap<>();
    private final Spring spring2 = new Spring(0.0, 0.3, 1.0);
    private final List<BooleanRow.Data_rt> list = new ArrayList<>();
    private boolean expanded;
    private float bottom;
    private float floatValue2;

    public BooleanRow(MultiModeSetting setting) {
        super(setting);
        this.setting2 = setting;
    }

    @Override
    public float render(float lastX, float lastY, float lastWidth, float x, float y, float a, float scale, boolean var8) {
        float scale2 = scale;
        this.lastX = lastX;
        this.lastY = lastY;
        this.lastWidth = lastWidth;
        int i = 0;

        for (BooleanSetting booleanSetting : this.setting2.getValues()) {
            if (booleanSetting.getValue()) {
                i++;
            }
        }

        boolean isLongList = this.isLongList();
        float f7 = (isLongList ? 18.8F : 14.0F) * scale;
        float centerY = lastY + (isLongList ? f7 / 2.0F : 6.5F * scale);
        String text = i + " of " + this.setting2.getValues().size();
        float right = lastX + lastWidth - (isLongList ? 12.0F * scale : 0.0F);
        ScrollBar.right(FontRegistry.sf_regular, text, right, centerY, 7.8F * scale, ScrollBar.tint(-1962934273, a));
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.setting2.getName(),
            lastX,
            centerY,
            8.6F * scale,
            right - FontRegistry.sf_regular.getWidth(text, 7.8F * scale) - lastX - 6.0F * scale,
            ScrollBar.tint(-1107296257, a)
        );
        if (isLongList) {
            boolean flag = MathHelper2.isHovered(x, y, lastX, lastY, lastWidth, f7);
            Unnamed_Dcx.draw(this.expanded ? "#32" : "#33", lastX + lastWidth - 4.0F * scale, centerY, 7.0F * scale, ScrollBar.tint(flag ? -1 : -1962934273, a));
        }

        float clamped = isLongList ? Math.clamp(this.spring2.setOwner(this.expanded ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F) : 1.0F;
        this.list.clear();
        float x2 = lastX;
        float y2 = lastY + f7;
        float f5 = 15.4F * scale;

        for (BooleanSetting option : this.setting2.getValues()) {
            float w = Math.min(lastWidth, FontRegistry.sf_medium.getWidth(option.getName(), 8.0F * scale2) + 20.0F * scale2);
            if (x2 > lastX && x2 + w > lastX + lastWidth) {
                x2 = lastX;
                y2 += f5 + 4.5F * scale2;
            }

            this.list.add(new BooleanRow.Data_rt(option, x2, y2, w));
            x2 += w + 4.5F * scale2;
        }

        float f9 = this.list.isEmpty() ? 0.0F : y2 + f5 - (lastY + f7);
        this.bottom = lastY + f7;
        this.floatValue2 = f9 * clamped;
        if (clamped > 0.01F) {
            RenderStateGuard.enable(lastX - scale2, this.bottom, lastWidth + 2.0F * scale2, this.floatValue2 + scale2);

            for (BooleanRow.Data_rt data : this.list) {
                this.drawOption(data, x, y, a * clamped, scale2);
            }

            RenderStateGuard.disable();
        }

        this.lastHeight = f7 + this.floatValue2 + 3.0F * scale2;
        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float x, float y, int var3, float scale) {
        if (var3 != 0) {
            return false;
        } else if (this.isLongList() && MathHelper2.isHovered(x, y, this.lastX, this.lastY, this.lastWidth, 18.8F * scale)) {
            this.expanded = !this.expanded;
            UiSoundPlayer.expand(this.expanded);
            return true;
        } else if (!(y < this.bottom) && !(y > this.bottom + this.floatValue2)) {
            for (BooleanRow.Data_rt data : this.list) {
                if (MathHelper2.isHovered(x, y, data.x, data.y, data.w, 15.4F * scale)) {
                    data.option.set(!data.option.getValue());
                    UiSoundPlayer.chipMulti(data.option.getValue());
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    @Override
    public boolean isExpanded() {
        return this.expanded;
    }

    private boolean isLongList() {
        return this.setting2.getValues().size() > 12;
    }

    private void drawOption(BooleanRow.Data_rt data, float x, float y, float a, float scale) {
        float height = 15.4F * scale;
        boolean option = data.option.getValue();
        boolean flag1 = MathHelper2.isHovered(x, y, data.x, data.y, data.w, height);
        float progress = this.map.computeIfAbsent(data.option, booleanSetting -> new Spring(option ? 1.0 : 0.0, 0.22, 0.9)).setOwner(option ? 1.0 : 0.0).getFloat();
        ScrollBar.card(
            data.x, data.y, data.w, height, ScrollBar.mix(flag1 ? 285212671 : 100663295, 570425343, progress), ScrollBar.mix(218103807, 620756991, progress), scale, a
        );
        float width = 7.6F * scale;
        ScrollBar.checkbox(data.x + 4.0F * scale, data.y + (height - width) / 2.0F, width, progress, flag1 ? 1.0F : 0.0F, scale, a);
        ScrollBar.label(
            FontRegistry.sf_medium,
            data.option.getName(),
            data.x + 15.0F * scale,
            data.y + height / 2.0F,
            8.0F * scale,
            data.w - 18.0F * scale,
            ScrollBar.tint(ScrollBar.mix(flag1 ? -1107296257 : -1962934273, -1, progress), a)
        );
    }

    @Environment(EnvType.CLIENT)
    private static record Data_rt(BooleanSetting option, float x, float y, float w) {
    }
}

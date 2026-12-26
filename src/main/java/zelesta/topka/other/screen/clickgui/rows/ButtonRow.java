package zelesta.topka.other.screen.clickgui.rows;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import zelesta.hud.anim.Spring;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ImageModeSetting;
import zelesta.topka.other.screen.clickgui.ScrollBar;
import zelesta.topka.other.screen.clickgui.UiSoundPlayer;
import zelesta.topka.other.utils.math.MathHelper2;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public final class ButtonRow extends SettingRow {
    private final ImageModeSetting setting3;
    private final Map<BooleanSetting, Spring> map2 = new IdentityHashMap<>();
    private final Map<BooleanSetting, Spring> map3 = new IdentityHashMap<>();
    private final List<float[]> list2 = new ArrayList<>();

    public ButtonRow(ImageModeSetting setting) {
        super(setting);
        this.setting3 = setting;
    }

    @Override
    public float render(float x, float lastY, float lastWidth, float x2, float y, float a, float scale, boolean var8) {
        this.lastX = x;
        this.lastY = lastY;
        this.lastWidth = lastWidth;
        float scale2 = scale;
        float f1 = 14.0F * scale;
        ScrollBar.label(FontRegistry.sf_medium, this.setting3.getName(), x, lastY + 6.5F * scale, 8.6F * scale, lastWidth, ScrollBar.tint(-1107296257, a));
        ArrayList list = new ArrayList<>(this.setting3.getValues());
        int columns = Math.max(1, this.setting3.columns());
        float f2 = 4.0F * scale;
        float width = (lastWidth - (float)(columns - 1) * f2) / (float)columns;
        boolean flag = this.setting3.image(0) != null;
        float height = flag ? width : 15.4F * scale;
        this.list2.clear();

        for (int j = 0; j < list.size(); j++) {
            BooleanSetting booleanSetting = (BooleanSetting)list.get(j);
            float x3 = x + (float)(j % columns) * (width + f2);
            float y2 = lastY + f1 + (float)(j / columns) * (height + f2);
            this.list2.add(new float[]{x3, y2, width, height});
            boolean rawValue = booleanSetting.rawValue();
            float progress = switchProgress(this.map2, booleanSetting, rawValue);
            float progress2 = switchProgress(this.map3, booleanSetting, MathHelper2.isHovered(x2, y, x3, y2, width, height));
            int fill = ScrollBar.mix(ScrollBar.mix(285212671, 536870911, progress2), 402653183, progress);
            int outline = ScrollBar.mix(352321535, 1040187391, progress);
            ScrollBar.card(x3, y2, width, height, fill, outline, scale2, a);
            Identifier texture = this.setting3.image(j);
            if (texture != null) {
                float f9 = 3.0F * scale2;
                float f10 = width - 2.0F * f9;
                float f11 = height - 2.0F * f9;
                float f12 = this.setting3.aspect(j);
                float width2 = f12 >= 1.0F ? f10 : f11 * f12;
                float height2 = f12 >= 1.0F ? f10 / f12 : f11;
                float f15 = 0.55F + 0.45F * Math.max(progress, progress2);
                int i1 = Math.round(255.0F * f15);
                Draw.texture(texture, x3 + (width - width2) / 2.0F, y2 + (height - height2) / 2.0F, width2, height2, ScrollBar.tint(0xFF000000 | i1 << 16 | i1 << 8 | i1, a));
                if (progress > 0.01F) {
                    float width3 = 7.0F * scale2;
                    ScrollBar.checkbox(x3 + width - width3 - 2.5F * scale2, y2 + 2.5F * scale2, width3, progress, 0.0F, scale2, a);
                }
            } else {
                ScrollBar.center(
                    FontRegistry.sf_medium,
                    FontRegistry.sf_medium.fit(booleanSetting.getName(), 8.0F * scale2, width - 8.0F * scale2),
                    x3 + width / 2.0F,
                    y2 + height / 2.0F,
                    8.0F * scale2,
                    ScrollBar.tint(ScrollBar.mix(-1107296257, -1, Math.max(progress, progress2 * 0.6F)), a)
                );
            }
        }

        int j1 = (list.size() + columns - 1) / columns;
        this.lastHeight = f1 + (float)j1 * height + (float)Math.max(0, j1 - 1) * f2 + 3.0F * scale;
        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float x, float y, int var3, float scale) {
        if (var3 != 0) {
            return false;
        } else {
            ArrayList list = new ArrayList<>(this.setting3.getValues());

            for (int i = 0; i < this.list2.size() && i < list.size(); i++) {
                float[] afloat = this.list2.get(i);
                if (MathHelper2.isHovered(x, y, afloat[0], afloat[1], afloat[2], afloat[3])) {
                    BooleanSetting booleanSetting = (BooleanSetting)list.get(i);
                    boolean red = !booleanSetting.rawValue();
                    booleanSetting.set(red);
                    UiSoundPlayer.toggle(red);
                    return true;
                }
            }

            return false;
        }
    }

    private static float switchProgress(Map<BooleanSetting, Spring> map, BooleanSetting booleanSetting, boolean rawValue) {
        return Math.clamp(map.computeIfAbsent(booleanSetting, booleanSetting2 -> new Spring(rawValue ? 1.0 : 0.0, 0.3, 1.0)).setOwner(rawValue ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
    }
}

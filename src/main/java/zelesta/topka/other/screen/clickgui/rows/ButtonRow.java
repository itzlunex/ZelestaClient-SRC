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
    private final ImageModeSetting imageModeSetting;
    private final Map<BooleanSetting, Spring> map = new IdentityHashMap<>();
    private final Map<BooleanSetting, Spring> map2 = new IdentityHashMap<>();
    private final List<float[]> list = new ArrayList<>();

    public ButtonRow(ImageModeSetting var1) {
        super(var1);
        this.imageModeSetting = var1;
    }

    @Override
    public float render(float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
        this.lastX = var1;
        this.lastY = var2;
        this.lastWidth = var3;
        float f = var7;
        float f1 = 14.0F * var7;
        ScrollBar.label(FontRegistry.sf_medium, this.imageModeSetting.getName(), var1, var2 + 6.5F * var7, 8.6F * var7, var3, ScrollBar.tint(-1107296257, var6));
        ArrayList arraylist = new ArrayList<>(this.imageModeSetting.getValues());
        int i = Math.max(1, this.imageModeSetting.columns());
        float f2 = 4.0F * var7;
        float f3 = (var3 - (float)(i - 1) * f2) / (float)i;
        boolean flag = this.imageModeSetting.image(0) != null;
        float f4 = flag ? f3 : 15.4F * var7;
        this.list.clear();

        for (int j = 0; j < arraylist.size(); j++) {
            BooleanSetting booleansetting = (BooleanSetting)arraylist.get(j);
            float f5 = var1 + (float)(j % i) * (f3 + f2);
            float f6 = var2 + f1 + (float)(j / i) * (f4 + f2);
            this.list.add(new float[]{f5, f6, f3, f4});
            boolean flag1 = booleansetting.rawValue();
            float f7 = priv_vqw(this.map, booleansetting, flag1);
            float f8 = priv_vqw(this.map2, booleansetting, MathHelper2.isHovered(var4, var5, f5, f6, f3, f4));
            int k = ScrollBar.mix(ScrollBar.mix(285212671, 536870911, f8), 402653183, f7);
            int l = ScrollBar.mix(352321535, 1040187391, f7);
            ScrollBar.card(f5, f6, f3, f4, k, l, f, var6);
            Identifier identifier = this.imageModeSetting.image(j);
            if (identifier != null) {
                float f9 = 3.0F * f;
                float f10 = f3 - 2.0F * f9;
                float f11 = f4 - 2.0F * f9;
                float f12 = this.imageModeSetting.aspect(j);
                float f13 = f12 >= 1.0F ? f10 : f11 * f12;
                float f14 = f12 >= 1.0F ? f10 / f12 : f11;
                float f15 = 0.55F + 0.45F * Math.max(f7, f8);
                int i1 = Math.round(255.0F * f15);
                Draw.texture(identifier, f5 + (f3 - f13) / 2.0F, f6 + (f4 - f14) / 2.0F, f13, f14, ScrollBar.tint(0xFF000000 | i1 << 16 | i1 << 8 | i1, var6));
                if (f7 > 0.01F) {
                    float f16 = 7.0F * f;
                    ScrollBar.checkbox(f5 + f3 - f16 - 2.5F * f, f6 + 2.5F * f, f16, f7, 0.0F, f, var6);
                }
            } else {
                ScrollBar.center(
                    FontRegistry.sf_medium,
                    FontRegistry.sf_medium.fit(booleansetting.getName(), 8.0F * f, f3 - 8.0F * f),
                    f5 + f3 / 2.0F,
                    f6 + f4 / 2.0F,
                    8.0F * f,
                    ScrollBar.tint(ScrollBar.mix(-1107296257, -1, Math.max(f7, f8 * 0.6F)), var6)
                );
            }
        }

        int j1 = (arraylist.size() + i - 1) / i;
        this.lastHeight = f1 + (float)j1 * f4 + (float)Math.max(0, j1 - 1) * f2 + 3.0F * var7;
        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3, float var4) {
        if (var3 != 0) {
            return false;
        } else {
            ArrayList arraylist = new ArrayList<>(this.imageModeSetting.getValues());

            for (int i = 0; i < this.list.size() && i < arraylist.size(); i++) {
                float[] afloat = this.list.get(i);
                if (MathHelper2.isHovered(var1, var2, afloat[0], afloat[1], afloat[2], afloat[3])) {
                    BooleanSetting booleansetting = (BooleanSetting)arraylist.get(i);
                    boolean flag = !booleansetting.rawValue();
                    booleansetting.set(flag);
                    UiSoundPlayer.toggle(flag);
                    return true;
                }
            }

            return false;
        }
    }

    private static float priv_vqw(Map<BooleanSetting, Spring> var0, BooleanSetting var1, boolean var2) {
        return Math.clamp(var0.computeIfAbsent(var1, var1x -> new Spring(var2 ? 1.0 : 0.0, 0.3, 1.0)).setOwner(var2 ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
    }
}

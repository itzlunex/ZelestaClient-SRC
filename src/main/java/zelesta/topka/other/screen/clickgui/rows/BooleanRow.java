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
    private final MultiModeSetting multiModeSetting;
    private final Map<BooleanSetting, Spring> map = new IdentityHashMap<>();
    private final Spring spring = new Spring(0.0, 0.3, 1.0);
    private final List<BooleanRow.Data_rt> list = new ArrayList<>();
    private boolean expanded;
    private float floatValue;
    private float floatValue2;

    public BooleanRow(MultiModeSetting var1) {
        super(var1);
        this.multiModeSetting = var1;
    }

    @Override
    public float render(float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
        float f = var7;
        this.lastX = var1;
        this.lastY = var2;
        this.lastWidth = var3;
        int i = 0;

        for (BooleanSetting booleansetting : this.multiModeSetting.getValues()) {
            if (booleansetting.getValue()) {
                i++;
            }
        }

        boolean flag1 = this.priv_hqu();
        float f7 = (flag1 ? 18.8F : 14.0F) * var7;
        float f1 = var2 + (flag1 ? f7 / 2.0F : 6.5F * var7);
        String s = i + " of " + this.multiModeSetting.getValues().size();
        float f2 = var1 + var3 - (flag1 ? 12.0F * var7 : 0.0F);
        ScrollBar.right(FontRegistry.sf_regular, s, f2, f1, 7.8F * var7, ScrollBar.tint(-1962934273, var6));
        ScrollBar.label(
            FontRegistry.sf_medium,
            this.multiModeSetting.getName(),
            var1,
            f1,
            8.6F * var7,
            f2 - FontRegistry.sf_regular.getWidth(s, 7.8F * var7) - var1 - 6.0F * var7,
            ScrollBar.tint(-1107296257, var6)
        );
        if (flag1) {
            boolean flag = MathHelper2.isHovered(var4, var5, var1, var2, var3, f7);
            Unnamed_Dcx.draw(this.expanded ? "#32" : "#33", var1 + var3 - 4.0F * var7, f1, 7.0F * var7, ScrollBar.tint(flag ? -1 : -1962934273, var6));
        }

        float f8 = flag1 ? Math.clamp(this.spring.setOwner(this.expanded ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F) : 1.0F;
        this.list.clear();
        float f3 = var1;
        float f4 = var2 + f7;
        float f5 = 15.4F * var7;

        for (BooleanSetting booleansetting1 : this.multiModeSetting.getValues()) {
            float f6 = Math.min(var3, FontRegistry.sf_medium.getWidth(booleansetting1.getName(), 8.0F * f) + 20.0F * f);
            if (f3 > var1 && f3 + f6 > var1 + var3) {
                f3 = var1;
                f4 += f5 + 4.5F * f;
            }

            this.list.add(new BooleanRow.Data_rt(booleansetting1, f3, f4, f6));
            f3 += f6 + 4.5F * f;
        }

        float f9 = this.list.isEmpty() ? 0.0F : f4 + f5 - (var2 + f7);
        this.floatValue = var2 + f7;
        this.floatValue2 = f9 * f8;
        if (f8 > 0.01F) {
            RenderStateGuard.enable(var1 - f, this.floatValue, var3 + 2.0F * f, this.floatValue2 + f);

            for (BooleanRow.Data_rt booleanrow$data_rt : this.list) {
                this.priv_kqu(booleanrow$data_rt, var4, var5, var6 * f8, f);
            }

            RenderStateGuard.disable();
        }

        this.lastHeight = f7 + this.floatValue2 + 3.0F * f;
        return this.lastHeight;
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3, float var4) {
        if (var3 != 0) {
            return false;
        } else if (this.priv_hqu() && MathHelper2.isHovered(var1, var2, this.lastX, this.lastY, this.lastWidth, 18.8F * var4)) {
            this.expanded = !this.expanded;
            UiSoundPlayer.expand(this.expanded);
            return true;
        } else if (!(var2 < this.floatValue) && !(var2 > this.floatValue + this.floatValue2)) {
            for (BooleanRow.Data_rt booleanrow$data_rt : this.list) {
                if (MathHelper2.isHovered(var1, var2, booleanrow$data_rt.x, booleanrow$data_rt.y, booleanrow$data_rt.w, 15.4F * var4)) {
                    booleanrow$data_rt.option.set(!booleanrow$data_rt.option.getValue());
                    UiSoundPlayer.chipMulti(booleanrow$data_rt.option.getValue());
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

    private boolean priv_hqu() {
        return this.multiModeSetting.getValues().size() > 12;
    }

    private void priv_kqu(BooleanRow.Data_rt var1, float var2, float var3, float var4, float var5) {
        float f = 15.4F * var5;
        boolean flag = var1.option.getValue();
        boolean flag1 = MathHelper2.isHovered(var2, var3, var1.x, var1.y, var1.w, f);
        float f1 = this.map.computeIfAbsent(var1.option, var1x -> new Spring(flag ? 1.0 : 0.0, 0.22, 0.9)).setOwner(flag ? 1.0 : 0.0).getFloat();
        ScrollBar.card(
            var1.x, var1.y, var1.w, f, ScrollBar.mix(flag1 ? 285212671 : 100663295, 570425343, f1), ScrollBar.mix(218103807, 620756991, f1), var5, var4
        );
        float f2 = 7.6F * var5;
        ScrollBar.checkbox(var1.x + 4.0F * var5, var1.y + (f - f2) / 2.0F, f2, f1, flag1 ? 1.0F : 0.0F, var5, var4);
        ScrollBar.label(
            FontRegistry.sf_medium,
            var1.option.getName(),
            var1.x + 15.0F * var5,
            var1.y + f / 2.0F,
            8.0F * var5,
            var1.w - 18.0F * var5,
            ScrollBar.tint(ScrollBar.mix(flag1 ? -1107296257 : -1962934273, -1, f1), var4)
        );
    }

    @Environment(EnvType.CLIENT)
    private static record Data_rt(BooleanSetting option, float x, float y, float w) {
    }
}

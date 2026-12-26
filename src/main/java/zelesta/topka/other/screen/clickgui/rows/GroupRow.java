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
    private static final float FLOAT_VALUE = 14.5F;
    private static final float FLOAT_VALUE_2 = 1.1F;
    private static final float FLOAT_VALUE_3 = 13.5F;
    private final ModeSetting modeSetting;
    private final Spring spring = new Spring(0.0, 0.3, 1.0);
    private final Spring spring2;
    private final Spring spring3 = new Spring(0.0, 0.2, 1.0);
    private boolean expanded;
    private boolean flag;
    private long longValue;

    public GroupRow(ModeSetting var1) {
        super(var1);
        this.modeSetting = var1;
        this.spring2 = new Spring((double)Math.max(0, var1.getIndex()), 0.25, 1.0);
    }

    @Override
    public float render(float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
        this.lastX = var1;
        this.lastY = var2;
        this.lastWidth = var3;
        this.flag = this.priv_tqv(var3, var7);
        return this.flag ? this.priv_cqv(var1, var2, var3, var4, var5, var6, var7) : this.priv_dqv(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public boolean mouseClicked(float var1, float var2, int var3, float var4) {
        float f = var4;
        if (this.flag) {
            float f1 = this.lastY + 14.0F * var4;
            if (var3 == 0 && MathHelper2.isHovered(var1, var2, this.lastX, f1, this.lastWidth, 14.5F * var4)) {
                List list1 = this.modeSetting.values;
                float f2 = (this.lastWidth - 2.2F * var4) / (float)list1.size();
                int k = Math.clamp((long)((int)((var1 - this.lastX - 1.1F * var4) / f2)), 0, list1.size() - 1);
                if (!this.modeSetting.picked((String)list1.get(k))) {
                    this.modeSetting.set((String)list1.get(k));
                    UiSoundPlayer.chip(k, list1.size());
                }

                return true;
            } else {
                return false;
            }
        } else if (this.priv_hqv(var4).contains(var1, var2)) {
            if (var3 == 1) {
                this.modeSetting.set(this.modeSetting.values.get((this.modeSetting.getIndex() + 1) % this.modeSetting.values.size()));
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
                List list = this.modeSetting.values;
                int i = this.priv_jqv(this.lastWidth, var4);

                for (int j = 0; j < list.size(); j++) {
                    if (this.priv_kqv(j, i, f).contains(var1, var2)) {
                        String s = (String)list.get(j);
                        if (this.modeSetting.multiOn() && priv_qqv()) {
                            this.modeSetting.togglePick(s);
                        } else {
                            this.modeSetting.set(s);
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

    private WindowFrame priv_hqv(float var1) {
        return new WindowFrame(this.lastX, this.lastY + 14.0F * var1, this.lastWidth, 14.5F * var1);
    }

    private float priv_dqv(float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        if (this.longValue != 0L && System.nanoTime() >= this.longValue) {
            this.expanded = false;
            this.longValue = 0L;
        }

        float f = Math.clamp(this.spring.setOwner(this.expanded ? 1.0 : 0.0).getFloat(), 0.0F, 1.0F);
        List list = this.modeSetting.values;
        int i = this.priv_jqv(var3, var7);
        int j = (list.size() + i - 1) / i;
        float f1 = ((float)j * 13.5F + 3.0F) * var7 * f;
        WindowFrame windowframe = this.priv_hqv(var7);
        float f2 = Math.clamp(this.spring3.setOwner(!windowframe.contains(var4, var5) && !this.expanded ? 0.0 : 1.0).getFloat(), 0.0F, 1.0F);
        ScrollBar.label(FontRegistry.sf_medium, this.modeSetting.getName(), var1, var2 + 6.5F * var7, 8.6F * var7, var3, ScrollBar.tint(-1107296257, var6));
        Draw.rect(windowframe.x(), windowframe.y(), windowframe.w(), windowframe.h() + f1, ScrollBar.tint(-1946157056, var6), 4.205F * var7);
        String s3;
        if (this.modeSetting.multiOn() && !this.modeSetting.extra.isEmpty()) {
            int l = this.modeSetting.extra.size();
            String s2 = this.modeSetting.getValue();
            s3 = s2 + " +" + l;
        } else {
            s3 = this.modeSetting.getValue();
        }

        ScrollBar.label(
            FontRegistry.sf_medium, s3, windowframe.x() + 7.0F * var7, windowframe.cy(), 8.0F * var7, windowframe.w() - 22.0F * var7, ScrollBar.tint(-1, var6)
        );
        Unnamed_Dcx.chevron(
            windowframe.right() - 9.0F * var7, windowframe.cy(), 7.0F * var7, 1.0F - 2.0F * f, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, f2), var6)
        );
        if (f > 0.01F) {
            RenderStateGuard.enable(windowframe.x(), windowframe.bottom(), windowframe.w(), f1);

            for (int k = 0; k < list.size(); k++) {
                String s1 = (String)list.get(k);
                WindowFrame windowframe1 = this.priv_kqv(k, i, var7);
                boolean flagx = this.modeSetting.picked(s1);
                boolean flag1 = windowframe1.contains(var4, var5);
                if (flagx) {
                    ScrollBar.thumb(windowframe1, var7, var6 * f);
                } else if (flag1) {
                    Draw.rect(windowframe1.x(), windowframe1.y(), windowframe1.w(), windowframe1.h(), ScrollBar.tint(184549375, var6 * f), 3.5F * var7);
                }

                ScrollBar.label(
                    FontRegistry.sf_medium,
                    s1,
                    windowframe1.x() + 5.0F * var7,
                    windowframe1.cy(),
                    8.0F * var7,
                    windowframe1.w() - 18.0F * var7,
                    ScrollBar.tint(!flagx && !flag1 ? -1962934273 : -1, var6 * f)
                );
                if (flagx) {
                    Unnamed_Dcx.check(windowframe1.right() - 7.0F * var7, windowframe1.cy(), 6.5F * var7, ScrollBar.tint(-1, var6 * f));
                }
            }

            RenderStateGuard.disable();
        }

        this.lastHeight = 31.5F * var7 + f1;
        return this.lastHeight;
    }

    private boolean priv_tqv(float var1, float var2) {
        List<String> list = this.modeSetting.values;
        if (!this.modeSetting.multiOn() && list.size() >= 2 && list.size() <= 4) {
            float f = (var1 - 2.2F * var2) / (float)list.size();

            for (String s : list) {
                if (FontRegistry.sf_bold.getWidth(s, 6.8F * var2) > f - 5.0F * var2) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private static boolean priv_qqv() {
        long i = MinecraftClient.getInstance().getWindow().getHandle();
        return GLFW.glfwGetKey(i, 341) == 1 || GLFW.glfwGetKey(i, 345) == 1;
    }

    private int priv_jqv(float var1, float var2) {
        List<String> list = this.modeSetting.values;
        if (list.size() < 6) {
            return 1;
        } else {
            float f = var1 / 2.0F - 24.0F * var2;

            for (String s : list) {
                if (FontRegistry.sf_medium.getWidth(s, 8.0F * var2) > f) {
                    return 1;
                }
            }

            return 2;
        }
    }

    private float priv_cqv(float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        List list = this.modeSetting.values;
        ScrollBar.label(FontRegistry.sf_medium, this.modeSetting.getName(), var1, var2 + 6.5F * var7, 8.6F * var7, var3, ScrollBar.tint(-1107296257, var6));
        float f = var2 + 12.0F * var7 + 2.0F * var7;
        float f1 = 14.5F * var7;
        ScrollBar.track(new WindowFrame(var1, f, var3, f1), var7, var6);
        float f2 = 1.1F * var7;
        float f3 = (var3 - 2.0F * f2) / (float)list.size();
        int i = Math.max(0, this.modeSetting.getIndex());
        float f4 = Math.clamp(this.spring2.setOwner((double)i).getFloat(), 0.0F, (float)list.size() - 1.0F);
        ScrollBar.thumb(new WindowFrame(var1 + f2 + f3 * f4, f + f2, f3, f1 - 2.0F * f2), var7, var6);

        for (int j = 0; j < list.size(); j++) {
            float f5 = var1 + f2 + f3 * ((float)j + 0.5F);
            boolean flagx = MathHelper2.isHovered(var4, var5, var1 + f2 + f3 * (float)j, f, f3, f1);
            float f6 = Math.max(flagx ? 0.6F : 0.0F, 1.0F - Math.abs((float)j - f4));
            ScrollBar.center(
                FontRegistry.sf_bold, (String)list.get(j), f5, f + f1 / 2.0F, 6.8F * var7, ScrollBar.tint(ScrollBar.mix(-1962934273, -1, f6), var6)
            );
        }

        this.lastHeight = 31.5F * var7;
        return this.lastHeight;
    }

    private WindowFrame priv_kqv(int var1, int var2, float var3) {
        WindowFrame windowframe = this.priv_hqv(var3);
        float f = (windowframe.w() - 4.0F * var3) / (float)var2;
        return new WindowFrame(
            windowframe.x() + 2.0F * var3 + f * (float)(var1 % var2), windowframe.bottom() + (1.0F + 13.5F * (float)(var1 / var2)) * var3, f, 13.5F * var3
        );
    }
}

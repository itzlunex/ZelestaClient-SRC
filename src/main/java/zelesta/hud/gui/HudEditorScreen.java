package zelesta.hud.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.fog.FogRenderer.FogType;
import org.lwjgl.glfw.GLFW;
import zelesta.engine.Client;
import zelesta.hud.hud.Decorations;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.HudLayout;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.hud.SnapEdges;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.HudModules;
import zelesta.hud.module.impl.hud.LyricsModule;
import zelesta.hud.module.impl.hud.MusicModule;
import zelesta.hud.module.impl.hud.WatermarkModule;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.module.setting.HudModeSetting;
import zelesta.hud.module.setting.HudNumberSetting;
import zelesta.hud.module.setting.HudSetting;
import zelesta.hud.module.setting.HudTextSetting;
import zelesta.hud.render.Corners;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.HudDraw;
import zelesta.hud.render.Shadow;
import zelesta.mixins.GameRendererAccessor;
import zelesta.topka.features.module.impl.utils.Panic;
import zelesta.topka.other.config.ConfigStorage;
import zelesta.topka.other.utils.render.Easings;
import zelesta.topka.other.utils.render.Unnamed_Da;

@Environment(EnvType.CLIENT)
public final class HudEditorScreen extends Screen {
    private static final float FLOAT_VALUE = 126.0F;
    private static final float FLOAT_VALUE_2 = 150.0F;
    private static final float FLOAT_VALUE_3 = 240.0F;
    private static final float FLOAT_VALUE_4 = 20.0F;
    private static final float FLOAT_VALUE_5 = 52.0F;
    private static final float FLOAT_VALUE_6 = 0.5F;
    private static final String[][] TEXTS = new String[][]{
        {"Watermark", "watermark"},
        {"Coordinates", "coordinates"},
        {"Keybinds", "keybinds"},
        {"Inventory", "inventory"},
        {"Media Player", "music"},
        {"Notifications", "notifications"},
        {"Staff", "staff"},
        {"Potions", "potions"},
        {"Cooldowns", "cooldowns"},
        {"Speed", "speed"},
        {"Target HUD", "target_hud"},
        {"Hotbar", "hotbar"},
        {"Armor", "armor"},
        {"Scoreboard", "scoreboard"},
        {"Lyrics", "lyrics"}
    };
    private float floatValue = 24.0F;
    private float floatValue2 = 24.0F;
    private boolean flag = false;
    private boolean flag2;
    private float floatValue3;
    private float floatValue4;
    private HudElement hudElement;
    private float floatValue5;
    private float floatValue6;
    private float floatValue7;
    private float floatValue8;
    private HudElement hudElement2;
    private HudElement hudElement3;
    private float[] floatValues;
    private float floatValue9;
    private float floatValue10;
    private boolean flag3;
    private boolean flag4;
    private final Map<HudElement, float[]> map = new HashMap<>();
    private float floatValue11;
    private float floatValue12;
    private String text;
    private Boolean booleanValue;
    private HudElement hudElement4;
    private String text2;
    private PieceLayout.NearestRow nearestRow;
    private static final long LONG_VALUE = 220L;
    private long longValue;
    private static final float FLOAT_VALUE_7 = 4.0F;
    private static final float FLOAT_VALUE_8 = 8.0F;
    private float floatValue13 = Float.NaN;
    private float floatValue14 = Float.NaN;
    private float floatValue15;
    private float floatValue16;
    private float floatValue17;
    private float floatValue18;
    private float floatValue19;
    private static final float FLOAT_VALUE_9 = 14.0F;
    private HudElement hudElement5;
    private HudNumberSetting hudNumberSetting;
    private HudTextSetting hudTextSetting;
    private HudModeSetting<?> hudModeSetting;
    private static final float FLOAT_VALUE_10 = 12.0F;
    private static final float FLOAT_VALUE_11 = 13.0F;
    private static final float FLOAT_VALUE_12 = 33.0F;
    private static final float FLOAT_VALUE_13 = 16.0F;
    private static final float FLOAT_VALUE_14 = 12.0F;
    private static final float FLOAT_VALUE_15 = 70.0F;
    private static final float FLOAT_VALUE_16 = 6.0F;
    private TextInput textInput;
    private HudElement hudElement6;
    private HudElement hudElement7;
    private HudElement hudElement8;
    private float floatValue20;
    private float floatValue21;
    private float floatValue22;
    private float floatValue23;
    private float floatValue24;
    private float floatValue25 = 150.0F;
    private float floatValue26;
    private float floatValue27;
    private float floatValue28;
    private float floatValue29;
    private float floatValue30;
    private float floatValue31;
    private HudModeSetting<?> hudModeSetting2;
    private float floatValue32;
    private float floatValue33;
    private float floatValue34 = 126.0F;
    private Decorations.Hovered hovered;
    private float floatValue35;
    private float floatValue36;
    private float floatValue37;
    private float floatValue38;
    private final Map<String, Float> map2 = new HashMap<>();
    private final Map<String, Float> map3 = new HashMap<>();
    private final Map<String, Float> map4 = new HashMap<>();
    private final Map<HudElement, float[]> map5 = new HashMap<>();
    private long longValue2 = System.nanoTime();
    private float floatValue39 = 0.0F;
    private float floatValue40 = 0.0F;
    private float floatValue41 = 0.0F;
    private boolean flag5;
    private float floatValue42 = -1.0F;
    private float floatValue43 = 0.0F;
    private float floatValue44 = 0.0F;
    private float floatValue45 = 0.0F;
    private static HudEditorScreen chat;

    public boolean captures(double var1, double var3) {
        return !this.flag5
            && (
                this.hudElement6 != null
                    || this.flag
                    || this.hudElement != null
                    || this.hudElement3 != null
                    || this.hudElement4 != null
                    || this.priv_ri(var1, var3) != null
                    || this.hovered != null
                    || this.priv_si(var1, var3) != null
            );
    }

    private HudEditorScreen() {
        super(Text.literal("HUD Editor"));
        HudLayout.setEditing(true);
    }

    public void detach() {
        if (!this.flag5) {
            this.flag5 = true;
            this.flag = false;
            if (this.hovered != null) {
                Decorations.save();
            }

            this.hovered = null;
            Decorations.hover(null);
            this.hudElement6 = null;
            this.hudElement8 = null;
            if (this.hudElement4 != null) {
                this.hudElement4.pieceLayout().clearLift();
            }

            this.hudElement4 = null;
            this.text2 = null;
            this.text = null;
            this.hudElement5 = null;
            this.hudElement = null;
            this.hudElement3 = null;
            this.flag2 = false;
            HudLayout.endDrag();
            HudLayout.setResizing(null);
            HudLayout.setEditing(false);
            ConfigStorage.markDirty();
            ConfigStorage.save();
            if (Client.get() != null && Client.get().configManager() != null) {
                Client.get().configManager().autoSave();
            }
        }
    }

    public void render(DrawContext var1, int var2, int var3, float var4) {
        float f = this.priv_ng();
        if (!this.flag5) {
            HudLayout.render(var1, var4, true, false);
            this.hudElement2 = this.hudElement == null && this.hudElement3 == null ? this.priv_ri((double)var2, (double)var3) : null;
            Decorations.hover(this.hovered != null ? this.hovered : (this.hudElement2 == null && !this.flag ? this.priv_si((double)var2, (double)var3) : null));
            var1.createNewRootLayer();
            this.priv_yg(var1, f);
            this.priv_pi(var1, f);
            this.priv_aag(var1);
            this.priv_kh(var1, var2, var3, f);
            this.priv_hh(var1, var2, var3, f);
            boolean flagx = this.hudElement6 != null;
            this.floatValue30 = priv_pg(this.floatValue30, flagx ? 1.0F : 0.0F, f, flagx ? 0.34F : (this.hudElement8 != null ? 0.11F : 0.17F));
            this.floatValue31 = flagx ? priv_wg(this.floatValue30) : priv_qh(this.floatValue30);
            if (flagx) {
                this.priv_gh(f);
                this.priv_ti(f);
            }

            boolean flag1 = this.floatValue31 > 0.001F && this.hudElement7 != null || this.flag || this.floatValue41 > 0.001F;
            if (flag1) {
                this.priv_dh();
            }

            if (this.floatValue31 > 0.001F && this.hudElement7 != null) {
                this.priv_yh(var1, var2, var3, f);
            } else if (!flagx) {
                this.hudElement7 = null;
                this.hudModeSetting = null;
                this.hudModeSetting2 = null;
                this.floatValue33 = 0.0F;
                if (this.hudElement8 != null) {
                    HudElement hudelement = this.hudElement8;
                    this.hudElement8 = null;
                    this.priv_bi(hudelement);
                }
            }

            this.floatValue41 = priv_pg(this.floatValue41, this.flag ? 1.0F : 0.0F, f, this.flag ? 0.36F : 0.17F);
            this.floatValue39 = this.flag ? priv_wg(this.floatValue41) : priv_qh(this.floatValue41);
            this.floatValue40 = this.flag ? priv_mg(this.floatValue41) : this.floatValue39;
            if (this.floatValue39 > 0.001F) {
                var1.createNewRootLayer();
                this.priv_ii(var1, var2, var3, f, this.floatValue39);
            }
        }
    }

    public static void detachChat() {
        if (chat != null) {
            chat.detach();
            chat = null;
        }
    }

    private static String priv_wh(HudModeSetting var0, Enum var1) {
        return var0.getName(var1);
    }

    private static boolean priv_xh(HudSetting<?> var0) {
        return var0.visible()
            && (var0 instanceof HudBooleanSetting || var0 instanceof HudModeSetting || var0 instanceof HudNumberSetting || var0 instanceof HudTextSetting);
    }

    private static void priv_zh(DrawContext var0, float var1, float var2, float var3, float var4, float var5) {
        var0.getMatrices().pushMatrix();
        var0.getMatrices().translate(var1 + var4, var2 + var5);
        var0.getMatrices().scale(var3, var3);
        var0.getMatrices().translate(-var1, -var2);
    }

    private void priv_pi(DrawContext var1, float var2) {
        boolean flagx = this.hudElement != null;
        if (!Float.isNaN(this.floatValue13)) {
            this.floatValue17 = this.floatValue15 < 0.05F
                ? this.floatValue13
                : this.floatValue17 + (this.floatValue13 - this.floatValue17) * Math.min(1.0F, var2 * 30.0F);
        }

        if (!Float.isNaN(this.floatValue14)) {
            this.floatValue18 = this.floatValue16 < 0.05F
                ? this.floatValue14
                : this.floatValue18 + (this.floatValue14 - this.floatValue18) * Math.min(1.0F, var2 * 30.0F);
        }

        this.floatValue15 = priv_fg(this.floatValue15, flagx && !Float.isNaN(this.floatValue13) ? 1.0F : 0.0F, var2, 18.0F);
        this.floatValue16 = priv_fg(this.floatValue16, flagx && !Float.isNaN(this.floatValue14) ? 1.0F : 0.0F, var2, 18.0F);
        int i = PieceStyle.A();
        if (this.floatValue15 > 0.01F) {
            HudDraw.fill(var1, this.floatValue17 - 0.5F, 0.0F, 1.0F, (float)this.height, Corners.round(0.5F), i, i, i, i, 0.7F * this.floatValue15);
        }

        if (this.floatValue16 > 0.01F) {
            HudDraw.fill(var1, 0.0F, this.floatValue18 - 0.5F, (float)this.width, 1.0F, Corners.round(0.5F), i, i, i, i, 0.7F * this.floatValue16);
        }
    }

    private WatermarkModule priv_th(double var1, double var3) {
        return this.hudElement != null
                && priv_qi(var1, var3, false, this.hudElement) instanceof WatermarkModule watermarkmodule
                && watermarkmodule.canDock(this.hudElement)
            ? watermarkmodule
            : null;
    }

    private static String priv_ci(HudContext var0, String var1, float var2) {
        if (PieceStyle.measureText(var0, var1, 12.0F, false) <= var2) {
            return var1;
        } else {
            String s = var1;

            while (s.length() > 1 && PieceStyle.measureText(var0, "..." + s, 12.0F, false) > var2) {
                s = s.substring(1);
            }

            return "..." + s;
        }
    }

    private boolean priv_ch() {
        long i = this.client.getWindow().getHandle();
        return GLFW.glfwGetKey(i, 340) == 1 || GLFW.glfwGetKey(i, 344) == 1;
    }

    private List<float[]> priv_li(HudElement var1) {
        ArrayList arraylist = new ArrayList();
        WatermarkModule watermarkmodule = priv_ah();
        if (watermarkmodule != null && watermarkmodule != var1 && priv_di(watermarkmodule) && watermarkmodule.canDock(var1)) {
            arraylist.add(watermarkmodule.bounds());
        }

        for (HudElement hudelement : HudLayout.elements()) {
            if (hudelement != var1
                && priv_di(hudelement)
                && HudLayout.underWatermark(hudelement, hudelement.bounds()[2], hudelement.bounds()[3], (float)this.width) != null) {
                arraylist.add(hudelement.bounds());
            }
        }

        return arraylist;
    }

    private static float priv_uh(List<HudEditorScreen.Data_cd> var0) {
        if (var0.isEmpty()) {
            return 8.0F;
        } else {
            HudEditorScreen.Data_cd hudeditorscreen$data_cd = var0.getLast();
            return hudeditorscreen$data_cd.y() + 20.0F * hudeditorscreen$data_cd.reveal() + 4.0F;
        }
    }

    private static boolean priv_bbg(float[] var0, double var1, double var3, float var5) {
        return var1 < (double)(var0[0] - var5)
            || var1 > (double)(var0[0] + var0[2] + var5)
            || var3 < (double)(var0[1] - var5)
            || var3 > (double)(var0[1] + var0[3] + var5);
    }

    private void priv_hh(DrawContext var1, int var2, int var3, float var4) {
        WatermarkModule watermarkmodule = this.priv_th((double)var2, (double)var3);
        boolean flagx = watermarkmodule != null && this.priv_ch();
        if (this.hudElement != null) {
            HudLayout.setDockPull(this.hudElement, flagx ? watermarkmodule : null);
        }

        float f = watermarkmodule == null ? 0.0F : (flagx ? 1.0F : 0.45F);
        this.floatValue19 = priv_fg(this.floatValue19, f, var4, 14.0F);
        WatermarkModule watermarkmodule1 = priv_ah();
        if (!(this.floatValue19 <= 0.01F) && watermarkmodule1 != null) {
            float[] afloat = watermarkmodule1.bounds();
            float f1 = 0.5F + 0.5F * (float)Math.sin((double)System.nanoTime() / 1.0E9 * 5.0);
            float f2 = 2.0F + 3.0F * this.floatValue19 + 1.2F * f1 * this.floatValue19 * this.floatValue19;
            int i = PieceStyle.A();
            Corners corners = Corners.round(8.0F + f2);
            HudDraw.fill(
                var1,
                afloat[0] - f2,
                afloat[1] - f2,
                afloat[2] + f2 * 2.0F,
                afloat[3] + f2 * 2.0F,
                corners,
                HudColors.withAlpha(i, 34),
                HudColors.withAlpha(i, 34),
                HudColors.withAlpha(i, 34),
                HudColors.withAlpha(i, 34),
                this.floatValue19
            );
            HudDraw.border(var1, afloat[0] - f2, afloat[1] - f2, afloat[2] + f2 * 2.0F, afloat[3] + f2 * 2.0F, corners, 1.5F, i, this.floatValue19);
            if (watermarkmodule != null && !flagx) {
                HudContext hudcontext = HudLayout.context();
                PieceStyle.txt(var1, hudcontext, "Hold Shift to dock", afloat[0] + afloat[2] / 2.0F, afloat[1] + afloat[3] + f2 + 8.0F, 10.0F, i, true, 2);
            }
        }
    }

    public static HudEditorScreen chat() {
        return chat;
    }

    private float priv_ng() {
        long i = System.nanoTime();
        float f = Math.clamp((float)(i - this.longValue2) / 1.0E9F, 0.0F, 0.5F);
        this.longValue2 = i;
        return f;
    }

    private void priv_yg(DrawContext var1, float var2) {
        boolean flagx = this.hudElement != null;
        this.floatValue43 = priv_fg(this.floatValue43, flagx ? 1.0F : 0.0F, var2, 14.0F);
        this.floatValue44 = priv_fg(this.floatValue44, flagx && this.flag3 ? 1.0F : 0.0F, var2, 18.0F);
        this.floatValue45 = priv_fg(this.floatValue45, flagx && this.flag4 ? 1.0F : 0.0F, var2, 18.0F);
        if (!(this.floatValue43 <= 0.01F)) {
            float f = (float)this.width / 2.0F;
            float f1 = (float)this.height / 2.0F;
            float f2 = (float)this.height * (0.18F + 0.82F * this.floatValue44);
            float f3 = (float)this.width * (0.18F + 0.82F * this.floatValue45);
            int i = HudColors.lerp(872415231, PieceStyle.A(), this.floatValue44);
            int j = HudColors.lerp(872415231, PieceStyle.A(), this.floatValue45);
            float f4 = 1.0F + 0.5F * this.floatValue44;
            float f5 = 1.0F + 0.5F * this.floatValue45;
            HudDraw.fill(var1, f - f4 / 2.0F, f1 - f2 / 2.0F, f4, f2, Corners.round(f4 / 2.0F), i, i, i, i, this.floatValue43);
            HudDraw.fill(var1, f - f3 / 2.0F, f1 - f5 / 2.0F, f3, f5, Corners.round(f5 / 2.0F), j, j, j, j, this.floatValue43);
        }
    }

    private HudElement priv_ri(double var1, double var3) {
        return !this.priv_ei(var1, var3) && !this.priv_fh(var1, var3) ? priv_qi(var1, var3, true, null) : null;
    }

    private static boolean priv_di(HudElement var0) {
        float[] afloat = var0.bounds();
        return var0.isEnabled() && afloat[2] > 0.0F && afloat[3] > 0.0F;
    }

    private static float priv_fg(float var0, float var1, float var2, float var3) {
        return var0 + (var1 - var0) * (1.0F - (float)Math.exp((double)(-var3 * var2)));
    }

    private static float priv_lg(float var0) {
        return (float)Easings.IOS.ease((double)Math.clamp(var0, 0.0F, 1.0F));
    }

    private void priv_jh(HudElement var1) {
        PieceLayout.NearestRow piecelayout$nearestrow = this.nearestRow;
        if (this.hudElement4 != null) {
            this.hudElement4.pieceLayout().clearLift();
            this.hudElement4.kick(-10.0);
        }

        this.hudElement4 = null;
        this.text2 = null;
        this.text = null;
        this.nearestRow = null;
        this.hudElement5 = null;
        float[] afloat = var1.bounds();
        afloat[0] = piecelayout$nearestrow.x();
        afloat[1] = piecelayout$nearestrow.y();
        afloat[2] = piecelayout$nearestrow.w();
        afloat[3] = piecelayout$nearestrow.h();
        HudLayout.placeAt(
            var1,
            piecelayout$nearestrow.x(),
            piecelayout$nearestrow.y(),
            piecelayout$nearestrow.w(),
            piecelayout$nearestrow.h(),
            (float)this.width,
            (float)this.height
        );
        var1.snapPosition(piecelayout$nearestrow.x(), piecelayout$nearestrow.y());
        this.floatValue7 = piecelayout$nearestrow.w() / 2.0F;
        this.floatValue8 = piecelayout$nearestrow.h() / 2.0F;
        this.hudElement = var1;
        var1.kick(14.0);
        UiSounds.play(UiSounds.Mode_b.TOGGLE_ON);
    }

    private static float priv_pg(float var0, float var1, float var2, float var3) {
        float f = var2 / Math.max(var3, 0.01F);
        return var1 > var0 ? Math.min(var1, var0 + f) : Math.max(var1, var0 - f);
    }

    private static float priv_wg(float var0) {
        return (float)Easings.IOS.ease((double)Math.clamp(var0, 0.0F, 1.0F));
    }

    private static float priv_mg(float var0) {
        return (float)Easings.IOS_SPRING.ease((double)Math.clamp(var0, 0.0F, 1.0F));
    }

    private void priv_kh(DrawContext var1, int var2, int var3, float var4) {
        var1.createNewRootLayer();

        for (HudElement hudelement : HudLayout.elements()) {
            float[] afloat = this.map5.computeIfAbsent(hudelement, var0 -> new float[2]);
            boolean flagx = hudelement == this.hudElement2 || hudelement == this.hudElement || hudelement == this.hudElement3;
            boolean flag1 = hudelement == this.hudElement3 || hudelement == this.hudElement2 && priv_ki(hudelement, (double)var2, (double)var3);
            afloat[0] = priv_fg(afloat[0], flagx ? 1.0F : 0.0F, var4, 11.0F);
            afloat[1] = priv_fg(afloat[1], flag1 ? 1.0F : 0.0F, var4, 12.0F);
            float f = Math.clamp(hudelement.presence.getFloat(), 0.0F, 1.0F) * afloat[0];
            if (!(f <= 0.001F) && priv_di(hudelement)) {
                float[] afloat1 = hudelement.bounds();
                float f1 = afloat1[0] + afloat1[2];
                float f2 = afloat1[1] + afloat1[3];
                float f3 = 8.0F;
                float f4 = 2.0F;
                float f5 = 1.0F;
                int i = HudColors.lerp(HudColors.lerp(1946157055, -637534209, afloat[0]), PieceStyle.A(), afloat[1]);
                HudDraw.fill(var1, f1 + f5 - f3, f2 + f5 - f4, f3, f4, Corners.round(1.0F), i, i, i, i, f);
                HudDraw.fill(var1, f1 + f5 - f4, f2 + f5 - f3, f4, f3, Corners.round(1.0F), i, i, i, i, f);
                boolean flag2x = hudelement == this.hudElement || hudelement == this.hudElement2 && Unnamed_Da.onGrip((double)var2, (double)var3, afloat1);
                float f6 = priv_fg(this.map.computeIfAbsent(hudelement, var0 -> new float[1])[0], flag2x ? 1.0F : 0.0F, var4, 12.0F);
                this.map.get(hudelement)[0] = f6;
                int j = HudColors.lerp(HudColors.lerp(1509949439, -637534209, afloat[0]), PieceStyle.A(), f6);
                float f7 = 1.6F + f6 * 0.5F;
                float f8 = Unnamed_Da.gripY(afloat1) + (6.0F - f7) / 2.0F;
                float f9 = f * Math.max(afloat[0], f6);

                for (int k = 0; k < 3; k++) {
                    for (int l = 0; l < 2; l++) {
                        HudDraw.fill(var1, afloat1[0] + 2.0F + (float)k * 4.0F, f8 + (float)l * 4.0F, f7, f7, Corners.round(f7 / 2.0F), j, j, j, j, f9);
                    }
                }
            }
        }
    }

    private static boolean priv_ki(HudElement var0, double var1, double var3) {
        float[] afloat = var0.bounds();
        float f = afloat[0] + afloat[2];
        float f1 = afloat[1] + afloat[3];
        return var1 >= (double)(f - 6.0F) && var1 <= (double)(f + 6.0F) && var3 >= (double)(f1 - 6.0F) && var3 <= (double)(f1 + 6.0F);
    }

    private static float priv_qh(float var0) {
        float f = Math.clamp(var0, 0.0F, 1.0F);
        return 1.0F - (1.0F - f) * (1.0F - f) * (1.0F - f);
    }

    private void priv_ti(float var1) {
        float f = this.priv_oh(this.hudElement6);
        float f1 = Math.clamp(this.floatValue22, 6.0F, Math.max(6.0F, (float)this.height - f - 6.0F));
        this.floatValue21 = priv_fg(this.floatValue21, f1, var1, 18.0F);
    }

    private static WatermarkModule priv_ah() {
        for (HudElement hudelement : HudLayout.elements()) {
            if (hudelement instanceof WatermarkModule) {
                return (WatermarkModule)hudelement;
            }
        }

        return null;
    }

    private Decorations.Hovered priv_si(double var1, double var3) {
        return Decorations.at(priv_zi((double)this.width), priv_zi((double)this.height), priv_zi(var1), priv_zi(var3));
    }

    private void priv_dh() {
        GameRendererAccessor mbo = (GameRendererAccessor)this.client.gameRenderer;
        mbo.zelesta$guiRenderer().render(mbo.zelesta$fogRenderer().getFogBuffer(FogType.NONE));
    }

    private static HudBooleanSetting priv_bh(String var0) {
        WatermarkModule watermarkmodule = priv_ah();
        return watermarkmodule == null ? null : watermarkmodule.dockToggle(var0);
    }

    private static HudElement priv_qi(double var0, double var2, boolean var4, HudElement var5) {
        for (HudElement hudelement : HudLayout.elements().reversed()) {
            if (hudelement != var5 && priv_di(hudelement) && Unnamed_Da.inside(var0, var2, hudelement.bounds())) {
                return hudelement;
            }
        }

        if (var4) {
            for (HudElement hudelement1 : HudLayout.elements().reversed()) {
                if (hudelement1 != var5 && priv_di(hudelement1) && (priv_ki(hudelement1, var0, var2) || Unnamed_Da.onGrip(var0, var2, hudelement1.bounds()))) {
                    return hudelement1;
                }
            }
        }

        return null;
    }

    private void priv_gh(float var1) {
        if (this.hudModeSetting2 != this.hudModeSetting) {
            this.floatValue32 = priv_pg(this.floatValue32, 0.0F, var1, 0.14F);
            if (this.floatValue32 <= 0.0F) {
                this.hudModeSetting2 = this.hudModeSetting;
            }
        } else if (this.hudModeSetting2 != null) {
            this.floatValue32 = priv_pg(this.floatValue32, 1.0F, var1, 0.24F);
        }

        this.floatValue33 = priv_wg(this.floatValue32);
    }

    private void priv_aag(DrawContext var1) {
        if (this.hudElement != null || this.hudElement3 != null) {
            for (HudElement hudelement : HudLayout.elements()) {
                float[] afloat = priv_di(hudelement) ? HudLayout.displacedFrom(hudelement) : null;
                if (afloat != null) {
                    HudDraw.border(var1, afloat[0], afloat[1], afloat[2], afloat[3], Corners.round(8.0F * hudelement.scaleFactor()), 1.0F, -1, 0.22F);
                }
            }
        }
    }

    private void priv_yh(DrawContext var1, int var2, int var3, float var4) {
        HudContext hudcontext = HudLayout.context();
        List list = this.priv_ih();
        float f = this.floatValue20;
        float f1 = this.floatValue21;
        float f2 = this.floatValue25;
        float f3 = priv_uh(list);
        float f4 = this.floatValue31;
        boolean flagx = this.hudElement6 != null;
        float f5 = flagx ? priv_mg(this.floatValue30) : f4;
        float f6 = flagx ? 0.9F + 0.1F * f5 : 0.95F + 0.05F * f4;
        float f7 = (1.0F - f5) * 8.0F;
        float f8 = hudcontext.getAlpha;
        hudcontext.getAlpha = f4;
        priv_zh(var1, f + this.floatValue26, f1 + this.floatValue27, f6, this.floatValue28 * f7, this.floatValue29 * f7);
        float f9 = f2 - 20.0F - 2.0F;
        float f10 = f + f2 - 20.0F;
        float f11 = f1 + 20.0F + 2.0F;
        priv_rh(var1, f10, f1, 20.0F, 20.0F, f4);
        priv_rh(var1, f, f1, f9, 20.0F, f4);
        priv_rh(var1, f, f11, f2, f3, f4);
        PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
        piecestyle$cell.x = f;
        piecestyle$cell.y = f1;
        piecestyle$cell.w = f9;
        piecestyle$cell.h = 20.0F;
        piecestyle$cell.text = priv_sh(hudcontext, this.hudElement7.name(), 13.0F, true, f9 - 14.0F);
        piecestyle$cell.fontSize = 13.0F;
        piecestyle$cell.bold = true;
        piecestyle$cell.fill = PieceStyle.editorFill();
        piecestyle$cell.padL = 8.0F;
        PieceStyle.editorPanel(var1, hudcontext, f, f1, f9, 20.0F, 8.0F, f4);
        PieceStyle.el(var1, hudcontext, piecestyle$cell);
        PieceStyle.Cell piecestyle$cell1 = new PieceStyle.Cell();
        piecestyle$cell1.x = f10;
        piecestyle$cell1.y = f1;
        piecestyle$cell1.w = 20.0F;
        piecestyle$cell1.h = 20.0F;
        piecestyle$cell1.align = 2;
        piecestyle$cell1.fill = PieceStyle.editorFill();
        piecestyle$cell1.pad = 0.0F;
        piecestyle$cell1.icon = PieceStyle.Icon.lucide(this.hudElement7.icon(), 12.0F, PieceStyle.A());
        piecestyle$cell1.iw = 12.0F;
        PieceStyle.editorPanel(var1, hudcontext, f10, f1, 20.0F, 20.0F, 8.0F, f4);
        PieceStyle.el(var1, hudcontext, piecestyle$cell1);
        PieceStyle.editorPanel(var1, hudcontext, f, f11, f2, f3, 8.0F, f4);
        PieceStyle.rr(var1, f, f11, f2, f3, 8.0F, PieceStyle.editorFill(), f4);
        float f12 = f + f2 - 10.0F;

        for (int i = 0; i < list.size(); i++) {
            HudEditorScreen.Data_cd hudeditorscreen$data_cd = (HudEditorScreen.Data_cd)list.get(i);
            HudSetting hudsetting = hudeditorscreen$data_cd.setting();
            Enum oenum = hudeditorscreen$data_cd.option();
            float f13 = priv_wg(this.floatValue30 * 1.6F - (float)Math.min(i, 12) * 0.05F);
            float f14 = f11 + hudeditorscreen$data_cd.y() + (1.0F - f13) * 5.0F;
            float f15 = f4 * f13 * hudeditorscreen$data_cd.reveal() * hudeditorscreen$data_cd.reveal();
            if (!(f15 <= 0.004F)) {
                hudcontext.getAlpha = f15;
                float f16 = f14 + 10.0F;
                boolean flag1 = flagx
                    && hudeditorscreen$data_cd.reveal() > 0.9F
                    && (float)var2 >= f + 3.0F
                    && (float)var2 <= f + f2 - 3.0F
                    && (float)var3 >= f14
                    && (float)var3 <= f14 + 20.0F;
                String s = this.hudElement7.id() + ":" + hudsetting.id() + (oenum == null ? "" : ":" + oenum.name());
                float f17 = priv_fg(this.map2.getOrDefault(s, 0.0F), flag1 ? 1.0F : 0.0F, var4, 14.0F);
                this.map2.put(s, f17);
                if (oenum != null && hudsetting instanceof HudModeSetting) {
                    HudModeSetting hudmodesetting1 = (HudModeSetting)hudsetting;
                    boolean flag2x = hudmodesetting1.get() == oenum;
                    PieceStyle.Cell piecestyle$cell3 = new PieceStyle.Cell();
                    piecestyle$cell3.x = f + 3.0F;
                    piecestyle$cell3.y = f14;
                    piecestyle$cell3.w = f2 - 6.0F;
                    piecestyle$cell3.h = 20.0F;
                    piecestyle$cell3.r = 5.0F;
                    piecestyle$cell3.text = priv_sh(hudcontext, priv_wh(hudmodesetting1, oenum), 12.0F, false, f2 - 40.0F);
                    piecestyle$cell3.color = flag2x ? PieceStyle.A() : HudColors.lerp(PieceStyle.offColor(), PieceStyle.txtColor(), f17);
                    piecestyle$cell3.fontSize = 12.0F;
                    piecestyle$cell3.padL = 18.0F + f17;
                    piecestyle$cell3.fill = HudColors.fade(352321535, Math.max(f17, 0.35F));
                    PieceStyle.el(var1, hudcontext, piecestyle$cell3);
                    if (flag2x) {
                        PieceStyle.rr(var1, f + 10.0F, f16 - 1.75F, 3.5F, 3.5F, 1.75F, PieceStyle.A(), f15);
                    }
                } else {
                    float f18 = priv_mh(hudcontext, hudsetting);
                    float f19 = hudsetting instanceof HudTextSetting ? f2 - 33.0F - 40.0F : f2 - 33.0F - f18;
                    String s1 = priv_sh(hudcontext, hudsetting.name(), 12.0F, false, f19);
                    PieceStyle.Cell piecestyle$cell2 = new PieceStyle.Cell();
                    piecestyle$cell2.x = f + 3.0F;
                    piecestyle$cell2.y = f14;
                    piecestyle$cell2.w = f2 - 6.0F;
                    piecestyle$cell2.h = 20.0F;
                    piecestyle$cell2.r = 5.0F;
                    piecestyle$cell2.text = s1;
                    piecestyle$cell2.color = PieceStyle.txtColor();
                    piecestyle$cell2.fontSize = 12.0F;
                    piecestyle$cell2.padL = 8.0F + f17;
                    if (f17 > 0.01F) {
                        piecestyle$cell2.fill = HudColors.fade(352321535, f17);
                    }

                    PieceStyle.el(var1, hudcontext, piecestyle$cell2);
                    if (hudsetting instanceof HudBooleanSetting hudbooleansetting) {
                        float f20 = 9.0F;
                        float f21 = f12 - 16.0F;
                        float f22 = f16 - f20 / 2.0F;
                        float f23 = priv_pg(
                            this.map3.getOrDefault(s, hudbooleansetting.isOn() ? 1.0F : 0.0F), hudbooleansetting.isOn() ? 1.0F : 0.0F, var4, 0.26F
                        );
                        this.map3.put(s, f23);
                        float f24 = priv_lg(f23);
                        PieceStyle.rr(var1, f21, f22, 16.0F, f20, f20 / 2.0F, -14012868, f15);
                        PieceStyle.rr(var1, f21, f22, 16.0F, f20, f20 / 2.0F, PieceStyle.A(), f15 * Math.clamp(f24, 0.0F, 1.0F));
                        float f25 = 3.0F;
                        float f26 = (float)Math.sin((double)f23 * Math.PI) * 1.8F;
                        float f27 = f21 + 1.2F + (16.0F - f25 * 2.0F - 2.4F) * f24 - f26 * (hudbooleansetting.isOn() ? 0.3F : 0.7F);
                        PieceStyle.rr(var1, f27, f16 - f25, f25 * 2.0F + f26, f25 * 2.0F, f25, PieceStyle.knobColor(f24), f15);
                    } else if (hudsetting instanceof HudModeSetting hudmodesetting) {
                        boolean flag3x = hudmodesetting == this.hudModeSetting;
                        PieceStyle.txt(var1, hudcontext, priv_ph(hudmodesetting), f12 - 12.0F, f16, 12.0F, PieceStyle.A(), false, 1);
                        hudcontext.icon(
                            flag3x ? '\ue070' : '\ue06d',
                            f12 - 4.5F,
                            f16,
                            9.0F,
                            HudColors.lerp(PieceStyle.offColor(), PieceStyle.txtColor(), Math.max(f17, flag3x ? 1.0F : 0.0F))
                        );
                    } else if (hudsetting instanceof HudNumberSetting hudnumbersetting) {
                        float f28 = f12 - 52.0F;
                        float f29 = f16 - 1.0F;
                        float f30 = 52.0F * (float)hudnumbersetting.normalized();
                        PieceStyle.rr(var1, f28, f29, 52.0F, 2.0F, 1.0F, -14012868, f15);
                        PieceStyle.rr(var1, f28, f29, f30, 2.0F, 1.0F, PieceStyle.A(), f15);
                        float f31 = 3.0F + (hudnumbersetting == this.hudNumberSetting ? 0.6F : f17 * 0.4F);
                        PieceStyle.rr(var1, f28 + f30 - f31, f16 - f31, f31 * 2.0F, f31 * 2.0F, f31, -1, f15);
                        PieceStyle.txt(var1, hudcontext, hudnumbersetting.format(), f28 - 7.0F, f16, 12.0F, PieceStyle.A(), false, 1);
                    } else if (hudsetting instanceof HudTextSetting) {
                        HudTextSetting hudtextsetting = (HudTextSetting)hudsetting;
                        boolean flag4x = hudtextsetting == this.hudTextSetting;
                        String s2 = flag4x ? this.textInput.text() + (System.currentTimeMillis() / 500L % 2L == 0L ? "|" : " ") : hudtextsetting.get();
                        boolean flag5x = s2.isEmpty();
                        if (flag5x) {
                            s2 = "Click, Ctrl+V";
                        }

                        float f32 = f2 - 33.0F - PieceStyle.measureText(hudcontext, s1, 12.0F, false);
                        int j = flag4x ? PieceStyle.A() : (flag5x ? PieceStyle.offColor() : PieceStyle.txtColor());
                        PieceStyle.txt(var1, hudcontext, priv_ci(hudcontext, s2, f32), f12, f16, 12.0F, j, false, 1);
                    }
                }
            }
        }

        var1.getMatrices().popMatrix();
        hudcontext.getAlpha = f8;
    }

    private void priv_bi(HudElement var1) {
        this.hudElement6 = var1;
        this.hudElement7 = var1;
        this.hudElement8 = null;
        this.hudModeSetting = null;
        this.hudModeSetting2 = null;
        this.floatValue32 = 0.0F;
        this.floatValue33 = 0.0F;
        this.hudTextSetting = null;
        this.floatValue25 = this.priv_nh(var1);
        float f = this.floatValue25;
        float f1 = this.priv_oh(var1);
        float f2 = this.floatValue23;
        float f3 = this.floatValue24;
        boolean flagx = f2 + f > (float)this.width - 6.0F;
        boolean flag1 = f3 + f1 > (float)this.height - 6.0F;
        float f4 = flagx ? f2 - f : f2;
        float f5 = flag1 ? f3 - f1 : f3;
        this.floatValue28 = 0.0F;
        this.floatValue29 = flag1 ? 1.0F : -1.0F;
        this.floatValue20 = Math.clamp(f4, 6.0F, Math.max(6.0F, (float)this.width - f - 6.0F));
        this.floatValue22 = f5;
        this.floatValue21 = Math.clamp(f5, 6.0F, Math.max(6.0F, (float)this.height - f1 - 6.0F));
        this.floatValue26 = Math.clamp(f2 - this.floatValue20, 0.0F, f);
        this.floatValue27 = Math.clamp(f3 - this.floatValue21, 0.0F, f1);
        UiSounds.play(UiSounds.Mode_b.OPEN);
    }

    private void priv_ii(DrawContext var1, int var2, int var3, float var4, float var5) {
        HudContext hudcontext = HudLayout.context();
        float f = this.floatValue;
        float f1 = this.floatValue2;
        float f2 = 22.0F + (float)TEXTS.length * 20.0F + 8.0F;
        float f3 = var5;
        float f4 = this.flag ? 0.9F + 0.1F * this.floatValue40 : 0.95F + 0.05F * var5;
        float f5 = hudcontext.getAlpha;
        hudcontext.getAlpha = var5;
        priv_zh(var1, f + this.floatValue37, f1 + this.floatValue38, f4, 0.0F, 0.0F);
        float f6 = (float)TEXTS.length * 20.0F + 8.0F;
        float f7 = f1 + 20.0F + 2.0F;
        priv_rh(var1, f + this.floatValue34 - 20.0F, f1, 20.0F, 20.0F, var5);
        priv_rh(var1, f, f1, this.floatValue34 - 20.0F - 2.0F, 20.0F, var5);
        priv_rh(var1, f, f7, this.floatValue34, f6, var5);
        PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
        piecestyle$cell.x = f + this.floatValue34 - 20.0F;
        piecestyle$cell.y = f1;
        piecestyle$cell.w = 20.0F;
        piecestyle$cell.h = 20.0F;
        piecestyle$cell.align = 2;
        piecestyle$cell.fill = PieceStyle.editorFill();
        piecestyle$cell.pad = 0.0F;
        piecestyle$cell.icon = PieceStyle.Icon.lucide(57793, 12.0F, PieceStyle.A());
        piecestyle$cell.iw = 12.0F;
        PieceStyle.editorPanel(var1, hudcontext, piecestyle$cell.x, f1, 20.0F, 20.0F, 8.0F, var5);
        PieceStyle.el(var1, hudcontext, piecestyle$cell);
        PieceStyle.Cell piecestyle$cell1 = new PieceStyle.Cell();
        piecestyle$cell1.x = f;
        piecestyle$cell1.y = f1;
        piecestyle$cell1.w = this.floatValue34 - 20.0F - 2.0F;
        piecestyle$cell1.h = 20.0F;
        piecestyle$cell1.text = "HUD Elements";
        piecestyle$cell1.fontSize = 13.0F;
        piecestyle$cell1.bold = true;
        piecestyle$cell1.fill = PieceStyle.editorFill();
        piecestyle$cell1.padL = 8.0F;
        PieceStyle.editorPanel(var1, hudcontext, piecestyle$cell1.x, f1, piecestyle$cell1.w, 20.0F, 8.0F, var5);
        PieceStyle.el(var1, hudcontext, piecestyle$cell1);
        PieceStyle.editorPanel(var1, hudcontext, f, f7, this.floatValue34, f6, 8.0F, var5);
        PieceStyle.rr(var1, f, f7, this.floatValue34, f6, 8.0F, PieceStyle.editorFill(), var5);

        for (int i = 0; i < TEXTS.length; i++) {
            String s = TEXTS[i][0];
            String s1 = TEXTS[i][1];
            HudModule hudmodule = HudModules.byId(s1);
            HudBooleanSetting hudbooleansetting = priv_bh(s1);
            boolean flagx = hudmodule != null && hudmodule.isEnabled() || hudbooleansetting != null && hudbooleansetting.isOn();
            float f8 = flagx ? 1.0F : 0.0F;
            float f9 = priv_pg(this.map3.getOrDefault(s1, f8), f8, var4, 0.24F);
            this.map3.put(s1, f9);
            float f10 = priv_lg(f9);
            float f11 = priv_wg(this.floatValue41 * 1.6F - (float)Math.min(i, 13) * 0.045F);
            float f12 = f3 * f11;
            float f13 = f7 + 4.0F + (float)i * 20.0F + (1.0F - f11) * 6.0F;
            hudcontext.getAlpha = f12;
            boolean flag1 = this.flag
                && (float)var2 >= this.floatValue + 3.0F
                && (float)var2 <= this.floatValue + this.floatValue34 - 3.0F
                && (float)var3 >= f13
                && (float)var3 <= f13 + 20.0F;
            float f14 = priv_fg(this.map4.getOrDefault(s1, 0.0F), flag1 ? 1.0F : 0.0F, var4, 12.0F);
            this.map4.put(s1, f14);
            PieceStyle.Cell piecestyle$cell2 = new PieceStyle.Cell();
            piecestyle$cell2.x = f + 3.0F;
            piecestyle$cell2.y = f13;
            piecestyle$cell2.w = this.floatValue34 - 6.0F;
            piecestyle$cell2.h = 20.0F;
            piecestyle$cell2.r = 5.0F;
            piecestyle$cell2.text = s;
            piecestyle$cell2.color = HudColors.lerp(PieceStyle.offColor(), PieceStyle.txtColor(), f10);
            piecestyle$cell2.fontSize = 12.0F;
            piecestyle$cell2.padL = 8.0F + f14;
            if (f14 > 0.01F) {
                piecestyle$cell2.fill = HudColors.fade(352321535, f14);
            }

            PieceStyle.el(var1, hudcontext, piecestyle$cell2);
            float f15 = 16.0F;
            float f16 = 9.0F;
            float f17 = f + this.floatValue34 - 6.0F - f15 - 4.0F;
            float f18 = f13 + (20.0F - f16) / 2.0F;
            PieceStyle.rr(var1, f17, f18, f15, f16, f16 / 2.0F, -14012868, f12);
            PieceStyle.rr(var1, f17, f18, f15, f16, f16 / 2.0F, PieceStyle.A(), f12 * Math.clamp(f10, 0.0F, 1.0F));
            if (f10 > 0.05F) {
                HudDraw.border(var1, f17 - 0.5F, f18 - 0.5F, f15 + 1.0F, f16 + 1.0F, Corners.round(f16 / 2.0F), 1.0F, PieceStyle.A(), 0.3F * f10 * f12);
            }

            float f19 = 3.0F;
            float f20 = f15 - f19 * 2.0F - 2.4F;
            float f21 = (float)Math.sin((double)f9 * Math.PI) * 1.8F;
            float f22 = f19 * 2.0F + f21;
            float f23 = f19 * 2.0F;
            float f24 = f17 + 1.2F + f20 * f10 - f21 * (f8 > 0.5F ? 0.3F : 0.7F);
            float f25 = f18 + (f16 - f23) / 2.0F;
            PieceStyle.rr(var1, f24, f25, f22, f23, f19, PieceStyle.knobColor(f10), f12);
            hudcontext.getAlpha = f3;
        }

        var1.getMatrices().popMatrix();
        hudcontext.getAlpha = f5;
    }

    public static void attachChat(int var0, int var1) {
        if (chat == null) {
            if (Panic.isPanicActive()) {
                return;
            }

            chat = new HudEditorScreen();
        }

        chat.init(var0, var1);
    }

    private void priv_gi(float var1, float var2, float var3, float var4) {
        float f = 6.0F;

        for (HudElement hudelement : HudLayout.elements()) {
            if (this.priv_oi(hudelement)) {
                float[] afloat = hudelement.bounds();
                int i = SnapEdges.entrySide(this.floatValue5, this.floatValue6, var1, var2, afloat, 8.0F);
                if (i == 1 && afloat[0] - f - var1 >= 0.0F) {
                    this.floatValue5 = afloat[0] - f - var1;
                    this.floatValue13 = afloat[0] - f / 2.0F;
                    this.flag3 = false;
                } else if (i == 2 && afloat[0] + afloat[2] + f <= var3) {
                    this.floatValue5 = afloat[0] + afloat[2] + f;
                    this.floatValue13 = afloat[0] + afloat[2] + f / 2.0F;
                    this.flag3 = false;
                } else if (i == 3 && afloat[1] - f - var2 >= 0.0F) {
                    this.floatValue6 = afloat[1] - f - var2;
                    this.floatValue14 = afloat[1] - f / 2.0F;
                    this.flag4 = false;
                } else if (i == 4 && afloat[1] + afloat[3] + f <= var4) {
                    this.floatValue6 = afloat[1] + afloat[3] + f;
                    this.floatValue14 = afloat[1] + afloat[3] + f / 2.0F;
                    this.flag4 = false;
                }
            }
        }
    }

    private boolean priv_ei(double var1, double var3) {
        if (!this.flag) {
            return false;
        } else {
            float f = 22.0F + (float)TEXTS.length * 20.0F + 8.0F;
            return var1 >= (double)this.floatValue
                && var1 <= (double)(this.floatValue + this.floatValue34)
                && var3 >= (double)this.floatValue2
                && var3 <= (double)(this.floatValue2 + f);
        }
    }

    private boolean priv_oi(HudElement var1) {
        return var1 != this.hudElement && priv_di(var1) && HudLayout.displacedFrom(var1) == null;
    }

    private static float priv_xi() {
        HudContext hudcontext = HudLayout.context();
        float f = Math.max(126.0F, 38.0F + PieceStyle.measureText(hudcontext, "HUD Elements", 13.0F, true));

        for (String[] astring : TEXTS) {
            f = Math.max(f, 33.0F + PieceStyle.measureText(hudcontext, astring[0], 12.0F, false) + 16.0F);
        }

        return f;
    }

    private boolean priv_ji(KeyInput var1) {
        int i = var1.key();
        if (i != 257 && i != 335 && i != 256) {
            boolean flagx = switch (i) {
                case 86 -> var1.hasCtrlOrCmd() && this.textInput.insert(MinecraftClient.getInstance().keyboard.getClipboard());
                case 259 -> this.textInput.backspace(var1.hasCtrlOrCmd());
                default -> false;
            };
            if (flagx) {
                this.hudTextSetting.setter(this.textInput.text());
            }

            return true;
        } else {
            this.hudTextSetting = null;
            UiSounds.play(UiSounds.Mode_b.CLICK);
            return true;
        }
    }

    private boolean priv_ui(HudElement var1, double var2, double var4) {
        float[] afloat = var1.bounds();
        if (Unnamed_Da.inside(var2, var4, afloat) && !priv_ki(var1, var2, var4)) {
            if (var1 instanceof MusicModule && MusicModule.handleClick(var2, var4, 0)) {
                return true;
            }

            PieceLayout piecelayout = var1.pieceLayout();
            if (piecelayout != null) {
                PieceLayout.NearestRow piecelayout$nearestrow = piecelayout.pieceAt(var2, var4, true);
                if (piecelayout$nearestrow != null) {
                    String s = piecelayout$nearestrow.key();
                    boolean flag1;
                    if (s.startsWith("sep:row") && s.length() > 7) {
                        flag1 = piecelayout.toggleGap(Integer.parseInt(s.substring(7)));
                    } else {
                        switch (s) {
                            case "sep:header":
                                flag1 = piecelayout.toggleHeaderMerged();
                                break;
                            case "sep:block":
                                flag1 = piecelayout.toggleHeaderFused();
                                break;
                            case "sep:row":
                                flag1 = piecelayout.toggleRowMerged();
                                break;
                            case "sep:all":
                                flag1 = piecelayout.splitAll();
                                break;
                            case "sep:text":
                                flag1 = piecelayout.toggleTextSeparated();
                                break;
                            default:
                                flag1 = piecelayout.toggleMerged();
                        }
                    }

                    if (flag1) {
                        UiSounds.play(UiSounds.Mode_b.CLICK);
                        return true;
                    }
                }

                PieceLayout.NearestRow piecelayout$nearestrow1 = piecelayout.pieceAt(var2, var4, false);
                if (piecelayout$nearestrow1 != null && piecelayout.draggable(piecelayout$nearestrow1.key())) {
                    this.hudElement4 = var1;
                    this.text2 = piecelayout$nearestrow1.key();
                    this.nearestRow = piecelayout$nearestrow1;
                    PieceLayout.NearestRow piecelayout$nearestrow2 = piecelayout.reordersRows() ? piecelayout.rowAt(var2, var4) : null;
                    this.text = piecelayout$nearestrow2 == null ? null : piecelayout$nearestrow2.key();
                    this.floatValue11 = (float)var2;
                    this.floatValue12 = (float)var4;
                    this.booleanValue = null;
                }
            }
        } else if (priv_ki(var1, var2, var4)) {
            this.hudElement3 = var1;
            this.floatValues = (float[])afloat.clone();
            this.floatValue9 = (float)var2;
            this.floatValue10 = var1.scaleFactor();
            this.floatValue42 = this.floatValue10;
            HudLayout.setResizing(var1);
            UiSounds.play(UiSounds.Mode_b.CLICK);
            return true;
        }

        this.hudElement5 = var1;
        this.floatValue7 = (float)var2 - afloat[0];
        this.floatValue8 = (float)var4 - afloat[1];
        UiSounds.play(UiSounds.Mode_b.CLICK);
        return true;
    }

    private static String priv_ph(HudModeSetting var0) {
        return var0.getName((Enum)var0.get());
    }

    private static float priv_zi(double var0) {
        return (float)(var0 * (double)MinecraftClient.getInstance().getWindow().getScaleFactor() / 2.0);
    }

    private void priv_wi(Click var1) {
        HudElement hudelement = this.hudElement;
        boolean flagx = (var1.buttonInfo().modifiers() & 1) != 0;
        WatermarkModule watermarkmodule = flagx ? this.priv_th(var1.x(), var1.y()) : null;
        if (watermarkmodule != null) {
            watermarkmodule.dock(hudelement);
            watermarkmodule.kick(12.0);
            UiSounds.play(UiSounds.Mode_b.TOGGLE_OFF);
        } else if (priv_di(hudelement)) {
            if (hudelement instanceof LyricsModule lyricsmodule) {
                lyricsmodule.underWatermark.setter(Boolean.valueOf(false));
            }

            float[] afloat1 = hudelement.bounds();
            float f = Math.clamp(this.floatValue5, 0.0F, Math.max(0.0F, (float)this.width - afloat1[2]));
            float f1 = Math.clamp(this.floatValue6, 0.0F, Math.max(0.0F, (float)this.height - afloat1[3]));
            float[] afloat = SnapEdges.nearestFree(
                f, f1, afloat1[2], afloat1[3], this.priv_li(hudelement), 6.0F, (float)this.width, (float)this.height, SnapEdges.Data_w.EVEN, 0
            );
            HudLayout.placeAt(hudelement, afloat[0], afloat[1], afloat1[2], afloat1[3], (float)this.width, (float)this.height);
            hudelement.snapPosition(f, f1);
            HudLayout.commitLater(hudelement);
        }

        this.floatValue13 = Float.NaN;
        this.floatValue14 = Float.NaN;
        HudLayout.endDrag();
        this.hudElement = null;
    }

    private static void priv_rh(DrawContext var0, float var1, float var2, float var3, float var4, float var5) {
        if (!PieceStyle.isGlass() && !(var5 <= 0.01F)) {
            HudDraw.shadow(var0, var1, var2, var3, var4, Corners.round(8.0F), Shadow.soft(1493172224, 16.0F, 5.0F), var5);
        }
    }

    private float priv_vh() {
        return 22.0F + priv_uh(this.priv_ih());
    }

    private static void priv_lh(HudModeSetting var0, Enum var1) {
        var0.setter(var1);
    }

    private static String priv_sh(HudContext var0, String var1, float var2, boolean var3, float var4) {
        if (PieceStyle.measureText(var0, var1, var2, var3) <= var4) {
            return var1;
        } else {
            String s = var1;

            while (s.length() > 1 && PieceStyle.measureText(var0, s + "...", var2, var3) > var4) {
                s = s.substring(0, s.length() - 1);
            }

            return s.stripTrailing() + "...";
        }
    }

    private static float priv_mh(HudContext var0, HudSetting<?> var1) {
        if (!(var1 instanceof HudModeSetting hudmodesetting)) {
            if (var1 instanceof HudNumberSetting hudnumbersetting) {
                return 58.0F + Math.max(26.0F, PieceStyle.measureText(var0, hudnumbersetting.format(), 12.0F, false));
            } else {
                return var1 instanceof HudTextSetting ? 70.0F : 16.0F;
            }
        } else {
            float f = 0.0F;

            for (Enum oenum : hudmodesetting.friendlyFlags()) {
                f = Math.max(f, PieceStyle.measureText(var0, priv_wh(hudmodesetting, oenum), 12.0F, false));
            }

            return f + 12.0F;
        }
    }

    private boolean priv_fh(double var1, double var3) {
        return this.hudElement6 != null
            && var1 >= (double)this.floatValue20
            && var1 <= (double)(this.floatValue20 + this.floatValue25)
            && var3 >= (double)this.floatValue21
            && var3 <= (double)(this.floatValue21 + this.priv_vh());
    }

    private boolean priv_aah(double var1, double var3) {
        float f = this.floatValue21 + 20.0F + 2.0F;

        for (HudEditorScreen.Data_cd hudeditorscreen$data_cd : this.priv_ih()) {
            float f1 = f + hudeditorscreen$data_cd.y();
            if (!(hudeditorscreen$data_cd.reveal() < 0.9F)
                && !(var1 < (double)(this.floatValue20 + 3.0F))
                && !(var1 > (double)(this.floatValue20 + this.floatValue25 - 3.0F))
                && !(var3 < (double)f1)
                && !(var3 > (double)(f1 + 20.0F))) {
                HudSetting hudsetting = hudeditorscreen$data_cd.setting();
                Enum oenum = hudeditorscreen$data_cd.option();
                this.hudTextSetting = null;
                if (oenum != null && hudsetting instanceof HudModeSetting hudmodesetting) {
                    priv_lh(hudmodesetting, oenum);
                    if (this.hudElement7 != null && this.hudElement7.pieceLayout() != null) {
                        this.hudElement7.pieceLayout().onSettingChanged(hudmodesetting);
                    }

                    this.hudModeSetting = null;
                    UiSounds.play(UiSounds.Mode_b.CLICK);
                } else if (hudsetting instanceof HudTextSetting hudtextsetting) {
                    this.hudTextSetting = hudtextsetting;
                    this.textInput = new TextInput(hudtextsetting.maxLength());
                    this.textInput.setter(hudtextsetting.get());
                    UiSounds.play(UiSounds.Mode_b.CLICK);
                } else if (hudsetting instanceof HudBooleanSetting hudbooleansetting) {
                    hudbooleansetting.toggle();
                    if (this.hudElement7 != null && this.hudElement7.pieceLayout() != null) {
                        this.hudElement7.pieceLayout().onSettingChanged(hudbooleansetting);
                    }

                    UiSounds.play(hudbooleansetting.isOn() ? UiSounds.Mode_b.TOGGLE_ON : UiSounds.Mode_b.TOGGLE_OFF);
                } else if (hudsetting instanceof HudModeSetting hudmodesetting1) {
                    this.hudModeSetting = this.hudModeSetting == hudmodesetting1 ? null : hudmodesetting1;
                    UiSounds.play(this.hudModeSetting == null ? UiSounds.Mode_b.CLOSE : UiSounds.Mode_b.OPEN);
                } else if (hudsetting instanceof HudNumberSetting hudnumbersetting) {
                    this.hudNumberSetting = hudnumbersetting;
                    this.priv_ai(var1);
                }

                return true;
            }
        }

        return this.priv_fh(var1, var3);
    }

    private float priv_bbh() {
        return this.floatValue20 + this.floatValue25 - 10.0F - 52.0F;
    }

    private List<HudEditorScreen.Data_cd> priv_ih() {
        ArrayList<HudEditorScreen.Data_cd> list = new ArrayList<>();
        if (this.hudElement7 == null) {
            return list;
        }
        float f = 4.0F;
        for (HudSetting<?> setting : this.hudElement7.ownSettings()) {
            if (priv_xh(setting)) {
                list.add(new HudEditorScreen.Data_cd(setting, null, f, 1.0F));
                f += 20.0F;
                if (setting == this.hudModeSetting2 && this.floatValue33 > 0.001F) {
                    for (Enum<?> e : this.hudModeSetting2.friendlyFlags()) {
                        list.add(new HudEditorScreen.Data_cd(setting, e, f, this.floatValue33));
                        f += 20.0F * this.floatValue33;
                    }
                }
            }
        }
        return list;
    }

    private static boolean priv_eh(HudElement var0) {
        return var0 != null && var0.ownSettings().stream().anyMatch(HudEditorScreen::priv_xh);
    }

    private float priv_nh(HudElement var1) {
        HudContext hudcontext = HudLayout.context();
        float f = 38.0F + PieceStyle.measureText(hudcontext, var1.name(), 13.0F, true);

        for (HudSetting hudsetting : var1.ownSettings()) {
            if (priv_xh(hudsetting)) {
                f = Math.max(f, 33.0F + PieceStyle.measureText(hudcontext, hudsetting.name(), 12.0F, false) + priv_mh(hudcontext, hudsetting));
            }
        }

        return Math.clamp(f, 150.0F, 240.0F);
    }

    private void priv_hi() {
        this.hudTextSetting = null;
        if (this.hudElement6 != null) {
            this.hudElement6 = null;
            UiSounds.play(UiSounds.Mode_b.CLOSE);
        }
    }

    private void priv_vi(double var1, double var3) {
        float[] afloat = this.hudElement.bounds();
        float f = afloat[2];
        float f1 = afloat[3];
        float f2 = Math.max(0.0F, (float)this.width - f);
        float f3 = Math.max(0.0F, (float)this.height - f1);
        float f4 = Math.clamp((float)var1 - this.floatValue7, 0.0F, f2);
        float f5 = Math.clamp((float)var3 - this.floatValue8, 0.0F, f3);
        float f6 = ((float)this.width - f) / 2.0F;
        float f7 = ((float)this.height - f1) / 2.0F;
        boolean flagx = this.flag3 || this.flag4 || !Float.isNaN(this.floatValue13) || !Float.isNaN(this.floatValue14);
        this.flag3 = f6 >= 0.0F && Math.abs(f6 - f4) < 8.0F;
        this.flag4 = f7 >= 0.0F && Math.abs(f7 - f5) < 8.0F;
        this.floatValue13 = Float.NaN;
        this.floatValue14 = Float.NaN;
        this.floatValue5 = this.flag3 ? f6 : this.priv_fi(f4, this.flag4 ? f7 : f5, f, f1, f2, true);
        this.floatValue6 = this.flag4 ? f7 : this.priv_fi(f5, this.floatValue5, f1, f, f3, false);
        this.priv_gi(f, f1, f2, f3);
        if (!flagx && (this.flag3 || this.flag4 || !Float.isNaN(this.floatValue13) || !Float.isNaN(this.floatValue14))) {
            UiSounds.play(UiSounds.Mode_b.SLIDER, 1.2F);
        }

        HudLayout.previewDrag(this.hudElement, this.floatValue5, this.floatValue6);
    }

    private void priv_ai(double var1) {
        double d0 = this.hudNumberSetting.get();
        this.hudNumberSetting.setNormalized(Math.clamp((var1 - (double)this.priv_bbh()) / 52.0, 0.0, 1.0));
        if (this.hudNumberSetting.get() != d0) {
            UiSounds.play(UiSounds.Mode_b.SLIDER, 0.85F + 0.35F * (float)this.hudNumberSetting.normalized());
        }
    }

    private float priv_oh(HudElement var1) {
        int count = 0;
        for (HudSetting<?> setting : var1.ownSettings()) {
            if (priv_xh(setting)) {
                count++;
                if (setting == this.hudModeSetting) {
                    count += this.hudModeSetting.friendlyFlags().length;
                }
            }
        }
        return 22.0F + (float)count * 20.0F + 8.0F;
    }

    private float priv_fi(float var1, float var2, float var3, float var4, float var5, boolean var6) {
        float f = 4.0F;
        float f1 = var1;
        float f2 = Float.NaN;
        float f3 = 6.0F;
        int i = var6 ? 0 : 1;
        int j = 1 - i;

        for (HudElement hudelement : HudLayout.elements()) {
            if (this.priv_oi(hudelement)) {
                float[] afloat = hudelement.bounds();
                float f4 = afloat[i];
                float f5 = f4 + afloat[i + 2];
                float f6 = afloat[j];
                float f7 = f6 + afloat[j + 2];
                boolean flagx = var2 < f7 && var2 + var4 > f6;
                if (!flagx || !(var1 < f5) || !(var1 + var3 > f4)) {
                    boolean flag1 = var2 < f7 + 2.0F * f3 && var2 + var4 > f6 - 2.0F * f3;
                    float[][] afloat1 = flagx
                        ? new float[][]{{f5 + f3, f5 + f3 / 2.0F}, {f4 - f3 - var3, f4 - f3 / 2.0F}}
                        : (
                            flag1
                                ? new float[][]{{f4, f4}, {f5 - var3, f5}, {f5 + f3, f5 + f3 / 2.0F}, {f4 - f3 - var3, f4 - f3 / 2.0F}}
                                : new float[][]{{f4, f4}, {f5 - var3, f5}}
                        );

                    for (float[] afloat2 : afloat1) {
                        float f8 = Math.abs(afloat2[0] - var1);
                        if (f8 < f && afloat2[0] >= 0.0F && afloat2[0] <= var5) {
                            f = f8;
                            f1 = afloat2[0];
                            f2 = afloat2[1];
                        }
                    }
                }
            }
        }

        if (var6) {
            this.floatValue13 = f2;
        } else {
            this.floatValue14 = f2;
        }

        return f1;
    }

    public boolean keyPressed(KeyInput var1) {
        if (this.hudTextSetting != null) {
            return this.priv_ji(var1);
        } else {
            int i = var1.key();
            if (i == 82) {
                HudElement hudelement = this.hudElement6;
                PieceLayout piecelayout = hudelement == null ? null : hudelement.pieceLayout();
                if (piecelayout != null) {
                    for (HudSetting hudsetting : piecelayout.settings()) {
                        hudsetting.clearCurrent();
                    }

                    UiSounds.play(UiSounds.Mode_b.TOGGLE_OFF);
                    return true;
                }
            }

            if (i == 256) {
                if (this.hudElement6 != null) {
                    this.priv_hi();
                    return true;
                }

                if (this.flag) {
                    this.flag = false;
                    this.flag2 = false;
                    UiSounds.play(UiSounds.Mode_b.CLOSE);
                    return true;
                }
            }

            return false;
        }
    }

    public boolean charTyped(CharInput var1) {
        if (this.hudTextSetting != null && var1.isValidChar()) {
            if (this.textInput.insert(var1.asString())) {
                this.hudTextSetting.setter(this.textInput.text());
            }

            return true;
        } else {
            return super.charTyped(var1);
        }
    }

    public boolean mouseDragged(Click var1, double var2, double var4) {
        if (var1.button() != 0) {
            return super.mouseDragged(var1, var2, var4);
        } else {
            double d0 = var1.x();
            double d1 = var1.y();
            if (this.hovered != null) {
                float f6 = priv_zi(d0);
                float f7 = priv_zi(d1);
                Decorations.move(
                    this.hovered, f6 - this.floatValue35, f7 - this.floatValue36, priv_zi((double)this.width), priv_zi((double)this.height)
                );
                this.floatValue35 = f6;
                this.floatValue36 = f7;
                return true;
            } else if (this.hudNumberSetting != null) {
                this.priv_ai(d0);
                return true;
            } else if (this.text2 != null && this.hudElement4 != null) {
                float[] afloat = this.hudElement4.bounds();
                if (this.hudElement4 instanceof WatermarkModule watermarkmodule && this.nearestRow != null && priv_bbg(afloat, d0, d1, 14.0F)) {
                    HudElement hudelement = watermarkmodule.undock(this.text2);
                    if (hudelement != null) {
                        this.priv_jh(hudelement);
                        this.priv_vi(d0, d1);
                        return true;
                    }
                }

                PieceLayout piecelayout = this.hudElement4.pieceLayout();
                if (this.booleanValue == null) {
                    float f8 = Math.abs((float)d0 - this.floatValue11);
                    float f9 = Math.abs((float)d1 - this.floatValue12);
                    if (Math.max(f8, f9) > 3.0F) {
                        this.booleanValue = Unnamed_Da.movesRow(d0, d1, this.floatValue11, this.floatValue12);
                    }
                }

                boolean flagx = this.booleanValue != null && this.booleanValue;
                PieceLayout.NearestRow piecelayout$nearestrow = flagx && this.text != null ? piecelayout.nearestRow(d1) : piecelayout.pieceAt(d0, d1, false);
                String s = flagx && this.text != null ? this.text : this.text2;
                if (flagx && this.text != null) {
                    piecelayout.liftRow(this.text);
                } else {
                    piecelayout.clearLift();
                }

                if (piecelayout.place(s, (float)d0, (float)d1, afloat, piecelayout$nearestrow, this.booleanValue)) {
                    long i = System.currentTimeMillis();
                    if (i - this.longValue > 220L) {
                        this.longValue = i;
                        UiSounds.play(UiSounds.Mode_b.CLICK);
                    }
                }

                return true;
            } else {
                if (this.hudElement5 != null) {
                    this.hudElement = this.hudElement5;
                    this.hudElement5 = null;
                }

                if (this.flag2) {
                    float f5 = 22.0F + (float)TEXTS.length * 20.0F + 8.0F;
                    this.floatValue = Math.clamp((float)d0 - this.floatValue3, 6.0F, Math.max(6.0F, (float)this.width - this.floatValue34 - 6.0F));
                    this.floatValue2 = Math.clamp((float)d1 - this.floatValue4, 6.0F, Math.max(6.0F, (float)this.height - f5 - 6.0F));
                    return true;
                } else if (this.hudElement3 != null) {
                    float f = (float)d0 - this.floatValue9;
                    float f1 = this.floatValue10 * (1.0F + f / Math.max(30.0F, this.floatValues[2]));
                    this.hudElement3.setScale(Math.clamp(f1, 0.5F, 2.5F));
                    f1 = this.hudElement3.scaleFactor();
                    float f2 = f1 / this.floatValue10;
                    float f3 = this.floatValues[2] * f2;
                    float f4 = this.floatValues[3] * f2;
                    HudLayout.placeAt(this.hudElement3, this.floatValues[0], this.floatValues[1], f3, f4, (float)this.width, (float)this.height);
                    if (Math.abs(f1 - this.floatValue42) >= 0.03F) {
                        UiSounds.play(UiSounds.Mode_b.SLIDER, 0.85F + 0.35F * (f1 - 0.5F) / 2.0F);
                        this.floatValue42 = f1;
                    }

                    return true;
                } else if (this.hudElement != null) {
                    this.priv_vi(d0, d1);
                    return true;
                } else {
                    return super.mouseDragged(var1, var2, var4);
                }
            }
        }
    }

    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        HudElement hudelement = this.hudElement == null && this.hudElement3 == null ? this.priv_ri(var1, var3) : null;
        if (hudelement != null && var7 != 0.0) {
            float f = Math.clamp(hudelement.scaleFactor() + (float)var7 * 0.05F, 0.5F, 3.0F);
            hudelement.setScale(f);
            HudLayout.commitLater(hudelement);
            UiSounds.play(UiSounds.Mode_b.SLIDER, 0.85F + 0.35F * (f - 0.5F) / 2.0F);
            return true;
        } else {
            Decorations.Hovered decorations$hovered = hudelement == null && var7 != 0.0 && !this.flag ? this.priv_si(var1, var3) : null;
            if (decorations$hovered != null) {
                Decorations.resize(decorations$hovered, var7);
                Decorations.save();
                return true;
            } else {
                return super.mouseScrolled(var1, var3, var5, var7);
            }
        }
    }

    public void renderBackground(DrawContext var1, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click var1, boolean var2) {
        if (!this.flag5 && this.hudElement == null && this.hudElement3 == null && this.hudElement4 == null) {
            HudLayout.commitNow();
            double d0 = var1.x();
            double d1 = var1.y();
            int i = var1.button();
            float f = 22.0F + (float)TEXTS.length * 20.0F + 8.0F;
            if (this.hudElement6 != null) {
                if (this.priv_fh(d0, d1)) {
                    if (i == 0 && this.floatValue31 > 0.3F) {
                        this.priv_aah(d0, d1);
                    }

                    return true;
                } else {
                    HudElement hudelement2 = i == 1 ? priv_qi(d0, d1, true, null) : null;
                    if (hudelement2 != null && hudelement2 != this.hudElement6 && priv_eh(hudelement2)) {
                        this.hudElement8 = hudelement2;
                        this.floatValue23 = (float)d0;
                        this.floatValue24 = (float)d1;
                        this.hudElement6 = null;
                        this.hudTextSetting = null;
                        return true;
                    } else {
                        this.priv_hi();
                        return true;
                    }
                }
            } else if (this.flag) {
                if (d0 >= (double)this.floatValue
                    && d0 <= (double)(this.floatValue + this.floatValue34)
                    && d1 >= (double)this.floatValue2
                    && d1 <= (double)(this.floatValue2 + 20.0F)) {
                    if (i == 0) {
                        this.flag2 = true;
                        this.floatValue3 = (float)d0 - this.floatValue;
                        this.floatValue4 = (float)d1 - this.floatValue2;
                    }

                    return true;
                } else {
                    float f2 = this.floatValue2 + 20.0F + 2.0F;

                    for (int j = 0; j < TEXTS.length; j++) {
                        float f1 = f2 + 4.0F + (float)j * 20.0F;
                        if (d0 >= (double)(this.floatValue + 3.0F)
                            && d0 <= (double)(this.floatValue + this.floatValue34 - 3.0F)
                            && d1 >= (double)f1
                            && d1 <= (double)(f1 + 20.0F)) {
                            if (i == 0) {
                                String s = TEXTS[j][1];
                                HudModule hudmodule = HudModules.byId(s);
                                HudBooleanSetting hudbooleansetting = priv_bh(s);
                                if (hudbooleansetting != null) {
                                    hudbooleansetting.toggle();
                                    UiSounds.play(hudbooleansetting.isOn() ? UiSounds.Mode_b.TOGGLE_ON : UiSounds.Mode_b.TOGGLE_OFF);
                                } else if (hudmodule != null) {
                                    hudmodule.setState(!hudmodule.isEnabled());
                                    UiSounds.play(hudmodule.isEnabled() ? UiSounds.Mode_b.TOGGLE_ON : UiSounds.Mode_b.TOGGLE_OFF);
                                }
                            }

                            return true;
                        }
                    }

                    if (this.priv_ei(d0, d1)) {
                        return true;
                    } else {
                        this.flag = false;
                        this.flag2 = false;
                        UiSounds.play(UiSounds.Mode_b.CLOSE);
                        return true;
                    }
                }
            } else {
                if (i == 0) {
                    HudElement hudelement = priv_qi(d0, d1, true, null);
                    if (hudelement != null) {
                        return this.priv_ui(hudelement, d0, d1);
                    }

                    Decorations.Hovered decorations$hovered = this.priv_si(d0, d1);
                    if (decorations$hovered != null) {
                        this.hovered = decorations$hovered;
                        this.floatValue35 = priv_zi(d0);
                        this.floatValue36 = priv_zi(d1);
                        UiSounds.play(UiSounds.Mode_b.CLICK);
                        return true;
                    }
                }

                if (i == 1 && !this.flag && priv_qi(d0, d1, true, null) == null) {
                    Decorations.Hovered decorations$hovered1 = this.priv_si(d0, d1);
                    if (decorations$hovered1 != null) {
                        Decorations.toggle(decorations$hovered1);
                        Decorations.hover(null);
                        UiSounds.play(UiSounds.Mode_b.TOGGLE_OFF);
                        return true;
                    }
                }

                if (i == 1 && !this.flag) {
                    HudElement hudelement1 = priv_qi(d0, d1, true, null);
                    if (hudelement1 != null) {
                        if (priv_eh(hudelement1)) {
                            this.floatValue23 = (float)d0;
                            this.floatValue24 = (float)d1;
                            this.priv_bi(hudelement1);
                        }

                        return true;
                    } else {
                        this.floatValue34 = priv_xi();
                        this.floatValue = Math.clamp((float)d0, 6.0F, Math.max(6.0F, (float)this.width - this.floatValue34 - 6.0F));
                        this.floatValue2 = Math.clamp((float)d1, 6.0F, Math.max(6.0F, (float)this.height - f - 6.0F));
                        this.floatValue37 = Math.clamp((float)d0 - this.floatValue, 0.0F, this.floatValue34);
                        this.floatValue38 = Math.clamp((float)d1 - this.floatValue2, 0.0F, f);
                        this.flag = true;
                        UiSounds.play(UiSounds.Mode_b.OPEN);
                        return true;
                    }
                } else {
                    return super.mouseClicked(var1, var2);
                }
            }
        } else {
            return true;
        }
    }

    public boolean mouseReleased(Click var1) {
        if (var1.button() != 0) {
            return super.mouseReleased(var1);
        } else if (this.hovered != null) {
            this.hovered = null;
            Decorations.save();
            UiSounds.play(UiSounds.Mode_b.CLICK);
            return true;
        } else {
            boolean flagx = this.hudElement != null || this.hudElement3 != null || this.hudNumberSetting != null;
            if (this.hudElement != null) {
                this.priv_wi(var1);
            }

            if (this.hudElement3 != null) {
                HudLayout.commitLater(this.hudElement3);
            }

            if (this.hudElement4 != null && this.hudElement4.pieceLayout() != null) {
                this.hudElement4.pieceLayout().clearLift();
            }

            this.hudNumberSetting = null;
            this.hudElement4 = null;
            this.text2 = null;
            this.nearestRow = null;
            this.text = null;
            this.hudElement5 = null;
            this.flag2 = false;
            this.flag3 = false;
            this.flag4 = false;
            this.hudElement3 = null;
            HudLayout.setResizing(null);
            this.floatValues = null;
            if (flagx) {
                ConfigStorage.markDirty();
                if (Client.get() != null && Client.get().configManager() != null) {
                    Client.get().configManager().autoSave();
                }
            }

            return flagx || super.mouseReleased(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_cd(HudSetting<?> setting, Enum<?> option, float y, float reveal) {
    }
}

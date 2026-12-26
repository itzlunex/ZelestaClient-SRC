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
    private HudElement watermark;
    private float bound;
    private float bound2;
    private float floatValue7;
    private float floatValue8;
    private HudElement hudElement2;
    private HudElement watermark2;
    private float[] floatValues;
    private float width2;
    private float scaleFactor;
    private boolean flag3;
    private boolean flag4;
    private final Map<HudElement, float[]> map = new HashMap<>();
    private float width3;
    private float width4;
    private String text;
    private Boolean booleanValue;
    private HudElement watermark3;
    private String text2;
    private PieceLayout.NearestRow nearestRow;
    private static final long LONG_VALUE = 220L;
    private long lastTime;
    private static final float FLOAT_VALUE_7 = 4.0F;
    private static final float FLOAT_VALUE_8 = 8.0F;
    private float floatValue13 = Float.NaN;
    private float floatValue14 = Float.NaN;
    private float orDefault;
    private float orDefault2;
    private float floatValue17;
    private float floatValue18;
    private float alpha;
    private static final float FLOAT_VALUE_9 = 14.0F;
    private HudElement watermark4;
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
    private float width5;
    private float width6;
    private float width7 = 150.0F;
    private float floatValue26;
    private float floatValue27;
    private float floatValue28;
    private float floatValue29;
    private float orDefault3;
    private float getAlpha;
    private HudModeSetting<?> hudModeSetting2;
    private float orDefault4;
    private float reveal2;
    private float width8 = 126.0F;
    private Decorations.Hovered hovered;
    private float floatValue35;
    private float floatValue36;
    private float floatValue37;
    private float floatValue38;
    private final Map<String, Float> map2 = new HashMap<>();
    private final Map<String, Float> map3 = new HashMap<>();
    private final Map<String, Float> map4 = new HashMap<>();
    private final Map<HudElement, float[]> map5 = new HashMap<>();
    private long lastTime2 = System.nanoTime();
    private float getAlpha2 = 0.0F;
    private float floatValue40 = 0.0F;
    private float orDefault5 = 0.0F;
    private boolean flag5;
    private float scaleFactor2 = -1.0F;
    private float alpha2 = 0.0F;
    private float progress = 0.0F;
    private float progress2 = 0.0F;
    private static HudEditorScreen chat;

    public boolean captures(double width, double width2) {
        return !this.flag5
            && (
                this.hudElement6 != null
                    || this.flag
                    || this.watermark != null
                    || this.watermark2 != null
                    || this.watermark3 != null
                    || this.hoveredElementAt(width, width2) != null
                    || this.hovered != null
                    || this.decorationAt(width, width2) != null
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
            if (this.watermark3 != null) {
                this.watermark3.pieceLayout().clearLift();
            }

            this.watermark3 = null;
            this.text2 = null;
            this.text = null;
            this.watermark4 = null;
            this.watermark = null;
            this.watermark2 = null;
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

    public void render(DrawContext context, int width, int width2, float partialTick) {
        float frameDelta = this.frameDelta();
        if (!this.flag5) {
            HudLayout.render(context, partialTick, true, false);
            this.hudElement2 = this.watermark == null && this.watermark2 == null ? this.hoveredElementAt((double)width, (double)width2) : null;
            Decorations.hover(this.hovered != null ? this.hovered : (this.hudElement2 == null && !this.flag ? this.decorationAt((double)width, (double)width2) : null));
            context.createNewRootLayer();
            this.drawGrid(context, frameDelta);
            this.drawDockHint(context, frameDelta);
            this.drawDisplacedPreview(context);
            this.drawElementFrames(context, width, width2, frameDelta);
            this.drawDragOverlay(context, width, width2, frameDelta);
            boolean flagx = this.hudElement6 != null;
            this.orDefault3 = approachLinear(this.orDefault3, flagx ? 1.0F : 0.0F, frameDelta, flagx ? 0.34F : (this.hudElement8 != null ? 0.11F : 0.17F));
            this.getAlpha = flagx ? easeIosClamped(this.orDefault3) : easeOutCubic(this.orDefault3);
            if (flagx) {
                this.updateDropdown(frameDelta);
                this.updateSettingsScroll(frameDelta);
            }

            boolean flag1 = this.getAlpha > 0.001F && this.hudElement7 != null || this.flag || this.orDefault5 > 0.001F;
            if (flag1) {
                this.flushGuiRenderer();
            }

            if (this.getAlpha > 0.001F && this.hudElement7 != null) {
                this.drawSettingsPanel(context, width, width2, frameDelta);
            } else if (!flagx) {
                this.hudElement7 = null;
                this.hudModeSetting = null;
                this.hudModeSetting2 = null;
                this.reveal2 = 0.0F;
                if (this.hudElement8 != null) {
                    HudElement hudElement = this.hudElement8;
                    this.hudElement8 = null;
                    this.openSettingsFor(hudElement);
                }
            }

            this.orDefault5 = approachLinear(this.orDefault5, this.flag ? 1.0F : 0.0F, frameDelta, this.flag ? 0.36F : 0.17F);
            this.getAlpha2 = this.flag ? easeIosClamped(this.orDefault5) : easeOutCubic(this.orDefault5);
            this.floatValue40 = this.flag ? easeSpring(this.orDefault5) : this.getAlpha2;
            if (this.getAlpha2 > 0.001F) {
                context.createNewRootLayer();
                this.drawElementListPanel(context, width, width2, frameDelta, this.getAlpha2);
            }
        }
    }

    public static void detachChat() {
        if (chat != null) {
            chat.detach();
            chat = null;
        }
    }

    private static String optionLabel(HudModeSetting ownSetting, Enum oenum) {
        return ownSetting.getName(oenum);
    }

    private static boolean isEditableSetting(HudSetting<?> setting) {
        return setting.visible()
            && (setting instanceof HudBooleanSetting || setting instanceof HudModeSetting || setting instanceof HudNumberSetting || setting instanceof HudTextSetting);
    }

    private static void pushScaleAround(DrawContext context, float var1, float var2, float var3, float var4, float var5) {
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(var1 + var4, var2 + var5);
        context.getMatrices().scale(var3, var3);
        context.getMatrices().translate(-var1, -var2);
    }

    private void drawDockHint(DrawContext context, float frameDelta) {
        boolean flagx = this.watermark != null;
        if (!Float.isNaN(this.floatValue13)) {
            this.floatValue17 = this.orDefault < 0.05F
                ? this.floatValue13
                : this.floatValue17 + (this.floatValue13 - this.floatValue17) * Math.min(1.0F, frameDelta * 30.0F);
        }

        if (!Float.isNaN(this.floatValue14)) {
            this.floatValue18 = this.orDefault2 < 0.05F
                ? this.floatValue14
                : this.floatValue18 + (this.floatValue14 - this.floatValue18) * Math.min(1.0F, frameDelta * 30.0F);
        }

        this.orDefault = approachExp(this.orDefault, flagx && !Float.isNaN(this.floatValue13) ? 1.0F : 0.0F, frameDelta, 18.0F);
        this.orDefault2 = approachExp(this.orDefault2, flagx && !Float.isNaN(this.floatValue14) ? 1.0F : 0.0F, frameDelta, 18.0F);
        int i = PieceStyle.A();
        if (this.orDefault > 0.01F) {
            HudDraw.fill(context, this.floatValue17 - 0.5F, 0.0F, 1.0F, (float)this.height, Corners.round(0.5F), i, i, i, i, 0.7F * this.orDefault);
        }

        if (this.orDefault2 > 0.01F) {
            HudDraw.fill(context, 0.0F, this.floatValue18 - 0.5F, (float)this.width, 1.0F, Corners.round(0.5F), i, i, i, i, 0.7F * this.orDefault2);
        }
    }

    private WatermarkModule dockTargetAt(double width, double width2) {
        return this.watermark != null
                && topmostElementAt(width, width2, false, this.watermark) instanceof WatermarkModule watermarkModule
                && watermarkModule.canDock(this.watermark)
            ? watermarkModule
            : null;
    }

    private static String trimStart(HudContext hud, String text, float var2) {
        if (PieceStyle.measureText(hud, text, 12.0F, false) <= var2) {
            return text;
        } else {
            String text2 = text;

            while (text2.length() > 1 && PieceStyle.measureText(hud, "..." + text2, 12.0F, false) > var2) {
                text2 = text2.substring(1);
            }

            return "..." + text2;
        }
    }

    private boolean isShiftDown() {
        long handle = this.client.getWindow().getHandle();
        return GLFW.glfwGetKey(handle, 340) == 1 || GLFW.glfwGetKey(handle, 344) == 1;
    }

    private List<float[]> snapTargetsFor(HudElement watermark) {
        ArrayList list = new ArrayList();
        WatermarkModule watermark2 = findWatermark();
        if (watermark2 != null && watermark2 != watermark && isDraggable(watermark2) && watermark2.canDock(watermark)) {
            list.add(watermark2.bounds());
        }

        for (HudElement watermark3 : HudLayout.elements()) {
            if (watermark3 != watermark
                && isDraggable(watermark3)
                && HudLayout.underWatermark(watermark3, watermark3.bounds()[2], watermark3.bounds()[3], (float)this.width) != null) {
                list.add(watermark3.bounds());
            }
        }

        return list;
    }

    private static float settingsContentHeight(List<HudEditorScreen.Data_cd> visibleSettingRows) {
        if (visibleSettingRows.isEmpty()) {
            return 8.0F;
        } else {
            HudEditorScreen.Data_cd data = visibleSettingRows.getLast();
            return data.y() + 20.0F * data.reveal() + 4.0F;
        }
    }

    private static boolean isOutside(float[] bounds, double width, double width2, float var5) {
        return width < (double)(bounds[0] - var5)
            || width > (double)(bounds[0] + bounds[2] + var5)
            || width2 < (double)(bounds[1] - var5)
            || width2 > (double)(bounds[1] + bounds[3] + var5);
    }

    private void drawDragOverlay(DrawContext context, int width, int width2, float frameDelta) {
        WatermarkModule watermarkModule = this.dockTargetAt((double)width, (double)width2);
        boolean flagx = watermarkModule != null && this.isShiftDown();
        if (this.watermark != null) {
            HudLayout.setDockPull(this.watermark, flagx ? watermarkModule : null);
        }

        float f = watermarkModule == null ? 0.0F : (flagx ? 1.0F : 0.45F);
        this.alpha = approachExp(this.alpha, f, frameDelta, 14.0F);
        WatermarkModule watermark = findWatermark();
        if (!(this.alpha <= 0.01F) && watermark != null) {
            float[] bounds = watermark.bounds();
            float f1 = 0.5F + 0.5F * (float)Math.sin((double)System.nanoTime() / 1.0E9 * 5.0);
            float f2 = 2.0F + 3.0F * this.alpha + 1.2F * f1 * this.alpha * this.alpha;
            int color = PieceStyle.A();
            Corners corners = Corners.round(8.0F + f2);
            HudDraw.fill(
                context,
                bounds[0] - f2,
                bounds[1] - f2,
                bounds[2] + f2 * 2.0F,
                bounds[3] + f2 * 2.0F,
                corners,
                HudColors.withAlpha(color, 34),
                HudColors.withAlpha(color, 34),
                HudColors.withAlpha(color, 34),
                HudColors.withAlpha(color, 34),
                this.alpha
            );
            HudDraw.border(context, bounds[0] - f2, bounds[1] - f2, bounds[2] + f2 * 2.0F, bounds[3] + f2 * 2.0F, corners, 1.5F, color, this.alpha);
            if (watermarkModule != null && !flagx) {
                HudContext context2 = HudLayout.context();
                PieceStyle.txt(context, context2, "Hold Shift to dock", bounds[0] + bounds[2] / 2.0F, bounds[1] + bounds[3] + f2 + 8.0F, 10.0F, color, true, 2);
            }
        }
    }

    public static HudEditorScreen chat() {
        return chat;
    }

    private float frameDelta() {
        long now = System.nanoTime();
        float clamped = Math.clamp((float)(now - this.lastTime2) / 1.0E9F, 0.0F, 0.5F);
        this.lastTime2 = now;
        return clamped;
    }

    private void drawGrid(DrawContext context, float frameDelta) {
        boolean flagx = this.watermark != null;
        this.alpha2 = approachExp(this.alpha2, flagx ? 1.0F : 0.0F, frameDelta, 14.0F);
        this.progress = approachExp(this.progress, flagx && this.flag3 ? 1.0F : 0.0F, frameDelta, 18.0F);
        this.progress2 = approachExp(this.progress2, flagx && this.flag4 ? 1.0F : 0.0F, frameDelta, 18.0F);
        if (!(this.alpha2 <= 0.01F)) {
            float halfWidth = (float)this.width / 2.0F;
            float halfHeight = (float)this.height / 2.0F;
            float height = (float)this.height * (0.18F + 0.82F * this.progress);
            float width = (float)this.width * (0.18F + 0.82F * this.progress2);
            int i = HudColors.lerp(872415231, PieceStyle.A(), this.progress);
            int j = HudColors.lerp(872415231, PieceStyle.A(), this.progress2);
            float width2 = 1.0F + 0.5F * this.progress;
            float height2 = 1.0F + 0.5F * this.progress2;
            HudDraw.fill(context, halfWidth - width2 / 2.0F, halfHeight - height / 2.0F, width2, height, Corners.round(width2 / 2.0F), i, i, i, i, this.alpha2);
            HudDraw.fill(context, halfWidth - width / 2.0F, halfHeight - height2 / 2.0F, width, height2, Corners.round(height2 / 2.0F), j, j, j, j, this.alpha2);
        }
    }

    private HudElement hoveredElementAt(double width, double width2) {
        return !this.isOverElementList(width, width2) && !this.isOverSettingsPanel(width, width2) ? topmostElementAt(width, width2, true, null) : null;
    }

    private static boolean isDraggable(HudElement watermark) {
        float[] bounds = watermark.bounds();
        return watermark.isEnabled() && bounds[2] > 0.0F && bounds[3] > 0.0F;
    }

    private static float approachExp(float orDefault, float var1, float frameDelta, float var3) {
        return orDefault + (var1 - orDefault) * (1.0F - (float)Math.exp((double)(-var3 * frameDelta)));
    }

    private static float easeIos(float var0) {
        return (float)Easings.IOS.ease((double)Math.clamp(var0, 0.0F, 1.0F));
    }

    private void beginSettleAnimation(HudElement watermark) {
        PieceLayout.NearestRow nearestRow = this.nearestRow;
        if (this.watermark3 != null) {
            this.watermark3.pieceLayout().clearLift();
            this.watermark3.kick(-10.0);
        }

        this.watermark3 = null;
        this.text2 = null;
        this.text = null;
        this.nearestRow = null;
        this.watermark4 = null;
        float[] bounds = watermark.bounds();
        bounds[0] = nearestRow.x();
        bounds[1] = nearestRow.y();
        bounds[2] = nearestRow.w();
        bounds[3] = nearestRow.h();
        HudLayout.placeAt(
            watermark,
            nearestRow.x(),
            nearestRow.y(),
            nearestRow.w(),
            nearestRow.h(),
            (float)this.width,
            (float)this.height
        );
        watermark.snapPosition(nearestRow.x(), nearestRow.y());
        this.floatValue7 = nearestRow.w() / 2.0F;
        this.floatValue8 = nearestRow.h() / 2.0F;
        this.watermark = watermark;
        watermark.kick(14.0);
        UiSounds.play(UiSounds.Mode_b.TOGGLE_ON);
    }

    private static float approachLinear(float orDefault, float var1, float frameDelta, float var3) {
        float f = frameDelta / Math.max(var3, 0.01F);
        return var1 > orDefault ? Math.min(var1, orDefault + f) : Math.max(var1, orDefault - f);
    }

    private static float easeIosClamped(float orDefault) {
        return (float)Easings.IOS.ease((double)Math.clamp(orDefault, 0.0F, 1.0F));
    }

    private static float easeSpring(float orDefault) {
        return (float)Easings.IOS_SPRING.ease((double)Math.clamp(orDefault, 0.0F, 1.0F));
    }

    private void drawElementFrames(DrawContext context, int width, int width2, float frameDelta) {
        context.createNewRootLayer();

        for (HudElement watermark : HudLayout.elements()) {
            float[] ifAbsent = this.map5.computeIfAbsent(watermark, hudElement -> new float[2]);
            boolean flagx = watermark == this.hudElement2 || watermark == this.watermark || watermark == this.watermark2;
            boolean flag1 = watermark == this.watermark2 || watermark == this.hudElement2 && isOnResizeGrip(watermark, (double)width, (double)width2);
            ifAbsent[0] = approachExp(ifAbsent[0], flagx ? 1.0F : 0.0F, frameDelta, 11.0F);
            ifAbsent[1] = approachExp(ifAbsent[1], flag1 ? 1.0F : 0.0F, frameDelta, 12.0F);
            float alpha = Math.clamp(watermark.presence.getFloat(), 0.0F, 1.0F) * ifAbsent[0];
            if (!(alpha <= 0.001F) && isDraggable(watermark)) {
                float[] bounds = watermark.bounds();
                float f1 = bounds[0] + bounds[2];
                float f2 = bounds[1] + bounds[3];
                float width3 = 8.0F;
                float width4 = 2.0F;
                float f5 = 1.0F;
                int i = HudColors.lerp(HudColors.lerp(1946157055, -637534209, ifAbsent[0]), PieceStyle.A(), ifAbsent[1]);
                HudDraw.fill(context, f1 + f5 - width3, f2 + f5 - width4, width3, width4, Corners.round(1.0F), i, i, i, i, alpha);
                HudDraw.fill(context, f1 + f5 - width4, f2 + f5 - width3, width4, width3, Corners.round(1.0F), i, i, i, i, alpha);
                boolean flag2x = watermark == this.watermark || watermark == this.hudElement2 && Unnamed_Da.onGrip((double)width, (double)width2, bounds);
                float progress = approachExp(this.map.computeIfAbsent(watermark, hudElement -> new float[1])[0], flag2x ? 1.0F : 0.0F, frameDelta, 12.0F);
                this.map.get(watermark)[0] = progress;
                int j = HudColors.lerp(HudColors.lerp(1509949439, -637534209, ifAbsent[0]), PieceStyle.A(), progress);
                float width5 = 1.6F + progress * 0.5F;
                float f8 = Unnamed_Da.gripY(bounds) + (6.0F - width5) / 2.0F;
                float alpha2 = alpha * Math.max(ifAbsent[0], progress);

                for (int k = 0; k < 3; k++) {
                    for (int l = 0; l < 2; l++) {
                        HudDraw.fill(context, bounds[0] + 2.0F + (float)k * 4.0F, f8 + (float)l * 4.0F, width5, width5, Corners.round(width5 / 2.0F), j, j, j, j, alpha2);
                    }
                }
            }
        }
    }

    private static boolean isOnResizeGrip(HudElement watermark, double width, double width2) {
        float[] bounds = watermark.bounds();
        float f = bounds[0] + bounds[2];
        float f1 = bounds[1] + bounds[3];
        return width >= (double)(f - 6.0F) && width <= (double)(f + 6.0F) && width2 >= (double)(f1 - 6.0F) && width2 <= (double)(f1 + 6.0F);
    }

    private static float easeOutCubic(float orDefault) {
        float orDefault2 = Math.clamp(orDefault, 0.0F, 1.0F);
        return 1.0F - (1.0F - orDefault2) * (1.0F - orDefault2) * (1.0F - orDefault2);
    }

    private void updateSettingsScroll(float frameDelta) {
        float f = this.estimatedSettingsHeight(this.hudElement6);
        float clamped = Math.clamp(this.floatValue22, 6.0F, Math.max(6.0F, (float)this.height - f - 6.0F));
        this.floatValue21 = approachExp(this.floatValue21, clamped, frameDelta, 18.0F);
    }

    private static WatermarkModule findWatermark() {
        for (HudElement hudElement : HudLayout.elements()) {
            if (hudElement instanceof WatermarkModule) {
                return (WatermarkModule)hudElement;
            }
        }

        return null;
    }

    private Decorations.Hovered decorationAt(double width, double width2) {
        return Decorations.at(toFramebufferPixels((double)this.width), toFramebufferPixels((double)this.height), toFramebufferPixels(width), toFramebufferPixels(width2));
    }

    private void flushGuiRenderer() {
        GameRendererAccessor mbo = (GameRendererAccessor)this.client.gameRenderer;
        mbo.zelesta$guiRenderer().render(mbo.zelesta$fogRenderer().getFogBuffer(FogType.NONE));
    }

    private static HudBooleanSetting watermarkDockToggle(String text) {
        WatermarkModule watermark = findWatermark();
        return watermark == null ? null : watermark.dockToggle(text);
    }

    private static HudElement topmostElementAt(double width, double width2, boolean var4, HudElement watermark) {
        for (HudElement watermark2 : HudLayout.elements().reversed()) {
            if (watermark2 != watermark && isDraggable(watermark2) && Unnamed_Da.inside(width, width2, watermark2.bounds())) {
                return watermark2;
            }
        }

        if (var4) {
            for (HudElement watermark2 : HudLayout.elements().reversed()) {
                if (watermark2 != watermark && isDraggable(watermark2) && (isOnResizeGrip(watermark2, width, width2) || Unnamed_Da.onGrip(width, width2, watermark2.bounds()))) {
                    return watermark2;
                }
            }
        }

        return null;
    }

    private void updateDropdown(float frameDelta) {
        if (this.hudModeSetting2 != this.hudModeSetting) {
            this.orDefault4 = approachLinear(this.orDefault4, 0.0F, frameDelta, 0.14F);
            if (this.orDefault4 <= 0.0F) {
                this.hudModeSetting2 = this.hudModeSetting;
            }
        } else if (this.hudModeSetting2 != null) {
            this.orDefault4 = approachLinear(this.orDefault4, 1.0F, frameDelta, 0.24F);
        }

        this.reveal2 = easeIosClamped(this.orDefault4);
    }

    private void drawDisplacedPreview(DrawContext context) {
        if (this.watermark != null || this.watermark2 != null) {
            for (HudElement watermark : HudLayout.elements()) {
                float[] afloat = isDraggable(watermark) ? HudLayout.displacedFrom(watermark) : null;
                if (afloat != null) {
                    HudDraw.border(context, afloat[0], afloat[1], afloat[2], afloat[3], Corners.round(8.0F * watermark.scaleFactor()), 1.0F, -1, 0.22F);
                }
            }
        }
    }

    private void drawSettingsPanel(DrawContext context, int width, int width2, float frameDelta) {
        HudContext hud = HudLayout.context();
        List visibleSettingRows = this.visibleSettingRows();
        float x = this.floatValue20;
        float y = this.floatValue21;
        float width3 = this.width7;
        float height = settingsContentHeight(visibleSettingRows);
        float getAlpha = this.getAlpha;
        boolean flagx = this.hudElement6 != null;
        float f5 = flagx ? easeSpring(this.orDefault3) : getAlpha;
        float f6 = flagx ? 0.9F + 0.1F * f5 : 0.95F + 0.05F * getAlpha;
        float f7 = (1.0F - f5) * 8.0F;
        float getAlpha2 = hud.getAlpha;
        hud.getAlpha = getAlpha;
        pushScaleAround(context, x + this.floatValue26, y + this.floatValue27, f6, this.floatValue28 * f7, this.floatValue29 * f7);
        float width4 = width3 - 20.0F - 2.0F;
        float x2 = x + width3 - 20.0F;
        float y2 = y + 20.0F + 2.0F;
        drawPanelShadow(context, x2, y, 20.0F, 20.0F, getAlpha);
        drawPanelShadow(context, x, y, width4, 20.0F, getAlpha);
        drawPanelShadow(context, x, y2, width3, height, getAlpha);
        PieceStyle.Cell cell = new PieceStyle.Cell();
        cell.x = x;
        cell.y = y;
        cell.w = width4;
        cell.h = 20.0F;
        cell.text = ellipsize(hud, this.hudElement7.name(), 13.0F, true, width4 - 14.0F);
        cell.fontSize = 13.0F;
        cell.bold = true;
        cell.fill = PieceStyle.editorFill();
        cell.padL = 8.0F;
        PieceStyle.editorPanel(context, hud, x, y, width4, 20.0F, 8.0F, getAlpha);
        PieceStyle.el(context, hud, cell);
        PieceStyle.Cell cell2 = new PieceStyle.Cell();
        cell2.x = x2;
        cell2.y = y;
        cell2.w = 20.0F;
        cell2.h = 20.0F;
        cell2.align = 2;
        cell2.fill = PieceStyle.editorFill();
        cell2.pad = 0.0F;
        cell2.iconR2 = PieceStyle.Icon.lucide(this.hudElement7.icon(), 12.0F, PieceStyle.A());
        cell2.iw = 12.0F;
        PieceStyle.editorPanel(context, hud, x2, y, 20.0F, 20.0F, 8.0F, getAlpha);
        PieceStyle.el(context, hud, cell2);
        PieceStyle.editorPanel(context, hud, x, y2, width3, height, 8.0F, getAlpha);
        PieceStyle.rr(context, x, y2, width3, height, 8.0F, PieceStyle.editorFill(), getAlpha);
        float x3 = x + width3 - 10.0F;

        for (int i = 0; i < visibleSettingRows.size(); i++) {
            HudEditorScreen.Data_cd data = (HudEditorScreen.Data_cd)visibleSettingRows.get(i);
            HudSetting ownSetting = data.setting();
            Enum oenum = data.option();
            float f13 = easeIosClamped(this.orDefault3 * 1.6F - (float)Math.min(i, 12) * 0.05F);
            float y3 = y2 + data.y() + (1.0F - f13) * 5.0F;
            float alpha = getAlpha * f13 * data.reveal() * data.reveal();
            if (!(alpha <= 0.004F)) {
                hud.getAlpha = alpha;
                float centerY = y3 + 10.0F;
                boolean flag1 = flagx
                    && data.reveal() > 0.9F
                    && (float)width >= x + 3.0F
                    && (float)width <= x + width3 - 3.0F
                    && (float)width2 >= y3
                    && (float)width2 <= y3 + 20.0F;
                String s = this.hudElement7.id() + ":" + ownSetting.id() + (oenum == null ? "" : ":" + oenum.name());
                float progress = approachExp(this.map2.getOrDefault(s, 0.0F), flag1 ? 1.0F : 0.0F, frameDelta, 14.0F);
                this.map2.put(s, progress);
                if (oenum != null && ownSetting instanceof HudModeSetting) {
                    HudModeSetting ownSetting2 = (HudModeSetting)ownSetting;
                    boolean flag2x = ownSetting2.get() == oenum;
                    PieceStyle.Cell cell3 = new PieceStyle.Cell();
                    cell3.x = x + 3.0F;
                    cell3.y = y3;
                    cell3.w = width3 - 6.0F;
                    cell3.h = 20.0F;
                    cell3.r = 5.0F;
                    cell3.text = ellipsize(hud, optionLabel(ownSetting2, oenum), 12.0F, false, width3 - 40.0F);
                    cell3.color = flag2x ? PieceStyle.A() : HudColors.lerp(PieceStyle.offColor(), PieceStyle.txtColor(), progress);
                    cell3.fontSize = 12.0F;
                    cell3.padL = 18.0F + progress;
                    cell3.fill = HudColors.fade(352321535, Math.max(progress, 0.35F));
                    PieceStyle.el(context, hud, cell3);
                    if (flag2x) {
                        PieceStyle.rr(context, x + 10.0F, centerY - 1.75F, 3.5F, 3.5F, 1.75F, PieceStyle.A(), alpha);
                    }
                } else {
                    float f18 = settingControlWidth(hud, ownSetting);
                    float f19 = ownSetting instanceof HudTextSetting ? width3 - 33.0F - 40.0F : width3 - 33.0F - f18;
                    String text = ellipsize(hud, ownSetting.name(), 12.0F, false, f19);
                    PieceStyle.Cell cell3 = new PieceStyle.Cell();
                    cell3.x = x + 3.0F;
                    cell3.y = y3;
                    cell3.w = width3 - 6.0F;
                    cell3.h = 20.0F;
                    cell3.r = 5.0F;
                    cell3.text = text;
                    cell3.color = PieceStyle.txtColor();
                    cell3.fontSize = 12.0F;
                    cell3.padL = 8.0F + progress;
                    if (progress > 0.01F) {
                        cell3.fill = HudColors.fade(352321535, progress);
                    }

                    PieceStyle.el(context, hud, cell3);
                    if (ownSetting instanceof HudBooleanSetting hudBooleanSetting) {
                        float height2 = 9.0F;
                        float x4 = x3 - 16.0F;
                        float y4 = centerY - height2 / 2.0F;
                        float f23 = approachLinear(
                            this.map3.getOrDefault(s, hudBooleanSetting.isOn() ? 1.0F : 0.0F), hudBooleanSetting.isOn() ? 1.0F : 0.0F, frameDelta, 0.26F
                        );
                        this.map3.put(s, f23);
                        float progress2 = easeIos(f23);
                        PieceStyle.rr(context, x4, y4, 16.0F, height2, height2 / 2.0F, -14012868, alpha);
                        PieceStyle.rr(context, x4, y4, 16.0F, height2, height2 / 2.0F, PieceStyle.A(), alpha * Math.clamp(progress2, 0.0F, 1.0F));
                        float radius = 3.0F;
                        float f26 = (float)Math.sin((double)f23 * Math.PI) * 1.8F;
                        float x5 = x4 + 1.2F + (16.0F - radius * 2.0F - 2.4F) * progress2 - f26 * (hudBooleanSetting.isOn() ? 0.3F : 0.7F);
                        PieceStyle.rr(context, x5, centerY - radius, radius * 2.0F + f26, radius * 2.0F, radius, PieceStyle.knobColor(progress2), alpha);
                    } else if (ownSetting instanceof HudModeSetting hudModeSetting) {
                        boolean flag3x = hudModeSetting == this.hudModeSetting;
                        PieceStyle.txt(context, hud, currentOptionLabel(hudModeSetting), x3 - 12.0F, centerY, 12.0F, PieceStyle.A(), false, 1);
                        hud.icon(
                            flag3x ? '\ue070' : '\ue06d',
                            x3 - 4.5F,
                            centerY,
                            9.0F,
                            HudColors.lerp(PieceStyle.offColor(), PieceStyle.txtColor(), Math.max(progress, flag3x ? 1.0F : 0.0F))
                        );
                    } else if (ownSetting instanceof HudNumberSetting hudNumberSetting) {
                        float x4 = x3 - 52.0F;
                        float y4 = centerY - 1.0F;
                        float width5 = 52.0F * (float)hudNumberSetting.normalized();
                        PieceStyle.rr(context, x4, y4, 52.0F, 2.0F, 1.0F, -14012868, alpha);
                        PieceStyle.rr(context, x4, y4, width5, 2.0F, 1.0F, PieceStyle.A(), alpha);
                        float radius = 3.0F + (hudNumberSetting == this.hudNumberSetting ? 0.6F : progress * 0.4F);
                        PieceStyle.rr(context, x4 + width5 - radius, centerY - radius, radius * 2.0F, radius * 2.0F, radius, -1, alpha);
                        PieceStyle.txt(context, hud, hudNumberSetting.format(), x4 - 7.0F, centerY, 12.0F, PieceStyle.A(), false, 1);
                    } else if (ownSetting instanceof HudTextSetting) {
                        HudTextSetting ownSetting2 = (HudTextSetting)ownSetting;
                        boolean flag4x = ownSetting2 == this.hudTextSetting;
                        String text2 = flag4x ? this.textInput.text() + (System.currentTimeMillis() / 500L % 2L == 0L ? "|" : " ") : ownSetting2.get();
                        boolean isEmpty = text2.isEmpty();
                        if (isEmpty) {
                            text2 = "Click, Ctrl+V";
                        }

                        float f32 = width3 - 33.0F - PieceStyle.measureText(hud, text, 12.0F, false);
                        int color = flag4x ? PieceStyle.A() : (isEmpty ? PieceStyle.offColor() : PieceStyle.txtColor());
                        PieceStyle.txt(context, hud, trimStart(hud, text2, f32), x3, centerY, 12.0F, color, false, 1);
                    }
                }
            }
        }

        context.getMatrices().popMatrix();
        hud.getAlpha = getAlpha2;
    }

    private void openSettingsFor(HudElement hudElement) {
        this.hudElement6 = hudElement;
        this.hudElement7 = hudElement;
        this.hudElement8 = null;
        this.hudModeSetting = null;
        this.hudModeSetting2 = null;
        this.orDefault4 = 0.0F;
        this.reveal2 = 0.0F;
        this.hudTextSetting = null;
        this.width7 = this.settingsPanelWidth(hudElement);
        float width = this.width7;
        float f1 = this.estimatedSettingsHeight(hudElement);
        float width2 = this.width5;
        float width3 = this.width6;
        boolean flagx = width2 + width > (float)this.width - 6.0F;
        boolean flag1 = width3 + f1 > (float)this.height - 6.0F;
        float f4 = flagx ? width2 - width : width2;
        float f5 = flag1 ? width3 - f1 : width3;
        this.floatValue28 = 0.0F;
        this.floatValue29 = flag1 ? 1.0F : -1.0F;
        this.floatValue20 = Math.clamp(f4, 6.0F, Math.max(6.0F, (float)this.width - width - 6.0F));
        this.floatValue22 = f5;
        this.floatValue21 = Math.clamp(f5, 6.0F, Math.max(6.0F, (float)this.height - f1 - 6.0F));
        this.floatValue26 = Math.clamp(width2 - this.floatValue20, 0.0F, width);
        this.floatValue27 = Math.clamp(width3 - this.floatValue21, 0.0F, f1);
        UiSounds.play(UiSounds.Mode_b.OPEN);
    }

    private void drawElementListPanel(DrawContext context, int width, int width2, float frameDelta, float getAlpha) {
        HudContext hud = HudLayout.context();
        float x = this.floatValue;
        float y = this.floatValue2;
        float f2 = 22.0F + (float)TEXTS.length * 20.0F + 8.0F;
        float getAlpha2 = getAlpha;
        float f4 = this.flag ? 0.9F + 0.1F * this.floatValue40 : 0.95F + 0.05F * getAlpha;
        float getAlpha3 = hud.getAlpha;
        hud.getAlpha = getAlpha;
        pushScaleAround(context, x + this.floatValue37, y + this.floatValue38, f4, 0.0F, 0.0F);
        float height = (float)TEXTS.length * 20.0F + 8.0F;
        float y2 = y + 20.0F + 2.0F;
        drawPanelShadow(context, x + this.width8 - 20.0F, y, 20.0F, 20.0F, getAlpha);
        drawPanelShadow(context, x, y, this.width8 - 20.0F - 2.0F, 20.0F, getAlpha);
        drawPanelShadow(context, x, y2, this.width8, height, getAlpha);
        PieceStyle.Cell cell = new PieceStyle.Cell();
        cell.x = x + this.width8 - 20.0F;
        cell.y = y;
        cell.w = 20.0F;
        cell.h = 20.0F;
        cell.align = 2;
        cell.fill = PieceStyle.editorFill();
        cell.pad = 0.0F;
        cell.iconR2 = PieceStyle.Icon.lucide(57793, 12.0F, PieceStyle.A());
        cell.iw = 12.0F;
        PieceStyle.editorPanel(context, hud, cell.x, y, 20.0F, 20.0F, 8.0F, getAlpha);
        PieceStyle.el(context, hud, cell);
        PieceStyle.Cell cell2 = new PieceStyle.Cell();
        cell2.x = x;
        cell2.y = y;
        cell2.w = this.width8 - 20.0F - 2.0F;
        cell2.h = 20.0F;
        cell2.text = "HUD Elements";
        cell2.fontSize = 13.0F;
        cell2.bold = true;
        cell2.fill = PieceStyle.editorFill();
        cell2.padL = 8.0F;
        PieceStyle.editorPanel(context, hud, cell2.x, y, cell2.w, 20.0F, 8.0F, getAlpha);
        PieceStyle.el(context, hud, cell2);
        PieceStyle.editorPanel(context, hud, x, y2, this.width8, height, 8.0F, getAlpha);
        PieceStyle.rr(context, x, y2, this.width8, height, 8.0F, PieceStyle.editorFill(), getAlpha);

        for (int i = 0; i < TEXTS.length; i++) {
            String text = TEXTS[i][0];
            String s1 = TEXTS[i][1];
            HudModule hudModule = HudModules.byId(s1);
            HudBooleanSetting hudBooleanSetting = watermarkDockToggle(s1);
            boolean flagx = hudModule != null && hudModule.isEnabled() || hudBooleanSetting != null && hudBooleanSetting.isOn();
            float f8 = flagx ? 1.0F : 0.0F;
            float f9 = approachLinear(this.map3.getOrDefault(s1, f8), f8, frameDelta, 0.24F);
            this.map3.put(s1, f9);
            float progress = easeIos(f9);
            float f11 = easeIosClamped(this.orDefault5 * 1.6F - (float)Math.min(i, 13) * 0.045F);
            float getAlpha4 = getAlpha2 * f11;
            float y3 = y2 + 4.0F + (float)i * 20.0F + (1.0F - f11) * 6.0F;
            hud.getAlpha = getAlpha4;
            boolean flag1 = this.flag
                && (float)width >= this.floatValue + 3.0F
                && (float)width <= this.floatValue + this.width8 - 3.0F
                && (float)width2 >= y3
                && (float)width2 <= y3 + 20.0F;
            float alpha = approachExp(this.map4.getOrDefault(s1, 0.0F), flag1 ? 1.0F : 0.0F, frameDelta, 12.0F);
            this.map4.put(s1, alpha);
            PieceStyle.Cell cell3 = new PieceStyle.Cell();
            cell3.x = x + 3.0F;
            cell3.y = y3;
            cell3.w = this.width8 - 6.0F;
            cell3.h = 20.0F;
            cell3.r = 5.0F;
            cell3.text = text;
            cell3.color = HudColors.lerp(PieceStyle.offColor(), PieceStyle.txtColor(), progress);
            cell3.fontSize = 12.0F;
            cell3.padL = 8.0F + alpha;
            if (alpha > 0.01F) {
                cell3.fill = HudColors.fade(352321535, alpha);
            }

            PieceStyle.el(context, hud, cell3);
            float width3 = 16.0F;
            float height2 = 9.0F;
            float x2 = x + this.width8 - 6.0F - width3 - 4.0F;
            float y4 = y3 + (20.0F - height2) / 2.0F;
            PieceStyle.rr(context, x2, y4, width3, height2, height2 / 2.0F, -14012868, getAlpha4);
            PieceStyle.rr(context, x2, y4, width3, height2, height2 / 2.0F, PieceStyle.A(), getAlpha4 * Math.clamp(progress, 0.0F, 1.0F));
            if (progress > 0.05F) {
                HudDraw.border(context, x2 - 0.5F, y4 - 0.5F, width3 + 1.0F, height2 + 1.0F, Corners.round(height2 / 2.0F), 1.0F, PieceStyle.A(), 0.3F * progress * getAlpha4);
            }

            float radius = 3.0F;
            float f20 = width3 - radius * 2.0F - 2.4F;
            float f21 = (float)Math.sin((double)f9 * Math.PI) * 1.8F;
            float width4 = radius * 2.0F + f21;
            float height3 = radius * 2.0F;
            float x3 = x2 + 1.2F + f20 * progress - f21 * (f8 > 0.5F ? 0.3F : 0.7F);
            float y5 = y4 + (height2 - height3) / 2.0F;
            PieceStyle.rr(context, x3, y5, width4, height3, radius, PieceStyle.knobColor(progress), getAlpha4);
            hud.getAlpha = getAlpha2;
        }

        context.getMatrices().popMatrix();
        hud.getAlpha = getAlpha3;
    }

    public static void attachChat(int width, int height) {
        if (chat == null) {
            if (Panic.isPanicActive()) {
                return;
            }

            chat = new HudEditorScreen();
        }

        chat.init(width, height);
    }

    private void computeSnapLines(float bound, float bound2, float var3, float var4) {
        float f = 6.0F;

        for (HudElement watermark : HudLayout.elements()) {
            if (this.isDropTarget(watermark)) {
                float[] bounds = watermark.bounds();
                int i = SnapEdges.entrySide(this.bound, this.bound2, bound, bound2, bounds, 8.0F);
                if (i == 1 && bounds[0] - f - bound >= 0.0F) {
                    this.bound = bounds[0] - f - bound;
                    this.floatValue13 = bounds[0] - f / 2.0F;
                    this.flag3 = false;
                } else if (i == 2 && bounds[0] + bounds[2] + f <= var3) {
                    this.bound = bounds[0] + bounds[2] + f;
                    this.floatValue13 = bounds[0] + bounds[2] + f / 2.0F;
                    this.flag3 = false;
                } else if (i == 3 && bounds[1] - f - bound2 >= 0.0F) {
                    this.bound2 = bounds[1] - f - bound2;
                    this.floatValue14 = bounds[1] - f / 2.0F;
                    this.flag4 = false;
                } else if (i == 4 && bounds[1] + bounds[3] + f <= var4) {
                    this.bound2 = bounds[1] + bounds[3] + f;
                    this.floatValue14 = bounds[1] + bounds[3] + f / 2.0F;
                    this.flag4 = false;
                }
            }
        }
    }

    private boolean isOverElementList(double width, double width2) {
        if (!this.flag) {
            return false;
        } else {
            float f = 22.0F + (float)TEXTS.length * 20.0F + 8.0F;
            return width >= (double)this.floatValue
                && width <= (double)(this.floatValue + this.width8)
                && width2 >= (double)this.floatValue2
                && width2 <= (double)(this.floatValue2 + f);
        }
    }

    private boolean isDropTarget(HudElement watermark) {
        return watermark != this.watermark && isDraggable(watermark) && HudLayout.displacedFrom(watermark) == null;
    }

    private static float elementListWidth() {
        HudContext context = HudLayout.context();
        float f = Math.max(126.0F, 38.0F + PieceStyle.measureText(context, "HUD Elements", 13.0F, true));

        for (String[] text : TEXTS) {
            f = Math.max(f, 33.0F + PieceStyle.measureText(context, text[0], 12.0F, false) + 16.0F);
        }

        return f;
    }

    private boolean handleTextInputKey(KeyInput keyInput) {
        int i = keyInput.key();
        if (i != 257 && i != 335 && i != 256) {
            boolean flagx = switch (i) {
                case 86 -> keyInput.hasCtrlOrCmd() && this.textInput.insert(MinecraftClient.getInstance().keyboard.getClipboard());
                case 259 -> this.textInput.backspace(keyInput.hasCtrlOrCmd());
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

    private boolean clickElement(HudElement watermark, double width, double width2) {
        float[] bounds = watermark.bounds();
        if (Unnamed_Da.inside(width, width2, bounds) && !isOnResizeGrip(watermark, width, width2)) {
            if (watermark instanceof MusicModule && MusicModule.handleClick(width, width2, 0)) {
                return true;
            }

            PieceLayout pieceLayout = watermark.pieceLayout();
            if (pieceLayout != null) {
                PieceLayout.NearestRow nearestRow = pieceLayout.pieceAt(width, width2, true);
                if (nearestRow != null) {
                    String s = nearestRow.key();
                    boolean splitAll;
                    if (s.startsWith("sep:row") && s.length() > 7) {
                        splitAll = pieceLayout.toggleGap(Integer.parseInt(s.substring(7)));
                    } else {
                        switch (s) {
                            case "sep:header":
                                splitAll = pieceLayout.toggleHeaderMerged();
                                break;
                            case "sep:block":
                                splitAll = pieceLayout.toggleHeaderFused();
                                break;
                            case "sep:row":
                                splitAll = pieceLayout.toggleRowMerged();
                                break;
                            case "sep:all":
                                splitAll = pieceLayout.splitAll();
                                break;
                            case "sep:text":
                                splitAll = pieceLayout.toggleTextSeparated();
                                break;
                            default:
                                splitAll = pieceLayout.toggleMerged();
                        }
                    }

                    if (splitAll) {
                        UiSounds.play(UiSounds.Mode_b.CLICK);
                        return true;
                    }
                }

                PieceLayout.NearestRow nearestRow2 = pieceLayout.pieceAt(width, width2, false);
                if (nearestRow2 != null && pieceLayout.draggable(nearestRow2.key())) {
                    this.watermark3 = watermark;
                    this.text2 = nearestRow2.key();
                    this.nearestRow = nearestRow2;
                    PieceLayout.NearestRow nearestRow3 = pieceLayout.reordersRows() ? pieceLayout.rowAt(width, width2) : null;
                    this.text = nearestRow3 == null ? null : nearestRow3.key();
                    this.width3 = (float)width;
                    this.width4 = (float)width2;
                    this.booleanValue = null;
                }
            }
        } else if (isOnResizeGrip(watermark, width, width2)) {
            this.watermark2 = watermark;
            this.floatValues = (float[])bounds.clone();
            this.width2 = (float)width;
            this.scaleFactor = watermark.scaleFactor();
            this.scaleFactor2 = this.scaleFactor;
            HudLayout.setResizing(watermark);
            UiSounds.play(UiSounds.Mode_b.CLICK);
            return true;
        }

        this.watermark4 = watermark;
        this.floatValue7 = (float)width - bounds[0];
        this.floatValue8 = (float)width2 - bounds[1];
        UiSounds.play(UiSounds.Mode_b.CLICK);
        return true;
    }

    private static String currentOptionLabel(HudModeSetting hudModeSetting) {
        return hudModeSetting.getName((Enum)hudModeSetting.get());
    }

    private static float toFramebufferPixels(double width) {
        return (float)(width * (double)MinecraftClient.getInstance().getWindow().getScaleFactor() / 2.0);
    }

    private void finishDrag(Click click) {
        HudElement watermark = this.watermark;
        boolean flagx = (click.buttonInfo().modifiers() & 1) != 0;
        WatermarkModule watermarkModule = flagx ? this.dockTargetAt(click.x(), click.y()) : null;
        if (watermarkModule != null) {
            watermarkModule.dock(watermark);
            watermarkModule.kick(12.0);
            UiSounds.play(UiSounds.Mode_b.TOGGLE_OFF);
        } else if (isDraggable(watermark)) {
            if (watermark instanceof LyricsModule lyricsModule) {
                lyricsModule.underWatermark.setter(Boolean.valueOf(false));
            }

            float[] bounds = watermark.bounds();
            float bound = Math.clamp(this.bound, 0.0F, Math.max(0.0F, (float)this.width - bounds[2]));
            float bound2 = Math.clamp(this.bound2, 0.0F, Math.max(0.0F, (float)this.height - bounds[3]));
            float[] afloat = SnapEdges.nearestFree(
                bound, bound2, bounds[2], bounds[3], this.snapTargetsFor(watermark), 6.0F, (float)this.width, (float)this.height, SnapEdges.Data_w.EVEN, 0
            );
            HudLayout.placeAt(watermark, afloat[0], afloat[1], bounds[2], bounds[3], (float)this.width, (float)this.height);
            watermark.snapPosition(bound, bound2);
            HudLayout.commitLater(watermark);
        }

        this.floatValue13 = Float.NaN;
        this.floatValue14 = Float.NaN;
        HudLayout.endDrag();
        this.watermark = null;
    }

    private static void drawPanelShadow(DrawContext context, float x, float y, float width, float height, float getAlpha) {
        if (!PieceStyle.isGlass() && !(getAlpha <= 0.01F)) {
            HudDraw.shadow(context, x, y, width, height, Corners.round(8.0F), Shadow.soft(1493172224, 16.0F, 5.0F), getAlpha);
        }
    }

    private float settingsPanelHeight() {
        return 22.0F + settingsContentHeight(this.visibleSettingRows());
    }

    private static void setModeValue(HudModeSetting hudModeSetting, Enum oenum) {
        hudModeSetting.setter(oenum);
    }

    private static String ellipsize(HudContext hud, String name, float size, boolean bold, float var4) {
        if (PieceStyle.measureText(hud, name, size, bold) <= var4) {
            return name;
        } else {
            String name2 = name;

            while (name2.length() > 1 && PieceStyle.measureText(hud, name2 + "...", size, bold) > var4) {
                name2 = name2.substring(0, name2.length() - 1);
            }

            return name2.stripTrailing() + "...";
        }
    }

    private static float settingControlWidth(HudContext hud, HudSetting<?> ownSetting) {
        if (!(ownSetting instanceof HudModeSetting ownSetting2)) {
            if (ownSetting instanceof HudNumberSetting hudNumberSetting) {
                return 58.0F + Math.max(26.0F, PieceStyle.measureText(hud, hudNumberSetting.format(), 12.0F, false));
            } else {
                return ownSetting instanceof HudTextSetting ? 70.0F : 16.0F;
            }
        } else {
            float f = 0.0F;

            for (Enum oenum : ownSetting2.friendlyFlags()) {
                f = Math.max(f, PieceStyle.measureText(hud, optionLabel(ownSetting2, oenum), 12.0F, false));
            }

            return f + 12.0F;
        }
    }

    private boolean isOverSettingsPanel(double width, double width2) {
        return this.hudElement6 != null
            && width >= (double)this.floatValue20
            && width <= (double)(this.floatValue20 + this.width7)
            && width2 >= (double)this.floatValue21
            && width2 <= (double)(this.floatValue21 + this.settingsPanelHeight());
    }

    private boolean clickSettingsPanel(double width, double width2) {
        float f = this.floatValue21 + 20.0F + 2.0F;

        for (HudEditorScreen.Data_cd visibleSettingRow : this.visibleSettingRows()) {
            float f1 = f + visibleSettingRow.y();
            if (!(visibleSettingRow.reveal() < 0.9F)
                && !(width < (double)(this.floatValue20 + 3.0F))
                && !(width > (double)(this.floatValue20 + this.width7 - 3.0F))
                && !(width2 < (double)f1)
                && !(width2 > (double)(f1 + 20.0F))) {
                HudSetting hudSetting = visibleSettingRow.setting();
                Enum oenum = visibleSettingRow.option();
                this.hudTextSetting = null;
                if (oenum != null && hudSetting instanceof HudModeSetting hudModeSetting) {
                    setModeValue(hudModeSetting, oenum);
                    if (this.hudElement7 != null && this.hudElement7.pieceLayout() != null) {
                        this.hudElement7.pieceLayout().onSettingChanged(hudModeSetting);
                    }

                    this.hudModeSetting = null;
                    UiSounds.play(UiSounds.Mode_b.CLICK);
                } else if (hudSetting instanceof HudTextSetting hudTextSetting) {
                    this.hudTextSetting = hudTextSetting;
                    this.textInput = new TextInput(hudTextSetting.maxLength());
                    this.textInput.setter(hudTextSetting.get());
                    UiSounds.play(UiSounds.Mode_b.CLICK);
                } else if (hudSetting instanceof HudBooleanSetting hudBooleanSetting) {
                    hudBooleanSetting.toggle();
                    if (this.hudElement7 != null && this.hudElement7.pieceLayout() != null) {
                        this.hudElement7.pieceLayout().onSettingChanged(hudBooleanSetting);
                    }

                    UiSounds.play(hudBooleanSetting.isOn() ? UiSounds.Mode_b.TOGGLE_ON : UiSounds.Mode_b.TOGGLE_OFF);
                } else if (hudSetting instanceof HudModeSetting hudModeSetting2) {
                    this.hudModeSetting = this.hudModeSetting == hudModeSetting2 ? null : hudModeSetting2;
                    UiSounds.play(this.hudModeSetting == null ? UiSounds.Mode_b.CLOSE : UiSounds.Mode_b.OPEN);
                } else if (hudSetting instanceof HudNumberSetting hudNumberSetting) {
                    this.hudNumberSetting = hudNumberSetting;
                    this.dragSlider(width);
                }

                return true;
            }
        }

        return this.isOverSettingsPanel(width, width2);
    }

    private float sliderLeft() {
        return this.floatValue20 + this.width7 - 10.0F - 52.0F;
    }

    private List<HudEditorScreen.Data_cd> visibleSettingRows() {
        ArrayList<HudEditorScreen.Data_cd> list = new ArrayList<>();
        if (this.hudElement7 == null) {
            return list;
        }
        float y = 4.0F;
        for (HudSetting<?> setting : this.hudElement7.ownSettings()) {
            if (isEditableSetting(setting)) {
                list.add(new HudEditorScreen.Data_cd(setting, null, y, 1.0F));
                y += 20.0F;
                if (setting == this.hudModeSetting2 && this.reveal2 > 0.001F) {
                    for (Enum<?> friendlyFlag : this.hudModeSetting2.friendlyFlags()) {
                        list.add(new HudEditorScreen.Data_cd(setting, friendlyFlag, y, this.reveal2));
                        y += 20.0F * this.reveal2;
                    }
                }
            }
        }
        return list;
    }

    private static boolean hasEditableSettings(HudElement hudElement) {
        return hudElement != null && hudElement.ownSettings().stream().anyMatch(HudEditorScreen::isEditableSetting);
    }

    private float settingsPanelWidth(HudElement hudElement) {
        HudContext hud = HudLayout.context();
        float f = 38.0F + PieceStyle.measureText(hud, hudElement.name(), 13.0F, true);

        for (HudSetting ownSetting : hudElement.ownSettings()) {
            if (isEditableSetting(ownSetting)) {
                f = Math.max(f, 33.0F + PieceStyle.measureText(hud, ownSetting.name(), 12.0F, false) + settingControlWidth(hud, ownSetting));
            }
        }

        return Math.clamp(f, 150.0F, 240.0F);
    }

    private void closeSettings() {
        this.hudTextSetting = null;
        if (this.hudElement6 != null) {
            this.hudElement6 = null;
            UiSounds.play(UiSounds.Mode_b.CLOSE);
        }
    }

    private void applyResize(double width, double width2) {
        float[] bounds = this.watermark.bounds();
        float bound = bounds[2];
        float bound2 = bounds[3];
        float f2 = Math.max(0.0F, (float)this.width - bound);
        float f3 = Math.max(0.0F, (float)this.height - bound2);
        float clamped = Math.clamp((float)width - this.floatValue7, 0.0F, f2);
        float clamped2 = Math.clamp((float)width2 - this.floatValue8, 0.0F, f3);
        float f6 = ((float)this.width - bound) / 2.0F;
        float f7 = ((float)this.height - bound2) / 2.0F;
        boolean flagx = this.flag3 || this.flag4 || !Float.isNaN(this.floatValue13) || !Float.isNaN(this.floatValue14);
        this.flag3 = f6 >= 0.0F && Math.abs(f6 - clamped) < 8.0F;
        this.flag4 = f7 >= 0.0F && Math.abs(f7 - clamped2) < 8.0F;
        this.floatValue13 = Float.NaN;
        this.floatValue14 = Float.NaN;
        this.bound = this.flag3 ? f6 : this.snapAxis(clamped, this.flag4 ? f7 : clamped2, bound, bound2, f2, true);
        this.bound2 = this.flag4 ? f7 : this.snapAxis(clamped2, this.bound, bound2, bound, f3, false);
        this.computeSnapLines(bound, bound2, f2, f3);
        if (!flagx && (this.flag3 || this.flag4 || !Float.isNaN(this.floatValue13) || !Float.isNaN(this.floatValue14))) {
            UiSounds.play(UiSounds.Mode_b.SLIDER, 1.2F);
        }

        HudLayout.previewDrag(this.watermark, this.bound, this.bound2);
    }

    private void dragSlider(double width) {
        double d0 = this.hudNumberSetting.get();
        this.hudNumberSetting.setNormalized(Math.clamp((width - (double)this.sliderLeft()) / 52.0, 0.0, 1.0));
        if (this.hudNumberSetting.get() != d0) {
            UiSounds.play(UiSounds.Mode_b.SLIDER, 0.85F + 0.35F * (float)this.hudNumberSetting.normalized());
        }
    }

    private float estimatedSettingsHeight(HudElement hudElement) {
        int count = 0;
        for (HudSetting<?> setting : hudElement.ownSettings()) {
            if (isEditableSetting(setting)) {
                count++;
                if (setting == this.hudModeSetting) {
                    count += this.hudModeSetting.friendlyFlags().length;
                }
            }
        }
        return 22.0F + (float)count * 20.0F + 8.0F;
    }

    private float snapAxis(float var1, float bound, float bound2, float bound3, float var5, boolean var6) {
        float f = 4.0F;
        float f1 = var1;
        float f2 = Float.NaN;
        float f3 = 6.0F;
        int i = var6 ? 0 : 1;
        int j = 1 - i;

        for (HudElement watermark : HudLayout.elements()) {
            if (this.isDropTarget(watermark)) {
                float[] bounds = watermark.bounds();
                float bound4 = bounds[i];
                float f5 = bound4 + bounds[i + 2];
                float bound5 = bounds[j];
                float f7 = bound5 + bounds[j + 2];
                boolean flagx = bound < f7 && bound + bound3 > bound5;
                if (!flagx || !(var1 < f5) || !(var1 + bound2 > bound4)) {
                    boolean flag1 = bound < f7 + 2.0F * f3 && bound + bound3 > bound5 - 2.0F * f3;
                    float[][] afloat1 = flagx
                        ? new float[][]{{f5 + f3, f5 + f3 / 2.0F}, {bound4 - f3 - bound2, bound4 - f3 / 2.0F}}
                        : (
                            flag1
                                ? new float[][]{{bound4, bound4}, {f5 - bound2, f5}, {f5 + f3, f5 + f3 / 2.0F}, {bound4 - f3 - bound2, bound4 - f3 / 2.0F}}
                                : new float[][]{{bound4, bound4}, {f5 - bound2, f5}}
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

    public boolean keyPressed(KeyInput keyInput) {
        if (this.hudTextSetting != null) {
            return this.handleTextInputKey(keyInput);
        } else {
            int i = keyInput.key();
            if (i == 82) {
                HudElement hudElement = this.hudElement6;
                PieceLayout pieceLayout = hudElement == null ? null : hudElement.pieceLayout();
                if (pieceLayout != null) {
                    for (HudSetting setting : pieceLayout.settings()) {
                        setting.clearCurrent();
                    }

                    UiSounds.play(UiSounds.Mode_b.TOGGLE_OFF);
                    return true;
                }
            }

            if (i == 256) {
                if (this.hudElement6 != null) {
                    this.closeSettings();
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

    public boolean charTyped(CharInput charInput) {
        if (this.hudTextSetting != null && charInput.isValidChar()) {
            if (this.textInput.insert(charInput.asString())) {
                this.hudTextSetting.setter(this.textInput.text());
            }

            return true;
        } else {
            return super.charTyped(charInput);
        }
    }

    public boolean mouseDragged(Click click, double var2, double var4) {
        if (click.button() != 0) {
            return super.mouseDragged(click, var2, var4);
        } else {
            double width = click.x();
            double width2 = click.y();
            if (this.hovered != null) {
                float f6 = toFramebufferPixels(width);
                float f7 = toFramebufferPixels(width2);
                Decorations.move(
                    this.hovered, f6 - this.floatValue35, f7 - this.floatValue36, toFramebufferPixels((double)this.width), toFramebufferPixels((double)this.height)
                );
                this.floatValue35 = f6;
                this.floatValue36 = f7;
                return true;
            } else if (this.hudNumberSetting != null) {
                this.dragSlider(width);
                return true;
            } else if (this.text2 != null && this.watermark3 != null) {
                float[] bounds = this.watermark3.bounds();
                if (this.watermark3 instanceof WatermarkModule watermarkModule && this.nearestRow != null && isOutside(bounds, width, width2, 14.0F)) {
                    HudElement watermark = watermarkModule.undock(this.text2);
                    if (watermark != null) {
                        this.beginSettleAnimation(watermark);
                        this.applyResize(width, width2);
                        return true;
                    }
                }

                PieceLayout pieceLayout = this.watermark3.pieceLayout();
                if (this.booleanValue == null) {
                    float deltaWidth = Math.abs((float)width - this.width3);
                    float deltaWidth2 = Math.abs((float)width2 - this.width4);
                    if (Math.max(deltaWidth, deltaWidth2) > 3.0F) {
                        this.booleanValue = Unnamed_Da.movesRow(width, width2, this.width3, this.width4);
                    }
                }

                boolean flagx = this.booleanValue != null && this.booleanValue;
                PieceLayout.NearestRow nearestRow = flagx && this.text != null ? pieceLayout.nearestRow(width2) : pieceLayout.pieceAt(width, width2, false);
                String s = flagx && this.text != null ? this.text : this.text2;
                if (flagx && this.text != null) {
                    pieceLayout.liftRow(this.text);
                } else {
                    pieceLayout.clearLift();
                }

                if (pieceLayout.place(s, (float)width, (float)width2, bounds, nearestRow, this.booleanValue)) {
                    long now = System.currentTimeMillis();
                    if (now - this.lastTime > 220L) {
                        this.lastTime = now;
                        UiSounds.play(UiSounds.Mode_b.CLICK);
                    }
                }

                return true;
            } else {
                if (this.watermark4 != null) {
                    this.watermark = this.watermark4;
                    this.watermark4 = null;
                }

                if (this.flag2) {
                    float f5 = 22.0F + (float)TEXTS.length * 20.0F + 8.0F;
                    this.floatValue = Math.clamp((float)width - this.floatValue3, 6.0F, Math.max(6.0F, (float)this.width - this.width8 - 6.0F));
                    this.floatValue2 = Math.clamp((float)width2 - this.floatValue4, 6.0F, Math.max(6.0F, (float)this.height - f5 - 6.0F));
                    return true;
                } else if (this.watermark2 != null) {
                    float deltaWidth = (float)width - this.width2;
                    float scaleFactor = this.scaleFactor * (1.0F + deltaWidth / Math.max(30.0F, this.floatValues[2]));
                    this.watermark2.setScale(Math.clamp(scaleFactor, 0.5F, 2.5F));
                    scaleFactor = this.watermark2.scaleFactor();
                    float f2 = scaleFactor / this.scaleFactor;
                    float bound = this.floatValues[2] * f2;
                    float bound2 = this.floatValues[3] * f2;
                    HudLayout.placeAt(this.watermark2, this.floatValues[0], this.floatValues[1], bound, bound2, (float)this.width, (float)this.height);
                    if (Math.abs(scaleFactor - this.scaleFactor2) >= 0.03F) {
                        UiSounds.play(UiSounds.Mode_b.SLIDER, 0.85F + 0.35F * (scaleFactor - 0.5F) / 2.0F);
                        this.scaleFactor2 = scaleFactor;
                    }

                    return true;
                } else if (this.watermark != null) {
                    this.applyResize(width, width2);
                    return true;
                } else {
                    return super.mouseDragged(click, var2, var4);
                }
            }
        }
    }

    public boolean mouseScrolled(double width, double width2, double var5, double var7) {
        HudElement watermark = this.watermark == null && this.watermark2 == null ? this.hoveredElementAt(width, width2) : null;
        if (watermark != null && var7 != 0.0) {
            float clamped = Math.clamp(watermark.scaleFactor() + (float)var7 * 0.05F, 0.5F, 3.0F);
            watermark.setScale(clamped);
            HudLayout.commitLater(watermark);
            UiSounds.play(UiSounds.Mode_b.SLIDER, 0.85F + 0.35F * (clamped - 0.5F) / 2.0F);
            return true;
        } else {
            Decorations.Hovered hovered = watermark == null && var7 != 0.0 && !this.flag ? this.decorationAt(width, width2) : null;
            if (hovered != null) {
                Decorations.resize(hovered, var7);
                Decorations.save();
                return true;
            } else {
                return super.mouseScrolled(width, width2, var5, var7);
            }
        }
    }

    public void renderBackground(DrawContext context, int var2, int var3, float var4) {
    }

    public boolean mouseClicked(Click click, boolean var2) {
        if (!this.flag5 && this.watermark == null && this.watermark2 == null && this.watermark3 == null) {
            HudLayout.commitNow();
            double width = click.x();
            double width2 = click.y();
            int i = click.button();
            float f = 22.0F + (float)TEXTS.length * 20.0F + 8.0F;
            if (this.hudElement6 != null) {
                if (this.isOverSettingsPanel(width, width2)) {
                    if (i == 0 && this.getAlpha > 0.3F) {
                        this.clickSettingsPanel(width, width2);
                    }

                    return true;
                } else {
                    HudElement hudElement = i == 1 ? topmostElementAt(width, width2, true, null) : null;
                    if (hudElement != null && hudElement != this.hudElement6 && hasEditableSettings(hudElement)) {
                        this.hudElement8 = hudElement;
                        this.width5 = (float)width;
                        this.width6 = (float)width2;
                        this.hudElement6 = null;
                        this.hudTextSetting = null;
                        return true;
                    } else {
                        this.closeSettings();
                        return true;
                    }
                }
            } else if (this.flag) {
                if (width >= (double)this.floatValue
                    && width <= (double)(this.floatValue + this.width8)
                    && width2 >= (double)this.floatValue2
                    && width2 <= (double)(this.floatValue2 + 20.0F)) {
                    if (i == 0) {
                        this.flag2 = true;
                        this.floatValue3 = (float)width - this.floatValue;
                        this.floatValue4 = (float)width2 - this.floatValue2;
                    }

                    return true;
                } else {
                    float f2 = this.floatValue2 + 20.0F + 2.0F;

                    for (int j = 0; j < TEXTS.length; j++) {
                        float f1 = f2 + 4.0F + (float)j * 20.0F;
                        if (width >= (double)(this.floatValue + 3.0F)
                            && width <= (double)(this.floatValue + this.width8 - 3.0F)
                            && width2 >= (double)f1
                            && width2 <= (double)(f1 + 20.0F)) {
                            if (i == 0) {
                                String s = TEXTS[j][1];
                                HudModule hudModule = HudModules.byId(s);
                                HudBooleanSetting hudBooleanSetting = watermarkDockToggle(s);
                                if (hudBooleanSetting != null) {
                                    hudBooleanSetting.toggle();
                                    UiSounds.play(hudBooleanSetting.isOn() ? UiSounds.Mode_b.TOGGLE_ON : UiSounds.Mode_b.TOGGLE_OFF);
                                } else if (hudModule != null) {
                                    hudModule.setState(!hudModule.isEnabled());
                                    UiSounds.play(hudModule.isEnabled() ? UiSounds.Mode_b.TOGGLE_ON : UiSounds.Mode_b.TOGGLE_OFF);
                                }
                            }

                            return true;
                        }
                    }

                    if (this.isOverElementList(width, width2)) {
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
                    HudElement watermark = topmostElementAt(width, width2, true, null);
                    if (watermark != null) {
                        return this.clickElement(watermark, width, width2);
                    }

                    Decorations.Hovered hovered = this.decorationAt(width, width2);
                    if (hovered != null) {
                        this.hovered = hovered;
                        this.floatValue35 = toFramebufferPixels(width);
                        this.floatValue36 = toFramebufferPixels(width2);
                        UiSounds.play(UiSounds.Mode_b.CLICK);
                        return true;
                    }
                }

                if (i == 1 && !this.flag && topmostElementAt(width, width2, true, null) == null) {
                    Decorations.Hovered name = this.decorationAt(width, width2);
                    if (name != null) {
                        Decorations.toggle(name);
                        Decorations.hover(null);
                        UiSounds.play(UiSounds.Mode_b.TOGGLE_OFF);
                        return true;
                    }
                }

                if (i == 1 && !this.flag) {
                    HudElement hudElement = topmostElementAt(width, width2, true, null);
                    if (hudElement != null) {
                        if (hasEditableSettings(hudElement)) {
                            this.width5 = (float)width;
                            this.width6 = (float)width2;
                            this.openSettingsFor(hudElement);
                        }

                        return true;
                    } else {
                        this.width8 = elementListWidth();
                        this.floatValue = Math.clamp((float)width, 6.0F, Math.max(6.0F, (float)this.width - this.width8 - 6.0F));
                        this.floatValue2 = Math.clamp((float)width2, 6.0F, Math.max(6.0F, (float)this.height - f - 6.0F));
                        this.floatValue37 = Math.clamp((float)width - this.floatValue, 0.0F, this.width8);
                        this.floatValue38 = Math.clamp((float)width2 - this.floatValue2, 0.0F, f);
                        this.flag = true;
                        UiSounds.play(UiSounds.Mode_b.OPEN);
                        return true;
                    }
                } else {
                    return super.mouseClicked(click, var2);
                }
            }
        } else {
            return true;
        }
    }

    public boolean mouseReleased(Click click) {
        if (click.button() != 0) {
            return super.mouseReleased(click);
        } else if (this.hovered != null) {
            this.hovered = null;
            Decorations.save();
            UiSounds.play(UiSounds.Mode_b.CLICK);
            return true;
        } else {
            boolean flagx = this.watermark != null || this.watermark2 != null || this.hudNumberSetting != null;
            if (this.watermark != null) {
                this.finishDrag(click);
            }

            if (this.watermark2 != null) {
                HudLayout.commitLater(this.watermark2);
            }

            if (this.watermark3 != null && this.watermark3.pieceLayout() != null) {
                this.watermark3.pieceLayout().clearLift();
            }

            this.hudNumberSetting = null;
            this.watermark3 = null;
            this.text2 = null;
            this.nearestRow = null;
            this.text = null;
            this.watermark4 = null;
            this.flag2 = false;
            this.flag3 = false;
            this.flag4 = false;
            this.watermark2 = null;
            HudLayout.setResizing(null);
            this.floatValues = null;
            if (flagx) {
                ConfigStorage.markDirty();
                if (Client.get() != null && Client.get().configManager() != null) {
                    Client.get().configManager().autoSave();
                }
            }

            return flagx || super.mouseReleased(click);
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_cd(HudSetting<?> setting, Enum<?> option, float y, float reveal) {
    }
}

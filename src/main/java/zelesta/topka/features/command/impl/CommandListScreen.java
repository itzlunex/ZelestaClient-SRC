package zelesta.topka.features.command.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.gui.screen.ChatScreen;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.settings.Setting;
import zelesta.topka.features.module.api.settings.impl.PositionSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.ScreenMouseClickEvent;
import zelesta.topka.other.manager.event_impl.ScreenMouseReleaseEvent;
import zelesta.topka.other.manager.rotation.Component;
import zelesta.topka.other.utils.IMinecraft;
import zelesta.topka.other.utils.animation.EasedAnimation;
import zelesta.topka.other.utils.other.Script;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Easings;
import zelesta.topka.other.utils.render.Unnamed_Ddm;
import zelesta.topka.other.utils.render.font.FontRegistry;

@Environment(EnvType.CLIENT)
public class CommandListScreen extends Component implements IMinecraft {
    private PositionSetting selected;
    private final Vector2f offset = new Vector2f();
    private final List<Module> modules = new CopyOnWriteArrayList<>();
    private final List<Module> draggable = new ArrayList<>();
    private int scannedModules = -1;
    public static List<CommandListScreen.Line> lines = new CopyOnWriteArrayList<>();
    private final Script script = new Script();
    private static final float FLOAT_VALUE = 8.0F;
    private static final float FLOAT_VALUE_2 = 5.0F;
    private final List<Float> guidesV = new CopyOnWriteArrayList<>();
    private final List<Float> guidesH = new CopyOnWriteArrayList<>();
    private final EasedAnimation gridAnim = new EasedAnimation();
    private final EasedAnimation guideVAlpha = new EasedAnimation();
    private final EasedAnimation guideHAlpha = new EasedAnimation();
    private final EasedAnimation guideVPos = new EasedAnimation();
    private final EasedAnimation guideHPos = new EasedAnimation();

    public Vector2f getOffset() {
        return this.offset;
    }

    public Script getScript() {
        return this.script;
    }

    public void post(Matrix3x2f var1) {
        this.script.update();
        Window window = mc.getWindow();
        float f = 2.0F;
        float f1 = (float)mc.getWindow().getScaleFactor();
        float f2 = f / f1;
        int i = (int)((float)mc.getWindow().getScaledWidth() / f2);
        int j = (int)((float)mc.getWindow().getScaledHeight() / f2);
        boolean flag = mc.currentScreen instanceof ChatScreen;
        if (!flag) {
            this.selected = null;
        }

        this.priv_aof();
        this.priv_bboe();
        boolean flag1 = flag && this.selected != null && this.selected.active;
        this.gridAnim.update();
        this.gridAnim.run(flag1 ? 1.0 : 0.0, 0.25, Easings.IOS, true);
        if (this.gridAnim.get() > 0.01F) {
            this.priv_moe(i, j, this.gridAnim.get());
        }

        this.guidesV.clear();
        this.guidesH.clear();
        boolean flag2 = InputUtil.isKeyPressed(mc.getWindow(), 342) || InputUtil.isKeyPressed(mc.getWindow(), 346);
        if (this.selected != null && this.selected.active) {
            float f3 = (float)(mc.mouse.getX() / 2.0);
            float f4 = (float)(mc.mouse.getY() / 2.0);
            float f5 = f3 + this.offset.x;
            float f6 = f4 + this.offset.y;
            if (!this.selected.lockX) {
                this.selected.targetPosition.x = f5;
            }

            this.selected.targetPosition.y = f6;
            lines.clear();
            if (!flag2) {
                this.priv_yoe();
            }

            this.priv_aaoe(i, j);
        }

        if (this.gridAnim.get() > 0.01F) {
            String s = "ALT: free movement";
            FontRegistry.sf_bold
                .draw(
                    s,
                    (float)i / 2.0F - FontRegistry.sf_bold.getWidth(s, 15.0F) / 2.0F,
                    (float)j / 2.0F + 120.0F,
                    15.0F,
                    ColorUtil.getColor(255, 0.3F * this.gridAnim.get())
                );
        }

        this.priv_loe();
        this.priv_noe(i, j, this.gridAnim.get());
    }

    public EasedAnimation getGuideHPos() {
        return this.guideHPos;
    }

    public PositionSetting getSelected() {
        return this.selected;
    }

    public int getScannedModules() {
        return this.scannedModules;
    }

    public EasedAnimation getGridAnim() {
        return this.gridAnim;
    }

    public EasedAnimation getGuideVAlpha() {
        return this.guideVAlpha;
    }

    public List<Module> getDraggable() {
        return this.draggable;
    }

    public EasedAnimation getGuideHAlpha() {
        return this.guideHAlpha;
    }

    public EasedAnimation getGuideVPos() {
        return this.guideVPos;
    }

    public List<Module> getModules() {
        return this.modules;
    }

    public static boolean isHover(double var0, double var2, double var4, double var6, double var8, double var10) {
        return var0 >= var4 && var0 <= var4 + var8 && var2 >= var6 && var2 <= var6 + var10;
    }

    private void priv_bboe() {
        this.modules.forEach(var1 -> var1.getSettings().forEach(var1x -> {
                if (var1x instanceof PositionSetting positionsetting) {
                    positionsetting.animationX.update();
                    positionsetting.animationY.update();
                    if (this.script.isFinished()) {
                        positionsetting.animationX.run((double)positionsetting.targetPosition.x, 0.16, Easings.IOS, true);
                        positionsetting.animationY.run((double)positionsetting.targetPosition.y, 0.16, Easings.IOS, true);
                    }
                }
            }));
    }

    private void priv_aaoe(int var1, int var2) {
        for (Module module : this.modules) {
            for (Setting setting : module.getSettings()) {
                if (setting instanceof PositionSetting) {
                    PositionSetting positionsetting = (PositionSetting)setting;
                    if (positionsetting.active) {
                        positionsetting.position.x = (float)positionsetting.animationX.getValue();
                        positionsetting.position.y = (float)positionsetting.animationY.getValue();
                        positionsetting.position.x = Math.max(0.0F, Math.min((float)var1 - positionsetting.size.x, positionsetting.position.x));
                        positionsetting.position.y = Math.max(0.0F, Math.min((float)var2 - positionsetting.size.y, positionsetting.position.y));
                        positionsetting.targetPosition.x = Math.max(0.0F, Math.min((float)var1 - positionsetting.size.x, positionsetting.targetPosition.x));
                        positionsetting.targetPosition.y = Math.max(0.0F, Math.min((float)var2 - positionsetting.size.y, positionsetting.targetPosition.y));
                    }
                }
            }
        }
    }

    public List<Float> getGuidesH() {
        return this.guidesH;
    }

    private void priv_moe(int var1, int var2, float var3) {
        int i = ColorUtil.getColor(255, 255, 255, (int)(16.0F * var3));
        int j = ColorUtil.getColor(255, 255, 255, (int)(34.0F * var3));
        int k = 0;

        for (float f = 0.0F; f <= (float)var1; k++) {
            Unnamed_Ddm.Inner_fn.rect(f, 0.0F, 0.5F, (float)var2, k % 5 == 0 ? j : i);
            f += 8.0F;
        }

        k = 0;

        for (float f1 = 0.0F; f1 <= (float)var2; k++) {
            Unnamed_Ddm.Inner_fn.rect(0.0F, f1, (float)var1, 0.5F, k % 5 == 0 ? j : i);
            f1 += 8.0F;
        }

        int l = ColorUtil.getColor(255, 120, 170, (int)(70.0F * var3));
        Unnamed_Ddm.Inner_fn.rect((float)var1 / 2.0F, 0.0F, 0.6F, (float)var2, l);
        Unnamed_Ddm.Inner_fn.rect(0.0F, (float)var2 / 2.0F, (float)var1, 0.6F, l);
    }

    public Vector2f getMouse(double var1, double var3) {
        return new Vector2f((float)(var1 * (double)mc.getWindow().getScaleFactor() / 2.0), (float)(var3 * (double)mc.getWindow().getScaleFactor() / 2.0));
    }

    private void priv_loe() {
        boolean flag = !this.guidesV.isEmpty();
        boolean flag1 = !this.guidesH.isEmpty();
        this.guideVAlpha.update();
        this.guideHAlpha.update();
        this.guideVPos.update();
        this.guideHPos.update();
        if (flag) {
            float f = this.guidesV.get(0);
            if (this.guideVAlpha.get() <= 0.01F) {
                this.guideVPos.set((double)f);
            } else {
                this.guideVPos.run((double)f, 0.15, Easings.IOS, true);
            }
        }

        if (flag1) {
            float f1 = this.guidesH.get(0);
            if (this.guideHAlpha.get() <= 0.01F) {
                this.guideHPos.set((double)f1);
            } else {
                this.guideHPos.run((double)f1, 0.15, Easings.IOS, true);
            }
        }

        this.guideVAlpha.run(flag ? 1.0 : 0.0, 0.2, Easings.IOS, true);
        this.guideHAlpha.run(flag1 ? 1.0 : 0.0, 0.2, Easings.IOS, true);
    }

    private void priv_yoe() {
        float f = this.selected.targetPosition.x;
        float f1 = this.selected.targetPosition.y;
        float f2 = this.selected.size.x;
        float f3 = this.selected.size.y;
        float[] afloat = new float[]{f, f + f2 / 2.0F, f + f2};
        float[] afloat1 = new float[]{f1, f1 + f3 / 2.0F, f1 + f3};
        Float f4 = null;
        float f5 = 5.0F;
        float f6 = 0.0F;
        Float f7 = null;
        float f8 = 5.0F;
        float f9 = 0.0F;

        for (Module module : this.modules) {
            for (Setting setting : module.getSettings()) {
                if (setting instanceof PositionSetting positionsetting && positionsetting != this.selected && positionsetting.active) {
                    float[] afloat2 = new float[]{
                        positionsetting.position.x,
                        positionsetting.position.x + positionsetting.size.x / 2.0F,
                        positionsetting.position.x + positionsetting.size.x
                    };
                    float[] afloat3 = new float[]{
                        positionsetting.position.y,
                        positionsetting.position.y + positionsetting.size.y / 2.0F,
                        positionsetting.position.y + positionsetting.size.y
                    };

                    for (float f10 : afloat2) {
                        for (float f11 : afloat) {
                            float f12 = Math.abs(f11 - f10);
                            if (f12 < f5) {
                                f5 = f12;
                                f4 = f + (f10 - f11);
                                f6 = f10;
                            }
                        }
                    }

                    for (float f13 : afloat3) {
                        for (float f14 : afloat1) {
                            float f15 = Math.abs(f14 - f13);
                            if (f15 < f8) {
                                f8 = f15;
                                f7 = f1 + (f13 - f14);
                                f9 = f13;
                            }
                        }
                    }
                }
            }
        }

        if (!this.selected.lockX) {
            if (f4 != null) {
                this.selected.targetPosition.x = f4;
                this.guidesV.add(f6);
            } else {
                this.selected.targetPosition.x = (float)Math.round(f / 8.0F) * 8.0F;
            }
        }

        if (f7 != null) {
            this.selected.targetPosition.y = f7;
            this.guidesH.add(f9);
        } else {
            this.selected.targetPosition.y = (float)Math.round(f1 / 8.0F) * 8.0F;
        }
    }

    public List<Float> getGuidesV() {
        return this.guidesV;
    }

    private void priv_aof() {
        int i = Client.get().moduleManager().size();
        if (i != this.scannedModules) {
            this.scannedModules = i;
            this.draggable.clear();

            for (Module module : Client.get().moduleManager().values()) {
                if (module.getSettings().stream().anyMatch(var0 -> var0 instanceof PositionSetting)) {
                    this.draggable.add(module);
                }
            }
        }

        for (Module module1 : this.draggable) {
            if (!module1.isEnabled()) {
                this.modules.remove(module1);
            } else if (!this.modules.contains(module1)) {
                this.modules.add(module1);
            }
        }
    }

    private void priv_noe(int var1, int var2, float var3) {
        if (!(var3 <= 0.01F)) {
            float f = this.guideVAlpha.get() * var3;
            float f1 = this.guideHAlpha.get() * var3;
            if (f > 0.01F) {
                int i = ColorUtil.getColor(255, 120, 200, (int)(200.0F * f));
                Unnamed_Ddm.Inner_fn.rect(this.guideVPos.get() - 0.3F, 0.0F, 0.6F, (float)var2, i);
            }

            if (f1 > 0.01F) {
                int j = ColorUtil.getColor(255, 120, 200, (int)(200.0F * f1));
                Unnamed_Ddm.Inner_fn.rect(0.0F, this.guideHPos.get() - 0.3F, (float)var1, 0.6F, j);
            }
        }
    }

    @Subscribe
    public void onEvent(ScreenMouseClickEvent var1) {
        if (var1.getKey() == 0 && var1.getScreen() instanceof ChatScreen) {
            for (Module module : this.modules) {
                for (Setting setting : module.getSettings()) {
                    if (setting instanceof PositionSetting) {
                        PositionSetting positionsetting = (PositionSetting)setting;
                        if (positionsetting.active) {
                            Vector2f vector2f = positionsetting.position;
                            Vector2f vector2f1 = positionsetting.size;
                            Vector2f vector2f2 = this.getMouse((double)((float)var1.getMouseX()), (double)((float)var1.getMouseY()));
                            double d0 = (double)vector2f2.x;
                            double d1 = (double)vector2f2.y;
                            if (!positionsetting.active) {
                                return;
                            }

                            if (!positionsetting.structure && isHover(d0, d1, (double)vector2f.x, (double)vector2f.y, (double)vector2f1.x, (double)vector2f1.y)
                                )
                             {
                                this.selected = positionsetting;
                                this.offset.set((double)vector2f.x - d0, (double)vector2f.y - d1);
                            }
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onEvent(ScreenMouseReleaseEvent var1) {
        if (this.selected != null) {
            PositionSetting positionsetting = this.selected;
            this.script.cleanup().addTickStep(0, () -> {
                positionsetting.targetPosition.set(positionsetting.position);
                if (this.selected == positionsetting) {
                    this.selected = null;
                }
            }, () -> positionsetting.animationX.isFinished() && positionsetting.animationY.isFinished());
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Direction {
        VERTICAL,
        HORIZONTAL;
    }

    @Environment(EnvType.CLIENT)
    public static class Line {
        public float position;
        public float distance;
        public CommandListScreen.Direction direction;
        public boolean center;
        public boolean right;
        public boolean left;

        public Line(float var1, float var2, CommandListScreen.Direction var3, boolean var4, boolean var5, boolean var6) {
            this.position = var1;
            this.distance = var2;
            this.direction = var3;
            this.center = var4;
            this.right = var5;
            this.left = var6;
        }
    }
}

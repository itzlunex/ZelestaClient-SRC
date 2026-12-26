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

    public void post(Matrix3x2f matrices) {
        this.script.update();
        Window window = mc.getWindow();
        float f = 2.0F;
        float scaleFactor = (float)mc.getWindow().getScaleFactor();
        float f2 = f / scaleFactor;
        int halfFramebufferWidth = (int)((float)mc.getWindow().getScaledWidth() / f2);
        int halfFramebufferHeight = (int)((float)mc.getWindow().getScaledHeight() / f2);
        boolean flag = mc.currentScreen instanceof ChatScreen;
        if (!flag) {
            this.selected = null;
        }

        this.refreshModules();
        this.updateAnimations();
        boolean flag1 = flag && this.selected != null && this.selected.active;
        this.gridAnim.update();
        this.gridAnim.run(flag1 ? 1.0 : 0.0, 0.25, Easings.IOS, true);
        if (this.gridAnim.get() > 0.01F) {
            this.drawGrid(halfFramebufferWidth, halfFramebufferHeight, this.gridAnim.get());
        }

        this.guidesV.clear();
        this.guidesH.clear();
        boolean flag2 = InputUtil.isKeyPressed(mc.getWindow(), 342) || InputUtil.isKeyPressed(mc.getWindow(), 346);
        if (this.selected != null && this.selected.active) {
            float halfX = (float)(mc.mouse.getX() / 2.0);
            float halfY = (float)(mc.mouse.getY() / 2.0);
            float x = halfX + this.offset.x;
            float y = halfY + this.offset.y;
            if (!this.selected.lockX) {
                this.selected.targetPosition.x = x;
            }

            this.selected.targetPosition.y = y;
            lines.clear();
            if (!flag2) {
                this.applySnapping();
            }

            this.beginDrag(halfFramebufferWidth, halfFramebufferHeight);
        }

        if (this.gridAnim.get() > 0.01F) {
            String text = "ALT: free movement";
            FontRegistry.sf_bold
                .draw(
                    text,
                    (float)halfFramebufferWidth / 2.0F - FontRegistry.sf_bold.getWidth(text, 15.0F) / 2.0F,
                    (float)halfFramebufferHeight / 2.0F + 120.0F,
                    15.0F,
                    ColorUtil.getColor(255, 0.3F * this.gridAnim.get())
                );
        }

        this.updateGuides();
        this.drawGuides(halfFramebufferWidth, halfFramebufferHeight, this.gridAnim.get());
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

    public static boolean isHover(double x, double y, double x2, double y2, double x3, double y3) {
        return x >= x2 && x <= x2 + x3 && y >= y2 && y <= y2 + y3;
    }

    private void updateAnimations() {
        this.modules.forEach(module -> module.getSettings().forEach(setting -> {
                if (setting instanceof PositionSetting positionSetting) {
                    positionSetting.animationX.update();
                    positionSetting.animationY.update();
                    if (this.script.isFinished()) {
                        positionSetting.animationX.run((double)positionSetting.targetPosition.x, 0.16, Easings.IOS, true);
                        positionSetting.animationY.run((double)positionSetting.targetPosition.y, 0.16, Easings.IOS, true);
                    }
                }
            }));
    }

    private void beginDrag(int halfFramebufferWidth, int halfFramebufferHeight) {
        for (Module module : this.modules) {
            for (Setting setting : module.getSettings()) {
                if (setting instanceof PositionSetting) {
                    PositionSetting setting2 = (PositionSetting)setting;
                    if (setting2.active) {
                        setting2.position.x = (float)setting2.animationX.getValue();
                        setting2.position.y = (float)setting2.animationY.getValue();
                        setting2.position.x = Math.max(0.0F, Math.min((float)halfFramebufferWidth - setting2.size.x, setting2.position.x));
                        setting2.position.y = Math.max(0.0F, Math.min((float)halfFramebufferHeight - setting2.size.y, setting2.position.y));
                        setting2.targetPosition.x = Math.max(0.0F, Math.min((float)halfFramebufferWidth - setting2.size.x, setting2.targetPosition.x));
                        setting2.targetPosition.y = Math.max(0.0F, Math.min((float)halfFramebufferHeight - setting2.size.y, setting2.targetPosition.y));
                    }
                }
            }
        }
    }

    public List<Float> getGuidesH() {
        return this.guidesH;
    }

    private void drawGrid(int halfFramebufferWidth, int halfFramebufferHeight, float gridAnim) {
        int color = ColorUtil.getColor(255, 255, 255, (int)(16.0F * gridAnim));
        int color2 = ColorUtil.getColor(255, 255, 255, (int)(34.0F * gridAnim));
        int k = 0;

        for (float x = 0.0F; x <= (float)halfFramebufferWidth; k++) {
            Unnamed_Ddm.Inner_fn.rect(x, 0.0F, 0.5F, (float)halfFramebufferHeight, k % 5 == 0 ? color2 : color);
            x += 8.0F;
        }

        k = 0;

        for (float y = 0.0F; y <= (float)halfFramebufferHeight; k++) {
            Unnamed_Ddm.Inner_fn.rect(0.0F, y, (float)halfFramebufferWidth, 0.5F, k % 5 == 0 ? color2 : color);
            y += 8.0F;
        }

        int color3 = ColorUtil.getColor(255, 120, 170, (int)(70.0F * gridAnim));
        Unnamed_Ddm.Inner_fn.rect((float)halfFramebufferWidth / 2.0F, 0.0F, 0.6F, (float)halfFramebufferHeight, color3);
        Unnamed_Ddm.Inner_fn.rect(0.0F, (float)halfFramebufferHeight / 2.0F, (float)halfFramebufferWidth, 0.6F, color3);
    }

    public Vector2f getMouse(double mouseX, double mouseY) {
        return new Vector2f((float)(mouseX * (double)mc.getWindow().getScaleFactor() / 2.0), (float)(mouseY * (double)mc.getWindow().getScaleFactor() / 2.0));
    }

    private void updateGuides() {
        boolean flag = !this.guidesV.isEmpty();
        boolean flag1 = !this.guidesH.isEmpty();
        this.guideVAlpha.update();
        this.guideHAlpha.update();
        this.guideVPos.update();
        this.guideHPos.update();
        if (flag) {
            float toValue = this.guidesV.get(0);
            if (this.guideVAlpha.get() <= 0.01F) {
                this.guideVPos.set((double)toValue);
            } else {
                this.guideVPos.run((double)toValue, 0.15, Easings.IOS, true);
            }
        }

        if (flag1) {
            float toValue = this.guidesH.get(0);
            if (this.guideHAlpha.get() <= 0.01F) {
                this.guideHPos.set((double)toValue);
            } else {
                this.guideHPos.run((double)toValue, 0.15, Easings.IOS, true);
            }
        }

        this.guideVAlpha.run(flag ? 1.0 : 0.0, 0.2, Easings.IOS, true);
        this.guideHAlpha.run(flag1 ? 1.0 : 0.0, 0.2, Easings.IOS, true);
    }

    private void applySnapping() {
        float x = this.selected.targetPosition.x;
        float y = this.selected.targetPosition.y;
        float x2 = this.selected.size.x;
        float y2 = this.selected.size.y;
        float[] afloat = new float[]{x, x + x2 / 2.0F, x + x2};
        float[] afloat1 = new float[]{y, y + y2 / 2.0F, y + y2};
        Float x3 = null;
        float f5 = 5.0F;
        float f6 = 0.0F;
        Float y3 = null;
        float f8 = 5.0F;
        float f9 = 0.0F;

        for (Module module : this.modules) {
            for (Setting setting : module.getSettings()) {
                if (setting instanceof PositionSetting positionSetting && positionSetting != this.selected && positionSetting.active) {
                    float[] afloat2 = new float[]{
                        positionSetting.position.x,
                        positionSetting.position.x + positionSetting.size.x / 2.0F,
                        positionSetting.position.x + positionSetting.size.x
                    };
                    float[] afloat3 = new float[]{
                        positionSetting.position.y,
                        positionSetting.position.y + positionSetting.size.y / 2.0F,
                        positionSetting.position.y + positionSetting.size.y
                    };

                    for (float f10 : afloat2) {
                        for (float f11 : afloat) {
                            float f12 = Math.abs(f11 - f10);
                            if (f12 < f5) {
                                f5 = f12;
                                x3 = x + (f10 - f11);
                                f6 = f10;
                            }
                        }
                    }

                    for (float f13 : afloat3) {
                        for (float f14 : afloat1) {
                            float f15 = Math.abs(f14 - f13);
                            if (f15 < f8) {
                                f8 = f15;
                                y3 = y + (f13 - f14);
                                f9 = f13;
                            }
                        }
                    }
                }
            }
        }

        if (!this.selected.lockX) {
            if (x3 != null) {
                this.selected.targetPosition.x = x3;
                this.guidesV.add(f6);
            } else {
                this.selected.targetPosition.x = (float)Math.round(x / 8.0F) * 8.0F;
            }
        }

        if (y3 != null) {
            this.selected.targetPosition.y = y3;
            this.guidesH.add(f9);
        } else {
            this.selected.targetPosition.y = (float)Math.round(y / 8.0F) * 8.0F;
        }
    }

    public List<Float> getGuidesV() {
        return this.guidesV;
    }

    private void refreshModules() {
        int moduleManagerSize = Client.get().moduleManager().size();
        if (moduleManagerSize != this.scannedModules) {
            this.scannedModules = moduleManagerSize;
            this.draggable.clear();

            for (Module module : Client.get().moduleManager().values()) {
                if (module.getSettings().stream().anyMatch(setting -> setting instanceof PositionSetting)) {
                    this.draggable.add(module);
                }
            }
        }

        for (Module module : this.draggable) {
            if (!module.isEnabled()) {
                this.modules.remove(module);
            } else if (!this.modules.contains(module)) {
                this.modules.add(module);
            }
        }
    }

    private void drawGuides(int halfFramebufferWidth, int halfFramebufferHeight, float gridAnim) {
        if (!(gridAnim <= 0.01F)) {
            float f = this.guideVAlpha.get() * gridAnim;
            float f1 = this.guideHAlpha.get() * gridAnim;
            if (f > 0.01F) {
                int color = ColorUtil.getColor(255, 120, 200, (int)(200.0F * f));
                Unnamed_Ddm.Inner_fn.rect(this.guideVPos.get() - 0.3F, 0.0F, 0.6F, (float)halfFramebufferHeight, color);
            }

            if (f1 > 0.01F) {
                int color = ColorUtil.getColor(255, 120, 200, (int)(200.0F * f1));
                Unnamed_Ddm.Inner_fn.rect(0.0F, this.guideHPos.get() - 0.3F, (float)halfFramebufferWidth, 0.6F, color);
            }
        }
    }

    @Subscribe
    public void onEvent(ScreenMouseClickEvent screenMouseClickEvent) {
        if (screenMouseClickEvent.getKey() == 0 && screenMouseClickEvent.getScreen() instanceof ChatScreen) {
            for (Module module : this.modules) {
                for (Setting setting : module.getSettings()) {
                    if (setting instanceof PositionSetting) {
                        PositionSetting selected = (PositionSetting)setting;
                        if (selected.active) {
                            Vector2f position = selected.position;
                            Vector2f size = selected.size;
                            Vector2f mouse = this.getMouse((double)((float)screenMouseClickEvent.getMouseX()), (double)((float)screenMouseClickEvent.getMouseY()));
                            double x = (double)mouse.x;
                            double y = (double)mouse.y;
                            if (!selected.active) {
                                return;
                            }

                            if (!selected.structure && isHover(x, y, (double)position.x, (double)position.y, (double)size.x, (double)size.y)
                                )
                             {
                                this.selected = selected;
                                this.offset.set((double)position.x - x, (double)position.y - y);
                            }
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public void onEvent(ScreenMouseReleaseEvent screenMouseReleaseEvent) {
        if (this.selected != null) {
            PositionSetting selected = this.selected;
            this.script.cleanup().addTickStep(0, () -> {
                selected.targetPosition.set(selected.position);
                if (this.selected == selected) {
                    this.selected = null;
                }
            }, () -> selected.animationX.isFinished() && selected.animationY.isFinished());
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

        public Line(float position, float distance, CommandListScreen.Direction direction, boolean center, boolean right, boolean left) {
            this.position = position;
            this.distance = distance;
            this.direction = direction;
            this.center = center;
            this.right = right;
            this.left = left;
        }
    }
}

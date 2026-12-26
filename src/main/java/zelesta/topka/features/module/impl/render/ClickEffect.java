package zelesta.topka.features.module.impl.render;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.GlassSettings;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.combat.AutoTrap;
import zelesta.topka.features.module.impl.combat.AutoWeb;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.InteractBlockEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.ScreenMouseClickEvent;
import zelesta.topka.other.manager.event_impl.UseItemEvent;
import zelesta.topka.other.utils.combat.CrystalUtil;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.JumpWavesRenderer;
import zelesta.topka.other.utils.render.Unnamed_Ddm;

@ModuleInfo(
    name = "ClickEffect",
    desc = "Screen click pulse",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class ClickEffect extends Module {
    public final ModeSetting effect = new ModeSetting(this, "Effect", "Pulse", "Blur Circle");
    public final NumberSetting size = new NumberSetting(this, "Size", 256.0F, 64.0F, 1024.0F, 8.0F);
    public final NumberSetting duration = new NumberSetting(this, "Duration", 500.0F, 100.0F, 2500.0F, 10.0F);
    public final NumberSetting strength = new NumberSetting(this, "Strength", 45.0F, 5.0F, 100.0F, 5.0F).setVisible(() -> this.effect.is("Pulse"));
    public final NumberSetting ringWidth = new NumberSetting(this, "Ring width", 28.0F, 6.0F, 120.0F, 1.0F).setVisible(() -> this.effect.is("Blur Circle"));
    public final GlassSettings glass = new GlassSettings(this, () -> this.effect.is("Blur Circle"), "Ring animation", JumpWavesRenderer.RING_ANIMATIONS);
    public final ModeSetting mode = new ModeSetting(this, "Color", "Theme", "Rainbow", "Custom")
        .setVisible(() -> this.effect.is("Pulse") || this.glass.style.is("Tint Glass"));
    public final ColorSetting customColor = new ColorSetting(this, "Custom color", -6862849).setVisible(() -> this.mode.is("Custom"));
    public final NumberSetting rainbowSpeed = new NumberSetting(this, "Rainbow speed", 1.0F, 0.1F, 4.0F, 0.1F).setVisible(() -> this.mode.is("Rainbow"));
    public final BooleanSetting showAutoTrap = new BooleanSetting(this, "Show AutoTrap", false);
    public final BooleanSetting showAutoWeb = new BooleanSetting(this, "Show AutoWeb", false);
    private long lastTime27 = -1L;

    public static ClickEffect get() {
        return Modules.get(ClickEffect.class);
    }

    @Subscribe
    public void onInteractBlock(InteractBlockEvent interactBlockEvent) {
        Module currentPlacer = CrystalUtil.currentPlacer();
        boolean flag = currentPlacer == AutoTrap.get() && !this.showAutoTrap.getValue();
        boolean flag1 = currentPlacer == AutoWeb.get() && !this.showAutoWeb.getValue();
        if (!flag && !flag1) {
            this.lastTime27 = System.currentTimeMillis();
        }
    }

    @Subscribe
    public void onUseItem(UseItemEvent useItemEvent) {
        if (useItemEvent.getType() == -1) {
            this.lastTime27 = System.currentTimeMillis();
        }
    }

    private int currentColor() {
        String mode = this.mode.getValue();

        return switch (mode) {
            case "Rainbow" -> ColorUtil.getGlobalRainbow(this.rainbowSpeed.getValue());
            case "Custom" -> this.customColor.getValue();
            default -> ColorUtil.getClientColor1(1);
        };
    }

    @Subscribe
    public void onPress(ScreenMouseClickEvent screenMouseClickEvent) {
        if (screenMouseClickEvent.getButton() == 0 && screenMouseClickEvent.getAction() == 1) {
            this.lastTime27 = System.currentTimeMillis();
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (this.effect.is("Pulse") && this.lastTime27 >= 0L && mc.player != null) {
            long elapsed = System.currentTimeMillis() - this.lastTime27;
            float duration = this.duration.getValue();
            if ((float)elapsed >= duration) {
                this.lastTime27 = -1L;
            } else {
                float f1 = (float)elapsed / duration;
                float w = this.size.getValue() * f1;
                float f3 = (1.0F - f1) * (this.strength.getValue() / 100.0F);
                if (!(f3 <= 0.01F)) {
                    float x = (float)mc.getWindow().getScaledWidth() / 2.0F - w / 2.0F;
                    float y = (float)mc.getWindow().getScaledHeight() / 2.0F - w / 2.0F;
                    Unnamed_Ddm.Inner_fn.rect(x, y, w, w, this.currentColor() & 16777215 | (int)(f3 * 255.0F) << 24, w / 2.0F);
                }
            }
        }
    }

    @Subscribe
    public void onRender3D(RenderEvent renderEvent) {
        if (this.effect.is("Blur Circle") && this.lastTime27 >= 0L && mc.player != null) {
            long elapsed = System.currentTimeMillis() - this.lastTime27;
            float duration = this.duration.getValue();
            if ((float)elapsed >= duration) {
                this.lastTime27 = -1L;
            } else {
                Framebuffer framebuffer = mc.getFramebuffer();
                float scaleFactor = (float)mc.getWindow().getScaleFactor();
                List list = JumpWavesRenderer.screenRings(
                    (float)framebuffer.textureWidth * 0.5F,
                    (float)framebuffer.textureHeight * 0.5F,
                    this.size.getValue() * 0.5F * scaleFactor,
                    this.ringWidth.getValue() * scaleFactor,
                    (float)elapsed / duration,
                    this.glass.animation.getIndex()
                );
                JumpWavesRenderer.renderScreen(list, this.glass.look(this.currentColor()));
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        this.lastTime27 = System.currentTimeMillis();
    }
}

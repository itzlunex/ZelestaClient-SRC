package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.hud.hud.Decorations;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ImageModeSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.impl.utils.Panic;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.OverlayDisplayEvent;
import zelesta.topka.other.screen.clickgui.ClickGuiScreen;

@ModuleInfo(
    name = "Click Gui",
    category = Category.RENDER,
    key = 344,
    desc = "ClickGUI customization",
    autoEnabled = true,
    allowDisable = false
)
@Environment(EnvType.CLIENT)
public class ClickGui extends Module {
    public ModeSetting layout = new ModeSetting(this, "Layout", "Classic", "Cards");
    public ImageModeSetting effect = new ImageModeSetting(
        this,
        "Effects",
        2,
        new BooleanSetting("Theme background", true),
        new BooleanSetting("Gray background", false),
        new BooleanSetting("Dim the background", true),
        new BooleanSetting("Particles", true)
    );

    @Override
    public void toggle() {
        Panic panic = Client.get().moduleManager().get(Panic.class);
        if ((panic == null || !panic.isEnabled() || panic.getKey() == -1) && mc.currentScreen != Client.get.clickGuiScreen()) {
            mc.setScreen(Client.get.clickGuiScreen());
        }
    }

    @Subscribe
    public void onDisplay(OverlayDisplayEvent overlayDisplayEvent) {
        if (!(mc.currentScreen instanceof ClickGuiScreen) && !mc.options.hudHidden && this.isEnabled()) {
            Decorations.render((float)mc.getWindow().getFramebufferWidth() / 2.0F, (float)mc.getWindow().getFramebufferHeight() / 2.0F, 1.0F, Decorations.hovered());
        }
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (keyEvent.getKey() == this.getKey() && mc.currentScreen == null) {
            this.toggle();
        }
    }
}

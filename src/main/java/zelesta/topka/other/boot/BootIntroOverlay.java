package zelesta.topka.other.boot;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Overlay;

@Environment(EnvType.CLIENT)
public class BootIntroOverlay extends Overlay {
    private final MinecraftClient client;
    private boolean flag2;
    private float introFrame = -1.0F;

    public BootIntroOverlay(MinecraftClient client) {
        this.client = client;
    }

    public void render(DrawContext context, int var2, int var3, float var4) {
        if (!this.client.getWindow().isMinimized()) {
            if (this.introFrame < 650.0F) {
                BootManager.playWelcome(this.client);
            }

            this.introFrame = BootBackground.introFrame();
            if ((!this.flag2 || this.revealing()) && this.client.currentScreen != null) {
                this.flag2 = true;
                this.client.currentScreen.renderWithTooltip(context, var2, var3, var4);
                context.createNewRootLayer();
            }

            BootBackground.background(context, 1.0F - BootBackground.smooth((this.introFrame - 1050.0F) / 500.0F));
            BootBackground.intro(context, this.introFrame);
            if (this.introFrame >= 1550.0F && this.client.getOverlay() == this) {
                BootManager.finishWelcome(this.client);
                this.client.setOverlay(null);
            }
        }
    }

    public boolean pausesGame() {
        return false;
    }

    public boolean revealing() {
        return this.introFrame >= 1050.0F;
    }
}

package zelesta.topka.other.boot;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Overlay;

@Environment(EnvType.CLIENT)
public class BootIntroOverlay extends Overlay {
    private final MinecraftClient minecraftClient;
    private boolean flag;
    private float floatValue = -1.0F;

    public BootIntroOverlay(MinecraftClient var1) {
        this.minecraftClient = var1;
    }

    public void render(DrawContext var1, int var2, int var3, float var4) {
        if (!this.minecraftClient.getWindow().isMinimized()) {
            if (this.floatValue < 650.0F) {
                BootManager.playWelcome(this.minecraftClient);
            }

            this.floatValue = BootBackground.introFrame();
            if ((!this.flag || this.revealing()) && this.minecraftClient.currentScreen != null) {
                this.flag = true;
                this.minecraftClient.currentScreen.renderWithTooltip(var1, var2, var3, var4);
                var1.createNewRootLayer();
            }

            BootBackground.background(var1, 1.0F - BootBackground.smooth((this.floatValue - 1050.0F) / 500.0F));
            BootBackground.intro(var1, this.floatValue);
            if (this.floatValue >= 1550.0F && this.minecraftClient.getOverlay() == this) {
                BootManager.finishWelcome(this.minecraftClient);
                this.minecraftClient.setOverlay(null);
            }
        }
    }

    public boolean pausesGame() {
        return false;
    }

    public boolean revealing() {
        return this.floatValue >= 1050.0F;
    }
}

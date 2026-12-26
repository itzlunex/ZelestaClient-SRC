package zelesta.topka.other.boot;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Overlay;

@Environment(EnvType.CLIENT)
public class BootFarewellOverlay extends Overlay {
    private static final float FLOAT_VALUE = 150.0F;
    private final MinecraftClient minecraftClient;
    private final BootBackground.Inner_cg innerCg = new BootBackground.Inner_cg(2000000000L);
    private boolean flag;

    public BootFarewellOverlay(MinecraftClient client) {
        this.minecraftClient = client;
    }

    public void render(DrawContext context, int var2, int var3, float var4) {
        if (this.minecraftClient.isPaused()) {
            this.minecraftClient.getSoundManager().resumeAll();
        }

        float advance = this.innerCg.advance();
        if (!this.flag && advance >= 150.0F) {
            this.flag = true;
            BootManager.playIntro("boot_farewell");
        }

        BootBackground.background(context, BootBackground.smooth(advance / 260.0F));
        BootBackground.farewell(context, advance);
        if (advance >= 2450.0F || BootManager.shouldSkipFarewell()) {
            BootManager.finishFarewell();
            if (this.minecraftClient.getOverlay() == this) {
                this.minecraftClient.setOverlay(null);
            }

            this.minecraftClient.scheduleStop();
        }
    }

    public boolean pausesGame() {
        return false;
    }
}

package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.MouseInput;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import zelesta.hud.gui.HudEditorScreen;
import zelesta.hud.module.HudModules;
import zelesta.topka.features.module.impl.player.FreeCam;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.LookEvent;
import zelesta.topka.other.manager.event_impl.ScreenMouseClickEvent;
import zelesta.topka.other.manager.event_impl.ScreenMouseReleaseEvent;
import zelesta.topka.other.screen.HudDragManager;
import zelesta.topka.other.screen.InputOverlay;

@Environment(EnvType.CLIENT)
@Mixin({Mouse.class})
public class MouseMixin3 {
    @Shadow
    @Final
    private MinecraftClient client;

    @Inject(
        method = {"onMouseButton"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onMouseButton(long var1, MouseInput mouseInput, int action, CallbackInfo ci) {
        if (InputOverlay.onMouseButton(mouseInput.button(), action)) {
            ci.cancel();
        } else if (var1 == this.client.getWindow().getHandle()
            && (action == 0 || action == 1 && !this.zelesta$hudCaptures())
            && HudDragManager.getInstance()
                .mouseButton(this.client.mouse.getX(), this.client.mouse.getY(), mouseInput.button(), action == 1)) {
            ci.cancel();
        } else {
            if (action == 1 && (this.client.currentScreen == null || this.client.currentScreen instanceof ChatScreen)) {
                KeyEvent keyEvent = new KeyEvent(mouseInput.button());
                keyEvent.hook();
                if (this.client.currentScreen == null) {
                    HudModules.onKeyPressed(mouseInput.button());
                }
            }

            if (action == 1 && this.client.currentScreen == null || action == 1 && this.client.currentScreen instanceof ChatScreen) {
                double x = this.client.mouse.getX();
                double y = this.client.mouse.getY();
                double mouseX = x * (double)this.client.getWindow().getScaledWidth() / (double)this.client.getWindow().getWidth();
                double mouseY = y * (double)this.client.getWindow().getScaledHeight() / (double)this.client.getWindow().getHeight();
                Screen currentScreen = this.client.currentScreen;
                ScreenMouseClickEvent screenMouseClickEvent = new ScreenMouseClickEvent(mouseInput.button(), action, mouseInput.modifiers(), currentScreen, mouseX, mouseY);
                screenMouseClickEvent.hook();
            }

            if (action == 0) {
                MinecraftClient client = MinecraftClient.getInstance();
                if (client.currentScreen != null) {
                    double mouseX = client.mouse.getX()
                        * (double)client.getWindow().getScaledWidth()
                        / (double)client.getWindow().getWidth();
                    double mouseY = client.mouse.getY()
                        * (double)client.getWindow().getScaledHeight()
                        / (double)client.getWindow().getHeight();
                    new ScreenMouseReleaseEvent(mouseX, mouseY, mouseInput.button(), client.currentScreen).hook();
                }
            }
        }
    }

    @Inject(
        method = {"onMouseScroll"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$mouseScroll(long var1, double var3, double var5, CallbackInfo ci) {
        FreeCam freeCam = FreeCam.get();
        if (freeCam != null && var1 == this.client.getWindow().getHandle() && freeCam.onMouseScroll(var5)) {
            ci.cancel();
        } else if (var1 == this.client.getWindow().getHandle()
            && this.client.currentScreen instanceof ChatScreen
            && !this.zelesta$hudCaptures()
            && HudDragManager.getInstance().mouseScrolled(this.client.mouse.getX(), this.client.mouse.getY(), var5)) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"onCursorPos"},
        at = {@At("TAIL")}
    )
    private void onEditorCursorPos(long var1, double var3, double var5, CallbackInfo ci) {
        if (var1 == this.client.getWindow().getHandle()) {
            HudDragManager.getInstance().mouseMoved(var3, var5);
        }
    }

    @Unique
    private boolean zelesta$hudCaptures() {
        HudEditorScreen chat = HudEditorScreen.chat();
        return chat != null
            && chat.captures(
                this.client.mouse.getScaledX(this.client.getWindow()),
                this.client.mouse.getScaledY(this.client.getWindow())
            );
    }

    @Inject(
        method = {"updateMouse"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"
        )},
        locals = LocalCapture.CAPTURE_FAILHARD,
        cancellable = true
    )
    private void onLook(double var1, CallbackInfo ci, double yaw, double pitch) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.player != null) {
            LookEvent lookEvent = new LookEvent(yaw, pitch);
            lookEvent.hook();
            if (!lookEvent.isCancelled()) {
                client.player.changeLookDirection(lookEvent.yaw, lookEvent.pitch);
            }

            ci.cancel();
        }
    }
}

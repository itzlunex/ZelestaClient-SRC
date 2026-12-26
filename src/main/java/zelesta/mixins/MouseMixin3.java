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
    private void onMouseButton(long var1, MouseInput var3, int var4, CallbackInfo var5) {
        if (InputOverlay.onMouseButton(var3.button(), var4)) {
            var5.cancel();
        } else if (var1 == this.client.getWindow().getHandle()
            && (var4 == 0 || var4 == 1 && !this.zelesta$hudCaptures())
            && HudDragManager.getInstance()
                .mouseButton(this.client.mouse.getX(), this.client.mouse.getY(), var3.button(), var4 == 1)) {
            var5.cancel();
        } else {
            if (var4 == 1 && (this.client.currentScreen == null || this.client.currentScreen instanceof ChatScreen)) {
                KeyEvent keyevent = new KeyEvent(var3.button());
                keyevent.hook();
                if (this.client.currentScreen == null) {
                    HudModules.onKeyPressed(var3.button());
                }
            }

            if (var4 == 1 && this.client.currentScreen == null || var4 == 1 && this.client.currentScreen instanceof ChatScreen) {
                double d5 = this.client.mouse.getX();
                double d1 = this.client.mouse.getY();
                double d3 = d5 * (double)this.client.getWindow().getScaledWidth() / (double)this.client.getWindow().getWidth();
                double d4 = d1 * (double)this.client.getWindow().getScaledHeight() / (double)this.client.getWindow().getHeight();
                Screen screen = this.client.currentScreen;
                ScreenMouseClickEvent screenmouseclickevent = new ScreenMouseClickEvent(var3.button(), var4, var3.modifiers(), screen, d3, d4);
                screenmouseclickevent.hook();
            }

            if (var4 == 0) {
                MinecraftClient minecraftclient = MinecraftClient.getInstance();
                if (minecraftclient.currentScreen != null) {
                    double d0 = minecraftclient.mouse.getX()
                        * (double)minecraftclient.getWindow().getScaledWidth()
                        / (double)minecraftclient.getWindow().getWidth();
                    double d2 = minecraftclient.mouse.getY()
                        * (double)minecraftclient.getWindow().getScaledHeight()
                        / (double)minecraftclient.getWindow().getHeight();
                    new ScreenMouseReleaseEvent(d0, d2, var3.button(), minecraftclient.currentScreen).hook();
                }
            }
        }
    }

    @Inject(
        method = {"onMouseScroll"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$mouseScroll(long var1, double var3, double var5, CallbackInfo var7) {
        FreeCam freecam = FreeCam.get();
        if (freecam != null && var1 == this.client.getWindow().getHandle() && freecam.onMouseScroll(var5)) {
            var7.cancel();
        } else if (var1 == this.client.getWindow().getHandle()
            && this.client.currentScreen instanceof ChatScreen
            && !this.zelesta$hudCaptures()
            && HudDragManager.getInstance().mouseScrolled(this.client.mouse.getX(), this.client.mouse.getY(), var5)) {
            var7.cancel();
        }
    }

    @Inject(
        method = {"onCursorPos"},
        at = {@At("TAIL")}
    )
    private void onEditorCursorPos(long var1, double var3, double var5, CallbackInfo var7) {
        if (var1 == this.client.getWindow().getHandle()) {
            HudDragManager.getInstance().mouseMoved(var3, var5);
        }
    }

    @Unique
    private boolean zelesta$hudCaptures() {
        HudEditorScreen hudeditorscreen = HudEditorScreen.chat();
        return hudeditorscreen != null
            && hudeditorscreen.captures(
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
    private void onLook(double var1, CallbackInfo var3, double var4, double var6) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient != null && minecraftclient.player != null) {
            LookEvent lookevent = new LookEvent(var4, var6);
            lookevent.hook();
            if (!lookevent.isCancelled()) {
                minecraftclient.player.changeLookDirection(lookevent.yaw, lookevent.pitch);
            }

            var3.cancel();
        }
    }
}

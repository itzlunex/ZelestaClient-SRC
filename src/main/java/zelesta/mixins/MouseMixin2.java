package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Click;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.other.screen.MenuFrame;

@Environment(EnvType.CLIENT)
@Mixin({Mouse.class})
public abstract class MouseMixin2 {
    @WrapOperation(
        method = {"onMouseButton"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseClicked(Lnet/minecraft/client/gui/Click;Z)Z"
        )},
        require = 1
    )
    private boolean zelesta$frameClick(Screen currentScreen, Click click, boolean var3, Operation<Boolean> operation) {
        return !MenuFrame.active(currentScreen)
            ? (Boolean)operation.call(new Object[]{currentScreen, click, var3})
            : MenuFrame.leave(click, var3) || (Boolean)operation.call(new Object[]{currentScreen, MenuFrame.local(click), var3});
    }

    @WrapOperation(
        method = {"onMouseButton"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseReleased(Lnet/minecraft/client/gui/Click;)Z"
        )},
        require = 1
    )
    private boolean zelesta$frameRelease(Screen currentScreen, Click click, Operation<Boolean> operation) {
        return (Boolean)operation.call(new Object[]{currentScreen, MenuFrame.active(currentScreen) ? MenuFrame.local(click) : click});
    }

    @WrapOperation(
        method = {"tick"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseDragged(Lnet/minecraft/client/gui/Click;DD)Z"
        )},
        require = 1
    )
    private boolean zelesta$frameDrag(Screen currentScreen, Click click, double var3, double var5, Operation<Boolean> operation) {
        return (Boolean)operation.call(new Object[]{currentScreen, MenuFrame.active(currentScreen) ? MenuFrame.local(click) : click, var3, var5});
    }

    @WrapOperation(
        method = {"tick"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseMoved(DD)V"
        )},
        require = 1
    )
    private void zelesta$frameMove(Screen currentScreen, double var2, double var4, Operation<Void> operation) {
        boolean flag = MenuFrame.active(currentScreen);
        operation.call(new Object[]{currentScreen, flag ? MenuFrame.localX(var2) : var2, flag ? MenuFrame.localY(var4) : var4});
    }

    @WrapOperation(
        method = {"onMouseScroll"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseScrolled(DDDD)Z"
        )},
        require = 1
    )
    private boolean zelesta$frameScroll(Screen currentScreen, double var2, double var4, double var6, double var8, Operation<Boolean> operation) {
        boolean flag = MenuFrame.active(currentScreen);
        return (Boolean)operation.call(new Object[]{currentScreen, flag ? MenuFrame.localX(var2) : var2, flag ? MenuFrame.localY(var4) : var4, var6, var8});
    }
}

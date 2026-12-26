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
    private boolean zelesta$frameClick(Screen var1, Click var2, boolean var3, Operation<Boolean> var4) {
        return !MenuFrame.active(var1)
            ? (Boolean)var4.call(new Object[]{var1, var2, var3})
            : MenuFrame.leave(var2, var3) || (Boolean)var4.call(new Object[]{var1, MenuFrame.local(var2), var3});
    }

    @WrapOperation(
        method = {"onMouseButton"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseReleased(Lnet/minecraft/client/gui/Click;)Z"
        )},
        require = 1
    )
    private boolean zelesta$frameRelease(Screen var1, Click var2, Operation<Boolean> var3) {
        return (Boolean)var3.call(new Object[]{var1, MenuFrame.active(var1) ? MenuFrame.local(var2) : var2});
    }

    @WrapOperation(
        method = {"tick"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseDragged(Lnet/minecraft/client/gui/Click;DD)Z"
        )},
        require = 1
    )
    private boolean zelesta$frameDrag(Screen var1, Click var2, double var3, double var5, Operation<Boolean> var7) {
        return (Boolean)var7.call(new Object[]{var1, MenuFrame.active(var1) ? MenuFrame.local(var2) : var2, var3, var5});
    }

    @WrapOperation(
        method = {"tick"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseMoved(DD)V"
        )},
        require = 1
    )
    private void zelesta$frameMove(Screen var1, double var2, double var4, Operation<Void> var6) {
        boolean flag = MenuFrame.active(var1);
        var6.call(new Object[]{var1, flag ? MenuFrame.localX(var2) : var2, flag ? MenuFrame.localY(var4) : var4});
    }

    @WrapOperation(
        method = {"onMouseScroll"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/Screen;mouseScrolled(DDDD)Z"
        )},
        require = 1
    )
    private boolean zelesta$frameScroll(Screen var1, double var2, double var4, double var6, double var8, Operation<Boolean> var10) {
        boolean flag = MenuFrame.active(var1);
        return (Boolean)var10.call(new Object[]{var1, flag ? MenuFrame.localX(var2) : var2, flag ? MenuFrame.localY(var4) : var4, var6, var8});
    }
}

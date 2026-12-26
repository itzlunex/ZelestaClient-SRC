package zelesta.mixins;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.tab.Tab;
import net.minecraft.client.gui.tab.TabManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.FadeAnimation;
import zelesta.topka.other.screen.VanillaScreenRestyle;

@Environment(EnvType.CLIENT)
@Mixin({TabManager.class})
public abstract class TabManagerMixin {
    @Inject(
        method = {"setCurrentTab"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$fadeInTab(Tab var1, boolean var2, CallbackInfo var3) {
        if (VanillaScreenRestyle.styled()) {
            ArrayList arraylist = new ArrayList();
            var1.forEachChild(arraylist::add);
            FadeAnimation.fadeIn(arraylist);
        }
    }
}

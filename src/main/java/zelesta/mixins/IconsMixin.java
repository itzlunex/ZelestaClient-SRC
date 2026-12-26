package zelesta.mixins;

import java.io.InputStream;
import java.net.URL;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.InputSupplier;
import net.minecraft.client.util.Icons;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.module.impl.utils.Panic;

@Environment(EnvType.CLIENT)
@Mixin({Icons.class})
public class IconsMixin {
    @Inject(
        method = {"getIcon"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void zelesta$windowIcon(ResourcePack var1, String var2, CallbackInfoReturnable<InputSupplier<InputStream>> var3) {
        if (!Panic.isPanicActive()) {
            URL url = IconsMixin.class.getResource("/assets/zelesta/window/" + var2);
            if (url != null) {
                var3.setReturnValue(url::openStream);
            }
        }
    }
}

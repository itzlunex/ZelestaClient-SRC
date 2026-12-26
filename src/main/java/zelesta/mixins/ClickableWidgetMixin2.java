package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.StyleSpriteSource.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.other.compat.OptionScreens;

@Environment(EnvType.CLIENT)
@Mixin({ClickableWidget.class})
public abstract class ClickableWidgetMixin2 {
    @Unique
    private static final StyleSpriteSource ZELESTA_BOLD = new Font(Identifier.of("zelesta", "sf_bold"));

    @Inject(
        method = {"getMessage"},
        at = {@At("RETURN")},
        cancellable = true,
        require = 1
    )
    private void zelesta$boldFont(CallbackInfoReturnable<Text> var1) {
        if (!OptionScreens.active()) {
            var1.setReturnValue(((Text)var1.getReturnValue()).copy().styled(var0 -> var0.withFont(ZELESTA_BOLD)));
        }
    }
}

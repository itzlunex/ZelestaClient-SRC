package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.OptionListWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.screen.MenuLayout;
import zelesta.topka.other.screen.MenuLayoutHolder;
import zelesta.topka.other.screen.VanillaScreenRestyle;

@Environment(EnvType.CLIENT)
@Mixin({GameOptionsScreen.class})
public abstract class GameOptionsScreenMixin extends Screen implements MenuLayoutHolder {
    @Shadow
    protected OptionListWidget body;
    @Unique
    private MenuLayout zelesta$layout;

    protected GameOptionsScreenMixin(Text var1) {
        super(var1);
    }

    @Inject(
        method = {"init"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$takeOverLayout(CallbackInfo var1) {
        this.zelesta$layout = null;
        if (this.body != null && this.body.getClass() == OptionListWidget.class && VanillaScreenRestyle.styled()) {
            this.zelesta$layout = MenuLayout.of(this.body);
            this.remove(this.body);

            for (ClickableWidget clickablewidget : this.zelesta$layout.optionWidgets()) {
                this.addDrawableChild(clickablewidget);
            }
        }
    }

    @Override
    public MenuLayout zelesta$menuLayout() {
        return this.zelesta$layout;
    }

    public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
        return this.zelesta$layout != null && this.zelesta$layout.scroll(this, var1, var3, var7) ? true : super.mouseScrolled(var1, var3, var5, var7);
    }
}

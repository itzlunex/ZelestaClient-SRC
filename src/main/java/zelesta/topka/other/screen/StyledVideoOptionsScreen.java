package zelesta.topka.other.screen;

import com.google.common.collect.UnmodifiableIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.caffeinemc.mods.sodium.api.config.option.SteppedValidator;
import net.caffeinemc.mods.sodium.client.config.ConfigManager;
import net.caffeinemc.mods.sodium.client.config.structure.BooleanOption;
import net.caffeinemc.mods.sodium.client.config.structure.Config;
import net.caffeinemc.mods.sodium.client.config.structure.EnumOption;
import net.caffeinemc.mods.sodium.client.config.structure.ExternalButtonOption;
import net.caffeinemc.mods.sodium.client.config.structure.ExternalPage;
import net.caffeinemc.mods.sodium.client.config.structure.IntegerOption;
import net.caffeinemc.mods.sodium.client.config.structure.ModOptions;
import net.caffeinemc.mods.sodium.client.config.structure.Option;
import net.caffeinemc.mods.sodium.client.config.structure.OptionGroup;
import net.caffeinemc.mods.sodium.client.config.structure.Page;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.OptionListWidget;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.tooltip.Tooltip;

@Environment(EnvType.CLIENT)
public final class StyledVideoOptionsScreen extends GameOptionsScreen {
    private final Config config = ConfigManager.CONFIG;
    private final Map<ClickableWidget, Option> map = new IdentityHashMap<>();

    public StyledVideoOptionsScreen(Screen var1) {
        super(var1, MinecraftClient.getInstance().options, Text.translatable("options.videoTitle"));
    }

    private void priv_aapw(Runnable var1) {
        var1.run();
        this.priv_bbpw();
    }

    private <E extends Enum<E>> ClickableWidget priv_ypw(EnumOption<E> var1) {
        List<E> list = Arrays.stream(var1.getEnumClass().getEnumConstants()).filter(var1::isValueAllowed).toList();
        return CyclingButtonWidget.builder(var1::getElementName, var1.getValidatedValue())
            .values(list)
            .build(var1.getName(), (var2x, var3) -> this.priv_aapw(() -> var1.modifyValue(var3)));
    }

    private void priv_bbpw() {
        this.map.forEach((var0, var1) -> var0.active = var1.isEnabled());
    }

    private ClickableWidget priv_npw(Option var1) {
        Objects.requireNonNull(var1);

        return (ClickableWidget)(switch (var1) {
            case BooleanOption booleanoption -> CyclingButtonWidget.onOffBuilder((Boolean)booleanoption.getValidatedValue())
            .build(booleanoption.getName(), (var2, var3) -> this.priv_aapw(() -> booleanoption.modifyValue(var3)));
            case EnumOption enumoption -> this.priv_ypw(enumoption);
            case IntegerOption integeroption -> new StyledVideoOptionsScreen.Inner_kv(integeroption);
            case ExternalButtonOption externalbuttonoption -> ButtonWidget.builder(
                externalbuttonoption.getName(), var2 -> externalbuttonoption.getCurrentScreenConsumer().accept(this)
            )
            .build();
            default -> null;
        });
    }

    public void addOptions() {
        this.map.clear();
        boolean flag = this.config.getModOptions().size() > 1;

        for (ModOptions modoptions : this.config.getModOptions()) {
            UnmodifiableIterator var4 = modoptions.pages().iterator();

            while (var4.hasNext()) {
                Page page = (Page)var4.next();
                OptionListWidget optionlistwidget = this.body;
                Object object;
                if (flag) {
                    String s = modoptions.name();
                    object = Text.literal(s + " · ").append(page.name());
                } else {
                    object = page.name();
                }

                optionlistwidget.addHeader((Text)object);
                ArrayList arraylist = new ArrayList();
                if (page instanceof ExternalPage externalpage) {
                    arraylist.add(ButtonWidget.builder(page.name(), var2 -> externalpage.currentScreenConsumer().accept(this)).build());
                }

                UnmodifiableIterator var15 = page.groups().iterator();

                while (var15.hasNext()) {
                    OptionGroup optiongroup = (OptionGroup)var15.next();

                    for (Option option : optiongroup.options()) {
                        ClickableWidget clickablewidget = this.priv_npw(option);
                        if (clickablewidget != null) {
                            clickablewidget.setTooltip(Tooltip.of(option.getTooltip()));
                            this.map.put(clickablewidget, option);
                            arraylist.add(clickablewidget);
                        }
                    }
                }

                this.body.addAll(arraylist);
            }
        }

        this.priv_bbpw();
    }

    public void removed() {
        super.removed();
        if (this.config.anyOptionChanged()) {
            this.config.applyAllOptions();
        }
    }

    @Environment(EnvType.CLIENT)
    private final class Inner_kv extends SliderWidget {
        private final IntegerOption integerOption;
        private final SteppedValidator steppedValidator;

        private Inner_kv(IntegerOption var2) {
            super(0, 0, 150, 20, Text.empty(), 0.0);
            this.integerOption = var2;
            this.steppedValidator = var2.getSteppedValidator();
            this.value = this.priv_ppw((Integer)var2.getValidatedValue());
            this.updateMessage();
        }

        public void applyValue() {
            int i = this.priv_wpw();
            if (i != (Integer)this.integerOption.getValidatedValue()) {
                StyledVideoOptionsScreen.this.priv_aapw(() -> this.integerOption.modifyValue(i));
            }
        }

        public void updateMessage() {
            this.setMessage(
                Text.empty()
                    .append(this.integerOption.getName())
                    .append(": ")
                    .append(this.integerOption.formatValue(this.priv_wpw()))
            );
        }

        private int priv_wpw() {
            int i = this.steppedValidator.min()
                + (int)Math.round(this.value * (double)(this.steppedValidator.max() - this.steppedValidator.min()) / (double)this.steppedValidator.step())
                    * this.steppedValidator.step();
            return MathHelper.clamp(i, this.steppedValidator.min(), this.steppedValidator.max());
        }

        private double priv_ppw(int var1) {
            return this.steppedValidator.max() == this.steppedValidator.min()
                ? 0.0
                : (double)(var1 - this.steppedValidator.min()) / (double)(this.steppedValidator.max() - this.steppedValidator.min());
        }
    }
}

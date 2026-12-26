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
    private final Map<ClickableWidget, Option> map9 = new IdentityHashMap<>();

    public StyledVideoOptionsScreen(Screen menu) {
        super(menu, MinecraftClient.getInstance().options, Text.translatable("options.videoTitle"));
    }

    private void changeAndRefresh(Runnable action) {
        action.run();
        this.updateEnabledStates();
    }

    private <E extends Enum<E>> ClickableWidget createEnumWidget(EnumOption<E> enumOption) {
        List<E> list = Arrays.stream(enumOption.getEnumClass().getEnumConstants()).filter(enumOption::isValueAllowed).toList();
        return CyclingButtonWidget.builder(enumOption::getElementName, enumOption.getValidatedValue())
            .values(list)
            .build(enumOption.getName(), (cyclingButtonWidget, var3) -> this.changeAndRefresh(() -> enumOption.modifyValue(var3)));
    }

    private void updateEnabledStates() {
        this.map9.forEach((clickableWidget, option) -> clickableWidget.active = option.isEnabled());
    }

    private ClickableWidget createWidget(Option option) {
        Objects.requireNonNull(option);

        return (ClickableWidget)(switch (option) {
            case BooleanOption booleanOption -> CyclingButtonWidget.onOffBuilder((Boolean)booleanOption.getValidatedValue())
            .build(booleanOption.getName(), (cyclingButtonWidget, var3) -> this.changeAndRefresh(() -> booleanOption.modifyValue(var3)));
            case EnumOption enumOption -> this.createEnumWidget(enumOption);
            case IntegerOption integerOption -> new StyledVideoOptionsScreen.Inner_kv(integerOption);
            case ExternalButtonOption externalButtonOption -> ButtonWidget.builder(
                externalButtonOption.getName(), buttonWidget -> externalButtonOption.getCurrentScreenConsumer().accept(this)
            )
            .build();
            default -> null;
        });
    }

    public void addOptions() {
        this.map9.clear();
        boolean flag = this.config.getModOptions().size() > 1;

        for (ModOptions modOption : this.config.getModOptions()) {
            UnmodifiableIterator unmodifiableIterator = modOption.pages().iterator();

            while (unmodifiableIterator.hasNext()) {
                Page page = (Page)unmodifiableIterator.next();
                OptionListWidget body = this.body;
                Object object;
                if (flag) {
                    String s = modOption.name();
                    object = Text.literal(s + " · ").append(page.name());
                } else {
                    object = page.name();
                }

                body.addHeader((Text)object);
                ArrayList list = new ArrayList();
                if (page instanceof ExternalPage externalPage) {
                    list.add(ButtonWidget.builder(page.name(), buttonWidget -> externalPage.currentScreenConsumer().accept(this)).build());
                }

                UnmodifiableIterator unmodifiableIterator2 = page.groups().iterator();

                while (unmodifiableIterator2.hasNext()) {
                    OptionGroup optionGroup = (OptionGroup)unmodifiableIterator2.next();

                    for (Option option : optionGroup.options()) {
                        ClickableWidget widget = this.createWidget(option);
                        if (widget != null) {
                            widget.setTooltip(Tooltip.of(option.getTooltip()));
                            this.map9.put(widget, option);
                            list.add(widget);
                        }
                    }
                }

                this.body.addAll(list);
            }
        }

        this.updateEnabledStates();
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

        private Inner_kv(IntegerOption integerOption) {
            super(0, 0, 150, 20, Text.empty(), 0.0);
            this.integerOption = integerOption;
            this.steppedValidator = integerOption.getSteppedValidator();
            this.value = this.toSliderValue((Integer)integerOption.getValidatedValue());
            this.updateMessage();
        }

        public void applyValue() {
            int currentValue = this.currentValue();
            if (currentValue != (Integer)this.integerOption.getValidatedValue()) {
                StyledVideoOptionsScreen.this.changeAndRefresh(() -> this.integerOption.modifyValue(currentValue));
            }
        }

        public void updateMessage() {
            this.setMessage(
                Text.empty()
                    .append(this.integerOption.getName())
                    .append(": ")
                    .append(this.integerOption.formatValue(this.currentValue()))
            );
        }

        private int currentValue() {
            int i = this.steppedValidator.min()
                + (int)Math.round(this.value * (double)(this.steppedValidator.max() - this.steppedValidator.min()) / (double)this.steppedValidator.step())
                    * this.steppedValidator.step();
            return MathHelper.clamp(i, this.steppedValidator.min(), this.steppedValidator.max());
        }

        private double toSliderValue(int validatedValue) {
            return this.steppedValidator.max() == this.steppedValidator.min()
                ? 0.0
                : (double)(validatedValue - this.steppedValidator.min()) / (double)(this.steppedValidator.max() - this.steppedValidator.min());
        }
    }
}

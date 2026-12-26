package zelesta.mixins;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Formatting;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.text.MutableText;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item.TooltipContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({ItemStack.class})
public abstract class ItemStackMixin {
    @Unique
    private static final Pattern PRICE_PATTERN = Pattern.compile("Цен[аaAАыЫ]?:?\\s*([\\d,\\s\\.]+)", 2);

    @Inject(
        method = {"getTooltip"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void appendUnitPrice(TooltipContext tooltipContext, PlayerEntity player, TooltipType tooltipType, CallbackInfoReturnable<List<Text>> cir) {
        try {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!(client.currentScreen instanceof GenericContainerScreen)) {
                return;
            }

            ItemStack stack = (ItemStack)(Object)this;
            if (stack.isEmpty() || stack.getCount() <= 1) {
                return;
            }

            int priceFromLore = parsePriceFromLore(stack);
            if (priceFromLore <= 0) {
                return;
            }

            int j = priceFromLore / stack.getCount();
            if (j <= 0) {
                j = 1;
            }

            ArrayList list = new ArrayList((Collection)cir.getReturnValue());
            int priceLineIndex = findPriceLineIndex(list);
            MutableText text = Text.literal("")
                .append(Text.literal("$ ").formatted(Formatting.DARK_GREEN))
                .append(Text.literal("Per 1 pc: ").formatted(Formatting.WHITE))
                .append(Text.literal(formatPrice(j)).formatted(Formatting.GREEN));
            if (priceLineIndex >= 0 && priceLineIndex + 1 <= list.size()) {
                list.add(priceLineIndex + 1, text);
            } else {
                list.add(text);
            }

            cir.setReturnValue(list);
        } catch (Exception exception) {
        }
    }

    @Unique
    private static int parsePriceFromLore(ItemStack stack) {
        LoreComponent loreComponent = (LoreComponent)stack.get(DataComponentTypes.LORE);
        if (loreComponent == null) {
            return 0;
        } else {
            for (Text text : loreComponent.lines()) {
                String s = Formatting.strip(text.getString());
                if (s != null) {
                    Matcher matcher = PRICE_PATTERN.matcher(s);
                    if (matcher.find()) {
                        try {
                            String s1 = matcher.group(1).replaceAll("[,\\s\\.]", "");
                            return Integer.parseInt(s1);
                        } catch (NumberFormatException numberFormatException) {
                        }
                    }
                }
            }

            return 0;
        }
    }

    @Unique
    private static int findPriceLineIndex(List<Text> list) {
        for (int i = 0; i < list.size(); i++) {
            String s = Formatting.strip(list.get(i).getString());
            if (s != null) {
                Matcher matcher = PRICE_PATTERN.matcher(s);
                if (matcher.find()) {
                    return i;
                }

                String s1 = s.toLowerCase();
                if (s1.contains("цена") || s1.contains("price") || s1.contains("цен")) {
                    return i;
                }
            }
        }

        return -1;
    }

    @Unique
    private static String formatPrice(int var0) {
        String s = String.valueOf(var0);
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < s.length(); i++) {
            if (i > 0 && (s.length() - i) % 3 == 0) {
                builder.append('.');
            }

            builder.append(s.charAt(i));
        }

        return builder.toString();
    }
}

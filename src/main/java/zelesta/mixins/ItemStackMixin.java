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
    private void appendUnitPrice(TooltipContext var1, PlayerEntity var2, TooltipType var3, CallbackInfoReturnable<List<Text>> var4) {
        try {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (!(minecraftclient.currentScreen instanceof GenericContainerScreen)) {
                return;
            }

            ItemStack itemstack = (ItemStack)(Object)this;
            if (itemstack.isEmpty() || itemstack.getCount() <= 1) {
                return;
            }

            int i = parsePriceFromLore(itemstack);
            if (i <= 0) {
                return;
            }

            int j = i / itemstack.getCount();
            if (j <= 0) {
                j = 1;
            }

            ArrayList arraylist = new ArrayList((Collection)var4.getReturnValue());
            int k = findPriceLineIndex(arraylist);
            MutableText mutabletext = Text.literal("")
                .append(Text.literal("$ ").formatted(Formatting.DARK_GREEN))
                .append(Text.literal("Per 1 pc: ").formatted(Formatting.WHITE))
                .append(Text.literal(formatPrice(j)).formatted(Formatting.GREEN));
            if (k >= 0 && k + 1 <= arraylist.size()) {
                arraylist.add(k + 1, mutabletext);
            } else {
                arraylist.add(mutabletext);
            }

            var4.setReturnValue(arraylist);
        } catch (Exception var12) {
        }
    }

    @Unique
    private static int parsePriceFromLore(ItemStack var0) {
        LoreComponent lorecomponent = (LoreComponent)var0.get(DataComponentTypes.LORE);
        if (lorecomponent == null) {
            return 0;
        } else {
            for (Text text : lorecomponent.lines()) {
                String s = Formatting.strip(text.getString());
                if (s != null) {
                    Matcher matcher = PRICE_PATTERN.matcher(s);
                    if (matcher.find()) {
                        try {
                            String s1 = matcher.group(1).replaceAll("[,\\s\\.]", "");
                            return Integer.parseInt(s1);
                        } catch (NumberFormatException var7) {
                        }
                    }
                }
            }

            return 0;
        }
    }

    @Unique
    private static int findPriceLineIndex(List<Text> var0) {
        for (int i = 0; i < var0.size(); i++) {
            String s = Formatting.strip(var0.get(i).getString());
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
        StringBuilder stringbuilder = new StringBuilder();

        for (int i = 0; i < s.length(); i++) {
            if (i > 0 && (s.length() - i) % 3 == 0) {
                stringbuilder.append('.');
            }

            stringbuilder.append(s.charAt(i));
        }

        return stringbuilder.toString();
    }
}

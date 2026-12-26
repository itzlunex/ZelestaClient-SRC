package zelesta.topka.features.module.impl.player.basefinder;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.block.Blocks;
import net.minecraft.text.Text;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.DataComponentTypes;

@Environment(EnvType.CLIENT)
public final class Supplies {
    public static final int NONE = -1;
    public static final int OFFHAND = 40;
    private static final Set<Item> SET = Set.of(
        Items.ROTTEN_FLESH,
        Items.SPIDER_EYE,
        Items.POISONOUS_POTATO,
        Items.PUFFERFISH,
        Items.CHICKEN,
        Items.CHORUS_FRUIT,
        Items.SUSPICIOUS_STEW,
        Items.GOLDEN_APPLE,
        Items.ENCHANTED_GOLDEN_APPLE
    );
    private static final Set<Item> SET_2 = Set.of(
        Items.COBBLED_DEEPSLATE,
        Items.COBBLESTONE,
        Items.DEEPSLATE,
        Items.STONE,
        Items.TUFF,
        Items.DIRT,
        Items.GRAVEL,
        Items.GRANITE,
        Items.DIORITE,
        Items.ANDESITE,
        Items.CALCITE,
        Items.FLINT,
        Items.SAND,
        Items.SANDSTONE,
        Items.DRIPSTONE_BLOCK,
        Items.POINTED_DRIPSTONE,
        Items.MOSS_BLOCK,
        Items.CLAY_BALL,
        Items.ROTTEN_FLESH,
        Items.NETHERRACK,
        Items.GRASS_BLOCK,
        Items.SMOOTH_BASALT,
        Items.MAGMA_BLOCK
    );
    public static final double WORN = 0.02;
    public static final int THIN = 40;
    public int tool = -1;
    public boolean drill;
    public double toolLeft;
    public int rockets;
    public int rocketSlot = -1;
    public int totems;
    public boolean totemReady;
    public int totemSlot = -1;
    public boolean gliding;
    public double elytraLeft = -1.0;
    public int elytraUses;
    public int spareElytra = -1;
    public int spareUses;
    public int trident = -1;
    public int riptide;
    public int food;
    public int foodSlot = -1;
    public int apples;
    public int appleSlot = -1;
    public int blockSlot = -1;
    public int free;
    public int rubble;
    public int sword = -1;

    public void read(ClientPlayerEntity player, boolean var2) {
        PlayerInventory inventory = player.getInventory();
        this.tool = this.rocketSlot = this.totemSlot = this.spareElytra = this.trident = this.foodSlot = this.appleSlot = this.blockSlot = this.sword = -1;
        this.rockets = this.totems = this.riptide = this.food = this.apples = this.free = this.rubble = this.spareUses = 0;
        boolean flag = false;
        this.drill = false;
        this.toolLeft = 0.0;
        double d0 = 0.0;
        double d1 = 0.0;
        double d2 = 0.03;

        for (int i = 0; i < 36; i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isEmpty()) {
                this.free++;
            } else {
                boolean flag1 = i < 9;
                if (stack.isIn(ItemTags.PICKAXES)) {
                    double toolLeft = left(stack);
                    boolean drill = drill(stack);
                    double d4 = (double)(toolLeft > 0.02 ? 100 : 1) * (drill ? (var2 ? 40.0 : 0.5) : 1.0) * toolScore(player, stack) * (flag1 ? 1.02 : 1.0);
                    if (d4 > d0) {
                        d0 = d4;
                        this.tool = i;
                        this.drill = drill;
                        this.toolLeft = toolLeft;
                    }
                } else if (!stack.isIn(ItemTags.SWORDS) && !stack.isIn(ItemTags.AXES)) {
                    if (rocket(stack)) {
                        this.rockets = this.rockets + stack.getCount();
                        this.rocketSlot = preferHotbar(this.rocketSlot, i);
                    } else if (totem(stack)) {
                        this.totems = this.totems + stack.getCount();
                        this.totemSlot = this.totemSlot == -1 ? i : this.totemSlot;
                    } else if (elytra(stack)) {
                        if (left(stack) > d2) {
                            d2 = left(stack);
                            this.spareElytra = i;
                            this.spareUses = remainingUses(stack);
                        }
                    } else if (stack.isOf(Items.TRIDENT)) {
                        int riptide = level(player, stack, Enchantments.RIPTIDE);
                        if (riptide > this.riptide && left(stack) > 0.03) {
                            this.riptide = riptide;
                            this.trident = i;
                        }
                    } else if (stack.isOf(Items.GOLDEN_APPLE) || stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
                        this.apples = this.apples + stack.getCount();
                        boolean isOf = stack.isOf(Items.GOLDEN_APPLE);
                        this.appleSlot = isOf == flag ? preferHotbar(this.appleSlot, i) : (isOf ? i : this.appleSlot);
                        flag |= isOf;
                    } else if (food(stack)) {
                        this.food = this.food + stack.getCount();
                        FoodComponent foodComponent = (FoodComponent)stack.get(DataComponentTypes.FOOD);
                        double d3 = (double)foodComponent.nutrition() + (flag1 ? 0.5 : 0.0);
                        if (d3 > d1) {
                            d1 = d3;
                            this.foodSlot = i;
                        }
                    }
                } else {
                    this.sword = this.sword != -1 && (!flag1 || this.sword < 9) ? this.sword : i;
                }

                if (rubble(stack)) {
                    this.rubble++;
                    if (stack.isOf(Items.COBBLED_DEEPSLATE)
                        || stack.isOf(Items.COBBLESTONE)
                        || stack.isOf(Items.DEEPSLATE)
                        || stack.isOf(Items.STONE)
                        || stack.isOf(Items.NETHERRACK)) {
                        this.blockSlot = preferHotbar(this.blockSlot, i);
                    }
                }
            }
        }

        ItemStack stack = inventory.getStack(40);
        this.totemReady = totem(stack);
        if (this.totemReady) {
            this.totems = this.totems + stack.getCount();
        } else if (rocket(stack)) {
            this.rockets = this.rockets + stack.getCount();
            this.rocketSlot = 40;
        }

        ItemStack stack2 = player.getEquippedStack(EquipmentSlot.CHEST);
        this.gliding = elytra(stack2);
        this.elytraLeft = this.gliding ? left(stack2) : -1.0;
        this.elytraUses = this.gliding ? remainingUses(stack2) : 0;
    }

    public static double left(ItemStack stack) {
        return stack.isDamageable() && stack.getMaxDamage() > 0 ? (double)(stack.getMaxDamage() - stack.getDamage()) / (double)stack.getMaxDamage() : 1.0;
    }

    public static int level(ClientPlayerEntity player, ItemStack stack, RegistryKey<Enchantment> riptide) {
        RegistryEntry optional = (RegistryEntry)player.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOptional(riptide).orElse(null);
        return optional == null ? 0 : EnchantmentHelper.getLevel(optional, stack);
    }

    public String words() {
        String s4;
        if (this.tool == -1) {
            s4 = "no pickaxe";
        } else {
            s4 = this.drill ? "drill " : "pickaxe ";
            long i = Math.round(this.toolLeft * 100.0);
            s4 = s4 + i + "%";
        }

        String s5;
        if (this.gliding) {
            long j = Math.round(this.elytraLeft * 100.0);
            s5 = "elytra " + j + "%";
        } else {
            s5 = "no elytra on";
        }

        String s6;
        if (this.trident == -1) {
            s6 = "no trident";
        } else {
            int riptide = this.riptide;
            s6 = "trident with Riptide " + riptide;
        }

        int free = this.free;
        int food = this.food;
        int totems = this.totems;
        int rockets = this.rockets;
        return s4 + ", " + s5 + ", " + rockets + " fireworks, " + totems + " totems, " + s6 + ", " + food + " food, " + free + " free slots";
    }

    public boolean change() {
        return this.spareElytra != -1 && (!this.gliding || this.elytraUses < 40 && this.spareUses >= 40);
    }

    public static boolean food(ItemStack stack) {
        return stack.contains(DataComponentTypes.FOOD) && stack.contains(DataComponentTypes.CONSUMABLE) && !SET.contains(stack.getItem());
    }

    private static int preferHotbar(int var0, int var1) {
        return var0 != -1 && (var0 < 9 || var1 >= 9) ? var0 : var1;
    }

    public boolean flies() {
        return this.gliding && this.elytraUses >= 40 || this.spareElytra != -1 && this.spareUses >= 40;
    }

    public static boolean totem(ItemStack stack) {
        return stack.isOf(Items.TOTEM_OF_UNDYING);
    }

    public static boolean rocket(ItemStack stack) {
        return stack.isOf(Items.FIREWORK_ROCKET);
    }

    public static boolean elytra(ItemStack stack) {
        return stack.isOf(Items.ELYTRA);
    }

    public static boolean rubble(ItemStack stack) {
        return SET_2.contains(stack.getItem());
    }

    private static double toolScore(ClientPlayerEntity player, ItemStack stack) {
        double miningSpeedMultiplier = (double)stack.getMiningSpeedMultiplier(Blocks.DEEPSLATE.getDefaultState());
        int i = level(player, stack, Enchantments.EFFICIENCY);
        return miningSpeedMultiplier > 1.0 && i > 0 ? miningSpeedMultiplier + (double)(i * i) + 1.0 : miningSpeedMultiplier;
    }

    private static int remainingUses(ItemStack stack) {
        return stack.isDamageable() ? stack.getMaxDamage() - stack.getDamage() - 1 : 9999;
    }

    public double digTicks(ClientPlayerEntity player) {
        if (this.tool == -1) {
            return 120.0;
        } else {
            double d0 = toolScore(player, player.getInventory().getStack(this.tool));
            StatusEffectInstance statusEffect = player.getStatusEffect(StatusEffects.HASTE);
            if (statusEffect != null) {
                d0 *= 1.0 + 0.2 * (double)(statusEffect.getAmplifier() + 1);
            }

            return Math.ceil(90.0 / Math.max(0.5, d0)) + 6.0;
        }
    }

    public int hotbarRoom(ClientPlayerEntity player) {
        PlayerInventory inventory = player.getInventory();

        for (int i = 0; i < 9; i++) {
            if (inventory.getStack(i).isEmpty()) {
                return i;
            }
        }

        for (int k = 8; k >= 0; k--) {
            if (rubble(inventory.getStack(k))) {
                return k;
            }
        }

        List list = List.of(this.tool, this.rocketSlot, this.foodSlot, this.appleSlot, this.trident, this.sword);

        for (int j = 8; j >= 0; j--) {
            if (!list.contains(j)) {
                return j;
            }
        }

        return 8;
    }

    public static boolean drill(ItemStack stack) {
        if (!stack.isIn(ItemTags.PICKAXES)) {
            return false;
        } else {
            String s = stack.getName().getString().toLowerCase(Locale.ROOT);
            if (!s.contains("drill") && !s.contains("shard pickaxe")) {
                LoreComponent loreComponent = (LoreComponent)stack.get(DataComponentTypes.LORE);
                if (loreComponent != null) {
                    for (Text text : loreComponent.lines()) {
                        String s1 = text.getString().toLowerCase(Locale.ROOT);
                        if (s1.contains("3x3") || s1.contains("3×3") || s1.contains("3 x 3") || s1.contains("drill")) {
                            return true;
                        }
                    }
                }

                return false;
            } else {
                return true;
            }
        }
    }
}

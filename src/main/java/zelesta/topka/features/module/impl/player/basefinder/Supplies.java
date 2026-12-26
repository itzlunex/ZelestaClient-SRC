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

    public void read(ClientPlayerEntity var1, boolean var2) {
        PlayerInventory playerinventory = var1.getInventory();
        this.tool = this.rocketSlot = this.totemSlot = this.spareElytra = this.trident = this.foodSlot = this.appleSlot = this.blockSlot = this.sword = -1;
        this.rockets = this.totems = this.riptide = this.food = this.apples = this.free = this.rubble = this.spareUses = 0;
        boolean flag = false;
        this.drill = false;
        this.toolLeft = 0.0;
        double d0 = 0.0;
        double d1 = 0.0;
        double d2 = 0.03;

        for (int i = 0; i < 36; i++) {
            ItemStack itemstack = playerinventory.getStack(i);
            if (itemstack.isEmpty()) {
                this.free++;
            } else {
                boolean flag1 = i < 9;
                if (itemstack.isIn(ItemTags.PICKAXES)) {
                    double d5 = left(itemstack);
                    boolean flag2 = drill(itemstack);
                    double d4 = (double)(d5 > 0.02 ? 100 : 1) * (flag2 ? (var2 ? 40.0 : 0.5) : 1.0) * priv_qgz(var1, itemstack) * (flag1 ? 1.02 : 1.0);
                    if (d4 > d0) {
                        d0 = d4;
                        this.tool = i;
                        this.drill = flag2;
                        this.toolLeft = d5;
                    }
                } else if (!itemstack.isIn(ItemTags.SWORDS) && !itemstack.isIn(ItemTags.AXES)) {
                    if (rocket(itemstack)) {
                        this.rockets = this.rockets + itemstack.getCount();
                        this.rocketSlot = priv_dgz(this.rocketSlot, i);
                    } else if (totem(itemstack)) {
                        this.totems = this.totems + itemstack.getCount();
                        this.totemSlot = this.totemSlot == -1 ? i : this.totemSlot;
                    } else if (elytra(itemstack)) {
                        if (left(itemstack) > d2) {
                            d2 = left(itemstack);
                            this.spareElytra = i;
                            this.spareUses = priv_kgz(itemstack);
                        }
                    } else if (itemstack.isOf(Items.TRIDENT)) {
                        int j = level(var1, itemstack, Enchantments.RIPTIDE);
                        if (j > this.riptide && left(itemstack) > 0.03) {
                            this.riptide = j;
                            this.trident = i;
                        }
                    } else if (itemstack.isOf(Items.GOLDEN_APPLE) || itemstack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
                        this.apples = this.apples + itemstack.getCount();
                        boolean flag3 = itemstack.isOf(Items.GOLDEN_APPLE);
                        this.appleSlot = flag3 == flag ? priv_dgz(this.appleSlot, i) : (flag3 ? i : this.appleSlot);
                        flag |= flag3;
                    } else if (food(itemstack)) {
                        this.food = this.food + itemstack.getCount();
                        FoodComponent foodcomponent = (FoodComponent)itemstack.get(DataComponentTypes.FOOD);
                        double d3 = (double)foodcomponent.nutrition() + (flag1 ? 0.5 : 0.0);
                        if (d3 > d1) {
                            d1 = d3;
                            this.foodSlot = i;
                        }
                    }
                } else {
                    this.sword = this.sword != -1 && (!flag1 || this.sword < 9) ? this.sword : i;
                }

                if (rubble(itemstack)) {
                    this.rubble++;
                    if (itemstack.isOf(Items.COBBLED_DEEPSLATE)
                        || itemstack.isOf(Items.COBBLESTONE)
                        || itemstack.isOf(Items.DEEPSLATE)
                        || itemstack.isOf(Items.STONE)
                        || itemstack.isOf(Items.NETHERRACK)) {
                        this.blockSlot = priv_dgz(this.blockSlot, i);
                    }
                }
            }
        }

        ItemStack itemstack1 = playerinventory.getStack(40);
        this.totemReady = totem(itemstack1);
        if (this.totemReady) {
            this.totems = this.totems + itemstack1.getCount();
        } else if (rocket(itemstack1)) {
            this.rockets = this.rockets + itemstack1.getCount();
            this.rocketSlot = 40;
        }

        ItemStack itemstack2 = var1.getEquippedStack(EquipmentSlot.CHEST);
        this.gliding = elytra(itemstack2);
        this.elytraLeft = this.gliding ? left(itemstack2) : -1.0;
        this.elytraUses = this.gliding ? priv_kgz(itemstack2) : 0;
    }

    public static double left(ItemStack var0) {
        return var0.isDamageable() && var0.getMaxDamage() > 0 ? (double)(var0.getMaxDamage() - var0.getDamage()) / (double)var0.getMaxDamage() : 1.0;
    }

    public static int level(ClientPlayerEntity var0, ItemStack var1, RegistryKey<Enchantment> var2) {
        RegistryEntry registryentry = (RegistryEntry)var0.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOptional(var2).orElse(null);
        return registryentry == null ? 0 : EnchantmentHelper.getLevel(registryentry, var1);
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
            int k = this.riptide;
            s6 = "trident with Riptide " + k;
        }

        int k1 = this.free;
        int j1 = this.food;
        int i1 = this.totems;
        int l = this.rockets;
        return s4 + ", " + s5 + ", " + l + " fireworks, " + i1 + " totems, " + s6 + ", " + j1 + " food, " + k1 + " free slots";
    }

    public boolean change() {
        return this.spareElytra != -1 && (!this.gliding || this.elytraUses < 40 && this.spareUses >= 40);
    }

    public static boolean food(ItemStack var0) {
        return var0.contains(DataComponentTypes.FOOD) && var0.contains(DataComponentTypes.CONSUMABLE) && !SET.contains(var0.getItem());
    }

    private static int priv_dgz(int var0, int var1) {
        return var0 != -1 && (var0 < 9 || var1 >= 9) ? var0 : var1;
    }

    public boolean flies() {
        return this.gliding && this.elytraUses >= 40 || this.spareElytra != -1 && this.spareUses >= 40;
    }

    public static boolean totem(ItemStack var0) {
        return var0.isOf(Items.TOTEM_OF_UNDYING);
    }

    public static boolean rocket(ItemStack var0) {
        return var0.isOf(Items.FIREWORK_ROCKET);
    }

    public static boolean elytra(ItemStack var0) {
        return var0.isOf(Items.ELYTRA);
    }

    public static boolean rubble(ItemStack var0) {
        return SET_2.contains(var0.getItem());
    }

    private static double priv_qgz(ClientPlayerEntity var0, ItemStack var1) {
        double d0 = (double)var1.getMiningSpeedMultiplier(Blocks.DEEPSLATE.getDefaultState());
        int i = level(var0, var1, Enchantments.EFFICIENCY);
        return d0 > 1.0 && i > 0 ? d0 + (double)(i * i) + 1.0 : d0;
    }

    private static int priv_kgz(ItemStack var0) {
        return var0.isDamageable() ? var0.getMaxDamage() - var0.getDamage() - 1 : 9999;
    }

    public double digTicks(ClientPlayerEntity var1) {
        if (this.tool == -1) {
            return 120.0;
        } else {
            double d0 = priv_qgz(var1, var1.getInventory().getStack(this.tool));
            StatusEffectInstance statuseffectinstance = var1.getStatusEffect(StatusEffects.HASTE);
            if (statuseffectinstance != null) {
                d0 *= 1.0 + 0.2 * (double)(statuseffectinstance.getAmplifier() + 1);
            }

            return Math.ceil(90.0 / Math.max(0.5, d0)) + 6.0;
        }
    }

    public int hotbarRoom(ClientPlayerEntity var1) {
        PlayerInventory playerinventory = var1.getInventory();

        for (int i = 0; i < 9; i++) {
            if (playerinventory.getStack(i).isEmpty()) {
                return i;
            }
        }

        for (int k = 8; k >= 0; k--) {
            if (rubble(playerinventory.getStack(k))) {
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

    public static boolean drill(ItemStack var0) {
        if (!var0.isIn(ItemTags.PICKAXES)) {
            return false;
        } else {
            String s = var0.getName().getString().toLowerCase(Locale.ROOT);
            if (!s.contains("drill") && !s.contains("shard pickaxe")) {
                LoreComponent lorecomponent = (LoreComponent)var0.get(DataComponentTypes.LORE);
                if (lorecomponent != null) {
                    for (Text text : lorecomponent.lines()) {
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

package zelesta.topka.features.module.impl.combat;

import java.util.Optional;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.item.MaceItem;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;

@ModuleInfo(
    name = "Attribute Swap",
    desc = "Swaps to best weapon",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AttributeSwap extends Module {
    private static final TagKey<Item> TAG_KEY = TagKey.of(RegistryKeys.ITEM, Identifier.of("minecraft", "spears"));
    private static final Identifier LUNGE = Identifier.of("minecraft", "lunge");
    private static final Identifier WIND_BURST = Identifier.of("minecraft", "wind_burst");
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Simple", "Smart");
    private final NumberSetting targetSlot = new NumberSetting(this, "Target slot", 1.0F, 1.0F, 9.0F, 1.0F).setVisible(() -> this.mode.is("Simple"));
    private final BooleanSetting swapBack = new BooleanSetting(this, "Swap back", true);
    private final NumberSetting swapBackDelay = new NumberSetting(this, "Swap back delay", 2.0F, 0.0F, 20.0F, 1.0F).setVisible(this.swapBack::getValue);
    private final BooleanSetting shieldBreaker = new BooleanSetting(this, "Shield breaker", true).setVisible(() -> this.mode.is("Smart"));
    private final BooleanSetting durabilitySaver = new BooleanSetting(this, "Durability saver", true).setVisible(() -> this.mode.is("Smart"));
    private final BooleanSetting swordSwapping = new BooleanSetting(this, "Sword swapping", true).setVisible(() -> this.mode.is("Smart"));
    private final BooleanSetting maceSwapping = new BooleanSetting(this, "Mace swapping", true).setVisible(() -> this.mode.is("Smart"));
    private final BooleanSetting spearSwapping = new BooleanSetting(this, "Spear swapping", true).setVisible(() -> this.mode.is("Smart"));
    private final BooleanSetting fireAspect = new BooleanSetting(this, "Fire aspect", true)
        .setVisible(() -> this.mode.is("Smart") && this.swordSwapping.getValue());
    private final BooleanSetting looting = new BooleanSetting(this, "Looting", true).setVisible(() -> this.mode.is("Smart") && this.swordSwapping.getValue());
    private final BooleanSetting sharpness = new BooleanSetting(this, "Sharpness", true)
        .setVisible(() -> this.mode.is("Smart") && this.swordSwapping.getValue());
    private final BooleanSetting smite = new BooleanSetting(this, "Smite", true).setVisible(() -> this.mode.is("Smart") && this.swordSwapping.getValue());
    private final BooleanSetting baneOfArthropods = new BooleanSetting(this, "Bane of arthropods", true)
        .setVisible(() -> this.mode.is("Smart") && this.swordSwapping.getValue());
    private final BooleanSetting sweepingEdge = new BooleanSetting(this, "Sweeping edge", true)
        .setVisible(() -> this.mode.is("Smart") && this.swordSwapping.getValue());
    private final BooleanSetting regularMace = new BooleanSetting(this, "Regular mace", true)
        .setVisible(() -> this.mode.is("Smart") && this.maceSwapping.getValue());
    private final BooleanSetting density = new BooleanSetting(this, "Density", true).setVisible(() -> this.mode.is("Smart") && this.maceSwapping.getValue());
    private final BooleanSetting breach = new BooleanSetting(this, "Breach", true).setVisible(() -> this.mode.is("Smart") && this.maceSwapping.getValue());
    private final BooleanSetting windBurst = new BooleanSetting(this, "Wind burst", true)
        .setVisible(() -> this.mode.is("Smart") && this.maceSwapping.getValue());
    private final BooleanSetting impaling = new BooleanSetting(this, "Impaling", true).setVisible(() -> this.mode.is("Smart"));
    private final BooleanSetting lunge = new BooleanSetting(this, "Lunge", true).setVisible(() -> this.mode.is("Smart") && this.spearSwapping.getValue());
    private int swapBackDelay2;
    private boolean flag6;
    private int selectedSlot = -1;

    public static AttributeSwap get() {
        return Modules.get(AttributeSwap.class);
    }

    private boolean hasEnchantment(ItemStack stack, Identifier windBurst) {
        Registry orThrow = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
        Optional optional = orThrow.getEntry(windBurst);
        if (optional.isEmpty()) {
            return false;
        } else {
            RegistryEntry registryEntry = (RegistryEntry)optional.get();
            return EnchantmentHelper.getLevel(registryEntry, stack) > 0;
        }
    }

    private int findBestSlot(LivingEntity living) {
        if (this.mode.is("Simple")) {
            return (int)this.targetSlot.getValue().floatValue() - 1;
        } else {
            ItemStack mainHandStack = mc.player.getMainHandStack();
            if (this.shieldBreaker.getValue() && living.isBlocking() && !(mainHandStack.getItem() instanceof AxeItem)) {
                int slot = this.findSlot(stack -> stack.getItem() instanceof AxeItem);
                if (slot != -1) {
                    return slot;
                }
            }

            boolean flag6 = mc.player.fallDistance > 1.5;
            boolean flagx = living instanceof PlayerEntity;
            boolean isOnFire = living.isOnFire();
            boolean isIn = living.getType().isIn(EntityTypeTags.SENSITIVE_TO_SMITE);
            boolean isIn2 = living.getType().isIn(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS);
            boolean isIn3 = living.getType().isIn(EntityTypeTags.AQUATIC);
            boolean hasStatusEffect = living.hasStatusEffect(StatusEffects.FIRE_RESISTANCE);
            double armor = (double)living.getArmor();
            float health = living.getHealth();
            int j = -1;
            double d1 = this.durabilityScore(mainHandStack, flag6, flagx, isOnFire, hasStatusEffect, isIn, isIn2, isIn3, armor, health);

            for (int k = 0; k < 9; k++) {
                if (k != mc.player.getInventory().getSelectedSlot()) {
                    ItemStack stack = mc.player.getInventory().getStack(k);
                    if (!stack.isEmpty() || !this.durabilitySaver.getValue()) {
                        double d2 = this.durabilityScore(stack, flag6, flagx, isOnFire, hasStatusEffect, isIn, isIn2, isIn3, armor, health);
                        if (d2 > d1) {
                            d1 = d2;
                            j = k;
                        }
                    }
                }
            }

            return j;
        }
    }

    private double maceScore(ItemStack stack, boolean var2, double armor) {
        double d0 = 0.0;
        if (this.breach.getValue() && armor > 0.0) {
            int i = this.enchantmentLevel(stack, Enchantments.BREACH);
            if (i > 0) {
                d0 += (double)i * armor * 0.3;
            }
        }

        if (this.density.getValue() && var2) {
            int j = this.enchantmentLevel(stack, Enchantments.DENSITY);
            if (j > 0) {
                d0 += 50.0 + (double)j * mc.player.fallDistance * 2.0;
            }
        }

        if (this.windBurst.getValue() && var2 && this.hasEnchantment(stack, WIND_BURST)) {
            d0 += 20.0;
        }

        if (this.regularMace.getValue() && var2 && stack.getItem() instanceof MaceItem) {
            d0 += 40.0;
        }

        return d0;
    }

    private double durabilityScore(
        ItemStack stack, boolean var2, boolean var3, boolean isOnFire, boolean hasStatusEffect, boolean isIn, boolean isIn2, boolean isIn3, double armor, float health
    ) {
        double d0 = 0.0;
        if (this.durabilitySaver.getValue() && stack.isDamageable()) {
            int i = this.enchantmentLevel(stack, Enchantments.UNBREAKING);
            if (i > 0) {
                d0 += (double)i * 0.05;
            }
        }

        if (stack.isEmpty()) {
            return d0;
        } else {
            if (this.swordSwapping.getValue()) {
                d0 += this.weaponScore(stack, var3, isOnFire, hasStatusEffect, isIn, isIn2, health);
            }

            if (this.maceSwapping.getValue()) {
                d0 += this.maceScore(stack, var2, armor);
            }

            if (this.impaling.getValue()) {
                d0 += this.impalingScore(stack, isIn3);
            }

            if (this.spearSwapping.getValue()) {
                d0 += this.spearScore(stack);
            }

            return d0;
        }
    }

    private double weaponScore(ItemStack stack, boolean var2, boolean isOnFire, boolean hasStatusEffect, boolean isIn, boolean isIn2, float health) {
        double d0 = 0.0;
        if (this.fireAspect.getValue() && !isOnFire && !hasStatusEffect) {
            d0 += this.enchantmentLevel(stack, Enchantments.FIRE_ASPECT) > 0 ? 30.0 : 0.0;
        }

        if (this.looting.getValue() && !var2) {
            int i = this.enchantmentLevel(stack, Enchantments.LOOTING);
            if (i > 0) {
                d0 += (double)(i * (!(health < 20.0F) && !isOnFire ? 5 : 10));
            }
        }

        if (this.sharpness.getValue()) {
            int j = this.enchantmentLevel(stack, Enchantments.SHARPNESS);
            if (j > 0) {
                d0 += (1.0 + 0.5 * (double)(j - 1)) * 3.0 * (isOnFire ? 1.5 : 1.0);
            }
        }

        if (this.smite.getValue() && isIn) {
            int k = this.enchantmentLevel(stack, Enchantments.SMITE);
            if (k > 0) {
                d0 += (double)(k * 5) * (isOnFire ? 1.5 : 1.0);
            }
        }

        if (this.baneOfArthropods.getValue() && isIn2) {
            int l = this.enchantmentLevel(stack, Enchantments.BANE_OF_ARTHROPODS);
            if (l > 0) {
                d0 += (double)(l * 5) * (isOnFire ? 1.5 : 1.0);
            }
        }

        if (this.sweepingEdge.getValue()) {
            d0 += (double)(this.enchantmentLevel(stack, Enchantments.SWEEPING_EDGE) * 3);
        }

        return d0;
    }

    private int enchantmentLevel(ItemStack stack, RegistryKey<Enchantment> registryKey) {
        Registry<Enchantment> orThrow = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
        var optional = orThrow.getEntry(registryKey.getValue());
        return optional.<Integer>map(reference -> EnchantmentHelper.getLevel(reference, stack)).orElse(0);
    }

    private void swapTo(int bestSlot) {
        if (bestSlot >= 0 && bestSlot <= 8 && bestSlot != mc.player.getInventory().getSelectedSlot()) {
            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            mc.player.getInventory().setSelectedSlot(bestSlot);
            mc.interactionManager.syncSelectedSlot();
            if (this.swapBack.getValue()) {
                this.selectedSlot = selectedSlot;
                this.flag6 = true;
                this.swapBackDelay2 = (int)this.swapBackDelay.getValue().floatValue();
            }
        }
    }

    private int findSlot(Predicate<ItemStack> predicate) {
        for (int i = 0; i < 9; i++) {
            if (predicate.test(mc.player.getInventory().getStack(i))) {
                return i;
            }
        }

        return -1;
    }

    private double impalingScore(ItemStack stack, boolean isIn) {
        return !isIn ? 0.0 : (double)(this.enchantmentLevel(stack, Enchantments.IMPALING) * 5);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (this.flag6 && this.swapBackDelay2-- <= 0) {
            if (mc.player != null && this.selectedSlot != -1) {
                mc.player.getInventory().setSelectedSlot(this.selectedSlot);
                mc.interactionManager.syncSelectedSlot();
            }

            this.flag6 = false;
            this.selectedSlot = -1;
        }
    }

    private double spearScore(ItemStack stack) {
        if (!stack.isIn(TAG_KEY)) {
            return 0.0;
        } else {
            double d0 = 2.0;
            if (this.lunge.getValue() && this.hasEnchantment(stack, LUNGE)) {
                d0 += 6.0;
            }

            return d0;
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (mc.player != null && mc.world != null && !this.flag6 && attackEvent.getTarget() instanceof LivingEntity living) {
            this.swapTo(this.findBestSlot(living));
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.swapBackDelay2 = 0;
        this.flag6 = false;
    }
}

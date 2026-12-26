package zelesta.topka.features.module.impl.player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.registry.Registry;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.network.packet.c2s.play.BundleItemSelectedC2SPacket;
import net.minecraft.component.type.AttributeModifiersComponent.Entry;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.utils.other.CooldownTimer;
import zelesta.topka.other.utils.other.ServerUtil;
import zelesta.topka.other.utils.player.ArmorSwapUtil;

@ModuleInfo(
    name = "Auto Armor",
    desc = "Auto equips best armor",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class AutoArmor extends Module {
    public final BooleanSetting notWhileMoving = new BooleanSetting(this, "Not while moving", true);
    public final BooleanSetting onlyPvp = new BooleanSetting(this, "Only in PvP", false);
    public final ModeSetting enchantPriority = new ModeSetting(this, "Enchant priority", "None", "Blast protection", "Protection", "Projectile protection");
    public final NumberSetting minDurability = new NumberSetting(this, "Min durability", 0.0F, 0.0F, 100.0F, 5.0F);
    public final BooleanSetting noBinding = new BooleanSetting(this, "No binding", true);
    public final BooleanSetting autoElytra = new BooleanSetting(this, "Auto elytra", true);
    public final NumberSetting delay = new NumberSetting(this, "Delay (ms)", 100.0F, 0.0F, 1000.0F, 10.0F);
    public final BooleanSetting randomOrder = new BooleanSetting(this, "Random order", false);
    private static final float FLOAT_VALUE_31 = 41.0F;
    private static final float FLOAT_VALUE_32 = 20.0F;
    private static final double DOUBLE_VALUE_93 = 1.0E-4;
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private final CooldownTimer cooldownTimer21 = new CooldownTimer();
    private final List<Integer> list6 = new ArrayList<>(List.of(0, 1, 2, 3));

    public static AutoArmor get() {
        return Modules.get(AutoArmor.class);
    }

    private boolean isBetterArmor(ItemStack equippedStack, EquipmentSlot equipmentSlot) {
        if (equippedStack != null && !equippedStack.isEmpty()) {
            EquippableComponent equippableComponent = (EquippableComponent)equippedStack.get(DataComponentTypes.EQUIPPABLE);
            if (equippableComponent == null || equippableComponent.slot() != equipmentSlot) {
                return false;
            } else if (equipmentSlot == EquipmentSlot.CHEST && equippedStack.isOf(Items.ELYTRA)) {
                return false;
            } else {
                if (equippedStack.getMaxDamage() > 0) {
                    float f = (float)(equippedStack.getMaxDamage() - equippedStack.getDamage()) / (float)equippedStack.getMaxDamage() * 100.0F;
                    if (f < this.minDurability.getValue()) {
                        return false;
                    }
                }

                return !this.noBinding.getValue() || this.enchantmentLevel(equippedStack, Enchantments.BINDING_CURSE) <= 0;
            }
        } else {
            return false;
        }
    }

    private int enchantmentLevel(ItemStack stack, RegistryKey<Enchantment> registryKey) {
        Registry<Enchantment> orThrow = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
        var optional = orThrow.getEntry(registryKey.getValue());
        return optional.<Integer>map(reference -> EnchantmentHelper.getLevel(reference, stack)).orElse(0);
    }

    private float armorScore(ItemStack equippedStack) {
        if (equippedStack.isEmpty()) {
            return 0.0F;
        } else {
            float f = 0.0F;
            Registry orThrow = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
            Optional optional = orThrow.getEntry(Enchantments.PROTECTION.getValue());
            if (optional.isPresent()) {
                f += (float)EnchantmentHelper.getLevel((RegistryEntry)optional.get(), equippedStack);
            }

            if (this.enchantPriority.is("Blast protection")) {
                f += 100.0F * (float)this.enchantmentLevel(equippedStack, Enchantments.BLAST_PROTECTION);
            } else if (this.enchantPriority.is("Projectile protection")) {
                f += 100.0F * (float)this.enchantmentLevel(equippedStack, Enchantments.PROJECTILE_PROTECTION);
            }

            AttributeModifiersComponent attributeModifiersComponent = (AttributeModifiersComponent)equippedStack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
            if (attributeModifiersComponent != null) {
                for (Entry entry : attributeModifiersComponent.modifiers()) {
                    if (entry.attribute() == EntityAttributes.ARMOR || entry.attribute() == EntityAttributes.ARMOR_TOUGHNESS) {
                        f = (float)((double)f + entry.modifier().value());
                    }
                }
            }

            return f;
        }
    }

    private int findElytraSlot() {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (this.isBetterArmor(stack, EquipmentSlot.CHEST)) {
                float f = this.armorScore(stack);
                if (f > this.armorScore(mc.player.getEquippedStack(EquipmentSlot.CHEST))) {
                    return i;
                }
            }
        }

        return -1;
    }

    private void tickElytraReplace() {
        if (mc.player.isGliding()) {
            if (!mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA) && this.findElytraItem() != -1) {
                ArmorSwapUtil.equipChest(Items.ELYTRA);
            }
        } else if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
            && mc.player.isOnGround()
            && mc.player.getVelocity().horizontalLengthSquared() < 1.0E-4) {
            int elytraSlot = this.findElytraSlot();
            if (elytraSlot != -1) {
                ArmorSwapUtil.swapIntoArmorHandler(elytraSlot < 9 ? elytraSlot + 36 : elytraSlot, 6);
            }
        }
    }

    private int findElytraItem() {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.ELYTRA)) {
                return i;
            }
        }

        return -1;
    }

    private float remainingDurability(ItemStack equippedStack) {
        return equippedStack.isEmpty() ? 0.0F : (float)(equippedStack.getMaxDamage() - equippedStack.getDamage());
    }

    private boolean isAlmostBroken(ItemStack equippedStack) {
        return !equippedStack.isEmpty() && equippedStack.getMaxDamage() > 0 && (float)(equippedStack.getMaxDamage() - equippedStack.getDamage()) < 41.0F;
    }

    private boolean equipBest(int var1) {
        EquipmentSlot equipmentSlot = EQUIPMENT_SLOTS[var1];
        ItemStack equippedStack = mc.player.getEquippedStack(equipmentSlot);
        boolean isAlmostBroken = this.isAlmostBroken(equippedStack);
        float f = isAlmostBroken ? this.remainingDurability(equippedStack) + 20.0F : this.armorScore(equippedStack);
        int i = -1;
        int j = -1;

        for (int k = 0; k < 36; k++) {
            ItemStack stack = mc.player.getInventory().getStack(k);
            if (this.isBetterArmor(stack, equipmentSlot)) {
                float f1 = isAlmostBroken ? this.remainingDurability(stack) : this.armorScore(stack);
                if (f1 > f) {
                    f = f1;
                    i = k;
                    j = -1;
                }
            }

            BundleContentsComponent bundleContentsComponent = (BundleContentsComponent)stack.get(DataComponentTypes.BUNDLE_CONTENTS);
            if (bundleContentsComponent != null) {
                for (int l = 0; l < bundleContentsComponent.size(); l++) {
                    ItemStack stack2 = bundleContentsComponent.get(l);
                    if (this.isBetterArmor(stack2, equipmentSlot)) {
                        float f2 = isAlmostBroken ? this.remainingDurability(stack2) : this.armorScore(stack2);
                        if (f2 > f) {
                            f = f2;
                            i = k;
                            j = l;
                        }
                    }
                }
            }
        }

        if (i == -1) {
            return false;
        } else {
            int i1 = i < 9 ? i + 36 : i;
            if (j != -1) {
                int j1 = -1;

                for (int k1 = 9; k1 < 45; k1++) {
                    if (mc.player.playerScreenHandler.getSlot(k1).getStack().isEmpty()) {
                        j1 = k1;
                        break;
                    }
                }

                if (j1 == -1) {
                    return false;
                }

                mc.player.networkHandler.sendPacket(new BundleItemSelectedC2SPacket(i1, j));
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i1, 1, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, j1, 0, SlotActionType.PICKUP, mc.player);
                i1 = j1;
            }

            return ArmorSwapUtil.swapIntoArmorHandler(i1, 5 + var1);
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && mc.player.isAlive()
            && (!this.onlyPvp.getValue() || ServerUtil.isPvp())) {
            boolean flag = false;

            for (EquipmentSlot equipmentSlot : EQUIPMENT_SLOTS) {
                if (this.isAlmostBroken(mc.player.getEquippedStack(equipmentSlot))) {
                    flag = true;
                    break;
                }
            }

            if (!flag) {
                if (!this.cooldownTimer21.finished((double)this.delay.getValue().floatValue())) {
                    return;
                }

                if (this.notWhileMoving.getValue() && mc.player.getVelocity().horizontalLengthSquared() > 1.0E-4) {
                    return;
                }
            }

            boolean flag1 = false;
            if (this.randomOrder.getValue()) {
                Collections.shuffle(this.list6);
            } else {
                this.list6.sort(null);
            }

            for (int i : this.list6) {
                if (!this.autoElytra.getValue()
                    || i != 1
                    || !mc.player.isGliding() && !mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                    if (this.equipBest(i)) {
                        this.cooldownTimer21.reset();
                        return;
                    }
                } else {
                    flag1 = true;
                }
            }

            if (flag1) {
                this.tickElytraReplace();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.cooldownTimer21.reset();
    }
}

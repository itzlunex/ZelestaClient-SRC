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
    private static final float FLOAT_VALUE = 41.0F;
    private static final float FLOAT_VALUE_2 = 20.0F;
    private static final double DOUBLE_VALUE = 1.0E-4;
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private final CooldownTimer cooldownTimer = new CooldownTimer();
    private final List<Integer> list = new ArrayList<>(List.of(0, 1, 2, 3));

    public static AutoArmor get() {
        return Modules.get(AutoArmor.class);
    }

    private boolean priv_jgb(ItemStack var1, EquipmentSlot var2) {
        if (var1 != null && !var1.isEmpty()) {
            EquippableComponent equippablecomponent = (EquippableComponent)var1.get(DataComponentTypes.EQUIPPABLE);
            if (equippablecomponent == null || equippablecomponent.slot() != var2) {
                return false;
            } else if (var2 == EquipmentSlot.CHEST && var1.isOf(Items.ELYTRA)) {
                return false;
            } else {
                if (var1.getMaxDamage() > 0) {
                    float f = (float)(var1.getMaxDamage() - var1.getDamage()) / (float)var1.getMaxDamage() * 100.0F;
                    if (f < this.minDurability.getValue()) {
                        return false;
                    }
                }

                return !this.noBinding.getValue() || this.priv_hgb(var1, Enchantments.BINDING_CURSE) <= 0;
            }
        } else {
            return false;
        }
    }

    private int priv_hgb(ItemStack var1, RegistryKey<Enchantment> var2) {
        Registry<Enchantment> registry = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
        var optional = registry.getEntry(var2.getValue());
        return optional.<Integer>map(var1xx -> EnchantmentHelper.getLevel(var1xx, var1)).orElse(0);
    }

    private float priv_qgb(ItemStack var1) {
        if (var1.isEmpty()) {
            return 0.0F;
        } else {
            float f = 0.0F;
            Registry registry = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
            Optional optional = registry.getEntry(Enchantments.PROTECTION.getValue());
            if (optional.isPresent()) {
                f += (float)EnchantmentHelper.getLevel((RegistryEntry)optional.get(), var1);
            }

            if (this.enchantPriority.is("Blast protection")) {
                f += 100.0F * (float)this.priv_hgb(var1, Enchantments.BLAST_PROTECTION);
            } else if (this.enchantPriority.is("Projectile protection")) {
                f += 100.0F * (float)this.priv_hgb(var1, Enchantments.PROJECTILE_PROTECTION);
            }

            AttributeModifiersComponent attributemodifierscomponent = (AttributeModifiersComponent)var1.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
            if (attributemodifierscomponent != null) {
                for (Entry entry : attributemodifierscomponent.modifiers()) {
                    if (entry.attribute() == EntityAttributes.ARMOR || entry.attribute() == EntityAttributes.ARMOR_TOUGHNESS) {
                        f = (float)((double)f + entry.modifier().value());
                    }
                }
            }

            return f;
        }
    }

    private int priv_tgb() {
        for (int i = 0; i < 36; i++) {
            ItemStack itemstack = mc.player.getInventory().getStack(i);
            if (this.priv_jgb(itemstack, EquipmentSlot.CHEST)) {
                float f = this.priv_qgb(itemstack);
                if (f > this.priv_qgb(mc.player.getEquippedStack(EquipmentSlot.CHEST))) {
                    return i;
                }
            }
        }

        return -1;
    }

    private void priv_agb() {
        if (mc.player.isGliding()) {
            if (!mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA) && this.priv_bgb() != -1) {
                ArmorSwapUtil.equipChest(Items.ELYTRA);
            }
        } else if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
            && mc.player.isOnGround()
            && mc.player.getVelocity().horizontalLengthSquared() < 1.0E-4) {
            int i = this.priv_tgb();
            if (i != -1) {
                ArmorSwapUtil.swapIntoArmorHandler(i < 9 ? i + 36 : i, 6);
            }
        }
    }

    private int priv_bgb() {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.ELYTRA)) {
                return i;
            }
        }

        return -1;
    }

    private float priv_dgb(ItemStack var1) {
        return var1.isEmpty() ? 0.0F : (float)(var1.getMaxDamage() - var1.getDamage());
    }

    private boolean priv_kgb(ItemStack var1) {
        return !var1.isEmpty() && var1.getMaxDamage() > 0 && (float)(var1.getMaxDamage() - var1.getDamage()) < 41.0F;
    }

    private boolean priv_cgb(int var1) {
        EquipmentSlot equipmentslot = EQUIPMENT_SLOTS[var1];
        ItemStack itemstack = mc.player.getEquippedStack(equipmentslot);
        boolean flag = this.priv_kgb(itemstack);
        float f = flag ? this.priv_dgb(itemstack) + 20.0F : this.priv_qgb(itemstack);
        int i = -1;
        int j = -1;

        for (int k = 0; k < 36; k++) {
            ItemStack itemstack1 = mc.player.getInventory().getStack(k);
            if (this.priv_jgb(itemstack1, equipmentslot)) {
                float f1 = flag ? this.priv_dgb(itemstack1) : this.priv_qgb(itemstack1);
                if (f1 > f) {
                    f = f1;
                    i = k;
                    j = -1;
                }
            }

            BundleContentsComponent bundlecontentscomponent = (BundleContentsComponent)itemstack1.get(DataComponentTypes.BUNDLE_CONTENTS);
            if (bundlecontentscomponent != null) {
                for (int l = 0; l < bundlecontentscomponent.size(); l++) {
                    ItemStack itemstack2 = bundlecontentscomponent.get(l);
                    if (this.priv_jgb(itemstack2, equipmentslot)) {
                        float f2 = flag ? this.priv_dgb(itemstack2) : this.priv_qgb(itemstack2);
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
    public void onTick(TickEvent var1) {
        if (mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && mc.player.isAlive()
            && (!this.onlyPvp.getValue() || ServerUtil.isPvp())) {
            boolean flag = false;

            for (EquipmentSlot equipmentslot : EQUIPMENT_SLOTS) {
                if (this.priv_kgb(mc.player.getEquippedStack(equipmentslot))) {
                    flag = true;
                    break;
                }
            }

            if (!flag) {
                if (!this.cooldownTimer.finished((double)this.delay.getValue().floatValue())) {
                    return;
                }

                if (this.notWhileMoving.getValue() && mc.player.getVelocity().horizontalLengthSquared() > 1.0E-4) {
                    return;
                }
            }

            boolean flag1 = false;
            if (this.randomOrder.getValue()) {
                Collections.shuffle(this.list);
            } else {
                this.list.sort(null);
            }

            for (int i : this.list) {
                if (!this.autoElytra.getValue()
                    || i != 1
                    || !mc.player.isGliding() && !mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                    if (this.priv_cgb(i)) {
                        this.cooldownTimer.reset();
                        return;
                    }
                } else {
                    flag1 = true;
                }
            }

            if (flag1) {
                this.priv_agb();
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
        this.cooldownTimer.reset();
    }
}

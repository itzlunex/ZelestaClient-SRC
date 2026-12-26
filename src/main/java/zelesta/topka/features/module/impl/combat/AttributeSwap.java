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
    private static final Identifier IDENTIFIER = Identifier.of("minecraft", "lunge");
    private static final Identifier IDENTIFIER_2 = Identifier.of("minecraft", "wind_burst");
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
    private int intValue;
    private boolean flag;
    private int intValue2 = -1;

    public static AttributeSwap get() {
        return Modules.get(AttributeSwap.class);
    }

    private boolean priv_xcq(ItemStack var1, Identifier var2) {
        Registry registry = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
        Optional optional = registry.getEntry(var2);
        if (optional.isEmpty()) {
            return false;
        } else {
            RegistryEntry registryentry = (RegistryEntry)optional.get();
            return EnchantmentHelper.getLevel(registryentry, var1) > 0;
        }
    }

    private int priv_jcq(LivingEntity var1) {
        if (this.mode.is("Simple")) {
            return (int)this.targetSlot.getValue().floatValue() - 1;
        } else {
            ItemStack itemstack = mc.player.getMainHandStack();
            if (this.shieldBreaker.getValue() && var1.isBlocking() && !(itemstack.getItem() instanceof AxeItem)) {
                int i = this.priv_hcq(var0 -> var0.getItem() instanceof AxeItem);
                if (i != -1) {
                    return i;
                }
            }

            boolean flag6 = mc.player.fallDistance > 1.5;
            boolean flagx = var1 instanceof PlayerEntity;
            boolean flag1 = var1.isOnFire();
            boolean flag2 = var1.getType().isIn(EntityTypeTags.SENSITIVE_TO_SMITE);
            boolean flag3 = var1.getType().isIn(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS);
            boolean flag4 = var1.getType().isIn(EntityTypeTags.AQUATIC);
            boolean flag5 = var1.hasStatusEffect(StatusEffects.FIRE_RESISTANCE);
            double d0 = (double)var1.getArmor();
            float f = var1.getHealth();
            int j = -1;
            double d1 = this.priv_kcq(itemstack, flag6, flagx, flag1, flag5, flag2, flag3, flag4, d0, f);

            for (int k = 0; k < 9; k++) {
                if (k != mc.player.getInventory().getSelectedSlot()) {
                    ItemStack itemstack1 = mc.player.getInventory().getStack(k);
                    if (!itemstack1.isEmpty() || !this.durabilitySaver.getValue()) {
                        double d2 = this.priv_kcq(itemstack1, flag6, flagx, flag1, flag5, flag2, flag3, flag4, d0, f);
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

    private double priv_qcq(ItemStack var1, boolean var2, double var3) {
        double d0 = 0.0;
        if (this.breach.getValue() && var3 > 0.0) {
            int i = this.priv_scq(var1, Enchantments.BREACH);
            if (i > 0) {
                d0 += (double)i * var3 * 0.3;
            }
        }

        if (this.density.getValue() && var2) {
            int j = this.priv_scq(var1, Enchantments.DENSITY);
            if (j > 0) {
                d0 += 50.0 + (double)j * mc.player.fallDistance * 2.0;
            }
        }

        if (this.windBurst.getValue() && var2 && this.priv_xcq(var1, IDENTIFIER_2)) {
            d0 += 20.0;
        }

        if (this.regularMace.getValue() && var2 && var1.getItem() instanceof MaceItem) {
            d0 += 40.0;
        }

        return d0;
    }

    private double priv_kcq(
        ItemStack var1, boolean var2, boolean var3, boolean var4, boolean var5, boolean var6, boolean var7, boolean var8, double var9, float var11
    ) {
        double d0 = 0.0;
        if (this.durabilitySaver.getValue() && var1.isDamageable()) {
            int i = this.priv_scq(var1, Enchantments.UNBREAKING);
            if (i > 0) {
                d0 += (double)i * 0.05;
            }
        }

        if (var1.isEmpty()) {
            return d0;
        } else {
            if (this.swordSwapping.getValue()) {
                d0 += this.priv_dcq(var1, var3, var4, var5, var6, var7, var11);
            }

            if (this.maceSwapping.getValue()) {
                d0 += this.priv_qcq(var1, var2, var9);
            }

            if (this.impaling.getValue()) {
                d0 += this.priv_rcq(var1, var8);
            }

            if (this.spearSwapping.getValue()) {
                d0 += this.priv_zcq(var1);
            }

            return d0;
        }
    }

    private double priv_dcq(ItemStack var1, boolean var2, boolean var3, boolean var4, boolean var5, boolean var6, float var7) {
        double d0 = 0.0;
        if (this.fireAspect.getValue() && !var3 && !var4) {
            d0 += this.priv_scq(var1, Enchantments.FIRE_ASPECT) > 0 ? 30.0 : 0.0;
        }

        if (this.looting.getValue() && !var2) {
            int i = this.priv_scq(var1, Enchantments.LOOTING);
            if (i > 0) {
                d0 += (double)(i * (!(var7 < 20.0F) && !var3 ? 5 : 10));
            }
        }

        if (this.sharpness.getValue()) {
            int j = this.priv_scq(var1, Enchantments.SHARPNESS);
            if (j > 0) {
                d0 += (1.0 + 0.5 * (double)(j - 1)) * 3.0 * (var3 ? 1.5 : 1.0);
            }
        }

        if (this.smite.getValue() && var5) {
            int k = this.priv_scq(var1, Enchantments.SMITE);
            if (k > 0) {
                d0 += (double)(k * 5) * (var3 ? 1.5 : 1.0);
            }
        }

        if (this.baneOfArthropods.getValue() && var6) {
            int l = this.priv_scq(var1, Enchantments.BANE_OF_ARTHROPODS);
            if (l > 0) {
                d0 += (double)(l * 5) * (var3 ? 1.5 : 1.0);
            }
        }

        if (this.sweepingEdge.getValue()) {
            d0 += (double)(this.priv_scq(var1, Enchantments.SWEEPING_EDGE) * 3);
        }

        return d0;
    }

    private int priv_scq(ItemStack var1, RegistryKey<Enchantment> var2) {
        Registry<Enchantment> registry = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
        var optional = registry.getEntry(var2.getValue());
        return optional.<Integer>map(var1xx -> EnchantmentHelper.getLevel(var1xx, var1)).orElse(0);
    }

    private void priv_ccq(int var1) {
        if (var1 >= 0 && var1 <= 8 && var1 != mc.player.getInventory().getSelectedSlot()) {
            int i = mc.player.getInventory().getSelectedSlot();
            mc.player.getInventory().setSelectedSlot(var1);
            mc.interactionManager.syncSelectedSlot();
            if (this.swapBack.getValue()) {
                this.intValue2 = i;
                this.flag = true;
                this.intValue = (int)this.swapBackDelay.getValue().floatValue();
            }
        }
    }

    private int priv_hcq(Predicate<ItemStack> var1) {
        for (int i = 0; i < 9; i++) {
            if (var1.test(mc.player.getInventory().getStack(i))) {
                return i;
            }
        }

        return -1;
    }

    private double priv_rcq(ItemStack var1, boolean var2) {
        return !var2 ? 0.0 : (double)(this.priv_scq(var1, Enchantments.IMPALING) * 5);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (this.flag && this.intValue-- <= 0) {
            if (mc.player != null && this.intValue2 != -1) {
                mc.player.getInventory().setSelectedSlot(this.intValue2);
                mc.interactionManager.syncSelectedSlot();
            }

            this.flag = false;
            this.intValue2 = -1;
        }
    }

    private double priv_zcq(ItemStack var1) {
        if (!var1.isIn(TAG_KEY)) {
            return 0.0;
        } else {
            double d0 = 2.0;
            if (this.lunge.getValue() && this.priv_xcq(var1, IDENTIFIER)) {
                d0 += 6.0;
            }

            return d0;
        }
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (mc.player != null && mc.world != null && !this.flag && var1.getTarget() instanceof LivingEntity livingentity) {
            this.priv_ccq(this.priv_jcq(livingentity));
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.intValue = 0;
        this.flag = false;
    }
}

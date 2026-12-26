package zelesta.topka.features.module.impl.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.InteractItemAccess;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.utils.other.ServerUtil;
import zelesta.topka.other.utils.other.TimerUtil;

@ModuleInfo(
    name = "Auto Potion",
    desc = "Auto splash potions",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class AutoPotion extends Module {
    private static final long LONG_VALUE = 3000L;
    private static final double DOUBLE_VALUE = 3.5;
    private static final double DOUBLE_VALUE_2 = 0.03;
    private static final double DOUBLE_VALUE_3 = 0.5;
    private static final double DOUBLE_VALUE_4 = 20.0;
    public final MultiModeSetting potions = new MultiModeSetting(
        this,
        "Potions",
        new BooleanSetting("Strength", true),
        new BooleanSetting("Speed", true),
        new BooleanSetting("Fire Resistance", true),
        new BooleanSetting("Regeneration", true)
    );
    public final NumberSetting delay = new NumberSetting(this, "Delay", 500.0F, 100.0F, 2000.0F, 50.0F);
    public final BooleanSetting onlyPvp = new BooleanSetting(this, "Only in PvP", false);
    public final BooleanSetting searchInventory = new BooleanSetting(this, "Search inventory", true);
    public final BooleanSetting healthPotion = new BooleanSetting(this, "Health potion", true);
    public final BooleanSetting autoDisable = new BooleanSetting(this, "Auto disable", false);
    public final NumberSetting healthThreshold = new NumberSetting(this, "Health threshold", 8.0F, 1.0F, 19.0F, 0.5F).setVisible(this.healthPotion::getValue);
    public final BooleanSetting wallsAndCeiling = new BooleanSetting(this, "Walls and ceiling", true);
    public final BooleanSetting sulfuricAcid = new BooleanSetting(this, "Sulfuric Acid", false);
    public final NumberSetting sulfuricHealth = new NumberSetting(this, "Sulfuric health", 6.0F, 1.0F, 19.0F, 0.5F).setVisible(this.sulfuricAcid::getValue);
    private final TimerUtil timerUtil = new TimerUtil();
    private final TimerUtil timerUtil2 = new TimerUtil();
    private final TimerUtil timerUtil3 = new TimerUtil();
    private int intValue = -1;
    private BooleanSupplier booleanSupplier;

    private boolean priv_jmm(ItemStack var1) {
        return var1.isOf(Items.SPLASH_POTION) && !mc.player.getItemCooldownManager().isCoolingDown(var1);
    }

    private void priv_cmm() {
        if (this.intValue != -1 && mc.player != null) {
            mc.player.getInventory().setSelectedSlot(this.intValue);
            if (mc.player.networkHandler != null) {
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.intValue));
            }

            this.intValue = -1;
        }
    }

    private Integer priv_hmm(RegistryEntry<StatusEffect> var1) {
        int i = this.searchInventory.getValue() ? 36 : 9;

        for (int j = 0; j < i; j++) {
            ItemStack itemstack = mc.player.getInventory().getStack(j);
            if (this.priv_jmm(itemstack)) {
                PotionContentsComponent potioncontentscomponent = (PotionContentsComponent)itemstack.get(DataComponentTypes.POTION_CONTENTS);
                if (potioncontentscomponent != null) {
                    for (StatusEffectInstance statuseffectinstance : potioncontentscomponent.getEffects()) {
                        if (statuseffectinstance.getEffectType().value() == var1.value()) {
                            return j;
                        }
                    }
                }
            }
        }

        return null;
    }

    private List<RegistryEntry<StatusEffect>> priv_xmm(ItemStack var1) {
        ArrayList arraylist = new ArrayList();
        PotionContentsComponent potioncontentscomponent = (PotionContentsComponent)var1.get(DataComponentTypes.POTION_CONTENTS);
        if (potioncontentscomponent == null) {
            return arraylist;
        } else {
            for (StatusEffectInstance statuseffectinstance : potioncontentscomponent.getEffects()) {
                RegistryEntry registryentry = statuseffectinstance.getEffectType();
                String s = this.priv_emm(registryentry);
                if (s != null && this.potions.getValue(s) && !mc.player.hasStatusEffect(registryentry)) {
                    arraylist.add(registryentry);
                }
            }

            return arraylist;
        }
    }

    private Rotation priv_qmm(Vec3d var1) {
        Vec3d vec3d = mc.player.getEyePos();
        double d0 = var1.x - vec3d.x;
        double d1 = var1.y - vec3d.y;
        double d2 = var1.z - vec3d.z;
        float f = (float)Math.toDegrees(Math.atan2(d2, d0)) - 90.0F;
        float f1 = (float)(-Math.toDegrees(Math.atan2(d1, Math.hypot(d0, d2))));
        return new Rotation(f, f1);
    }

    private Rotation priv_zmm() {
        float f = mc.player.getYaw();
        if (this.priv_smm(90.0F, f, 3.5)) {
            return this.priv_rmm();
        } else if (!this.wallsAndCeiling.getValue()) {
            return null;
        } else {
            Float f1 = null;

            for (int b0 = 0; b0 < 360; b0 += 45) {
                float f2 = f + MathHelper.wrapDegrees((float)b0 - f);
                if (this.priv_smm(5.0F, f2, 0.5)) {
                    f1 = f2;
                }
            }

            if (f1 == null) {
                this.timerUtil2.reset();
            } else if (this.timerUtil2.isReached(300L)) {
                return new Rotation(f1, 5.0F);
            }

            if (!this.priv_smm(-90.0F, f, 0.5)) {
                this.timerUtil3.reset();
            } else if (this.timerUtil3.isReached(300L)) {
                return new Rotation(f, -90.0F);
            }

            return null;
        }
    }

    private Rotation priv_rmm() {
        float f = mc.player.getYaw();
        double d0 = mc.player.getX() - mc.player.lastX;
        double d1 = mc.player.getZ() - mc.player.lastZ;
        double d2 = Math.hypot(d0, d1);
        if (d2 < 0.03) {
            return new Rotation(f, 90.0F);
        } else {
            float f1 = (float)Math.toDegrees(Math.atan2(d0, -d1));
            float f2 = 90.0F;
            double d3 = Double.MAX_VALUE;

            for (int i = 90; i >= 0; i--) {
                double d4 = Math.sin(Math.toRadians((double)i - 20.0));
                double d5 = Math.cos(Math.toRadians((double)i));
                double d6 = Math.abs(0.5 * d5 / Math.hypot(d5, d4) - d2);
                if (d6 < d3) {
                    d3 = d6;
                    f2 = (float)i;
                }
            }

            return new Rotation(f1, f2);
        }
    }

    private boolean priv_bmm(int var1, Rotation var2) {
        int i = mc.player.getInventory().getSelectedSlot();
        int j = mc.player.playerScreenHandler.syncId;
        mc.interactionManager.clickSlot(j, var1, i, SlotActionType.SWAP, mc.player);

        boolean flag;
        try {
            flag = this.priv_tmm(var2);
        } finally {
            mc.interactionManager.clickSlot(j, var1, i, SlotActionType.SWAP, mc.player);
        }

        return flag;
    }

    private boolean priv_kmm() {
        for (int i = 0; i < 36; i++) {
            ItemStack itemstack = mc.player.getInventory().getStack(i);
            if (itemstack.isOf(Items.ENCHANTED_GOLDEN_APPLE) && !mc.player.getItemCooldownManager().isCoolingDown(itemstack)) {
                return true;
            }
        }

        return false;
    }

    private boolean priv_bbml(int var1, Rotation var2, BooleanSupplier var3) {
        if (var2 != null && this.timerUtil.isReached((long)this.delay.getValue().floatValue())) {
            this.intValue = mc.player.getInventory().getSelectedSlot();

            boolean flag;
            try {
                flag = var1 < 9 ? this.priv_amm(var1, var2) : this.priv_bmm(var1, var2);
            } finally {
                this.priv_cmm();
            }

            this.timerUtil.reset();
            if (flag) {
                this.booleanSupplier = var3;
            }

            return flag;
        } else {
            return false;
        }
    }

    private PlayerEntity priv_dmm() {
        for (PlayerEntity playerentity : mc.world.getPlayers()) {
            if (playerentity != mc.player
                && playerentity.isAlive()
                && !(mc.player.distanceTo(playerentity) >= 5.0F)
                && !Client.get().friendManager().isFriend(playerentity.getName().getString())) {
                return playerentity;
            }
        }

        return null;
    }

    private boolean priv_amm(int var1, Rotation var2) {
        mc.player.getInventory().setSelectedSlot(var1);
        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(var1));
        return this.priv_tmm(var2);
    }

    private boolean priv_tmm(Rotation var1) {
        boolean flag = ((InteractItemAccess)mc.interactionManager).zelesta$interactItemWithRotation(mc.player, Hand.MAIN_HAND, var1).isAccepted();
        if (flag) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }

        return flag;
    }

    private boolean priv_smm(float var1, float var2, double var3) {
        Vec3d vec3d = mc.player.getEyePos();
        return mc.world
                .raycast(
                    new RaycastContext(
                        vec3d,
                        vec3d.add(Vec3d.fromPolar(var1, var2).multiply(var3)),
                        ShapeType.COLLIDER,
                        FluidHandling.NONE,
                        mc.player
                    )
                )
                .getType()
            == Type.BLOCK;
    }

    private String priv_emm(RegistryEntry<StatusEffect> var1) {
        if (var1.value() == StatusEffects.STRENGTH.value()) {
            return "Strength";
        } else if (var1.value() == StatusEffects.SPEED.value()) {
            return "Speed";
        } else if (var1.value() == StatusEffects.FIRE_RESISTANCE.value()) {
            return "Fire Resistance";
        } else {
            return var1.value() == StatusEffects.REGENERATION.value() ? "Regeneration" : null;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.booleanSupplier = null;
        this.intValue = -1;
        this.timerUtil.reset();
        this.timerUtil2.reset();
        this.timerUtil3.reset();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && mc.player.networkHandler != null
            && (!this.onlyPvp.getValue() || ServerUtil.isPvp())
            && mc.currentScreen == null
            && !mc.player.isUsingItem()) {
            if (this.booleanSupplier != null) {
                if (!this.booleanSupplier.getAsBoolean() && !this.timerUtil.isReached(3000L)) {
                    return;
                }

                this.booleanSupplier = null;
            }

            float f = mc.player.getHealth();
            float f1 = f + mc.player.getAbsorptionAmount();
            if (this.sulfuricAcid.getValue() && f1 <= this.sulfuricHealth.getValue()) {
                PlayerEntity playerentity = this.priv_dmm();
                Integer integer = this.priv_hmm(StatusEffects.WEAKNESS);
                if (playerentity != null && integer != null && this.priv_hmm(StatusEffects.INSTANT_HEALTH) == null && !this.priv_kmm()) {
                    boolean flag = playerentity.hasStatusEffect(StatusEffects.WEAKNESS);
                    this.priv_bbml(integer, this.priv_qmm(playerentity.getEntityPos()), () -> !flag && playerentity.hasStatusEffect(StatusEffects.WEAKNESS));
                    return;
                }
            }

            if (this.healthPotion.getValue() && f1 <= this.healthThreshold.getValue()) {
                Integer integer1 = this.priv_hmm(StatusEffects.INSTANT_HEALTH);
                if (integer1 != null) {
                    this.priv_bbml(integer1, this.priv_zmm(), () -> mc.player.getHealth() > f);
                    return;
                }
            }

            Rotation rotation = this.priv_zmm();
            if (rotation != null) {
                int j = this.searchInventory.getValue() ? 36 : 9;

                for (int i = 0; i < j; i++) {
                    ItemStack itemstack = mc.player.getInventory().getStack(i);
                    if (this.priv_jmm(itemstack)) {
                        List<RegistryEntry<StatusEffect>> list = this.priv_xmm(itemstack);
                        if (!list.isEmpty()) {
                            if (this.priv_bbml(i, rotation, () -> list.stream().allMatch(mc.player::hasStatusEffect)) && this.autoDisable.getValue()) {
                                this.setEnabled(false);
                            }

                            return;
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.priv_cmm();
        this.booleanSupplier = null;
    }
}

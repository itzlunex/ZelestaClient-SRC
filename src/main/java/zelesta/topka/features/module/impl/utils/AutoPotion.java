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
    private static final long LONG_VALUE_66 = 3000L;
    private static final double DOUBLE_VALUE_151 = 3.5;
    private static final double DOUBLE_VALUE_152 = 0.03;
    private static final double DOUBLE_VALUE_153 = 0.5;
    private static final double DOUBLE_VALUE_154 = 20.0;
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
    private final TimerUtil timerUtil12 = new TimerUtil();
    private final TimerUtil timerUtil13 = new TimerUtil();
    private final TimerUtil timerUtil14 = new TimerUtil();
    private int selectedSlot23 = -1;
    private BooleanSupplier booleanSupplier;

    private boolean isUsableSplashPotion(ItemStack stack) {
        return stack.isOf(Items.SPLASH_POTION) && !mc.player.getItemCooldownManager().isCoolingDown(stack);
    }

    private void restoreSlot() {
        if (this.selectedSlot23 != -1 && mc.player != null) {
            mc.player.getInventory().setSelectedSlot(this.selectedSlot23);
            if (mc.player.networkHandler != null) {
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.selectedSlot23));
            }

            this.selectedSlot23 = -1;
        }
    }

    private Integer findPotion(RegistryEntry<StatusEffect> instantHealth) {
        int i = this.searchInventory.getValue() ? 36 : 9;

        for (int j = 0; j < i; j++) {
            ItemStack stack = mc.player.getInventory().getStack(j);
            if (this.isUsableSplashPotion(stack)) {
                PotionContentsComponent potionContentsComponent = (PotionContentsComponent)stack.get(DataComponentTypes.POTION_CONTENTS);
                if (potionContentsComponent != null) {
                    for (StatusEffectInstance effect : potionContentsComponent.getEffects()) {
                        if (effect.getEffectType().value() == instantHealth.value()) {
                            return j;
                        }
                    }
                }
            }
        }

        return null;
    }

    private List<RegistryEntry<StatusEffect>> effectsOf(ItemStack stack) {
        ArrayList list = new ArrayList();
        PotionContentsComponent potionContentsComponent = (PotionContentsComponent)stack.get(DataComponentTypes.POTION_CONTENTS);
        if (potionContentsComponent == null) {
            return list;
        } else {
            for (StatusEffectInstance effect : potionContentsComponent.getEffects()) {
                RegistryEntry effectType = effect.getEffectType();
                String label = this.effectLabel(effectType);
                if (label != null && this.potions.getValue(label) && !mc.player.hasStatusEffect(effectType)) {
                    list.add(effectType);
                }
            }

            return list;
        }
    }

    private Rotation rotationTo(Vec3d entityPos) {
        Vec3d eyePos = mc.player.getEyePos();
        double deltaX = entityPos.x - eyePos.x;
        double deltaY = entityPos.y - eyePos.y;
        double deltaZ = entityPos.z - eyePos.z;
        float yaw = (float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F;
        float pitch = (float)(-Math.toDegrees(Math.atan2(deltaY, Math.hypot(deltaX, deltaZ))));
        return new Rotation(yaw, pitch);
    }

    private Rotation wallRotation() {
        float yaw = mc.player.getYaw();
        if (this.isWallWithin(90.0F, yaw, 3.5)) {
            return this.predictRotation();
        } else if (!this.wallsAndCeiling.getValue()) {
            return null;
        } else {
            Float yaw2 = null;

            for (int b0 = 0; b0 < 360; b0 += 45) {
                float yaw3 = yaw + MathHelper.wrapDegrees((float)b0 - yaw);
                if (this.isWallWithin(5.0F, yaw3, 0.5)) {
                    yaw2 = yaw3;
                }
            }

            if (yaw2 == null) {
                this.timerUtil13.reset();
            } else if (this.timerUtil13.isReached(300L)) {
                return new Rotation(yaw2, 5.0F);
            }

            if (!this.isWallWithin(-90.0F, yaw, 0.5)) {
                this.timerUtil14.reset();
            } else if (this.timerUtil14.isReached(300L)) {
                return new Rotation(yaw, -90.0F);
            }

            return null;
        }
    }

    private Rotation predictRotation() {
        float yaw = mc.player.getYaw();
        double d0 = mc.player.getX() - mc.player.lastX;
        double d1 = mc.player.getZ() - mc.player.lastZ;
        double length = Math.hypot(d0, d1);
        if (length < 0.03) {
            return new Rotation(yaw, 90.0F);
        } else {
            float angle = (float)Math.toDegrees(Math.atan2(d0, -d1));
            float pitch = 90.0F;
            double maxValue = Double.MAX_VALUE;

            for (int pitch2 = 90; pitch2 >= 0; pitch2--) {
                double sin = Math.sin(Math.toRadians((double)pitch2 - 20.0));
                double cos = Math.cos(Math.toRadians((double)pitch2));
                double maxValue2 = Math.abs(0.5 * cos / Math.hypot(cos, sin) - length);
                if (maxValue2 < maxValue) {
                    maxValue = maxValue2;
                    pitch = (float)pitch2;
                }
            }

            return new Rotation(angle, pitch);
        }
    }

    private boolean throwFromInventory(int potion, Rotation wallRotation) {
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        int syncId = mc.player.playerScreenHandler.syncId;
        mc.interactionManager.clickSlot(syncId, potion, selectedSlot, SlotActionType.SWAP, mc.player);

        boolean flag;
        try {
            flag = this.usePotion(wallRotation);
        } finally {
            mc.interactionManager.clickSlot(syncId, potion, selectedSlot, SlotActionType.SWAP, mc.player);
        }

        return flag;
    }

    private boolean hasUsablePotion() {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.ENCHANTED_GOLDEN_APPLE) && !mc.player.getItemCooldownManager().isCoolingDown(stack)) {
                return true;
            }
        }

        return false;
    }

    private boolean tryThrow(int potion, Rotation wallRotation, BooleanSupplier booleanSupplier) {
        if (wallRotation != null && this.timerUtil12.isReached((long)this.delay.getValue().floatValue())) {
            this.selectedSlot23 = mc.player.getInventory().getSelectedSlot();

            boolean flag;
            try {
                flag = potion < 9 ? this.throwFromHotbar(potion, wallRotation) : this.throwFromInventory(potion, wallRotation);
            } finally {
                this.restoreSlot();
            }

            this.timerUtil12.reset();
            if (flag) {
                this.booleanSupplier = booleanSupplier;
            }

            return flag;
        } else {
            return false;
        }
    }

    private PlayerEntity findFriend() {
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player
                && player.isAlive()
                && !(mc.player.distanceTo(player) >= 5.0F)
                && !Client.get().friendManager().isFriend(player.getName().getString())) {
                return player;
            }
        }

        return null;
    }

    private boolean throwFromHotbar(int potion, Rotation wallRotation) {
        mc.player.getInventory().setSelectedSlot(potion);
        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(potion));
        return this.usePotion(wallRotation);
    }

    private boolean usePotion(Rotation wallRotation) {
        boolean isAccepted = ((InteractItemAccess)mc.interactionManager).zelesta$interactItemWithRotation(mc.player, Hand.MAIN_HAND, wallRotation).isAccepted();
        if (isAccepted) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }

        return isAccepted;
    }

    private boolean isWallWithin(float var1, float yaw, double var3) {
        Vec3d eyePos = mc.player.getEyePos();
        return mc.world
                .raycast(
                    new RaycastContext(
                        eyePos,
                        eyePos.add(Vec3d.fromPolar(var1, yaw).multiply(var3)),
                        ShapeType.COLLIDER,
                        FluidHandling.NONE,
                        mc.player
                    )
                )
                .getType()
            == Type.BLOCK;
    }

    private String effectLabel(RegistryEntry<StatusEffect> effectType) {
        if (effectType.value() == StatusEffects.STRENGTH.value()) {
            return "Strength";
        } else if (effectType.value() == StatusEffects.SPEED.value()) {
            return "Speed";
        } else if (effectType.value() == StatusEffects.FIRE_RESISTANCE.value()) {
            return "Fire Resistance";
        } else {
            return effectType.value() == StatusEffects.REGENERATION.value() ? "Regeneration" : null;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.booleanSupplier = null;
        this.selectedSlot23 = -1;
        this.timerUtil12.reset();
        this.timerUtil13.reset();
        this.timerUtil14.reset();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && mc.player.networkHandler != null
            && (!this.onlyPvp.getValue() || ServerUtil.isPvp())
            && mc.currentScreen == null
            && !mc.player.isUsingItem()) {
            if (this.booleanSupplier != null) {
                if (!this.booleanSupplier.getAsBoolean() && !this.timerUtil12.isReached(3000L)) {
                    return;
                }

                this.booleanSupplier = null;
            }

            float health = mc.player.getHealth();
            float f1 = health + mc.player.getAbsorptionAmount();
            if (this.sulfuricAcid.getValue() && f1 <= this.sulfuricHealth.getValue()) {
                PlayerEntity friend = this.findFriend();
                Integer potion = this.findPotion(StatusEffects.WEAKNESS);
                if (friend != null && potion != null && this.findPotion(StatusEffects.INSTANT_HEALTH) == null && !this.hasUsablePotion()) {
                    boolean hasStatusEffect = friend.hasStatusEffect(StatusEffects.WEAKNESS);
                    this.tryThrow(potion, this.rotationTo(friend.getEntityPos()), () -> !hasStatusEffect && friend.hasStatusEffect(StatusEffects.WEAKNESS));
                    return;
                }
            }

            if (this.healthPotion.getValue() && f1 <= this.healthThreshold.getValue()) {
                Integer potion = this.findPotion(StatusEffects.INSTANT_HEALTH);
                if (potion != null) {
                    this.tryThrow(potion, this.wallRotation(), () -> mc.player.getHealth() > health);
                    return;
                }
            }

            Rotation wallRotation = this.wallRotation();
            if (wallRotation != null) {
                int j = this.searchInventory.getValue() ? 36 : 9;

                for (int potion = 0; potion < j; potion++) {
                    ItemStack stack = mc.player.getInventory().getStack(potion);
                    if (this.isUsableSplashPotion(stack)) {
                        List<RegistryEntry<StatusEffect>> list = this.effectsOf(stack);
                        if (!list.isEmpty()) {
                            if (this.tryThrow(potion, wallRotation, () -> list.stream().allMatch(mc.player::hasStatusEffect)) && this.autoDisable.getValue()) {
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
        this.restoreSlot();
        this.booleanSupplier = null;
    }
}

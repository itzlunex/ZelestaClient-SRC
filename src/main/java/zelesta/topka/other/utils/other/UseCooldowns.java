package zelesta.topka.other.utils.other;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.component.DataComponentTypes;
import zelesta.hud.notify.Notifications;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class UseCooldowns implements IMinecraft {
    private static final int INT_VALUE = 8;
    public static boolean debug;
    private static final UseCooldowns USE_COOLDOWNS = new UseCooldowns();
    private static final Map<UUID, Map<UseCooldowns.Mode_ek, Long>> MAP = new HashMap<>();
    private static final Map<UUID, UseCooldowns.Inner_dz> MAP_2 = new HashMap<>();
    private static final List<BiConsumer<PlayerEntity, UseCooldowns.Mode_ek>> LIST = new ArrayList<>();
    private static UpdateEvent updateEvent;

    private UseCooldowns() {
    }

    public static void trigger(PlayerEntity var0, UseCooldowns.Mode_ek var1) {
        MAP.computeIfAbsent(var0.getUuid(), var0x -> new EnumMap<>(UseCooldowns.Mode_ek.class))
            .put(var1, System.currentTimeMillis() + (long)var1.seconds * 1000L);

        for (BiConsumer biconsumer : LIST) {
            biconsumer.accept(var0, var1);
        }
    }

    public static void clear() {
        MAP.clear();
        MAP_2.clear();
    }

    public static String format(int var0) {
        return String.format("%d:%02d", var0 / 60, var0 % 60);
    }

    public static Map<UseCooldowns.Mode_ek, Long> of(UUID var0) {
        Map map = var0 == null ? null : MAP.get(var0);
        return map == null ? Map.of() : map;
    }

    public static int remaining(UUID var0, UseCooldowns.Mode_ek var1) {
        if (var0 == null) {
            return 0;
        } else {
            Map map = MAP.get(var0);
            if (map == null) {
                return 0;
            } else {
                Long olong = (Long)map.get(var1);
                return olong == null ? 0 : (int)Math.max(0.0, Math.ceil((double)(olong - System.currentTimeMillis()) / 1000.0));
            }
        }
    }

    public static void listen(BiConsumer<PlayerEntity, UseCooldowns.Mode_ek> var0) {
        LIST.add(var0);
    }

    public static void tick(UpdateEvent var0) {
        if (var0 != updateEvent) {
            updateEvent = var0;
            if (mc.player != null && mc.world != null) {
                HashSet hashset = new HashSet();

                for (PlayerEntity playerentity : mc.world.getPlayers()) {
                    if (playerentity != mc.player) {
                        hashset.add(playerentity.getUuid());
                        UseCooldowns.Inner_dz usecooldowns$inner_dz = MAP_2.computeIfAbsent(playerentity.getUuid(), var0x -> new UseCooldowns.Inner_dz());
                        boolean flag = playerentity.isUsingItem();
                        if (flag && !usecooldowns$inner_dz.active) {
                            ItemStack itemstack = playerentity.getActiveItem();
                            if (itemstack.isEmpty()) {
                                itemstack = playerentity.getMainHandStack();
                            }

                            if (itemstack.isEmpty()) {
                                itemstack = playerentity.getOffHandStack();
                            }

                            usecooldowns$inner_dz.stack = itemstack.copy();
                            usecooldowns$inner_dz.ticks = 0;
                        }

                        if (flag) {
                            usecooldowns$inner_dz.ticks++;
                        }

                        if (!flag && usecooldowns$inner_dz.active) {
                            int i = usecooldowns$inner_dz.stack.isEmpty() ? 0 : usecooldowns$inner_dz.stack.getMaxUseTime(playerentity);
                            if (debug && i > 0) {
                                Notifications.send(
                                    playerentity.getName().getString()
                                        + ": "
                                        + usecooldowns$inner_dz.stack.getItem().getName().getString()
                                        + " "
                                        + usecooldowns$inner_dz.ticks
                                        + "/"
                                        + i,
                                    Notifications.Mode_nr.INFO
                                );
                            }

                            if (i > 0 && usecooldowns$inner_dz.ticks >= i - 8) {
                                priv_nrd(playerentity, usecooldowns$inner_dz.stack);
                            }

                            usecooldowns$inner_dz.stack = ItemStack.EMPTY;
                            usecooldowns$inner_dz.ticks = 0;
                        }

                        usecooldowns$inner_dz.active = flag;
                    }
                }

                MAP_2.keySet().retainAll(hashset);
                priv_yrd();
            }
        }
    }

    private static void priv_nrd(PlayerEntity var0, ItemStack var1) {
        if (var1.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
            trigger(var0, UseCooldowns.Mode_ek.NOTCH);
        } else if (var1.isOf(Items.GOLDEN_APPLE)) {
            trigger(var0, UseCooldowns.Mode_ek.GAPPLE);
        } else if (var1.isOf(Items.CHORUS_FRUIT)) {
            trigger(var0, UseCooldowns.Mode_ek.CHORUS);
        } else if (var1.isOf(Items.DRIED_KELP)) {
            trigger(var0, UseCooldowns.Mode_ek.KELP);
        } else if (var1.isOf(Items.NETHERITE_SCRAP)) {
            trigger(var0, UseCooldowns.Mode_ek.SCRAP);
        } else if (var1.isOf(Items.POTION)) {
            PotionContentsComponent potioncontentscomponent = (PotionContentsComponent)var1.get(DataComponentTypes.POTION_CONTENTS);
            if (potioncontentscomponent == null) {
                return;
            }

            for (StatusEffectInstance statuseffectinstance : potioncontentscomponent.getEffects()) {
                if (statuseffectinstance.getEffectType().value() == StatusEffects.INSTANT_HEALTH.value()) {
                    trigger(var0, UseCooldowns.Mode_ek.HEAL);
                }

                if (statuseffectinstance.getEffectType().value() == StatusEffects.NAUSEA.value()) {
                    trigger(var0, UseCooldowns.Mode_ek.NAUSEA);
                }
            }
        }
    }

    public static int players() {
        return MAP.size();
    }

    private static void priv_yrd() {
        long i = System.currentTimeMillis();
        MAP.values().forEach(var2 -> var2.values().removeIf(var2x -> var2x <= i));
        MAP.entrySet().removeIf(var0x -> var0x.getValue().isEmpty());
    }

    @Environment(EnvType.CLIENT)
    private static class Inner_dz {
        public boolean active;
        public ItemStack stack = ItemStack.EMPTY;
        public int ticks;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_ej {
        STRENGTH("Strength", StatusEffects.STRENGTH, -43691),
        SPEED("Speed", StatusEffects.SPEED, -11141121),
        RESISTANCE("Resistance", StatusEffects.RESISTANCE, -7829249),
        REGENERATION("Regen", StatusEffects.REGENERATION, -43521),
        FIRE_RESISTANCE("Fire Resistance", StatusEffects.FIRE_RESISTANCE, -22016),
        ABSORPTION("Absorption", StatusEffects.ABSORPTION, -171);

        public final String label;
        public final RegistryEntry<StatusEffect> effect;
        public final int color;

        private Mode_ej(String var3, RegistryEntry<StatusEffect> var4, int var5) {
            this.label = var3;
            this.effect = var4;
            this.color = var5;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_ek {
        NOTCH("Enchanted", 150, Items.ENCHANTED_GOLDEN_APPLE),
        GAPPLE("Healing", 30, Items.GOLDEN_APPLE),
        HEAL("Healing", 20, Items.POTION),
        NAUSEA("Nausea", 60, Items.POTION),
        CHORUS("Chorus", 20, Items.CHORUS_FRUIT),
        KELP("Plate", 20, Items.DRIED_KELP),
        SCRAP("Trap", 15, Items.NETHERITE_SCRAP);

        public final String label;
        public final int seconds;
        public final Item icon;

        private Mode_ek(String var3, int var4, Item var5) {
            this.label = var3;
            this.seconds = var4;
            this.icon = var5;
        }
    }
}

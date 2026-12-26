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

    public static void trigger(PlayerEntity player, UseCooldowns.Mode_ek mode) {
        MAP.computeIfAbsent(player.getUuid(), uuid -> new EnumMap<>(UseCooldowns.Mode_ek.class))
            .put(mode, System.currentTimeMillis() + (long)mode.seconds * 1000L);

        for (BiConsumer biConsumer : LIST) {
            biConsumer.accept(player, mode);
        }
    }

    public static void clear() {
        MAP.clear();
        MAP_2.clear();
    }

    public static String format(int var0) {
        return String.format("%d:%02d", var0 / 60, var0 % 60);
    }

    public static Map<UseCooldowns.Mode_ek, Long> of(UUID uuid) {
        Map map = uuid == null ? null : MAP.get(uuid);
        return map == null ? Map.of() : map;
    }

    public static int remaining(UUID uuid, UseCooldowns.Mode_ek mode) {
        if (uuid == null) {
            return 0;
        } else {
            Map map = MAP.get(uuid);
            if (map == null) {
                return 0;
            } else {
                Long olong = (Long)map.get(mode);
                return olong == null ? 0 : (int)Math.max(0.0, Math.ceil((double)(olong - System.currentTimeMillis()) / 1000.0));
            }
        }
    }

    public static void listen(BiConsumer<PlayerEntity, UseCooldowns.Mode_ek> biConsumer) {
        LIST.add(biConsumer);
    }

    public static void tick(UpdateEvent updateEvent2) {
        if (updateEvent2 != updateEvent) {
            updateEvent = updateEvent2;
            if (mc.player != null && mc.world != null) {
                HashSet set = new HashSet();

                for (PlayerEntity player : mc.world.getPlayers()) {
                    if (player != mc.player) {
                        set.add(player.getUuid());
                        UseCooldowns.Inner_dz ifAbsent = MAP_2.computeIfAbsent(player.getUuid(), uuid -> new UseCooldowns.Inner_dz());
                        boolean isUsingItem = player.isUsingItem();
                        if (isUsingItem && !ifAbsent.active) {
                            ItemStack activeItem = player.getActiveItem();
                            if (activeItem.isEmpty()) {
                                activeItem = player.getMainHandStack();
                            }

                            if (activeItem.isEmpty()) {
                                activeItem = player.getOffHandStack();
                            }

                            ifAbsent.stack = activeItem.copy();
                            ifAbsent.ticks = 0;
                        }

                        if (isUsingItem) {
                            ifAbsent.ticks++;
                        }

                        if (!isUsingItem && ifAbsent.active) {
                            int maxUseTime = ifAbsent.stack.isEmpty() ? 0 : ifAbsent.stack.getMaxUseTime(player);
                            if (debug && maxUseTime > 0) {
                                Notifications.send(
                                    player.getName().getString()
                                        + ": "
                                        + ifAbsent.stack.getItem().getName().getString()
                                        + " "
                                        + ifAbsent.ticks
                                        + "/"
                                        + maxUseTime,
                                    Notifications.Mode_nr.INFO
                                );
                            }

                            if (maxUseTime > 0 && ifAbsent.ticks >= maxUseTime - 8) {
                                handleItemUse(player, ifAbsent.stack);
                            }

                            ifAbsent.stack = ItemStack.EMPTY;
                            ifAbsent.ticks = 0;
                        }

                        ifAbsent.active = isUsingItem;
                    }
                }

                MAP_2.keySet().retainAll(set);
                removeExpired();
            }
        }
    }

    private static void handleItemUse(PlayerEntity player, ItemStack stack) {
        if (stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
            trigger(player, UseCooldowns.Mode_ek.NOTCH);
        } else if (stack.isOf(Items.GOLDEN_APPLE)) {
            trigger(player, UseCooldowns.Mode_ek.GAPPLE);
        } else if (stack.isOf(Items.CHORUS_FRUIT)) {
            trigger(player, UseCooldowns.Mode_ek.CHORUS);
        } else if (stack.isOf(Items.DRIED_KELP)) {
            trigger(player, UseCooldowns.Mode_ek.KELP);
        } else if (stack.isOf(Items.NETHERITE_SCRAP)) {
            trigger(player, UseCooldowns.Mode_ek.SCRAP);
        } else if (stack.isOf(Items.POTION)) {
            PotionContentsComponent potionContentsComponent = (PotionContentsComponent)stack.get(DataComponentTypes.POTION_CONTENTS);
            if (potionContentsComponent == null) {
                return;
            }

            for (StatusEffectInstance effect : potionContentsComponent.getEffects()) {
                if (effect.getEffectType().value() == StatusEffects.INSTANT_HEALTH.value()) {
                    trigger(player, UseCooldowns.Mode_ek.HEAL);
                }

                if (effect.getEffectType().value() == StatusEffects.NAUSEA.value()) {
                    trigger(player, UseCooldowns.Mode_ek.NAUSEA);
                }
            }
        }
    }

    public static int players() {
        return MAP.size();
    }

    private static void removeExpired() {
        long now = System.currentTimeMillis();
        MAP.values().forEach(map -> map.values().removeIf(var2x -> var2x <= now));
        MAP.entrySet().removeIf(entry -> entry.getValue().isEmpty());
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

        private Mode_ej(String label, RegistryEntry<StatusEffect> registryEntry, int color) {
            this.label = label;
            this.effect = registryEntry;
            this.color = color;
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

        private Mode_ek(String label, int seconds, Item item) {
            this.label = label;
            this.seconds = seconds;
            this.icon = item;
        }
    }
}

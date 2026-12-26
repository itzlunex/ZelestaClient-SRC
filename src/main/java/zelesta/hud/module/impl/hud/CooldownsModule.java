package zelesta.hud.module.impl.hud;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.Registries;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.hud.PieceStyle;

@Environment(EnvType.CLIENT)
public final class CooldownsModule extends HudElement {
    private static final float FLOAT_VALUE_15 = 90.0F;
    private static final Map<Item, Float> MAP = Map.ofEntries(
        Map.entry(Items.SHIELD, 5.0F),
        Map.entry(Items.CHORUS_FRUIT, 1.0F),
        Map.entry(Items.ENDER_PEARL, 1.0F),
        Map.entry(Items.WIND_CHARGE, 0.5F),
        Map.entry(Items.GOAT_HORN, 7.0F),
        Map.entry(Items.GOLDEN_APPLE, 2.5F),
        Map.entry(Items.ENCHANTED_GOLDEN_APPLE, 2.5F),
        Map.entry(Items.MACE, 2.5F),
        Map.entry(Items.TRIDENT, 1.0F),
        Map.entry(Items.TOTEM_OF_UNDYING, 2.5F),
        Map.entry(Items.FIREWORK_ROCKET, 1.0F),
        Map.entry(Items.CROSSBOW, 1.0F),
        Map.entry(Items.BOW, 1.0F),
        Map.entry(Items.SNOWBALL, 0.5F),
        Map.entry(Items.EGG, 0.5F),
        Map.entry(Items.EXPERIENCE_BOTTLE, 0.5F),
        Map.entry(Items.ENDER_EYE, 1.0F),
        Map.entry(Items.SPLASH_POTION, 1.0F)
    );
    private final PieceLayout pieceLayout3;
    private final Map<Item, Integer> map2 = new HashMap<>();
    private static final Map<Item, String> MAP_2 = Map.ofEntries(
        Map.entry(Items.ENDER_PEARL, "Pearl"),
        Map.entry(Items.GOLDEN_APPLE, "Gapple"),
        Map.entry(Items.ENCHANTED_GOLDEN_APPLE, "God Apple"),
        Map.entry(Items.CHORUS_FRUIT, "Chorus"),
        Map.entry(Items.WIND_CHARGE, "Wind"),
        Map.entry(Items.GOAT_HORN, "Horn"),
        Map.entry(Items.TOTEM_OF_UNDYING, "Totem"),
        Map.entry(Items.FIREWORK_ROCKET, "Rocket"),
        Map.entry(Items.EXPERIENCE_BOTTLE, "XP"),
        Map.entry(Items.ENDER_EYE, "Eye"),
        Map.entry(Items.SPLASH_POTION, "Potion")
    );
    private List<CooldownsModule.Data_hz> list2 = List.of();
    private long lastTime2 = 0L;
    private final Map<String, Float> map3 = new HashMap<>();
    private long lastTime3 = System.nanoTime();

    public CooldownsModule() {
        super("cooldowns", false, HudAnchor.TOP_RIGHT, -8.0F, 174.0F);
        this.pieceLayout3 = this.pieces()
            .header(PieceLayout.HeaderSide.TOP)
            .icon(PieceLayout.IconSide.LEFT)
            .swap()
            .merge(PieceLayout.Missing.NONE)
            .mergeRow()
            .mergeHeader()
            .readout(PieceLayout.Readout.RING)
            .reorderRows()
            .build();
    }

    @Override
    public int icon() {
        return 58006;
    }

    @Override
    public void render(HudContext context, float innerWidth, float contentHeight) {
        List list = this.collectCooldowns(context);
        if (!list.isEmpty() || context != null && context.preview) {
            PieceStyle.panel(context.penalizedPathLength, context, 0.0F, 0.0F, "Cooldowns", 58006, this.buildCells(list), this.orderedRowIds(list), 90.0F, this.pieceLayout3);
        }
    }

    @Override
    public Measure measure(HudContext context) {
        List list = this.collectCooldowns(context);
        return list.isEmpty() && (context == null || !context.preview)
            ? new Measure(0.0F, 0.0F)
            : PieceStyle.panel(null, context, 0.0F, 0.0F, "Cooldowns", 58006, this.buildCells(list), this.orderedRowIds(list), 90.0F, this.pieceLayout3);
    }

    private List<CooldownsModule.Data_hz> collectCooldowns(HudContext context) {
        long now = System.currentTimeMillis();
        if (now - this.lastTime2 < 100L) {
            return this.list2;
        } else {
            this.lastTime2 = now;
            MinecraftClient client = MinecraftClient.getInstance();
            ArrayList<CooldownsModule.Data_hz> list = new ArrayList<>();
            if (client.player != null) {
                ItemCooldownManager itemCooldownManager = client.player.getItemCooldownManager();
                if (itemCooldownManager != null && itemCooldownManager.entries != null) {
                    int tick = itemCooldownManager.tick;

                    for (Entry<?, ?> entry : itemCooldownManager.entries.entrySet()) {
                        Object group = entry.getKey();
                        Item item = null;
                        if (group instanceof Item item2) {
                            item = item2;
                        } else if (group instanceof Identifier id) {
                            item = (Item)Registries.ITEM.get(id);
                        }

                        if ((item == null || item == Items.AIR) && group instanceof Identifier id2) {
                            String path = id2.getPath().toLowerCase(Locale.ROOT);
                            if (path.contains("shield")) {
                                item = Items.SHIELD;
                            } else if (path.contains("chorus")) {
                                item = Items.CHORUS_FRUIT;
                            } else if (path.contains("pearl")) {
                                item = Items.ENDER_PEARL;
                            } else if (path.contains("wind")) {
                                item = Items.WIND_CHARGE;
                            } else if (path.contains("horn")) {
                                item = Items.GOAT_HORN;
                            } else if (path.contains("apple") || path.contains("koks") || path.contains("gapple")) {
                                item = Items.GOLDEN_APPLE;
                            } else if (path.contains("totem")) {
                                item = Items.TOTEM_OF_UNDYING;
                            } else if (path.contains("mace")) {
                                item = Items.MACE;
                            } else if (path.contains("trident")) {
                                item = Items.TRIDENT;
                            } else if (path.contains("firework") || path.contains("rocket")) {
                                item = Items.FIREWORK_ROCKET;
                            } else if (path.contains("snowball")) {
                                item = Items.SNOWBALL;
                            } else if (path.contains("egg")) {
                                item = Items.EGG;
                            } else if (path.contains("experience") || path.contains("xp")) {
                                item = Items.EXPERIENCE_BOTTLE;
                            } else if (path.contains("ender_eye")) {
                                item = Items.ENDER_EYE;
                            } else if (path.contains("potion")) {
                                item = Items.SPLASH_POTION;
                            } else if (path.contains("crossbow")) {
                                item = Items.CROSSBOW;
                            } else if (path.contains("bow")) {
                                item = Items.BOW;
                            }
                        }

                        if (item != null && item != Items.AIR && entry.getValue() instanceof ItemCooldownManager.Entry entry2) {
                            int orDefault = entry2.endTick - tick;
                            if (orDefault > 0) {
                                int orDefault2 = this.map2.getOrDefault(item, 0);
                                if (orDefault > orDefault2) {
                                    orDefault2 = orDefault;
                                    this.map2.put(item, orDefault);
                                }

                                float clamped = orDefault2 > 0 ? Math.clamp((float)orDefault / (float)orDefault2, 0.0F, 1.0F) : 0.0F;
                                float remainingSeconds = (float)orDefault / 20.0F;
                                list.add(createRow(item, findCooldownStack(client.player, itemCooldownManager, item, group), remainingSeconds, clamped));
                            }
                        }
                    }
                }

                for (Entry<Item, Float> entry : MAP.entrySet()) {
                    Item item = (Item)entry.getKey();
                    boolean flag = false;

                    for (CooldownsModule.Data_hz data : list) {
                        if (data.item() == item) {
                            flag = true;
                            break;
                        }
                    }

                    if (!flag) {
                        ItemStack stack = new ItemStack(item);
                        if (itemCooldownManager.isCoolingDown(stack)) {
                            float cooldownProgress = itemCooldownManager.getCooldownProgress(stack, 0.0F);
                            if (cooldownProgress > 0.001F) {
                                float remainingSeconds = cooldownProgress * (Float)entry.getValue();
                                list.add(
                                    createRow(
                                        item,
                                        findCooldownStack(client.player, itemCooldownManager, item, itemCooldownManager.getGroup(stack)),
                                        remainingSeconds,
                                        cooldownProgress
                                    )
                                );
                            }
                        }
                    }
                }

                this.map2.keySet().removeIf(item -> {
                    for (CooldownsModule.Data_hz data : list) {
                        if (data.item() == item) {
                            return false;
                        }
                    }

                    return true;
                });
            }

            if (list.isEmpty() && context != null && context.preview) {
                list.add(createRow(Items.SHIELD, new ItemStack(Items.SHIELD), 3.5F, 0.7F));
                list.add(createRow(Items.ENDER_PEARL, new ItemStack(Items.ENDER_PEARL), 11.2F, 0.75F));
            }

            this.list2 = list;
            return list;
        }
    }

    private List<String> orderedRowIds(List<CooldownsModule.Data_hz> list) {
        ArrayList<String> list2 = new ArrayList<>(list.size());

        for (CooldownsModule.Data_hz data : this.sortByRowOrder(list)) {
            list2.add(data.rowId());
        }

        return list2;
    }

    private List<CooldownsModule.Data_hz> sortByRowOrder(List<CooldownsModule.Data_hz> list) {
        ArrayList<String> list2 = new ArrayList<>(list.size());

        for (CooldownsModule.Data_hz data : list) {
            list2.add(data.rowId());
        }

        ArrayList list3 = new ArrayList(list.size());

        for (String s : this.pieceLayout3.rowOrder(list2)) {
            for (CooldownsModule.Data_hz data : list) {
                if (data.rowId().equals(s)) {
                    list3.add(data);
                    break;
                }
            }
        }

        return list3;
    }

    private static ItemStack findCooldownStack(ClientPlayerEntity player, ItemCooldownManager itemCooldownManager, Item item, Object group) {
        ItemStack offHandStack = player.getOffHandStack();
        if (!offHandStack.isOf(item) || group instanceof Identifier id && !id.equals(itemCooldownManager.getGroup(offHandStack))) {
            for (int i = 0; i < player.getInventory().size(); i++) {
                ItemStack stack = player.getInventory().getStack(i);
                if (stack.isOf(item) && (!(group instanceof Identifier id2) || id2.equals(itemCooldownManager.getGroup(stack)))) {
                    return stack;
                }
            }

            return new ItemStack(item);
        } else {
            return offHandStack;
        }
    }

    private static CooldownsModule.Data_hz createRow(Item item, ItemStack cooldownStack, float remainingSeconds, float progress) {
        String text = item.getName().getString();
        return new CooldownsModule.Data_hz(item, cooldownStack, PieceStyle.clipRowName(text), MAP_2.getOrDefault(item, text), remainingSeconds, progress);
    }

    private List<List<PieceStyle.Cell>> buildCells(List<CooldownsModule.Data_hz> list) {
        long now = System.nanoTime();
        float clamped = Math.clamp((float)(now - this.lastTime3) / 1.0E9F, 0.001F, 0.1F);
        this.lastTime3 = now;
        long now2 = System.currentTimeMillis();
        ArrayList list2 = new ArrayList();
        int fill = PieceStyle.chipFill();

        for (CooldownsModule.Data_hz data : this.sortByRowOrder(list)) {
            float f1 = data.progress();
            float progress = this.map3.getOrDefault(data.rowId(), f1);
            progress += (f1 - progress) * Math.min(1.0F, clamped * 10.0F);
            this.map3.put(data.rowId(), progress);
            PieceStyle.Cell cell = new PieceStyle.Cell();
            cell.fill = fill;
            cell.text = data.name();
            cell.text2 = " " + String.format(Locale.ROOT, "%.1fs", data.remainingSeconds());
            cell.fontSize = 15.0F;
            cell.secondarySize = 12.0F;
            cell.fit = true;
            if (this.pieceLayout3.joinedLeft(1, 3)) {
                cell.padL = 1.0F;
            }

            if (this.pieceLayout3.joinedRight(1, 3)) {
                cell.padR = 1.0F;
            }

            PieceStyle.Cell cell2 = new PieceStyle.Cell();
            cell2.fill = fill;
            cell2.align = 2;
            cell2.pinRight = true;
            switch (this.pieceLayout3.readout(PieceLayout.Readout.RING)) {
                case TIMER:
                    cell2.text = String.format(Locale.ROOT, "%.1fs", data.remainingSeconds());
                    cell2.fontSize = 11.0F;
                    cell2.pad = 5.0F;
                    cell2.color = PieceStyle.A();
                    cell2.minW = 20.0F;
                    cell.text2 = null;
                    break;
                case BAR:
                    cell2.w = 40.0F;
                    cell2.pad = 4.0F;
                    cell2.progress = progress;
                    cell2.progressColor = PieceStyle.A();
                    break;
                default:
                    cell2.w = 20.0F;
                    cell2.pad = 0.0F;
                    cell2.iconR2 = PieceStyle.Icon.ring(progress, PieceStyle.A());
                    cell2.iw = 12.0F;
            }

            PieceStyle.Cell cell3 = PieceStyle.iconCell(PieceStyle.Icon.item(data.icon()));
            if (data.icon().isOf(Items.ENDER_PEARL)) {
                float f3 = cell3.iw / 32.0F;
                cell3.iconR2.xOff = -f3;
                cell3.iconR2.yOff = -f3;
            }

            list2.add(List.of(cell3, cell, cell2));
        }

        return list2;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext context) {
        return context != null && context.preview || !this.collectCooldowns(context).isEmpty();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_hz(Item item, ItemStack icon, String name, String rowId, float remainingSeconds, float progress) {
    }
}

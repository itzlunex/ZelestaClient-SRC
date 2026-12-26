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
    private static final float FLOAT_VALUE = 90.0F;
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
    private final PieceLayout pieceLayout;
    private final Map<Item, Integer> map = new HashMap<>();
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
    private List<CooldownsModule.Data_hz> list = List.of();
    private long longValue = 0L;
    private final Map<String, Float> map2 = new HashMap<>();
    private long longValue2 = System.nanoTime();

    public CooldownsModule() {
        super("cooldowns", false, HudAnchor.TOP_RIGHT, -8.0F, 174.0F);
        this.pieceLayout = this.pieces()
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
    public void render(HudContext var1, float var2, float var3) {
        List listx = this.priv_jx(var1);
        if (!listx.isEmpty() || var1 != null && var1.preview) {
            PieceStyle.panel(var1.penalizedPathLength, var1, 0.0F, 0.0F, "Cooldowns", 58006, this.priv_hx(listx), this.priv_dx(listx), 90.0F, this.pieceLayout);
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        List listx = this.priv_jx(var1);
        return listx.isEmpty() && (var1 == null || !var1.preview)
            ? new Measure(0.0F, 0.0F)
            : PieceStyle.panel(null, var1, 0.0F, 0.0F, "Cooldowns", 58006, this.priv_hx(listx), this.priv_dx(listx), 90.0F, this.pieceLayout);
    }

    private List<CooldownsModule.Data_hz> priv_jx(HudContext var1) {
        long i = System.currentTimeMillis();
        if (i - this.longValue < 100L) {
            return this.list;
        } else {
            this.longValue = i;
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            ArrayList<CooldownsModule.Data_hz> arraylist = new ArrayList<>();
            if (minecraftclient.player != null) {
                ItemCooldownManager itemcooldownmanager = minecraftclient.player.getItemCooldownManager();
                if (itemcooldownmanager != null && itemcooldownmanager.entries != null) {
                    int j = itemcooldownmanager.tick;

                    for (Entry<?, ?> entry : itemcooldownmanager.entries.entrySet()) {
                        Object object = entry.getKey();
                        Item item = null;
                        if (object instanceof Item item1) {
                            item = item1;
                        } else if (object instanceof Identifier identifier) {
                            item = (Item)Registries.ITEM.get(identifier);
                        }

                        if ((item == null || item == Items.AIR) && object instanceof Identifier identifier1) {
                            String s = identifier1.getPath().toLowerCase(Locale.ROOT);
                            if (s.contains("shield")) {
                                item = Items.SHIELD;
                            } else if (s.contains("chorus")) {
                                item = Items.CHORUS_FRUIT;
                            } else if (s.contains("pearl")) {
                                item = Items.ENDER_PEARL;
                            } else if (s.contains("wind")) {
                                item = Items.WIND_CHARGE;
                            } else if (s.contains("horn")) {
                                item = Items.GOAT_HORN;
                            } else if (s.contains("apple") || s.contains("koks") || s.contains("gapple")) {
                                item = Items.GOLDEN_APPLE;
                            } else if (s.contains("totem")) {
                                item = Items.TOTEM_OF_UNDYING;
                            } else if (s.contains("mace")) {
                                item = Items.MACE;
                            } else if (s.contains("trident")) {
                                item = Items.TRIDENT;
                            } else if (s.contains("firework") || s.contains("rocket")) {
                                item = Items.FIREWORK_ROCKET;
                            } else if (s.contains("snowball")) {
                                item = Items.SNOWBALL;
                            } else if (s.contains("egg")) {
                                item = Items.EGG;
                            } else if (s.contains("experience") || s.contains("xp")) {
                                item = Items.EXPERIENCE_BOTTLE;
                            } else if (s.contains("ender_eye")) {
                                item = Items.ENDER_EYE;
                            } else if (s.contains("potion")) {
                                item = Items.SPLASH_POTION;
                            } else if (s.contains("crossbow")) {
                                item = Items.CROSSBOW;
                            } else if (s.contains("bow")) {
                                item = Items.BOW;
                            }
                        }

                        if (item != null && item != Items.AIR && entry.getValue() instanceof ItemCooldownManager.Entry entry2) {
                            int k = entry2.endTick - j;
                            if (k > 0) {
                                int l = this.map.getOrDefault(item, 0);
                                if (k > l) {
                                    l = k;
                                    this.map.put(item, k);
                                }

                                float f = l > 0 ? Math.clamp((float)k / (float)l, 0.0F, 1.0F) : 0.0F;
                                float f1 = (float)k / 20.0F;
                                arraylist.add(priv_tx(item, priv_cx(minecraftclient.player, itemcooldownmanager, item, object), f1, f));
                            }
                        }
                    }
                }

                for (Entry<Item, Float> entry1 : MAP.entrySet()) {
                    Item item2 = (Item)entry1.getKey();
                    boolean flag = false;

                    for (CooldownsModule.Data_hz cooldownsmodule$data_hz : arraylist) {
                        if (cooldownsmodule$data_hz.item() == item2) {
                            flag = true;
                            break;
                        }
                    }

                    if (!flag) {
                        ItemStack itemstack = new ItemStack(item2);
                        if (itemcooldownmanager.isCoolingDown(itemstack)) {
                            float f2 = itemcooldownmanager.getCooldownProgress(itemstack, 0.0F);
                            if (f2 > 0.001F) {
                                float f3 = f2 * (Float)entry1.getValue();
                                arraylist.add(
                                    priv_tx(
                                        item2,
                                        priv_cx(minecraftclient.player, itemcooldownmanager, item2, itemcooldownmanager.getGroup(itemstack)),
                                        f3,
                                        f2
                                    )
                                );
                            }
                        }
                    }
                }

                this.map.keySet().removeIf(var1x -> {
                    for (CooldownsModule.Data_hz cooldownsmodule$data_hzx : arraylist) {
                        if (cooldownsmodule$data_hzx.item() == var1x) {
                            return false;
                        }
                    }

                    return true;
                });
            }

            if (arraylist.isEmpty() && var1 != null && var1.preview) {
                arraylist.add(priv_tx(Items.SHIELD, new ItemStack(Items.SHIELD), 3.5F, 0.7F));
                arraylist.add(priv_tx(Items.ENDER_PEARL, new ItemStack(Items.ENDER_PEARL), 11.2F, 0.75F));
            }

            this.list = arraylist;
            return arraylist;
        }
    }

    private List<String> priv_dx(List<CooldownsModule.Data_hz> var1) {
        ArrayList<String> arraylist = new ArrayList<>(var1.size());

        for (CooldownsModule.Data_hz cooldownsmodule$data_hz : this.priv_kx(var1)) {
            arraylist.add(cooldownsmodule$data_hz.rowId());
        }

        return arraylist;
    }

    private List<CooldownsModule.Data_hz> priv_kx(List<CooldownsModule.Data_hz> var1) {
        ArrayList<String> arraylist = new ArrayList<>(var1.size());

        for (CooldownsModule.Data_hz cooldownsmodule$data_hz : var1) {
            arraylist.add(cooldownsmodule$data_hz.rowId());
        }

        ArrayList arraylist1 = new ArrayList(var1.size());

        for (String s : this.pieceLayout.rowOrder(arraylist)) {
            for (CooldownsModule.Data_hz cooldownsmodule$data_hz1 : var1) {
                if (cooldownsmodule$data_hz1.rowId().equals(s)) {
                    arraylist1.add(cooldownsmodule$data_hz1);
                    break;
                }
            }
        }

        return arraylist1;
    }

    private static ItemStack priv_cx(ClientPlayerEntity var0, ItemCooldownManager var1, Item var2, Object var3) {
        ItemStack itemstack = var0.getOffHandStack();
        if (!itemstack.isOf(var2) || var3 instanceof Identifier identifier && !identifier.equals(var1.getGroup(itemstack))) {
            for (int i = 0; i < var0.getInventory().size(); i++) {
                ItemStack itemstack1 = var0.getInventory().getStack(i);
                if (itemstack1.isOf(var2) && (!(var3 instanceof Identifier identifier1) || identifier1.equals(var1.getGroup(itemstack1)))) {
                    return itemstack1;
                }
            }

            return new ItemStack(var2);
        } else {
            return itemstack;
        }
    }

    private static CooldownsModule.Data_hz priv_tx(Item var0, ItemStack var1, float var2, float var3) {
        String s = var0.getName().getString();
        return new CooldownsModule.Data_hz(var0, var1, PieceStyle.clipRowName(s), MAP_2.getOrDefault(var0, s), var2, var3);
    }

    private List<List<PieceStyle.Cell>> priv_hx(List<CooldownsModule.Data_hz> var1) {
        long i = System.nanoTime();
        float f = Math.clamp((float)(i - this.longValue2) / 1.0E9F, 0.001F, 0.1F);
        this.longValue2 = i;
        long j = System.currentTimeMillis();
        ArrayList arraylist = new ArrayList();
        int k = PieceStyle.chipFill();

        for (CooldownsModule.Data_hz cooldownsmodule$data_hz : this.priv_kx(var1)) {
            float f1 = cooldownsmodule$data_hz.progress();
            float f2 = this.map2.getOrDefault(cooldownsmodule$data_hz.rowId(), f1);
            f2 += (f1 - f2) * Math.min(1.0F, f * 10.0F);
            this.map2.put(cooldownsmodule$data_hz.rowId(), f2);
            PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
            piecestyle$cell.fill = k;
            piecestyle$cell.text = cooldownsmodule$data_hz.name();
            piecestyle$cell.text2 = " " + String.format(Locale.ROOT, "%.1fs", cooldownsmodule$data_hz.remainingSeconds());
            piecestyle$cell.fontSize = 15.0F;
            piecestyle$cell.secondarySize = 12.0F;
            piecestyle$cell.fit = true;
            if (this.pieceLayout.joinedLeft(1, 3)) {
                piecestyle$cell.padL = 1.0F;
            }

            if (this.pieceLayout.joinedRight(1, 3)) {
                piecestyle$cell.padR = 1.0F;
            }

            PieceStyle.Cell piecestyle$cell1 = new PieceStyle.Cell();
            piecestyle$cell1.fill = k;
            piecestyle$cell1.align = 2;
            piecestyle$cell1.pinRight = true;
            switch (this.pieceLayout.readout(PieceLayout.Readout.RING)) {
                case TIMER:
                    piecestyle$cell1.text = String.format(Locale.ROOT, "%.1fs", cooldownsmodule$data_hz.remainingSeconds());
                    piecestyle$cell1.fontSize = 11.0F;
                    piecestyle$cell1.pad = 5.0F;
                    piecestyle$cell1.color = PieceStyle.A();
                    piecestyle$cell1.minW = 20.0F;
                    piecestyle$cell.text2 = null;
                    break;
                case BAR:
                    piecestyle$cell1.w = 40.0F;
                    piecestyle$cell1.pad = 4.0F;
                    piecestyle$cell1.progress = f2;
                    piecestyle$cell1.progressColor = PieceStyle.A();
                    break;
                default:
                    piecestyle$cell1.w = 20.0F;
                    piecestyle$cell1.pad = 0.0F;
                    piecestyle$cell1.icon = PieceStyle.Icon.ring(f2, PieceStyle.A());
                    piecestyle$cell1.iw = 12.0F;
            }

            PieceStyle.Cell piecestyle$cell2 = PieceStyle.iconCell(PieceStyle.Icon.item(cooldownsmodule$data_hz.icon()));
            if (cooldownsmodule$data_hz.icon().isOf(Items.ENDER_PEARL)) {
                float f3 = piecestyle$cell2.iw / 32.0F;
                piecestyle$cell2.icon.xOff = -f3;
                piecestyle$cell2.icon.yOff = -f3;
            }

            arraylist.add(List.of(piecestyle$cell2, piecestyle$cell, piecestyle$cell1));
        }

        return arraylist;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext var1) {
        return var1 != null && var1.preview || !this.priv_jx(var1).isEmpty();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_hz(Item item, ItemStack icon, String name, String rowId, float remainingSeconds, float progress) {
    }
}

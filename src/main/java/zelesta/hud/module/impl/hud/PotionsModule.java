package zelesta.hud.module.impl.hud;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.entry.RegistryEntry;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.hud.PieceStyle;

@Environment(EnvType.CLIENT)
public final class PotionsModule extends HudElement {
    private static final float FLOAT_VALUE = 90.0F;
    private final PieceLayout pieceLayout;
    private final Map<RegistryEntry<StatusEffect>, Integer> map = new HashMap<>();
    private static final Map<String, String> MAP = Map.ofEntries(
        Map.entry("regeneration", "Regen"),
        Map.entry("fire_resistance", "Fire Res"),
        Map.entry("absorption", "Absorb"),
        Map.entry("resistance", "Resist"),
        Map.entry("invisibility", "Invis"),
        Map.entry("water_breathing", "Water Breath"),
        Map.entry("night_vision", "Night Vis"),
        Map.entry("health_boost", "HP Boost"),
        Map.entry("instant_health", "Heal"),
        Map.entry("instant_damage", "Harm"),
        Map.entry("mining_fatigue", "Fatigue"),
        Map.entry("slow_falling", "Slow Fall"),
        Map.entry("dolphins_grace", "Dolphin"),
        Map.entry("conduit_power", "Conduit"),
        Map.entry("hero_of_the_village", "Hero"),
        Map.entry("wind_charged", "Wind"),
        Map.entry("saturation", "Satur")
    );
    private List<PotionsModule.Data_ft> list = List.of();
    private long longValue = 0L;
    private final Map<String, Float> map2 = new HashMap<>();
    private long longValue2 = System.nanoTime();

    public PotionsModule() {
        super("potions", false, HudAnchor.TOP_RIGHT, -8.0F, 114.0F);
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
        return 57557;
    }

    public boolean hidesVanilla() {
        return this.isEnabled();
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        List listx = this.priv_jai(var1);
        if (!listx.isEmpty() || var1 != null && var1.preview) {
            PieceStyle.panel(var1.penalizedPathLength, var1, 0.0F, 0.0F, "Potions", 57557, this.priv_hai(listx), this.priv_dai(listx), 90.0F, this.pieceLayout);
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        List listx = this.priv_jai(var1);
        return listx.isEmpty() && (var1 == null || !var1.preview)
            ? new Measure(0.0F, 0.0F)
            : PieceStyle.panel(null, var1, 0.0F, 0.0F, "Potions", 57557, this.priv_hai(listx), this.priv_dai(listx), 90.0F, this.pieceLayout);
    }

    private List<List<PieceStyle.Cell>> priv_hai(List<PotionsModule.Data_ft> var1) {
        long i = System.nanoTime();
        float f = Math.clamp((float)(i - this.longValue2) / 1.0E9F, 0.001F, 0.1F);
        this.longValue2 = i;
        long j = System.currentTimeMillis();
        ArrayList arraylist = new ArrayList();
        int k = PieceStyle.chipFill();

        for (PotionsModule.Data_ft potionsmodule$data_ft : this.priv_kai(var1)) {
            float f1 = potionsmodule$data_ft.progress();
            float f2 = this.map2.getOrDefault(potionsmodule$data_ft.rowId(), f1);
            f2 += (f1 - f2) * Math.min(1.0F, f * 10.0F);
            this.map2.put(potionsmodule$data_ft.rowId(), f2);
            PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
            piecestyle$cell.fill = k;
            piecestyle$cell.text = potionsmodule$data_ft.name();
            piecestyle$cell.fontSize = 15.0F;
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
                    piecestyle$cell1.text = priv_bai(potionsmodule$data_ft.seconds());
                    piecestyle$cell1.fontSize = 13.0F;
                    piecestyle$cell1.pad = 5.0F;
                    piecestyle$cell1.color = PieceStyle.A();
                    piecestyle$cell1.minW = 20.0F;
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

            arraylist.add(List.of(PieceStyle.iconCell(PieceStyle.Icon.effect(potionsmodule$data_ft.effect())), piecestyle$cell, piecestyle$cell1));
        }

        return arraylist;
    }

    private List<PotionsModule.Data_ft> priv_jai(HudContext var1) {
        long i = System.currentTimeMillis();
        if (i - this.longValue < 100L) {
            return this.list;
        } else {
            this.longValue = i;
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            ArrayList arraylist = new ArrayList();
            if (minecraftclient.player != null) {
                Collection<StatusEffectInstance> collection = minecraftclient.player.getStatusEffects();
                this.map.keySet().removeIf(var1x -> minecraftclient.player.getStatusEffect(var1x) == null);

                for (StatusEffectInstance statuseffectinstance : collection) {
                    arraylist.add(this.priv_cai(statuseffectinstance));
                }
            }

            if (arraylist.isEmpty() && var1 != null && var1.preview) {
                arraylist.add(priv_tai(StatusEffects.SPEED, 1, 0.75F, 143));
                arraylist.add(priv_tai(StatusEffects.STRENGTH, 0, 0.45F, 62));
            }

            this.list = arraylist;
            return arraylist;
        }
    }

    private static String priv_bai(int var0) {
        int i = Math.max(0, var0);
        return String.format(Locale.ROOT, "%d:%02d", i / 60, i % 60);
    }

    private PotionsModule.Data_ft priv_cai(StatusEffectInstance var1) {
        RegistryEntry registryentry = var1.getEffectType();
        int i = var1.getDuration();
        int j = this.map.getOrDefault(registryentry, 0);
        if (i > j) {
            j = i;
            this.map.put(registryentry, i);
        }

        float f = j > 0 ? Math.clamp((float)i / (float)j, 0.0F, 1.0F) : 0.0F;
        return priv_tai(registryentry, var1.getAmplifier(), f, i / 20);
    }

    private List<String> priv_dai(List<PotionsModule.Data_ft> var1) {
        ArrayList<String> arraylist = new ArrayList<>(var1.size());

        for (PotionsModule.Data_ft potionsmodule$data_ft : this.priv_kai(var1)) {
            arraylist.add(potionsmodule$data_ft.rowId());
        }

        return arraylist;
    }

    private static PotionsModule.Data_ft priv_tai(RegistryEntry<StatusEffect> var0, int var1, float var2, int var3) {
        String s = var0.getKey().map(var0x -> var0x.getValue().getPath()).orElse("");
        String s1 = ((StatusEffect)var0.value()).getName().getString();
        String s2 = var1 > 0 ? " " + (var1 + 1) : "";
        String s3 = MAP.getOrDefault(s, PieceStyle.clip(s1, 10)) + s2;
        return new PotionsModule.Data_ft(PieceStyle.clipRowName(s1) + s2, s3, var0, var2, var3);
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext var1) {
        return var1 != null && var1.preview || !this.priv_jai(var1).isEmpty();
    }

    private List<PotionsModule.Data_ft> priv_kai(List<PotionsModule.Data_ft> var1) {
        ArrayList<String> arraylist = new ArrayList<>(var1.size());

        for (PotionsModule.Data_ft potionsmodule$data_ft : var1) {
            arraylist.add(potionsmodule$data_ft.rowId());
        }

        ArrayList arraylist1 = new ArrayList(var1.size());

        for (String s : this.pieceLayout.rowOrder(arraylist)) {
            for (PotionsModule.Data_ft potionsmodule$data_ft1 : var1) {
                if (potionsmodule$data_ft1.rowId().equals(s)) {
                    arraylist1.add(potionsmodule$data_ft1);
                    break;
                }
            }
        }

        return arraylist1;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ft(String name, String rowId, RegistryEntry<StatusEffect> effect, float progress, int seconds) {
    }
}

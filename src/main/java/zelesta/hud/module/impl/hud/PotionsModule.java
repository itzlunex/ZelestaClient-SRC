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
    private static final float FLOAT_VALUE_80 = 90.0F;
    private final PieceLayout pieceLayout10;
    private final Map<RegistryEntry<StatusEffect>, Integer> map6 = new HashMap<>();
    private static final Map<String, String> MAP_4 = Map.ofEntries(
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
    private List<PotionsModule.Data_ft> list6 = List.of();
    private long lastTime11 = 0L;
    private final Map<String, Float> map7 = new HashMap<>();
    private long lastTime12 = System.nanoTime();

    public PotionsModule() {
        super("potions", false, HudAnchor.TOP_RIGHT, -8.0F, 114.0F);
        this.pieceLayout10 = this.pieces()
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
    public void render(HudContext context, float innerWidth, float contentHeight) {
        List list = this.collectEffects(context);
        if (!list.isEmpty() || context != null && context.preview) {
            PieceStyle.panel(context.penalizedPathLength, context, 0.0F, 0.0F, "Potions", 57557, this.buildCells(list), this.orderedRowIds(list), 90.0F, this.pieceLayout10);
        }
    }

    @Override
    public Measure measure(HudContext context) {
        List list = this.collectEffects(context);
        return list.isEmpty() && (context == null || !context.preview)
            ? new Measure(0.0F, 0.0F)
            : PieceStyle.panel(null, context, 0.0F, 0.0F, "Potions", 57557, this.buildCells(list), this.orderedRowIds(list), 90.0F, this.pieceLayout10);
    }

    private List<List<PieceStyle.Cell>> buildCells(List<PotionsModule.Data_ft> list) {
        long now = System.nanoTime();
        float clamped = Math.clamp((float)(now - this.lastTime12) / 1.0E9F, 0.001F, 0.1F);
        this.lastTime12 = now;
        long now2 = System.currentTimeMillis();
        ArrayList list2 = new ArrayList();
        int fill = PieceStyle.chipFill();

        for (PotionsModule.Data_ft data : this.sortByRowOrder(list)) {
            float f1 = data.progress();
            float progress = this.map7.getOrDefault(data.rowId(), f1);
            progress += (f1 - progress) * Math.min(1.0F, clamped * 10.0F);
            this.map7.put(data.rowId(), progress);
            PieceStyle.Cell cell = new PieceStyle.Cell();
            cell.fill = fill;
            cell.text = data.name();
            cell.fontSize = 15.0F;
            cell.fit = true;
            if (this.pieceLayout10.joinedLeft(1, 3)) {
                cell.padL = 1.0F;
            }

            if (this.pieceLayout10.joinedRight(1, 3)) {
                cell.padR = 1.0F;
            }

            PieceStyle.Cell cell2 = new PieceStyle.Cell();
            cell2.fill = fill;
            cell2.align = 2;
            cell2.pinRight = true;
            switch (this.pieceLayout10.readout(PieceLayout.Readout.RING)) {
                case TIMER:
                    cell2.text = formatDuration(data.seconds());
                    cell2.fontSize = 13.0F;
                    cell2.pad = 5.0F;
                    cell2.color = PieceStyle.A();
                    cell2.minW = 20.0F;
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

            list2.add(List.of(PieceStyle.iconCell(PieceStyle.Icon.effect(data.effect())), cell, cell2));
        }

        return list2;
    }

    private List<PotionsModule.Data_ft> collectEffects(HudContext context) {
        long now = System.currentTimeMillis();
        if (now - this.lastTime11 < 100L) {
            return this.list6;
        } else {
            this.lastTime11 = now;
            MinecraftClient client = MinecraftClient.getInstance();
            ArrayList list = new ArrayList();
            if (client.player != null) {
                Collection<StatusEffectInstance> statusEffects = client.player.getStatusEffects();
                this.map6.keySet().removeIf(registryEntry -> client.player.getStatusEffect(registryEntry) == null);

                for (StatusEffectInstance statusEffect : statusEffects) {
                    list.add(this.createRow(statusEffect));
                }
            }

            if (list.isEmpty() && context != null && context.preview) {
                list.add(createPreviewRow(StatusEffects.SPEED, 1, 0.75F, 143));
                list.add(createPreviewRow(StatusEffects.STRENGTH, 0, 0.45F, 62));
            }

            this.list6 = list;
            return list;
        }
    }

    private static String formatDuration(int var0) {
        int i = Math.max(0, var0);
        return String.format(Locale.ROOT, "%d:%02d", i / 60, i % 60);
    }

    private PotionsModule.Data_ft createRow(StatusEffectInstance statusEffect) {
        RegistryEntry effectType = statusEffect.getEffectType();
        int duration = statusEffect.getDuration();
        int orDefault = this.map6.getOrDefault(effectType, 0);
        if (duration > orDefault) {
            orDefault = duration;
            this.map6.put(effectType, duration);
        }

        float clamped = orDefault > 0 ? Math.clamp((float)duration / (float)orDefault, 0.0F, 1.0F) : 0.0F;
        return createPreviewRow(effectType, statusEffect.getAmplifier(), clamped, duration / 20);
    }

    private List<String> orderedRowIds(List<PotionsModule.Data_ft> list) {
        ArrayList<String> list2 = new ArrayList<>(list.size());

        for (PotionsModule.Data_ft data : this.sortByRowOrder(list)) {
            list2.add(data.rowId());
        }

        return list2;
    }

    private static PotionsModule.Data_ft createPreviewRow(RegistryEntry<StatusEffect> registryEntry, int amplifier, float progress, int seconds) {
        String s = registryEntry.getKey().map(registryKey -> registryKey.getValue().getPath()).orElse("");
        String text = ((StatusEffect)registryEntry.value()).getName().getString();
        String s2 = amplifier > 0 ? " " + (amplifier + 1) : "";
        String rowId = MAP_4.getOrDefault(s, PieceStyle.clip(text, 10)) + s2;
        return new PotionsModule.Data_ft(PieceStyle.clipRowName(text) + s2, rowId, registryEntry, progress, seconds);
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext context) {
        return context != null && context.preview || !this.collectEffects(context).isEmpty();
    }

    private List<PotionsModule.Data_ft> sortByRowOrder(List<PotionsModule.Data_ft> list) {
        ArrayList<String> list2 = new ArrayList<>(list.size());

        for (PotionsModule.Data_ft data : list) {
            list2.add(data.rowId());
        }

        ArrayList list3 = new ArrayList(list.size());

        for (String s : this.pieceLayout10.rowOrder(list2)) {
            for (PotionsModule.Data_ft data : list) {
                if (data.rowId().equals(s)) {
                    list3.add(data);
                    break;
                }
            }
        }

        return list3;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ft(String name, String rowId, RegistryEntry<StatusEffect> effect, float progress, int seconds) {
    }
}

package zelesta.hud.module.impl.hud;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.render.HudColors;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.impl.render.ClickGui;
import zelesta.topka.features.module.impl.render.HUD;
import zelesta.topka.other.utils.other.Keyboard;

@Environment(EnvType.CLIENT)
public final class KeybindsModule extends HudElement {
    private static final float FLOAT_VALUE_50 = 106.0F;
    private final HudBooleanSetting onlyEnabled = this.add(new HudBooleanSetting("only_enabled", false));
    private final PieceLayout pieceLayout6;
    private List<KeybindsModule.Data_dp> list3 = List.of();
    private long lastTime7 = 0L;
    private final Map<String, Float> map4 = new HashMap<>();
    private long lastTime8 = System.nanoTime();

    public KeybindsModule() {
        super("keybinds", false, HudAnchor.TOP_LEFT, 8.0F, 80.0F);
        this.pieceLayout6 = this.pieces()
            .header(PieceLayout.HeaderSide.TOP)
            .icon(PieceLayout.IconSide.LEFT)
            .swap()
            .merge(PieceLayout.Missing.NONE)
            .mergeRow()
            .mergeHeader()
            .reorderRows()
            .build();
    }

    @Override
    public int icon() {
        return 57988;
    }

    @Override
    public void render(HudContext context, float innerWidth, float contentHeight) {
        List list = this.collectKeybinds(context);
        if (!list.isEmpty() || context != null && context.preview) {
            PieceStyle.panel(
                context.penalizedPathLength, context, 0.0F, 0.0F, "Keybinds", 57988, this.buildCells(list), this.orderedRowIds(list), 106.0F, this.pieceLayout6
            );
        }
    }

    @Override
    public Measure measure(HudContext context) {
        List list = this.collectKeybinds(context);
        return list.isEmpty() && (context == null || !context.preview)
            ? new Measure(0.0F, 0.0F)
            : PieceStyle.panel(null, context, 0.0F, 0.0F, "Keybinds", 57988, this.buildCells(list), this.orderedRowIds(list), 106.0F, this.pieceLayout6);
    }

    private static String shortKeyName(int boardKey) {
        String s = Keyboard.keyName(boardKey);
        if ("NONE".equals(s)) {
            return "#" + boardKey;
        } else if (s.length() <= 1) {
            return s;
        } else if (s.matches("MOUSE\\d")) {
            return "MS" + s.charAt(5);
        } else {
            boolean flag = s.length() > 2
                && (s.charAt(0) == 'L' || s.charAt(0) == 'R')
                && (s.endsWith("SHIFT") || s.endsWith("CONTROL") || s.endsWith("ALT") || s.endsWith("SUPER"));
            return flag ? s.substring(0, 2) + s.substring(2).toLowerCase() : s.charAt(0) + s.substring(1).toLowerCase();
        }
    }

    private List<KeybindsModule.Data_dp> collectKeybinds(HudContext context) {
        long now = System.currentTimeMillis();
        if (now - this.lastTime7 < 150L) {
            return this.list3;
        } else {
            this.lastTime7 = now;
            ArrayList list = new ArrayList();
            if (Client.get() != null && Client.get().moduleManager() != null) {
                for (Module module : Client.get().moduleManager().values()) {
                    if (module.getKey() > 0
                        && !module.isHidden()
                        && (module.isEnabled() || !this.onlyEnabled.isOn())
                        && !(module instanceof HUD)
                        && !(module instanceof ClickGui)
                        && module.getKey() != 346
                        && !"HUD".equalsIgnoreCase(module.getName())
                        && !"HUD Editor".equalsIgnoreCase(module.getName())) {
                        list.add(new KeybindsModule.Data_dp(module.getName(), shortKeyName(module.getKey()), module.isEnabled()));
                    }
                }
            }

            if (list.isEmpty() && context != null && context.preview) {
                list.add(new KeybindsModule.Data_dp("Attack Aura", "R", true));
                list.add(new KeybindsModule.Data_dp("Auto Totem", "Z", false));
                list.add(new KeybindsModule.Data_dp("Smooth Camera", "MS5", true));
                list.add(new KeybindsModule.Data_dp("Bhop", "SPACE", false));
                list.add(new KeybindsModule.Data_dp("Speed", "G", false));
            }

            this.list3 = list;
            return list;
        }
    }

    private List<String> orderedRowIds(List<KeybindsModule.Data_dp> list) {
        ArrayList list2 = new ArrayList(list.size());

        for (KeybindsModule.Data_dp data : this.sortByRowOrder(list)) {
            list2.add(data.name());
        }

        return list2;
    }

    private List<List<PieceStyle.Cell>> buildCells(List<KeybindsModule.Data_dp> list) {
        long now = System.nanoTime();
        float clamped = Math.clamp((float)(now - this.lastTime8) / 1.0E9F, 0.001F, 0.1F);
        this.lastTime8 = now;
        long now2 = System.currentTimeMillis();
        ArrayList list2 = new ArrayList();
        int offColor = PieceStyle.offColor();
        int to = HudColors.withAlpha(PieceStyle.A(), 255);
        int fill = PieceStyle.chipFill();

        for (KeybindsModule.Data_dp data : this.sortByRowOrder(list)) {
            float orDefault = this.map4.getOrDefault(data.name(), data.enabled() ? 1.0F : 0.0F);
            float f2 = data.enabled() ? 1.0F : 0.0F;
            orDefault += (f2 - orDefault) * Math.min(1.0F, clamped * 14.0F);
            this.map4.put(data.name(), orDefault);
            int color = HudColors.lerp(offColor, to, orDefault);
            PieceStyle.Cell cell = new PieceStyle.Cell();
            cell.fill = fill;
            cell.text = data.name();
            cell.fontSize = 15.0F;
            cell.fit = true;
            cell.color = color;
            cell.snapTextX = true;
            PieceStyle.Cell cell2 = new PieceStyle.Cell();
            cell2.fill = fill;
            cell2.text = data.key();
            cell2.fontSize = 15.0F;
            cell2.align = 2;
            cell2.minW = 20.0F;
            cell2.pad = 5.0F;
            cell2.pinRight = true;
            cell2.color = color;
            list2.add(List.of(cell, cell2));
        }

        return list2;
    }

    private List<KeybindsModule.Data_dp> sortByRowOrder(List<KeybindsModule.Data_dp> list) {
        ArrayList list2 = new ArrayList(list.size());

        for (KeybindsModule.Data_dp data : list) {
            list2.add(data.name());
        }

        List<String> list3 = this.pieceLayout6.rowOrder(list2);
        ArrayList list4 = new ArrayList(list.size());

        for (String s : list3) {
            for (KeybindsModule.Data_dp data : list) {
                if (data.name().equals(s)) {
                    list4.add(data);
                    break;
                }
            }
        }

        return list4;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext context) {
        return context != null && context.preview || !this.collectKeybinds(context).isEmpty();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_dp(String name, String key, boolean enabled) {
    }
}

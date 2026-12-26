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
    private static final float FLOAT_VALUE = 106.0F;
    private final HudBooleanSetting onlyEnabled = this.add(new HudBooleanSetting("only_enabled", false));
    private final PieceLayout pieceLayout;
    private List<KeybindsModule.Data_dp> list = List.of();
    private long longValue = 0L;
    private final Map<String, Float> map = new HashMap<>();
    private long longValue2 = System.nanoTime();

    public KeybindsModule() {
        super("keybinds", false, HudAnchor.TOP_LEFT, 8.0F, 80.0F);
        this.pieceLayout = this.pieces()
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
    public void render(HudContext var1, float var2, float var3) {
        List listx = this.priv_kac(var1);
        if (!listx.isEmpty() || var1 != null && var1.preview) {
            PieceStyle.panel(
                var1.penalizedPathLength, var1, 0.0F, 0.0F, "Keybinds", 57988, this.priv_qac(listx), this.priv_zac(listx), 106.0F, this.pieceLayout
            );
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        List listx = this.priv_kac(var1);
        return listx.isEmpty() && (var1 == null || !var1.preview)
            ? new Measure(0.0F, 0.0F)
            : PieceStyle.panel(null, var1, 0.0F, 0.0F, "Keybinds", 57988, this.priv_qac(listx), this.priv_zac(listx), 106.0F, this.pieceLayout);
    }

    private static String priv_dac(int var0) {
        String s = Keyboard.keyName(var0);
        if ("NONE".equals(s)) {
            return "#" + var0;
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

    private List<KeybindsModule.Data_dp> priv_kac(HudContext var1) {
        long i = System.currentTimeMillis();
        if (i - this.longValue < 150L) {
            return this.list;
        } else {
            this.longValue = i;
            ArrayList arraylist = new ArrayList();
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
                        arraylist.add(new KeybindsModule.Data_dp(module.getName(), priv_dac(module.getKey()), module.isEnabled()));
                    }
                }
            }

            if (arraylist.isEmpty() && var1 != null && var1.preview) {
                arraylist.add(new KeybindsModule.Data_dp("Attack Aura", "R", true));
                arraylist.add(new KeybindsModule.Data_dp("Auto Totem", "Z", false));
                arraylist.add(new KeybindsModule.Data_dp("Smooth Camera", "MS5", true));
                arraylist.add(new KeybindsModule.Data_dp("Bhop", "SPACE", false));
                arraylist.add(new KeybindsModule.Data_dp("Speed", "G", false));
            }

            this.list = arraylist;
            return arraylist;
        }
    }

    private List<String> priv_zac(List<KeybindsModule.Data_dp> var1) {
        ArrayList arraylist = new ArrayList(var1.size());

        for (KeybindsModule.Data_dp keybindsmodule$data_dp : this.priv_rac(var1)) {
            arraylist.add(keybindsmodule$data_dp.name());
        }

        return arraylist;
    }

    private List<List<PieceStyle.Cell>> priv_qac(List<KeybindsModule.Data_dp> var1) {
        long i = System.nanoTime();
        float f = Math.clamp((float)(i - this.longValue2) / 1.0E9F, 0.001F, 0.1F);
        this.longValue2 = i;
        long j = System.currentTimeMillis();
        ArrayList arraylist = new ArrayList();
        int k = PieceStyle.offColor();
        int l = HudColors.withAlpha(PieceStyle.A(), 255);
        int i1 = PieceStyle.chipFill();

        for (KeybindsModule.Data_dp keybindsmodule$data_dp : this.priv_rac(var1)) {
            float f1 = this.map.getOrDefault(keybindsmodule$data_dp.name(), keybindsmodule$data_dp.enabled() ? 1.0F : 0.0F);
            float f2 = keybindsmodule$data_dp.enabled() ? 1.0F : 0.0F;
            f1 += (f2 - f1) * Math.min(1.0F, f * 14.0F);
            this.map.put(keybindsmodule$data_dp.name(), f1);
            int j1 = HudColors.lerp(k, l, f1);
            PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
            piecestyle$cell.fill = i1;
            piecestyle$cell.text = keybindsmodule$data_dp.name();
            piecestyle$cell.fontSize = 15.0F;
            piecestyle$cell.fit = true;
            piecestyle$cell.color = j1;
            piecestyle$cell.snapTextX = true;
            PieceStyle.Cell piecestyle$cell1 = new PieceStyle.Cell();
            piecestyle$cell1.fill = i1;
            piecestyle$cell1.text = keybindsmodule$data_dp.key();
            piecestyle$cell1.fontSize = 15.0F;
            piecestyle$cell1.align = 2;
            piecestyle$cell1.minW = 20.0F;
            piecestyle$cell1.pad = 5.0F;
            piecestyle$cell1.pinRight = true;
            piecestyle$cell1.color = j1;
            arraylist.add(List.of(piecestyle$cell, piecestyle$cell1));
        }

        return arraylist;
    }

    private List<KeybindsModule.Data_dp> priv_rac(List<KeybindsModule.Data_dp> var1) {
        ArrayList arraylist = new ArrayList(var1.size());

        for (KeybindsModule.Data_dp keybindsmodule$data_dp : var1) {
            arraylist.add(keybindsmodule$data_dp.name());
        }

        List<String> listx = this.pieceLayout.rowOrder(arraylist);
        ArrayList arraylist1 = new ArrayList(var1.size());

        for (String s : listx) {
            for (KeybindsModule.Data_dp keybindsmodule$data_dp1 : var1) {
                if (keybindsmodule$data_dp1.name().equals(s)) {
                    arraylist1.add(keybindsmodule$data_dp1);
                    break;
                }
            }
        }

        return arraylist1;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext var1) {
        return var1 != null && var1.preview || !this.priv_kac(var1).isEmpty();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_dp(String name, String key, boolean enabled) {
    }
}

package zelesta.hud.module.impl.hud;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import zelesta.hud.hud.Dockable;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.HudLayout;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.module.setting.HudTextSetting;
import zelesta.hud.render.CornerShape;
import zelesta.hud.render.Corners;
import zelesta.hud.render.Paint;
import zelesta.hud.render.gpu.TextureQuads;
import zelesta.topka.features.module.impl.utils.NameProtect;
import zelesta.topka.other.screen.clickgui.GuiIcons;
import zelesta.topka.other.utils.other.SystemUsage;

@Environment(EnvType.CLIENT)
public final class WatermarkModule extends HudElement {
    public static final float H = 22.0F;
    private static final float FLOAT_VALUE = 7.0F;
    private static final float FLOAT_VALUE_2 = 11.5F;
    private static final float FLOAT_VALUE_3 = 20.0F;
    private static final float FLOAT_VALUE_4 = 4.0F;
    private static final float FLOAT_VALUE_5 = 0.84F;
    private static final float FLOAT_VALUE_6 = 15.0F;
    private static final float FLOAT_VALUE_7 = 9.0F;
    private static final float FLOAT_VALUE_8 = 8.0F;
    private static final float FLOAT_VALUE_9 = 8.0F;
    private static final float FLOAT_VALUE_10 = 4.0F;
    public static final List<String> BUILT_IN_KEYS = List.of("fps", "ping", "server", "tps", "user", "clock", "cpu", "ram", "gpu");
    private static final int INT_VALUE = BUILT_IN_KEYS.indexOf("gpu");
    private final PieceLayout pieceLayout;
    private final HudBooleanSetting logoColor = this.add(new HudBooleanSetting("logo_color", false));
    private final HudBooleanSetting showFps = this.add(new HudBooleanSetting("show_fps", true)).onChange(() -> this.priv_nan(0));
    private final HudBooleanSetting showPing = this.add(new HudBooleanSetting("show_ping", true)).onChange(() -> this.priv_nan(1));
    private final HudBooleanSetting showServer = this.add(new HudBooleanSetting("show_server", true)).onChange(() -> this.priv_nan(2));
    private final HudBooleanSetting showTps = this.add(new HudBooleanSetting("show_tps", true)).onChange(() -> this.priv_nan(3));
    private final HudBooleanSetting showUser = this.add(new HudBooleanSetting("show_user", true)).onChange(() -> this.priv_nan(4));
    private final HudBooleanSetting showClock = this.add(new HudBooleanSetting("show_clock", false)).onChange(() -> this.priv_nan(5));
    private final HudBooleanSetting showCpu = this.add(new HudBooleanSetting("show_cpu", true)).onChange(() -> this.priv_nan(6));
    private final HudBooleanSetting showRam = this.add(new HudBooleanSetting("show_ram", true)).onChange(() -> this.priv_nan(7));
    private final HudBooleanSetting showGpu = this.add(new HudBooleanSetting("show_gpu", true)).onChange(() -> this.priv_nan(8));
    private final HudTextSetting docked = this.add(new HudTextSetting("docked", "", 256)).visibleWhen(() -> false);
    private final Map<String, HudBooleanSetting> map = new LinkedHashMap<>();
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private List<WatermarkModule.Data_dq> list;
    private String text;
    private long longValue;

    public WatermarkModule() {
        super("watermark", false, HudAnchor.TOP_LEFT, 8.0F, 8.0F);

        for (String s : List.of("coordinates", "fps", "ping", "cps", "clock", "session", "stopwatch", "lyrics")) {
            this.map.put(s, this.add(new HudBooleanSetting("show_dock_" + s, true)).visibleWhen(() -> this.priv_gan().contains(s)));
        }

        this.list = List.of();
        this.text = "";
        this.longValue = 0L;
        this.pieceLayout = this.pieces().icon(PieceLayout.IconSide.LEFT).merge(PieceLayout.Missing.LINE).mergeRow().mergeHeader().reorder().build();
    }

    @Override
    public int icon() {
        return 57793;
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        List listx = this.priv_oan(var1);
        WatermarkModule.Data_dl watermarkmodule$data_dl = this.priv_tao(var1, listx);
        List list1 = watermarkmodule$data_dl.slots();
        int i = list1.size();
        float f = 11.0F;
        float f1 = 1.0F;
        PieceLayout.Missing piecelayout$missing = this.pieceLayout.separator();
        float[] afloat = new float[i];
        float[] afloat1 = new float[i];
        float[] afloat2 = new float[i];
        float[] afloat3 = new float[Math.max(0, i - 1)];

        for (int j = 0; j < i; j++) {
            String s = ((WatermarkModule.Slot)list1.get(j)).key();
            afloat[j] = var1.animate("wm:x" + s, watermarkmodule$data_dl.xs()[j], 0.34, 0.9);
            afloat1[j] = var1.animate("wm:pl" + s, watermarkmodule$data_dl.padL()[j], 0.34, 0.9);
            afloat2[j] = var1.animate("wm:pr" + s, watermarkmodule$data_dl.padR()[j], 0.34, 0.9);
            if (j < i - 1) {
                afloat3[j] = Math.clamp(var1.animate("wm:link" + s, watermarkmodule$data_dl.joined()[j] ? 1.0F : 0.0F, 0.34, 0.9), 0.0F, 1.0F);
            }
        }

        if (PieceStyle.isLiquidGlass()) {
            float f9 = PieceStyle.glassRadius(22.0F, 22.0F);

            for (int i1 = 0; i1 < i; i1++) {
                float f2 = afloat[i1] - afloat1[i1];
                float f3 = afloat[i1] + ((WatermarkModule.Slot)list1.get(i1)).w() + afloat2[i1];
                float f4 = i1 > 0 ? afloat3[i1 - 1] : 0.0F;
                float f5 = i1 < i - 1 ? afloat3[i1] : 0.0F;
                if (i1 > 0) {
                    float f6 = afloat[i1 - 1] + ((WatermarkModule.Slot)list1.get(i1 - 1)).w() + afloat2[i1 - 1];
                    f2 += ((f6 + f2) / 2.0F - f2) * f4;
                }

                if (i1 < i - 1) {
                    float f14 = afloat[i1 + 1] - afloat1[i1 + 1];
                    f3 += ((f3 + f14) / 2.0F - f3) * f5;
                }

                CornerShape cornershape1 = CornerShape.round(f9 * (1.0F - f4));
                CornerShape cornershape = CornerShape.round(f9 * (1.0F - f5));
                PieceStyle.drawHudGlass(var1, f2, 0.0F, f3 - f2, 22.0F, new Corners(cornershape1, cornershape, cornershape, cornershape1));
            }
        } else {
            int k = 0;

            for (int j1 = 0; j1 < i; j1++) {
                if (watermarkmodule$data_dl.ends(j1)) {
                    float f10 = afloat[k] - afloat1[k];
                    float f11 = afloat[j1] + ((WatermarkModule.Slot)list1.get(j1)).w() + afloat2[j1];
                    this.priv_cao(var1, f10, f11 - f10);
                    k = j1 + 1;
                }
            }
        }

        int l = 0;

        for (int k1 = 0; k1 < i; k1++) {
            WatermarkModule.Slot watermarkmodule$slot = (WatermarkModule.Slot)list1.get(k1);
            float f12 = watermarkmodule$data_dl.xs()[k1] - watermarkmodule$data_dl.padL()[k1];
            float f13 = watermarkmodule$data_dl.padL()[k1] + watermarkmodule$slot.w() + watermarkmodule$data_dl.padR()[k1];
            if (watermarkmodule$slot.logo()) {
                this.priv_jao(var1, afloat[k1], f, 20.0F, 8.0F - f1);
                this.pieceLayout.piece(var1, "icon", f12, 0.0F, f13, 22.0F);
            } else {
                WatermarkModule.Data_dq watermarkmodule$data_dq = (WatermarkModule.Data_dq)listx.get(watermarkmodule$slot.index());
                float f15 = Math.clamp(var1.spring("wm:in" + watermarkmodule$data_dq.key, 0.0, 0.28, 1.0).setOwner(1.0).getFloat(), 0.0F, 1.0F);
                float f17 = var1.getAlpha;
                var1.getAlpha = f17 * f15;
                var1.icon(watermarkmodule$data_dq.codepoint, afloat[k1] + 5.75F, f, 11.5F, PieceStyle.A());
                PieceStyle.txt(
                    var1.penalizedPathLength, var1, watermarkmodule$data_dq.text, afloat[k1] + 11.5F + 6.0F, f, 15.0F, PieceStyle.txtColor(), true, 0
                );
                var1.getAlpha = f17;
                this.pieceLayout.piece(var1, "item" + watermarkmodule$slot.index(), f12, 0.0F, f13, 22.0F);
            }

            if (k1 != i - 1) {
                WatermarkModule.Slot watermarkmodule$slot1 = (WatermarkModule.Slot)list1.get(k1 + 1);
                float f16 = watermarkmodule$data_dl.xs()[k1] + watermarkmodule$slot.w() + watermarkmodule$data_dl.padR()[k1];
                float f18 = (f16 + watermarkmodule$data_dl.xs()[k1 + 1] - watermarkmodule$data_dl.padL()[k1 + 1]) / 2.0F;
                if (afloat3[k1] > 0.01F) {
                    float f7 = (afloat[k1] + watermarkmodule$slot.w() + afloat[k1 + 1]) / 2.0F;
                    float f8 = var1.getAlpha;
                    var1.getAlpha = f8 * afloat3[k1];
                    PieceStyle.separator(var1.penalizedPathLength, var1, piecelayout$missing, f7, f);
                    var1.getAlpha = f8;
                }

                boolean flag = watermarkmodule$slot.logo() || watermarkmodule$slot1.logo();
                this.pieceLayout.piece(var1, flag ? "sep:block" : "sep:row" + l, f18 - 4.0F, 0.0F, 8.0F, 22.0F);
                if (!flag) {
                    l++;
                }
            }
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        return new Measure(this.priv_tao(var1, this.priv_oan(var1)).width(), 22.0F);
    }

    public static int builtInIcon(String var0) {
        return switch (var0) {
            case "fps" -> '\ue11d';
            case "ping" -> '\ue1ae';
            case "server" -> '\ue088';
            case "tps" -> '\ue1bf';
            case "user" -> '\ue19f';
            case "cpu" -> '\ue038';
            case "ram" -> '\ue0ed';
            case "gpu" -> '\ue1b4';
            default -> '\ue087';
        };
    }

    private List<WatermarkModule.Data_dq> priv_oan(HudContext var1) {
        long i = System.currentTimeMillis();
        if (i - this.longValue < 250L && !this.list.isEmpty() && this.priv_aaan() && this.text.equals(this.docked.get())) {
            return this.list;
        } else {
            this.longValue = i;
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            int j = minecraftclient.getCurrentFps();
            int k = 0;
            if (minecraftclient.getNetworkHandler() != null && minecraftclient.player != null) {
                PlayerListEntry playerlistentry = minecraftclient.getNetworkHandler().getPlayerListEntry(minecraftclient.player.getUuid());
                if (playerlistentry != null) {
                    k = Math.max(0, playerlistentry.getLatency());
                } else {
                    for (PlayerListEntry playerlistentry1 : minecraftclient.getNetworkHandler().getPlayerList()) {
                        if (playerlistentry1.getProfile() != null
                            && (
                                playerlistentry1.getProfile().id().equals(minecraftclient.player.getUuid())
                                    || playerlistentry1.getProfile().name().equalsIgnoreCase(minecraftclient.player.getName().getString())
                            )) {
                            k = Math.max(0, playerlistentry1.getLatency());
                            break;
                        }
                    }
                }
            }

            if (k <= 0 && minecraftclient.getCurrentServerEntry() != null && minecraftclient.getCurrentServerEntry().ping > 0L) {
                k = (int)minecraftclient.getCurrentServerEntry().ping;
            }

            if (k <= 0) {
                k = minecraftclient.isInSingleplayer() ? 1 : 24;
            }

            String s = "singleplayer";
            if (minecraftclient.getCurrentServerEntry() != null) {
                ServerInfo serverinfo = minecraftclient.getCurrentServerEntry();
                s = serverinfo.address != null && !serverinfo.address.isEmpty() ? serverinfo.address.toLowerCase() : serverinfo.name;
            }

            String s1 = minecraftclient.getSession() != null && minecraftclient.getSession().getUsername() != null
                ? NameProtect.apply(minecraftclient.getSession().getUsername())
                : "famous";
            ArrayList arraylist = new ArrayList();
            arraylist.add(new WatermarkModule.Data_dq("fps", 57629, j + " FPS", this.priv_man(0)));
            arraylist.add(new WatermarkModule.Data_dq("ping", 57774, k + " ms", this.priv_man(1)));
            arraylist.add(new WatermarkModule.Data_dq("server", 57480, s, this.priv_man(2)));
            arraylist.add(new WatermarkModule.Data_dq("tps", 57791, "20 TPS", this.priv_man(3)));
            arraylist.add(new WatermarkModule.Data_dq("user", 57759, s1, this.priv_man(4)));
            arraylist.add(new WatermarkModule.Data_dq("clock", 57479, LocalTime.now().format(DATE_TIME_FORMATTER), this.priv_man(5)));
            arraylist.add(new WatermarkModule.Data_dq("cpu", 57400, SystemUsage.cpuPercent() + "%", this.priv_man(6)));
            arraylist.add(new WatermarkModule.Data_dq("ram", 57581, SystemUsage.usedMemoryMb() + " MB", this.priv_man(7)));
            boolean flag = this.showGpu.isOn() || this.priv_lan(INT_VALUE) != null;
            arraylist.add(new WatermarkModule.Data_dq("gpu", 57780, flag ? SystemUsage.gpuPercent() + "%" : "0%", this.priv_man(8)));

            for (HudElement hudelement : this.priv_fan()) {
                Dockable dockable = (Dockable)hudelement;
                HudBooleanSetting hudbooleansetting = this.map.get(hudelement.id());
                arraylist.add(
                    new WatermarkModule.Data_dq(
                        "dock:" + hudelement.id(), dockable.dockIcon(), dockable.dockText(var1), hudbooleansetting == null || hudbooleansetting.isOn()
                    )
                );
            }

            this.list = arraylist;
            this.text = this.docked.get();
            return arraylist;
        }
    }

    private boolean priv_aaan() {
        for (int i = 0; i < BUILT_IN_KEYS.size(); i++) {
            if (this.list.get(i).shown() != this.priv_man(i)) {
                return false;
            }
        }

        for (int j = BUILT_IN_KEYS.size(); j < this.list.size(); j++) {
            HudBooleanSetting hudbooleansetting = this.map.get(this.list.get(j).key().substring(5));
            if (hudbooleansetting != null && this.list.get(j).shown() != hudbooleansetting.isOn()) {
                return false;
            }
        }

        return true;
    }

    private boolean priv_man(int var1) {
        return this.priv_wan(var1).isOn() && this.priv_lan(var1) == null;
    }

    private List<String> priv_gan() {
        ArrayList arraylist = new ArrayList();

        for (String s : this.docked.get().split(",")) {
            if (!s.isBlank()) {
                arraylist.add(s.trim());
            }
        }

        return arraylist;
    }

    private List<HudElement> priv_fan() {
        List<String> listx = this.priv_gan();
        ArrayList arraylist = new ArrayList(listx.size());
        ArrayList arraylist1 = new ArrayList(listx.size());

        for (String s : listx) {
            HudElement hudelement = priv_pan(s);
            if (hudelement instanceof Dockable) {
                arraylist.add(hudelement);
                arraylist1.add(s);
            }
        }

        if (arraylist1.size() != listx.size()) {
            this.docked.setter(String.join(",", arraylist1));
        }

        return arraylist;
    }

    private HudElement priv_lan(int var1) {
        HudElement hudelement = priv_pan(ItemsHudModule.idFor(BUILT_IN_KEYS.get(var1)));
        return hudelement != null && hudelement.isEnabled() ? hudelement : null;
    }

    private int[] priv_bban(List<WatermarkModule.Data_dq> var1) {
        this.pieceLayout.items(var1.size());
        boolean[] aboolean = new boolean[var1.size()];

        for (int i = 0; i < aboolean.length; i++) {
            aboolean[i] = var1.get(i).shown();
        }

        return PieceLayout.visible(this.pieceLayout.order(var1.size()), aboolean);
    }

    private void priv_nan(int var1) {
        HudElement hudelement = this.priv_lan(var1);
        if (hudelement != null && !this.priv_wan(var1).isOn()) {
            hudelement.setState(false);
        }
    }

    public float chipWidth(HudContext var1, String var2) {
        WatermarkModule.Data_dq watermarkmodule$data_dq = this.priv_yan(var1, var2);
        return watermarkmodule$data_dq == null ? 22.0F : this.priv_aao(var1, watermarkmodule$data_dq) + 16.0F;
    }

    private float priv_aao(HudContext var1, WatermarkModule.Data_dq var2) {
        return 17.5F + PieceStyle.measureText(var1, var2.text, 15.0F, true);
    }

    private HudBooleanSetting priv_wan(int var1) {
        return switch (var1) {
            case 0 -> this.showFps;
            case 1 -> this.showPing;
            case 2 -> this.showServer;
            case 3 -> this.showTps;
            case 4 -> this.showUser;
            case 5 -> this.showClock;
            case 6 -> this.showCpu;
            case 7 -> this.showRam;
            default -> this.showGpu;
        };
    }

    private WatermarkModule.Data_dq priv_yan(HudContext var1, String var2) {
        for (WatermarkModule.Data_dq watermarkmodule$data_dq : this.priv_oan(var1)) {
            if (watermarkmodule$data_dq.key.equals(var2)) {
                return watermarkmodule$data_dq;
            }
        }

        return null;
    }

    private WatermarkModule.Data_dl priv_tao(HudContext var1, List<WatermarkModule.Data_dq> var2) {
        int[] aint = this.priv_bban(var2);
        this.pieceLayout.gaps(Math.max(1, aint.length - 1));
        ArrayList arraylist = new ArrayList(aint.length + 1);

        for (int i : aint) {
            arraylist.add(new WatermarkModule.Slot(var2.get(i).key, i, this.priv_aao(var1, var2.get(i))));
        }

        boolean flag3 = this.pieceLayout.iconRight();
        WatermarkModule.Slot watermarkmodule$slot1 = new WatermarkModule.Slot("logo", -1, 20.0F);
        arraylist.add(flag3 ? arraylist.size() : 0, watermarkmodule$slot1);
        int i1 = arraylist.size();
        boolean[] aboolean = new boolean[Math.max(0, i1 - 1)];
        int j = 0;

        for (int k = 0; k < aboolean.length; k++) {
            if (!((WatermarkModule.Slot)arraylist.get(k)).logo() && !((WatermarkModule.Slot)arraylist.get(k + 1)).logo()) {
                aboolean[k] = this.pieceLayout.gapJoined(j++);
            } else {
                aboolean[k] = this.pieceLayout.headerFused();
            }
        }

        float[] afloat2 = new float[i1];
        float[] afloat = new float[i1];
        float[] afloat1 = new float[i1];
        float f = 1.0F;
        float f1 = 0.0F;

        for (int l = 0; l < i1; l++) {
            WatermarkModule.Slot watermarkmodule$slot = (WatermarkModule.Slot)arraylist.get(l);
            boolean flag = l == 0 || !aboolean[l - 1];
            boolean flag1 = l == i1 - 1 || !aboolean[l];
            boolean flag2 = flag && flag1;
            float f2 = watermarkmodule$slot.logo() ? (flag2 ? f : 4.0F) : (flag2 ? 8.0F : 9.0F);
            afloat[l] = flag ? f2 : this.priv_bao() / 2.0F;
            afloat1[l] = flag1 ? f2 : this.priv_bao() / 2.0F;
            if (l > 0) {
                f1 += flag ? (!watermarkmodule$slot.logo() && !((WatermarkModule.Slot)arraylist.get(l - 1)).logo() ? 6.0F : 4.0F) : 0.0F;
            }

            f1 += afloat[l];
            afloat2[l] = f1;
            f1 += watermarkmodule$slot.w() + afloat1[l];
        }

        return new WatermarkModule.Data_dl(arraylist, aboolean, afloat2, afloat, afloat1, f1);
    }

    private void priv_jao(HudContext var1, float var2, float var3, float var4, float var5) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        float f = var4 * 0.84F;
        int i = Math.max(1, Math.round(f * this.scaleFactor() * (float)minecraftclient.getWindow().getScaleFactor()));
        AbstractTexture abstracttexture = minecraftclient.getTextureManager().getTexture(GuiIcons.hudLogo(i));
        int j = this.logoColor.isOn() ? PieceStyle.A() : -1;
        int k = Paint.gradient(j) ? Paint.gradientEnd() : j;
        TextureQuads.tinted(
            var1.penalizedPathLength,
            abstracttexture,
            0.0F,
            0.0F,
            1.0F,
            1.0F,
            var2 + (var4 - f) / 2.0F,
            var3 - f / 2.0F,
            f,
            f,
            Corners.round(var5 * 0.84F),
            var1.getAlpha,
            j,
            k
        );
    }

    private void priv_cao(HudContext var1, float var2, float var3) {
        PieceStyle.drawHudGlass(var1, var2, 0.0F, var3, 22.0F, 8.0F);
        PieceStyle.rr(var1.penalizedPathLength, var2, 0.0F, var3, 22.0F, 8.0F, PieceStyle.tileFill());
    }

    public void drawChip(HudContext var1, String var2, float var3) {
        WatermarkModule.Data_dq watermarkmodule$data_dq = this.priv_yan(var1, var2);
        if (watermarkmodule$data_dq != null) {
            this.priv_cao(var1, 0.0F, var3);
            var1.icon(watermarkmodule$data_dq.codepoint, 13.75F, 11.0F, 11.5F, PieceStyle.A());
            PieceStyle.txt(var1.penalizedPathLength, var1, watermarkmodule$data_dq.text, 25.5F, 11.0F, 15.0F, PieceStyle.txtColor(), true, 0);
        }
    }

    private float priv_bao() {
        return this.pieceLayout.separator() == PieceLayout.Missing.NONE ? 7.0F : 15.0F;
    }

    private static HudElement priv_pan(String var0) {
        for (HudElement hudelement : HudLayout.elements()) {
            if (hudelement.id().equals(var0)) {
                return hudelement;
            }
        }

        return null;
    }

    public String itemText(HudContext var1, String var2) {
        WatermarkModule.Data_dq watermarkmodule$data_dq = this.priv_yan(var1, var2);
        return watermarkmodule$data_dq == null ? "" : watermarkmodule$data_dq.text;
    }

    public HudBooleanSetting dockToggle(String var1) {
        return this.priv_gan().contains(var1) ? this.map.get(var1) : null;
    }

    public boolean canDock(HudElement var1) {
        return var1 != this && var1 instanceof Dockable && this.isEnabled() && !this.priv_gan().contains(var1.id());
    }

    public void dock(HudElement var1) {
        var1.setState(false);
        if (var1 instanceof ItemsHudModule itemshudmodule) {
            this.priv_wan(BUILT_IN_KEYS.indexOf(itemshudmodule.itemKey())).setter(Boolean.valueOf(true));
        } else {
            List listx = this.priv_gan();
            listx.add(var1.id());
            this.docked.setter(String.join(",", listx));
            HudBooleanSetting hudbooleansetting = this.map.get(var1.id());
            if (hudbooleansetting != null) {
                hudbooleansetting.setter(Boolean.valueOf(true));
            }
        }
    }

    public HudElement undock(String var1) {
        if (!var1.startsWith("item")) {
            return null;
        } else {
            int i = Integer.parseInt(var1.substring(4));
            if (i < BUILT_IN_KEYS.size()) {
                HudElement hudelement1 = priv_pan(ItemsHudModule.idFor(BUILT_IN_KEYS.get(i)));
                if (hudelement1 == null) {
                    return null;
                } else {
                    hudelement1.setState(true);
                    return hudelement1;
                }
            } else {
                List listx = this.priv_gan();
                int j = i - BUILT_IN_KEYS.size();
                if (j >= listx.size()) {
                    return null;
                } else {
                    HudElement hudelement = priv_pan((String)listx.remove(j));
                    this.docked.setter(String.join(",", listx));
                    if (hudelement != null) {
                        hudelement.setState(true);
                    }

                    return hudelement;
                }
            }
        }
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_dl(List<WatermarkModule.Slot> slots, boolean[] joined, float[] xs, float[] padL, float[] padR, float width) {
        public boolean starts(int var1) {
            return var1 == 0 || !this.joined[var1 - 1];
        }

        public boolean ends(int var1) {
            return var1 == this.slots.size() - 1 || !this.joined[var1];
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_dq(String key, int codepoint, String text, boolean shown) {
    }

    @Environment(EnvType.CLIENT)
    private static record Slot(String key, int index, float w) {
        public boolean logo() {
            return this.index < 0;
        }
    }
}

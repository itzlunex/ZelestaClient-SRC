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
    private static final float FLOAT_VALUE_112 = 7.0F;
    private static final float FLOAT_VALUE_113 = 11.5F;
    private static final float FLOAT_VALUE_114 = 20.0F;
    private static final float FLOAT_VALUE_115 = 4.0F;
    private static final float FLOAT_VALUE_116 = 0.84F;
    private static final float FLOAT_VALUE_117 = 15.0F;
    private static final float FLOAT_VALUE_118 = 9.0F;
    private static final float FLOAT_VALUE_119 = 8.0F;
    private static final float FLOAT_VALUE_120 = 8.0F;
    private static final float FLOAT_VALUE_121 = 4.0F;
    public static final List<String> BUILT_IN_KEYS = List.of("fps", "ping", "server", "tps", "user", "clock", "cpu", "ram", "gpu");
    private static final int INDEX = BUILT_IN_KEYS.indexOf("gpu");
    private final PieceLayout pieceLayout14;
    private final HudBooleanSetting logoColor = this.add(new HudBooleanSetting("logo_color", false));
    private final HudBooleanSetting showFps = this.add(new HudBooleanSetting("show_fps", true)).onChange(() -> this.disableDockedElement(0));
    private final HudBooleanSetting showPing = this.add(new HudBooleanSetting("show_ping", true)).onChange(() -> this.disableDockedElement(1));
    private final HudBooleanSetting showServer = this.add(new HudBooleanSetting("show_server", true)).onChange(() -> this.disableDockedElement(2));
    private final HudBooleanSetting showTps = this.add(new HudBooleanSetting("show_tps", true)).onChange(() -> this.disableDockedElement(3));
    private final HudBooleanSetting showUser = this.add(new HudBooleanSetting("show_user", true)).onChange(() -> this.disableDockedElement(4));
    private final HudBooleanSetting showClock = this.add(new HudBooleanSetting("show_clock", false)).onChange(() -> this.disableDockedElement(5));
    private final HudBooleanSetting showCpu = this.add(new HudBooleanSetting("show_cpu", true)).onChange(() -> this.disableDockedElement(6));
    private final HudBooleanSetting showRam = this.add(new HudBooleanSetting("show_ram", true)).onChange(() -> this.disableDockedElement(7));
    private final HudBooleanSetting showGpu = this.add(new HudBooleanSetting("show_gpu", true)).onChange(() -> this.disableDockedElement(8));
    private final HudTextSetting docked = this.add(new HudTextSetting("docked", "", 256)).visibleWhen(() -> false);
    private final Map<String, HudBooleanSetting> map8 = new LinkedHashMap<>();
    private static final DateTimeFormatter DATE_TIME_FORMATTER_2 = DateTimeFormatter.ofPattern("HH:mm");
    private List<WatermarkModule.Data_dq> list8;
    private String text;
    private long lastTime16;

    public WatermarkModule() {
        super("watermark", false, HudAnchor.TOP_LEFT, 8.0F, 8.0F);

        for (String s : List.of("coordinates", "fps", "ping", "cps", "clock", "session", "stopwatch", "lyrics")) {
            this.map8.put(s, this.add(new HudBooleanSetting("show_dock_" + s, true)).visibleWhen(() -> this.dockedIds().contains(s)));
        }

        this.list8 = List.of();
        this.text = "";
        this.lastTime16 = 0L;
        this.pieceLayout14 = this.pieces().icon(PieceLayout.IconSide.LEFT).merge(PieceLayout.Missing.LINE).mergeRow().mergeHeader().reorder().build();
    }

    @Override
    public int icon() {
        return 57793;
    }

    @Override
    public void render(HudContext hud, float innerWidth, float contentHeight) {
        List list = this.collectItems(hud);
        WatermarkModule.Data_dl data = this.layoutItems(hud, list);
        List list2 = data.slots();
        int i = list2.size();
        float y = 11.0F;
        float f1 = 1.0F;
        PieceLayout.Missing separator = this.pieceLayout14.separator();
        float[] afloat = new float[i];
        float[] afloat1 = new float[i];
        float[] afloat2 = new float[i];
        float[] afloat3 = new float[Math.max(0, i - 1)];

        for (int j = 0; j < i; j++) {
            String s = ((WatermarkModule.Slot)list2.get(j)).key();
            afloat[j] = hud.animate("wm:x" + s, data.xs()[j], 0.34, 0.9);
            afloat1[j] = hud.animate("wm:pl" + s, data.padL()[j], 0.34, 0.9);
            afloat2[j] = hud.animate("wm:pr" + s, data.padR()[j], 0.34, 0.9);
            if (j < i - 1) {
                afloat3[j] = Math.clamp(hud.animate("wm:link" + s, data.joined()[j] ? 1.0F : 0.0F, 0.34, 0.9), 0.0F, 1.0F);
            }
        }

        if (PieceStyle.isLiquidGlass()) {
            float f9 = PieceStyle.glassRadius(22.0F, 22.0F);

            for (int i1 = 0; i1 < i; i1++) {
                float x = afloat[i1] - afloat1[i1];
                float f3 = afloat[i1] + ((WatermarkModule.Slot)list2.get(i1)).w() + afloat2[i1];
                float f4 = i1 > 0 ? afloat3[i1 - 1] : 0.0F;
                float f5 = i1 < i - 1 ? afloat3[i1] : 0.0F;
                if (i1 > 0) {
                    float f6 = afloat[i1 - 1] + ((WatermarkModule.Slot)list2.get(i1 - 1)).w() + afloat2[i1 - 1];
                    x += ((f6 + x) / 2.0F - x) * f4;
                }

                if (i1 < i - 1) {
                    float f14 = afloat[i1 + 1] - afloat1[i1 + 1];
                    f3 += ((f3 + f14) / 2.0F - f3) * f5;
                }

                CornerShape topLeft = CornerShape.round(f9 * (1.0F - f4));
                CornerShape topRight = CornerShape.round(f9 * (1.0F - f5));
                PieceStyle.drawHudGlass(hud, x, 0.0F, f3 - x, 22.0F, new Corners(topLeft, topRight, topRight, topLeft));
            }
        } else {
            int k = 0;

            for (int j1 = 0; j1 < i; j1++) {
                if (data.ends(j1)) {
                    float x = afloat[k] - afloat1[k];
                    float f11 = afloat[j1] + ((WatermarkModule.Slot)list2.get(j1)).w() + afloat2[j1];
                    this.drawBackground(hud, x, f11 - x);
                    k = j1 + 1;
                }
            }
        }

        int l = 0;

        for (int k1 = 0; k1 < i; k1++) {
            WatermarkModule.Slot slot = (WatermarkModule.Slot)list2.get(k1);
            float x = data.xs()[k1] - data.padL()[k1];
            float width = data.padL()[k1] + slot.w() + data.padR()[k1];
            if (slot.logo()) {
                this.drawLogo(hud, afloat[k1], y, 20.0F, 8.0F - f1);
                this.pieceLayout14.piece(hud, "icon", x, 0.0F, width, 22.0F);
            } else {
                WatermarkModule.Data_dq data2 = (WatermarkModule.Data_dq)list.get(slot.index());
                float clamped = Math.clamp(hud.spring("wm:in" + data2.key, 0.0, 0.28, 1.0).setOwner(1.0).getFloat(), 0.0F, 1.0F);
                float getAlpha = hud.getAlpha;
                hud.getAlpha = getAlpha * clamped;
                hud.icon(data2.codepoint, afloat[k1] + 5.75F, y, 11.5F, PieceStyle.A());
                PieceStyle.txt(
                    hud.penalizedPathLength, hud, data2.text, afloat[k1] + 11.5F + 6.0F, y, 15.0F, PieceStyle.txtColor(), true, 0
                );
                hud.getAlpha = getAlpha;
                this.pieceLayout14.piece(hud, "item" + slot.index(), x, 0.0F, width, 22.0F);
            }

            if (k1 != i - 1) {
                WatermarkModule.Slot slot2 = (WatermarkModule.Slot)list2.get(k1 + 1);
                float f16 = data.xs()[k1] + slot.w() + data.padR()[k1];
                float f18 = (f16 + data.xs()[k1 + 1] - data.padL()[k1 + 1]) / 2.0F;
                if (afloat3[k1] > 0.01F) {
                    float f7 = (afloat[k1] + slot.w() + afloat[k1 + 1]) / 2.0F;
                    float getAlpha = hud.getAlpha;
                    hud.getAlpha = getAlpha * afloat3[k1];
                    PieceStyle.separator(hud.penalizedPathLength, hud, separator, f7, y);
                    hud.getAlpha = getAlpha;
                }

                boolean flag = slot.logo() || slot2.logo();
                this.pieceLayout14.piece(hud, flag ? "sep:block" : "sep:row" + l, f18 - 4.0F, 0.0F, 8.0F, 22.0F);
                if (!flag) {
                    l++;
                }
            }
        }
    }

    @Override
    public Measure measure(HudContext context) {
        return new Measure(this.layoutItems(context, this.collectItems(context)).width(), 22.0F);
    }

    public static int builtInIcon(String itemKey) {
        return switch (itemKey) {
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

    private List<WatermarkModule.Data_dq> collectItems(HudContext hud) {
        long now = System.currentTimeMillis();
        if (now - this.lastTime16 < 250L && !this.list8.isEmpty() && this.haveItemsChanged() && this.text.equals(this.docked.get())) {
            return this.list8;
        } else {
            this.lastTime16 = now;
            MinecraftClient client = MinecraftClient.getInstance();
            int currentFps = client.getCurrentFps();
            int latency = 0;
            if (client.getNetworkHandler() != null && client.player != null) {
                PlayerListEntry playerListEntry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                if (playerListEntry != null) {
                    latency = Math.max(0, playerListEntry.getLatency());
                } else {
                    for (PlayerListEntry playerListEntry2 : client.getNetworkHandler().getPlayerList()) {
                        if (playerListEntry2.getProfile() != null
                            && (
                                playerListEntry2.getProfile().id().equals(client.player.getUuid())
                                    || playerListEntry2.getProfile().name().equalsIgnoreCase(client.player.getName().getString())
                            )) {
                            latency = Math.max(0, playerListEntry2.getLatency());
                            break;
                        }
                    }
                }
            }

            if (latency <= 0 && client.getCurrentServerEntry() != null && client.getCurrentServerEntry().ping > 0L) {
                latency = (int)client.getCurrentServerEntry().ping;
            }

            if (latency <= 0) {
                latency = client.isInSingleplayer() ? 1 : 24;
            }

            String text = "singleplayer";
            if (client.getCurrentServerEntry() != null) {
                ServerInfo currentServerEntry = client.getCurrentServerEntry();
                text = currentServerEntry.address != null && !currentServerEntry.address.isEmpty() ? currentServerEntry.address.toLowerCase() : currentServerEntry.name;
            }

            String text2 = client.getSession() != null && client.getSession().getUsername() != null
                ? NameProtect.apply(client.getSession().getUsername())
                : "famous";
            ArrayList list = new ArrayList();
            list.add(new WatermarkModule.Data_dq("fps", 57629, currentFps + " FPS", this.isItemShown(0)));
            list.add(new WatermarkModule.Data_dq("ping", 57774, latency + " ms", this.isItemShown(1)));
            list.add(new WatermarkModule.Data_dq("server", 57480, text, this.isItemShown(2)));
            list.add(new WatermarkModule.Data_dq("tps", 57791, "20 TPS", this.isItemShown(3)));
            list.add(new WatermarkModule.Data_dq("user", 57759, text2, this.isItemShown(4)));
            list.add(new WatermarkModule.Data_dq("clock", 57479, LocalTime.now().format(DATE_TIME_FORMATTER_2), this.isItemShown(5)));
            list.add(new WatermarkModule.Data_dq("cpu", 57400, SystemUsage.cpuPercent() + "%", this.isItemShown(6)));
            list.add(new WatermarkModule.Data_dq("ram", 57581, SystemUsage.usedMemoryMb() + " MB", this.isItemShown(7)));
            boolean flag = this.showGpu.isOn() || this.dockedElementFor(INDEX) != null;
            list.add(new WatermarkModule.Data_dq("gpu", 57780, flag ? SystemUsage.gpuPercent() + "%" : "0%", this.isItemShown(8)));

            for (HudElement dockedElement : this.dockedElements()) {
                Dockable dockedElement2 = (Dockable)dockedElement;
                HudBooleanSetting hudBooleanSetting = this.map8.get(dockedElement.id());
                list.add(
                    new WatermarkModule.Data_dq(
                        "dock:" + dockedElement.id(), dockedElement2.dockIcon(), dockedElement2.dockText(hud), hudBooleanSetting == null || hudBooleanSetting.isOn()
                    )
                );
            }

            this.list8 = list;
            this.text = this.docked.get();
            return list;
        }
    }

    private boolean haveItemsChanged() {
        for (int index = 0; index < BUILT_IN_KEYS.size(); index++) {
            if (this.list8.get(index).shown() != this.isItemShown(index)) {
                return false;
            }
        }

        for (int builtInKeyCount = BUILT_IN_KEYS.size(); builtInKeyCount < this.list8.size(); builtInKeyCount++) {
            HudBooleanSetting hudBooleanSetting = this.map8.get(this.list8.get(builtInKeyCount).key().substring(5));
            if (hudBooleanSetting != null && this.list8.get(builtInKeyCount).shown() != hudBooleanSetting.isOn()) {
                return false;
            }
        }

        return true;
    }

    private boolean isItemShown(int index) {
        return this.itemSetting(index).isOn() && this.dockedElementFor(index) == null;
    }

    private List<String> dockedIds() {
        ArrayList list = new ArrayList();

        for (String s : this.docked.get().split(",")) {
            if (!s.isBlank()) {
                list.add(s.trim());
            }
        }

        return list;
    }

    private List<HudElement> dockedElements() {
        List<String> dockedIds = this.dockedIds();
        ArrayList list = new ArrayList(dockedIds.size());
        ArrayList list2 = new ArrayList(dockedIds.size());

        for (String dockedId : dockedIds) {
            HudElement hudElement = elementById(dockedId);
            if (hudElement instanceof Dockable) {
                list.add(hudElement);
                list2.add(dockedId);
            }
        }

        if (list2.size() != dockedIds.size()) {
            this.docked.setter(String.join(",", list2));
        }

        return list;
    }

    private HudElement dockedElementFor(int index) {
        HudElement hudElement = elementById(ItemsHudModule.idFor(BUILT_IN_KEYS.get(index)));
        return hudElement != null && hudElement.isEnabled() ? hudElement : null;
    }

    private int[] visibleItemOrder(List<WatermarkModule.Data_dq> list) {
        this.pieceLayout14.items(list.size());
        boolean[] aboolean = new boolean[list.size()];

        for (int i = 0; i < aboolean.length; i++) {
            aboolean[i] = list.get(i).shown();
        }

        return PieceLayout.visible(this.pieceLayout14.order(list.size()), aboolean);
    }

    private void disableDockedElement(int index) {
        HudElement hudElement = this.dockedElementFor(index);
        if (hudElement != null && !this.itemSetting(index).isOn()) {
            hudElement.setState(false);
        }
    }

    public float chipWidth(HudContext hud, String itemKey) {
        WatermarkModule.Data_dq data = this.itemByKey(hud, itemKey);
        return data == null ? 22.0F : this.itemWidth(hud, data) + 16.0F;
    }

    private float itemWidth(HudContext hud, WatermarkModule.Data_dq data) {
        return 17.5F + PieceStyle.measureText(hud, data.text, 15.0F, true);
    }

    private HudBooleanSetting itemSetting(int index) {
        return switch (index) {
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

    private WatermarkModule.Data_dq itemByKey(HudContext hud, String itemKey) {
        for (WatermarkModule.Data_dq data : this.collectItems(hud)) {
            if (data.key.equals(itemKey)) {
                return data;
            }
        }

        return null;
    }

    private WatermarkModule.Data_dl layoutItems(HudContext hud, List<WatermarkModule.Data_dq> list) {
        int[] aint = this.visibleItemOrder(list);
        this.pieceLayout14.gaps(Math.max(1, aint.length - 1));
        ArrayList slots = new ArrayList(aint.length + 1);

        for (int index : aint) {
            slots.add(new WatermarkModule.Slot(list.get(index).key, index, this.itemWidth(hud, list.get(index))));
        }

        boolean iconRight = this.pieceLayout14.iconRight();
        WatermarkModule.Slot slot = new WatermarkModule.Slot("logo", -1, 20.0F);
        slots.add(iconRight ? slots.size() : 0, slot);
        int slotCount = slots.size();
        boolean[] joined = new boolean[Math.max(0, slotCount - 1)];
        int j = 0;

        for (int k = 0; k < joined.length; k++) {
            if (!((WatermarkModule.Slot)slots.get(k)).logo() && !((WatermarkModule.Slot)slots.get(k + 1)).logo()) {
                joined[k] = this.pieceLayout14.gapJoined(j++);
            } else {
                joined[k] = this.pieceLayout14.headerFused();
            }
        }

        float[] xs = new float[slotCount];
        float[] padL = new float[slotCount];
        float[] padR = new float[slotCount];
        float f = 1.0F;
        float width = 0.0F;

        for (int l = 0; l < slotCount; l++) {
            WatermarkModule.Slot slot2 = (WatermarkModule.Slot)slots.get(l);
            boolean flag = l == 0 || !joined[l - 1];
            boolean flag1 = l == slotCount - 1 || !joined[l];
            boolean flag2 = flag && flag1;
            float f2 = slot2.logo() ? (flag2 ? f : 4.0F) : (flag2 ? 8.0F : 9.0F);
            padL[l] = flag ? f2 : this.separatorWidth() / 2.0F;
            padR[l] = flag1 ? f2 : this.separatorWidth() / 2.0F;
            if (l > 0) {
                width += flag ? (!slot2.logo() && !((WatermarkModule.Slot)slots.get(l - 1)).logo() ? 6.0F : 4.0F) : 0.0F;
            }

            width += padL[l];
            xs[l] = width;
            width += slot2.w() + padR[l];
        }

        return new WatermarkModule.Data_dl(slots, joined, xs, padL, padR, width);
    }

    private void drawLogo(HudContext hud, float var2, float y, float var4, float var5) {
        MinecraftClient client = MinecraftClient.getInstance();
        float width = var4 * 0.84F;
        int i = Math.max(1, Math.round(width * this.scaleFactor() * (float)client.getWindow().getScaleFactor()));
        AbstractTexture texture = client.getTextureManager().getTexture(GuiIcons.hudLogo(i));
        int color = this.logoColor.isOn() ? PieceStyle.A() : -1;
        int color2 = Paint.gradient(color) ? Paint.gradientEnd() : color;
        TextureQuads.tinted(
            hud.penalizedPathLength,
            texture,
            0.0F,
            0.0F,
            1.0F,
            1.0F,
            var2 + (var4 - width) / 2.0F,
            y - width / 2.0F,
            width,
            width,
            Corners.round(var5 * 0.84F),
            hud.getAlpha,
            color,
            color2
        );
    }

    private void drawBackground(HudContext hud, float x, float width) {
        PieceStyle.drawHudGlass(hud, x, 0.0F, width, 22.0F, 8.0F);
        PieceStyle.rr(hud.penalizedPathLength, x, 0.0F, width, 22.0F, 8.0F, PieceStyle.tileFill());
    }

    public void drawChip(HudContext hud, String itemKey, float width) {
        WatermarkModule.Data_dq data = this.itemByKey(hud, itemKey);
        if (data != null) {
            this.drawBackground(hud, 0.0F, width);
            hud.icon(data.codepoint, 13.75F, 11.0F, 11.5F, PieceStyle.A());
            PieceStyle.txt(hud.penalizedPathLength, hud, data.text, 25.5F, 11.0F, 15.0F, PieceStyle.txtColor(), true, 0);
        }
    }

    private float separatorWidth() {
        return this.pieceLayout14.separator() == PieceLayout.Missing.NONE ? 7.0F : 15.0F;
    }

    private static HudElement elementById(String dockedId) {
        for (HudElement hudElement : HudLayout.elements()) {
            if (hudElement.id().equals(dockedId)) {
                return hudElement;
            }
        }

        return null;
    }

    public String itemText(HudContext hud, String itemKey) {
        WatermarkModule.Data_dq data = this.itemByKey(hud, itemKey);
        return data == null ? "" : data.text;
    }

    public HudBooleanSetting dockToggle(String text) {
        return this.dockedIds().contains(text) ? this.map8.get(text) : null;
    }

    public boolean canDock(HudElement watermark) {
        return watermark != this && watermark instanceof Dockable && this.isEnabled() && !this.dockedIds().contains(watermark.id());
    }

    public void dock(HudElement watermark) {
        watermark.setState(false);
        if (watermark instanceof ItemsHudModule itemsHudModule) {
            this.itemSetting(BUILT_IN_KEYS.indexOf(itemsHudModule.itemKey())).setter(Boolean.valueOf(true));
        } else {
            List dockedIds = this.dockedIds();
            dockedIds.add(watermark.id());
            this.docked.setter(String.join(",", dockedIds));
            HudBooleanSetting hudBooleanSetting = this.map8.get(watermark.id());
            if (hudBooleanSetting != null) {
                hudBooleanSetting.setter(Boolean.valueOf(true));
            }
        }
    }

    public HudElement undock(String text) {
        if (!text.startsWith("item")) {
            return null;
        } else {
            int i = Integer.parseInt(text.substring(4));
            if (i < BUILT_IN_KEYS.size()) {
                HudElement hudElement = elementById(ItemsHudModule.idFor(BUILT_IN_KEYS.get(i)));
                if (hudElement == null) {
                    return null;
                } else {
                    hudElement.setState(true);
                    return hudElement;
                }
            } else {
                List dockedIds = this.dockedIds();
                int j = i - BUILT_IN_KEYS.size();
                if (j >= dockedIds.size()) {
                    return null;
                } else {
                    HudElement hudElement = elementById((String)dockedIds.remove(j));
                    this.docked.setter(String.join(",", dockedIds));
                    if (hudElement != null) {
                        hudElement.setState(true);
                    }

                    return hudElement;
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

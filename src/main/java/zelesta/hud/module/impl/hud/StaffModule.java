package zelesta.hud.module.impl.hud;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.hud.PieceStyle;

@Environment(EnvType.CLIENT)
public final class StaffModule extends HudElement {
    private static final float FLOAT_VALUE_90 = 106.0F;
    private final PieceLayout pieceLayout12;
    private static final List<String> LIST_2 = List.of(
        "admin",
        "mod",
        "owner",
        "helper",
        "staff",
        "support",
        "dev",
        "head",
        "админ",
        "модер",
        "хелп",
        "владел",
        "основател",
        "куратор",
        "стаж",
        "разраб",
        "ютуб"
    );
    private List<StaffModule.Data_ep> list7 = List.of();
    private long lastTime13 = 0L;

    public StaffModule() {
        super("staff", false, HudAnchor.TOP_RIGHT, -8.0F, 8.0F);
        this.pieceLayout12 = this.pieces()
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
        return 57814;
    }

    @Override
    public void render(HudContext context, float innerWidth, float contentHeight) {
        List list = this.collectStaff(context);
        if (!list.isEmpty() || context != null && context.preview) {
            PieceStyle.panel(context.penalizedPathLength, context, 0.0F, 0.0F, "Staff", 57814, this.buildCells(list), this.orderedRowIds(list), 106.0F, this.pieceLayout12);
        }
    }

    @Override
    public Measure measure(HudContext context) {
        List list = this.collectStaff(context);
        return list.isEmpty() && (context == null || !context.preview)
            ? new Measure(0.0F, 0.0F)
            : PieceStyle.panel(null, context, 0.0F, 0.0F, "Staff", 57814, this.buildCells(list), this.orderedRowIds(list), 106.0F, this.pieceLayout12);
    }

    private List<StaffModule.Data_ep> sortByRowOrder(List<StaffModule.Data_ep> list) {
        ArrayList<String> list2 = new ArrayList<>(list.size());

        for (StaffModule.Data_ep data : list) {
            list2.add(data.name());
        }

        ArrayList list3 = new ArrayList(list.size());

        for (String s : this.pieceLayout12.rowOrder(list2)) {
            for (StaffModule.Data_ep data : list) {
                if (data.name().equals(s)) {
                    list3.add(data);
                    break;
                }
            }
        }

        return list3;
    }

    private List<StaffModule.Data_ep> collectStaff(HudContext context) {
        long now = System.currentTimeMillis();
        if (now - this.lastTime13 < 350L) {
            return this.list7;
        } else {
            this.lastTime13 = now;
            MinecraftClient client = MinecraftClient.getInstance();
            ArrayList list = new ArrayList();
            if (client.getNetworkHandler() != null) {
                for (PlayerListEntry playerListEntry : client.getNetworkHandler().getPlayerList()) {
                    String name = playerListEntry.getProfile().name();
                    if (name != null && !name.isEmpty()) {
                        boolean isStaffName = isStaffName(name);
                        if (!isStaffName && playerListEntry.getDisplayName() != null) {
                            isStaffName = isStaffName(playerListEntry.getDisplayName().getString());
                        }

                        Team scoreboardTeam = playerListEntry.getScoreboardTeam();
                        if (!isStaffName && scoreboardTeam != null) {
                            isStaffName = isStaffName(scoreboardTeam.getPrefix().getString()) || isStaffName(scoreboardTeam.getSuffix().getString());
                        }

                        if (isStaffName) {
                            Identifier skin = playerListEntry.getSkinTextures().body().texturePath();
                            list.add(new StaffModule.Data_ep(name, skin));
                        }
                    }
                }
            }

            if (list.isEmpty() && context != null && context.preview) {
                Identifier skin = client.player != null
                    ? client.player.getSkin().body().texturePath()
                    : DefaultSkinHelper.getTexture();
                list.add(new StaffModule.Data_ep("Admin", skin));
                list.add(new StaffModule.Data_ep("Moderator", DefaultSkinHelper.getTexture()));
            }

            this.list7 = list;
            return list;
        }
    }

    private List<String> orderedRowIds(List<StaffModule.Data_ep> list) {
        ArrayList<String> list2 = new ArrayList<>(list.size());

        for (StaffModule.Data_ep data : this.sortByRowOrder(list)) {
            list2.add(data.name());
        }

        return list2;
    }

    private static boolean isStaffName(String name) {
        String name2 = name.toLowerCase(Locale.ROOT);

        for (String s1 : LIST_2) {
            if (name2.contains(s1)) {
                return true;
            }
        }

        return false;
    }

    private List<List<PieceStyle.Cell>> buildCells(List<StaffModule.Data_ep> list) {
        ArrayList list2 = new ArrayList();
        int chipFill = PieceStyle.chipFill();
        int txtColor = PieceStyle.txtColor();

        for (StaffModule.Data_ep data : this.sortByRowOrder(list)) {
            PieceStyle.Cell cell = PieceStyle.iconCell(PieceStyle.Icon.playerSkin(data.skin()));
            PieceStyle.Cell cell2 = new PieceStyle.Cell();
            cell2.fill = chipFill;
            cell2.text = PieceStyle.clip(data.name(), 11);
            cell2.fontSize = 15.0F;
            cell2.fit = true;
            if (this.pieceLayout12.joinedLeft(1, 2)) {
                cell2.padL = 1.0F;
            }

            if (this.pieceLayout12.joinedRight(1, 2)) {
                cell2.padR = 1.0F;
            }

            cell2.color = txtColor;
            list2.add(List.of(cell, cell2));
        }

        return list2;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext context) {
        return context != null && context.preview || !this.collectStaff(context).isEmpty();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ep(String name, Identifier skin) {
    }
}

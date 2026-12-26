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
    private static final float FLOAT_VALUE = 106.0F;
    private final PieceLayout pieceLayout;
    private static final List<String> LIST = List.of(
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
    private List<StaffModule.Data_ep> list = List.of();
    private long longValue = 0L;

    public StaffModule() {
        super("staff", false, HudAnchor.TOP_RIGHT, -8.0F, 8.0F);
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
        return 57814;
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        List listx = this.priv_gaj(var1);
        if (!listx.isEmpty() || var1 != null && var1.preview) {
            PieceStyle.panel(var1.penalizedPathLength, var1, 0.0F, 0.0F, "Staff", 57814, this.priv_faj(listx), this.priv_waj(listx), 106.0F, this.pieceLayout);
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        List listx = this.priv_gaj(var1);
        return listx.isEmpty() && (var1 == null || !var1.preview)
            ? new Measure(0.0F, 0.0F)
            : PieceStyle.panel(null, var1, 0.0F, 0.0F, "Staff", 57814, this.priv_faj(listx), this.priv_waj(listx), 106.0F, this.pieceLayout);
    }

    private List<StaffModule.Data_ep> priv_paj(List<StaffModule.Data_ep> var1) {
        ArrayList<String> arraylist = new ArrayList<>(var1.size());

        for (StaffModule.Data_ep staffmodule$data_ep : var1) {
            arraylist.add(staffmodule$data_ep.name());
        }

        ArrayList arraylist1 = new ArrayList(var1.size());

        for (String s : this.pieceLayout.rowOrder(arraylist)) {
            for (StaffModule.Data_ep staffmodule$data_ep1 : var1) {
                if (staffmodule$data_ep1.name().equals(s)) {
                    arraylist1.add(staffmodule$data_ep1);
                    break;
                }
            }
        }

        return arraylist1;
    }

    private List<StaffModule.Data_ep> priv_gaj(HudContext var1) {
        long i = System.currentTimeMillis();
        if (i - this.longValue < 350L) {
            return this.list;
        } else {
            this.longValue = i;
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            ArrayList arraylist = new ArrayList();
            if (minecraftclient.getNetworkHandler() != null) {
                for (PlayerListEntry playerlistentry : minecraftclient.getNetworkHandler().getPlayerList()) {
                    String s = playerlistentry.getProfile().name();
                    if (s != null && !s.isEmpty()) {
                        boolean flag = priv_oaj(s);
                        if (!flag && playerlistentry.getDisplayName() != null) {
                            flag = priv_oaj(playerlistentry.getDisplayName().getString());
                        }

                        Team team = playerlistentry.getScoreboardTeam();
                        if (!flag && team != null) {
                            flag = priv_oaj(team.getPrefix().getString()) || priv_oaj(team.getSuffix().getString());
                        }

                        if (flag) {
                            Identifier identifier = playerlistentry.getSkinTextures().body().texturePath();
                            arraylist.add(new StaffModule.Data_ep(s, identifier));
                        }
                    }
                }
            }

            if (arraylist.isEmpty() && var1 != null && var1.preview) {
                Identifier identifier1 = minecraftclient.player != null
                    ? minecraftclient.player.getSkin().body().texturePath()
                    : DefaultSkinHelper.getTexture();
                arraylist.add(new StaffModule.Data_ep("Admin", identifier1));
                arraylist.add(new StaffModule.Data_ep("Moderator", DefaultSkinHelper.getTexture()));
            }

            this.list = arraylist;
            return arraylist;
        }
    }

    private List<String> priv_waj(List<StaffModule.Data_ep> var1) {
        ArrayList<String> arraylist = new ArrayList<>(var1.size());

        for (StaffModule.Data_ep staffmodule$data_ep : this.priv_paj(var1)) {
            arraylist.add(staffmodule$data_ep.name());
        }

        return arraylist;
    }

    private static boolean priv_oaj(String var0) {
        String s = var0.toLowerCase(Locale.ROOT);

        for (String s1 : LIST) {
            if (s.contains(s1)) {
                return true;
            }
        }

        return false;
    }

    private List<List<PieceStyle.Cell>> priv_faj(List<StaffModule.Data_ep> var1) {
        ArrayList arraylist = new ArrayList();
        int i = PieceStyle.chipFill();
        int j = PieceStyle.txtColor();

        for (StaffModule.Data_ep staffmodule$data_ep : this.priv_paj(var1)) {
            PieceStyle.Cell piecestyle$cell = PieceStyle.iconCell(PieceStyle.Icon.playerSkin(staffmodule$data_ep.skin()));
            PieceStyle.Cell piecestyle$cell1 = new PieceStyle.Cell();
            piecestyle$cell1.fill = i;
            piecestyle$cell1.text = PieceStyle.clip(staffmodule$data_ep.name(), 11);
            piecestyle$cell1.fontSize = 15.0F;
            piecestyle$cell1.fit = true;
            if (this.pieceLayout.joinedLeft(1, 2)) {
                piecestyle$cell1.padL = 1.0F;
            }

            if (this.pieceLayout.joinedRight(1, 2)) {
                piecestyle$cell1.padR = 1.0F;
            }

            piecestyle$cell1.color = j;
            arraylist.add(List.of(piecestyle$cell, piecestyle$cell1));
        }

        return arraylist;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext var1) {
        return var1 != null && var1.preview || !this.priv_gaj(var1).isEmpty();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ep(String name, Identifier skin) {
    }
}

package zelesta.hud.module.impl.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.hud.hud.Dockable;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.module.setting.HudBooleanSetting;

@Environment(EnvType.CLIENT)
public final class CoordinatesModule extends HudElement implements Dockable {
    private final HudBooleanSetting showIcon = this.add(new HudBooleanSetting("show_icon", true));
    private final PieceLayout pieceLayout;
    private int intValue = Integer.MIN_VALUE;
    private int intValue2 = Integer.MIN_VALUE;
    private int intValue3 = Integer.MIN_VALUE;
    private String text = "211, 62, 137";

    public CoordinatesModule() {
        super("coordinates", false, HudAnchor.TOP_LEFT, 8.0F, 54.0F);
        this.pieceLayout = this.pieces().icon(PieceLayout.IconSide.LEFT).build();
    }

    @Override
    public int icon() {
        return 57617;
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        float f = var1.animate("coords:side", this.pieceLayout.iconRight() ? 1.0F : 0.0F, 0.34, 0.9);
        PieceStyle.Cell piecestyle$cell = this.priv_ux(f);
        piecestyle$cell.w = var2;
        PieceStyle.el(var1.penalizedPathLength, var1, piecestyle$cell);
        if (this.showIcon.isOn()) {
            float f1 = 6.0F + (var2 - 12.0F - 12.0F) * f;
            PieceStyle.ico(var1.penalizedPathLength, var1, PieceStyle.Icon.lucide(57617, 12.0F, PieceStyle.A()), f1, var3 / 2.0F, 12.0F);
            this.pieceLayout.piece(var1, "icon", f1 - 3.0F, 0.0F, 18.0F, var3);
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        return PieceStyle.el(null, var1, this.priv_ux(0.0F));
    }

    @Override
    public int dockIcon() {
        return 57617;
    }

    @Override
    public String dockText(HudContext var1) {
        return this.priv_ix();
    }

    private String priv_ix() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        ClientPlayerEntity clientplayerentity = minecraftclient.player;
        if (clientplayerentity == null) {
            return "211, 62, 137";
        } else {
            int i = (int)Math.floor(clientplayerentity.getX());
            int j = (int)Math.floor(clientplayerentity.getY());
            int k = (int)Math.floor(clientplayerentity.getZ());
            if (i != this.intValue || j != this.intValue2 || k != this.intValue3) {
                this.intValue = i;
                this.intValue2 = j;
                this.intValue3 = k;
                this.text = i + ", " + j + ", " + k;
            }

            return this.text;
        }
    }

    private PieceStyle.Cell priv_ux(float var1) {
        float f = this.showIcon.isOn() ? 18.0F : 0.0F;
        PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
        piecestyle$cell.x = 0.0F;
        piecestyle$cell.y = 0.0F;
        piecestyle$cell.h = 20.0F;
        piecestyle$cell.r = 8.0F;
        piecestyle$cell.fill = -16777216;
        piecestyle$cell.text = this.priv_ix();
        piecestyle$cell.color = -1250062;
        piecestyle$cell.padL = 6.0F + f * (1.0F - var1);
        piecestyle$cell.padR = 6.0F + f * var1;
        piecestyle$cell.fontSize = 15.0F;
        return piecestyle$cell;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }
}

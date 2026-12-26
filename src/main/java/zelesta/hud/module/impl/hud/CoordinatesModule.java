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
    private final PieceLayout pieceLayout4;
    private int minValue = Integer.MIN_VALUE;
    private int minValue2 = Integer.MIN_VALUE;
    private int minValue3 = Integer.MIN_VALUE;
    private String text = "211, 62, 137";

    public CoordinatesModule() {
        super("coordinates", false, HudAnchor.TOP_LEFT, 8.0F, 54.0F);
        this.pieceLayout4 = this.pieces().icon(PieceLayout.IconSide.LEFT).build();
    }

    @Override
    public int icon() {
        return 57617;
    }

    @Override
    public void render(HudContext context, float innerWidth, float contentHeight) {
        float f = context.animate("coords:side", this.pieceLayout4.iconRight() ? 1.0F : 0.0F, 0.34, 0.9);
        PieceStyle.Cell cell = this.createCell(f);
        cell.w = innerWidth;
        PieceStyle.el(context.penalizedPathLength, context, cell);
        if (this.showIcon.isOn()) {
            float x = 6.0F + (innerWidth - 12.0F - 12.0F) * f;
            PieceStyle.ico(context.penalizedPathLength, context, PieceStyle.Icon.lucide(57617, 12.0F, PieceStyle.A()), x, contentHeight / 2.0F, 12.0F);
            this.pieceLayout4.piece(context, "icon", x - 3.0F, 0.0F, 18.0F, contentHeight);
        }
    }

    @Override
    public Measure measure(HudContext context) {
        return PieceStyle.el(null, context, this.createCell(0.0F));
    }

    @Override
    public int dockIcon() {
        return 57617;
    }

    @Override
    public String dockText(HudContext hud) {
        return this.coordinatesText();
    }

    private String coordinatesText() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return "211, 62, 137";
        } else {
            int x = (int)Math.floor(player.getX());
            int y = (int)Math.floor(player.getY());
            int z = (int)Math.floor(player.getZ());
            if (x != this.minValue || y != this.minValue2 || z != this.minValue3) {
                this.minValue = x;
                this.minValue2 = y;
                this.minValue3 = z;
                this.text = x + ", " + y + ", " + z;
            }

            return this.text;
        }
    }

    private PieceStyle.Cell createCell(float var1) {
        float f = this.showIcon.isOn() ? 18.0F : 0.0F;
        PieceStyle.Cell cell = new PieceStyle.Cell();
        cell.x = 0.0F;
        cell.y = 0.0F;
        cell.h = 20.0F;
        cell.r = 8.0F;
        cell.fill = -16777216;
        cell.text = this.coordinatesText();
        cell.color = -1250062;
        cell.padL = 6.0F + f * (1.0F - var1);
        cell.padR = 6.0F + f * var1;
        cell.fontSize = 15.0F;
        return cell;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }
}

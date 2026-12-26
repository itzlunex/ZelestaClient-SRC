package zelesta.hud.module.impl.hud;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.hud.PieceStyle;

@Environment(EnvType.CLIENT)
public final class SpeedModule extends HudElement {
    private static final float FLOAT_VALUE_89 = 106.0F;
    private static final int INT_VALUE_10 = 64;
    private final float[] floatValues2 = new float[64];
    private final float[] floatValues3 = new float[64];
    private int intValue5 = 0;
    private float floatValue13 = 0.0F;
    private float floatValue14 = 0.0F;
    private double doubleValue = 0.0;
    private double doubleValue2 = 0.0;
    private boolean flag7 = false;
    private final PieceLayout pieceLayout11;
    private final float[] floatValues4 = new float[10];
    private int intValue6 = 0;

    public SpeedModule() {
        super("speed", false, HudAnchor.TOP_RIGHT, -8.0F, 234.0F);
        this.pieceLayout11 = this.pieces().header(PieceLayout.HeaderSide.BOTTOM).icon(PieceLayout.IconSide.RIGHT).merge().mergeHeader().build();

        for (int i = 0; i < 64; i++) {
            this.floatValues2[i] = 0.1F;
        }
    }

    @Override
    public int icon() {
        return 57776;
    }

    @Override
    public void render(HudContext hud, float innerWidth, float contentHeight) {
        String text = String.format(Locale.ROOT, "%.1f BPS", this.floatValue14);
        boolean merged = this.pieceLayout11.merged();
        boolean headerMerged = this.pieceLayout11.headerMerged();
        boolean flag2 = !this.pieceLayout11.headerHidden();
        boolean flag3 = flag2 && !this.pieceLayout11.headerBottom();
        float f = hud.animate("speed:gap", this.cellGap(), 0.34, 0.9);
        float height = flag2 ? 20.0F + f + 34.0F : 20.0F;
        float y = hud.animate("speed:textY", flag3 ? 34.0F + f : 0.0F, 0.34, 0.9);
        float y2 = hud.animate("speed:graphY", flag3 ? 0.0F : 20.0F + f, 0.34, 0.9);
        if (merged) {
            PieceStyle.drawHudGlass(hud, 0.0F, 0.0F, 106.0F, height, 8.0F);
            PieceStyle.rr(hud.penalizedPathLength, 0.0F, 0.0F, 106.0F, height, 8.0F, PieceStyle.tileFill());
        } else if (headerMerged) {
            PieceStyle.drawHudGlass(hud, 0.0F, y, 106.0F, 20.0F, 8.0F);
            PieceStyle.rr(hud.penalizedPathLength, 0.0F, y, 106.0F, 20.0F, 8.0F, PieceStyle.tileFill());
        }

        boolean iconRight = this.pieceLayout11.iconRight();
        float f4 = hud.animate("speed:side", iconRight ? 1.0F : 0.0F, 0.34, 0.9);
        float f5 = hud.animate("speed:split", headerMerged ? 0.0F : 1.0F, 0.34, 0.9);
        float f6 = 4.0F * f5;
        float f7 = 22.0F;
        float w = f7 + (20.0F - f7) * f5;
        float w2 = 106.0F - w - f6;
        float x = (106.0F - w) * f4;
        float x2 = (w + f6) * (1.0F - f4);
        float clamped = Math.clamp(f4, 0.0F, 1.0F);
        float sin = (float)Math.sin(Math.PI * (double)clamped);
        float f14 = PieceStyle.measureText(hud, text, 15.0F, true);
        float f15 = w2 - 6.0F - f14;
        float getAlpha = hud.getAlpha;
        PieceStyle.Cell cell = new PieceStyle.Cell();
        cell.x = x2;
        cell.y = y;
        cell.w = w2;
        cell.h = 20.0F;
        cell.fill = headerMerged ? 0 : -16777216;
        cell.text = text;
        cell.fontSize = 15.0F;
        cell.bold = true;
        cell.color = -1250062;
        cell.align = 0;
        cell.padL = f15 + (6.0F - f15) * f4;
        cell.padR = 0.0F;
        PieceStyle.el(hud.penalizedPathLength, hud, cell);
        if (!headerMerged) {
            PieceStyle.Cell cell2 = new PieceStyle.Cell();
            cell2.x = x;
            cell2.y = y;
            cell2.w = w;
            cell2.h = 20.0F;
            cell2.fill = -16777216;
            cell2.fillAlpha = 1.0F - 0.55F * sin;
            PieceStyle.el(hud.penalizedPathLength, hud, cell2);
        }

        float x3 = x + w / 2.0F;
        hud.getAlpha = getAlpha * (1.0F - 0.85F * sin);
        hud.icon(57776, x3, y + 10.0F, 12.0F * (1.0F - 0.45F * sin), PieceStyle.A());
        hud.getAlpha = getAlpha;
        this.pieceLayout11.piece(hud, "icon", x, y, w, 20.0F);
        this.pieceLayout11.piece(hud, "body", x2, y, w2, 20.0F);
        float f17 = iconRight ? x2 + w2 : x + w;
        this.pieceLayout11.piece(hud, "sep:header", f17 + f6 / 2.0F - 4.0F, y, 8.0F, 20.0F);
        if (flag2) {
            float tickProgress = MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false);

            for (int i = 0; i < 64; i++) {
                this.floatValues3[i] = this.floatValues2[(this.intValue5 + i) % 64];
            }

            for (int k = 0; k < 4; k++) {
                float f19 = this.floatValues3[0];
                float f20 = this.floatValues3[0];

                for (int j = 0; j < 64; j++) {
                    float f21 = this.floatValues3[j];
                    float f22 = this.floatValues3[Math.min(j + 1, 63)];
                    float f23 = this.floatValues3[Math.min(j + 2, 63)];
                    this.floatValues3[j] = (f19 + 4.0F * f20 + 6.0F * f21 + 4.0F * f22 + f23) / 16.0F;
                    f19 = f20;
                    f20 = f21;
                }
            }

            if (!merged) {
                PieceStyle.drawHudGlass(hud, 0.0F, y2, 106.0F, 34.0F, 8.0F);
                PieceStyle.rr(hud.penalizedPathLength, 0.0F, y2, 106.0F, 34.0F, 8.0F, PieceStyle.tileFill());
            }

            PieceStyle.graph(hud.penalizedPathLength, 0.0F, y2, 106.0F, 34.0F, merged ? 0.0F : y2, merged ? height : 34.0F, this.floatValues3, tickProgress);
            this.pieceLayout11.piece(hud, "header", 0.0F, y2, 106.0F, 34.0F);
            float f25 = flag3 ? y2 + 34.0F : y + 20.0F;
            this.pieceLayout11.piece(hud, "sep:graph", 26.5F, f25 + f / 2.0F - 4.0F, 53.0F, 8.0F);
        }
    }

    @Override
    public Measure measure(HudContext context) {
        return new Measure(106.0F, this.pieceLayout11.headerHidden() ? 20.0F : 20.0F + this.cellGap() + 34.0F);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) {
            this.flag7 = false;
        } else {
            if (!this.flag7) {
                this.doubleValue = player.getX();
                this.doubleValue2 = player.getZ();
                this.flag7 = true;
            }

            double d0 = Math.hypot(player.getX() - this.doubleValue, player.getZ() - this.doubleValue2) * 20.0;
            this.doubleValue = player.getX();
            this.doubleValue2 = player.getZ();
            this.floatValues4[this.intValue6++ % this.floatValues4.length] = d0 < 150.0 ? (float)d0 : 0.0F;
            float f = 0.0F;

            for (float f1 : this.floatValues4) {
                f += f1;
            }

            this.floatValue13 = f / (float)this.floatValues4.length;
            this.floatValue14 = this.floatValue13;
            this.floatValues2[this.intValue5 % 64] = Math.max(0.05F, this.floatValue14);
            this.intValue5++;
        }
    }

    private float cellGap() {
        return this.pieceLayout11.merged() ? 0.0F : 4.0F;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }
}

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
    private static final float FLOAT_VALUE = 106.0F;
    private static final int INT_VALUE = 64;
    private final float[] floatValues = new float[64];
    private final float[] floatValues2 = new float[64];
    private int intValue = 0;
    private float floatValue = 0.0F;
    private float floatValue2 = 0.0F;
    private double doubleValue = 0.0;
    private double doubleValue2 = 0.0;
    private boolean flag = false;
    private final PieceLayout pieceLayout;
    private final float[] floatValues3 = new float[10];
    private int intValue2 = 0;

    public SpeedModule() {
        super("speed", false, HudAnchor.TOP_RIGHT, -8.0F, 234.0F);
        this.pieceLayout = this.pieces().header(PieceLayout.HeaderSide.BOTTOM).icon(PieceLayout.IconSide.RIGHT).merge().mergeHeader().build();

        for (int i = 0; i < 64; i++) {
            this.floatValues[i] = 0.1F;
        }
    }

    @Override
    public int icon() {
        return 57776;
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        String s = String.format(Locale.ROOT, "%.1f BPS", this.floatValue2);
        boolean flagx = this.pieceLayout.merged();
        boolean flag1 = this.pieceLayout.headerMerged();
        boolean flag2 = !this.pieceLayout.headerHidden();
        boolean flag3 = flag2 && !this.pieceLayout.headerBottom();
        float f = var1.animate("speed:gap", this.priv_raj(), 0.34, 0.9);
        float f1 = flag2 ? 20.0F + f + 34.0F : 20.0F;
        float f2 = var1.animate("speed:textY", flag3 ? 34.0F + f : 0.0F, 0.34, 0.9);
        float f3 = var1.animate("speed:graphY", flag3 ? 0.0F : 20.0F + f, 0.34, 0.9);
        if (flagx) {
            PieceStyle.drawHudGlass(var1, 0.0F, 0.0F, 106.0F, f1, 8.0F);
            PieceStyle.rr(var1.penalizedPathLength, 0.0F, 0.0F, 106.0F, f1, 8.0F, PieceStyle.tileFill());
        } else if (flag1) {
            PieceStyle.drawHudGlass(var1, 0.0F, f2, 106.0F, 20.0F, 8.0F);
            PieceStyle.rr(var1.penalizedPathLength, 0.0F, f2, 106.0F, 20.0F, 8.0F, PieceStyle.tileFill());
        }

        boolean flag4 = this.pieceLayout.iconRight();
        float f4 = var1.animate("speed:side", flag4 ? 1.0F : 0.0F, 0.34, 0.9);
        float f5 = var1.animate("speed:split", flag1 ? 0.0F : 1.0F, 0.34, 0.9);
        float f6 = 4.0F * f5;
        float f7 = 22.0F;
        float f8 = f7 + (20.0F - f7) * f5;
        float f9 = 106.0F - f8 - f6;
        float f10 = (106.0F - f8) * f4;
        float f11 = (f8 + f6) * (1.0F - f4);
        float f12 = Math.clamp(f4, 0.0F, 1.0F);
        float f13 = (float)Math.sin(Math.PI * (double)f12);
        float f14 = PieceStyle.measureText(var1, s, 15.0F, true);
        float f15 = f9 - 6.0F - f14;
        float f16 = var1.getAlpha;
        PieceStyle.Cell piecestyle$cell = new PieceStyle.Cell();
        piecestyle$cell.x = f11;
        piecestyle$cell.y = f2;
        piecestyle$cell.w = f9;
        piecestyle$cell.h = 20.0F;
        piecestyle$cell.fill = flag1 ? 0 : -16777216;
        piecestyle$cell.text = s;
        piecestyle$cell.fontSize = 15.0F;
        piecestyle$cell.bold = true;
        piecestyle$cell.color = -1250062;
        piecestyle$cell.align = 0;
        piecestyle$cell.padL = f15 + (6.0F - f15) * f4;
        piecestyle$cell.padR = 0.0F;
        PieceStyle.el(var1.penalizedPathLength, var1, piecestyle$cell);
        if (!flag1) {
            PieceStyle.Cell piecestyle$cell1 = new PieceStyle.Cell();
            piecestyle$cell1.x = f10;
            piecestyle$cell1.y = f2;
            piecestyle$cell1.w = f8;
            piecestyle$cell1.h = 20.0F;
            piecestyle$cell1.fill = -16777216;
            piecestyle$cell1.fillAlpha = 1.0F - 0.55F * f13;
            PieceStyle.el(var1.penalizedPathLength, var1, piecestyle$cell1);
        }

        float f24 = f10 + f8 / 2.0F;
        var1.getAlpha = f16 * (1.0F - 0.85F * f13);
        var1.icon(57776, f24, f2 + 10.0F, 12.0F * (1.0F - 0.45F * f13), PieceStyle.A());
        var1.getAlpha = f16;
        this.pieceLayout.piece(var1, "icon", f10, f2, f8, 20.0F);
        this.pieceLayout.piece(var1, "body", f11, f2, f9, 20.0F);
        float f17 = flag4 ? f11 + f9 : f10 + f8;
        this.pieceLayout.piece(var1, "sep:header", f17 + f6 / 2.0F - 4.0F, f2, 8.0F, 20.0F);
        if (flag2) {
            float f18 = MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false);

            for (int i = 0; i < 64; i++) {
                this.floatValues2[i] = this.floatValues[(this.intValue + i) % 64];
            }

            for (int k = 0; k < 4; k++) {
                float f19 = this.floatValues2[0];
                float f20 = this.floatValues2[0];

                for (int j = 0; j < 64; j++) {
                    float f21 = this.floatValues2[j];
                    float f22 = this.floatValues2[Math.min(j + 1, 63)];
                    float f23 = this.floatValues2[Math.min(j + 2, 63)];
                    this.floatValues2[j] = (f19 + 4.0F * f20 + 6.0F * f21 + 4.0F * f22 + f23) / 16.0F;
                    f19 = f20;
                    f20 = f21;
                }
            }

            if (!flagx) {
                PieceStyle.drawHudGlass(var1, 0.0F, f3, 106.0F, 34.0F, 8.0F);
                PieceStyle.rr(var1.penalizedPathLength, 0.0F, f3, 106.0F, 34.0F, 8.0F, PieceStyle.tileFill());
            }

            PieceStyle.graph(var1.penalizedPathLength, 0.0F, f3, 106.0F, 34.0F, flagx ? 0.0F : f3, flagx ? f1 : 34.0F, this.floatValues2, f18);
            this.pieceLayout.piece(var1, "header", 0.0F, f3, 106.0F, 34.0F);
            float f25 = flag3 ? f3 + 34.0F : f2 + 20.0F;
            this.pieceLayout.piece(var1, "sep:graph", 26.5F, f25 + f / 2.0F - 4.0F, 53.0F, 8.0F);
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        return new Measure(106.0F, this.pieceLayout.headerHidden() ? 20.0F : 20.0F + this.priv_raj() + 34.0F);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity clientplayerentity = MinecraftClient.getInstance().player;
        if (clientplayerentity == null) {
            this.flag = false;
        } else {
            if (!this.flag) {
                this.doubleValue = clientplayerentity.getX();
                this.doubleValue2 = clientplayerentity.getZ();
                this.flag = true;
            }

            double d0 = Math.hypot(clientplayerentity.getX() - this.doubleValue, clientplayerentity.getZ() - this.doubleValue2) * 20.0;
            this.doubleValue = clientplayerentity.getX();
            this.doubleValue2 = clientplayerentity.getZ();
            this.floatValues3[this.intValue2++ % this.floatValues3.length] = d0 < 150.0 ? (float)d0 : 0.0F;
            float f = 0.0F;

            for (float f1 : this.floatValues3) {
                f += f1;
            }

            this.floatValue = f / (float)this.floatValues3.length;
            this.floatValue2 = this.floatValue;
            this.floatValues[this.intValue % 64] = Math.max(0.05F, this.floatValue2);
            this.intValue++;
        }
    }

    private float priv_raj() {
        return this.pieceLayout.merged() ? 0.0F : 4.0F;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }
}

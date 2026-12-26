package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.gui.ScreenRect;
import org.joml.Matrix3x2f;
import zelesta.mixins.DrawContextAccessor;

@Environment(EnvType.CLIENT)
public record Unnamed_Dm(Matrix3x2f pose, float x0, float y0, float x1, float y1, int getColor, ScreenRect scissorArea, ScreenRect bounds)
    implements SimpleGuiElementRenderState {
    public static void add(DrawContext var0, float var1, float var2, float var3, float var4, int var5) {
        Matrix3x2f matrix3x2f = new Matrix3x2f(var0.getMatrices());
        ScreenRect screenrect = ((DrawContextAccessor)var0).night$scissorStack().peekLast();
        int i = (int)Math.floor((double)var1);
        int j = (int)Math.floor((double)var2);
        ScreenRect screenrect1 = new ScreenRect(i, j, Math.max(1, (int)Math.ceil((double)var3) - i), Math.max(1, (int)Math.ceil((double)var4) - j))
            .transform(matrix3x2f);
        ScreenRect screenrect2 = screenrect != null ? screenrect.intersection(screenrect1) : screenrect1;
        if (screenrect2 != null) {
            var0.state.addSimpleElement(new Unnamed_Dm(matrix3x2f, var1, var2, var3, var4, var5, screenrect, screenrect2));
        }
    }

    public void setupVertices(VertexConsumer var1) {
        var1.vertex(this.pose, this.x0, this.y0).color(this.getColor);
        var1.vertex(this.pose, this.x0, this.y1).color(this.getColor);
        var1.vertex(this.pose, this.x1, this.y1).color(this.getColor);
        var1.vertex(this.pose, this.x1, this.y0).color(this.getColor);
    }

    public RenderPipeline pipeline() {
        return RenderPipelines.GUI;
    }

    public TextureSetup textureSetup() {
        return TextureSetup.empty();
    }

    public ScreenRect scissorArea() {
        return this.scissorArea;
    }

    public ScreenRect bounds() {
        return this.bounds;
    }
}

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
    public static void add(DrawContext penalizedPathLength, float x0, float y0, float x1, float y1, int getColor) {
        Matrix3x2f pose = new Matrix3x2f(penalizedPathLength.getMatrices());
        ScreenRect scissorArea = ((DrawContextAccessor)penalizedPathLength).night$scissorStack().peekLast();
        int x2 = (int)Math.floor((double)x0);
        int y2 = (int)Math.floor((double)y0);
        ScreenRect screenRect = new ScreenRect(x2, y2, Math.max(1, (int)Math.ceil((double)x1) - x2), Math.max(1, (int)Math.ceil((double)y1) - y2))
            .transform(pose);
        ScreenRect bounds = scissorArea != null ? scissorArea.intersection(screenRect) : screenRect;
        if (bounds != null) {
            penalizedPathLength.state.addSimpleElement(new Unnamed_Dm(pose, x0, y0, x1, y1, getColor, scissorArea, bounds));
        }
    }

    public void setupVertices(VertexConsumer consumer) {
        consumer.vertex(this.pose, this.x0, this.y0).color(this.getColor);
        consumer.vertex(this.pose, this.x0, this.y1).color(this.getColor);
        consumer.vertex(this.pose, this.x1, this.y1).color(this.getColor);
        consumer.vertex(this.pose, this.x1, this.y0).color(this.getColor);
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

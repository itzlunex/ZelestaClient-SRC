package zelesta.topka.features.cosmetic;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public final class CapeCosmetic implements CosmeticItem {
    private static final String CAPE_STARFIELD = "cape_starfield";
    private static final String CAPE_HOLY = "cape_holy";
    private static final Identifier WHITE_CONCRETE = Identifier.ofVanilla("textures/block/white_concrete.png");
    public static final List<CapeCosmetic> ALL = List.of(
        new CapeCosmetic("black_smile", "Black Smile", TextureStrip.STATIC, null),
        new CapeCosmetic("sunset", "Sunset", TextureStrip.STATIC, null),
        new CapeCosmetic("nebula", "Nebula", TextureStrip.STATIC, null),
        new CapeCosmetic("phantom", "Phantom", TextureStrip.STATIC, null),
        new CapeCosmetic("cosmos", "Cosmos", TextureStrip.STATIC, "cape_starfield"),
        new CapeCosmetic("holy", "Holy", TextureStrip.STATIC, "cape_holy"),
        new CapeCosmetic("dancing_cat", "Dancing Cat", new TextureStrip(19, 100L), null)
    );
    private final String key;
    private final String displayName;
    public final Identifier texture;
    public final TextureStrip strip;
    public final String shader;
    public final RenderLayer shaderLayer;

    @Override
    public CosmeticSlot slot() {
        return CosmeticSlot.CAPES;
    }

    private CapeCosmetic(String text, String displayName, TextureStrip strip, String shader) {
        this.key = text;
        this.displayName = displayName;
        this.texture = CosmeticResources.id("textures/cosmetic/capes/" + text + ".png");
        this.strip = strip;
        this.shader = shader;
        this.shaderLayer = shader == null ? null : createShaderLayer(shader);
    }

    @Override
    public String key() {
        return this.key;
    }

    public RenderLayer layer() {
        return this.shaderLayer != null ? this.shaderLayer : RenderLayers.entityTranslucent(this.texture);
    }

    @Override
    public String displayName() {
        return this.displayName;
    }

    public RenderLayer outlineLayer() {
        return RenderLayers.entityTranslucent(this.shaderLayer != null ? WHITE_CONCRETE : this.texture);
    }

    private static RenderLayer createShaderLayer(String shader) {
        RenderPipeline renderPipeline = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET, RenderPipelines.GLOBALS_SNIPPET})
                .withLocation(CosmeticResources.id("pipeline/" + shader))
                .withVertexShader(CosmeticResources.id("core/cape_shader"))
                .withFragmentShader(CosmeticResources.id("core/" + shader))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                .withBlend(BlendFunction.TRANSLUCENT)
                .withCull(false)
                .build()
        );
        return RenderLayer.of("zelesta_" + shader, RenderSetup.builder(renderPipeline).translucent().build());
    }
}

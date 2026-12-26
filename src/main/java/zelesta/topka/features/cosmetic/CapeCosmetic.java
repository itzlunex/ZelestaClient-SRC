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
    private static final Identifier IDENTIFIER = Identifier.ofVanilla("textures/block/white_concrete.png");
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

    private CapeCosmetic(String var1, String var2, TextureStrip var3, String var4) {
        this.key = var1;
        this.displayName = var2;
        this.texture = CosmeticResources.id("textures/cosmetic/capes/" + var1 + ".png");
        this.strip = var3;
        this.shader = var4;
        this.shaderLayer = var4 == null ? null : priv_obl(var4);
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
        return RenderLayers.entityTranslucent(this.shaderLayer != null ? IDENTIFIER : this.texture);
    }

    private static RenderLayer priv_obl(String var0) {
        RenderPipeline renderpipeline = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET, RenderPipelines.GLOBALS_SNIPPET})
                .withLocation(CosmeticResources.id("pipeline/" + var0))
                .withVertexShader(CosmeticResources.id("core/cape_shader"))
                .withFragmentShader(CosmeticResources.id("core/" + var0))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                .withBlend(BlendFunction.TRANSLUCENT)
                .withCull(false)
                .build()
        );
        return RenderLayer.of("zelesta_" + var0, RenderSetup.builder(renderpipeline).translucent().build());
    }
}

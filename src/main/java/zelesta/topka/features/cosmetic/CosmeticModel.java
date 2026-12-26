package zelesta.topka.features.cosmetic;

import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import zelesta.topka.features.cosmetic.geo.GeoAnimation;
import zelesta.topka.features.cosmetic.geo.GeoModel;
import zelesta.topka.features.cosmetic.geo.GeoParser;

@Environment(EnvType.CLIENT)
public final class CosmeticModel {
    public final Identifier texture;
    public final TextureStrip strip;
    public final float scale;
    public final float offsetX;
    public final float offsetY;
    public final float offsetZ;
    public final float rotationY;
    private final String text;
    private final Supplier<String> supplier;
    private final BiConsumer<GeoModel, AbstractClientPlayerEntity> procedural;
    private GeoModel geoModel;
    private GeoAnimation geoAnimation;
    private boolean flag;
    private long lastTime = -1L;

    public CosmeticModel(
        String text,
        Supplier<String> supplier,
        BiConsumer<GeoModel, AbstractClientPlayerEntity> procedural,
        Identifier texture,
        TextureStrip textureStrip,
        float scale,
        float offsetX,
        float offsetY,
        float offsetZ,
        float rotationY
    ) {
        this.text = text;
        this.supplier = supplier;
        this.procedural = procedural;
        this.texture = texture;
        this.strip = textureStrip == null ? TextureStrip.STATIC : textureStrip;
        this.scale = scale;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
        this.rotationY = rotationY;
    }

    public GeoModel model() {
        if (this.geoModel == null && !this.flag) {
            try {
                this.geoModel = GeoParser.parse(CosmeticResources.read(this.text));
                this.geoAnimation = this.supplier == null ? null : GeoAnimation.parse(this.supplier.get());
            } catch (RuntimeException runtimeException) {
                this.flag = true;
                CosmeticResources.LOGGER.warn("Failed to load cosmetic model {}", this.text, runtimeException);
            }
        }

        return this.geoModel;
    }

    public GeoModel pose(AbstractClientPlayerEntity player) {
        GeoModel model = this.model();
        if (model == null) {
            return null;
        } else {
            if (this.procedural != null) {
                this.procedural.accept(model, player);
            } else if (this.geoAnimation != null) {
                if (this.lastTime < 0L) {
                    this.lastTime = System.currentTimeMillis();
                }

                this.geoAnimation.apply(model, (float)(System.currentTimeMillis() - this.lastTime) / 1000.0F);
            }

            return model;
        }
    }
}

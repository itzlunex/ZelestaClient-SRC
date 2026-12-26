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
    private final BiConsumer<GeoModel, AbstractClientPlayerEntity> biConsumer;
    private GeoModel geoModel;
    private GeoAnimation geoAnimation;
    private boolean flag;
    private long longValue = -1L;

    public CosmeticModel(
        String var1,
        Supplier<String> var2,
        BiConsumer<GeoModel, AbstractClientPlayerEntity> var3,
        Identifier var4,
        TextureStrip var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10
    ) {
        this.text = var1;
        this.supplier = var2;
        this.biConsumer = var3;
        this.texture = var4;
        this.strip = var5 == null ? TextureStrip.STATIC : var5;
        this.scale = var6;
        this.offsetX = var7;
        this.offsetY = var8;
        this.offsetZ = var9;
        this.rotationY = var10;
    }

    public GeoModel model() {
        if (this.geoModel == null && !this.flag) {
            try {
                this.geoModel = GeoParser.parse(CosmeticResources.read(this.text));
                this.geoAnimation = this.supplier == null ? null : GeoAnimation.parse(this.supplier.get());
            } catch (RuntimeException var2) {
                this.flag = true;
                CosmeticResources.LOGGER.warn("Failed to load cosmetic model {}", this.text, var2);
            }
        }

        return this.geoModel;
    }

    public GeoModel pose(AbstractClientPlayerEntity var1) {
        GeoModel geomodel = this.model();
        if (geomodel == null) {
            return null;
        } else {
            if (this.biConsumer != null) {
                this.biConsumer.accept(geomodel, var1);
            } else if (this.geoAnimation != null) {
                if (this.longValue < 0L) {
                    this.longValue = System.currentTimeMillis();
                }

                this.geoAnimation.apply(geomodel, (float)(System.currentTimeMillis() - this.longValue) / 1000.0F);
            }

            return geomodel;
        }
    }
}

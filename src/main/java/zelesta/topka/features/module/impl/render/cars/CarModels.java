package zelesta.topka.features.module.impl.render.cars;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class CarModels {
    public static final Logger LOGGER = LoggerFactory.getLogger("zelesta/cars");

    private CarModels() {
    }

    public static Identifier id(String var0) {
        return Identifier.of("client", var0);
    }
}

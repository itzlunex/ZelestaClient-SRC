package zelesta.topka.features.module.api;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.engine.Client;

@Environment(EnvType.CLIENT)
public final class Modules {
    private static final ConcurrentMap<Class<? extends Module>, Module> CONCURRENT_MAP = new ConcurrentHashMap<>();

    private Modules() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static <T extends Module> T get(String var0) {
        return Client.get().moduleManager().get(var0);
    }

    public static <T extends Module> T get(Class<T> var0) {
        Module module = CONCURRENT_MAP.get(var0);
        if (module == null) {
            module = CONCURRENT_MAP.computeIfAbsent(var0, var0x -> Client.get().moduleManager().get((Class<? extends Module>)var0x));
        }

        return var0.cast(module);
    }
}

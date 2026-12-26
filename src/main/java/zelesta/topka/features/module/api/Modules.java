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

    public static <T extends Module> T get(String text) {
        return Client.get().moduleManager().get(text);
    }

    public static <T extends Module> T get(Class<T> type) {
        Module ifAbsent = CONCURRENT_MAP.get(type);
        if (ifAbsent == null) {
            ifAbsent = CONCURRENT_MAP.computeIfAbsent(type, type2 -> Client.get().moduleManager().get((Class<? extends Module>)type2));
        }

        return type.cast(ifAbsent);
    }
}

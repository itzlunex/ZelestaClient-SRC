package zelesta.topka.other.event;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IEventBus {
    void registerLambdaFactory(String var1, LambdaListener.Factory var2);

    boolean isListening(Class<?> var1);

    <T> T post(T var1);

    <T extends Cancellable> T post(T var1);

    void subscribe(Object var1);

    void subscribe(Class<?> var1);

    void subscribe(IListener var1);

    void unsubscribe(Object var1);

    void unsubscribe(Class<?> var1);

    void unsubscribe(IListener var1);
}

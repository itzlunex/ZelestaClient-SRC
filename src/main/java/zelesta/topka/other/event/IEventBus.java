package zelesta.topka.other.event;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IEventBus {
    void registerLambdaFactory(String text, LambdaListener.Factory factory);

    boolean isListening(Class<?> type);

    <T> T post(T var1);

    <T extends Cancellable> T post(T var1);

    void subscribe(Object object);

    void subscribe(Class<?> type);

    void subscribe(IListener iListener);

    void unsubscribe(Object object);

    void unsubscribe(Class<?> type);

    void unsubscribe(IListener iListener);
}

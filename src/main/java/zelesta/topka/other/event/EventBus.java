package zelesta.topka.other.event;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.manager.Event;

@Environment(EnvType.CLIENT)
public class EventBus implements IEventBus {
    private final Map<Object, List<IListener>> map;
    private final Map<Class<?>, List<IListener>> map2;
    private final Map<Class<?>, List<IListener>> map3;
    private final Supplier<List<IListener>> supplier;
    private final List<EventBus.Data_qb> list = new CopyOnWriteArrayList<>();

    public EventBus(Map<Object, List<IListener>> var1, Map<Class<?>, List<IListener>> var2, Map<Class<?>, List<IListener>> var3, Supplier<List<IListener>> var4) {
        this.map = var1;
        this.map2 = var2;
        this.map3 = var3;
        this.supplier = var4;
    }

    public static EventBus threadSafe() {
        return new EventBus(
            Collections.synchronizedMap(new IdentityHashMap<>()), new ConcurrentHashMap<>(), new ConcurrentHashMap<>(), CopyOnWriteArrayList::new
        );
    }

    public static EventBus threadUnsafe() {
        return new EventBus(new IdentityHashMap<>(), new IdentityHashMap<>(), new IdentityHashMap<>(), CopyOnWriteArrayList::new);
    }

    @Override
    public void registerLambdaFactory(String var1, LambdaListener.Factory var2) {
        this.list.add(new EventBus.Data_qb(var1, var2));
    }

    @Override
    public boolean isListening(Class<?> var1) {
        if (var1 == null) {
            return false;
        } else {
            List listx = this.map3.get(var1);
            return listx != null && !listx.isEmpty();
        }
    }

    public boolean isSubscribed(IListener var1) {
        List listx = this.map3.get(var1.getTarget());
        return listx != null && ListenerList.contains(listx, var1);
    }

    public boolean isSubscribed(Object var1) {
        return this.map.containsKey(var1);
    }

    public boolean isSubscribed(Class<?> var1) {
        return this.areAllSubscribed(var1);
    }

    public boolean areAnySubscribed(Class<?> var1) {
        if (var1 == null) {
            return false;
        } else {
            List<IListener> listx = this.map2.get(var1);
            if (listx != null && !listx.isEmpty()) {
                for (IListener ilistener : listx) {
                    if (this.isSubscribed(ilistener)) {
                        return true;
                    }
                }

                return false;
            } else {
                return false;
            }
        }
    }

    public boolean areAllSubscribed(Class<?> var1) {
        if (var1 == null) {
            return false;
        } else {
            List<IListener> listx = this.map2.get(var1);
            if (listx != null && !listx.isEmpty()) {
                for (IListener ilistener : listx) {
                    if (!this.isSubscribed(ilistener)) {
                        return false;
                    }
                }

                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    public <T> T post(T var1) {
        List<IListener> listx = this.map3.get(var1.getClass());
        if (listx != null) {
            for (IListener ilistener : listx) {
                try {
                    ilistener.call(var1);
                } catch (Exception var10) {
                    var10.printStackTrace();
                } finally {
                    if (var1 instanceof Event event) {
                        event.afterListener();
                    }
                }
            }
        }

        return var1;
    }

    @Override
    public <T extends Cancellable> T post(T var1) {
        List<IListener> listx = this.map3.get(var1.getClass());
        if (listx != null) {
            var1.setCancelled(false);

            for (IListener ilistener : listx) {
                try {
                    ilistener.call(var1);
                } catch (Exception var10) {
                    var10.printStackTrace();
                } finally {
                    if (var1 instanceof Event event) {
                        event.afterListener();
                    }
                }

                if (var1.isCancelled()) {
                    break;
                }
            }
        }

        return var1;
    }

    @Override
    public void subscribe(Object var1) {
        if (!this.map.containsKey(var1)) {
            this.priv_eoh(this.priv_ooh(var1), false);
        }
    }

    @Override
    public void subscribe(Class<?> var1) {
        List listx = this.priv_voh(var1);
        this.priv_eoh(listx, true);
    }

    @Override
    public void subscribe(IListener var1) {
        this.priv_ioh(var1, true);
    }

    private void priv_eoh(List<IListener> var1, boolean var2) {
        for (IListener ilistener : var1) {
            this.priv_ioh(ilistener, var2);
        }
    }

    private void priv_ioh(IListener var1, boolean var2) {
        List listx = this.map3.computeIfAbsent(var1.getTarget(), var1x -> this.supplier.get());
        if (!var2 || !ListenerList.contains(listx, var1)) {
            ListenerList.insert(listx, var1);
        }
    }

    @Override
    public void unsubscribe(Object var1) {
        List listx = this.map.get(var1);
        if (listx != null) {
            this.priv_uoh(listx);
            this.map.remove(var1);
        }
    }

    @Override
    public void unsubscribe(Class<?> var1) {
        List listx = this.map2.get(var1);
        if (listx != null) {
            this.priv_uoh(listx);
        }
    }

    @Override
    public void unsubscribe(IListener var1) {
        List listx = this.map3.get(var1.getTarget());
        if (listx != null) {
            ListenerList.remove(listx, var1);
        }
    }

    private void priv_uoh(List<IListener> var1) {
        for (IListener ilistener : var1) {
            this.unsubscribe(ilistener);
        }
    }

    private List<IListener> priv_voh(Class<?> var1) {
        return this.map2.computeIfAbsent(var1, var1x -> this.priv_goh((Class<?>)var1x, null, true));
    }

    private List<IListener> priv_ooh(Object var1) {
        return this.map.computeIfAbsent(var1, var1x -> this.priv_goh(var1x.getClass(), var1x, false));
    }

    private List<IListener> priv_goh(Class<?> var1, Object var2, boolean var3) {
        ArrayList arraylist = new ArrayList();
        this.priv_foh(arraylist, var1, var2, var3);
        return new CopyOnWriteList<>(arraylist);
    }

    private void priv_foh(List<IListener> var1, Class<?> var2, Object var3, boolean var4) {
        while (var2 != null) {
            LambdaListener.Factory lambdalistener$factory = null;

            for (Method method : var2.getDeclaredMethods()) {
                if (this.priv_poh(method, var4)) {
                    if (LambdaListener.requireLambdaFactoryRegistration() && lambdalistener$factory == null) {
                        lambdalistener$factory = this.priv_woh(var2);
                    }

                    var1.add(new LambdaListener(lambdalistener$factory, var2, var3, method));
                }
            }

            var2 = var2.getSuperclass();
        }
    }

    private boolean priv_poh(Method var1, boolean var2) {
        if (var2 && !Modifier.isStatic(var1.getModifiers())) {
            return false;
        } else if (!var1.isAnnotationPresent(Subscribe.class)) {
            return false;
        } else if (var1.getReturnType() != void.class) {
            return false;
        } else {
            return var1.getParameterCount() != 1 ? false : !var1.getParameters()[0].getType().isPrimitive();
        }
    }

    private LambdaListener.Factory priv_woh(Class<?> var1) {
        for (EventBus.Data_qb eventbus$data_qb : this.list) {
            if (var1.getName().startsWith(eventbus$data_qb.packagePrefix)) {
                return eventbus$data_qb.factory;
            }
        }

        throw new NoLambdaFactoryException(var1);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_qb(String packagePrefix, LambdaListener.Factory factory) {
    }
}

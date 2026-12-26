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

    public EventBus(Map<Object, List<IListener>> map, Map<Class<?>, List<IListener>> map2, Map<Class<?>, List<IListener>> map3, Supplier<List<IListener>> supplier) {
        this.map = map;
        this.map2 = map2;
        this.map3 = map3;
        this.supplier = supplier;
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
    public void registerLambdaFactory(String packagePrefix, LambdaListener.Factory factory) {
        this.list.add(new EventBus.Data_qb(packagePrefix, factory));
    }

    @Override
    public boolean isListening(Class<?> type) {
        if (type == null) {
            return false;
        } else {
            List list = this.map3.get(type);
            return list != null && !list.isEmpty();
        }
    }

    public boolean isSubscribed(IListener iListener) {
        List ifAbsent = this.map3.get(iListener.getTarget());
        return ifAbsent != null && ListenerList.contains(ifAbsent, iListener);
    }

    public boolean isSubscribed(Object object) {
        return this.map.containsKey(object);
    }

    public boolean isSubscribed(Class<?> type) {
        return this.areAllSubscribed(type);
    }

    public boolean areAnySubscribed(Class<?> type) {
        if (type == null) {
            return false;
        } else {
            List<IListener> list = this.map2.get(type);
            if (list != null && !list.isEmpty()) {
                for (IListener iListener : list) {
                    if (this.isSubscribed(iListener)) {
                        return true;
                    }
                }

                return false;
            } else {
                return false;
            }
        }
    }

    public boolean areAllSubscribed(Class<?> type) {
        if (type == null) {
            return false;
        } else {
            List<IListener> list = this.map2.get(type);
            if (list != null && !list.isEmpty()) {
                for (IListener iListener : list) {
                    if (!this.isSubscribed(iListener)) {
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
        List<IListener> list = this.map3.get(var1.getClass());
        if (list != null) {
            for (IListener iListener : list) {
                try {
                    iListener.call(var1);
                } catch (Exception exception) {
                    exception.printStackTrace();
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
        List<IListener> list = this.map3.get(var1.getClass());
        if (list != null) {
            var1.setCancelled(false);

            for (IListener iListener : list) {
                try {
                    iListener.call(var1);
                } catch (Exception exception) {
                    exception.printStackTrace();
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
    public void subscribe(Object object) {
        if (!this.map.containsKey(object)) {
            this.addListeners(this.instanceListeners(object), false);
        }
    }

    @Override
    public void subscribe(Class<?> type) {
        List list = this.staticListeners(type);
        this.addListeners(list, true);
    }

    @Override
    public void subscribe(IListener iListener) {
        this.addListener(iListener, true);
    }

    private void addListeners(List<IListener> list, boolean var2) {
        for (IListener iListener : list) {
            this.addListener(iListener, var2);
        }
    }

    private void addListener(IListener iListener, boolean var2) {
        List ifAbsent = this.map3.computeIfAbsent(iListener.getTarget(), type -> this.supplier.get());
        if (!var2 || !ListenerList.contains(ifAbsent, iListener)) {
            ListenerList.insert(ifAbsent, iListener);
        }
    }

    @Override
    public void unsubscribe(Object object) {
        List list = this.map.get(object);
        if (list != null) {
            this.removeListeners(list);
            this.map.remove(object);
        }
    }

    @Override
    public void unsubscribe(Class<?> type) {
        List list = this.map2.get(type);
        if (list != null) {
            this.removeListeners(list);
        }
    }

    @Override
    public void unsubscribe(IListener iListener) {
        List list = this.map3.get(iListener.getTarget());
        if (list != null) {
            ListenerList.remove(list, iListener);
        }
    }

    private void removeListeners(List<IListener> list) {
        for (IListener iListener : list) {
            this.unsubscribe(iListener);
        }
    }

    private List<IListener> staticListeners(Class<?> type) {
        return this.map2.computeIfAbsent(type, superclass -> this.createListeners((Class<?>)superclass, null, true));
    }

    private List<IListener> instanceListeners(Object object) {
        return this.map.computeIfAbsent(object, object2 -> this.createListeners(object2.getClass(), object2, false));
    }

    private List<IListener> createListeners(Class<?> superclass, Object object, boolean var3) {
        ArrayList list = new ArrayList();
        this.collectListeners(list, superclass, object, var3);
        return new CopyOnWriteList<>(list);
    }

    private void collectListeners(List<IListener> list, Class<?> superclass, Object object, boolean var4) {
        while (superclass != null) {
            LambdaListener.Factory factory = null;

            for (Method declaredMethod : superclass.getDeclaredMethods()) {
                if (this.isListenerMethod(declaredMethod, var4)) {
                    if (LambdaListener.requireLambdaFactoryRegistration() && factory == null) {
                        factory = this.factoryFor(superclass);
                    }

                    list.add(new LambdaListener(factory, superclass, object, declaredMethod));
                }
            }

            superclass = superclass.getSuperclass();
        }
    }

    private boolean isListenerMethod(Method declaredMethod, boolean var2) {
        if (var2 && !Modifier.isStatic(declaredMethod.getModifiers())) {
            return false;
        } else if (!declaredMethod.isAnnotationPresent(Subscribe.class)) {
            return false;
        } else if (declaredMethod.getReturnType() != void.class) {
            return false;
        } else {
            return declaredMethod.getParameterCount() != 1 ? false : !declaredMethod.getParameters()[0].getType().isPrimitive();
        }
    }

    private LambdaListener.Factory factoryFor(Class<?> superclass) {
        for (EventBus.Data_qb data : this.list) {
            if (superclass.getName().startsWith(data.packagePrefix)) {
                return data.factory;
            }
        }

        throw new NoLambdaFactoryException(superclass);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_qb(String packagePrefix, LambdaListener.Factory factory) {
    }
}

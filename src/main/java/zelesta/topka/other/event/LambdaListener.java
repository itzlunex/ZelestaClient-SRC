package zelesta.topka.other.event;

import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LambdaListener implements IListener {
    private static final LambdaListener.Inner_sz INNER_SZ;
    private static final Map<Method, MethodHandle> MAP = new ConcurrentHashMap<>();
    private final Class<?> target;
    private final boolean staticValue;
    private final int priority;
    private final Consumer<Object> consumer;
    public final Class<?> owner;

    public LambdaListener(LambdaListener.Factory factory, Class<?> owner, Object object, Method declaredMethod) {
        this.target = declaredMethod.getParameters()[0].getType();
        this.staticValue = Modifier.isStatic(declaredMethod.getModifiers());
        this.priority = declaredMethod.getAnnotation(Subscribe.class).priority();
        this.owner = owner;

        try {
            this.consumer = this.staticValue ? (Consumer)createHandle(factory, owner, declaredMethod).invoke() : (Consumer)handleFor(factory, owner, declaredMethod).invoke((Object)object);
        } catch (Throwable throwable) {
            throw new RuntimeException(throwable);
        }
    }

    private static MethodHandle createHandle(LambdaListener.Factory factory, Class<?> owner, Method declaredMethod) throws Throwable {
        String name = declaredMethod.getName();
        Lookup lookup = INNER_SZ.of(factory, owner);
        MethodType methodType = MethodType.methodType(void.class, declaredMethod.getParameters()[0].getType());
        MethodHandle methodHandle = lookup.findStatic(owner, name, methodType);
        MethodType methodType2 = MethodType.methodType(Consumer.class);
        return LambdaMetafactory.metafactory(lookup, "accept", methodType2, MethodType.methodType(void.class, Object.class), methodHandle, methodType)
            .getTarget();
    }

    private static MethodHandle handleFor(LambdaListener.Factory factory, Class<?> owner, Method declaredMethod) throws Throwable {
        MethodHandle target = MAP.get(declaredMethod);
        if (target != null) {
            return target;
        } else {
            String name = declaredMethod.getName();
            Lookup lookup = INNER_SZ.of(factory, owner);
            MethodType methodType = MethodType.methodType(void.class, declaredMethod.getParameters()[0].getType());
            MethodHandle virtual = lookup.findVirtual(owner, name, methodType);
            MethodType methodType2 = MethodType.methodType(Consumer.class, owner);
            target = LambdaMetafactory.metafactory(
                    lookup, "accept", methodType2, MethodType.methodType(void.class, Object.class), virtual, methodType
                )
                .getTarget();
            MAP.put(declaredMethod, target);
            return target;
        }
    }

    @Override
    public void call(Object object) {
        this.consumer.accept(object);
    }

    @Override
    public Class<?> getTarget() {
        return this.target;
    }

    @Override
    public int getPriority() {
        return this.priority;
    }

    @Override
    public boolean isStatic() {
        return this.staticValue;
    }

    public static boolean requireLambdaFactoryRegistration() {
        return INNER_SZ.requireLambdaFactory;
    }

    static {
        LambdaListener.Inner_sz inner;
        try {
            try {
                final Method declaredMethod = MethodHandles.class.getDeclaredMethod("privateLookupIn", Class.class, Lookup.class);
                inner = new LambdaListener.Inner_sz(true) {
                    @Override
                    public Lookup of(LambdaListener.Factory factory, Class<?> owner) throws ReflectiveOperationException {
                        return factory.create(declaredMethod, owner);
                    }
                };
            } catch (NoSuchMethodException noSuchMethodException) {
                final Constructor declaredConstructor = Lookup.class.getDeclaredConstructor(Class.class);
                declaredConstructor.setAccessible(true);
                inner = new LambdaListener.Inner_sz(false) {
                    @Override
                    public Lookup of(LambdaListener.Factory factory, Class<?> owner) throws ReflectiveOperationException {
                        return (Lookup)declaredConstructor.newInstance(owner);
                    }
                };
            }
        } catch (ReflectiveOperationException | SecurityException exception) {
            inner = new LambdaListener.Inner_sz(false) {
                @Override
                public Lookup of(LambdaListener.Factory factory, Class<?> owner) {
                    return MethodHandles.publicLookup().in(owner);
                }
            };
        }

        INNER_SZ = inner;
    }

    @Environment(EnvType.CLIENT)
    public interface Factory {
        Lookup create(Method declaredMethod, Class<?> owner) throws ReflectiveOperationException;
    }

    @Environment(EnvType.CLIENT)
    private abstract static class Inner_sz {
        public final boolean requireLambdaFactory;

        public Inner_sz(boolean requireLambdaFactory) {
            this.requireLambdaFactory = requireLambdaFactory;
        }

        public abstract Lookup of(LambdaListener.Factory factory, Class<?> owner) throws ReflectiveOperationException;
    }
}

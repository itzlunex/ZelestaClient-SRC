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

    public LambdaListener(LambdaListener.Factory var1, Class<?> var2, Object var3, Method var4) {
        this.target = var4.getParameters()[0].getType();
        this.staticValue = Modifier.isStatic(var4.getModifiers());
        this.priority = var4.getAnnotation(Subscribe.class).priority();
        this.owner = var2;

        try {
            this.consumer = this.staticValue ? (Consumer)priv_coi(var1, var2, var4).invoke() : (Consumer)priv_joi(var1, var2, var4).invoke((Object)var3);
        } catch (Throwable var6) {
            throw new RuntimeException(var6);
        }
    }

    private static MethodHandle priv_coi(LambdaListener.Factory var0, Class<?> var1, Method var2) throws Throwable {
        String s = var2.getName();
        Lookup lookup = INNER_SZ.of(var0, var1);
        MethodType methodtype = MethodType.methodType(void.class, var2.getParameters()[0].getType());
        MethodHandle methodhandle = lookup.findStatic(var1, s, methodtype);
        MethodType methodtype1 = MethodType.methodType(Consumer.class);
        return LambdaMetafactory.metafactory(lookup, "accept", methodtype1, MethodType.methodType(void.class, Object.class), methodhandle, methodtype)
            .getTarget();
    }

    private static MethodHandle priv_joi(LambdaListener.Factory var0, Class<?> var1, Method var2) throws Throwable {
        MethodHandle methodhandle = MAP.get(var2);
        if (methodhandle != null) {
            return methodhandle;
        } else {
            String s = var2.getName();
            Lookup lookup = INNER_SZ.of(var0, var1);
            MethodType methodtype = MethodType.methodType(void.class, var2.getParameters()[0].getType());
            MethodHandle methodhandle1 = lookup.findVirtual(var1, s, methodtype);
            MethodType methodtype1 = MethodType.methodType(Consumer.class, var1);
            methodhandle = LambdaMetafactory.metafactory(
                    lookup, "accept", methodtype1, MethodType.methodType(void.class, Object.class), methodhandle1, methodtype
                )
                .getTarget();
            MAP.put(var2, methodhandle);
            return methodhandle;
        }
    }

    @Override
    public void call(Object var1) {
        this.consumer.accept(var1);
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
        LambdaListener.Inner_sz lambdalistener$inner_sz;
        try {
            try {
                final Method method = MethodHandles.class.getDeclaredMethod("privateLookupIn", Class.class, Lookup.class);
                lambdalistener$inner_sz = new LambdaListener.Inner_sz(true) {
                    @Override
                    public Lookup of(LambdaListener.Factory var1, Class<?> var2) throws ReflectiveOperationException {
                        return var1.create(method, var2);
                    }
                };
            } catch (NoSuchMethodException var3) {
                final Constructor constructor = Lookup.class.getDeclaredConstructor(Class.class);
                constructor.setAccessible(true);
                lambdalistener$inner_sz = new LambdaListener.Inner_sz(false) {
                    @Override
                    public Lookup of(LambdaListener.Factory var1, Class<?> var2) throws ReflectiveOperationException {
                        return (Lookup)constructor.newInstance(var2);
                    }
                };
            }
        } catch (ReflectiveOperationException | SecurityException var4) {
            lambdalistener$inner_sz = new LambdaListener.Inner_sz(false) {
                @Override
                public Lookup of(LambdaListener.Factory var1, Class<?> var2) {
                    return MethodHandles.publicLookup().in(var2);
                }
            };
        }

        INNER_SZ = lambdalistener$inner_sz;
    }

    @Environment(EnvType.CLIENT)
    public interface Factory {
        Lookup create(Method var1, Class<?> var2) throws ReflectiveOperationException;
    }

    @Environment(EnvType.CLIENT)
    private abstract static class Inner_sz {
        public final boolean requireLambdaFactory;

        public Inner_sz(boolean var1) {
            this.requireLambdaFactory = var1;
        }

        public abstract Lookup of(LambdaListener.Factory var1, Class<?> var2) throws ReflectiveOperationException;
    }
}

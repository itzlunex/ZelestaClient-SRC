package zelesta.topka.other.event;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ListenerList {
    private static final int INT_VALUE = 8;

    public static IListener remove(List<IListener> var0, IListener var1) {
        int i = var1.getPriority();

        for (int j = 0; j < var0.size(); j++) {
            IListener ilistener = var0.get(j);
            if (ilistener == var1) {
                return var0.remove(j);
            }

            if (ilistener.getPriority() < i) {
                break;
            }
        }

        return null;
    }

    public static boolean contains(List<IListener> var0, IListener var1) {
        int i = var1.getPriority();

        for (IListener ilistener : var0) {
            if (ilistener == var1) {
                return true;
            }

            if (ilistener.getPriority() < i) {
                break;
            }
        }

        return false;
    }

    public static void insert(List<IListener> var0, IListener var1) {
        int i = var0.size() < 8 ? priv_koi(var0, var1) : priv_doi(var0, var1);
        var0.add(i, var1);
    }

    private static int priv_koi(List<IListener> var0, IListener var1) {
        int i = var0.size();

        for (int j = 0; j < i; j++) {
            if (var1.getPriority() > var0.get(j).getPriority()) {
                return j;
            }
        }

        return i;
    }

    private static int priv_doi(List<IListener> var0, IListener var1) {
        int i = 0;
        int j = var0.size() - 1;

        while (i <= j) {
            int k = i + (j - i) / 2;
            IListener ilistener = var0.get(k);
            int l = Integer.compare(var1.getPriority(), ilistener.getPriority());
            if (l == 0) {
                return k;
            }

            if (l < 0) {
                i = k + 1;
            } else {
                j = k - 1;
            }
        }

        return i;
    }
}

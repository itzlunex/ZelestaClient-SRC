package zelesta.topka.other.event;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ListenerList {
    private static final int INT_VALUE = 8;

    public static IListener remove(List<IListener> list, IListener iListener) {
        int priority = iListener.getPriority();

        for (int j = 0; j < list.size(); j++) {
            IListener iListener2 = list.get(j);
            if (iListener2 == iListener) {
                return list.remove(j);
            }

            if (iListener2.getPriority() < priority) {
                break;
            }
        }

        return null;
    }

    public static boolean contains(List<IListener> ifAbsent, IListener iListener) {
        int priority = iListener.getPriority();

        for (IListener iListener2 : ifAbsent) {
            if (iListener2 == iListener) {
                return true;
            }

            if (iListener2.getPriority() < priority) {
                break;
            }
        }

        return false;
    }

    public static void insert(List<IListener> ifAbsent, IListener iListener) {
        int i = ifAbsent.size() < 8 ? linearInsertIndex(ifAbsent, iListener) : binaryInsertIndex(ifAbsent, iListener);
        ifAbsent.add(i, iListener);
    }

    private static int linearInsertIndex(List<IListener> ifAbsent, IListener iListener) {
        int ifAbsentSize = ifAbsent.size();

        for (int j = 0; j < ifAbsentSize; j++) {
            if (iListener.getPriority() > ifAbsent.get(j).getPriority()) {
                return j;
            }
        }

        return ifAbsentSize;
    }

    private static int binaryInsertIndex(List<IListener> ifAbsent, IListener iListener) {
        int i = 0;
        int j = ifAbsent.size() - 1;

        while (i <= j) {
            int k = i + (j - i) / 2;
            IListener iListener2 = ifAbsent.get(k);
            int l = Integer.compare(iListener.getPriority(), iListener2.getPriority());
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

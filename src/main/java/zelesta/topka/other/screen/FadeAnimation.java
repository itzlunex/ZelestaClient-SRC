package zelesta.topka.other.screen;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.Element;

@Environment(EnvType.CLIENT)
public final class FadeAnimation {
    private static final float FLOAT_VALUE = 420.0F;
    private static final long LONG_VALUE = 26L;
    private static final long LONG_VALUE_2 = 220L;
    private static final Map<ClickableWidget, Long> MAP = new WeakHashMap<>();

    private FadeAnimation() {
    }

    public static void update() {
        if (!MAP.isEmpty()) {
            long i = Util.getMeasuringTimeMs();
            Iterator iterator = MAP.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry)iterator.next();
                float f = MathHelper.clamp((float)(i - (Long)entry.getValue()) / 420.0F, 0.0F, 1.0F);
                ((ClickableWidget)entry.getKey()).setAlpha(MainMenuScreen.easeOut(f));
                if (f >= 1.0F) {
                    iterator.remove();
                }
            }
        }
    }

    public static void fadeIn(List<? extends Element> var0) {
        ArrayList arraylist = new ArrayList();

        for (Element element : var0) {
            if (element instanceof ClickableWidget clickablewidget) {
                arraylist.add(clickablewidget);
            }
        }

        arraylist.sort(Comparator.comparingInt(ClickableWidget::getY).thenComparingInt(ClickableWidget::getX));
        long i = Util.getMeasuringTimeMs();

        for (int j = 0; j < arraylist.size(); j++) {
            ((ClickableWidget)arraylist.get(j)).setAlpha(0.0F);
            MAP.put((ClickableWidget)arraylist.get(j), i + Math.min(220L, (long)j * 26L));
        }
    }
}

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
            long now = Util.getMeasuringTimeMs();
            Iterator iterator = MAP.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry)iterator.next();
                float clamped = MathHelper.clamp((float)(now - (Long)entry.getValue()) / 420.0F, 0.0F, 1.0F);
                ((ClickableWidget)entry.getKey()).setAlpha(MainMenuScreen.easeOut(clamped));
                if (clamped >= 1.0F) {
                    iterator.remove();
                }
            }
        }
    }

    public static void fadeIn(List<? extends Element> list) {
        ArrayList list2 = new ArrayList();

        for (Element element : list) {
            if (element instanceof ClickableWidget clickableWidget) {
                list2.add(clickableWidget);
            }
        }

        list2.sort(Comparator.comparingInt(ClickableWidget::getY).thenComparingInt(ClickableWidget::getX));
        long now = Util.getMeasuringTimeMs();

        for (int j = 0; j < list2.size(); j++) {
            ((ClickableWidget)list2.get(j)).setAlpha(0.0F);
            MAP.put((ClickableWidget)list2.get(j), now + Math.min(220L, (long)j * 26L));
        }
    }
}

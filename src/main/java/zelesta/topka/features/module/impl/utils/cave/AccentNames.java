package zelesta.topka.features.module.impl.utils.cave;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class AccentNames {
    public static final String[] NAMES = new String[]{"Violet", "Aqua", "Ember", "Mint", "Rose", "Depth"};
    private static final int[][] INT_VALUES = new int[][]{
        {4926389, 14268671}, {1793960, 9434111}, {10365455, 16765066}, {2002795, 12910553}, {10103398, 16759000}
    };
    private static final int[] INT_VALUES_2 = new int[]{
        16734798, 16740188, 16024174, 14715532, 13208496, 11635664, 10259686, 9081072, 8165618, 7447536, 6926316, 6732774, 6932190, 7590102, 8641231, 10019787
    };
    private static final Map<String, int[]> MAP = new HashMap<>();

    private AccentNames() {
    }

    public static int[] of(String colours) {
        return MAP.computeIfAbsent(colours, AccentNames::paletteFor);
    }

    private static int[] paletteFor(String text) {
        if (text.equals("Depth")) {
            return INT_VALUES_2;
        } else {
            int[] aint = INT_VALUES[0];

            for (int i = 0; i < INT_VALUES.length; i++) {
                if (NAMES[i].equals(text)) {
                    aint = INT_VALUES[i];
                }
            }

            int[] aint1 = new int[16];

            for (int j = 0; j < 16; j++) {
                float f = (float)j / 15.0F;
                int k = 0;

                for (int b0 = 16; b0 >= 0; b0 -= 8) {
                    int l = aint[0] >> b0 & 0xFF;
                    int i1 = aint[1] >> b0 & 0xFF;
                    k |= Math.round((float)l + (float)(i1 - l) * f) << b0;
                }

                aint1[j] = k;
            }

            return aint1;
        }
    }
}

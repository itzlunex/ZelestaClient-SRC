package zelesta.hud.media;

import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.LongByReference;
import com.sun.jna.ptr.PointerByReference;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class WindowsMedia {
    public static final int PLAY = 10;
    public static final int PAUSE = 11;
    public static final int NEXT = 16;
    public static final int PREVIOUS = 17;
    private static final Logger LOGGER = LoggerFactory.getLogger("client/WindowsMedia");
    private static final String TEXT = "Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager";
    private static final UUID UUID = java.util.UUID.fromString("2050c4ee-11a0-57de-aed7-c97c70338245");
    private static final UUID UUID_2 = java.util.UUID.fromString("00000036-0000-0000-c000-000000000046");
    private static final UUID UUID_3 = java.util.UUID.fromString("0000000c-0000-0000-c000-000000000046");
    private static final int INT_VALUE = 4;
    private static final long LONG_VALUE = 10000000L;
    private static final long LONG_VALUE_2 = 1500L;
    private static final int INT_VALUE_2 = 5242880;

    private WindowsMedia() {
    }

    public static boolean command(String var0, int var1) {
        boolean[] aboolean = new boolean[1];
        priv_las((var3, var4) -> {
            if (!var4.equals(var0)) {
                return false;
            } else {
                priv_dat(priv_aaas(var3, var1));
                aboolean[0] = true;
                return true;
            }
        });
        return aboolean[0];
    }

    public static List<WindowsMedia.Session> sessions() {
        ArrayList arraylist = new ArrayList();
        priv_las(
            (var1, var2) -> {
                Pointer pointer = priv_yas(priv_aaas(var1, 7));

                boolean var10;
                try {
                    String s = priv_aat(pointer, 6);
                    if (s.isEmpty()) {
                        return false;
                    }

                    Pointer pointer1 = priv_aaas(var1, 9);

                    boolean flag;
                    try {
                        IntByReference intbyreference = new IntByReference();
                        priv_hat(pointer1, 7, intbyreference);
                        flag = intbyreference.getValue() == 4;
                    } finally {
                        priv_dat(pointer1);
                    }

                    Pointer var26 = priv_aaas(var1, 8);

                    try {
                        long i = priv_bbas(var26, 6);
                        arraylist.add(
                            new WindowsMedia.Session(
                                var2, s, priv_aat(pointer, 9), flag, (priv_bbas(var26, 10) - i) / 10000000L, (priv_bbas(var26, 7) - i) / 10000000L
                            )
                        );
                        var10 = false;
                    } finally {
                        priv_dat(var26);
                    }
                } finally {
                    priv_dat(pointer);
                }

                return var10;
            }
        );
        return arraylist;
    }

    private static void priv_las(WindowsMedia.Callback_aq var0) {
        priv_cat("RoInitialize").invokeInt(new Object[]{1});
        Pointer pointer = priv_bat("Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager");
        PointerByReference pointerbyreference = new PointerByReference();

        try {
            priv_kat(priv_cat("RoGetActivationFactory").invokeInt(new Object[]{pointer, priv_tat(UUID), pointerbyreference}));
        } finally {
            priv_cat("WindowsDeleteString").invokeInt(new Object[]{pointer});
        }

        Pointer pointer1;
        try {
            pointer1 = priv_yas(priv_aaas(pointerbyreference.getValue(), 6));
        } finally {
            priv_dat(pointerbyreference.getValue());
        }

        try {
            Pointer pointer2 = priv_aaas(pointer1, 7);

            try {
                IntByReference intbyreference = new IntByReference();
                priv_hat(pointer2, 7, intbyreference);

                for (int i = 0; i < intbyreference.getValue(); i++) {
                    try {
                        PointerByReference pointerbyreference1 = new PointerByReference();
                        priv_hat(pointer2, 6, i, pointerbyreference1);

                        try {
                            if (var0.visit(pointerbyreference1.getValue(), priv_aat(pointerbyreference1.getValue(), 6))) {
                                return;
                            }
                        } finally {
                            priv_dat(pointerbyreference1.getValue());
                        }
                    } catch (IllegalStateException var44) {
                        LOGGER.debug("Media session closed while being read", var44);
                    }
                }
            } finally {
                priv_dat(pointer2);
            }
        } finally {
            priv_dat(pointer1);
        }
    }

    private static Function priv_cat(String var0) {
        return NativeLibrary.getInstance("combase").getFunction(var0);
    }

    private static Pointer priv_aaas(Pointer var0, int var1) {
        PointerByReference pointerbyreference = new PointerByReference();
        priv_hat(var0, var1, pointerbyreference);
        if (pointerbyreference.getValue() == null) {
            throw new IllegalStateException("Windows media returned nothing");
        } else {
            return pointerbyreference.getValue();
        }
    }

    public static byte[] artwork(String var0) {
        byte[][] abyte = new byte[1][];
        priv_las((var2, var3) -> {
            if (!var3.equals(var0)) {
                return false;
            } else {
                Pointer pointer = priv_yas(priv_aaas(var2, 7));

                try {
                    PointerByReference pointerbyreference = new PointerByReference();
                    priv_hat(pointer, 15, pointerbyreference);
                    if (pointerbyreference.getValue() != null) {
                        try {
                            abyte[0] = priv_mas(pointerbyreference.getValue());
                        } finally {
                            priv_dat(pointerbyreference.getValue());
                        }
                    }
                } finally {
                    priv_dat(pointer);
                }

                return true;
            }
        });
        return abyte[0];
    }

    private static Memory priv_tat(UUID var0) {
        Memory memory = new Memory(16L);
        long i = var0.getMostSignificantBits();
        memory.setInt(0L, (int)(i >>> 32));
        memory.setShort(4L, (short)((int)(i >>> 16)));
        memory.setShort(6L, (short)((int)i));

        for (int j = 0; j < 8; j++) {
            memory.setByte((long)(8 + j), (byte)((int)(var0.getLeastSignificantBits() >>> 56 - 8 * j)));
        }

        return memory;
    }

    private static Pointer priv_bat(String var0) {
        PointerByReference pointerbyreference = new PointerByReference();
        priv_kat(priv_cat("WindowsCreateString").invokeInt(new Object[]{new WString(var0), var0.length(), pointerbyreference}));
        return pointerbyreference.getValue();
    }

    private static void priv_kat(int var0) {
        if (var0 < 0) {
            throw new IllegalStateException("Windows media call failed: 0x" + Integer.toHexString(var0));
        }
    }

    private static Pointer priv_yas(Pointer var0) {
        Pointer pointer;
        try {
            PointerByReference pointerbyreference = new PointerByReference();
            priv_hat(var0, 0, priv_tat(UUID_2), pointerbyreference);

            try {
                IntByReference intbyreference = new IntByReference();
                long i = System.nanoTime() + 1500000000L;

                while (true) {
                    priv_hat(pointerbyreference.getValue(), 7, intbyreference);
                    if (intbyreference.getValue() != 0) {
                        if (intbyreference.getValue() != 1) {
                            throw new IllegalStateException("Windows media request failed with status " + intbyreference.getValue());
                        }
                        break;
                    }

                    if (System.nanoTime() > i) {
                        throw new IllegalStateException("Windows media request timed out");
                    }

                    try {
                        Thread.sleep(2L);
                    } catch (InterruptedException var15) {
                        Thread.currentThread().interrupt();
                        throw new IllegalStateException(var15);
                    }
                }
            } finally {
                priv_dat(pointerbyreference.getValue());
            }

            pointer = priv_aaas(var0, 8);
        } finally {
            priv_dat(var0);
        }

        return pointer;
    }

    private static void priv_dat(Pointer var0) {
        if (var0 != null) {
            priv_jat(var0, 2).invokeInt(new Object[]{var0});
        }
    }

    private static long priv_bbas(Pointer var0, int var1) {
        LongByReference longbyreference = new LongByReference();
        priv_hat(var0, var1, longbyreference);
        return longbyreference.getValue();
    }

    private static String priv_aat(Pointer var0, int var1) {
        PointerByReference pointerbyreference = new PointerByReference();
        priv_hat(var0, var1, pointerbyreference);
        if (pointerbyreference.getValue() == null) {
            return "";
        } else {
            String s;
            try {
                IntByReference intbyreference = new IntByReference();
                Pointer pointer = priv_cat("WindowsGetStringRawBuffer").invokePointer(new Object[]{pointerbyreference.getValue(), intbyreference});
                s = new String(pointer.getCharArray(0L, intbyreference.getValue()));
            } finally {
                priv_cat("WindowsDeleteString").invokeInt(new Object[]{pointerbyreference.getValue()});
            }

            return s;
        }
    }

    private static void priv_hat(Pointer var0, int var1, Object... var2) {
        Object[] aobject = new Object[var2.length + 1];
        aobject[0] = var0;
        System.arraycopy(var2, 0, aobject, 1, var2.length);
        priv_kat(priv_jat(var0, var1).invokeInt(aobject));
    }

    private static byte[] priv_mas(Pointer var0) {
        Pointer pointer = priv_yas(priv_aaas(var0, 6));

        byte[] abyte;
        try {
            PointerByReference pointerbyreference = new PointerByReference();
            priv_kat(
                NativeLibrary.getInstance("shcore")
                    .getFunction("CreateStreamOverRandomAccessStream")
                    .invokeInt(new Object[]{pointer, priv_tat(UUID_3), pointerbyreference})
            );

            try {
                ByteArrayOutputStream bytearrayoutputstream = new ByteArrayOutputStream();
                Memory memory = new Memory(65536L);

                try {
                    IntByReference intbyreference = new IntByReference();

                    do {
                        priv_kat(
                            priv_jat(pointerbyreference.getValue(), 3)
                                .invokeInt(new Object[]{pointerbyreference.getValue(), memory, (int)memory.size(), intbyreference})
                        );
                        bytearrayoutputstream.write(memory.getByteArray(0L, intbyreference.getValue()), 0, intbyreference.getValue());
                    } while (intbyreference.getValue() > 0 && bytearrayoutputstream.size() <= 5242880);
                } catch (Throwable var19) {
                    try {
                        memory.close();
                    } catch (Throwable var18) {
                        var19.addSuppressed(var18);
                    }

                    throw var19;
                }

                memory.close();
                abyte = priv_nas(bytearrayoutputstream.toByteArray());
            } finally {
                priv_dat(pointerbyreference.getValue());
            }
        } finally {
            priv_dat(pointer);
        }

        return abyte;
    }

    private static byte[] priv_nas(byte[] var0) {
        try {
            BufferedImage bufferedimage = ImageIO.read(new ByteArrayInputStream(var0));
            if (bufferedimage == null) {
                return null;
            } else {
                ByteArrayOutputStream bytearrayoutputstream = new ByteArrayOutputStream();
                ImageIO.write(bufferedimage, "png", bytearrayoutputstream);
                return bytearrayoutputstream.toByteArray();
            }
        } catch (IOException var3) {
            return null;
        }
    }

    private static Function priv_jat(Pointer var0, int var1) {
        return Function.getFunction(var0.getPointer(0L).getPointer((long)var1 * (long)Native.POINTER_SIZE));
    }

    @Environment(EnvType.CLIENT)
    private interface Callback_aq {
        boolean visit(Pointer var1, String var2);
    }

    @Environment(EnvType.CLIENT)
    public static record Session(String owner, String title, String artist, boolean playing, long positionSeconds, long durationSeconds) {
    }
}

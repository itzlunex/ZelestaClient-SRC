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

    public static boolean command(String text, int var1) {
        boolean[] aboolean = new boolean[1];
        withSessionManager((pointerProperty, text2) -> {
            if (!text2.equals(text)) {
                return false;
            } else {
                releaseComObject(getPointerProperty(pointerProperty, var1));
                aboolean[0] = true;
                return true;
            }
        });
        return aboolean[0];
    }

    public static List<WindowsMedia.Session> sessions() {
        ArrayList list = new ArrayList();
        withSessionManager(
            (pointerProperty, owner) -> {
                Pointer pointerProperty2 = awaitAsyncOperation(getPointerProperty(pointerProperty, 7));

                boolean var10;
                try {
                    String stringProperty = getStringProperty(pointerProperty2, 6);
                    if (stringProperty.isEmpty()) {
                        return false;
                    }

                    Pointer pointerProperty3 = getPointerProperty(pointerProperty, 9);

                    boolean playing;
                    try {
                        IntByReference intByReference = new IntByReference();
                        invokeVirtual(pointerProperty3, 7, intByReference);
                        playing = intByReference.getValue() == 4;
                    } finally {
                        releaseComObject(pointerProperty3);
                    }

                    Pointer pointerProperty4 = getPointerProperty(pointerProperty, 8);

                    try {
                        long longProperty = getLongProperty(pointerProperty4, 6);
                        list.add(
                            new WindowsMedia.Session(
                                owner, stringProperty, getStringProperty(pointerProperty2, 9), playing, (getLongProperty(pointerProperty4, 10) - longProperty) / 10000000L, (getLongProperty(pointerProperty4, 7) - longProperty) / 10000000L
                            )
                        );
                        var10 = false;
                    } finally {
                        releaseComObject(pointerProperty4);
                    }
                } finally {
                    releaseComObject(pointerProperty2);
                }

                return var10;
            }
        );
        return list;
    }

    private static void withSessionManager(WindowsMedia.Callback_aq callback) {
        combaseFunction("RoInitialize").invokeInt(new Object[]{1});
        Pointer hString = createHString("Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager");
        PointerByReference pointerByReference = new PointerByReference();

        try {
            checkResult(combaseFunction("RoGetActivationFactory").invokeInt(new Object[]{hString, guidToMemory(UUID), pointerByReference}));
        } finally {
            combaseFunction("WindowsDeleteString").invokeInt(new Object[]{hString});
        }

        Pointer pointerProperty;
        try {
            pointerProperty = awaitAsyncOperation(getPointerProperty(pointerByReference.getValue(), 6));
        } finally {
            releaseComObject(pointerByReference.getValue());
        }

        try {
            Pointer pointerProperty2 = getPointerProperty(pointerProperty, 7);

            try {
                IntByReference intByReference = new IntByReference();
                invokeVirtual(pointerProperty2, 7, intByReference);

                for (int i = 0; i < intByReference.getValue(); i++) {
                    try {
                        PointerByReference pointerByReference2 = new PointerByReference();
                        invokeVirtual(pointerProperty2, 6, i, pointerByReference2);

                        try {
                            if (callback.visit(pointerByReference2.getValue(), getStringProperty(pointerByReference2.getValue(), 6))) {
                                return;
                            }
                        } finally {
                            releaseComObject(pointerByReference2.getValue());
                        }
                    } catch (IllegalStateException illegalStateException) {
                        LOGGER.debug("Media session closed while being read", illegalStateException);
                    }
                }
            } finally {
                releaseComObject(pointerProperty2);
            }
        } finally {
            releaseComObject(pointerProperty);
        }
    }

    private static Function combaseFunction(String text) {
        return NativeLibrary.getInstance("combase").getFunction(text);
    }

    private static Pointer getPointerProperty(Pointer pointerProperty, int var1) {
        PointerByReference pointerByReference = new PointerByReference();
        invokeVirtual(pointerProperty, var1, pointerByReference);
        if (pointerByReference.getValue() == null) {
            throw new IllegalStateException("Windows media returned nothing");
        } else {
            return pointerByReference.getValue();
        }
    }

    public static byte[] artwork(String text) {
        byte[][] abyte = new byte[1][];
        withSessionManager((pointerProperty, text2) -> {
            if (!text2.equals(text)) {
                return false;
            } else {
                Pointer pointerProperty2 = awaitAsyncOperation(getPointerProperty(pointerProperty, 7));

                try {
                    PointerByReference pointerByReference = new PointerByReference();
                    invokeVirtual(pointerProperty2, 15, pointerByReference);
                    if (pointerByReference.getValue() != null) {
                        try {
                            abyte[0] = readThumbnail(pointerByReference.getValue());
                        } finally {
                            releaseComObject(pointerByReference.getValue());
                        }
                    }
                } finally {
                    releaseComObject(pointerProperty2);
                }

                return true;
            }
        });
        return abyte[0];
    }

    private static Memory guidToMemory(UUID uuid) {
        Memory memory = new Memory(16L);
        long mostSignificantBits = uuid.getMostSignificantBits();
        memory.setInt(0L, (int)(mostSignificantBits >>> 32));
        memory.setShort(4L, (short)((int)(mostSignificantBits >>> 16)));
        memory.setShort(6L, (short)((int)mostSignificantBits));

        for (int j = 0; j < 8; j++) {
            memory.setByte((long)(8 + j), (byte)((int)(uuid.getLeastSignificantBits() >>> 56 - 8 * j)));
        }

        return memory;
    }

    private static Pointer createHString(String text) {
        PointerByReference pointerByReference = new PointerByReference();
        checkResult(combaseFunction("WindowsCreateString").invokeInt(new Object[]{new WString(text), text.length(), pointerByReference}));
        return pointerByReference.getValue();
    }

    private static void checkResult(int var0) {
        if (var0 < 0) {
            throw new IllegalStateException("Windows media call failed: 0x" + Integer.toHexString(var0));
        }
    }

    private static Pointer awaitAsyncOperation(Pointer pointerProperty) {
        Pointer pointerProperty2;
        try {
            PointerByReference pointerByReference = new PointerByReference();
            invokeVirtual(pointerProperty, 0, guidToMemory(UUID_2), pointerByReference);

            try {
                IntByReference intByReference = new IntByReference();
                long i = System.nanoTime() + 1500000000L;

                while (true) {
                    invokeVirtual(pointerByReference.getValue(), 7, intByReference);
                    if (intByReference.getValue() != 0) {
                        if (intByReference.getValue() != 1) {
                            throw new IllegalStateException("Windows media request failed with status " + intByReference.getValue());
                        }
                        break;
                    }

                    if (System.nanoTime() > i) {
                        throw new IllegalStateException("Windows media request timed out");
                    }

                    try {
                        Thread.sleep(2L);
                    } catch (InterruptedException interruptedException) {
                        Thread.currentThread().interrupt();
                        throw new IllegalStateException(interruptedException);
                    }
                }
            } finally {
                releaseComObject(pointerByReference.getValue());
            }

            pointerProperty2 = getPointerProperty(pointerProperty, 8);
        } finally {
            releaseComObject(pointerProperty);
        }

        return pointerProperty2;
    }

    private static void releaseComObject(Pointer pointerProperty) {
        if (pointerProperty != null) {
            vtableFunction(pointerProperty, 2).invokeInt(new Object[]{pointerProperty});
        }
    }

    private static long getLongProperty(Pointer pointerProperty, int var1) {
        LongByReference longByReference = new LongByReference();
        invokeVirtual(pointerProperty, var1, longByReference);
        return longByReference.getValue();
    }

    private static String getStringProperty(Pointer pointerProperty, int var1) {
        PointerByReference pointerByReference = new PointerByReference();
        invokeVirtual(pointerProperty, var1, pointerByReference);
        if (pointerByReference.getValue() == null) {
            return "";
        } else {
            String s;
            try {
                IntByReference intByReference = new IntByReference();
                Pointer pointer = combaseFunction("WindowsGetStringRawBuffer").invokePointer(new Object[]{pointerByReference.getValue(), intByReference});
                s = new String(pointer.getCharArray(0L, intByReference.getValue()));
            } finally {
                combaseFunction("WindowsDeleteString").invokeInt(new Object[]{pointerByReference.getValue()});
            }

            return s;
        }
    }

    private static void invokeVirtual(Pointer pointerProperty, int var1, Object... objects) {
        Object[] objects2 = new Object[objects.length + 1];
        objects2[0] = pointerProperty;
        System.arraycopy(objects, 0, objects2, 1, objects.length);
        checkResult(vtableFunction(pointerProperty, var1).invokeInt(objects2));
    }

    private static byte[] readThumbnail(Pointer pointerProperty) {
        Pointer pointerProperty2 = awaitAsyncOperation(getPointerProperty(pointerProperty, 6));

        byte[] abyte;
        try {
            PointerByReference pointerByReference = new PointerByReference();
            checkResult(
                NativeLibrary.getInstance("shcore")
                    .getFunction("CreateStreamOverRandomAccessStream")
                    .invokeInt(new Object[]{pointerProperty2, guidToMemory(UUID_3), pointerByReference})
            );

            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                Memory memory = new Memory(65536L);

                try {
                    IntByReference intByReference = new IntByReference();

                    do {
                        checkResult(
                            vtableFunction(pointerByReference.getValue(), 3)
                                .invokeInt(new Object[]{pointerByReference.getValue(), memory, (int)memory.size(), intByReference})
                        );
                        byteArrayOutputStream.write(memory.getByteArray(0L, intByReference.getValue()), 0, intByReference.getValue());
                    } while (intByReference.getValue() > 0 && byteArrayOutputStream.size() <= 5242880);
                } catch (Throwable throwable) {
                    try {
                        memory.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }

                    throw throwable;
                }

                memory.close();
                abyte = convertToPng(byteArrayOutputStream.toByteArray());
            } finally {
                releaseComObject(pointerByReference.getValue());
            }
        } finally {
            releaseComObject(pointerProperty2);
        }

        return abyte;
    }

    private static byte[] convertToPng(byte[] var0) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(var0));
            if (image == null) {
                return null;
            } else {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                ImageIO.write(image, "png", byteArrayOutputStream);
                return byteArrayOutputStream.toByteArray();
            }
        } catch (IOException ioException) {
            return null;
        }
    }

    private static Function vtableFunction(Pointer pointerProperty, int var1) {
        return Function.getFunction(pointerProperty.getPointer(0L).getPointer((long)var1 * (long)Native.POINTER_SIZE));
    }

    @Environment(EnvType.CLIENT)
    private interface Callback_aq {
        boolean visit(Pointer pointer, String stringProperty);
    }

    @Environment(EnvType.CLIENT)
    public static record Session(String owner, String title, String artist, boolean playing, long positionSeconds, long durationSeconds) {
    }
}

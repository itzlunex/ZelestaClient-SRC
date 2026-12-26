package zelesta.topka.other.utils.other;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class DiscordIpc implements Closeable {
    private static final int INT_VALUE = 0;
    private static final int INT_VALUE_2 = 1;
    private static final int INT_VALUE_3 = 2;
    private static final int INT_VALUE_4 = 3;
    private static final int INT_VALUE_5 = 4;
    private static final int INT_VALUE_6 = 10;
    private static final int INT_VALUE_7 = 65528;
    private final DiscordIpc.Callback_do callbackDo;
    private JsonObject user;

    private DiscordIpc(DiscordIpc.Callback_do var1) {
        this.callbackDo = var1;
    }

    @Override
    public void close() throws IOException {
        this.callbackDo.close();
    }

    public static DiscordIpc open(String var0) throws IOException {
        IOException ioexception = new IOException("Discord is not running");

        for (int i = 0; i < 10; i++) {
            DiscordIpc.Callback_do discordipc$callback_do;
            try {
                discordipc$callback_do = priv_src(i);
            } catch (IOException var8) {
                continue;
            }

            DiscordIpc discordipc = new DiscordIpc(discordipc$callback_do);

            try {
                JsonObject jsonobject = new JsonObject();
                jsonobject.addProperty("v", 1);
                jsonobject.addProperty("client_id", var0);
                discordipc.priv_rrc(0, jsonobject);
                JsonObject jsonobject1 = discordipc.priv_zrc();
                discordipc.priv_qrc(jsonobject1);
                if (jsonobject1.has("data") && jsonobject1.get("data").isJsonObject() && jsonobject1.getAsJsonObject("data").has("user")) {
                    discordipc.user = jsonobject1.getAsJsonObject("data").getAsJsonObject("user");
                }

                return discordipc;
            } catch (IOException | RuntimeException var7) {
                ioexception = var7 instanceof IOException ioexception1 ? ioexception1 : new IOException("Malformed Discord handshake", var7);
                discordipc.close();
            }
        }

        throw ioexception;
    }

    public JsonObject user() {
        return this.user;
    }

    public void setActivity(JsonObject var1) throws IOException {
        JsonObject jsonobject = new JsonObject();
        jsonobject.addProperty("pid", ProcessHandle.current().pid());
        jsonobject.add("activity", var1);
        JsonObject jsonobject1 = new JsonObject();
        jsonobject1.addProperty("cmd", "SET_ACTIVITY");
        jsonobject1.addProperty("nonce", UUID.randomUUID().toString());
        jsonobject1.add("args", jsonobject);
        this.priv_rrc(1, jsonobject1);
        this.priv_qrc(this.priv_zrc());
    }

    private JsonObject priv_zrc() throws IOException {
        while (true) {
            byte[] abyte = new byte[8];
            this.callbackDo.readFully(abyte);
            ByteBuffer bytebuffer = ByteBuffer.wrap(abyte).order(ByteOrder.LITTLE_ENDIAN);
            int i = bytebuffer.getInt();
            int j = bytebuffer.getInt();
            if (j < 0 || j > 65528) {
                throw new IOException("Invalid Discord frame length: " + j);
            }

            byte[] abyte1 = new byte[j];
            this.callbackDo.readFully(abyte1);

            JsonObject jsonobject;
            try {
                jsonobject = JsonParser.parseString(new String(abyte1, StandardCharsets.UTF_8)).getAsJsonObject();
            } catch (RuntimeException var8) {
                throw new IOException("Malformed Discord frame payload", var8);
            }

            switch (i) {
                case 2:
                    String s = String.valueOf(jsonobject);
                    throw new IOException("Discord closed the connection: " + s);
                case 3:
                    this.priv_rrc(4, jsonobject);
                    break;
                default:
                    return jsonobject;
            }
        }
    }

    private static DiscordIpc.Callback_do priv_src(int var0) throws IOException {
        String s = "discord-ipc-" + var0;
        if (System.getProperty("os.name", "").startsWith("Windows")) {
            return new DiscordIpc.Data_gr(new RandomAccessFile("\\\\.\\pipe\\" + s, "rw"));
        } else {
            for (String s1 : new String[]{"XDG_RUNTIME_DIR", "TMPDIR", "TMP", "TEMP"}) {
                String s2 = System.getenv(s1);
                if (s2 != null && Files.exists(Path.of(s2, s))) {
                    return DiscordIpc.Data_fd.open(Path.of(s2, s));
                }
            }

            return DiscordIpc.Data_fd.open(Path.of("/tmp", s));
        }
    }

    private void priv_qrc(JsonObject var1) throws IOException {
        if (var1.has("evt") && var1.get("evt").isJsonPrimitive() && "ERROR".equals(var1.get("evt").getAsString())) {
            String s = String.valueOf(var1.get("data"));
            throw new IOException("Discord refused: " + s);
        }
    }

    private void priv_rrc(int var1, JsonObject var2) throws IOException {
        byte[] abyte = var2.toString().getBytes(StandardCharsets.UTF_8);
        if (abyte.length > 65528) {
            throw new IOException("Discord frame exceeds payload limit");
        } else {
            ByteBuffer bytebuffer = ByteBuffer.allocate(8 + abyte.length).order(ByteOrder.LITTLE_ENDIAN);
            bytebuffer.putInt(var1).putInt(abyte.length).put(abyte);
            this.callbackDo.write(bytebuffer.array());
        }
    }

    @Environment(EnvType.CLIENT)
    private interface Callback_do extends Closeable {
        void write(byte[] var1) throws IOException;

        void readFully(byte[] var1) throws IOException;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_fd(SocketChannel channel) implements DiscordIpc.Callback_do {
        @Override
        public void write(byte[] var1) throws IOException {
            ByteBuffer bytebuffer = ByteBuffer.wrap(var1);

            while (bytebuffer.hasRemaining()) {
                this.channel.write(bytebuffer);
            }
        }

        @Override
        public void close() throws IOException {
            this.channel.close();
        }

        public static DiscordIpc.Data_fd open(Path var0) throws IOException {
            SocketChannel socketchannel = SocketChannel.open(StandardProtocolFamily.UNIX);

            try {
                socketchannel.connect(UnixDomainSocketAddress.of(var0));
            } catch (IOException var3) {
                socketchannel.close();
                throw var3;
            }

            return new DiscordIpc.Data_fd(socketchannel);
        }

        @Override
        public void readFully(byte[] var1) throws IOException {
            ByteBuffer bytebuffer = ByteBuffer.wrap(var1);

            while (bytebuffer.hasRemaining()) {
                if (this.channel.read(bytebuffer) < 0) {
                    throw new EOFException("Discord pipe closed");
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_gr(RandomAccessFile file) implements DiscordIpc.Callback_do {
        @Override
        public void write(byte[] var1) throws IOException {
            this.file.write(var1);
        }

        @Override
        public void close() throws IOException {
            this.file.close();
        }

        @Override
        public void readFully(byte[] var1) throws IOException {
            this.file.readFully(var1);
        }
    }
}

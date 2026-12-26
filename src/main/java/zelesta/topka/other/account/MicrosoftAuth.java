package zelesta.topka.other.account;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class MicrosoftAuth {
    private static final String TEXT = System.getProperty("zelesta.msa.clientId", "54fd49e4-2103-4044-9603-2b028c814ec3");
    private static final String TEXT_2 = TEXT.equals("54fd49e4-2103-4044-9603-2b028c814ec3")
        ? "/in_game_account_switcher_long_enough_uri_to_prevent_accidental_leaks_on_screensharing_even_if_you_have_like_extremely_big_screen_though_it_might_not_mork_but_we_will_try_it_anyway_to_prevent_funny_things_from_happening_or_something"
        : "/signin";
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();

    private MicrosoftAuth() {
    }

    public static MicrosoftAuth.Begin begin() throws IOException {
        return new MicrosoftAuth.Begin();
    }

    public static String describe(String var0) {
        String s = var0 == null ? "" : var0;

        return switch (s) {
            case "expired_token" -> "Sign-in took too long. Try again.";
            case "authorization_declined", "access_denied" -> "Sign-in was declined in the browser.";
            case "GAME_NOT_OWNED" -> "This Microsoft account doesn't own Minecraft.";
            case "NO_XBOX_ACCOUNT" -> "This Microsoft account has no Xbox profile. Create one at xbox.com.";
            case "XBOX_UNAVAILABLE_IN_REGION" -> "Xbox Live isn't available in this account's country.";
            case "ADULT_VERIFICATION_REQUIRED" -> "Microsoft needs age verification for this account.";
            case "CHILD_ACCOUNT_NEEDS_FAMILY" -> "A parent must add this account to a Microsoft family group.";
            case "MICROSOFT_REAUTH_REQUIRED" -> "This saved sign-in expired. Remove the account and add it again.";
            case "NETWORK" -> "Couldn't reach Microsoft. Check your connection.";
            default -> "Microsoft sign-in failed (" + var0 + ").";
        };
    }

    private static JsonObject priv_qnt(String var0) {
        try {
            JsonElement jsonelement = JsonParser.parseString(var0);
            return jsonelement.isJsonObject() ? jsonelement.getAsJsonObject() : new JsonObject();
        } catch (RuntimeException var2) {
            return new JsonObject();
        }
    }

    private static JsonObject priv_hnt(String var0, JsonObject var1, boolean var2) throws IOException, InterruptedException, MicrosoftAuth.Inner_ig {
        HttpResponse httpresponse = priv_dnt(
            HttpRequest.newBuilder(URI.create(var0))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(15L))
                .POST(BodyPublishers.ofString(var1.toString()))
                .build()
        );
        JsonObject jsonobject = priv_qnt((String)httpresponse.body());
        if (httpresponse.statusCode() >= 400 && (!var2 || !jsonobject.has("XErr"))) {
            throw new MicrosoftAuth.Inner_ig(priv_rnt(jsonobject, httpresponse.statusCode()));
        } else {
            return jsonobject;
        }
    }

    private static String priv_rnt(JsonObject var0, int var1) {
        return var0.has("error") && var0.get("error").isJsonPrimitive() ? var0.get("error").getAsString() : "HTTP_" + var1;
    }

    private static String priv_tnt(boolean var0) {
        String s = var0 ? "You're signed in" : "Sign-in didn't finish";
        String s1 = var0 ? "Go back to Zelesta. You can close this tab." : "Go back to Zelesta and try again.";
        return "<!DOCTYPE html><html><head><meta charset=\"utf-8\"><title>Zelesta</title><style>body{margin:0;height:100vh;display:flex;align-items:center;justify-content:center;background:#0e0e11;color:#ececf1;font-family:Segoe UI,system-ui,sans-serif}div{text-align:center}h1{font-size:22px;font-weight:600;margin:0 0 8px}p{margin:0;color:#9a9aa6;font-size:14px}</style></head><body><div><h1>"
            + s
            + "</h1><p>"
            + s1
            + "</p></div></body></html>";
    }

    public static Account renew(Account var0) throws IOException, InterruptedException, MicrosoftAuth.Inner_ig {
        if (var0.refreshToken().isBlank()) {
            throw new MicrosoftAuth.Inner_ig("MICROSOFT_REAUTH_REQUIRED");
        } else {
            try {
                MicrosoftAuth.Data_ef microsoftauth$data_ef = priv_cnt(
                    priv_knt(
                        "https://login.live.com/oauth20_token.srf",
                        Map.of(
                            "grant_type",
                            "refresh_token",
                            "client_id",
                            TEXT,
                            "refresh_token",
                            var0.refreshToken(),
                            "scope",
                            "XboxLive.signin XboxLive.offline_access"
                        )
                    )
                );
                return priv_jnt(microsoftauth$data_ef, var0.refreshToken());
            } catch (MicrosoftAuth.Inner_ig var2) {
                if ("invalid_grant".equals(var2.getMessage())) {
                    throw new MicrosoftAuth.Inner_ig("MICROSOFT_REAUTH_REQUIRED");
                } else {
                    throw var2;
                }
            }
        }
    }

    private static JsonObject priv_knt(String var0, Map<String, String> var1) throws IOException, InterruptedException, MicrosoftAuth.Inner_ig {
        LinkedHashMap<String, String> linkedhashmap = new LinkedHashMap<>(var1);
        StringBuilder stringbuilder = new StringBuilder();

        for (Entry entry : linkedhashmap.entrySet()) {
            if (!stringbuilder.isEmpty()) {
                stringbuilder.append('&');
            }

            stringbuilder.append(URLEncoder.encode((String)entry.getKey(), StandardCharsets.UTF_8))
                .append('=')
                .append(URLEncoder.encode((String)entry.getValue(), StandardCharsets.UTF_8));
        }

        HttpResponse httpresponse = priv_dnt(
            HttpRequest.newBuilder(URI.create(var0))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(15L))
                .POST(BodyPublishers.ofString(stringbuilder.toString()))
                .build()
        );
        JsonObject jsonobject = priv_qnt((String)httpresponse.body());
        if (httpresponse.statusCode() >= 400) {
            throw new MicrosoftAuth.Inner_ig(priv_rnt(jsonobject, httpresponse.statusCode()));
        } else {
            return jsonobject;
        }
    }

    private static Account priv_jnt(MicrosoftAuth.Data_ef var0, String var1) throws IOException, InterruptedException, MicrosoftAuth.Inner_ig {
        JsonObject jsonobject = new JsonObject();
        jsonobject.addProperty("AuthMethod", "RPS");
        jsonobject.addProperty("SiteName", "user.auth.xboxlive.com");
        String s4 = var0.access();
        jsonobject.addProperty("RpsTicket", "d=" + s4);
        JsonObject jsonobject1 = new JsonObject();
        jsonobject1.add("Properties", jsonobject);
        jsonobject1.addProperty("RelyingParty", "http://auth.xboxlive.com");
        jsonobject1.addProperty("TokenType", "JWT");
        JsonObject jsonobject2 = priv_hnt("https://user.auth.xboxlive.com/user/authenticate", jsonobject1, false);
        String s = jsonobject2.get("Token").getAsString();
        String s1 = jsonobject2.getAsJsonObject("DisplayClaims").getAsJsonArray("xui").get(0).getAsJsonObject().get("uhs").getAsString();
        JsonArray jsonarray = new JsonArray();
        jsonarray.add(s);
        JsonObject jsonobject3 = new JsonObject();
        jsonobject3.addProperty("SandboxId", "RETAIL");
        jsonobject3.add("UserTokens", jsonarray);
        JsonObject jsonobject4 = new JsonObject();
        jsonobject4.add("Properties", jsonobject3);
        jsonobject4.addProperty("RelyingParty", "rp://api.minecraftservices.com/");
        jsonobject4.addProperty("TokenType", "JWT");
        JsonObject jsonobject5 = priv_hnt("https://xsts.auth.xboxlive.com/xsts/authorize", jsonobject4, true);
        if (jsonobject5.has("XErr")) {
            long j = jsonobject5.get("XErr").getAsLong();
            throw new MicrosoftAuth.Inner_ig(
                j == 2148916233L
                    ? "NO_XBOX_ACCOUNT"
                    : (
                        j == 2148916235L
                            ? "XBOX_UNAVAILABLE_IN_REGION"
                            : (
                                j != 2148916236L && j != 2148916237L
                                    ? (j == 2148916238L ? "CHILD_ACCOUNT_NEEDS_FAMILY" : "XSTS_ERROR_" + j)
                                    : "ADULT_VERIFICATION_REQUIRED"
                            )
                    )
            );
        } else {
            JsonObject jsonobject6 = new JsonObject();
            String s5 = jsonobject5.get("Token").getAsString();
            jsonobject6.addProperty("identityToken", "XBL3.0 x=" + s1 + ";" + s5);
            JsonObject jsonobject7 = priv_hnt("https://api.minecraftservices.com/authentication/login_with_xbox", jsonobject6, false);
            String s2 = jsonobject7.get("access_token").getAsString();
            long i = System.currentTimeMillis() + jsonobject7.get("expires_in").getAsLong() * 1000L;
            HttpResponse httpresponse = priv_dnt(
                HttpRequest.newBuilder(URI.create("https://api.minecraftservices.com/minecraft/profile"))
                    .header("Authorization", "Bearer " + s2)
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(15L))
                    .GET()
                    .build()
            );
            if (httpresponse.statusCode() == 404) {
                throw new MicrosoftAuth.Inner_ig("GAME_NOT_OWNED");
            } else {
                JsonObject jsonobject8 = priv_qnt((String)httpresponse.body());
                if (httpresponse.statusCode() >= 400) {
                    throw new MicrosoftAuth.Inner_ig(priv_rnt(jsonobject8, httpresponse.statusCode()));
                } else {
                    String s3 = "";
                    boolean flag = false;
                    if (jsonobject8.has("skins")) {
                        for (JsonElement jsonelement : jsonobject8.getAsJsonArray("skins")) {
                            JsonObject jsonobject9 = jsonelement.getAsJsonObject();
                            if (jsonobject9.has("state") && "ACTIVE".equals(jsonobject9.get("state").getAsString()) && jsonobject9.has("url")) {
                                s3 = jsonobject9.get("url").getAsString();
                                flag = jsonobject9.has("variant") && "SLIM".equalsIgnoreCase(jsonobject9.get("variant").getAsString());
                            }
                        }
                    }

                    String s6 = jsonobject8.get("id").getAsString().replace("-", "");
                    UUID uuid = new UUID(Long.parseUnsignedLong(s6.substring(0, 16), 16), Long.parseUnsignedLong(s6.substring(16), 16));
                    String s7 = var0.refresh().isBlank() ? var1 : var0.refresh();
                    return new Account(true, jsonobject8.get("name").getAsString(), uuid, s7, s2, i, s3, flag);
                }
            }
        }
    }

    private static Map<String, String> priv_bnt(String var0) {
        HashMap hashmap = new HashMap();
        int i = var0.indexOf(63);
        if (i < 0) {
            return hashmap;
        } else {
            for (String s : var0.substring(i + 1).split("&")) {
                int j = s.indexOf(61);
                if (j > 0) {
                    hashmap.put(URLDecoder.decode(s.substring(0, j), StandardCharsets.UTF_8), URLDecoder.decode(s.substring(j + 1), StandardCharsets.UTF_8));
                }
            }

            return hashmap;
        }
    }

    private static MicrosoftAuth.Data_ef priv_cnt(JsonObject var0) {
        return new MicrosoftAuth.Data_ef(var0.get("access_token").getAsString(), var0.has("refresh_token") ? var0.get("refresh_token").getAsString() : "");
    }

    private static HttpResponse<String> priv_dnt(HttpRequest var0) throws InterruptedException, MicrosoftAuth.Inner_ig {
        try {
            return HTTP_CLIENT.send(var0, BodyHandlers.ofString());
        } catch (IOException var2) {
            throw new MicrosoftAuth.Inner_ig("NETWORK");
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Begin implements AutoCloseable {
        private final ServerSocket serverSocket = new ServerSocket(0, 8, InetAddress.getLoopbackAddress());
        private final String text;
        private final String text2;

        private Begin() throws IOException {
            this.serverSocket.setSoTimeout(500);
            byte[] abyte = new byte[16];
            new SecureRandom().nextBytes(abyte);
            this.text = HexFormat.of().formatHex(abyte);
            int j = this.serverSocket.getLocalPort();
            String s = MicrosoftAuth.TEXT_2;
            this.text2 = "http://localhost:" + j + s;
        }

        public String url() {
            String s4 = URLEncoder.encode(MicrosoftAuth.TEXT, StandardCharsets.UTF_8);
            String s5 = URLEncoder.encode("XboxLive.signin XboxLive.offline_access", StandardCharsets.UTF_8).replace("+", "%20");
            String s3 = this.text;
            String s2 = this.text2;
            return "https://login.live.com/oauth20_authorize.srf?client_id="
                + s4
                + "&response_type=code&scope="
                + s5
                + "&redirect_uri="
                + s2
                + "&state="
                + s3
                + "&prompt=select_account";
        }

        @Override
        public void close() throws IOException {
            this.serverSocket.close();
        }

        public Account finish(BooleanSupplier var1) throws IOException, InterruptedException, MicrosoftAuth.Inner_ig {
            long i = System.currentTimeMillis() + 300000L;

            while (System.currentTimeMillis() < i) {
                if (var1.getAsBoolean()) {
                    throw new MicrosoftAuth.Inner_ig("CANCELLED");
                }

                Socket socket;
                try {
                    socket = this.serverSocket.accept();
                } catch (SocketTimeoutException var11) {
                    continue;
                }

                Socket socket1 = socket;

                Map map;
                try {
                    socket.setSoTimeout(5000);
                    map = this.priv_pns(socket);
                } catch (Throwable var10) {
                    if (socket != null) {
                        try {
                            socket1.close();
                        } catch (Throwable var9) {
                            var10.addSuppressed(var9);
                        }
                    }

                    throw var10;
                }

                if (socket != null) {
                    socket.close();
                }

                if (map != null) {
                    if (map.containsKey("error")) {
                        throw new MicrosoftAuth.Inner_ig((String)map.get("error"));
                    }

                    String s = (String)map.get("code");
                    if (s != null && !s.isBlank()) {
                        LinkedHashMap linkedhashmap = new LinkedHashMap();
                        linkedhashmap.put("client_id", MicrosoftAuth.TEXT);
                        linkedhashmap.put("code", s);
                        linkedhashmap.put("grant_type", "authorization_code");
                        linkedhashmap.put("redirect_uri", this.text2);
                        linkedhashmap.put("scope", "XboxLive.signin XboxLive.offline_access");
                        return MicrosoftAuth.priv_jnt(
                            MicrosoftAuth.priv_cnt(MicrosoftAuth.priv_knt("https://login.live.com/oauth20_token.srf", linkedhashmap)), ""
                        );
                    }

                    throw new MicrosoftAuth.Inner_ig("NO_CODE");
                }
            }

            throw new MicrosoftAuth.Inner_ig("expired_token");
        }

        private Map<String, String> priv_pns(Socket var1) throws IOException {
            BufferedReader bufferedreader = new BufferedReader(new InputStreamReader(var1.getInputStream(), StandardCharsets.ISO_8859_1));
            String s = bufferedreader.readLine();

            String s1;
            do {
                s1 = bufferedreader.readLine();
            } while (s1 != null && !s1.isEmpty());

            String[] astring = s == null ? new String[0] : s.split(" ");
            Map map = null;
            if (astring.length >= 2 && astring[0].equals("GET") && astring[1].startsWith(MicrosoftAuth.TEXT_2)) {
                Map map1 = MicrosoftAuth.priv_bnt(astring[1]);
                if (this.text.equals(map1.get("state")) && (map1.containsKey("code") || map1.containsKey("error"))) {
                    map = map1;
                }
            }

            boolean flag = map != null && map.containsKey("code");
            byte[] abyte = (map == null ? "" : MicrosoftAuth.priv_tnt(flag)).getBytes(StandardCharsets.UTF_8);
            OutputStream outputstream = var1.getOutputStream();
            String s3 = map == null ? "404 Not Found" : "200 OK";
            int i = abyte.length;
            outputstream.write(
                ("HTTP/1.1 "
                        + s3
                        + "\r\nContent-Type: text/html; charset=UTF-8\r\nContent-Length: "
                        + i
                        + "\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n")
                    .getBytes(StandardCharsets.ISO_8859_1)
            );
            outputstream.write(abyte);
            outputstream.flush();
            return map;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ef(String access, String refresh) {
    }

    @Environment(EnvType.CLIENT)
    public static final class Inner_ig extends Exception {
        public Inner_ig(String var1) {
            super(var1);
        }
    }
}

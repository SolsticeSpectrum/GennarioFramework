package cz.gennario.gennarioframework.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.Data;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

// paper asks the placeholderapi pinger expansion, fabric pings the server itself
@Data
public class PingerManager {

    private static final int TIMEOUT = 2000;

    private String ip;
    private int port;

    public PingerManager(String ip, int port) {
        this.ip = ip;
        this.port = port;

        if (status() == null) {
            throw new RuntimeException("Server is offline or an error occurred while pinging the server: "+ip+":"+port+"!");
        }
    }

    public boolean isOnline() {
        return status() != null;
    }

    public int getOnlinePlayers() {
        return players("online");
    }

    public int getMaxPlayers() {
        return players("max");
    }

    public String getMotd() {
        JsonElement description = require().get("description");
        return description.isJsonPrimitive() ? description.getAsString() : text(description.getAsJsonObject());
    }

    public String getVersion() {
        String[] words = getFullVersion().split(" ");
        return words[words.length - 1];
    }

    public String getFullVersion() {
        return require().getAsJsonObject("version").get("name").getAsString();
    }

    private int players(String key) {
        return require().getAsJsonObject("players").get(key).getAsInt();
    }

    private static String text(JsonObject component) {
        StringBuilder text = new StringBuilder(component.has("text") ? component.get("text").getAsString() : "");
        if (component.has("extra")) {
            component.getAsJsonArray("extra").forEach(part -> text.append(part.isJsonPrimitive()
                    ? part.getAsString() : text(part.getAsJsonObject())));
        }
        return text.toString();
    }

    private JsonObject require() {
        JsonObject status = status();
        if (status == null) throw new IllegalStateException("Server is offline: " + ip + ":" + port);
        return status;
    }

    // server list ping: handshake with next state 1, then a status request
    private JsonObject status() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(ip, port), TIMEOUT);
            socket.setSoTimeout(TIMEOUT);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream handshake = new DataOutputStream(bytes);
            handshake.writeByte(0);
            varInt(handshake, -1);
            byte[] host = ip.getBytes(StandardCharsets.UTF_8);
            varInt(handshake, host.length);
            handshake.write(host);
            handshake.writeShort(port);
            varInt(handshake, 1);
            varInt(out, bytes.size());
            out.write(bytes.toByteArray());
            out.write(new byte[]{1, 0});

            varInt(in);
            varInt(in);
            byte[] json = new byte[varInt(in)];
            in.readFully(json);
            return JsonParser.parseString(new String(json, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static void varInt(DataOutputStream out, int value) throws IOException {
        while ((value & ~0x7F) != 0) {
            out.writeByte(value & 0x7F | 0x80);
            value >>>= 7;
        }
        out.writeByte(value);
    }

    private static int varInt(DataInputStream in) throws IOException {
        int value = 0;
        for (int shift = 0; shift < 35; shift += 7) {
            byte b = in.readByte();
            value |= (b & 0x7F) << shift;
            if (b >= 0) return value;
        }
        throw new IOException("Bad varint");
    }
}

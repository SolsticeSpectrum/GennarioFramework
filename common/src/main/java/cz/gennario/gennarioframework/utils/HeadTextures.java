package cz.gennario.gennarioframework.utils;

import org.json.JSONObject;

import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;

// player skin lookups for heads, used by HeadItem on both platforms
public final class HeadTextures {

    private HeadTextures() {
    }

    public static String ofPlayer(String username) {
        try {
            JSONObject id = read("https://api.minetools.eu/uuid/" + username);
            String uuid = id.isNull("id") ? "" : id.get("id").toString();
            JSONObject profile = read("https://api.minetools.eu/profile/" + uuid);
            return profile.getJSONObject("raw").getJSONArray("properties").getJSONObject(0).get("value").toString();
        } catch (Exception ex) {
            return "none";
        }
    }

    private static JSONObject read(String url) throws Exception {
        try (InputStream in = URI.create(url).toURL().openStream()) {
            return new JSONObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

}

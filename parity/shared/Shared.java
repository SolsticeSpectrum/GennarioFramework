import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import cz.gennario.gennarioframework.utils.BaseMath;
import cz.gennario.gennarioframework.utils.ColorFormat;
import cz.gennario.gennarioframework.utils.HashmapUtils;
import cz.gennario.gennarioframework.utils.TextFormats;
import cz.gennario.gennarioframework.utils.Utils;
import cz.gennario.gennarioframework.utils.replacement.ReplacementPackage;

import cz.gennario.gennarioframework.utils.StringReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Callable;

// cases that compile unchanged against both sides
public final class Shared {

    public final List<String> out = new ArrayList<>();

    public void put(String label, Callable<Object> call) {
        String value;
        try {
            value = String.valueOf(call.call());
        } catch (Throwable e) {
            value = "threw " + e.getClass().getSimpleName();
        }
        out.add(label + "\t" + value.replace("\\", "\\\\").replace("\n", "\\n"));
    }

    public void run(List<String> colors) {
        for (int i = 0; i < colors.size(); i++) {
            String s = colors.get(i);
            put("colorize " + i, () -> Utils.colorize(s));
            for (ColorFormat format : ColorFormat.values()) {
                put("format " + format + " " + i, () -> TextFormats.apply(s, format));
            }
        }
        for (int sec : new int[]{0, 1, 59, 60, 61, 3599, 3600, 90061, -5}) put("secToMin " + sec, () -> BaseMath.secToMin(sec));

        Map<String, Long> map = new LinkedHashMap<>();
        map.put("a", 1L);
        map.put("b b", 5000000000L);
        put("mapToString", () -> HashmapUtils.mapToString(map));
        put("mapToString empty", () -> HashmapUtils.mapToString(new LinkedHashMap<>()));
        for (String s : new String[]{"none", "", "{\"list\":[{\"key\":\"a\",\"value\":3}]}", "junk"}) {
            put("loadFromString " + s, () -> new TreeMap<>(HashmapUtils.loadFromString(s, String.class, Long.class)));
        }

        put("replacements", () -> new ReplacementPackage().append("%a%", "x").append("%b%", 5).append("%a%", "y")
                .replace("%a% %b% %c% %A%"));
        put("replacements colorize", () -> new ReplacementPackage().append("%a%", "&cx").colorize().replace("%a% &a"));

        for (String s : new String[]{"name:bob", "name:bob;age:3", "age", "", "x:1 y:2"}) {
            put("valueExist " + s, () -> Utils.valueExist(new StringReader(s), "name"));
            put("getData " + s, () -> Utils.getData(new StringReader(s), "name"));
        }
    }

    // key order differs between serializers
    public static String canon(JsonElement json) {
        if (json instanceof JsonObject object) {
            StringBuilder b = new StringBuilder("{");
            new TreeMap<>(object.asMap()).forEach((k, v) -> {
                if (!k.equals("DataVersion")) b.append(k).append(':').append(canon(v)).append(',');
            });
            return b.append('}').toString();
        }
        if (json instanceof JsonArray array) {
            StringBuilder b = new StringBuilder("[");
            array.forEach(v -> b.append(canon(v)).append(','));
            return b.append(']').toString();
        }
        return json.toString();
    }

}

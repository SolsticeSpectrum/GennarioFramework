package cz.gennario.gennarioframework.platform.fabric;

import cz.gennario.gennarioframework.utils.placeholder.PolyPlaceholder;
import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.ServerPlaceholderContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// stands in for PlaceholderAPI: framework placeholders keep their %identifier_params% form,
// other mods' placeholders use the %namespace:path argument% form of placeholder-api
public final class Placeholders {

    private static final Pattern FRAMEWORK = Pattern.compile("%([A-Za-z0-9-]+)_([^%\\s]+)%");
    private static final Pattern OTHER = Pattern.compile("%[a-z0-9_.-]+:[^%]+%");
    private static final Map<String, PolyPlaceholder> EXPANSIONS = new ConcurrentHashMap<>();

    private Placeholders() {
    }

    public static void register(PolyPlaceholder expansion) {
        EXPANSIONS.put(expansion.getIdentifier().toLowerCase(), expansion);
    }

    public static void unregister(PolyPlaceholder expansion) {
        EXPANSIONS.remove(expansion.getIdentifier().toLowerCase(), expansion);
    }

    public static String apply(ServerPlayer player, String text) {
        if (text.indexOf('%') < 0) return text;
        Matcher matcher = FRAMEWORK.matcher(text);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            PolyPlaceholder expansion = EXPANSIONS.get(matcher.group(1).toLowerCase());
            String value = expansion == null ? matcher.group() : expansion.onRequest(player, matcher.group(2));
            matcher.appendReplacement(out, Matcher.quoteReplacement(value));
        }
        text = matcher.appendTail(out).toString();
        return OTHER.matcher(text).find() ? others(player, text) : text;
    }

    private static String others(ServerPlayer player, String text) {
        MinecraftServer server = ModPlugin.getServer();
        if (server == null) return text;
        ServerPlaceholderContext context = player == null
                ? ServerPlaceholderContext.of(server)
                : ServerPlaceholderContext.of(player);
        ParserContext parser = context.asParserContext();
        return TextFormat.toLegacy(eu.pb4.placeholders.api.Placeholders.SERVER_PLACEHOLDER_PARSER
                .parseComponent(text, parser));
    }

}

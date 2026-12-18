package cz.gennario.gennarioframework.commands.argument;

import cz.gennario.gennarioframework.commands.tabcomplete.TabContext;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.Worlds;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;

public class WorldArgument extends Argument<ServerLevel> {

    public WorldArgument(String name) {
        super(name, ServerLevel.class);
    }

    @Override
    public ServerLevel parse(String input) throws ArgumentParseException {
        ServerLevel world = Worlds.level(ModPlugin.getServer(), input);
        if (world == null) {
            throw new ArgumentParseException(input, "world name");
        }
        return world;
    }

    @Override
    public String getTypeName() {
        return "world";
    }

    @Override
    protected List<String> getDefaultCompletions(TabContext context) {
        List<String> names = new ArrayList<>();
        ModPlugin.getServer().getAllLevels().forEach(level -> names.add(Worlds.name(level)));
        return names;
    }

}

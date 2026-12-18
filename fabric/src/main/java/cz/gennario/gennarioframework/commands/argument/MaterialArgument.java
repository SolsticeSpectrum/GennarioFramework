package cz.gennario.gennarioframework.commands.argument;

import cz.gennario.gennarioframework.commands.tabcomplete.TabContext;
import cz.gennario.gennarioframework.platform.fabric.FabricItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

import java.util.List;

public class MaterialArgument extends Argument<Item> {

    public MaterialArgument(String name) {
        super(name, Item.class);
    }

    @Override
    public Item parse(String input) throws ArgumentParseException {
        try {
            return FabricItem.type(input);
        } catch (IllegalArgumentException e) {
            throw new ArgumentParseException(input, "material name", e);
        }
    }

    @Override
    public String getTypeName() {
        return "material";
    }

    @Override
    protected List<String> getDefaultCompletions(TabContext context) {
        return BuiltInRegistries.ITEM.keySet().stream().map(id -> id.getPath()).toList();
    }

}

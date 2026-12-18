package cz.gennario.gennarioframework.commands.argument;

import cz.gennario.gennarioframework.commands.tabcomplete.TabContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

import java.util.List;

public class EntityTypeArgument extends Argument<EntityType> {

    public EntityTypeArgument(String name) {
        super(name, EntityType.class);
    }

    @Override
    public EntityType parse(String input) throws ArgumentParseException {
        Identifier id = Identifier.tryParse(input.toLowerCase());
        if (id == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            throw new ArgumentParseException(input, "entity type");
        }
        return BuiltInRegistries.ENTITY_TYPE.getValue(id);
    }

    @Override
    public String getTypeName() {
        return "entity_type";
    }

    @Override
    protected List<String> getDefaultCompletions(TabContext context) {
        return BuiltInRegistries.ENTITY_TYPE.keySet().stream().map(id -> id.getPath()).toList();
    }

}

package cz.gennario.gennarioframework.mixin;

import cz.gennario.gennarioframework.platform.fabric.Visibility;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin implements Visibility.Tracker {

    // the value type is package private
    @Shadow
    @Final
    private Int2ObjectMap<Object> entityMap;

    @Override
    public Visibility.Tracked gennario$tracked(int entityId) {
        return (Visibility.Tracked) entityMap.get(entityId);
    }

}

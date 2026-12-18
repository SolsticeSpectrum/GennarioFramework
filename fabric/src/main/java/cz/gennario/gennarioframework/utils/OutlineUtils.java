package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.platform.Pos;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import cz.gennario.gennarioframework.platform.fabric.Worlds;

import java.util.ArrayList;
import java.util.List;

public final class OutlineUtils {

    public static List<Pos> calculateOutline(ServerLevel level, BlockPos block, double space) {
        Pos clone = new Pos(Worlds.name(level), block.getX(), block.getY(), block.getZ(), 0, 0);
        List<Pos> locations = new ArrayList<>();

        locations.addAll(MathUtils.drawLine(clone, clone.add(1, 0, 0), space));
        locations.addAll(MathUtils.drawLine(clone, clone.add(0, 1, 0), space));
        locations.addAll(MathUtils.drawLine(clone, clone.add(0, 0, 1), space));
        locations.addAll(MathUtils.drawLine(clone.add(1, 1, 0), clone.add(1, 0, 0), space));
        locations.addAll(MathUtils.drawLine(clone.add(1, 1, 0), clone.add(1, 1, 1), space));

        locations.addAll(MathUtils.drawLine(clone.add(1, 1, 0), clone.add(0, 1, 0), space));

        locations.addAll(MathUtils.drawLine(clone.add(0, 1, 1), clone.add(0, 0, 1), space));
        locations.addAll(MathUtils.drawLine(clone.add(0, 1, 1), clone.add(1, 1, 1), space));
        locations.addAll(MathUtils.drawLine(clone.add(0, 1, 1), clone.add(0, 1, 0), space));
        locations.addAll(MathUtils.drawLine(clone.add(1, 0, 1), clone.add(0, 0, 1), space));
        locations.addAll(MathUtils.drawLine(clone.add(1, 0, 1), clone.add(1, 1, 1), space));
        locations.addAll(MathUtils.drawLine(clone.add(1, 0, 1), clone.add(1, 0, 0), space));

        return locations;
    }

    public static void connectOutLinesList(List<Pos> outlines) {
        List<Pos> locations = new ArrayList<>();
        for (Pos outline : outlines) {
            boolean canCreate = true;
            for (Pos location : locations) {
                if (outline.distance(location) <= 0.15) {
                    canCreate = false;
                    break;
                }
            }
            if(canCreate) locations.add(outline);
        }
        outlines.clear();
        outlines.addAll(locations);
    }

}

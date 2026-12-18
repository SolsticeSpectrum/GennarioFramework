package cz.gennario.gennarioframework.utils;
import cz.gennario.gennarioframework.platform.Pos;
import cz.gennario.gennarioframework.platform.fabric.ModPlugin;
import cz.gennario.gennarioframework.platform.fabric.Worlds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;

/**
 * It's a utility class that contains methods for generating random numbers, converting seconds to minutes, drawing arcs,
 * drawing lines, drawing circles, and calculating the Y value of a point on an arc
 */
public class MathUtils extends BaseMath {

    protected MathUtils() {
    }


    /**
     * It draws a line between two points, then adds a height to each point based on the arc formula
     *
     * @param from The starting location
     * @param to The location to draw the arc to
     * @param points The amount of points you want to draw.
     * @param offset The height of the arc
     * @return A list of locations
     */
    public static List<Pos> calculateArc(Pos from, Pos to, int points, double offset) {
        List<Pos> locations = new ArrayList<>();

        Pos toCopy = to.withY(from.y());

        int point = 1;
        for (Pos location : drawLine(from, toCopy, (from.distance(toCopy) / points))) {
            double height = calculateArcPointLocation(points, point, offset, from, to);
            locations.add(location.add(0, height, 0));
            point++;
        }

        return locations;
    }

    /**
     * It calculates the Y value of a point on an arc
     *
     * @param points The amount of points in the arc.
     * @param point The current point in the arc
     * @param offset The offset of the arc.
     * @param from The location to start the arc from.
     * @param to The location to teleport to
     * @return The y-coordinate of the point on the arc.
     */
    private static double calculateArcPointLocation(int points, int point, double offset, Pos from, Pos to) {
        int originalPoint = point;
        boolean bigger = point > (points / 2);
        double maxY = (to.y() - from.y()) + offset;
        double jump = maxY / points;
        double finalY = (maxY / (points / 2)) * point;
        if (bigger) {
            point = (points / 2) - (point - (points / 2));
            finalY = ((offset / (points / 2)) * point) + (to.y() - from.y());
        }
        return finalY;
    }

    /**
     * It takes two locations, and returns a list of locations that are spaced out by a certain distance
     *
     * @param point1 The first point of the line
     * @param point2 The second point of the line.
     * @param space The distance between each point
     * @return A list of locations
     */
    public static List<Pos> drawLine(Pos point1, Pos point2, double space) {
        List<Pos> locations = new ArrayList<>();
        double distance = point1.distance(point2);
        double dx = point2.x() - point1.x(), dy = point2.y() - point1.y(), dz = point2.z() - point1.z();
        double scale = space / Math.sqrt(dx * dx + dy * dy + dz * dz);
        double x = point1.x(), y = point1.y(), z = point1.z();
        double length = 0;
        for (; length < distance; length += space) {
            locations.add(new Pos(point1.world(), x, y, z, 0, 0));
            x += dx * scale;
            y += dy * scale;
            z += dz * scale;
        }
        return locations;
    }

    /**
     * It draws a circle with the given radius, points, direction and type
     *
     * @param location The center of the circle
     * @param points The amount of points you want to draw.
     * @param radius The radius of the circle
     * @param direction The direction of the circle.
     * @param type The type of circle you want to draw.
     * @return A list of locations.
     */
    public static List<Pos> drawCircle(Pos location, int points, double radius, String direction, String type) {
        List<Pos> locations = new ArrayList<>();
        for (int i = 0; i < points; i++) {
            double angle = 2 * Math.PI * i / points;
            if (direction.equals("RIGHT")) {
                Pos point = null;
                if(type.equalsIgnoreCase("VERTICAL")) {
                    point = location.add(radius * Math.cos(angle), radius * Math.sin(angle),  0.0d);
                }else {
                    point = location.add(radius * Math.cos(angle), 0.0d, radius * Math.sin(angle));
                }
                locations.add(point);
            } else if (direction.equals("LEFT")) {
                Pos point = null;
                if(type.equalsIgnoreCase("VERTICAL")) {
                    point = location.add(0.0d, radius * Math.sin(angle), radius * Math.cos(angle));
                }else {
                    point = location.add(radius * Math.sin(angle), 0.0d, radius * Math.cos(angle));
                }
                locations.add(point);
            }
        }
        return locations;
    }


    public static List<Pos> calculatePath(Pos start, double groundLevel, double gravity, double bounceFactor) {
        List<Pos> path = new ArrayList<>();
        double velocityY = 0;
        double y = start.y();

        // Pád k zemi
        while (y > groundLevel) {
            path.add(start.withY(y).withYaw(0).withPitch(0));
            velocityY -= gravity; // Simulace gravitace
            y += velocityY;
        }

        // Ujistíme se, že pád končí na groundLevel
        y = groundLevel;
        path.add(start.withY(y).withYaw(0).withPitch(0));

        // Simulace malého odrazu
        velocityY = -velocityY * bounceFactor; // Inverzní rychlost s tlumením
        while (velocityY > 0) {
            y += velocityY;
            path.add(start.withY(y).withYaw(0).withPitch(0));
            velocityY -= gravity; // Gravitace zpomaluje odraz
        }

        // Pád k zemi
        while (y > groundLevel) {
            path.add(start.withY(y).withYaw(0).withPitch(0));
            velocityY -= gravity; // Simulace gravitace
            y += velocityY;
        }

        // Ujistíme se, že pád končí na groundLevel
        y = groundLevel;
        path.add(start.withY(y).withYaw(0).withPitch(0));


        return path;
    }

    public static List<Pos> fallingPathWithDirection(Pos start, double groundLevel, double yawDirection, double pushAmount) {
        List<Pos> path = new ArrayList<>();

        double push = pushAmount;
        double velocityY = 0;
        boolean direction = true;

        Pos clone = start.withYaw((float) yawDirection).withPitch(0);
        ServerLevel level = Worlds.level(ModPlugin.getServer(), start.world());

        while (clone.y() > groundLevel) {
            Pos prediction = clone.forward(direction ? push : -push).add(0, -velocityY, 0);

            if (!level.getBlockState(BlockPos.containing(prediction.x(), prediction.y(), prediction.z())).isAir()) {
                direction = !direction;
            } else {
                clone = prediction;
            }

            if (velocityY <= 0) {
                velocityY += 0.04;
            } else {
                velocityY = velocityY * 1.3;
            }

            if (push > 0) {
                push = push * 0.9;
            }

            path.add(clone);
        }

        return path;
    }
}

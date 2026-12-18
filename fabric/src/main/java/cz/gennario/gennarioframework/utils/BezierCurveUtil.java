package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.platform.Pos;

import java.util.ArrayList;
import java.util.List;

public final class BezierCurveUtil {

    public static List<Pos> bezierCurveDisplay(Pos playerLocation, Pos targetLocation, double offset, int amount) {
        double half = playerLocation.distance(targetLocation) / 2;
        Pos upperPoint = playerLocation.forward(half);
        upperPoint = upperPoint.withPitch(upperPoint.pitch() - 90).forward(offset);
        return bezierCurveDisplay(amount, playerLocation, targetLocation, upperPoint);
    }

    public static List<Pos> bezierCurveDisplay2(Pos playerLocation, Pos targetLocation, double offset, int amount) {
        List<Pos> locations = MathUtils.drawLine(playerLocation, targetLocation, (playerLocation.distance(targetLocation) / 2)-0.1);
        Pos upperPoint = locations.get(1);
        upperPoint = upperPoint.add(0, offset, 0);
        return bezierCurveDisplay(amount, playerLocation, targetLocation, upperPoint);
    }

    public static List<Pos> bezierCurveDisplay(int amount, Pos playerLocation, Pos targetLocation, Pos upperPoint) {
        Pos p0 = playerLocation;
        Pos p1 = upperPoint;
        Pos p2 = targetLocation; //these 3 locations were debugged and are valid.
        return bezierCurve(amount, p0, p1, p2);
    }


    public static Pos bezierPoint(float t, Pos p0, Pos p1, Pos p2) {
        float a = (1 - t) * (1 - t);
        float b = 2 * (1 - t) * t;
        float c = t * t;

        Pos p = new Pos(p0.world(),
                p0.x() * a + p1.x() * b + p2.x() * c,
                p0.y() * a + p1.y() * b + p2.y() * c,
                p0.z() * a + p1.z() * b + p2.z() * c,
                p0.yaw(), p0.pitch());
        return p;
    }

    public static List<Pos> bezierCurve(int segmentCount, Pos p0, Pos p1, Pos p2) {
        List<Pos> points = new ArrayList<Pos>();
        for (int i = 1; i < segmentCount; i++) {
            float t = i / (float) segmentCount;
            points.add(bezierPoint(t, p0, p1, p2));
        }
        return points;
    }

}
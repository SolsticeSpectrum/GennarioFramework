package cz.gennario.gennarioframework.utils;

import cz.gennario.gennarioframework.platform.Pos;

import java.text.DecimalFormat;

public final class LocationUtils {

    public static Pos getLocation(String s) {
        String[] splitted = s.replace(")", "").split("\\(");
        if (splitted.length == 2) {
            String world = splitted[0];

            String[] split = splitted[1].split(",");
            double x = Double.parseDouble(split[0]);
            double y = Double.parseDouble(split[1]);
            double z = Double.parseDouble(split[2]);
            double yaw = 0;
            double pitch = 0;
            if(split.length > 3) yaw = Double.parseDouble(split[3]);
            if(split.length > 4) pitch = Double.parseDouble(split[4]);

            return new Pos(world, x, y, z, (float) yaw, (float) pitch);
        }
        return null;
    }
    public static String locationToString(Pos location) {
        return locationToString(location, true, true);
    }

    public static String locationToString(Pos location, boolean yaw, boolean pitch) {
        String loc = location.world() + "(";
        DecimalFormat format = new DecimalFormat("0.00");
        loc += format.format(location.x()) + ",";
        loc += format.format(location.y()) + ",";
        loc += format.format(location.z());
        if (yaw) if(location.yaw() != 0) loc += "," + Math.round(location.yaw());
        if (pitch) if(location.pitch() != 0) loc += "," + Math.round(location.pitch());
        loc += ")";
        return loc;
    }

    public static String locationToStringCenter(Pos location) {
        return locationToStringCenter(location, true, true);
    }

    public static String locationToStringCenter(Pos location, boolean yaw, boolean pitch) {
        String loc = location.world() + "(";
        DecimalFormat format = new DecimalFormat("0.00");
        loc += format.format((Math.floor(location.x()) + 0.5)) + ",";
        loc += format.format(location.y()) + ",";
        loc += format.format((Math.floor(location.z())) + 0.5);
        if (yaw) if(location.yaw() != 0) loc += "," + Math.round(location.yaw());
        if (pitch) if(location.pitch() != 0) loc += "," + Math.round(location.pitch());
        loc += ")";
        return loc;
    }

}

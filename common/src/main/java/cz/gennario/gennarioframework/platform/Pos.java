package cz.gennario.gennarioframework.platform;

// immutable location, same yaw/pitch conventions as minecraft
public record Pos(String world, double x, double y, double z, float yaw, float pitch) {

    // format: world(x,y,z[,yaw[,pitch]])
    public static Pos parse(String s) {
        String[] parts = s.replace(")", "").split("\\(");
        if (parts.length != 2) return null;
        String[] n = parts[1].split(",");
        return new Pos(parts[0],
                Double.parseDouble(n[0]), Double.parseDouble(n[1]), Double.parseDouble(n[2]),
                n.length > 3 ? Float.parseFloat(n[3]) : 0,
                n.length > 4 ? Float.parseFloat(n[4]) : 0);
    }

    public Pos add(double dx, double dy, double dz) {
        return new Pos(world, x + dx, y + dy, z + dz, yaw, pitch);
    }

    // moves along the direction the position is facing
    public Pos forward(double distance) {
        double horizontal = Math.cos(Math.toRadians(pitch));
        return add(-horizontal * Math.sin(Math.toRadians(yaw)) * distance,
                -Math.sin(Math.toRadians(pitch)) * distance,
                horizontal * Math.cos(Math.toRadians(yaw)) * distance);
    }

    public Pos withYaw(float yaw) {
        return new Pos(world, x, y, z, yaw, pitch);
    }

    public Pos turn(float degrees) {
        return withYaw(yaw + degrees);
    }

    public Pos withPitch(float pitch) {
        return new Pos(world, x, y, z, yaw, pitch);
    }

    public Pos withY(double y) {
        return new Pos(world, x, y, z, yaw, pitch);
    }

    public double distance(Pos other) {
        if (!world.equals(other.world)) return Double.MAX_VALUE;
        double dx = x - other.x, dy = y - other.y, dz = z - other.z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

}

package com.lumina.visuals.waypoint;

public class Waypoint {
    private final String name;
    private final double x;
    private final double y;
    private final double z;
    private final int color;

    public Waypoint(String name, double x, double y, double z, int color) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.color = color;
    }

    public String getName() { return name; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public int getColor() { return color; }
}

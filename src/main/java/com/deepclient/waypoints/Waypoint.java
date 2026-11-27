package com.deepclient.waypoints;

/** 单个航点 */
public class Waypoint {

    public String name;
    public double x, y, z;
    /** ARGB 颜色 */
    public int color = 0xFFDD4B39;
    public boolean visible = true;

    public Waypoint() {
    }

    public Waypoint(String name, double x, double y, double z) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Waypoint(String name, double x, double y, double z, int color) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.color = color;
    }

    public double distanceTo(double px, double py, double pz) {
        return Math.sqrt((x - px) * (x - px) + (y - py) * (y - py) + (z - pz) * (z - pz));
    }
}

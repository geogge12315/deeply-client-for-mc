package com.deepclient.waypoints;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** 航点全局存储（渲染于 World 线，配置一并保存） */
public class WaypointStore {

    private static final List<Waypoint> waypoints = new ArrayList<>();

    public static List<Waypoint> all() {
        return waypoints;
    }

    public static void add(Waypoint wp) {
        waypoints.add(wp);
    }

    public static boolean removeByName(String name) {
        Iterator<Waypoint> it = waypoints.iterator();
        while (it.hasNext()) {
            if (it.next().name.equalsIgnoreCase(name)) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public static Waypoint byName(String name) {
        for (Waypoint wp : waypoints) if (wp.name.equalsIgnoreCase(name)) return wp;
        return null;
    }

    public static void clear() {
        waypoints.clear();
    }
}

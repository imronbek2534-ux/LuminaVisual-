package com.lumina.visuals.waypoint;

import java.util.ArrayList;
import java.util.List;

public class WaypointManager {
    private final List<Waypoint> waypoints = new ArrayList<>();

    public void addWaypoint(String name, double x, double y, double z) {
        waypoints.add(new Waypoint(name, x, y, z, 0xFF43E97B));
    }

    public void removeWaypoint(int index) {
        if (index >= 0 && index < waypoints.size()) {
            waypoints.remove(index);
        }
    }

    public List<Waypoint> getWaypoints() {
        return waypoints;
    }
}

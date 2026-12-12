package com.camelgames.doomsdayserver.configs.survivalwar;

import com.camelgames.doomsdayserver.configs.Row;

import java.util.ArrayList;
import java.util.List;

public class SurvivalWarZoneConfig {
    private int id;
    private int x;
    private int y;
    private int z;
    private String coordinate;
    private int[] center;

    @Override
    public String toString() {
        return "id:" + id + "|c:" + coordinate + "|center:" + center[0] + "," + center[1] + "," + center[2];
    }


    private List<Long> nodeIds = new ArrayList<>();

    public void init(Row row) {
        id = row.getInt("zoneid");
        coordinate = row.getString("zonecoordinate");
        String[] arr = coordinate.split(",");
        x = Integer.parseInt(arr[0]);
        y = Integer.parseInt(arr[1]);
        z = Integer.parseInt(arr[2]);
        String centerStr = row.getString("center");
        arr = centerStr.split(",");
        center = new int[arr.length];
        for (int i = 0; i < arr.length; i++) {
            center[i] = Integer.parseInt(arr[i]);
        }
    }

    public void addNodeId(long nodeId) {
        this.nodeIds.add(nodeId);
    }

    public int getId() {
        return id;
    }

    public String getCoordinate() {
        return coordinate;
    }

    public List<Long> getNodeIds() {
        return nodeIds;
    }

    public List<String> getAdjacentZone() {
        List<String> zones = new ArrayList<>();
        zones.add((x + 1) + "," + (y - 1) +"," + z);
        zones.add((x - 1) + "," + (y + 1) +"," + z);
        zones.add(x + "," + (y - 1) +"," + (z + 1));
        zones.add(x + "," + (y + 1) +"," + (z - 1));
        zones.add((x + 1) + "," + y +"," + (z - 1));
        zones.add((x - 1) + "," + y +"," + (z + 1));
        return zones;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public int[] getCenter() {
        return center;
    }
}

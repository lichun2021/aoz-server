package com.camelgames.doomsdayserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class MapZone {
    public final static int width = 10;
    public final static int height = 10;
    protected int index;
//    private int x;
//    private int y;
    List<Long> troops;
    List<Long> portalLines;
    List<Long> nodes;
    List<Long> watchers;

    protected MapZone(int index) {
        this.index = index;
//        x = index % (WorldMapManager.instance.getZoneWidth());
//        y = index / (WorldMapManager.instance.getZoneWidth());

        troops = new CopyOnWriteArrayList<Long>();
        portalLines = new CopyOnWriteArrayList<Long>();
        nodes = new CopyOnWriteArrayList<Long>();
        watchers = new CopyOnWriteArrayList<Long>();
    }

    public List<Long> getTroops() {
        return Collections.unmodifiableList(troops);
    }

    public List<Long> getPortalLines() {
        return Collections.unmodifiableList(portalLines);
    }

    public List<Long> getWatchers() {
        return Collections.unmodifiableList(watchers);
    }

    public List<Long> getNodes() {
        List<Long> nodeIds = new ArrayList<Long>();
        nodeIds.addAll(nodes);
        return nodeIds;
    }

    public int getIndex() {
        return index;
    }

    public void removeNode(long nodeId) {
        nodes.remove(nodeId);
    }

    public void addTroop(long troopId) {
        if (!troops.contains(troopId)) {
            troops.add(troopId);
        }
    }

    public void removeTroop(long troopId) {
        troops.remove(troopId);
    }

    public void addPortalLine(long portalLineId) {
        if (!portalLines.contains(portalLineId)) {
            portalLines.add(portalLineId);
        }
    }

    public void removePortalLine(long portalLineId) {
        portalLines.remove(portalLineId);
    }

    public void addNode(long nodeId) {
        if (!nodes.contains(nodeId)) {
            nodes.add(nodeId);
        }
    }

    public void addWatcher(long userId) {
        if (!watchers.contains(userId)) {
            watchers.add(userId);
        }
    }

    public void removeWatcher(long userId) {
        watchers.remove(userId);
    }

    public static int xyToIndex(int x, int y) {
        int zoneX = x / MapZone.width;
        int zoneY = y / MapZone.height;
        return zoneY * WorldMapManager.instance.getZoneWidth() + zoneX;
    }
    public static int zoneXYToIndex(int zoneX, int zoneY) {
        return zoneY * WorldMapManager.instance.getZoneWidth() + zoneX;
    }

    public int x() {
        return index % (WorldMapManager.instance.getZoneWidth());
    }

    public int y() {
        return index / (WorldMapManager.instance.getZoneWidth());
    }
}

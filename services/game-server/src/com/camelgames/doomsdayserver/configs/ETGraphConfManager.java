package com.camelgames.doomsdayserver.configs;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ETGraphConfManager {
    public static ETGraphConfManager instance = new ETGraphConfManager();

    private Map<Integer, ETGraphConf> graphConfMap = new HashMap<>();

    public Map<Integer, ETGraphConf> getGraphConfMap() {
        return graphConfMap;
    }

    public void setGraphConfMap(Map<Integer, ETGraphConf> graphConfMap) {
        this.graphConfMap = graphConfMap;
    }

    public boolean isNodeOpen(int mid, int nodeId, List<Integer> passed) {
        ETNodeConf conf = graphConfMap.get(mid).getGraphs().get(nodeId);
        for (int nid : conf.getConnections().keySet()) {
            if (passed.contains(nid)) {
                return true;
            }
        }
        return false;
    }


}

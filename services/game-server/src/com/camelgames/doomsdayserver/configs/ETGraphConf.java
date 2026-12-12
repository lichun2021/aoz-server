package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingNodeType;
import com.google.common.collect.Sets;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ETGraphConf {
    private Map<Integer, ETNodeConf> graphs = new HashMap<>();

    private int start = -1;
    private int end = -1;

    public Map<Integer, ETNodeConf> getGraphs() {
        return graphs;
    }

    public void setGraphs(Map<Integer, ETNodeConf> graphs) {
        this.graphs = graphs;
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getEnd() {
        return end;
    }

    public void setEnd(int end) {
        this.end = end;
    }
    
    public Set<Integer> getNodeIds(EmergencyTrainingNodeType nodeType) {
        return Sets.newHashSet(this.graphs.values().stream()
                .filter(n -> n.getNodeType().equals(nodeType))
                .map(ETNodeConf::getId)
                .collect(Collectors.toSet()));
    }
    
    public Set<Integer> getEventNodeIds() {
        return this.graphs.values().stream()
                .filter(n -> n.getNodeType().equals(EmergencyTrainingNodeType.RANDOM_EVENT) || n.hasRandomEvent())
                .map(ETNodeConf::getId)
                .collect(Collectors.toSet());
    }
    
}

package com.camelgames.doomsdayserver.configs;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingGraphType;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingNodeType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ETNodeConf {
    private int id;
    private EmergencyTrainingNodeType nodeType;
    private Map<Integer, ETNodeConf> connections = new HashMap<>(); // 联通点
    private List<Integer> children = new ArrayList<>();
    private EmergencyTrainingGraphType type;
    private int childBuffId;

    private int dataGid;
    private int randomEventGroupId;
    private int randomConnection;

    private Integer parent;

    public ETNodeConf(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }


    public Map<Integer, ETNodeConf> getConnections() {
        return connections;
    }

    public List<Integer> getChildren() {
        return children;
    }

    public boolean hasChildren() {
        return children != null && children.size() > 0;
    }

    public EmergencyTrainingNodeType getNodeType() {
        return nodeType;
    }

    public EmergencyTrainingGraphType getType() {
        return type;
    }

    public boolean isStart() {
        return type == EmergencyTrainingGraphType.START;
    }

    public boolean isEnd() {
        return type == EmergencyTrainingGraphType.END;
    }

    public int getDataGid() {
        return dataGid;
    }

    public int getChildBuffId() {
        return childBuffId;
    }

    public int getRandomEventGroupId() {
        return randomEventGroupId;
    }

    public int getRandomConnection() {
        return randomConnection;
    }

    public boolean hasRandomEvent() {
        return ConfigManager.getInstance().getTrailRandomEventConfMap().containsKey(randomEventGroupId);
    }

    public void init(Map map) {
        this.type = IdEnum.get(EmergencyTrainingGraphType.class, (int) map.get("type"));
        this.nodeType = IdEnum.get(EmergencyTrainingNodeType.class, (int) map.get("dataType"));
        this.dataGid = (int) map.get("dataId");
        if (map.containsKey("children")) {
            List cList = (List) map.get("children");
            for (Object idx : cList) {
                this.children.add((int) idx);
            }
        }
        if (map.containsKey("childBuffID")) {
            this.childBuffId = (int) map.get("childBuffID");
        }
        this.randomEventGroupId = (int) map.get("randomEventID");
        this.randomConnection = (int) map.get("randomConnection");

    }

    public void addConnection(ETNodeConf node) {
        this.connections.put(node.getId(), node);
    }

    @Override
    public String toString() {
        return "node " + id + ", type:" + type + ", nodeType:" + nodeType + ", dataGid:" + dataGid + ", connections:" + connections.keySet() + ", children:" + children;
    }

    public boolean checkValid(List<Integer> passed) {
        if (isStart()) {
            return true;
        }
        for (int nodeId : connections.keySet()) {
            if (passed.contains(nodeId)) {
                return true;
            }
        }
        return false;
    }

    public Integer getParent() {
        return parent;
    }

    public void setParent(Integer parent) {
        this.parent = parent;
    }
}

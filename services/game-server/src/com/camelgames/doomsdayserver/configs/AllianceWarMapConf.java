package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf.NodeTypeConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.MathUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class AllianceWarMapConf extends MessageBase {
    @MessageField(name = "id")
    public int rootId;
    @MessageField(name = "v")
    public int version;
    @MessageField(name = "width")
    public int width;
    @MessageField(name = "height")
    public int height;
    private Map<Integer, AllianceWarNodeConf> allianceWarNodeConfMap = Maps.newHashMap();

    @MessageField(name = "c")
    public List<AllianceWarConnectionConf> allianceWarConnectionList = Lists.newArrayList();
    @MessageField(name = "n")
    public List<AllianceWarNodeConf> nodeConfList = new ArrayList<AllianceWarNodeConf>();

    Set<DirectedNodePath> directedPathMap = new HashSet<DirectedNodePath>();
    private AllianceWarNodeConf leftHeader;
    private AllianceWarNodeConf rightHeader;
    Map<String, Integer> coorToNodeIdMap = new HashMap<String, Integer>();
    Map<Integer, Integer> nodeDistance = new HashMap<Integer, Integer>();

    Map<Integer, List<List<Integer>>> nodeToAttakerHeadPaths = new HashMap<Integer, List<List<Integer>>>();

    public AllianceWarMapConf() {

    }

    public void setNodeAttackerHeaderPaths(Map<Integer, List<List<Integer>>> map) {
        this.nodeToAttakerHeadPaths = map;
    }

    public void init(Map map) {
        try {
            rootId = MathUtils.parseInt(map.get("id"));
            height = MathUtils.parseInt(map.get("height"));
            width = MathUtils.parseInt(map.get("width"));
            version = MathUtils.parseInt(map.get("v"));
            List ns = (List) map.get("n");
            for (Object obj : ns) {
                Map nMap = (Map) obj;
                AllianceWarNodeConf conf = new AllianceWarNodeConf(nMap);
                if (conf.confType == NodeTypeConf.SC) {
                    leftHeader = conf;
                }

                if (conf.confType == NodeTypeConf.TC) {
                    rightHeader = conf;
                }
                allianceWarNodeConfMap.put(conf.getId(), conf);
                nodeConfList.add(conf);
            }

            List cs = (List) map.get("c");
            for (Object obj : cs) {
                Map cMap = (Map) obj;
                AllianceWarConnectionConf conf = new AllianceWarConnectionConf(cMap);
                allianceWarConnectionList.add(conf);
                directedPathMap.add(new DirectedNodePath(conf.getLeftId(), conf.getRightId()));
                directedPathMap.add(new DirectedNodePath(conf.getRightId(), conf.getLeftId()));

                nodeDistance.put(conf.getLeftId() * 100 + conf.getRightId(), conf.distance);
            }
        } catch (Exception e) {
            LoggerService.debug("parse allianceMapConf error map:{} ", map.get("id"));
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

    }

    public int getRootId() {
        return rootId;
    }

    public Map<Integer, AllianceWarNodeConf> getAllianceWarNodeConfMap() {
        return allianceWarNodeConfMap;
    }

    public List<AllianceWarConnectionConf> getAllianceWarConnections() {
        return allianceWarConnectionList;
    }

    public AllianceWarNodeConf getLeftHeader() {
        return leftHeader;
    }

    public AllianceWarNodeConf getRightHeader() {
        return rightHeader;
    }

    static class DirectedNodePath {
        final int id1;
        final int id2;

        public DirectedNodePath(int id1, int id2) {
            this.id1 = id1;
            this.id2 = id2;
        }

        @Override
        public int hashCode() {
            return id1 * 1000 + id2;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == null) {
                return false;
            }
            if (obj instanceof DirectedNodePath) {
                DirectedNodePath p1 = (DirectedNodePath) obj;
                return p1.id1 == this.id1 && p1.id2 == this.id2;
            } else {
                return false;
            }

        }

    }

    public AllianceWarNodeConf getNodeConfByIndex(int nodeIndex) {
        return allianceWarNodeConfMap.get(nodeIndex);
    }

    public boolean isAjacent(int fromNodeIndex, int toNodeIndex) {
        AllianceWarNodeConf conf1 = allianceWarNodeConfMap.get(fromNodeIndex);
        AllianceWarNodeConf conf2 = allianceWarNodeConfMap.get(toNodeIndex);
        return directedPathMap.contains(new DirectedNodePath(conf1.getIndex(), conf2.getIndex())) || directedPathMap.contains(new DirectedNodePath(conf2.getIndex(), conf1.getIndex()));
    }

    public int getVersion() {
        return version;
    }

    public int getMapIndex() {
        return rootId;
    }

    public List<AllianceWarNodeConf> getNodes() {
        return nodeConfList;
    }

    public List<AllianceWarConnectionConf> getConnections() {
        return allianceWarConnectionList;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getDistance(int id1, int id2) {
        int pathId1 = toPathId(id1, id2);
        int pathId2 = toPathId(id2, id1);
        if (nodeDistance.containsKey(pathId1)) {
            return nodeDistance.get(pathId1);
        }
        if (nodeDistance.containsKey(pathId2)) {
            return nodeDistance.get(pathId2);
        }
        return -1;
    }

    public static int toPathId(int id1, int id2) {
        return id1 * 100 + id2;
    }

    public boolean isNpc() {
        return rootId > 4096;
    }

    public List<Integer> getRandomPathsFromLeftToRight(int nodeId) {
        // List<List<Integer>> ps = nodeToAttakerHeadPaths.get(nodeId);
        // List<Integer> pathFromRightToLeft = new ArrayList<Integer>();
        // if (ps == null) {
        // pathFromRightToLeft = new ArrayList<Integer>();
        // } else {
        // pathFromRightToLeft = new ArrayList<Integer>(Collections.unmodifiableList(ps.get(MathUtils.randomInt(ps.size()))));
        // }

        // return Lists.reverse(pathFromRightToLeft);
        return Lists.reverse(getShortestPath(nodeId));
    }

    public List<Integer> getShortestPath(int nodeId) {
        List<List<Integer>> ps = nodeToAttakerHeadPaths.get(nodeId);
        if (ps == null) {
            return new ArrayList<Integer>();
        }
        if (ps.size() > 0) {
            return ps.get(0);
        } else {
            return new ArrayList<Integer>();
        }
    }

    public List<Integer> getRandomPaths(int nodeId) {
        List<List<Integer>> ps = nodeToAttakerHeadPaths.get(nodeId);
        if (ps == null) {
            return new ArrayList<Integer>();
        } else {
            return Collections.unmodifiableList(ps.get(MathUtils.randomInt(ps.size())));
        }

    }

}

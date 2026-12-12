package com.camelgames.alliancebattleserver.configs;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;
import com.camelgames.doomsdayserver.configs.AllianceWarConnectionConf;
import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class AllianceWarConfManager {
    public static AllianceWarConfManager instance = new AllianceWarConfManager();

    public AllianceWarNodeConf getConf(int nodeIndex, int mapIndex) {
        AllianceWarMapConf mapConf = getMapConfByIndex(mapIndex);
        return mapConf.getNodeConfByIndex(nodeIndex);
    }

    public Map<Integer, AllianceWarNodeConf> getAllConfs(int mapIndex) {
        return getMapConfByIndex(mapIndex).getAllianceWarNodeConfMap();
    }

    public AllianceWarMapConf getMapConfByIndex(int mapIndex) {
        return ConfigManager.getInstance().getAllianceWarConfMap().get(mapIndex);
    }

    public int getAttackHeadQuarterIndex(int mapIndex) {
        return getMapConfByIndex(mapIndex).getLeftHeader().getIndex();
    }

    public int getDefenceHeadQuarterIndex(int mapIndex) {
        return getMapConfByIndex(mapIndex).getRightHeader().getIndex();
    }

    public boolean isAdjacent(int fromNodeIndex, int toNodeIndex, int mapIndex) {
        return getMapConfByIndex(mapIndex).isAjacent(fromNodeIndex, toNodeIndex);
    }

    public Set<Integer> getAllAjacentNodes(int mapIndex, int nodeIndex) {
        List<AllianceWarConnectionConf> allConnections = getMapConfByIndex(mapIndex).getAllianceWarConnections();
        Set<Integer> retNodes = new HashSet<Integer>();
        for (AllianceWarConnectionConf conn : allConnections) {
            if (conn.getLeftId() == nodeIndex) {
                retNodes.add(conn.getRightId());
            }else if(conn.getRightId() == nodeIndex) {
                retNodes.add(conn.getLeftId());
            }
        }
        return retNodes;
    }

    public double distance(long fromNodeId, long targetNodeId, int mapIndex) {
        int node1 = AllianceWarMapNode.toNodeIndex(fromNodeId);
        int node2 = AllianceWarMapNode.toNodeIndex(targetNodeId);
        AllianceWarMapConf mapConf = getMapConfByIndex(mapIndex);

        int distance = mapConf.getDistance(node1, node2);
        Assertion.isTrue(distance > 0, RPCErrorType.ErrorDataError, "mapInde:%s,node1:%s,node2:%s distance error", mapIndex, node1, node2);
        return distance;
    }

    public boolean beforeGameStartValidTime(long startTime) {
        return startTime - Time.nowLong() <= Time.Minute * (GlobalConf.instance.getJoinAlliBattleTime() + 1);

    }

}

package com.camelgames.doomsdayserver.configs;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldBuffType;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.rpc.RPCErrorType;

public class AllianceWarMapNodeConfManager {
    public static AllianceWarMapNodeConfManager instance = new AllianceWarMapNodeConfManager();

    public AllianceWarNodeBuffConf getNodeBuff(AllianceWarNodeConf nodeConf) {
        AllianceWarNodeBuffConf buff = nodeConf.getBuffConf();
        if (buff != null) {
            AllianceWarNodeBuffConf retBuff = null;
            switch (buff.getType()) {
            case Attack:
                retBuff = buff;
                break;
            case Bomb:
                retBuff = buff;
                break;
            case Hp:
                retBuff = buff;
                break;
            case NPCEnemyAuto:
                retBuff = null;
                break;
            case Random:
                // retBuff = getRandomBuff((int) buff.getEffect(), buff.getCount());
                // break;
            case RandomBad:
                // retBuff = getRandomBuff((int) buff.getEffect(), buff.getCount());
                // break;
            case RandomGood:
                retBuff = buff;
                break;
            case Tranfer:
                retBuff = buff;
                break;
            default:
                break;

            }
            return retBuff;
        } else {
            return null;
        }
    }

    public AllianceWarNodeBuffConf getRandomBuff(int randomId, int count) {
        AllianceRaidEffectConf conf = getEffetBuff(randomId);
        if (conf == null) {
            AllianceWarNodeBuffConf retBuff = new AllianceWarNodeBuffConf(1, BattleFieldBuffType.Hp.id(), 0.1);
            return retBuff;
        } else {
            Float[] randomBuff = conf.getRandomBuff();
            AllianceWarNodeBuffConf retBuff = new AllianceWarNodeBuffConf(count, randomBuff[0].intValue(), randomBuff[1]);
            return retBuff;
        }
    }

    private AllianceRaidEffectConf getEffetBuff(int randomBuffId) {
        AllianceRaidEffectConf conf = ConfigManager.getInstance().getAllianceRaidEffectConfMap().get(randomBuffId);
        return conf;
    }

    public boolean isAdjacent(int fromNodeIndex, int toNodeIndex, int mapIndex) {
        return getMapConfByIndex(mapIndex).isAjacent(fromNodeIndex, toNodeIndex);
    }

    public AllianceWarMapConf getMapConfByIndex(int mapIndex) {
        return ConfigManager.getInstance().getAllianceWarConfMap().get(mapIndex);
    }

    public Set<Integer> getAllAjacentNodes(int mapIndex, int nodeIndex) {
        List<AllianceWarConnectionConf> allConnections = getMapConfByIndex(mapIndex).getAllianceWarConnections();
        Set<Integer> retNodes = new HashSet<Integer>();
        for (AllianceWarConnectionConf conn : allConnections) {
            if (conn.getLeftId() == nodeIndex) {
                retNodes.add(conn.getRightId());
            } else if (conn.getRightId() == nodeIndex) {
                retNodes.add(conn.getLeftId());
            }
        }
        return retNodes;
    }

    public double distance(long fromNodeId, long targetNodeId, int mapIndex) {
        int node1 = BattleFieldMapNode.toNodeIndex(fromNodeId);
        int node2 = BattleFieldMapNode.toNodeIndex(targetNodeId);
        AllianceWarMapConf mapConf = getMapConfByIndex(mapIndex);

        int distance = mapConf.getDistance(node1, node2);
        Assertion.isTrue(distance > 0, RPCErrorType.ErrorDataError, "mapInde:%s,node1:%s,node2:%s distance error", mapIndex, node1, node2);
        return distance;
    }

    public int getAttackHeadQuarterIndex(int mapIndex) {
        AllianceWarMapConf conf = getMapConfByIndex(mapIndex);
        return conf.getLeftHeader().id;
    }

    public int getDefencerHeadQuarterInde(int mapIndex) {
        AllianceWarMapConf conf = getMapConfByIndex(mapIndex);
        return conf.getRightHeader().id;
    }

    public boolean isHeadQuarter(int mapIndex, int confIndex) {
        AllianceWarNodeConf nodeConf = getMapConfByIndex(mapIndex).getNodeConfByIndex(confIndex);
        return nodeConf.isLeftHeader() || nodeConf.isRightHeader();
    }

    public AllianceWarNodeConf getNodeConf(int mapIndex, int confIndex) {
        return getMapConfByIndex(mapIndex).getNodeConfByIndex(confIndex);
    }

}

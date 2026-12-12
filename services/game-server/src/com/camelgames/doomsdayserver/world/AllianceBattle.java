package com.camelgames.doomsdayserver.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.service.LoggerService;

public class AllianceBattle extends WorldEntity {

    /**
     * key: troopId
     * 
     * value: [nodeId, userId]
     */
    private MapOperator<Long, Long[]> enemyAttackingTroops;
    private MapOperator<Long, Long[]> enemyDefendingTroops;
    private MapOperator<Long, Long[]> selfAttackingTroops;
    private MapOperator<Long, Long[]> selfDefendingTroops;

    public AllianceBattle(long id) {
        this.id = id;
        enemyAttackingTroops = new MapOperator<Long, Long[]>(new ConcurrentHashMap<Long, Long[]>());
        enemyDefendingTroops = new MapOperator<Long, Long[]>(new ConcurrentHashMap<Long, Long[]>());
        selfAttackingTroops = new MapOperator<Long, Long[]>(new ConcurrentHashMap<Long, Long[]>());
        selfDefendingTroops = new MapOperator<Long, Long[]>(new ConcurrentHashMap<Long, Long[]>());
    }

    @Override
    protected WorldEntity copyTo() {
        AllianceBattle obj = new AllianceBattle(id);

        obj.selfAttackingTroops.setMap(new ConcurrentHashMap<Long, Long[]>(selfAttackingTroops.getMap()));
        obj.enemyDefendingTroops.setMap(new ConcurrentHashMap<Long, Long[]>(enemyDefendingTroops.getMap()));
        obj.selfDefendingTroops.setMap(new ConcurrentHashMap<Long, Long[]>(selfDefendingTroops.getMap()));
        obj.enemyAttackingTroops.setMap(new ConcurrentHashMap<Long, Long[]>(enemyAttackingTroops.getMap()));
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        AllianceBattle obj = (AllianceBattle) entity;
        for (MapOperation op : obj.selfAttackingTroops.getOperations()) {
            op.execute(selfAttackingTroops);
        }
        for (MapOperation op : obj.enemyDefendingTroops.getOperations()) {
            op.execute(enemyDefendingTroops);
        }
        for (MapOperation op : obj.selfDefendingTroops.getOperations()) {
            op.execute(selfDefendingTroops);
        }
        for (MapOperation op : obj.enemyAttackingTroops.getOperations()) {
            op.execute(enemyAttackingTroops);
        }
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public MapOperator<Long, Long[]> getEnemyAttackingTroops() {
        return enemyAttackingTroops;
    }

    public MapOperator<Long, Long[]> getEnemyDefendingTroops() {
        return enemyDefendingTroops;
    }

    public MapOperator<Long, Long[]> getSelfAttackingTroops() {
        return selfAttackingTroops;
    }

    public MapOperator<Long, Long[]> getSelfDefendingTroops() {
        return selfDefendingTroops;
    }

    public List<MapOperation> getOperations() {
        List<MapOperation> ret = new ArrayList<MapOperation>();
        ret.addAll(selfAttackingTroops.getOperations());
        ret.addAll(enemyDefendingTroops.getOperations());
        ret.addAll(enemyAttackingTroops.getOperations());
        ret.addAll(selfDefendingTroops.getOperations());
        return ret;
    }

    public void removeAllMapNodeTroops(long nodeId) {
        MapOperator[] operators = { enemyAttackingTroops, enemyDefendingTroops, selfAttackingTroops, selfDefendingTroops };
        for (MapOperator<Long, Long[]> operator : operators) {
            String operatorName = "";
            if (operator == enemyAttackingTroops) {
                operatorName = "enemyAttackingTroops";
            } else if (operator == enemyDefendingTroops) {
                operatorName = "enemyDefendingTroops";
            } else if (operator == selfAttackingTroops) {
                operatorName = "selfAttackingTroops";
            } else {
                operatorName = "selfDefendingTroops";
            }

            Map<Long, Long[]> map = new HashMap<Long, Long[]>(operator.getMap());
            for (Entry<Long, Long[]> entry : map.entrySet()) {
                if (entry.getValue()[0] == nodeId) {
                    operator.remove(entry.getKey());
                    LoggerService.debug("AllianceBattle.removeAllMapNodeTroops {} remove troop. alliance={}, troopId={}", operatorName, this.id,
                            entry.getKey());
                }
            }
        }
    }

    /**
     * 返回的结果
     * 
     * key: troopId
     * 
     * value: userId
     * 
     * @return
     */
    public Map<Long, Long> getAllTroopIds() {
        Map<Long, Long> ret = new HashMap<Long, Long>();
        Map<Long, Long[]> all = new HashMap<Long, Long[]>();
        all.putAll(selfAttackingTroops.getMap());
        all.putAll(enemyDefendingTroops.getMap());
        all.putAll(enemyAttackingTroops.getMap());
        all.putAll(selfDefendingTroops.getMap());
        for (Entry<Long, Long[]> entry : all.entrySet()) {
            ret.put(entry.getKey(), entry.getValue()[1]);
        }
        return ret;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (enemyAttackingTroops != null) {
            sb.append("enemyAttack:" + enemyAttackingTroops.toString() + "\n");
        }

        if (enemyDefendingTroops != null) {
            sb.append("enemyDefend:" + enemyDefendingTroops.toString() + "\n");
        }

        if (selfAttackingTroops != null) {
            sb.append("selfAttack:" + selfAttackingTroops.toString() + "\n");
        }

        if (selfDefendingTroops != null) {
            sb.append("selfDefend:" + selfDefendingTroops.toString() + "\n");
        }
        return sb.toString();
    }

}

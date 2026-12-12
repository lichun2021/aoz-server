package com.camelgames.survialwarserver.world;

import com.google.common.collect.Lists;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

public class SurvivalAllianceBattleNode extends WorldSurvivalEntity {

    private Set<Long> battleNodes;

    public SurvivalAllianceBattleNode(long id) {
        this.id = id;
        this.warId = WorldSurvivalEntity.NoWar;
        this.battleNodes = new HashSet<>();
    }

    @Override
    protected WorldSurvivalEntity copyTo() {
        SurvivalAllianceBattleNode obj = new SurvivalAllianceBattleNode(id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldSurvivalEntity entity) {
        SurvivalAllianceBattleNode obj = (SurvivalAllianceBattleNode) entity;
        this.id = obj.id;
        this.warId = obj.warId;
        this.battleNodes = new HashSet<>(obj.battleNodes);
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    @Override
    public void update() {
        super.update();
    }

    @Override
    public void delete() {
        super.delete();
    }

    public void addBattleNode(long nodeId, long warId) {
        this.battleNodes.add(nodeId);
        checkBattle(warId);
        needSync();
    }

    private void checkBattle(long warId) {
        List<Long> removeNodeIds = Lists.newArrayList();
        for (long nid : battleNodes) {
            SurvivalMapNode node = SurvivalMapNodeManager.getInstance(warId).getMapNodeRead(nid);
            if (!node.inBattle) {
                removeNodeIds.add(nid);
            } else {
                SurvivalBattle battle = WorldSurvivalBattleManager.getInstance(node.getWarId()).getBattleRead(node.getBattleId());
                if (battle != null) {
                    long firstAttackerId = battle.getFirstAttackerId();
                    WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(firstAttackerId);
                    if (user != null) {
                        if (user.getAllianceId() == this.id) {
                            continue;
                        }
                    }
                    long firstDefenderId = battle.getFirstDefenderId();
                    user = WorldSurvivalUserManager.getInstance().getUserRead(firstDefenderId);
                    if (user != null) {
                        if (user.getAllianceId() == this.id) {
                            continue;
                        }
                    }
                    removeNodeIds.add(nid);
                }
            }
        }
        for (long nid : removeNodeIds) {
            battleNodes.remove(Long.valueOf(nid));
        }
    }

    public void removeBattleNode(long nodeId, long warId) {
        this.battleNodes.remove(Long.valueOf(nodeId));
        checkBattle(warId);
        needSync();
    }

    public Set<Long> getBattleNodes() {
        return battleNodes;
    }
}

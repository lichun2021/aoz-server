package com.camelgames.survialwarserver.world;

import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalOptimizeManager;

import java.util.concurrent.ConcurrentHashMap;

public class SurvivalAllianceBattleNodeManager extends WorldSurvivalEntityProcessor<SurvivalAllianceBattleNode> {

    private ConcurrentHashMap<Long, SurvivalAllianceBattleNode> alliances = new ConcurrentHashMap<>();

    private SurvivalAllianceBattleNode getAlliance(long id, boolean readOnly) {
        SurvivalAllianceBattleNode alliance = WorldSurvivalEntityManager.instance.getEntity(SurvivalAllianceBattleNode.class, id, WorldSurvivalEntity.NoWar);
        if (alliance == null) {
            return null;
        }
        return alliance.begin(readOnly);
    }

    public SurvivalAllianceBattleNode getAllianceRead(long id) {
        return getAlliance(id, true);
    }

    public SurvivalAllianceBattleNode getAllianceWrite(long id) {
        return getAlliance(id, false);
    }

    @Override
    protected SurvivalAllianceBattleNode get(long id) {
        SurvivalAllianceBattleNode alliance = this.alliances.get(id);
        if (alliance == null) {
            synchronized (this) {
                alliance = new SurvivalAllianceBattleNode(id);
                alliance.create();
            }
        }
        return alliance;
    }

    @Override
    protected void add(SurvivalAllianceBattleNode t) {
        alliances.put(t.getId(), t);
    }

    @Override
    protected void update(SurvivalAllianceBattleNode t) {
        t.getSource().copyFrom(t);
        if (t.isNeedSync()) {
            LoggerService.debug("SurvivalAllianceBattleNodeManager sync {} {}", t.getId(), t.getBattleNodes());
            SurvivalOptimizeManager.sendSyncAllianceInBattleMessage(t.getId(), t.getBattleNodes().size() > 0);
        }
    }

    @Override
    protected void delete(SurvivalAllianceBattleNode t) {
        alliances.remove(t.getId());
        LoggerService.debug("SurvivalAllianceBattleNodeManager sync {} {}", t.getId(), t.getBattleNodes());
        SurvivalOptimizeManager.sendSyncAllianceInBattleMessage(t.getId(), t.getBattleNodes().size() > 0);
    }

    @Override
    protected long getWarId() {
        return WorldSurvivalEntity.NoWar;
    }

    public static SurvivalAllianceBattleNodeManager getInstance() {
        return WorldSurvivalEntityManager.instance.getProcessor(SurvivalAllianceBattleNode.class, WorldSurvivalEntity.NoWar);
    }
}

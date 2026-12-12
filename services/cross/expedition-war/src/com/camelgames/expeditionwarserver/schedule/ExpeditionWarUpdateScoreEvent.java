package com.camelgames.expeditionwarserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeBase;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeMine;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.service.ExpeditionBaseNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionMineNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.service.ExpeditionWarFlagService;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeTroopManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ExpeditionBuildScoreConf;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class ExpeditionWarUpdateScoreEvent extends ExpeditionScheduleEvent {

    public static Map<Long, Long> lastUpdateScoreTimeMap = Maps.newConcurrentMap();
    private static int updateScoreInterval = 60000;

    private final long warId;

    public ExpeditionWarUpdateScoreEvent(long warId) {
        super(0);
        this.warId = warId;
    }

    @Override
    public void exec() {
        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
        if (war != null && war.inBattleServer() && war.inFight()) {
            long lastUpdateScoreTime = lastUpdateScoreTimeMap.containsKey(war.getId()) ? lastUpdateScoreTimeMap.get(war.getId()) : 0l;
            long nowTime = Time.nowLong();
            if (nowTime - lastUpdateScoreTime >= updateScoreInterval) {
                this.updateBaseScore(war);
                this.updateMineScore(war);

                lastUpdateScoreTime = nowTime;
                lastUpdateScoreTimeMap.put(war.getId(), lastUpdateScoreTime);
            }
        }
    }

    private void updateBaseScore(ExpeditionWar war) {
        List<ExpeditionWarNodeBase> infos = ExpeditionBaseNodeService.instance.findBaseNodes(war.getId());
        for (ExpeditionWarNodeBase info : infos) {
            ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(war.getId()).getMapNodeRead(info.getNodeId());
            ExpeditionBuildScoreConf conf = ConfigManager.getInstance().getExpeditionBuildScoreConfMap().get(info.getGid());
            if (node.hasDefencing()) {
                WorldExpeditionUser firstDefender = WorldExpeditionUserManager.getInstance().getUserRead(node.getFirstDefenceUser());
                if (firstDefender != null) {
                	ExpeditionWarTroop troop = ExpeditionTroopService.instance.getTroopInfo(node.getFirstDefenceTroop());
                	if(troop == null) {
                		ExpeditionMapNodeTroopManager.removeDefendingTroop(node.getId(), node.getWarId(), node.getFirstDefenceTroop());
                		LoggerService.error("updateBaseScore warId :{},gid :{},firstDefender:{},firstDefenderTroop:{}",war.getId(),info.getGid(),firstDefender.getId(),node.getFirstDefenceTroop());
                		continue;
                	}
                    long realmScore = conf.getRealmScore();
                    long allianceScore = conf.getAllianceScore();
                    long userScore = conf.getPlayerScore();
                    ExpeditionBaseNodeService.instance.updateBaseNode(info);
                    ExpeditionWarFlagService.instance.changeScore(war, firstDefender.getServerId(), realmScore, firstDefender.getAllianceId(), allianceScore, node.getDefendTroops().values(),
                            userScore);
                }
            }
        }
    }

    private void updateMineScore(ExpeditionWar war) {
        List<ExpeditionWarNodeMine> infos = ExpeditionMineNodeService.instance.findMineNodes(war.getId());
        for (ExpeditionWarNodeMine info : infos) {
            ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(war.getId()).getMapNodeRead(info.getNodeId());
            ExpeditionBuildScoreConf conf = ConfigManager.getInstance().getExpeditionBuildScoreConfMap().get(info.getGid());
            if (node.hasDefencing()) {
                WorldExpeditionUser firstDefender = WorldExpeditionUserManager.getInstance().getUserRead(node.getFirstDefenceUser());
                if (firstDefender != null) {
                    long realmScore = conf.getRealmScore();
                    long allianceScore = conf.getAllianceScore();
                    long userScore = conf.getPlayerScore();
                    ExpeditionWarFlagService.instance.changeScore(war, firstDefender.getServerId(), realmScore, firstDefender.getAllianceId(), allianceScore, node.getDefendTroops().values(),
                            userScore);
                }
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

}

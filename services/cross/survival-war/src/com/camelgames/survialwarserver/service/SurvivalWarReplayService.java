package com.camelgames.survialwarserver.service;

import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalReplayEvent;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayBattleNode;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayInitAlli;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayInitNode;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayInitUser;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayOccupyNode;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayScore;
import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayTroop;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleResult;
import com.camelgames.survialwarserver.world.SurvivalBattle;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.HashMap;
import java.util.Map;

public class SurvivalWarReplayService {
    public static SurvivalWarReplayService instance = new SurvivalWarReplayService();


    public void logInitAlli(long warId, long alliId) {
        SurvivalAlliInfo alli = SurvivalService.instance.findSurvivalAlli(alliId);

        SurvivalWarReplayInitAlli detail = new SurvivalWarReplayInitAlli();
        detail.id = alli.getId();
        detail.name = alli.getName();
        detail.shortName = alli.getShortName();
        detail.language = alli.getLanguage();
        detail.flag = alli.getFlag();
        detail.customFlag = alli.getCustomFlag();
        detail.customFlagEffect = alli.getCustomFlagEffect();
        detail.power = alli.getPower();
        detail.serverId = alli.getServerId();

        RequestContext.startReplay(warId, SurvivalReplayEvent.InitAlli, detail);
    }

    public void logInitNode(long warId, long nodeId, int lvl, long baseAlliId) {
        SurvivalWarReplayInitNode detail = new SurvivalWarReplayInitNode();
        detail.nodeId = nodeId;
        detail.lvl = lvl;
        detail.baseAlliId = baseAlliId;

        RequestContext.startReplay(warId, SurvivalReplayEvent.InitNode, detail);
    }

    public void logOccupyNode(long warId, int x, int y, int z, long nodeId, long enterAlli) {
        SurvivalWarReplayOccupyNode detail = new SurvivalWarReplayOccupyNode();
        detail.nodeId = nodeId;
        detail.occupyAlli = enterAlli;
        detail.occupyTime = Time.nowLong();

        RequestContext.startReplay(warId, SurvivalReplayEvent.OccupyNode, detail);
    }

    public void logBattleNode(SurvivalMapNode node, SurvivalBattle battle, SurvivalBattleResult battleResult) {
        SurvivalWarReplayBattleNode detail = new SurvivalWarReplayBattleNode();
        detail.nodeId = node.getId();
        detail.battleStartTime = battle.getStartTime();
        detail.battleEndTime = Time.nowLong();

        long atkUid = Lists.newArrayList(battleResult.attackers).get(0);
        WorldSurvivalUser atkUser = WorldSurvivalUserManager.getInstance().getUserRead(atkUid);
        detail.atkAlli = atkUser != null && atkUser.hasAlliance() ? atkUser.getAllianceId() : -1;

        long defUid = Lists.newArrayList(battleResult.defenders).get(0);
        WorldSurvivalUser defUser = WorldSurvivalUserManager.getInstance().getUserRead(defUid);
        detail.defAlli = defUser != null && defUser.hasAlliance() ? defUser.getAllianceId() : -1;

        RequestContext.startReplay(node.getWarId(), SurvivalReplayEvent.BattleNode, detail);
    }

    public void logInitTroop(SurvivalWarTroop troop) {
        SurvivalWarReplayTroop detail = new SurvivalWarReplayTroop();
        detail.replayUUID = troop.getReplayUUID();
        detail.replayTime = Time.nowLong();
        detail.userId = troop.getUserId();
        long from = troop.getFromNodeId();
        detail.from = from;
        long to = troop.getToNodeId();
        detail.to = from;
        detail.timeLeft = troop.getTimeLeft() / 1000;
        detail.totalTime = troop.getTotalTime() / 1000;
        detail.withdraw = SurvivalTroopService.instance.isWithdraw(troop);

        RequestContext.startReplay(troop.getWarId(), SurvivalReplayEvent.Troop, detail);
    }

    public void logScore(long warId, Map<Long, Long> scores) {
        SurvivalWarReplayScore detail = new SurvivalWarReplayScore();
        detail.replayTime = Time.nowLong();
        detail.scores = new HashMap<>(scores);
        RequestContext.startReplay(warId, SurvivalReplayEvent.Score, detail);
    }

    public void logInitUser(long warId, long userId) {
        SurvivalUserInfo user = SurvivalService.instance.findSurvivalUser(userId);

        SurvivalWarReplayInitUser detail = new SurvivalWarReplayInitUser();
        detail.id = user.getId();
        detail.name = user.getName();
        detail.language = user.getLanguage();
        detail.allianceId = user.getAllianceId();
        detail.systemIcon = user.getSystemIcon();
        detail.customIcon = user.getCustomIcon();
        detail.serverId = user.getServerId();
        detail.power = user.getPower();
        detail.userLevel = user.getUserLevel();
        detail.iconBox = user.getIconBox();
        detail.cityLevel = user.getCityLevel();

        RequestContext.startReplay(warId, SurvivalReplayEvent.InitUser, detail);
    }
}

package com.camelgames.doomsdayserver.cross.service;

import java.util.List;
import java.util.Set;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossWarDeclareSimple;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.BattleChatSyncAlliBattleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class CrossWarDeclareService {

    public static CrossWarDeclareService instance = new CrossWarDeclareService();

    public List<ViewCrossWarDeclareSimple> createWar(long allianceId) {
        List<ViewCrossWarDeclareSimple> list = Lists.newArrayList();
        try {
            if (allianceId == AllianceInfo.NO_ALLIANCE)
                return list;

            List<AlliBattle> declares = AlliBattleDataManager.instance.findUnfinishedWar(allianceId);
            for (AlliBattle declare : declares) {
                ViewCrossWarDeclareSimple war = createCrossWarDeclareSimple(allianceId, declare);
                if (war != null) {
                    list.add(war);
                    BattleChatSyncAlliBattleEvent.submitEvent(declare.getId(), allianceId, declare.getDeclareTime() - Time.nowLong() - GlobalConf.instance.getJoinAlliBattleTime() * Time.Minute, false);
                }
            }

        } catch (Exception exp) {
            LoggerService.error("create_alliance_war error" + exp.getMessage());
        }
        return list;
    }

    public ViewCrossWarDeclareSimple createCrossWarDeclareSimple(long allianceId, AlliBattle declare) {
        CrossAlliance ca = null;
        if (declare.getAttackAllianceId() == allianceId) {
            ca = AlliBattleDataManager.instance.findCrossAlliance(declare.getDefendAllianceId());
        } else if (declare.getDefendAllianceId() == allianceId) {
            ca = AlliBattleDataManager.instance.findCrossAlliance(declare.getAttackAllianceId());
        }

        ViewCrossWarDeclareSimple war = null;
        if (ca != null) {
            war = new ViewCrossWarDeclareSimple();
            war.declareId = declare.getId();
            war.serverId = ca.getServerId();
            war.allianceShortName = ca.getShortName();
            war.attack = declare.getAttackAllianceId() == allianceId;
            war.inBattle = Time.nowLong() >= declare.getDeclareTime() && declare.getStatus() == CrossWarStatus.fight;
            war.timeLeft = Math.max(0, declare.getDeclareTimeInt() - Time.nowInt());
            war.allianceName = ca.getName();
            war.allianceId = ca.getId();
            war.allianceFlag = ca.getAllianceCustomFlagStr();
            war.mapIndex = declare.getMapIndex();
        }
        return war;
    }

    public void syncWar(long warId, long allianceId) {
        AlliBattle war = AlliBattleDataManager.instance.findAlliBattle(warId);
        if (war != null) {
            ViewCrossWarDeclareSimple view = this.createCrossWarDeclareSimple(allianceId, war);
            if (view != null) {
                Set<Long> members = AllianceService.instance.getAllianceMemberIdList(allianceId);
                for (long userId : members) {
                    CommonResponse.getUpdate(userId).add(view);
                }
                LoggerService.debug("sync war_id update" + warId + " to user " + JSON.toJSONString(members));
            }
        } else {
            LoggerService.debug("sync war_id update" + warId + " failed, war is null");
        }
    }

    public void finishWar(long warId, long allianceId) {
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(allianceId);
        for (long userId : members) {
            CommonResponse.addDeleteView(userId, ViewCrossWarDeclareSimple.class, warId);
        }
        BattleChatSyncAlliBattleEvent.submitEvent(warId, allianceId, 0, true);
    }

}

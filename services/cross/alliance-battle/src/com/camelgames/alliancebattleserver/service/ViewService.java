package com.camelgames.alliancebattleserver.service;

import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.configs.AllianceWarConfManager;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;
import com.camelgames.alliancebattleserver.world.AllianceWarMarch;
import com.camelgames.alliancebattleserver.world.NodeBattle;
import com.camelgames.alliancebattleserver.world.WorldAllianceWar;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.alliancebattleserver.world.WorldWarUser;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleUserStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameEnums.UpdateAlliBattleAction;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSendAlliBattleQuickFightResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWithdrawAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleMarch;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeReplayRecord;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroopRecord;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUserTroop;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ViewService {
    public static ViewService instance = new ViewService();

    public ViewAlliBattleNode createNodeSimpleView(AllianceWarMapNode node) {
        ViewAlliBattleNode view = new ViewAlliBattleNode();
        view.id = (long) node.getConfIndex();
        if (node.getFirstDefencer() > 0) {
            WorldWarUser user = CacheService.instance.getUser(node.getFirstDefencer());
            view.aid = user.getAllianceId();
        }
        if (node.isInBattle()) {
            view.battleId = node.getBattleId();
        }
        return view;
    }

    public ViewAlliBattleNodeReplayRecord createNodeSimpleViewRecord(AllianceWarMapNode node) {
        ViewAlliBattleNodeReplayRecord view = new ViewAlliBattleNodeReplayRecord();
        view.id = (long) node.getConfIndex();
        if (node.getFirstDefencer() > 0) {
            WorldWarUser user = CacheService.instance.getUser(node.getFirstDefencer());
            view.aid = user.getAllianceId();
        }
        if (node.isInBattle()) {
            view.battleId = node.getBattleId();
        }
        return view;
    }

    public List<ViewAlliBattleMarch> createMarchViewList(List<TroopInfo> allMarchingTroops) {
        List<ViewAlliBattleMarch> viewList = new ArrayList<ViewAlliBattleMarch>();
        for (TroopInfo troop : allMarchingTroops) {
            viewList.add(createMarchView(troop));
        }
        return viewList;
    }

    private void createUpdateAlliBattleDataMarchView(TroopInfo troop, ViewAlliBattleUpdataData data) {
        ViewAlliBattleMarch march = createMarchView(troop);
        data.endMarchTime = march.endMarchTime;
        data.fromNode = march.fromNode;
        data.toNode = march.toNode;
        data.id = march.id;
        // data.user = new ViewAlliBattleUser();
        if (march.user != null) {
            // data.user.userId = march.user.userId;
            data.uid = march.user.userId;
        } else {
            data.uid = 0L;
        }
        data.timeLeft = march.tl;
        data.totalTime = march.toTime;
        data.withdraw = march.withdraw;
        data.replayMarchUserId = march.user.userId;

    }

    private ViewAlliBattleMarch createMarchView(TroopInfo troop) {
        ViewAlliBattleMarch marchView = new ViewAlliBattleMarch();
        marchView.endMarchTime = (int) (troop.getEndMarchTime() / 1000);
        marchView.fromNode = (long) troop.getFromConfNodeIndex();
        marchView.toNode = (long) troop.getToConfNodeIndex();
        marchView.id = troop.getUserId();
        marchView.user = createUserSimple(troop.getUserId());
        marchView.soldiers = troop.getSoldierList();
        marchView.tl = (int) (troop.getTimeLeft() / 1000 + 1);
        marchView.toTime = (int) (troop.getMarchTime() / 1000);
        if (troop.isWithdraw()) {
            marchView.withdraw = true;
        }
        return marchView;
    }

    private ViewAlliBattleUser createUserSimple(long userId) {
        WorldWarUser user = CacheService.instance.getUser(userId);
        ViewAlliBattleUser viewUser = new ViewAlliBattleUser();
        viewUser.allianceId = user.getAllianceId();
        viewUser.nick = user.getName();
        viewUser.userId = user.getId();
        viewUser.customIcon = user.getCusIcon();
        viewUser.icon = user.getIcon();
        viewUser.serverId = user.getServerId();
        viewUser.kingdomMemberGid = user.getKingdomGid();
        return viewUser;
    }

    public ViewAlliBattleUpdataUserData createWarBeginFightMessage(WorldAllianceWar war) {
        ViewAlliBattleUpdataUserData userData = new ViewAlliBattleUpdataUserData();
        long now = Time.nowLong();
        userData.battleLeftTime = (int) ((war.getEndTime() - now) / 1000);
        return userData;
    }

    public ViewAlliBattleUpdataData createAddTroopUpdateData(int nodeConfIndex, long userId) {
        return createAddTroopUpdateData(nodeConfIndex, AllianceTroopService.instance.getTroopInfoByUserId(userId));
    }

    public ViewAlliBattleUpdataData createAddTroopUpdateData(int nodeConfIndex, TroopInfo troop) {
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.AddTroop.id();
        data.id = (long) nodeConfIndex;
        ViewAlliBattleTroop viewTroop = ViewService.instance.createViewTroop(troop);
        data.troop = viewTroop;
        return data;
    }

    // 节点删除军队
    public ViewAlliBattleUpdataData createRemoveTroopMessage(int confIndex, long troopId) {
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.RemoveTroop.id();
        data.id = (long) confIndex;
        data.troopId = troopId;
        return data;
    }

    public ViewAlliBattleUpdataData createRemoveMarchData(AllianceWarMarch march) {
        return createRemoveMarchDataByUserId(march.getUserId());
    }

    public ViewAlliBattleUpdataData createRemoveMarchDataByUserId(long userId) {
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.RemoveMarch.id();
        data.id = userId;
        data.replayMarchUserId = userId;
        return data;
    }

    public ViewAlliBattleUpdataData createAlliBattleData(long nodeId, NodeBattle battle) {
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.StartBattle.id();
        data.battleId = battle.getId();
        long confIndex = AllianceWarMapNode.toNodeIndex(nodeId);
        data.id = confIndex;
        data.uidInBattle = battle.getCurrentJoinedTroopIds();
        return data;
    }

    public ViewAlliBattleUpdataData createGameOverUpdateData(long winAlliance, int type, int winPoint, int losePoint, int winScore, int loseScore) {
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.GameOver.id();
        data.winAllianceId = winAlliance;
        data.type = type;
        data.winPoint = winPoint;
        data.losePoint = losePoint;
        data.winScore = winScore;
        data.loseScore = loseScore;
        return data;
    }

    public ViewAlliBattleUpdataData createEndBattleData(long nodeId, NodeBattle battle, List<TroopInfo> winTroops, List<TroopInfo> loseTroops, List<Long> allTroops, boolean isAttackWin) {
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.EndBattle.id();
        long confIndex = AllianceWarMapNode.toNodeIndex(nodeId);
        data.id = confIndex;
        data.uidInBattle = new ArrayList<Long>();
        for (Long uid : allTroops) {
            data.uidInBattle.add(uid);
        }

        data.troops = new ArrayList<ViewAlliBattleTroop>();
        for (TroopInfo troop : winTroops) {
            data.troops.add(ViewService.instance.createViewTroop(troop));
        }

        List<ViewUserSimple> losers = new ArrayList<ViewUserSimple>();
        for (TroopInfo lt : loseTroops) {
            long loserId = lt.getUserId();
            WorldWarUser worldUser = CacheService.instance.getUser(loserId);
            if (worldUser != null) {
                ViewUserSimple simple = new ViewUserSimple();
                simple.name = worldUser.getName();
                simple.allianceShortName = worldUser.getAllianceShortName();
                simple.id = worldUser.userId;
                losers.add(simple);
            }
        }
        data.losers = losers;
        data.attackWin = isAttackWin;
        return data;
    }

    public ViewAlliBattleTroop createViewTroop(TroopInfo troopInfo) {
        ViewAlliBattleTroop viewTroop = new ViewAlliBattleTroop();
        viewTroop.id = troopInfo.getUserId();
        viewTroop.user = createUserSimple(troopInfo.getUserId());
        viewTroop.soldiers = troopInfo.getSoldierList();
        return viewTroop;
    }

    public ViewAlliBattleUpdataData createAddMarchMessage(AllianceWarMarch march) {
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(march.getUserId());
        data.action = UpdateAlliBattleAction.AddMarch.id();
        if (troop != null) {
            createUpdateAlliBattleDataMarchView(troop, data);
        }
        return data;
    }

    public ViewAlliBattleUpdataData createUpdateMarchMessage(AllianceWarMarch march) {
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(march.getUserId());
        data.action = UpdateAlliBattleAction.UpdateMarch.id();
        if (troop != null) {
            createUpdateAlliBattleDataMarchView(troop, data);
        }
        return data;
    }

    public ViewAlliBattleUpdataData createSpeedUpMarchMessage(AllianceWarMarch march) {
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.SpeedUpMarch.id();
        TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(march.getUserId());
        if (troop != null) {
            ViewAlliBattleMarch viewMarch = createMarchView(troop);
            data.timeLeft = viewMarch.tl;
            data.totalTime = viewMarch.toTime;
            // data.endMarchTime = viewMarch.endMarchTime;
            data.id = viewMarch.id;
        }
        return data;
    }

    public ViewUserSimple createBattleUserView(long userId, long troopId) {
        WorldWarUser worldUser = CacheService.instance.getUser(userId);
        TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(userId);
        if (troop == null) {
            LoggerService.debug("createBattleUserView userId:{} troop is null", userId);
            ViewUserSimple userView = new ViewUserSimple();
            userView.id = userId;
            return userView;
        }
        int confNodeIndex = AllianceWarMapNode.toNodeIndex(troop.getCurrentHomeNode());
        WorldAllianceWar worldWar = WorldAllianceWarManager.instance.getWarRead(troop.getWarId());
        if (worldWar == null) {
            LoggerService.debug("world war:{} is null", troop.getWarId());
            ViewUserSimple userView = new ViewUserSimple();
            userView.id = userId;
            return userView;
        }
        AllianceWarNodeConf nodeConf = AllianceWarConfManager.instance.getConf(confNodeIndex, worldWar.getMapIndex());
        ViewUserSimple userView = new ViewUserSimple();
        long allianceId = worldUser.getAllianceId();
        if (allianceId <= 0) {
            LoggerService.error("userId:" + userId + ",nodeId:" + troop.getToNodeId() + " no alliance", new RuntimeException());
        }
        userView.armySourceId = worldUser.getAllianceId();
        userView.power = 0;
        userView.x = (int) nodeConf.getLeft();
        userView.y = (int) nodeConf.getTop();
        userView.battleTechs = worldUser.getTechs();
        userView.id = userId;
        userView.name = worldUser.getName();
        userView.allianceShortName = worldUser.getAllianceShortName();
        userView.kingdomMemberGidSimple = worldUser.getKingdomGid();
        userView.customIcon = worldUser.getCusIcon();
        userView.battleWarriorMagicSkills = worldUser.getMagics();
        userView.titanBattleInfo = worldUser.getTitanBattleInfo();
        userView.titanSkinInfo = worldUser.getTitanSkinBattleInfo();
        userView.armamentSkillBattleInfo = worldUser.getArmamentBattleInfo();
        Map<Integer, Integer> battleTech = GameUtility.convertIntListToMap(userView.battleTechs);
        List<Integer> fighterTech = worldUser.getFighterTech(troop.getFighterNumber());
        userView.battleTechs = GameUtility.convertMapToIntList(GameUtility.add(battleTech, GameUtility.convertIntListToMap(fighterTech)));
        userView.fighterBattleInfo = worldUser.getFighterBattleInfo(troop.getFighterNumber());
        userView.fighterAdvanceLevel = worldUser.getFighterAdvanceLevel(troop.getFighterNumber());
        userView.fighterSkinGid = worldUser.getFighterSkinGid(troop.getFighterNumber());
        return userView;
    }



    public RPCSendAlliBattleQuickFightResult.Response createSendQuickFightBattleResult(long firstAttackerId, boolean isAttackerWin, long nodeId) {
        RPCSendAlliBattleQuickFightResult.Response res = new RPCSendAlliBattleQuickFightResult.Response();
        res.attackerWin = isAttackerWin;
        res.troopId = firstAttackerId;
        res.confNodeId = AllianceWarMapNode.toNodeIndex(nodeId);
        return res;
    }

    public RPCWithdrawAlliBattle.Response createWithdrawAlliBattle(BattleRetreatUser data, AllianceWarMapNode mapNode) {
        RPCWithdrawAlliBattle.Response response = new RPCWithdrawAlliBattle.Response();
        response.user = data;
        response.battleId = mapNode.getBattleId();
        fillResponseMessage(response);
        return response;
    }

    private void fillResponseMessage(ResponseMessage reponse) {
        reponse.success = true;
        reponse.sid = 0;
    }

    public ViewAlliBattleUserTroop createUserTroopView(TroopInfo troop) {
        ViewAlliBattleUserTroop viewTroop = new ViewAlliBattleUserTroop();
        if (troop == null || !troop.isValid()) {
            viewTroop.status = AlliBattleUserStatus.noarmy.id();
            viewTroop.battle_army = new ArrayList<Integer>();
        } else {
            viewTroop.battle_army = troop.getSoldierList();
            viewTroop.fromNode = AllianceWarMapNode.toNodeIndex(troop.getFromNodeId());
            viewTroop.toNode = AllianceWarMapNode.toNodeIndex(troop.getToNodeId());
            if (troop.getStatus() == TroopStatus.marching) {
                viewTroop.timeleft = (int) (troop.getTimeLeft() / 1000);
                viewTroop.totalTime = troop.getTotalTime();
                viewTroop.withdraw = troop.isWithdraw();
            } else if (troop.getStatus() == TroopStatus.stay) {
                viewTroop.toNode = AllianceWarMapNode.toNodeIndex(troop.getCurrentHomeNode());
            }
            viewTroop.troopId = troop.getUserId();

            if (troop.getStatus() == TroopStatus.battle) {
                if (troop.isRetreat()) {
                    viewTroop.status = AlliBattleUserStatus.waitBattleEnd.id();
                } else {
                    viewTroop.status = AlliBattleUserStatus.battle.id();
                }
            } else {
                if (troop.getStatus() == TroopStatus.marching) {
                    viewTroop.status = AlliBattleUserStatus.marching.id();
                } else if (troop.getStatus() == TroopStatus.stay) {
                    viewTroop.status = AlliBattleUserStatus.stay.id();
                } else {
                    LoggerService.error("to viewTroop unknow status:{}", troop.getStatus());
                    viewTroop.status = troop.getStatus().id();
                }
            }
        }
        return viewTroop;
    }

    public ViewAlliance createViewAlliance(long attackAllianceId) {
        CrossAlliance alliance = BattleUserService.instance.getAlliance(attackAllianceId);
        ViewAlliance view = new ViewAlliance();
        view.id = attackAllianceId;
        view.name = alliance.getName();
        view.shortName = alliance.getShortName();
        view.power = alliance.getPower();
        view.serverId = alliance.getServerId();
        return view;
    }

    public ViewAlliBattleTroopRecord createViewTroopRecord(TroopInfo defTroop) {
        ViewAlliBattleTroopRecord record = new ViewAlliBattleTroopRecord();
        record.id = defTroop.getUserId();
        record.user = defTroop.getUserId();
        return record;
    }

}

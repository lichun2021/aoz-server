package com.camelgames.doomsdayserver.raid;

import com.camelgames.doomsdayserver.GameEnums.AlliBattleUserStatus;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPlayerDeadType;
import com.camelgames.doomsdayserver.GameEnums.FighterSkillType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameEnums.UpdateAlliBattleAction;
import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMarch;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveNpcTroopExtra;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveTroopInfo;
import com.camelgames.doomsdayserver.configs.AllianceRaidConfManager;
import com.camelgames.doomsdayserver.configs.AllianceRaidTroopConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSendAlliBattleQuickFightResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSendAlliBattleQuickFightResult.Response;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattleUserData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWithdrawAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleMarch;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeReplayRecord;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroopRecord;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUserTroop;
import com.camelgames.doomsdayserver.service.AlliPveTroopService;
import com.camelgames.doomsdayserver.service.ArmamentService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldAllianceRaid;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.List;

public class BattleFieldViewService {
    public static BattleFieldViewService instance;

    public BattleFieldViewService() {
        instance = this;
    }

    public RPCUpdateAlliBattle.Response createJoinBattleData(long nodeId, long battleId) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.JoinBattle.id();
        data.battleId = battleId;
        long confIndex = BattleFieldMapNode.toNodeIndex(nodeId);
        data.id = confIndex;
        response.updateData = data;
        response.success = true;
        return response;

    }

    public RPCUpdateAlliBattle.Response createAlliBattleData(BattlefieldNodeBattle battle, boolean inBattle) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.StartBattle.id();
        data.battleId = battle.getId();
        long confIndex = BattleFieldMapNode.toNodeIndex(battle.getNodeId());
        data.id = confIndex;
        data.selfInBattle = inBattle;
        response.updateData = data;
        response.success = true;
        return response;
    }

    public ViewAlliBattleNodeReplayRecord createNodeSimpleViewRecord(BattleFieldMapNode node) {
        ViewAlliBattleNodeReplayRecord view = new ViewAlliBattleNodeReplayRecord();
        view.id = (long) node.getConfIndex();
        if (node.getFirstDefencer() > 0) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(node.getFirstDefencer());
            view.aid = user.getAllianceId();
        } else if (node.getFirstDefencer() == UserInfo.NPC_USER) {
            view.aid = UserInfo.NPC_USER;
        }
        if (node.isInBattle()) {
            view.battleId = node.getBattleId();
        }
        return view;
    }

    public ViewAlliBattleTroopRecord createViewTroopRecord(AlliPveTroopInfo defTroop) {
        ViewAlliBattleTroopRecord record = new ViewAlliBattleTroopRecord();
        record.id = defTroop.getId();
        record.user = defTroop.getUserId();
        return record;
    }

    public RPCUpdateAlliBattle.Response createEndBattleData(long nodeId, BattlefieldNodeBattle battle, List<BattleUnit> wins, List<BattleUnit> loses, boolean inBattle, boolean isAttackWin) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        response.success = true;
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.EndBattle.id();
        long confIndex = BattleFieldMapNode.toNodeIndex(nodeId);
        data.id = confIndex;

        data.troops = new ArrayList<ViewAlliBattleTroop>();
        for (BattleUnit troop : wins) {
            data.troops.add(createViewTroop(troop));
        }

        List<ViewUserSimple> losers = new ArrayList<ViewUserSimple>();
        WorldAlliance worldAlli = null;
        for (BattleUnit lt : loses) {
            long loserId = lt.getUserId();
            if (loserId == UserInfo.NPC_USER) {
                ViewUserSimple simple = createSimpleUserInfo(lt);
                losers.add(simple);
            } else {
                WorldUser worldUser = WorldUserManager.getInstance().getUserRead(loserId);
                if (worldUser != null) {
                    if (worldAlli == null) {
                        worldAlli = WorldAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
                    }
                    ViewUserSimple simple = new ViewUserSimple();
                    simple.name = worldUser.getName();
                    simple.allianceShortName = worldAlli.getShortName();
                    simple.id = worldUser.getId();
                    losers.add(simple);
                }
            }
        }
        data.losers = losers;
        data.attackWin = isAttackWin;
        data.selfInBattle = inBattle;
        response.updateData = data;
        return response;
    }

    public ViewAlliBattleTroop createViewTroop(BattleUnit troopInfo) {
        ViewAlliBattleTroop viewTroop = new ViewAlliBattleTroop();
        viewTroop.id = troopInfo.getBattleUnitId();
        viewTroop.user = createUserSimple(troopInfo.getUserId(), troopInfo);
        viewTroop.soldiers = troopInfo.getSoldierList();
        viewTroop.buffs = troopInfo.getBuffs();
        return viewTroop;
    }

    public ViewUserSimple createSimpleUserInfo(BattleUnit troop) {
        long userId = troop.getUserId();
        if (userId == UserInfo.NPC_USER) {
            AlliPveNpcTroopExtra npcExtra = AlliPveTroopService.instance.getAlliPveExtra(troop.getBattleUnitId());
            AllianceRaidTroopConf troopConf = AllianceRaidConfManager.instance.getNpcTroopConf(npcExtra.getConfId());
            ViewUserSimple viewUser = new ViewUserSimple();
            viewUser.allianceId = userId;
            viewUser.name = troopConf.getDifficulty() + "";
            viewUser.id = userId;
            viewUser.customIcon = (long) troopConf.getDifficulty();
            viewUser.icon = (long) troopConf.getDifficulty();
            viewUser.serverId = ConstantConfig.server_id;
            return viewUser;
        } else {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            ViewUserSimple viewUser = new ViewUserSimple();
            viewUser.allianceId = user.getAllianceId();
            viewUser.name = user.getName();
            viewUser.id = user.getId();
            viewUser.customIcon = user.getCustomIcon();
            viewUser.icon = user.getSystemIcon();
            viewUser.serverId = ConstantConfig.server_id;
            WorldAlliance wAlliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            viewUser.allianceShortName = wAlliance.getShortName();
            viewUser.titanBattleInfo = TitanService.instance.getTitanBattleInfo(userId);
            viewUser.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(userId);
            viewUser.fighterBattleInfo = FighterService.instance.getFighterSkillEffect(userId, troop.getFighterId(), FighterSkillType.active);
            viewUser.fighterAdvanceLevel = troop.getFighterAdvanceLevel();
            viewUser.fighterSkinGid = troop.getFighterSkinGid();
            viewUser.armamentSkillBattleInfo = ArmamentService.instance.getSkillBattleInfo(userId);
            return viewUser;
        }
    }

    private ViewAlliBattleUser createUserSimple(long userId, BattleUnit troopInfo) {
        if (userId == UserInfo.NPC_USER) {
            AlliPveNpcTroopExtra npcExtra = AlliPveTroopService.instance.getAlliPveExtra(troopInfo.getBattleUnitId());
            ViewAlliBattleUser viewUser = new ViewAlliBattleUser();
            AllianceRaidTroopConf troopConf = AllianceRaidConfManager.instance.getNpcTroopConf(npcExtra.getConfId());
            viewUser.allianceId = userId;
            viewUser.nick = troopConf.getDifficulty() + "";
            viewUser.userId = userId;
            viewUser.customIcon = (long) npcExtra.getConfId();
            viewUser.icon = (long) npcExtra.getConfId();
            viewUser.serverId = ConstantConfig.server_id;
            // viewUser.kingdomMemberGid = KingdomService.instance.getKingdomMemberGid(userId);
            return viewUser;
        } else {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            ViewAlliBattleUser viewUser = new ViewAlliBattleUser();
            viewUser.allianceId = user.getAllianceId();
            viewUser.nick = user.getName();
            viewUser.userId = user.getId();
            viewUser.customIcon = user.getCustomIcon();
            viewUser.icon = user.getSystemIcon();
            viewUser.serverId = ConstantConfig.server_id;
            viewUser.kingdomMemberGid = KingdomService.instance.getKingdomMemberGid(userId);
            return viewUser;
        }
    }

    public Response createSendQuickFightBattleResult(long firstAttackerId, boolean isAttackerWin, long nodeId) {
        RPCSendAlliBattleQuickFightResult.Response res = new RPCSendAlliBattleQuickFightResult.Response();
        res.success = true;
        res.attackerWin = isAttackerWin;
        res.troopId = firstAttackerId;
        res.confNodeId = BattleFieldMapNode.toNodeIndex(nodeId);
        return res;
    }

    public RPCWithdrawAlliBattle.Response createWithdrawAlliBattle(BattleRetreatUser retreatUser, BattleFieldMapNode mapNode) {
        RPCWithdrawAlliBattle.Response response = new RPCWithdrawAlliBattle.Response();
        response.user = retreatUser;
        response.battleId = mapNode.getBattleId();
        response.success = true;
        return response;
    }

    public RPCUpdateAlliBattle.Response createAddMarchMessage(BattleFieldMarch march) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        AlliPveTroopInfo troop = AlliPveTroopService.instance.getAlliPveTroop(march.getId());
        data.action = UpdateAlliBattleAction.AddMarch.id();
        createUpdateAlliBattleDataMarchView(troop, data);
        response.updateData = data;
        response.success = true;
        return response;
    }

    private void createUpdateAlliBattleDataMarchView(BattleUnit troop, ViewAlliBattleUpdataData data) {
        ViewAlliBattleMarch march = createMarchView(troop);
        data.endMarchTime = march.endMarchTime;
        data.fromNode = march.fromNode;
        data.toNode = march.toNode;
        data.id = march.id;
        data.user = march.user;
        data.soldiers = march.soldiers;
        data.timeLeft = march.tl;
        data.totalTime = march.toTime;
        data.withdraw = march.withdraw;
        data.replayMarchUserId = march.user.userId;
        data.buffs = march.buffs;
    }

    private ViewAlliBattleMarch createMarchView(BattleUnit troop) {
        ViewAlliBattleMarch marchView = new ViewAlliBattleMarch();
        marchView.endMarchTime = (int) (troop.getEndMarchTime() / 1000);
        marchView.fromNode = (long) BattleFieldMapNode.toNodeIndex(troop.getFromNodeId());
        marchView.toNode = (long) BattleFieldMapNode.toNodeIndex(troop.getToNodeId());
        marchView.id = troop.getBattleUnitId();
        marchView.user = createUserSimple(troop.getUserId(), troop);
        marchView.soldiers = troop.getSoldierList();
        marchView.tl = (int) (troop.getTimeLeft() / 1000 + 1);
        marchView.toTime = (int) (troop.getMarchTime() / 1000);
        if (troop.isWithdraw()) {
            marchView.withdraw = true;
        }
        marchView.buffs = troop.getBuffs();
        return marchView;
    }

    public RPCUpdateAlliBattle.Response createUpdateMarchMessage(BattleFieldMarch march) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        AlliPveTroopInfo troop = AlliPveTroopService.instance.getAlliPveTroop(march.getId());
        data.action = UpdateAlliBattleAction.UpdateMarch.id();
        createUpdateAlliBattleDataMarchView(troop, data);
        response.updateData = data;
        response.success = true;
        return response;
    }

    public RPCUpdateAlliBattle.Response createRemoveMarchData(BattleFieldMarch march) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.RemoveMarch.id();
        data.id = march.getId();
        data.replayMarchUserId = march.getUserId();
        response.updateData = data;
        response.success = true;
        return response;
    }

    public ViewAlliBattleUserTroop createUserTroopView(BattleUnit troop) {
        ViewAlliBattleUserTroop viewTroop = new ViewAlliBattleUserTroop();
        if (troop == null || !troop.isValid()) {
            viewTroop.status = AlliBattleUserStatus.noarmy.id();
            viewTroop.battle_army = new ArrayList<Integer>();
        } else {
            viewTroop.battle_army = troop.getSoldierList();
            viewTroop.fromNode = BattleFieldMapNode.toNodeIndex(troop.getFromNodeId());
            viewTroop.toNode = BattleFieldMapNode.toNodeIndex(troop.getToNodeId());
            viewTroop.buffs = troop.getBuffs();

            if (troop.getStatus() == TroopStatus.marching) {
                viewTroop.timeleft = (int) (troop.getTimeLeft() / 1000);
                viewTroop.totalTime = troop.getTotalTime();
                viewTroop.withdraw = troop.isWithdraw();
            } else if (troop.getStatus() == TroopStatus.stay) {
                viewTroop.toNode = BattleFieldMapNode.toNodeIndex(troop.getToNodeId());
            }
            viewTroop.troopId = troop.getBattleUnitId();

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

    public RPCUpdateAlliBattle.Response createAddTroopUpdateData(int confIndex, BattleUnit troop) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.AddTroop.id();
        data.id = (long) confIndex;
        ViewAlliBattleTroop viewTroop = createViewTroop(troop);
        data.troop = viewTroop;
        response.updateData = data;
        response.success = true;
        return response;
    }

    // 节点删除军队
    public RPCUpdateAlliBattle.Response createRemoveTroopMessage(int confIndex, long troopId) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.RemoveTroop.id();
        data.id = (long) confIndex;
        data.troopId = troopId;
        response.updateData = data;
        response.success = true;
        return response;
    }

    public RPCUpdateAlliBattleUserData.Response createWarBeginFightMessage(WorldAllianceRaid raid) {
        RPCUpdateAlliBattleUserData.Response response = new RPCUpdateAlliBattleUserData.Response();
        ViewAlliBattleUpdataUserData userData = new ViewAlliBattleUpdataUserData();
        long now = Time.nowLong();
        userData.battleLeftTime = (int) ((raid.getEndTime() - now) / 1000);
        response.userData = userData;
        response.success = true;
        return response;
    }

    public ViewAlliBattleNode createNodeSimpleView(BattleFieldMapNode node) {
        ViewAlliBattleNode view = new ViewAlliBattleNode();
        view.id = (long) node.getConfIndex();
        if (node.getFirstDefencer() > 0) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(node.getFirstDefencer());
            view.aid = user.getAllianceId();
        } else if (node.getFirstDefencer() == UserInfo.NPC_USER) {
            view.aid = UserInfo.NPC_USER;
        }

        if (node.isInBattle()) {
            view.battleId = node.getBattleId();
        }
        view.buffs = node.getBuffs();
        return view;
    }

    public List<ViewAlliBattleMarch> createMarchViewList(List<BattleUnit> allMarchingTroops) {
        List<ViewAlliBattleMarch> viewList = new ArrayList<ViewAlliBattleMarch>();
        for (BattleUnit troop : allMarchingTroops) {
            viewList.add(createMarchView(troop));
        }
        return viewList;
    }

    public RPCUpdateAlliBattle.Response createAddUserBuffMessage(long userId, int bfType, double effect, int confNodeIndex, BattleUnit troopInfo) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.AddBuff.id();
        data.type = bfType;
        data.effectValue = effect;
        data.id = (long) confNodeIndex;
        data.user = createUserSimple(userId, troopInfo);
        response.updateData = data;
        response.success = true;
        return response;

    }

    public RPCUpdateAlliBattle.Response createShowBuffMessage(BattleFieldMapNode node) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.ShowBuff.id();
        data.type = node.getBuffType();
        data.effectValue = node.getBuffValue();
        data.id = (long) node.getConfIndex();
        response.updateData = data;
        response.success = true;
        return response;
    }

    public RPCUpdateAlliBattle.Response createHideBuffMessage(BattleFieldMapNode node) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.HideBuff.id();
        data.id = (long) node.getConfIndex();
        response.updateData = data;
        response.success = true;
        return response;
    }

    public RPCUpdateAlliBattle.Response createPlayerDeadMessage(ArrayList<BattleUnit> troopList, BattleFieldMapNode node, BattleFieldPlayerDeadType deadType) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        response.success = true;

        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.losers = new ArrayList<ViewUserSimple>();
        for (BattleUnit unit : troopList) {
            data.losers.add(createSimpleUserInfo(unit));
        }
        data.id = (long) node.getConfIndex();
        data.deadType = deadType.id();
        data.action = UpdateAlliBattleAction.PlayerDead.id();
        response.updateData = data;
        return response;

    }

    public RPCUpdateAlliBattle.Response createGameOverUpdateData(long winAlliance, int useTime, int groupId) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        response.success = true;
        ViewAlliBattleUpdataData data = new ViewAlliBattleUpdataData();
        data.action = UpdateAlliBattleAction.GameOver.id();
        data.winAllianceId = winAlliance;
        data.pveUseTime = useTime;
        data.groupId = groupId;
        response.updateData = data;
        return response;
    }

}

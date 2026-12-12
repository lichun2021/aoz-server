package com.camelgames.expeditionwarserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf.MapFixNodeConfPos;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionAlliInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionStar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarBet;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckServerStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDismissRally;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetKingdomWarDefendTroops;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetMarchTroopInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetNpcInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetSmallMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackRally;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWAddSoldiers;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWAddWallHp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWDoBet;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWHealHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWJoin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWLeave;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWQueryNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSpeedUpHospital;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncCitySkin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncMapThumbnail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUnSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUpdateStar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUsePrepareSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWBuff;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWNodeInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNpcInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarArmy;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeMine;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.rpc.ExpeditionCommonResponse;
import com.camelgames.expeditionwarserver.rpc.RPCAnnotation;
import com.camelgames.expeditionwarserver.rpc.RPCMethodAnnotation;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.schedule.ExpeditionFinishTreatmentEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionScheduleEvent;
import com.camelgames.expeditionwarserver.schedule.ExpeditionScheduleEventManager;
import com.camelgames.expeditionwarserver.service.ExpeditionArmyService;
import com.camelgames.expeditionwarserver.service.ExpeditionBaseNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionBetService;
import com.camelgames.expeditionwarserver.service.ExpeditionBuffService;
import com.camelgames.expeditionwarserver.service.ExpeditionCityNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionHospitalManager;
import com.camelgames.expeditionwarserver.service.ExpeditionMoveCityFrequencyManager;
import com.camelgames.expeditionwarserver.service.ExpeditionRallyService;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionSkillService;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.service.ExpeditionViewService;
import com.camelgames.expeditionwarserver.service.ExpeditionWarFlagService;
import com.camelgames.expeditionwarserver.service.battle.ExpeditionBattleService;
import com.camelgames.expeditionwarserver.service.items.SpeedUpMarchItemProcessor;
import com.camelgames.expeditionwarserver.world.ExpeditionAllianceBattleManager;
import com.camelgames.expeditionwarserver.world.ExpeditionBattle;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.ExpeditionMarchingTroop;
import com.camelgames.expeditionwarserver.world.ExpeditionMarchingTroopManager;
import com.camelgames.expeditionwarserver.world.ExpeditionTowerManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAlliance;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAllianceManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionBattleManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMapManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMapRegion;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMapRegionManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWar;
import com.camelgames.expeditionwarserver.world.WorldServerManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RPCAnnotation
public class ExpeditionMapHandler {

    @RPCMethodAnnotation(auth = false)
    public RPCEWSyncMapData.Response ewSyncMapData(RequestContext context, RPCEWSyncMapData.Request request) {
        RPCEWSyncMapData.Response resp = new RPCEWSyncMapData.Response();
        int x = Math.max(Math.min(WorldExpeditionMapManager.instance.getMapWidth() - 1, request.x), 0);
        int y = Math.max(Math.min(WorldExpeditionMapManager.instance.getMapHeight() - 1, request.y), 0);
        long viewportNodeId = ExpeditionMapNode.toId(x, y);

        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(request.userId);
        if (user != null) {
            ViewMapData mapData = ExpeditionViewService.instance.createViewportMapData(viewportNodeId, user.getJoinWarId());
            resp.mapData = mapData;
            WorldExpeditionMapManager.instance.changeUserViewport(user.getId(), viewportNodeId, user.getJoinWarId());
            if (request.needCastle != null && request.needCastle) {
                ExpeditionMapNode cityNode = ExpeditionMapNodeManager.getInstance(user.getJoinWarId()).getMapNodeRead(user.getCityNodeId());
                ViewMapNode view = ExpeditionViewService.instance.createMapNodeView(cityNode);
                if (view != null)
                    resp.mapData.getNodes().add(view);
            }
        }
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWSyncMapThumbnail.Response ewSyncMapThumbnail(RequestContext context, RPCEWSyncMapThumbnail.Request request) {
        RPCEWSyncMapThumbnail.Response resp = new RPCEWSyncMapThumbnail.Response();
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(request.userId);
        ViewMapData mapData = ExpeditionViewService.instance.createViewportMapThumbnail(user, request.viewIndexes);
        resp.mapData = mapData;
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossServerHeartBeat.Response crossHeartBeat(RequestContext context, RPCCrossServerHeartBeat.Request request) {
        WorldServerManager.getInstance().setOnline(request.fromServerId, request.connectorId, context.getIoSession());
        RPCCrossServerHeartBeat.Response response = new RPCCrossServerHeartBeat.Response();
        response.serverId = ConstantConfig.server_id;
        response.connectorId = request.connectorId;
        response.gameServerId = request.fromServerId;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCTestAny.Response testAny(RequestContext context, RPCTestAny.Request request) {
        List<Long> semis = ExpeditionService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from expedition_war where war_type=1",
                Long.class);
        List<Long> finals = ExpeditionService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from expedition_war where war_type=2",
                Long.class);
        if (request.v1.equals("expeditionwar")) {
            long warId = Long.parseLong(request.v2.trim());
            ExpeditionWarStatus status = ExpeditionWarStatus.valueOf(request.v3.trim());
            int startTime = Time.nowInt() + 60;
            changeExpeditionWarStatus(warId, status, startTime);
        } else if (request.v1.equals("expeditionwarsemi")) {
            int semiStartTime = (int) ((Time.nowLong() + 300 * Time.Second) / Time.Second);
            int finalStartTime = (int) ((Time.nowLong() + Time.Week + 300 * Time.Second) / Time.Second);
            ExpeditionWarStatus status = ExpeditionWarStatus.valueOf(request.v3.trim());
            for (long warId : semis) {
                changeExpeditionWarStatus(warId, status, semiStartTime);
            }
            for (long warId : finals) {
                changeExpeditionWarStatus(warId, ExpeditionWarStatus.Wait1, finalStartTime);
            }
        } else if (request.v1.equals("expeditionwarfinal")) {
            int semiStartTime = (int) ((Time.nowLong() - Time.Week + 300 * Time.Second) / Time.Second);
            int finalStartTime = (int) ((Time.nowLong() + 300 * Time.Second) / Time.Second);
            ExpeditionWarStatus status = ExpeditionWarStatus.valueOf(request.v3.trim());
            for (long warId : semis) {
                changeExpeditionWarStatus(warId, ExpeditionWarStatus.Finish, semiStartTime);
            }
            for (long warId : finals) {
                changeExpeditionWarStatus(warId, status, finalStartTime);
            }
        } else if (request.v1.equals("embattle")) {
            List<Long> circleUsers = GameUtility.convertStringToList(request.v2, Long.class);
            int radius = request.v5.intValue();
            ExpeditionWarNodeCity nodeCity = ExpeditionCityNodeService.instance.getCity(request.v4);
            long battleNodeId = nodeCity.getNodeId();
            int x = ExpeditionMapNode.idToX(battleNodeId);
            int y = ExpeditionMapNode.idToY(battleNodeId);
            List<Long> circleNodes = Lists.newArrayList();
            for (int i = x - radius; i <= x + radius; i++) {
                for (int j = y - radius; j <= y + radius; j++) {
                    long nodeId = ExpeditionMapNode.toId(i, j);
                    ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(nodeCity.getWarId()).getMapNodeRead(nodeId);
                    double dist = ExpeditionMapNode.distance(nodeId, battleNodeId);
                    if (dist >= radius && dist < 1.5 * radius && node.isEmpty()) {
                        circleNodes.add(nodeId);
                    }
                }
            }

            int nodeNum = circleNodes.size();
            int userNum = circleUsers.size();
            int inter = nodeNum / userNum;
            inter = inter == 0 ? 1 : inter;
            int i = 0;
            for (long uid : circleUsers) {
                long nodeId = 0;
                try {
                    nodeId = circleNodes.get(i);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                WorldExpeditionMapManager.instance.moveTo(uid, CityMoveType.AdvanceMove, nodeId);
                i += inter;
            }
        } else if (request.v1.equals("big_pvp")) {
            List<Long> attackUsers = GameUtility.convertStringToList(request.v3, Long.class);
            List<Long> defendUsers = GameUtility.convertStringToList(request.v2, Long.class);

            long battleNodeId = ExpeditionCityNodeService.instance.getCity(request.v4).getNodeId();
            for (long uid : attackUsers) {
                ExpeditionTroopService.instance.safeRemoveTroops(uid);
                testBigPvp(uid, true, battleNodeId);
            }
            for (long uid : defendUsers) {
                ExpeditionTroopService.instance.safeRemoveTroops(uid);
                testBigPvp(uid, false, battleNodeId);
            }
        }
        return new RPCTestAny.Response();
    }

    private void changeExpeditionWarStatus(long warId, ExpeditionWarStatus status, int startTime) {
        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
        war.setWarStatus(status);
        switch (status) {
        case Wait1:
            break;
        case Fight1:
            startTime = startTime - 1800;
            break;
        case Wait2:
            startTime = startTime - 1800 - 600;
            break;
        case Fight2:
            startTime = startTime - 2 * 1800 - 600;
            break;
        case Wait3:
            startTime = startTime - 2 * 1800 - 2 * 600;
            break;
        case Fight3:
            startTime = startTime - 3 * 1800 - 2 * 600;
            break;
        case WaitFinish:
            startTime = startTime - 3 * 1800 - 3 * 600;
            break;
        case Finish:
            break;
        default:
            break;
        }
        war.setFightTimeTest(startTime * Time.Second);
        ExpeditionService.instance.updateExpeditionWar(war);
        JdbcDBTool dbTool = ExpeditionService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
        dbTool.getJdbcTemplate().execute("delete from expedition_war_bet where id>0");
        dbTool.getJdbcTemplate().execute("update expedition_war_flag_season set start_tip=0, semi_tip=0, final_tip=0, top16_tip=0, top4_tip=0, top1_tip=0, user_tip=0, realm_tip=0 where id>0");
        dbTool.getJdbcTemplate().execute(
                "update expedition_war_flag_server set match_tip=0, start_tip=0, end_tip=0, battle1_tip=0, reward1_tip=0, battle2_tip=0, reward2_tip=0, battle3_tip=0, reward3_tip=0, king_tip =0 where id>0");
    }

    private void testBigPvp(final long uid, final boolean attack, final long battleNodeId) {
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (int idx = 0; idx <= 6; idx++) {
            fac.add(idx, 1000);
        }
        ExpeditionScheduleEventManager.instance.submitWithFixedDelay(new ExpeditionScheduleEvent() {
            @Override
            public void exec() {
                Map<Integer, Integer> allSoldiers = GameUtility.convertIntListToMap(Lists.newArrayList(33620109, 100, 33619988, (int) (20000 * Math.random()), 33620010, (int) (20000 * Math.random()),
                        33620014, (int) (20000 * Math.random()), 33619997, (int) (20000 * Math.random()), 33620013, (int) (20000 * Math.random()), 33619982, (int) (120 * Math.random()), 33619991,
                        (int) (20000 * Math.random()), 33620024, (int) (20000 * Math.random())));
                ExpeditionWarNodeCity nodeCity = ExpeditionCityNodeService.instance.getCity(uid);

                List<ExpeditionWarTroop> troops = ExpeditionTroopService.instance.getTroopInfoList(uid);
                boolean create = false;
                if (troops.isEmpty()) {
                    create = true;
                } else {
                    for (ExpeditionWarTroop t : troops) {
                        if (t.getStatus() == TroopStatus.marching && !ExpeditionTroopService.instance.isWithdraw(t)) {
                            t.setWarId(nodeCity.getWarId());
                            create = false;
                        }
                    }
                }
                if (create) {
                    ExpeditionWarTroop troop = new ExpeditionWarTroop(allSoldiers);
                    troop.setWarId(nodeCity.getWarId());
                    troop.setUserId(uid);
                    ExpeditionTroopService.instance.create(troop);
                    ExpeditionTroopService.instance.startMarch(troop, nodeCity.getNodeId(), battleNodeId, attack ? MarchType.attack : MarchType.reinforce, null, MarchTimeType.Second_VideoTest_60);
                } else {
                    for (ExpeditionWarTroop t : troops) {
                        if (t.getStatus() == TroopStatus.marching) {
                            LoggerService.trace("1021480 update troop info " + t.getId());
                            ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(GlobalType.itemMarchSpeepUp.id(), 0);
                            float value = (float) Math.pow(1 - conf.getEffectValue1() / 1000.0f, 1);
                            int timeLeft = (int) (t.getTimeLeft() * value);
                            int marchTime = t.getMarchTime() - t.getTimeLeft() + timeLeft;
                            ExpeditionTroopService.instance.speedUpTroop(t, timeLeft, marchTime);
                        }
                    }
                }
            }

            @Override
            public String getId() {
                return "testBigPvp" + uid;
            }
        }, Time.Second * fac.get(), Time.Second * 3);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWJoin.Response ewJoin(RequestContext context, RPCEWJoin.Request request) {
        long userId = request.userId;
        ExpeditionService.instance.updateAlliUserData(request.enterData);
        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(request.enterData.warId);
        ExpeditionWarFlagService.instance.checkMaxPpl(war, request.fromServerId);
        ExpeditionUserInfo user = ExpeditionService.instance.findExpeditionUser(request.userId);
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.joinWar(request.enterData);
        ExpeditionArmyService.instance.enterMap(request.enterData);
        ExpeditionWarFlagService.instance.joinWar(war, user.getId());
        ExpeditionWarFlagUser fu = ExpeditionWarFlagService.instance.findFlagUser(userId, war.getId());
        Assertion.isTrue(fu.getJoinNum() <= 2, RPCErrorType.ErrorEWThreeTimes, "user %d join war %d three times", user.getId(), war.getId());

        RPCEWJoin.Response resp = new RPCEWJoin.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.warId = war.getId();
        resp.x = ExpeditionMapNode.idToX(city.getNodeId());
        resp.y = ExpeditionMapNode.idToY(city.getNodeId());
        resp.userData = ExpeditionArmyService.instance.createViewEWUserData(userId);
        resp.commonResponse.getCreate().allianceBattles = ExpeditionAllianceBattleManager.getInstance(war.getId()).createAllianceBattleViewList(userId);
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWLeave.Response ewLeave(RequestContext context, RPCEWLeave.Request request) {
        long userId = request.userId;

        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(userId);
        Assertion.notNull(city, RPCErrorType.ErrorDataError, "user %d has not join war", userId);
        long warId = city.getWarId();
        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
        ExpeditionMapNodeManager.getInstance(warId).lockUser(userId);
        WorldExpeditionMapManager.instance.clearUserViewPort(userId, city.getWarId());
        Assertion.isTrue(ExpeditionService.instance.hasNoTroop(userId), RPCErrorType.ErrorBattleTroopLimit, "user %d has troop out city, not allowed to leave", userId);

        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        List<Long> troopIds = Lists.newArrayList();
        if (user.hasAlliance()) {
            troopIds = Lists.newArrayList(ExpeditionAllianceBattleManager.getInstance(city.getWarId()).getAllianceBattle(user.getAllianceId()).getAllTroopIds().keySet());
        }
        List<Long> watcherIds = ExpeditionTowerManager.instance.getWatchTroopsIdList(userId);
        WorldExpeditionMapManager.instance.dismissEnemyRally(userId, city.getWarId(), city.getNodeId());
        ExpeditionCityNodeService.instance.leaveWar(userId);
        ExpeditionTowerManager.instance.clear(userId);
        ExpeditionBuffService.instance.leaveWar(warId, userId);
        ExpeditionWarFlagService.instance.leaveWar(war, userId);

        RPCEWLeave.Response resp = new RPCEWLeave.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.clearAlliBattleTroopIds = troopIds;
        resp.clearWatcherTroopIds = watcherIds;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWEnterWildMap.Response ewEnterWildMap(RequestContext context, RPCEWEnterWildMap.Request request) {
        long userId = request.userId;
        ExpeditionService.instance.updateAlliUserData(request.enterData);
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        ExpeditionCityNodeService.instance.processLogin(request.enterData);
        ExpeditionTroopService.instance.processLogin(userId);
        WorldExpeditionMapManager.instance.processLogin(userId);
        ExpeditionBuffService.instance.processLogin(userId);
        RPCEWEnterWildMap.Response resp = new RPCEWEnterWildMap.Response();
        resp.innerReq = request;
        resp.userData = ExpeditionArmyService.instance.createViewEWUserData(userId);
        resp.userId = userId;
        resp.troops = ExpeditionViewService.instance.createAllTroopView(userId, request.enterData.warId);
        resp.rallyTroops = ExpeditionViewService.instance.createAllRallyTroopView(userId);
        resp.allianceBattles = ExpeditionAllianceBattleManager.getInstance(user.getJoinWarId()).createAllianceBattleViewList(userId);
        resp.watcher = ExpeditionTowerManager.instance.getWatchTroops(userId);
        long cityNode = ExpeditionCityNodeService.instance.getCityNode(userId);
        if (cityNode != -1) {
            resp.x = ExpeditionMapNode.idToX(cityNode);
            resp.y = ExpeditionMapNode.idToY(cityNode);
        }
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWStartMarch.Response ewStartMarch(RequestContext context, RPCEWStartMarch.Request request) {
        long warId = request.warId;
        List<Integer> itemGids = request.itemGids;
        MarchType marchType = IdEnum.get(MarchType.class, request.cate);
        ExpeditionUserInfo user = ExpeditionService.instance.findExpeditionUser(request.userId);
        long destination = ExpeditionMapNode.toId(request.toX, request.toY);
        ExpeditionMapNodeManager.getInstance(warId).lockUser(user.getId());
        List<Integer> list = request.soldiers;
        Long fighterId = request.fighterGameId;
        ExpeditionTroopService.instance.checkTroopSoldierCountLimit(user.getId(), list, request.maxSoliderNum);

        long targetUserId = -1;
        switch (marchType) {
        case attack: {
            ExpeditionMapNode destNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(destination);
            if (destNode.isExpeditionMine()) {
                if (destNode.getFirstDefenceUser() != UserInfo.NO_USER) {
                    ExpeditionUserInfo defUser = ExpeditionService.instance.findExpeditionUser(destNode.getFirstDefenceUser());
                    if (defUser.getServerId() == user.getServerId()) {
                        Assertion.isTrue(defUser.getAllianceId() == user.getAllianceId(), RPCErrorType.ErrorLegendWarSameRelam, "user %d target user %d is the same relam", user.getId(), defUser
                                .getId());
                    }
                }
            } else {
                targetUserId = destNode.getUserId();
            }
        }
            break;
        case spy:
        case rally: {
            ExpeditionMapNode destNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(destination);
            targetUserId = destNode.getUserId();
        }
            break;
        case joinRally: {
            ExpeditionWarTroop leaderTroop = ExpeditionTroopService.instance.getTroopInfo(request.rallyLeaderTroopId);
            if (leaderTroop != null) {
                ExpeditionMapNode destNode = ExpeditionMapNodeManager.getInstance(leaderTroop.getWarId()).getMapNodeRead(leaderTroop.getRallyNodeId());
                targetUserId = destNode.getUserId();
            }
        }
            break;
        default:
            break;
        }
        if (targetUserId > 0) {
            ExpeditionUserInfo targetUser = ExpeditionService.instance.findExpeditionUser(targetUserId);
            Assertion.isTrue(targetUser.getServerId() != user.getServerId(), RPCErrorType.ErrorLegendWarSameRelam, "user %d target user %d is the same relam", user.getId(), targetUser.getId());
        }
        float marchSpeed = request.marchSpeed * (1 + ExpeditionBaseNodeService.instance.getWarBuffTech(user.getId(), TechEffectType.marchSpeed) / ConstantConfig.base_percent_value);
        int power = request.power;
        int troopPowerLimit = request.maxSoliderNum == null ? 0 : request.maxSoliderNum;
        switch (marchType) {
        case attack:
            ExpeditionTroopService.instance.startAttackMarch(user, list, fighterId, destination, marchSpeed, power, troopPowerLimit,itemGids);
            break;
        case reinforce:
            ExpeditionTroopService.instance.startReinforceMartch(user, list, fighterId, destination, marchSpeed, power, troopPowerLimit,itemGids);
            break;
        case spy:
            ExpeditionTroopService.instance.startSpyMartch(user, destination, marchSpeed, power, troopPowerLimit);
            break;
        case rally:
            ExpeditionRallyService.instance.startRally(user, list, fighterId, destination, request.rallyDuration, marchSpeed, power, troopPowerLimit,itemGids);
            break;
        case joinRally:
            ExpeditionRallyService.instance.startJoinRallyMarch(user, list, fighterId, destination, request.rallyLeaderTroopId, marchSpeed, power, troopPowerLimit,itemGids);
            break;
        default:
            break;
        }

        RPCEWStartMarch.Response resp = new RPCEWStartMarch.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCRetreatBattle.Response retreatBattle(RequestContext context, RPCRetreatBattle.Request request) {
        long warId = request.expeditionWarId;
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeWrite(ExpeditionMapNode.getMapNodeByBattleId(request.battleId));
        ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(mapNode.getWarId()).getBattleRead(request.battleId);
        if (!mapNode.isInBattle() || battle == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (Time.nowLong() > battle.getFinishTime()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        Assertion.isTrue(Time.nowLong() - battle.getStartTime() >= GlobalConf.instance.getRetreatAbleTimeLong(), RPCErrorType.ErrorNotInRetreatAbleTime, "");
        RPCRetreatBattle.Response resp = ExpeditionBattleService.instance.startRetreatBattle(battle, mapNode, request.userId);
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCWatchBattle.Response watchBattle(RequestContext context, RPCWatchBattle.Request request) {
        long warId = request.expeditionWarId;
        long nodeId = ExpeditionMapNode.toId(request.x, request.y);
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
        ExpeditionBattle battle = WorldExpeditionBattleManager.getInstance(mapNode.getWarId()).getBattleRead(mapNode.getBattleId());

        Assertion.isTrue(mapNode.isInBattle() && battle != null, RPCErrorType.ErrorNodeBattleFinished, "node " + nodeId + " not in battle status");
        Assertion.isTrue(battle.getFinishTime() > Time.nowLong(), RPCErrorType.ErrorDataError, "battle " + mapNode.getBattleId() + " is finished");
        ExpeditionBattleService.instance.watchBattle(request.userId, mapNode);

        RPCWatchBattle.Response resp = new RPCWatchBattle.Response();
        resp.innerReq = request;
        resp.userId = request.userId;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public void unWatchBattle(RequestContext context, RPCUnWatchBattle.Request request) {
        long warId = request.expeditionWarId;
        long nodeId = ExpeditionMapNode.toId(request.x, request.y);
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
        if (mapNode.isInBattle()) {
            ExpeditionBattleService.instance.unwatchBattle(request.userId, mapNode.getBattleId());
        }
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWSpeedUpHospital.Response ewSpeedUpHospital(RequestContext context, RPCEWSpeedUpHospital.Request request) {
        long userId = request.userId;
        ExpeditionWarArmy army = ExpeditionArmyService.instance.getUserArmy(userId);
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d army not exists", userId);
        Assertion.isFalse(army.isHospitalIdle(), RPCErrorType.ErrorDataError, "user %d hospital not idle", userId);
        List<Reward> cost = Lists.newArrayList();
        int speedUpTime = ExpeditionHospitalManager.calcHealSpeedupCost(request.currentMojo, request.currentCounts, army.getTimeLeft(), request.speedUpItems, request.useMojo, cost, userId);
        army.speedUp(speedUpTime * Time.Second);
        ExpeditionArmyService.instance.update(army);
        if (army.getTimeLeft() == 0) {
            new ExpeditionFinishTreatmentEvent(army.getUserId(), army.getFinishTime()).exec();
        } else {
            ExpeditionScheduleEventManager.instance.submit(new ExpeditionFinishTreatmentEvent(army.getUserId(), army.getFinishTime()));
        }
        RPCEWSpeedUpHospital.Response resp = new RPCEWSpeedUpHospital.Response();
        resp.innerReq = request;
        resp.userId = userId;
        resp.userData = ExpeditionArmyService.instance.createViewEWUserData(userId);
        resp.realCosts = RewardUtil.toList(cost);
        resp.realmTaskSpeedUpTime = speedUpTime;
        return resp;
        
        
        
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWHealHospital.Response ewHealHospital(RequestContext context, RPCEWHealHospital.Request request) {
        long userId = request.userId;
        Map<Integer, Integer> treatment = GameUtility.convertIntListToMap(request.soldiers);

        ExpeditionWarArmy army = ExpeditionArmyService.instance.getUserArmy(userId);
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d army not exists", userId);
        Assertion.isTrue(army.isHospitalIdle(), RPCErrorType.ErrorDataError, "user %d hospital not idle", userId);
        Assertion.isTrue(army.enoughWoundedSolider(treatment), RPCErrorType.ErrorDataError, "user %d wounded solider not enough", userId);
        army.removeWoundeds(treatment);
        army.setTreatmentMap(treatment);

        int useTime = (int) (request.useTime / (1 + ExpeditionBaseNodeService.instance.getWarBuffTech(userId, TechEffectType.cureSpeed) / ConstantConfig.base_percent_value));
        if (request.directComplete) {
            int costMojo = RewardService.getMojoByTime(useTime);
            Assertion.isTrue(costMojo <= request.totalMojo, RPCErrorType.ErrorDataError, "user %d mojo not enought", userId);
            request.costs.add(GlobalType.freeMojo.getId());
            request.costs.add(0);
            request.costs.add(costMojo);
            army.setFinishTime(0);
        } else {
            army.setFinishTime(Time.nowLong() + useTime * Time.Second);
        }
        ExpeditionArmyService.instance.update(army);

        if (request.directComplete) {
            new ExpeditionFinishTreatmentEvent(army.getUserId(), army.getFinishTime()).exec();
        } else {
            ExpeditionScheduleEventManager.instance.submit(new ExpeditionFinishTreatmentEvent(army.getUserId(), army.getFinishTime()));
        }
        RPCEWHealHospital.Response resp = new RPCEWHealHospital.Response();
        resp.innerReq = request;
        resp.userId = request.userId;
        resp.userData = ExpeditionArmyService.instance.createViewEWUserData(userId);
        resp.realmTaskSpeedUpTime = request.directComplete ? useTime : 0;
        resp.realmTaskHealSoldier = request.soldiers;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWAddWallHp.Response ewAddWallHp(RequestContext context, RPCEWAddWallHp.Request request) {
        int increaseHp = ItemConfManager.getInstance().getItemLevelConf(GlobalType.itemWallHpRecoverCount.id(), 0).getEffectValue1() * request.count;
        ExpeditionCityNodeService.instance.recoverHp(request.userId, increaseHp);

        ExpeditionArmyService.instance.updateViewEWUserData(request.userId);
        RPCEWAddWallHp.Response resp = new RPCEWAddWallHp.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSendBackRally.Response sendBackRally(RequestContext context, RPCSendBackRally.Request request) {
        long warId = request.expeditionWarId;
        long userId = request.userId;
        long troopId = request.troopId;
        List<ExpeditionWarTroop> troops = ExpeditionTroopService.instance.getTroopInfoList(userId);
        for (ExpeditionWarTroop troopInfo : troops) {
            if (troopInfo.isRallyLeader()) {
                ExpeditionMapNode targetNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(troopInfo.getRallyNodeId());
                if (targetNode.getRallyingTroops().containsKey(troopId)) {
                    ExpeditionTroopService.instance.sendBackRally(ExpeditionTroopService.instance.getTroopInfo(troopId));
                }
            }
        }
        RPCSendBackRally.Response resp = new RPCSendBackRally.Response();
        resp.userId = userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCUseSkill.Response useSkill(RequestContext context, RPCUseSkill.Request request) {
        ExpeditionSkillService.instance.useRecallAllTroop(request.userId, request.expeditionWarId);

        RPCUseSkill.Response resp = new RPCUseSkill.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetKingdomWarDefendTroops.Response getDefendTroops(RequestContext context, RPCGetKingdomWarDefendTroops.Request request) {
        long userId = request.userId;
        long warId = request.expeditionWarId;
        RPCGetKingdomWarDefendTroops.Response response = new RPCGetKingdomWarDefendTroops.Response();
        ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(request.nodeId);
        if (node.getDefendTroops().size() > 0) {
            WorldExpeditionAlliance alliance = WorldExpeditionAllianceManager.getInstance().getMapNodeAlliance(node);
            if (alliance != null) {
                response.alliance = ExpeditionViewService.instance.createAllianceSimplestView(alliance);
            }
            if (ExpeditionBattleService.instance.isEnemy(userId, node)) {
                response.user = ExpeditionViewService.instance.createSimplestUserInfoView(node.getFirstDefenceUser());
            } else {
                response.troops = new ArrayList<ViewTroop>();
                for (ExpeditionWarTroop troop : ExpeditionTroopService.instance.getDefendTroopList(node.getId(), warId)) {
                    response.troops.add(ExpeditionViewService.instance.createTroopView(troop));
                }
            }
        }

        if (node.getType() != GlobalType.mapAllianceStronghold && node.getType() != GlobalType.mapAlliancePortalGate && node.getType() != GlobalType.mapAlliancePortalTower && node
                .getType() != GlobalType.mapAlliAltar) {
            response.maxReinforceNum = ExpeditionTroopService.instance.getReforcementSoliderMaxCount(node, null);
        }
        response.innerReq = request;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCUseItem.Response useItem(RequestContext context, RPCUseItem.Request request) {
        RPCUseItem.Response resp = new RPCUseItem.Response();
        long userId = request.userId;
        long warId = request.expeditionWarId;
        int gid = request.gid;
        int level = request.level;
        int count = request.count;

        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
        Assertion.isTrue(count <= 1000, RPCErrorType.ErrorDataError, "user %d buy item %d count over limit", userId, gid);
        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorDataError, "user %d war is null or not in fight stage", userId);
        WorldExpeditionUser wu = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        GlobalType gt = GlobalType.get(gid);
        switch (gt) {
        case itemMarchSpeepUp: {
            long troopId = Long.parseLong(request.extData);
            SpeedUpMarchItemProcessor.speedUpMarch(warId, troopId, gid, level);
        }
            break;
        case itemRecall: {
            long troopId = Long.parseLong(request.extData);
            ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
            if (troopInfo == null) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeWrite(troopInfo.getToNodeId());

            if (troopInfo.getStatus() == TroopStatus.stay) {
                Assertion.isFalse(toNode.isInBattle(), RPCErrorType.ErrorDataError, "troopInfo  [%d , %d] is in battle", troopInfo.getUserId(), troopInfo.getId());
                resp.recallMarchTroopAndCostItemOrMojo = false;
            } else {
                resp.recallMarchTroopAndCostItemOrMojo = true;
            }

            ExpeditionTroopService.instance.recallMarch(userId, troopId);
        }
            break;
        case itemMoveCityAdvance:
        case itemMoveCityRandom: {
            Long moveTo = null;
            CityMoveType moveType = CityMoveType.RandomMove;
            if (request.extData != null && request.extData2 != null) {
                moveTo = ExpeditionMapNode.toId(Integer.parseInt(request.extData), Integer.parseInt(request.extData2));
                moveType = CityMoveType.AdvanceMove;
                ExpeditionMoveCityFrequencyManager.checkFreq(warId, moveTo, request.userId);
            }
            WorldExpeditionMapManager.instance.moveTo(request.userId, moveType, moveTo);

            long nodeId = ExpeditionCityNodeService.instance.getCityNode(userId);
            resp.legendPosX = ExpeditionMapNode.idToX(nodeId);
            resp.legendPosY = ExpeditionMapNode.idToY(nodeId);
        }
            break;
        case itemEWFog:
            ExpeditionBuffService.instance.useBuff(userId, gid, level, count);
            break;
        case itemEWProtect:
            Assertion.isFalse(ExpeditionCityNodeService.instance.hasAggressTroop(userId), RPCErrorType.ErrorBattleTroopLimit, "user %d has battle troop, cannot open shield", userId);
            ExpeditionBuffService.instance.useBuff(userId, gid, level, count);
            break;
        case itemEWAttackScore:
            ExpeditionBuffService.instance.useEWItemBuff(userId, gid, level, count);
            break;
        case itemRallyRecall: {
            WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
            long troopId = Long.parseLong(request.extData);
            ExpeditionMarchingTroop marchingTroop = ExpeditionMarchingTroopManager.getInstance(warId).getTroopRead(troopId);
            Assertion.notNull(marchingTroop, RPCErrorType.ErrorDataError, "troop %d is not exists", troopId);

            ExpeditionWarTroop leaderTroop = ExpeditionTroopService.instance.getTroopInfo(troopId);
            Assertion.isTrue(leaderTroop.getMarchType() == MarchType.rally, "troop march type must be rally");
            Assertion.isTrue(leaderTroop.getStatus() == TroopStatus.marching, "troop status must be marching");
            Assertion.isTrue(leaderTroop.isRallyLeader() && leaderTroop.getUserId() == user.getId(), "user %d cann't withdraw troop %d", user.getId(), leaderTroop.getId());
            ExpeditionTroopService.instance.recallMarch(userId, troopId);
        }
            break;
        default:
            break;
        }
        resp.userId = userId;
        resp.innerReq = request;
        resp.uniqueId = UUID.randomUUID().toString();
        resp.legendItemBuffs = ExpeditionBuffService.instance.findBubbleBuffs(war.getId(), userId, wu.getAllianceId());
        resp.legendAttackBuffs = Lists.newArrayList();
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetNpcInfo.Response getNpcInfo(RequestContext context, RPCGetNpcInfo.Request request) {
        RPCGetNpcInfo.Response resp = new RPCGetNpcInfo.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.npcInfo = new ViewNpcInfo();
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetReinforceTroop.Response getReinforceTroop(RequestContext context, RPCGetReinforceTroop.Request request) {
        long userId = request.userId;
        long warId = request.expeditionWarId;
        long cityNodeId = ExpeditionCityNodeService.instance.getCityNode(userId);

        RPCGetReinforceTroop.Response resp = new RPCGetReinforceTroop.Response();
        for (ExpeditionWarTroop t : ExpeditionTroopService.instance.getDefendTroopList(cityNodeId, warId)) {
            resp.troops.add(ExpeditionViewService.instance.createTroopView(t));
        }
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetMarchTroopInfo.Response getMarchTroopInfo(RequestContext context, RPCGetMarchTroopInfo.Request request) {
        RPCGetMarchTroopInfo.Response resp = new RPCGetMarchTroopInfo.Response();
        ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(request.troopId);
        Map<Integer, Integer> soldiers = troopInfo.getSoldiers();
        if (troopInfo.isRallyLeader()) {
            for (ExpeditionWarTroop partnerTroop : ExpeditionRallyService.instance.getPartnerTroops(troopInfo)) {
                soldiers = GameUtility.add(soldiers, partnerTroop.getSoldiers());
            }
        }
        resp.soldiers = GameUtility.convertMapToIntList(soldiers);
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWSyncTroop.Response ewSyncTroop(RequestContext context, RPCEWSyncTroop.Request request) {
        if (request.troopIds != null) {
            for (long troopId : request.troopIds) {
                ExpeditionWarTroop troop = ExpeditionTroopService.instance.getTroopInfo(troopId);
                if (troop != null) {
                    if (troop.getUserId() != request.userId) {
                        continue;
                    }
                    ExpeditionCommonResponse.addUpdateView(request.userId, ExpeditionViewService.instance.createTroopView(troop));
                } else {
                    ExpeditionCommonResponse.addDeleteView(request.userId, ViewTroop.class, troopId);
                }
            }
        }
        RPCEWSyncTroop.Response resp = new RPCEWSyncTroop.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWUnSyncMapData.Response ewUnSyncMapData(RequestContext context, RPCEWUnSyncMapData.Request request) {
        WorldExpeditionMapManager.instance.clearUserViewPort(request.userId, request.expeditionWarId);

        RPCEWUnSyncMapData.Response resp = new RPCEWUnSyncMapData.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCDismissRally.Response dismissRally(RequestContext context, RPCDismissRally.Request request) {
        ExpeditionRallyService.instance.dismissRally(request.userId, request.troopId);
        RPCDismissRally.Response resp = new RPCDismissRally.Response();
        resp.innerReq = request;
        resp.userId = request.userId;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetSmallMapData.Response getSmallMapData(RequestContext context, RPCGetSmallMapData.Request request) {
        ExpeditionUserInfo user = ExpeditionService.instance.findExpeditionUser(request.userId);
        ExpeditionAlliInfo alli = ExpeditionService.instance.findExpeditionAlli(user.getAllianceId());
        long warId = request.expeditionWarId;

        List<Map> resultMap = ExpeditionCityNodeService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getList(
                "select c.user_id as uid, c.node_id as nid, u.alliance_id as aid, u.alliance_rank as ar, u.server_id as sv from " + ExpeditionWarNodeCity.EntryTableName + " c, "
                        + ExpeditionUserInfo.EntryTableName + " u where c.war_id=" + warId + " and c.user_id=u.id;", new Object[] {});
        List<Long> list = Lists.newArrayList();
        for (Map resultItem : resultMap) {
            long userId = ((Number) resultItem.get("uid")).longValue();
            long nodeId = ((Number) resultItem.get("nid")).longValue();
            long allianceId = ((Number) resultItem.get("aid")).longValue();
            int allianceRank = ((Number) resultItem.get("ar")).intValue();
            int serverId = ((Number) resultItem.get("sv")).intValue();
            list.add(userId);
            list.add(nodeId);
            list.add(allianceId);
            list.add((long) allianceRank);
            list.add((long) serverId);
        }

        List<Integer> friendNodes = Lists.newArrayList();
        List<Integer> otherNodes = Lists.newArrayList();
        long chiefNodeId = -1;
        if (user.hasAlliance()) {
            for (int idx = 0; idx < list.size(); idx += 5) {
                long nodeId = list.get(idx + 1);
                long allianceId = list.get(idx + 2);
                long allianceRank = list.get(idx + 3);
                if (user.getAllianceId() == allianceId && allianceRank == ConstantConfig.alliance_member_rank5) {
                    chiefNodeId = nodeId;
                }
            }
        }
        if (chiefNodeId < 0) {
            friendNodes.add(-1);
            friendNodes.add(-1);
        } else {
            friendNodes.add(ExpeditionMapNode.idToX(chiefNodeId));
            friendNodes.add(ExpeditionMapNode.idToY(chiefNodeId));
        }

        for (int idx = 0; idx < list.size(); idx += 5) {
            long userId = list.get(idx);
            long nodeId = list.get(idx + 1);
            long allianceId = list.get(idx + 2);
            int serverId = list.get(idx + 4).intValue();
            if (chiefNodeId - nodeId == 0 || user.getServerId() != serverId) {
                continue;
            }
            if (allianceId == user.getAllianceId()) {
                if (userId != user.getId()) {
                    friendNodes.add(ExpeditionMapNode.idToX(nodeId));
                    friendNodes.add(ExpeditionMapNode.idToY(nodeId));
                }
            } else {
                otherNodes.add(ExpeditionMapNode.idToX(nodeId));
                otherNodes.add(ExpeditionMapNode.idToY(nodeId));
            }
        }

        List<Integer> enemyNodes = Lists.newArrayList();
        for (int idx = 0; idx < list.size(); idx += 5) {
            long nodeId = list.get(idx + 1);
            int serverId = list.get(idx + 4).intValue();
            if (user.getServerId() == serverId) {
                continue;
            }
            enemyNodes.add(ExpeditionMapNode.idToX(nodeId));
            enemyNodes.add(ExpeditionMapNode.idToY(nodeId));
        }

        // 固定点
        List<Integer> fixNodes = Lists.newArrayList();
        Map<Integer, MapFixNodeConf> confs = ConfigManager.getInstance().getExpeditionWarMapFixNodeConfigs();
        for (MapFixNodeConf conf : confs.values()) {
            MapBuildingConf mapNodeConf = MapBuildingConfManager.getInstance().getMapBuildingConf(conf.getGid(), 0);
            for (MapFixNodeConfPos pos : conf.getPosConfs()) {
                long nodeId = ExpeditionMapNode.toId(pos.getX() - mapNodeConf.getWidth() / 2, pos.getY() - mapNodeConf.getHeight() / 2);
                fixNodes.add(conf.getGid());
                fixNodes.add(0);
                fixNodes.add(ExpeditionMapNode.idToX(nodeId));
                fixNodes.add(ExpeditionMapNode.idToY(nodeId));
            }
        }
        
        //能源点 
        List<Map> resourceMap = ExpeditionCityNodeService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getList(
                "select c.node_id as nid from " + ExpeditionWarNodeMine.EntryTableName + " c where c.war_id="
                          + warId + ";", new Object[] {});
        List<Integer> resourceNodes = Lists.newArrayList();
        for (Map resultItem : resourceMap) {
            long nodeId = ((Number) resultItem.get("nid")).longValue();
            resourceNodes.add(ExpeditionMapNode.idToX(nodeId));
            resourceNodes.add(ExpeditionMapNode.idToY(nodeId));
        }


        RPCGetSmallMapData.Response resp = new RPCGetSmallMapData.Response();
        resp.buildingData = fixNodes;
        resp.userData = friendNodes;
        resp.enemyData = enemyNodes;
        resp.otherData = otherNodes;
        resp.resourceData = resourceNodes;
        resp.userId = request.userId;
        resp.serverId = ConstantConfig.server_id;
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public void ewAddSoldiers(RequestContext context, RPCEWAddSoldiers.Request request) {
        ExpeditionWarArmy army = ExpeditionArmyService.instance.getUserArmy(request.userId);
        if (army == null || army.getWarId() != request.expeditionWarId)
            return;
        Map<Integer, Integer> map = GameUtility.convertIntListToMap(request.soldiers);
        army.addPuppets(map);
        army.addSoldiers(map);
        ExpeditionArmyService.instance.update(army);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSendBackReinforce.Response sendBackReinforce(RequestContext context, RPCSendBackReinforce.Request request) {
        long userId = request.userId;
        long troopId = request.troopId;

        ExpeditionTroopService.instance.sendBackMarch(userId, troopId, MarchTimeType.Calc);
        RPCSendBackReinforce.Response msg = new RPCSendBackReinforce.Response();
        msg.reinforce = ExpeditionCityNodeService.instance.getReinforceTroops(userId);
        return msg;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWDoBet.Response ewDoBet(RequestContext context, RPCEWDoBet.Request request) {
        long userId = request.userId;
        long warId = request.warId;
        Assertion.isTrue(GlobalConf.instance.getExpeditionWarBetMojos().contains(request.betMojo), RPCErrorType.ErrorDataError, "user %d war %d bet mojo error", userId, warId);
        Assertion.isTrue(request.cityLevel >= GlobalConf.instance.getExpeditionWarBetLevel(), RPCErrorType.ErrorDataError, "user %d war %d bet city level error", userId, warId);

        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war %d is null", userId, warId);
        Assertion.isTrue(war.inBetStage(), RPCErrorType.ErrorDataError, "user %d war %d not in bet stage", userId, warId);

        List<ExpeditionWarBet> bets = ExpeditionBetService.instance.findBets(userId, war.getId());
        Assertion.isTrue(bets.isEmpty(), RPCErrorType.ErrorEWBetWarLimit, "user %d war %d bet multi times", userId, warId);

        List<ExpeditionWar> wars = ExpeditionService.instance.findExpeditionWarList(war.getActivityId(), war.getSeasonIdx(), war.getWarType());
        List<Long> warIds = Lists.newArrayList();
        for (ExpeditionWar temp : wars) {
            warIds.add(temp.getId());
        }
        Collections.sort(warIds, new Comparator<Long>() {
            @Override
            public int compare(Long o1, Long o2) {
                return Long.compare(o1, o2);
            }
        });
        int orderId = warIds.indexOf(war.getId()) + 1;

        ExpeditionWarBet bet = new ExpeditionWarBet();
        bet.setUserId(userId);
        bet.setWarId(warId);
        bet.setServerId(request.fromServerId);
        bet.setActivityId(war.getActivityId());
        bet.setSeasonIdx(war.getSeasonIdx());
        bet.setLoopIdx(war.getLoopIdx());
        bet.setWarType(war.getWarType());
        bet.setBetServer(request.betServer);
        bet.setBetMojo(request.betMojo);
        bet.setOrderId(orderId);
        ExpeditionBetService.instance.createBet(bet);

        ExpeditionServerInfo info = ExpeditionService.instance.findServerInfo(request.betServer);
        String betStr = info == null ? "#" + request.betServer : info.getKingdomStr();

        RPCEWDoBet.Response resp = new RPCEWDoBet.Response();
        resp.innerReq = request;
        resp.seasonIdx = war.getSeasonIdx();
        resp.loopIdx = war.getLoopIdx();
        resp.betStr = betStr;
        resp.orderId = bet.getOrderId();
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWUpdateStar.Response ewUpdateStar(RequestContext context, RPCEWUpdateStar.Request request) {
        long userId = request.userId;
        Assertion.isTrue(request.currentKing, RPCErrorType.ErrorDataError, "user %d not the king", userId);
        Assertion.isTrue(request.fromServerId > 0, RPCErrorType.ErrorDataError, "");
        ExpeditionStar star = ExpeditionService.instance.findExpeditionStar(request.starId);
        Assertion.isTrue(Strings.isNullOrEmpty(star.getVertifyName()), RPCErrorType.ErrorSetStarNameLimit, "user %d vertify name exists", userId);
        star.setVertifyName(request.starName);
        star.setVertifyUser(userId);
        ExpeditionService.instance.updateStar(star);
        RPCEWUpdateStar.Response resp = new RPCEWUpdateStar.Response();
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWQueryNode.Response ewQueryNode(RequestContext context, RPCEWQueryNode.Request request) {
        long warId = request.expeditionWarId;
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(request.userId);
        WorldExpeditionWar war = ExpeditionService.instance.getCurrentWar(user.getId());

        List<ViewEWNodeInfo> baseNodes = Lists.newArrayList();
        List<ViewEWNodeInfo> buffTowerNodes = Lists.newArrayList();
        List<ViewEWNodeInfo> watchTowerNodes = Lists.newArrayList();
        List<ViewEWNodeInfo> mineNodes = Lists.newArrayList();

        List<Long> nodeIds = Lists.newArrayList();
        List<WorldExpeditionMapRegion> regions = WorldExpeditionMapRegionManager.getInstance(warId).getAllRegions();
        for (WorldExpeditionMapRegion region : regions) {
            nodeIds.addAll(region.getBaseNodeIds());
            nodeIds.addAll(region.getMineNodeIds());
        }
        for (long nodeId : nodeIds) {
            ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
            if (node == null || war == null) {
                continue;
            }
            ViewEWNodeInfo view = new ViewEWNodeInfo();
            view.gid = node.getGid();
            ViewEWBuff buff = node.getNodeBuffs(war.getWarStatus());
            if (buff != null) {
                view.buffGid = buff.gid;
            }
            view.x = node.x();
            view.y = node.y();
            if (node.hasDefencing()) {
                WorldExpeditionUser defUser = WorldExpeditionUserManager.getInstance().getUserRead(node.getFirstDefenceUser());
                if (defUser.hasAlliance()) {
                    WorldExpeditionAlliance defAlli = WorldExpeditionAllianceManager.getInstance().getAllianceRead(defUser.getAllianceId());
                    if (defAlli != null) {
                        view.occupyAlliName = defAlli.getShortName();
                        view.allianceId = defAlli.getId();
                    }
                }
                view.occupySvr = defUser.getServerId();
                view.occupyUserName = defUser.getName();
                if (defUser.getServerId() == request.fromServerId) {
                    view.selfOccupy = 1;
                }
            }
            if (node.isExpeditionBaseTower()) {
                baseNodes.add(view);
            } else if (node.isExpeditionBuffTower()) {
                buffTowerNodes.add(view);
            } else if (node.isExpeditionWatchTower()) {
                watchTowerNodes.add(view);
            } else if (node.isExpeditionMine()) {
                mineNodes.add(view);
            }
        }

        RPCEWQueryNode.Response resp = new RPCEWQueryNode.Response();
        resp.userId = request.userId;
        resp.innerReq = request;
        resp.baseNodes = baseNodes;
        resp.buffTowerNodes = buffTowerNodes;
        resp.watchTowerNodes = watchTowerNodes;
        resp.mineNodes = mineNodes;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCheckServerStatus.Response checkServerStatus(RequestContext content, RPCCheckServerStatus.Request request) {
        RPCCheckServerStatus.Response response = new RPCCheckServerStatus.Response();
        response.statusOK = true;
        response.gameServerId = ConstantConfig.server_id;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public void ewSyncCitySkin(RequestContext context, RPCEWSyncCitySkin.Request request) {
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(request.userId);
        if (city != null) {
            city.setCityEffect(request.cityEffect);
            city.setCityDecorationEffect(request.cityDecorationEffect);
            city.setMarchEffect(request.marchEffect);
            ExpeditionCityNodeService.instance.updateCityOnly(city);
            ExpeditionMapNodeManager.getInstance(city.getWarId()).syncCityNodeView(city.getUserId());
        }
    }

    @RPCMethodAnnotation(auth = false)
    public RPCEWUsePrepareSkill.Response ewPrepareUseSkill(RequestContext context, RPCEWUsePrepareSkill.Request request) {
        ExpeditionService.instance.updateExpeditionPrepareAllianceBuff(request);
        RPCEWUsePrepareSkill.Response response = new RPCEWUsePrepareSkill.Response();
        response.innerReq = request;
        return response;
    }

}

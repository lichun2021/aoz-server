package com.camelgames.alliancebattleserver.rpc.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.configs.AllianceWarConstantConfig;
import com.camelgames.alliancebattleserver.rpc.RPCAnnotation;
import com.camelgames.alliancebattleserver.rpc.RPCMethodAnnotation;
import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.schedule.ScheduleEventManager;
import com.camelgames.alliancebattleserver.schedule.TestRandomOptEvent;
import com.camelgames.alliancebattleserver.service.AllianceTroopService;
import com.camelgames.alliancebattleserver.service.AllianceWarBattleService;
import com.camelgames.alliancebattleserver.service.AllianceWarDeclareService;
import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.alliancebattleserver.service.BattleUserService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.world.WorldAllianceWar;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCBackHomeAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCEnterAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGetKillEnemyRankBoard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCJoinAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCMoveAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSendAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpeedUpAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroopRecord;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdateDataReplayRecord;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class TestHandler {

    @RPCMethodAnnotation
    public RPCTestAny.Response testAny(RequestContext context, RPCTestAny.Request request) {
        String methodName = request.v1;
        if (methodName.equalsIgnoreCase("clearwar")) {
            // long warId = request.v4;
            // ScheduleEventManager.instance.submit(new
            // AllianceWarTimeoutEvent(warId, Time.nowLong()));
            ViewAlliBattleUpdateDataReplayRecord record = new ViewAlliBattleUpdateDataReplayRecord();
            record.troop = new ViewAlliBattleTroopRecord();
            record.troop.user = 1;
            System.out.println(record.toString());
            System.out.println(record.troop.toString());

        } else if (methodName.equalsIgnoreCase("removetroop")) {
            long userId = context.getUserId();
            CrossUserArmy army = BattleUserService.instance.getUserArmy(userId);
            TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(userId);

            AllianceTroopService.instance.loseTroop(troop, troop.getToNodeId());

            AllianceTroopService.instance.deleteOldTroop(troop);
            BattleUserService.instance.deleteArmy(army);
        } else if (methodName.equalsIgnoreCase("refresh")) {
            CrossUser user = BattleUserService.instance.getUser(request.v4);
            long requestTime = request.v5;
            AllianceWarDeclareService.instance.refresh(user, requestTime);

        } else if (methodName.equalsIgnoreCase("allibattleopt")) {
            long warId = request.v4;
            WorldAllianceWar war = WorldAllianceWarManager.instance.getWarRead(warId);
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
            AlliBattle alliBattle = AllianceWarService.instance.getDeclare(warId);
            String sql = "select * from " + CrossUser.EntryTableName + " where (server_id = ? and alliance_id = ?) or (server_id = ? and alliance_id = ?)";
            List<CrossUser> allCrossUser = dbTool.queryList(sql, CrossUser.class, new Object[] { alliBattle.getAttackServerId(), war.getAttackAllianceId(), alliBattle.getDefendServerId(),
                    war.getDefenceAllianceId() });
            Map<Long, Integer> allianceUserCount = new HashMap<Long, Integer>();
            int count = request.v5.intValue();
            int targeNodeIndex = 0;
            String method = request.v3;
            if (request.v6 != null) {
                targeNodeIndex = request.v6.intValue();
            }
            long targetAlliance = 0;
            if (request.v2 != null) {
                targetAlliance = MathUtils.parseLong(request.v2);
            }
            TestRandomOptEvent.initAlliBattleData();

            allianceUserCount.put(war.getAttackAllianceId(), 0);
            allianceUserCount.put(war.getDefenceAllianceId(), 0);

            int delaySpan = 2;
            if (request.v7 != null) {
                delaySpan = request.v7.intValue();
            }

            Map<Long, Integer> allianceSpanMap = new HashMap<Long, Integer>();
            allianceSpanMap.put(war.getAttackAllianceId(), 1);
            allianceSpanMap.put(war.getDefenceAllianceId(), 1);

            for (CrossUser user : allCrossUser) {
                if (targetAlliance == 0 || user.getAllianceId() == targetAlliance) {
                    if (allianceUserCount.get(user.getAllianceId()) >= count) {
                        continue;
                    }

                    if (ScheduleEventManager.instance.hasFuture(TestRandomOptEvent.getIdStr(user.getId()))) {
                        continue;
                    }

                    TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(user.getId());
                    if (troop != null && troop.getStatus() == TroopStatus.marching) {
                        continue;
                    }

                    int delaySecond = allianceSpanMap.get(user.getAllianceId());
                    TestRandomOptEvent event = new TestRandomOptEvent(user.getId(), war.getId(), targeNodeIndex, method, user.getAllianceId(), Time.Second * delaySecond);
                    // event.setRunOne(true);
                    ScheduleEventManager.instance.submit(event);
                    allianceUserCount.put(user.getAllianceId(), allianceUserCount.get(user.getAllianceId()) + 1);
                    allianceSpanMap.put(user.getAllianceId(), delaySecond + delaySpan);
                    if (allianceUserCount.get(war.getAttackAllianceId()) >= count && allianceUserCount.get(war.getDefenceAllianceId()) >= count) {
                        break;
                    }
                }
            }
        } else if (methodName.equalsIgnoreCase("alligroupfight")) {
            TestRandomOptEvent.initAlliBattleData();
            long warId = request.v4;
            WorldAllianceWar war = WorldAllianceWarManager.instance.getWarRead(warId);
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
            String sql = "select * from " + CrossUser.EntryTableName + " where alliance_id = ? or alliance_id = ?";
            List<CrossUser> allCrossUser = dbTool.queryList(sql, CrossUser.class, new Object[] { war.getAttackAllianceId(), war.getDefenceAllianceId() });
            List<Integer> targeNodeIndex = null;
            if (StringUtils.isNotBlank(request.v3)) {
                targeNodeIndex = GameUtility.convertStringToList(request.v3, Integer.class);
            }
            groupFight(allCrossUser, targeNodeIndex, war);

        } else if (methodName.equalsIgnoreCase("testfight")) {
            try {
                int count = MathUtils.parseInt(request.v3);
                LoggerService.debug("hehe");
                for (int i = 0; i < count; i++) {
                    // runThread(request);
                    long time = Time.nowLong();
                    RPCBattleFight.Response response = AllianceWarBattleService.instance.testFight(request.v2);
                    long attackerPower = 0;
                    long defencerPower = 0;
                    int attackerCount = 0;
                    int defencerCount = 0;
                    for (BattleTroopData troopData : response.finalBattleData.joinedTroopDataList) {
                        Map<Integer, Integer> soldierCountMap = new HashMap<Integer, Integer>();
                        for (BattleTroopWarriorData wd : troopData.warriors) {
                            for (Integer soldierGid : wd.soldiers.keySet()) {
                                if (!soldierCountMap.containsKey(soldierGid)) {
                                    soldierCountMap.put(soldierGid, wd.soldiers.get(soldierGid).intValue());
                                } else {
                                    soldierCountMap.put(soldierGid, wd.soldiers.get(soldierGid).intValue() + soldierCountMap.get(soldierGid));
                                }
                            }
                        }
                        int power = WarriorConfManager.getInstance().getWarriorPower(soldierCountMap);
                        if (troopData.isAttack) {
                            attackerCount++;
                            attackerPower += power;
                        } else {
                            defencerCount++;
                            defencerPower += power;
                        }
                    }
                    boolean quickly = attackerPower > defencerPower * ConstantConfig.quick_fight_power_rate || defencerPower > attackerPower * ConstantConfig.quick_fight_power_rate;
                    LoggerService.debug("quickly:{},attackPower:{},defencePower:{},attackerCount:{},defencerCount:{}", quickly, attackerPower, defencerPower, attackerCount, defencerCount);
                    LoggerService.debug("testfight use time :{}", Time.nowLong() - time);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        } else if (methodName.equalsIgnoreCase("get_kill_board")) {
            long userId = request.v4;
            long warId = request.v5;
            CrossUser user = BattleUserService.instance.getUser(userId);
            long startTime = Time.nowLong();
            RPCGetKillEnemyRankBoard.Response response = AllianceBattleHandler.createKillEnemyRankBoard(user, warId);
            LoggerService.debug("test getKillBoard war:{},size:{},time:{}", warId, response.ranks.size(), Time.nowLong() - startTime);
        } else if (methodName.equalsIgnoreCase("test_random_server")) {
            Map<Integer, Integer> map = new HashMap<Integer, Integer>();
            for (int i = 0; i < 1000; i++) {
                int serverId = AllianceWarDeclareService.instance.randomBattleServerId();
                Integer oldCount = map.get(serverId);
                if (oldCount == null) {
                    oldCount = 0;
                }
                map.put(serverId, oldCount + 1);
            }
            System.out.println(JsonUtils.toString(map));
            map.clear();
        } else if (methodName.equalsIgnoreCase("test_join_allibattle")) {
            CrossUser user = getCrossUser(request);
            RPCJoinAlliBattle.Request joinRequest = new RPCJoinAlliBattle.Request();
            joinRequest.toServerId = AllianceWarConstantConfig.alli_battle_server_id;
            joinRequest.cityLevel = 20;
            joinRequest.fromServerId = user.getServerId();
            joinRequest.soldiers = Lists.newArrayList(new Integer[] { 33620001, 100000, 33620020, 100000, 33620017, 100000, 33620012, 100000 });
            joinRequest.techs = new ArrayList<Integer>();
            joinRequest.userId = user.getId();
            context.setCurrentUser(user.getId());
            new AllianceBattleHandler().joinWar(context, joinRequest);
        } else if (methodName.equalsIgnoreCase("moveAlliBattle")) {
            CrossUser user = getCrossUser(request);
            RPCMoveAlliBattle.Request moveAlliBattleRequest = new RPCMoveAlliBattle.Request();
            moveAlliBattleRequest.toConfNodeIndex = request.v4.intValue();
            long warId = AllianceWarService.instance.getAllianceCurrentWarId(user.getAllianceId());
            context.setCurrentWarId(warId);
            context.setCurrentUser(user.getId());
            new AllianceBattleHandler().moveAlliBattle(context, moveAlliBattleRequest);
        } else if (methodName.equalsIgnoreCase("goHome")) {
            CrossUser user = getCrossUser(request);
            RPCBackHomeAlliBattle.Request backHomeRequest = new RPCBackHomeAlliBattle.Request();
            long warId = AllianceWarService.instance.getAllianceCurrentWarId(user.getAllianceId());
            context.setCurrentWarId(warId);
            context.setCurrentUser(user.getId());
            new AllianceBattleHandler().backhome(context, backHomeRequest);
        } else if (methodName.equalsIgnoreCase("enterAlliBattle")) {
            CrossUser user = getCrossUser(request);
            RPCEnterAlliBattle.Request enterRequest = new RPCEnterAlliBattle.Request();
            long warId = AllianceWarService.instance.getAllianceCurrentWarId(user.getAllianceId());
            context.setCurrentWarId(warId);
            context.setCurrentUser(user.getId());
            new AllianceBattleHandler().enterAlliBattle(context, enterRequest);
        } else if (methodName.equalsIgnoreCase("sendAlliBattle")) {
            CrossUser user = getCrossUser(request);
            RPCSendAlliBattle.Request sendRequest = new RPCSendAlliBattle.Request();
            sendRequest.soldiers = Lists.newArrayList(new Integer[] { 33620001, 5000, 33620020, 5000, 33620017, 5000, 33620012, 5000 });
            sendRequest.troopSoliderLimit = 1000000;
            long warId = AllianceWarService.instance.getAllianceCurrentWarId(user.getAllianceId());
            context.setCurrentWarId(warId);
            context.setCurrentUser(user.getId());
            new AllianceBattleHandler().sendAlliBattle(context, sendRequest);
        } else if (methodName.equalsIgnoreCase("speedUp")) {
            CrossUser user = getCrossUser(request);
            RPCSpeedUpAlliBattle.Request speedUpRequest = new RPCSpeedUpAlliBattle.Request();
            speedUpRequest.gid = GlobalType.itemMarchSpeepUp.id();
            speedUpRequest.level = 0;
            speedUpRequest.count = 1;
            long warId = AllianceWarService.instance.getAllianceCurrentWarId(user.getAllianceId());
            context.setCurrentWarId(warId);
            context.setCurrentUser(user.getId());
            new AllianceBattleHandler().speedUpAlliBattle(context, speedUpRequest);
        }

        return new RPCTestAny.Response();

    }

    private CrossUser getCrossUser(RPCTestAny.Request request) {
        String name = request.v3;
        String sql = "select * from " + CrossUser.EntryTableName + " where name=?";
        List<CrossUser> users = BattleUserService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getList(sql, new Object[] { name }, CrossUser.class);
        CrossUser user = users.get(0);
        return user;
    }

    private void groupFight(List<CrossUser> allCrossUser, List<Integer> paramsNodes, WorldAllianceWar war) {
        List<Integer> targetNodeList = Lists.newArrayList(9, 10, 12, 13);
        if (paramsNodes != null && paramsNodes.size() > 0) {
            targetNodeList = paramsNodes;

        }

        Map<Integer, List<CrossUser>> targetUserMap = new HashMap<Integer, List<CrossUser>>();
        Map<Long, List<CrossUser>> allianceUserMap = new HashMap<Long, List<CrossUser>>();
        for (CrossUser user : allCrossUser) {
            long allianceId = user.getAllianceId();
            List<CrossUser> userList = allianceUserMap.get(allianceId);
            if (userList == null) {
                userList = new ArrayList<CrossUser>();
                allianceUserMap.put(allianceId, userList);
            }

            userList.add(user);
        }

        for (Long allianceId : allianceUserMap.keySet()) {
            List<CrossUser> allianceUsers = allianceUserMap.get(allianceId);
            for (int i = 0; i < allianceUsers.size(); i++) {
                int nodeIndex = i % targetNodeList.size();
                int node = targetNodeList.get(nodeIndex);
                List<CrossUser> targetUsers = targetUserMap.get(node);
                if (targetUsers == null) {
                    targetUsers = new ArrayList<CrossUser>();
                    targetUserMap.put(node, targetUsers);
                }
                targetUsers.add(allianceUsers.get(i));
            }
        }

        for (Integer targeNodeIndex : targetNodeList) {
            List<CrossUser> targetUsers = targetUserMap.get(targeNodeIndex);
            for (CrossUser user : targetUsers) {

                if (ScheduleEventManager.instance.hasFuture(TestRandomOptEvent.getIdStr(user.getId()))) {
                    continue;
                }

                TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(user.getId());
                if (troop != null && troop.getStatus() == TroopStatus.marching) {
                    continue;
                }

                TestRandomOptEvent event = new TestRandomOptEvent(user.getId(), war.getId(), targeNodeIndex, null, user.getAllianceId(), 0);
                event.setRunOne(true);
                ScheduleEventManager.instance.submit(event);
            }
        }

    }

    private void runThread(final RPCTestAny.Request request) {
        new Thread(new Runnable() {

            @Override
            public void run() {
                BattleService battle = new BattleService();
                long time = Time.nowLong();
                battle.testFight(request.v2);
                LoggerService.debug("testfight use time :{}", Time.nowLong() - time);

            }
        }).start();
    }
}

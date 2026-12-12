package com.camelgames.alliancebattleserver.schedule;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.msgpack.unpacker.Unpacker;
import org.msgpack.util.json.JSON;

import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.configs.AllianceWarConfManager;
import com.camelgames.alliancebattleserver.configs.AllianceWarConstantConfig;
import com.camelgames.alliancebattleserver.rpc.impl.AllianceBattleHandler;
import com.camelgames.alliancebattleserver.service.AllianceTroopService;
import com.camelgames.alliancebattleserver.service.BattleUserService;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNodeManager;
import com.camelgames.alliancebattleserver.world.WorldAllianceWar;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.configs.AllianceWarConnectionConf;
import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCBackHomeAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCJoinAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCMoveAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSendAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpeedUpAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUnWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWithdrawAlliBattle;
import com.camelgames.doomsdayserver.raid.npcmove.AllPaths;
import com.camelgames.doomsdayserver.raid.npcmove.Graph;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.FileUtils;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class TestRandomOptEvent extends ScheduleEventWithContext {
    private long userId;
    private long warId;
    private int targetNode;
    private String method;
    private long targetAlliance;
    List<Integer> paths = new ArrayList<Integer>();
    private int waitStayTime = 1;
    private long eventDelay;

    static final AllianceBattleHandler alliBattleHandler = new AllianceBattleHandler();

    static Map<Long, RPCJoinAlliBattle.Request> joinAlliBattleMap = new HashMap<Long, RPCJoinAlliBattle.Request>();
    static Map<Long, RPCSendAlliBattle.Request> sendAlliBattleMap = new HashMap<Long, RPCSendAlliBattle.Request>();
    static boolean hasInitjoinAlliBattle;

    public static synchronized void initAlliBattleData() {
        if (hasInitjoinAlliBattle) {
            return;
        }
        try {
            String joinBattleFile = "conf/test_data/join_alli_battle.txt";
            String sendAlliBattleFile = "conf/test_data/send_alli_battle.txt";

            String[] joinArr = FileUtils.readAllLines(joinBattleFile);
            for (String str : joinArr) {
                JSON messagePackJson = new JSON();
                InputStream is = new ByteArrayInputStream(str.trim().getBytes());
                Unpacker unpacker = messagePackJson.createUnpacker(is);
                RPCJoinAlliBattle.Request request = unpacker.read(RPCJoinAlliBattle.Request.class);
                request.fromServerId = 2;
                joinAlliBattleMap.put(request.userId, request);
            }

            String[] enterAlliArr = FileUtils.readAllLines(sendAlliBattleFile);
            for (String str : enterAlliArr) {
                JSON messageJson = new JSON();
                InputStream is = new ByteArrayInputStream(str.trim().getBytes());
                Unpacker unpacker = messageJson.createUnpacker(is);
                RPCSendAlliBattle.Request request = unpacker.read(RPCSendAlliBattle.Request.class);
                request.fromServerId = 2;
                sendAlliBattleMap.put(request.userId, request);
            }

            hasInitjoinAlliBattle = true;

        } catch (Exception e) {
            e.printStackTrace();

        }

    }

    private boolean runOne = false;

    public TestRandomOptEvent(long userId, long warId, int targetNodeId, String method, long targetAlli, long delay) {
        this(userId, warId, targetNodeId, method, targetAlli, delay, null);

    }

    public void setRunOne(boolean runOne) {
        this.runOne = runOne;
    }

    public TestRandomOptEvent(long userId, long warId, int targetNodeConfIndex, String method, long targetAlli, long delay, List<Integer> paths) {
        super(delay < Time.Second * 2 ? Time.Second * 2 : delay);
        this.userId = userId;
        this.warId = warId;
        this.method = method;
        this.targetAlliance = targetAlli;
        this.paths = paths;
        this.eventDelay = Time.Second * 2;

        WorldAllianceWar war = WorldAllianceWarManager.instance.getAllianceCurrentWar(targetAlli);
        AllianceWarMapConf map = AllianceWarConfManager.instance.getMapConfByIndex(war.getMapIndex());
        this.targetNode = getTargetNode(map, targetNodeConfIndex, war.getAttackAllianceId() == targetAlli);

        if (this.paths == null) {
            int currentNodeIndex = 0;
            CrossUserArmy userArmy = BattleUserService.instance.getUserArmy(userId);
            if (userArmy != null && userArmy.getCurrentJoinWarId() == warId) {
                TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(userId);
                currentNodeIndex = AllianceWarMapNode.toNodeIndex(troop.getCurrentHomeNode());
                initPaths(map, currentNodeIndex);
            }
        }
    }

    private int getTargetNode(AllianceWarMapConf map, int targetNodeConfIndex, boolean isAttack) {
        if (targetNodeConfIndex > 0) {
            return targetNodeConfIndex;
        } else {
            if (isAttack) {
                return map.getRightHeader().id - 1;
            } else {
                return map.getLeftHeader().id + 1;
            }
        }
    }

    public void initPaths(AllianceWarMapConf mapConf, int currentNodeIndex) {
        Map<Integer, List<Integer>> pathsMap = new HashMap<Integer, List<Integer>>();
        Graph g = new Graph(mapConf.getNodes().size());
        // 将node规范化从0开始
        for (AllianceWarConnectionConf connectConf : mapConf.getAllianceWarConnections()) {
            g.addEdge(connectConf.getRightId() - 1, connectConf.getLeftId() - 1);
        }

        for (AllianceWarNodeConf nodeConf : mapConf.nodeConfList) {
            // 节点从id 转变为从0开始的序数
            AllPaths allPaths = new AllPaths(g, nodeConf.id - 1, targetNode - 1);
            List<List<Integer>> paths = allPaths.getValue();
            List<List<Integer>> newPahts = new ArrayList<List<Integer>>();
            for (List<Integer> p1 : paths) {
                List<Integer> nodeList = new ArrayList<Integer>();
                for (Integer p : p1) {
                    nodeList.add(p + 1);
                }
                newPahts.add(nodeList);
            }

            Collections.sort(newPahts, new Comparator<List<Integer>>() {

                @Override
                public int compare(List<Integer> o1, List<Integer> o2) {
                    return o1.size() - o2.size();
                }

            });

            // pathsMap.put(nodeConf.id, newPahts.get(MathUtils.randomInt(newPahts.size())));

            pathsMap.put(nodeConf.id, newPahts.get(MathUtils.randomInt(0)));
        }

        this.paths = pathsMap.get(currentNodeIndex);
        LoggerService.debug("parse map {} fromNode:{},toNode:{},paths:{},userId:{}", mapConf.rootId, currentNodeIndex, targetNode, JsonUtils.toString(this.paths), this.userId);
    }

    @Override
    public void exec() {
        boolean breakExec = false;
        try {
            LoggerService.debug("random test userId:{}", userId);
            CrossUserArmy userArmy = BattleUserService.instance.getUserArmy(userId);
            prepareContext();
            CrossUser user = BattleUserService.instance.getUser(userId);
            WorldAllianceWar currentWar = WorldAllianceWarManager.instance.getWarRead(warId);
            if (currentWar == null) {
                breakExec = true;
            }
            if (breakExec) {
                return;
            }

            if (userArmy != null && userArmy.getCurrentJoinWarId() == warId) {
                TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(userId);
                if (AllianceWarMapNode.toNodeIndex(troop.getCurrentHomeNode()) == targetNode) {
                    breakExec = true;
                }

                if (breakExec) {
                    return;
                }

                if (troop.isValid()) {
                    randomOpt();
                } else {
                    sendAlliBattle(user);
                }

            } else {
                joinWar();
                breakExec = true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (!breakExec && !runOne) {
                this.setStartTime(Time.nowLong() + this.eventDelay);
                ScheduleEventManager.instance.submit(this);
            }
        }
    }

    private void prepareContext() {
        context.setCurrentUser(userId);
    }

    public int getNextNode(int currentNode) {
        if (currentNode == targetNode) {
            return -1;
        }

        if (targetNode == 0) {
            return -1;
        } else {
            int index = paths.indexOf(currentNode);
            if (index == -1 || index + 1 == paths.size()) {
                return -1;
            }
            return paths.get(index + 1);
        }

    }

    private void randomOpt() {
        WorldAllianceWar war = WorldAllianceWarManager.instance.getWarRead(warId);
        if (StringUtils.isBlank(method)) {
            // 当前用户如果在主城,随机找一个相邻的点行军
            TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(userId);
            if (troop.getTroopStatus() != TroopStatus.stay && troop.getTroopStatus() != TroopStatus.marching) {
                return;
            }

            CrossUser user = BattleUserService.instance.getUser(userId);
            if (troop.getTroopStatus() == TroopStatus.stay) {
                if (waitStayTime < 1) {
                    waitStayTime++;
                    return;
                }
                long homeNode = troop.getCurrentHomeNode();
                int randomNode = getNextNode(AllianceWarMapNode.toNodeIndex(homeNode));
                if (randomNode <= 0) {
                    return;
                }

                RPCMoveAlliBattle.Request moveRequest = new RPCMoveAlliBattle.Request();
                fillAlliRequestAttribute(moveRequest, user, war);
                moveRequest.toConfNodeIndex = randomNode;
                alliBattleHandler.moveAlliBattle(context, moveRequest);
                waitStayTime = 0;
            } else if (troop.getTroopStatus() == TroopStatus.marching) {
                // 执行加速操作
                RPCSpeedUpAlliBattle.Request request = new RPCSpeedUpAlliBattle.Request();
                fillAlliRequestAttribute(request, user, war);
                request.gid = 67239999;
                request.count = MathUtils.randomInt(5);
                request.level = 1;

                AllianceWarMapNode node = AllianceWarMapNodeManager.instance.getWriteNode(troop.getToNodeId());
                if (node.hasTroopUser(troop.getUserId())) {
                    alliBattleHandler.speedUpAlliBattle(context, request);
                }
            }

        } else {
            if (method.equalsIgnoreCase("gohome")) {
                CrossUser user = BattleUserService.instance.getUser(userId);
                TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(user.getId());
                long homeNodeId = AllianceTroopService.instance.getHeadQuarterNode(user.getId());
                if (troop.getCurrentHomeNode() == homeNodeId) {
                    return;
                }

                RPCBackHomeAlliBattle.Request sendAlli = new RPCBackHomeAlliBattle.Request();
                sendAlli.toServerId = AllianceWarConstantConfig.alli_battle_server_id;
                sendAlli.fromServerId = user.getServerId();
                fillAlliRequestAttribute(sendAlli, user, war);
                new AllianceBattleHandler().backhome(context, sendAlli);
                sendAlliBattle(user);
            } else if (method.equalsIgnoreCase("watchBattle")) {
                CrossUser user = BattleUserService.instance.getUser(userId);
                RPCWatchAlliBattle.Request watchRequest = new RPCWatchAlliBattle.Request();
                watchRequest.confNodeIndex = targetNode;
                watchRequest.toServerId = AllianceWarConstantConfig.alli_battle_server_id;
                watchRequest.fromServerId = user.getServerId();
                fillAlliRequestAttribute(watchRequest, user, war);
                new AllianceBattleHandler().watchAlliBattle(context, watchRequest);
            } else if (method.equalsIgnoreCase("unwatchBattle")) {
                CrossUser user = BattleUserService.instance.getUser(userId);
                RPCUnWatchAlliBattle.Request unWatchRequest = new RPCUnWatchAlliBattle.Request();
                unWatchRequest.confNodeIndex = targetNode;
                unWatchRequest.toServerId = AllianceWarConstantConfig.alli_battle_server_id;
                unWatchRequest.fromServerId = user.getServerId();
                fillAlliRequestAttribute(unWatchRequest, user, war);
                new AllianceBattleHandler().unWatchAlliBattle(context, unWatchRequest);
            } else if (method.equalsIgnoreCase("retreat")) {
                CrossUser user = BattleUserService.instance.getUser(userId);
                RPCWithdrawAlliBattle.Request request = new RPCWithdrawAlliBattle.Request();
                request.useMojo = true;
                TroopInfo userTroop = AllianceTroopService.instance.getTroopInfoByUserId(user.getId());
                AllianceWarMapNode node = AllianceWarMapNodeManager.instance.getReadNode(userTroop.getToNodeId());
                request.battleId = node.getBattleId();
                new AllianceBattleHandler().withdraw(context, request);
            }
        }

    }

    private void fillAlliRequestAttribute(AlliBattleRequestMessage request, CrossUser user, WorldAllianceWar war) {
        request.toServerId = AllianceWarConstantConfig.alli_battle_server_id;
        request.fromServerId = user.getServerId();
        request.userId = user.getId();
    }

    private void joinWar() {
        context.setCurrentUser(userId);
        CrossUser user = context.getUser();
        RPCJoinAlliBattle.Request request = joinAlliBattleMap.get(userId);
        if (request == null) {
            request = new RPCJoinAlliBattle.Request();
            request.toServerId = AllianceWarConstantConfig.alli_battle_server_id;
            request.cityLevel = 20;
            request.fromServerId = user.getServerId();
            request.soldiers = Lists.newArrayList(new Integer[] { 33620001, 100000, 33620020, 100000, 33620017, 100000, 33620012, 100000 });
            request.techs = new ArrayList<Integer>();
            request.userId = user.getId();
        }
        new AllianceBattleHandler().joinWar(context, request);
        sendAlliBattle(user);
    }

    protected void sendAlliBattle(CrossUser user) {
        CrossUserArmy army = BattleUserService.instance.getUserArmy(user.getId());
        army.setTreatmentSoldier(army.getWoundedSoldier());
        army.setWoundedSoldier(new HashMap<Integer, Integer>());
        BattleUserService.instance.updateUserArmy(army);

        BattleUserService.instance.finishTreatment(this.userId);
        RPCSendAlliBattle.Request sendAlli = sendAlliBattleMap.get(this.userId);
        if (sendAlli == null) {
            sendAlli = new RPCSendAlliBattle.Request();
            sendAlli.toServerId = AllianceWarConstantConfig.alli_battle_server_id;
            sendAlli.fromServerId = user.getServerId();
            sendAlli.soldiers = getRandomSoldiers(userId);
            sendAlli.troopSoliderLimit = 10000000;
        }
        new AllianceBattleHandler().sendAlliBattle(context, sendAlli);
        WorldAllianceWar war = WorldAllianceWarManager.instance.getAllianceCurrentWar(user.getAllianceId());
        AllianceWarMapConf map = AllianceWarConfManager.instance.getMapConfByIndex(war.getMapIndex());
        TroopInfo troop = AllianceTroopService.instance.getTroopInfoByUserId(user.getId());
        this.initPaths(map, AllianceWarMapNode.toNodeIndex(troop.getCurrentHomeNode()));
    }

    private List<Integer> getRandomSoldiers(long userId2) {
        CrossUserArmy army = BattleUserService.instance.getUserArmy(userId2);
        Map<Integer, Integer> soldiers = army.getGarrisonSoldierMap();
        List<Integer> retList = Lists.newArrayList();
        for (Integer key : soldiers.keySet()) {
            int count = soldiers.get(key);

            int randomcount = MathUtils.randomInt(count);
            retList.add(key);
            retList.add(randomcount);
        }
        return retList;
    }

    @Override
    public String getId() {
        return getIdStr(this.userId);
    }

    public static String getIdStr(long userId) {
        return TestRandomOptEvent.class.getName() + "_" + userId;
    }
}

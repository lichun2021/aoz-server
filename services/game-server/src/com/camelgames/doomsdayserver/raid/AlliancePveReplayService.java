package com.camelgames.doomsdayserver.raid;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.UpdateAlliBattleAction;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveTroopInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.bean.alliraid.BattleFieldReplay;
import com.camelgames.doomsdayserver.bean.alliraid.BattleFieldReplayRecord;
import com.camelgames.doomsdayserver.bean.alliraid.BattleFieldReplayScene;
import com.camelgames.doomsdayserver.configs.AllianceRaidConfManager;
import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.configs.AllianceWarMapNodeConfManager;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.configs.BattleFieldNodeConfManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeContainer;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeReplayRecord;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroopRecord;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdateDataReplayRecord;
import com.camelgames.doomsdayserver.service.AlliPveTroopService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;

public class AlliancePveReplayService {
    public static AlliancePveReplayService instance;
    GameStorageManager storageManager;

    public AlliancePveReplayService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    private int getFrame(long startTime, long endMarchTime) {
        long diff = endMarchTime - startTime;
        diff = diff < 0 ? 0 : diff;
        return (int) (diff / ConstantConfig.frame_requency);
    }

    public BattleFieldReplayScene tryToUpdate(long warId, int mapOffset, int mapIndex) {
        List<BattleFieldReplayScene> sceneList = storageManager.query(BattleFieldReplayScene.class, warId);
        BattleFieldReplayScene scene = null;
        for (BattleFieldReplayScene sc : sceneList) {
            if (sc.getMapOffset() == mapOffset) {
                scene = sc;
                break;
            }
        }
        if (scene == null) {
            scene = new BattleFieldReplayScene();
            scene.setWarId(warId);
            scene.setMapOffset(mapOffset);
            storageManager.create(scene);
        }

        AllianceWarMapConf mapConf = BattleFieldNodeConfManager.instance.getMapConfByIndex(mapIndex);
        scene.setConf(mapConf);

        ViewAlliBattleNodeContainer container = new ViewAlliBattleNodeContainer();
        container.nodeList = AlliancePveReplayService.instance.createAllianceWarReplayNodeList(warId);
        scene.setNodeContainer(container);
        storageManager.update(scene);
        return scene;
    }

    public BattleFieldReplay getOrCreateWarReplay(long warId) {
        BattleFieldReplay replay = storageManager.get(BattleFieldReplay.class, warId);
        if (replay == null) {
            AllianceRaid declare = AllianceRaidService.instance.getRaidById(warId);
            if (declare == null) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            replay = new BattleFieldReplay();
            replay.setWarId(warId);
            replay.setStartTime(declare.getStartTime());
            replay.setFinishTime(declare.getFinishTime());
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(declare.getAllianceId());
            replay.setAttackAlliance(ViewService.instance.createAllianceSimplestView(worldAlliance));
            replay.setDefenceAlliance(createNpcAllianceSimpleView(declare));
            storageManager.create(replay);
        }
        return replay;
    }

    // TODO 数据内容
    private ViewAlliance createNpcAllianceSimpleView(AllianceRaid declare) {
        ViewAlliance view = new ViewAlliance();
        view.id = UserInfo.NPC_USER;
        view.name = declare.getGroupId() + "";
        view.shortName = declare.getGroupId() + "";
        view.flag = declare.getGroupId() + "";
        view.maxMemberCount = 0;
        return view;
    }

    public void createMessage(ViewAlliBattleUpdataData message, long warId) {
        AllianceRaid war = AllianceRaidService.instance.getRaidById(warId);
        ViewAlliBattleUpdateDataReplayRecord newRecord = new ViewAlliBattleUpdateDataReplayRecord();
        newRecord.copyFrom(message);
        newRecord.replayFrame = getFrame(war.getStartTime(), Time.nowLong());
        if (message.action == UpdateAlliBattleAction.AddMarch.id() || message.action == UpdateAlliBattleAction.RemoveMarch.id() || message.action == UpdateAlliBattleAction.UpdateMarch.id()) {
            newRecord.user = message.replayMarchUserId;
            if (newRecord.user == UserInfo.NPC_USER && message.user != null) {
                try {
                    // 这个转换不能报错
                    newRecord.user = MathUtils.parseLong(message.user.nick);
                } catch (Exception e) {
                    newRecord.user = message.replayMarchUserId;
                }
            }
        }

        // 增加长度判断,如果超长打印错误日志,返回
        if (newRecord.toString().length() > 2000) {
            LoggerService.error("create replay record error msg: {}", newRecord.toString());
            return;
        }

        BattleFieldReplayRecord replay = new BattleFieldReplayRecord();
        replay.setTime(Time.nowLong());
        replay.setWarId(war.getId());
        replay.setRecord(newRecord);
        replay.setMapOffset(war.getMapOffset());
        storageManager.create(replay);
    }

    public void updateReplay(BattleFieldReplay replay) {
        storageManager.update(replay);

    }

    public BattleFieldReplay getWarReplay(long warId) {
        return storageManager.get(BattleFieldReplay.class, warId);
    }

    public List<BattleFieldReplayRecord> getReplayRecordByWarId(long warId) {
        return storageManager.query(BattleFieldReplayRecord.class, warId);
    }

    public List<ViewAlliBattleNodeReplayRecord> createSimpleWarReplayNodeList(long warId) {
        AllianceRaid war = AllianceRaidService.instance.getRaidById(warId);
        int mapIndex = war.getCurrentMapindex();
        AllianceWarMapConf conf = AllianceWarMapNodeConfManager.instance.getMapConfByIndex(mapIndex);
        List<AllianceWarNodeConf> allNodes = conf.getNodes();
        List<ViewAlliBattleNodeReplayRecord> retList = new ArrayList<ViewAlliBattleNodeReplayRecord>();
        for (AllianceWarNodeConf nConf : allNodes) {
            ViewAlliBattleNodeReplayRecord record = new ViewAlliBattleNodeReplayRecord();
            record.id = (long) nConf.id;
            retList.add(record);
        }
        return retList;
    }

    public List<ViewAlliBattleNodeReplayRecord> createAllianceWarReplayNodeList(long warId) {
        List<BattleFieldMapNode> allNodes = AlliancePveWarService.instance.getWarNodes(warId);
        Map<Long, AlliPveTroopInfo> allTroops = AlliPveTroopService.instance.getCurrentWarTroopMapRead(warId);
        List<ViewAlliBattleNodeReplayRecord> viewNodeList = new ArrayList<ViewAlliBattleNodeReplayRecord>();
        for (BattleFieldMapNode node : allNodes) {
            Map<Long, Long> defencers = node.getDefendTroops();
            ViewAlliBattleNodeReplayRecord viewNode = BattleFieldViewService.instance.createNodeSimpleViewRecord(node);
            for (Long userId : defencers.keySet()) {
                AlliPveTroopInfo defTroop = allTroops.get(userId);
                if (defTroop != null) {
                    if (viewNode.troops == null) {
                        viewNode.troops = new ArrayList<ViewAlliBattleTroopRecord>();
                    }
                    ViewAlliBattleTroopRecord createViewTroop = BattleFieldViewService.instance.createViewTroopRecord(defTroop);
                    viewNode.troops.add(createViewTroop);
                }
            }
            viewNodeList.add(viewNode);

            if (node.hasValidBuffs()) {
                createMessage(BattleFieldViewService.instance.createShowBuffMessage(node).updateData, warId);
            }
        }
        return viewNodeList;
    }

    public void updateReplayScene(BattleFieldReplayScene replayScene) {
        storageManager.update(replayScene);

    }

    public Map<Long, ViewUserSimple> createUserSimples(BattleFieldReplay replay) {
        List<Long> attackers = replay.getAttackUsers();
        Map<Long, ViewUserSimple> retMap = new HashMap<Long, ViewUserSimple>();
        for (Long uid : attackers) {
            ViewUserSimple simple = new ViewUserSimple();
            WorldUser user = WorldUserManager.getInstance().getUserRead(uid);
            if (user == null) {
                continue;
            }
            simple.id = user.getId();
            simple.name = user.getName();
            simple.allianceId = user.getAllianceId();
            retMap.put(user.getId(), simple);
        }
        ViewUserSimple npc1 = new ViewUserSimple();
        npc1.id = UserInfo.NPC_USER;
        npc1.name = 1 + "";
        npc1.allianceId = UserInfo.NPC_USER;
        retMap.put(UserInfo.NPC_USER, npc1);

        // 录像的特殊显示,userId为difficult,从配置中获取所有difficult
        List<Integer> allDifficulty = AllianceRaidConfManager.instance.getAllNpcDifficulty();
        for (Integer df : allDifficulty) {
            ViewUserSimple npc = new ViewUserSimple();
            npc.id = UserInfo.NPC_USER;
            npc.name = df + "";
            npc.allianceId = UserInfo.NPC_USER;
            retMap.put(new Long(df), npc);
        }
        return retMap;

    }

    public Map<Integer, BattleFieldReplayScene> getAllReplayLevelsMap(long warId) {
        List<BattleFieldReplayScene> sceneList = storageManager.query(BattleFieldReplayScene.class, warId);
        Map<Integer, BattleFieldReplayScene> sceneMap = new HashMap<Integer, BattleFieldReplayScene>();
        for (BattleFieldReplayScene scene : sceneList) {
            sceneMap.put(scene.getMapOffset(), scene);
        }
        return sceneMap;

    }

}

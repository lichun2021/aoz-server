package com.camelgames.alliancebattleserver.service.replay;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.alliancebattleserver.GameStorageManager;
import com.camelgames.alliancebattleserver.bean.AllianceWarReplay;
import com.camelgames.alliancebattleserver.bean.AllianceWarReplayRecord;
import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.configs.AllianceWarConfManager;
import com.camelgames.alliancebattleserver.configs.AllianceWarConstantConfig;
import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.service.ViewService;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;
import com.camelgames.alliancebattleserver.world.WorldAlliBattleReplayManager;
import com.camelgames.alliancebattleserver.world.WorldAlliBattleReplayRecordList;
import com.camelgames.alliancebattleserver.world.WorldAllianceWar;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.alliancebattleserver.world.WorldWatchingBattle;
import com.camelgames.alliancebattleserver.world.WorldWatchingBattleManager;
import com.camelgames.doomsdayserver.GameEnums.UpdateAlliBattleAction;
import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeContainer;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeReplayRecord;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroopRecord;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdateDataReplayRecord;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class AllianceWarReplayService {
    public static AllianceWarReplayService instance;
    GameStorageManager storageManager;
    JdbcDBTool readDbTool;

    public JdbcDBTool getReadDbTool() {
        return readDbTool;
    }

    public void setReadDbTool(JdbcDBTool readDbTool) {
        this.readDbTool = readDbTool;
    }

    public AllianceWarReplayService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public int getFrame(long startTime, long endMarchTime) {
        long diff = endMarchTime - startTime;
        diff = diff < 0 ? 0 : diff;
        return (int) (diff / AllianceWarConstantConfig.frame_requency);
    }

    public AllianceWarReplay getOrCreateWarReplay(long warId) {
        AllianceWarReplay replay = storageManager.get(AllianceWarReplay.class, warId);
        if (replay == null) {
            AlliBattle declare = AllianceWarService.instance.getDeclare(warId);
            if (declare == null) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            replay = new AllianceWarReplay();
            replay.setWarId(warId);
            replay.setStartTime(declare.getStartTime());
            replay.setFinishTime(declare.getFinishTime());
            replay.setAttackAlliance(ViewService.instance.createViewAlliance(declare.getAttackAllianceId()));
            replay.setDefenceAlliance(ViewService.instance.createViewAlliance(declare.getDefendAllianceId()));
            storageManager.create(replay);
        }
        return replay;
    }

    public void deleteReplayAndRecord(long warId) {
        AllianceWarReplay replay = storageManager.get(AllianceWarReplay.class, warId);
        storageManager.delete(replay);
        String deleteSql = "delete from " + AllianceWarReplayRecord.EntryTableName + " where war_id = ?";
        storageManager.getMysqlStorageProvider().getDbTool().executeUpdate(deleteSql, new Object[] { warId });
    }

    public void createMessage(ViewAlliBattleUpdataData message, long warId) {
        long startTime = Time.nowLong();
        WorldAllianceWar war = WorldAllianceWarManager.instance.getWarRead(warId);
        if (war == null) {
            LoggerService.debug("allianceWar is null warId:{}", warId);
            return;
        }

        ViewAlliBattleUpdateDataReplayRecord newRecord = new ViewAlliBattleUpdateDataReplayRecord();
        newRecord.copyFrom(message);
        newRecord.replayFrame = getFrame(war.getStartTime(), Time.nowLong());

        if (message.action == UpdateAlliBattleAction.AddMarch.id() || message.action == UpdateAlliBattleAction.RemoveMarch.id() || message.action == UpdateAlliBattleAction.UpdateMarch.id()) {
            newRecord.user = message.replayMarchUserId;
        }

        // 增加长度判断,如果超长打印错误日志,返回
        if (newRecord.toString().length() > 1000) {
            LoggerService.debug("create replay record error msg:{},warId:{}", message.action, warId);
            return;
        }

        AllianceWarReplayRecord replay = new AllianceWarReplayRecord();
        replay.setTime(Time.nowLong());
        replay.setWarId(war.getId());
        replay.setRecord(newRecord);
        storageManager.create(replay);
        long useTime = Time.nowLong() - startTime;
        if (useTime > 10) {
            LoggerService.debug("create replay slow warId:{},useTime:{}", warId, useTime);
        }

        WorldAlliBattleReplayRecordList recordList = WorldAlliBattleReplayManager.instance.getRecordListWrite(warId);
        if (recordList != null) {
            recordList.addRecord(replay);
            recordList.update();
        }
    }

    public void updateReplay(AllianceWarReplay replay) {
        storageManager.update(replay);

    }

    public AllianceWarReplay getWarReplay(long warId) {
        return storageManager.get(AllianceWarReplay.class, warId);
    }

    public AllianceWarReplay getWarReplayFromReadDbTool(long warId) {
        return readDbTool.get(AllianceWarReplay.class, warId);
    }

    public List<AllianceWarReplayRecord> getReplayRecordByWarId(long warId) {
        return storageManager.query(AllianceWarReplayRecord.class, warId);
    }

    public List<AllianceWarReplayRecord> getReplayRecordByWarIdFromReadDbTool(long warId) {
        String sql = "select * from " + AllianceWarReplayRecord.EntryTableName + " where war_id = ?";
        return readDbTool.queryList(sql, AllianceWarReplayRecord.class, new Object[] { warId });
    }

    public List<ViewAlliBattleNodeReplayRecord> createSimpleWarReplayNodeList(long warId) {
        AlliBattle war = AllianceWarService.instance.getDeclare(warId);
        int mapIndex = war.getMapIndex();
        AllianceWarMapConf conf = AllianceWarConfManager.instance.getMapConfByIndex(mapIndex);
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
        List<AllianceWarMapNode> allNodes = AllianceWarService.instance.getWarNodes(warId);
        Map<Long, TroopInfo> allTroops = AllianceWarService.instance.getTroopMap(warId);
        List<ViewAlliBattleNodeReplayRecord> viewNodeList = new ArrayList<ViewAlliBattleNodeReplayRecord>();
        for (AllianceWarMapNode node : allNodes) {
            Map<Long, Long> defencers = node.getDefendTroops();
            ViewAlliBattleNodeReplayRecord viewNode = ViewService.instance.createNodeSimpleViewRecord(node);
            for (Long userId : defencers.keySet()) {
                TroopInfo defTroop = allTroops.get(userId);
                if (defTroop != null) {
                    if (viewNode.troops == null) {
                        viewNode.troops = new ArrayList<ViewAlliBattleTroopRecord>();
                    }
                    ViewAlliBattleTroopRecord createViewTroop = ViewService.instance.createViewTroopRecord(defTroop);
                    viewNode.troops.add(createViewTroop);
                }
            }
            viewNodeList.add(viewNode);
        }
        return viewNodeList;
    }

    public void tryToInitReplay(AlliBattle alliBattle) {
        long warId = alliBattle.getId();
        LoggerService.debug("try to init replay warId:{}", warId);
        WorldWatchingBattleManager.instance.createWatchingWar(alliBattle);

        AllianceWarReplay replay = AllianceWarReplayService.instance.getOrCreateWarReplay(warId);
        if (replay.getNodeContainer() == null) {
            ViewAlliBattleNodeContainer container = new ViewAlliBattleNodeContainer();
            container.nodeList = AllianceWarReplayService.instance.createAllianceWarReplayNodeList(warId);
            replay.setNodeContainer(container);
            AllianceWarReplayService.instance.updateReplay(replay);

        }

        WorldAlliBattleReplayRecordList worldRecordList = WorldAlliBattleReplayManager.instance.getRecordListWrite(warId);
        if (worldRecordList == null) {
            worldRecordList = new WorldAlliBattleReplayRecordList(warId);
            worldRecordList.create();
        }

        String sql = "select * from " + AllianceWarReplayRecord.EntryTableName + " where war_id= ? and time > ? ";
        List<AllianceWarReplayRecord> recordList = storageManager.getMysqlStorageProvider().getDbTool().queryList(sql, AllianceWarReplayRecord.class,
                new Object[] { warId, Time.nowLong() - Time.Minute * 15 });
        worldRecordList.setRecordList(recordList);
        worldRecordList.update();

        WorldWatchingBattle watchingBattleWrite = WorldWatchingBattleManager.instance.getWatchingBattleWrite(alliBattle.getId());
        watchingBattleWrite.setLastBroadcastTime(Time.nowLong() - GlobalConf.instance.getAlliBattleLiveDelay());
        watchingBattleWrite.update();

    }

}

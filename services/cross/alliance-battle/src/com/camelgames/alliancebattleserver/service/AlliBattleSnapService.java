package com.camelgames.alliancebattleserver.service;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.alliancebattleserver.GameStorageManager;
import com.camelgames.alliancebattleserver.bean.AllianceWarReplay;
import com.camelgames.alliancebattleserver.bean.AllianceWarReplayRecord;
import com.camelgames.alliancebattleserver.bean.AllianceWarReplaySnap;
import com.camelgames.alliancebattleserver.configs.AllianceWarConstantConfig;
import com.camelgames.alliancebattleserver.service.replay.AllianceWarReplayService;
import com.camelgames.alliancebattleserver.world.WorldAlliBattleReplayManager;
import com.camelgames.alliancebattleserver.world.WorldAlliBattleReplayRecordList;
import com.camelgames.alliancebattleserver.world.WorldWatchingBattle;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.GameEnums.UpdateAlliBattleAction;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleMarchReplayRecord;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeContainer;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeReplayRecord;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleReplayLevelInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroopRecord;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdateDataReplayRecord;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListSet;

public class AlliBattleSnapService {
    public static AlliBattleSnapService instance;

    private GameStorageManager storageManager;

    public AlliBattleSnapService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public static void main(String[] args) {
        ConcurrentSkipListSet<AllianceWarReplayRecord> sortSet = null;
        sortSet = new ConcurrentSkipListSet<AllianceWarReplayRecord>(new Comparator<AllianceWarReplayRecord>() {
            @Override
            public int compare(AllianceWarReplayRecord o1, AllianceWarReplayRecord o2) {
                if (o1.getTime() > o2.getTime()) {
                    return 1;
                } else if (o1.getTime() < o2.getTime()) {
                    return -1;
                } else {
                    return 0;
                }
            }
        });
        AllianceWarReplayRecord record1 = new AllianceWarReplayRecord();
        record1.setTime(1);
        record1.setEntryObjectId(1);
        sortSet.add(record1);

        AllianceWarReplayRecord record2 = new AllianceWarReplayRecord();
        record2.setEntryObjectId(2);
        record2.hashCode();
        sortSet.add(record2);

        AllianceWarReplayRecord startRecord = new AllianceWarReplayRecord();

        startRecord.setTime(1);
        AllianceWarReplayRecord endRecord = new AllianceWarReplayRecord();
        endRecord.setTime(2);

        List<AllianceWarReplayRecord> list = new ArrayList<AllianceWarReplayRecord>(sortSet.subSet(startRecord, endRecord));
        System.out.println(list.size() + "," + sortSet.size());
    }

    // recordList是按照时间排序好的
    public AllianceWarReplaySnap buildRecentBattleSnap(long warId) {
        AllianceWarReplaySnap recentSnap = AlliBattleSnapService.instance.getRecentlySnap(warId);
        AlliBattle alliBattle = AllianceWarService.instance.getDeclare(warId);
        AllianceWarReplay replay = AllianceWarReplayService.instance.getWarReplay(warId);
        if (replay == null) {
            LoggerService.debug("building recent battle snap battle:{} replay is null", warId);
            return null;
        }

        ViewAlliBattleNodeContainer recentContainer = null;
        long startTime = 0;
        if (recentSnap != null) {
            recentContainer = recentSnap.getNodeContainer();
            startTime = recentSnap.getSnapEndTime();
        } else {
            recentContainer = replay.getNodeContainer();
            startTime = replay.getStartTime();
        }

        // 首次启动时 时间间隔小于一个最小间隔
        long endTime = Time.nowLong() - GlobalConf.instance.getAlliBattleLiveDelay();
        List<AllianceWarReplayRecord> recordList = new ArrayList<AllianceWarReplayRecord>();
        if (endTime < startTime) {
            LoggerService.debug("battle:{},startTime:{},endTime:{},recentContainerId:{}", warId, startTime, endTime, recentSnap == null ? 0 : recentSnap.getId());
            endTime = startTime;
        } else {
            WorldAlliBattleReplayRecordList worldRecordList = WorldAlliBattleReplayManager.instance.getRecordListWrite(warId);
            recordList = worldRecordList.getRecordListByTime(startTime, endTime);
        }

        AlliBattle war = AllianceWarService.instance.getDeclare(warId);
        Map<Long, ViewUserSimple> userMap = CacheService.instance.getAllianceWarUserMap(war);
        for (AllianceWarReplayRecord record : recordList) {
            if (record.getTime() > startTime && record.getTime() < endTime) {
                playRecord(userMap, recentContainer, record);
            }
        }
        recentContainer.frameTime = AllianceWarReplayService.instance.getFrame(alliBattle.getDeclareTime(), endTime);

        for (ViewAlliBattleNodeReplayRecord nd : recentContainer.nodeList) {
            if (nd.aid != null && nd.aid <= 0) {
                nd.aid = null;
            }

            if (nd.battleId != null && nd.battleId <= 0) {
                nd.battleId = null;
            }

            if (nd.troops != null && nd.troops.size() == 0) {
                nd.troops = null;
            }
        }

        AllianceWarReplaySnap snap = new AllianceWarReplaySnap();
        snap.setNodeContainer(recentContainer);
        snap.setSnapStartTime(startTime);
        snap.setSnapEndTime(endTime);
        snap.setCreateTime(Time.nowLong());
        snap.setWarId(warId);
        return snap;
    }

    private void playRecord(Map<Long, ViewUserSimple> userMap, ViewAlliBattleNodeContainer container, AllianceWarReplayRecord record) {
        ViewAlliBattleUpdateDataReplayRecord updateData = record.getRecord();
        UpdateAlliBattleAction action = IdEnum.get(UpdateAlliBattleAction.class, updateData.action);
        switch (action) {
        case AddMarch:
            addMarch(container, updateData);
            break;
        case AddTroop:
            addTroop(userMap, container, updateData);
            break;
        case EndBattle:
            endBattle(container, updateData);
            break;
        case GameOver:
            gameOverRecord(container, updateData);
            break;
        case HideBuff:
        case AddBuff:
        case JoinBattle:
        case PlayerDead:
        case ShowBuff:
            LoggerService.debug("update invalid record :{}", updateData);
            break;
        case RemoveMarch:
            removeMarch(container, updateData);
            break;
        case RemoveTroop:
            removeTroop(userMap, container, updateData);
            break;
        case StartBattle:
            startBattle(container, updateData);
            break;
        case UpdateMarch:
            updateMarch(container, updateData);
            break;
        }

    }

    // 对某个几点增加行军
    private void addMarch(ViewAlliBattleNodeContainer container, ViewAlliBattleUpdateDataReplayRecord updateData) {
        ViewAlliBattleMarchReplayRecord newMarchView = new ViewAlliBattleMarchReplayRecord();
        newMarchView.copyFrom(updateData);
        List<ViewAlliBattleMarchReplayRecord> marchList = container.marches;
        List<ViewAlliBattleMarchReplayRecord> newMarchList = new ArrayList<ViewAlliBattleMarchReplayRecord>();
        if (marchList != null) {
            for (ViewAlliBattleMarchReplayRecord marchRecord : marchList) {
                if (!marchRecord.id.equals(newMarchView.id)) {
                    newMarchList.add(marchRecord);
                }
            }
        }
        newMarchList.add(newMarchView);
        container.marches = newMarchList;
    }

    private void updateMarch(ViewAlliBattleNodeContainer container, ViewAlliBattleUpdateDataReplayRecord updateData) {
        ViewAlliBattleMarchReplayRecord newMarchView = new ViewAlliBattleMarchReplayRecord();
        newMarchView.copyFrom(updateData);
        List<ViewAlliBattleMarchReplayRecord> marchList = container.marches;
        List<ViewAlliBattleMarchReplayRecord> newList = new ArrayList<ViewAlliBattleMarchReplayRecord>();
        if (marchList != null) {
            for (ViewAlliBattleMarchReplayRecord record : marchList) {
                if (record.user != newMarchView.user) {
                    newList.add(record);
                }
            }
        }
        container.marches = newList;
    }

    private void startBattle(ViewAlliBattleNodeContainer container, ViewAlliBattleUpdateDataReplayRecord updateData) {
        List<ViewAlliBattleNodeReplayRecord> nodeList = container.nodeList;
        for (ViewAlliBattleNodeReplayRecord record : nodeList) {
            if (record.id.longValue() == updateData.id.longValue()) {
                record.battleId = updateData.battleId;
                break;
            }
        }
    }

    private void endBattle(ViewAlliBattleNodeContainer container, ViewAlliBattleUpdateDataReplayRecord updateData) {
        for (ViewAlliBattleNodeReplayRecord record : container.nodeList) {
            if (record.id.longValue() == updateData.id.longValue()) {
                record.battleId = 0L;
                break;
            }
        }
    }

    // 节点军队减少
    private void removeTroop(Map<Long, ViewUserSimple> userMap, ViewAlliBattleNodeContainer container, ViewAlliBattleUpdateDataReplayRecord updateData) {
        List<ViewAlliBattleNodeReplayRecord> nodeList = container.nodeList;
        for (ViewAlliBattleNodeReplayRecord node : nodeList) {
            if (node.id.equals(updateData.id)) {
                List<ViewAlliBattleTroopRecord> troops = node.troops;
                List<ViewAlliBattleTroopRecord> newTroops = new ArrayList<ViewAlliBattleTroopRecord>();
                if (troops != null) {
                    for (ViewAlliBattleTroopRecord record : troops) {
                        if (record.id != updateData.troopId) {
                            newTroops.add(record);
                        }
                    }
                }
                node.troops = newTroops;
                if (node.troops.size() == 0) {
                    node.aid = 0L;
                } else {
                    ViewUserSimple simple = userMap.get(node.troops.get(0).user);
                    if (simple != null) {
                        node.aid = simple.allianceId;
                    }
                }
            }
        }
    }

    private void removeMarch(ViewAlliBattleNodeContainer container, ViewAlliBattleUpdateDataReplayRecord updateData) {
        List<ViewAlliBattleMarchReplayRecord> recordList = container.marches;
        if (recordList == null) {
            recordList = new ArrayList<ViewAlliBattleMarchReplayRecord>();
        }
        List<ViewAlliBattleMarchReplayRecord> newList = new ArrayList<ViewAlliBattleMarchReplayRecord>();
        for (ViewAlliBattleMarchReplayRecord record : recordList) {
            if (record.user != updateData.user) {
                newList.add(record);
            }
        }
        container.marches = newList;

    }

    private void gameOverRecord(ViewAlliBattleNodeContainer container, ViewAlliBattleUpdateDataReplayRecord updateData) {
        LoggerService.debug("process game over winAlliance:{},type:{},war:{}", updateData.winAllianceId, updateData.type, container.warId);

    }

    // 增加节点的驻防军队
    private void addTroop(Map<Long, ViewUserSimple> userMap, ViewAlliBattleNodeContainer container, ViewAlliBattleUpdateDataReplayRecord updateData) {
        List<ViewAlliBattleNodeReplayRecord> nodeList = container.nodeList;
        if (nodeList == null) {
            nodeList = new ArrayList<ViewAlliBattleNodeReplayRecord>();
        }
        for (ViewAlliBattleNodeReplayRecord node : nodeList) {
            if (node.id.equals(updateData.id)) {
                List<ViewAlliBattleTroopRecord> troopList = node.troops;
                if (troopList == null) {
                    troopList = new ArrayList<ViewAlliBattleTroopRecord>();
                    node.troops = troopList;
                }

                List<ViewAlliBattleTroopRecord> newList = new ArrayList<ViewAlliBattleTroopRecord>();
                for (ViewAlliBattleTroopRecord troopRecord : troopList) {
                    if (troopRecord.user != updateData.troop.user) {
                        newList.add(troopRecord);
                    }
                }
                newList.add(updateData.troop);
                node.troops = newList;

                ViewUserSimple simple = userMap.get(node.troops.get(0).user);
                if (simple != null) {
                    node.aid = simple.allianceId;
                }
            }
        }

    }

    private AllianceWarReplaySnap getRecentlySnap(long warId) {
        String sql = "select * from " + AllianceWarReplaySnap.EntryTableName + " where war_id = ? order by id desc limit 1";
        List<AllianceWarReplaySnap> snapList = storageManager.getMysqlStorageProvider().getDbTool().queryList(sql, AllianceWarReplaySnap.class, new Object[] { warId });
        AllianceWarReplaySnap ret = null;
        if (snapList != null && snapList.size() > 0) {
            ret = snapList.get(0);
        }
        return ret;

    }

    public RPCWatcherSyncAlliBattle.Response getCurrentReplayBattle(WorldWatchingBattle war) {
        long warId = war.getId();
        RPCWatcherSyncAlliBattle.Response response = new RPCWatcherSyncAlliBattle.Response();
        // response.frameTime = AllianceWarConstantConfig.replay_frame_time;
        // 需要支持倒计时
        if (war.getStartTime() + GlobalConf.instance.getAlliBattleLiveDelay() > Time.nowLong()) {
            response.battleLeftTime = (int) ((Time.nowLong() - (war.getStartTime() + GlobalConf.instance.getAlliBattleLiveDelay())) / 1000);
        } else {
            AllianceWarReplaySnap newestSnap = buildRecentBattleSnap(warId);
            Assertion.notNull(newestSnap, RPCErrorType.ErrorDataError, "warId:%s snap is null", warId);
            response.battleLeftTime = (int) ((war.getFinishTime() + GlobalConf.instance.getAlliBattleLiveDelay() - Time.nowLong()) / 1000);
            ViewAlliBattleReplayLevelInfo info = new ViewAlliBattleReplayLevelInfo();
            info.initialData = newestSnap.getNodeContainer();
            info.upates = new ArrayList<ViewAlliBattleUpdateDataReplayRecord>();
            long playStartTime = newestSnap.getSnapEndTime();
            long battleWatchCurrentTime = Time.nowLong() - GlobalConf.instance.getAlliBattleLiveDelay();
            if (playStartTime <= 0) {
                playStartTime = battleWatchCurrentTime;
            }
            if (playStartTime < battleWatchCurrentTime) {
                LoggerService.debug("get current replay battle error war:{},snapStartTime:{},snapEndTime:{}", war.getId(), newestSnap.getSnapStartTime(), newestSnap.getSnapEndTime());
            }
            //rpc请求会多发给用户一些记录
            long playEndTime = playStartTime + AllianceWarConstantConfig.replay_time;

            List<AllianceWarReplayRecord> recordList = WorldAlliBattleReplayManager.instance.getRecordListWrite(war.getId()).getRecordListByTime(playStartTime, playEndTime);
            for (AllianceWarReplayRecord record : recordList) {
                info.upates.add(record.getRecord());
            }
            response.levels = Lists.newArrayList(info);
            response.warType = AlliBattleSyncType.battle.id();
            response.frameTime = AllianceWarConstantConfig.replay_frame_time;
            if (info.upates.size() > 0) {
                info.startFrame = info.upates.get(0).replayFrame;
                info.endFrame = info.upates.get(info.upates.size() - 1).replayFrame;
            }
        }
        return response;
    }

    public AllianceWarReplaySnap createBattleSnap(long warId) {
        AllianceWarReplaySnap currentSnap = buildRecentBattleSnap(warId);
        if (currentSnap == null || currentSnap.getSnapStartTime() == currentSnap.getSnapEndTime()) {
            LoggerService.debug("create battle snap error warId:{}", warId);
            return null;
        }
        storageManager.create(currentSnap);
        return currentSnap;

    }

}

package com.camelgames.alliancebattleserver.schedule;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.alliancebattleserver.bean.AllianceWarReplayRecord;
import com.camelgames.alliancebattleserver.configs.AllianceWarConstantConfig;
import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.world.WorldAlliBattleReplayManager;
import com.camelgames.alliancebattleserver.world.WorldAlliBattleReplayRecordList;
import com.camelgames.alliancebattleserver.world.WorldMessageManager;
import com.camelgames.alliancebattleserver.world.WorldWatchingBattle;
import com.camelgames.alliancebattleserver.world.WorldWatchingBattleManager;
import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherUpdateAlliBattleData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdateDataReplayRecord;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class WatchingBattleBroadcastEvent extends ScheduleEvent {
    private long warId;

    public WatchingBattleBroadcastEvent(long warId) {
        this.warId = warId;
    }

    public WatchingBattleBroadcastEvent(long warId, long delay) {
        super(delay);
        this.warId = warId;
    }

    @Override
    public void exec() {
        WorldWatchingBattle watchingBattle = WorldWatchingBattleManager.instance.getWatchingBattleWrite(warId);
        if (watchingBattle != null) {
            long now = Time.nowLong();
            List<Integer> watcherServers = watchingBattle.getWatcherServers();
            // 这里增加5秒的补偿,每次多发5秒的数据 防止网络延迟导致跳帧
            long paddingTime = Time.Second * 5;
            long lastSyncTime = Time.nowLong() - GlobalConf.instance.getAlliBattleLiveDelay() + AllianceWarConstantConfig.replay_time;
            long endTime = lastSyncTime + paddingTime;

            long startTime = watchingBattle.getLastBroadcastTime();
            LoggerService.trace("broadcast record war:{},startTime:{},endTime:{}", warId, startTime, endTime);
            if (startTime == 0) {
                LoggerService.error("WatchingBattleBroadcastEvent war:{},startTime:{},endTime:{}", warId, startTime, endTime);
            }

            WorldAlliBattleReplayRecordList worldRecords = WorldAlliBattleReplayManager.instance.getRecordListWrite(warId);
            if (worldRecords == null) {
                LoggerService.debug("WatchingBattleBroadcastEvent war:{} record is null", warId);
                return;
            }
            List<AllianceWarReplayRecord> recordList = worldRecords.getRecordListByTime(startTime, endTime + paddingTime);
            RPCWatcherUpdateAlliBattleData.Response updateResponse = new RPCWatcherUpdateAlliBattleData.Response();
            List<ViewAlliBattleUpdateDataReplayRecord> updates = new ArrayList<ViewAlliBattleUpdateDataReplayRecord>();
            for (AllianceWarReplayRecord r : recordList) {
                updates.add(r.getRecord());
            }

            updateResponse.updates = updates;
            updateResponse.warId = warId;
            if (updates.size() > 0) {
                LoggerService.debug("broad cast battle record war:{},server:{},dataCount:{},starttime:{},endTime:{}", warId, JsonUtils.toString(watcherServers), updateResponse.updates.size(),
                        startTime, endTime);
                for (Integer serverId : watcherServers) {
                    WorldMessageManager.instance.sendServerMessage(updateResponse, serverId);
                }

                updateResponse.startFrame = updates.get(0).replayFrame;
                updateResponse.endFrame = updates.get(updates.size() - 1).replayFrame;
            }
            watchingBattle.setLastBroadcastTime(lastSyncTime);
            watchingBattle.update();

            if (watchingBattle.getState() == CrossWarStatus.finish && now > watchingBattle.getWarFinishTime() + GlobalConf.instance.getAlliBattleLiveDelay()) {
                LoggerService.debug("watching battle broadcast is expired {}", warId);
                WorldWatchingBattleManager.instance.deleteWatchingBattle(warId);
            } else if (watchingBattle.getState() == CrossWarStatus.exception) {
                LoggerService.debug("watching battle broadcast is exception {} ", warId);
                WorldWatchingBattleManager.instance.deleteWatchingBattle(warId);
            }
        }

    }

    @Override
    public void onFailed(Throwable e) {
        RequestContext.addOuterEvent(new WatchingBattleBroadcastEvent(warId, Time.Second * 2));
    }
}

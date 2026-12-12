package com.camelgames.alliancebattleserver.schedule;

import java.util.List;

import com.camelgames.alliancebattleserver.bean.AllianceWarReplayRecord;
import com.camelgames.alliancebattleserver.bean.AllianceWarReplaySnap;
import com.camelgames.alliancebattleserver.service.AlliBattleSnapService;
import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.world.WorldAlliBattleReplayManager;
import com.camelgames.alliancebattleserver.world.WorldAlliBattleReplayRecordList;
import com.camelgames.alliancebattleserver.world.WorldAllianceWar;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.tools.Time;

public class AlliBattleSyncSnapEvent extends ScheduleEvent {
    long warId;

    public AlliBattleSyncSnapEvent(long warId) {
        super();
        this.warId = warId;
        LoggerService.debug("create alliBattleSyncSnap war:{}", warId);
    }

    @Override
    public void exec() {
        WorldAllianceWar war = WorldAllianceWarManager.instance.getWarWrite(warId);
        if (war != null) {
            AlliBattle alliBattle = AllianceWarService.instance.getDeclare(warId);
            LoggerService.debug("trigger create alliBattleSynsSnap warId:{},lastSynctime:{}", warId, alliBattle.getLastSyncSnapTime());
            if (alliBattle.getDeclareTime() > Time.nowLong()) {
                LoggerService.debug("alli battle is not start :{}", warId);
                return;
            }
            if (alliBattle.isEnd()) {
                LoggerService.debug("alliBattleSyncSnap war:{} is end", warId);
            }

            AllianceWarReplaySnap snap = AlliBattleSnapService.instance.createBattleSnap(warId);
            if (snap == null) {
                return;
            }

            WorldAlliBattleReplayRecordList recordList = WorldAlliBattleReplayManager.instance.getRecordListWrite(warId);
            if (recordList != null) {
                List<AllianceWarReplayRecord> deleteRecords = recordList.getRecordListByTime(0, snap.getSnapEndTime() - Time.Minute * 10);
                recordList.setRemoveList(deleteRecords);
                recordList.update();
            }

            alliBattle.setLastSyncSnapTime(Time.nowLong());
            AllianceWarService.instance.updateDeclare(alliBattle);
        }
    }
}

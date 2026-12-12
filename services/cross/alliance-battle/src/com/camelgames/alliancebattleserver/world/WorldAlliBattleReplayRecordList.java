package com.camelgames.alliancebattleserver.world;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.alliancebattleserver.bean.AllianceWarReplayRecord;

public class WorldAlliBattleReplayRecordList extends WorldEntity {
    List<AllianceWarReplayRecord> recordList = new ArrayList<AllianceWarReplayRecord>();
    List<AllianceWarReplayRecord> removeList = new ArrayList<AllianceWarReplayRecord>();
    private ConcurrentSkipListSet<AllianceWarReplayRecord> sortSet = null;
    private long warId;

    @Override
    public void create() {
        super.create();
        this.sortSet = createRecordSortedSet();
        if (recordList != null)
            for (AllianceWarReplayRecord record : recordList) {
                this.sortSet.add(record);
            }
    }

    private ConcurrentSkipListSet<AllianceWarReplayRecord> createRecordSortedSet() {
        return new ConcurrentSkipListSet<AllianceWarReplayRecord>(new Comparator<AllianceWarReplayRecord>() {
            @Override
            public int compare(AllianceWarReplayRecord o1, AllianceWarReplayRecord o2) {
                if (o1.getTime() > o2.getTime()) {
                    return 1;
                } else if (o1.getTime() < o2.getTime()) {
                    return -1;
                } else {
                    return Long.compare(o1.getEntryObjectId(), o2.getEntryObjectId());
                }
            }
        });
    }

    public WorldAlliBattleReplayRecordList(long warId) {
        this.warId = warId;
        this.id = warId;
    }

    public long getWarId() {
        return warId;
    }

    public List<AllianceWarReplayRecord> getRecordList() {
        return recordList;
    }

    @Override
    protected WorldEntity copyTo() {
        WorldAlliBattleReplayRecordList newOne = new WorldAlliBattleReplayRecordList(this.warId);
        newOne.sortSet = this.sortSet;
        return newOne;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldAlliBattleReplayRecordList copy = (WorldAlliBattleReplayRecordList) entity;
        for (AllianceWarReplayRecord record : copy.recordList) {
            this.sortSet.add(record);
        }

        for (AllianceWarReplayRecord removeRecord : copy.removeList) {
            this.sortSet.remove(removeRecord);
        }
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public void addRecord(AllianceWarReplayRecord record) {
        this.recordList.add(record);
    }

    public void setRemoveList(List<AllianceWarReplayRecord> deleteRecords) {
        this.removeList = deleteRecords;
    }

    public List<AllianceWarReplayRecord> getRecordListByTime(long startTime, long endTime) {
        if (startTime >= endTime) {
            return new ArrayList<AllianceWarReplayRecord>();
        }

        AllianceWarReplayRecord beginRecord = new AllianceWarReplayRecord();
        beginRecord.setTime(startTime);
        AllianceWarReplayRecord endRecord = new AllianceWarReplayRecord();
        endRecord.setTime(endTime);
        return new ArrayList<AllianceWarReplayRecord>(sortSet.subSet(beginRecord, endRecord));

    }

    public void setRecordList(List<AllianceWarReplayRecord> recordList2) {
        if (recordList2 != null) {
            this.recordList.addAll(recordList2);
        }

    }

}

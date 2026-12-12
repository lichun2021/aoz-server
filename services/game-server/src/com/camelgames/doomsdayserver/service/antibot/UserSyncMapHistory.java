package com.camelgames.doomsdayserver.service.antibot;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * 玩家扫描地图的记录
 */
public class UserSyncMapHistory {
    private long userId;
    private int serverId;

    private LinkedList<SyncMapRecord> records = new LinkedList<>();

    private boolean scanConfirm = false; //是否确认进行了扫描    
    private String scanResultTxt = null;

    public static class SyncMapRecord {
        public int x, y;
        public long t;
        public long userId;

        public SyncMapRecord(int x, int y, long t) {
            this.x = x;
            this.y = y;
            this.t = t;
        }

        public SyncMapRecord(long userId, int x, int y, long t) {
            this(x, y, t);
            this.userId = userId;
        }

    }

    public UserSyncMapHistory(long userId, int serverId) {
        this.userId = userId;
        this.serverId = serverId;
    }

    public void addSyncMapRequest(SyncMapRecord r, int maxSize) {
        if (records.size() > 0) {
            SyncMapRecord lastRecord = records.getLast();
            if (r.x == lastRecord.x && r.y == lastRecord.y) {
                return; //连续发同一个坐标可能是客户端的bug
            }
        }
        records.addLast(r);
        while (records.size() > maxSize) {
            records.remove();
        }
    }

    public void addSyncMapRequest(int x, int y, long t, int maxSize) {
        if (records.size() > 0) {
            SyncMapRecord r = records.getLast();
            if (r.x == x && r.y == y) {
                return; //连续发同一个坐标可能是客户端的bug
            }
        }
        records.addLast(new SyncMapRecord(x, y, t));
        while (records.size() > maxSize) {
            records.remove();
        }
    }

    public long getUserId() {
        return userId;
    }

    public int getServerId() {
        return serverId;
    }

    public boolean isScanConfirm() {
        return scanConfirm;
    }

    public String getScanResultTxt() {
        return scanResultTxt;
    }

    public void setScanConfirmResult(String result) {
        this.scanConfirm = true;
        this.scanResultTxt = result;
    }

    public int size() {
        return records.size();
    }

    public List<SyncMapRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }

    public long getInterval() {
        if (records == null || this.records.size() == 0) {
            return -1;
        } else {
            return this.records.getLast().t - this.records.getFirst().t;
        }
    }

    public long getLastTime() {
        return !records.isEmpty() ? records.peekLast().t : -1;
    }

    @Override
    public String toString() {
        if (this.records == null || this.records.size() == 0) {
            return "empty record!";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("UserId:" + this.userId + ", targetServerId:" + this.serverId + ",size=" + records.size() + ",interval:"
                + (this.getInterval()) + ",scanConfirm:" + this.scanConfirm);
        if (this.scanConfirm) {
            sb.append(",scanResult:" + this.scanResultTxt);
        }
        return sb.toString();
    }
}

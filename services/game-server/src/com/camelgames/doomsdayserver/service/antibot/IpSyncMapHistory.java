package com.camelgames.doomsdayserver.service.antibot;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.service.antibot.UserSyncMapHistory.SyncMapRecord;

/**
 * 针对特定IP扫描地图的记录
 */
public class IpSyncMapHistory {
    private String ip;

    /**
     * key: userId
     */
    private ConcurrentHashMap<Long, UserSyncMapHistory> userScanRecordMap = new ConcurrentHashMap<Long, UserSyncMapHistory>();

    private LinkedList<SyncMapRecord> records = new LinkedList<>();


    private boolean scanConfirm = false; //是否确认进行了扫描
    private int dividend; //有规律的被除数
    private int xRemainder; //x坐标余数
    private int yRemainder; //y坐标余数
    private String scanResultTxt = null;


    public IpSyncMapHistory(String ip) {
        this.ip = ip;
    }

    public UserSyncMapHistory addSyncMapRequest(long userId, int serverId, int x, int y, long t, int maxCountPerIp, int maxCountPerUser) {
        if (records.size() > 0) {
            SyncMapRecord r = records.getLast();
            if (r.x == x && r.y == y) {
                return null; //连续发同一个坐标可能是客户端的bug
            }
        }
        SyncMapRecord r = new SyncMapRecord(userId, x, y, t);
        if (!this.scanConfirm) {
            records.addLast(r);
            while (records.size() > maxCountPerIp) {
                records.remove();
            }
        }
        UserSyncMapHistory userHistory = userScanRecordMap.computeIfAbsent(userId, k -> new UserSyncMapHistory(userId, serverId));
        if (!userHistory.isScanConfirm()) {
            userHistory.addSyncMapRequest(r, maxCountPerUser);
        }
        return userHistory;
    }

    public boolean isScanConfirm() {
        return scanConfirm;
    }

    public String getScanResultTxt() {
        return scanResultTxt;
    }

    public void setScanConfirmResult(String result, int dividend, int xRemainder, int yRemainder) {
        this.scanConfirm = true;
        this.scanResultTxt = result;
        this.dividend = dividend;
        this.xRemainder = xRemainder;
        this.yRemainder = yRemainder;
    }

    public int size() {
        return records.size();
    }

    public List<SyncMapRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }

    public Map<Long, UserSyncMapHistory> getUserScanRecordMap() {
        return Collections.unmodifiableMap(userScanRecordMap);
    }

    public long getInterval() {
        if (records == null || this.records.size() == 0) {
            return -1;
        } else {
            return this.records.getLast().t - this.records.getFirst().t;
        }
    }

    public long getFirstTime() {
        return !records.isEmpty() ? records.peekFirst().t : -1;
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
        sb.append("ip:" + this.ip + ",size=" + records.size() + ",interval:" + (this.getInterval())
                + ",scanConfirm:" + this.scanConfirm);
        if (this.scanConfirm) {
            sb.append(",scanResult:" + this.scanResultTxt);
            sb.append(",dividend:" + this.dividend).append(",xRemainder:" + this.xRemainder).append(",yRemainder:" + this.yRemainder);
        }
        return sb.toString();
    }

    public int getDividend() {
        return dividend;
    }

    public int getxRemainder() {
        return xRemainder;
    }

    public int getyRemainder() {
        return yRemainder;
    }

    public String getIp() {
        return ip;
    }

}

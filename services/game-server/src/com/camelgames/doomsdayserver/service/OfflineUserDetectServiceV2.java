package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserBindChannel;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class OfflineUserDetectServiceV2 {
    public static OfflineUserDetectServiceV2 instance;
    protected GameStorageManager storageManager;
    JdbcDBTool dbTool;

    private ConcurrentHashMap<Long, OfflineUserRecord> records = new ConcurrentHashMap<>();
    public static final int CONSECUTIVE_THRESHOLD = 4;

    public OfflineUserDetectServiceV2() {
        instance = this;
        ScheduleEventManager.instance.submitatFixedRate(new ScheduleEvent() {

            @Override
            public void exec() {
                if (Bootstrap.isStarted()) {
                    reset();
                }
            }
        }, Time.Day, Time.Day);
    }

    public void reset() {
        records.clear();
        LoggerService.debug("TDCheaterDetectServiceV2 clear all records!");
    }

    public void recordOnlineTime(long userId, int action, int time) {
        if (!WorldUserManager.getInstance().isLocalUser(userId)) {
            return;
        }
        OfflineUserRecord record = records.computeIfAbsent(userId, r -> new OfflineUserRecord());
        if (record.bCheater()) {
            return;
        }
        record.refreshOnline(new rpc(action, time));
    }

    public void recordRefreshToken(long userId) {
        if (!WorldUserManager.getInstance().isLocalUser(userId)) {
            return;
        }
        OfflineUserRecord record = records.computeIfAbsent(userId, r -> new OfflineUserRecord());
        if (record.bCheater()) {
            return;
        }
        record.refreshToken();
    }

    public void recordLogin(long userId) {
        if (!WorldUserManager.getInstance().isLocalUser(userId)) {
            return;
        }
        OfflineUserRecord record = records.computeIfAbsent(userId, r -> new OfflineUserRecord());
        if (record.bCheater()) {
            return;
        }
        record.loginCheck();
        if (record.bCheater()) {
            logOfflineUser(userId);
        }
    }

    private void logOfflineUser(long userId) {
        try {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            int cityLevel = user.getCityLevel();
            List<UserBindChannel> channels =  AccountService.instance.getBindChannel(userId);
            float paidAmount = PaymentService.instance.getPaidAmount(userId);
            boolean forbidden = false;
            String forbiddenStatus = "";
            if (ValveManager.instance.isOpenBanOfflineUser()) {
                if (cityLevel >= 20) {
                    forbiddenStatus = "没有进行自动封禁，玩家等级高";
                } else if (paidAmount >= 20) {
                    forbiddenStatus = "没有进行自动封禁,付费大于20";
                }
//                else if (channels.size() > 0) {
//                    forbiddenStatus = "没有进行自动封禁,有绑定渠道用户";
//                }
                else {
                    forbidden = true;
                    forbiddenStatus = "自动封禁";
                }
            } else {
                forbiddenStatus = "没有打开自动封禁开关";
            }
            if (forbidden) {
                String reason = "使用脱机脚本自动封禁V2_" + user.getName();
                BanService.instance.addGlobalBanForBot(userId, user.getFromServerId(), reason);
            }
            RewardLog log = new RewardLog(cityLevel, channels.size(), paidAmount > 0 ? 1 : 0, forbiddenStatus, String.valueOf(paidAmount));
            log.setLogName("offline_user_detect");
            RequestContext.addRewardLog(userId, log);
            LoggerService.debug("find offline client user! user={}, cityLevel={}, bind={}, paid={}", userId, cityLevel, channels.size(), paidAmount);
        } catch (Exception e) {
            LoggerService.error("log error", e);
        }
    }

    static class rpc {
        int action;
        int timestamp;

        public rpc(int action, int timestamp) {
            this.action = action;
            this.timestamp = timestamp;
        }
    }

    static class OfflineUserRecord {
        int lastSyncTime;
        int onlineTime;
        int successfulAuthCount;
        int consecutiveCheatingCount;

        rpc lastRPC;


        public boolean bCheater() {
            return consecutiveCheatingCount > OfflineUserDetectServiceV2.CONSECUTIVE_THRESHOLD;
        }

        public void refreshOnline(rpc rpc) {
            if (lastRPC != null) {
                onlineTime = onlineTime + (lastRPC.timestamp - lastSyncTime);
                lastSyncTime = lastRPC.timestamp;
            }
            lastRPC = rpc;
        }

        public void refreshToken() {
            successfulAuthCount++;
        }

        public void loginCheck() {
            int now = Time.nowInt();
            if (lastRPC != null && now - lastRPC.timestamp > 2) {
                onlineTime = onlineTime + (lastRPC.timestamp - lastSyncTime);
            }
            if (onlineTime >= ValveManager.instance.getRefreshNormalUserTime() * 60) {
                if (successfulAuthCount == 0) {
                    consecutiveCheatingCount++;
                } else {
                    consecutiveCheatingCount = 0;
                }
            }
            onlineTime = 0;
            lastSyncTime = now;
            lastRPC = null;
            successfulAuthCount = 0;
        }
    }
}

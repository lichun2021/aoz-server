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

public class OfflineUserDetectService {
    public static OfflineUserDetectService instance;
    protected GameStorageManager storageManager;
    JdbcDBTool dbTool;
    private ConcurrentHashMap<Long, OfflineUserRecord> records = new ConcurrentHashMap<>();

    public static final int THRESHOLD = 4;

    public OfflineUserDetectService() {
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
        LoggerService.debug("TDCheaterDetectService clear all records!");
    }

    public boolean addOfflineCheck(long userId) {
        OfflineUserRecord record = records.computeIfAbsent(userId, r -> new OfflineUserRecord());
        if (record.bOfflineUser()) {
            return true;
        }
        record.offlineCheck(userId);
        if (record.bOfflineUser()) {
            logOfflineUser(userId, record);
        }
        return record.bOfflineUser();
    }

    public void login(long userId) {
        OfflineUserRecord record = records.computeIfAbsent(userId, r -> new OfflineUserRecord());
        if (record.bOfflineUser()) {
            return;
        }
        record.login();
    }

    private void logOfflineUser(long userId, OfflineUserRecord record) {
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
                String reason = "使用脱机脚本自动封禁_" + user.getName();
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

    static class OfflineUserRecord {
        int offlineCount; // 连续未校验通过次数
        long timestamp; // 上一次校验未通过时间，间隔15分钟增加一次offlineCount
        int permissible = 0; // 单次检测中疑似作弊次数

        public boolean bOfflineUser() {
            return offlineCount >= OfflineUserDetectService.THRESHOLD;
        }

        public void offlineCheck(long userId) {
            long now = Time.nowLong();
            if (now - timestamp <= ValveManager.instance.getDetectNoramlUserTime() * Time.Minute) {
                return;
            }
            long timestamp = AccountService.instance.getNormalUserTokenTime(userId);
            if (now - timestamp > ValveManager.instance.getDetectNoramlUserTime() * Time.Minute) {
                permissible++;
                if (permissible >= 5) {
                    offlineCount++;
                    permissible = 0;
                    this.timestamp = now; // 进入下一次间隔时间的判断
                }
            } else {
                offlineCount = 0;
                permissible = 0;
                this.timestamp = now;
            }
            // 单次间隔时间内增加5次容错的机会，避免客户端消息时序问题导致误封
        }

        public void login() {
            offlineCount = 0;
            permissible = 0;
            this.timestamp = Time.nowLong();
        }
    }
}

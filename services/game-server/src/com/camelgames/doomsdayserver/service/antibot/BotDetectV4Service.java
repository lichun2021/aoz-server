package com.camelgames.doomsdayserver.service.antibot;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserBindChannel;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.BotDetectService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

// 脱机脚本，主要针对批量注册、快速升级的账号
public class BotDetectV4Service {

    public static BotDetectV4Service instance;
    protected GameStorageManager storageManager;
    JdbcDBTool dbTool;
    
    private final Map<Long, UserRecord> userRecords = Maps.newConcurrentMap();
    // 主城level从0开始
    private final int mainCityLevel = 7;
    // 已经记录过log的玩家
    private final Set<Long> recordedUserIds = Sets.newConcurrentHashSet();
    private long recordTime = 0;
    
    // 每10分钟统计一次
    public BotDetectV4Service() {
        instance = this;
        ScheduleEventManager.instance.submitatFixedRate(new ScheduleEvent() {

            @Override
            public void exec() {
                if (Bootstrap.isStarted()) {
                    processUserRecords();
                }
            }
        }, Time.Minute * 10, Time.Minute * 20);
    }

    public void processUserRecords() {

        if (recordedUserIds.size() > 500 || !Time.isSameDay(Time.nowLong(), recordTime)) {
            recordedUserIds.clear();
            recordTime = Time.nowLong();
        }
        // 脱机脚本参数 连续n次相同的时间差\连续n组相同的时间差\建筑操作次\是否开启封禁
        List<Integer> paramList = ValveManager.instance.getBotV4Params();
        if (paramList.isEmpty()) {
            return;
        }
        final long timeSameNum = paramList.size() > 0 ? paramList.get(0).longValue() : 4L;
        final int groupSameNum = paramList.size() > 1 ? paramList.get(1) : 3;
        final int buildOpCnt   = paramList.size() > 2 ? paramList.get(2) : 9;
        final boolean openBan  = paramList.size() > 3 && paramList.get(3) > 0;
        final int ipCountLimit = paramList.size() > 5 ? paramList.get(5) : 3;

        Comparator<UserRecord> comparator = Comparator.comparing(UserRecord::getLoginIp).thenComparingInt(UserRecord::getOptCnt).reversed().thenComparingInt((UserRecord::getOptDuration));
        List<UserRecord> userRecordList = this.userRecords.values().stream().sorted(comparator).collect(Collectors.toList());
        this.userRecords.clear();
        Map<String, Integer> ipAccountMap = Maps.newHashMap();
        userRecordList.forEach(l -> ipAccountMap.put(l.loginIp, ipAccountMap.getOrDefault(l.loginIp, 0) + 1));

        for (UserRecord userRecord : userRecordList) {
            int opCnt = userRecord.getOptCnt();
            if (opCnt < buildOpCnt) {
                continue;
            }
            long userId = userRecord.userId;
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            int cityLevel = worldUser != null ? worldUser.getCityLevel() : 0;
            String ip = userRecord.loginIp;
            //int ipAccount = ipAccountMap.getOrDefault(ip, 1);
            //int duration = userRecord.getOptDuration();
            boolean isBan = false;
            boolean logDb = false;
            boolean paid = PaymentService.instance.isPaid(userId);
            List<Long> timeList = userRecord.buildRecords.values().stream().sorted(Comparator.naturalOrder()).collect(Collectors.toList());
            List<Long> regularTime = findRegularTime(timeList, timeSameNum, groupSameNum);
            List<UserBindChannel> userBindChannels = AccountService.instance.getBindChannel(userId);
            String banStatus = "没有打开封禁开关";
            if (!regularTime.isEmpty()) {
                if (openBan) {
                    if (cityLevel >= 15) {
                        banStatus = "未自动封禁, 玩家等级高";
                    } else if (paid) {
                        banStatus = "未自动封禁, 付费用户";
                    } else if (userBindChannels.size() > 0) {
                        banStatus = "未自动封禁, 有绑定渠道";
                    } else {
                        Integer ipCount = ipAccountMap.getOrDefault(userRecord.getLoginIp(), 0);
                        if (ipCount >= ipCountLimit) {
                            isBan = openBan;
                            banStatus = "自动封禁";
                        } else {
                            banStatus = "未自动封禁, IP出现" + ipCount + "次";
                        }
                    }
                }
                if (!recordedUserIds.contains(userId)) {
                    logDb = true;
                    recordedUserIds.add(userId);
                }
            }
            if (isBan) {
                String reason = "升级建筑脚本号_" + worldUser.getName();
                BanService.instance.addGlobalBanForBot(userId, ConstantConfig.server_id, reason);
                // 封禁脚本号IP扫描大地图的行为
                //BotDetectService.instance.checkIp(ip);
                // 嫌疑账号，拉入扫描地图黑名单
                //BotDetectService.instance.addBlackUser(userId);
            }
            if (logDb) {
                String val1 = String.format("%s Pay %d", banStatus, paid ? 1 : 0);
                // 建筑操作频率
                String val2 = Arrays.toString(regularTime.toArray());
                RewardLog rewardLog = new RewardLog(opCnt, cityLevel, 0, val1, val2, ip);
                rewardLog.setLogName("autoUpgrade");
                RequestContext.addRewardLog(userId, rewardLog);
            }
            LoggerService.debug("BotDetectV4Service . user {} log={} city-level={} bind={} paid={} userRecord-size={} buildRecord-size={} time={}",
                    userId, logDb, cityLevel, userBindChannels.size(), paid, userRecordList.size(), userRecord.buildRecords.size(), Arrays.toString(regularTime.toArray()));
        }
    }

    private List<Long> findRegularTime(List<Long> timeList, final long timeSameNum, final int groupSameNum) {

        // 计算连续两次操作的时间差
        // 连续n次相同的时间差分为一组
        Map<Long, long[]> timeGroupMap = Maps.newHashMap();
        // 统计len组连续相同的时间差
        int len = 16;
        // 上一个时间
        long preTime = 0L;
        // 上一个时间差
        long preDiff = 0L;
        // 时间差分组的下标
        int idx = 0;
        for (Long time : timeList) {
            if (time == null) {
                continue;
            }
            if (preTime == 0) {
                preTime = time;
                continue;
            }
            long diff = Math.round((time - preTime) * 1.0d / 100.0d);
            if (diff >= 100L) {
                // 跳过间隔10s以上的操作
                preTime = time;
                preDiff = diff;
                continue;
            }
            long[] group = timeGroupMap.get(diff);
            if (group == null) {
                group = new long[len];
                timeGroupMap.put(diff, group);
                Arrays.fill(group, 0L);
                idx = 0;
            } else {
                if (preDiff != diff) {
                    idx = nextIdx(group);
                }
            }
            preTime = time;
            preDiff = diff;
            group[idx] += 1L;
        }
        List<Long> suspiciousTime = Lists.newArrayList();
        for (Map.Entry<Long, long[]> group : timeGroupMap.entrySet()) {
            int count = 0;
            for (long times : group.getValue()) {
                if (times >= timeSameNum && ++count >= groupSameNum) {
                    suspiciousTime.add(group.getKey());
                    suspiciousTime.addAll(Arrays.stream(group.getValue()).boxed().collect(Collectors.toList()));
                    break;
                }
            }
        }
        return suspiciousTime;
    }

    private static int nextIdx(long[] group) {
        int i = 0;
        for (long cnt : group) {
            if (cnt > 0L) {
                i++;
            } else {
                break;
            }
        }
        return Math.min(i, group.length - 1);
    }

    // 移除2小时前的记录
    private void removeTimeoutRecord(int buildDuration) {
        List<Long> emptyUserRec = Lists.newArrayList();
        int count = 0;
        for (UserRecord userRec : this.userRecords.values()) {
            Map<String, Long> buildRecords = userRec.buildRecords;
            for (Map.Entry<String, Long> buildRec : buildRecords.entrySet()) {
                if (buildRec.getValue() + buildDuration * 2L < Time.nowLong()) {
                    userRec.buildRecords.remove(buildRec.getKey());
                    count++;
                }
            }
            if (userRec.buildRecords.isEmpty()) {
                emptyUserRec.add(userRec.userId);
            }
        }
        for (Long userId : emptyUserRec) {
            this.userRecords.remove(userId);
            LoggerService.debug("BotDetectV4Service remove user {} timeout record. count {}.", userId, count);
        }
    }

    public void record(long userId, int gid, int buildLevel, int pos) {
        if (ValveManager.instance.getBotV4Params().isEmpty()) {
            return;
        }
        int mainCityLevelLimit = ValveManager.instance.getBotV4Params().size() > 4 ? ValveManager.instance.getBotV4Params().get(4) : this.mainCityLevel;
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser.getCityLevel() >= mainCityLevelLimit) {
            return;
        }
        UserRecord userRecord = this.userRecords.computeIfAbsent(userId, l -> new UserRecord(l, worldUser.getLoginIp()));
        userRecord.record(gid, buildLevel, pos);
    }

    private static class UserRecord {
        private final long userId;
        private final Map<String, Long> buildRecords = Maps.newConcurrentMap();
        private final String loginIp;

        public UserRecord(long userId, String ip) {
            this.userId = userId;
            this.loginIp = ip;
        }

        /**
         * log
         * 
         * @param gid 建筑gid
         * @param level 建筑等级
         * @param pos 建筑位置id
         */
        public void record(int gid, int level, int pos) {
            String key = String.format("%s_%s_%s", gid, pos, level);
            this.buildRecords.put(key, Time.nowLong());
        }

        public String getLoginIp() {
            return this.loginIp;
        }

        public int getOptDuration() {
            long startBuildOpTime = this.buildRecords.values().stream().min(Long::compare).orElse(0L);
            long endBuildOpTime = this.buildRecords.values().stream().max(Long::compare).orElse(99999999L);
            return (int) (endBuildOpTime - startBuildOpTime);
        }

        public int getOptCnt() {
            return this.buildRecords.size();
        }
    }
}


package com.camelgames.doomsdayserver.service.antibot;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.BotDetectService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.antibot.UserSyncMapHistory.SyncMapRecord;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class BotDetectV2Service {
    public static BotDetectV2Service instance;
    protected GameStorageManager storageManager;
    JdbcDBTool dbTool;

    /**
     * 缓存更新时间
     * 
     * key: userId + serverId
     * 
     * value: ScanMapRecord
     */
    private ConcurrentHashMap<Long, UserSyncMapHistory> scanRecords = new ConcurrentHashMap<Long, UserSyncMapHistory>();

    public BotDetectV2Service() {
        instance = this;
        ScheduleEventManager.instance.submitatFixedRate(new ScheduleEvent() {

            @Override
            public void exec() {
                if (Bootstrap.isStarted()) {
                    reset();
                }
            }
        }, Time.Day, Time.Day);

        ScheduleEventManager.instance.submitatFixedRate(new ScheduleEvent() {
            @Override
            public void exec() {
                if (Bootstrap.isStarted()) {
                    clearOldRecords();
                }
            }
        }, Time.Minute * 5, Time.Minute * 5);

    }

    public void reset() {
        scanRecords.clear();
        LoggerService.debug("reset scan bot status, clear all records!");
    }

    public void clearOldRecords() {
        long lastTime = System.currentTimeMillis() - 5 * Time.Minute;
        List<Long> oldUsers = scanRecords.entrySet().stream().filter(e -> !e.getValue().isScanConfirm() && e.getValue().getLastTime() < lastTime)
                .map(e -> e.getKey())
                .collect(Collectors.toList());
        for (long userId : oldUsers) {
            scanRecords.remove(userId);
        }
        LoggerService.debug("clearOldSyncMapRecords, clear old user count={}, remain user count {}", oldUsers.size(), scanRecords.size());
    }

    /**
     * 在某些特定场景下玩家可能出现访问坐标重复的情况，例如A、B、A、B模式，不确认脚本特征还是某些客户端实现的问题
     * 暂时先把序列里面有一定重复坐标的排除
     * 
     * @param records
     * @return
     */
    private static boolean checkDuplicate(List<SyncMapRecord> records) {
        Set<Long> set = new HashSet<>();
        int maxCount = records.size() / 3;
        int duplicateCount = 0;
        for (SyncMapRecord r : records) {
            long id = r.x * 10000 + r.y;
            if (set.contains(id)) {
                duplicateCount++;
                if (duplicateCount > maxCount) {
                    return true;
                }
            } else {
                set.add(id);
            }
        }
        return false;
    }

    private static void checkSyncMapHistory(UserSyncMapHistory history, int count) {
        int intervalTime = SystemConfigService.instance.getScanBotV2TimeInterval();

        if (history.getInterval() == -1 || history.getInterval() > intervalTime * history.size()) {
            return;
        }
        int startNumber = 10;
        int endNumber = 29;

        List<SyncMapRecord> records = history.getRecords();
        if (records.size() > count && count > 1) {
            records = records.subList(records.size() - count, records.size());
        }

        for (int dividend = startNumber; dividend <= endNumber; dividend++) {
            if (dividend >= startNumber * 2 && dividend % 2 == 0) {
                continue; //当前设计要求余数完全相同，例如坐标对24的余数完全相同，那么对12的余数肯定也相同，避免不必要计算
            }
            Map<Integer, Integer> xRemainderMap = new HashMap<Integer, Integer>();
            Map<Integer, Integer> yRemainderMap = new HashMap<>();
            boolean find = true;
            for (SyncMapRecord r : records) {
                addRemainder(xRemainderMap, r.x % dividend);
                addRemainder(yRemainderMap, r.y % dividend);
                if (xRemainderMap.size() > 1 || yRemainderMap.size() > 1) {
                    find = false;
                    break;
                }
            }
            if (find) {
                if (checkDuplicate(records)) {
                    break;
                }
                String result = "余数:" + dividend + " x:" + JsonUtils.toString(xRemainderMap) + " y:" + JsonUtils.toString(yRemainderMap);
                result += " 坐标:";
                for (SyncMapRecord r : records) {
                    result += r.x + "," + r.y + ";";
                }
                history.setScanConfirmResult(result);
                break;
            }
        }
    }

    private static void addRemainder(Map<Integer, Integer> m, int remainder) {
        m.put(remainder, m.getOrDefault(remainder, 0) + 1);
    }

    private void doForbidden(long userId, int serverId, UserSyncMapHistory r) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        int cityLevel = user.getCityLevel();

        String forbiddenStatus = "";
        boolean forbidden = false;
        int scanTime = (int) r.getInterval();
        int scanCount = r.size();

        if (SystemConfigService.instance.isScanBotV2AutoForbidden()) {
            if (cityLevel >= BotDetectService.CITY_LEVEL_THRESHOLD) {
                forbiddenStatus = "没有进行自动封禁，玩家等级高";
            } else if (PaymentService.instance.isPaid(userId)) {
                forbiddenStatus = "没有进行自动封禁,付费用户";
            } else {
                forbidden = true;
                forbiddenStatus = "自动封禁";
            }
        } else {
            forbiddenStatus = "没有打开自动封禁开关";
        }
        if (forbidden) {
            BanService.instance.addGlobalBanForBot(userId, user.getName(), user.getFromServerId());
        }
        RewardLog log = new RewardLog(scanTime, cityLevel, scanCount, "目标服务器" + serverId, forbiddenStatus, r.getScanResultTxt());
        log.setLogName("bot_scan_detect");
        RequestContext.addRewardLog(userId, log);
        LoggerService.debug("find scan map bot!user={}, scanServer={}, cityLevel={}, scanTime={}, scanCount={}, forbiddenStatus={}, scanResultTxt={}", userId,
                serverId, cityLevel, scanTime, scanCount, forbiddenStatus, r.getScanResultTxt());
    }

    private static long generateKey(long userId, int serverId) {
        return userId * 10000 + serverId;
    }

    public boolean addSyncMapRecord(long userId, int serverId, int x, int y) {
        if (SystemConfigService.instance.getScanBotV2TimeInterval() == 0) {
            return false;
        }
        long key = generateKey(userId, serverId);
        UserSyncMapHistory r = scanRecords.computeIfAbsent(key, k -> new UserSyncMapHistory(userId, serverId));
        synchronized (r) {
            if (!r.isScanConfirm()) {
                long currentTime = System.currentTimeMillis();
                int maxCount = SystemConfigService.instance.getScanBotV2CountThreshold();
                r.addSyncMapRequest(x, y, currentTime, maxCount);
                if (r.size() == maxCount) {
                    checkSyncMapHistory(r, maxCount);
                } else {
                    WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
                    int lowLevelSpecialCount = 5;
                    if (worldUser != null && worldUser.getCityLevel() == 0 && r.size() >= lowLevelSpecialCount) { //玩家脚本的一种特例，直接用1级小号，跳过引导去扫描地图,正常访问地图至少是2级
                        checkSyncMapHistory(r, lowLevelSpecialCount);
                    }
                }
                if (r.isScanConfirm()) {
                    try {
                        doForbidden(userId, serverId, r);
                    } catch (Exception e) {
                        LoggerService.error("forbidden error!", e);
                    }
                }
            }
            return r.isScanConfirm();
        }
    }

    public UserSyncMapHistory testGetUserRecord(long userId, int serverId) {
        return scanRecords.get(generateKey(userId, serverId));
    }
}

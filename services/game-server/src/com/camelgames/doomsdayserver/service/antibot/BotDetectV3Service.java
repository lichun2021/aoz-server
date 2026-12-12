package com.camelgames.doomsdayserver.service.antibot;

import com.alipay.api.internal.util.StringUtils;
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
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.antibot.UserSyncMapHistory.SyncMapRecord;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

public class BotDetectV3Service {
    public static BotDetectV3Service instance;
    protected GameStorageManager storageManager;
    JdbcDBTool dbTool;

    /**
     * 
     * key: ip
     * 
     * value: IpSyncMapHistory
     */
    private ConcurrentHashMap<String, IpSyncMapHistory> ipScanRecordMap = new ConcurrentHashMap<String, IpSyncMapHistory>();

    private static final int SERVER_OPEN_TIME = 60 * Time.DailyTime;
    private static final int NEW_SERVER_CITY_LEVEL = 15;
    private static final int OLD_SERVER_CITY_LEVEL = 21;
    private static final float PAID_AMOUNT = 50.0f;


    public BotDetectV3Service() {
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
        ipScanRecordMap.clear();
        LoggerService.debug("BotDetectV3Service reset scan bot status, clear all records!");
    }

    public void clearOldRecords() {
        long lastTime = System.currentTimeMillis() - 5 * Time.Minute;
        List<String> oldIps = ipScanRecordMap.entrySet().stream().filter(e -> !e.getValue().isScanConfirm() && e.getValue().getLastTime() < lastTime)
                .map(e -> e.getKey())
                .collect(Collectors.toList());
        for (String oldIp : oldIps) {
            ipScanRecordMap.remove(oldIp);
        }
        LoggerService.debug("BotDetectV3Service clearOldSyncMapRecords, clear old ip count={}, remain ip count {}", oldIps.size(), ipScanRecordMap.size());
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

    private static void checkSyncMapHistory(IpSyncMapHistory history, int count) {
        int intervalTime = SystemConfigService.instance.getScanBotV3TimeInterval();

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
                history.setScanConfirmResult(result, dividend, xRemainderMap.keySet().iterator().next(), yRemainderMap.keySet().iterator().next());
                break;
            }
        }
    }

    private static void addRemainder(Map<Integer, Integer> m, int remainder) {
        m.put(remainder, m.getOrDefault(remainder, 0) + 1);
    }

    private boolean doForbidden(UserSyncMapHistory userHistory, String ip) {
        long userId = userHistory.getUserId();
        List<SyncMapRecord> records = userHistory.getRecords();
        userHistory
                .setScanConfirmResult("基于IP确认bot, ip=" + ip + ", 坐标" + records.stream().map(r -> "(" + r.x + "," + r.y + ")").collect(Collectors.joining(",")));
        int serverId = userHistory.getServerId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        int cityLevel = user.getCityLevel();

        String forbiddenStatus = "";
        boolean forbidden = false;
        int scanTime = (int) userHistory.getInterval();
        int scanCount = userHistory.size();

        if (SystemConfigService.instance.isScanBotV3AutoForbidden()) {
            int openTime = Time.nowInt() - ActivityConfManager.instance.getServerLoopOpenTime();
            if ((openTime <= SERVER_OPEN_TIME && cityLevel >= BotDetectService.CITY_LEVEL_THRESHOLD) || (openTime > SERVER_OPEN_TIME && cityLevel >= BotDetectService.CITY_LEVEL_THRESHOLD)) {
                forbiddenStatus = "没有进行自动封禁，玩家等级高";
            } else if (PaymentService.instance.getPaidAmount(userId) >= PAID_AMOUNT) {
                forbiddenStatus = "没有进行自动封禁,付费用户,付费大于" + PAID_AMOUNT;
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
        RewardLog log = new RewardLog(scanTime, cityLevel, scanCount, "目标服务器" + serverId, forbiddenStatus, userHistory.getScanResultTxt());
        log.setLogName("bot_scan_detect");
        RequestContext.addRewardLog(userId, log);
        LoggerService.debug(
                "BotDetectV3Service find scan map bot!ip={}, user={}, scanServer={}, cityLevel={}, scanTime={}, scanCount={}, forbiddenStatus={}, scanResultTxt={}",
                ip, userId, serverId, cityLevel, scanTime, scanCount, forbiddenStatus, userHistory.getScanResultTxt());
        return forbidden;
    }

    private boolean doEmptyResult(UserSyncMapHistory userHistory, IpSyncMapHistory ipHistory) {
        long userId = userHistory.getUserId();
        List<SyncMapRecord> records = userHistory.getRecords();
        String ip = ipHistory.getIp();
        String resultTxt = "基于IP怀疑bot，返回空结果 ip=" + ip + ",被除数=" + ipHistory.getDividend() + ",x余数=" + ipHistory.getxRemainder()
                + ",y余数=" + ipHistory.getyRemainder() + ",坐标 :" + records.stream().map(r -> "(" + r.x + "," + r.y + ")").collect(Collectors.joining(","));
        int serverId = userHistory.getServerId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        int cityLevel = user.getCityLevel();

        String forbiddenStatus = "";
        boolean forbidden = false;
        int scanTime = (int) userHistory.getInterval();
        int scanCount = userHistory.size();

        if (SystemConfigService.instance.isScanBotV3AutoForbidden()) {

            int openTime = Time.nowInt() - ActivityConfManager.instance.getServerLoopOpenTime();
            if ((openTime <= SERVER_OPEN_TIME && cityLevel >= BotDetectService.CITY_LEVEL_THRESHOLD) || (openTime > SERVER_OPEN_TIME && cityLevel >= BotDetectService.CITY_LEVEL_THRESHOLD)) {
                forbiddenStatus = "没有进行清空结果，玩家等级高";
            } else if (PaymentService.instance.getPaidAmount(userId) >= PAID_AMOUNT) {
                forbiddenStatus = "没有进行清空结果,付费用户,付费大于" + PAID_AMOUNT;
            } else {
                forbidden = true;
                forbiddenStatus = "自动清空结果";
            }
        } else {
            forbiddenStatus = "没有打开自动清空结果开关";
        }
        RewardLog log = new RewardLog(scanTime, cityLevel, scanCount, "目标服务器" + serverId, forbiddenStatus, resultTxt);
        log.setLogName("bot_scan_detect");
        RequestContext.addRewardLog(userId, log);
        LoggerService.debug(
                "BotDetectV3Service find scan map bot and empty result!ip={},user={}, scanServer={}, cityLevel={}, scanTime={}, scanCount={}, forbiddenStatus={}, scanResultTxt={}",
                ip, userId, serverId, cityLevel, scanTime, scanCount, forbiddenStatus, resultTxt);
        return forbidden;
    }

    private boolean checkUserHistory(UserSyncMapHistory userHistory, IpSyncMapHistory ipHistory) {
        int intervalTime = SystemConfigService.instance.getScanBotV3TimeInterval();

        if (userHistory.getInterval() == -1 || userHistory.getInterval() > intervalTime * userHistory.size()) {
            return false;
        }

        List<SyncMapRecord> records = userHistory.getRecords();
        int dividend = ipHistory.getDividend();
        if (dividend == 0) {
            return false;
        }
        int xRemainder = ipHistory.getxRemainder();
        int yRemainder = ipHistory.getyRemainder();
        for (SyncMapRecord r : records) {
            if (r.x % dividend != xRemainder || r.y % dividend != yRemainder) {
                return false;
            }
        }
        return true;
    }

    private boolean checkPos(int x, int y, IpSyncMapHistory ipHistory) {
        int dividend = ipHistory.getDividend();
        if (dividend == 0) {
            return false;
        }
        int xRemainder = ipHistory.getxRemainder();
        int yRemainder = ipHistory.getyRemainder();
        return x % dividend == xRemainder && y % dividend == yRemainder;
    }

    public void addSyncMapRecord(long userId, int serverId, int x, int y, AtomicBoolean scanConfirm, AtomicBoolean emptyResult) {
        scanConfirm.set(false);
        emptyResult.set(false);
        if (SystemConfigService.instance.getScanBotV3TimeInterval() == 0) {
            return;
        }
        String ip = WorldUserManager.getInstance().getLoginIp(userId);
        if (StringUtils.isEmpty(ip)) {
            LoggerService.debug("BotDetectV3 can not find user ip! user id={}", userId);
            return;
        }

        IpSyncMapHistory r = ipScanRecordMap.computeIfAbsent(ip, k -> new IpSyncMapHistory(ip));
        synchronized (r) {
            long currentTime = System.currentTimeMillis();
            int maxCountPerIp = SystemConfigService.instance.getScanBotV3CountPerIpThreshold();
            int maxCountPerUser = SystemConfigService.instance.getScanBotV3CountPerUserThreshold();
            if (!r.isScanConfirm()) {
                r.addSyncMapRequest(userId, serverId, x, y, currentTime, maxCountPerIp, maxCountPerUser);
                if (r.size() == maxCountPerIp) {
                    checkSyncMapHistory(r, maxCountPerIp);
                }
                if (r.isScanConfirm()) {
                    try {
                        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                        RewardLog log = new RewardLog((int) r.getInterval(), wu != null ? wu.getCityLevel() : 0, r.size(), "目标服务器" + serverId, "发现非法IP" + ip, r.getScanResultTxt());
                        log.setLogName("bot_scan_detect");
                        RequestContext.addRewardLog(userId, log);
                        LoggerService.debug(
                                "BotDetectV3Service find scan map bot!user={}, scanServer={}, ip={}, scanTime={}, scanCount={}, scanResultTxt={}", userId,
                                serverId, ip, r.getInterval(), r.size(), r.getScanResultTxt());

                        for (UserSyncMapHistory userHistory : r.getUserScanRecordMap().values()) {
                            if (!userHistory.isScanConfirm()) {
                                if (userHistory.size() >= maxCountPerUser && checkUserHistory(userHistory, r)) {
                                    boolean userForbidden = doForbidden(userHistory, r.getIp());
                                    if (userHistory.getUserId() == userId) {
                                        if (userForbidden) {
                                            emptyResult.set(true);
                                        }
                                    }
                                    scanConfirm.set(true);
                                }
                            }
                        }
                    } catch (Exception e) {
                        LoggerService.error("forbidden error!", e);
                    }
                }
            } else {
                UserSyncMapHistory currentUserHistory = r.addSyncMapRequest(userId, serverId, x, y, currentTime, maxCountPerIp, maxCountPerUser);
                if (currentUserHistory != null && !currentUserHistory.isScanConfirm()) {
                    try {
                        if (currentUserHistory.size() >= maxCountPerUser) {
                            if (checkUserHistory(currentUserHistory, r)) {
                                boolean userForbidden = doForbidden(currentUserHistory, r.getIp());
                                if (userForbidden) {
                                    emptyResult.set(true);
                                }
                                scanConfirm.set(true);
                            }
                        }
                        if (!scanConfirm.get()) {
                            if (checkPos(x, y, r)) { //登录ip怀疑是非法IP，坐标行为符合封禁规律，需要把返回结果设置为空
                                emptyResult.set(doEmptyResult(currentUserHistory, r));
                                scanConfirm.set(false);
                            }
                        }
                    } catch (Exception e) {
                        LoggerService.error("forbidden error!", e);
                    }
                }
            }
        }
    }

    public Map<String, IpSyncMapHistory> debugGetIpScanRecordMap() {
        return Collections.unmodifiableMap(ipScanRecordMap);
    }

}

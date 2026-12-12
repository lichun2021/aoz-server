package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class BotDetectService {
    public static BotDetectService instance;
    protected GameStorageManager storageManager;
    JdbcDBTool dbTool;
    public static int CITY_LEVEL_THRESHOLD = 22;

    /**
     * 缓存更新时间
     * 
     * key: userId + serverId
     * 
     * value: ScanMapRecord
     */
    private ConcurrentHashMap<Long, UserScanRecord> scanRecords = new ConcurrentHashMap<Long, BotDetectService.UserScanRecord>();

    private Map<String, Long> banIp = new ConcurrentHashMap<>();

    private Set<Long> blackUsers = Sets.newConcurrentHashSet();

    public BotDetectService() {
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
        scanRecords.clear();
        LoggerService.debug("BotDetectService.reset , reset scan bot status.");
    }

    public boolean addSyncMapRecord(long userId, int serverId, int x, int y) {
        if (SystemConfigService.instance.getScanBotTimeInterval() == 0) {
            return false;
        }
        long key = userId * 10000 + serverId;
        UserScanRecord r = scanRecords.computeIfAbsent(key, k -> new UserScanRecord());
        if (!r.scanConfirm) {
            long currentTime = System.currentTimeMillis();
            r.addOperation(currentTime, x, y);
            if (r.scanConfirm) {
                try {
                    WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                    int cityLevel = user.getCityLevel();
                    int scanTime = (int) (currentTime - r.suspectStartTime);
                    int scanCount = r.suspectScanCount;
                    int delta = r.getSuspectDelta();

                    String forbiddenStatus = "";
                    boolean forbidden = false;

                    if (SystemConfigService.instance.isScanBotAutoForbidden()) {
                        if (cityLevel >= CITY_LEVEL_THRESHOLD) {
                            forbiddenStatus = "没有进行自动封禁，玩家等级高";
                        } else if (PaymentService.instance.isPaid(userId)) {
                            forbiddenStatus = "没有进行自动封禁,付费用户";
                        } else if (delta <= 0) {
                            if (cityLevel < 8) {
                                forbiddenStatus = "低等级账号delta无规律 扫描过快行自动封禁";
                                forbidden = true;
                            } else {
                                forbiddenStatus = "高等级账号坐标变化delta没有发现规律";
                            }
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
                    RewardLog log = new RewardLog(scanTime, cityLevel, scanCount, "发现地图扫描机器人", new Integer(delta).toString(), forbiddenStatus);
                    log.setLogName("bot_scan_detect");
                    RequestContext.addRewardLog(userId, log);
                    LoggerService.debug("find scan map bot!user={}, scanServer={}, cityLevel={}, scanTime={}, scanCount={}, delta={}, forbiden={}", userId,
                            serverId, cityLevel, scanTime, scanCount, delta, forbidden);
                } catch (Exception e) {
                    LoggerService.error("log error", e);
                }
            }
        }
        return r.scanConfirm;
    }

    static class UserScanRecord {
        long lastT = 0; //上一次查看地图的时间
        int lastX, lastY;

        boolean suspect = false; //当前是否处于被怀疑的情况
        int suspectScanCount = 0; //怀疑阶段的时候已经进行了多少次扫描
        boolean scanConfirm = false; //是否确认进行了扫描

        long suspectStartTime = 0;

        /**
         * key: 相邻两次访问的x、y差值
         * 
         * value： 在suspect状态下出现的次数
         */
        Map<Integer, Integer> suspectDeltaMap = new HashMap<Integer, Integer>();

        public void addOperation(long t, int x, int y) {
            if (lastX == x && lastY == y) { //可能是因为网络问题导致的数据重发
                return;
            }
            if (scanConfirm) {
                return;
            }

            int timeInterval = SystemConfigService.instance.getScanBotTimeInterval();
            if (suspect) {
                int countThreshold = SystemConfigService.instance.getScanBotCountThreshold();
                long maxSuspectTime = ((long) timeInterval) * countThreshold;
                if (t - suspectStartTime > maxSuspectTime) {
                    suspectScanCount = 0;
                    suspect = false;
                    suspectDeltaMap.clear();
                } else {
                    suspectScanCount++;
                    computeSuspectDelta(x, y);
                    if (suspectScanCount >= countThreshold) {
                        scanConfirm = true;
                    }
                }
            } else if (t - lastT <= timeInterval) {
                suspect = true;
                suspectScanCount = 2;
                suspectStartTime = lastT;
                computeSuspectDelta(x, y);
            }
            lastT = t;
            lastX = x;
            lastY = y;
        }

        /*
         * 如果玩家连续两次syncMapData的坐标变化有一定比例符合固定步长的规律
         * 就返回这个固定变化步长
         */
        public int getSuspectDelta() {
            if (!this.scanConfirm) {
                return -1;
            }
            for (Entry<Integer, Integer> entry : this.suspectDeltaMap.entrySet()) {
                int delta = entry.getKey();
                int count = entry.getValue();
                if (count * 1.0d / this.suspectScanCount >= 0.75d) {
                    return delta;
                }
            }
            return -1;
        }

        /**
         * 针对地图扫描脚本的一种模式做的分析，某一些脚本每次的坐标脚本，x和y有一个不变，另外一个变化固定长度
         * 
         * @param x
         * @param y
         */
        private void computeSuspectDelta(int x, int y) {
            int deltaX = Math.abs(x - lastX);
            int deltaY = Math.abs(y - lastY);
            int delta = -1;
            if (deltaX == 0 || deltaY == 0) {
                delta = deltaX + deltaY;
            }
            this.suspectDeltaMap.put(delta, this.suspectDeltaMap.getOrDefault(delta, 0) + 1);
        }

    }
    
    // IP审查，扫描账号IP，暂停两小时向当前IP发送大地图消息
    public void checkIp(String ip) {
        if (StringUtils.isNotBlank(ip) && !banIp.containsKey(ip)) {
            banIp.put(ip, Time.nowLong() + ValveManager.instance.getBanIpDuration() * Time.Hour);
            LoggerService.debug("BotDetectService BanIp ip={} endTime={}", ip, Time.nowLong() + ValveManager.instance.getBanIpDuration() * Time.Hour);
        }
    }

    public void addBlackUser(long userId) {
        this.blackUsers.add(userId);

        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        String ip = worldUser != null ? worldUser.getLoginIp() : "null";
        LoggerService.debug("BotDetectService blackUser user={} ip={}", userId, ip);
    }

    // IP审查，若IP被封，发送空消息
    public boolean isReturnVoidResponse(long userId) {

        WorldUser worldUser = WorldUserManager.getInstance().get(userId);
        String loginIp = worldUser.getLoginIp();

        if (worldUser.getCityLevel() <= 1) {
            return true;
        }

        if (this.blackUsers.contains(userId)) {
            return true;
        }

        if (StringUtils.isBlank(loginIp)) {
            return false;
        }

        return banIp.containsKey(loginIp) && banIp.get(loginIp) >= Time.nowLong();
    }
}

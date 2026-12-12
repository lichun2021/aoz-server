package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.TickerNotice;
import com.camelgames.doomsdayserver.bean.TickerNoticeConf;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.utils.LocaleUtil;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.PriorityBlockingQueue;

public class TickerNoticeService {
    private static final int killMonsterTickerMaxLevel = 24;
    final static int noticeSize = 30;
    // 活动通知次数
    int[] activitytimes = new int[]{21600, 14400, 7200,};
    GameStorageManager storageManager;
    public static TickerNoticeService instance;
    private final JdbcDBTool activityDbTool = GameStorageManager.getInstance().getActivityDBTool();
    private final PriorityBlockingQueue<ViewTicker> noticQueue = new PriorityBlockingQueue<ViewTicker>(noticeSize);
    private boolean activityInit = false;
    private static final int killMonsterCount = 20;
    private static final int killMonsterTickerLevel = 9;

    CopyOnWriteArrayList<TickerNoticeConf> systemNotificationList = new CopyOnWriteArrayList<TickerNoticeConf>();

    public TickerNoticeService() {
        instance = this;
    }

    public void create(TickerNotice notificationData) {
        storageManager.create(notificationData);
    }

    public void update(TickerNotice notificationData) {
        storageManager.update(notificationData);
    }

    public void delete(TickerNotice notificationData) {
        storageManager.delete(notificationData);

    }

    public List<TickerNotice> getNotificationDatas(long id) {
        return this.storageManager.query(TickerNotice.class, id);
    }

    public TickerNotice getActivityStartNotificationData(long activityId) {
        List<TickerNotice> dataList = getNotificationDatas(activityId);
        for (TickerNotice data : dataList) {
            if (data.getTargetId() == activityId && data.isActivityStartNotification()) {
                return data;
            }
        }
        return null;
    }

    public TickerNotice getActivityEndNotificationData(long activityId) {
        List<TickerNotice> dataList = getNotificationDatas(activityId);
        for (TickerNotice data : dataList) {
            if (data.getTargetId() == activityId && data.isActivityEndNotification()) {
                return data;
            }
        }
        return null;
    }

    public TickerNotice getSystemTickerNotificationData(long notificationId) {
        List<TickerNotice> dataList = getNotificationDatas(notificationId);
        for (TickerNotice data : dataList) {
            if (data.getTargetId() == notificationId && data.isSystemNotification()) {
                return data;
            }
        }
        return null;
    }

    public void addIncityWarTicker(String userName1, String userName2, String userName3) {
        try {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.InCityWarTicker.id();
            ticker.value1 = userName1;
            ticker.value2 = userName2;
            ticker.value3 = userName3;
            addToNoticeTail(ticker);
        } catch (Exception e) {
            LoggerService.error("add incitywar notice error.", e);
        }
    }

    public void addDungeonExplorerBroadcast(String userName1, String userName2, String userName3) {
        try {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.DungeonExplorerBroadcast.id();
            ticker.value1 = userName1;
            ticker.value2 = userName2;
            ticker.value3 = userName3;
            addToNoticeTail(ticker);
        } catch (Exception e) {
            LoggerService.error("add dungeon explorer notice error.", e);
        }
    }

    public void addTeamRacingUserScoreListBroadcast(List<String> userNameList) {
        try {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.TeamRacingActivityNotice.id();
            ticker.value1 = userNameList.get(0);
            ticker.value2 = userNameList.get(1);
            ticker.value3 = userNameList.get(2);
            ticker.value4 = userNameList.get(3);
            ticker.value5 = userNameList.get(4);
            addToNoticeTail(ticker);
        } catch (Exception e) {
            LoggerService.error("add TeamRacingActivityNotice notice error.", e);
        }
    }

    public void addTeamRacingPrepareTicker(String remainSeconds) {
        try {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.TeamRacingPrepar.id();
            ticker.value1 = remainSeconds;
            addToNoticeTail(ticker);
        } catch (Exception e) {
            LoggerService.error("add team racing prepare notice error.", e);
        }
    }

    public void addKillMonsterNotice(String userName, int monsLevel, int monsterGid) {
        try {
            if (monsLevel >= killMonsterTickerLevel) {
                long count = NpcService.instance.getMonsterLevelCount(monsLevel);
                if (count + 1 < killMonsterCount) {
                    ViewTicker ticker = new ViewTicker();
                    ticker.type = TickerNoticeType.KillMonster.id();
                    ticker.value1 = userName;
                    ticker.value2 = String.valueOf(monsLevel + 1);
                    ticker.value3 = String.valueOf(count + 1);
                    SystemConfigService.instance.addKillMonsterTickerCount(monsLevel);
                    addToNoticeTail(ticker);
                } else if (count + 1 == killMonsterCount && monsLevel < killMonsterTickerMaxLevel) {
                    ViewTicker ticker = new ViewTicker();
                    ticker.type = TickerNoticeType.MonsterOpen.id();
                    ticker.value1 = String.valueOf(killMonsterCount);
                    ticker.value2 = String.valueOf(monsLevel + 1);
                    ticker.value3 = String.valueOf(monsLevel + 2);
                    addToNoticeTail(ticker);
                }
            }
        } catch (Exception e) {
            LoggerService.error("addkill monster notice error.", e);
        }
    }

    public void addResourceOpenNotice(GlobalType resourceType) {
        try {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.ResourceOpen.id();
            ticker.value1 = String.valueOf(resourceType.id());
            addToNoticeTail(ticker);
        } catch (Exception e) {
            LoggerService.error("addkill monster notice error.", e);
        }
    }

    public void addWorldBossDamageRankNotice(long userId, long damage, int activityType) {
        try {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.WorldBossDamageRank.id();
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            ticker.value1 = user.getName();
            ticker.value2 = new Long(damage).toString();
            if (user.hasAlliance()) {
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                if (alliance != null) {
                    ticker.value3 = alliance.getShortName();
                }
            }
            ticker.value4 = new Integer(activityType).toString();
            addToNoticeTail(ticker);
        } catch (Exception e) {
            LoggerService.error("add worldboss damageRank notice error.", e);
        }
    }

    public void addWorldBossTopOneChangeNotice(long newUserId, long oldUserId, int activityType) {
        try {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.WorldBossTopOneChange.id();
            WorldUser newUser = WorldUserManager.getInstance().getUserRead(newUserId);
            ticker.value1 = newUser.getName();
            if (newUser.hasAlliance()) {
                WorldAlliance newUserAlliance = WorldAllianceManager.getInstance().getAllianceRead(newUser.getAllianceId());
                if (newUserAlliance != null) {
                    ticker.value2 = newUserAlliance.getShortName();
                }
            }

            WorldUser oldUser = WorldUserManager.getInstance().getUserRead(oldUserId);
            ticker.value3 = oldUser.getName();
            if (oldUser.hasAlliance()) {
                WorldAlliance oldUserAlliance = WorldAllianceManager.getInstance().getAllianceRead(oldUser.getAllianceId());
                if (oldUserAlliance != null) {
                    ticker.value4 = oldUserAlliance.getShortName();
                }
            }
            ticker.value5 = new Integer(activityType).toString();

            addToNoticeTail(ticker);
        } catch (Exception e) {
            LoggerService.error("addkill monster notice error.", e);
        }
    }

    public void addGiveFlowerNotice(ViewTicker ticker) {
        try {
            ticker.type = TickerNoticeType.GiveFlower.id();
            addToNoticeTail(ticker);
            LoggerService.debug("add give flower notice success.");
        } catch (Exception e) {
            LoggerService.error("add give flower notice error.", e);
        }
    }

    public void addKingdomNotice(String userName) {
        try {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.ResourceOpen.id();
            ticker.value1 = userName;
            addToNoticeTail(ticker);
        } catch (Exception e) {
            LoggerService.error("addkill monster notice error.", e);
        }
    }

    public void addToNoticeTail(ViewTicker ticker) {
        while (!noticQueue.offer(ticker)) {
            if (noticQueue.size() == noticeSize) {
                noticQueue.poll();
            } else {
                break;
            }
        }
    }

    private TickerNoticeConf getSystemNotification(long id) {
        for (TickerNoticeConf conf : systemNotificationList) {
            if (conf.getId() == id) {
                return conf;
            }
        }
        return null;
    }

    // 添加通知部分

    public synchronized void loadAndAddSystemNotification() {
        loadSystemNotifications();
        loadActivityNotification();
    }

    private void loadSystemNotifications() {
        String sql = "select * from system_ticker_notice where start_time >= (select open_time from server_loop_open_time where server_id=?) and (target_time=0 or target_time >=?)";
        @SuppressWarnings("unchecked")
        List<TickerNoticeConf> list = (List<TickerNoticeConf>) activityDbTool.getJdbcTemplate().query(sql, new Object[] { ConstantConfig.server_id, System.currentTimeMillis() },
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<TickerNoticeConf> resList = new ArrayList<TickerNoticeConf>();
                        while (rs.next()) {
                            try {
                                TickerNoticeConf conf = new TickerNoticeConf();
                                conf.processRow(rs);
                                if (conf.getServerList().contains(ConstantConfig.server_id)) {
                                    resList.add(conf);
                                }
                            } catch (Exception e) {
                                LoggerService.error("load system notification  parse to TickerNotificationConf  error.", e);
                            }
                        }
                        return resList;
                    }
                });
        LoggerService.debug("load system ticker success,count={}", list.size());
        systemNotificationList = new CopyOnWriteArrayList<TickerNoticeConf>(list);
        checkAndAddSystemNotifications();
    }

    private List<TickerNotice> getAllSystemTickerDatas() {
        String sql = "select * from ticker_notification ";
        @SuppressWarnings("unchecked")
        List<TickerNotice> tickerDataList = (List<TickerNotice>) storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<TickerNotice> resList = new ArrayList<TickerNotice>();
                while (rs.next()) {
                    try {
                        TickerNotice conf = new TickerNotice();
                        conf.processRow(rs);
                        resList.add(conf);
                    } catch (Exception e) {
                        LoggerService.error("load system notification  parse to TickerNotificationConf  error.", e);
                    }
                }
                return resList;
            }
        });
        return tickerDataList;
    }

    private void checkAndAddSystemNotifications() {
        for (TickerNoticeConf conf : systemNotificationList) {
            TickerNotice serverNotification = this.getSystemTickerNotificationData(conf.getId());
            if (!conf.isTimeout() && serverNotification == null) {
                serverNotification = new TickerNotice(conf.getType(), conf.getId());
                this.create(serverNotification);
            }
        }
    }

    private void loadActivityNotification() {
        if (ActivityConfManager.instance.getActivityConfMap().size() == 0) {
            return;
        }
        for (ActivityBaseConf conf : ActivityConfManager.instance.getActivityConfMap().values()) {
            if (!conf.isNotice()) {
                continue;
            }
            if (conf.getType() == ActivityType.cycleGroup) {

            } else {
                if (Time.nowInt() < conf.getBeginTime()) {
                    TickerNotice serverNotification = this.getActivityStartNotificationData(conf.getId());
                    if (serverNotification == null) {
                        serverNotification = new TickerNotice(TickerNoticeType.ActiviceStart, conf.getId());
                        this.create(serverNotification);
                    }

                } else if (Time.nowInt() < conf.getEndTime()) {
                    TickerNotice serverNotification = this.getActivityEndNotificationData(conf.getId());
                    if (serverNotification == null) {
                        serverNotification = new TickerNotice(TickerNoticeType.ActiviceEnd, conf.getId());
                        this.create(serverNotification);
                    }

                }
            }
        }
        activityInit = true;
    }

    // 发送通知部分
    private void sendActAndSystemNotification() {
        List<TickerNotice> tickerDataList = getAllSystemTickerDatas();
        for (TickerNotice tickerData : tickerDataList) {
            if (tickerData.isActivityStartNotification() && activityInit) {
                ActivityBaseConf baseConf = ActivityConfManager.instance.getActivityBaseConf(tickerData.getTargetId());
                if (baseConf == null || baseConf.getBeginTime() >= Time.nowInt()) {
                    this.delete(tickerData);
                    continue;
                } else if (tickerData.getCount() >= activitytimes.length) {
                    continue;
                } else {
                    int count = getActivityCurrentCount(tickerData, baseConf.getBeginTime());
                    if (count > tickerData.getCount()) {
                        LoggerService.debug("send activity ticker start Id={} count={}", baseConf.getId(), count);
                        sendAllActivityNotice(tickerData, baseConf);
                        tickerData.setCount(count);
                        this.update(tickerData);
                    }
                }
            } else if (tickerData.isActivityEndNotification() && activityInit) {
                ActivityBaseConf baseConf = ActivityConfManager.instance.getActivityBaseConf(tickerData.getTargetId());
                if (baseConf == null || baseConf.getEndTime() >= Time.nowInt()) {
                    this.delete(tickerData);
                    continue;
                } else if (tickerData.getCount() >= activitytimes.length) {
                    continue;
                } else {
                    int count = getActivityCurrentCount(tickerData, baseConf.getEndTime());
                    if (count > tickerData.getCount()) {
                        LoggerService.debug("send activity end ticker Id={} count={}", baseConf.getId(), count);
                        sendAllActivityNotice(tickerData, baseConf);
                        tickerData.setCount(count);
                        this.update(tickerData);
                    }

                }
            } else if (tickerData.isSystemNotification()) {
                TickerNoticeConf conf = getSystemNotification(tickerData.getTargetId());
                if (conf == null) {
                    this.delete(tickerData);
                    continue;
                } else if (conf.getTargetTime() > 0 && conf.getTargetTime() < Time.nowInt()) {
                    this.delete(tickerData);
                    continue;
                } else if (Time.nowInt() >= conf.getEndTime()) {
                    this.delete(tickerData);
                    continue;
                } else if (tickerData.getCount() >= conf.getCount()) {
                    continue;
                } else {
                    int count = getSysNotificationCurrentCount(conf, tickerData);
                    if (count > tickerData.getCount()) {
                        LoggerService.debug("send System ticker systemNotiId={} startTime={} interval={} count={}", conf.getId(), conf.getStartTime(), conf.getInterval(), count);
                        sendAllSystemNotice(tickerData, conf);
                        tickerData.setCount(count);
                        this.update(tickerData);
                    }

                }

            }

        }
    }

    private int getActivityCurrentCount(TickerNotice tickerData, int activityTime) {
        int count = tickerData.getCount();
        for (int i = tickerData.getCount(); i < activitytimes.length; i++) {
            if (Time.nowInt() >= activityTime - activitytimes[i]) {
                count = i + 1;
            }
        }
        return count;
    }

    private int getSysNotificationCurrentCount(TickerNoticeConf conf, TickerNotice tickerData) {
        int count = 0;
        for (int i = tickerData.getCount(); i < conf.getCount(); i++) {
            if (Time.nowInt() >= conf.getStartTime() + i * conf.getInterval()) {
                count = i + 1;
            } else {
                break;
            }
        }
        return count;
    }

    private void sendAllSystemNotice(TickerNotice tickerData, TickerNoticeConf conf) {
        try {
            List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : allUser) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu == null) {
                    continue;
                }
                if (!StringUtils.isEmpty(conf.getChannel())) {
                    UserInfo user = AccountService.instance.getUserInfo(userId);
                    UserInfoExt userExt = AccountExtService.instance.findUserInfoExt(user.getId());
                    if (!conf.getChannel().contains(user.getLoginChannel()) && (userExt !=null && conf.getChannel().contains(userExt.getSubChannel()))) {
                        continue;
                    }
                }
                ViewTicker ticker = createSystemNotice(wu.getLanguage().locale(), tickerData, conf);
                CommonResponse.addUpdateView(userId, ticker);
                LoggerService.debug("send System ticker user={} systemNotiId={} content={}", userId, conf.getId(), ticker.value1);
            }
            LoggerService.debug("send System ticker systemNotiId:" + conf.getId());

        } catch (Exception e) {
            LoggerService.error("send  System ticker error, systemNotiId:" + conf.getId(), e);

        }

    }

    private void sendAllActivityNotice(TickerNotice tickerData, ActivityBaseConf conf) {

        try {
            List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : allUser) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu == null) {
                    continue;
                }
                ViewTicker ticker = createActivityNotice(wu.getLanguage(), tickerData, conf);
                CommonResponse.addUpdateView(userId, ticker);
            }
            LoggerService.debug("send Activity ticker activityId:" + conf.getId());

        } catch (Exception e) {
            LoggerService.error("send  Activity ticker error, activityId:" + conf.getId(), e);

        }

    }

    private ViewTicker createSystemNotice(Locale locale, TickerNotice tickerData, TickerNoticeConf conf) {
        if (tickerData.getCount() >= conf.getCount()) {
            return null;
        }
        ViewTicker ticker = new ViewTicker();
        ticker.type = conf.getType().id();
        if (tickerData.getType() == TickerNoticeType.Maintain) {
            ticker.value1 = String.valueOf(conf.getTargetTime());
            String content = LocaleUtil.getL10nString(locale, conf.getContentMap());
            ticker.value2 = content;
        } else if (tickerData.getType() == TickerNoticeType.ServerMerge) {
            ticker.value1 = String.valueOf(conf.getTargetTime());

        } else if (tickerData.getType() == TickerNoticeType.System) {
            String content = LocaleUtil.getL10nString(locale, conf.getContentMap());
            ticker.value1 = content;
        }
        return ticker;
    }

    private ViewTicker createActivityNotice(GameLanguage language, TickerNotice tickerData, ActivityBaseConf conf) {

        ViewTicker ticker = new ViewTicker();
        if (tickerData.getType() == TickerNoticeType.ActiviceStart) {
            ticker.type = TickerNoticeType.ActiviceStart.id();
            ticker.value1 = conf.getTitle(language);
            ticker.value2 = String.valueOf(conf.getBeginTime());
            return ticker;
        } else if (tickerData.getType() == TickerNoticeType.ActiviceEnd) {
            ticker.value1 = conf.getTitle(language);
            ticker.value2 = String.valueOf(conf.getEndTime());
            return ticker;
        }
        return null;
    }

    public void checkAndSentNotice() {
        sendActAndSystemNotification();
        if (noticQueue.size() > 0) {
            ViewTicker ticker = noticQueue.poll();
            try {
                if (ticker != null) {
                    List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
                    for (long userId : allUser) {
                        CommonResponse.addUpdateView(userId, ticker);
                    }
                    LoggerService.debug("send ticker :" + ticker);
                }
            } catch (Exception e) {
                LoggerService.error("send  ticker error, ticker:" + ticker, e);

            }
        }

    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    public void addLabaGemAward(String userName, int count) {
        try {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.LabaGemAward.id();
            ticker.value1 = userName;
            ticker.value2 = String.valueOf(count);         
            addToNoticeTail(ticker);
        } catch (Exception e) {
            LoggerService.error("addLabaGemAward notice error.", e);
        }
    }

    public void addLuckyDrawNotice(long userId, int step, int multiple) {
        try {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.LuckyDrawActivity.id();
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            ticker.value1 = user.getName();
            if (user.hasAlliance()) {
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                if (alliance != null) {
                    ticker.value2 = alliance.getShortName();
                }
            }
            ticker.value3 = String.valueOf(step);
            ticker.value4 = String.valueOf(multiple);
            LoggerService.debug("add lucky draw notice!user={}, step={}, multiple={}", userId, step, multiple);
            addToNoticeTail(ticker);
        } catch (Exception e) {
            LoggerService.error("addLuckyDrawNotice error.", e);
        }
    }
    
    public void addAllianceTreasureTopRewardNotice(long allianceId) {
        try {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.AllianceTreasureTopReward.id();
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            if (alliance == null) return;
            ticker.value1 = String.valueOf(ConstantConfig.server_id);
            ticker.value2 = alliance.getShortName();
            ticker.value3 = alliance.getName();
            
            LoggerService.debug("add addAllianceTreasureTopRewardNotice, allianceId="+allianceId);
            addToNoticeTail(ticker);
        } catch (Exception e) {
            LoggerService.error("addAllianceTreasureTopRewardNotice error:", e);
        }
    }

    public void addAllianceBossFinalWaveNotice(long allianceId) {
        try {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.AllianceBossFinalWave.id();
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            if (alliance == null)
                return;
            ticker.value1 = String.valueOf(ConstantConfig.server_id);
            ticker.value2 = alliance.getShortName();
            ticker.value3 = alliance.getName();

            LoggerService.debug("add addAllianceBossFinalWaveNotice allianceId=" + allianceId);
            addToNoticeTail(ticker);
        } catch (Exception e) {
            LoggerService.error("addAllianceBossFinalWaveNotice error:", e);
        }
    }
}

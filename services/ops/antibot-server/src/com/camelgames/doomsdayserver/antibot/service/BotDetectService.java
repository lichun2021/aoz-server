package com.camelgames.doomsdayserver.antibot.service;

import com.camelgames.doomsdayserver.antibot.Bootstrap;
import com.camelgames.doomsdayserver.antibot.bean.BotDetectLog;
import com.camelgames.doomsdayserver.antibot.bean.UserAccountSimple;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.GlobalBanUser;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class BotDetectService {
    JdbcDBTool dbTool;
    JdbcDBTool activityDBTool;
    JdbcDBTool ssoReadDBTool;

    private GameServerDBManager gameServerDBManager = new GameServerDBManager();
    public static BotDetectService instance;

    public BotDetectService() {
        instance = this;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public JdbcDBTool getSsoReadDBTool() {
        return ssoReadDBTool;
    }

    public void setSsoReadDBTool(JdbcDBTool ssoReadDBTool) {
        this.ssoReadDBTool = ssoReadDBTool;
    }

    public JdbcDBTool getActivityDBTool() {
        return activityDBTool;
    }

    public void setActivityDBTool(JdbcDBTool activityDBTool) {
        this.activityDBTool = activityDBTool;
    }

    private long lastCheckRegisterTime = 0;

    private static final long CHECK_TIME_WINDOW = TimeUnit.MINUTES.toMillis(5); //每次检查的玩家注册时间的窗口长度
    private static final long BOT_REGISTER_INTERVAL = TimeUnit.SECONDS.toMillis(1);

    private static final int BOT_SEQUENTIAL_SIZE = 5;


    private ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
    public void start() {
        executorService.scheduleWithFixedDelay(()->{
            try {
                if (Bootstrap.isStarted()) {
                    doCheck();
                }
            } catch (Exception e) {
                LoggerService.error("execute error!",e);
            }
        }, 1, 1, TimeUnit.MINUTES);
    }
    public synchronized void doCheck() {
        long checkRegisterTime = computeCheckTime();
        long currentTime = System.currentTimeMillis();
        if (checkRegisterTime + 2 * CHECK_TIME_WINDOW > currentTime) {
            //检查的窗口是[checkRegisterTime, checkRegisterTime + CHECK_TIME_WINDOW], 同时需要再留一个CHECK_TIME_WINDOW保证AF的同步
            return;
        }
        LoggerService.debug("start check! checkRegisterTime={}", checkRegisterTime);
        long minTime = checkRegisterTime - CHECK_TIME_WINDOW;
        long maxTime = checkRegisterTime + CHECK_TIME_WINDOW;
        List<UserAccountSimple> accountList = ssoReadDBTool.queryList("select * from user_account where id > (select max(id) - 400000 from user_account) and register_time>=? and register_time < ? order by register_ip, register_time desc",
                UserAccountSimple.class, new Object[]{minTime, maxTime});
        LoggerService.debug("finish load user account! count= {}", accountList.size());
        gameServerDBManager.loadDBNode(activityDBTool.getJdbcTemplate());
        checkAccountList(accountList, checkRegisterTime);
        this.lastCheckRegisterTime = checkRegisterTime;
        updateLastCheckTime(this.lastCheckRegisterTime);
        LoggerService.debug("finish check!");
    }

    private void checkAccountList(List<UserAccountSimple> accountList, long checkRegisterTime) {
        /*
    1.搜索一个注册序列，同IP的玩家，连续注册时间低于1秒，序列长度大于等于5
    2.这个序列有5个以及以上的power=1000
    3.这5个power=1000的都是自然量
    4.将这个序列里面满足2,3的所有玩家都加入封禁列表
    accountList 先按照IP排序，然后按照时间倒序排列，需要保证上面的序列的registerTime>=checkRegisterTime
         */
        String currentIp = null;
        List<UserAccountSimple> currentList = new ArrayList<>();
        long lastUserRegisterTime = 0;
        for (UserAccountSimple u: accountList) {
            if (currentIp != null && currentIp.equals(u.getRegisterIp())) {
                if (currentList.size() >= 1 && currentList.get(0).getRegisterTime() < checkRegisterTime) {
                    continue;
                } else if (lastUserRegisterTime - u.getRegisterTime() < BOT_REGISTER_INTERVAL) {
                    currentList.add(u);
                    lastUserRegisterTime = u.getRegisterTime();
                    continue;
                }
            }
            if (currentList.size() >= BOT_SEQUENTIAL_SIZE) {
                checkSequentialUsers(currentList);
            }
            currentList = new ArrayList<>();
            currentList.add(u);
            currentIp = u.getRegisterIp();
            lastUserRegisterTime = u.getRegisterTime();
        }
        if (currentList.size() >= BOT_SEQUENTIAL_SIZE) {
            checkSequentialUsers(currentList);
        }
    }

    /**
     * 针对一个怀疑的连续注册序列，检查power值以及对应的AF来源，最终确认是否属于脚本注册
     * @param currentList
     */
    private void checkSequentialUsers(List<UserAccountSimple> currentList) {
        if (currentList.size() > 0) {
            LoggerService.debug("find sequential user, input user count={}", currentList.size());
        }

        List<UserAccountSimple> botUserList = new ArrayList<>();
        for (UserAccountSimple u: currentList) {
            boolean bot = isSuspectedBot(u);
            LoggerService.debug(" check bot {}, user={}",bot, u.toString());
            if (bot) {
                if (botUserList.size() == 0 || botUserList.get(botUserList.size() - 1).getRegisterTime() - u.getRegisterTime() < BOT_REGISTER_INTERVAL) {
                    botUserList.add(u);
                } else {
                    if (botUserList.size() >= BOT_SEQUENTIAL_SIZE) {
                        forbiddenBotUser(botUserList);
                    }
                    botUserList = new ArrayList<>();
                    botUserList.add(u);
                }
            }
        }
        if (botUserList.size() >= BOT_SEQUENTIAL_SIZE) {
            forbiddenBotUser(botUserList);
        }
    }

    public void banUser(UserAccountSimple u, String message) {
        GlobalBanUser banUser = new GlobalBanUser();
        banUser.setUserId(u.getId());
        banUser.setBanType(GameEnums.BanUserOperationType.banuser);
        banUser.setEndTime(0);
        int time = Time.nowInt();
        int banChatType = -1;
        activityDBTool.getJdbcTemplate().update(
                "INSERT INTO `ban_user` (`user_id`, `ban_type`, `end_time`, `name`, `server_id`, `ban_chat_type`, `time`) VALUES (?,?, ?, ?, ?, ?, ?)",
                new Object[] { banUser.getUserId(), banUser.getBanType().id(), banUser.getEndTime(), message, u.getServerId(), banChatType, time });
    }

    private void forbiddenBotUser(List<UserAccountSimple> botUserList) {
        for (UserAccountSimple u: botUserList) {
            List<BotDetectLog> logList = dbTool.queryList("select * from bot_detect_log where user_id=?", BotDetectLog.class, new Object[]{u.getId()});
            if (logList.size() == 0) { //不重复添加
                String forbiddenMessage = "";
                if (isVNUser(u) && needBanUser()) {
                    forbiddenMessage = "同IP短时间连续注册;自然量用户;电量满,进行封禁";
                    banUser(u, forbiddenMessage);
                } else {
                    forbiddenMessage = "同IP短时间连续注册;自然量用户;电量满,进行记录";
                }

                BotDetectLog log = new BotDetectLog();
                log.setUserId(u.getId());
                log.setServerId(u.getServerId());
                log.setRegisterChannel(u.getRegisterChannel());
                log.setRegisterTime(u.getRegisterTime());
                log.setRegisterIp(u.getRegisterIp());
                log.setRegisterIpCountry(u.getRegisterIpCountry());
                log.setCreateTime(System.currentTimeMillis());
                log.setMessage(forbiddenMessage);
                dbTool.save(log);
            }
        }
    }

    private boolean isVNUser(UserAccountSimple u) {
        return "camel_google_vn".equalsIgnoreCase(u.getRegisterChannel()) || "VN".equalsIgnoreCase(u.getRegisterIp());
    }

    private boolean isSuspectedBot(UserAccountSimple u) {
        List<String> mediaSourceList = activityDBTool.getJdbcTemplate().queryForList("select media_source from advertiser.appsflyer_info_new where user_id=? limit 1", new Object[]{u.getId()}, String.class);
        if (mediaSourceList.size() == 0) {
            LoggerService.error("can not find user {} af info!", u.getId());
            return false;
        }
        if (!"organic".equalsIgnoreCase(mediaSourceList.get(0))) {
            //来自广告推广的用户不认为是bot
            return false;
        }
        JdbcDBTool serverDBTool = gameServerDBManager.getDbToolByServerId(u.getServerId());
        if (serverDBTool == null) {
            LoggerService.error("can not find game db url!user={}, server={}", u.getId(), u.getServerId());
            return false;
        }
        List<Integer> powerList = serverDBTool.getJdbcTemplate().queryForList("select client_power from user_info_ext where id=? limit 1", new Object[]{u.getId()}, Integer.class);
        if (powerList.size() == 0) {
            LoggerService.error("query for client power failed!user={}, server={}", u.getId(), u.getServerId());
            return false;
        }
        return powerList.get(0).intValue() == 1000;
    }

    private void updateLastCheckTime(long lastCheckTime) {
        dbTool.getJdbcTemplate().update("INSERT INTO system_conf (name, long_value1) VALUES ('last_check_time', ?) ON DUPLICATE KEY UPDATE long_value1 = ?;",
                new Object[]{lastCheckTime, lastCheckTime});
    }

    private long computeCheckTime() {
        if (lastCheckRegisterTime > 0) {
            return lastCheckRegisterTime + CHECK_TIME_WINDOW;
        }
        long lastCheckTime = readLastCheckTime();
        return Math.max(lastCheckTime + CHECK_TIME_WINDOW, System.currentTimeMillis() - TimeUnit.HOURS.toMillis(24));
    }

    private long readLastCheckTime() {
        List<Long> list = dbTool.getJdbcTemplate().queryForList("SELECT long_value1 FROM system_conf WHERE name = 'last_check_time'", Long.class);
        return list.size() > 0 ? list.get(0):0;
    }

    private boolean needBanUser() {
        List<Integer> list = dbTool.getJdbcTemplate().queryForList("SELECT int_value1 FROM system_conf WHERE name = 'ban_user_switch'", Integer.class);
        return list.size() > 0 ? list.get(0) == 1:false;
    }
}

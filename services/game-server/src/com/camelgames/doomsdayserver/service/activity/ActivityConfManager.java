package com.camelgames.doomsdayserver.service.activity;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.Welfare;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf.ActivityTypeException;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ExchangeActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ItemActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.LotteryActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.TurntableActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInviteDisplay;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.activity.common.InviteDisplayManager;
import com.camelgames.doomsdayserver.service.activity.common.TurntableActivityManager;
import com.camelgames.doomsdayserver.service.activity.item.ExchangeActivityManager;
import com.camelgames.doomsdayserver.service.activity.item.LotteryActivityManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.MD5;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.Blob;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ActivityConfManager {

    public static ActivityConfManager instance;
    private volatile OpeningCatalog published = new OpeningCatalog(new ConcurrentHashMap<Long, ActivityBaseConf>());

    public static OpeningCatalog catalog() {
        return instance == null ? null : instance.published;
    }
    private ConcurrentHashMap<ActivityType, ActivityManager> managerMap;
    private ConcurrentHashMap<Integer, Integer> weightMap = new ConcurrentHashMap<Integer, Integer>(); //所有活动展示排序权重
    private JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
    private List<Welfare> welfares = new ArrayList<Welfare>();
    private String activityVersion = "";
    private int server_loop_open_time = 0;
    private int server_loop_close_time = 0;

    public final static int ALLIANCE_BOSS_INACTIVE_WEIGHT = 6;
    public final static int ALLIANCE_BOSS_INPROGRESS_WEIGHT = 61;

    public class ActivityDebugStatus {
        public long id;
        public long updateTime;
        public String operationName;
        public Exception e;
    }

    private ConcurrentHashMap<Long, ActivityDebugStatus> debugStatusMap = new ConcurrentHashMap<Long, ActivityConfManager.ActivityDebugStatus>();

    public ActivityConfManager() {
        if (instance == null) {
            instance = this;
        }
    }

    public ActivityManager getActivityManagerByType(ActivityType type) {
        return managerMap.get(type);
    }

    public Map<Long, ActivityBaseConf> getActivityConfMap() {
        return this.published.all;
    }

    /***************************************************************
     * 查库加载
     * *************************************************************/
    public List<ActivityManager> managerList = new ArrayList<ActivityManager>();

    public void init() {
        managerMap = new ConcurrentHashMap<ActivityType, ActivityManager>();
        for (ActivityManager m : this.managerList) {
            managerMap.put(m.getType(), m);
        }
    }

    /**
     * 加载所有活动
     ***/
    @SuppressWarnings("unchecked")
    public synchronized void loadAllActivity() {
        loadServerLoopOpenTime(ConstantConfig.server_id);
        loadServerLoopCloseTime(ConstantConfig.server_id);
        JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
        String sql = "SELECT act.*,server.enable, d.enable AS data_enabled,d.xml_data AS opening_xml "
                + "FROM activity act JOIN activity_server server ON server.activity_id=act.id "
                + "LEFT JOIN activity_data d ON d.activity_id=act.id AND act.type IN (1021,1032,1087,3035) "
                + "WHERE server.server_id=? AND act.scrap=0";
        OpeningCatalog previous = published;
        ConcurrentHashMap<Long,ActivityBaseConf> allConfMap = previous.all;
        List<ActivityBaseConf> list = (List<ActivityBaseConf>) dbTool.getJdbcTemplate().query(sql, new Object[]{ConstantConfig.server_id},
                new ResultSetExtractor() {

                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<ActivityBaseConf> resList = Lists.newArrayList();
                        while (rs.next()) {
                            long id = rs.getLong("id");
                            String name = rs.getString("name");
                            ActivityBaseConf conf = new ActivityBaseConf();
                            try {
                                conf.processRow(rs);
                                if (OpeningCatalog.managed(conf.getType())) {
                                    if (!conf.isEnable() || !conf.isVisible() || !rs.getBoolean("data_enabled")
                                            || conf.getStatus() != ActivityStatus.Valid) continue;
                                    conf.setXml(DocumentHelper.parseText(new String(rs.getBytes("opening_xml"),"UTF-8")));
                                    conf.initBaseInfo();
                                }
                            } catch (ActivityTypeException e) {
                                int activityType = rs.getInt("type");
                                LoggerService.error("load activity error, id={}, can not find activityType={}", id, activityType);
                                changeActivityDebugStatus(id, "初始化基础数据异常", e);
                                continue;
                            } catch (Exception e) {
                                LoggerService.error("load activity error, id=" + id + " name:" + name, e);
                                changeActivityDebugStatus(id, "初始化基础数据异常", e);
                                continue;
                            }
                            resList.add(conf);
                        }
                        return resList;
                    }

                });

        ConcurrentHashMap<Long, ActivityBaseConf> newAllMap = new ConcurrentHashMap<Long, ActivityBaseConf>();
        OpeningCatalog next = new OpeningCatalog(newAllMap);
        for (int i = 0; i < list.size(); i++) {
            ActivityBaseConf newConf = list.get(i);
            if (OpeningCatalog.managed(newConf.getType())) {
                try {
                    next.add(newConf);
                } catch (RuntimeException badConfig) {
                    changeActivityDebugStatus(newConf.getId(), "Rejected opening configuration", badConfig);
                }
                continue;
            }
            // 无效的移除，
            if (newConf.getStatus() == ActivityStatus.Invalid || !newConf.isEnable()) {
                deleteToManagers(newConf.getType(), newConf);
                continue;
            }
            // 对存在的活动做处理
            if (allConfMap.containsKey(newConf.getId())) {
                // 有变化的重新解析
                if (allConfMap.get(newConf.getId()).getLastChangeTime() != newConf.getLastChangeTime()) {
                    Document xmlData = getConfigData(newConf.getId());
                    // 删除数据无效的
                    if (xmlData == null) {
                        LoggerService.error("load activity " + newConf.getId() + " error,remove act config");
                        deleteToManagers(newConf.getType(), newConf);
                    } else {
                        newConf.setXml(xmlData);
                        if (updateToManagers(newConf.getType(), newConf)) {
                            newAllMap.put(newConf.getId(), newConf);
                        }
                    }
                } else {
                    newAllMap.put(newConf.getId(), allConfMap.get(newConf.getId()));
                }
            } else {
                Document xmlData = getConfigData(newConf.getId());
                if (xmlData == null) {
                    LoggerService.error("load activity=" + newConf.getId() + " error,remove act config");
                    deleteToManagers(newConf.getType(), newConf);
                } else {
                    newConf.setXml(xmlData);
                    if (addToManagers(newConf.getType(), newConf)) {
                        newAllMap.put(newConf.getId(), newConf);
                    }
                }
            }
        }
        // All four managers read from this one publication, even if a row disappeared.
        published = next;
        if (com.camelgames.doomsdayserver.service.activity.common.HotSaleManager.instance != null) {
            com.camelgames.doomsdayserver.service.activity.common.HotSaleManager.instance.forceUpdate();
        }
        LoggerService.debug("load all activity finished size=" + published.all.size());
        calActivityVersion();
        loadWelfares();
        loadActivityWeight();
    }

    private void loadActivityWeight() {
        String sql = "select type_id, weight from activity_type_weight";
        Map<Integer, Integer> m = (Map<Integer, Integer>) dbTool.getJdbcTemplate().query(sql, new Object[]{}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map<Integer, Integer> resMap = new HashMap<Integer, Integer>();
                while (rs.next()) {
                    int typeId = rs.getInt("type_id");
                    int weight = rs.getInt("weight");
                    resMap.put(typeId, weight);
                }
                return resMap;
            }
        });
        this.weightMap = new ConcurrentHashMap<Integer, Integer>(m);
    }

    public Integer getActivityWeight(int typeId) {
        return weightMap.get(typeId);
    }

    public String getActivityVersion() {
        return activityVersion;
    }

    private void calActivityVersion() {
        List<ActivityBaseConf> list = new ArrayList<ActivityBaseConf>();
        list.addAll(published.all.values());
        Collections.sort(list, new Comparator<ActivityBaseConf>() {
            @Override
            public int compare(ActivityBaseConf o1, ActivityBaseConf o2) {
                if (o1.getId() > o2.getId()) {
                    return 1;
                } else if (o1.getId().equals(o2.getId())) {
                    return 0;
                } else {
                    return -1;
                }
            }
        });
        StringBuilder sb = new StringBuilder();
        for (ActivityBaseConf conf : list) {
            sb.append(conf.getId() + "_" + conf.getLastChangeTime() + "_" + conf.getStatus() + "_");
        }
        this.activityVersion = MD5.Encoder(sb.toString());
    }

    /**
     * 获取活动服务器配置的开服时间
     ***/
    @SuppressWarnings("unchecked")
    public void loadServerLoopOpenTime(int serverId) {
        String sql = "select open_time from server_loop_open_time where server_id =? ";
        Long time = (Long) dbTool.getJdbcTemplate().query(sql, new Object[]{serverId}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getLong("open_time");
                }
                return new Long(0);
            }

        });
        if (time > Integer.MAX_VALUE) {
            time = time / 1000;
        }
        this.server_loop_open_time = time.intValue();
        SystemConfigService.instance.setServerLoopOpenTime();
    }

    public int getServerLoopOpenDay() {
        return (Time.nowInt() - getServerLoopOpenTime()) / Time.DailyTime;
    }

    public int getServerLoopOpenTime() {
        return this.server_loop_open_time;
    }

    /**
     * 获取活动的xml数据
     ***/
    private Document getConfigData(long activityId) {
        String sql = "select xml_data from activity_data where activity_id=?";
        String xmlData = (String) dbTool.getJdbcTemplate().query(sql, new Object[]{activityId}, new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                String xml = null;
                while (rs.next()) {
                    Blob b = rs.getBlob("xml_data");
                    try {
                        xml = new String(b.getBytes(1, (int) b.length()), "utf-8");
                    } catch (Exception e) {
                        LoggerService.error("Convert bolb data to String data error, ", e);
                    }
                }
                return xml;
            }
        });
        if (xmlData == null) {
            LoggerService.error("load activity=" + activityId + " get document is null.");
            return null;
        } else {
            try {
                Document document = DocumentHelper.parseText(xmlData);
                return document;
            } catch (DocumentException e) {
                LoggerService.error("load activity=" + activityId + "  from xml to doc error.", e);
            }

        }

        return null;
    }

    private boolean addToManagers(ActivityType type, ActivityBaseConf conf) {
        try {
            LoggerService.debug("activity add to manager type={} conf id={} name={}.", new Object[]{type.name(), conf.getId(), conf.getName()});
            conf.initBaseInfo();
            if (!managerMap.containsKey(type)) {
                LoggerService.error("activity config  not regist manager type {} add conf {} {} error.", new Object[]{type.name(), conf.getId(), conf.getName()});
                return false;
            }
            ActivityManager manager = managerMap.get(type);
            changeActivityDebugStatus(conf.getId(), "添加", null);
            return manager.addActivityConf(conf);
        } catch (Exception e) {
            LoggerService.error("add activity config  to manager error type " + type.name() + " update conf " + conf.getId() + "=" + conf.getName() + " error.", e);
            changeActivityDebugStatus(conf.getId(), "添加异常", e);
            return false;
        }
    }

    private boolean deleteToManagers(ActivityType type, ActivityBaseConf conf) {
        try {
            LoggerService.debug("activity delete to manager type={} conf id={} name={}.", new Object[]{type.name(), conf.getId(), conf.getName()});
            if (!managerMap.containsKey(type)) {
                LoggerService.error("activity config  not regist manager type {} remove conf {} {} error.", new Object[]{type.name(), conf.getId(), conf.getName()});
                return false;
            }
            ActivityManager manager = managerMap.get(type);
            changeActivityDebugStatus(conf.getId(), "删除", null);
            return manager.removeActivityConf(conf.getId());
        } catch (Exception e) {
            LoggerService.error("delete activity config  to manager error type " + type.name() + " update conf " + conf.getId() + "=" + conf.getName() + " error.", e);
            changeActivityDebugStatus(conf.getId(), "删除异常", e);
            return false;
        }
    }

    private boolean updateToManagers(ActivityType type, ActivityBaseConf conf) {
        try {
            LoggerService.debug("activity update to manager type={} conf id={} name={}.", new Object[]{type.name(), conf.getId(), conf.getName()});
            conf.initBaseInfo();
            if (!managerMap.containsKey(type)) {
                LoggerService.error("activity config  not regist manager type {} update conf {} {} error.", new Object[]{type.name(), conf.getId(), conf.getName()});
                return false;
            }
            ActivityManager manager = managerMap.get(type);
            changeActivityDebugStatus(conf.getId(), "更新", null);
            return manager.updateActivityConf(conf);
        } catch (Exception e) {
            LoggerService.error("update activity config  to manager error type " + type.name() + " update conf " + conf.getId() + "=" + conf.getName() + " error.", e);
            changeActivityDebugStatus(conf.getId(), "更新异常", e);
            return false;
        }
    }

    public List<ActivityManager> getManagerList() {
        return managerList;
    }

    public void setManagerList(List<ActivityManager> managerList) {
        this.managerList = managerList;
    }

    public List<ActivityManager> getManagers() {
        return managerList;
    }

    public void setManagers(List<ActivityManager> managers) {
        this.managerList = managers;
    }

    public ActivityBaseConf getActivityBaseConf(long id) {
        return published.all.get(id);
    }

    public boolean isRecommend(long id) {
        ActivityBaseConf conf = published.all.get(id);
        return conf != null && conf.isRecommend();
    }

    public int getActivityProcess(int type, long userId, long actId) {
        int leftProcess = GameEnums.ActivityLeftProcessValue.SysError.id();
        try {
            ActivityBaseConf baseConf = getActivityBaseConf(actId);
            if (baseConf == null || !baseConf.isEnable() || !baseConf.isValid()) {

                return GameEnums.ActivityLeftProcessValue.ActNoOpenOrNoExist.id();
            }
            ActivityType activityType = ActivityType.get(type);
            ActivityManager activityManager = managerMap.get(activityType);

            if (activityManager == null) {
                return GameEnums.ActivityLeftProcessValue.NoManager.id();
            }
            leftProcess = activityManager.getActivityLeftProcess(userId, actId);
           /* LoggerService.debug("ActivityProcess:final lef process --- user {}, actId :{}, name:{}, leftProcess:{}", userId, actId, baseConf.getName(),
                    leftProcess);*/
        } catch (Exception e) {
            LoggerService.error("User :{}, get Activity left process:{} , error", userId, actId, e);
        }
        return leftProcess;
    }

    public List<ActivityExhibitionItem> getActivityExhibitionList(GameLanguage language) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        for (ActivityManager manager : managerMap.values()) {
            retList.addAll(manager.getValidActivityExhibitionItems(language));
        }
        return retList;
    }

    public List<LotteryActivityMessage> getLotteryActivityMessages(UserInfo user) {
        List<LotteryActivityMessage> list = Lists.newArrayList();
        for (ActivityManager manager : managerMap.values()) {
            if (manager instanceof LotteryActivityManager) {
                List<ItemActivityMessage> temps = ((LotteryActivityManager) manager).getClientValidActivitys(user);
                for (ItemActivityMessage temp : temps) {
                    if (temp instanceof LotteryActivityMessage) {
                        list.add((LotteryActivityMessage) temp);
                    }
                }
            }
        }
        return list;
    }

    public List<ExchangeActivityMessage> getExchangeActivityMessages(UserInfo user) {
        List<ExchangeActivityMessage> list = Lists.newArrayList();
        for (ActivityManager manager : managerMap.values()) {
            if (manager instanceof ExchangeActivityManager) {
                List<ItemActivityMessage> temps = ((ExchangeActivityManager) manager).getClientValidActivitys(user);
                for (ItemActivityMessage temp : temps) {
                    if (temp instanceof ExchangeActivityMessage) {
                        list.add((ExchangeActivityMessage) temp);
                    }
                }
            }
        }
        return list;
    }

    public List<TurntableActivityMessage> getTurntableActivityMessage(UserInfo user) {
        List<TurntableActivityMessage> list = Lists.newArrayList();
        for (ActivityManager manager : managerMap.values()) {
            if (manager instanceof TurntableActivityManager) {
                List<TurntableActivityMessage> temps = ((TurntableActivityManager) manager).getClientValidActivitys(user);
                list.addAll(temps);
            }
        }
        return list;
    }

    public boolean isActivtyBoardOpen(UserInfo user, int lastSyncTime) {
        GameLanguage language = user.getLanguage();
        List<ActivityExhibitionItem> itemList = getActivityExhibitionList(language);
        boolean activityBoardOpen = false;
        for (ActivityExhibitionItem item : itemList) {
            long id = item.id;
            ActivityBaseConf conf = getActivityBaseConf(id);
            if (conf != null && conf.getBeginTime() > lastSyncTime) {
                activityBoardOpen = true;
                break;
            }
        }
        return activityBoardOpen;

    }

    @SuppressWarnings("unchecked")
    public void loadWelfares() {
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
            String sql = "select * from welfares";
            List<Welfare> list = (List<Welfare>) dbTool.getJdbcTemplate().query(sql, new ResultSetExtractor() {

                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<Welfare> resList = Lists.newArrayList();
                    while (rs.next()) {
                        int id = rs.getInt("id");
                        Welfare w = new Welfare();
                        try {
                            w.processRow(rs);
                        } catch (Exception e) {
                            LoggerService.error("load Welfare error, id=" + id, e);
                            continue;
                        }
                        resList.add(w);
                    }
                    return resList;
                }

            });
            this.welfares = list;
        } catch (Exception e) {
            LoggerService.error("load Welfare error;", e);
        }
    }

    public List<Welfare> getWelfares() {
        return welfares;
    }

    public ViewInviteDisplay getInviteDisplay() {
        InviteDisplayManager m = (InviteDisplayManager) getActivityManagerByType(ActivityType.inviteDisplay);
        if (m != null) {
            return m.getDisplayConf();
        } else {
            return null;
        }
    }

    public void onBootstrap() {
        try {
            this.loadAllActivity();
            for (ActivityManager manager : managerList) {
                switch (manager.getType()) {
                    case cycleGroup:
                    case accumulateConsume:
                    case Consume:
                    case paymentPackage:
                    case OpenCustom:
                        try {
                            LoggerService.debug("onBootstrap checkActivityStatus :type ={}", manager.getType());
                            manager.checkStatus();
                        } catch (Exception e) {
                            LoggerService.error(" onBootstrap checkActivityStatus error manager:" + manager.getType(), e);

                        }
                        break;
                    default:
                        break;
                }
            }
        } catch (Throwable e) {
            LoggerService.error(" activity config manager onBootstrap checkActivityStatus error.", e);
        }

    }

    public List<ActivityBaseConf> getAllActivityBaseConf() {
        List<ActivityBaseConf> list = new ArrayList<ActivityBaseConf>();
        list.addAll(this.published.all.values());
        return list;
    }

    public void changeActivityDebugStatus(long id, String operationName, Exception e) {
        ActivityDebugStatus status = debugStatusMap.get(id);
        if (status == null) {
            status = new ActivityDebugStatus();
            status.id = id;
            debugStatusMap.put(id, status);
        }
        status.operationName = operationName;
        status.updateTime = Time.nowLong();
        status.e = e;
    }

    public ActivityDebugStatus getActivityDebugStatus(long id) {
        return debugStatusMap.get(id);
    }
    
    public void loadServerLoopCloseTime(int serverId) {
        String sql = "select close_time from server_loop_close_time where server_id =? ";
        Long time = (Long) dbTool.getJdbcTemplate().query(sql, new Object[] { serverId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getLong("close_time");
                }
                return new Long(0);
            }

        });
        if (time > Integer.MAX_VALUE) {
            time = time / 1000;
        }
        this.server_loop_close_time = time.intValue();
        SystemConfigService.instance.setServerLoopCloseTime();
    }
    
    public int getServerLoopCloseTime() {
        return server_loop_close_time;
    }

}

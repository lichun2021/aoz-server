package com.camelgames.alliancebattleserver.rpc;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.mina.core.session.IoSession;

import com.camelgames.alliancebattleserver.GameStorageManager;
import com.camelgames.alliancebattleserver.schedule.ScheduleEvent;
import com.camelgames.alliancebattleserver.schedule.ScheduleEventManager;
import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.alliancebattleserver.service.BattleUserService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.world.WorldEntity;
import com.camelgames.alliancebattleserver.world.WorldMessage;
import com.camelgames.alliancebattleserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.log.LogItem;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.rpc.RPCWarning;
import com.camelgames.storage.Context;
import com.camelgames.storage.Entry;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class RequestContext implements Context {
    HttpServletRequest httpRequest;
    HttpServletResponse httpResponse;
    RequestMessage currentRequest;
    ScheduleEvent currentEvent;
    RPCMethod rpcMethod;
    static ThreadLocal<RequestContext> localContext = new ThreadLocal<RequestContext>();
    long startTime;
    long endTime;
    JdbcDBTool dbTool;
    GameStorageManager storageManager;
    IoSession ioSession;
    Map<String, Entry> cache = new HashMap<String, Entry>();
    LinkedHashMap<String, WorldEntity> worldCache;
    List<ScheduleEvent> events;
    List<ScheduleEvent> outLinkEvents;

    LogItem logItem = new LogItem();
    List<WorldMessage> worldMessages = new ArrayList<WorldMessage>();
    Map<Long, ViewAlliBattleUpdataUserData> userDataMap = new HashMap<Long, ViewAlliBattleUpdataUserData>();

    String ip = null;
    RPCWarning warning;
    String tokenId;
    boolean testRequest;
    CrossUser currentUser;
    long warId;
    Map<Long, List<RewardLog>> rewardLogs;

    long watcherUserId;
    int watcherServerId = -1;

    private String contextName;
    long lockTime = 0; //用于统计每一个RequestContext处理时候Lock的消耗，用来做lock相关的优化,单位是毫秒
    long battleTime = 0; //用于统计每一个RequestContext处理时候调用战斗引擎相关的消耗，单位是毫秒

    static public RequestContext newInstance() {
        RequestContext requestContext = new RequestContext();
        return requestContext;
    }

    public RequestMessage getCurrentRequest() {
        return currentRequest;
    }

    public void setCurrentRequest(RequestMessage request) {
        this.currentRequest = request;
    }

    protected RequestContext() {
        dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        storageManager = (GameStorageManager) ApplicationBeanFactory.getBean("storageManager");
        startTime = Time.nowLong();

    }

    public RPCMethod getRpcMethod() {
        return rpcMethod;
    }

    public CrossUser getUser() {
        return currentUser;
    }

    public void setRpcMethod(RPCMethod rpcMethod) {
        this.rpcMethod = rpcMethod;
    }

    public int getTime() {
        return (int) (endTime - startTime);
    }

    public void begin() {
        if (localContext.get() != null) {
            RequestContext oldContext = localContext.get();
            try {
                oldContext.fail();
                LoggerService.error(Thread.currentThread().getName() + " found a uncleared context, ", oldContext.getLogItem().toString());
            } catch (Throwable e) {
                LoggerService.error("clear a uncleared context failed, " + oldContext.getLogItem().toString(), e);
            } finally {
                oldContext.clear();
            }
        }
        localContext.set(this);
        try {
            storageManager.beginTransaction(this);
        } catch (Throwable e) {
            LoggerService.error("begin transaction failed", e);
        }
        startTime = Time.nowLong();
    }

    public void clear() {
        cache.clear();
        if (worldCache != null) {
            worldCache.clear();
        }
        if (events != null) {
            events.clear();
        }
        worldCache = null;
        cache = null;
        events = null;
        currentUser = null;
        localContext.set(null);
    }

    @Override
    public void end() {

        try {
            storageManager.commitTransaction();
            submitAllEvents();
        } catch (Exception e) {
            e.printStackTrace();
            try {
                storageManager.rollTransaction();
            } catch (Exception e1) {
                LoggerService.error("rollback failed after commit failed", e);
            }
            LoggerService.error("commit failed", e);
            throw RPCExceptions.error(RPCErrorType.ErrorInvokeError);
        }

        endTime = Time.nowLong();
    }

    public void syncViewData() {
    }

    public void sendAllMessages() {
        if (worldMessages != null) {
            for (WorldMessage message : worldMessages) {
                WorldMessageManager.instance.commitToSend(message);
            }
        }
        for (Long userId : userDataMap.keySet()) {
            ViewAlliBattleUpdataUserData userData = userDataMap.get(userId);
            WorldMessageManager.instance.commitToSend(WorldMessageManager.instance.createUpdateUserDataMessage(userData, userId));
        }
    }

    @Override
    public void fail() {
        try {
            storageManager.rollTransaction();
        } catch (Exception e) {
            LoggerService.error("rollback db failed", e);
        }
        endTime = Time.nowLong();

    }

    @Override
    public Map<String, Entry> getCache() {
        return cache;
    }

    public LinkedHashMap<String, WorldEntity> getWorldEntityCache() {
        if (worldCache == null) {
            worldCache = new LinkedHashMap<String, WorldEntity>();
        }
        return worldCache;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public String getName() {
        return this.getRpcMethod().getAction().toString();
    }

    public IoSession getIoSession() {
        return ioSession;
    }

    public void setIoSession(IoSession ioSession) {
        this.ioSession = ioSession;
    }

    public static void addRequestLogExtData(String key, String value) {
        RequestContext context = localContext.get();
        if (context.logItem.params == null) {
            context.logItem.params = new LinkedHashMap<String, String>();
        }
        context.logItem.params.put(key, value);
    }

    public String getIp() {
        try {
            if (ip == null && this.ioSession != null) {
                ip = ((InetSocketAddress) ioSession.getRemoteAddress()).getAddress().getHostAddress();
            }
        } catch (Exception e) {
            // String actionName = rpcMethod != null && rpcMethod.getAction() !=
            // null ? rpcMethod.getAction().name() : "";
            // LoggerService.error("parse context ip error,action={} iosession={}",
            // actionName, ioSession.toString());
        }
        if (ip == null && httpRequest != null) {
            ip = httpRequest.getHeader("X-Real-IP");
            if (ip == null) {
                ip = httpRequest.getRemoteAddr();
            }
        }
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public RPCWarning getWarning() {
        return warning;
    }

    public void setWarning(RPCWarning warning) {
        this.warning = warning;
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }

    public boolean isTestRequest() {
        return testRequest;
    }

    public void setTestRequest(boolean testRequest) {
        this.testRequest = testRequest;
    }

    public HttpServletRequest getHttpRequest() {
        return httpRequest;
    }

    public void setHttpRequest(HttpServletRequest httpRequest) {
        this.httpRequest = httpRequest;
    }

    public HttpServletResponse getHttpResponse() {
        return httpResponse;
    }

    public void setHttpResponse(HttpServletResponse httpResponse) {
        this.httpResponse = httpResponse;
    }

    public static void addCachedWorldEntity(WorldEntity entity) {
        RequestContext context = localContext.get();
        WorldEntity oldEntity = context.getWorldEntityCache().get(entity.getEntityName());
        if (oldEntity != null && !oldEntity.isDeleted()) {
        }
        context.getWorldEntityCache().put(entity.getEntityName(), entity);
    }

    public static void removeCacheWorldEntity(WorldEntity entity) {
        localContext.get().getWorldEntityCache().remove(entity.getEntityName());
    }

    public static WorldEntity getCachedWorldEntity(String name) {
        RequestContext context = localContext.get();
        if (context == null) {
            throw RPCExceptions.unknow();
        }
        return context.getWorldEntityCache().get(name);
    }

    public static void addWorldMessage(WorldMessage message) {
        RequestContext context = localContext.get();
        if (context == null) {
            throw RPCExceptions.unknow();
        }
        context.sendMessage(message);
    }

    public static List<WorldMessage> getWorldMessages() {
        RequestContext context = localContext.get();
        if (context == null) {
            throw RPCExceptions.unknow();
        }
        return context.worldMessages;
    }

    public static void addScheduleEvent(ScheduleEvent event) {
        RequestContext context = localContext.get();
        if (context.events == null) {
            context.events = new ArrayList<ScheduleEvent>();
        }
        context.events.add(event);
    }

    public static void addRewardLog(long userId, RewardLog rewardLog) {
        rewardLog.userId = userId;
        RequestContext context = localContext.get();
        if (context.rewardLogs == null) {
            context.rewardLogs = new HashMap<Long, List<RewardLog>>();
        }
        List<RewardLog> rewards = context.rewardLogs.get(userId);
        if (rewards == null) {
            rewards = new ArrayList<RewardLog>();
            context.rewardLogs.put(userId, rewards);
        }
        rewards.add(rewardLog);
    }

    private void submitAllEvents() {
        if (events != null) {
            for (ScheduleEvent event : events) {
                ScheduleEventManager.instance.submitOnCommit(event);
            }
        }

        if (outLinkEvents != null) {
            for (ScheduleEvent event : outLinkEvents) {
                ScheduleEventManager.instance.submitOutLinkEventOnCommit(event);
            }
        }

    }

    public ScheduleEvent getCurrentEvent() {
        return currentEvent;
    }

    public void setCurrentEvent(ScheduleEvent event) {
        this.currentEvent = event;
    }

    public static LogItem getCurrentLogItem() {
        RequestContext context = localContext.get();
        return context.getLogItem();
    }

    public static String getCurrentContextName() {
        try {
            RequestContext context = localContext.get();
            if (context != null) {
                if (context.currentRequest != null) {
                    return context.rpcMethod.getAction().toString();
                } else if (context.currentEvent != null) {
                    return context.currentEvent.getClass().getSimpleName();
                } else if (context.contextName != null) {
                    return context.contextName;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public LogItem getLogItem() {
        if (currentRequest != null) {
            logItem.name = rpcMethod.getAction().toString();
            if (logItem.params == null) {
                logItem.params = new LinkedHashMap<String, String>();
            }
            logItem.params.putAll(JsonUtils.fromStringToMap(currentRequest.toString()));
            logItem.userId = getUser() != null ? getUser().getId() : null;
            logItem.type = 0;
        } else if (currentEvent != null) {
            if (currentEvent.getLogName() != null) {
                logItem.name = currentEvent.getLogName();
            } else {
                logItem.name = currentEvent.getClass().getSimpleName();
            }
            logItem.type = 1;
        }
        logItem.timestamp = Time.nowLong();
        logItem.time = getTime();
        logItem.rewards = rewardLogs;
        return logItem;
    }

    public Long getUserId() {
        CrossUser user = getUser();
        if (user == null) {
            return 0L;
        } else {
            return user.getId();
        }
    }

    public void setCurrentUser(long userId) {
        if (userId > 0) {
            currentUser = BattleUserService.instance.getUser(userId);
            if (currentUser != null) {
                // 确认用户warId
                warId = AllianceWarService.instance.getAllianceCurrentWarId(currentUser.getAllianceId());
            }

        }
    }

    public void sendMessage(WorldMessage message) {
        this.worldMessages.add(message);
    }

    public static ViewAlliBattleUpdataUserData getAlliBattleUpdateUserData(long userId) {
        try {
            RequestContext context = localContext.get();
            if (context != null) {
                return context.getUserUpataData(userId);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        LoggerService.error("getAlliBattleUpdateUserData userId:{} no context ", userId, new RuntimeException());
        return new ViewAlliBattleUpdataUserData();
    }

    private ViewAlliBattleUpdataUserData getUserUpataData(long userId) {
        if (this.userDataMap.containsKey(userId)) {
            return this.userDataMap.get(userId);
        } else {
            ViewAlliBattleUpdataUserData newData = new ViewAlliBattleUpdataUserData();
            userDataMap.put(userId, newData);
            return newData;
        }
    }

    public long getCurrentWarId() {
        return warId;
    }

    public void setContextName(String contextName) {
        this.contextName = contextName;

    }

    public void setCurrentWatcher(Long userId) {
        this.watcherUserId = userId;
    }

    public void setCurrentServer(Integer fromServerId) {
        this.watcherServerId = fromServerId;
    }

    public boolean isWatcher() {
        return watcherUserId > 0;
    }

    public void setCurrentWarId(long watchWarId) {
        this.warId = watchWarId;
    }

    public long getWatchUser() {
        return this.watcherUserId;
    }

    public int getWatchServer() {
        return this.watcherServerId;
    }

    public static void addOuterEvent(ScheduleEvent event) {
        RequestContext context = localContext.get();
        if (context.outLinkEvents == null) {
            context.outLinkEvents = new ArrayList<ScheduleEvent>();
        }
        context.outLinkEvents.add(event);
    }

    public static void addLockCost(long t) {
        RequestContext context = localContext.get();
        if (context != null) {
            context.lockTime += t;
        }
    }

    public static void addBattleCost(long t) {
        RequestContext context = localContext.get();
        if (context != null) {
            context.battleTime += t;
        }
    }

    public long getLockTime() {
        return lockTime;
    }

    public long getBattleTime() {
        return battleTime;
    }

}

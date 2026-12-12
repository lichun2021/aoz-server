package com.camelgames.legendwarserver.rpc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.locks.ReentrantLock;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.apache.mina.core.session.IoSession;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagTask;
import com.camelgames.doomsdayserver.log.LogItem;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWVoid;
import com.camelgames.legendwarserver.Bootstrap;
import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarArmy;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.bean.LegendWarTitan;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.schedule.LegendScheduleEvent;
import com.camelgames.legendwarserver.schedule.LegendScheduleEventManager;
import com.camelgames.legendwarserver.service.LegendSystemConfigService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.WorldLegendEntity;
import com.camelgames.legendwarserver.world.WorldLegendMessage;
import com.camelgames.legendwarserver.world.WorldLegendMessageManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.rpc.RPCWarning;
import com.camelgames.storage.Context;
import com.camelgames.storage.Entry;
import com.camelgames.storage.EntryArray;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class RequestContext implements Context {
    HttpServletRequest httpRequest;
    HttpServletResponse httpResponse;
    RequestMessage currentRequest;
    LegendScheduleEvent currentEvent;
    RPCMethod rpcMethod;
    static ThreadLocal<RequestContext> localContext = new ThreadLocal<RequestContext>();
    static ThreadLocal<Map<String, ReentrantLock>> localLocks = new ThreadLocal<Map<String, ReentrantLock>>();

    long startTime;
    long endTime;
    JdbcDBTool dbTool;
    GameStorageManager storageManager;
    IoSession ioSession;

    Map<String, Entry> cache = new HashMap<String, Entry>();
    LinkedHashMap<String, WorldLegendEntity> worldCache;
    List<WorldLegendMessage> worldMessages;
    List<LegendScheduleEvent> events;
    Map<Long, List<RewardLog>> rewardLogs;
    LogItem logItem = new LogItem();

    RPCWarning warning;
    boolean openRewardLog = true;
    Map<Long, LegendCommonResponse> commonResponses;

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

        commonResponses = Maps.newHashMap();
    }

    public RPCMethod getRpcMethod() {
        return rpcMethod;
    }

    public void setRpcMethod(RPCMethod rpcMethod) {
        this.rpcMethod = rpcMethod;
    }

    public int getTime() {
        return (int) (endTime - startTime);
    }

    public Map<Long, LegendCommonResponse> getCommonResponses() {
        return Collections.unmodifiableMap(this.commonResponses);
    }

    public void begin() {
        if (localContext.get() != null) {
            RequestContext oldContext = localContext.get();
            try {
                oldContext.fail();
                LoggerService.error(Thread.currentThread().getName() + " found a uncleared context, ", oldContext.getLogItem().toString());
            } catch (Throwable e) {
                LoggerService.error(Thread.currentThread().getName() + " clear a uncleared context failed, " + oldContext.getLogItem().toString(), e);
            } finally {
                oldContext.clear();
            }
        }
        localContext.set(this);
        Map<String, ReentrantLock> locks = localLocks.get();
        if (locks != null && locks.size() > 0) {
            LoggerService.error(Thread.currentThread().getName() + " found unlocked entity");
            for (Map.Entry<String, ReentrantLock> entry : locks.entrySet()) {
                ReentrantLock lck = entry.getValue();
                while (lck.getHoldCount() > 0) {
                    lck.unlock();
                }
                String lockInstanceName = lck.toString().replace("java.util.concurrent.locks.ReentrantLock@", "");
                LoggerService.debug("thread {} trans {} illegal unlock {} {}", Thread.currentThread().getName(), getCurrentContextName(), entry.getKey(), lockInstanceName);
            }
            locks.clear();
        }
        startTime = Time.nowLong();
        try {
            storageManager.beginTransaction(this);
        } catch (Throwable e) {
            LoggerService.error(Thread.currentThread().getName() + " begin transaction failed", e);
        }
    }

    public void logCacheInfo() {
        if (Bootstrap.isStarted() && LegendSystemConfigService.instance.isLogDBOperation() && cache.size() > 0) {
            int troopCount = 0;
            int cityCount = 0;
            int taskArrayCount = 0;
            int userInfoCount = 0;
            int titanArrayCount = 0;
            int taskSingleCount = 0;
            for (Entry e : cache.values()) {
                if (e instanceof LegendUserInfo) {
                    userInfoCount++;
                } else if (e instanceof LegendWarTroop) {
                    troopCount++;
                } else if (e instanceof LegendWarNodeCity) {
                    cityCount++;
                } else if (e instanceof LegendWarFlagTask) {
                    taskSingleCount++;
                } else if (e instanceof EntryArray) {
                    List<EntryObject> eArray = ((EntryArray) e).getArray();
                    if (eArray != null && eArray.size() > 0) {
                        EntryObject object = eArray.get(0);
                        if (object instanceof LegendWarFlagTask) {
                            taskArrayCount++;
                        } else if (object instanceof LegendWarTitan) {
                            titanArrayCount++;
                        }
                    }

                }
            }

            LoggerService.logEntryObjectStat(getCurrentContextName(), this.endTime, this.endTime - this.startTime, cache.size(), troopCount, userInfoCount,
                    cityCount, taskArrayCount, taskSingleCount, titanArrayCount);
            if (cache.size() > 5 && LegendSystemConfigService.instance.isLogDBOperationDetail()) {
                LoggerService.debug("debug cache info! contextName={}, cache=\n{}\n", getCurrentContextName(), getDebugLogInfo(cache));
            }
        }
    }

    private String getDebugLogInfo(Map<String, Entry> cache) {
        StringBuilder sb = new StringBuilder();
        TreeMap<String, String> cacheDebugMap = new TreeMap<>();

        for (java.util.Map.Entry<String, Entry> e : cache.entrySet()) {
            String key = e.getKey();
            Entry value = e.getValue();
            cacheDebugMap.put(key, value instanceof LegendWarArmy ? value.getClass().getSimpleName() : e.toString());
        }

        for (java.util.Map.Entry<String, String> e : cacheDebugMap.entrySet()) {
            sb.append(e.getKey()).append(":").append(e.getValue().toString()).append("\n");
        }

        return sb.toString();
    }

    public void clear() {
        logCacheInfo();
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
        localContext.set(null);
    }

    @Override
    public void end() {
        try {
            storageManager.commitTransaction();
            submitAllEvents();
        } catch (Exception e) {
            LoggerService.error(Thread.currentThread().getName() + " commit failed, try rollback", e);
            try {
                storageManager.rollTransaction();
            } catch (Exception e1) {
                LoggerService.error(Thread.currentThread().getName() + " rollback failed after commit failed", e1);
            }
            e.printStackTrace();
            throw RPCExceptions.error(RPCErrorType.ErrorInvokeError);
        }

        endTime = Time.nowLong();
    }

    public void syncAllViewData() {

    }

    public void syncViewData() {

    }

    public void sendAllMessages() {
        if (worldMessages != null) {
            for (WorldLegendMessage message : worldMessages) {
                WorldLegendMessageManager.instance.commitToSend(message);
            }
        }
        Long currentUserId = null;
        if (this.getCurrentRequest() != null) {
            currentUserId = ((CrossRequestMessage) this.getCurrentRequest()).userId;
        }
        if (this.commonResponses != null) {
            for (long userId : this.commonResponses.keySet()) {
                if (currentUserId != null && currentUserId == userId)
                    continue;
                WorldLegendUser lu = WorldLegendUserManager.getInstance().getUserRead(userId);
                if (lu == null) {
                    LoggerService.error("add message, user {} server is null", userId);
                    continue;
                }
                RPCLWVoid.Response sync = new RPCLWVoid.Response();
                sync.success = true;
                sync.sid = 0;
                sync.userId = userId;
                sync.commonResponse = this.getCommonResponse(userId).getMessage();

                WorldLegendMessage message = new WorldLegendMessage(lu.getServerId(), sync);
                WorldLegendMessageManager.instance.commitToSend(message);
            }
        }
    }

    @Override
    public void fail() {
        try {
            storageManager.rollTransaction();
        } catch (Exception e) {
            LoggerService.error(Thread.currentThread().getName() + " rollback request failed", e);
        }
        endTime = Time.nowLong();
    }

    @Override
    public Map<String, Entry> getCache() {
        return cache;
    }

    public LinkedHashMap<String, WorldLegendEntity> getWorldEntityCache() {
        if (worldCache == null) {
            worldCache = new LinkedHashMap<String, WorldLegendEntity>();
        }
        return worldCache;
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

    public static void addRewardLogExtData(String key, String value) {
        RequestContext context = localContext.get();
        if (context.logItem.rewardExts == null) {
            context.logItem.rewardExts = new LinkedHashMap<String, String>();
        }
        context.logItem.rewardExts.put(key, value);
    }

    public RPCWarning getWarning() {
        return warning;
    }

    public void setWarning(RPCWarning warning) {
        this.warning = warning;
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

    public static void addCachedWorldEntity(WorldLegendEntity entity) {
        RequestContext context = localContext.get();
        WorldLegendEntity oldEntity = context.getWorldEntityCache().get(entity.getEntityName());

        if (oldEntity != null && !oldEntity.isDeleted()) {
            boolean showError = true;
            if (oldEntity instanceof LegendMapNode) {
                LegendMapNode mapNode = (LegendMapNode) oldEntity;
                if (mapNode.isBlock() || mapNode.isEmpty()) {
                    showError = false;
                }
            }
            if (showError) {
                LoggerService.error("error double add cache entity {}", entity.getEntityName());
            }
        }
        context.getWorldEntityCache().put(entity.getEntityName(), entity);
    }

    public static void removeCacheWorldEntity(WorldLegendEntity entity) {
        localContext.get().getWorldEntityCache().remove(entity.getEntityName());
    }

    public static WorldLegendEntity getCachedWorldEntity(String name) {
        RequestContext context = localContext.get();
        if (context == null) {
            throw RPCExceptions.unknow();
        }
        return context.getWorldEntityCache().get(name);
    }

    public static void addWorldMessage(WorldLegendMessage message) {
        RequestContext context = localContext.get();
        if (context == null) {
            throw RPCExceptions.unknow();
        }
        getWorldMessages().add(message);
    }

    public static List<WorldLegendMessage> getWorldMessages() {
        RequestContext context = localContext.get();
        if (context.worldMessages == null) {
            context.worldMessages = new ArrayList<WorldLegendMessage>();
        }
        return context.worldMessages;
    }

    public static void addScheduleEvent(LegendScheduleEvent event) {
        RequestContext context = localContext.get();
        if (context.events == null) {
            context.events = new ArrayList<LegendScheduleEvent>();
        }
        context.events.add(event);
    }

    public static void addRewardLog(long userId, RewardLog rewardLog) {
        rewardLog.userId = userId;
        RequestContext context = localContext.get();
        if (context.openRewardLog) {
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
    }

    private void submitAllEvents() {
        if (events != null) {
            for (LegendScheduleEvent event : events) {
                LegendScheduleEventManager.instance.submitOnCommit(event);
            }
        }
    }

    public LegendScheduleEvent getCurrentEvent() {
        return currentEvent;
    }

    public void setCurrentEvent(LegendScheduleEvent event) {
        this.currentEvent = event;
    }

    public static LogItem getCurrentLogItem() {
        RequestContext context = localContext.get();
        return context.getLogItem();
    }

    public static boolean isCurrentContextLog() {
        RequestContext context = localContext.get();
        if (context != null) {
            return context.isLog();
        }
        return false;
    }

    public boolean isLog() {
        if (currentRequest != null) {
            if (!currentRequest.isLog()) {
                return false;
            }
        } else if (currentEvent != null) {
            if (!currentEvent.isLog()) {
                return false;
            }
        }
        return true;
    }

    public static String getCurrentContextName() {
        try {
            RequestContext context = localContext.get();
            if (context != null) {
                if (context.currentRequest != null) {
                    return context.rpcMethod.getAction().toString();
                } else if (context.currentEvent != null) {
                    String name = context.currentEvent.getClass().getSimpleName();
                    if (StringUtils.isEmpty(name)) {
                        name = context.currentEvent.getClass().toString();
                    }
                    return name;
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
            logItem.userId = this.getUserId();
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

    public static void closeRewardLog() {
        RequestContext context = localContext.get();
        if (context != null) {
            context.openRewardLog = false;
        }
    }

    public static void openRewardLog() {
        RequestContext context = localContext.get();
        if (context != null) {
            context.openRewardLog = true;
        }
    }

    public static void addHoldLock(String name, ReentrantLock lock) {
        Map<String, ReentrantLock> lockMap = localLocks.get();
        if (lockMap == null) {
            lockMap = new HashMap<String, ReentrantLock>();
            localLocks.set(lockMap);
        }
        lockMap.put(name, lock);
    }

    public static void removeHoldLock(String name) {
        Map<String, ReentrantLock> lockMap = localLocks.get();
        if (lockMap == null) {
            lockMap = new HashMap<String, ReentrantLock>();
            localLocks.set(lockMap);
        }
        lockMap.remove(name);
    }

    public long getUserId() {
        long userId = UserInfo.NO_USER;
        if (this.currentRequest instanceof CrossRequestMessage) {
            CrossRequestMessage crm = (CrossRequestMessage) currentRequest;
            if (crm.userId != null) {
                userId = crm.userId;
            }
        }
        return userId;
    }

    public LegendCommonResponse getCommonResponse(long userId) {
        LegendCommonResponse commonResponse = commonResponses.get(userId);
        if (commonResponse == null) {
            commonResponse = new LegendCommonResponse(this);
            commonResponses.put(userId, commonResponse);
        }
        return commonResponse;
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

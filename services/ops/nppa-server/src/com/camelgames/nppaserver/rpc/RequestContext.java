package com.camelgames.nppaserver.rpc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.mina.core.session.IoSession;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.log.LogItem;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.nppa.RPCNppaVoid;
import com.camelgames.nppaserver.GameStorageManager;
import com.camelgames.nppaserver.schedule.NppaScheduleEvent;
import com.camelgames.nppaserver.schedule.NppaScheduleEventManager;
import com.camelgames.nppaserver.service.LoggerService;
import com.camelgames.nppaserver.world.WorldNppaEntity;
import com.camelgames.nppaserver.world.WorldNppaMessage;
import com.camelgames.nppaserver.world.WorldNppaMessageManager;
import com.camelgames.nppaserver.world.WorldNppaUser;
import com.camelgames.nppaserver.world.WorldNppaUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.rpc.RPCWarning;
import com.camelgames.storage.Context;
import com.camelgames.storage.Entry;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class RequestContext implements Context {
    HttpServletRequest httpRequest;
    HttpServletResponse httpResponse;
    RequestMessage currentRequest;
    NppaScheduleEvent currentEvent;
    RPCMethod rpcMethod;
    static ThreadLocal<RequestContext> localContext = new ThreadLocal<RequestContext>();
    static ThreadLocal<Map<String, ReentrantLock>> localLocks = new ThreadLocal<Map<String, ReentrantLock>>();

    long startTime;
    long endTime;
    JdbcDBTool dbTool;
    GameStorageManager storageManager;
    IoSession ioSession;

    Map<String, Entry> cache = new HashMap<String, Entry>();
    LinkedHashMap<String, WorldNppaEntity> worldCache;
    List<WorldNppaMessage> worldMessages;
    List<NppaScheduleEvent> events;
    Map<Long, List<RewardLog>> rewardLogs;
    LogItem logItem = new LogItem();

    RPCWarning warning;
    boolean openRewardLog = true;
    Map<Long, NppaCommonResponse> commonResponses;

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

    public Map<Long, NppaCommonResponse> getCommonResponses() {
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
        try {
            storageManager.beginTransaction(this);
        } catch (Throwable e) {
            LoggerService.error(Thread.currentThread().getName() + " begin transaction failed", e);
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
            for (WorldNppaMessage message : worldMessages) {
                WorldNppaMessageManager.instance.commitToSend(message);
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
                WorldNppaUser lu = WorldNppaUserManager.getInstance().getUserRead(userId);
                if (lu == null) {
                    LoggerService.error("add message, user {} server is null", userId);
                    continue;
                }
                RPCNppaVoid.Response sync = new RPCNppaVoid.Response();
                sync.success = true;
                sync.sid = 0;
                sync.userId = userId;
                sync.commonResponse = this.getCommonResponse(userId).getMessage();

                WorldNppaMessage message = new WorldNppaMessage(lu.getServerId(), sync);
                WorldNppaMessageManager.instance.commitToSend(message);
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

    public LinkedHashMap<String, WorldNppaEntity> getWorldEntityCache() {
        if (worldCache == null) {
            worldCache = new LinkedHashMap<String, WorldNppaEntity>();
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

    public static void addCachedWorldEntity(WorldNppaEntity entity) {
        RequestContext context = localContext.get();
        WorldNppaEntity oldEntity = context.getWorldEntityCache().get(entity.getEntityName());

        if (oldEntity != null && !oldEntity.isDeleted()) {
            boolean showError = true;
            if (showError) {
                LoggerService.error("error double add cache entity {}", entity.getEntityName());
            }
        }
        context.getWorldEntityCache().put(entity.getEntityName(), entity);
    }

    public static void removeCacheWorldEntity(WorldNppaEntity entity) {
        localContext.get().getWorldEntityCache().remove(entity.getEntityName());
    }

    public static WorldNppaEntity getCachedWorldEntity(String name) {
        RequestContext context = localContext.get();
        if (context == null) {
            throw RPCExceptions.unknow();
        }
        return context.getWorldEntityCache().get(name);
    }

    public static void addWorldMessage(WorldNppaMessage message) {
        RequestContext context = localContext.get();
        if (context == null) {
            throw RPCExceptions.unknow();
        }
        getWorldMessages().add(message);
    }

    public static List<WorldNppaMessage> getWorldMessages() {
        RequestContext context = localContext.get();
        if (context.worldMessages == null) {
            context.worldMessages = new ArrayList<WorldNppaMessage>();
        }
        return context.worldMessages;
    }

    public static void addScheduleEvent(NppaScheduleEvent event) {
        RequestContext context = localContext.get();
        if (context.events == null) {
            context.events = new ArrayList<NppaScheduleEvent>();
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
            for (NppaScheduleEvent event : events) {
                NppaScheduleEventManager.instance.submitOnCommit(event);
            }
        }
    }

    public NppaScheduleEvent getCurrentEvent() {
        return currentEvent;
    }

    public void setCurrentEvent(NppaScheduleEvent event) {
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
                    return context.currentEvent.getClass().getSimpleName();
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

    public NppaCommonResponse getCommonResponse(long userId) {
        NppaCommonResponse commonResponse = commonResponses.get(userId);
        if (commonResponse == null) {
            commonResponse = new NppaCommonResponse(this);
            commonResponses.put(userId, commonResponse);
        }
        return commonResponse;
    }

}

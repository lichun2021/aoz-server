package com.camelgames.doomsdayserver.rpc;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.CrossForwardOptimize;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerProtocol;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.log.LogItem;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.RPCCrossForward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattleUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.trans.TranslateEvent;
import com.camelgames.doomsdayserver.trans.TranslateManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldEntity;
import com.camelgames.doomsdayserver.world.WorldMessage;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.rpc.RPCWarning;
import com.camelgames.storage.Context;
import com.camelgames.storage.Entry;
import com.camelgames.storage.MemcachedClientFactory;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.apache.mina.core.session.IoSession;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class RequestContext implements Context {
    HttpServletRequest httpRequest;
    HttpServletResponse httpResponse;
    RequestMessage currentRequest;
    RPCCrossForward.Request crossForwardRequest;
    ScheduleEvent currentEvent;
    RPCMethod rpcMethod;
    static ThreadLocal<RequestContext> localContext = new ThreadLocal<RequestContext>();
    static ThreadLocal<Map<String, ReentrantLock>> localLocks = new ThreadLocal<Map<String, ReentrantLock>>();

    long startTime;
    long endTime;
    RPCToken token;
    JdbcDBTool dbTool;
    GameStorageManager storageManager;
    IoSession ioSession;
    Map<Long, CommonResponse> commonResponses;
    Map<Long, RPCUpdateAlliBattleUserData.Response> battleUpdateUserDataMap;

    Map<String, Entry> cache = new HashMap<String, Entry>();
    LinkedHashMap<String, WorldEntity> worldCache;
    List<WorldMessage> worldMessages;
    List<WorldMessage> batchSyncMapDataCrossWorldMessage; // 专门为时空之战跨服RPCSyncMapData.Response做的优化    
    List<ScheduleEvent> events;
    List<ScheduleEvent> outLinkEvents;
    List<TranslateEvent> transEvents;
    Map<Long, List<RewardLog>> rewardLogs;
    LogItem logItem = new LogItem();

    String ip = null;
    RPCWarning warning;
    String tokenId;
    boolean testRequest;
    UserInfo currentUser;
    boolean openRewardLog = true;
    String extraName;

    long lockTime = 0; //用于统计每一个RequestContext处理时候Lock的消耗，用来做lock相关的优化,单位是毫秒
    long battleTime = 0; //用于统计每一个RequestContext处理时候调用战斗引擎相关的消耗，单位是毫秒
    int onlineTime = 0;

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
        dbTool = GameStorageManager.getInstance().getDbTool();
        storageManager = GameStorageManager.getInstance();
        startTime = Time.nowLong();
        lockTime = 0;
        battleTime = 0;
        onlineTime = 0;

        commonResponses = new HashMap<Long, CommonResponse>();
        battleUpdateUserDataMap = new HashMap<Long, RPCUpdateAlliBattleUserData.Response>();
    }

    public RPCMethod getRpcMethod() {
        return rpcMethod;
    }

    public CommonResponse getDefaultCommonResponse() {
        long userId = -1;
        if (getUser() != null) {
            userId = getUser().getId();
        }
        return getCommonResponse(userId);
    }

    public static ViewAlliBattleUpdataUserData getAlliBattleUpdateUserData(long userId) {
        if (localContext.get() != null) {
            RequestContext context = localContext.get();
            RPCUpdateAlliBattleUserData.Response response = context.battleUpdateUserDataMap.get(userId);
            if (response == null) {
                response = new RPCUpdateAlliBattleUserData.Response();
                response.success = true;
                response.userData = new ViewAlliBattleUpdataUserData();
                context.battleUpdateUserDataMap.put(userId, response);
            }
            return response.userData;
        } else {
            return new ViewAlliBattleUpdataUserData();
        }
    }

    public CommonResponse getCommonResponse(long userId) {
        CommonResponse commonResponse = commonResponses.get(userId);
        if (commonResponse == null) {
            commonResponse = new CommonResponse(this);
            commonResponses.put(userId, commonResponse);
        }
        return commonResponse;
    }

    public Map<Long, CommonResponse> getCommonResponses() {
        return Collections.unmodifiableMap(commonResponses);
    }

    public UserInfo getUser() {
        if (currentUser == null) {
            if (crossForwardRequest != null && crossForwardRequest.userId != UserInfo.NO_USER) {
                currentUser = AccountService.instance.getUserInfo(crossForwardRequest.userId);
            } else {
                if (token != null && token.hasProperty(ServerProtocol.key)) {
                    long uid = MathUtils.parseLong(token.getProperty(ServerProtocol.key));
                    currentUser = AccountService.instance.getUserInfo(uid);
                }
            }
        }
        if (currentUser != null) {
            errorTextLang = currentUser.getLanguage();
        }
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
                LoggerService.error(Thread.currentThread().getName() + " found a uncleared context, {} , current context is {}",
                        oldContext.getLogItem().toString(), this.getName());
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
            try {
                storageManager.rollTransaction();
            } catch (Throwable cleanup) {
                e.addSuppressed(cleanup);
            } finally {
                clear();
            }
            throw RPCExceptions.error(RPCErrorType.ErrorInvokeError,"Request transaction could not start");
        }
        startTime = Time.nowLong();
    }

    public void logCacheInfo() {
        if (cache != null && Bootstrap.isStarted() && SystemConfigService.instance.isLogDBOperation() && !cache.isEmpty()) {
            int userInfoCount = 0;
            for (Entry e : cache.values()) {
                if (e instanceof UserInfo) {
                    userInfoCount++;
                }
            }
            LoggerService.logEntryObjectStat(getCurrentContextName(), this.endTime, this.endTime - this.startTime, cache.size(), userInfoCount);
            if (ConstantConfig.is_allow_test_api) {
                long userId = this.getUser() != null ? this.getUser().getId() : 0;
                if (SystemConfigService.instance.isLogDBOperationDetail(getCurrentContextName())) {
                    LoggerService.debug("request context detail info! user {} context {} cache map {}", userId, getCurrentContextName(), cache);
                }
            }
            /*
            if (getCurrentContextName().startsWith("class com.camelgames.doomsdayserver.service.MailService$")) {
                LoggerService.debug("{} cache map {}", getCurrentContextName(), cache);
            }
            */
        }
    }

    private Runnable giftRollback;
    private List<Runnable> afterCommits;

    public static void onGiftRollback(Runnable rollback) {
        RequestContext context=localContext.get();
        if (context==null || context.giftRollback!=null) throw new IllegalStateException("Missing payment context");
        context.giftRollback=rollback;
    }

    public static void onAfterCommit(Runnable action) {
        RequestContext context = localContext.get();
        if (context == null) throw new IllegalStateException("Missing request context");
        if (context.afterCommits == null) {
            context.afterCommits = new ArrayList<Runnable>();
        }
        context.afterCommits.add(action);
    }

    private void compensateGift() {
        Runnable rollback=giftRollback;
        giftRollback=null;
        if (rollback!=null) rollback.run();
    }

    private void runAfterCommits() {
        List<Runnable> hooks = afterCommits;
        afterCommits = null;
        if (hooks != null) {
            for (Runnable hook : hooks) {
                hook.run();
            }
        }
    }

    public void clear() {
        if (cache == null) return;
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
        afterCommits = null;
        currentUser = null;
        Map<String, ReentrantLock> locks = localLocks.get();
        if (locks != null && locks.size() > 0) {
            LoggerService.error(Thread.currentThread().getName() + " clear state and found unlocked entity");
        }
        
        localContext.set(null);
    }

    @Override
    public void end() {
        try {
            if (MemcachedClientFactory.getInstance() != null && token != null) {
                RPCTokenManager rpcTokeManager = GameStorageManager.getInstance().getTokenManager();
                rpcTokeManager.saveToken(token);
            }
        } catch (Exception e) {
            LoggerService.error("save token failed", e);
        }

        try {
            storageManager.commitTransaction();
            giftRollback=null;
            submitAllEvents();
        } catch (Exception e) {
            afterCommits = null;
            LoggerService.error(Thread.currentThread().getName() + " commit failed, try rollback", e);
            try {
                storageManager.rollTransaction();
            } catch (Exception e1) {
                LoggerService.error(Thread.currentThread().getName() + " rollback failed after commit failed", e1);
            }
            compensateGift();
            throw RPCExceptions.error(RPCErrorType.ErrorInvokeError);
        }

        try {
            runAfterCommits();
        } catch (RuntimeException e) {
            LoggerService.error(Thread.currentThread().getName() + " after-commit failed", e);
            throw e;
        }

        endTime = Time.nowLong();
    }

    public void syncAllViewData() {
        for (long userId : this.getCommonResponses().keySet()) {
            CommonResponse commonResponse = this.getCommonResponse(userId);
            WorldMessageManager.instance.syncView(userId, commonResponse);
        }
    }

    public void syncViewData() {
        CommonResponse defaultCommonResponse = this.getDefaultCommonResponse();
        for (long userId : this.getCommonResponses().keySet()) {
            CommonResponse commonResponse = this.getCommonResponse(userId);
            if (commonResponse == defaultCommonResponse) {
                if (isTestRequest()) {
                    // 如果是测试api那么尝试同步
                    WorldMessageManager.instance.syncView(userId, commonResponse);
                }
                continue;
            }
            WorldMessageManager.instance.syncView(userId, commonResponse);
        }
    }

    public void syncCrossViewData() {
        if (WorldUserManager.getInstance() == null)
            return;
        if (CrossForwardOptimize.needOptimizeInB(this)) {
            return;
        }
        Map<Integer, List<RPCSync.Response>> crossSyncMap = Maps.newHashMap();
        for (long userId : this.commonResponses.keySet()) {
            if (!WorldUserManager.getInstance().exists(userId))
                continue;
            CommonResponse commonResponse = this.getCommonResponse(userId);
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (!commonResponse.isEmpty() && worldUser != null && !worldUser.isLocalUser() && worldUser.isOnline()) {
                List<RPCSync.Response> list = crossSyncMap.get(worldUser.getFromServerId());
                if (list == null) {
                    list = Lists.newArrayList();
                    crossSyncMap.put(worldUser.getFromServerId(), list);
                }
                RPCSync.Response syncResp = ViewService.instance.createSyncViewMessage(commonResponse);
                syncResp.crossSyncUserId = userId;
                list.add(syncResp);
            }
        }
        for (int svrId : crossSyncMap.keySet()) {
            List<RPCSync.Response> list = crossSyncMap.get(svrId);
            if (!list.isEmpty()) {
                WorldUser worldUser = WorldUserManager.getInstance().getUserRead(list.get(0).crossSyncUserId);
                WorldMessageManager.instance.commitToSendCrossServerWithRPCSyncMessage(worldUser, list);
            }
        }
    }

    public void sendAllMessages() {
        if (worldMessages != null) {
            for (WorldMessage message : worldMessages) {
                WorldMessageManager.instance.commitToSend(message);
            }
        }
        if (battleUpdateUserDataMap != null) {
            for (Long uid : battleUpdateUserDataMap.keySet()) {
                WorldMessage sendMessage = WorldMessageManager.instance.createMessage(battleUpdateUserDataMap.get(uid), uid);
                WorldMessageManager.instance.commitToSend(sendMessage);
            }
        }
        if (batchSyncMapDataCrossWorldMessage != null) {
            for (WorldMessage message : batchSyncMapDataCrossWorldMessage) {
                WorldMessageManager.instance.commitToSend(message);
            }
        }
    }

    @Override
    public void fail() {
        if (cache == null) return;
        try {
            if (MemcachedClientFactory.getInstance() != null && token != null) {
                RPCTokenManager rpcTokeManager = GameStorageManager.getInstance().getTokenManager();
                MemcachedClientFactory.getInstance().getClient().set(token.getId(), rpcTokeManager.getTimeout(), token);
            }
        } catch (Exception e) {
            LoggerService.error("save token failed", e);
        }
        try {
            afterCommits = null;
            storageManager.rollTransaction();
            compensateGift();
        } catch (Exception e) {
            LoggerService.error(Thread.currentThread().getName() + " rollback request failed", e);
        }
        endTime = Time.nowLong();
    }

    public RPCToken createToken(UserInfo uInfo) {
        this.currentUser = uInfo;
        RPCTokenManager tokenManager = GameStorageManager.getInstance().getTokenManager();

        RPCToken token = null;
        if (ioSession != null) {
            String tokenId = (String) ioSession.getAttribute("token");
            if (tokenId != null) {
                token = tokenManager.getToken(tokenId);
            }
        }
        if (token == null) {
            int resourceVersion = SSOService.instance.getBundleVersion(uInfo.getLoginChannel(), uInfo.getClientVersion());
            token = tokenManager.createToken(resourceVersion);
        }
        token.setProperty(ServerProtocol.key, uInfo.getId());
        this.token = token;
        if (!StringUtils.isEmpty(uInfo.getToken()) && StringUtils.equals(uInfo.getToken(), token.getId())) {
            tokenManager.removeToken(uInfo.getToken());
        }
        uInfo.setToken(token.getId());
        AccountService.instance.update(uInfo);
        if (ioSession != null) {
            ioSession.setAttribute("token", token.getId());
        }
        return token;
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

    public RPCToken getToken() {
        return token;
    }

    public void setToken(RPCToken token) {
        this.token = token;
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
            boolean showError = true;
            if (oldEntity instanceof MapNode) {
                MapNode mapNode = (MapNode) oldEntity;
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

    public static void removeCacheWorldEntity(WorldEntity entity) {
        if (entity != null) {
            localContext.get().getWorldEntityCache().remove(entity.getEntityName());
        }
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
        getWorldMessages().add(message);
    }

    public static List<WorldMessage> getWorldMessages() {
        RequestContext context = localContext.get();
        if (context.worldMessages == null) {
            context.worldMessages = new ArrayList<WorldMessage>();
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

    // 会调用第三方http服务的异步event,比如发送验证码会调用
    public static void addOutLinkEvent(ScheduleEvent event) {
        RequestContext context = localContext.get();
        if (context.outLinkEvents == null) {
            context.outLinkEvents = new ArrayList<ScheduleEvent>();
        }
        context.outLinkEvents.add(event);
    }

    public static void addTransEvent(TranslateEvent event) {
        RequestContext context = localContext.get();
        if (context.transEvents == null) {
            context.transEvents = new ArrayList<TranslateEvent>();
        }
        for (TranslateEvent event2 : context.transEvents) {
            if (StringUtils.equals(event.getEventId(), event2.getEventId())) {
                event2.addCallback(event.getCallbacks());
                return;
            }
        }
        context.transEvents.add(event);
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
            long time = Time.nowLong();
            for (ScheduleEvent event : events) {
                /*
                 * 当event期望执行时间小于event提交到线程池时间时候重新设置期望执行时间
                 * 以便更准确的估算event执行延迟                
                 */
                if (event.getStartTime() < time) {
                    event.setStartTime(time);
                }
                ScheduleEventManager.instance.submitOnCommit(event);
            }
        }
        if (transEvents != null) {
            for (TranslateEvent event : transEvents) {
                TranslateManager.instance.submitOnCommit(event);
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
                } else {
                    return context.getExtraName();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getExtraName() {
        return extraName;
    }

    public void setExtraName(String extraName) {
        this.extraName = extraName;
    }

    public static long getCurrentStartTime() {
        try {
            RequestContext context = localContext.get();
            return context != null ? context.startTime : 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0L;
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
        } else if (this.httpRequest != null) {
            String logName = (String) httpRequest.getAttribute("logName");
            if (logName != null) {
                logItem.name = logName;
            }
        }
        logItem.timestamp = Time.nowLong();
        logItem.time = getTime();
        logItem.rewards = rewardLogs;
        logItem.isHttpRequest = isHttpRequest();
        return logItem;
    }

    public boolean isHttpRequest() {
        return httpRequest != null;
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

    public AlliBattleSyncType getBattleFieldSyncType() {
        UserInfoExt extr = AccountExtService.instance.findUserInfoExt(getUser().getId());
        if (extr == null) {
            return AlliBattleSyncType.None;
        } else {
            return extr.getBattleFileSyncType();
        }
    }

    public Long getBattleFieldWarId() {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(getUser().getId());
        if (ext == null) {
            return 0L;
        } else {
            return ext.getBattleFieldWarId();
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

    public RPCCrossForward.Request getCrossForwardRequest() {
        return crossForwardRequest;
    }

    public void setCrossForwardRequest(RPCCrossForward.Request crossForwardRequest) {
        this.crossForwardRequest = crossForwardRequest;
    }

    public void setCurrentUser(UserInfo currentUser) {
        this.currentUser = currentUser;
    }

    public static void addBatchSyncMapDataCrossWorldMessage(WorldMessage message) {
        RequestContext context = localContext.get();
        if (context == null) {
            throw RPCExceptions.unknow();
        }
        getBatchSyncMapDataCrossWorldMessage().add(message);
    }

    public static List<WorldMessage> getBatchSyncMapDataCrossWorldMessage() {
        RequestContext context = localContext.get();
        if (context.batchSyncMapDataCrossWorldMessage == null) {
            context.batchSyncMapDataCrossWorldMessage = new ArrayList<WorldMessage>();
        }
        return context.batchSyncMapDataCrossWorldMessage;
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

    /**
     * 用于统计一段代码执行总时间,或者循环执行总次数
     */
    private StackMonitor monitor;

    public static void startMonitor(UserInfo... loginInvoke) {
        if (ValveManager.instance.getStackMonitor() <= 0) {
            return;
        }
        RequestContext context = localContext.get();
        if (context != null && context.monitor == null) {
            UserInfo user = loginInvoke == null || loginInvoke.length == 0 ? context.getUser() : loginInvoke[0];
            context.monitor = StackMonitor.of(user == null ? 0L : user.getId());
        }
    }

    public static void logMonitor(String stackKey) {
        if (ValveManager.instance.getStackMonitor() <= 0) {
            return;
        }
        RequestContext context = localContext.get();
        if (context != null && context.monitor != null) {
            context.monitor.log(stackKey);
        }
    }

    public static void stopMonitor() {
        if (ValveManager.instance.getStackMonitor() <= 0) {
            return;
        }
        RequestContext context = localContext.get();
        if (context == null || context.monitor == null) {
            return;
        }
        context.monitor.end();
        if (context.monitor.getStackTime() < ValveManager.instance.getStackMonitor()) {
            return;
        }
        String rpc = "";
        if (context.currentRequest != null) {
            rpc = context.rpcMethod.getAction().toString();
        } else if (context.currentEvent != null) {
            rpc = context.currentEvent.getLogName() != null ? context.currentEvent.getLogName() : context.currentEvent.getClass().getSimpleName();
        } else if (context.httpRequest != null) {
            rpc = (String) context.httpRequest.getAttribute("logName");
        }
        LoggerService.debug("StackMonitor {}, {}, {}", Thread.currentThread().getName(), rpc, JSON.toJSONString(context.monitor));
    }

    /**
     * 用于ErrorCustomCommon语言不对问题
     */
    public GameEnums.GameLanguage errorTextLang = GameEnums.GameLanguage.en_US;

    public static void setErrorTextLang(GameEnums.GameLanguage lang) {
        RequestContext context = localContext.get();
        if (context != null) {
            context.errorTextLang = lang;
        }
    }

    public static void addOnlineTime(int time) {
        RequestContext context = localContext.get();
        if (context != null) {
            context.onlineTime = time;
        }
    }

    public static void logOnlineTime() {
        RequestContext context = localContext.get();
        if (context != null && context.onlineTime > 0) {
            UserInfo user = context.getUser();
            if (user != null) {
                OperateLogService.instance.logDayOnlineTimeAsyc(user.getId(), context.onlineTime);
            }
        }
    }

}

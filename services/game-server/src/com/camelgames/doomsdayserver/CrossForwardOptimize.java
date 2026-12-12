package com.camelgames.doomsdayserver;

import java.util.HashSet;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ByteArrayResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RPCCrossCommonResponseSync;
import com.camelgames.doomsdayserver.messagepack.messages.RPCCrossForward;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCrossVoidResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCAction;
import com.camelgames.tools.Time;

/**
 * 专门针对时空,跨服激战情况下RPCCrossForward.Response做的优化,不走transaction
 * 
 * A跨服到B服, 后缀InA表示逻辑在A服执行,后缀InB表示逻辑在B服执行
 */
public class CrossForwardOptimize {

    /**
     * 参考巅峰:com.camelgames.alliancebattleserver.cross.client.TcpRPCResponseHandler.outerLinkExcutors()
     */
    private static ExecutorService executor = Executors.newFixedThreadPool(8, new CrossForwardOptimizeFactory());

    /**
     * true:不推RPCSync.Response, false:推RPCSync.Response
     * 时空,跨服激战时,A服用户跳到B服,每次syncMapData,都会给A服用户返回两条消息,数据是:
     * 第一条:{"br":false,"mapData":{"x":495,"width":16,"adtv":false,"y":495,"id":2,"nds":[],"height":16},"commResp":{"srv_t":1593507485},"succ":true,"err":0,"action":20003,"err_t":0,"sid":1024}
     * 第二条:{"commResp":{"srv_t":1593507485},"succ":true,"err":0,"csuid":1203,"action":1,"err_t":0,"sid":0}
     * 第二条消息是多余的,不推给1服
     */
    public static boolean needOptimizeInB(RequestContext context) {
        if (context.getCurrentRequest() != null && context.getCurrentRequest().getAction() == RPCAction.syncMapData.id()) {
            return true;
        }
        return false;
    }

    public static boolean needOptimizeInA(final Object message) {
        /*
        if (needOptimizeInASurvialServer(message)) {
            return true;
        }
        */
        if (needOptimizeInAGameServer(message)) {
            return true;
        }
        return false;
    }

    /*********************************************************************************************
     * 游戏服消息不走transaction推送优化
     *********************************************************************************************/
    private static boolean needOptimizeInAGameServer(final Object message) {
        boolean optimize = false;
        if (message instanceof RPCCrossForward.Response) {
            optimize = true;
        } else if (message instanceof RPCCrossCommonResponseSync.Response) {
            optimize = true;
        } else if (message instanceof RPCCrossVoidResponse) {
            optimize = true;
        }
        if (optimize) {
            executor.submit(new Runnable() {
                @Override
                public void run() {
                    if (message instanceof RPCCrossCommonResponseSync.Response) {
                        doOptimizeSyncInA((RPCCrossCommonResponseSync.Response) message);
                    } else if (message instanceof RPCCrossForward.Response) {
                        doOptimizeForwardInA((RPCCrossForward.Response) message);
                    } else if (message instanceof RPCCrossVoidResponse) {
                        doOptimizeCrossVoidInA((RPCCrossVoidResponse) message);
                    }
                }
            });
        }
        return optimize;
    }

    private static void doOptimizeSyncInA(RPCCrossCommonResponseSync.Response response) {
        long createTime = Time.nowLong();
        for (Entry<String, byte[]> ent : response.syncDatas.entrySet()) {
            ByteArrayResponseMessage byteMsg = new ByteArrayResponseMessage(ent.getValue());

            long userId = convertUserId(ent.getKey());
            boolean succ = writeToSessionInA(userId, byteMsg);
            if (!succ) {
                LoggerService.debug("opt_sync fail uuid:{} user:{}", response.uuid, userId);
            }
            if (SystemConfigService.instance.isLogCrossMessageTime()) {
                long timeNow = Time.nowLong();
                int localDelay = (int) (timeNow - createTime);
                int totalDelay = (int) (response.requestSendTimestamp != null ? timeNow - response.requestSendTimestamp : -1);
                String logData = SystemConfigService.instance.isLogCrossMessageTimeData() ? byteMsg.getDebugString() : "";
                int totalSize = ent.getValue().length;
                LoggerService.logCrossMessageTime(userId, response.getAction(), totalSize, timeNow, totalDelay, localDelay, logData);
            }

        }
    }

    private static void doOptimizeForwardInA(RPCCrossForward.Response response) {
        long createTime = Time.nowLong();
        ByteArrayResponseMessage byteMsg = new ByteArrayResponseMessage(response.responseData);

        Set<Long> userIds = new HashSet<Long>();
        if (response.users != null) {
            userIds.addAll(response.users);
        }
        if (response.userId != null && response.userId > 0) {
            userIds.add(response.userId);
        }
        for (long userId : userIds) {
            boolean succ = writeToSessionInA(userId, byteMsg);
            if (!succ) {
                LoggerService.debug("opt_forward fail uuid:{} user:{}", response.uuid, userId);
            }
            if (response.sid != null && response.sid != 0) {
                UserRequestSidTimeoutManager.instance.removeByUserAndSid(response.userId, response.sid);
            }
        }

        // 加日志
        if (SystemConfigService.instance.isLogCrossMessageTime()) {
            long timeNow = Time.nowLong();
            int localDelay = (int) (timeNow - createTime);
            int totalDelay = (int) (response.requestSendTimestamp != null ? timeNow - response.requestSendTimestamp : -1);
            int size = response.responseData != null ? response.responseData.length : 0;
            String logData = SystemConfigService.instance.isLogCrossMessageTimeData() ? byteMsg.getDebugString() : "";
            for (long userId : userIds) {
                LoggerService.logCrossMessageTime(userId, response.action, size, timeNow, totalDelay, localDelay, logData);
                logData = "";// 给多个用户推数据时,只有第一个用户把resp记录到数据库中
            }
        }
    }

    private static void doOptimizeCrossVoidInA(RPCCrossVoidResponse response) {
        long createTime = Time.nowLong();
        Set<Long> userIds = new HashSet<Long>();
        if (response.users != null) {
            userIds.addAll(response.users);
        }
        if (response.userId != null && response.userId > 0) {
            userIds.add(response.userId);
        }
        for (long userId : userIds) {
            boolean succ = writeToSessionInA(userId, response);
            if (!succ) {
                LoggerService.debug("opt_void fail user:{} msg:{}", userId, response.toString());
            }
            if (response.sid != null && response.sid != 0) {
                UserRequestSidTimeoutManager.instance.removeByUserAndSid(response.userId, response.sid);
            }
        }

        // 加日志
        if (SystemConfigService.instance.isLogCrossMessageTime()) {
            long timeNow = Time.nowLong();
            int localDelay = (int) (timeNow - createTime);
            int totalDelay = (int) (response.requestSendTimestamp != null ? timeNow - response.requestSendTimestamp : -1);
            int size = response.getBytes() != null ? response.getBytes().length : 0;
            String logData = SystemConfigService.instance.isLogCrossMessageTimeData() ? response.toString() : "";
            for (long userId : userIds) {
                LoggerService.logCrossMessageTime(userId, response.getAction(), size, timeNow, totalDelay, localDelay, logData);
                logData = ""; // 给多个用户推数据时,只有第一个用户把resp记录到数据库中
            }
        }
    }

    private static boolean writeToSessionInA(long userId, ResponseMessage byteMsg) {
        WorldUser user = WorldUserManager.getInstance().getCrossForwardOptimizeUser(userId);
        if (user != null && user.isLocalUser() && user.getSession() != null && user.getSession().isConnected()) {
            user.getSession().write(byteMsg);
            return true;
        }
        return false;
    }

    public static class CrossForwardOptimizeFactory implements ThreadFactory {

        private static AtomicInteger tag = new AtomicInteger(10000);

        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r);
            thread.setName("CrossForwardOptimize" + tag.getAndIncrement());
            return thread;
        }

    }

    public static long convertUserId(String s) {
        return Long.parseLong(s.substring(0, s.length() - 32));
    }
}

package com.camelgames.doomsdayserver.nppa.schedule;

import com.alibaba.fastjson.JSON;
import com.camelgames.ChannelUtil;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.nppa.RPCNppaLog;
import com.camelgames.doomsdayserver.nppa.NppaDataManager;
import com.camelgames.doomsdayserver.nppa.NppaToken;
import com.camelgames.doomsdayserver.nppa.NppaToken.NppaTokenStatus;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.utils.MD5Util;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class LoadNppaLogEvent extends ScheduleEvent {

    private static final int TOKEN_MAP_SIZE = 20000;
    private static Map<Long, NppaToken> tokenMap = Maps.newConcurrentMap();

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        List<NppaToken> tokenList = Lists.newArrayList();
        List<Long> sessionIdList = Lists.newArrayList(tokenMap.keySet());
        Map<Long, Boolean> excludeUserIds = AccountService.instance.getNppaExcludeUserIds();
        for (long sessionId : sessionIdList) {
            NppaToken s = tokenMap.get(sessionId);
            if (s.onlineStatus == NppaTokenStatus.Ready) {
                if (needLog()) {
                    LoggerService.debug("NppaToken onlineReady {} user {}", sessionId, s.userId);
                }
                s.onlineStatus = NppaTokenStatus.Send;
                tokenList.add(s.toOnline());
            }
            if (s.offlineStatus == NppaTokenStatus.Ready) {
                if (needLog()) {
                    LoggerService.debug("NppaToken offlineReady {} user {}", sessionId, s.userId);
                }
                s.offlineStatus = NppaTokenStatus.Send;
                if (!excludeUserIds.getOrDefault(s.userId, false)) {
                    tokenList.add(s.toOffline());
                }
            }
            if (s.onlineStatus == NppaTokenStatus.Send && s.offlineStatus == NppaTokenStatus.Send) {
                if (needLog()) {
                    LoggerService.debug("NppaToken remove {} user {}", sessionId, s.userId);
                }
                tokenMap.remove(sessionId);
                s = null;
            } else {
                if (s.offlineTime * Time.Second + Time.Minute * 15 <= Time.nowLong()) {
                    if (needLog()) {
                        LoggerService.debug("NppaToken remove {} user {} expiretime", sessionId, s.userId);
                    }
                    tokenMap.remove(sessionId);
                    s = null;
                }
            }
            if (tokenList.size() >= 100) {
                break;
            }
        }

        int battleServerId = NppaDataManager.instance.findMinBattleServer();
        if (battleServerId < 0) {
            return;
        }
        if (tokenList.isEmpty()) {
            return;
        }

        RPCNppaLog.Request req = new RPCNppaLog.Request();
        req.logs = JSON.toJSONString(tokenList);
        req.fromServerId = ConstantConfig.server_id;
        req.toServerId = battleServerId;
        CrossServerProxy.instance.sendMessage(req);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void setOnline(long userId) {
        if (tokenMap.size() >= TOKEN_MAP_SIZE) {
            return;
        }
        int battleServerId = NppaDataManager.instance.findMinBattleServer();
        if (Bootstrap.isStarted() && ValveManager.instance.openNppa() && battleServerId > 0) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            if (user != null && user.isLocalUser() && user.getSession() != null && isNppaClient(user.getLoginChannel())) {
                long sessionId = user.getSession().getId();
                NppaToken s = tokenMap.get(sessionId);
                if (s == null) {
                    s = new NppaToken();
                    s.sessionId = sessionId;
                    s.tokenId = UUID.randomUUID().toString().replace("-", "");
                    s.userId = user.getId();
                    s.onlineTime = Time.nowInt();
                    s.onlineStatus = NppaTokenStatus.Ready;
                    s.offlineTime = Time.nowInt();
                    s.offlineStatus = NppaTokenStatus.Wait;
                    s.pi = user.getPi();
                    String di = user.getDi().replace("-", "");
                    if (di.length() == 0) {
                        di = "aoz-" + user.getId();
                    }
                    if (di.length() != 32) {
                        di = MD5Util.md5Hex(di);
                    }
                    s.di = di;
                    tokenMap.put(s.sessionId, s);
                } else {
                    s.offlineTime = Time.nowInt();
                }
                if (needLog()) {
                    LoggerService.debug("NppaTokenOnline:{}", JSON.toJSONString(s));
                }
            }
        }
    }

    public static void setOffline(long sessionId) {
        if (Bootstrap.isStarted() && tokenMap.containsKey(sessionId)) {
            NppaToken s = tokenMap.get(sessionId);
            if (s.offlineStatus == NppaTokenStatus.Wait) {
                s.offlineTime = Time.nowInt();
                s.offlineStatus = NppaTokenStatus.Ready;
                if (needLog()) {
                    LoggerService.debug("NppaTokenOffline:{}", JSON.toJSONString(s));
                }
            }
        }
    }

    public static boolean isNppaClient(String loginChannel){
        return ChannelUtil.isCNClient(loginChannel) || ChannelUtil.isMaJiaChannel(loginChannel) || StringUtils.equals(loginChannel, "camel_banshu");
        //不直接用isBanShuClient的原因是因为版署函数包括了camel_google_dev,历史遗留的一些问题
    }

    
    public static boolean isCNIOSClient(String loginChannel) {
        return ChannelUtil.isCNIOSClient(loginChannel);
    }

    public static boolean isCNGoogleClient(String loginChannel) {
        return ChannelUtil.isCNGoogleClient(loginChannel);
    }
    
    private static boolean needLog() {
        return ConstantConfig.server_id == 1 || ConstantConfig.server_id == 2;
    }

}

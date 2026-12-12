package com.camelgames.doomsdayserver.cross.client.callbacks;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCAlliBattleAddMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCAlliBattleDeleteMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCBackHomeAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCancelMoveAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCEnterAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCHealAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCJoinAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCMoveAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSendAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpeedUpAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpyAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCTransferAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUnWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWithdrawAlliBattle;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public abstract class CrossCallbackEvent extends ScheduleEvent {

    private long createTime = System.currentTimeMillis();

    public CrossCallbackEvent() {
        super(0);
    }

    public abstract void init(ResponseMessage message);

    final public void checkCrossSendTimeSlow(CrossResponseMessage response, Object... params) {
        // 打印传送时间日志
        Long sendTime = response.alliBattleSendTime;
        if (sendTime != null) {
            long costTime = Time.nowLong() - sendTime;
            if (costTime >= 200 || LoggerService.isTraceEnabled()) {
                // 大于200ms的需要打印
                String extraStr = StringUtils.join(params, ",");
                LoggerService.debug("checkCrossSendTimeSlow-{} time too long costTime:{},userId:{}, extraParams {}", this.getClass().getSimpleName(), costTime, response.userId, extraStr);
            }
        }
    }

    protected void commitToSend(CrossResponseMessage resp, boolean clearBatchUsers) {
        if (resp.success) {
            Set<Long> sendUsers = new HashSet<Long>();
            if (resp.users != null) {
                sendUsers.addAll(resp.users);
            }
            if (resp.userId != null && resp.userId > 0) {
                sendUsers.add(resp.userId);
            }
            if (LoggerService.isTraceEnabled()) {
                LoggerService.trace("CrossCallbackEvent users:{},respUserId:{},msg:{}", JsonUtils.toString(sendUsers), resp.userId, resp);
            }

            if (resp instanceof RPCUpdateAlliBattle.Response && clearBatchUsers) {
                // 巅峰服 updateAliBattle的users 字段清空
                resp.users = null;
            }

            WorldMessageManager.instance.send(new ArrayList<Long>(sendUsers), resp);
            if (SystemConfigService.instance.isLogCrossMessageTime()) {
                long timeNow = Time.nowLong();
                int localDelay = (int) (timeNow - createTime);
                int totalDelay = (int) (resp.requestSendTimestamp != null ? timeNow - resp.requestSendTimestamp : -1);
                int size = 0;
                //String logData = SystemConfigService.instance.isLogCrossMessageTimeData() ? this.response.toString() : "";
                for (long userId : sendUsers) {
                    LoggerService.logCrossMessageTime(userId, resp.getAction(), size, timeNow, totalDelay, localDelay, "");
                }
            }
        } else {
            if (resp.userId != null && resp.userId > 0) {
                if (resp.error == RPCErrorType.ErrorInvokeError.id()) {
                    resp.error = RPCErrorType.ErrorDataError.id();
                }
                LoggerService.debug("CrossCallbackEvent-error userId:{},response:{}", resp.userId, resp);
                WorldMessageManager.instance.send(Lists.newArrayList(resp.userId), resp);
            }
        }

        if (resp.sid != null && resp.sid != 0) {
            logTransferTime(resp);
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(resp.userId, resp.sid);
        }
    }

    protected void logTransferTime(CrossResponseMessage resp) {
        if (resp.sid != null && resp.sid != 0) {
            String responseName = getResponseClassName(resp);
            if (StringUtils.isNotBlank(responseName)) {
                long sendTime = UserRequestSidTimeoutManager.instance.getRequestSendTime(resp.userId, resp.sid);
                long useTime = sendTime <= 0 ? 0 : Time.nowLong() - sendTime;
                LoggerService.debug("CrossCallbackEvent-return user:{},reponseClass:{},sid:{},time:{},success:{},useTime:{}", resp.userId, responseName, resp.sid, Time.nowLong(), resp.success,
                        useTime);
            }
        }
    }

    protected String getResponseClassName(CrossResponseMessage message) {
        String responseClass = "";
        if (message instanceof RPCEnterAlliBattle.Response) {
            responseClass ="RPCEnterAlliBattle.Response";
        } else if (message instanceof RPCSyncAlliBattle.Response) {
            responseClass = "RPCSyncAlliBattle.Response";
        } else if (message instanceof RPCWatchAlliBattle.Response) {
            responseClass = "RPCWatchAlliBattle.Response";
        } else if (message instanceof RPCUnWatchAlliBattle.Response) {
            responseClass = "RPCUnWatchAlliBattle.Response";
        } else if (message instanceof RPCJoinAlliBattle.Response) {
            responseClass = "RPCJoinAlliBattle.Response";
        } else if (message instanceof RPCMoveAlliBattle.Response) {
            responseClass = "RPCMoveAlliBattle.Response";
        } else if (message instanceof RPCCancelMoveAlliBattle.Response) {
            responseClass = "RPCCancelMoveAlliBattle.Response";
        } else if (message instanceof RPCSpeedUpAlliBattle.Response) {
            responseClass = "RPCSpeedUpAlliBattle.Response";
        } else if (message instanceof RPCWithdrawAlliBattle.Response) {
            responseClass = "RPCWithdrawAlliBattle.Response";
        } else if (message instanceof RPCBackHomeAlliBattle.Response) {
            responseClass = "RPCBackHomeAlliBattle.Response";
        } else if (message instanceof RPCSendAlliBattle.Response) {
            responseClass = "RPCSendAlliBattle.Response";
        } else if (message instanceof RPCSpyAlliBattle.Response) {
            responseClass = "RPCSpyAlliBattle.Response";
        } else if (message instanceof RPCHealAlliBattle.Response) {
            responseClass = "RPCHealAlliBattle.Response";
        } else if (message instanceof RPCUpdateAlliBattle.Response) {
            responseClass = "RPCUpdateAlliBattle.Response";
        } else if (message instanceof RPCTransferAlliBattle.Response) {
            responseClass = "RPCTransferAlliBattle.Response";
        } else if (message instanceof RPCAlliBattleAddMarchingTroop.Response) {
            responseClass = "RPCAlliBattleAddMarchingTroop.Response";
        } else if (message instanceof RPCAlliBattleDeleteMarchingTroop.Response) {
            responseClass = "RPCAlliBattleDeleteMarchingTroop.Response";
        }
        return responseClass;
    }

    public void commitToSend(CrossResponseMessage resp) {
        commitToSend(resp, false);
    }

}

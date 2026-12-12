package com.camelgames.doomsdayserver.cross.client.callbacks;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.UpdateAlliBattleAction;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle.Response;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class UpdateAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCUpdateAlliBattle.Response> clazz = RPCUpdateAlliBattle.Response.class;

    private RPCUpdateAlliBattle.Response response;

    @Override
    public void exec() {
        int act = response.updateData.action;
        LoggerService.debug("updateAlliBattle-callback users:{},act:{},time:{}", JsonUtils.toString(response.users), act, Time.nowLong());
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("updateAlliBattle-callback-data act:{},time:{},data:{}", act, Time.nowLong(), response);
        }
        if (act == UpdateAlliBattleAction.StartBattle.id() || act == UpdateAlliBattleAction.EndBattle.id()) {
            Set<Long> sendUsers = new HashSet<Long>();
            if (response.users != null) {
                sendUsers.addAll(response.users);
            }
            if (response.userId != null && response.userId > 0) {
                sendUsers.add(response.userId);
            }

            List<Long> battleUsers = response.updateData.uidInBattle;
            if (battleUsers == null) {
                LoggerService.debug("updateAlliBattle bid:{} no uid in battle", response.updateData.battleId);
                commitToSend(this.response);
            } else {
                LoggerService.debug("updateAlliBattle-callback battleAct battleId:{},act:{},time:{}", response.updateData.battleId, act, Time.nowLong());
                for (Long watcher : sendUsers) {
                    boolean inBattle = battleUsers.contains(watcher);
                    RPCUpdateAlliBattle.Response newResponse = (Response) response.clone();
                    if (newResponse == null) {
                        // 如果深拷贝出错,就使用原来的对象
                        newResponse = response;
                    }
                    newResponse.updateData.selfInBattle = inBattle;
                    newResponse.updateData.uidInBattle = null;

                    WorldMessageManager.instance.send(watcher, newResponse);
                }
            }
        } else {
            this.response.updateData.batchSyncUserIds = null;
            commitToSend(this.response, true);
        }
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCUpdateAlliBattle.Response) message;
        checkCrossSendTimeSlow(this.response, "upateAction:" + this.response.updateData.action);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}

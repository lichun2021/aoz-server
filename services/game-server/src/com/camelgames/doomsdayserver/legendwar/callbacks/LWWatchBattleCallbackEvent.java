package com.camelgames.doomsdayserver.legendwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWWatchBattleCallbackEvent extends LWCallbackEvent {

    public static Class<RPCWatchBattle.Response> clazz = RPCWatchBattle.Response.class;

    private RPCWatchBattle.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCWatchBattle.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCWatchBattle-res:" + response);
        if (this.response.success && this.response.battleData != null) {
            this.commitToSend(this.response.userId, this.response);
        }
        if (this.response.sid != null && this.response.sid != 0 && this.response.userId != null) {
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(this.response.userId, this.response.sid);
        }
//        SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCWatchBattle.Response");
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}

package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpeedUpAlliBattle;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.tools.Time;

public class SpeedUpAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCSpeedUpAlliBattle.Response> clazz = RPCSpeedUpAlliBattle.Response.class;

    private RPCSpeedUpAlliBattle.Response response;

    @Override
    public void exec() {
//        if (this.response.empireWarId != null) {
//            if (this.response.userId != null && this.response.userId > 0) {
//                this.response.success = true;
//                WorldMessageManager.instance.send(this.response.userId, this.response);
//            }
//            return;
//        }
        if (this.response.userId != null && this.response.userId > 0) {
            if (this.response.sid != null && response.sid != 0) {
                LoggerService.debug("CrossCallbackEvent user:{},reponseClass:{},sid:{},time:{},success:{}", response.userId, response.getClass(), response.sid, Time.nowLong(), response.success);
            }
            this.response.success = true;
            WorldMessageManager.instance.send(this.response.userId, this.response);

            AlliBattleService.instance.tryPushAlliBattleUserData(this.response.userId);
            logTransferTime(response);
            UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
            if(user != null){
                BattlePassService.instance.asynRecord(user, BattlePassTaskType.MarchSpeedUp, 1);
            }
        }
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSpeedUpAlliBattle.Response) message;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}

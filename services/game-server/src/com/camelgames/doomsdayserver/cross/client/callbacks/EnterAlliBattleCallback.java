package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCEnterAlliBattle;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class EnterAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCEnterAlliBattle.Response> clazz = RPCEnterAlliBattle.Response.class;

    private RPCEnterAlliBattle.Response response;

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCQuitAlliBattle-res:" + response);
        }
//        if (this.response.empireWarId != null) {
//            long userId = this.response.userId;
//            if (response.error == RPCErrorType.ErrorInvokeError.id()) {
//                response.error = RPCErrorType.ErrorDataError.id();
//            }
//            if (response.success) {
//                LoggerService.debug("EnterAlliBattleCallback userId:{}", userId);
//                UserInfoExt user = AccountExtService.instance.findUserInfoExt(userId);
//                user.enterBattleFieldSyncType(AlliBattleSyncType.EmpireWar, response.innerReq.warId);
//                AccountExtService.instance.update(user);
//            }
//
//            WorldMessageManager.instance.send(userId, this.response);
//            UserRequestSidTimeoutManager.instance.removeByUserAndSid(userId, response.sid);
//            return;
//        }
        if (this.response.userId != null && this.response.userId > 0) {
            long userId = this.response.userId;
            if (response.error == RPCErrorType.ErrorInvokeError.id()) {
                response.error = RPCErrorType.ErrorDataError.id();
            }

            if (response.success) {
                long battleServerId = AlliBattleDataManager.instance.getCurrentBattleServerId(userId);
                AlliBattleDataManager.instance.enterAlliBattle(userId, battleServerId);

                LoggerService.debug("CrossCallbackEvent user:{},reponseClass:{},sid:{},time:{},success:{}", response.userId, response.getClass(), response.sid, Time.nowLong(), response.success);
                UserInfoExt user = AccountExtService.instance.findUserInfoExt(response.userId);
                user.enterBattleFieldSyncType(AlliBattleSyncType.battle, response.innerReq.warId);
                AccountExtService.instance.update(user);

            }
            logTransferTime(response);
            WorldMessageManager.instance.send(response.userId, this.response);
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(response.userId, response.sid);

        }
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEnterAlliBattle.Response) message;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}

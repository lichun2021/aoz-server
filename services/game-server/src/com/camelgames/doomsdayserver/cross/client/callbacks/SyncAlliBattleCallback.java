package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSyncAlliBattle;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;

public class SyncAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCSyncAlliBattle.Response> clazz = RPCSyncAlliBattle.Response.class;

    private RPCSyncAlliBattle.Response response;

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCSyncAlliBattle-res:" + response);
        }
//        if (this.response.warType != null && this.response.warType == AlliBattleSyncType.EmpireWar.id()) {
//            WorldMessageManager.instance.send(response.userId, this.response);
//            UserRequestSidTimeoutManager.instance.removeByUserAndSid(response.userId, response.sid);
//            return;
//        }
        if (this.response.userId != null && this.response.userId > 0) {
            long userId = this.response.userId;
            if (response.error == RPCErrorType.ErrorInvokeError.id()) {
                response.error = RPCErrorType.ErrorDataError.id();
            }
            LoggerService.debug("AlliBattleCallbackEvent userId:{}", response.userId);

            if (response.success) {
                // 记录上一次syncBattle的mapIndex和mapVersion
                // if (response.innerReq != null) {
                // AccountService.instance.setTokenCacheValue(response.userId,
                // ServerProtocol.alli_battle_map_index,
                // response.innerReq.mapIndex);
                // if (response.mapConf != null) {
                // AccountService.instance.setTokenCacheValue(response.userId,
                // ServerProtocol.alli_battle_map_version,
                // response.mapConf.version);
                // } else {
                // AccountService.instance.setTokenCacheValue(response.userId,
                // ServerProtocol.alli_battle_map_version,
                // response.innerReq.mapVersion);
                // }
                // }
                long battleServerId = AlliBattleDataManager.instance.getCurrentBattleServerId(userId);
                AlliBattleDataManager.instance.enterAlliBattle(userId, battleServerId);
            } else {
                UserInfoExt userExt = AccountExtService.instance.findUserInfoExt(response.userId);
                if (userExt.getBattleFileSyncType() == AlliBattleSyncType.raid) {
                    // 此时用户正在打联盟副本 直接返回
                    LoggerService.debug("syncAlliBattle callback error-case userId:{} syncAlliBattle callback ,but in raid now ", response.userId);
                    return;
                }
            }

            logTransferTime(response);
            WorldMessageManager.instance.send(response.userId, this.response);
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(response.userId, response.sid);

        }
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSyncAlliBattle.Response) message;
        checkCrossSendTimeSlow(this.response, "warId:" + this.response.battleId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}

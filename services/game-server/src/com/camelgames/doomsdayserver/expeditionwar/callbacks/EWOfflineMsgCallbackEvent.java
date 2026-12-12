package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWOfflineMsg;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;

/**
 * TODO 跨服远征
 */
public class EWOfflineMsgCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWOfflineMsg.Response> clazz = RPCEWOfflineMsg.Response.class;

    private RPCEWOfflineMsg.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWOfflineMsg.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWOfflineMsg-res:" + response);
        if (this.response.success) {
            OfflineMsgService.instance.recordMessage(this.response.userId, IdEnum.get(NoticeType.class, this.response.noticeId), this.response.value1);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.uniqueId;
    }

}

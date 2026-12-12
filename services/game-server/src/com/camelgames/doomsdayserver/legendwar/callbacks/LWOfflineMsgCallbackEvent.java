package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWOfflineMsg;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;

public class LWOfflineMsgCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWOfflineMsg.Response> clazz = RPCLWOfflineMsg.Response.class;

    private RPCLWOfflineMsg.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWOfflineMsg.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWOfflineMsg-res:" + response);
        if (this.response.success) {
            OfflineMsgService.instance.recordMessage(this.response.userId, IdEnum.get(NoticeType.class, this.response.noticeId), this.response.value1);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.uniqueId;
    }

}

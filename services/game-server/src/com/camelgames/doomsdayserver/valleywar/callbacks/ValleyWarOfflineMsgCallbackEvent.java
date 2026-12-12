package com.camelgames.doomsdayserver.valleywar.callbacks;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarOfflineMsg;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;

public class ValleyWarOfflineMsgCallbackEvent extends ValleyWarCallbackEvent {

    public static Class<RPCValleyWarOfflineMsg.Response> clazz = RPCValleyWarOfflineMsg.Response.class;

    private RPCValleyWarOfflineMsg.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCValleyWarOfflineMsg.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCValleyWarOfflineMsg-res:" + response);
        if (this.response.success) {
            OfflineMsgService.instance.recordMessage(this.response.userId, IdEnum.get(NoticeType.class, this.response.noticeId), this.response.value1);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.uniqueId;
    }

}

package com.camelgames.doomsdayserver.spacewar.callbacks;

import java.util.UUID;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarOfflineMessage;
import com.camelgames.doomsdayserver.service.OfflineMsgService;

public class STWarOfflineMessageCallback extends STWarCallbackEvent {

    public static Class<RPCSTWarOfflineMessage.Response> clazz = RPCSTWarOfflineMessage.Response.class;

    private RPCSTWarOfflineMessage.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSTWarOfflineMessage.Response) message;
    }

    @Override
    public void exec() {
        for (int idx = 0; idx < this.response.list.size(); idx += 3) {
            long userId = this.response.list.get(0);
            int noticeType = this.response.list.get(1).intValue();
            long param = this.response.list.get(2);
            OfflineMsgService.instance.recordMessage(userId, IdEnum.get(NoticeType.class, noticeType), param);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}

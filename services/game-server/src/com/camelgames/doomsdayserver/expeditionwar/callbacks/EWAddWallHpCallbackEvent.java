package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWAddWallHp;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.items.ItemService;

/**
 * TODO 跨服远征
 */
public class EWAddWallHpCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWAddWallHp.Response> clazz = RPCEWAddWallHp.Response.class;

    private RPCEWAddWallHp.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWAddWallHp.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWAddWallHp-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;
            int costMojo = ItemService.instance.costItemOrMojo(userId, this.response.innerReq.gid, this.response.innerReq.level, this.response.innerReq.count);
            ExpeditionWarService.instance.recordLog(userId, this.response.innerReq.gid, this.response.innerReq.level, this.response.innerReq.count, costMojo);
            this.commitToSend(userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}

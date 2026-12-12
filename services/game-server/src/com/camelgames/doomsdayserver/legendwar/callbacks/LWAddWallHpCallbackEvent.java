package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWAddWallHp;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.items.ItemService;

public class LWAddWallHpCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWAddWallHp.Response> clazz = RPCLWAddWallHp.Response.class;

    private RPCLWAddWallHp.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWAddWallHp.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWAddWallHp-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;
            int costMojo = ItemService.instance.costItemOrMojo(userId, this.response.innerReq.gid, this.response.innerReq.level, this.response.innerReq.count);
            LegendWarService.instance.recordLog(userId, this.response.innerReq.gid, this.response.innerReq.level, this.response.innerReq.count);
            LegendWarService.instance.recordUseItemLog(userId, this.response.innerReq.gid, this.response.innerReq.level, this.response.innerReq.count, costMojo, 0, "wall_hp_recover");
            this.commitToSend(userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}

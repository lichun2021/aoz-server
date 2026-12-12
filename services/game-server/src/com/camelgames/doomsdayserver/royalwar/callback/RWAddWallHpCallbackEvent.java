package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWAddWallHp;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.items.ItemService;

public class RWAddWallHpCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWAddWallHp.Response> clazz = RPCRWAddWallHp.Response.class;

    private RPCRWAddWallHp.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWAddWallHp.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCRWAddWallHp-res:" + response);
        if (this.response.success) {
        	RoyalWar war = RoyalWarService.instance.getCurrentWar();
            long userId = this.response.userId;
            int costMojo = ItemService.instance.costItemOrMojo(userId, this.response.innerReq.gid, this.response.innerReq.level, this.response.innerReq.count);
            RoyalWarService.instance.recordUseItemLog(userId, this.response.innerReq.gid, this.response.innerReq.level, this.response.innerReq.count, costMojo, war.getStatus().id(), "wall_hp_recover");
            this.commitToSend(userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}

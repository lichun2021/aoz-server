package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWStartMarch;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;

public class RWStartMarchCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWStartMarch.Response> clazz = RPCRWStartMarch.Response.class;

    private RPCRWStartMarch.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWStartMarch.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCRWStartMarch-res:" + response);
        if(response.success) {
        	UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
            if(response.innerReq.itemGids != null && response.innerReq.itemGids.size() > 0) {
            	RoyalWar war = RoyalWarService.instance.getCurrentWar();
            	for (Integer itemGid : response.innerReq.itemGids) {
            		RoyalWarService.instance.payItem(response.innerReq.warId,user, itemGid, 1);
            		RoyalWarService.instance.recordUseItemLog(user.getId(),itemGid, 0, 1, 0, war.getStatus().id(), "start_march");
				}
            }
            if (this.response.success) {
                this.commitToSend(this.response.userId, this.response);
            }
        }
        
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}

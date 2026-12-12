package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRWUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWUpdateUserData;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUpdateUserData;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.items.ItemService;

public class RWUseItemCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWUseItem.Response> clazz = RPCRWUseItem.Response.class;

    private RPCRWUseItem.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWUseItem.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWUseItem-res:" + response);
        if (this.response.success) {
        	processInRW();
        }
    }
    
    private void processInRW() {
      long userId = this.response.userId;
      UserInfo userInfo = AccountService.instance.getUserInfo(userId);
      long warId = this.response.innerReq.royalWarId;
      int gid = this.response.innerReq.gid;
      int level = this.response.innerReq.level;
      int count = this.response.innerReq.count;
      int costMojo = 0;
      String logDesc = "";
      RoyalWar war = RoyalWarService.instance.getCurrentWar();
      GlobalType gt = GlobalType.get(this.response.innerReq.gid);
      switch (gt) {
      case itemMarchSpeepUp: {
          count = 1;
          costMojo = ItemService.instance.costItemOrMojo(userId, gid, level, count);
          logDesc = "march_speedup";
          UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
          if(user != null){
              BattlePassService.instance.asynRecord(user, BattlePassTaskType.MarchSpeedUp, 1);
          }
      }
          break;
      case itemRecall: {
          if (this.response.recallMarchTroopAndCostItemOrMojo != null && this.response.recallMarchTroopAndCostItemOrMojo) {
              count = 1;
              costMojo = ItemService.instance.costItemOrMojo(userId, gid, level, count);
          } else {
              count = 0;
              costMojo = 0;
          }
          logDesc = "march_recall";
      }
          break;
      case itemMoveCityRandom: {
          count = 1;
          costMojo = ItemService.instance.costItemOrMojo(userId, gid, level, count);
          logDesc = "movecity_random";
      }
          break;
      case itemMoveCityAdvance: {
          count = 1;
          costMojo = ItemService.instance.costItemOrMojo(userId, gid, level, count);
          logDesc = "movecity_advance";
      }
          break;
      case itemRWProtect: {
          count = 1;
          RoyalWarService.instance.payItem(warId,userInfo, gid, 1);
          logDesc = "shield_rw";
      }
          break;
      case itemRW1:
      case itemRW3:
      case itemRW6:
      {
    	  RoyalWarService.instance.payItem(warId,userInfo, gid, 1);
      }
      	break;
      case itemRWFog:
    	  RoyalWarService.instance.payItem(warId,userInfo, gid, 1);
          logDesc = "fog_rw";
          break;
      }
//      RoyalWarService.instance.recordLog(userId, gid, level, count, war.getStatus().id());
      RoyalWarService.instance.recordUseItemLog(userId, gid, level, count, costMojo, war.getStatus().id(), "rwUseItem");
      
      if(this.response.innerReq.gid == GlobalType.itemRW1.id()) {
  		this.commitToSend(this.response.userId, this.response);
  	  }else {
  		RPCRWUpdateUserData.Response resp = new RPCRWUpdateUserData.Response();
        resp.commonResponse = this.response.commonResponse;
        if (this.response.royalPosX != null && this.response.royalPosY != null) {
            AccountExtService.instance.updateRoyalWar(userId, warId,this.response.battleFiled, this.response.royalPosX, this.response.royalPosY);
            resp.commonResponse.getUpdate().userInfo = ViewService.instance.createUserInfoView(userId);
            resp.commonResponse.getUpdate().setPosition(this.response.royalPosX, this.response.royalPosY);
        }
        resp.userData = new ViewRWUpdateUserData();
        resp.success = true;
        resp.sid = this.response.sid;
        this.commitToSend(this.response.userId, resp);
	  }

      
  }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}

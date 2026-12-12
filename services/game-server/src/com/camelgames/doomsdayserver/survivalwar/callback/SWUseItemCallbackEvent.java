
package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWUseItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWUpdateUserData;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;

public class SWUseItemCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWUseItem.Response> clazz = RPCSWUseItem.Response.class;

    private RPCSWUseItem.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWUseItem.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWUseItem-res:" + response);
        if (this.response.success) {
            processInSW();
        }
    }

    private void processInSW() {
        long userId = this.response.userId;
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        long warId = this.response.innerReq.survivalWarId;
        int gid = this.response.innerReq.gid;
        int level = this.response.innerReq.level;
        int count = this.response.innerReq.count;
        int costMojo = 0;
        String logDesc = "";
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(userId);
        GlobalType gt = GlobalType.get(gid);
        switch (gt) {
            case itemMarchSpeepUp: {
                count = 1;
                costMojo = ItemService.instance.costItemOrMojo(userId, gid, level, count, GameEnums.ActivityType.SurvivalWar, GameEnums.SurvivalWarLog.marchSpeedUp);
                logDesc = "march_speedup";
                UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
                if (user != null) {
                    BattlePassService.instance.asynRecord(user, BattlePassTaskType.MarchSpeedUp, 1);
                }
            }
            break;
            case itemRecall: {
                Boolean cost = this.response.recallMarchTroopAndCostItemOrMojo;
                if (cost != null && cost) {
                    count = 1;
                    costMojo = ItemService.instance.costItemOrMojo(userId, gid, level, count, GameEnums.ActivityType.SurvivalWar, GameEnums.SurvivalWarLog.recall);
                } else {
                    count = 0;
                    costMojo = 0;
                }
                logDesc = "march_recall";
            }
            break;
            case itemSurvivalNodeStrengthen:
            case itemSurvivalNodeWeak:{
            	SurvivalWarService.instance.payItem(warId, userInfo, gid, 1);
            	SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(gid);
            	UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
                AllianceChat chatMsg = ChatService.instance.addSurvivalWarUseItem1(user, String.valueOf(gid) ,String.valueOf(response.innerReq.targetNodeId),String.valueOf(itemConf.getAddPoints()));
                ChatService.instance.pushAllianceChatToAlliance(chatMsg);
            	
                this.commitToSend(this.response.userId, this.response);
            }
            break;
            case itemSurvivalTroopBack: {
            	MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(userInfo.getCityNodeId());
                SurvivalWarService.instance.payItem(warId, userInfo, gid, 1);
                this.commitToSend(this.response.userId, this.response);
            }
            break;
        }

        RPCSWUpdateUserData.Response resp = new RPCSWUpdateUserData.Response();
        resp.userData = new ViewSWUpdateUserData();
        resp.success = true;
        resp.sid = this.response.sid;
        resp.commonResponse = this.response.commonResponse;
        this.commitToSend(this.response.userId, resp);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}

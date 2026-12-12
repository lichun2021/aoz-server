package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.legendwar.LegendService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarItemInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWUpdateUserData;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUpdateUserData;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.rpc.RPCErrorType;

/**
 * 跨服远征,蛮荒,跑马圈地共用的消息
 */
public class LWUseItemCallbackEvent extends LWCallbackEvent {

    public static Class<RPCUseItem.Response> clazz = RPCUseItem.Response.class;

    private RPCUseItem.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCUseItem.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCUseItem-res:" + response);
        if (this.response.success) {
            if (this.response.innerReq.legendWarId != null) {
                this.processInLW();
            } 
            else if (this.response.innerReq.expeditionWarId != null) {
                this.processInEW();
            }else if(this.response.innerReq.royalWarId != null) {
            	this.processInRW();
            }
//            else if (this.response.innerReq.surviaWarId != null) {
//                this.processInSurvialWar();
//            }
        }
//        SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCUseItem.Response");
    }

    private void processInLW() {
        int costCoupon = this.response.legendCouponsPrice == null ? 0 : this.response.legendCouponsPrice;
        long userId = this.response.userId;
        long warId = this.response.innerReq.legendWarId;
        int gid = this.response.innerReq.gid;
        int level = this.response.innerReq.level;
        int count = this.response.innerReq.count;
        int costMojo = 0;
        String logDesc = "";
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
        case itemLWProtect: {
            count = 1;
            ItemInfo item = ItemService.instance.getItem(userId, gid, level);
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (item == null || item.getCount() == 0) {
                LegendWarItemInfo info = LegendService.instance.getOrCreateItemInfo(userId, warId);
                int consumeMojo = ConfigManager.getInstance().getLegendWarConstantConf().getProtectPrice(info.getItemBuy().getOrDefault(GlobalType.itemLWProtect.id(), 0));
                Assertion.isTrue(user.getMojoAndFreeMojo() >= consumeMojo, RPCErrorType.ErrorDataError, "user %d use item cost mojo not enough error", user.getId());
                RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), consumeMojo); // 扣Mojo
                info.addItemBuy(GlobalType.itemLWProtect.id(), count);
                LegendService.instance.update(info);
            } else {
                RewardService.getInstance().pay(user, gid, count, level);
            }
            logDesc = "shield_lw";
        }
            break;
        case itemLWMarchSpeedUp:
            logDesc = "march_speedup_lw";
            break;
        case itemLWAttackPlus:
            logDesc = "attack_plus_lw";
            break;
        case itemLWHpPlus:
            logDesc = "hp_plus_lw";
            break;
        case itemLWExpansionTeam:
            logDesc = "expansion_team_lw";
            break;
        case itemLWRandomMove:
            logDesc = "movecity_random_lw";
            break;
        case itemLWFog:
            logDesc = "fog_lw";
            break;
        }
        LegendWarService.instance.recordUseItemLog(userId, gid, level, count, costMojo, costCoupon, logDesc);
        LegendWarService.instance.recordLog(userId, gid, level, count);

        RPCLWUpdateUserData.Response resp = new RPCLWUpdateUserData.Response();
        resp.commonResponse = this.response.commonResponse;
        if (this.response.legendPosX != null && this.response.legendPosY != null) {
            AccountExtService.instance.updateLegendWar(userId, warId, this.response.legendPosX, this.response.legendPosY);
            resp.commonResponse.getUpdate().userInfo = ViewService.instance.createUserInfoView(userId);
            resp.commonResponse.getUpdate().setPosition(this.response.legendPosX, this.response.legendPosY);
        }
        resp.userData = new ViewLWUpdateUserData();
        resp.userData.coupons = this.response.legendCoupons;
        resp.userData.itemBuffs = this.response.legendItemBuffs;
        resp.userData.attackBuffs = this.response.legendAttackBuffs;
        LegendWarItemInfo info = LegendService.instance.findItemInfo(userId, warId);
        if (info != null) {
            resp.userData.itemInfos = GameUtility.convertMapToIntList(info.getItemBuy());
        }
        resp.success = true;
        resp.sid = this.response.sid;
        this.commitToSend(this.response.userId, resp);
    }
    
    
    private void processInEW() {
        long userId = this.response.userId;
        long warId = this.response.innerReq.expeditionWarId;
        int gid = this.response.innerReq.gid;
        int level = this.response.innerReq.level;
        int count = this.response.innerReq.count;
        int costMojo = 0;
        String logDesc = "";
        GlobalType gt = GlobalType.get(this.response.innerReq.gid);
        switch (gt) {
        case itemMarchSpeepUp: {
            count = 1;
            costMojo = ItemService.instance.costItemOrMojo(userId, gid, level, count);
            logDesc = "march_speedup";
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
        case itemEWFog: {
            costMojo = ItemService.instance.costItemOrMojo(userId, gid, level, count);
            logDesc = "shield_ew";
        }
            break;
        case itemEWProtect: {
            costMojo = ItemService.instance.costItemOrMojo(userId, gid, level, count);
            logDesc = "fog_ew";
        }
            break;
        case itemRallyRecall: {
            costMojo = ItemService.instance.costItemOrMojo(userId, gid, level, count);
            logDesc = "rally_recall";
        }
            break;
        case itemEWAttackScore: {
            costMojo = 0;
            UserInfo userInfo = AccountService.instance.getUserInfo(userId);
            RewardService.getInstance().pay(userInfo, GlobalType.itemEWAttackScore.id(), 1);
            ExpeditionWarService.instance.updateItem(userId);
            logDesc = "itemEWAttackScore";
        }
            break;
        }
        ExpeditionWarService.instance.recordLog(userId, gid, level, count, costMojo);

        RPCEWUpdateUserData.Response resp = new RPCEWUpdateUserData.Response();
        resp.commonResponse = this.response.commonResponse;
        if (this.response.legendPosX != null && this.response.legendPosY != null) {
            AccountExtService.instance.updateExpeditionWar(userId, warId, this.response.legendPosX, this.response.legendPosY);
            resp.commonResponse.getUpdate().userInfo = ViewService.instance.createUserInfoView(userId);
            resp.commonResponse.getUpdate().setPosition(this.response.legendPosX, this.response.legendPosY);
        }
        resp.userData = new ViewEWUpdateUserData();
        resp.userData.itemBuffs = this.response.legendItemBuffs;
        resp.userData.attackBuffs = this.response.legendAttackBuffs;
        resp.success = true;
        resp.sid = this.response.sid;
        this.commitToSend(this.response.userId, resp);
    }
    
    private void processInRW() {
//        int costCoupon = this.response.legendCouponsPrice == null ? 0 : this.response.legendCouponsPrice;
        long userId = this.response.userId;
        long warId = this.response.innerReq.royalWarId;
        int gid = this.response.innerReq.gid;
        int level = this.response.innerReq.level;
        int count = this.response.innerReq.count;
        int costMojo = 0;
        String logDesc = "";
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
            costMojo = ItemService.instance.costItemOrMojo(userId, gid, level, count);
            logDesc = "shield_rw";
        }
            break;
        case itemRW1:{
        	UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        	RewardService.getInstance().pay(userInfo, gid, count);
        }
        	break;
//        case itemLWMarchSpeedUp:
//            logDesc = "march_speedup_lw";
//            break;
//        case itemLWAttackPlus:
//            logDesc = "attack_plus_lw";
//            break;
//        case itemLWHpPlus:
//            logDesc = "hp_plus_lw";
//            break;
//        case itemLWExpansionTeam:
//            logDesc = "expansion_team_lw";
//            break;
//        case itemLWRandomMove:
//            logDesc = "movecity_random_lw";
//            break;
        case itemRWFog:
            logDesc = "fog_rw";
            break;
        }
//        LegendWarService.instance.recordUseItemLog(userId, gid, level, count, costMojo, costCoupon, logDesc);
        LegendWarService.instance.recordLog(userId, gid, level, count);

        RPCRWUpdateUserData.Response resp = new RPCRWUpdateUserData.Response();
        resp.commonResponse = this.response.commonResponse;
        if (this.response.royalPosX != null && this.response.royalPosY != null) {
            AccountExtService.instance.updateRoyalWar(userId, warId,this.response.battleFiled, this.response.royalPosX, this.response.royalPosY);
            resp.commonResponse.getUpdate().userInfo = ViewService.instance.createUserInfoView(userId);
            resp.commonResponse.getUpdate().setPosition(this.response.royalPosX, this.response.royalPosY);
        }
        resp.userData = new ViewRWUpdateUserData();
//        resp.userData.coupons = this.response.legendCoupons;
//        resp.userData.itemBuffs = this.response.legendItemBuffs;
//        resp.userData.attackBuffs = this.response.legendAttackBuffs;
        resp.success = true;
        resp.sid = this.response.sid;
        this.commitToSend(this.response.userId, resp);
    }


    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId + "_" + this.response.uniqueId;
    }

}

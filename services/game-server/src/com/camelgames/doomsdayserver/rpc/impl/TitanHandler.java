package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserTitanAd;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardTitanSkinPopup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanActive;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanActiveCountdown;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanAdPopup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanBuyStamina;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanChangeName;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanEquipPartUpgrade;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanEquipSkillUpgrade;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanSkillReset;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanSkillStarUp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanSkillUpgrade;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanSkinCompose;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanSkinExchange;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanSkinQueenPopup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanSkinStarUp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanSkinWear;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanUpgrade;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseTitanXpCard;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.FunctionForbiddenManager;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.rpc.RPCErrorType;

@RPCAnnotation
public class TitanHandler {

    @RPCMethodAnnotation
    public void titanChangeName(RequestContext context, RPCTitanChangeName.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.TITAN_NAME);
        TitanService.instance.changeTitanName(user, request.type, request.name);
    }

    @RPCMethodAnnotation
    public void titanSkillUpgrade(RequestContext context, RPCTitanSkillUpgrade.Request request) {
        UserInfo user = context.getUser();
        TitanService.instance.upgradeTitanSkill(user, request.skillGid);
    }

    @RPCMethodAnnotation
    public RPCTitanSkillStarUp.Response titanSkillStarUp(RequestContext context, RPCTitanSkillStarUp.Request request) {
        UserInfo user = context.getUser();
        int newStar = TitanService.instance.starUpTitanSkill(user, request.skillGid);
        RPCTitanSkillStarUp.Response response = new RPCTitanSkillStarUp.Response();
        response.skillGid = request.skillGid;
        response.star = newStar;
        return response;
    }

    @RPCMethodAnnotation
    public void titanUpgrade(RequestContext context, RPCTitanUpgrade.Request request) {
        UserInfo user = context.getUser();
        TitanService.instance.upgradeTitan(user, request.type);
    }
    
    @RPCMethodAnnotation
    public void titanActive(RequestContext context, RPCTitanActive.Request request) {
    	UserInfo user = context.getUser();
    	TitanService.instance.activeTitan(user,request.type);
    }
    
    @RPCMethodAnnotation
    public void titanActiveCountdown(RequestContext context, RPCTitanActiveCountdown.Request request) {
        UserInfo user = context.getUser();
        TitanService.instance.activeTitanCountdown(user, request.type);
    }
    
    @RPCMethodAnnotation
    public void useTitanXpCard(RequestContext context, RPCUseTitanXpCard.Request request) {
        UserInfo user = context.getUser();
        int increaseXp = 0;
        for (int i = 0; i < request.items.size(); i += 3) {
            int itemGid = request.items.get(i);
            int itemLevel = request.items.get(i + 1);
            int itemCount = request.items.get(i + 2);
            
            RewardService.getInstance().pay(user, itemGid, itemCount, itemLevel);
            Assertion.isTrue(itemGid == GlobalType.titanXp.id(), "item not titan xp card! gid=%d", itemGid);
            Assertion.isTrue(itemCount > 0, "titan xp card count error! count=%d", itemCount);
            ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(itemGid, itemLevel);
            int addXp = itemCount * levelConf.getEffectValue1();
            increaseXp += addXp;
        }
        
        TitanService.instance.increaseTitanXp(user, request.type, increaseXp);
        AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.useTitanXP.id(), increaseXp);
        EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.useTitanXP, increaseXp);
        ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.USE_TITAN_XP.id(), increaseXp);

        //新手活动合集
        AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.USE_TITAN_XP.id(), increaseXp);
        BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.USE_TITAN_XP, increaseXp);

        UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.UseTitanXp, increaseXp);
        ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.USE_TITAN_XP, increaseXp);
    }
    
    @RPCMethodAnnotation
    public void buyTitanStamina(RequestContext context, RPCTitanBuyStamina.Request request) {
    	UserInfo user = context.getUser();
    	TitanService.instance.buyTitanStamina(user,request.type);
    }
    
    @RPCMethodAnnotation
    public void titanSkillReset(RequestContext context, RPCTitanSkillReset.Request request) {
        UserInfo user = context.getUser();
        TitanService.instance.resetSkill(user,request.skillGid);
    }
    
    @RPCMethodAnnotation
    public void titanSkinCompose(RequestContext context, RPCTitanSkinCompose.Request request) {
    	UserInfo user = context.getUser();
    	TitanService.instance.titanSkinCompose(user,request.gid);
    }
    
    @RPCMethodAnnotation
    public void wearTitanSkin(RequestContext context, RPCTitanSkinWear.Request request) {
    	UserInfo user = context.getUser();
    	TitanService.instance.titanSkinWear(user,request.skinGid,request.titanType);
    }
    
    @RPCMethodAnnotation
    public void TitanSkinStarUp(RequestContext context,RPCTitanSkinStarUp.Request request) {
    	UserInfo user = context.getUser();
    	TitanService.instance.titanSkinStarUp(user,request.skinGid);
    }

    @RPCMethodAnnotation
    public void TitanSkinExchange(RequestContext context,RPCTitanSkinExchange.Request request) {
    	UserInfo user = context.getUser();
    	TitanService.instance.titanSkinExchange(user,request.oldGid,request.targetGid,request.count);
    }
    
    @RPCMethodAnnotation
    public RPCRewardTitanSkinPopup.Response rewardTitanSkinPopup(RequestContext context,RPCRewardTitanSkinPopup.Request request){
    	UserInfo user = context.getUser();
    	RPCRewardTitanSkinPopup.Response response = new RPCRewardTitanSkinPopup.Response();
    	UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
    	Assertion.isTrue(ext != null && ext.getTitanSkinPopupRewarded() == 0, RPCErrorType.ErrorDataError, "user %d titanSkinPopup already rewarded");
    	RewardService.getInstance().giveRewards(user, GlobalConf.instance.getZombieGeneReward());
    	response.rewards = GlobalConf.instance.getZombieGeneReward();
    	ext.setTitanSkinPopupRewarded(1);
    	AccountExtService.instance.update(ext);
    	return response;
    }
    
    @RPCMethodAnnotation
    public RPCTitanSkinQueenPopup.Response titanSkinQueenPopup(RequestContext context,RPCTitanSkinQueenPopup.Request request) {
        UserInfo user = context.getUser();
        RPCTitanSkinQueenPopup.Response response = new RPCTitanSkinQueenPopup.Response();
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        Assertion.isTrue(ext != null && ext.getTitanSkinQueenPopup() == 0, RPCErrorType.ErrorDataError, "user %d titanSkinQueenPopup already true");
        ext.setTitanSkinQueenPopup(1);
        AccountExtService.instance.update(ext);
        return response;
    }

    @RPCMethodAnnotation
    public void titanAdPopup(RequestContext context, RPCTitanAdPopup.Request request) {
        UserInfo user = context.getUser();
        UserTitanAd ad = AccountService.instance.getOrCreateUserTitanAd(user.getId());
        ad.getState().put(request.gid, 1);
        AccountService.instance.update(ad);
    }

    @RPCMethodAnnotation
    public void equipPartUpgrade(RequestContext context, RPCTitanEquipPartUpgrade.Request request) {
        UserInfo user = context.getUser();
        TitanService.instance.upgradeEquipPart(user, request.gid);
    }
    
    @RPCMethodAnnotation
    public void equipSkillUpgrade(RequestContext context, RPCTitanEquipSkillUpgrade.Request request) {
        UserInfo user = context.getUser();
        TitanService.instance.upgradeEquipSkill(user, request.gid);
    }
}

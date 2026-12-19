package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserFighterSkinAd;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFighterSkinAdPopup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardFighterSkinPopup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter.RPCFighterActive;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter.RPCFighterAddXp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter.RPCFighterAdvance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter.RPCFighterChangeName;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter.RPCFighterReset;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter.RPCFighterSkillUpgrade;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter.RPCFighterSkinLevelUp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter.RPCFighterSkinWear;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.FunctionForbiddenManager;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;

@RPCAnnotation
public class FighterHandler {

    @RPCMethodAnnotation
    public void fighterChangeName(RequestContext context, RPCFighterChangeName.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.FIGHTER_NAME);
        FighterService.instance.changeFighterName(user, request.id, request.name);
    }

    @RPCMethodAnnotation
    public void fighterAdvance(RequestContext context, RPCFighterAdvance.Request request) {
        UserInfo user = context.getUser();
        FighterService.instance.advanceFighter(user, request.id);
    }

    @RPCMethodAnnotation
    public void fighterReset(RequestContext context, RPCFighterReset.Request request) {
        UserInfo user = context.getUser();
        FighterService.instance.resetFighter(user, request.id);
    }

    @RPCMethodAnnotation
    public void fighterSkillUpgrade(RequestContext context, RPCFighterSkillUpgrade.Request request) {
        UserInfo user = context.getUser();
        FighterService.instance.upgradeFighterSkill(user, request.skillGid);
    }

    @RPCMethodAnnotation
    public void fighterActive(RequestContext context, RPCFighterActive.Request request) {
        UserInfo user = context.getUser();
        FighterService.instance.activeFighter(user, request.id);
    }

    @RPCMethodAnnotation
    public void fighterAddXp(RequestContext context, RPCFighterAddXp.Request request) {
        UserInfo user = context.getUser();
        int increaseXp = 0;
        for (int i = 0; i < request.items.size(); i += 3) {
            int itemGid = request.items.get(i);
            int itemLevel = request.items.get(i + 1);
            int itemCount = request.items.get(i + 2);

            RewardService.getInstance().pay(user, itemGid, itemCount, itemLevel);
            Assertion.isTrue(itemGid == GlobalType.fighterXp.id(), "item not fighterXp! gid=%d", itemGid);
            Assertion.isTrue(itemCount > 0, "fighterXp count error! count=%d", itemCount);
            ItemConf.ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(itemGid, itemLevel);
            int addXp = itemCount * levelConf.getEffectValue1();
            increaseXp += addXp;
        }
        FighterService.instance.addFighterXp(context.getUser(), request.id, RewardUtil.fromList(request.items), increaseXp);
    }

    @RPCMethodAnnotation
    public void fighterSkinLevelUp(RequestContext context, RPCFighterSkinLevelUp.Request request) {
        WarplaneExtHandler.instance.fighterSkinLevelUp(context, request);
    }

    @RPCMethodAnnotation
    public void fighterSkinWear(RequestContext context, RPCFighterSkinWear.Request request) {
        WarplaneExtHandler.instance.fighterSkinWear(context, request);
    }

    @RPCMethodAnnotation
    public void fighterSkinAdPopup(RequestContext context, RPCFighterSkinAdPopup.Request request) {
        UserInfo user = context.getUser();
        if (user == null) {
            return;
        }
        int gid = (request != null) ? request.gid : 0;
        try {
            UserFighterSkinAd ad = AccountService.instance.getOrCreateUserFighterSkinAd(user.getId());
            if (ad != null && ad.getState() != null) {
                if (gid > 0) {
                    ad.getState().put(gid, 1);
                    AccountService.instance.update(ad);
                } else {
                    java.util.List<Integer> ads = com.camelgames.doomsdayserver.service.ValveManager.instance.getFighterSkinAdPopup();
                    if (ads != null && !ads.isEmpty()) {
                        for (Integer adGid : ads) {
                            if (adGid != null) {
                                ad.getState().put(adGid, 1);
                            }
                        }
                        AccountService.instance.update(ad);
                    }
                }
            }
        } catch (Exception ignored) {
            // Safe no-op OK for client no-arg FighterSkinPopup ack
        }
    }


    @RPCMethodAnnotation
    public RPCRewardFighterSkinPopup.Response rewardFighterSkinPopup(RequestContext context, RPCRewardFighterSkinPopup.Request request){
        UserInfo user = context.getUser();
        RPCRewardFighterSkinPopup.Response response = new RPCRewardFighterSkinPopup.Response();
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        Assertion.isTrue(ext != null && ext.getFighterSkinPopupRewarded() == 0, RPCErrorType.ErrorDataError, "user %d fighterSkinPopup already rewarded");
        RewardService.getInstance().giveRewards(user, GlobalConf.instance.getZombieGeneReward());
        response.rewards = GlobalConf.instance.getZombieGeneReward();
        ext.setFighterSkinPopupRewarded(1);
        AccountExtService.instance.update(ext);
        CommonResponse.getUpdate(user.getId()).fighterSkinPopupRewarded = ext.getFighterSkinPopupRewarded();
        return response;
    }
}

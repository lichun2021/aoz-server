package com.camelgames.doomsdayserver.rpc.impl;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.UserPackageGiftType;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserDiligence;
import com.camelgames.doomsdayserver.bean.UserDiligenceTotal;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryDiligence;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardDiligence;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardDiligenceZcoin;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserDiligenceService;
import com.camelgames.doomsdayserver.service.UserPackageGiftService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

@RPCAnnotation
public class UserDiligenceHandler {

    @RPCMethodAnnotation
    public RPCQueryDiligence.Response queryDiligence(RequestContext context, RPCQueryDiligence.Request request) {
        UserInfo user = context.getUser();
        List<UserDiligence> diligences = UserDiligenceService.instance.findDiligences(user.getId());
        Assertion.isTrue(diligences.size() > 0, RPCErrorType.ErrorDataError, "user %d has no diligences", user.getId());
        UserDiligenceTotal diligenceTotal = UserDiligenceService.instance.findDiligenceTotal(user.getId());
        RPCQueryDiligence.Response response = new RPCQueryDiligence.Response();
        response.totalValue = diligenceTotal.getValue();
        List<Integer> viewDiligences = Lists.newArrayList();
        
        for(UserDiligence diligence : diligences){
            viewDiligences.add(diligence.getGid());
            viewDiligences.add(diligence.getCurrentValue());
        }
        response.stepStatus = diligenceTotal.getStepStatus();
        response.diligences = viewDiligences;
        return response;
    }

    @RPCMethodAnnotation
    public RPCRewardDiligence.Response rewardDiligence(RequestContext context, RPCRewardDiligence.Request request) {
        UserInfo user = context.getUser();
        UserDiligenceTotal diligenceTotal = UserDiligenceService.instance.findDiligenceTotal(user.getId());
        
        List<Reward> rewards = GlobalConf.instance.getGodRewards();
        Assertion.isTrue(diligenceTotal.getValue() >= GlobalConf.instance.getGodRewardsNum(), RPCErrorType.ErrorDataError, "user %d diligence not enough current: %d", user.getId(), diligenceTotal.getValue());
        
        diligenceTotal.setValue(Math.max(diligenceTotal.getValue() - GlobalConf.instance.getGodRewardsNum(), 0));
        List<Integer> stepStatus = diligenceTotal.getStepStatus();
        List<Integer> godRewardsZcoin = GlobalConf.instance.getGodRewardsZcoin();
        int rewardZcoin = 0;
        for(int i = 0; i < stepStatus.size(); i++){
            if(stepStatus.get(i) == 1){
                stepStatus.set(i, 0);
                rewardZcoin += godRewardsZcoin.get(i*2+1);
            }
        }
        RewardService.getInstance().giveRewards(user, rewards);
        RewardService.getInstance().giveReward(user, GlobalType.zcoin.id(), rewardZcoin);
        
        UserDiligenceService.instance.refreshDiligenceTotalSteps(diligenceTotal,true);
        
        if (user.hasAlliance()) {
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
            List<Integer> list = GlobalConf.instance.getDiligencePackageGifts();
            for (AllianceMember member : members) {
                RandomElementFactory<Reward> randoms = new RandomElementFactory<Reward>();
                for (int index = 0; index < list.size(); index += 4) {
                    Reward reward = new Reward(list.get(index), ConfUtil.getDataLevel(list.get(index + 1)), list.get(index + 2));
                    int probs = list.get(index + 3);
                    randoms.add(reward, probs);
                }
                List<Reward> giveRewards = Lists.newArrayList();
                for (int i = 0; i < 1; i++) {
                    RewardUtil.combine(giveRewards, randoms.get());
                }
                
                UserPackageGiftService.instance.createPackageGift(user.getId(),UserPackageGiftType.Diligence,member.getUserId(),AccountExtService.instance.getAnonymousSendPackageGift(user.getId()),giveRewards,"",0);
            }
        }
        
        CommonResponse.getUpdate(user.getId()).diligenceTotalValue = diligenceTotal.getValue();
        UserDiligenceService.instance.checkCanReward(user.getId());
        
        RPCRewardDiligence.Response resp = new RPCRewardDiligence.Response();
        resp.currentDiligence = diligenceTotal.getValue();
        resp.stepStatus = diligenceTotal.getStepStatus();
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCRewardDiligenceZcoin.Response rewardDiligenceZcoin(RequestContext context, RPCRewardDiligenceZcoin.Request request) {
        UserInfo user = context.getUser();
        
        int step = request.step;//客户端从1开始传
        List<Integer> godRewardsZcoin = GlobalConf.instance.getGodRewardsZcoin();
        Assertion.isTrue(step >= 1 && step<= godRewardsZcoin.size()/2, RPCErrorType.ErrorDataError, "step not exsit step %d" ,step);
        UserDiligenceTotal diligenceTotal = UserDiligenceService.instance.findDiligenceTotal(user.getId());
        List<Integer> steps = diligenceTotal.getStepStatus();
        
        Assertion.isTrue(steps.get(step - 1) == 1 , RPCErrorType.ErrorDataError, "step can not reward" ,step);
        steps.set(step -1, 2);
        
        RewardService.getInstance().giveReward(user, GlobalType.zcoin.id(), godRewardsZcoin.get((step-1)*2 + 1));
        
        UserDiligenceService.instance.update(diligenceTotal);
        UserDiligenceService.instance.checkCanReward(user.getId());

        RPCRewardDiligenceZcoin.Response resp = new RPCRewardDiligenceZcoin.Response();
        resp.stepStatus = diligenceTotal.getStepStatus();
        return resp;
    }


}

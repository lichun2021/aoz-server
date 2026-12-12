package com.camelgames.doomsdayserver.rpc.impl;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Armament;
import com.camelgames.doomsdayserver.bean.ArmamentCounter;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ArmamentBoxConf;
import com.camelgames.doomsdayserver.configs.ArmamentDetailsConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCArmamentDecompose;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCArmamentMonthReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCArmamentSkillUpgrade;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ArmamentService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

@RPCAnnotation
public class ArmamentHandler {

    @RPCMethodAnnotation
    public RPCArmamentDecompose.Response armamentDecompose(RequestContext context,RPCArmamentDecompose.Request request){
    	UserInfo user = context.getUser();
    	RPCArmamentDecompose.Response response = new RPCArmamentDecompose.Response();
    	List<Reward> giveRewards = Lists.newArrayList();
    	List<Armament> armaments = ArmamentService.instance.getArmaments(user.getId());
    	for(Armament armament : armaments) {
    		if(armament.getCount() > 0) {
    			ArmamentDetailsConf conf = ConfigManager.getInstance().getArmamentDetailsConfMap().get(armament.getGid());
        		List<Reward> rewards = conf.getComponents();
        		List<Reward> countRewards = Lists.newArrayList();
        		for(Reward reward : rewards) {
        			countRewards.add(new Reward(reward.getId(), reward.getLevel(), reward.getCount() * armament.getCount()));
        		}
        		giveRewards = RewardUtil.combine(giveRewards, countRewards);
        		armament.setCount(0);
        		ArmamentService.instance.updateArmament(armament);
    		}
    		
    	}
    	
    	RewardService.getInstance().giveRewards(user, giveRewards);
    	response.rewards = giveRewards;
    	return response;
    }
    
    @RPCMethodAnnotation
    public void armamentSkillUpgrade(RequestContext context,RPCArmamentSkillUpgrade.Request request) {
    	UserInfo user = context.getUser();
    	int gid = request.gid;
    	ArmamentService.instance.upgradeSkill(user,gid);
    }
    
    @RPCMethodAnnotation
    public RPCArmamentMonthReward.Response armamentMonthReward(RequestContext context,RPCArmamentMonthReward.Request request) {
    	UserInfo user = context.getUser();
    	ArmamentCounter counter = ArmamentService.instance.getArmamentCounter(user.getId());
    	Assertion.isTrue(counter.getMonthCanReward() > 0, RPCErrorType.ErrorDataError, "user %d cant get month reward %d ",user.getId(),counter.getMonthCanReward());
    	counter.setMonthCanReward(counter.getMonthCanReward() - 1);
    	
    	List<ArmamentBoxConf> boxConfs = ArmamentService.instance.getArmamentBoxConfsByGrade(4);
		RandomElementFactory<ArmamentBoxConf> randoms = new RandomElementFactory<ArmamentBoxConf>();
		for(ArmamentBoxConf conf : boxConfs) {
			int weight = conf.getSeniorWeight();
			int armamentGetCount = counter.getArmamentAlreadyCount(conf.getGid());
			armamentGetCount = (int)Math.pow(armamentGetCount + 1, 1.5);
			weight = (weight * 10000)/armamentGetCount;
			randoms.add(conf, weight);
		}
		ArmamentBoxConf randomConf = randoms.get();
		int gid = randomConf.getGid();
		ArmamentService.instance.addArmament(user.getId(),gid,true);
    	
    	ArmamentService.instance.updateArmamentCounter(counter);
    	
    	RPCArmamentMonthReward.Response response = new RPCArmamentMonthReward.Response();
    	response.resultGid = gid;
    	
    	return response;
    }
}

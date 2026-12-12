package com.camelgames.doomsdayserver.service.items.processor;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.ArmamentCounter;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ArmamentBoxCertainConf;
import com.camelgames.doomsdayserver.configs.ArmamentBoxConf;
import com.camelgames.doomsdayserver.configs.ArmamentDetailsConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmamentService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

public final class ArmamentSeniorBoxProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
    	 UserInfo user = AccountService.instance.getUserInfo(userId);
    	 
    	 List<Integer> results = Lists.newArrayList();
    	 List<ArmamentBoxCertainConf> certainConfs = ConfigManager.getInstance().getArmamentBoxCertainConfList();
    	 ArmamentCounter armamentCounter = ArmamentService.instance.getArmamentCounter(userId);
    	 for(int i = 0;i < count; i++) {
    		 //先判断是否是必出
    		 int resultGid = 0;
    		 int armamentCount = armamentCounter.getArmamentBoxCount();
    		 int certainGid = 0;
    		 boolean isItem = false;
    		 for(ArmamentBoxCertainConf certainConf : certainConfs) {
    			 if( (armamentCount+1) % certainConf.getDivisor() == certainConf.getTimes()) {//必出后再判断是直接给还是再随机
    				 if(certainConf.getGid() > 0) {
    					 certainGid = certainConf.getGid();
    					 isItem = true;
    					 break;
    				 }else {//没有配gid的需要先随机，如果是金色的再特殊处理
						int rewardGrade = certainConf.getRewardGrade();
						if(rewardGrade == 4) {
							List<ArmamentBoxConf> boxConfs = ArmamentService.instance.getArmamentBoxConfsByGrade(rewardGrade);
							RandomElementFactory<ArmamentBoxConf> randoms = new RandomElementFactory<ArmamentBoxConf>();
							for(ArmamentBoxConf conf : boxConfs) {
								int weight = conf.getSeniorWeight();
								int armamentGetCount = armamentCounter.getArmamentAlreadyCount(conf.getGid());
								armamentGetCount = (int)Math.pow(armamentGetCount + 1, 1.5);
								weight = (weight * 10000)/armamentGetCount;
								randoms.add(conf, weight);
							}
							ArmamentBoxConf randomConf = randoms.get();
							certainGid = randomConf.getGid();
							
						}else {
							List<ArmamentBoxConf> boxConfs = ArmamentService.instance.getArmamentBoxConfsByGrade(rewardGrade);
							ArmamentBoxConf randomBoxConf = randomBox(boxConfs);
							certainGid = randomBoxConf.getGid();
						}
						
					}
    			 }
    		 }
    		 
    		 if(certainGid > 0) {
    			 resultGid = certainGid;
    		 }else {
    			 Map<Integer, ArmamentBoxConf> armamentBoxConfMap = ConfigManager.getInstance().getArmamentBoxConfMap();
                 List<ArmamentBoxConf> armamentBoxConfs = Lists.newArrayList();
                 armamentBoxConfs.addAll(armamentBoxConfMap.values());
                 ArmamentBoxConf result = randomBox(armamentBoxConfs);
                 
                 resultGid = result.getGid();
			}
    		results.add(resultGid);
            
    		if(isItem) {
    			Reward reward = new Reward(resultGid, 1);
    			RewardService.getInstance().giveReward(user, reward);
    		}else {
    			ArmamentDetailsConf resultConf = ConfigManager.getInstance().getArmamentDetailsConfMap().get(resultGid);
        		if(resultConf.getRank() == 4) {
        			armamentCounter.addArmamentCount(resultGid);
        		}
                ArmamentService.instance.addArmament(user.getId(),resultGid,true);
			}
    		armamentCounter.setArmamentBoxCount(armamentCounter.getArmamentBoxCount() + 1);
    		ArmamentService.instance.updateArmamentCounter(armamentCounter);
    	 }
    	 ArmamentService.instance.addMonthBoxCount(userId, count);
    	 CommonResponse.getUpdate(userId).armamentNextCertain = ArmamentService.instance.getNextCertainCount(userId);
    	 
    	 ArmamentService.instance.logOperateArmament(userId, 1, GlobalType.armamentSeniorBox.id(), count, 0, 0, 0, 0, 0);
        
         return results;
    }
    
    public ArmamentBoxConf randomBox(List<ArmamentBoxConf> armamentBoxConfs) {
    	 RandomElementFactory<ArmamentBoxConf> randoms = new RandomElementFactory<ArmamentBoxConf>();
         for(ArmamentBoxConf conf : armamentBoxConfs) {
        	 if(conf.getSeniorWeight() > 0) {
        		 randoms.add(conf, conf.getSeniorWeight());
        	 }
         }
         ArmamentBoxConf result = randoms.get();
         
         return result;
    }

    @Override
    public GlobalType type() {
        return GlobalType.armamentSeniorBox;
    }

}

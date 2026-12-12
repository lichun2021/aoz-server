package com.camelgames.doomsdayserver.service.items.processor;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ArmamentBoxConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmamentService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

public final class ArmamentBoxProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
    	 UserInfo user = AccountService.instance.getUserInfo(userId);

    	 List<Integer> results = Lists.newArrayList();
    	 for(int i = 0;i < count; i++) {
    		 RandomElementFactory<ArmamentBoxConf> randoms = new RandomElementFactory<ArmamentBoxConf>();

             Map<Integer, ArmamentBoxConf> armamentBoxConfMap = ConfigManager.getInstance().getArmamentBoxConfMap();
             for(ArmamentBoxConf conf : armamentBoxConfMap.values()) {
            	 if(conf.getCommonWeight() > 0) {
            		 randoms.add(conf, conf.getCommonWeight());
            	 }
             }
             ArmamentBoxConf result = randoms.get();
             results.add(result.getGid());
             ArmamentService.instance.addArmament(user.getId(),result.getGid(),true);
    	 }
    	 
    	 ArmamentService.instance.logOperateArmament(userId, 1, GlobalType.armamentBox.id(), count, 0, 0, 0, 0, 0);
        
         return results;
    }

    @Override
    public GlobalType type() {
        return GlobalType.armamentBox;
    }

}

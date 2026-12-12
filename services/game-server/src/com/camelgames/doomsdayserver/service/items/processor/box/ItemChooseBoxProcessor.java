package com.camelgames.doomsdayserver.service.items.processor.box;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;

public class ItemChooseBoxProcessor extends AbsBoxProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemChooseBox;
    }

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
    	 UserInfo user = AccountService.instance.getUserInfo(userId);
    	 WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
    	 ItemLevelConf lvlConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
    	 
    	 int requiredCityLevel = ConfUtil.getDataLevel(lvlConf.getEffectValue1());
         int cityLevel = worldUser.getCityLevel();
         Assertion.isTrue(cityLevel >= requiredCityLevel, "city level not enough! user=%d, citylevel=%d, item level=%d", userId, cityLevel,
                 requiredCityLevel);
         
         List<Reward> list = RewardUtil.from(lvlConf.getEffectValue2());
    	 
         int exchangeGid = Integer.parseInt(params[0].toString());
         Reward reward = null;
         for(Reward r : list) {
        	 if(r.getId() == exchangeGid) {
        		 reward = new Reward(r.getId(),r.getLevel()-1,r.getCount()*count);
        	 }
         }
         
         Assertion.isTrue(reward != null , RPCErrorType.ErrorDataError, "user %d ItemChooseBoxProcessor reward is null gid %d", user.getId(),exchangeGid);
         
         RewardService.getInstance().giveReward(user, reward);

         return reward;
    }

}

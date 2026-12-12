package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.google.common.collect.Lists;

public class ReduceCostBuffManager {

    public static ReduceCostBuffManager instance = new ReduceCostBuffManager();

    public List<Reward> reduceCost(UserInfo user, List<Reward> cost, Map<Integer, TechEffectType> rssType) {
        cost = RewardUtil.combine(cost);
        List<Reward> ret = Lists.newArrayList();
        for (Reward rwd : cost) {
            if (rssType.containsKey(rwd.getId())) {
                int count = rwd.getCount();
                int descCount = CityService.instance.getUserEffectValue(user, rssType.get(rwd.getId()));
                if (rwd.getCount() >= descCount) {
                    count -= descCount;
                } else {
                    count = 0;
                }
                if (count > 0) {
                    ret.add(new Reward(rwd.getId(), rwd.getLevel(), count));
                }
            } else {
                ret.add(rwd.clone());
            }
        }
        return ret;
    }

}

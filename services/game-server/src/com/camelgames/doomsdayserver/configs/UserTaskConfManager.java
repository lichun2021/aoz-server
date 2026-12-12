package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.SortedSet;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.ServerEnums.UserTaskProcessType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.collect.SortedSetMultimap;
import com.google.common.collect.TreeMultimap;

public class UserTaskConfManager {

    public static UserTaskConfManager instance = new UserTaskConfManager();

    public final SortedSetMultimap<Integer, Integer> lineIdMap = TreeMultimap.create();
    public final SortedMap<Integer, Integer> orderIdMap = Maps.newTreeMap();
    public final SortedSet<Integer> lineSet = Sets.newTreeSet();

    public void load() {
        Map<Integer, UserTaskConf> taskMap = ConfigManager.getInstance().getUserTaskConfMap();

        for (UserTaskConf conf : taskMap.values()) {
            lineIdMap.put(conf.getTaskLine(), conf.getTaskId());
        }

        for (UserTaskConf conf : taskMap.values()) {
            orderIdMap.put(conf.getOrder(), conf.getTaskId());
        }
        orderIdMap.remove(0);

        for (UserTaskConf conf : taskMap.values()) {
            lineSet.add(conf.getTaskLine());
        }
    }

    public List<Reward> getMajorCityLevelUpReward(int majorCityLevel) {
        List<Reward> rewards = Lists.newArrayList();
        for (UserTaskConf conf : ConfigManager.getInstance().getUserTaskConfMap().values()) {
            if (conf.getRequireType() == UserTaskProcessType.UpgradeBuilding.id() && conf.getTargetGid() == GlobalType.cityMajorCity.id() && conf.getTargetCount() == majorCityLevel) {
                rewards.addAll(conf.getRewards());
            }
        }
        return rewards;
    }
    
    public UserTaskProcessType getUserTaskProcessType(int line) {
        for (UserTaskConf conf : ConfigManager.getInstance().getUserTaskConfMap().values()) {
            if (conf.getTaskLine() == line)
                return IdEnum.get(UserTaskProcessType.class, conf.getRequireType());
        }
        return null;
    }


}

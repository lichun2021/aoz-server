package com.camelgames.doomsdayserver.service.activity.common;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WorldBossRankRewardConf;

public class WorldBossNewActivityManager extends WorldBossActivityManager {
    public static WorldBossNewActivityManager instance;

    public WorldBossNewActivityManager() {

    }

    @Override
    public void init() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.WorldBossNew;
    }

    @Override
    protected int getWorldBossMapBuildingGid() {
        return GlobalType.mapWorldBossNew.id();
    }

    @Override
    protected List<WorldBossRankRewardConf> getWorldBossRankRewardConfs() {
        return ConfigManager.getInstance().getWorldBossNewRankRewardConfs();
    }

}

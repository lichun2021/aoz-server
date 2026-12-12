package com.camelgames.crosskingdomwarserver.spacewar.ranking;

import java.util.Map;

import com.google.common.collect.Maps;

public class SpaceWarRankingManager {

    public static Map<Long, SpaceWarUserRanking> userRanking = Maps.newHashMap();
    public static Map<Long, SpaceWarAllianceRanking> allianceRanking = Maps.newHashMap();

}

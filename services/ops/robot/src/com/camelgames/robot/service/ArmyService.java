package com.camelgames.robot.service;

import com.camelgames.robot.configs.GlobalConf;

public class ArmyService {

    public static int getTroopSoliderCountLimit(long userId) {
        int limit = GlobalConf.instance.getInitTroopMax();
        return limit;
    }

}

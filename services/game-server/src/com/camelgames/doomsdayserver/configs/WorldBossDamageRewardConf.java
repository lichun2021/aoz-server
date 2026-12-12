package com.camelgames.doomsdayserver.configs;

import com.alipay.api.internal.util.StringUtils;

public class WorldBossDamageRewardConf {
    private double[][] parameter = { { 1000, 0.45, 100 }, { 20880, 0.1, 5000 } };
    private long threhold = 30000000;

    public WorldBossDamageRewardConf(String p1, String p2, String threholdStr) {
        init(parameter[0], p1);
        init(parameter[1], p2);
        if (!StringUtils.isEmpty(threholdStr)) {
            threhold = Long.parseLong(threholdStr);
        }
    }

    private void init(double[] p, String s) {
        if (!StringUtils.isEmpty(s)) {
            String [] ss = s.split(",");
            for (int i = 0; i < 3; ++i) {
                p[i] = Double.parseDouble(ss[i]);
            }
        }
        
    }

    public int getReward(long damage) {
        if (damage == 0) {
            return 0;
        }
        double[] p = damage <= threhold ? parameter[0] : parameter[1];
        double value = Math.pow(damage / p[0], p[1]) * p[2];
        return Math.min(15000, (int) Math.ceil(value));
    }
}

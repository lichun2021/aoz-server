package com.camelgames.robot.util;

import cn.hutool.core.util.RandomUtil;
import com.camelgames.robot.RobotMain;
import com.google.common.collect.Lists;

import java.util.List;

public class AllianceStrategy {

    public AllianceStrategy(long allianceId) {
        this.allianceId = allianceId;
    }

    public Long allianceId;

    public List<PlayerStrategy> allianceMemberList = Lists.newArrayList();

    public void run() {
        System.out.println("alliance " + allianceId + " run.");
        System.out.println("allianceMemberList size " + allianceMemberList.size());
        for (PlayerStrategy playerStrategy : allianceMemberList) {
            try {
                RobotMain.doSSO(playerStrategy);
                RobotMain.doLogin(playerStrategy);
                Thread.sleep(10);
            } catch (Exception e) {

            }
        }
        for (PlayerStrategy playerStrategy : allianceMemberList) {

            Thread t = new Thread(new Runnable() {
                @Override
                public void run() {
                    for (int i = 0; i < 10000; i++) {
                        startDonate(playerStrategy);
                    }
                }
            });
            t.start();
        }
    }

    private void startDonate(PlayerStrategy playerStrategy) {
        try {
            Thread.sleep(RandomUtil.randomInt(1000, 5000));
            RobotMain.doDonate(playerStrategy);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}

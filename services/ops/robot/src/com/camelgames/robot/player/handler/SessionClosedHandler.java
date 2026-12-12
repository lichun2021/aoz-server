package com.camelgames.robot.player.handler;

import cn.hutool.core.util.RandomUtil;
import com.camelgames.robot.enums.LoginStat;
import com.camelgames.robot.msg.MsgHandler;
import com.camelgames.robot.player.PlayerActor;
import com.camelgames.robot.player.PlayerInfo;
import com.camelgames.robot.player.reqmsg.SessionClosed;

public class SessionClosedHandler implements MsgHandler<PlayerActor, SessionClosed> {

    @Override
    public void handle(PlayerActor related, SessionClosed recved) throws Exception {
        PlayerInfo player = related.getPlayer();

        player.getTcp().closeSession();

        player.getStrategy().loginStat = LoginStat.SessionClosed;

        player.getStrategy().lastStartMarchTime = 0;
        player.getStrategy().nextSpeedUpMarchTime.clear();
        player.getStrategy().stopSpeedUpMarchTime = RandomUtil.randomInt(3, 8);
        player.getStrategy().nextWatchBattleTime = 0;

        player.log("{} cause={}", recved.desc, recved.cause == null ? "null" : recved.cause.getMessage());
    }

}

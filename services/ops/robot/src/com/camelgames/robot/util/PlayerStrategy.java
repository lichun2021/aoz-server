package com.camelgames.robot.util;

import cn.hutool.core.util.RandomUtil;
import com.camelgames.robot.enums.LoginStat;
import com.camelgames.robot.player.PlayerInfo.SCENE;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.io.Serializable;
import java.util.Map;

public class PlayerStrategy implements Serializable {

    public PlayerStrategy(Long playerId) {
        this.playerId = playerId;
    }

    public Long playerId;

    /**
     * transient字段不会被序列化到json
     */
//    public transient int playerServer;
    public transient String authKey;
    public transient String serverUrl;
    public transient SCENE scene = SCENE.LOCAL;

    /**
     * 控制玩家登录状态
     */
    public transient LoginStat loginStat = LoginStat.WaitConnectSSO;



    public boolean isLogicSucc() {
        return this.loginStat == LoginStat.Login;
    }

    public boolean isLogicFail() {
        return this.loginStat != LoginStat.Login;
    }

    public transient int lastStartMarchTime; // 创建部队时间戳,单位秒
    public transient Map<Long, Integer> nextSpeedUpMarchTime = Maps.newHashMap(); // 下次加速时间戳,单位秒

    public boolean trySpeedUp(long troopId) {
        if (this.nextSpeedUpMarchTime.getOrDefault(troopId, 0) < Time.nowInt()) {
            this.nextSpeedUpMarchTime.put(troopId, Time.nowInt() + RandomUtil.randomInt(3, 5));
            return true;
        }
        return false;
    }

    public transient int stopSpeedUpMarchTime = RandomUtil.randomInt(3, 8); // 部队剩余3~8秒后不加速
    public transient int nextWatchBattleTime; // 下次观战时间戳,单位秒
}

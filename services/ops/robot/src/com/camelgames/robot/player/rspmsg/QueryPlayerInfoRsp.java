package com.camelgames.robot.player.rspmsg;

import com.camelgames.robot.player.PlayerInfo;

public class QueryPlayerInfoRsp extends PlayerRsp {
    public final PlayerInfo player;

    public QueryPlayerInfoRsp(PlayerInfo player) {
        this.player = player;
    }
}

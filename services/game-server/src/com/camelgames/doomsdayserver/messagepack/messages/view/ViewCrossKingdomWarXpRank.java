package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCrossKingdomWarXpRank extends MessageBase {
    @MessageField(name = "crs")
    public Integer commnRankScore; // 通用排行榜积分
    @MessageField(name = "cri")
    public Integer commonRankIndex; // 通用排行榜排名
    @MessageField(name = "server_id")
    public Integer serverId;
    @MessageField(name = "svr_name")
    public String serverName;
}
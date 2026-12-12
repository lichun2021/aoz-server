package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewNewLotteryRank extends MessageBase {
    @MessageField(name = "uid", comments = "玩家id")
    public Long userId;

    @MessageField(name = "sid", comments = "玩家所在server_id")
    public int serverId;

    @MessageField(name = "csid", comments = "玩家所在服是cn是返回cn_server_id")
    public Integer cnServerId;

    @MessageField(name = "name", comments = "玩家名称")
    public String name;

    @MessageField(name = "a_s_n", comments = "联盟缩写名")
    public String allianceShortName;

    @MessageField(name = "cri", comments = "通用排行榜排名")
    public Integer commonRankIndex;
    
    @MessageField(name = "crs", comments="通用排行榜积分")
    public Long commnRankScore;
}

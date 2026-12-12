package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewServerSimple extends MessageBase {
    @MessageField(name = "id")
    public Integer id;
    @MessageField(name = "kn")
    public String kingdomName;
    @MessageField(name = "kf")
    public String kingdomFlag;
    @MessageField(name = "crs")
    public Long commnRankScore; // 通用排行榜积分
    @MessageField(name = "cri")
    public Integer commonRankIndex; // 通用排行榜排名
    @MessageField(name = "p")
    public Long power;
    @MessageField(name = "a")
    public Integer applied;
    @MessageField(name = "kingn")
    public String kingName;
    @MessageField(name = "r_t")
    public Integer revengeTime;
}
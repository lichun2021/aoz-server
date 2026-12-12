package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSuperCycleRealm extends MessageBase {

    @MessageField(name = "server_id")
    public Integer serverId;

    @MessageField(name = "s_f")
    public Integer serverFlag;

    @MessageField(name = "kun")
    public String kingdomName;

    @MessageField(name = "p_s", comments = "战力积分")
    public long powerScore;

    @MessageField(name = "r_s", comments = "招募积分")
    public long recruitScore;

    @MessageField(name = "f_s", comments = "采集积分")
    public long farmScore;

    @MessageField(name = "n_s", comments = "打怪积分")
    public long npcScore;

    @MessageField(name = "k_s", comments = "杀敌积分")
    public long killScore;

    @MessageField(name = "t_s", comments = "总积分")
    public long totalScore;
}

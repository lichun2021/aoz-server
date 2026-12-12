package com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewConnectStarRwdConf extends MessageBase {

    @MessageField(name = "s_n", comments = "星星个数")
    public int starNum;

    @MessageField(name = "rds", comments = "对应奖励")
    public List<Reward> rwds;

}
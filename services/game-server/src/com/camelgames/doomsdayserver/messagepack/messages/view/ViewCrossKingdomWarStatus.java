package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCrossKingdomWarStatus extends MessageBase {

    @MessageField(name = "s")
    public Integer status; // 1.宣战期 2.战斗准 3.战斗中

    @MessageField(name = "tl")
    public Integer timeLeft;

    @MessageField(name = "a_s_n")
    public String alliShortName;

    @MessageField(name = "a_f_n")
    public String alliFullName;

    @MessageField(name = "a_flag")
    public String alliFlag;

    @MessageField(name = "a_id")
    public Long alliId;

    @MessageField(name = "server_id")
    public Integer serverId;

    @MessageField(name = "atk")
    public Integer attacker; // nil:没有跨服王战 1:进攻方 0:防守方

    @MessageField(name = "war")
    public long warId;

}

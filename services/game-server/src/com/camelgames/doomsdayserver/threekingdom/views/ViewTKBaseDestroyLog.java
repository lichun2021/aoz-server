package com.camelgames.doomsdayserver.threekingdom.views;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTKBaseDestroyLog extends MessageBase {

    @MessageField(name = "t")
    public int type;

    @MessageField(name = "b_t")
    public long battleTime;

    @MessageField(name = "a_a_n")
    public String attAlliName;

    @MessageField(name = "a_s")
    public int attServerId;

    @MessageField(name = "d_a_n")
    public String defAlliName;

    @MessageField(name = "d_s")
    public int defServerId;

    @MessageField(name = "score")
    public int score;

    @MessageField(name = "score2")
    public Long score2;

    @MessageField(name = "score3")
    public Long score3;

    @MessageField(name = "mvp_u_n")
    public String mvpUserName;
}

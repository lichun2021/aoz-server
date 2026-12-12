package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCrossWarDeclareSimple extends MessageBase implements ArrayView {

    @MessageField(name = "d_id")
    public Long declareId;

    @MessageField(name = "att")
    public boolean attack;

    @MessageField(name = "server_id")
    public Integer serverId;

    @MessageField(name = "aid")
    public Long allianceId;

    @MessageField(name = "a_s_name")
    public String allianceShortName;

    @MessageField(name = "inb")
    public Boolean inBattle;

    @MessageField(name = "tl")
    public Integer timeLeft;

    @MessageField(name = "aname")
    public String allianceName;

    @MessageField(name = "m_ind")
    public Integer mapIndex;

    @MessageField(name = "aflag")
    public String allianceFlag;

    @MessageField(name = "w_t")
    public Integer warType = 0; // 0.表示盟战 1.表示联盟副本

    @MessageField(name = "g")
    public Integer group;

    @Override
    public Object getUniqueKey() {
        return this.declareId;
    }

}

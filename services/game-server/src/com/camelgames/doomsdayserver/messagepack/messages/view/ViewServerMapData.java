package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewServerMapData extends MessageBase {
    @MessageField(name = "server_id")
    public int serverId;
    @MessageField(name = "k_n")
    public String kingName;
    @MessageField(name = "kd_n")
    public String kingdomName;
    @MessageField(name = "f_i")
    public int flagIcon;
    @MessageField(name = "kd_i")
    public int kingdomIcon;
    @MessageField(name = "queen")
    public boolean kingdomQueen;
    @MessageField(name = "c")
    public int channelType;
    @MessageField(name = "o_s")
    public Integer occupiedServer;

    @MessageField(name = "m_s")
    public Integer mergeServerId;

    @MessageField(name = "cn_server_id")
    public Integer cnServerId;
    
    @MessageField(name = "sr")
    public Integer starRank;

}
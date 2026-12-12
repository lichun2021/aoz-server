package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewEWNodeInfo extends MessageBase {

    @MessageField(name = "g")
    public int gid;

    @MessageField(name = "b")
    public Integer buffGid;

    @MessageField(name = "x")
    public int x;

    @MessageField(name = "y")
    public int y;

    @MessageField(name = "o_s")
    public Integer occupySvr;

    @MessageField(name = "oan")
    public String occupyAlliName;

    @MessageField(name = "oun")
    public String occupyUserName;

    @MessageField(name = "so")
    public int selfOccupy; // 1:己方占领 0:己方未占领

    @MessageField(name = "ib")
    public int inBattle; // 1:战斗中 0:非战斗中
    
    @MessageField(name = "aid")
    public long allianceId;

}

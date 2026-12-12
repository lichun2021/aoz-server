package com.camelgames.doomsdayserver.threekingdom.views;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailThreeKingdom extends MessageBase {

    @MessageField(name = "t")
    public Integer type;

    @MessageField(name = "alli_name")
    public String alliName;

    @MessageField(name = "astr")
    public String alliStr;
    
    @MessageField(name = "rank")
    public int rank;
    
    @MessageField(name = "name")
    public String name;
    
    @MessageField(name = "a_l")
    public List<ViewAlliance> alliList;

    @MessageField(name = "s1")
    public int score1;

    @MessageField(name = "a1")
    public int attCount1;

    @MessageField(name = "l1")
    public long lostPower1;

    @MessageField(name = "p1")
    public long power1;

    @MessageField(name = "s2")
    public int score2;

    @MessageField(name = "a2")
    public int attCount2;

    @MessageField(name = "l2")
    public long lostPower2;

    @MessageField(name = "p2")
    public long power2;
    
    @MessageField(name = "ext")
    public String ext;

}

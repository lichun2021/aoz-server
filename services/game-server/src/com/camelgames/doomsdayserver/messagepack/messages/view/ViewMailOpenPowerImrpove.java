package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailOpenPowerImrpove extends MessageBase {
    @MessageField(name = "tt")
    public Integer taskType;
    
    @MessageField(name = "r")
    public Integer rank;
    
    @MessageField(name = "s")
    public Long score;
    
    @MessageField(name = "names")
    public List<String> names;
    
    @MessageField(name = "scores")
    public List<String> scores;
    
    @MessageField(name = "t")
    public String titleId;

    @MessageField(name = "c")
    public String contentId;
    
    @MessageField(name = "left")
    public String leftCol;
    
    @MessageField(name = "right")
    public String rightCol;
}

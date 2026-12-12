package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceBounty extends MessageBase {
    
    @MessageField(name = "t")
    public String titleId;

    @MessageField(name = "c")
    public String contentId;
    
    @MessageField(name = "tt")
    public String titleText;
    
    @MessageField(name = "ct")
    public String contentText;
    
    @MessageField(name = "left")
    public String leftCol;
    
    @MessageField(name = "right")
    public String rightCol;
    
    @MessageField(name = "val")
    public Integer extValue;
    
    @MessageField(name = "names")
    public List<String> names;
    
    @MessageField(name = "scores")
    public List<String> scores;
}

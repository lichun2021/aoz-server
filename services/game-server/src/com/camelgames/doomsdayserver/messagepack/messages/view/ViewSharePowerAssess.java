package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSharePowerAssess extends MessageBase {
    @MessageField(name = "ap", comments = "综合评价值")
    public Integer assessedPower;
    
    @MessageField(name = "p", comments = "各分项的评价值")
    public List<String> partPower; //part,power,part,power...
    
    @MessageField(name = "b") 
    public List<Integer> buildingPower; // gid,level,power,gid,level,power...
    
    @MessageField(name = "e")
    public List<Integer> equipPower; // type,level,power,type,level,power...
    
    @MessageField(name = "t")
    public List<Integer> titanPower; // type,level,power,type,level,power...
    
    @MessageField(name = "z")
    public List<Integer> zombiePower; // type,level,power,type,level,power...
    
    @MessageField(name = "h")
    public List<Integer> heroPower;  // type,level,power,type,level,power...

    @MessageField(name = "f")
    public List<Integer> fighterPower; // type,level,power,type,level,power...
}

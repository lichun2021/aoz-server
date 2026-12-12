package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewArmamentAchevement extends MessageBase implements ArrayView{
    @MessageField(name = "gid")
    public int gid; 
    @MessageField(name = "type")
    public int conditionType;
    @MessageField(name = "condi")
    public List<Integer> condition = Lists.newArrayList();
    @MessageField(name = "power")
    public int power;
    
	@Override
	public Object getUniqueKey() {
		return gid;
	}  
}

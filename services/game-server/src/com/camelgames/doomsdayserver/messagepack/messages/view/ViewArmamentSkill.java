package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewArmamentSkill extends MessageBase implements ArrayView{
    @MessageField(name = "gid")
    public int gid; 
    @MessageField(name = "type")
    public int type;
    @MessageField(name = "lv")
    public int level;
    
	@Override
	public Object getUniqueKey() {
		return gid;
	}  
}

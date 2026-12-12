package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewArmament extends MessageBase implements ArrayView{
    @MessageField(name = "gid")
    public int gid; 
    @MessageField(name = "type")
    public int type;
    @MessageField(name = "c")
    public int count;
    
	@Override
	public Object getUniqueKey() {
		return gid;
	}  
}

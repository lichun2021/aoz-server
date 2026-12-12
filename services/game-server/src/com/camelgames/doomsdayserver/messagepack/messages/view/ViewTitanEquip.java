package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTitanEquip extends MessageBase implements ArrayView{
    @MessageField(name = "gid")
    public Integer gid; 
    @MessageField(name = "t_type")
    public Integer titanType;
    @MessageField(name = "id")
    public Long id;
  
    
	@Override
	public Object getUniqueKey() {
		return id;
	}  
}

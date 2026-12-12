package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTitanSkin extends MessageBase implements ArrayView{
    @MessageField(name = "gid")
    public int gid; 
    @MessageField(name = "lv")
    public int level;
    @MessageField(name = "t_type")
    public int titanType;
    @MessageField(name = "id")
    public long id;
  
    
	@Override
	public Object getUniqueKey() {
		return id;
	}  
}

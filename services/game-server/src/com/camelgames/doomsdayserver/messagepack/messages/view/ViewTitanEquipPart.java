package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTitanEquipPart extends MessageBase implements ArrayView{
    @MessageField(name = "gid")
    public Integer gid; 
    @MessageField(name = "t_type")
    public Integer titanType;
    @MessageField(name = "id")
    public Long id;
    @MessageField(name = "level")
    public Integer level;
    @MessageField(name = "equip_gid")
    public Integer equipGid;
    
  
    
	@Override
	public Object getUniqueKey() {
		return id;
	}  
}

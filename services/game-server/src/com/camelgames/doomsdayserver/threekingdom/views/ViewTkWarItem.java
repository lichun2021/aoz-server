package com.camelgames.doomsdayserver.threekingdom.views;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTkWarItem extends MessageBase implements ArrayView {
    
	@MessageField(name = "id")
    public Long id;
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "level")
    public Integer level;
    @MessageField(name = "count")
    public Integer count;
    @MessageField(name = "price")
    public Integer price;
    @MessageField(name = "dis")
    public Integer discount;
	@Override
	public Object getUniqueKey() {
		return id;
	}
}

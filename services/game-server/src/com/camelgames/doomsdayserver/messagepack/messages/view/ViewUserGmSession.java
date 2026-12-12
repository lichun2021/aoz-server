package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewUserGmSession extends MessageBase implements ArrayView {

	@MessageField(name = "id")
	public long id;
	
    @MessageField(name = "status")
    public int status;//状态 0关闭 1开启
    
    @MessageField(name = "a_u_t")
    public int allowUserTalk;

    @MessageField(name = "msgs")
    public List<ViewUserGmMessage> msgs = Lists.newArrayList();
    
    @Override
    public Object getUniqueKey() {
        return id;
    }

}

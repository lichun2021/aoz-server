package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewEWServers extends MessageBase  {
	 @MessageField
	 public int type;
	 @MessageField(name = "sea")
     public long season;
	 @MessageField(name = "servers",comments = "按排名 serverid,kingdomIcon,serverId,kingdomIcon")
	 public String servers;

}

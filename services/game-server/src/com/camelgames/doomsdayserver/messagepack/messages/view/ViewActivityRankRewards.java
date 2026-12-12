package com.camelgames.doomsdayserver.messagepack.messages.view;


import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewActivityRankRewards extends MessageBase {
	@MessageField(name="st_r")
	public Integer startRank;
	
	@MessageField(name="end_r")
	public Integer endRank;
	
	@MessageField(name="rwds")
	public List<Reward> rewards;
}

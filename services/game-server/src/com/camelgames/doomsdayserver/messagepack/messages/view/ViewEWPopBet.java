package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewEWPopBet extends MessageBase {

	 @MessageField(name = "wt")
     public int warType;// 1:初赛 2:决赛

     @MessageField(name = "bets")
     public List<ViewEWBet> bets = Lists.newArrayList();

     @MessageField(name = "tl")
     public int timeLeft; // >0下注倒计时 0:下注时间已经结束

}

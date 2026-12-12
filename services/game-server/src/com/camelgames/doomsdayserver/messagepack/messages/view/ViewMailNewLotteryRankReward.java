package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailNewLotteryRankReward extends MessageBase {
    @MessageField(name = "ty", comments = "排行榜的类型，0=本服，1=跨服")
    public int category;
    
    @MessageField(name = "rk", comments = "在排行榜的排名，1起始")
    public int rank;
    
    @MessageField(name="t", comments="邮件标题")
    public String title;
    
    @MessageField(name="c", comments="邮件内容")
    public String content;
}

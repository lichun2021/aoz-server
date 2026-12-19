package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewFishInfo extends MessageBase {

    @MessageField(name = "id")
    public int id;
    @MessageField(name = "gid")
    public int gid;
    @MessageField(name = "s")
    public int star;
    @MessageField(name = "c")
    public int count;
    @MessageField(name = "new")
    public boolean isNew;
    @MessageField(name = "t", comments = "普通 \\ 高级")
    public int type;
    @MessageField(name = "ul", comments = "本期是否配置了这条鱼")
    public int unlock;
    @MessageField(name = "old", comments = "之前的活动获得过")
    public boolean isOld;
    @MessageField(name = "srt", comments = "钓鱼图鉴星级奖励红点次数")
    public Integer starRewardTip;
}
